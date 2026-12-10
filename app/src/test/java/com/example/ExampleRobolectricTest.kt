package com.example

import android.content.Context
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.repository.QuranRepository
import com.example.i18n.AppStrings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `verify repositories search and tafsir paras 1 to 30 load cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val quranRepo = QuranRepository(context)
        quranRepo.initialize()
        assertTrue(quranRepo.chaptersFlow.value.size == 114)
        assertTrue(quranRepo.juzMetaFlow.value.size == 30)

        // Verify all 30 Paras translation + Tafsir bundles parse cleanly
        for (para in 1..30) {
            val bundle = quranRepo.loadTranslationBundleForPara(para)
            assertNotNull("Para $para bundle should not be null", bundle)
            assertFalse("Para $para ayahs should not be empty", bundle!!.ayahs.isEmpty())
        }

        // Verify Bangla Tafsir coverage in Para 23..30 (e.g. Surah Mulk 67:1 & Surah Nas 114:1)
        val para29 = quranRepo.loadTranslationBundleForPara(29)!!
        val mulk1 = para29.ayahs.first { it.surahNumber == 67 && it.ayahNumber == 1 }
        assertNotNull("Surah Mulk Ayah 1 should have tafsir", mulk1.tafsir)
        assertTrue("Surah Mulk Ayah 1 Bangla tafsir should be non-blank", mulk1.tafsir!!.text.bn.isNotBlank())

        val para30 = quranRepo.loadTranslationBundleForPara(30)!!
        val nas1 = para30.ayahs.first { it.surahNumber == 114 && it.ayahNumber == 1 }
        assertNotNull("Surah Nas Ayah 1 should have tafsir", nas1.tafsir)
        assertTrue("Surah Nas Ayah 1 Bangla tafsir should be non-blank", nas1.tafsir!!.text.bn.isNotBlank())

        // Verify Bangla and Arabic search works without crashes
        val bnResults = quranRepo.searchQuranAndTafsir("রহমান", AppLanguage.BANGLA, AppLanguage.BANGLA, maxResults = 10)
        assertTrue("Bangla search should return results", bnResults.isNotEmpty())
        val arResults = quranRepo.searchQuranAndTafsir("الحمد", AppLanguage.BANGLA, AppLanguage.BANGLA, maxResults = 10)
        assertTrue("Arabic search should return results", arResults.isNotEmpty())
    }

    @Test
    fun `launch MainActivity and exercise all core screens and settings`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertNotNull(context)
        assertNotNull(AppStrings.forLanguage(AppLanguage.BANGLA))
        assertNotNull(AppStrings.forLanguage(AppLanguage.URDU))
        assertNotNull(AppStrings.forLanguage(AppLanguage.ENGLISH))

        // Wait for background coroutines and 850ms splash delay
        Thread.sleep(1200)
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.waitForIdle()

        // 1. Open Fajr profile detail and return
        composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("profile_card_fajr"))
        composeTestRule.onNodeWithTag("profile_card_fajr").performClick()
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("detail_back_btn").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.waitForIdle()

        // 2. Open Shajrah-e-Aaliya and return
        composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("home_shajra_card"))
        composeTestRule.onNodeWithTag("home_shajra_card").performClick()
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("shajra_back_btn").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.waitForIdle()

        // 3. Open Quran Home -> Mushaf Reader (Juz 1) -> Translation Reader -> Tafsir Sheet -> Close
        composeTestRule.onNodeWithTag("nav_quran").performClick()
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("quran_juz_card_1"))
        composeTestRule.onNodeWithTag("quran_juz_card_1").performClick()
        Thread.sleep(500)
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("quran_open_translation_reader").performClick()
        composeTestRule.waitUntil(timeoutMillis = 8000) {
            Thread.sleep(150)
            composeTestRule.mainClock.advanceTimeBy(200)
            composeTestRule.onAllNodesWithTag("quran_tafsir_btn_1:1").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("quran_tafsir_btn_1:1"))
        composeTestRule.onNodeWithTag("quran_tafsir_btn_1:1").performClick()
        composeTestRule.waitForIdle()
        Thread.sleep(300)
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        if (composeTestRule.onAllNodesWithTag("tafsir_close_btn").fetchSemanticsNodes().isNotEmpty()) {
            composeTestRule.onNodeWithTag("tafsir_close_btn").performClick()
            composeTestRule.mainClock.advanceTimeBy(500)
            composeTestRule.waitForIdle()
        }

        composeTestRule.onNodeWithTag("quran_tr_reader_back_btn").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.waitForIdle()

        // 4. Visit Search & Bookmarks tab
        composeTestRule.onNodeWithTag("nav_search_saved").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.waitForIdle()

        // 5. Visit Settings tab and switch Main Language, Shajrah Language, and Eye Comfort Mode
        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()

        for (tag in listOf(
            "lang_chip_ur",
            "lang_chip_en",
            "lang_chip_bn",
            "shajra_lang_chip_ur",
            "shajra_lang_chip_bn",
            "eye_comfort_sepia_chip",
            "eye_comfort_oled_chip",
            "eye_comfort_off_chip"
        )) {
            composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst()
                .performScrollToNode(hasTestTag(tag))
            composeTestRule.onNodeWithTag(tag).performClick()
            composeTestRule.mainClock.advanceTimeBy(300)
            composeTestRule.waitForIdle()
        }

        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.waitForIdle()
    }
}
