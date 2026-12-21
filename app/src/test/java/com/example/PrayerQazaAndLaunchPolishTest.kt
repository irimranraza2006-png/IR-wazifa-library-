package com.example

import com.example.data.local.NamazDailyLogEntity
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerFardStatus
import com.example.notifications.WazifaReminderScheduler
import com.example.util.PrayerQazaMotivationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerQazaAndLaunchPolishTest {

    @Test
    fun previousWaqtTransitionsMatchHanafiDailyOrder() {
        assertNull(PrayerQazaMotivationHelper.previousWaqtId("fajr"))
        assertEquals("fajr", PrayerQazaMotivationHelper.previousWaqtId("zuhr"))
        assertEquals("zuhr", PrayerQazaMotivationHelper.previousWaqtId("asr"))
        assertEquals("asr", PrayerQazaMotivationHelper.previousWaqtId("maghrib"))
        assertEquals("maghrib", PrayerQazaMotivationHelper.previousWaqtId("isha"))
    }

    @Test
    fun missedPreviousWaqtDetectedWhenPendingOrMissed() {
        val logs = mapOf(
            "fajr" to NamazDailyLogEntity(
                dateKey = "2026-12-21",
                waqtId = "fajr",
                fardStatus = PrayerFardStatus.MISSED.key
            )
        )
        val info = PrayerQazaMotivationHelper.findMissedPreviousWaqt(
            currentWaqtId = "zuhr",
            todayLogsByWaqt = logs,
            isFemalePaused = false
        )
        assertNotNull(info)
        assertEquals("fajr", info?.missedWaqtId)
        assertTrue(
            PrayerQazaMotivationHelper.formatWarningTitle(info!!, AppLanguage.BANGLA).contains("ফজর")
        )
    }

    @Test
    fun missedPreviousWaqtSuppressedWhenPrayedOrQazaConfirmedOrFemalePaused() {
        val prayedLogs = mapOf(
            "zuhr" to NamazDailyLogEntity(
                dateKey = "2026-12-21",
                waqtId = "zuhr",
                fardStatus = PrayerFardStatus.PRAYED.key
            )
        )
        assertNull(
            PrayerQazaMotivationHelper.findMissedPreviousWaqt("asr", prayedLogs, isFemalePaused = false)
        )

        val qazaDoneLogs = mapOf(
            "zuhr" to NamazDailyLogEntity(
                dateKey = "2026-12-21",
                waqtId = "zuhr",
                fardStatus = PrayerFardStatus.QAZA_CONFIRMED.key
            )
        )
        assertNull(
            PrayerQazaMotivationHelper.findMissedPreviousWaqt("asr", qazaDoneLogs, isFemalePaused = false)
        )

        val missedLogs = mapOf(
            "zuhr" to NamazDailyLogEntity(
                dateKey = "2026-12-21",
                waqtId = "zuhr",
                fardStatus = PrayerFardStatus.MISSED.key
            )
        )
        assertNull(
            PrayerQazaMotivationHelper.findMissedPreviousWaqt("asr", missedLogs, isFemalePaused = true)
        )
    }

    @Test
    fun prayerRemindersFollowHonorificAndNoTransliterationRules() {
        assertTrue(PrayerQazaMotivationHelper.prayerReminders.isNotEmpty())
        PrayerQazaMotivationHelper.prayerReminders.forEach { h ->
            val combined = listOf(h.arabicLine, h.textBn, h.textUr, h.textEn, h.sourceBn, h.sourceUr).joinToString(" ")
            assertFalse("Must not use ﷺ ligature: ${h.id}", combined.contains("ﷺ"))
            assertFalse("Must not use (সাঃ): ${h.id}", combined.contains("(সাঃ)"))
            assertFalse("Must not use (রা.): ${h.id}", combined.contains("(রা.)"))
            assertFalse("Must not use (রহ.): ${h.id}", combined.contains("(রহ.)"))
            assertFalse("Must not include transliteration: ${h.id}", combined.contains("উচ্চারণ:"))
        }
    }

    @Test
    fun notificationChannelsAndActionsAreDistinct() {
        assertTrue(WazifaReminderScheduler.CHANNEL_ID != WazifaReminderScheduler.CHANNEL_WAZIFA_QUIET_ID)
        assertTrue(WazifaReminderScheduler.CHANNEL_ID != WazifaReminderScheduler.CHANNEL_QAZA_GENTLE_ID)
        assertTrue(WazifaReminderScheduler.ACTION_MARK_WAQT_PRAYED != WazifaReminderScheduler.ACTION_SNOOZE_WAQT)
    }

    @Test
    fun dailyHadithsCoverAllTwelveHijriMonthsWithoutBannedTokens() {
        assertTrue(PrayerQazaMotivationHelper.prayerReminders.size >= 60)
        val coveredMonths = mutableSetOf<Int>()
        for (hijriMonth in 1..12) {
            val picked = PrayerQazaMotivationHelper.dailyHadithForDate(hijriMonth = hijriMonth, dayOfYear = 2)
            assertTrue(picked.arabicLine.isNotBlank())
            assertTrue(picked.textBn.isNotBlank())
            assertTrue(picked.textUr.isNotBlank())
            assertTrue(picked.textEn.isNotBlank())
            if (picked.hijriMonth == hijriMonth) {
                coveredMonths.add(hijriMonth)
            }
            val generalPicked = PrayerQazaMotivationHelper.dailyHadithForDate(hijriMonth = hijriMonth, dayOfYear = 1)
            assertTrue(generalPicked.textBn.isNotBlank())
        }
        assertEquals((1..12).toSet(), coveredMonths)

        PrayerQazaMotivationHelper.prayerReminders.forEach { h ->
            val combined = listOf(h.arabicLine, h.textBn, h.textUr, h.textEn, h.sourceBn, h.sourceUr).joinToString(" ")
            assertFalse("Must not use ﷺ ligature: ${h.id}", combined.contains("ﷺ"))
            assertFalse("Must not use (সাঃ): ${h.id}", combined.contains("(সাঃ)"))
            assertFalse("Must not use (সা.): ${h.id}", combined.contains("(সা.)"))
            assertFalse("Must not include transliteration: ${h.id}", combined.contains("উচ্চারণ:"))
        }
    }
}
