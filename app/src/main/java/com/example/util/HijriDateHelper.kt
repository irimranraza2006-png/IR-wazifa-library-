package com.example.util

import android.content.Context
import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.i18n.formatDigits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int
) {
    fun monthName(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> MONTHS_BN.getOrElse(month - 1) { MONTHS_BN.first() }
        AppLanguage.URDU -> MONTHS_UR.getOrElse(month - 1) { MONTHS_UR.first() }
        AppLanguage.ENGLISH -> MONTHS_EN.getOrElse(month - 1) { MONTHS_EN.first() }
    }

    fun formatted(lang: AppLanguage): String {
        val d = formatDigits(day, lang)
        val y = formatDigits(year, lang)
        val suffix = when (lang) {
            AppLanguage.BANGLA -> "হি."
            AppLanguage.URDU -> "ھ"
            AppLanguage.ENGLISH -> "AH"
        }
        return "$d ${monthName(lang)} $y $suffix"
    }

    companion object {
        private val MONTHS_BN = listOf(
            "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
            "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান",
            "রমযান", "শাওয়াল", "জিলকদ", "জিলহজ"
        )
        private val MONTHS_UR = listOf(
            "محرم", "صفر", "ربیع الاول", "ربیع الثانی",
            "جمادی الاول", "جمادی الثانی", "رجب", "شعبان",
            "رمضان", "شوال", "ذوالقعدہ", "ذوالحجہ"
        )
        private val MONTHS_EN = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhul Qi'dah", "Dhul Hijjah"
        )
    }
}

data class BangladeshMoonSyncStatus(
    val dayOffset: Int = 0,
    val updatedAt: String = "",
    val noteBn: String = "",
    val isLiveSynced: Boolean = false
)

object HijriDateHelper {
    private const val PREFS_NAME = "bd_hijri_moon_prefs"
    private const val KEY_OFFSET = "bd_day_offset"
    private const val KEY_UPDATED_AT = "bd_updated_at"
    private const val KEY_NOTE = "bd_note_bn"
    private const val KEY_SYNCED = "bd_live_synced"
    private const val REMOTE_BD_HIJRI_URL =
        "https://raw.githubusercontent.com/irimranraza2006-png/IR-wazifa-library-/main/content/hijri_bd.json"

    @Volatile
    private var cachedBdStatus: BangladeshMoonSyncStatus? = null

    fun ensureLoaded(context: Context): BangladeshMoonSyncStatus {
        cachedBdStatus?.let { return it }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val loaded = BangladeshMoonSyncStatus(
            dayOffset = prefs.getInt(KEY_OFFSET, 0).coerceIn(-2, 2),
            updatedAt = prefs.getString(KEY_UPDATED_AT, "") ?: "",
            noteBn = prefs.getString(KEY_NOTE, "") ?: "",
            isLiveSynced = prefs.getBoolean(KEY_SYNCED, false)
        )
        cachedBdStatus = loaded
        return loaded
    }

