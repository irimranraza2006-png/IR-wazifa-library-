package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.UserGenderMode
import com.example.ui.screens.LibrarySector
import com.example.ui.screens.booksForSector
import com.example.ui.screens.isCollectionVisibleForLanguage
import com.example.ui.screens.orderedLibrarySectors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryAndAnalyticsUpgradeTest {

    @Test
    fun `language visibility hides paired urdu books in bangla and vice versa`() {
        val baharBn = RuhaniCollectionMeta(id = "bahar_e_shariat_bn_vol1", title = "বাহারে শরীয়ত ১", subtitle = "", count = 198)
        val baharUr = RuhaniCollectionMeta(id = "bahar_e_shariat_ur_vol1", title = "بہارِ شریعت ۱", subtitle = "", count = 167)
        val neutral = RuhaniCollectionMeta(id = "namaz_ahkam", title = "নামাযের আহকাম", subtitle = "", count = 20)

        assertTrue(isCollectionVisibleForLanguage(baharBn, AppLanguage.BANGLA))
        assertFalse(isCollectionVisibleForLanguage(baharUr, AppLanguage.BANGLA))
        assertTrue(isCollectionVisibleForLanguage(neutral, AppLanguage.BANGLA))

        assertTrue(isCollectionVisibleForLanguage(baharBn, AppLanguage.ENGLISH))
        assertFalse(isCollectionVisibleForLanguage(baharUr, AppLanguage.ENGLISH))

        assertFalse(isCollectionVisibleForLanguage(baharBn, AppLanguage.URDU))
        assertTrue(isCollectionVisibleForLanguage(baharUr, AppLanguage.URDU))
        assertTrue(isCollectionVisibleForLanguage(neutral, AppLanguage.URDU))
    }

    @Test
    fun `ordered sectors include all dedicated fiqh sectors`() {
        val maleSectors = orderedLibrarySectors(UserGenderMode.MALE)
        assertTrue(LibrarySector.ROZA_ITIKAF in maleSectors)
        assertTrue(LibrarySector.ZAKAT_SADAQAH in maleSectors)
        assertTrue(LibrarySector.HAJJ_QURBANI in maleSectors)
        assertTrue(LibrarySector.NIKAH_FAMILY in maleSectors)
        assertFalse(LibrarySector.WOMEN in maleSectors)

        val femaleSectors = orderedLibrarySectors(UserGenderMode.FEMALE)
        assertEquals(LibrarySector.WOMEN, femaleSectors.first())
    }

    @Test
    fun `fiqh sector mapping groups roza zakat hajj and nikah accurately`() {
        val collections = listOf(
            RuhaniCollectionMeta(id = "ramadan_rozay_kay_zarori_masail", title = "রোজার মাসায়েল", subtitle = "", count = 10),
            RuhaniCollectionMeta(id = "ramadan_faizan_e_zakat", title = "ফয়যানে যাকাত", subtitle = "", count = 10),
            RuhaniCollectionMeta(id = "zilhajj_aasan_hajj", title = "আসান হজ্জ", subtitle = "", count = 10),
            RuhaniCollectionMeta(id = "ramadan_sunnat_e_nikah", title = "সুন্নতে নিকাহ", subtitle = "", count = 10)
        )

        assertEquals(listOf("ramadan_rozay_kay_zarori_masail"), booksForSector(LibrarySector.ROZA_ITIKAF, collections).map { it.id })
        assertEquals(listOf("ramadan_faizan_e_zakat"), booksForSector(LibrarySector.ZAKAT_SADAQAH, collections).map { it.id })
        assertEquals(listOf("zilhajj_aasan_hajj"), booksForSector(LibrarySector.HAJJ_QURBANI, collections).map { it.id })
        assertEquals(listOf("ramadan_sunnat_e_nikah"), booksForSector(LibrarySector.NIKAH_FAMILY, collections).map { it.id })
    }
}
