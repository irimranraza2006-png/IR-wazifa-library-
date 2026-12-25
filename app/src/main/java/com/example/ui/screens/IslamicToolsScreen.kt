package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalItem
import com.example.data.model.AppLanguage
import com.example.data.model.ChillaTrackerItem
import com.example.data.model.PersonalDuaItem
import com.example.data.model.ProfileData
import com.example.data.model.QazaNamazCounts
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.TaharahKitabBank
import com.example.i18n.formatDigits
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VisualGuideHubDialog
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.WazifaPdfExporter

import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Switch
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.CheckCircle
import com.example.data.model.SistersPrivateLog
import com.example.data.model.UserGenderMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class IslamicToolSubView {
    NONE,
    SAVED_HUB,
    ADHKAR,
    CHILLA,
    PERSONAL_DUA,
    ASMAUL_HUSNA,
    CALCULATORS,
    QUIZ,
    ESSENTIAL_GUIDES,
    SISTERS_PRIVATE,
    TAHARAH_KITAB
}

private enum class ToolsCategoryFilter {
    ALL,
    WORSHIP,
    CALCULATORS,
    GUIDES
}

@Composable
fun IslamicToolsScreen(
    profiles: List<ProfileData>,
    dailyBookmarkIds: Set<String>,
    quranBookmarks: List<QuranBookmark>,
    quranChapters: List<QuranChapter>,
    onLoadRuhaniItemsByIds: suspend (List<String>) -> List<RuhaniIlajItem> = { emptyList() },
    ruhaniBookmarks: Set<String>,
    ruhaniNotes: Map<String, String>,
    chillaItems: List<ChillaTrackerItem>,
    personalDuas: List<PersonalDuaItem>,
    qazaCounts: QazaNamazCounts,
    quizBestScore: Int,
    onOpenQiblaAndPrayer: () -> Unit,
    onOpenAmalStats: () -> Unit,
    onOpenGlobalSearch: () -> Unit,
    onOpenQuranBookmark: (QuranBookmark) -> Unit,
    onOpenDailyProfile: (String) -> Unit,
    onOpenRuhaniSearch: (String) -> Unit,
    onAddChilla: (String, Int, Int, String) -> Unit,
    onToggleChillaToday: (String) -> Unit,
    onDeleteChilla: (String) -> Unit,
    onUpdateChillaDayNote: (String, Int, String) -> Unit = { _, _, _ -> },
    onAddPersonalDua: (String, String, String) -> Unit,
    onTogglePersonalDuaToday: (String) -> Unit,
    onDeletePersonalDua: (String) -> Unit,
    onUpdateQazaCounts: (QazaNamazCounts) -> Unit,
    onUpdateQuizBestScore: (Int) -> Unit,
    onRecordQuizRound: (answeredDelta: Int, correctDelta: Int, roundScore: Int) -> Unit = { _, _, _ -> },
    onOpenNaykAamal: () -> Unit = {},
    onOpenNamazAhkam: () -> Unit = {},
    onOpenHadithLibrary: () -> Unit = {},
    qazaTransactions: List<com.example.data.local.QazaTransactionEntity> = emptyList(),
    onConfirmQazaPrayed: (waqtId: String, note: String) -> Unit = { _, _ -> },
    onSetInitialQazaBalance: (QazaNamazCounts) -> Unit = onUpdateQazaCounts,
    onAddQazaBalance: (waqtId: String, delta: Int, note: String) -> Unit = { _, _, _ -> },
    onUpdateSistersPrivateLog: ((SistersPrivateLog) -> SistersPrivateLog) -> Unit = {},
    onShowMessage: (String) -> Unit,
    initialSubView: IslamicToolSubView = IslamicToolSubView.NONE,
    initialSubViewToken: Int = 0,
    onConsumeInitialSubView: () -> Unit = {},
    onFetchAdminQuizzes: suspend () -> List<com.example.util.AdminQuizItem> = { emptyList() },
    onSubmitDailyQuiz: (dateKey: String, score: Int, totalQuestions: Int, answersSummary: String) -> Unit = { _, _, _, _ -> },
    onToggleRamadanFastDay: (Int) -> Unit = {},
    onSetRamadanTaraweehCount: (Int) -> Unit = {},
    onToggleRamadanQuranJuz: (Int) -> Unit = {},
    onResetRamadanTracker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val context = LocalContext.current

    var activeSubView by remember { mutableStateOf(IslamicToolSubView.NONE) }
    var selectedCategory by remember { mutableStateOf(ToolsCategoryFilter.ALL) }
    var showVisualGuideDialog by remember { mutableStateOf(false) }
    var showRamadanTrackerDialog by remember { mutableStateOf(false) }
    val toolsNowCal = remember { java.util.Calendar.getInstance() }
    val toolsHijri = remember(settings) { com.example.util.HijriDateHelper.fromSettings(settings, toolsNowCal) }
    val isRamadanSeason = (toolsHijri.month == 8 && toolsHijri.day >= 20) || toolsHijri.month == 9

    LaunchedEffect(initialSubViewToken, initialSubView) {
        if (initialSubView != IslamicToolSubView.NONE) {
            activeSubView = initialSubView
            onConsumeInitialSubView()
        }
    }

    BackHandler(enabled = activeSubView != IslamicToolSubView.NONE) {
        activeSubView = IslamicToolSubView.NONE
    }

    if (activeSubView != IslamicToolSubView.NONE) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { activeSubView = IslamicToolSubView.NONE },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tools_subview_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.titleText
                    )
                }
                Text(
                    text = subViewTitle(activeSubView, lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            when (activeSubView) {
                IslamicToolSubView.SAVED_HUB -> UnifiedSavedHubSubView(
                    profiles = profiles,
                    dailyBookmarkIds = dailyBookmarkIds,
                    quranBookmarks = quranBookmarks,
                    quranChapters = quranChapters,
                    onLoadRuhaniItemsByIds = onLoadRuhaniItemsByIds,
                    ruhaniBookmarks = ruhaniBookmarks,
                    ruhaniNotes = ruhaniNotes,
                    onOpenQuranBookmark = onOpenQuranBookmark,
                    onOpenDailyProfile = onOpenDailyProfile,
                    onOpenRuhaniSearch = onOpenRuhaniSearch
                )
                IslamicToolSubView.ADHKAR -> MorningEveningAdhkarSubView(onShowMessage = onShowMessage)
                IslamicToolSubView.CHILLA -> ChillaTrackerSubView(
                    items = chillaItems,
                    onAdd = onAddChilla,
                    onToggleToday = onToggleChillaToday,
                    onDelete = onDeleteChilla,
                    onUpdateDayNote = onUpdateChillaDayNote
                )
                IslamicToolSubView.PERSONAL_DUA -> PersonalDuaBoardSubView(
                    items = personalDuas,
                    onAdd = onAddPersonalDua,
                    onToggleToday = onTogglePersonalDuaToday,
                    onDelete = onDeletePersonalDua
                )
                IslamicToolSubView.ASMAUL_HUSNA -> AsmaulHusnaSubView(onShowMessage = onShowMessage)
                IslamicToolSubView.CALCULATORS -> CalculatorsHubSubView(
                    qazaCounts = qazaCounts,
                    onUpdateQaza = onUpdateQazaCounts,
                    qazaTransactions = qazaTransactions,
                    onConfirmQazaPrayed = onConfirmQazaPrayed,
                    onSetInitialQazaBalance = onSetInitialQazaBalance,
                    onAddQazaBalance = onAddQazaBalance
                )
                IslamicToolSubView.QUIZ -> IslamicQuizSubView(
                    bestScore = quizBestScore,
                    onNewBestScore = onUpdateQuizBestScore,
                    onRecordQuizRound = onRecordQuizRound,
                    onFetchAdminQuizzes = onFetchAdminQuizzes,
                    onSubmitDailyQuiz = onSubmitDailyQuiz,
                    onOpenSourceBook = { query -> onOpenRuhaniSearch(query) }
                )
                IslamicToolSubView.ESSENTIAL_GUIDES -> EssentialGuidesSubView(onShowMessage = onShowMessage)
                IslamicToolSubView.SISTERS_PRIVATE -> {
                    if (settings.userGenderMode == UserGenderMode.FEMALE) {
                        SistersPrivateSubView(
                            log = settings.sistersPrivateLog,
                            onUpdateLog = onUpdateSistersPrivateLog,
                            onOpenWomenBooks = { onOpenRuhaniSearch("খাওয়াতীন") },
                            onOpenTaharahKitab = { activeSubView = IslamicToolSubView.TAHARAH_KITAB },
                            onShowMessage = onShowMessage
                        )
                    } else {
                        LaunchedEffect(Unit) { activeSubView = IslamicToolSubView.NONE }
                    }
                }
                IslamicToolSubView.TAHARAH_KITAB -> TaharahKitabView(
                    onShowMessage = onShowMessage
                )
                IslamicToolSubView.NONE -> Unit
            }
        }
        return
    }

    val totalSavedCount = remember(dailyBookmarkIds, quranBookmarks, ruhaniBookmarks, ruhaniNotes) {
        dailyBookmarkIds.size + quranBookmarks.size + (ruhaniBookmarks + ruhaniNotes.keys).size
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (showVisualGuideDialog) {
            VisualGuideHubDialog(
                initialGender = settings.userGenderMode,
                onDismiss = { showVisualGuideDialog = false }
            )
        }
        if (showRamadanTrackerDialog) {
            com.example.ui.components.RamadanTrackerDialog(
                settings = settings,
                onToggleFastDay = onToggleRamadanFastDay,
                onSetTaraweehCount = onSetRamadanTaraweehCount,
                onToggleQuranJuz = onToggleRamadanQuranJuz,
                onResetAll = onResetRamadanTracker,
                onDismiss = { showRamadanTrackerDialog = false }
            )
        }
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .testTag("islamic_tools_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "tools_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "ইসলামিক টুলস ও সংরক্ষণ"
                                AppLanguage.URDU -> "اسلامی ٹولز اور محفوظات"
                                AppLanguage.ENGLISH -> "Islamic Tools & Saved"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "আযকার, চিল্লা, কিবলা, কাযা-যাকাত ও একীভূত বুকমার্ক"
                                AppLanguage.URDU -> "اذکار، چلہ، قبلہ، قضا و زکوٰۃ اور محفوظات"
                                AppLanguage.ENGLISH -> "Adhkar, Chilla, Qibla, Qaza-Zakat & Unified Bookmarks"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                    Surface(
                        onClick = onOpenGlobalSearch,
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tools_global_search_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Global Search",
                                tint = colors.primaryAccent
                            )
                        }
                    }
                }
            }

            // Clean 4-pill category filter strip for fast focus
            item(key = "tools_category_tabs") {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tools_category_tabs_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ToolsCategoryFilter.entries) { cat ->
                        val selected = selectedCategory == cat
                        val label = when (cat) {
                            ToolsCategoryFilter.ALL -> when (lang) {
                                AppLanguage.BANGLA -> "সবগুলো"
                                AppLanguage.URDU -> "سب"
                                AppLanguage.ENGLISH -> "All"
                            }
                            ToolsCategoryFilter.WORSHIP -> when (lang) {
                                AppLanguage.BANGLA -> "আমল ও আযকার"
                                AppLanguage.URDU -> "اعمال و اذکار"
                                AppLanguage.ENGLISH -> "Worship"
                            }
                            ToolsCategoryFilter.CALCULATORS -> when (lang) {
                                AppLanguage.BANGLA -> "কাযা ও হিসাব"
                                AppLanguage.URDU -> "قضا و حساب"
                                AppLanguage.ENGLISH -> "Qaza & Calc"
                            }
                            ToolsCategoryFilter.GUIDES -> when (lang) {
                                AppLanguage.BANGLA -> "গাইড ও কিতাব"
                                AppLanguage.URDU -> "گائیڈ و کتب"
                                AppLanguage.ENGLISH -> "Guides"
                            }
                        }
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = CircleShape,
                            color = if (selected) colors.primaryAccent else colors.glassSurfaceStrong,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tools_cat_tab_${cat.name}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else colors.titleText,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Contextual Tool Recommendation (real prayer-time-driven Jummah, Makruh, Nafl, Fasting, Hijri month)
            if (selectedCategory == ToolsCategoryFilter.ALL || selectedCategory == ToolsCategoryFilter.WORSHIP) {
            item(key = "tools_contextual_highlight") {
                val nowCal = remember { java.util.Calendar.getInstance() }
                val nowMinutes = nowCal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + nowCal.get(java.util.Calendar.MINUTE)
                val dayOfWeek = nowCal.get(java.util.Calendar.DAY_OF_WEEK)
                val hijri = remember(settings) { com.example.util.HijriDateHelper.fromSettings(settings, nowCal) }
                val city = remember(settings.prayerCityId) { com.example.util.PrayerTimeCalculator.cityById(settings.prayerCityId) }
                val prayerTimes = remember(settings.gpsLatitude, settings.gpsLongitude, city) {
                    com.example.util.PrayerTimeCalculator.calculate(
                        settings.gpsLatitude ?: city.latitude,
                        settings.gpsLongitude ?: city.longitude,
                        nowCal
                    )
                }
                val isFemaleTools = settings.userGenderMode == com.example.data.model.UserGenderMode.FEMALE
                val isPausedTools = isFemaleTools && settings.sistersPrivateLog.pauseActive
                val specialNote = remember(hijri, lang) {
                    com.example.util.HijriDateAmalEngine.specialBannerForDate(hijri, lang)
                }
                val rec = remember(dayOfWeek, nowMinutes, prayerTimes, hijri, specialNote, isFemaleTools, isPausedTools) {
                    com.example.util.TimeAwareAmalEngine.buildRightNowRecommendation(
                        dayOfWeek = dayOfWeek,
                        nowMinutes = nowMinutes,
                        prayerTimes = prayerTimes,
                        hijriDay = hijri.day,
                        hijriMonth = hijri.month,
                        specialDayHeadline = specialNote,
                        isFemale = isFemaleTools,
                        isExcusedPause = isPausedTools
                    )
                }

                val targetSubView = when (rec.kind) {
                    com.example.util.RightNowKind.JUMMAH -> IslamicToolSubView.ESSENTIAL_GUIDES
                    com.example.util.RightNowKind.OCCASION -> if (hijri.month == 8 || hijri.month == 9) IslamicToolSubView.CALCULATORS else IslamicToolSubView.ESSENTIAL_GUIDES
                    com.example.util.RightNowKind.ADHKAR,
                    com.example.util.RightNowKind.NAFL -> IslamicToolSubView.ADHKAR
                    com.example.util.RightNowKind.FASTING -> IslamicToolSubView.ESSENTIAL_GUIDES
                    com.example.util.RightNowKind.MAKRUH -> IslamicToolSubView.ADHKAR
                }
                val chipAccent = when (rec.kind) {
                    com.example.util.RightNowKind.MAKRUH -> colors.secondaryAccent
                    com.example.util.RightNowKind.JUMMAH,
                    com.example.util.RightNowKind.NAFL -> colors.doneAccent
                    else -> colors.primaryAccent
                }

                Surface(
                    onClick = { activeSubView = targetSubView },
                    shape = RoundedCornerShape(16.dp),
                    color = chipAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                    border = BorderStroke(1.dp, chipAccent.copy(alpha = 0.34f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("tools_contextual_highlight_chip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = chipAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.title(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = chipAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = rec.detail(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.titleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = chipAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            }

            // Qaza Payoff Planner Card (shown when user has tracked remaining Qaza prayers)
            if (qazaCounts.total > 0 && (selectedCategory == ToolsCategoryFilter.ALL || selectedCategory == ToolsCategoryFilter.CALCULATORS)) {
                item(key = "tools_qaza_planner") {
                    val dailyWaqtDays = ((qazaCounts.total + 5) / 6).coerceAtLeast(1)
                    Surface(
                        onClick = { activeSubView = IslamicToolSubView.CALCULATORS },
                        shape = RoundedCornerShape(16.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("tools_qaza_planner_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "কাযা পূরণ পরিকল্পনা (${formatDigits(qazaCounts.total, lang)} ওয়াক্ত বাকি)"
                                        AppLanguage.URDU -> "قضا ادائیگی منصوبہ (${formatDigits(qazaCounts.total, lang)} وقت باقی)"
                                        AppLanguage.ENGLISH -> "Qaza Payoff Plan (${qazaCounts.total} prayers left)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "দৈনিক ১ দিনের কাযা আদায় করলে ~${formatDigits(dailyWaqtDays, lang)} দিনে পূর্ণ হবে ইনশাআল্লাহ"
                                        AppLanguage.URDU -> "روزانہ ۱ دن کی قضا سے تقریباً ${formatDigits(dailyWaqtDays, lang)} دن میں مکمل ہوگی ان شاء اللہ"
                                        AppLanguage.ENGLISH -> "At 1 day of Qaza/day, finishes in ~${dailyWaqtDays} days In Sha Allah"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Unified Saved Hub Banner
            if (selectedCategory == ToolsCategoryFilter.ALL || selectedCategory == ToolsCategoryFilter.GUIDES) {
            item(key = "unified_saved_hub_card") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tools_saved_hub_card"),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    borderColor = colors.secondaryAccent.copy(alpha = 0.35f),
                    onClick = { activeSubView = IslamicToolSubView.SAVED_HUB },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.13f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint = colors.secondaryAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "আমার সংরক্ষণ (কুরআন, ওযীফা ও লাইব্রেরি)"
                                    AppLanguage.URDU -> "میرے محفوظات (قرآن، وظائف، لائبریری)"
                                    AppLanguage.ENGLISH -> "My Saved Hub (Quran, Wazifa, Library)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "মোট ${formatDigits(totalSavedCount, lang)}টি বুকমার্ক ও ব্যক্তিগত নোট এক জায়গায়"
                                    AppLanguage.URDU -> "کل ${formatDigits(totalSavedCount, lang)} محفوظ بُک مارکس اور نوٹس"
                                    AppLanguage.ENGLISH -> "$totalSavedCount total bookmarks & personal notes in one place"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.secondaryAccent
                        )
                    }
                }
            }

            // Prominent 2D Visual Book Reader Card (strictly separated Male vs Female + 5 Taharah Babs = 6 Babs)
            item(key = "tools_visual_guide_2d_card") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tools_visual_guide_2d_card"),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    borderColor = colors.primaryAccent.copy(alpha = 0.42f),
                    onClick = { showVisualGuideDialog = true },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WaterDrop,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "۲ڈی فقہ و نماز کتاب (۲۶ تصاویر)"
                                    AppLanguage.ENGLISH -> "2D Fiqh & Salah Kitab (26 Cards)"
                                    else -> "২ডি ফিকহ ও নামায কিতাব (২৬টি চিত্র)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "طہارت، مرد/خواتین کی نماز، وتر و سہو، روزہ اور مکروہ اوقات"
                                    AppLanguage.ENGLISH -> "Taharah, Male & Female Salah, Witr, Sahw, Roza & Sun Times"
                                    else -> "তাহারাত, পুরুষ ও মহিলা নামায, বিতর-সাহু, রোযা ও নিষিদ্ধ সময়"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.primaryAccent
                        )
                    }
                }
            }
            }

            // Ramadan & Fasting Tracker Card (prominent ONLY in late Sha'ban & Ramadan)
            if ((selectedCategory == ToolsCategoryFilter.ALL || selectedCategory == ToolsCategoryFilter.WORSHIP) && isRamadanSeason) {
            item(key = "tools_ramadan_tracker_card") {
                val ramadanAccent = colors.doneAccent
                val fastsDone = settings.ramadanFastsDone.size
                val juzDone = settings.ramadanQuranJuzDone.size
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRamadanTrackerDialog = true }
                        .testTag("tools_ramadan_tracker_card"),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    borderColor = ramadanAccent.copy(alpha = if (colors.isDark) 0.45f else 0.30f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ramadanAccent.copy(alpha = if (colors.isDark) 0.26f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Ramadan Tracker",
                                tint = ramadanAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "رمضان، روزہ و ختمِ قرآن ٹریکر"
                                    AppLanguage.ENGLISH -> "Ramadan, Fasting & Khatm Tracker"
                                    else -> "রমাযান, রোযা ও খতমে কুরআন ট্র্যাকার"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "روزے: ${formatDigits(fastsDone, lang)}/۳۰ • تراویح: ${formatDigits(settings.ramadanTaraweehCount, lang)} • پارے: ${formatDigits(juzDone, lang)}/۳۰"
                                    AppLanguage.ENGLISH -> "Fasts: $fastsDone/30 • Taraweeh: ${settings.ramadanTaraweehCount} • Juz: $juzDone/30"
                                    else -> "রোযা: ${formatDigits(fastsDone, lang)}/৩০ • তারাবীহ: ${formatDigits(settings.ramadanTaraweehCount, lang)} • পারা: ${formatDigits(juzDone, lang)}/৩০"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ramadanAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ramadanAccent
                        )
                    }
                }
            }
            }

            // Group 1: Daily Worship
            if (selectedCategory == ToolsCategoryFilter.ALL || selectedCategory == ToolsCategoryFilter.WORSHIP) {
            item(key = "tools_group_worship") {
                ToolsSectionHeader(
                    title = when (lang) {
                        AppLanguage.BANGLA -> "দৈনন্দিন ইবাদত"
                        AppLanguage.URDU -> "روزانہ عبادات"
                        AppLanguage.ENGLISH -> "Daily Worship"
                    }
                )
            }
            item(key = "tools_grid_row_1") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolGridCard(
                        icon = Icons.Filled.Explore,
                        accent = colors.primaryAccent,
                        title = when (lang) {
                            AppLanguage.URDU -> "قبلہ اور نماز"
                            AppLanguage.ENGLISH -> "Qibla & Prayer"
                            AppLanguage.BANGLA -> "কিবলা ও নামায"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "ممنوعہ اوقات و تہجد"
                            AppLanguage.ENGLISH -> "Forbidden times & Tahajjud"
                            AppLanguage.BANGLA -> "নিষিদ্ধ সময় ও তাহাজ্জুদ"
                        },
                        onClick = onOpenQiblaAndPrayer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_qibla_card")
                    )
                    ToolGridCard(
                        icon = Icons.Filled.Insights,
                        accent = colors.doneAccent,
                        title = when (lang) {
                            AppLanguage.URDU -> "نماز اور اعمال رپورٹ"
                            AppLanguage.ENGLISH -> "Salah & Amal Stats"
                            AppLanguage.BANGLA -> "নামাজ ও আমল রিপোর্ট"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "روزانہ، ہفتہ وار اور ماہانہ حساب"
                            AppLanguage.ENGLISH -> "Daily, weekly & monthly stats"
                            AppLanguage.BANGLA -> "দৈনিক, সাপ্তাহিক ও মাসিক হিসাব"
                        },
                        onClick = onOpenAmalStats,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_amal_stats_card")
                    )
                }
            }

            item(key = "tools_grid_row_2") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolGridCard(
                        icon = Icons.Filled.Flag,
                        accent = colors.doneAccent,
                        title = when (lang) {
                            AppLanguage.URDU -> "چلہ اور ختم ٹریکر"
                            AppLanguage.ENGLISH -> "Chilla Tracker"
                            AppLanguage.BANGLA -> "চিল্লা ও খতম ট্র্যাকার"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "${formatDigits(chillaItems.size, lang)} جاری چلہ (۷/۲۱/۴۰ دن)"
                            AppLanguage.ENGLISH -> "${chillaItems.size} active trackers"
                            AppLanguage.BANGLA -> "${formatDigits(chillaItems.size, lang)}টি চালু চিল্লা (৭/২১/৪০ দিন)"
                        },
                        onClick = { activeSubView = IslamicToolSubView.CHILLA },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_chilla_card")
                    )
                    ToolGridCard(
                        icon = Icons.Filled.Favorite,
                        accent = colors.secondaryAccent,
                        title = when (lang) {
                            AppLanguage.URDU -> "ذاتی دعا بورڈ"
                            AppLanguage.ENGLISH -> "Personal Dua Board"
                            AppLanguage.BANGLA -> "ব্যক্তিগত দোয়া বোর্ড"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "والدین اور حاجت کی ${formatDigits(personalDuas.size, lang)} دعائیں"
                            AppLanguage.ENGLISH -> "${personalDuas.size} saved duas"
                            AppLanguage.BANGLA -> "মা-বাবা ও হাজতের ${formatDigits(personalDuas.size, lang)}টি দোয়া"
                        },
                        onClick = { activeSubView = IslamicToolSubView.PERSONAL_DUA },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_personal_dua_card")
                    )
                }
            }
            }

            // Group 2: Calculators & Learning
            if (selectedCategory == ToolsCategoryFilter.ALL || selectedCategory == ToolsCategoryFilter.CALCULATORS) {
            item(key = "tools_group_learning") {
                ToolsSectionHeader(
                    title = when (lang) {
                        AppLanguage.BANGLA -> "গণনা ও শিক্ষা"
                        AppLanguage.URDU -> "حساب و تعلیم"
                        AppLanguage.ENGLISH -> "Calculators & Learning"
                    }
                )
            }
            item(key = "tools_grid_row_3") {
                val isRose = settings.accentPalette == com.example.data.model.AppAccentPalette.ROSE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolGridCard(
                        icon = Icons.Filled.AutoAwesome,
                        accent = if (isRose) Color(0xFF9333EA) else colors.primaryAccent,
                        title = when (lang) {
                            AppLanguage.URDU -> "اسماء الحسنیٰ (۹۹ نام)"
                            AppLanguage.ENGLISH -> "99 Names of Allah"
                            AppLanguage.BANGLA -> "আল্লাহর ৯৯ নাম"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "معانی اور فضائل"
                            AppLanguage.ENGLISH -> "Meaning & virtues"
                            AppLanguage.BANGLA -> "আসমাউল হুসনা অর্থ ও ফযীলত"
                        },
                        onClick = { activeSubView = IslamicToolSubView.ASMAUL_HUSNA },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_asmaul_husna_card")
                    )
                    ToolGridCard(
                        icon = Icons.Filled.Calculate,
                        accent = colors.secondaryAccent,
                        title = when (lang) {
                            AppLanguage.URDU -> "قضا، زکوٰۃ و میراث"
                            AppLanguage.ENGLISH -> "Qaza, Zakat & Miras"
                            AppLanguage.BANGLA -> "কাযা, যাকাত ও মীরাস"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "قضا ${formatDigits(qazaCounts.total, lang)} اوقات • حساب و لیجر"
                            AppLanguage.ENGLISH -> "Qaza: ${qazaCounts.total}, Hanafi ledger"
                            AppLanguage.BANGLA -> "কাযা ${formatDigits(qazaCounts.total, lang)} ওয়াক্ত • লেজার ও হিসাব"
                        },
                        onClick = { activeSubView = IslamicToolSubView.CALCULATORS },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_calculators_card")
                    )
                }
            }
            }

            if (selectedCategory == ToolsCategoryFilter.ALL || selectedCategory == ToolsCategoryFilter.CALCULATORS || selectedCategory == ToolsCategoryFilter.GUIDES) {
            item(key = "tools_grid_row_4") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val totalQuizCount = TaharahKitabBank.FIQH_QUIZ_BANK.count {
                        settings.userGenderMode == UserGenderMode.FEMALE || it.topic != com.example.data.model.QuizTopic.WOMEN_FIQH
                    }
                    ToolGridCard(
                        icon = Icons.Filled.Quiz,
                        accent = colors.doneAccent,
                        title = when (lang) {
                            AppLanguage.URDU -> "روزانہ مسئلہ کوئز"
                            AppLanguage.ENGLISH -> "Daily Mas'ala Quiz"
                            AppLanguage.BANGLA -> "দৈনিক মাসআলা কুইজ"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "بہترین اسکور: ${formatDigits(quizBestScore, lang)}/${formatDigits(totalQuizCount, lang)}"
                            AppLanguage.ENGLISH -> "Best score: $quizBestScore/$totalQuizCount"
                            AppLanguage.BANGLA -> "সর্বোচ্চ স্কোর: ${formatDigits(quizBestScore, lang)}/${formatDigits(totalQuizCount, lang)}"
                        },
                        onClick = { activeSubView = IslamicToolSubView.QUIZ },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_quiz_card")
                    )
                    ToolGridCard(
                        icon = Icons.Filled.MenuBook,
                        accent = colors.secondaryAccent,
                        title = when (lang) {
                            AppLanguage.URDU -> "ضروری دینی گائیڈ"
                            AppLanguage.ENGLISH -> "Essential Guides"
                            AppLanguage.BANGLA -> "জরুরি দ্বীনি গাইড"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "۶ کلمے، طہارت، عید و دعائیں"
                            AppLanguage.ENGLISH -> "6 Kalimas, Taharah, Eid, Duas"
                            AppLanguage.BANGLA -> "৬ কলেমা, গোসল, ঈদ ও দোয়া"
                        },
                        onClick = { activeSubView = IslamicToolSubView.ESSENTIAL_GUIDES },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_guides_card")
                    )
                }
            }
            }

            // Group 3: Purification & Export
            if (selectedCategory == ToolsCategoryFilter.ALL || selectedCategory == ToolsCategoryFilter.GUIDES) {
            item(key = "tools_group_collection") {
                ToolsSectionHeader(
                    title = when (lang) {
                        AppLanguage.BANGLA -> "পবিত্রতা ও রপ্তানি"
                        AppLanguage.URDU -> "طہارت اور برآمد"
                        AppLanguage.ENGLISH -> "Purification & Export"
                    }
                )
            }
            item(key = "tools_grid_row_5") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolGridCard(
                        icon = Icons.Filled.WaterDrop,
                        accent = colors.doneAccent,
                        title = when (lang) {
                            AppLanguage.URDU -> "کتاب الطہارت"
                            AppLanguage.ENGLISH -> "Taharah Kitab"
                            AppLanguage.BANGLA -> "পাক-নাপাকি কিতাব"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "کپڑے، جسم کی پاکی، وضو و تیمم"
                            AppLanguage.ENGLISH -> "Purifying clothes, body & Wudu"
                            AppLanguage.BANGLA -> "কাপড় ও শরীর পাক, অযু ও তায়াম্মুম"
                        },
                        onClick = { activeSubView = IslamicToolSubView.TAHARAH_KITAB },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_taharah_kitab_card")
                    )
                    ToolGridCard(
                        icon = Icons.Filled.PictureAsPdf,
                        accent = Color(0xFFD9383A),
                        title = when (lang) {
                            AppLanguage.URDU -> "معمولات PDF"
                            AppLanguage.ENGLISH -> "Routine PDF"
                            AppLanguage.BANGLA -> "রুটিন PDF এক্সপোর্ট"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "روزانہ وظائف شیئر کریں"
                            AppLanguage.ENGLISH -> "Share daily wazifa PDF"
                            AppLanguage.BANGLA -> "দৈনিক ওযীফা শেয়ার করুন"
                        },
                        onClick = {
                            val ok = WazifaPdfExporter.exportAndShareRoutinePdf(
                                context = context,
                                profiles = profiles,
                                chillas = chillaItems,
                                personalDuas = personalDuas,
                                language = lang
                            )
                            onShowMessage(
                                if (ok) {
                                    when (lang) {
                                        AppLanguage.URDU -> "آپ کا وظیفہ روٹین PDF تیار ہے"
                                        AppLanguage.ENGLISH -> "Routine PDF ready to share"
                                        AppLanguage.BANGLA -> "আপনার ওযীফা রুটিন PDF তৈরি হয়েছে"
                                    }
                                } else {
                                    when (lang) {
                                        AppLanguage.URDU -> "PDF تیار نہیں ہو سکا"
                                        AppLanguage.ENGLISH -> "Could not export PDF"
                                        AppLanguage.BANGLA -> "PDF তৈরি করা যায়নি"
                                    }
                                }
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_pdf_export_card")
                    )
                }
            }
            }

            // Discreet inner section strictly for Sisters mode (NEVER shown on Home)
            if (settings.userGenderMode == UserGenderMode.FEMALE && (selectedCategory == ToolsCategoryFilter.ALL || selectedCategory == ToolsCategoryFilter.WORSHIP)) {
                item(key = "tools_sisters_private_card") {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tools_sisters_private_card"),
                        cornerRadius = 18.dp,
                        borderColor = colors.secondaryAccent.copy(alpha = 0.30f),
                        onClick = { activeSubView = IslamicToolSubView.SISTERS_PRIVATE },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Spa, contentDescription = null, tint = colors.secondaryAccent)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "ذاتی عذر و قضا حساب"
                                        AppLanguage.ENGLISH -> "Private Pause & Qaza Log"
                                        AppLanguage.BANGLA -> "ব্যক্তিগত ওজর ও কাযা হিসাব"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "وقفہ موڈ، فرض غسل، قضا روزے اور خواتین کی کتابیں"
                                        AppLanguage.ENGLISH -> "Pause mode, Fard Ghusl, Qaza fasts & women's books"
                                        AppLanguage.BANGLA -> "বিরতি মোড, ফরয গোসল, কাযা রোযা ও মহিলা কিতাব"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.secondaryAccent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolsSectionHeader(title: String) {
    val colors = LocalLiquidGlassColors.current
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = colors.primaryAccent,
        modifier = Modifier.padding(top = 6.dp, start = 2.dp, bottom = 2.dp)
    )
}

