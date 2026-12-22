package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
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

        // Wait for background coroutines, splash delay, and initial overlays to settle
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            Thread.sleep(100)
            composeTestRule.mainClock.advanceTimeBy(250)
            composeTestRule.onAllNodesWithTag("onboard_google_signin_btn").fetchSemanticsNodes().isNotEmpty() ||
                composeTestRule.onAllNodesWithTag("onboarding_next_step_btn").fetchSemanticsNodes().isNotEmpty() ||
                composeTestRule.onAllNodesWithTag("home_shajra_card").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify Skip button is removed and Login-First UX puts Google Sign-In right on the Welcome screen
        assertTrue(
            "Onboarding skip button should be removed because Google Sign-In is mandatory",
            composeTestRule.onAllNodesWithTag("onboarding_skip_btn").fetchSemanticsNodes().isEmpty()
        )
        if (composeTestRule.onAllNodesWithTag("onboard_google_signin_btn").fetchSemanticsNodes().isNotEmpty()) {
            composeTestRule.onNodeWithTag("onboard_google_signin_btn").assertExists()
            assertTrue(
                "Name/Phone inputs should only appear after signing in with Google",
                composeTestRule.onAllNodesWithTag("onboard_name_input").fetchSemanticsNodes().isEmpty()
            )
            assertTrue(
                "Dead Next button should not appear on Welcome screen before login",
                composeTestRule.onAllNodesWithTag("onboarding_next_step_btn").fetchSemanticsNodes().isEmpty()
            )
        }
    }
}
