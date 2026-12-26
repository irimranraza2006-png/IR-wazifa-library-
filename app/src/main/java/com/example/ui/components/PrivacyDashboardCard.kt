package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrivacyDashboardCard(
    settings: AppSettings,
    catalogVersion: Int,
    catalogBookCount: Int,
    catalogItemCount: Int,
    isFromOnlineCatalog: Boolean,
    isCheckingContentUpdate: Boolean,
    contentUpdateStatusText: String?,
    onSetAppLockEnabled: (Boolean) -> Unit,
    onSetAiCloudEnabled: (Boolean) -> Unit,
    onSetAiIncludeProfileMemory: (Boolean) -> Unit,
    onSetAiAllowHistoryContext: (Boolean) -> Unit,
    onClearAiData: () -> Unit,
    onCheckContentUpdates: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current
    val lang = settings.language
    val deviceSecure = isDeviceSecureLockAvailable(context)
    var expanded by remember { mutableStateOf(false) }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("privacy_dashboard_card"),
        cornerRadius = 20.dp,
        strongSurface = expanded,
        borderColor = if (expanded) colors.primaryAccent.copy(alpha = 0.45f) else colors.glassBorder,
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("privacy_dashboard_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "প্রাইভেসি ও নিরাপত্তা ড্যাশবোর্ড"
                            AppLanguage.URDU -> "پرائیویسی اور سیکیورٹی ڈیش بورڈ"
                            AppLanguage.ENGLISH -> "Privacy & Security Dashboard"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "অ্যাপ লক, এআই ডেটা নিয়ন্ত্রণ ও কনটেন্ট আপডেট"
                            AppLanguage.URDU -> "ایپ لاک، اے آئی ڈیٹا کنٹرول اور مواد اپڈیٹ"
                            AppLanguage.ENGLISH -> "App lock, AI data controls & live catalog updates"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = colors.mutedText
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.55f))

            // 1. App Lock (Biometric / Device Credential)
            PrivacyToggleRow(
                icon = Icons.Filled.Fingerprint,
                title = when (lang) {
                    AppLanguage.BANGLA -> "অ্যাপ লক (ফিঙ্গারপ্রিন্ট / পিন)"
                    AppLanguage.URDU -> "ایپ لاک (فنگرپرنٹ / پن)"
                    AppLanguage.ENGLISH -> "App Lock (Biometric / PIN)"
                },
                subtitle = when {
                    !deviceSecure -> when (lang) {
                        AppLanguage.BANGLA -> "ফোনে স্ক্রিন লক সেট করা নেই। আগে ফোনের সেটিংস থেকে পিন বা ফিঙ্গারপ্রিন্ট চালু করুন।"
                        AppLanguage.URDU -> "فون میں اسکرین لاک فعال نہیں ہے۔"
                        AppLanguage.ENGLISH -> "Set up a phone PIN or fingerprint in device settings first."
                    }
                    else -> when (lang) {
                        AppLanguage.BANGLA -> "অ্যাপ খোলার সময় ব্যক্তিগত নোট, বুকমার্ক ও লগ সুরক্ষিত রাখতে যাচাই করবে।"
                        AppLanguage.URDU -> "ایپ کھولتے وقت ذاتی نوٹس اور ڈیٹا محفوظ رکھنے کے لیے تصدیق کرے گا۔"
                        AppLanguage.ENGLISH -> "Protects your private notes, bookmarks, and logs when opening the app."
                    }
                },
                checked = settings.appLockEnabled && deviceSecure,
                enabled = deviceSecure,
                switchTag = "privacy_app_lock_switch",
                onCheckedChange = { enable ->
                    if (enable && !deviceSecure) {
                        onShowMessage(
                            when (lang) {
                                AppLanguage.BANGLA -> "আগে ফোনের সেটিংস থেকে স্ক্রিন লক চালু করুন"
                                AppLanguage.URDU -> "پہلے فون کی سیٹنگ سے اسکرین لاک فعال کریں"
                                AppLanguage.ENGLISH -> "Please enable a screen lock on your device first"
                            }
                        )
                    } else {
                        onSetAppLockEnabled(enable)
                    }
                }
            )

            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

            // 2. AI Data Controls
            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> "রূহানী এআই ডেটা নিয়ন্ত্রণ"
                    AppLanguage.URDU -> "روحانی اے آئی ڈیٹا کنٹرول"
                    AppLanguage.ENGLISH -> "Ruhani AI Data Controls"
                },
                style = MaterialTheme.typography.labelLarge,
                color = colors.primaryAccent,
                fontWeight = FontWeight.Bold
            )

            PrivacyToggleRow(
                icon = Icons.Filled.Psychology,
                title = when (lang) {
                    AppLanguage.BANGLA -> "অনলাইন ক্লাউড এআই চালু"
                    AppLanguage.URDU -> "آن لائن کلاؤڈ اے آئی"
                    AppLanguage.ENGLISH -> "Allow Online Cloud AI"
                },
                subtitle = when (lang) {
                    AppLanguage.BANGLA -> "বন্ধ করলে কোনো প্রশ্ন বাইরে পাঠানো হবে না; শুধু অফলাইন কিতাব থেকে উত্তর দেবে।"
                    AppLanguage.URDU -> "بند کرنے پر کوئی سوال باہر نہیں جائے گا؛ صرف آف لائن کتابوں سے جواب ملے گا۔"
                    AppLanguage.ENGLISH -> "When off, zero queries leave your device; AI answers strictly from local books."
                },
                checked = settings.aiCloudEnabled,
                switchTag = "privacy_ai_cloud_switch",
                onCheckedChange = onSetAiCloudEnabled
            )

            PrivacyToggleRow(
                icon = Icons.Filled.Memory,
                title = when (lang) {
                    AppLanguage.BANGLA -> "ব্যক্তিগত মেমোরি ব্যবহার"
                    AppLanguage.URDU -> "ذاتی میموری استعمال"
                    AppLanguage.ENGLISH -> "Share Saved Memories with AI"
                },
                subtitle = when (lang) {
                    AppLanguage.BANGLA -> "চালু থাকলে প্রাসঙ্গিক পছন্দসমূহ উত্তর তৈরিতে সাহায্য করবে।"
                    AppLanguage.URDU -> "آن رہنے پر محفوظ کردہ ترجیحات بہتر جواب میں مدد دیتی ہیں۔"
                    AppLanguage.ENGLISH -> "Include your saved preferences when generating personalized guidance."
                },
                checked = settings.aiIncludeProfileMemory,
                enabled = settings.aiCloudEnabled,
                switchTag = "privacy_ai_memory_switch",
                onCheckedChange = onSetAiIncludeProfileMemory
            )

            PrivacyToggleRow(
                icon = Icons.Filled.History,
                title = when (lang) {
                    AppLanguage.BANGLA -> "পূর্ববর্তী চ্যাট কনটেক্সট"
                    AppLanguage.URDU -> "گزشتہ چیٹ حوالہ"
                    AppLanguage.ENGLISH -> "Send Chat History Context"
                },
                subtitle = when (lang) {
                    AppLanguage.BANGLA -> "বন্ধ করলে প্রতিটি প্রশ্ন আলাদাভাবে নেওয়া হবে, পুরোনো চ্যাট পাঠানো হবে না।"
                    AppLanguage.URDU -> "بند کرنے پر پرانی گفتگو اے آئی کو نہیں بھیجی جائے گی۔"
                    AppLanguage.ENGLISH -> "When off, each question is sent standalone without earlier messages."
                },
                checked = settings.aiAllowHistoryContext,
                enabled = settings.aiCloudEnabled,
                switchTag = "privacy_ai_history_switch",
                onCheckedChange = onSetAiAllowHistoryContext
            )

            OutlinedButton(
                onClick = onClearAiData,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("privacy_clear_ai_data_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteSweep,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "  এআই চ্যাট হিস্ট্রি ও মেমোরি মুছুন"
                        AppLanguage.URDU -> "  اے آئی ہسٹری اور میموری صاف کریں"
                        AppLanguage.ENGLISH -> "  Clear AI History & Memories"
                    },
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> "স্বচ্ছতা নোট: AI চ্যাট হিস্ট্রি ও মেমোরি কেবল আপনার ফোনেই সংরক্ষিত হয়, কখনো Firestore ক্লাউডে আপলোড হয় না—তাই ডিলিট করলে এটি পুরোপুরি মুছে যায়।"
                    AppLanguage.URDU -> "نوٹ: اے آئی چیٹ ہسٹری اور میموری صرف آپ کے فون میں محفوظ ہوتی ہیں، کلاؤڈ پر اپلوڈ نہیں ہوتیں۔"
                    AppLanguage.ENGLISH -> "Privacy note: AI chat history & memories are stored strictly on this device (never uploaded to Firestore), so clearing removes them completely."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )

            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

            // 3. Dynamic Content Update System (no APK update required)
            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> "কিতাব ও কনটেন্ট আপডেট সিস্টেম"
                    AppLanguage.URDU -> "کتاب اور مواد اپڈیٹ سسٹم"
                    AppLanguage.ENGLISH -> "Live Content Update System"
                },
                style = MaterialTheme.typography.labelLarge,
                color = colors.primaryAccent,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.glassSurface,
                border = BorderStroke(0.9.dp, colors.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = colors.doneAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "লাইব্রেরি v${formatDigits(catalogVersion, lang)} • ${formatDigits(catalogBookCount, lang)}টি বই • ${formatDigits(catalogItemCount, lang)}টি অংশ"
                                AppLanguage.URDU -> "لائبریری v${formatDigits(catalogVersion, lang)} • ${formatDigits(catalogBookCount, lang)} کتب • ${formatDigits(catalogItemCount, lang)} حصے"
                                AppLanguage.ENGLISH -> "Library v$catalogVersion • $catalogBookCount books • $catalogItemCount entries"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val sourceLabel = when (lang) {
                        AppLanguage.BANGLA -> if (isFromOnlineCatalog) "উৎস: অনলাইন সিঙ্কড ক্যাটালগ" else "উৎস: অ্যাপের সাথে সংযুক্ত অফলাইন ক্যাটালগ"
                        AppLanguage.URDU -> if (isFromOnlineCatalog) "ماخذ: آن لائن سنک" else "ماخذ: آف لائن بنڈل"
                        AppLanguage.ENGLISH -> if (isFromOnlineCatalog) "Source: Synced remote catalog" else "Source: Bundled offline catalog"
                    }
                    val checkedText = if (settings.lastContentUpdateCheckMs > 0L) {
                        val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                        " • " + fmt.format(Date(settings.lastContentUpdateCheckMs))
                    } else ""
                    Text(
                        text = sourceLabel + checkedText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )

                    if (!contentUpdateStatusText.isNullOrBlank()) {
                        Text(
                            text = contentUpdateStatusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = onCheckContentUpdates,
                        enabled = !isCheckingContentUpdate,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("content_update_check_btn")
                    ) {
                        if (isCheckingContentUpdate) {
                            CircularProgressIndicator(
                                color = colors.primaryAccent.contrastOnAccent(),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                tint = colors.primaryAccent.contrastOnAccent(),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> if (isCheckingContentUpdate) "চেক করা হচ্ছে..." else "নতুন কিতাব ও খণ্ড চেক করুন"
                                AppLanguage.URDU -> if (isCheckingContentUpdate) "چیک ہو رہا ہے..." else "نئی کتب اور جلدیں چیک کریں"
                                AppLanguage.ENGLISH -> if (isCheckingContentUpdate) "Checking..." else "Check for New Books & Volumes"
                            },
                            color = colors.primaryAccent.contrastOnAccent(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
}
}

@Composable
private fun PrivacyToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    switchTag: String,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) colors.primaryAccent else colors.mutedText.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) colors.titleText else colors.mutedText,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.primaryAccent.contrastOnAccent(),
                checkedTrackColor = colors.primaryAccent
            ),
            modifier = Modifier.testTag(switchTag)
        )
    }
}
