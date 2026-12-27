package com.example.ui.screens

import com.example.ui.theme.contrastOnAccent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.NamazAuditLogEntity
import com.example.data.local.NamazDailyLogEntity
import com.example.data.local.NaflDailyLogEntity
import com.example.data.model.AmalProgress
import com.example.data.model.AmalStreakCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.DailyNamazSummary
import com.example.data.model.MonthlyNamazReport
import com.example.data.model.PrayerFardStatus
import com.example.data.model.ProfileData
import com.example.data.model.UserGenderMode
import com.example.data.model.WeeklyNamazReport
import com.example.i18n.formatDigits
import com.example.ui.components.IslamicShareCardDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.NamazReportDashboard
import com.example.ui.components.ShareCardPayload
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AmalStatsScreen(
    profiles: List<ProfileData>,
    progressMap: Map<String, AmalProgress>,
    dailyHistory: Map<String, Int>,
    onClose: () -> Unit,
    observeDailySummary: ((String, Int) -> Flow<DailyNamazSummary>)? = null,
    observeWeeklyReport: ((Int) -> Flow<WeeklyNamazReport>)? = null,
    observeMonthlyReport: ((Int, Int, Int) -> Flow<MonthlyNamazReport>)? = null,
    observeLogsForDate: ((String) -> Flow<List<NamazDailyLogEntity>>)? = null,
    observeNaflForDate: ((String) -> Flow<NaflDailyLogEntity?>)? = null,
    observeAuditLogsForDate: ((String) -> Flow<List<NamazAuditLogEntity>>)? = null,
    onSetFardStatus: (waqtId: String, status: PrayerFardStatus, dateKey: String, recordAudit: Boolean) -> Unit = { _, _, _, _ -> },
    onSetWitrStatus: (status: PrayerFardStatus, dateKey: String, recordAudit: Boolean) -> Unit = { _, _, _ -> },
    onSetNaflForDate: (dateKey: String, rakats: Int, prayers: Int, recordAudit: Boolean) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val hasNamazReport = observeDailySummary != null && observeWeeklyReport != null &&
        observeMonthlyReport != null && observeLogsForDate != null &&
        observeNaflForDate != null && observeAuditLogsForDate != null
    var selectedTab by remember { mutableIntStateOf(if (hasNamazReport) 0 else 1) }
    var showShareCard by remember { mutableStateOf(false) }

    BackHandler(onBack = onClose)

    val todayKey = remember { AmalStreakCalculator.todayDateKey() }
    val todayTotal = remember(profiles) {
        profiles.filter { it.id != "juma" }.sumOf { it.trackableAmals.size }
    }
    val todayCompleted = remember(profiles, progressMap) {
        profiles.filter { it.id != "juma" }.sumOf { p ->
            p.trackableAmals.count { progressMap[it.id]?.completed == true }
        }
    }
    val mergedHistory = remember(dailyHistory, todayKey, todayCompleted) {
        dailyHistory.toMutableMap().apply {
            val prev = this[todayKey] ?: 0
            if (todayCompleted > prev) this[todayKey] = todayCompleted
        }
    }
    val streak = remember(mergedHistory, todayKey, settings.excusedDatesForStreak) {
        AmalStreakCalculator.compute(mergedHistory, todayKey, settings.excusedDatesForStreak)
    }

    val last7Days = remember(mergedHistory, lang) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val result = mutableListOf<Pair<String, Int>>()
        for (offset in 6 downTo 0) {
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = fmt.format(c.time)
            val label = shortDayLabel(c.get(Calendar.DAY_OF_WEEK), lang)
            result.add(label to (mergedHistory[key] ?: 0))
        }
        result
    }

    val last28Days = remember(mergedHistory) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        (27 downTo 0).map { offset ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = fmt.format(c.time)
            val dayNum = c.get(Calendar.DAY_OF_MONTH)
            Triple(key, dayNum, mergedHistory[key] ?: 0)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("amal_stats_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "stats_top_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("stats_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.titleText
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedTab == 0 && hasNamazReport) when (lang) {
                                AppLanguage.BANGLA -> "নামাজ রিপোর্ট ড্যাশবোর্ড"
                                AppLanguage.URDU -> "نماز رپورٹ ڈیش بورڈ"
                                AppLanguage.ENGLISH -> "Namaz Report Dashboard"
                            } else when (lang) {
                                AppLanguage.BANGLA -> "দৈনিক স্ট্রিক ও আমল রিপোর্ট"
                                AppLanguage.URDU -> "روزانہ اسٹرک اور اعمال رپورٹ"
                                AppLanguage.ENGLISH -> "Amal Streak & Weekly Report"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (selectedTab == 0 && hasNamazReport) when (lang) {
                                AppLanguage.BANGLA -> "দৈনিক, সাপ্তাহিক (শনি–শুক্র) ও মাসিক রিপোর্ট"
                                AppLanguage.URDU -> "روزانہ، ہفتہ وار اور ماہانہ رپورٹ"
                                AppLanguage.ENGLISH -> "Daily, weekly & monthly report"
                            } else when (lang) {
                                AppLanguage.BANGLA -> "আপনার নিয়মিত আমলের ধারাবাহিকতা"
                                AppLanguage.URDU -> "آپ کے روزانہ اعمال کی پابندی"
                                AppLanguage.ENGLISH -> "Your daily spiritual consistency"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                    IconButton(
                        onClick = { showShareCard = true },
                        modifier = Modifier.testTag("stats_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = when (lang) {
                                AppLanguage.URDU -> "رپورٹ شیئر کریں"
                                AppLanguage.ENGLISH -> "Share Progress Card"
                                AppLanguage.BANGLA -> "অগ্রগতি শেয়ার করুন"
                            },
                            tint = colors.primaryAccent
                        )
                    }
                }
            }

            if (settings.safarModeEnabled || (settings.userGenderMode == UserGenderMode.FEMALE && settings.sistersPrivateLog.pauseActive)) {
                item(key = "stats_streak_protection_pill") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                        border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = colors.doneAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "سفر/وقفہ موڈ میں آپ کا اسٹرک محفوظ ہے"
                                    AppLanguage.ENGLISH -> "Your streak is protected during Safar / pause mode"
                                    AppLanguage.BANGLA -> "সফর/বিরতি মোডে আপনার স্ট্রিক সুরক্ষিত রয়েছে"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.titleText
                            )
                        }
                    }
                }
            }

            if (hasNamazReport) {
                item(key = "stats_mode_tabs") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabLabels = when (lang) {
                            AppLanguage.URDU -> listOf("نماز رپورٹ", "اعمال کے اعداد و شمار")
                            AppLanguage.ENGLISH -> listOf("Namaz Report", "Amal Stats")
                            AppLanguage.BANGLA -> listOf("নামাজ রিপোর্ট", "আমল পরিসংখ্যান")
                        }
                        tabLabels.forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) colors.primaryAccent.copy(alpha = 0.18f) else colors.glassSurfaceStrong,
                                border = BorderStroke(
                                    if (active) 1.5.dp else 1.dp,
                                    if (active) colors.primaryAccent else colors.glassBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .clickable { selectedTab = idx }
                                    .testTag("stats_tab_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (active) colors.primaryAccent else colors.titleText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0 && hasNamazReport) {
                item(key = "namaz_report_dashboard_container") {
                    NamazReportDashboard(
                        defaultViewKey = settings.namazReportDefaultView,
                        naflDailyGoalRakats = settings.naflDailyGoalRakats,
                        observeDailySummary = observeDailySummary!!,
                        observeWeeklyReport = observeWeeklyReport!!,
                        observeMonthlyReport = observeMonthlyReport!!,
                        observeLogsForDate = observeLogsForDate!!,
                        observeNaflForDate = observeNaflForDate!!,
                        observeAuditLogsForDate = observeAuditLogsForDate!!,
                        onSetFardStatus = onSetFardStatus,
                        onSetWitrStatus = onSetWitrStatus,
                        onSetNaflForDate = onSetNaflForDate
                    )
                }
            } else {
            // 3 Metric Summary Cards
            item(key = "stats_hero_metrics") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricCard(
                        icon = Icons.Filled.LocalFireDepartment,
                        accent = Color(0xFFE67E22),
                        value = formatDigits(streak.currentStreak, lang),
                        unit = when (lang) {
                            AppLanguage.BANGLA -> "দিন স্ট্রিক"
                            AppLanguage.URDU -> "دن اسٹرک"
                            AppLanguage.ENGLISH -> "Day Streak"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        icon = Icons.Filled.EmojiEvents,
                        accent = colors.secondaryAccent,
                        value = formatDigits(streak.bestStreak, lang),
                        unit = when (lang) {
                            AppLanguage.BANGLA -> "সর্বোচ্চ স্ট্রিক"
                            AppLanguage.URDU -> "بہترین اسٹرک"
                            AppLanguage.ENGLISH -> "Best Streak"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        icon = Icons.Filled.CheckCircle,
                        accent = colors.doneAccent,
                        value = "${formatDigits(todayCompleted, lang)}/${formatDigits(todayTotal, lang)}",
                        unit = when (lang) {
                            AppLanguage.BANGLA -> "আজকের আমল"
                            AppLanguage.URDU -> "آج کے اعمال"
                            AppLanguage.ENGLISH -> "Today Done"
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 7-Day Bar Chart
            item(key = "stats_weekly_chart") {
                val maxVal = (last7Days.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BarChart,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "গত ৭ দিনের আমল গ্রাফ"
                                    AppLanguage.URDU -> "گزشتہ ۷ دن کے اعمال"
                                    AppLanguage.ENGLISH -> "Last 7 Days Activity"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val barColor = colors.primaryAccent
                        val trackColor = colors.glassBorder.copy(alpha = 0.45f)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            val count = last7Days.size
                            val slotW = size.width / count
                            val barW = (slotW * 0.46f).coerceAtMost(28.dp.toPx())
                            last7Days.forEachIndexed { idx, (_, value) ->
                                val x = slotW * idx + (slotW - barW) / 2f
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barW, size.height),
                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                                )
                                val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                                if (ratio > 0f) {
                                    val barH = (size.height * ratio).coerceAtLeast(10.dp.toPx())
                                    drawRoundRect(
                                        color = if (idx == count - 1) colors.doneAccent else barColor,
                                        topLeft = Offset(x, size.height - barH),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                                    )
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            last7Days.forEach { (dayLabel, count) ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = formatDigits(count, lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = dayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 28-Day Habit Heatmap Calendar
            item(key = "stats_28day_heatmap") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = colors.doneAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "গত ২৮ দিনের ধারাবাহিকতা"
                                    AppLanguage.URDU -> "گزشتہ ۲۸ دن کی پابندی"
                                    AppLanguage.ENGLISH -> "28-Day Consistency Heatmap"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        last28Days.chunked(7).forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                week.forEach { (_, dayNum, count) ->
                                    val alpha = when {
                                        count <= 0 -> 0f
                                        count <= 2 -> 0.28f
                                        count <= 5 -> 0.58f
                                        else -> 0.92f
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (count > 0) colors.doneAccent.copy(alpha = alpha)
                                                else colors.glassBorder.copy(alpha = 0.35f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = formatDigits(dayNum, lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (count >= 3) colors.doneAccent.contrastOnAccent() else colors.titleText,
                                            fontWeight = if (count > 0) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Per-Waqt Today Breakdown
            item(key = "stats_waqt_breakdown") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "আজকের ওয়াক্ত-ভিত্তিক অগ্রগতি"
                                AppLanguage.URDU -> "آج کے اوقات کے مطابق پیش رفت"
                                AppLanguage.ENGLISH -> "Today's Waqt Progress"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        profiles.forEach { profile ->
                            val total = profile.trackableAmals.size.coerceAtLeast(1)
                            val done = profile.trackableAmals.count { progressMap[it.id]?.completed == true }
                            val ratio = done.toFloat() / total.toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = profile.title.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${formatDigits(done, lang)} / ${formatDigits(total, lang)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (done >= total) colors.doneAccent else colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = if (done >= total) colors.doneAccent else colors.primaryAccent,
                                    trackColor = colors.glassBorder.copy(alpha = 0.4f),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }

    if (showShareCard) {
        val sharePayload = remember(todayCompleted, todayTotal, streak.currentStreak, streak.bestStreak, lang) {
            ShareCardPayload(
                title = when (lang) {
                    AppLanguage.URDU -> "میری آج کی روحانی پیشرفت"
                    AppLanguage.ENGLISH -> "My Daily Amal Progress"
                    AppLanguage.BANGLA -> "আমার আজকের আমলের অগ্রগতি"
                },
                arabic = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ",
                body = when (lang) {
                    AppLanguage.URDU -> "آج مکمل: ${formatDigits(todayCompleted, lang)} / ${formatDigits(todayTotal, lang)}\nموجودہ تسلسل: ${formatDigits(streak.currentStreak, lang)} دن\nبہترین تسلسل: ${formatDigits(streak.bestStreak, lang)} دن"
                    AppLanguage.ENGLISH -> "Today: $todayCompleted / $todayTotal amals completed\nCurrent Streak: ${streak.currentStreak} day(s)\nBest Streak: ${streak.bestStreak} day(s)"
                    AppLanguage.BANGLA -> "আজ সম্পন্ন: ${formatDigits(todayCompleted, lang)} / ${formatDigits(todayTotal, lang)} টি আমল\nবর্তমান স্ট্রিক: ${formatDigits(streak.currentStreak, lang)} দিন\nসর্বোচ্চ স্ট্রিক: ${formatDigits(streak.bestStreak, lang)} দিন"
                },
                source = "IR Wazifa Library"
            )
        }
        IslamicShareCardDialog(
            payload = sharePayload,
            onDismiss = { showShareCard = false }
        )
    }
}

@Composable
private fun StatMetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        strongSurface = true,
        borderColor = accent.copy(alpha = 0.30f),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (colors.isDark) 0.22f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = colors.titleText,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

private fun shortDayLabel(dayOfWeek: Int, lang: AppLanguage): String = when (lang) {
    AppLanguage.BANGLA -> when (dayOfWeek) {
        Calendar.SATURDAY -> "শনি"
        Calendar.SUNDAY -> "রবি"
        Calendar.MONDAY -> "সোম"
        Calendar.TUESDAY -> "মঙ্গল"
        Calendar.WEDNESDAY -> "বুধ"
        Calendar.THURSDAY -> "বৃহঃ"
        Calendar.FRIDAY -> "শুক্র"
        else -> ""
    }
    AppLanguage.URDU -> when (dayOfWeek) {
        Calendar.SATURDAY -> "ہفتہ"
        Calendar.SUNDAY -> "اتوار"
        Calendar.MONDAY -> "پیر"
        Calendar.TUESDAY -> "منگل"
        Calendar.WEDNESDAY -> "بدھ"
        Calendar.THURSDAY -> "جمعرات"
        Calendar.FRIDAY -> "جمعہ"
        else -> ""
    }
    AppLanguage.ENGLISH -> when (dayOfWeek) {
        Calendar.SATURDAY -> "Sat"
        Calendar.SUNDAY -> "Sun"
        Calendar.MONDAY -> "Mon"
        Calendar.TUESDAY -> "Tue"
        Calendar.WEDNESDAY -> "Wed"
        Calendar.THURSDAY -> "Thu"
        Calendar.FRIDAY -> "Fri"
        else -> ""
    }
}
