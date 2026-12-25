package com.example

import com.example.data.model.AppLanguage
import com.example.util.HijriDateAmalEngine
import com.example.util.MultiCalendarHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiCalendarAndLinkingTest {

    @Test
    fun banglaSolar_pohelaBoishakhAndChaitraSankranti() {
        val apr14 = MultiCalendarHelper.toBanglaSolar(2026, 4, 14)
        assertEquals(1, apr14.day)
        assertEquals(1, apr14.month)
        assertEquals(1433, apr14.year)
        assertEquals("১ বৈশাখ ১৪৩৩", apr14.formattedShort(AppLanguage.BANGLA))

        val apr13 = MultiCalendarHelper.toBanglaSolar(2026, 4, 13)
        assertEquals(30, apr13.day)
        assertEquals(12, apr13.month)
        assertEquals(1432, apr13.year)
    }

    @Test
    fun banglaSolar_21FebruaryIs8Falgun() {
        val feb21NonLeap = MultiCalendarHelper.toBanglaSolar(2026, 2, 21)
        assertEquals(8, feb21NonLeap.day)
        assertEquals(11, feb21NonLeap.month)
        assertEquals(1432, feb21NonLeap.year)

        val feb21Leap = MultiCalendarHelper.toBanglaSolar(2024, 2, 21)
        assertEquals(8, feb21Leap.day)
        assertEquals(11, feb21Leap.month)
        assertEquals(1430, feb21Leap.year)
    }

    @Test
    fun banglaSolar_falgunLeapYearRule2024Vs2026() {
        // 2024 is leap year -> Falgun 1430 has 30 days
        val feb29 = MultiCalendarHelper.toBanglaSolar(2024, 2, 29)
        assertEquals(16, feb29.day)
        assertEquals(11, feb29.month)

        val mar14Leap = MultiCalendarHelper.toBanglaSolar(2024, 3, 14)
        assertEquals(30, mar14Leap.day)
        assertEquals(11, mar14Leap.month)

        val mar15Leap = MultiCalendarHelper.toBanglaSolar(2024, 3, 15)
        assertEquals(1, mar15Leap.day)
        assertEquals(12, mar15Leap.month)

        // 2026 is non-leap year -> Falgun 1432 has 29 days
        val mar14NonLeap = MultiCalendarHelper.toBanglaSolar(2026, 3, 14)
        assertEquals(29, mar14NonLeap.day)
        assertEquals(11, mar14NonLeap.month)

        val mar15NonLeap = MultiCalendarHelper.toBanglaSolar(2026, 3, 15)
        assertEquals(1, mar15NonLeap.day)
        assertEquals(12, mar15NonLeap.month)
    }

    @Test
    fun hijriOccasionsAndShajra_haveDirectBookLinks() {
        val occasions = HijriDateAmalEngine.allYearOccasions()
        assertTrue(occasions.size >= 25)

        val khwajaUrs = occasions.first { it.month == 7 && it.day == 6 }
        assertTrue(khwajaUrs.linkedBookIds.contains("rajab_faizan_e_khwaja_ghareeb_nawaz"))

        val alaHazratUrs = occasions.first { it.month == 2 && it.day == 25 }
        assertTrue(alaHazratUrs.linkedBookIds.contains("safar_aashiqon_ke_imam_seerat_e_aala_hazrat"))

        val ghausUrs = occasions.first { it.month == 4 && it.day == 11 }
        assertTrue(ghausUrs.linkedBookIds.contains("rabiul_akhir_ghaus_e_pak_kay_halaat"))

        val jafarSadiqUrs = occasions.first { it.month == 7 && it.day == 15 }
        assertTrue(jafarSadiqUrs.isFatihaDay)
        assertTrue(jafarSadiqUrs.headlineBn.contains("জাফর সাদিক"))
        assertTrue(jafarSadiqUrs.fatihaNoteBn.contains("ফাতিহা"))

        val kondon = occasions.first { it.month == 7 && it.day == 22 }
        assertTrue(kondon.isFatihaDay)
        assertTrue(kondon.linkedBookIds.contains("rajab_kondon_ki_niyaz"))

        val monthsCovered = occasions.map { it.month }.toSet()
        assertEquals((1..12).toSet(), monthsCovered)

        val banner15Rajab = HijriDateAmalEngine.specialBannerForDate(
            com.example.util.HijriDate(day = 15, month = 7, year = 1447),
            AppLanguage.BANGLA
        )
        assertTrue(banner15Rajab?.contains("জাফর সাদিক") == true)

        val shajraLinks = HijriDateAmalEngine.shajraLinkedBooks
        assertTrue(shajraLinks.size >= 7)
    }
}
