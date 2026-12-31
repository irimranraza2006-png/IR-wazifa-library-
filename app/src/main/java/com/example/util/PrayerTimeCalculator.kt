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
    val longitude: Double,
    val region: String = "WORLD"
) {
    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> nameBn
        AppLanguage.URDU -> nameUr
        AppLanguage.ENGLISH -> nameEn
    }

    fun secondaryLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> nameEn
        AppLanguage.URDU -> nameEn
        AppLanguage.ENGLISH -> nameBn
    }

    fun matchesQuery(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return nameBn.lowercase().contains(q) ||
            nameEn.lowercase().contains(q) ||
            nameUr.lowercase().contains(q) ||
            id.lowercase().contains(q)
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

    fun isInForbiddenTime(nowCalendar: Calendar = Calendar.getInstance()): Boolean =
        activeForbiddenWindow(nowCalendar) != null

    fun activeForbiddenWindow(nowCalendar: Calendar = Calendar.getInstance()): ActiveForbiddenWindow? {
        val nowMins = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
        return when {
            nowMins in sunriseForbiddenStart..sunriseForbiddenEnd -> ActiveForbiddenWindow(
                type = ForbiddenTimeType.SUNRISE,
                startMinutes = sunriseForbiddenStart,
                endMinutes = sunriseForbiddenEnd,
                remainingMinutes = (sunriseForbiddenEnd - nowMins).coerceAtLeast(1)
            )
            nowMins in zawalForbiddenStart until zawalForbiddenEnd -> ActiveForbiddenWindow(
                type = ForbiddenTimeType.ZAWAL,
                startMinutes = zawalForbiddenStart,
                endMinutes = zawalForbiddenEnd,
                remainingMinutes = (zawalForbiddenEnd - nowMins).coerceAtLeast(1)
            )
            nowMins in sunsetForbiddenStart until sunsetForbiddenEnd -> ActiveForbiddenWindow(
                type = ForbiddenTimeType.SUNSET,
                startMinutes = sunsetForbiddenStart,
                endMinutes = sunsetForbiddenEnd,
                remainingMinutes = (sunsetForbiddenEnd - nowMins).coerceAtLeast(1)
            )
            else -> null
        }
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
            nowMins in sunriseMinutes until zuhrMinutes -> "sunrise"
            nowMins in zuhrMinutes until asrMinutes -> "zuhr"
            nowMins in asrMinutes until maghribMinutes -> "asr"
            nowMins in maghribMinutes until ishaMinutes -> "maghrib"
            nowMins >= ishaMinutes || nowMins < fajrMinutes -> "isha"
            else -> "sunrise"
        }
    }

    fun activeWaqtRemainingInfo(nowCalendar: Calendar = Calendar.getInstance()): ActiveWaqtRemainingInfo {
        val nowMins = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
        return when {
            nowMins in fajrMinutes until sunriseMinutes -> ActiveWaqtRemainingInfo(
                waqtId = "fajr",
                startsAtMinutes = fajrMinutes,
                endsAtMinutes = sunriseMinutes,
                remainingMinutes = (sunriseMinutes - nowMins).coerceAtLeast(1)
            )
            nowMins in sunriseMinutes until zuhrMinutes -> ActiveWaqtRemainingInfo(
                waqtId = "sunrise",
                startsAtMinutes = sunriseMinutes,
                endsAtMinutes = zuhrMinutes,
                remainingMinutes = (zuhrMinutes - nowMins).coerceAtLeast(1)
            )
            nowMins in zuhrMinutes until asrMinutes -> ActiveWaqtRemainingInfo(
                waqtId = "zuhr",
                startsAtMinutes = zuhrMinutes,
                endsAtMinutes = asrMinutes,
                remainingMinutes = (asrMinutes - nowMins).coerceAtLeast(1)
            )
            nowMins in asrMinutes until maghribMinutes -> ActiveWaqtRemainingInfo(
                waqtId = "asr",
                startsAtMinutes = asrMinutes,
                endsAtMinutes = maghribMinutes,
                remainingMinutes = (maghribMinutes - nowMins).coerceAtLeast(1)
            )
            nowMins in maghribMinutes until ishaMinutes -> ActiveWaqtRemainingInfo(
                waqtId = "maghrib",
                startsAtMinutes = maghribMinutes,
                endsAtMinutes = ishaMinutes,
                remainingMinutes = (ishaMinutes - nowMins).coerceAtLeast(1)
            )
            nowMins >= ishaMinutes -> {
                val rem = (24 * 60 - nowMins) + fajrMinutes
                ActiveWaqtRemainingInfo(
                    waqtId = "isha",
                    startsAtMinutes = ishaMinutes,
                    endsAtMinutes = fajrMinutes,
                    remainingMinutes = rem.coerceAtLeast(1)
                )
            }
            else -> ActiveWaqtRemainingInfo(
                waqtId = "isha",
                startsAtMinutes = ishaMinutes,
                endsAtMinutes = fajrMinutes,
                remainingMinutes = (fajrMinutes - nowMins).coerceAtLeast(1)
            )
        }
    }

    fun nextWaqtRemainingSeconds(nowCalendar: Calendar = Calendar.getInstance()): Pair<NextPrayerInfo, Int> {
        val next = nextWaqtInfo(nowCalendar)
        val nowSecOfDay = nowCalendar.get(Calendar.HOUR_OF_DAY) * 3600 +
            nowCalendar.get(Calendar.MINUTE) * 60 +
            nowCalendar.get(Calendar.SECOND)
        val targetSec = next.targetMinutes * 60
        val diffSec = if (targetSec > nowSecOfDay) {
            targetSec - nowSecOfDay
        } else {
            (24 * 3600 - nowSecOfDay) + targetSec
        }.coerceAtLeast(1)
        return next to diffSec
    }

    /**
     * Resolves whether a daily waqt amal card should be ACTIVE (enabled), UPCOMING, or ENDED:
     * - Fajr: Fajr start -> Sunrise (ends at sunrise)
     * - Zuhr: Zuhr start -> Asr start
     * - Asr: Asr start -> Maghrib start
     * - Maghrib: Maghrib start -> Isha start
     * - Isha: Isha start (including past midnight) -> Fajr start
     * - Juma: Friday Zuhr window
     * - Anytime: always ACTIVE
     */
    fun waqtWindowStatus(
        waqtId: String,
        nowCalendar: Calendar = Calendar.getInstance()
    ): WaqtWindowStatus {
        val nowMins = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
        val isFridayNow = nowCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
        return when (waqtId.lowercase()) {
            "fajr" -> when {
                nowMins in fajrMinutes until zuhrMinutes -> WaqtWindowStatus.ACTIVE
                nowMins < fajrMinutes -> WaqtWindowStatus.UPCOMING
                else -> WaqtWindowStatus.ENDED
            }
            "zuhr" -> when {
                nowMins in zuhrMinutes until asrMinutes -> WaqtWindowStatus.ACTIVE
                nowMins < zuhrMinutes -> WaqtWindowStatus.UPCOMING
                else -> WaqtWindowStatus.ENDED
            }
            "juma" -> when {
                !isFridayNow -> WaqtWindowStatus.UPCOMING
                nowMins in zuhrMinutes until asrMinutes -> WaqtWindowStatus.ACTIVE
                nowMins < zuhrMinutes -> WaqtWindowStatus.UPCOMING
                else -> WaqtWindowStatus.ENDED
            }
            "asr" -> when {
                nowMins in asrMinutes until maghribMinutes -> WaqtWindowStatus.ACTIVE
                nowMins < asrMinutes -> WaqtWindowStatus.UPCOMING
                else -> WaqtWindowStatus.ENDED
            }
            "maghrib" -> when {
                nowMins in maghribMinutes until ishaMinutes -> WaqtWindowStatus.ACTIVE
                nowMins < maghribMinutes -> WaqtWindowStatus.UPCOMING
                else -> WaqtWindowStatus.ENDED
            }
            "isha" -> if (nowMins >= ishaMinutes || nowMins < fajrMinutes) {
                WaqtWindowStatus.ACTIVE
            } else {
                WaqtWindowStatus.UPCOMING
            }
            else -> WaqtWindowStatus.ACTIVE
        }
    }

    fun isWaqtCardActive(
        waqtId: String,
        nowCalendar: Calendar = Calendar.getInstance()
    ): Boolean = waqtWindowStatus(waqtId, nowCalendar) == WaqtWindowStatus.ACTIVE
}

