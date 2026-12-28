package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalProgress
import com.example.data.model.AppLanguage
import com.example.data.model.ProfileData
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.DailyPrayerTimes
import com.example.util.JummahPhase
import com.example.util.TimeAwareAmalEngine
import java.util.Calendar

/**
 * Single unified, chronologically organized Friday (Jummah) priority Liquid Glass card,
 * rendered directly above the 6 daily prayer cards from Friday Fajr until Friday Maghrib.
 * Replaces both the standalone Juma shortcut card and the lower duplicate dashboard on Fridays.
 */
@Composable
fun FridayPriorityDashboardCard(
    profile: ProfileData,
    progressMap: Map<String, AmalProgress>,
    activePhase: JummahPhase,
    nowMinutes: Int,
    prayerTimes: DailyPrayerTimes,
    checklistDone: Set<String>,
    language: AppLanguage,
    isFemale: Boolean,
    isExcusedPause: Boolean,
    onToggleChecklistItem: (String) -> Unit,
    onOpenJumaProfile: () -> Unit,
    onOpenSurahKahf: () -> Unit,
    onOpenTasbihPreset: (tasbihId: String, target: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val haptic = LocalHapticFeedback.current
    val highlightAccent = if (colors.isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
    val accent = colors.primaryAccent

    val tabs = remember {
        listOf(
            JummahPhase.FRIDAY_MORNING,
            JummahPhase.JUMMAH_WINDOW,
            JummahPhase.SAAT_UL_IJABAH
        )
    }
    var selectedTab by remember(activePhase) {
        mutableStateOf(if (activePhase in tabs) activePhase else JummahPhase.FRIDAY_MORNING)
    }

    val selectedUi = remember(selectedTab, nowMinutes, prayerTimes, isFemale, isExcusedPause) {
        TimeAwareAmalEngine.buildJummahPhaseUi(
            phase = selectedTab,
            nowMinutes = nowMinutes,
            prayerTimes = prayerTimes,
            dayOfWeek = Calendar.FRIDAY,
            isFemale = isFemale,
            isExcusedPause = isExcusedPause
        )
    }

    val allFridayCheckIds = remember(prayerTimes, isFemale, isExcusedPause) {
        tabs.flatMap { ph ->
            TimeAwareAmalEngine.buildJummahPhaseUi(
                phase = ph,
                nowMinutes = prayerTimes.zuhrMinutes,
                prayerTimes = prayerTimes,
                dayOfWeek = Calendar.FRIDAY,
                isFemale = isFemale,
                isExcusedPause = isExcusedPause
            )?.checklist.orEmpty().map { it.id }
        }.distinct()
    }
    val completedCheckCount = allFridayCheckIds.count { it in checklistDone }
    val totalCheckCount = allFridayCheckIds.size.coerceAtLeast(1)
    val checkRatio = (completedCheckCount.toFloat() / totalCheckCount.toFloat()).coerceIn(0f, 1f)

    val profileDone = profile.trackableAmals.count { progressMap[it.id]?.completed == true }
    val profileTotal = profile.trackableAmals.size.coerceAtLeast(1)

    val remainingText = remember(activePhase, nowMinutes, prayerTimes, language) {
        val rem = TimeAwareAmalEngine.jummahPhaseRemainingMinutes(
            phase = activePhase,
            nowMinutes = nowMinutes,
            prayerTimes = prayerTimes,
            dayOfWeek = Calendar.FRIDAY
        ) ?: return@remember null
        val h = rem / 60
        val m = rem % 60
        val untilLabel = when (activePhase) {
            JummahPhase.FRIDAY_MORNING -> when (language) {
                AppLanguage.BANGLA -> "যোহর বাকি"
                AppLanguage.URDU -> "ظہر تک"
                AppLanguage.ENGLISH -> "until Zuhr"
            }
            JummahPhase.JUMMAH_WINDOW -> when (language) {
                AppLanguage.BANGLA -> "আসর বাকি"
                AppLanguage.URDU -> "عصر تک"
                AppLanguage.ENGLISH -> "until Asr"
            }
            JummahPhase.SAAT_UL_IJABAH -> when (language) {
                AppLanguage.BANGLA -> "মাগরিব বাকি"
                AppLanguage.URDU -> "مغرب تک"
                AppLanguage.ENGLISH -> "until Maghrib"
            }
            else -> ""
        }
        when (language) {
            AppLanguage.BANGLA -> if (h > 0) "$untilLabel ${formatDigits(h, language)} ঘ. ${formatDigits(m, language)} মি."
            else "$untilLabel ${formatDigits(m, language)} মি."
            AppLanguage.URDU -> if (h > 0) "$untilLabel ${formatDigits(h, language)} گھنٹہ ${formatDigits(m, language)} منٹ"
            else "$untilLabel ${formatDigits(m, language)} منٹ"
            AppLanguage.ENGLISH -> if (h > 0) "${h}h ${m}m $untilLabel" else "${m}m $untilLabel"
        }
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("friday_priority_dashboard_card"),
        cornerRadius = 22.dp,
        strongSurface = true,
        borderColor = highlightAccent.copy(alpha = if (colors.isDark) 0.72f else 0.58f),
        borderWidth = 1.65.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Blessed Friday badge + Title + Progress pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    highlightAccent.copy(alpha = if (colors.isDark) 0.28f else 0.16f),
                                    accent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mosque,
                        contentDescription = null,
                        tint = highlightAccent,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "পবিত্র জুমুআর আমলসমূহ"
                            AppLanguage.URDU -> "جمعۃ المبارک کے خاص اعمال"
                            AppLanguage.ENGLISH -> "Blessed Friday Amals"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.titleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (remainingText != null) {
                        Text(
                            text = remainingText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = highlightAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = highlightAccent.copy(alpha = if (colors.isDark) 0.20f else 0.13f),
                    border = BorderStroke(0.75.dp, highlightAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${formatDigits(completedCheckCount, language)}/${formatDigits(totalCheckCount, language)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = highlightAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { checkRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = highlightAccent,
                trackColor = colors.glassBorder.copy(alpha = 0.55f),
                strokeCap = StrokeCap.Round
            )

            // 3 Chronological Organized Time Tabs: Morning | After Jummah | After Asr
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabs.forEach { tabPhase ->
                    val isSelected = selectedTab == tabPhase
                    val isNow = activePhase == tabPhase
                    val tabLabel = when (tabPhase) {
                        JummahPhase.FRIDAY_MORNING -> when (language) {
                            AppLanguage.BANGLA -> "সকাল"
                            AppLanguage.URDU -> "صبح"
                            AppLanguage.ENGLISH -> "Morning"
                        }
                        JummahPhase.JUMMAH_WINDOW -> when (language) {
                            AppLanguage.BANGLA -> "জুমআর পর"
                            AppLanguage.URDU -> "بعد جمعہ"
                            AppLanguage.ENGLISH -> "After Jummah"
                        }
                        JummahPhase.SAAT_UL_IJABAH -> when (language) {
                            AppLanguage.BANGLA -> "আসরের পর"
                            AppLanguage.URDU -> "بعد عصر"
                            AppLanguage.ENGLISH -> "After Asr"
                        }
                        else -> ""
                    }
                    val tabIcon: ImageVector = when (tabPhase) {
                        JummahPhase.FRIDAY_MORNING -> Icons.Filled.WbSunny
                        JummahPhase.JUMMAH_WINDOW -> Icons.Filled.Mosque
                        else -> Icons.Filled.WbTwilight
                    }

                    Surface(
                        onClick = { selectedTab = tabPhase },
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) highlightAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                        else colors.glassSurface.copy(alpha = if (colors.isDark) 0.40f else 0.56f),
                        border = BorderStroke(
                            width = if (isSelected) 1.1.dp else 0.7.dp,
                            color = when {
                                isSelected -> highlightAccent.copy(alpha = 0.65f)
                                isNow -> accent.copy(alpha = 0.45f)
                                else -> colors.glassBorder.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("friday_tab_${tabPhase.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = tabIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) highlightAccent else colors.mutedText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = tabLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) highlightAccent else colors.titleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isNow) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(width = 16.dp, height = 2.5.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) highlightAccent else accent)
                                )
                            }
                        }
                    }
                }
            }

            // Organized content for the selected chronological window
            AnimatedContent(
                targetState = selectedUi,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                label = "friday_tab_content"
            ) { phaseUi ->
                if (phaseUi != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(
                            text = phaseUi.subtitle(language),
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = colors.mutedText
                        )

                        // Interactive Checklist Rows with quick action shortcuts
                        phaseUi.checklist.forEach { entry ->
                            val isChecked = entry.id in checklistDone
                            val isKahf = entry.id == "juma_kahf" && !isExcusedPause
                            val is80Ummi = entry.id == "juma_80x_ummi"
                            val isDurood = entry.id == "juma_durood"
                            Surface(
                                onClick = {
                                    if (settings.hapticEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onToggleChecklistItem(entry.id)
                                },
                                shape = RoundedCornerShape(13.dp),
                                color = if (isChecked) colors.doneAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f)
                                else colors.glassSurfaceStrong.copy(alpha = if (colors.isDark) 0.45f else 0.68f),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isChecked) colors.doneAccent.copy(alpha = 0.45f)
                                    else colors.glassBorder.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("friday_check_${entry.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isChecked) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isChecked) colors.doneAccent else highlightAccent,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Text(
                                        text = entry.label(language),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isChecked) colors.doneAccent else colors.titleText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isKahf || is80Ummi || isDurood) {
                                        Surface(
                                            onClick = {
                                                when {
                                                    isKahf -> onOpenSurahKahf()
                                                    is80Ummi -> onOpenTasbihPreset("preset_durood", 80)
                                                    else -> onOpenTasbihPreset("preset_durood", 100)
                                                }
                                            },
                                            shape = CircleShape,
                                            color = accent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                                            modifier = Modifier.heightIn(min = 36.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isKahf) Icons.AutoMirrored.Filled.MenuBook else Icons.Filled.TouchApp,
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = when {
                                                        isKahf && language == AppLanguage.URDU -> "پڑھیں"
                                                        isKahf && language == AppLanguage.ENGLISH -> "Read"
                                                        isKahf -> "পড়ুন"
                                                        is80Ummi -> formatDigits(80, language) + "×"
                                                        else -> formatDigits(100, language) + "×"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = accent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Compact Rewards & Hadith highlights for this time window
                        if (phaseUi.fazilatHighlights.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                phaseUi.fazilatHighlights.forEach { fazilat ->
                                    Surface(
                                        onClick = {
                                            when {
                                                fazilat.openSurahKahf && !isExcusedPause -> onOpenSurahKahf()
                                                fazilat.tasbihTarget != null -> onOpenTasbihPreset("preset_durood", fazilat.tasbihTarget)
                                                else -> onOpenJumaProfile()
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = highlightAccent.copy(alpha = if (colors.isDark) 0.12f else 0.08f),
                                        border = BorderStroke(0.75.dp, highlightAccent.copy(alpha = 0.28f)),
                                        modifier = Modifier
                                            .widthIn(min = 200.dp, max = 240.dp)
                                            .testTag("friday_fazilat_${fazilat.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = fazilat.badge(language),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = highlightAccent,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = fazilat.reward(language),
                                                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                                                color = colors.titleText,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = fazilat.source(language),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = colors.mutedText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Full Jummah Checklist & Guide Button
            Surface(
                onClick = onOpenJumaProfile,
                shape = RoundedCornerShape(13.dp),
                color = accent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                border = BorderStroke(0.85.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("profile_card_${profile.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "সম্পূর্ণ জুমআর আমল তালিকা (${formatDigits(profileDone, language)}/${formatDigits(profileTotal, language)})"
                                AppLanguage.URDU -> "مکمل اعمالِ جمعہ (${formatDigits(profileDone, language)}/${formatDigits(profileTotal, language)})"
                                AppLanguage.ENGLISH -> "Open Full Friday Guide (${formatDigits(profileDone, language)}/${formatDigits(profileTotal, language)})"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
