package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.NamazAuditLogEntity
import com.example.data.local.NamazDailyLogEntity
import com.example.data.local.NaflDailyLogEntity
import com.example.data.model.AppLanguage
import com.example.data.model.DailyNamazSummary
import com.example.data.model.HanafiPrayerSpecs
import com.example.data.model.MonthlyNamazReport
import com.example.data.model.NamazReportView
import com.example.data.model.PrayerFardStatus
import com.example.data.model.WeeklyNamazReport
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun NamazReportDashboard(
    defaultViewKey: String,
    naflDailyGoalRakats: Int,
    observeDailySummary: (String, Int) -> Flow<DailyNamazSummary>,
    observeWeeklyReport: (Int) -> Flow<WeeklyNamazReport>,
    observeMonthlyReport: (Int, Int, Int) -> Flow<MonthlyNamazReport>,
    observeLogsForDate: (String) -> Flow<List<NamazDailyLogEntity>>,
    observeNaflForDate: (String) -> Flow<NaflDailyLogEntity?>,
    observeAuditLogsForDate: (String) -> Flow<List<NamazAuditLogEntity>>,
    onSetFardStatus: (waqtId: String, status: PrayerFardStatus, dateKey: String, recordAudit: Boolean) -> Unit,
    onSetWitrStatus: (status: PrayerFardStatus, dateKey: String, recordAudit: Boolean) -> Unit,
    onSetNaflForDate: (dateKey: String, rakats: Int, prayers: Int, recordAudit: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    var selectedView by remember(defaultViewKey) {
        mutableStateOf(NamazReportView.fromKey(defaultViewKey))
    }
    var monthOffset by remember { mutableIntStateOf(0) }
    var editingDateKey by remember { mutableStateOf<String?>(null) }

    val todayKey = remember { HanafiPrayerSpecs.todayKey() }
    val todaySummary by remember(todayKey, naflDailyGoalRakats) {
        observeDailySummary(todayKey, naflDailyGoalRakats)
    }.collectAsState(initial = DailyNamazSummary(dateKey = todayKey, naflGoalRakats = naflDailyGoalRakats))

    val weeklyReport by remember(naflDailyGoalRakats) {
        observeWeeklyReport(naflDailyGoalRakats)
    }.collectAsState(initial = null)

    val monthCalendar = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthlyYear = monthCalendar.get(Calendar.YEAR)
    val monthlyZeroBased = monthCalendar.get(Calendar.MONTH)
    val monthlyReport by remember(monthlyYear, monthlyZeroBased, naflDailyGoalRakats) {
        observeMonthlyReport(monthlyYear, monthlyZeroBased, naflDailyGoalRakats)
    }.collectAsState(initial = null)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NamazReportView.entries.forEach { view ->
                val active = selectedView == view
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
                        .clickable { selectedView = view }
                        .testTag("namaz_report_tab_${view.key}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
                        Text(
                            text = when (view) {
                                NamazReportView.DAILY -> "দৈনিক"
                                NamazReportView.WEEKLY -> "সাপ্তাহিক"
                                NamazReportView.MONTHLY -> "মাসিক"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) colors.primaryAccent else colors.titleText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Text(
            text = "সব নামাজের হিসাব আপনার ফোনেই অফলাইনে সংরক্ষিত থাকে। কোনো তুলনা বা লিডারবোর্ড নেই।",
            style = MaterialTheme.typography.labelSmall,
            color = colors.mutedText
        )

        when (selectedView) {
            NamazReportView.DAILY -> {
                DailyReportSection(
                    summary = todaySummary,
                    lang = lang,
                    onEditToday = { editingDateKey = todayKey }
                )
            }
            NamazReportView.WEEKLY -> {
                weeklyReport?.let { report ->
                    WeeklyReportSection(
                        report = report,
                        lang = lang,
                        onSelectDay = { editingDateKey = it }
                    )
                }
            }
            NamazReportView.MONTHLY -> {
                monthlyReport?.let { report ->
                    MonthlyReportSection(
                        report = report,
                        monthCalendar = monthCalendar,
                        lang = lang,
                        onPrevMonth = { monthOffset-- },
                        onNextMonth = { if (monthOffset < 0) monthOffset++ },
                        canGoNext = monthOffset < 0,
                        onSelectDay = { editingDateKey = it }
                    )
                }
            }
        }
    }

    editingDateKey?.let { dateKey ->
        HistoricalDayEditDialog(
            dateKey = dateKey,
            naflGoal = naflDailyGoalRakats,
            observeLogsForDate = observeLogsForDate,
            observeNaflForDate = observeNaflForDate,
            observeAuditLogsForDate = observeAuditLogsForDate,
            onSetFardStatus = { waqt, st -> onSetFardStatus(waqt, st, dateKey, true) },
            onSetWitrStatus = { st -> onSetWitrStatus(st, dateKey, true) },
            onSetNafl = { rakats, prayers -> onSetNaflForDate(dateKey, rakats, prayers, true) },
            onDismiss = { editingDateKey = null }
        )
    }
}

@Composable
private fun DailyReportSection(
    summary: DailyNamazSummary,
    lang: AppLanguage,
    onEditToday: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        strongSurface = true,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "আজকের নামাজ রিপোর্ট (${summary.dateKey})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.titleText
                    )
                    Text(
                        text = "পরিকল্পিত বনাম আদায় — Prayer Count ও Rakat Count আলাদাভাবে",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                IconButton(onClick = onEditToday, modifier = Modifier.testTag("edit_today_namaz_button")) {
                    Icon(Icons.Filled.Edit, contentDescription = "আজকের নামাজ সম্পাদনা", tint = colors.primaryAccent)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricBox(
                    title = "মোট নামাজ (সংখ্যা)",
                    value = formatDigits(summary.totalPrayersCompleted, lang),
                    sub = "ফরজ ${formatDigits(summary.fardPrayedCount + summary.fardQazaConfirmedCount, lang)} / ${formatDigits(summary.fardPlannedCount, lang)}",
                    accent = colors.doneAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = "মোট রাকাত",
                    value = formatDigits(summary.totalRakats, lang),
                    sub = "ফরজ ${formatDigits(summary.fardRakats, lang)} / ${formatDigits(summary.fardPlannedRakats, lang)}",
                    accent = colors.secondaryAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.6f))

            CategoryProgressLine(
                label = "ফরজ নামাজ",
                rightText = "${formatDigits(summary.fardPrayedCount + summary.fardQazaConfirmedCount, lang)}/${formatDigits(summary.fardPlannedCount, lang)} ওয়াক্ত | ${formatDigits(summary.fardRakats, lang)}/${formatDigits(summary.fardPlannedRakats, lang)} রাকাত",
                progress = ((summary.fardPrayedCount + summary.fardQazaConfirmedCount).toFloat() / summary.fardPlannedCount.coerceAtLeast(1)),
                color = colors.doneAccent
            )
            CategoryProgressLine(
                label = "সুন্নতে মুয়াক্কাদা",
                rightText = "${formatDigits(summary.sunnahMuakkadahRakats, lang)}/${formatDigits(summary.sunnahPlannedMuakkadahRakats, lang)} রাকাত",
                progress = summary.sunnahMuakkadahRakats.toFloat() / summary.sunnahPlannedMuakkadahRakats.coerceAtLeast(1),
                color = colors.primaryAccent
            )
            CategoryProgressLine(
                label = "সুন্নতে গায়রে মুয়াক্কাদা",
                rightText = "${formatDigits(summary.sunnahGhairMuakkadahRakats, lang)}/${formatDigits(summary.sunnahPlannedGhairMuakkadahRakats, lang)} রাকাত",
                progress = summary.sunnahGhairMuakkadahRakats.toFloat() / summary.sunnahPlannedGhairMuakkadahRakats.coerceAtLeast(1),
                color = colors.secondaryAccent
            )
            CategoryProgressLine(
                label = "হানাফি বিতর (ওয়াজিব)",
                rightText = "${summary.witrStatus.labelBn} | ${formatDigits(summary.witrRakats, lang)}/৩ রাকাত",
                progress = if (summary.witrRakats > 0) 1f else 0f,
                color = colors.secondaryAccent
            )
            CategoryProgressLine(
                label = "নফল (ঐচ্ছিক লক্ষ্য)",
                rightText = "${formatDigits(summary.naflCompletedRakats, lang)}/${formatDigits(summary.naflGoalRakats, lang)} রাকাত",
                progress = if (summary.naflGoalRakats > 0) (summary.naflCompletedRakats.toFloat() / summary.naflGoalRakats).coerceIn(0f, 1f) else 0f,
                color = colors.primaryAccent
            )
            Text(
                text = "নফল লক্ষ্য পূর্ণ না হলে তা কখনো গুনাহ বা মিসড হিসেবে দেখানো হয় না।",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText
            )
        }
    }
}

@Composable
private fun WeeklyReportSection(
    report: WeeklyNamazReport,
    lang: AppLanguage,
    onSelectDay: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val dayNames = listOf("শনি", "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র")
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        strongSurface = true,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "সাপ্তাহিক রিপোর্ট (শনি → শুক্র)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.titleText
            )
            Text(
                text = "${report.startDateKey} থেকে ${report.endDateKey}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MetricBox(
                    title = "ফরজ আদায়",
                    value = "${formatDigits(report.totalFardPrayed, lang)}/${formatDigits(report.plannedFardTotal, lang)}",
                    sub = "${formatDigits(report.totalPrayersCompleted, lang)} মোট নামাজ",
                    accent = colors.doneAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = "মোট রাকাত",
                    value = formatDigits(report.totalRakats, lang),
                    sub = "বিতর ${formatDigits(report.totalWitrPrayed, lang)} | নফল ${formatDigits(report.completedNaflRakatsTotal, lang)} রা.",
                    accent = colors.secondaryAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            val barColor = colors.doneAccent
            val trackColor = colors.glassBorder.copy(alpha = 0.5f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(horizontal = 4.dp)
            ) {
                val count = report.days.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.48f).coerceAtMost(36.dp.toPx())
                report.days.forEachIndexed { idx, day ->
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val done = (day.fardPrayedCount + day.fardQazaConfirmedCount).coerceIn(0, 5)
                    val fullHeight = size.height
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, fullHeight),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    if (done > 0) {
                        val h = fullHeight * (done / 5f)
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, fullHeight - h),
                            size = Size(barWidth, h),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                report.days.forEachIndexed { idx, day ->
                    val done = day.fardPrayedCount + day.fardQazaConfirmedCount
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectDay(day.dateKey) }
                    ) {
                        Text(
                            text = dayNames.getOrElse(idx) { "" },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.titleText
                        )
                        Text(
                            text = "${formatDigits(done, lang)}/৫",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (done == 5) colors.doneAccent else colors.mutedText
                        )
                    }
                }
            }
            Text(
                text = "যেকোনো বারে/দিনে ট্যাপ করলে ওই দিনের নামাজ দেখা বা সংশোধন করা যাবে।",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText
            )

            // Weekly Muhasaba (Self-Reflection) Insight Card
            val fardTarget = report.plannedFardTotal.coerceAtLeast(1)
            val fardPct = ((report.totalFardPrayed * 100f) / fardTarget).toInt().coerceIn(0, 100)
            val bestDayIdx = report.days.indices.maxByOrNull {
                report.days[it].fardPrayedCount + report.days[it].fardQazaConfirmedCount
            }
            val weakestDayIdx = report.days.indices.minByOrNull {
                report.days[it].fardPrayedCount + report.days[it].fardQazaConfirmedCount
            }
            val muhasabaAccent = when {
                fardPct >= 85 -> colors.doneAccent
                fardPct >= 55 -> colors.primaryAccent
                else -> Color(0xFFD97706)
            }
            val muhasabaMessage = when {
                fardPct >= 85 -> "মাশাআল্লাহ! এই সপ্তাহে আপনার ফরয নামাযের ধারাবাহিকতা অসাধারণ ($fardPct%)। আল্লাহ তা কবুল করুন।"
                fardPct >= 55 -> "আলহামদুলিল্লাহ! ভালো অগ্রগতি হয়েছে ($fardPct%)। আর একটু মনোযোগ দিলে ইনশাআল্লাহ ১০০% সম্ভব।"
                else -> "হতাশ হবেন না — প্রতিটি নতুন দিন নতুন সুযোগ। আগামী সপ্তাহে অন্তত ১ ওয়াক্ত করে বাড়িয়ে শুরু করুন।"
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = muhasabaAccent.copy(alpha = if (colors.isDark) 0.16f else 0.09f),
                border = BorderStroke(1.dp, muhasabaAccent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weekly_muhasaba_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "সাপ্তাহিক মুহাছাবা (আত্মপর্যালোচনা)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = muhasabaAccent
                        )
                        Text(
                            text = "${formatDigits(fardPct, lang)}%",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = muhasabaAccent
                        )
                    }
                    LinearProgressIndicator(
                        progress = { fardPct / 100f },
                        color = muhasabaAccent,
                        trackColor = muhasabaAccent.copy(alpha = 0.18f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                    Text(
                        text = muhasabaMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                    if (bestDayIdx != null && weakestDayIdx != null && bestDayIdx != weakestDayIdx) {
                        Text(
                            text = "সেরা দিন: ${dayNames.getOrElse(bestDayIdx) { "" }} • মনোযোগ দরকার: ${dayNames.getOrElse(weakestDayIdx) { "" }}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.mutedText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyReportSection(
    report: MonthlyNamazReport,
    monthCalendar: Calendar,
    lang: AppLanguage,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    canGoNext: Boolean,
    onSelectDay: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val monthTitle = remember(monthCalendar) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(monthCalendar.time)
    }
    val startDayOffset = remember(monthCalendar) {
        val dow = monthCalendar.get(Calendar.DAY_OF_WEEK)
        (dow - Calendar.SATURDAY + 7) % 7
    }
    val dayHeaders = listOf("শ", "র", "সো", "ম", "বু", "বৃ", "শু")

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        strongSurface = true,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onPrevMonth, modifier = Modifier.testTag("namaz_month_prev")) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "আগের মাস", tint = colors.titleText)
                }
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.titleText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onNextMonth,
                    enabled = canGoNext,
                    modifier = Modifier.testTag("namaz_month_next")
                ) {
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = "পরের মাস",
                        tint = if (canGoNext) colors.titleText else colors.mutedText
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MetricBox(
                    title = "ফরজ আদায়",
                    value = formatDigits(report.fardPrayedTotal + report.fardQazaConfirmedTotal, lang),
                    sub = "মিসড ${formatDigits(report.fardMissedTotal, lang)} | কাজা নিশ্চিত ${formatDigits(report.fardQazaConfirmedTotal, lang)}",
                    accent = colors.doneAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = "মোট রাকাত",
                    value = formatDigits(report.totalRakats, lang),
                    sub = "সুন্নত ${formatDigits(report.totalSunnahRakats, lang)} | নফল ${formatDigits(report.totalNaflRakats, lang)}",
                    accent = colors.secondaryAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                dayHeaders.forEach { h ->
                    Text(
                        text = h,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val totalCells = startDayOffset + report.days.size
            val rows = (totalCells + 6) / 7
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (c in 0..6) {
                        val idx = r * 7 + c - startDayOffset
                        if (idx in report.days.indices) {
                            val day = report.days[idx]
                            val done = day.fardPrayedCount + day.fardQazaConfirmedCount
                            val bg = when {
                                done >= 5 -> colors.doneAccent.copy(alpha = 0.24f)
                                done in 1..4 -> colors.secondaryAccent.copy(alpha = 0.18f)
                                day.fardMissedCount > 0 -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                else -> colors.glassSurface
                            }
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.5.dp, colors.glassBorder.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clickable { onSelectDay(day.dateKey) }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = formatDigits(idx + 1, lang),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.titleText
                                    )
                                    if (day.isTracked) {
                                        Text(
                                            text = "${formatDigits(done, lang)}/৫",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                            color = colors.mutedText
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            Text(
                text = "যেকোনো তারিখে ট্যাপ করে ওই দিনের নামাজ দেখুন, সংশোধন করুন এবং অডিট লগ দেখুন।",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoricalDayEditDialog(
    dateKey: String,
    naflGoal: Int,
    observeLogsForDate: (String) -> Flow<List<NamazDailyLogEntity>>,
    observeNaflForDate: (String) -> Flow<NaflDailyLogEntity?>,
    observeAuditLogsForDate: (String) -> Flow<List<NamazAuditLogEntity>>,
    onSetFardStatus: (String, PrayerFardStatus) -> Unit,
    onSetWitrStatus: (PrayerFardStatus) -> Unit,
    onSetNafl: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val logs by remember(dateKey) { observeLogsForDate(dateKey) }.collectAsState(initial = emptyList())
    val nafl by remember(dateKey) { observeNaflForDate(dateKey) }.collectAsState(initial = null)
    val audits by remember(dateKey) { observeAuditLogsForDate(dateKey) }.collectAsState(initial = emptyList())
    val byWaqt = remember(logs) { logs.associateBy { it.waqtId } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("তারিখ: $dateKey (সংশোধন)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HanafiPrayerSpecs.DAILY_WAQT_IDS.forEach { waqtId ->
                    val spec = HanafiPrayerSpecs.specFor(waqtId)
                    val cur = PrayerFardStatus.fromKey(byWaqt[waqtId]?.fardStatus)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(spec.labelBn, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            PrayerFardStatus.entries.forEach { st ->
                                val selected = cur == st
                                Surface(
                                    color = if (selected) colors.doneAccent.copy(alpha = 0.2f) else colors.glassSurfaceStrong,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (selected) colors.doneAccent else colors.glassBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSetFardStatus(waqtId, st) }
                                ) {
                                    Text(
                                        text = when (st) {
                                            PrayerFardStatus.PENDING -> "বাকি"
                                            PrayerFardStatus.PRAYED -> "আদায়"
                                            PrayerFardStatus.MISSED -> "মিসড"
                                            PrayerFardStatus.QAZA_CONFIRMED -> "কাজা"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider()
                val witrCur = PrayerFardStatus.fromKey(byWaqt["isha"]?.witrStatus)
                Text("হানাফি বিতর (৩ রাকাত ওয়াজিব): ${witrCur.labelBn}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(PrayerFardStatus.PENDING, PrayerFardStatus.PRAYED, PrayerFardStatus.MISSED, PrayerFardStatus.QAZA_CONFIRMED).forEach { st ->
                        val selected = witrCur == st
                        Surface(
                            color = if (selected) colors.secondaryAccent.copy(alpha = 0.2f) else colors.glassSurfaceStrong,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (selected) colors.secondaryAccent else colors.glassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onSetWitrStatus(st) }
                        ) {
                            Text(
                                text = when (st) {
                                    PrayerFardStatus.PENDING -> "বাকি"
                                    PrayerFardStatus.PRAYED -> "আদায়"
                                    PrayerFardStatus.MISSED -> "মিসড"
                                    PrayerFardStatus.QAZA_CONFIRMED -> "কাজা"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val curNafl = nafl?.completedRakats ?: 0
                    Text("নফল: $curNafl/$naflGoal রা.", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = { onSetNafl((curNafl - 2).coerceAtLeast(0), ((curNafl - 2).coerceAtLeast(0)) / 2) }) { Text("-২") }
                    TextButton(onClick = { onSetNafl(curNafl + 2, (curNafl + 2) / 2) }) { Text("+২") }
                }
                if (audits.isNotEmpty()) {
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(14.dp), tint = colors.mutedText)
                        Text("সংশোধনের ইতিহাস (${audits.size})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.mutedText)
                    }
                    audits.take(3).forEach { a ->
                        Text(
                            text = "${a.waqtId}: ${a.oldValue} → ${a.newValue}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("সম্পন্ন") }
        }
    )
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        color = accent.copy(alpha = 0.10f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = accent)
            Text(sub, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = colors.mutedText)
        }
    }
}

@Composable
private fun CategoryProgressLine(
    label: String,
    rightText: String,
    progress: Float,
    color: Color
) {
    val colors = LocalLiquidGlassColors.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.titleText, modifier = Modifier.weight(1f))
            Text(rightText, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = color)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}