enum class WaqtWindowStatus {
    ACTIVE,
    UPCOMING,
    ENDED
}

data class ActiveWaqtRemainingInfo(
    val waqtId: String,
    val endsAtMinutes: Int,
    val remainingMinutes: Int,
    val startsAtMinutes: Int = 0
)

data class NextPrayerInfo(
    val waqtId: String,
    val targetMinutes: Int,
    val remainingMinutes: Int
)

enum class ForbiddenTimeType {
    SUNRISE,
    ZAWAL,
    SUNSET
}

data class ActiveForbiddenWindow(
    val type: ForbiddenTimeType,
    val startMinutes: Int,
    val endMinutes: Int,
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
        // Bangladesh — All 8 Divisions + Major Districts
        PrayerCity("dhaka", "ঢাকা, বাংলাদেশ", "Dhaka, Bangladesh", "ڈھاکہ، بنگلہ دیش", 23.8103, 90.4125, "BD"),
        PrayerCity("chattogram", "চট্টগ্রাম, বাংলাদেশ", "Chattogram, Bangladesh", "چٹاگانگ، بنگلہ دیش", 22.3569, 91.7832, "BD"),
        PrayerCity("sylhet", "সিলেট, বাংলাদেশ", "Sylhet, Bangladesh", "سلہٹ، بنگلہ دیش", 24.8949, 91.8687, "BD"),
        PrayerCity("rajshahi", "রাজশাহী, বাংলাদেশ", "Rajshahi, Bangladesh", "راجشاہی، بنگلہ دیش", 24.3745, 88.6042, "BD"),
        PrayerCity("khulna", "খুলনা, বাংলাদেশ", "Khulna, Bangladesh", "کھلنا، بنگلہ دیش", 22.8456, 89.5403, "BD"),
        PrayerCity("barishal", "বরিশাল, বাংলাদেশ", "Barishal, Bangladesh", "باریشال، بنگلہ دیش", 22.7010, 90.3535, "BD"),
        PrayerCity("rangpur", "রংপুর, বাংলাদেশ", "Rangpur, Bangladesh", "رنگپور، بنگلہ دیش", 25.7439, 89.2752, "BD"),
        PrayerCity("mymensingh", "ময়মনসিংহ, বাংলাদেশ", "Mymensingh, Bangladesh", "میمن سنگھ، بنگلہ دیش", 24.7471, 90.4203, "BD"),
        PrayerCity("cumilla", "কুমিল্লা, বাংলাদেশ", "Cumilla, Bangladesh", "کمیلہ، بنگلہ دیش", 23.4607, 91.1809, "BD"),
        PrayerCity("bogura", "বগুড়া, বাংলাদেশ", "Bogura, Bangladesh", "بوگورہ، بنگلہ دیش", 24.8465, 89.3773, "BD"),
        PrayerCity("narayanganj", "নারায়ণগঞ্জ, বাংলাদেশ", "Narayanganj, Bangladesh", "نارائن گنج، بنگلہ دیش", 23.6238, 90.5000, "BD"),
        PrayerCity("gazipur", "গাজীপুর, বাংলাদেশ", "Gazipur, Bangladesh", "غازی پور، بنگلہ دیش", 23.9999, 90.4203, "BD"),
        PrayerCity("coxs_bazar", "কক্সবাজার, বাংলাদেশ", "Cox's Bazar, Bangladesh", "کاکس بازار، بنگلہ دیش", 21.4272, 92.0058, "BD"),
        PrayerCity("jashore", "যশোর, বাংলাদেশ", "Jashore, Bangladesh", "جیسور، بنگلہ دیش", 23.1664, 89.2081, "BD"),
        PrayerCity("dinajpur", "দিনাজপুর, বাংলাদেশ", "Dinajpur, Bangladesh", "دیناج پور، بنگلہ دیش", 25.6279, 88.6332, "BD"),
        PrayerCity("kushtia", "কুষ্টিয়া, বাংলাদেশ", "Kushtia, Bangladesh", "کشتیا، بنگلہ دیش", 23.9013, 89.1205, "BD"),
        PrayerCity("pabna", "পাবনা, বাংলাদেশ", "Pabna, Bangladesh", "پبنہ، بنگلہ دیش", 24.0064, 89.2372, "BD"),
        PrayerCity("tangail", "টাঙ্গাইল, বাংলাদেশ", "Tangail, Bangladesh", "ٹانگائل، بنگلہ دیش", 24.2513, 89.9167, "BD"),
        PrayerCity("noakhali", "নোয়াখালী, বাংলাদেশ", "Noakhali, Bangladesh", "نواکھالی، بنگلہ دیش", 22.8696, 91.0994, "BD"),
        PrayerCity("faridpur", "ফরিদপুর, বাংলাদেশ", "Faridpur, Bangladesh", "فرید پور، بنگلہ دیش", 23.6071, 89.8429, "BD"),
        PrayerCity("brahmanbaria", "ব্রাহ্মণবাড়িয়া, বাংলাদেশ", "Brahmanbaria, Bangladesh", "برہمن باڑیہ، بنگلہ دیش", 23.9571, 91.1119, "BD"),
        PrayerCity("satkhira", "সাতক্ষীরা, বাংলাদেশ", "Satkhira, Bangladesh", "ساتکھیرا، بنگلہ دیش", 22.7185, 89.0705, "BD"),
        // India
        PrayerCity("kolkata", "কলকাতা, ভারত", "Kolkata, India", "کولکاتا، بھارت", 22.5726, 88.3639, "IN"),
        PrayerCity("murshidabad", "মুর্শিদাবাদ, ভারত", "Murshidabad, India", "مرشد آباد، بھارت", 24.1759, 88.2802, "IN"),
        PrayerCity("malda", "মালদা, ভারত", "Malda, India", "مالدہ، بھارت", 25.0108, 88.1411, "IN"),
        PrayerCity("bareilly", "বেরেলী শরীফ, ভারত", "Bareilly Sharif, India", "بریلی شریف، بھارت", 28.3670, 79.4304, "IN"),
        PrayerCity("ajmer", "আজমীর শরীফ, ভারত", "Ajmer Sharif, India", "اجمیر شریف، بھارت", 26.4499, 74.6399, "IN"),
        PrayerCity("delhi", "দিল্লি, ভারত", "New Delhi, India", "نئی دہلی، بھارت", 28.6139, 77.2090, "IN"),
        PrayerCity("mumbai", "মুম্বাই, ভারত", "Mumbai, India", "ممبئی، بھارت", 19.0760, 72.8777, "IN"),
        PrayerCity("hyderabad_in", "হায়দরাবাদ, ভারত", "Hyderabad, India", "حیدرآباد، بھارت", 17.3850, 78.4867, "IN"),
        // Pakistan
        PrayerCity("karachi", "করাচি, পাকিস্তান", "Karachi, Pakistan", "کراچی، پاکستان", 24.8607, 67.0011, "PK"),
        PrayerCity("lahore", "লাহোর, পাকিস্তান", "Lahore, Pakistan", "لاہور، پاکستان", 31.5204, 74.3587, "PK"),
        PrayerCity("islamabad", "ইসলামাবাদ, পাকিস্তান", "Islamabad, Pakistan", "اسلام آباد، پاکستان", 33.6844, 73.0479, "PK"),
        PrayerCity("multan", "মুলতান, পাকিস্তান", "Multan, Pakistan", "ملتان، پاکستان", 30.1575, 71.5249, "PK"),
        // Haramain & World
        PrayerCity("makkah", "মক্কা মুকাররমা", "Makkah, Saudi Arabia", "مکہ مکرمہ", 21.4225, 39.8262, "WORLD"),
        PrayerCity("madinah", "মদীনা মুনাওয়ারা", "Madinah, Saudi Arabia", "مدینہ منورہ", 24.4672, 39.6112, "WORLD"),
        PrayerCity("riyadh", "রিয়াদ, সৌদি আরব", "Riyadh, Saudi Arabia", "ریاض، سعودی عرب", 24.7136, 46.6753, "WORLD"),
        PrayerCity("jeddah", "জেদ্দা, সৌদি আরব", "Jeddah, Saudi Arabia", "جدہ، سعودی عرب", 21.4858, 39.1925, "WORLD"),
        PrayerCity("dubai", "দুবাই, ইউএই", "Dubai, UAE", "دبئی، یو اے ای", 25.2048, 55.2708, "WORLD"),
        PrayerCity("doha", "দোহা, কাতার", "Doha, Qatar", "دوحہ، قطر", 25.2854, 51.5310, "WORLD"),
        PrayerCity("london", "লন্ডন, যুক্তরাজ্য", "London, UK", "لندن، برطانیہ", 51.5072, -0.1276, "WORLD"),
        PrayerCity("new_york", "নিউ ইয়র্ক, যুক্তরাষ্ট্র", "New York, USA", "نیویارک، امریکہ", 40.7128, -74.0060, "WORLD")
    )

    fun cityById(id: String): PrayerCity =
        PRESET_CITIES.firstOrNull { it.id == id } ?: PRESET_CITIES.first()

    /**
     * Finds the closest preset city to the given GPS coordinates using spherical distance.
     */
    fun findNearestCity(latitude: Double, longitude: Double): PrayerCity {
        val lat1 = Math.toRadians(latitude)
        val lon1 = Math.toRadians(longitude)
        return PRESET_CITIES.minByOrNull { city ->
            val lat2 = Math.toRadians(city.latitude)
            val lon2 = Math.toRadians(city.longitude)
            val dLat = lat2 - lat1
            val dLon = lon2 - lon1
            val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
                cos(lat1) * cos(lat2) * sin(dLon / 2.0) * sin(dLon / 2.0)
            2.0 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt((1.0 - a).coerceAtLeast(0.0)))
        } ?: PRESET_CITIES.first()
    }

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
     * Computes great-circle distance in kilometers from the user's coordinate to the Holy Kaaba.
     */
    fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Double {
        val earthRadiusKm = 6371.0
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(KAABA_LNG - longitude)
        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(lat1) * cos(lat2) * sin(dLon / 2.0) * sin(dLon / 2.0)
        val c = 2.0 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt((1.0 - a).coerceAtLeast(0.0)))
        return earthRadiusKm * c
    }

    fun bearingCardinalLabel(bearingDegrees: Double, lang: AppLanguage): String {
        val deg = ((bearingDegrees % 360.0) + 360.0) % 360.0
        val idx = (((deg + 22.5) / 45.0).toInt()) % 8
        return when (lang) {
            AppLanguage.BANGLA -> listOf("উত্তর", "উত্তর-পূর্ব", "পূর্ব", "দক্ষিণ-পূর্ব", "দক্ষিণ", "দক্ষিণ-পশ্চিম", "পশ্চিম", "উত্তর-পশ্চিম")[idx]
            AppLanguage.URDU -> listOf("شمال", "شمال مشرق", "مشرق", "جنوب مشرق", "جنوب", "جنوب مغرب", "مغرب", "شمال مغرب")[idx]
            AppLanguage.ENGLISH -> listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")[idx]
        }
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

    fun encodePlusCode(latitude: Double, longitude: Double): String {
        val alphabet = "23456789CFGHJMPQRVWX"
        val lat = (latitude.coerceIn(-90.0, 90.0) + 90.0).let { if (it >= 180.0) 179.999999 else it }
        var lng = ((longitude + 180.0) % 360.0).let { if (it < 0.0) it + 360.0 else it }
        var latVal = (floor(lat * 8000.0)).toLong()
        var lngVal = (floor(lng * 8000.0)).toLong()
        val code = CharArray(11)
        val pairOrder = intArrayOf(9, 7, 5, 3, 1)
        for (idx in pairOrder) {
            val lDigit = (lngVal % 20L).toInt()
            val aDigit = (latVal % 20L).toInt()
            code[idx] = alphabet[aDigit]
            code[idx + 1] = alphabet[lDigit]
            latVal /= 20L
            lngVal /= 20L
        }
        return "${code[0]}${code[1]}${code[2]}${code[3]}${code[4]}${code[5]}${code[6]}${code[7]}+${code[8]}${code[9]}"
    }

    fun formatGmtOffsetLabel(lang: AppLanguage): String {
        val tz = java.util.TimeZone.getDefault()
        val offsetMins = tz.getOffset(System.currentTimeMillis()) / 60_000
        val sign = if (offsetMins >= 0) "+" else "-"
        val absMins = kotlin.math.abs(offsetMins)
        val h = absMins / 60
        val m = absMins % 60
        val raw = if (m == 0) "GMT $sign$h" else "GMT $sign$h:${m.toString().padStart(2, '0')}"
        return raw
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
