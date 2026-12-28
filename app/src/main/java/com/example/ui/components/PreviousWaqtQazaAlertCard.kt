package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import com.example.util.PrayerQazaMotivationHelper

/**
 * Compact, actionable alert strip shown when the immediately preceding Fard prayer
 * has not been marked prayed today, with an expandable verified Ahl-e-Sunnat reminder Hadith.
 */
@Composable
fun PreviousWaqtQazaAlertCard(
    info: PrayerQazaMotivationHelper.PreviousMissedWaqtInfo,
    onMarkQazaDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val fonts = LocalAppFonts.current
    val haptic = LocalHapticFeedback.current
    val warnAccent = Color(0xFFD97706)
    val hadith = info.reminderHadith
    var showHadithDetails by rememberSaveable(info.missedWaqtId) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = warnAccent.copy(alpha = if (colors.isDark) 0.15f else 0.09f),
        border = BorderStroke(1.1.dp, warnAccent.copy(alpha = 0.48f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("previous_waqt_qaza_alert_${info.missedWaqtId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = warnAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = PrayerQazaMotivationHelper.formatWarningTitle(info, lang),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.titleText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        if (settings.hapticEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onMarkQazaDone()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = warnAccent,
                        contentColor = warnAccent.contrastOnAccent()
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("mark_previous_qaza_done_${info.missedWaqtId}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = PrayerQazaMotivationHelper.formatMarkDoneLabel(lang),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { showHadithDetails = !showHadithDetails },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, warnAccent.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_previous_qaza_hadith_${info.missedWaqtId}")
                ) {
                    Text(
                        text = when {
                            showHadithDetails && lang == AppLanguage.URDU -> "چھپائیں"
                            showHadithDetails && lang == AppLanguage.ENGLISH -> "Hide"
                            showHadithDetails -> "লুকান"
                            lang == AppLanguage.URDU -> "حدیث دیکھیں"
                            lang == AppLanguage.ENGLISH -> "Hadith"
                            else -> "হাদীস দেখুন"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = warnAccent,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = if (showHadithDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = warnAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showHadithDetails) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = hadith.arabicLine,
                            fontFamily = fonts.arabic,
                            fontSize = 17.sp,
                            lineHeight = 27.sp,
                            color = colors.titleText,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> hadith.textBn
                            AppLanguage.URDU -> hadith.textUr
                            AppLanguage.ENGLISH -> hadith.textEn
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                    Text(
                        text = if (lang == AppLanguage.URDU) hadith.sourceUr else hadith.sourceBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
            }
        }
    }
}

/**
 * 3-step Hanafi Fajr Qaza lifecycle card:
 * 1. Sunrise Makruh (red caution, no action button)
 * 2. Post-sunrise until Zuhr (encouraging green/teal window with "ফজরের কাজা আদায় করলাম")
 * 3. Zuhr onward (subtle logged notice with Sahih Muslim 684 hadith)
 */
@Composable
fun FajrQazaLifecycleCard(
    info: PrayerQazaMotivationHelper.FajrQazaLifecycleInfo,
    onMarkFajrQazaDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val fonts = LocalAppFonts.current
    val haptic = LocalHapticFeedback.current
    var showHadith by rememberSaveable(info.stage.name) {
        mutableStateOf(info.stage == PrayerQazaMotivationHelper.FajrQazaStage.ZUHR_MISSED_LOGGED)
    }

    val accent = when (info.stage) {
        PrayerQazaMotivationHelper.FajrQazaStage.SUNRISE_MAKRUH -> Color(0xFFDC2626)
        PrayerQazaMotivationHelper.FajrQazaStage.POST_SUNRISE_OPPORTUNITY -> colors.doneAccent
        PrayerQazaMotivationHelper.FajrQazaStage.ZUHR_MISSED_LOGGED -> Color(0xFFD97706)
    }

    val title = when (lang) {
        AppLanguage.BANGLA -> info.titleBn
        AppLanguage.URDU -> info.titleUr
        AppLanguage.ENGLISH -> info.titleEn
    }
    val detail = when (lang) {
        AppLanguage.BANGLA -> info.detailBn
        AppLanguage.URDU -> info.detailUr
        AppLanguage.ENGLISH -> info.detailEn
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.15f else 0.09f),
        border = BorderStroke(1.1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fajr_qaza_lifecycle_card_${info.stage.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = accent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.titleText
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (info.canMarkDone) {
                    Button(
                        onClick = {
                            if (settings.hapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onMarkFajrQazaDone()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = accent.contrastOnAccent()
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("mark_fajr_qaza_done_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "ফজরের কাজা আদায় করলাম"
                                AppLanguage.URDU -> "فجر کی قضا ادا کر لی"
                                AppLanguage.ENGLISH -> "Fajr Qaza Completed"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showHadith = !showHadith },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_fajr_qaza_hadith_btn")
                ) {
                    Text(
                        text = when {
                            showHadith && lang == AppLanguage.URDU -> "چھپائیں"
                            showHadith && lang == AppLanguage.ENGLISH -> "Hide"
                            showHadith -> "লুকান"
                            lang == AppLanguage.URDU -> "حدیث دیکھیں"
                            lang == AppLanguage.ENGLISH -> "Hadith"
                            else -> "হাদীস দেখুন"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = if (showHadith) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showHadith) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = info.hadith.arabicLine,
                            fontFamily = fonts.arabic,
                            fontSize = 17.sp,
                            lineHeight = 29.sp,
                            color = colors.titleText,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> info.hadith.textBn
                            AppLanguage.URDU -> info.hadith.textUr
                            AppLanguage.ENGLISH -> info.hadith.textEn
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                    Text(
                        text = if (lang == AppLanguage.URDU) info.hadith.sourceUr else info.hadith.sourceBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
            }
        }
    }
}

/**
 * Single unified alert card listing ALL prayers missed so far today (Fajr -> Zuhr -> Asr -> Maghrib),
 * resetting automatically at midnight (00:00) when the next day starts from Fajr.
 */
@Composable
fun CumulativeDailyQazaAlertCard(
    info: PrayerQazaMotivationHelper.CumulativeMissedQazaInfo,
    onMarkQazaDone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val fonts = LocalAppFonts.current
    val haptic = LocalHapticFeedback.current
    val accent = if (info.isSunriseMakruh) Color(0xFFDC2626) else Color(0xFFD97706)
    val actionableWaqts = info.missedWaqts.filter { !it.isMakruhBlocked }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.15f else 0.085f),
        border = BorderStroke(1.15.dp, accent.copy(alpha = 0.48f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cumulative_daily_qaza_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = PrayerQazaMotivationHelper.formatCumulativeWarningTitle(info, lang),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.titleText
                    )
                    Text(
                        text = when {
                            info.isSunriseMakruh && lang == AppLanguage.URDU ->
                                "طلوعِ آفتاب کا مکروہ وقت جاری ہے۔ ختم ہونے پر فجر کی قضا ادا کریں۔"
                            info.isSunriseMakruh && lang == AppLanguage.ENGLISH ->
                                "Sunrise Makruh window active — perform Fajr Qaza once it ends."
                            info.isSunriseMakruh ->
                                "সূর্যোদয়ের নিষিদ্ধ সময় চলছে — শেষ হলে দ্রুত ফজরের কাজা আদায় করুন।"
                            lang == AppLanguage.URDU ->
                                "رات ۱۲ بجے نئے دن سے ری سیٹ ہو جائے گا — سہولت کے ساتھ جلد ادا کر لیں۔"
                            lang == AppLanguage.ENGLISH ->
                                "Resets automatically at midnight — complete each missed prayer when able."
                            else ->
                                "রাত ১২টায় নতুন দিন শুরু হলে তালিকা রিফ্রেশ হবে — দ্রুত আদায় করে নিন।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }
            }

            // Individual per-prayer quick-mark rows inside the SAME card
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                info.missedWaqts.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.glassSurfaceStrong.copy(alpha = if (colors.isDark) 0.55f else 0.72f),
                        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = entry.label(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.titleText,
                                modifier = Modifier.weight(1f)
                            )
                            if (entry.isMakruhBlocked) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "مکروہ وقت"
                                        AppLanguage.ENGLISH -> "Makruh now"
                                        AppLanguage.BANGLA -> "মাকরূহ সময়"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            } else {
                                Button(
                                    onClick = {
                                        if (settings.hapticEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        onMarkQazaDone(entry.waqtId)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent,
                                        contentColor = accent.contrastOnAccent()
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("mark_qaza_done_${entry.waqtId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "ادا کر لی"
                                            AppLanguage.ENGLISH -> "Mark Done"
                                            AppLanguage.BANGLA -> "আদায় করেছি"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (actionableWaqts.size > 1) {
                OutlinedButton(
                    onClick = {
                        if (settings.hapticEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        actionableWaqts.forEach { onMarkQazaDone(it.waqtId) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("mark_all_qaza_done_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "سب ادا کر لی"
                            AppLanguage.ENGLISH -> "Mark All Done"
                            AppLanguage.BANGLA -> "সবগুলো আদায় করেছি"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
            }

            if (info.isIshaPendingReminder) {
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "یاددہانی: سونے سے پہلے عشاء کی نماز ادا کرنا نہ بھولیں۔"
                        AppLanguage.ENGLISH -> "Reminder: Don't forget to offer Isha before sleeping."
                        AppLanguage.BANGLA -> "স্মারক: ঘুমানোর আগে আজকের এশার নামাজও আদায় করে নিন।"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryAccent,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Always-visible verified Hadith block (no toggle button)
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = colors.glassSurfaceStrong.copy(alpha = if (colors.isDark) 0.45f else 0.68f),
                border = BorderStroke(0.75.dp, accent.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cumulative_qaza_hadith_inline")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 11.dp, vertical = 9.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = info.reminderHadith.arabicLine,
                            fontFamily = fonts.arabic,
                            fontSize = 17.sp,
                            lineHeight = 29.sp,
                            color = colors.titleText,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> info.reminderHadith.textBn
                            AppLanguage.URDU -> info.reminderHadith.textUr
                            AppLanguage.ENGLISH -> info.reminderHadith.textEn
                        },
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = colors.bodyText
                    )
                    Text(
                        text = if (lang == AppLanguage.URDU) info.reminderHadith.sourceUr else info.reminderHadith.sourceBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
            }
        }
    }
}

/**
 * Clean Daily Verified Hadith card for Home & Hadith Library screens with Copy & Share actions.
 */
@Composable
fun DailyHadithCard(
    hadith: PrayerQazaMotivationHelper.VerifiedPrayerHadith,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onShareCard: ((PrayerQazaMotivationHelper.VerifiedPrayerHadith) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val fonts = LocalAppFonts.current

    val fullText = buildString {
        appendLine(hadith.arabicLine)
        appendLine()
        appendLine(
            when (lang) {
                AppLanguage.BANGLA -> hadith.textBn
                AppLanguage.URDU -> hadith.textUr
                AppLanguage.ENGLISH -> hadith.textEn
            }
        )
        append(if (lang == AppLanguage.URDU) hadith.sourceUr else hadith.sourceBn)
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_hadith_card"),
        cornerRadius = 20.dp,
        strongSurface = true,
        borderColor = colors.secondaryAccent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "আজকের হাদিস"
                        AppLanguage.URDU -> "آج کی حدیث"
                        AppLanguage.ENGLISH -> "Hadith of the Day"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.secondaryAccent,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onCopy(fullText) },
                    modifier = Modifier.testTag("daily_hadith_copy_btn")
                ) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = when (lang) {
                            AppLanguage.URDU -> "کاپی کریں"
                            AppLanguage.ENGLISH -> "Copy"
                            AppLanguage.BANGLA -> "কপি করুন"
                        },
                        tint = colors.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (onShareCard != null) {
                    IconButton(
                        onClick = { onShareCard(hadith) },
                        modifier = Modifier.testTag("daily_hadith_card_share_btn")
                    ) {
                        Icon(
                            Icons.Filled.Image,
                            contentDescription = when (lang) {
                                AppLanguage.URDU -> "تصویری کارڈ بنائیں اور شیئر کریں"
                                AppLanguage.ENGLISH -> "Create & share image card"
                                AppLanguage.BANGLA -> "ইমেজ কার্ড তৈরি ও শেয়ার"
                            },
                            tint = colors.secondaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { onShare(fullText) },
                    modifier = Modifier.testTag("daily_hadith_share_btn")
                ) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = when (lang) {
                            AppLanguage.URDU -> "شیئر کریں"
                            AppLanguage.ENGLISH -> "Share"
                            AppLanguage.BANGLA -> "শেয়ার করুন"
                        },
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = hadith.arabicLine,
                    fontFamily = fonts.arabic,
                    fontSize = 19.sp,
                    lineHeight = 30.sp,
                    color = colors.titleText,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> hadith.textBn
                    AppLanguage.URDU -> hadith.textUr
                    AppLanguage.ENGLISH -> hadith.textEn
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.bodyText
            )
            Text(
                text = if (lang == AppLanguage.URDU) hadith.sourceUr else hadith.sourceBn,
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText
            )
        }
    }
}
