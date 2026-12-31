package com.example.ui.screens

import com.example.ui.theme.contrastOnAccent

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.util.ClipboardHelper
import androidx.compose.ui.platform.testTag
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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

private enum class NaykAamalTab(val titleBn: String, val titleUr: String, val titleEn: String) {
    TODAY("আজকের", "آج کے", "Today"),
    WEEKLY("সাপ্তাহিক", "ہفتہ وار", "Weekly"),
    MONTHLY("মাসিক", "ماہانہ", "Monthly"),
    YEARLY_LIFE("বার্ষিক ও সারাজীবন", "سالانہ و عمر بھر", "Yearly & Life"),
    REPORT("রিপোর্ট ও দোয়া", "رپورٹ و دعا", "Report & Dua");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.BANGLA -> titleBn
    }
}

private data class NaykUndoState(
    val item: NaykAamalItem,
    val periodKey: String,
    val prevAnswer: NaykAamalAnswer?
)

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
    var lang by remember(settings.language) { mutableStateOf(settings.language) }

    val genderMode = settings.userGenderMode
    val deck = remember(catalog, genderMode) { catalog.deckFor(genderMode) }
    val todayCal = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val todayKey = remember(todayCal) { store.periodKeyFor(NaykAamalFrequency.DAILY, todayCal) }
    val yesterdayKey = remember(todayCal) { store.yesterdayDateKey(todayCal) }
    val isFridayToday = remember(todayCal) { store.isFriday(todayCal) }
    val isMonthlyWindow = remember(todayCal) { store.isMonthlyWindowOpen(todayCal) }
    val isFemalePauseActive = genderMode == UserGenderMode.FEMALE && settings.sistersPrivateLog.pauseActive

    fun offsetForDateKey(dateKey: String?): Int {
        if (dateKey.isNullOrBlank()) return 0
        val parsed = runCatching {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.parse(dateKey)
        }.getOrNull() ?: return 0
        val targetCal = Calendar.getInstance().apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffDays = ((targetCal.timeInMillis - todayCal.timeInMillis) / 86_400_000L).toInt()
        return diffDays.coerceAtMost(0)
    }

    var activeTab by remember { mutableStateOf(NaykAamalTab.TODAY) }
    var selectedDateOffsetDays by remember(initialDateKey, todayKey) {
        mutableIntStateOf(offsetForDateKey(initialDateKey))
    }
    val selectedCal = remember(todayCal, selectedDateOffsetDays) {
        (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, selectedDateOffsetDays) }
    }
    val activeDateKey = remember(selectedCal) { store.periodKeyFor(NaykAamalFrequency.DAILY, selectedCal) }
    val isViewingPastDate = selectedDateOffsetDays < 0
    val isViewingYesterday = selectedDateOffsetDays == -1
    var selectedWaqtFilter by remember(initialWaqtFilterKey) {
        mutableStateOf(NaykAamalWaqt.fromKey(initialWaqtFilterKey))
    }
    var pinDialogItem by remember { mutableStateOf<NaykAamalItem?>(null) }
    var hideCompletedDaily by remember { mutableStateOf(true) }
    var showReminderPanel by remember { mutableStateOf(false) }
    var answerRevision by remember { mutableIntStateOf(0) }
    var pinRevision by remember { mutableIntStateOf(0) }
    var pendingUndo by remember(genderMode) { mutableStateOf<NaykUndoState?>(null) }

    LaunchedEffect(pendingUndo) {
        if (pendingUndo != null) {
            delay(3500L)
            pendingUndo = null
        }
    }

    val dailyPeriodKey = activeDateKey
    val weeklyPeriodKey = remember(selectedCal) { store.periodKeyFor(NaykAamalFrequency.WEEKLY, selectedCal) }
    val monthlyPeriodKey = remember(selectedCal) { store.periodKeyFor(NaykAamalFrequency.MONTHLY, selectedCal) }
    val yearlyPeriodKey = remember(selectedCal) { store.periodKeyFor(NaykAamalFrequency.YEARLY, selectedCal) }
    val lifePeriodKey = "lifetime"

    val formattedSelectedDate = remember(selectedCal, lang) {
        val bnMonths = arrayOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val urMonths = arrayOf(
            "جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون",
            "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"
        )
        val enMonths = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val d = selectedCal.get(Calendar.DAY_OF_MONTH)
        val m = selectedCal.get(Calendar.MONTH).coerceIn(0, 11)
        val y = selectedCal.get(Calendar.YEAR)
        val dStr = formatDigits(d, lang)
        val yStr = formatDigits(y, lang)
        when (lang) {
            AppLanguage.BANGLA -> "$dStr ${bnMonths[m]} $yStr"
            AppLanguage.URDU -> "$dStr ${urMonths[m]} $yStr"
            AppLanguage.ENGLISH -> "$d ${enMonths[m]} $y"
        }
    }
    val selectedDateHeadline = remember(selectedDateOffsetDays, formattedSelectedDate, lang) {
        when (selectedDateOffsetDays) {
            0 -> when (lang) {
                AppLanguage.URDU -> "آج • $formattedSelectedDate"
                AppLanguage.ENGLISH -> "Today • $formattedSelectedDate"
                AppLanguage.BANGLA -> "আজ • $formattedSelectedDate"
            }
            -1 -> when (lang) {
                AppLanguage.URDU -> "کل • $formattedSelectedDate"
                AppLanguage.ENGLISH -> "Yesterday • $formattedSelectedDate"
                AppLanguage.BANGLA -> "গতকাল • $formattedSelectedDate"
            }
            else -> formattedSelectedDate
        }
    }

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

    var hideRevision by remember { mutableIntStateOf(0) }
    var hideDialogItem by remember { mutableStateOf<NaykAamalItem?>(null) }
    val hiddenItems = remember(genderMode, hideRevision) { store.getHiddenItemsSet(genderMode) }

    val rawDailyItems = remember(deck) { deck.itemsByFrequency(NaykAamalFrequency.DAILY) }
    val dailyItems = remember(rawDailyItems, hiddenItems) { rawDailyItems.filter { it.number !in hiddenItems } }
    val filteredDailyItems = remember(dailyItems, selectedWaqtFilter, genderMode, pinnedMap) {
        val f = selectedWaqtFilter
        if (f == null) dailyItems
        else dailyItems.filter { NaykAamalWaqtMapper.matchesWaqt(genderMode, it, pinnedMap[it.number].orEmpty(), f) }
    }
    val weeklyItems = remember(deck, hiddenItems) { deck.itemsByFrequency(NaykAamalFrequency.WEEKLY).filter { it.number !in hiddenItems } }
    val monthlyItems = remember(deck, hiddenItems) { deck.itemsByFrequency(NaykAamalFrequency.MONTHLY).filter { it.number !in hiddenItems } }
    val yearlyItems = remember(deck, hiddenItems) { deck.itemsByFrequency(NaykAamalFrequency.YEARLY).filter { it.number !in hiddenItems } }
    val lifetimeItems = remember(deck, hiddenItems) { deck.itemsByFrequency(NaykAamalFrequency.LIFETIME).filter { it.number !in hiddenItems } }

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
        val prev = currentMap[item.number]
        val next = if (prev == target) null else target
        store.setAnswer(genderMode, item.frequency, item.number, next, key)
        if (item.frequency == NaykAamalFrequency.DAILY && next != null && hideCompletedDaily) {
            pendingUndo = NaykUndoState(item = item, periodKey = key, prevAnswer = prev)
        } else if (pendingUndo?.item?.number == item.number && next == null) {
            pendingUndo = null
        }
        answerRevision++
    }

    val nightDuaArabic = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ"
    val nightDuaTranslation = when (lang) {
        AppLanguage.URDU -> "اے اللہ! اپنے ذکر، شکر اور بہترین انداز میں عبادت کرنے پر میری مدد فرما۔ آج جو نیک اعمال رہ گئے انہیں معاف فرما اور کل بہتر انداز میں ادا کرنے کی توفیق عطا فرما۔ آمِيْن"
        AppLanguage.ENGLISH -> "O Allah! Help me to remember You, thank You, and worship You well. Forgive the good deeds I missed today and grant me strength to fulfill them better tomorrow. Ameen."
        AppLanguage.BANGLA -> "হে আল্লাহ! আমাকে আপনার যিকির, শুকরিয়া এবং উত্তমরূপে ইবাদত করার তাওফীক দান করুন। আজকের যেসব নেক আমল ছুটে গেছে তা ক্ষমা করুন এবং আগামীকাল আরও সুন্দরভাবে আদায়ের শক্তি দিন। آمِيْن"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nayk_aamal_screen")
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Compact Single-Line Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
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
            Text(
                text = when (lang) {
                    AppLanguage.URDU -> if (genderMode == UserGenderMode.FEMALE) "نیک اعمال (خواتین • 63)" else "نیک اعمال (مرد • 72)"
                    AppLanguage.ENGLISH -> if (genderMode == UserGenderMode.FEMALE) "Nayk Aamal (63)" else "Nayk Aamal (72)"
                    AppLanguage.BANGLA -> if (genderMode == UserGenderMode.FEMALE) "নেক আমল (মহিলা • ৬৩)" else "নেক আমল (পুরুষ • ৭২)"
                },
                style = MaterialTheme.typography.titleMedium,
                color = colors.titleText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { showReminderPanel = !showReminderPanel },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("nayk_aamal_reminder_toggle_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = when (lang) {
                        AppLanguage.URDU -> "یاد دہانی کی ترتیب"
                        AppLanguage.ENGLISH -> "Reminder settings"
                        AppLanguage.BANGLA -> "রিমাইন্ডার সেটিংস"
                    },
                    tint = if (showReminderPanel || settings.naykAamalReminderEnabled) colors.doneAccent else colors.mutedText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Surface(
                shape = CircleShape,
                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                border = BorderStroke(0.9.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Text(
                    text = "${formatDigits(doneCount, lang)}/${formatDigits(dailyItems.size, lang)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Compact inline BN | UR | EN language chips (48dp touch targets)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                AppLanguage.BANGLA to "BN",
                AppLanguage.URDU to "UR",
                AppLanguage.ENGLISH to "EN"
            ).forEach { (option, code) ->
                val selected = lang == option
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) colors.primaryAccent else colors.glassSurfaceStrong,
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = if (selected) colors.primaryAccent else colors.glassBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(28.dp)
                        .testTag("nayk_lang_chip_${code.lowercase()}")
                        .clickable { lang = option }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Text(
                            text = code,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) colors.primaryAccent.contrastOnAccent() else colors.titleText
                        )
                    }
                }
            }
        }

        // Collapsible Nightly Reminder Strip (toggled cleanly from header Bell icon)
        AnimatedVisibility(visible = showReminderPanel) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, colors.glassBorder.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(start = 12.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = if (settings.naykAamalReminderEnabled) colors.doneAccent else colors.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (settings.naykAamalUseIshaOffset) {
                            when (lang) {
                                AppLanguage.URDU -> "یاد دہانی: عشاء کے 1 گھنٹے بعد"
                                AppLanguage.ENGLISH -> "Reminder: 1 hr after Isha"
                                AppLanguage.BANGLA -> "রিমাইন্ডার: এশার ১ ঘণ্টা পর"
                            }
                        } else {
                            val timeText = String.format(Locale.US, "%02d:%02d", settings.naykAamalReminderHour, settings.naykAamalReminderMinute)
                            when (lang) {
                                AppLanguage.URDU -> "رات کی یاد دہانی: $timeText"
                                AppLanguage.ENGLISH -> "Night reminder: $timeText"
                                AppLanguage.BANGLA -> "রিমাইন্ডার: $timeText"
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    onUpdateReminder(true, h, m, false)
                                    val timeText = String.format(Locale.US, "%02d:%02d", h, m)
                                    onShowMessage(
                                        when (lang) {
                                            AppLanguage.URDU -> "نیک اعمال کی یاد دہانی $timeText پر سیٹ ہو گئی"
                                            AppLanguage.ENGLISH -> "Nayk Aamal reminder set for $timeText"
                                            AppLanguage.BANGLA -> "নেক আমল রিমাইন্ডার $timeText-এ সেট হয়েছে"
                                        }
                                    )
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
                        Icon(
                            Icons.Filled.Schedule,
                            contentDescription = "Set reminder time",
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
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
        }

        // Slim Compact Scrollable Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NaykAamalTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    onClick = { activeTab = tab },
                    shape = CircleShape,
                    color = if (selected) colors.primaryAccent else colors.glassSurface,
                    border = BorderStroke(
                        0.9.dp,
                        if (selected) colors.primaryAccent else colors.glassBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("nayk_tab_${tab.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.primaryAccent.contrastOnAccent() else colors.titleText,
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
                    item(key = "daily_compact_control_bar") {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(
                                        onClick = { selectedDateOffsetDays -= 1 },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("nayk_date_prev_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ChevronLeft,
                                            contentDescription = "Previous day",
                                            tint = colors.titleText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            val dlg = DatePickerDialog(
                                                context,
                                                { _, y, m, d ->
                                                    val picked = Calendar.getInstance().apply {
                                                        set(y, m, d, 12, 0, 0)
                                                        set(Calendar.MILLISECOND, 0)
                                                    }
                                                    val diff = ((picked.timeInMillis - todayCal.timeInMillis) / 86_400_000L).toInt()
                                                    selectedDateOffsetDays = diff.coerceAtMost(0)
                                                },
                                                selectedCal.get(Calendar.YEAR),
                                                selectedCal.get(Calendar.MONTH),
                                                selectedCal.get(Calendar.DAY_OF_MONTH)
                                            )
                                            dlg.datePicker.maxDate = todayCal.timeInMillis
                                            dlg.show()
                                        },
                                        shape = CircleShape,
                                        color = if (isViewingPastDate) colors.primaryAccent.copy(alpha = 0.14f) else colors.glassSurfaceStrong,
                                        border = BorderStroke(
                                            0.85.dp,
                                            if (isViewingPastDate) colors.primaryAccent.copy(alpha = 0.45f) else colors.glassBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("nayk_date_picker_pill")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.primaryAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = selectedDateHeadline,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${formatDigits((progressRatio * 100).toInt(), lang)}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.doneAccent,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { if (selectedDateOffsetDays < 0) selectedDateOffsetDays += 1 },
                                        enabled = selectedDateOffsetDays < 0,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("nayk_date_next_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ChevronRight,
                                            contentDescription = "Next day",
                                            tint = if (selectedDateOffsetDays < 0) colors.titleText else colors.mutedText.copy(alpha = 0.35f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { hideCompletedDaily = !hideCompletedDaily },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("nayk_hide_completed_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (hideCompletedDaily) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = when (lang) {
                                                AppLanguage.URDU -> if (hideCompletedDaily) "مکمل دکھائیں" else "مکمل چھپائیں"
                                                AppLanguage.ENGLISH -> if (hideCompletedDaily) "Show done" else "Hide done"
                                                AppLanguage.BANGLA -> if (hideCompletedDaily) "সম্পন্ন দেখান" else "সম্পন্ন লুকান"
                                            },
                                            tint = if (hideCompletedDaily) colors.doneAccent else colors.mutedText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { progressRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp)
                                        .height(4.dp),
                                    color = colors.doneAccent,
                                    trackColor = colors.glassBorder.copy(alpha = 0.65f)
                                )

                                AnimatedVisibility(visible = isViewingPastDate || yesterdayPendingCount > 0) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        if (isViewingPastDate) {
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "پچھلی تاریخ کے اعمال"
                                                    AppLanguage.ENGLISH -> "Filling past date"
                                                    AppLanguage.BANGLA -> "পূর্ববর্তী তারিখের আমল"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primaryAccent,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                onClick = { selectedDateOffsetDays = 0 },
                                                shape = CircleShape,
                                                color = colors.primaryAccent,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("nayk_date_jump_today_btn")
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                                ) {
                                                    Text(
                                                        text = when (lang) {
                                                            AppLanguage.URDU -> "آج"
                                                            AppLanguage.ENGLISH -> "Today"
                                                            AppLanguage.BANGLA -> "আজ"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.primaryAccent.contrastOnAccent(),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        } else if (yesterdayPendingCount > 0) {
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "کل کے ${formatDigits(yesterdayPendingCount, lang)} اعمال باقی"
                                                    AppLanguage.ENGLISH -> "$yesterdayPendingCount missed yesterday"
                                                    AppLanguage.BANGLA -> "গতকালের ${formatDigits(yesterdayPendingCount, lang)}টি বাকি"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mutedText,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                onClick = { selectedDateOffsetDays = -1 },
                                                shape = CircleShape,
                                                color = colors.glassSurfaceStrong,
                                                border = BorderStroke(0.85.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("nayk_date_yesterday")
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                ) {
                                                    Text(
                                                        text = when (lang) {
                                                            AppLanguage.URDU -> "کل"
                                                            AppLanguage.ENGLISH -> "Yesterday"
                                                            AppLanguage.BANGLA -> "গতকাল"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.primaryAccent,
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

                    // Compact Waqt Filter Chips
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            chipOptions.forEach { wOpt ->
                                val sel = selectedWaqtFilter == wOpt
                                val chipLabel = wOpt?.let {
                                    when (lang) {
                                        AppLanguage.URDU -> when (it) {
                                            NaykAamalWaqt.FAJR -> "فجر"
                                            NaykAamalWaqt.ZUHR -> "ظہر"
                                            NaykAamalWaqt.ASR -> "عصر"
                                            NaykAamalWaqt.MAGHRIB -> "مغرب"
                                            NaykAamalWaqt.ISHA -> "عشاء"
                                            NaykAamalWaqt.ALL_WAQT -> "5 اوقات"
                                            NaykAamalWaqt.MONDAY -> "پیر"
                                            NaykAamalWaqt.WEEKLY -> "ہفتہ وار"
                                            NaykAamalWaqt.MONTHLY -> "ماہانہ"
                                            NaykAamalWaqt.ANYTIME -> "ہر وقت"
                                        }
                                        AppLanguage.ENGLISH -> when (it) {
                                            NaykAamalWaqt.FAJR -> "Fajr"
                                            NaykAamalWaqt.ZUHR -> "Zuhr"
                                            NaykAamalWaqt.ASR -> "Asr"
                                            NaykAamalWaqt.MAGHRIB -> "Maghrib"
                                            NaykAamalWaqt.ISHA -> "Isha"
                                            NaykAamalWaqt.ALL_WAQT -> "5 Waqts"
                                            NaykAamalWaqt.MONDAY -> "Monday"
                                            NaykAamalWaqt.WEEKLY -> "Weekly"
                                            NaykAamalWaqt.MONTHLY -> "Monthly"
                                            NaykAamalWaqt.ANYTIME -> "Anytime"
                                        }
                                        AppLanguage.BANGLA -> it.shortBn
                                    }
                                } ?: when (lang) {
                                    AppLanguage.URDU -> "تمام"
                                    AppLanguage.ENGLISH -> "All"
                                    AppLanguage.BANGLA -> "সব"
                                }
                                Surface(
                                    onClick = { selectedWaqtFilter = wOpt },
                                    shape = CircleShape,
                                    color = if (sel) colors.secondaryAccent else colors.glassSurface,
                                    border = BorderStroke(0.85.dp, if (sel) colors.secondaryAccent else colors.glassBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("nayk_waqt_chip_${wOpt?.key ?: "all"}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = chipLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (sel) colors.secondaryAccent.contrastOnAccent() else colors.titleText,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Auto-show Weekly Questions on Friday (when viewing Today & unfiltered)
                    if (!isViewingPastDate && selectedWaqtFilter == null && isFridayToday && weeklyItems.isNotEmpty()) {
                        item(key = "friday_weekly_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.secondaryAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "آج جمعہ ہے — ہفتہ وار سوالات بھی نیچے شامل کر دیے گئے ہیں"
                                        AppLanguage.ENGLISH -> "Today is Friday — weekly questions are also included below"
                                        AppLanguage.BANGLA -> "আজ জুমুআর দিন — সাপ্তাহিক প্রশ্নগুলোও নিচে যুক্ত করা হয়েছে"
                                    },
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
                                onPinWaqt = null,
                                onHideItem = { hideDialogItem = item }
                            )
                        }
                    }

                    // Auto-show Monthly Questions on 29th & 30th (auto-hide once all completed!)
                    if (!isViewingPastDate && selectedWaqtFilter == null && isMonthlyWindow && !monthlyAllDone && monthlyItems.isNotEmpty()) {
                        item(key = "monthly_window_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.primaryAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "مہینے کا آخری دن (${formatDigits(todayCal.get(Calendar.DAY_OF_MONTH), lang)} تاریخ) — ماہانہ سوالات مکمل ہوتے ہی خودبخود چھپ جائیں گے"
                                        AppLanguage.ENGLISH -> "Month-end (Day ${todayCal.get(Calendar.DAY_OF_MONTH)}) — monthly questions hide automatically once completed"
                                        AppLanguage.BANGLA -> "ইংরেজি মাসের শেষ দিন (${formatDigits(todayCal.get(Calendar.DAY_OF_MONTH), lang)} তারিখ) — মাসিক প্রশ্নগুলো পূরণ করলে স্বয়ংক্রিয়ভাবে এখান থেকে লুকিয়ে যাবে"
                                    },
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
                                onPinWaqt = null,
                                onHideItem = { hideDialogItem = item }
                            )
                        }
                    }

                    // Group daily questions by stage
                    val defaultStageLabel = when (lang) {
                        AppLanguage.URDU -> "روزانہ نیک اعمال"
                        AppLanguage.ENGLISH -> "Daily Nayk Aamal"
                        AppLanguage.BANGLA -> "দৈনিক নেক আমল"
                    }
                    val visibleDailyItems = if (hideCompletedDaily) {
                        filteredDailyItems.filter { dailyAnswers[it.number] == null }
                    } else {
                        filteredDailyItems
                    }
                    if (visibleDailyItems.isEmpty() && filteredDailyItems.isNotEmpty()) {
                        item(key = "nayk_all_done_card") {
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("nayk_all_done_card"),
                                cornerRadius = 20.dp,
                                strongSurface = true,
                                borderColor = colors.doneAccent.copy(alpha = 0.55f),
                                contentPadding = PaddingValues(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = colors.doneAccent,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "ماشاءاللہ! تمام اعمال مکمل ہو گئے"
                                            AppLanguage.ENGLISH -> "MashaAllah! All amals completed"
                                            AppLanguage.BANGLA -> "মাশাআল্লাহ! সবগুলো নেক আমল সম্পন্ন হয়েছে"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.doneAccent,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    TextButton(onClick = { hideCompletedDaily = false }) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "مکمل شدہ اعمال دیکھیں"
                                                AppLanguage.ENGLISH -> "Show completed amals"
                                                AppLanguage.BANGLA -> "সম্পন্ন আমলগুলো আনহাইড করুন"
                                            },
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val grouped = visibleDailyItems.groupBy { it.stage.ifBlank { defaultStageLabel } }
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
                                modifier = Modifier.animateItem(),
                                item = item,
                                answer = dailyAnswers[item.number],
                                softExempt = isFemalePauseActive && item.excuseExempt,
                                waqtBadges = NaykAamalWaqtMapper.effectiveWaqtsFor(genderMode, item, pinnedMap[item.number].orEmpty()),
                                language = lang,
                                onMarkDone = { toggleAnswer(item, NaykAamalAnswer.DONE) },
                                onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) },
                                onPinWaqt = { pinDialogItem = item },
                                onHideItem = { hideDialogItem = item }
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
                                    text = when (lang) {
                                        AppLanguage.URDU -> "دن کا خلاصہ اور دعا"
                                        AppLanguage.ENGLISH -> "Daily Summary & Dua"
                                        AppLanguage.BANGLA -> "দিনের সারাংশ ও দোয়া"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SummaryStatPill(
                                        label = when (lang) {
                                            AppLanguage.URDU -> "ادا کیا"
                                            AppLanguage.ENGLISH -> "Done"
                                            AppLanguage.BANGLA -> "করেছি"
                                        },
                                        value = formatDigits(doneCount, lang),
                                        accent = colors.doneAccent,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatPill(
                                        label = when (lang) {
                                            AppLanguage.URDU -> "رہ گیا"
                                            AppLanguage.ENGLISH -> "Missed"
                                            AppLanguage.BANGLA -> "ছুটেছে"
                                        },
                                        value = formatDigits(missedItems.size, lang),
                                        accent = Color(0xFFD97706),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = when {
                                        doneCount >= dailyItems.size - 3 && dailyItems.isNotEmpty() -> when (lang) {
                                            AppLanguage.URDU -> "مَا شَاءَ اللّٰهُ — آج کا محاسبہ بہت عمدہ رہا۔ اللہ آپ کی استقامت میں اضافہ فرمائے۔"
                                            AppLanguage.ENGLISH -> "Ma Sha Allah — wonderful Muhasaba today. May Allah increase your steadfastness."
                                            AppLanguage.BANGLA -> "مَا شَاءَ اللّٰهُ — আজকের মুহাসাবা অত্যন্ত চমৎকার হয়েছে। আল্লাহ আপনার ইস্তিকামাত আরও বাড়িয়ে দিন।"
                                        }
                                        doneCount >= dailyItems.size / 2 -> when (lang) {
                                            AppLanguage.URDU -> "الْحَمْدُ لِلّٰهِ، عمدہ کوشش! کل باقی اعمال بھی پورے ہوں گے، إِنْ شَاءَ اللّٰهُ۔"
                                            AppLanguage.ENGLISH -> "Alhamdulillah, great effort! The rest will follow tomorrow, In Sha Allah."
                                            AppLanguage.BANGLA -> "الْحَمْدُ لِلّٰهِ، দারুণ চেষ্টা! আগামীকাল বাকি আমলগুলোও পূর্ণ হবে، إِنْ شَاءَ اللّٰهُ।"
                                        }
                                        else -> when (lang) {
                                            AppLanguage.URDU -> "مایوس نہ ہوں — ہر چھوٹی کوشش اللہ کے نزدیک قیمتی ہے۔ کل پھر نئے عزم سے شروع کریں۔"
                                            AppLanguage.ENGLISH -> "Do not lose hope — every small effort is precious to Allah. Begin anew tomorrow."
                                            AppLanguage.BANGLA -> "নিরাশ হবেন না—প্রতিটি ছোট্ট চেষ্টাই আল্লাহর কাছে মূল্যবান। আগামীকাল আবার নতুনভাবে শুরু করুন।"
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.bodyText
                                )
                                if (missedItems.isNotEmpty()) {
                                    val prefix = when (lang) {
                                        AppLanguage.URDU -> "کل کا ہدف (${formatDigits(missedItems.size, lang)}): "
                                        AppLanguage.ENGLISH -> "Tomorrow's goal (${missedItems.size}): "
                                        AppLanguage.BANGLA -> "আগামীকালের লক্ষ্য (${formatDigits(missedItems.size, lang)}টি): "
                                    }
                                    Text(
                                        text = prefix +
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
                                            text = nightDuaTranslation,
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
                                                    if (ClipboardHelper.copyText(context, "$nightDuaArabic\n\n$nightDuaTranslation")) {
                                                        onShowMessage(
                                                            when (lang) {
                                                                AppLanguage.URDU -> "دعا کاپی ہو گئی"
                                                                AppLanguage.ENGLISH -> "Dua copied"
                                                                AppLanguage.BANGLA -> "দোয়াটি কপি করা হয়েছে"
                                                            }
                                                        )
                                                    }
                                                },
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("nayk_copy_dua_btn")
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    when (lang) {
                                                        AppLanguage.URDU -> "کاپی"
                                                        AppLanguage.ENGLISH -> "Copy"
                                                        AppLanguage.BANGLA -> "কপি"
                                                    }
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    val summaryHdr = when (lang) {
                                                        AppLanguage.URDU -> "آج کے نیک اعمال کا حساب"
                                                        AppLanguage.ENGLISH -> "Today's Nayk Aamal"
                                                        AppLanguage.BANGLA -> "আজকের নেক আমল হিসাব"
                                                    }
                                                    val shareText = "$summaryHdr: $doneCount/${dailyItems.size}\n\n$nightDuaArabic\n$nightDuaTranslation"
                                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                                    }
                                                    val chooserTitle = when (lang) {
                                                        AppLanguage.URDU -> "شیئر کریں"
                                                        AppLanguage.ENGLISH -> "Share"
                                                        AppLanguage.BANGLA -> "শেয়ার করুন"
                                                    }
                                                    context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
                                                },
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("nayk_share_dua_btn")
                                            ) {
                                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    when (lang) {
                                                        AppLanguage.URDU -> "شیئر"
                                                        AppLanguage.ENGLISH -> "Share"
                                                        AppLanguage.BANGLA -> "শেয়ার"
                                                    }
                                                )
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
                            onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) },
                            onHideItem = { hideDialogItem = item }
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
                            onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) },
                            onHideItem = { hideDialogItem = item }
                        )
                    }
                }

                NaykAamalTab.YEARLY_LIFE -> {
                    item(key = "yearly_header") {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "سالانہ نیک اعمال"
                                AppLanguage.ENGLISH -> "Yearly Nayk Aamal"
                                AppLanguage.BANGLA -> "বার্ষিক নেক আমল"
                            },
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
                            onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) },
                            onHideItem = { hideDialogItem = item }
                        )
                    }
                    item(key = "lifetime_header") {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "عمر بھر کے نیک اعمال"
                                AppLanguage.ENGLISH -> "Lifetime Nayk Aamal"
                                AppLanguage.BANGLA -> "সারাজীবনের নেক আমল"
                            },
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
                            onMarkMissed = { toggleAnswer(item, NaykAamalAnswer.MISSED) },
                            onHideItem = { hideDialogItem = item }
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
                                        text = when (lang) {
                                            AppLanguage.URDU -> "ماہانہ نیک اعمال رپورٹ (${monthlyStats.monthKey})"
                                            AppLanguage.ENGLISH -> "Monthly Nayk Aamal Report (${monthlyStats.monthKey})"
                                            AppLanguage.BANGLA -> "মাসিক নেক আমল রিপোর্ট (${monthlyStats.monthKey})"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SummaryStatPill(
                                        label = when (lang) {
                                            AppLanguage.URDU -> "مکمل دن"
                                            AppLanguage.ENGLISH -> "Days Logged"
                                            AppLanguage.BANGLA -> "পূরণকৃত দিন"
                                        },
                                        value = formatDigits(monthlyStats.daysRecorded, lang),
                                        accent = colors.primaryAccent,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatPill(
                                        label = when (lang) {
                                            AppLanguage.URDU -> "کل ادا"
                                            AppLanguage.ENGLISH -> "Total Done"
                                            AppLanguage.BANGLA -> "মোট করেছি"
                                        },
                                        value = formatDigits(monthlyStats.totalDone, lang),
                                        accent = colors.doneAccent,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatPill(
                                        label = when (lang) {
                                            AppLanguage.URDU -> "کل رہ گئے"
                                            AppLanguage.ENGLISH -> "Total Missed"
                                            AppLanguage.BANGLA -> "মোট ছুটেছে"
                                        },
                                        value = formatDigits(monthlyStats.totalMissed, lang),
                                        accent = Color(0xFFD97706),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (monthlyStats.topConsistentItems.isNotEmpty()) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "سب سے باقاعدہ اعمال"
                                            AppLanguage.ENGLISH -> "Most Consistent Amals"
                                            AppLanguage.BANGLA -> "সবচেয়ে নিয়মিত আমলসমূহ"
                                        },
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
                                                text = "#${formatDigits(item.number, lang)} ${item.localizedText(lang)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.bodyText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                                            )
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "${formatDigits(count, lang)} دن"
                                                    AppLanguage.ENGLISH -> "$count days"
                                                    AppLanguage.BANGLA -> "${formatDigits(count, lang)} দিন"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.doneAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                if (monthlyStats.reasonBreakdown.isNotEmpty()) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "ناغے کی محفوظ وجہ (نجی)"
                                            AppLanguage.ENGLISH -> "Saved Missed Reasons (Private)"
                                            AppLanguage.BANGLA -> "অনুপস্থিতির সংরক্ষিত কারণ (ব্যক্তিগত)"
                                        },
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
                                            Text(
                                                when (lang) {
                                                    AppLanguage.URDU -> "${formatDigits(count, lang)} بار"
                                                    AppLanguage.ENGLISH -> "$count×"
                                                    AppLanguage.BANGLA -> "${formatDigits(count, lang)} বার"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bonus Title Section (মাহবুবে আত্তার / আত্তারের মাদানী মেয়ে)
                    val localizedBonusRules = deck.localizedBonusRules(lang)
                    if (localizedBonusRules.isNotEmpty()) {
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
                                            text = deck.localizedBonusTitle(lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    val localizedBonusIntro = deck.localizedBonusIntro(lang)
                                    if (localizedBonusIntro.isNotBlank()) {
                                        Text(
                                            text = localizedBonusIntro,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText
                                        )
                                    }
                                    localizedBonusRules.forEach { rule ->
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

        AnimatedVisibility(
            visible = pendingUndo != null,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .widthIn(max = 520.dp)
        ) {
            pendingUndo?.let { undo ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.titleText.copy(alpha = if (colors.isDark) 0.96f else 0.94f),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nayk_undo_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = colors.doneAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "নেক আমল #${formatDigits(undo.item.number, lang)} সংরক্ষিত"
                                AppLanguage.URDU -> "نیک عمل #${formatDigits(undo.item.number, lang)} محفوظ"
                                AppLanguage.ENGLISH -> "Nayk Aamal #${undo.item.number} saved"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.titleText.contrastOnAccent(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = {
                                store.setAnswer(
                                    genderMode,
                                    undo.item.frequency,
                                    undo.item.number,
                                    undo.prevAnswer,
                                    undo.periodKey
                                )
                                answerRevision++
                                pendingUndo = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.doneAccent.copy(alpha = 0.22f),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("nayk_undo_action_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "ফিরিয়ে আনুন"
                                        AppLanguage.URDU -> "واپس لائیں"
                                        AppLanguage.ENGLISH -> "Undo"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.doneAccent,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 1-Tap Waqt Pinning Dialog
    pinDialogItem?.let { item ->
        val pinnedForItem = pinnedMap[item.number].orEmpty()
        AlertDialog(
            onDismissRequest = { pinDialogItem = null },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "وقت میں پن کریں (#${formatDigits(item.number, lang)})"
                        AppLanguage.ENGLISH -> "Pin to Waqt (#${item.number})"
                        AppLanguage.BANGLA -> "ওয়াক্তে পিন করুন (#${formatDigits(item.number, lang)})"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = item.localizedText(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    NaykAamalWaqt.PINNABLE_WAQTS.forEach { w ->
                        val checked = w in pinnedForItem
                        val wLabel = when (lang) {
                            AppLanguage.URDU -> when (w) {
                                NaykAamalWaqt.FAJR -> "فجر و صبح"
                                NaykAamalWaqt.ZUHR -> "ظہر"
                                NaykAamalWaqt.ASR -> "عصر"
                                NaykAamalWaqt.MAGHRIB -> "مغرب"
                                NaykAamalWaqt.ISHA -> "عشاء و رات"
                                NaykAamalWaqt.ALL_WAQT -> "ہر وقت"
                                NaykAamalWaqt.MONDAY -> "پیر"
                                NaykAamalWaqt.WEEKLY -> "ہفتہ وار"
                                NaykAamalWaqt.MONTHLY -> "ماہانہ"
                                NaykAamalWaqt.ANYTIME -> "کسی بھی وقت"
                            }
                            AppLanguage.ENGLISH -> when (w) {
                                NaykAamalWaqt.FAJR -> "Fajr & Morning"
                                NaykAamalWaqt.ZUHR -> "Zuhr"
                                NaykAamalWaqt.ASR -> "Asr"
                                NaykAamalWaqt.MAGHRIB -> "Maghrib"
                                NaykAamalWaqt.ISHA -> "Isha & Night"
                                NaykAamalWaqt.ALL_WAQT -> "Every Waqt"
                                NaykAamalWaqt.MONDAY -> "Monday"
                                NaykAamalWaqt.WEEKLY -> "Weekly"
                                NaykAamalWaqt.MONTHLY -> "Monthly"
                                NaykAamalWaqt.ANYTIME -> "Anytime"
                            }
                            AppLanguage.BANGLA -> w.labelBn
                        }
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
                            Text(wLabel, style = MaterialTheme.typography.bodyMedium, color = colors.titleText)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pinDialogItem = null
                    onShowMessage(
                        when (lang) {
                            AppLanguage.URDU -> "وقت پن محفوظ ہو گیا"
                            AppLanguage.ENGLISH -> "Waqt pin saved"
                            AppLanguage.BANGLA -> "ওয়াক্ত পিন সংরক্ষিত হয়েছে"
                        }
                    )
                }) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "مکمل"
                            AppLanguage.ENGLISH -> "Done"
                            AppLanguage.BANGLA -> "সম্পন্ন"
                        }
                    )
                }
            }
        )
    }

    hideDialogItem?.let { targetItem ->
        AlertDialog(
            onDismissRequest = { hideDialogItem = null },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "کیا آپ واقعی اسے ہٹانا چاہتے ہیں؟"
                        AppLanguage.ENGLISH -> "Remove this item?"
                        AppLanguage.BANGLA -> "আসলেই কি সরিয়ে দিতে চান?"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = targetItem.localizedText(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.titleText,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "یہ نیکی فہرست سے چھپ جائے گی۔ اگر غلطی سے دب گیا ہو تو منسوخ کر دیں۔"
                            AppLanguage.ENGLISH -> "This item will be hidden from the list. Cancel if tapped by mistake."
                            AppLanguage.BANGLA -> "এই আমলটি তালিকা থেকে হাইড/সরিয়ে দেওয়া হবে। ভুল করে ট্যাপ হলে বাতিল করুন।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        store.hideItem(genderMode, targetItem.number)
                        hideRevision++
                        hideDialogItem = null
                        onShowMessage(
                            when (lang) {
                                AppLanguage.URDU -> "فہرست سے ہٹا دیا گیا"
                                AppLanguage.ENGLISH -> "Removed from list"
                                AppLanguage.BANGLA -> "তালিকা থেকে সরিয়ে দেওয়া হয়েছে"
                            }
                        )
                    },
                    modifier = Modifier.testTag("confirm_hide_nayk_btn")
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "جی، ہٹا دیں"
                            AppLanguage.ENGLISH -> "Yes, Remove"
                            AppLanguage.BANGLA -> "হ্যাঁ, সরিয়ে দিন"
                        },
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { hideDialogItem = null }) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                            AppLanguage.BANGLA -> "বাতিল"
                        }
                    )
                }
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
    onPinWaqt: (() -> Unit)? = null,
    onHideItem: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val borderColor = when {
        answer == NaykAamalAnswer.DONE -> colors.doneAccent.copy(alpha = 0.55f)
        answer == NaykAamalAnswer.MISSED -> Color(0xFFD97706).copy(alpha = 0.45f)
        else -> colors.glassBorder
    }

    LiquidGlassCard(
        modifier = modifier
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
                Text(
                    text = formatDigits(item.number, language),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (answer == NaykAamalAnswer.DONE) colors.doneAccent else colors.primaryAccent.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp, end = 2.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = item.localizedText(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (softExempt) colors.mutedText else colors.titleText,
                        lineHeight = 22.sp,
                        textAlign = if (language == AppLanguage.URDU) TextAlign.End else TextAlign.Start
                    )
                    if (softExempt) {
                        Text(
                            text = when (language) {
                                AppLanguage.URDU -> "عذر کے دوران ذکر و درود"
                                AppLanguage.ENGLISH -> "Dhikr & Durood during pause"
                                AppLanguage.BANGLA -> "ওজরকালীন যিকির ও দরূদ"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryAccent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                var showMoreMenu by remember { mutableStateOf(false) }
                Box {
                    val isPinned = waqtBadges.any { it in NaykAamalWaqt.PINNABLE_WAQTS }
                    IconButton(
                        onClick = { showMoreMenu = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("nayk_more_btn_${item.number}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = when (language) {
                                AppLanguage.URDU -> "مزید اختیارات"
                                AppLanguage.ENGLISH -> "More options"
                                AppLanguage.BANGLA -> "আরও অপশন"
                            },
                            tint = if (isPinned) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false }
                    ) {
                        if (onPinWaqt != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when (language) {
                                            AppLanguage.URDU -> "وقت میں پن کریں"
                                            AppLanguage.ENGLISH -> "Pin to Waqt"
                                            AppLanguage.BANGLA -> "ওয়াক্তে পিন করুন"
                                        }
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.PushPin, contentDescription = null, tint = colors.primaryAccent)
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onPinWaqt()
                                }
                            )
                        }
                        if (onHideItem != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when (language) {
                                            AppLanguage.URDU -> "فہرست سے ہٹائیں"
                                            AppLanguage.ENGLISH -> "Remove / Hide"
                                            AppLanguage.BANGLA -> "তালিকা থেকে সরিয়ে দিন"
                                        },
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onHideItem()
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val doneSelected = answer == NaykAamalAnswer.DONE
                Surface(
                    onClick = onMarkDone,
                    shape = CircleShape,
                    color = if (doneSelected) colors.doneAccent else colors.glassSurface.copy(alpha = 0.65f),
                    border = BorderStroke(
                        1.dp,
                        if (doneSelected) colors.doneAccent else colors.glassBorder.copy(alpha = 0.55f)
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
                        val doneLbl = when (language) {
                            AppLanguage.URDU -> "کیا"
                            AppLanguage.ENGLISH -> "Done"
                            AppLanguage.BANGLA -> "করেছি"
                        }
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = doneLbl,
                            tint = if (doneSelected) colors.doneAccent.contrastOnAccent() else colors.doneAccent.copy(alpha = 0.85f),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = doneLbl,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (doneSelected) colors.doneAccent.contrastOnAccent() else colors.titleText,
                            fontWeight = if (doneSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }

                val missedSelected = answer == NaykAamalAnswer.MISSED
                val missedTint = Color(0xFFD97706)
                Surface(
                    onClick = onMarkMissed,
                    shape = CircleShape,
                    color = if (missedSelected) missedTint else colors.glassSurface.copy(alpha = 0.65f),
                    border = BorderStroke(
                        1.dp,
                        if (missedSelected) missedTint else colors.glassBorder.copy(alpha = 0.55f)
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
                        val missedLbl = when (language) {
                            AppLanguage.URDU -> "نہیں کیا"
                            AppLanguage.ENGLISH -> "Missed"
                            AppLanguage.BANGLA -> "করিনি"
                        }
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = missedLbl,
                            tint = if (missedSelected) missedTint.contrastOnAccent() else missedTint.copy(alpha = 0.80f),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = missedLbl,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (missedSelected) missedTint.contrastOnAccent() else colors.titleText,
                            fontWeight = if (missedSelected) FontWeight.Bold else FontWeight.Medium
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
