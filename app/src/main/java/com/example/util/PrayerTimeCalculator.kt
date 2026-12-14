package com.example.util

import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerCity(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameUr: String,
    val latitude: Double,
    val longitude: Double
) {
    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> nameBn
        AppLanguage.URDU -> nameUr
        AppLanguage.ENGLISH -> nameEn
    }
}

data class DailyPrayerTimes(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val zuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int,
    val qiblaDegrees: Double
) {
    val sehriEndMinutes: Int get() = (fajrMinutes - 3).coerceAtLeast(0)
    val iftarMinutes: Int get() = maghribMinutes

    // 3 Forbidden (Makruh Tahrimi) prayer intervals in Hanafi Fiqh:
    // 1. Sunrise to ~15 min after sunrise
    val sunriseForbiddenStart: Int get() = sunriseMinutes
    val sunriseForbiddenEnd: Int get() = (sunriseMinutes + 15).coerceAtMost(1439)
    // 2. Solar noon / Zawal (~10 min before Zuhr until Zuhr)
    val zawalForbiddenStart: Int get() = (zuhrMinutes - 10).coerceAtLeast(0)
    val zawalForbiddenEnd: Int get() = zuhrMinutes
    // 3. ~15 min before sunset until Maghrib
    val sunsetForbiddenStart: Int get() = (maghribMinutes - 15).coerceAtLeast(0)
    val sunsetForbiddenEnd: Int get() = maghribMinutes

    // Last Third of Night (Tahajjud recommended start):
    // Night spans from Maghrib to Fajr (next day)
    val tahajjudStartMinutes: Int
        get() {
            val nightLength = ((24 * 60 - maghribMinutes) + fajrMinutes).coerceAtLeast(240)
            val startFromMidnight = (maghribMinutes + (nightLength * 2) / 3) % (24 * 60)
            return startFromMidnight
        }

    fun isInForbiddenTime(nowCalendar: Calendar = Calendar.getInstance()): Boolean {
        val nowMins = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
        return (nowMins in sunriseForbiddenStart..sunriseForbiddenEnd) ||
            (nowMins in zawalForbiddenStart until zawalForbiddenEnd) ||
            (nowMins in sunsetForbiddenStart until sunsetForbiddenEnd)
    }

    fun nextWaqtInfo(nowCalendar: Calendar = Calendar.getInstance()): NextPrayerInfo {
        val nowMins = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
        val schedule = listOf(
            "fajr" to fajrMinutes,
            "zuhr" to zuhrMinutes,
            "asr" to asrMinutes,
            "maghrib" to maghribMinutes,
            "isha" to ishaMinutes
        )
        val upcoming = schedule.firstOrNull { it.second > nowMins }
        return if (upcoming != null) {
            NextPrayerInfo(
                waqtId = upcoming.first,
                targetMinutes = upcoming.second,
                remainingMinutes = upcoming.second - nowMins
            )
        } else {
            NextPrayerInfo(
                waqtId = "fajr",
                targetMinutes = fajrMinutes,
                remainingMinutes = (24 * 60 - nowMins) + fajrMinutes
            )
        }
    }

    fun activeWaqtId(nowCalendar: Calendar = Calendar.getInstance()): String {
        val nowMins = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
        return when {
            nowMins in fajrMinutes until sunriseMinutes -> "fajr"
            nowMins in zuhrMinutes until asrMinutes -> "zuhr"
            nowMins in asrMinutes until maghribMinutes -> "asr"
            nowMins in maghribMinutes until ishaMinutes -> "maghrib"
            nowMins >= ishaMinutes || nowMins < fajrMinutes -> "isha"
            else -> "fajr"
        }
    }
}

data class NextPrayerInfo(
    val waqtId: String,
    val targetMinutes: Int,
    val remainingMinutes: Int
)

/**
 * Pure offline astronomical Prayer Time & Qibla Bearing calculator
 * configured for Hanafi Asr (shadow factor = 2) and University of Islamic Sciences, Karachi (18°/18°).
 */
object PrayerTimeCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    val PRESET_CITIES: List<PrayerCity> = listOf(
        PrayerCity("dhaka", "ঢাকা, বাংলাদেশ", "Dhaka, Bangladesh", "ڈھاکہ، بنگلہ دیش", 23.8103, 90.4125),
        PrayerCity("chattogram", "চট্টগ্রাম, বাংলাদেশ", "Chattogram, Bangladesh", "چٹاگانگ، بنگلہ دیش", 22.3569, 91.7832),
        PrayerCity("sylhet", "সিলেট, বাংলাদেশ", "Sylhet, Bangladesh", "سلہٹ، بنگلہ دیش", 24.8949, 91.8687),
        PrayerCity("rajshahi", "রাজশাহী, বাংলাদেশ", "Rajshahi, Bangladesh", "راجشاہی، بنگلہ دیش", 24.3745, 88.6042),
        PrayerCity("khulna", "খুলনা, বাংলাদেশ", "Khulna, Bangladesh", "کھلنا، بنگلہ دیش", 22.8456, 89.5403),
        PrayerCity("barishal", "বরিশাল, বাংলাদেশ", "Barishal, Bangladesh", "باریشال، بنگلہ دیش", 22.7010, 90.3535),
        PrayerCity("rangpur", "রংপুর, বাংলাদেশ", "Rangpur, Bangladesh", "رنگپور، بنگلہ دیش", 25.7439, 89.2752),
        PrayerCity("mymensingh", "ময়মনসিংহ, বাংলাদেশ", "Mymensingh, Bangladesh", "میمن سنگھ، بنگلہ دیش", 24.7471, 90.4203),
        PrayerCity("kolkata", "কলকাতা, ভারত", "Kolkata, India", "کولکاتا، بھارت", 22.5726, 88.3639),
        PrayerCity("delhi", "দিল্লি, ভারত", "New Delhi, India", "نئی دہلی، بھارت", 28.6139, 77.2090),
        PrayerCity("mumbai", "মুম্বাই, ভারত", "Mumbai, India", "ممبئی، بھارت", 19.0760, 72.8777),
        PrayerCity("karachi", "করাচি, পাকিস্তান", "Karachi, Pakistan", "کراچی، پاکستان", 24.8607, 67.0011),
        PrayerCity("lahore", "লাহোর, পাকিস্তান", "Lahore, Pakistan", "لاہور، پاکستان", 31.5204, 74.3587),
        PrayerCity("makkah", "মক্কা মুকাররমা", "Makkah, Saudi Arabia", "مکہ مکرمہ", 21.4225, 39.8262),
        PrayerCity("madinah", "মদীনা মুনাওয়ারা", "Madinah, Saudi Arabia", "مدینہ منورہ", 24.4672, 39.6112),
        PrayerCity("dubai", "দুবাই, ইউএই", "Dubai, UAE", "دبئی، یو اے ای", 25.2048, 55.2708),
        PrayerCity("london", "লন্ডন, যুক্তরাজ্য", "London, UK", "لندن، برطانیہ", 51.5072, -0.1276),
        PrayerCity("new_york", "নিউ ইয়র্ক, যুক্তরাষ্ট্র", "New York, USA", "نیویارک، امریکہ", 40.7128, -74.0060)
    )

    fun cityById(id: String): PrayerCity =
        PRESET_CITIES.firstOrNull { it.id == id } ?: PRESET_CITIES.first()

    /**
     * Computes true great-circle compass bearing (degrees clockwise from True North, 0..360)
     * from any Earth coordinate to the Holy Kaaba in Makkah.
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLon = Math.toRadians(KAABA_LNG - longitude)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    /**
     * Calculates prayer times in minutes since local midnight for the given coordinate and date.
     */
    fun calculate(
        latitude: Double,
        longitude: Double,
        calendar: Calendar = Calendar.getInstance(),
        fajrAngle: Double = 18.0,
        ishaAngle: Double = 18.0,
        hanafiAsr: Boolean = true
    ): DailyPrayerTimes {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val tzHours = TimeZone.getDefault().getOffset(calendar.timeInMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = datan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = dasin(dsin(e) * dsin(l))

        val noon = fixHour(12.0 + tzHours - longitude / 15.0 - eqt)

        val sunriseDiff = sunAngleTimeDiff(0.833, latitude, decl)
        val fajrDiff = sunAngleTimeDiff(fajrAngle, latitude, decl)
        val ishaDiff = sunAngleTimeDiff(ishaAngle, latitude, decl)

        val shadowFactor = if (hanafiAsr) 2.0 else 1.0
        val asrAngle = -darccot(shadowFactor + dtan(abs(latitude - decl)))
        val asrDiff = sunAngleTimeDiff(asrAngle, latitude, decl)

        val fajrHours = noon - fajrDiff
        val sunriseHours = noon - sunriseDiff
        val zuhrHours = noon + (2.0 / 60.0) // +2 min safety margin after zenith
        val asrHours = noon + asrDiff
        val maghribHours = noon + sunriseDiff + (2.0 / 60.0)
        val ishaHours = noon + ishaDiff

        return DailyPrayerTimes(
            fajrMinutes = hoursToMinutes(fajrHours),
            sunriseMinutes = hoursToMinutes(sunriseHours),
            zuhrMinutes = hoursToMinutes(zuhrHours),
            asrMinutes = hoursToMinutes(asrHours),
            maghribMinutes = hoursToMinutes(maghribHours),
            ishaMinutes = hoursToMinutes(ishaHours),
            qiblaDegrees = calculateQiblaBearing(latitude, longitude)
        )
    }

    fun formatMinutes12Hour(totalMinutes: Int, lang: AppLanguage): String {
        val wrapped = ((totalMinutes % 1440) + 1440) % 1440
        val h24 = wrapped / 60
        val min = wrapped % 60
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val period = when (lang) {
            AppLanguage.BANGLA -> when {
                h24 < 5 -> "রাত"
                h24 < 12 -> "ভোর/সকাল"
                h24 < 16 -> "দুপুর"
                h24 < 18 -> "বিকেল"
                h24 < 20 -> "সন্ধ্যা"
                else -> "রাত"
            }.let { if (h24 < 12) "AM" else "PM" }
            AppLanguage.URDU -> if (h24 < 12) "صبح" else "شام"
            AppLanguage.ENGLISH -> if (h24 < 12) "AM" else "PM"
        }
        val mm = min.toString().padStart(2, '0')
        return "${formatDigits(h12.toString(), lang)}:${formatDigits(mm, lang)} $period"
    }

    fun formatCountdown(remainingMinutes: Int, lang: AppLanguage): String {
        val safe = remainingMinutes.coerceAtLeast(1)
        val h = safe / 60
        val m = safe % 60
        return when (lang) {
            AppLanguage.BANGLA -> if (h > 0) "${formatDigits(h, lang)} ঘণ্টা ${formatDigits(m, lang)} মি." else "${formatDigits(m, lang)} মিনিট"
            AppLanguage.URDU -> if (h > 0) "${formatDigits(h, lang)} گھنٹہ ${formatDigits(m, lang)} منٹ" else "${formatDigits(m, lang)} منٹ"
            AppLanguage.ENGLISH -> if (h > 0) "${h}h ${m}m" else "${m}m"
        }
    }

    private fun hoursToMinutes(hours: Double): Int {
        val fixed = fixHour(hours)
        return (fixed * 60.0).toInt().coerceIn(0, 1439)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunAngleTimeDiff(angle: Double, lat: Double, decl: Double): Double {
        val numerator = -dsin(angle) - dsin(lat) * dsin(decl)
        val denominator = dcos(lat) * dcos(decl)
        val ratio = (numerator / denominator).coerceIn(-1.0, 1.0)
        return dacos(ratio) / 15.0
    }

    private fun dsin(d: Double) = sin(d * PI / 180.0)
    private fun dcos(d: Double) = cos(d * PI / 180.0)
    private fun dtan(d: Double) = tan(d * PI / 180.0)
    private fun dasin(x: Double) = asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun dacos(x: Double) = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun datan2(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun darccot(x: Double) = atan(1.0 / x) * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(h: Double): Double {
        val res = h - 24.0 * floor(h / 24.0)
        return if (res < 0) res + 24.0 else res
    }
}
