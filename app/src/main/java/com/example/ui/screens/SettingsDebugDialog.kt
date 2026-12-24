package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.IslamicContentBank
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.CrashLogStore

@Composable
internal fun SettingsDebugLogDialog(
    context: Context,
    lang: AppLanguage,
    clipboard: ClipboardManager,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val diagnosticText = remember { CrashLogStore.buildDiagnosticSummary(context) }
    val hasCrash = remember { CrashLogStore.hasCrashReport(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        titleContentColor = colors.titleText,
        textContentColor = colors.bodyText,
        title = {
            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> "ডিবাগ ও ক্র্যাশ লগ"
                    AppLanguage.URDU -> "ڈیبگ اور کریش لاگ"
                    AppLanguage.ENGLISH -> "Debug & Crash Log"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = diagnosticText,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = colors.bodyText
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    clipboard.setText(AnnotatedString(diagnosticText))
                    val waIntent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/${IslamicContentBank.DEVELOPER_WHATSAPP_DIGITS}?text=${Uri.encode(diagnosticText.take(1800))}")
                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    runCatching { context.startActivity(waIntent) }
                        .onFailure { err -> Log.w("SettingsDebugDialog", "WhatsApp unavailable for crash report", err) }
                    onDismiss()
                },
                modifier = Modifier.testTag("debug_log_send_btn")
            ) {
                Text(
                    when (lang) {
                        AppLanguage.BANGLA -> "কপি ও পাঠান"
                        AppLanguage.URDU -> "کاپی اور بھیجیں"
                        AppLanguage.ENGLISH -> "Copy & Send"
                    }
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (hasCrash) {
                    TextButton(
                        onClick = {
                            CrashLogStore.clearLastCrashReport(context)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("debug_log_clear_btn")
                    ) {
                        Text(
                            when (lang) {
                                AppLanguage.BANGLA -> "মুছুন"
                                AppLanguage.URDU -> "صاف کریں"
                                AppLanguage.ENGLISH -> "Clear"
                            }
                        )
                    }
                }
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(diagnosticText))
                        onDismiss()
                    }
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.BANGLA -> "কপি"
                            AppLanguage.URDU -> "کاپی"
                            AppLanguage.ENGLISH -> "Copy"
                        }
                    )
                }
            }
        }
    )
}
