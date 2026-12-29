package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class PrayerFardStatus(val key: String, val labelBn: String, val labelUr: String, val labelEn: String) {
    PENDING("pending", "এখনো বাকি", "باقی ہے", "Pending"),
    PRAYED("prayed", "আদায় হয়েছে", "ادا ہو گئی", "Prayed"),
    MISSED("missed", "মিসড", "فوت شدہ", "Missed"),
    QAZA_CONFIRMED("qaza_confirmed", "কাজা আদায় নিশ্চিত", "قضا ادا تصدیق شدہ", "Qaza Completed");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> labelUr
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BANGLA -> labelBn
    }

    fun shortBadgeLabel(lang: AppLanguage): String = when (this) {
        PENDING -> when (lang) {
            AppLanguage.URDU -> "باقی"
            AppLanguage.ENGLISH -> "Pending"
            AppLanguage.BANGLA -> "বাকি"
        }
        PRAYED -> when (lang) {
            AppLanguage.URDU -> "ادا"
            AppLanguage.ENGLISH -> "Done"
            AppLanguage.BANGLA -> "আদায়"
        }
        MISSED -> when (lang) {
            AppLanguage.URDU -> "فوت شدہ"
            AppLanguage.ENGLISH -> "Missed"
            AppLanguage.BANGLA -> "মিসড"
        }
        QAZA_CONFIRMED -> when (lang) {
            AppLanguage.URDU -> "قضا ادا"
            AppLanguage.ENGLISH -> "Qaza Done"
            AppLanguage.BANGLA -> "কাজা আদায়"
        }
    }

    companion object {
        fun fromKey(key: String?): PrayerFardStatus =
            entries.firstOrNull { it.key == key } ?: PENDING
    }
}

enum class HadithTranslationLanguage(val code: String, val labelBn: String, val labelUr: String, val labelEn: String = "English") {
    BANGLA("bn", "বাংলা", "اردو / بنگلہ", "Bangla"),
    URDU("ur", "উর্দু", "اردو", "Urdu"),
    ENGLISH("en", "ইংরেজি", "انگریزی", "English");

    companion object {
        fun fromCode(code: String?): HadithTranslationLanguage = when (code) {
            "ur" -> URDU
            "en" -> ENGLISH
            else -> BANGLA
        }
    }
}

enum class NamazReportView(val key: String, val labelBn: String, val labelUr: String, val labelEn: String) {
    DAILY("daily", "আজকের রিপোর্ট", "آج کی رپورٹ", "Daily"),
    WEEKLY("weekly", "সাপ্তাহিক রিপোর্ট", "ہفتہ وار رپورٹ", "Weekly"),
    MONTHLY("monthly", "মাসিক রিপোর্ট", "ماہانہ رپورٹ", "Monthly");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> labelUr
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BANGLA -> labelBn
    }

    fun tabLabel(lang: AppLanguage): String = when (this) {
        DAILY -> when (lang) {
            AppLanguage.URDU -> "روزانہ"
            AppLanguage.ENGLISH -> "Daily"
            AppLanguage.BANGLA -> "দৈনিক"
        }
        WEEKLY -> when (lang) {
            AppLanguage.URDU -> "ہفتہ وار"
            AppLanguage.ENGLISH -> "Weekly"
            AppLanguage.BANGLA -> "সাপ্তাহিক"
        }
        MONTHLY -> when (lang) {
            AppLanguage.URDU -> "ماہانہ"
            AppLanguage.ENGLISH -> "Monthly"
            AppLanguage.BANGLA -> "মাসিক"
        }
    }

    companion object {
        fun fromKey(key: String?): NamazReportView =
            entries.firstOrNull { it.key == key } ?: DAILY
    }
}

data class SunnahUnitSpec(
    val id: String,
    val labelBn: String,
    val rakats: Int,
    val isMuakkadah: Boolean,
    val timingNoteBn: String
)

data class WaqtHanafiSpec(
    val waqtId: String,
    val labelBn: String,
    val fardRakats: Int,
    val sunnahMuakkadahRakats: Int,
    val sunnahGhairMuakkadahRakats: Int,
    val hasWitrWajib: Boolean = false,
    val witrRakats: Int = 0,
    val sunnahUnits: List<SunnahUnitSpec>,
    val noteBn: String = ""
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> when (waqtId) {
            "fajr" -> "فجر"
            "zuhr" -> "ظہر"
            "asr" -> "عصر"
            "maghrib" -> "مغرب"
            "isha" -> "عشاء"
            "juma" -> "جمعہ"
            else -> labelBn
        }
        AppLanguage.ENGLISH -> when (waqtId) {
            "fajr" -> "Fajr"
            "zuhr" -> "Zuhr"
            "asr" -> "Asr"
            "maghrib" -> "Maghrib"
            "isha" -> "Isha"
            "juma" -> "Jumu'ah"
            else -> labelBn
        }
        AppLanguage.BANGLA -> labelBn
    }

    fun note(lang: AppLanguage): String = when (waqtId) {
        "isha" -> when (lang) {
            AppLanguage.URDU -> "حنفی فقہ کے مطابق 3 رکعت وتر واجب ہیں — فرض یا نفل سے الگ شمار ہوتا ہے۔"
            AppLanguage.ENGLISH -> "Under Hanafi fiqh, 3 rakats of Witr are Wajib — tracked separately from Fard and Nafl."
            AppLanguage.BANGLA -> noteBn
        }
        "juma" -> when (lang) {
            AppLanguage.URDU -> "بعد کی اضافی 2 رکعت سنت/نفل کے متعلق فقہی تفصیل مستند عالمِ دین سے معلوم کریں۔"
            AppLanguage.ENGLISH -> "For the additional 2 rakats after Jumu'ah, consult a qualified Hanafi scholar."
            AppLanguage.BANGLA -> noteBn
        }
        else -> noteBn
    }
}

