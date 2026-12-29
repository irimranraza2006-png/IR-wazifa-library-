package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent

data class BatchOfflineDownloadState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isCompleted: Boolean = false,
    val wifiOnly: Boolean = true,
    val waitingForWifi: Boolean = false,
    val targetLanguage: AppLanguage = AppLanguage.BANGLA,
    val phaseLabel: String = "",
    val currentTitle: String = "",
    val completedCount: Int = 0,
    val skippedCount: Int = 0,
    val failedCount: Int = 0,
    val totalCount: Int = 0,
    val statusMessage: String? = null
) {
    val processedCount: Int
        get() = completedCount + skippedCount + failedCount

    val progressFraction: Float
        get() = if (totalCount <= 0) 0f else (processedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    val isActiveOrPaused: Boolean
        get() = isRunning || isPaused || waitingForWifi
}

@Composable
fun BatchOfflineDownloadBanner(
    state: BatchOfflineDownloadState,
    language: AppLanguage,
    onOpenDialog: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val accent = if (state.waitingForWifi) colors.secondaryAccent else colors.primaryAccent
    val percent = (state.progressFraction * 100f).toInt().coerceIn(0, 100)

    Surface(
        onClick = onOpenDialog,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.16f else 0.09f),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.40f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("batch_offline_progress_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (state.waitingForWifi) Icons.Filled.Wifi else Icons.Filled.CloudDownload,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = when {
                            state.waitingForWifi -> when (language) {
                                AppLanguage.BANGLA -> "ওয়াইফাইয়ের অপেক্ষায় পজ করা আছে"
                                AppLanguage.URDU -> "وائی فائی کے انتظار میں موقوف"
                                AppLanguage.ENGLISH -> "Paused — waiting for Wi-Fi"
                            }
                            state.isPaused -> when (language) {
                                AppLanguage.BANGLA -> "অফলাইন ডাউনলোড পজ আছে (${formatDigits(percent, language)}%)"
                                AppLanguage.URDU -> "ڈاؤن لوڈ موقوف ہے (${formatDigits(percent, language)}%)"
                                AppLanguage.ENGLISH -> "Offline download paused ($percent%)"
                            }
                            else -> "${state.phaseLabel.ifBlank {
                                when (language) {
                                    AppLanguage.BANGLA -> "অফলাইনে সংরক্ষণ চলছে"
                                    AppLanguage.URDU -> "آف لائن محفوظ ہو رہا ہے"
                                    AppLanguage.ENGLISH -> "Downloading offline"
                                }
                            }} • ${formatDigits(percent, language)}%"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (state.currentTitle.isNotBlank()) {
                        Text(
                            text = state.currentTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("batch_offline_banner_pause_btn")
                ) {
                    Icon(
                        imageVector = if (state.isPaused || state.waitingForWifi) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { state.progressFraction },
                color = accent,
                trackColor = colors.glassBorder.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 6.dp)
                    .height(4.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun BatchOfflineDownloadDialog(
    state: BatchOfflineDownloadState,
    defaultLanguage: AppLanguage,
    onStart: (AppLanguage, Boolean) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val appLang = LocalAppSettings.current.language
    var selectedLang by remember(state.isActiveOrPaused, defaultLanguage) {
        mutableStateOf(if (state.isActiveOrPaused) state.targetLanguage else defaultLanguage)
    }
    var wifiOnly by remember(state.wifiOnly) { mutableStateOf(state.wifiOnly) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.36f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("batch_offline_download_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDownload,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (appLang) {
                                AppLanguage.BANGLA -> "এক ক্লিকে সব অফলাইন ডাউনলোড"
                                AppLanguage.URDU -> "ایک کلک میں سب آف لائن ڈاؤن لوڈ"
                                AppLanguage.ENGLISH -> "Download All Offline"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = when (appLang) {
                                AppLanguage.BANGLA -> "সব হাদিস প্যাক ও নির্বাচিত ভাষার অনুবাদ ক্যাশ"
                                AppLanguage.URDU -> "تمام حدیث پیکس اور منتخب زبان کے تراجم"
                                AppLanguage.ENGLISH -> "All hadith packs & chapter translations"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = colors.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Target Language Picker
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (appLang) {
                            AppLanguage.BANGLA -> "ভাষা নির্বাচন করুন"
                            AppLanguage.URDU -> "زبان منتخب کریں"
                            AppLanguage.ENGLISH -> "Choose language"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { langOption ->
                            val selected = selectedLang == langOption
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) {
                                    colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                                } else {
                                    colors.glassSurface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colors.primaryAccent else colors.glassBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !state.isActiveOrPaused) { selectedLang = langOption }
                                    .testTag("batch_dl_lang_${langOption.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
                                    Text(
                                        text = langOption.nativeLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) colors.primaryAccent else colors.bodyText,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Wi-Fi Only Switch
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(0.85.dp, colors.glassBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Wifi,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(19.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (appLang) {
                                    AppLanguage.BANGLA -> "শুধু ওয়াইফাইয়ে ডাউনলোড"
                                    AppLanguage.URDU -> "صرف وائی فائی پر ڈاؤن لوڈ"
                                    AppLanguage.ENGLISH -> "Wi-Fi only"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = when (appLang) {
                                    AppLanguage.BANGLA -> "রাতে ওয়াইফাই চালু রেখে নিরাপদে নামান"
                                    AppLanguage.URDU -> "رات کو وائی فائی پر سکون سے محفوظ کریں"
                                    AppLanguage.ENGLISH -> "Safe overnight download without mobile data"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Switch(
                            checked = wifiOnly,
                            onCheckedChange = { enabled ->
                                wifiOnly = enabled
                                onToggleWifiOnly(enabled)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = colors.primaryAccent),
                            modifier = Modifier.testTag("batch_dl_wifi_only_switch")
                        )
                    }
                }

                // Progress or Reassuring Info
                if (state.isActiveOrPaused || state.isCompleted) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(
                            0.9.dp,
                            if (state.isCompleted) colors.doneAccent.copy(alpha = 0.45f)
                            else colors.primaryAccent.copy(alpha = 0.30f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (state.isCompleted) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = colors.doneAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = state.phaseLabel.ifBlank {
                                            when (appLang) {
                                                AppLanguage.BANGLA -> "সম্পন্ন হয়েছে"
                                                AppLanguage.URDU -> "مکمل ہو گیا"
                                                AppLanguage.ENGLISH -> "Completed"
                                            }
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (state.isCompleted) colors.doneAccent else colors.titleText,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${formatDigits(state.processedCount, appLang)} / ${formatDigits(state.totalCount, appLang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { if (state.isCompleted) 1f else state.progressFraction },
                                color = if (state.isCompleted) colors.doneAccent else colors.primaryAccent,
                                trackColor = colors.glassBorder.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                            if (state.currentTitle.isNotBlank()) {
                                Text(
                                    text = state.currentTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = when (appLang) {
                                    AppLanguage.BANGLA -> "নতুন: ${formatDigits(state.completedCount, appLang)} • আগে থেকে ছিল: ${formatDigits(state.skippedCount, appLang)}${if (state.failedCount > 0) " • ব্যর্থ: ${formatDigits(state.failedCount, appLang)}" else ""}"
                                    AppLanguage.URDU -> "نئے: ${formatDigits(state.completedCount, appLang)} • پہلے سے موجود: ${formatDigits(state.skippedCount, appLang)}${if (state.failedCount > 0) " • ناکام: ${formatDigits(state.failedCount, appLang)}" else ""}"
                                    AppLanguage.ENGLISH -> "Saved: ${state.completedCount} • Already offline: ${state.skippedCount}${if (state.failedCount > 0) " • Failed: ${state.failedCount}" else ""}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.bodyText
                            )
                            state.statusMessage?.takeIf { it.isNotBlank() }?.let { msg ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.waitingForWifi) colors.secondaryAccent else colors.mutedText
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = when (appLang) {
                            AppLanguage.BANGLA -> "আগে থেকে থাকা বই ও হাদিস প্যাক স্বয়ংক্রিয়ভাবে স্কিপ হবে। ডায়ালগ বন্ধ করলেও ব্যাকগ্রাউন্ডে নিরাপদে চলবে।"
                            AppLanguage.URDU -> "پہلے سے محفوظ کتب اور حدیث پیکس خودکار چھوڑ دیے جائیں گے۔ ڈائیلاگ بند کرنے پر بھی پسِ منظر میں جاری رہے گا۔"
                            AppLanguage.ENGLISH -> "Already-saved books and hadith packs are skipped automatically. Continues smoothly even if you close this dialog."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }

                // Action Buttons
                if (state.isActiveOrPaused) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("batch_dl_cancel_btn")
                        ) {
                            Text(
                                text = when (appLang) {
                                    AppLanguage.BANGLA -> "বাতিল"
                                    AppLanguage.URDU -> "منسوخ"
                                    AppLanguage.ENGLISH -> "Cancel"
                                },
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Button(
                            onClick = { if (state.isPaused || state.waitingForWifi) onResume() else onPause() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryAccent,
                                contentColor = colors.primaryAccent.contrastOnAccent()
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("batch_dl_pause_resume_btn")
                        ) {
                            Icon(
                                imageVector = if (state.isPaused || state.waitingForWifi) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isPaused || state.waitingForWifi) {
                                    when (appLang) {
                                        AppLanguage.BANGLA -> "চালু করুন"
                                        AppLanguage.URDU -> "جاری رکھیں"
                                        AppLanguage.ENGLISH -> "Resume"
                                    }
                                } else {
                                    when (appLang) {
                                        AppLanguage.BANGLA -> "পজ"
                                        AppLanguage.URDU -> "وقفہ"
                                        AppLanguage.ENGLISH -> "Pause"
                                    }
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = when (appLang) {
                                    AppLanguage.BANGLA -> "বন্ধ"
                                    AppLanguage.URDU -> "بند کریں"
                                    AppLanguage.ENGLISH -> "Close"
                                },
                                color = colors.mutedText
                            )
                        }
                        Button(
                            onClick = { onStart(selectedLang, wifiOnly) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryAccent,
                                contentColor = colors.primaryAccent.contrastOnAccent()
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("batch_dl_start_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (appLang) {
                                    AppLanguage.BANGLA -> "ডাউনলোড শুরু করুন"
                                    AppLanguage.URDU -> "ڈاؤن لوڈ شروع کریں"
                                    AppLanguage.ENGLISH -> "Start Download"
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
