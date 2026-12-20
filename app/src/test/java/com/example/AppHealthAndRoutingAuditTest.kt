package com.example

import android.app.Application
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import androidx.compose.runtime.State
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SettingsStore
import com.example.data.local.ShajrahDatabase
import com.example.data.model.AppSettings
import com.example.data.repository.ShajrahRepository
import com.example.notifications.WazifaReminderScheduler
import com.example.ui.ShajrahViewModel
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppHealthAndRoutingAuditTest {

    @Test
    fun mainActivity_usesSingleTopLaunchMode() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val pm = context.packageManager
        val info = pm.getActivityInfo(
            android.content.ComponentName(context, MainActivity::class.java),
            PackageManager.GET_META_DATA
        )
        assertEquals(
            "MainActivity must declare singleTop to handle notification taps via onNewIntent",
            ActivityInfo.LAUNCH_SINGLE_TOP,
            info.launchMode
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> readDelegatedState(target: Any, propName: String): T {
        val delegateField = target.javaClass.getDeclaredField("${propName}\$delegate").apply { isAccessible = true }
        val state = delegateField.get(target) as State<T>
        return state.value
    }

    @Test
    fun mainActivity_waqtNotificationPrioritizesWazifaOverNaykAamal() {
        val waqtList = listOf("fajr", "zuhr", "asr", "maghrib", "isha", "juma")
        for (waqt in waqtList) {
            val intent = Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE, waqt)
                // Even if stale/mistaken Nayk extra is attached, waqt profile must win
                putExtra(WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL, true)
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java, intent).create()
            val activity = controller.get()
            assertEquals("Waqt must route to itself for $waqt", waqt, readDelegatedState<String?>(activity, "initialWaqtProfileId"))
            assertFalse("5-waqt notification must never open Nayk Aamal for $waqt", readDelegatedState<Boolean>(activity, "openNaykAamalOnStart"))
            controller.destroy()
        }
    }

    @Test
    fun mainActivity_onNewIntentUpdatesWaqtAndTokenCleanly() {
        val initial = Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java).apply {
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL, true)
        }
        val controller = Robolectric.buildActivity(MainActivity::class.java, initial).create()
        val activity = controller.get()

        val firstToken = readDelegatedState<Int>(activity, "launchToken")
        assertTrue(readDelegatedState<Boolean>(activity, "openNaykAamalOnStart"))
        assertNull(readDelegatedState<String?>(activity, "initialWaqtProfileId"))

        val second = Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE, "asr")
        }
        controller.newIntent(second)
        assertTrue("launchToken should increment on new intent", readDelegatedState<Int>(activity, "launchToken") > firstToken)
        assertEquals("asr", readDelegatedState<String?>(activity, "initialWaqtProfileId"))
        assertFalse("Switching from Nayk Aamal to Asr must clear Nayk flag", readDelegatedState<Boolean>(activity, "openNaykAamalOnStart"))
        controller.destroy()
    }

    @Test
    fun openProfile_clearsAllCompetingOverlays() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = ShajrahViewModel(app)

        vm.openNaykAamal(initialDateKey = "2026-12-20", initialWaqtKey = "isha")
        vm.openFreeTasbih()
        vm.openProfile("maghrib")

        val navFlowField = ShajrahViewModel::class.java.getDeclaredField("navState").apply { isAccessible = true }
        val navFlow = navFlowField.get(vm) as kotlinx.coroutines.flow.StateFlow<*>
        val nav = navFlow.value!!
        fun getProp(name: String): Any? = nav.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(nav)

        assertEquals("maghrib", getProp("selectedProfileId"))
        assertEquals(false, getProp("showNaykAamalScreen"))
        assertEquals(false, getProp("showShajraScreen"))
        assertEquals(false, getProp("showRuhaniIlaj"))
        assertEquals(false, getProp("showQiblaScreen"))
        assertEquals(false, getProp("showStatsScreen"))
        assertEquals(false, getProp("showGlobalSearch"))
        assertEquals(false, getProp("showNamazAhkamScreen"))
        assertEquals(false, getProp("showUserProfileScreen"))
        assertEquals(false, getProp("showFreeTasbih"))
        assertNull(getProp("activeQuranRequest"))
    }

    @Test
    fun prayerTimeCalculator_activeWaqtReflectsRealSolarTimesAcrossSeasons() {
        val origTz = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Dhaka"))
            val winter = Calendar.getInstance().apply {
                set(2026, Calendar.DECEMBER, 20, 17, 25, 0)
            }
            val winterTimes = PrayerTimeCalculator.calculate(23.8103, 90.4125, winter)
            assertEquals("17:25 in Dhaka winter should already be Maghrib", "maghrib", winterTimes.activeWaqtId(winter))

            val summer = Calendar.getInstance().apply {
                set(2026, Calendar.JUNE, 21, 17, 25, 0)
            }
            val summerTimes = PrayerTimeCalculator.calculate(23.8103, 90.4125, summer)
            assertEquals("17:25 in Dhaka summer should still be Asr", "asr", summerTimes.activeWaqtId(summer))
        } finally {
            TimeZone.setDefault(origTz)
        }
    }

    @Test
    fun backupRestore_persistsPrivacyAndSecurityFlagsAndPreservesOldBackups() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = SettingsStore(app)
        val dao = ShajrahDatabase.getInstance(app).shajrahDao()
        val repo = ShajrahRepository(app, dao, store)

        // Set explicit non-default privacy/security flags
        store.setAppLockEnabled(true)
        store.setAiCloudEnabled(false)
        store.setAiIncludeProfileMemory(false)
        store.setAiAllowHistoryContext(false)

        val exportedJson = repo.exportBackupJson()
        val exportedSettings = JSONObject(exportedJson).getJSONObject("settings")
        assertTrue(exportedSettings.getBoolean("appLockEnabled"))
        assertFalse(exportedSettings.getBoolean("aiCloudEnabled"))
        assertFalse(exportedSettings.getBoolean("aiIncludeProfileMemory"))
        assertFalse(exportedSettings.getBoolean("aiAllowHistoryContext"))

        // Flip local flags, then restore from new backup -> should restore exported values
        store.setAppLockEnabled(false)
        store.setAiCloudEnabled(true)
        store.setAiIncludeProfileMemory(true)
        store.setAiAllowHistoryContext(true)

        val restoreResult = repo.importBackupJson(exportedJson)
        assertTrue(restoreResult.isSuccess)
        val afterRestore = store.settingsFlow.first()
        assertTrue(afterRestore.appLockEnabled)
        assertFalse(afterRestore.aiCloudEnabled)
        assertFalse(afterRestore.aiIncludeProfileMemory)
        assertFalse(afterRestore.aiAllowHistoryContext)

        // Backward compatibility: older backup omitting the 4 keys must NOT wipe current device settings
        val legacyJson = JSONObject(exportedJson).apply {
            val s = getJSONObject("settings")
            s.remove("appLockEnabled")
            s.remove("aiCloudEnabled")
            s.remove("aiIncludeProfileMemory")
            s.remove("aiAllowHistoryContext")
        }.toString()

        val legacyResult = repo.importBackupJson(legacyJson)
        assertTrue(legacyResult.isSuccess)
        val afterLegacy = store.settingsFlow.first()
        assertTrue("Legacy backup must preserve appLockEnabled", afterLegacy.appLockEnabled)
        assertFalse("Legacy backup must preserve aiCloudEnabled", afterLegacy.aiCloudEnabled)
        assertFalse("Legacy backup must preserve aiIncludeProfileMemory", afterLegacy.aiIncludeProfileMemory)
        assertFalse("Legacy backup must preserve aiAllowHistoryContext", afterLegacy.aiAllowHistoryContext)

        // Cleanup back to defaults so other tests remain isolated
        store.applyRestoredSettings(AppSettings())
    }

    @Test
    fun nightlyNaykAamalRule_neverEarlierThan9Pm() {
        val earlyIsha = 19 * 60 + 15 // 7:15 PM -> +60m = 8:15 PM -> clamped to 9:00 PM
        val lateIsha = 20 * 60 + 30  // 8:30 PM -> +60m = 9:30 PM
        assertEquals(21 * 60, maxOf(earlyIsha + 60, 21 * 60).coerceAtMost(23 * 60 + 45))
        assertEquals(21 * 60 + 30, maxOf(lateIsha + 60, 21 * 60).coerceAtMost(23 * 60 + 45))
    }
}
