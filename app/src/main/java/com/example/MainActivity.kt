package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.ShajrahApp
import com.example.util.TasbihVolumeBus
import com.example.widget.TasbihQuickTileService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        val openTasbihOnStart = intent?.getBooleanExtra(TasbihQuickTileService.EXTRA_OPEN_TASBIH, false) == true

        enableEdgeToEdge()
        setContent {
            ShajrahApp(openTasbihOnStart = openTasbihOnStart)
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (
            (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) &&
            TasbihVolumeBus.isListening()
        ) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                TasbihVolumeBus.emitIncrement()
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }
}

