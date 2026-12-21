package com.example.data.repository

import android.content.Context
import android.net.Uri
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
    val isError: Boolean = false
)

/**
 * Syncs consented user analytics (onboarding profile, quiz stats, amal progress)
 * and fetches community leaderboards from the deployed Google Apps Script Web App.
 * Feedback submissions in RatingFeedbackDialog share this exact endpoint.
 */
class SheetAnalyticsRepository(private val context: Context) {

    companion object {
        const val GOOGLE_SHEET_WEB_APP_URL =
            "https://script.google.com/macros/s/AKfycbxMNzF09R98XpwExD6ICeh2Qu9iF40zGuTq8BvFgwMjM700S60day3KyPGqauuNKw4/exec"
        private const val PREFS_NAME = "ir_wazifa_sheet_analytics_prefs"
        private const val KEY_DEVICE_ID = "analytics_device_id"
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

    private fun resolveDistrictAndThana(settings: AppSettings): Triple<String, String, String> {
        val loc = LocationHierarchy.resolveInitial(
            cityId = settings.prayerCityId,
            gpsLat = settings.gpsLatitude,
            gpsLng = settings.gpsLongitude,
            savedLabel = settings.gpsLocationLabel
        )
        val district = loc.district.label(AppLanguage.BANGLA)
        val thana = loc.thana.label(AppLanguage.BANGLA)
        val combined = "$district - $thana"
        return Triple(district, thana, combined)
    }

    suspend fun registerOrUpdateUser(
        settings: AppSettings,
        consentAccepted: Boolean
    ): Boolean {
        if (!consentAccepted) return false
        val (district, thana, combined) = resolveDistrictAndThana(settings)
        val payload = JSONObject().apply {
            put("eventType", "user_register")
            put("timestamp", nowIso())
            put("deviceId", deviceId())
            put("name", settings.userDisplayName.ifBlank { "অতিথি" })
            put("phone", settings.userPhoneNumber)
            put("email", settings.userEmail)
            put("district", district)
            put("thana", thana)
            put("districtThana", combined)
            put("genderMode", settings.userGenderMode.key)
            put("consentAccepted", true)
            put("appVersion", BuildConfig.VERSION_NAME)
            put("versionCode", BuildConfig.VERSION_CODE)
        }
        return postJson(payload)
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
        todayScore: Int
    ): Boolean {
        if (!settings.termsConsentAccepted) return false
        val (district, thana, combined) = resolveDistrictAndThana(settings)
        val payload = JSONObject().apply {
            put("eventType", "amal_update")
            put("timestamp", nowIso())
            put("deviceId", deviceId())
            put("name", settings.userDisplayName.ifBlank { "অতিথি" })
            put("district", district)
            put("thana", thana)
            put("districtThana", combined)
            put("totalAmalScore", totalAmalScore)
            put("streakDays", streakDays)
            put("todayScore", todayScore)
        }
        return postJson(payload)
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
            LeaderboardResult(
                quizTop = parseRows(obj.optJSONArray("quizTop")),
                amalTop = parseRows(obj.optJSONArray("amalTop")),
                isError = false
            )
        }.getOrElse {
            LeaderboardResult(isError = true)
        }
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
        }.getOrDefault(false)
    }
}
