package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.UserGenderMode
import com.example.util.LocationHierarchy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class LeaderboardRow(
    val rank: Int,
    val name: String,
    val districtThana: String,
    val primaryScore: Int,
    val secondaryScore: Int
)

data class LeaderboardResult(
    val quizTop: List<LeaderboardRow> = emptyList(),
    val amalTop: List<LeaderboardRow> = emptyList(),
    val amalDailyTop: List<LeaderboardRow> = emptyList(),
    val amalWeeklyTop: List<LeaderboardRow> = emptyList(),
    val amalMonthlyTop: List<LeaderboardRow> = emptyList(),
    val isError: Boolean = false
)

enum class NoticeAudience(val key: String) {
    ALL("all"),
    MALE("male"),
    FEMALE("female");

    companion object {
        fun fromKey(raw: String): NoticeAudience = when (raw.trim().lowercase(Locale.US)) {
            "male", "পুরুষ", "مرد" -> MALE
            "female", "মহিলা", "খواتین", "خواتین" -> FEMALE
            else -> ALL
        }
    }
}

data class AdminNoticeItem(
    val id: String,
    val title: String,
    val body: String,
    val category: String = "সাধারণ নোটিশ",
    val createdAt: String = "",
    val targetAudience: String = "all",
    val displayCategory: String = category
) {
    fun audience(): NoticeAudience = NoticeAudience.fromKey(targetAudience)

    fun matchesGenderMode(mode: UserGenderMode): Boolean = when (audience()) {
        NoticeAudience.ALL -> true
        NoticeAudience.MALE -> mode == UserGenderMode.MALE
        NoticeAudience.FEMALE -> mode == UserGenderMode.FEMALE
    }
}

data class AdminFeedbackItem(
    val id: String,
    val type: String, // "feedback" or "book_error"
    val timestamp: String,
    val name: String,
    val rating: Int,
    val category: String,
    val comment: String,
    val locationOrStatus: String = "",
    val bookSource: String = "",
    val appVersion: String = ""
)

internal fun parseNoticeAudienceAndCategory(
    rawCategory: String,
    explicitAudience: String = ""
): Pair<NoticeAudience, String> {
    val trimmed = rawCategory.trim()
    val explicit = explicitAudience.trim()
    val detectedFromPrefix = when {
        trimmed.startsWith("[পুরুষ]") || trimmed.startsWith("[MALE]", ignoreCase = true) -> NoticeAudience.MALE
        trimmed.startsWith("[মহিলা]") || trimmed.startsWith("[FEMALE]", ignoreCase = true) -> NoticeAudience.FEMALE
        else -> null
    }
    val cleaned = trimmed
        .removePrefix("[পুরুষ]")
        .removePrefix("[মহিলা]")
        .replace(Regex("^\\[(MALE|FEMALE)]\\s*", RegexOption.IGNORE_CASE), "")
        .trim()
        .ifBlank { "সাধারণ নোটিশ" }
    val audience = when {
        explicit.isNotBlank() && !explicit.equals("all", ignoreCase = true) -> NoticeAudience.fromKey(explicit)
        detectedFromPrefix != null -> detectedFromPrefix
        else -> NoticeAudience.ALL
    }
    return audience to cleaned
}

internal fun formatNoticeCategoryWithAudience(
    category: String,
    audience: NoticeAudience
): String {
    val clean = parseNoticeAudienceAndCategory(category).second
    return when (audience) {
        NoticeAudience.ALL -> clean
        NoticeAudience.MALE -> "[পুরুষ] $clean"
        NoticeAudience.FEMALE -> "[মহিলা] $clean"
    }
}

/**
 * Syncs consented user analytics (onboarding profile, quiz stats, amal progress)
 * and fetches community leaderboards from the deployed Google Apps Script Web App.
 * Feedback submissions in RatingFeedbackDialog share this exact endpoint.
 */
class SheetAnalyticsRepository(private val context: Context) {

