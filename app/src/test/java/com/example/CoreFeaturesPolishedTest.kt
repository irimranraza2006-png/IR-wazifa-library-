package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SettingsStore
import com.example.data.model.AzanSoundMode
import com.example.data.model.UserGenderMode
import com.example.ui.components.RatingPromptPolicy
import com.example.ui.components.VisualGuideTopic
import com.example.util.ArabicTextValidator
import com.example.util.LocationHierarchy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CoreFeaturesPolishedTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("ir_wazifa_feedback_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun arabicTextValidator_normalizesHonorificsCorrectly() {
        val nabiTest = "নবী করীম (সাঃ) এর সুন্নাত"
        val normalizedNabi = ArabicTextValidator.normalizeHonorifics(nabiTest)
        assertTrue(
            "Expected Durood honorific ﷺ",
            normalizedNabi.contains("ﷺ")
        )
        assertTrue(
            "Expected FULL_SAW",
            normalizedNabi.contains(ArabicTextValidator.FULL_SAW)
        )
        assertFalse(
            "Shortcut (সাঃ) should not remain in text",
            normalizedNabi.contains("(সাঃ)")
        )

        val sahabiTest = "হযরত আবু বকর সিদ্দিক (রাঃ)"
        val normalizedSahabi = ArabicTextValidator.normalizeHonorifics(sahabiTest)
        assertTrue(
            "Expected full Razi Allahu Ta'ala Anhu with diacritics",
            normalizedSahabi.contains("رَضِيَ اللّٰهُ تَعَالَى عَنْهُ")
        )

        val awliyaTest = "ইমাম আহমদ রেযা খান (রহঃ)"
        val normalizedAwliya = ArabicTextValidator.normalizeHonorifics(awliyaTest)
        assertTrue(
            "Expected full Rahmatullah Ta'ala Alayh with diacritics",
            normalizedAwliya.contains("رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ")
        )
    }

    @Test
    fun visualGuideTopic_segregatesByGenderCorrectly() {
        val allTopics = VisualGuideTopic.values()
        assertEquals("Expected exactly 7 visual guide topics", 7, allTopics.size)

        val maleTopics = VisualGuideTopic.topicsForGender(UserGenderMode.MALE)
        assertTrue("Male topics must contain NAMAZ_MALE", maleTopics.contains(VisualGuideTopic.NAMAZ_MALE))
        assertFalse("Male topics must NOT contain NAMAZ_FEMALE", maleTopics.contains(VisualGuideTopic.NAMAZ_FEMALE))

        val femaleTopics = VisualGuideTopic.topicsForGender(UserGenderMode.FEMALE)
        assertTrue("Female topics must contain NAMAZ_FEMALE", femaleTopics.contains(VisualGuideTopic.NAMAZ_FEMALE))
        assertFalse("Female topics must NOT contain NAMAZ_MALE", femaleTopics.contains(VisualGuideTopic.NAMAZ_MALE))

        // Both genders must have WUDU, GHUSL, TAYAMMUM, MASAH, SAJDAH_SAHW_WITR
        listOf(
            VisualGuideTopic.WUDU,
            VisualGuideTopic.GHUSL,
            VisualGuideTopic.TAYAMMUM,
            VisualGuideTopic.MASAH,
            VisualGuideTopic.SAJDAH_SAHW_WITR
        ).forEach { commonTopic ->
            assertTrue("Male guide should have $commonTopic", maleTopics.contains(commonTopic))
            assertTrue("Female guide should have $commonTopic", femaleTopics.contains(commonTopic))
        }
    }

    @Test
    fun locationHierarchy_resolvesSaidpurCorrectly() {
        val result = LocationHierarchy.findNearestHierarchy(
            latitude = 25.7785,
            longitude = 88.8974,
            areaHint = "Saidpur"
        )
        assertNotNull("Should resolve Saidpur location", result)
        assertEquals("Saidpur", result.thana.nameEn)
        assertEquals("Nilphamari", result.district.nameEn)
        assertEquals("Rangpur Division", result.division.nameEn)
    }

    @Test
    fun settingsStore_azanModeAndAlertsRoundtrip() = runBlocking {
        val store = SettingsStore(context)

        store.setAzanSoundMode(AzanSoundMode.HAYYA_ALAL_FALAH)
        store.setWaqtEndWarningEnabled(true)
        store.setPreSunriseAlertEnabled(true)
        store.setIshraqAlertEnabled(true)

        val settings = store.settingsFlow.first()
        assertEquals(AzanSoundMode.HAYYA_ALAL_FALAH, settings.azanSoundMode)
        assertTrue(settings.waqtEndWarningEnabled)
        assertTrue(settings.preSunriseAlertEnabled)
        assertTrue(settings.ishraqAlertEnabled)

        store.setAzanSoundMode(AzanSoundMode.SILENT)
        val updated = store.settingsFlow.first()
        assertEquals(AzanSoundMode.SILENT, updated.azanSoundMode)
    }

    @Test
    fun ratingPromptPolicy_hasUserRatedAndMarkRated() {
        assertFalse("User should not have rated initially", RatingPromptPolicy.hasUserRated(context))

        RatingPromptPolicy.markUserRated(context)

        assertTrue("User should be marked as rated after markUserRated", RatingPromptPolicy.hasUserRated(context))
    }

    @Test
    fun sheetAnalyticsRepository_neverReportsFalseDhakaDhanmondiWhenUnset() {
        val repo = com.example.data.repository.SheetAnalyticsRepository(context)
        val unset = com.example.data.model.AppSettings(
            prayerCityId = "dhaka",
            gpsLatitude = null,
            gpsLongitude = null,
            gpsLocationLabel = ""
        )
        val (district, thana, combined) = repo.resolveDistrictAndThana(unset)
        assertFalse("Must never fabricate Dhanmondi when location is unset", combined.contains("ধানমন্ডি"))
        assertEquals("অনির্দিষ্ট", district)
        assertEquals("", thana)
    }

    @Test
    fun sheetAnalyticsRepository_resolvesSaidpurGpsAccurately() {
        val repo = com.example.data.repository.SheetAnalyticsRepository(context)
        val saidpur = com.example.data.model.AppSettings(
            prayerCityId = "nilphamari",
            gpsLatitude = 25.7785,
            gpsLongitude = 88.8974,
            gpsLocationLabel = "নীলফামারী - সৈয়দপুর (GPS)"
        )
        val (district, thana, combined) = repo.resolveDistrictAndThana(saidpur)
        assertTrue("Expected Nilphamari district, got $district", district.contains("নীলফামারী"))
        assertTrue("Expected Saidpur thana, got $thana", thana.contains("সৈ"))
        assertFalse("Must never fall back to Dhaka", combined.contains("ঢাকা"))
    }

    @Test
    fun settingsStore_updateGpsLocationPreservesNilphamariId() = runBlocking {
        val store = SettingsStore(context)
        store.updateGpsLocation(25.7785, 88.8974, "নীলফামারী - সৈয়দপুর (GPS)")
        val updated = store.settingsFlow.first()
        assertEquals("nilphamari", updated.prayerCityId)
        assertTrue(updated.gpsLocationLabel.contains("সৈ"))
    }

    @Test
    fun visualGuideTopics_useUpdatedDetailedWebpDrawables() {
        assertEquals(R.drawable.fg_male_vs_female_bn, VisualGuideTopic.NAMAZ_MALE.drawableRes)
        assertEquals(R.drawable.fg_female_takbir_qiyam_bn, VisualGuideTopic.NAMAZ_FEMALE.drawableRes)
        assertEquals(R.drawable.fg_wudu_fard_zones_bn, VisualGuideTopic.WUDU.drawableRes)
        assertEquals(
            R.drawable.fg_wudu_fard_zones_bn,
            VisualGuideTopic.WUDU.drawableFor(com.example.data.model.AppLanguage.BANGLA)
        )
        assertEquals(
            R.drawable.fg_wudu_fard_zones_en,
            VisualGuideTopic.WUDU.drawableFor(com.example.data.model.AppLanguage.ENGLISH)
        )
        assertEquals(
            R.drawable.fg_wudu_fard_zones_en,
            VisualGuideTopic.WUDU.drawableFor(com.example.data.model.AppLanguage.URDU)
        )
        assertTrue(R.raw.azan_full_call != 0)
        assertTrue(R.raw.azan_hayya_falah != 0)
    }

    @Test
    fun fiqhGuideCatalog_mapsLanguagesCorrectlyWithAll26Cards() {
        val cards = com.example.ui.components.FiqhGuideCatalog.allCards
        assertEquals("Expected all 26 unique cards (52 BN+EN assets)", 26, cards.size)
        assertEquals(26, cards.map { it.id }.toSet().size)

        for (card in cards) {
            assertEquals(
                "Bangla must show BN image for ${card.id}",
                card.drawableBn,
                card.imageFor(com.example.data.model.AppLanguage.BANGLA)
            )
            assertEquals(
                "English must show EN image for ${card.id}",
                card.drawableEn,
                card.imageFor(com.example.data.model.AppLanguage.ENGLISH)
            )
            assertEquals(
                "Urdu must show EN image for ${card.id}",
                card.drawableEn,
                card.imageFor(com.example.data.model.AppLanguage.URDU)
            )
            assertTrue("BN/UR/EN fields blank for ${card.id}",
                card.titleBn.isNotBlank() && card.titleUr.isNotBlank() && card.titleEn.isNotBlank() &&
                    card.summaryBn.isNotBlank() && card.summaryUr.isNotBlank() && card.summaryEn.isNotBlank() &&
                    card.keyPointBn.isNotBlank() && card.keyPointUr.isNotBlank() && card.keyPointEn.isNotBlank()
            )
        }
    }

    @Test
    fun visualGuideDetails_presentAcrossAllTopicsLanguagesAndGenders() {
        for (topic in VisualGuideTopic.entries) {
            for (lang in com.example.data.model.AppLanguage.entries) {
                for (gender in listOf(
                    com.example.data.model.UserGenderMode.MALE,
                    com.example.data.model.UserGenderMode.FEMALE
                )) {
                    val pairs = com.example.ui.components.correctWrongPairsFor(topic, lang, gender)
                    val sections = com.example.ui.components.detailedReadingSectionsFor(topic, lang, gender)
                    assertTrue("Missing compare pairs for $topic/$lang/$gender", pairs.size >= 3)
                    assertTrue("Missing reading sections for $topic/$lang/$gender", sections.size >= 3)
                    assertTrue(pairs.all { it.title.isNotBlank() && it.correct.isNotBlank() && it.wrong.isNotBlank() })
                    assertTrue(sections.all { it.heading.isNotBlank() && it.body.isNotBlank() })
                }
            }
        }
    }

    @Test
    fun settingsStore_autoSwitchesThemeBetweenFemaleRoseAndMaleSapphire() = runBlocking {
        val store = SettingsStore(context)
        store.updateUserProfile(genderMode = com.example.data.model.UserGenderMode.FEMALE)
        val femaleSettings = store.settingsFlow.first()
        assertEquals(com.example.data.model.UserGenderMode.FEMALE, femaleSettings.userGenderMode)
        assertEquals(com.example.data.model.AppAccentPalette.ROSE, femaleSettings.accentPalette)

        store.updateUserProfile(genderMode = com.example.data.model.UserGenderMode.MALE)
        val maleSettings = store.settingsFlow.first()
        assertEquals(com.example.data.model.UserGenderMode.MALE, maleSettings.userGenderMode)
        assertEquals(com.example.data.model.AppAccentPalette.SAPPHIRE, maleSettings.accentPalette)
    }

    @Test
    fun dailyQuizEngine_rotatesByDatePrioritizesAdminAndFiltersWomenFiqh() {
        val adminQuiz = com.example.util.AdminQuizItem(
            id = "admin_q_1",
            dateKey = "2026-12-22",
            topic = "SALAH",
            question = "লাইভ অ্যাডমিন প্রশ্ন?",
            options = listOf("উত্তর ১", "উত্তর ২", "উত্তর ৩", "উত্তর ৪"),
            correctIndex = 0,
            explanation = "অ্যাডমিন ব্যাখ্যা"
        )
        val day1Male = com.example.util.DailyQuizEngine.buildDailyQuestions(
            dateKey = "2026-12-22",
            genderMode = com.example.data.model.UserGenderMode.MALE,
            adminQuizzes = listOf(adminQuiz),
            targetCount = 5
        )
        val day2Male = com.example.util.DailyQuizEngine.buildDailyQuestions(
            dateKey = "2026-12-23",
            genderMode = com.example.data.model.UserGenderMode.MALE,
            adminQuizzes = listOf(adminQuiz),
            targetCount = 5
        )
        assertEquals(5, day1Male.size)
        assertEquals("admin_q_1", day1Male.first().first.id)
        assertTrue("First question must be marked as admin live quiz", day1Male.first().second)
        assertFalse(
            "Next day quiz must rotate questions",
            day1Male.map { it.first.id } == day2Male.map { it.first.id }
        )

        val womenOnlyIds = com.example.data.model.TaharahKitabBank.FIQH_QUIZ_BANK
            .filter { it.topic == com.example.data.model.QuizTopic.WOMEN_FIQH }
            .map { it.question.id }
            .toSet()
        assertTrue(
            "Male daily quiz must exclude WOMEN_FIQH items",
            day1Male.none { it.first.id in womenOnlyIds }
        )
    }

    @Test
    fun dailyQuizEngine_computesDailyWeeklyMonthlyAndAllTimeAmalScores() {
        val history = mapOf(
            "2026-12-22" to 4, // today (in 7-day window & Dec 2026)
            "2026-12-18" to 6, // 4 days ago (in 7-day window & Dec 2026)
            "2026-12-16" to 5, // 6 days ago (in 7-day window & Dec 2026)
            "2026-12-10" to 7, // 12 days ago (Dec 2026 only, not weekly)
            "2026-11-30" to 10 // previous month (allTime only)
        )
        val stats = com.example.util.DailyQuizEngine.computePeriodAmalScores(history, "2026-12-22")
        assertEquals(4, stats.today)
        assertEquals(15, stats.weekly)
        assertEquals(22, stats.monthly)
        assertEquals(32, stats.allTime)
    }

    @Test
    fun fiqhLibraryPanels_strictlyFilterGhuslAndSalahByGender() {
        val maleGhusl = com.example.ui.components.FiqhLibraryPanel.GHUSL.cardIdsFor(com.example.data.model.UserGenderMode.MALE)
        val femaleGhusl = com.example.ui.components.FiqhLibraryPanel.GHUSL.cardIdsFor(com.example.data.model.UserGenderMode.FEMALE)
        assertTrue("ghusl_male_zones" in maleGhusl)
        assertFalse("ghusl_female_zones" in maleGhusl)
        assertTrue("ghusl_female_zones" in femaleGhusl)
        assertFalse("ghusl_male_zones" in femaleGhusl)

        val maleSalah = com.example.ui.components.FiqhLibraryPanel.SALAH.cardIdsFor(com.example.data.model.UserGenderMode.MALE)
        val femaleSalah = com.example.ui.components.FiqhLibraryPanel.SALAH.cardIdsFor(com.example.data.model.UserGenderMode.FEMALE)
        assertTrue(maleSalah.none { it.startsWith("female_") })
        assertTrue(femaleSalah.none { it.startsWith("male_") })
        assertTrue("male_takbir" in maleSalah)
        assertTrue("female_takbir_qiyam" in femaleSalah)
    }

    @Test
    fun settingsStore_persistsRamadanTrackerAndDismissedNotice() = runBlocking {
        val store = SettingsStore(context)
        store.resetRamadanTracker()
        store.toggleRamadanFastDay(1)
        store.toggleRamadanFastDay(2)
        store.setRamadanTaraweehCount(5)
        store.toggleRamadanQuranJuz(1)
        store.toggleRamadanQuranJuz(30)
        store.dismissAdminNotice("notice_test_123")

        val updated = store.settingsFlow.first()
        assertEquals(setOf(1, 2), updated.ramadanFastsDone)
        assertEquals(5, updated.ramadanTaraweehCount)
        assertEquals(setOf(1, 30), updated.ramadanQuranJuzDone)
        assertEquals("notice_test_123", updated.dismissedAdminNoticeId)

        // Toggle off day 1
        store.toggleRamadanFastDay(1)
        assertEquals(setOf(2), store.settingsFlow.first().ramadanFastsDone)
    }
}

