package com.example.util

import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import java.util.Calendar

data class BanglaSolarDate(
    val day: Int,
    val month: Int, // 1..12 (Boishakh..Chaitra)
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
            AppLanguage.BANGLA -> "ব."
            AppLanguage.URDU -> "بنگالی"
            AppLanguage.ENGLISH -> "BS"
        }
        return "$d ${monthName(lang)} $y $suffix"
    }

    fun formattedShort(lang: AppLanguage): String {
        val d = formatDigits(day, lang)
        val y = formatDigits(year, lang)
        return "$d ${monthName(lang)} $y"
    }

    companion object {
        private val MONTHS_BN = listOf(
            "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ",
            "ভাদ্র", "আশ্বিন", "কার্তিক", "অগ্রহায়ণ",
            "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
        )
        private val MONTHS_UR = listOf(
            "بیساکھ", "جیٹھ", "آساڑھ", "ساون",
            "بھادوں", "آسون", "کارتک", "اگراہن",
            "پوس", "ماگھ", "پھاگن", "چیت"
        )
        private val MONTHS_EN = listOf(
            "Boishakh", "Joishtho", "Asharh", "Srabon",
            "Bhadro", "Ashwin", "Kartik", "Ogrohayon",
            "Poush", "Magh", "Falgun", "Chaitra"
        )
    }
}

/**
 * DST-proof helper providing the 2019 revised Bangla Academy solar calendar
 * (official Bangladesh calendar from 1426 BS onward) and localized Gregorian dates.
 */
object MultiCalendarHelper {

    private val GREG_MONTHS_BN = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    private val GREG_MONTHS_UR = listOf(
        "جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون",
        "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"
    )
    private val GREG_MONTHS_EN_SHORT = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun isGregorianLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    /**
     * Converts a Gregorian date (year, month 1..12, day 1..31) to an integer
     * Julian Day Number (Fliegel–Van Flandern algorithm) for DST-safe day diffs.
     */
    fun toJulianDay(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day.toLong() + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32045L
    }

    /**
     * 2019 Bangla Academy revised rule:
     * - 1 Boishakh = 14 April
     * - Months 1..6 (Boishakh..Ashwin): 31 days
     * - Months 7..10 (Kartik..Magh): 30 days
     * - Month 11 (Falgun): 30 days if the Gregorian year containing Falgun is a leap year, else 29
     * - Month 12 (Chaitra): 30 days
     */
    fun toBanglaSolar(year: Int, month1Based: Int, dayOfMonth: Int): BanglaSolarDate {
        val currentJd = toJulianDay(year, month1Based, dayOfMonth)
        val newYearThisYearJd = toJulianDay(year, 4, 14)

        val (startJd, banglaYear, falgunYear) = if (currentJd >= newYearThisYearJd) {
            Triple(newYearThisYearJd, year - 593, year + 1)
        } else {
            Triple(toJulianDay(year - 1, 4, 14), year - 594, year)
        }

        val monthLengths = intArrayOf(
            31, 31, 31, 31, 31, 31,
            30, 30, 30, 30,
            if (isGregorianLeapYear(falgunYear)) 30 else 29,
            30
        )

        var remainingDays = (currentJd - startJd).toInt().coerceAtLeast(0)
        var bMonth = 1
        for (i in monthLengths.indices) {
            val len = monthLengths[i]
            if (remainingDays < len) {
                bMonth = i + 1
                break
            }
            remainingDays -= len
            bMonth = (i + 2).coerceAtMost(12)
        }
        val bDay = (remainingDays + 1).coerceIn(1, monthLengths[bMonth - 1])
        return BanglaSolarDate(day = bDay, month = bMonth, year = banglaYear)
    }

    fun toBanglaSolar(calendar: Calendar = Calendar.getInstance()): BanglaSolarDate =
        toBanglaSolar(
            year = calendar.get(Calendar.YEAR),
            month1Based = calendar.get(Calendar.MONTH) + 1,
            dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        )

    fun formatGregorian(calendar: Calendar, lang: AppLanguage): String {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val monthIdx = calendar.get(Calendar.MONTH).coerceIn(0, 11)
        val year = calendar.get(Calendar.YEAR)
        val d = formatDigits(day, lang)
        val y = formatDigits(year, lang)
        val m = when (lang) {
            AppLanguage.BANGLA -> GREG_MONTHS_BN[monthIdx]
            AppLanguage.URDU -> GREG_MONTHS_UR[monthIdx]
            AppLanguage.ENGLISH -> GREG_MONTHS_EN_SHORT[monthIdx]
        }
        return "$d $m $y"
    }

    fun formatGregorianShort(calendar: Calendar, lang: AppLanguage): String {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val monthIdx = calendar.get(Calendar.MONTH).coerceIn(0, 11)
        val year = calendar.get(Calendar.YEAR)
        val d = formatDigits(day, lang)
        val y = formatDigits(year, lang)
        val m = when (lang) {
            AppLanguage.BANGLA -> GREG_MONTHS_BN[monthIdx]
            AppLanguage.URDU -> GREG_MONTHS_UR[monthIdx]
            AppLanguage.ENGLISH -> GREG_MONTHS_EN_SHORT[monthIdx]
        }
        return "$d $m $y"
    }
}