object HanafiPrayerSpecs {
    val DAILY_WAQT_IDS = listOf("fajr", "zuhr", "asr", "maghrib", "isha")
    val QAZA_WAQT_IDS = listOf("fajr", "zuhr", "asr", "maghrib", "isha", "witr")

    val FAJR = WaqtHanafiSpec(
        waqtId = "fajr",
        labelBn = "ফজর",
        fardRakats = 2,
        sunnahMuakkadahRakats = 2,
        sunnahGhairMuakkadahRakats = 0,
        sunnahUnits = listOf(
            SunnahUnitSpec("fajr_sm_pre", "ফজরের সুন্নতে মুয়াক্কাদা (ফরজের আগে)", 2, true, "ফরজের পূর্বে")
        )
    )

    val ZUHR = WaqtHanafiSpec(
        waqtId = "zuhr",
        labelBn = "যোহর",
        fardRakats = 4,
        sunnahMuakkadahRakats = 6,
        sunnahGhairMuakkadahRakats = 0,
        sunnahUnits = listOf(
            SunnahUnitSpec("zuhr_sm_pre", "সুন্নতে মুয়াক্কাদা (ফরজের আগে)", 4, true, "ফরজের পূর্বে"),
            SunnahUnitSpec("zuhr_sm_post", "সুন্নতে মুয়াক্কাদা (ফরজের পরে)", 2, true, "ফরজের পরে")
        )
    )

    val ASR = WaqtHanafiSpec(
        waqtId = "asr",
        labelBn = "আসর",
        fardRakats = 4,
        sunnahMuakkadahRakats = 0,
        sunnahGhairMuakkadahRakats = 4,
        sunnahUnits = listOf(
            SunnahUnitSpec("asr_sgm_pre", "সুন্নতে গায়রে মুয়াক্কাদা (ফরজের আগে)", 4, false, "ফরজের পূর্বে")
        )
    )

    val MAGHRIB = WaqtHanafiSpec(
        waqtId = "maghrib",
        labelBn = "মাগরিব",
        fardRakats = 3,
        sunnahMuakkadahRakats = 2,
        sunnahGhairMuakkadahRakats = 0,
        sunnahUnits = listOf(
            SunnahUnitSpec("maghrib_sm_post", "সুন্নতে মুয়াক্কাদা (ফরজের পরে)", 2, true, "ফরজের পরে")
        )
    )

    val ISHA = WaqtHanafiSpec(
        waqtId = "isha",
        labelBn = "এশা",
        fardRakats = 4,
        sunnahMuakkadahRakats = 2,
        sunnahGhairMuakkadahRakats = 4,
        hasWitrWajib = true,
        witrRakats = 3,
        sunnahUnits = listOf(
            SunnahUnitSpec("isha_sgm_pre", "সুন্নতে গায়রে মুয়াক্কাদা (ফরজের আগে)", 4, false, "ফরজের পূর্বে"),
            SunnahUnitSpec("isha_sm_post", "সুন্নতে মুয়াক্কাদা (ফরজের পরে)", 2, true, "ফরজের পরে")
        ),
        noteBn = "হানাফি ফিকহ অনুযায়ী ৩ রাকাত বিতর ওয়াজিব — ফরজ বা নফল থেকে পৃথকভাবে হিসাব রাখা হয়।"
    )

    val JUMA = WaqtHanafiSpec(
        waqtId = "juma",
        labelBn = "জুমা",
        fardRakats = 2,
        sunnahMuakkadahRakats = 8,
        sunnahGhairMuakkadahRakats = 0,
        sunnahUnits = listOf(
            SunnahUnitSpec("juma_sm_pre", "জুমার সুন্নতে মুয়াক্কাদা (খুতবার আগে)", 4, true, "ফরজের পূর্বে"),
            SunnahUnitSpec("juma_sm_post", "জুমার সুন্নতে মুয়াক্কাদা (ফরজের পরে)", 4, true, "ফরজের পরে")
        ),
        noteBn = "পরবর্তী অতিরিক্ত ২ রাকাত সুন্নত/নফল সংক্রান্ত বর্ণনায় ফিকহি বিস্তারিত আলেমের পরামর্শে দেখুন।"
    )

    val ALL: Map<String, WaqtHanafiSpec> = mapOf(
        "fajr" to FAJR,
        "zuhr" to ZUHR,
        "asr" to ASR,
        "maghrib" to MAGHRIB,
        "isha" to ISHA,
        "juma" to JUMA
    )

