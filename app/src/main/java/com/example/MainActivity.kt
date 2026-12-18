package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.ShajrahApp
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
}