@Composable
private fun ToolGridCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    LiquidGlassCard(
        modifier = modifier.heightIn(min = 118.dp),
        cornerRadius = 20.dp,
        strongSurface = true,
        borderColor = accent.copy(alpha = if (colors.isDark) 0.34f else 0.24f),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(
                                    accent.copy(alpha = if (colors.isDark) 0.30f else 0.16f),
                                    accent.copy(alpha = if (colors.isDark) 0.14f else 0.06f)
                                )
                            )
                        )
                        .border(
                            0.8.dp,
                            accent.copy(alpha = if (colors.isDark) 0.36f else 0.22f),
                            RoundedCornerShape(13.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = accent.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun subViewTitle(subView: IslamicToolSubView, lang: AppLanguage): String = when (subView) {
    IslamicToolSubView.SAVED_HUB -> when (lang) {
        AppLanguage.URDU -> "محفوظ کردہ (بک مارکس اور نوٹس)"
        AppLanguage.ENGLISH -> "Unified Saved Hub"
        AppLanguage.BANGLA -> "আমার সংরক্ষণ (বুকমার্ক ও নোট)"
    }
    IslamicToolSubView.ADHKAR -> when (lang) {
        AppLanguage.URDU -> "صبح و شام کے مسنون اذکار"
        AppLanguage.ENGLISH -> "Morning & Evening Adhkar"
        AppLanguage.BANGLA -> "সকাল-সন্ধ্যার মাসনূন আযকার"
    }
    IslamicToolSubView.CHILLA -> when (lang) {
        AppLanguage.URDU -> "چلہ و ختم ٹریکر"
        AppLanguage.ENGLISH -> "Chilla & Khatam Tracker"
        AppLanguage.BANGLA -> "চিল্লা ও খতম ট্র্যাকার"
    }
    IslamicToolSubView.PERSONAL_DUA -> when (lang) {
        AppLanguage.URDU -> "ذاتی دعا بورڈ"
        AppLanguage.ENGLISH -> "Personal Dua Board"
        AppLanguage.BANGLA -> "আমার ব্যক্তিগত দোয়া বোর্ড"
    }
    IslamicToolSubView.ASMAUL_HUSNA -> when (lang) {
        AppLanguage.URDU -> "اسماء الحسنیٰ (۹۹ نام)"
        AppLanguage.ENGLISH -> "99 Names of Allah"
        AppLanguage.BANGLA -> "আল্লাহর ৯৯টি পবিত্র নাম"
    }
    IslamicToolSubView.CALCULATORS -> when (lang) {
        AppLanguage.URDU -> "قضا، زکوٰۃ و میراث"
        AppLanguage.ENGLISH -> "Qaza, Zakat & Miras"
        AppLanguage.BANGLA -> "কাযা, যাকাত ও মীরাস"
    }
    IslamicToolSubView.QUIZ -> when (lang) {
        AppLanguage.URDU -> "روزانہ مسئلہ و سنت کوئز"
        AppLanguage.ENGLISH -> "Daily Islamic Quiz"
        AppLanguage.BANGLA -> "দৈনিক মাসআলা ও সুন্নাত কুইজ"
    }
    IslamicToolSubView.ESSENTIAL_GUIDES -> when (lang) {
        AppLanguage.URDU -> "ضروری دینی گائیڈ"
        AppLanguage.ENGLISH -> "Essential Islamic Guides"
        AppLanguage.BANGLA -> "জরুরি দ্বীনি গাইড"
    }
    IslamicToolSubView.SISTERS_PRIVATE -> when (lang) {
        AppLanguage.URDU -> "ذاتی عذر و قضا حساب"
        AppLanguage.ENGLISH -> "Private Pause & Qaza Log"
        AppLanguage.BANGLA -> "ব্যক্তিগত ওজর ও কাযা হিসাব"
    }
    IslamicToolSubView.TAHARAH_KITAB -> when (lang) {
        AppLanguage.URDU -> "کتاب الطہارت و نجاست"
        AppLanguage.ENGLISH -> "Taharah & Purification Kitab"
        AppLanguage.BANGLA -> "পাক-নাপাকি ও কাপড় পাক কিতাব"
    }
    IslamicToolSubView.NONE -> ""
}

@Composable
private fun UnifiedSavedHubSubView(
    profiles: List<ProfileData>,
    dailyBookmarkIds: Set<String>,
    quranBookmarks: List<QuranBookmark>,
    quranChapters: List<QuranChapter>,
    onLoadRuhaniItemsByIds: suspend (List<String>) -> List<RuhaniIlajItem>,
    ruhaniBookmarks: Set<String>,
    ruhaniNotes: Map<String, String>,
    onOpenQuranBookmark: (QuranBookmark) -> Unit,
    onOpenDailyProfile: (String) -> Unit,
    onOpenRuhaniSearch: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    var tab by remember { mutableStateOf(0) } // 0 = All, 1 = Quran, 2 = Wazifa, 3 = Library

    val chapterMap = remember(quranChapters) { quranChapters.associateBy { it.id } }
    val savedAmals: List<Pair<ProfileData, AmalItem>> = remember(profiles, dailyBookmarkIds) {
        buildList {
            profiles.forEach { p ->
                p.sections.forEach { s ->
                    s.amals.forEach { a ->
                        if (a.id in dailyBookmarkIds) add(p to a)
                    }
                }
            }
        }
    }
    val savedLibrary by produceState<List<RuhaniIlajItem>>(
        initialValue = emptyList(),
        ruhaniBookmarks,
        ruhaniNotes
    ) {
        val ids = (ruhaniBookmarks + ruhaniNotes.keys).distinct()
        value = if (ids.isEmpty()) emptyList() else onLoadRuhaniItemsByIds(ids)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "saved_hub_tabs") {
            val labels = listOf(
                when (lang) { AppLanguage.URDU -> "سب"; AppLanguage.ENGLISH -> "All"; AppLanguage.BANGLA -> "সব" },
                when (lang) {
                    AppLanguage.URDU -> "قرآن (${formatDigits(quranBookmarks.size, lang)})"
                    AppLanguage.ENGLISH -> "Quran (${quranBookmarks.size})"
                    AppLanguage.BANGLA -> "কুরআন (${formatDigits(quranBookmarks.size, lang)})"
                },
                when (lang) {
                    AppLanguage.URDU -> "وظائف (${formatDigits(savedAmals.size, lang)})"
                    AppLanguage.ENGLISH -> "Wazifa (${savedAmals.size})"
                    AppLanguage.BANGLA -> "ওযীফা (${formatDigits(savedAmals.size, lang)})"
                },
                when (lang) {
                    AppLanguage.URDU -> "لائبریری (${formatDigits(savedLibrary.size, lang)})"
                    AppLanguage.ENGLISH -> "Library (${savedLibrary.size})"
                    AppLanguage.BANGLA -> "লাইব্রেরি (${formatDigits(savedLibrary.size, lang)})"
                }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                labels.forEachIndexed { idx, label ->
                    val selected = tab == idx
                    Surface(
                        onClick = { tab = idx },
                        shape = CircleShape,
                        color = if (selected) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Color.White else colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        if ((tab == 0 || tab == 1) && quranBookmarks.isNotEmpty()) {
            item(key = "saved_quran_hdr") {
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "قرآن بک مارکس"
                        AppLanguage.ENGLISH -> "Quran Bookmarks"
                        AppLanguage.BANGLA -> "কুরআন বুকমার্ক"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            items(quranBookmarks, key = { "qb_${it.id}" }) { bm ->
                val ch = chapterMap[bm.surahNumber]
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    onClick = { onOpenQuranBookmark(bm) },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ch?.localizedName(lang) ?: "Surah ${bm.surahNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "پارہ ${formatDigits(bm.juzNumber, lang)}، آیت ${formatDigits(bm.ayahNumber, lang)}، صفحہ ${formatDigits(bm.pageNumber, lang)}"
                                    AppLanguage.ENGLISH -> "Juz ${bm.juzNumber}, Ayah ${bm.ayahNumber}, Page ${bm.pageNumber}"
                                    AppLanguage.BANGLA -> "পারা ${formatDigits(bm.juzNumber, lang)}, আয়াত ${formatDigits(bm.ayahNumber, lang)}, পৃষ্ঠা ${formatDigits(bm.pageNumber, lang)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.primaryAccent)
                    }
                }
            }
        }

        if ((tab == 0 || tab == 2) && savedAmals.isNotEmpty()) {
            item(key = "saved_wazifa_hdr") {
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "روزانہ وظائف بک مارکس"
                        AppLanguage.ENGLISH -> "Daily Wazifa Bookmarks"
                        AppLanguage.BANGLA -> "দৈনিক ওযীফা বুকমার্ক"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.doneAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            items(savedAmals, key = { "da_${it.second.id}" }) { (profile, amal) ->
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    onClick = { onOpenDailyProfile(profile.id) },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = amal.title.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = profile.title.get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.doneAccent)
                    }
                }
            }
        }

        if ((tab == 0 || tab == 3) && savedLibrary.isNotEmpty()) {
            item(key = "saved_lib_hdr") {
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "لائبریری بک مارکس اور نوٹس"
                        AppLanguage.ENGLISH -> "Library Bookmarks & Notes"
                        AppLanguage.BANGLA -> "লাইব্রেরি বুকমার্ক ও নোট"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.secondaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            items(savedLibrary, key = { "rl_${it.id}" }) { item ->
                val note = ruhaniNotes[item.id].orEmpty()
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    onClick = { onOpenRuhaniSearch(item.title) },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText
                        )
                        if (note.isNotBlank()) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "نوٹ: $note"
                                    AppLanguage.ENGLISH -> "Note: $note"
                                    AppLanguage.BANGLA -> "নোট: $note"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryAccent,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        if (quranBookmarks.isEmpty() && savedAmals.isEmpty() && savedLibrary.isEmpty()) {
            item(key = "saved_hub_empty") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "ابھی کوئی بک مارک محفوظ نہیں ہے۔ قرآن، روزانہ وظائف یا لائبریری سے کسی بھی عمل کو بک مارک کریں تو یہاں سب ایک ساتھ نظر آئیں گے۔"
                            AppLanguage.ENGLISH -> "No bookmarks yet. Bookmark any Quran ayah, daily wazifa, or library item to view them all here."
                            AppLanguage.BANGLA -> "এখনো কোনো বুকমার্ক সংরক্ষণ করা হয়নি। কুরআন, দৈনিক ওযীফা বা লাইব্রেরির যেকোনো আমল বুকমার্ক করলে এখানে একসাথে দেখতে পাবেন।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun SistersPrivateSubView(
    log: SistersPrivateLog,
    onUpdateLog: ((SistersPrivateLog) -> SistersPrivateLog) -> Unit,
    onOpenWomenBooks: () -> Unit,
    onOpenTaharahKitab: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sisters_private_subview"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "sp_privacy_note") {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = colors.secondaryAccent.copy(alpha = 0.35f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "یہ حصہ مکمل طور پر ذاتی اور ہوم اسکرین سے پوشیدہ رکھا گیا ہے۔ وقفہ موڈ آن ہونے پر نماز کے الارم خاموش رہیں گے اور آپ کا تسلسل نہیں ٹوٹے گا۔"
                        AppLanguage.ENGLISH -> "This section is completely private and hidden from the home screen. While pause mode is active, prayer alarms stay muted and your streak won't break."
                        AppLanguage.BANGLA -> "এই অংশটি সম্পূর্ণ ব্যক্তিগত ও হোম স্ক্রিন থেকে গোপন রাখা হয়েছে। বিরতি মোড চালু থাকলে নামাযের অ্যালার্ম নীরব থাকবে এবং আপনার স্ট্রিক ভাঙবে না।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.bodyText
                )
            }
        }

        item(key = "sp_pause_toggle") {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "خاموش وقفہ موڈ"
                                    AppLanguage.ENGLISH -> "Quiet Pause Mode"
                                    AppLanguage.BANGLA -> "নীরব বিরতি মোড"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (log.pauseActive) {
                                    when (lang) {
                                        AppLanguage.URDU -> "آغاز کی تاریخ: ${log.pauseStartDate.ifBlank { todayKey }}"
                                        AppLanguage.ENGLISH -> "Started: ${log.pauseStartDate.ifBlank { todayKey }}"
                                        AppLanguage.BANGLA -> "শুরুর তারিখ: ${log.pauseStartDate.ifBlank { todayKey }}"
                                    }
                                } else {
                                    when (lang) {
                                        AppLanguage.URDU -> "بند ہے (آخری وقفہ: ${log.lastEndDate.ifBlank { "—" }})"
                                        AppLanguage.ENGLISH -> "Inactive (last pause: ${log.lastEndDate.ifBlank { "—" }})"
                                        AppLanguage.BANGLA -> "চালু নেই (শেষ বিরতি: ${log.lastEndDate.ifBlank { "—" }})"
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                        Switch(
                            checked = log.pauseActive,
                            onCheckedChange = { enable ->
                                onUpdateLog { cur ->
                                    if (enable) {
                                        cur.copy(
                                            pauseActive = true,
                                            pauseStartDate = todayKey,
                                            pausedDates = cur.pausedDates + todayKey
                                        )
                                    } else {
                                        cur.copy(
                                            pauseActive = false,
                                            lastEndDate = todayKey,
                                            ghuslReminderPending = true
                                        )
                                    }
                                }
                                onShowMessage(
                                    if (enable) {
                                        when (lang) {
                                            AppLanguage.URDU -> "وقفہ موڈ آن ہو گیا"
                                            AppLanguage.ENGLISH -> "Pause mode enabled"
                                            AppLanguage.BANGLA -> "বিরতি মোড চালু হয়েছে"
                                        }
                                    } else {
                                        when (lang) {
                                            AppLanguage.URDU -> "وقفہ ختم — فرض غسل کی یاد دہانی شامل کر دی گئی"
                                            AppLanguage.ENGLISH -> "Pause ended — Fard Ghusl reminder added"
                                            AppLanguage.BANGLA -> "বিরতি শেষ — ফরয গোসলের নোট যুক্ত হয়েছে"
                                        }
                                    }
                                )
                            },
                            modifier = Modifier.testTag("sisters_pause_switch")
                        )
                    }
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "آن ہونے پر قرآنِ پاک کی آیات ادب کے ساتھ چھپا دی جاتی ہیں؛ تاہم دعائیں، درود شریف، استغفار، ذکر اور مسائل مکمل کھلے رہتے ہیں۔"
                            AppLanguage.ENGLISH -> "While enabled, Quranic recitation verses are respectfully hidden; duas, Durood Sharif, istighfar, dhikr, and rulings remain fully open."
                            AppLanguage.BANGLA -> "চালু থাকলে কুরআন তিলাওয়াতের আয়াত সম্মানজনকভাবে আড়াল থাকে; তবে দোয়া, দরূদ শরীফ, ইস্তিগফার, যিকির ও মাসআলা সম্পূর্ণ খোলা থাকে।"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "فرض غسل باقی ہے"
                                AppLanguage.ENGLISH -> "Fard Ghusl pending"
                                AppLanguage.BANGLA -> "ফরয গোসল বাকি আছে"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.titleText
                        )
                        Switch(
                            checked = log.ghuslReminderPending,
                            onCheckedChange = { pending ->
                                onUpdateLog { it.copy(ghuslReminderPending = pending) }
                            },
                            modifier = Modifier.testTag("sisters_ghusl_switch")
                        )
                    }
                }
            }
        }

        // Fard Ghusl Interactive Checklist + 2D Guide Trigger
        item(key = "sp_ghusl_checklist") {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = colors.doneAccent.copy(alpha = 0.30f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "فرض غسل کی عملی چیک لسٹ"
                            AppLanguage.ENGLISH -> "Fard Ghusl Practical Checklist"
                            AppLanguage.BANGLA -> "ফরয গোসলের প্র্যাকটিক্যাল চেকলিস্ট"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    TaharahKitabBank.GHUSL_FARD_CHECKLIST.forEach { (itemId, label) ->
                        val isDone = itemId in log.ghuslChecklistDone
                        Surface(
                            onClick = {
                                onUpdateLog { cur ->
                                    val next = if (itemId in cur.ghuslChecklistDone) {
                                        cur.ghuslChecklistDone - itemId
                                    } else {
                                        cur.ghuslChecklistDone + itemId
                                    }
                                    cur.copy(ghuslChecklistDone = next)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDone) colors.doneAccent.copy(alpha = 0.14f) else colors.glassSurface,
                            border = BorderStroke(0.8.dp, if (isDone) colors.doneAccent.copy(alpha = 0.4f) else colors.glassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isDone) colors.doneAccent else colors.mutedText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.titleText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Nail polish / Mehndi / Voice & Hijab Guidance
        item(key = "sp_hijab_nailpolish") {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "پاکیزگی، نیل پالش اور پردے کے ضروری مسائل"
                            AppLanguage.ENGLISH -> "Hygiene, Nail Polish & Hijab Rulings"
                            AppLanguage.BANGLA -> "পরিচ্ছন্নতা, নেইলপলিশ ও পর্দার জরুরি মাসআলা"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.secondaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "• نیل پالش اور مصنوعی ناخنوں کی گوند وضو و غسل میں پانی پہنچنے سے روکتی ہے، لہٰذا نماز و غسل سے پہلے اتارنا ضروری ہے۔ قدرتی مہندی کا رنگ پانی پہنچنے میں رکاوٹ نہیں بنتا۔"
                            AppLanguage.ENGLISH -> "• Nail polish and artificial nail glue block water during Wudu/Ghusl and must be removed beforehand. Natural henna stain does not block water."
                            AppLanguage.BANGLA -> "• নেইলপলিশ ও কৃত্রিম নখের আঠা অযু-গোসলে পানি পৌঁছাতে বাধা দেয়; তাই নামায ও গোসলের আগে তুলে নিতে হবে। প্রাকৃতিক মেহেদীর রঙ পানি পৌঁছাতে বাধা দেয় না।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "• گندھے ہوئے بال (چٹیا): اگر بال پہلے سے گندھے ہوں اور بغیر کھولے جڑوں تک پانی اچھی طرح پہنچ جائے تو چٹیا کھولنا فرض نہیں (صحیح مسلم)۔"
                            AppLanguage.ENGLISH -> "• Braided hair: If hair is already braided and water reaches the roots thoroughly without unbraiding, unbraiding is not obligatory (Sahih Muslim)."
                            AppLanguage.BANGLA -> "• বোনা চুল (বেণী): চুল আগে থেকে বেণী বাঁধা থাকলে এবং বেণী না খুলেই মাথার চুলের গোড়ায় ভালোভাবে পানি পৌঁছে গেলে বেণী খোলা ফরয নয় (সহীহ মুসলিম)।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "• عذر ختم ہونے پر دوبارہ آغاز: حیض یا نفاس بند ہونے کے بعد جس وقت میں غسل کا وقت باقی ہو، اسی وقت سے فرض نماز اور روزہ دوبارہ شروع کرنا ہوگا۔"
                            AppLanguage.ENGLISH -> "• Resuming after pause: Once menstruation or lochia ends, resume obligatory prayer and fasting from the prayer window that has enough time remaining for Ghusl."
                            AppLanguage.BANGLA -> "• ওজর শেষে পুনরায় শুরু: হায়েয বা নিফাস বন্ধ হয়ে যাওয়ার পর যে ওয়াক্তে গোসলের সময় বাকি থাকে সেই ওয়াক্ত থেকেই ফরয নামায ও রোযা পুনরায় শুরু করতে হবে।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                    Surface(
                        onClick = onOpenTaharahKitab,
                        shape = RoundedCornerShape(12.dp),
                        color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sisters_open_taharah_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = colors.doneAccent)
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "حیض کے داغ اور کپڑے پاک کرنے کی تفصیلی کتاب"
                                    AppLanguage.ENGLISH -> "Detailed Guide on Stains & Purifying Clothes"
                                    AppLanguage.BANGLA -> "হায়েযের দাগ ও কাপড় পাকের বিস্তারিত কিতাব"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.doneAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item(key = "sp_qaza_fasts") {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "رمضان کے قضا روزوں کا حساب"
                            AppLanguage.ENGLISH -> "Ramadan Qaza Fasts Log"
                            AppLanguage.BANGLA -> "রমযানের কাযা রোযার হিসাব"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "کل قضا روزے"
                                AppLanguage.ENGLISH -> "Total Qaza Fasts"
                                AppLanguage.BANGLA -> "মোট কাযা রোযা"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.bodyText
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = {
                                    onUpdateLog { cur ->
                                        val nextTotal = (cur.ramadanQazaFastsTotal - 1).coerceAtLeast(0)
                                        cur.copy(
                                            ramadanQazaFastsTotal = nextTotal,
                                            ramadanQazaFastsCompleted = cur.ramadanQazaFastsCompleted.coerceAtMost(nextTotal)
                                        )
                                    }
                                },
                                modifier = Modifier.size(48.dp).testTag("sisters_qaza_total_minus")
                            ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease total") }
                            Text(formatDigits(log.ramadanQazaFastsTotal, lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.titleText)
                            IconButton(
                                onClick = {
                                    onUpdateLog { cur ->
                                        cur.copy(ramadanQazaFastsTotal = cur.ramadanQazaFastsTotal + 1)
                                    }
                                },
                                modifier = Modifier.size(48.dp).testTag("sisters_qaza_total_plus")
                            ) { Icon(Icons.Filled.Add, contentDescription = "Increase total") }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "ادا شدہ روزے"
                                AppLanguage.ENGLISH -> "Completed"
                                AppLanguage.BANGLA -> "আদায় করা হয়েছে"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.bodyText
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = {
                                    onUpdateLog { cur ->
                                        cur.copy(ramadanQazaFastsCompleted = (cur.ramadanQazaFastsCompleted - 1).coerceAtLeast(0))
                                    }
                                },
                                modifier = Modifier.size(48.dp).testTag("sisters_qaza_done_minus")
                            ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease completed") }
                            Text(formatDigits(log.ramadanQazaFastsCompleted, lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.doneAccent)
                            IconButton(
                                onClick = {
                                    onUpdateLog { cur ->
                                        val nextDone = (cur.ramadanQazaFastsCompleted + 1).coerceAtMost(cur.ramadanQazaFastsTotal)
                                        cur.copy(ramadanQazaFastsCompleted = nextDone)
                                    }
                                },
                                modifier = Modifier.size(48.dp).testTag("sisters_qaza_done_plus")
                            ) { Icon(Icons.Filled.Add, contentDescription = "Increase completed") }
                        }
                    }
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "باقی روزے: ${formatDigits(log.ramadanQazaRemaining, lang)}"
                            AppLanguage.ENGLISH -> "Remaining: ${log.ramadanQazaRemaining} fasts"
                            AppLanguage.BANGLA -> "বাকি আছে: ${formatDigits(log.ramadanQazaRemaining, lang)}টি রোযা"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item(key = "sp_women_books") {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sisters_women_books_card"),
                cornerRadius = 18.dp,
                onClick = onOpenWomenBooks,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = colors.primaryAccent)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "خواتین کی کتابیں اور مسائل"
                                AppLanguage.ENGLISH -> "Women's Books & Rulings"
                                AppLanguage.BANGLA -> "মহিলাদের কিতাব ও মাসআলা"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "جنتی عورت، ماہنامہ خواتین، پردہ اور ضروری احکام"
                                AppLanguage.ENGLISH -> "Jannati Aurat, Mahanama Khawateen, hijab & essential rulings"
                                AppLanguage.BANGLA -> "জান্নাতী আওরাত, মাহানামা খাওয়াতীন, পর্দা ও জরুরি বিধান"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.primaryAccent)
                }
            }
        }

        // Quick Hanafi Fiqh Q&A Cards for Sisters
        item(key = "sp_quick_fiqh_cards") {
            val quickQa = remember(lang) {
                when (lang) {
                    AppLanguage.BANGLA -> listOf(
                        "মেহেদী ও নেলপলিশে ওযু-গোসল" to "মেহেদীর রঙ পানিতে বাধা দেয় না, তাই ওযু-গোসল সহীহ। কিন্তু নেলপলিশ পানির আবরণ তৈরি করায় তা না তোলা পর্যন্ত ওযু-গোসল হয় না (বাহারে শরীয়ত)।",
                        "মহিলাদের নামাযে কিরাত ও তাকবীর" to "সকল নামাযেই অনুচ্চস্বরে কিরাত পড়া আবশ্যক; তাকবীরের সময় ওড়নার ভেতরে হাত কাঁধ পর্যন্ত তুলে বুকের ওপর বাঁধা সুন্নাত।",
                        "বিরতিতে বৈধ আমল" to "দরূদ শরীফ, ইস্তিগফার, তাসবীহে ফাতেমী, দোয়া ও ইসলামিক কিতাব পাঠ সম্পূর্ণ বৈধ ও সওয়াবময়। কেবল নামায মাফ থাকে; রমযানের রোযা পরে কাযা করতে হয়।",
                        "ব্যবহৃত সোনা-রূপার যাকাত" to "নিসাব পরিমাণ (সোনা ৭.৫ তোলা বা রূপা ৫২.৫ তোলা) হলে এবং এক বছর অতিবাহিত হলে ব্যবহৃত অলংকারের ওপরও যাকাত ফরয (হানাফী ফিকহ)।"
                    )
                    AppLanguage.URDU -> listOf(
                        "مہندی اور نیل پالش کا حکم" to "مہندی کا رنگ پانی کو نہیں روکتا، اس لیے وضو و غسل درست ہے؛ جبکہ نیل پالش تہہ جماتی ہے لہٰذا ہٹائے بغیر وضو و غسل نہیں ہوتا۔",
                        "خواتین کی نماز میں قراءت" to "تمام نمازوں میں آہستہ آواز سے قراءت ضروری ہے اور تکبیر تحریمہ میں دوپٹے کے اندر کندھوں تک ہاتھ اٹھانا سنت ہے۔",
                        "وقفے کے دنوں کے جائز اعمال" to "درود شریف، استغفار، تسبیحِ فاطمی، دعائیں اور دینی کتب کا مطالعہ بالکل جائز ہے؛ نماز معاف ہے اور رمضان کے روزوں کی قضا واجب ہے۔",
                        "استعمال شدہ زیورات کی زکوٰۃ" to "سونے یا چاندی کے زیورات نصاب کو پہنچ کر سال گزر جائے تو استعمال میں ہونے کے باوجود زکوٰۃ فرض ہے۔"
                    )
                    AppLanguage.ENGLISH -> listOf(
                        "Henna vs Nail Polish" to "Henna stain does not block water, so Wudu & Ghusl remain valid. Waterproof nail polish must be removed first (Bahar-e-Shariat).",
                        "Salah Recitation & Takbir" to "Women recite quietly in all prayers and raise hands to shoulder height beneath their veil for Takbir-e-Tahrima.",
                        "Permissible Pause-Day Amals" to "Durood Sharif, Istighfar, Tasbih-e-Fatimi, duas & Islamic books remain rewarding; missed Salah is forgiven, missed Ramadan fasts are made up.",
                        "Zakat on Worn Jewelry" to "In Hanafi fiqh, gold/silver jewelry reaching Nisab and held for a lunar year requires Zakat whether worn or stored."
                    )
                }
            }
            Column(
                modifier = Modifier.testTag("sisters_quick_fiqh_section"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "দৈনন্দিন ফিকহ কুইক কার্ড (হানাফী)"
                        AppLanguage.URDU -> "روزمرہ فقہی رہنمائی کارڈز"
                        AppLanguage.ENGLISH -> "Quick Hanafi Fiqh Cards"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                )
                quickQa.forEachIndexed { idx, (q, a) ->
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sisters_fiqh_card_$idx"),
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(q, style = MaterialTheme.typography.labelLarge, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                            Text(a, style = MaterialTheme.typography.bodySmall, color = colors.bodyText)
                        }
                    }
                }
            }
        }

        // Family Peace & Children Duas Shortcut Card
        item(key = "sp_family_duas") {
            val fonts = com.example.ui.theme.LocalAppFonts.current
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sisters_family_dua_card"),
                cornerRadius = 18.dp,
                borderColor = colors.doneAccent.copy(alpha = 0.35f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "পরিবার ও সন্তানের জন্য মাসনূন দোয়া"
                            AppLanguage.URDU -> "گھر اور اولاد کے لیے مسنون دعا"
                            AppLanguage.ENGLISH -> "Sunnah Dua for Family & Children"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
                        fontFamily = fonts.arabic,
                        fontSize = 20.sp,
                        lineHeight = 36.sp,
                        color = colors.primaryAccent,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "“হে আমাদের রব! আমাদেরকে আমাদের স্ত্রী/স্বামী ও সন্তানদের পক্ষ থেকে চোখের শীতলতা দান করুন এবং আমাদেরকে মুত্তাকীদের ইমাম বানিয়ে দিন।” (সূরা ফুরকান: ৭৪)"
                            AppLanguage.URDU -> "”اے ہمارے رب! ہمیں اپنی بیویوں اور اولاد سے آنکھوں کی ٹھنڈک عطا فرما اور ہمیں پرہیزگاروں کا پیشوا بنا۔“ (سورۃ الفرقان: ۷۴)"
                            AppLanguage.ENGLISH -> "\"Our Lord, grant us from among our spouses and offspring comfort to our eyes and make us leaders for the righteous.\" (Surah Al-Furqan: 74)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                }
            }
        }
    }
}