    fun specFor(waqtId: String): WaqtHanafiSpec = ALL[waqtId] ?: FAJR

    fun dailyPlannedFardCount(): Int = DAILY_WAQT_IDS.size
    fun dailyPlannedFardRakats(): Int = DAILY_WAQT_IDS.sumOf { specFor(it).fardRakats } // 2+4+4+3+4 = 17
    fun dailyPlannedSunnahMuakkadahRakats(): Int = DAILY_WAQT_IDS.sumOf { specFor(it).sunnahMuakkadahRakats } // 2+6+0+2+2 = 12
    fun dailyPlannedSunnahGhairMuakkadahRakats(): Int = DAILY_WAQT_IDS.sumOf { specFor(it).sunnahGhairMuakkadahRakats } // 0+0+4+0+4 = 8
    fun dailyPlannedWitrRakats(): Int = ISHA.witrRakats // 3

    fun qazaLabelBn(waqtId: String): String = when (waqtId) {
        "fajr" -> "ফজর (২ রাকাত ফরজ)"
        "zuhr" -> "যোহর (৪ রাকাত ফরজ)"
        "asr" -> "আসর (৪ রাকাত ফরজ)"
        "maghrib" -> "মাগরিব (৩ রাকাত ফরজ)"
        "isha" -> "এশা (৪ রাকাত ফরজ)"
        "witr" -> "হানাফি বিতর (৩ রাকাত ওয়াজিব)"
        else -> waqtId
    }

    fun todayKey(calendar: Calendar = Calendar.getInstance()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)

    fun dateKeyOffset(daysOffset: Int, base: Calendar = Calendar.getInstance()): String {
        val c = (base.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, daysOffset) }
        return todayKey(c)
    }

    /** Returns Saturday..Friday 7-day window containing the given calendar date. */
    fun saturdayToFridayKeys(base: Calendar = Calendar.getInstance()): List<String> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val c = base.clone() as Calendar
        val dow = c.get(Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
        val daysSinceSaturday = (dow - Calendar.SATURDAY + 7) % 7
        c.add(Calendar.DAY_OF_YEAR, -daysSinceSaturday)
        return (0..6).map { offset ->
            val d = (c.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            fmt.format(d.time)
        }
    }

    fun monthDayKeys(year: Int, monthZeroBased: Int): List<String> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDay = c.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDay).map { day ->
            val d = (c.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
            fmt.format(d.time)
        }
    }
}

data class DailyNamazSummary(
    val dateKey: String,
    val fardPrayedCount: Int = 0,
    val fardQazaConfirmedCount: Int = 0,
    val fardMissedCount: Int = 0,
    val fardPlannedCount: Int = 5,
    val fardRakats: Int = 0,
    val fardPlannedRakats: Int = 17,
    val sunnahCompletedPrayerCount: Int = 0,
    val sunnahMuakkadahRakats: Int = 0,
    val sunnahGhairMuakkadahRakats: Int = 0,
    val sunnahPlannedMuakkadahRakats: Int = 12,
    val sunnahPlannedGhairMuakkadahRakats: Int = 8,
    val witrStatus: PrayerFardStatus = PrayerFardStatus.PENDING,
    val witrRakats: Int = 0,
    val naflGoalRakats: Int = 4,
    val naflCompletedRakats: Int = 0,
    val naflPrayerCount: Int = 0,
    val isTracked: Boolean = false
) {
    val totalPrayersCompleted: Int
        get() = fardPrayedCount + fardQazaConfirmedCount + sunnahCompletedPrayerCount +
            (if (witrStatus == PrayerFardStatus.PRAYED || witrStatus == PrayerFardStatus.QAZA_CONFIRMED) 1 else 0) +
            naflPrayerCount

    val totalSunnahRakats: Int
        get() = sunnahMuakkadahRakats + sunnahGhairMuakkadahRakats

    val totalRakats: Int
        get() = fardRakats + totalSunnahRakats + witrRakats + naflCompletedRakats
}

data class WeeklyNamazReport(
    val startDateKey: String,
    val endDateKey: String,
    val days: List<DailyNamazSummary>,
    val totalPrayersCompleted: Int,
    val totalFardPrayed: Int,
    val totalSunnahPrayers: Int,
    val totalNaflPrayers: Int,
    val totalWitrPrayed: Int,
    val totalRakats: Int,
    val trackedDays: Int,
    val plannedFardTotal: Int,
    val plannedNaflRakatsTotal: Int,
    val completedNaflRakatsTotal: Int
)

data class MonthlyNamazReport(
    val year: Int,
    val monthZeroBased: Int,
    val days: List<DailyNamazSummary>,
    val totalPrayersCompleted: Int,
    val totalRakats: Int,
    val fardPrayedTotal: Int,
    val fardMissedTotal: Int,
    val fardQazaConfirmedTotal: Int,
    val totalSunnahRakats: Int,
    val totalNaflRakats: Int,
    val totalWitrPrayed: Int,
    val trackedDays: Int
)
