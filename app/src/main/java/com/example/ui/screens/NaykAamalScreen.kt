package com.example.ui.screens

import android.app.TimePickerDialog
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.NaykAamalStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.NaykAamalAnswer
import com.example.data.model.NaykAamalCatalog
import com.example.data.model.NaykAamalFrequency
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextButton
import com.example.data.model.NaykAamalItem
import com.example.data.model.NaykAamalWaqt
import com.example.data.model.NaykAamalWaqtMapper
import com.example.data.model.UserGenderMode
import com.example.i18n.formatDigits
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import java.util.Calendar
import java.util.Locale

private enum class NaykAamalTab(val titleBn: String) {
    TODAY("আজকের"),
    WEEKLY("সাপ্তাহিক"),
    MONTHLY("মাসিক"),
    YEARLY_LIFE("বার্ষিক ও সারাজীবন"),
    REPORT("রিপোর্ট ও দোয়া")
}

@Composable
fun NaykAamalScreen(
    settings: AppSettings,
    catalog: NaykAamalCatalog,
    store: NaykAamalStore,
    onUpdateReminder: (enabled: Boolean, hour: Int, minute: Int, useIshaOffset: Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    initialDateKey: String? = null,
    initialWaqtFilterKey: String? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val lang = settings.language

    val genderMode = settings.userGenderMode
    val deck = remember(catalog, genderMode) { catalog.deckFor(genderMode) }
    val todayCal = remember { Calendar.getInstance() }
    val todayKey = remember(todayCal) { store.periodKeyFor(NaykAamalFrequency.DAILY, todayCal) }
    val yesterdayKey = remember(todayCal) { store.yesterdayDateKey(todayCal) }
    val isFridayToday = remember(todayCal) { store.isFriday(todayCal) }
    val isMonthlyWindow = remember(todayCal) { store.isMonthlyWindowOpen(todayCal) }
    val isFemalePauseActive = genderMode == UserGenderMode.FEMALE && settings.sistersPrivateLog.pauseActive

    var activeTab by remember { mutableStateOf(NaykAamalTab.TODAY) }
    var activeDateKey by remember(initialDateKey, todayKey) {
        mutableStateOf(if (!initialDateKey.isNullOrBlank() && initialDateKey == yesterdayKey) yesterdayKey else todayKey)
    }
    var selectedWaqtFilter by remember(initialWaqtFilterKey) {
        mutableStateOf(NaykAamalWaqt.fromKey(initialWaqtFilterKey))
    }
    var pinDialogItem by remember { mutableStateOf<NaykAamalItem?>(null) }
    var answerRevision by remember { mutableIntStateOf(0) }
    var pinRevision by remember { mutableIntStateOf(0) }

    val dailyPeriodKey = activeDateKey
    val isViewingYesterday = activeDateKey == yesterdayKey
    val weeklyPeriodKey = remember(todayCal) { store.periodKeyFor(NaykAamalFrequency.WEEKLY, todayCal) }
    val monthlyPeriodKey = remember(todayCal) { store.periodKeyFor(NaykAamalFrequency.MONTHLY, todayCal) }
    val yearlyPeriodKey = remember(todayCal) { store.periodKeyFor(NaykAamalFrequency.YEARLY, todayCal) }
    val lifePeriodKey = "lifetime"

    val pinnedMap = remember(genderMode, pinRevision) { store.getPinnedWaqtsMap(genderMode) }

    val dailyAnswers = remember(genderMode, dailyPeriodKey, answerRevision) {
        store.getAnswers(genderMode, NaykAamalFrequency.DAILY, dailyPeriodKey)
    }
    val weeklyAnswers = remember(genderMode, weeklyPeriodKey, answerRevision) {
        store.getAnswers(genderMode, NaykAamalFrequency.WEEKLY, weeklyPeriodKey)
    }
    val monthlyAnswers = remember(genderMode, monthlyPeriodKey, answerRevision) {
        store.getAnswers(genderMode, NaykAamalFrequency.MONTHLY, monthlyPeriodKey)
    }
    val yearlyAnswers = remember(genderMode, yearlyPeriodKey, answerRevision) {
        store.getAnswers(genderMode, NaykAamalFrequency.YEARLY, yearlyPeriodKey)
    }
    val lifetimeAnswers = remember(genderMode, answerRevision) {
        store.getAnswers(genderMode, NaykAamalFrequency.LIFETIME, lifePeriodKey)
    }

    val dailyItems = remember(deck) { deck.itemsByFrequency(NaykAamalFrequency.DAILY) }
    val filteredDailyItems = remember(dailyItems, selectedWaqtFilter, genderMode, pinnedMap) {
        val f = selectedWaqtFilter
        if (f == null) dailyItems
        else dailyItems.filter { NaykAamalWaqtMapper.matchesWaqt(genderMode, it, pinnedMap[it.number].orEmpty(), f) }
    }
    val weeklyItems = remember(deck) { deck.itemsByFrequency(NaykAamalFrequency.WEEKLY) }
    val monthlyItems = remember(deck) { deck.itemsByFrequency(NaykAamalFrequency.MONTHLY) }
    val yearlyItems = remember(deck) { deck.itemsByFrequency(NaykAamalFrequency.YEARLY) }
    val lifetimeItems = remember(deck) { deck.itemsByFrequency(NaykAamalFrequency.LIFETIME) }

    val monthlyAllDone = monthlyItems.isNotEmpty() && monthlyItems.all { monthlyAnswers[it.number] != null }
    val doneCount = dailyItems.count { dailyAnswers[it.number] == NaykAamalAnswer.DONE }
    val missedItems = dailyItems.filter { dailyAnswers[it.number] == NaykAamalAnswer.MISSED }
    val answeredCount = dailyAnswers.size
    val progressRatio = if (dailyItems.isEmpty()) 0f else (doneCount.toFloat() / dailyItems.size.toFloat()).coerceIn(0f, 1f)
    val yesterdayPendingCount = remember(genderMode, yesterdayKey, answerRevision) {
        val yAns = store.getAnswers(genderMode, NaykAamalFrequency.DAILY, yesterdayKey)
        (dailyItems.size - yAns.size).coerceAtLeast(0)
    }

    val monthlyStats = remember(genderMode, settings.missedCheckIns, answerRevision) {
        store.computeMonthlyStats(genderMode, settings.missedCheckIns, todayCal)
    }

    fun toggleAnswer(item: NaykAamalItem, target: NaykAamalAnswer) {
        val currentMap = when (item.frequency) {
            NaykAamalFrequency.DAILY -> dailyAnswers
            NaykAamalFrequency.WEEKLY -> weeklyAnswers
            NaykAamalFrequency.MONTHLY -> monthlyAnswers
            NaykAamalFrequency.YEARLY -> yearlyAnswers
            NaykAamalFrequency.LIFETIME -> lifetimeAnswers
        }
        val key = when (item.frequency) {
            NaykAamalFrequency.DAILY -> dailyPeriodKey
            NaykAamalFrequency.WEEKLY -> weeklyPeriodKey
            NaykAamalFrequency.MONTHLY -> monthlyPeriodKey
            NaykAamalFrequency.YEARLY -> yearlyPeriodKey
            NaykAamalFrequency.LIFETIME -> lifePeriodKey
        }
        val next = if (currentMap[item.number] == target) null else target
        store.setAnswer(genderMode, item.frequency, item.number, next, key)
        answerRevision++
    }

    val nightDuaArabic = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ"
    val nightDuaBangla = "হে আল্লাহ! আমাকে আপনার যিকির, শুকরিয়া এবং উত্তমরূপে ইবাদত করার তাওফীক দান করুন। আজকের যেসব নেক আমল ছুটে গেছে তা ক্ষমা করুন এবং আগামীকাল আরও সুন্দরভাবে আদায়ের শক্তি দিন। آمِيْن"

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("nayk_aamal_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("nayk_aamal_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.titleText
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (genderMode == UserGenderMode.FEMALE) "নেক আমল (মহিলা • ৬৩)" else "নেক আমল (পুরুষ • ৭২)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "দৈনন্দিন আত্ম-হিসাব ও মুহাসাবা",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
            Surface(
                shape = CircleShape,
                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = "${formatDigits(doneCount, lang)}/${formatDigits(dailyItems.size, lang)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Compact Nightly Reminder Strip
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = null,
                    tint = if (settings.naykAamalReminderEnabled) colors.doneAccent else colors.mutedText,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (settings.naykAamalUseIshaOffset) {
                            "রাতের রিমাইন্ডার: এশার ১ ঘণ্টা পর"
                        } else {
                            String.format(
                                Locale.US,
                                "রাতের রিমাইন্ডার: %02d:%02d",
                                settings.naykAamalReminderHour,
                                settings.naykAamalReminderMinute
                            )
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (settings.naykAamalUseIshaOffset) "সময় বদলাতে ঘড়ি আইকনে ট্যাপ করুন" else "কাস্টম সময় চালু আছে",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                IconButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, m ->
                                onUpdateReminder(true, h, m, false)
                                onShowMessage(String.format(Locale.US, "নেক আমল রিমাইন্ডার %02d:%02d-এ সেট হয়েছে", h, m))
                            },
                            settings.naykAamalReminderHour,
                            settings.naykAamalReminderMinute,
                            false
                        ).show()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("nayk_aamal_pick_time_btn")
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = "Set reminder time", tint = colors.primaryAccent)
                }
                Switch(
                    checked = settings.naykAamalReminderEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateReminder(
                            enabled,
                            settings.naykAamalReminderHour,
                            settings.naykAamalReminderMinute,
                            settings.naykAamalUseIshaOffset
                        )
                    },
                    modifier = Modifier.testTag("nayk_aamal_reminder_switch")
                )
            }
        }

        // Scrollable Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NaykAamalTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    onClick = { activeTab = tab },
                    shape = CircleShape,
                    color = if (selected) colors.primaryAccent else colors.glassSurface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) colors.primaryAccent else colors.glassBorder
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("nayk_tab_${tab.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.titleBn,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else colors.titleText,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (activeTab) {
                NaykAamalTab.TODAY -> {
                    item(key = "daily_progress_bar") {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "আজকের অগ্রগতি (${formatDigits(answeredCount, lang)}/${formatDigits(dailyItems.size, lang)} পূরণ)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${formatDigits((progressRatio * 100).toInt(), lang)}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.doneAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progressRatio },
                                    modifier = Modifier.fillMaxWidth().height(8.dp),
                                    color = colors.doneAccent,
                                    trackColor = colors.glassBorder
                                )
                            }
                        }
                    }

                    // Date Switch (Today vs Yesterday Pending)
                    item(key = "date_switch_row") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                todayKey to "আজ ($todayKey)",
                                yesterdayKey to if (yesterdayPendingCount > 0) "গতকাল (${formatDigits(yesterdayPendingCount, lang)} বাকি)" else "গতকাল"
                            ).forEach { (dKey, label) ->
                                val selected = activeDateKey == dKey
                                Surface(
                                    onClick = { activeDateKey = dKey },
                                    shape = CircleShape,
                                    color = if (selected) colors.primaryAccent else colors.glassSurface,
                                    border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("nayk_date_${if (dKey == todayKey) "today" else "yesterday"}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) Color.White else colors.titleText,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Waqt Filter Chips (auto-tagged + user 1-tap pinned)
                    item(key = "waqt_filter_row") {
                        val chipOptions: List<NaykAamalWaqt?> = listOf(
                            null,
                            NaykAamalWaqt.FAJR,
                            NaykAamalWaqt.ZUHR,
                            NaykAamalWaqt.ASR,
                            NaykAamalWaqt.MAGHRIB,
                            NaykAamalWaqt.ISHA,
                            NaykAamalWaqt.ALL_WAQT
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chipOptions.forEach { wOpt ->
                                val sel = selectedWaqtFilter == wOpt
                                val chipLabel = wOpt?.shortBn ?: "সব আমল"
                                Surface(
                                    onClick = { selectedWaqtFilter = wOpt },
                                    shape = CircleShape,
                                    color = if (sel) colors.secondaryAccent else colors.glassSurface,
                                    border = BorderStroke(1.dp, if (sel) colors.secondaryAccent else colors.glassBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("nayk_waqt_chip_${wOpt?.key ?: "all"}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                        Text(
                                            text = chipLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (sel) Color.White else colors.titleText,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Auto-show Weekly Questions on Friday (when viewing Today & unfiltered)
                    if (!isViewingYesterday && selectedWaqtFilter == null && isFridayToday && weeklyItems.isNotEmpty()) {
                        item(key = "friday_weekly_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.secondaryAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "আজ জুমুআর দিন — সাপ্তাহিক প্রশ্নগুলোও নিচে যুক্ত করা হয়েছে",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.secondaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                        items(weeklyItems, key = { "today_weekly_${it.number}" }) { item ->
                            NaykAamalQuestionCard(
                                item = item,
                                answer = weeklyAnswers[item.number],
                                softExempt = isFemalePauseActive && item.excuseExempt,
                                waqtBadges = NaykAamalWaqtMapper.effectiveWaqtsFor(genderMode, item, pinnedMap[item.number].orEmpty()),
                                language = lang,
                                onMarkDone = { toggleAnswer(item, NaykAamalAnswer.DONE) },
                                onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) },
                                onPinWaqt = null
                            )
                        }
                    }

                    // Auto-show Monthly Questions on 29th & 30th (auto-hide once all completed!)
                    if (!isViewingYesterday && selectedWaqtFilter == null && isMonthlyWindow && !monthlyAllDone && monthlyItems.isNotEmpty()) {
                        item(key = "monthly_window_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.primaryAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "ইংরেজি মাসের শেষ দিন (${formatDigits(todayCal.get(Calendar.DAY_OF_MONTH), lang)} তারিখ) — মাসিক প্রশ্নগুলো পূরণ করলে স্বয়ংক্রিয়ভাবে এখান থেকে লুকিয়ে যাবে",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                        items(monthlyItems, key = { "today_monthly_${it.number}" }) { item ->
                            NaykAamalQuestionCard(
                                item = item,
                                answer = monthlyAnswers[item.number],
                                softExempt = isFemalePauseActive && item.excuseExempt,
                                waqtBadges = NaykAamalWaqtMapper.effectiveWaqtsFor(genderMode, item, pinnedMap[item.number].orEmpty()),
                                language = lang,
                                onMarkDone = { toggleAnswer(item, NaykAamalAnswer.DONE) },
                                onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) },
                                onPinWaqt = null
                            )
                        }
                    }

                    // Group daily questions by stage
                    val grouped = filteredDailyItems.groupBy { it.stage.ifBlank { "দৈনিক নেক আমল" } }
                    grouped.forEach { (stage, stageItems) ->
                        item(key = "stage_header_$stage") {
                            Text(
                                text = stage,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                            )
                        }
                        items(stageItems, key = { "daily_${it.number}" }) { item ->
                            NaykAamalQuestionCard(
                                item = item,
                                answer = dailyAnswers[item.number],
                                softExempt = isFemalePauseActive && item.excuseExempt,
                                waqtBadges = NaykAamalWaqtMapper.effectiveWaqtsFor(genderMode, item, pinnedMap[item.number].orEmpty()),
                                language = lang,
                                onMarkDone = { toggleAnswer(item, NaykAamalAnswer.DONE) },
                                onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) },
                                onPinWaqt = { pinDialogItem = item }
                            )
                        }
                    }

                    // End-of-day Summary & Dua Card
                    item(key = "daily_summary_card") {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .testTag("nayk_daily_summary_card"),
                            cornerRadius = 22.dp,
                            strongSurface = true,
                            borderColor = colors.doneAccent.copy(alpha = 0.45f),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "দিনের সারাংশ ও দোয়া",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SummaryStatPill("করেছি", formatDigits(doneCount, lang), colors.doneAccent, Modifier.weight(1f))
                                    SummaryStatPill("ছুটেছে", formatDigits(missedItems.size, lang), Color(0xFFD97706), Modifier.weight(1f))
                                }
                                Text(
                                    text = when {
                                        doneCount >= dailyItems.size - 3 && dailyItems.isNotEmpty() ->
                                            "مَا شَاءَ اللّٰهُ — আজকের মুহাসাবা অত্যন্ত চমৎকার হয়েছে। আল্লাহ আপনার ইস্তিকামাত আরও বাড়িয়ে দিন।"
                                        doneCount >= dailyItems.size / 2 ->
                                            "الْحَمْدُ لِلّٰهِ، দারুণ চেষ্টা! আগামীকাল বাকি আমলগুলোও পূর্ণ হবে، إِنْ شَاءَ اللّٰهُ।"
                                        else ->
                                            "নিরাশ হবেন না—প্রতিটি ছোট্ট চেষ্টাই আল্লাহর কাছে মূল্যবান। আগামীকাল আবার নতুনভাবে শুরু করুন।"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.bodyText
                                )
                                if (missedItems.isNotEmpty()) {
                                    Text(
                                        text = "আগামীকালের লক্ষ্য (${formatDigits(missedItems.size, lang)}টি): " +
                                            missedItems.take(5).joinToString(", ") { "#${formatDigits(it.number, lang)}" } +
                                            if (missedItems.size > 5) " ..." else "",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.mutedText
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = nightDuaArabic,
                                            fontFamily = fonts.arabic,
                                            fontSize = 20.sp,
                                            color = colors.titleText,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 32.sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = nightDuaBangla,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.bodyText,
                                            textAlign = TextAlign.Center
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString("$nightDuaArabic\n\n$nightDuaBangla"))
                                                    onShowMessage("দোয়াটি কপি করা হয়েছে")
                                                },
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("nayk_copy_dua_btn")
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("কপি")
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    val shareText = "আজকের নেক আমল হিসাব: $doneCount/${dailyItems.size}\n\n$nightDuaArabic\n$nightDuaBangla"
                                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                                    }
                                                    context.startActivity(Intent.createChooser(sendIntent, "শেয়ার করুন"))
                                                },
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("nayk_share_dua_btn")
                                            ) {
                                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("শেয়ার")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                NaykAamalTab.WEEKLY -> {
                    items(weeklyItems, key = { "weekly_${it.number}" }) { item ->
                        NaykAamalQuestionCard(
                            item = item,
                            answer = weeklyAnswers[item.number],
                            softExempt = isFemalePauseActive && item.excuseExempt,
                            language = lang,
                            onMarkDone = { toggleAnswer(item, NaykAamalAnswer.DONE) },
                            onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) }
                        )
                    }
                }

                NaykAamalTab.MONTHLY -> {
                    items(monthlyItems, key = { "monthly_${it.number}" }) { item ->
                        NaykAamalQuestionCard(
                            item = item,
                            answer = monthlyAnswers[item.number],
                            softExempt = isFemalePauseActive && item.excuseExempt,
                            language = lang,
                            onMarkDone = { toggleAnswer(item, NaykAamalAnswer.DONE) },
                            onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) }
                        )
                    }
                }

                NaykAamalTab.YEARLY_LIFE -> {
                    item(key = "yearly_header") {
                        Text(
                            text = "বার্ষিক নেক আমল",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(yearlyItems, key = { "yearly_${it.number}" }) { item ->
                        NaykAamalQuestionCard(
                            item = item,
                            answer = yearlyAnswers[item.number],
                            softExempt = false,
                            language = lang,
                            onMarkDone = { toggleAnswer(item, NaykAamalAnswer.DONE) },
                            onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) }
                        )
                    }
                    item(key = "lifetime_header") {
                        Text(
                            text = "সারাজীবনের নেক আমল",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(lifetimeItems, key = { "life_${it.number}" }) { item ->
                        NaykAamalQuestionCard(
                            item = item,
                            answer = lifetimeAnswers[item.number],
                            softExempt = false,
                            language = lang,
                            onMarkDone = { toggleAnswer(item, NaykAamalAnswer.DONE) },
                            onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) }
                        )
                    }
                }

                NaykAamalTab.REPORT -> {
                    item(key = "monthly_stats_card") {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 22.dp,
                            strongSurface = true,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.BarChart, contentDescription = null, tint = colors.primaryAccent)
                                    Text(
                                        text = "মাসিক নেক আমল রিপোর্ট (${monthlyStats.monthKey})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SummaryStatPill("পূরণকৃত দিন", formatDigits(monthlyStats.daysRecorded, lang), colors.primaryAccent, Modifier.weight(1f))
                                    SummaryStatPill("মোট করেছি", formatDigits(monthlyStats.totalDone, lang), colors.doneAccent, Modifier.weight(1f))
                                    SummaryStatPill("মোট ছুটেছে", formatDigits(monthlyStats.totalMissed, lang), Color(0xFFD97706), Modifier.weight(1f))
                                }

                                if (monthlyStats.topConsistentItems.isNotEmpty()) {
                                    Text(
                                        text = "সবচেয়ে নিয়মিত আমলসমূহ",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    monthlyStats.topConsistentItems.forEach { (item, count) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "#${formatDigits(item.number, lang)} ${item.text}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.bodyText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                                            )
                                            Text(
                                                text = "${formatDigits(count, lang)} দিন",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.doneAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                if (monthlyStats.reasonBreakdown.isNotEmpty()) {
                                    Text(
                                        text = "অনুপস্থিতির সংরক্ষিত কারণ (ব্যক্তিগত)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    monthlyStats.reasonBreakdown.forEach { (reason, count) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(reason.label(lang), style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                                            Text("${formatDigits(count, lang)} বার", style = MaterialTheme.typography.labelMedium, color = colors.titleText, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bonus Title Section (মাহবুবে আত্তার / আত্তারের মাদানী মেয়ে)
                    if (deck.bonusRules.isNotEmpty()) {
                        item(key = "bonus_rules_card") {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 22.dp,
                                borderColor = colors.secondaryAccent.copy(alpha = 0.45f),
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = colors.secondaryAccent)
                                        Text(
                                            text = deck.bonusTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (deck.bonusIntro.isNotBlank()) {
                                        Text(
                                            text = deck.bonusIntro,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText
                                        )
                                    }
                                    deck.bonusRules.forEach { rule ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Verified,
                                                contentDescription = null,
                                                tint = colors.secondaryAccent,
                                                modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                            )
                                            Text(
                                                text = rule,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.bodyText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // 1-Tap Waqt Pinning Dialog
    pinDialogItem?.let { item ->
        val pinnedForItem = pinnedMap[item.number].orEmpty()
        AlertDialog(
            onDismissRequest = { pinDialogItem = null },
            title = { Text("ওয়াক্তে পিন করুন (#${formatDigits(item.number, lang)})", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    NaykAamalWaqt.PINNABLE_WAQTS.forEach { w ->
                        val checked = w in pinnedForItem
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pin_waqt_row_${w.key}")
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    store.togglePinnedWaqt(genderMode, item.number, w)
                                    pinRevision++
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(w.labelBn, style = MaterialTheme.typography.bodyMedium, color = colors.titleText)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pinDialogItem = null
                    onShowMessage("ওয়াক্ত পিন সংরক্ষিত হয়েছে")
                }) { Text("সম্পন্ন") }
            }
        )
    }
}

@Composable
private fun NaykAamalQuestionCard(
    item: NaykAamalItem,
    answer: NaykAamalAnswer?,
    softExempt: Boolean,
    waqtBadges: Set<NaykAamalWaqt> = emptySet(),
    language: AppLanguage,
    onMarkDone: () -> Unit,
    onMarkMissed: () -> Unit,
    onPinWaqt: (() -> Unit)? = null
) {
    val colors = LocalLiquidGlassColors.current
    val borderColor = when {
        answer == NaykAamalAnswer.DONE -> colors.doneAccent.copy(alpha = 0.55f)
        answer == NaykAamalAnswer.MISSED -> Color(0xFFD97706).copy(alpha = 0.45f)
        else -> colors.glassBorder
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nayk_item_card_${item.number}"),
        cornerRadius = 18.dp,
        borderColor = borderColor,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (answer == NaykAamalAnswer.DONE) {
                        colors.doneAccent
                    } else {
                        colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = formatDigits(item.number, language),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (answer == NaykAamalAnswer.DONE) Color.White else colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (softExempt) colors.mutedText else colors.titleText,
                        lineHeight = 22.sp
                    )
                    val shownBadges = waqtBadges.filter { it != NaykAamalWaqt.ANYTIME }.take(3)
                    if (shownBadges.isNotEmpty() || softExempt) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            shownBadges.forEach { w ->
                                Surface(
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f)
                                ) {
                                    Text(
                                        text = w.shortBn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (softExempt) {
                                Text(
                                    text = "ওজরকালীন যিকির ও দরূদ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.secondaryAccent,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
                if (onPinWaqt != null) {
                    IconButton(
                        onClick = onPinWaqt,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("nayk_pin_btn_${item.number}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "ওয়াক্তে পিন করুন",
                            tint = if (waqtBadges.any { it in NaykAamalWaqt.PINNABLE_WAQTS }) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val doneSelected = answer == NaykAamalAnswer.DONE
                Surface(
                    onClick = onMarkDone,
                    shape = RoundedCornerShape(12.dp),
                    color = if (doneSelected) colors.doneAccent else colors.glassSurface,
                    border = BorderStroke(
                        1.dp,
                        if (doneSelected) colors.doneAccent else colors.glassBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("nayk_done_btn_${item.number}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "করেছি",
                            tint = if (doneSelected) Color.White else colors.doneAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "করেছি",
                            color = if (doneSelected) Color.White else colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val missedSelected = answer == NaykAamalAnswer.MISSED
                val missedTint = Color(0xFFD97706)
                Surface(
                    onClick = onMarkMissed,
                    shape = RoundedCornerShape(12.dp),
                    color = if (missedSelected) missedTint else colors.glassSurface,
                    border = BorderStroke(
                        1.dp,
                        if (missedSelected) missedTint else colors.glassBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("nayk_missed_btn_${item.number}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "করিনি",
                            tint = if (missedSelected) Color.White else missedTint,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "করিনি",
                            color = if (missedSelected) Color.White else colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText,
                maxLines = 1
            )
        }
    }
}
