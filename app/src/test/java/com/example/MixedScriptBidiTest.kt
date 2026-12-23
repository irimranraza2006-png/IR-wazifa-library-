package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.HanafiPrayerSpecs
import com.example.data.model.NamazReportView
import com.example.data.model.PrayerFardStatus
import com.example.util.MixedScriptBidiHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MixedScriptBidiTest {

    @Test
    fun urduAiSentenceWithArabicHonorificsAndZer_neverRoutesToArabicOnlyBlock() {
        val sentence = "درودِ پاک پڑھنا نہایت بابرکت عمل، اللہ تَعَالٰی کے قرب کا ذریعہ اور نبی کریم صَلَّى اللّٰهُ تَعَالٰی عَلَیْہِ وَسَلَّمَ سے سچی محبت کی علامت ہے۔"
        val heading = "1. درودِ پاک کی فضیلت اور اہمیت"

        assertFalse(MixedScriptBidiHelper.isPureStandaloneArabicBlock(sentence, AppLanguage.URDU))
        assertFalse(MixedScriptBidiHelper.isPureStandaloneArabicBlock(heading, AppLanguage.URDU))
        assertEquals(
            MixedScriptBidiHelper.ScriptKind.URDU_PROSE,
            MixedScriptBidiHelper.detectScriptKind(sentence, AppLanguage.URDU)
        )
        assertEquals(
            MixedScriptBidiHelper.ScriptKind.URDU_PROSE,
            MixedScriptBidiHelper.detectScriptKind(heading, AppLanguage.URDU)
        )
        // Inline Urdu words containing پ، چ، ڑ، ے must stay in Urdu font even with zer marks
        assertTrue(MixedScriptBidiHelper.isUrduRunInMixedText("درودِ پاک پڑھنا", preferUrduForArabicScript = true, wholeTextIsUrdu = true))
        assertTrue(MixedScriptBidiHelper.isUrduRunInMixedText("سچی محبت کی علامت ہے", preferUrduForArabicScript = true, wholeTextIsUrdu = true))
        assertTrue(MixedScriptBidiHelper.isUrduRunInMixedText("پاک", preferUrduForArabicScript = false, wholeTextIsUrdu = false))
    }

    @Test
    fun pureArabicVerse_stillDetectedAsArabicVerse() {
        val ayah = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"
        val durood = "صَلَّى اللّٰهُ تَعَالَى عَلَى مُحَمَّدٍ"

        assertTrue(MixedScriptBidiHelper.isPureStandaloneArabicBlock(ayah, AppLanguage.BANGLA))
        assertTrue(MixedScriptBidiHelper.isPureStandaloneArabicBlock(durood, AppLanguage.URDU))
        assertEquals(
            MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE,
            MixedScriptBidiHelper.detectScriptKind(ayah, AppLanguage.BANGLA)
        )
    }

    @Test
    fun banglaParagraphStartingWithArabic_staysBanglaLtrAndIsolatesInlineRtl() {
        val mixed = "سُبْحَانَ اللّٰهِ বলে তাসবীহ পড়ুন এবং এরপর দরূদ শরীফ পাঠ করুন।"
        assertEquals(
            MixedScriptBidiHelper.ScriptKind.BANGLA_PROSE,
            MixedScriptBidiHelper.detectScriptKind(mixed, AppLanguage.BANGLA)
        )
        assertFalse(MixedScriptBidiHelper.isPureStandaloneArabicBlock(mixed, AppLanguage.BANGLA))

        val isolated = MixedScriptBidiHelper.isolateMixedScriptForBidi(mixed, primaryIsRtl = false)
        assertTrue(isolated.contains("${MixedScriptBidiHelper.RLI}سُبْحَانَ اللّٰهِ${MixedScriptBidiHelper.PDI}"))
    }

    @Test
    fun urduHeadingWithNumber_isolatesEmbeddedLtrNumber() {
        val heading = "حصہ 1: بیدار ہونے، تہجد اور طلوعِ آفتاب سے پہلے کے اعمال"
        assertEquals(
            MixedScriptBidiHelper.ScriptKind.URDU_PROSE,
            MixedScriptBidiHelper.detectScriptKind(heading, AppLanguage.URDU)
        )
        val isolated = MixedScriptBidiHelper.isolateMixedScriptForBidi(heading, primaryIsRtl = true)
        assertTrue(isolated.contains("${MixedScriptBidiHelper.LRI}1${MixedScriptBidiHelper.PDI}"))
    }

    @Test
    fun namazTrackingLabels_localizeForUrduEnglishAndBangla() {
        assertEquals("فجر", HanafiPrayerSpecs.FAJR.label(AppLanguage.URDU))
        assertEquals("Fajr", HanafiPrayerSpecs.FAJR.label(AppLanguage.ENGLISH))
        assertEquals("ফজর", HanafiPrayerSpecs.FAJR.label(AppLanguage.BANGLA))

        assertEquals("فوت شدہ", PrayerFardStatus.MISSED.label(AppLanguage.URDU))
        assertEquals("Missed", PrayerFardStatus.MISSED.label(AppLanguage.ENGLISH))
        assertEquals("মিসড", PrayerFardStatus.MISSED.label(AppLanguage.BANGLA))

        assertEquals("ادا", PrayerFardStatus.PRAYED.shortBadgeLabel(AppLanguage.URDU))
        assertEquals("Done", PrayerFardStatus.PRAYED.shortBadgeLabel(AppLanguage.ENGLISH))
        assertEquals("আদায়", PrayerFardStatus.PRAYED.shortBadgeLabel(AppLanguage.BANGLA))
    }

    @Test
    fun namazReportView_labelsAndTabsLocalizeForAllLanguages() {
        assertEquals("آج کی رپورٹ", NamazReportView.DAILY.label(AppLanguage.URDU))
        assertEquals("Daily", NamazReportView.DAILY.label(AppLanguage.ENGLISH))
        assertEquals("আজকের রিপোর্ট", NamazReportView.DAILY.label(AppLanguage.BANGLA))

        assertEquals("روزانہ", NamazReportView.DAILY.tabLabel(AppLanguage.URDU))
        assertEquals("Daily", NamazReportView.DAILY.tabLabel(AppLanguage.ENGLISH))
        assertEquals("দৈনিক", NamazReportView.DAILY.tabLabel(AppLanguage.BANGLA))

        assertEquals("ہفتہ وار", NamazReportView.WEEKLY.tabLabel(AppLanguage.URDU))
        assertEquals("Weekly", NamazReportView.WEEKLY.tabLabel(AppLanguage.ENGLISH))
        assertEquals("সাপ্তাহিক", NamazReportView.WEEKLY.tabLabel(AppLanguage.BANGLA))

        assertEquals("ماہانہ", NamazReportView.MONTHLY.tabLabel(AppLanguage.URDU))
        assertEquals("Monthly", NamazReportView.MONTHLY.tabLabel(AppLanguage.ENGLISH))
        assertEquals("মাসিক", NamazReportView.MONTHLY.tabLabel(AppLanguage.BANGLA))
    }

    @Test
    fun urduParagraphGuard_protectsBookAndChatArabicSlotsFromWrongFont() {
        val urduWithDistinctLetters = "پانچ وقت کی نماز گناہوں کو مٹاتی ہے اور سچی توبہ چہرے پر نور پیدا کرتی ہے۔"
        val urduWithDanda = "درودِ پاک پڑھنا رحمت کا سبب ہے اور پڑوس میں خیر کی دعوت دینا اچھا عمل ہے۔"
        val pureArabicDua = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ"

        assertTrue(MixedScriptBidiHelper.isUrduParagraph(urduWithDistinctLetters))
        assertTrue(MixedScriptBidiHelper.isUrduParagraph(urduWithDanda))
        assertFalse(MixedScriptBidiHelper.isUrduParagraph(pureArabicDua))
    }
}
