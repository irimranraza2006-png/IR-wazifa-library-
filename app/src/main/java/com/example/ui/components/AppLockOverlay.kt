package com.example.ui.components

import com.example.ui.theme.contrastOnAccent

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.ui.theme.LocalLiquidGlassColors

/**
 * Checks whether the user's device has a secure lock screen (biometric/PIN/pattern/password).
 */
fun isDeviceSecureLockAvailable(context: Context): Boolean {
    val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return false
    return km.isDeviceSecure
}

/**
 * System biometric/device-credential lock overlay using Android KeyguardManager.
 * Requires no extra libraries and never locks out users if no screen lock is configured.
 */
@Composable
fun AppLockOverlay(
    language: AppLanguage,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalLiquidGlassColors.current
    var authFailed by remember { mutableStateOf(false) }

    val authLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            authFailed = false
            onUnlocked()
        } else {
            authFailed = true
        }
    }

    fun launchSystemUnlock() {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (km == null || !km.isDeviceSecure) {
            // Never permanently lock out users on devices without a screen lock
            onUnlocked()
            return
        }
        val title = when (language) {
            AppLanguage.BANGLA -> "IR Wazifa Library আনলক করুন"
            AppLanguage.URDU -> "IR Wazifa Library ان لاک کریں"
            AppLanguage.ENGLISH -> "Unlock IR Wazifa Library"
        }
        val desc = when (language) {
            AppLanguage.BANGLA -> "আপনার ব্যক্তিগত নোট ও আমল সুরক্ষিত রাখতে ফিঙ্গারপ্রিন্ট বা পিন ব্যবহার করুন"
            AppLanguage.URDU -> "اپنے ذاتی نوٹس اور اعمال محفوظ رکھنے کے لیے تصدیق کریں"
            AppLanguage.ENGLISH -> "Verify with fingerprint, face, or PIN to access your notes & amals"
        }
        @Suppress("DEPRECATION")
        val intent = km.createConfirmDeviceCredentialIntent(title, desc)
        if (intent != null) {
            runCatching { authLauncher.launch(intent) }.onFailure { authFailed = true }
        } else {
            onUnlocked()
        }
    }

    LaunchedEffect(Unit) {
        launchSystemUnlock()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.16f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .testTag("app_lock_overlay"),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            cornerRadius = 26.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.40f),
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.26f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (authFailed) Icons.Filled.Lock else Icons.Filled.Fingerprint,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "অ্যাপ লক সক্রিয়"
                        AppLanguage.URDU -> "ایپ لاک فعال ہے"
                        AppLanguage.ENGLISH -> "App Locked"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> if (authFailed) {
                            "যাচাইকরণ সম্পন্ন হয়নি। পুনরায় চেষ্টা করুন।"
                        } else {
                            "আপনার ব্যক্তিগত নোট, বুকমার্ক ও আমল সুরক্ষিত রাখতে আনলক করুন।"
                        }
                        AppLanguage.URDU -> if (authFailed) {
                            "تصدیق مکمل نہیں ہوئی۔ دوبارہ کوشش کریں۔"
                        } else {
                            "اپنے ذاتی نوٹس اور اعمال تک رسائی کے لیے ان لاک کریں۔"
                        }
                        AppLanguage.ENGLISH -> if (authFailed) {
                            "Authentication was canceled. Tap below to try again."
                        } else {
                            "Unlock with biometric or screen lock to protect your personal notes & logs."
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mutedText,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = { launchSystemUnlock() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("app_lock_unlock_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Fingerprint,
                        contentDescription = null,
                        tint = colors.primaryAccent.contrastOnAccent(),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "আনলক করুন"
                            AppLanguage.URDU -> "ان لاک کریں"
                            AppLanguage.ENGLISH -> "Unlock"
                        },
                        color = colors.primaryAccent.contrastOnAccent(),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
