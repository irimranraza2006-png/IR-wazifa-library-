package com.example.util

import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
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

object HijriDateHelper {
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