    suspend fun syncBangladeshMoonCalendar(context: Context): BangladeshMoonSyncStatus? =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(REMOTE_BD_HIJRI_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "IR-Wazifa-Library-Android")
                }
                try {
                    if (conn.responseCode !in 200..299) return@runCatching null
                    val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val json = JSONObject(raw)
                    val offset = json.optInt("dayOffset", 0).coerceIn(-2, 2)
                    val updatedAt = json.optString("updatedAt", "")
                    val noteBn = json.optString("noteBn", "")
                    val status = BangladeshMoonSyncStatus(
                        dayOffset = offset,
                        updatedAt = updatedAt,
                        noteBn = noteBn,
                        isLiveSynced = true
                    )
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                        .putInt(KEY_OFFSET, offset)
                        .putString(KEY_UPDATED_AT, updatedAt)
                        .putString(KEY_NOTE, noteBn)
                        .putBoolean(KEY_SYNCED, true)
                        .apply()
                    cachedBdStatus = status
                    status
                } finally {
                    conn.disconnect()
                }
            }.onFailure { err ->
                Log.w("HijriDateHelper", "Bangladesh moon calendar sync failed", err)
            }.getOrNull()
        }

    fun isBangladeshLocation(cityId: String, gpsLat: Double?, gpsLng: Double?): Boolean {
        if (gpsLat != null && gpsLng != null) {
            return gpsLat in 20.3..26.8 && gpsLng in 87.9..92.8
        }
        val city = PrayerTimeCalculator.cityById(cityId)
        return city.region == "BD"
    }

    fun effectiveOffsetDays(
        settings: AppSettings,
        calendar: Calendar = Calendar.getInstance()
    ): Int {
        val isBd = isBangladeshLocation(
            settings.prayerCityId,
            settings.gpsLatitude,
            settings.gpsLongitude
        )
        val bdOffset = if (isBd && settings.autoBangladeshMoonSync) {
            cachedBdStatus?.dayOffset ?: 0
        } else {
            0
        }

        // Islamic Hijri day advances after Maghrib sunset when enabled
        val maghribShift = if (settings.hijriNewDayAtMaghrib) {
            val city = PrayerTimeCalculator.cityById(settings.prayerCityId)
            val lat = settings.gpsLatitude ?: city.latitude
            val lng = settings.gpsLongitude ?: city.longitude
            val times = PrayerTimeCalculator.calculate(lat, lng, calendar)
            val nowMin = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
            if (nowMin >= times.maghribMinutes) 1 else 0
        } else {
            0
        }

        return (settings.hijriDayOffset + bdOffset + maghribShift).coerceIn(-3, 4)
    }

    fun fromSettings(
        settings: AppSettings,
        calendar: Calendar = Calendar.getInstance()
    ): HijriDate = fromGregorian(
        calendar = calendar,
        dayOffset = effectiveOffsetDays(settings, calendar)
    )

    fun bangladeshSyncBadge(settings: AppSettings, lang: AppLanguage): String? {
        val isBd = isBangladeshLocation(
            settings.prayerCityId,
            settings.gpsLatitude,
            settings.gpsLongitude
        )
        if (!isBd) return null
        val status = cachedBdStatus
        return when (lang) {
            AppLanguage.BANGLA -> if (settings.autoBangladeshMoonSync) {
                if (status?.isLiveSynced == true) "চাঁদ দেখা কমিটি" else "বাংলাদেশ হিজরি"
            } else null
            AppLanguage.URDU -> if (settings.autoBangladeshMoonSync) "بنگلہ دیش ہجری" else null
            AppLanguage.ENGLISH -> if (settings.autoBangladeshMoonSync) {
                if (status?.isLiveSynced == true) "BD Moon Synced" else "BD Hijri"
            } else null
        }
    }

    /**
     * Returns an inspiring note when today aligns with a notable Hijri day or Sunnah fasting day.
     */
    fun specialIslamicDayNote(hijri: HijriDate, lang: AppLanguage): String? = when {
        hijri.month == 1 && hijri.day == 1 -> when (lang) {
            AppLanguage.BANGLA -> "হিজরি নববর্ষ: মুহাররম মাসের বিশেষ আমল ও তাওবা"
            AppLanguage.URDU -> "نیا ہجری سال مبارک: محرم الحرام کے اعمال"
            AppLanguage.ENGLISH -> "Islamic New Year: Reflect & renew intentions"
        }
        hijri.month == 1 && (hijri.day == 9 || hijri.day == 10) -> when (lang) {
            AppLanguage.BANGLA -> "আশুরা (${formatDigits(hijri.day, lang)} মুহাররম): নফল রোযা ও দোয়ার বিশেষ দিন"
            AppLanguage.URDU -> "عاشوراء محرم: نفلی روزہ اور دعا کا خاص دن"
            AppLanguage.ENGLISH -> "Days of Ashura: Recommended Sunnah fast & Dua"
        }
        hijri.month == 3 && hijri.day in 1..12 -> when (lang) {
            AppLanguage.BANGLA -> "রবিউল আউয়াল: বেশি করে দরূদ ও সালাম পাঠ করুন"
            AppLanguage.URDU -> "ربیع الاول: کثرت سے درود و سلام پڑھیں"
            AppLanguage.ENGLISH -> "Rabi' al-Awwal: Send abundant Durood & Salam"
        }
        hijri.month == 7 && hijri.day == 27 -> when (lang) {
            AppLanguage.BANGLA -> "শবে মিরাজ: নফল ইবাদত, দরূদ ও ইস্তিগফার"
            AppLanguage.URDU -> "شبِ معراج: نفل عبادت و استغفار"
            AppLanguage.ENGLISH -> "27th Rajab: Night of Mi'raj remembrance & Dua"
        }
        hijri.month == 8 && hijri.day == 15 -> when (lang) {
            AppLanguage.BANGLA -> "শবে বরাত (১৫ শাবান): ইস্তিগফার, দোয়া ও নফল রোযা"
            AppLanguage.URDU -> "شبِ براءت: دعا، استغفار اور نفلی روزہ"
            AppLanguage.ENGLISH -> "15th Sha'ban: Night of Forgiveness & Prayer"
        }
        hijri.month == 9 -> when (lang) {
            AppLanguage.BANGLA -> "পবিত্র মাহে রমযান: কুরআন তিলাওয়াত ও তারাবীহ-তাহাজ্জুদ"
            AppLanguage.URDU -> "ماہِ رمضان المبارک: تلاوتِ قرآن و دعا"
            AppLanguage.ENGLISH -> "Blessed Ramadan: Increase Quran & night prayers"
        }
        hijri.month == 12 && hijri.day == 9 -> when (lang) {
            AppLanguage.BANGLA -> "ইয়াওমে আরাফা (৯ জিলহজ): রোযা ও তাকবীরে তাশরীক"
            AppLanguage.URDU -> "یومِ عرفہ: نفلی روزہ اور تکبیراتِ تشریق"
            AppLanguage.ENGLISH -> "Day of Arafah: Fast & abundant Dua"
        }
        hijri.day in 13..15 -> when (lang) {
            AppLanguage.BANGLA -> "আইয়ামে বীয (${formatDigits(hijri.day, lang)} তারিখ): সুন্নাত রোযার দিন"
            AppLanguage.URDU -> "ایامِ بیض: مسنون نفلی روزے کا دن"
            AppLanguage.ENGLISH -> "Ayyam al-Beed (${hijri.day}th): Recommended Sunnah fast"
        }
        else -> null
    }

    /**
     * Converts a Gregorian Calendar date into an Islamic Hijri date using the
     * Kuwaiti astronomical/tabular algorithm (standard across South Asia).
     */
    fun fromGregorian(calendar: Calendar = Calendar.getInstance(), dayOffset: Int = 0): HijriDate {
        val cal = (calendar.clone() as Calendar).apply {
            if (dayOffset != 0) add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        val day = cal.get(Calendar.DAY_OF_MONTH).toDouble()
        val month = (cal.get(Calendar.MONTH) + 1).toDouble()
        val year = cal.get(Calendar.YEAR).toDouble()

        var m = month
        var y = year
        if (m < 3.0) {
            y -= 1.0
            m += 12.0
        }

        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        val jd = floor(365.25 * (y + 4716.0)) + floor(30.6001 * (m + 1.0)) + day + b - 1524.5

        val iEpoch = 1948439.5
        val shift = 8.01 / 60.0
        val z = jd - iEpoch
        val cyc = floor(z / 10631.0)
        var rem = z - 10631.0 * cyc
        val j = floor((rem - shift) / 354.36667)
        val iy = 30.0 * cyc + j
        rem -= floor(j * 354.36667 + shift)
        var im = floor((rem + 28.5001) / 29.5)
        if (im == 13.0) im = 12.0
        val id = (rem - floor(29.5001 * im - 29.0)).toInt().coerceIn(1, 30)

        return HijriDate(
            day = id,
            month = im.toInt().coerceIn(1, 12),
            year = (iy.toInt() + 1).coerceAtLeast(1)
        )
    }
}
