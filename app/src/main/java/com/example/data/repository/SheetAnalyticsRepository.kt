package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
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

data class AdminNoticeItem(
    val id: String,
    val title: String,
    val body: String,
    val category: String = "সাধারণ নোটিশ",
    val createdAt: String = ""
)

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
            AdminNoticeItem(
                id = n.optString("id").trim().ifBlank { title.hashCode().toString() },
                title = title,
                body = msg,
                category = n.optString("category").trim().ifBlank { "সাধারণ নোটিশ" },
                createdAt = n.optString("createdAt").trim()
            )
        }.onFailure { Log.w(TAG, "Failed to fetch active notice", it) }.getOrNull()
    }

    suspend fun publishAdminNotice(
        adminEmail: String,
        title: String,
        body: String,
        category: String = "সাধারণ নোটিশ"
    ): Boolean {
        val payload = JSONObject().apply {
            put("eventType", "admin_notice_create")
            put("adminEmail", adminEmail.trim().lowercase(Locale.US))
            put("id", "notice_${System.currentTimeMillis()}")
            put("title", title.trim().take(120))
            put("body", body.trim().take(600))
            put("category", category.trim().take(40))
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
