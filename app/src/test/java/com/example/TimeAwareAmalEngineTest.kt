package com.example

import com.example.util.ActiveForbiddenWindow
import com.example.util.DailyPrayerTimes
import com.example.util.ForbiddenTimeType
import com.example.util.JummahPhase
import com.example.util.NaflWindow
import com.example.util.RightNowKind
import com.example.util.TimeAwareAmalEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class TimeAwareAmalEngineTest {

    // Sample Dhaka-like Hanafi schedule (minutes from midnight)
    // Fajr 05:10 (310), Sunrise 06:30 (390), Zuhr 12:00 (720),
    // Asr 15:45 (945), Maghrib 17:30 (1050), Isha 18:50 (1130)
    private val sampleTimes = DailyPrayerTimes(
        fajrMinutes = 310,
        sunriseMinutes = 390,
        zuhrMinutes = 720,
        asrMinutes = 945,
        maghribMinutes = 1050,
        ishaMinutes = 1130,
        qiblaDegrees = 277.6
    )

    @Test
    fun thursdayBeforeMaghribIsNotJummah() {
        // 17:10 (1030) is AFTER 5 PM old bug threshold, yet BEFORE 17:30 Maghrib!
        val phase = TimeAwareAmalEngine.resolveJummahPhase(
            dayOfWeek = Calendar.THURSDAY,
            nowMinutes = 1030,
            prayerTimes = sampleTimes
        )
        assertEquals(JummahPhase.NONE, phase)
    }

    @Test
    fun allFourJummahPhasesFollowActualPrayerTimes() {
        // Phase 1: Thu after Maghrib (17:35) and Fri pre-Fajr (04:00)
        assertEquals(
            JummahPhase.SHAB_E_JUMMAH,
            TimeAwareAmalEngine.resolveJummahPhase(Calendar.THURSDAY, 1055, sampleTimes)
        )
        assertEquals(
            JummahPhase.SHAB_E_JUMMAH,
            TimeAwareAmalEngine.resolveJummahPhase(Calendar.FRIDAY, 240, sampleTimes)
        )
        val shabUi = TimeAwareAmalEngine.buildJummahPhaseUi(JummahPhase.SHAB_E_JUMMAH, 1055, sampleTimes, Calendar.THURSDAY)
        assertNotNull(shabUi)
        assertFalse("Shab-e-Jummah must not show ghusl checklist", shabUi!!.checklist.any { it.id == "juma_ghusl" })
        assertFalse("Shab-e-Jummah must not push Surah Kahf as primary CTA", shabUi.showSurahKahfPrimary)

        // Phase 2: Fri Fajr..Pre-Zuhr (09:00 = 540)
        assertEquals(
            JummahPhase.FRIDAY_MORNING,
            TimeAwareAmalEngine.resolveJummahPhase(Calendar.FRIDAY, 540, sampleTimes)
        )
        val morningUi = TimeAwareAmalEngine.buildJummahPhaseUi(JummahPhase.FRIDAY_MORNING, 540, sampleTimes, Calendar.FRIDAY)
        assertTrue(morningUi!!.checklist.any { it.id == "juma_ghusl" })
        assertTrue(morningUi.showSurahKahfPrimary)

        // Phase 3: Fri Zuhr..Pre-Asr (13:00 = 780)
        assertEquals(
            JummahPhase.JUMMAH_WINDOW,
            TimeAwareAmalEngine.resolveJummahPhase(Calendar.FRIDAY, 780, sampleTimes)
        )

        // Phase 4: Fri Asr..Pre-Maghrib (17:00 = 1020) -> 30 min left to Maghrib
        assertEquals(
            JummahPhase.SAAT_UL_IJABAH,
            TimeAwareAmalEngine.resolveJummahPhase(Calendar.FRIDAY, 1020, sampleTimes)
        )
        assertEquals(
            30,
            TimeAwareAmalEngine.jummahPhaseRemainingMinutes(JummahPhase.SAAT_UL_IJABAH, 1020, sampleTimes, Calendar.FRIDAY)
        )

        // After Friday Maghrib -> Jummah ends (NONE)
        assertEquals(
            JummahPhase.NONE,
            TimeAwareAmalEngine.resolveJummahPhase(Calendar.FRIDAY, 1050, sampleTimes)
        )
    }

    @Test
    fun makruhWindowSuppressesNaflAndWinsRightNowPriority() {
        val sunriseMakruh = ActiveForbiddenWindow(
            type = ForbiddenTimeType.SUNRISE,
            startMinutes = sampleTimes.sunriseForbiddenStart,
            endMinutes = sampleTimes.sunriseForbiddenEnd,
            remainingMinutes = 10
        )
        assertEquals(
            NaflWindow.NONE,
            TimeAwareAmalEngine.resolveActiveNaflWindow(395, sampleTimes, sunriseMakruh)
        )
        val rec = TimeAwareAmalEngine.buildRightNowRecommendation(
            dayOfWeek = Calendar.FRIDAY,
            nowMinutes = 395,
            prayerTimes = sampleTimes,
            hijriDay = 10,
            hijriMonth = 3
        )
        assertEquals(RightNowKind.MAKRUH, rec.kind)
        assertTrue(rec.isMakruh)
    }

    @Test
    fun resolvesIshraqChashtAwwabinAndTahajjud() {
        assertEquals(NaflWindow.ISHRAQ, TimeAwareAmalEngine.resolveActiveNaflWindow(420, sampleTimes, null))
        assertEquals(NaflWindow.CHASHT, TimeAwareAmalEngine.resolveActiveNaflWindow(600, sampleTimes, null))
        assertEquals(NaflWindow.AWWABIN, TimeAwareAmalEngine.resolveActiveNaflWindow(1080, sampleTimes, null))
        assertEquals(NaflWindow.TAHAJJUD, TimeAwareAmalEngine.resolveActiveNaflWindow(250, sampleTimes, null))
    }

    @Test
    fun fastingRemindersRespectMaghribBoundary() {
        // Sunday after Maghrib -> prepare for Monday Sunnah fast
        val monEve = TimeAwareAmalEngine.detectFastingReminder(Calendar.SUNDAY, 1060, sampleTimes, hijriDay = 5)
        assertEquals("sunnah_fast_mon_eve", monEve?.id)

        // Hijri 12 after Maghrib -> tomorrow is 13 (Ayyam-e-Beed)
        val beedEve = TimeAwareAmalEngine.detectFastingReminder(Calendar.TUESDAY, 1060, sampleTimes, hijriDay = 12)
        assertEquals("ayyam_beed_eve", beedEve?.id)

        // Regular Tuesday noon -> no fasting reminder
        assertNull(TimeAwareAmalEngine.detectFastingReminder(Calendar.TUESDAY, 700, sampleTimes, hijriDay = 5))

        // Monday daytime after Fajr (e.g. 8:20 AM = 500 min) -> must hide fasting prep banner
        assertNull(TimeAwareAmalEngine.detectFastingReminder(Calendar.MONDAY, 500, sampleTimes, hijriDay = 13))

        // Monday pre-Fajr (e.g. 4:10 AM = 250 min) -> show Suhoor/niyyah reminder before Subh-e-Sadiq
        val beedSahri = TimeAwareAmalEngine.detectFastingReminder(Calendar.MONDAY, 250, sampleTimes, hijriDay = 13)
        assertEquals("ayyam_beed_sahri", beedSahri?.id)
    }

    @Test
    fun jummahPhaseIncludesFazilatHighlightsAndAdaptsToFemaleAndPauseModes() {
        val saatUi = TimeAwareAmalEngine.buildJummahPhaseUi(
            phase = JummahPhase.SAAT_UL_IJABAH,
            nowMinutes = 1000,
            prayerTimes = sampleTimes,
            dayOfWeek = Calendar.FRIDAY
        )
        assertNotNull(saatUi)
        assertTrue(saatUi!!.fazilatHighlights.any { it.tasbihTarget == 80 })
        assertTrue(saatUi.fazilatHighlights.any { it.tasbihTarget == 1000 })

        val femaleMorning = TimeAwareAmalEngine.buildJummahPhaseUi(
            phase = JummahPhase.FRIDAY_MORNING,
            nowMinutes = 540,
            prayerTimes = sampleTimes,
            dayOfWeek = Calendar.FRIDAY,
            isFemale = true,
            isExcusedPause = false
        )
        assertNotNull(femaleMorning)
        assertFalse("Female morning checklist must not push going to Masjid", femaleMorning!!.checklist.any { it.id == "juma_early" })

        val femaleWindow = TimeAwareAmalEngine.buildJummahPhaseUi(
            phase = JummahPhase.JUMMAH_WINDOW,
            nowMinutes = 780,
            prayerTimes = sampleTimes,
            dayOfWeek = Calendar.FRIDAY,
            isFemale = true,
            isExcusedPause = false
        )
        assertTrue(femaleWindow!!.checklist.any { it.id == "juma_zuhr_home" })

        val pausedRec = TimeAwareAmalEngine.buildRightNowRecommendation(
            dayOfWeek = Calendar.MONDAY,
            nowMinutes = 600,
            prayerTimes = sampleTimes,
            hijriDay = 15,
            hijriMonth = 7,
            specialDayHeadline = "১৫ই রজব: ইমাম জাফর সাদিক",
            isFemale = true,
            isExcusedPause = true
        )
        assertEquals("Paused mode skips Nafl & Fasting and shows Occasion", RightNowKind.OCCASION, pausedRec.kind)
    }
}
