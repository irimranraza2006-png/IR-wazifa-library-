package com.example

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.notifications.WazifaReminderScheduler
import com.example.ui.ShajrahApp
import com.example.util.CrashLogStore
import com.example.util.QuranVolumeKeyBridge
import com.example.util.VolumeKeyDirection
import com.example.widget.TasbihQuickTileService

class MainActivity : ComponentActivity() {
    private var launchToken by mutableIntStateOf(0)
    private var openTasbihOnStart by mutableStateOf(false)
    private var openNaykAamalOnStart by mutableStateOf(false)
    private var initialNaykDateKey by mutableStateOf<String?>(null)
    private var initialNaykWaqtKey by mutableStateOf<String?>(null)
    private var initialWaqtProfileId by mutableStateOf<String?>(null)
    private var openHijriPopupOnStart by mutableStateOf(false)
    private var openNewMoonDuaOnStart by mutableStateOf(false)
    private var openHijriTomorrowOnStart by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Capture unexpected crashes locally so users can share a debug report from Settings
        CrashLogStore.install(applicationContext)

        // Configure Firebase App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)
        consumeLaunchIntent(intent)

        enableEdgeToEdge()
        setContent {
            ShajrahApp(
                openTasbihOnStart = openTasbihOnStart,
                openNaykAamalOnStart = openNaykAamalOnStart,
                initialNaykAamalDateKey = initialNaykDateKey,
                initialNaykAamalWaqtKey = initialNaykWaqtKey,
                initialWaqtProfileId = initialWaqtProfileId,
                openHijriPopupOnStart = openHijriPopupOnStart,
                openHijriTomorrowOnStart = openHijriTomorrowOnStart,
                openNewMoonDuaOnStart = openNewMoonDuaOnStart,
                notificationLaunchToken = launchToken
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeLaunchIntent(intent)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (QuranVolumeKeyBridge.isActive()) {
            when (keyCode) {
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    QuranVolumeKeyBridge.dispatch(VolumeKeyDirection.DOWN)
                    return true
                }
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    QuranVolumeKeyBridge.dispatch(VolumeKeyDirection.UP)
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (QuranVolumeKeyBridge.isActive() &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP)
        ) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    private fun consumeLaunchIntent(targetIntent: Intent?) {
        openTasbihOnStart = targetIntent?.getBooleanExtra(TasbihQuickTileService.EXTRA_OPEN_TASBIH, false) == true
        val waqtId = targetIntent?.getStringExtra(WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE)
            ?.takeIf { it in ALLOWED_WAQT_PROFILES }
        initialWaqtProfileId = waqtId
        openHijriPopupOnStart = targetIntent?.getBooleanExtra(
            WazifaReminderScheduler.EXTRA_OPEN_HIJRI_POPUP,
            false
        ) == true
        openHijriTomorrowOnStart = openHijriPopupOnStart && targetIntent?.getBooleanExtra(
            WazifaReminderScheduler.EXTRA_OPEN_HIJRI_TOMORROW,
            false
        ) == true
        openNewMoonDuaOnStart = targetIntent?.getBooleanExtra(
            WazifaReminderScheduler.EXTRA_OPEN_NEW_MOON_DUA,
            false
        ) == true
        openNaykAamalOnStart = waqtId == null && targetIntent?.getBooleanExtra(
            WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL,
            false
        ) == true
        initialNaykDateKey = if (openNaykAamalOnStart) {
            targetIntent?.getStringExtra(WazifaReminderScheduler.EXTRA_NAYK_AAMAL_DATE)
        } else null
        initialNaykWaqtKey = if (openNaykAamalOnStart) {
            targetIntent?.getStringExtra(WazifaReminderScheduler.EXTRA_NAYK_AAMAL_WAQT)
        } else null
        launchToken++
    }

    companion object {
        private val ALLOWED_WAQT_PROFILES = setOf("fajr", "zuhr", "asr", "maghrib", "isha", "juma")
    }
}