    companion object {
        private const val TAG = "SheetAnalyticsRepo"
        const val GOOGLE_SHEET_WEB_APP_URL =
            "https://script.google.com/macros/s/AKfycbxMNzF09R98XpwExD6ICeh2Qu9iF40zGuTq8BvFgwMjM700S60day3KyPGqauuNKw4/exec"
        private const val PREFS_NAME = "ir_wazifa_sheet_analytics_prefs"
        private const val FEEDBACK_PREFS_NAME = "ir_wazifa_feedback_prefs"
        private const val KEY_FEEDBACK_HISTORY = "feedback_history_json"
        private const val KEY_BOOK_ERROR_REPORTS = "book_error_reports_json"
        private const val KEY_DEVICE_ID = "analytics_device_id"
        private const val KEY_LAST_PROFILE_SIGNATURE = "last_synced_profile_signature"
        private const val KEY_PENDING_PROFILE_SYNC = "pending_profile_sync"
    }

    private fun deviceId(): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_DEVICE_ID, null)?.trim().orEmpty()
        if (existing.isNotEmpty()) return existing
        val generated = "irw_${UUID.randomUUID()}"
        prefs.edit().putString(KEY_DEVICE_ID, generated).apply()
        return generated
    }

    private fun nowIso(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

    internal fun resolveDistrictAndThana(settings: AppSettings): Triple<String, String, String> {
        val cleanLabel = settings.gpsLocationLabel
            .replace("(GPS)", "", ignoreCase = true)
            .replace("  ", " ")
            .trim()
        val hasExplicitGps = settings.gpsLatitude != null && settings.gpsLongitude != null
        val hasExplicitLabel = cleanLabel.isNotBlank()

        if (!hasExplicitGps && !hasExplicitLabel && settings.prayerCityId.isBlank()) {
            return Triple("অনির্দিষ্ট", "", "অনির্দিষ্ট")
        }

        // If the user has GPS/saved label or non-default district, resolve accurately via LocationHierarchy
        if (hasExplicitGps || hasExplicitLabel || settings.prayerCityId != "dhaka") {
            val loc = LocationHierarchy.resolveInitial(
                cityId = settings.prayerCityId,
                gpsLat = settings.gpsLatitude,
                gpsLng = settings.gpsLongitude,
                savedLabel = cleanLabel
            )
            // Guard: if GPS is null and label explicitly contains district/thana parts, avoid silent Dhaka-Dhanmondi override
            if (!hasExplicitGps && hasExplicitLabel && loc.district.id == "dhaka" &&
                !cleanLabel.contains("ঢাকা") && !cleanLabel.contains("dhaka", ignoreCase = true)
            ) {
                val parts = cleanLabel.split(" - ", "·", ",").map { it.trim() }.filter { it.isNotBlank() }
                val dist = parts.firstOrNull().orEmpty().ifBlank { "অনির্দিষ্ট" }
                val th = parts.getOrNull(1).orEmpty()
                val comb = if (th.isNotBlank()) "$dist - $th" else dist
                return Triple(dist, th, comb)
            }
            val district = loc.district.label(AppLanguage.BANGLA)
            val thana = loc.thana.label(AppLanguage.BANGLA)
            val combined = if (thana.isNotBlank()) "$district - $thana" else district
            return Triple(district, thana, combined)
        }

        // prayerCityId == "dhaka" with no GPS coords & no label — do NOT fabricate "Dhanmondi"
        return Triple("অনির্দিষ্ট", "", "অনির্দিষ্ট (লোকেশন সেট হয়নি)")
    }

    private fun computeLevelLabel(totalAmalScore: Int): String = when {
        totalAmalScore >= 1000 -> "লেভেল ৫ (আবেদ)"
        totalAmalScore >= 500 -> "লেভেল ৪ (মুজাহিদ)"
        totalAmalScore >= 200 -> "লেভেল ৩ (সালেহ)"
        totalAmalScore >= 50 -> "লেভেল ২ (সালিক)"
        else -> "লেভেল ১ (মুবতাদী)"
    }

    private fun buildProfileSignature(settings: AppSettings): String {
        val (district, thana, _) = resolveDistrictAndThana(settings)
        return listOf(
            settings.userDisplayName.trim(),
            settings.userPhoneNumber.trim(),
            settings.userEmail.trim().lowercase(Locale.US),
            district,
            thana,
            settings.userGenderMode.key,
            BuildConfig.VERSION_CODE.toString()
        ).joinToString("|")
    }

    suspend fun registerOrUpdateUser(
        settings: AppSettings,
        consentAccepted: Boolean
    ): Boolean {
        if (!consentAccepted) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val signature = buildProfileSignature(settings)
        val (district, thana, combined) = resolveDistrictAndThana(settings)
        val totalAmalScore = settings.dailyAmalHistory.values.sum()
        val payload = JSONObject().apply {
            put("eventType", "user_register")
            put("timestamp", nowIso())
            put("deviceId", deviceId())
            put("name", settings.userDisplayName.ifBlank { "অতিথি" })
            put("phone", settings.userPhoneNumber.trim())
            put("email", settings.userEmail.trim().lowercase(Locale.US))
            put("district", district)
            put("thana", thana)
            put("districtThana", combined)
            put("genderMode", settings.userGenderMode.key)
            put("totalAmalScore", totalAmalScore)
            put("level", computeLevelLabel(totalAmalScore))
            put("consentAccepted", true)
            put("appVersion", BuildConfig.VERSION_NAME)
            put("versionCode", BuildConfig.VERSION_CODE)
        }
        val sent = postJson(payload)
        prefs.edit().apply {
            if (sent) {
                putString(KEY_LAST_PROFILE_SIGNATURE, signature)
                putBoolean(KEY_PENDING_PROFILE_SYNC, false)
            } else {
                putBoolean(KEY_PENDING_PROFILE_SYNC, true)
            }
        }.apply()
        return sent
    }

    suspend fun syncReturningUserIfNeeded(settings: AppSettings): Boolean {
        if (!settings.onboardingCompleted || !settings.termsConsentAccepted) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isPending = prefs.getBoolean(KEY_PENDING_PROFILE_SYNC, false)
        val lastSignature = prefs.getString(KEY_LAST_PROFILE_SIGNATURE, null).orEmpty()
        val currentSignature = buildProfileSignature(settings)
        if (!isPending && lastSignature == currentSignature) {
            return false
        }
        return registerOrUpdateUser(settings, consentAccepted = true)
    }

    suspend fun syncQuizProgress(
        settings: AppSettings,
        bestScore: Int,
        totalAnswered: Int,
        totalCorrect: Int
    ): Boolean {
        if (!settings.termsConsentAccepted) return false
        val (district, thana, combined) = resolveDistrictAndThana(settings)
        val payload = JSONObject().apply {
            put("eventType", "quiz_update")
            put("timestamp", nowIso())
            put("deviceId", deviceId())
            put("name", settings.userDisplayName.ifBlank { "অতিথি" })
            put("phone", settings.userPhoneNumber.trim())
            put("email", settings.userEmail.trim().lowercase(Locale.US))
            put("district", district)
            put("thana", thana)
            put("districtThana", combined)
            put("quizBestScore", bestScore)
            put("quizTotalAnswered", totalAnswered)
            put("quizTotalCorrect", totalCorrect)
        }
        return postJson(payload)
    }

    suspend fun syncAmalProgress(
        settings: AppSettings,
        totalAmalScore: Int,
        streakDays: Int,
        todayScore: Int,
        weeklyScore: Int = 0,
        monthlyScore: Int = 0
    ): Boolean {
        if (!settings.termsConsentAccepted) return false
        val (district, thana, combined) = resolveDistrictAndThana(settings)
        val payload = JSONObject().apply {
            put("eventType", "amal_update")
            put("timestamp", nowIso())
            put("deviceId", deviceId())
            put("name", settings.userDisplayName.ifBlank { "অতিথি" })
            put("phone", settings.userPhoneNumber.trim())
            put("email", settings.userEmail.trim().lowercase(Locale.US))
            put("district", district)
            put("thana", thana)
            put("districtThana", combined)
            put("totalAmalScore", totalAmalScore)
            put("streakDays", streakDays)
            put("todayScore", todayScore)
            put("weeklyScore", weeklyScore)
            put("monthlyScore", monthlyScore)
            put("level", computeLevelLabel(totalAmalScore))
        }
        return postJson(payload)
    }

    suspend fun submitDailyQuizAttempt(
        settings: AppSettings,
        dateKey: String,
        score: Int,
        totalQuestions: Int,
        answersSummary: String
    ): Boolean {
        if (!settings.termsConsentAccepted) return false
        val (_, _, combined) = resolveDistrictAndThana(settings)
        val payload = JSONObject().apply {
            put("eventType", "quiz_submission")
            put("timestamp", nowIso())
            put("deviceId", deviceId())
            put("name", settings.userDisplayName.ifBlank { "অতিথি" })
            put("email", settings.userEmail.trim().lowercase(Locale.US))
            put("districtThana", combined)
            put("quizDate", dateKey)
            put("score", score)
            put("totalQuestions", totalQuestions)
            put("answersSummary", answersSummary.take(400))
        }
        return postJson(payload)
    }

    suspend fun fetchAdminQuizzes(): List<com.example.util.AdminQuizItem> = withContext(Dispatchers.IO) {
        runCatching {
            val url = Uri.parse(GOOGLE_SHEET_WEB_APP_URL).buildUpon()
                .appendQueryParameter("action", "quizzes")
                .build()
                .toString()
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                instanceFollowRedirects = true
            }
            val code = conn.responseCode
            val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            conn.disconnect()
            if (code !in 200..299 || body.isBlank()) return@runCatching emptyList()
            val obj = JSONObject(body)
            val arr = obj.optJSONArray("quizzes") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val optsArr = item.optJSONArray("options")
                    val opts = buildList {
                        if (optsArr != null) {
                            for (j in 0 until optsArr.length()) {
                                val v = optsArr.optString(j).trim()
                                if (v.isNotEmpty()) add(v)
                            }
                        }
                    }
                    val qText = item.optString("question").trim()
                    if (qText.isNotEmpty() && opts.size >= 2) {
                        add(
                            com.example.util.AdminQuizItem(
                                id = item.optString("id").ifBlank { "adm_$i" },
                                dateKey = item.optString("dateKey").trim(),
                                topic = item.optString("topic").ifBlank { "দৈনিক কুইজ" },
                                question = qText,
                                options = opts,
                                correctIndex = item.optInt("correctIndex", 0),
                                explanation = item.optString("explanation").trim(),
                                createdBy = item.optString("createdBy").trim(),
                                createdAt = item.optString("createdAt").trim()
                            )
                        )
                    }
                }
            }
        }.onFailure { Log.w(TAG, "Failed to fetch admin quizzes", it) }.getOrDefault(emptyList())
    }

    suspend fun publishAdminQuiz(
        adminEmail: String,
        item: com.example.util.AdminQuizItem
    ): Boolean {
        val opts = JSONArray().apply { item.options.forEach { put(it) } }
        val payload = JSONObject().apply {
            put("eventType", "admin_quiz_create")
            put("adminEmail", adminEmail.trim().lowercase(Locale.US))
            put("id", item.id)
            put("dateKey", item.dateKey)
            put("topic", item.topic)
            put("question", item.question)
            put("options", opts)
            put("correctIndex", item.correctIndex)
            put("explanation", item.explanation)
            put("timestamp", nowIso())
        }
        return postJson(payload)
    }

    suspend fun deleteAdminQuiz(adminEmail: String, quizId: String): Boolean {
        val payload = JSONObject().apply {
            put("eventType", "admin_quiz_delete")
            put("adminEmail", adminEmail.trim().lowercase(Locale.US))
            put("id", quizId)
        }
        return postJson(payload)
    }

    suspend fun fetchQuizSubmissions(adminEmail: String): List<com.example.util.QuizSubmissionItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = Uri.parse(GOOGLE_SHEET_WEB_APP_URL).buildUpon()
                    .appendQueryParameter("action", "quiz_submissions")
                    .appendQueryParameter("adminEmail", adminEmail.trim().lowercase(Locale.US))
                    .build()
                    .toString()
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12_000
                    readTimeout = 12_000
                    instanceFollowRedirects = true
                }
                val code = conn.responseCode
                val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                conn.disconnect()
                if (code !in 200..299 || body.isBlank()) return@runCatching emptyList()
                val obj = JSONObject(body)
                val arr = obj.optJSONArray("submissions") ?: return@runCatching emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val row = arr.optJSONObject(i) ?: continue
                        add(
                            com.example.util.QuizSubmissionItem(
                                timestamp = row.optString("timestamp").trim(),
                                name = row.optString("name").ifBlank { "অতিথি" },
                                email = row.optString("email").trim(),
                                districtThana = row.optString("districtThana").trim(),
                                quizDate = row.optString("quizDate").trim(),
                                score = row.optInt("score", 0),
                                totalQuestions = row.optInt("totalQuestions", 0),
                                answersSummary = row.optString("answersSummary").trim()
                            )
                        )
                    }
                }
            }.onFailure { Log.w(TAG, "Failed to fetch quiz submissions", it) }.getOrDefault(emptyList())
        }

    suspend fun fetchLeaderboard(): LeaderboardResult = withContext(Dispatchers.IO) {
        runCatching {
            val url = Uri.parse(GOOGLE_SHEET_WEB_APP_URL).buildUpon()
                .appendQueryParameter("action", "leaderboard")
                .build()
                .toString()
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 12_000
                instanceFollowRedirects = true
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            conn.disconnect()
            if (code !in 200..299 || body.isBlank()) {
                return@runCatching LeaderboardResult(isError = true)
            }
            val obj = JSONObject(body)
            if (obj.optString("status") != "ok") {
                return@runCatching LeaderboardResult(isError = true)
            }
            val allTime = parseRows(obj.optJSONArray("amalTop"))
            LeaderboardResult(
                quizTop = parseRows(obj.optJSONArray("quizTop")),
                amalTop = allTime,
                amalDailyTop = parseRows(obj.optJSONArray("amalDailyTop")),
                amalWeeklyTop = parseRows(obj.optJSONArray("amalWeeklyTop")),
                amalMonthlyTop = parseRows(obj.optJSONArray("amalMonthlyTop")),
                isError = false
            )
        }.onFailure { Log.w(TAG, "Failed to fetch leaderboard", it) }.getOrElse {
            LeaderboardResult(isError = true)
        }
    }

    suspend fun fetchActiveNotice(): AdminNoticeItem? = withContext(Dispatchers.IO) {
        runCatching {
            val url = Uri.parse(GOOGLE_SHEET_WEB_APP_URL).buildUpon()
                .appendQueryParameter("action", "notice")
                .build()
                .toString()
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                instanceFollowRedirects = true
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            conn.disconnect()
            if (code !in 200..299 || body.isBlank()) return@runCatching null
            val obj = JSONObject(body)
            val n = obj.optJSONObject("notice") ?: return@runCatching null
            val title = n.optString("title").trim()
            val msg = n.optString("body").trim()
            if (title.isBlank() && msg.isBlank()) return@runCatching null
            val rawCategory = n.optString("category").trim().ifBlank { "সাধারণ নোটিশ" }
            val explicitTarget = n.optString("targetAudience").trim()
            val (parsedAudience, cleanCategory) = parseNoticeAudienceAndCategory(rawCategory, explicitTarget)
            AdminNoticeItem(
                id = n.optString("id").trim().ifBlank { title.hashCode().toString() },
                title = title,
                body = msg,
                category = rawCategory,
                createdAt = n.optString("createdAt").trim(),
                targetAudience = parsedAudience.key,
                displayCategory = cleanCategory
            )
        }.onFailure { Log.w(TAG, "Failed to fetch active notice", it) }.getOrNull()
    }

    suspend fun publishAdminNotice(
        adminEmail: String,
        title: String,
        body: String,
        category: String = "সাধারণ নোটিশ",
        audience: NoticeAudience = NoticeAudience.ALL
    ): Boolean {
        val encodedCategory = formatNoticeCategoryWithAudience(category, audience)
        val payload = JSONObject().apply {
            put("eventType", "admin_notice_create")
            put("adminEmail", adminEmail.trim().lowercase(Locale.US))
            put("id", "notice_${System.currentTimeMillis()}")
            put("title", title.trim().take(120))
            put("body", body.trim().take(600))
            put("category", encodedCategory.take(56))
            put("targetAudience", audience.key)
            put("timestamp", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
        }
        return postJson(payload)
    }

    suspend fun clearAdminNotices(adminEmail: String): Boolean {
        val payload = JSONObject().apply {
            put("eventType", "admin_notice_clear")
            put("adminEmail", adminEmail.trim().lowercase(Locale.US))
        }
        return postJson(payload)
    }

    suspend fun submitBookErrorReport(
        settings: AppSettings,
        bookTitle: String,
        entryTitle: String,
        entryId: String,
        issueCategory: String,
        issueNote: String
    ): Boolean {
        val ts = nowIso()
        val (_, _, combined) = resolveDistrictAndThana(settings)
        val reporterName = settings.userDisplayName.trim().ifBlank { "পাঠক" }
        val sourceLabel = listOf(bookTitle.trim(), entryTitle.trim())
            .filter { it.isNotBlank() }
            .joinToString(" • ")
            .take(120)
        val cleanNote = issueNote.trim().take(500)
        val fullComment = buildString {
            if (sourceLabel.isNotBlank()) append("[$sourceLabel] ")
            if (entryId.isNotBlank()) append("(#$entryId) ")
            append(cleanNote)
        }

        // Always persist locally so offline reports are never lost and admin can inspect immediately
        val prefs = context.getSharedPreferences(FEEDBACK_PREFS_NAME, Context.MODE_PRIVATE)
        val existing = runCatching {
            JSONArray(prefs.getString(KEY_BOOK_ERROR_REPORTS, "[]").orEmpty())
        }.getOrDefault(JSONArray())
        val localObj = JSONObject().apply {
            put("id", "err_${System.currentTimeMillis()}")
            put("timestamp", ts)
            put("name", reporterName)
            put("category", issueCategory.trim().ifBlank { "কিতাব/হাদিস ভুল রিপোর্ট" })
            put("comment", cleanNote)
            put("bookSource", sourceLabel)
            put("entryId", entryId)
            put("city", combined)
            put("version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        }
        existing.put(localObj)
        prefs.edit().putString(KEY_BOOK_ERROR_REPORTS, existing.toString()).apply()

        val payload = JSONObject().apply {
            put("eventType", "book_error_report")
            put("timestamp", ts)
            put("rating", 0)
            put("category", "ভুল রিপোর্ট: $issueCategory".take(60))
            put("name", reporterName)
            put("comment", fullComment.take(650))
            put("city", combined)
            put("accountStatus", if (settings.userEmail.isNotBlank()) "Signed-In" else "Guest")
            put("appVersion", BuildConfig.VERSION_NAME)
            put("versionCode", BuildConfig.VERSION_CODE)
            put("bookTitle", bookTitle.take(100))
            put("entryTitle", entryTitle.take(120))
            put("entryId", entryId.take(64))
        }
        return postJson(payload)
    }

    private fun readLocalFeedbackAndReports(): List<AdminFeedbackItem> {
        val prefs = context.getSharedPreferences(FEEDBACK_PREFS_NAME, Context.MODE_PRIVATE)
        val result = mutableListOf<AdminFeedbackItem>()

        val feedbackRaw = prefs.getString(KEY_FEEDBACK_HISTORY, "[]").orEmpty()
        val feedbackArr = runCatching { JSONArray(feedbackRaw) }.getOrDefault(JSONArray())
        for (i in 0 until feedbackArr.length()) {
            val obj = feedbackArr.optJSONObject(i) ?: continue
            val cat = obj.optString("category").ifBlank { "মতামত" }
            val comment = obj.optString("comment").trim()
            val isErr = cat.contains("ভুল") || comment.startsWith("[")
            result += AdminFeedbackItem(
                id = "local_fb_${i}_${obj.optString("timestamp")}",
                type = if (isErr) "book_error" else "feedback",
                timestamp = obj.optString("timestamp"),
                name = obj.optString("name").ifBlank { "Anonymous" },
                rating = obj.optInt("rating", 0),
                category = cat,
                comment = comment,
                locationOrStatus = obj.optString("city"),
                bookSource = "",
                appVersion = obj.optString("version")
            )
        }

        val errRaw = prefs.getString(KEY_BOOK_ERROR_REPORTS, "[]").orEmpty()
        val errArr = runCatching { JSONArray(errRaw) }.getOrDefault(JSONArray())
        for (i in 0 until errArr.length()) {
            val obj = errArr.optJSONObject(i) ?: continue
            result += AdminFeedbackItem(
                id = obj.optString("id").ifBlank { "local_err_$i" },
                type = "book_error",
                timestamp = obj.optString("timestamp"),
                name = obj.optString("name").ifBlank { "পাঠক" },
                rating = 0,
                category = obj.optString("category").ifBlank { "ভুল রিপোর্ট" },
                comment = obj.optString("comment").trim(),
                locationOrStatus = obj.optString("city"),
                bookSource = obj.optString("bookSource"),
                appVersion = obj.optString("version")
            )
        }
        return result
    }

    suspend fun fetchAdminFeedbackAndReports(adminEmail: String): List<AdminFeedbackItem> =
        withContext(Dispatchers.IO) {
            val remoteList = runCatching {
                val url = Uri.parse(GOOGLE_SHEET_WEB_APP_URL).buildUpon()
                    .appendQueryParameter("action", "feedback_reports")
                    .appendQueryParameter("adminEmail", adminEmail.trim().lowercase(Locale.US))
                    .build()
                    .toString()
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12_000
                    readTimeout = 12_000
                    instanceFollowRedirects = true
                }
                val code = conn.responseCode
                val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                conn.disconnect()
                if (code !in 200..299 || body.isBlank()) return@runCatching emptyList()
                val obj = JSONObject(body)
                val arr = obj.optJSONArray("reports")
                    ?: obj.optJSONArray("feedback")
                    ?: return@runCatching emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val row = arr.optJSONObject(i) ?: continue
                        val cat = row.optString("category").trim()
                        val comment = row.optString("comment").trim()
                        val rating = row.optInt("rating", 0)
                        val bookSource = row.optString("bookSource").trim()
                        val isError = bookSource.isNotBlank() ||
                            cat.contains("ভুল") ||
                            cat.contains("Bug", ignoreCase = true) ||
                            cat.contains("Report", ignoreCase = true) ||
                            (rating == 0 && comment.startsWith("["))
                        add(
                            AdminFeedbackItem(
                                id = "remote_${i}_${row.optString("timestamp")}",
                                type = if (isError) "book_error" else "feedback",
                                timestamp = row.optString("timestamp").trim(),
                                name = row.optString("name").ifBlank { "অতিথি" },
                                rating = rating,
                                category = cat.ifBlank { if (isError) "ভুল রিপোর্ট" else "মতামত" },
                                comment = comment,
                                locationOrStatus = listOf(
                                    row.optString("city").trim(),
                                    row.optString("accountStatus").trim()
                                ).filter { it.isNotBlank() }.joinToString(" • "),
                                bookSource = bookSource,
                                appVersion = row.optString("appVersion").trim()
                            )
                        )
                    }
                }
            }.onFailure { Log.w(TAG, "Failed to fetch admin feedback reports", it) }.getOrDefault(emptyList())

            val localList = readLocalFeedbackAndReports()
            val merged = LinkedHashMap<String, AdminFeedbackItem>()
            (remoteList + localList).forEach { item ->
                val dedupKey = "${item.timestamp.take(16)}|${item.name}|${item.comment.take(40)}"
                if (!merged.containsKey(dedupKey)) {
                    merged[dedupKey] = item
                }
            }
            merged.values.sortedByDescending { it.timestamp }
        }

    private fun parseRows(array: JSONArray?): List<LeaderboardRow> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val name = item.optString("name").trim().ifBlank { "অতিথি" }
                val location = item.optString("districtThana").trim()
                val primary = item.optInt("primaryScore", 0)
                val secondary = item.optInt("secondaryScore", 0)
                add(
                    LeaderboardRow(
                        rank = i + 1,
                        name = name,
                        districtThana = location,
                        primaryScore = primary,
                        secondaryScore = secondary
                    )
                )
            }
        }
    }

    private suspend fun postJson(payload: JSONObject): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(GOOGLE_SHEET_WEB_APP_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12_000
                readTimeout = 12_000
                doOutput = true
                instanceFollowRedirects = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            conn.disconnect()
            code in 200..299 && (body.isBlank() || body.contains("\"ok\""))
        }.onFailure { Log.w(TAG, "POST to Google Apps Script failed for ${payload.optString("eventType")}", it) }.getOrDefault(false)
    }
}
