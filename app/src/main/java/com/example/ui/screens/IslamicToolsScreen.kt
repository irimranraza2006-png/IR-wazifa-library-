package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AmalItem
import com.example.data.model.AppLanguage
import com.example.data.model.ChillaTrackerItem
import com.example.data.model.PersonalDuaItem
import com.example.data.model.ProfileData
import com.example.data.model.QazaNamazCounts
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.RuhaniIlajItem
import com.example.i18n.formatDigits
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.WazifaPdfExporter

enum class IslamicToolSubView {
    NONE,
    SAVED_HUB,
    ADHKAR,
    CHILLA,
    PERSONAL_DUA,
    ASMAUL_HUSNA,
    CALCULATORS,
    QUIZ,
    ESSENTIAL_GUIDES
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
    onAddPersonalDua: (String, String, String) -> Unit,
    onTogglePersonalDuaToday: (String) -> Unit,
    onDeletePersonalDua: (String) -> Unit,
    onUpdateQazaCounts: (QazaNamazCounts) -> Unit,
    onUpdateQuizBestScore: (Int) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val context = LocalContext.current

    var activeSubView by remember { mutableStateOf(IslamicToolSubView.NONE) }
    var showMoreTools by remember { mutableStateOf(false) }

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
                    onDelete = onDeleteChilla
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
                    onUpdateQaza = onUpdateQazaCounts
                )
                IslamicToolSubView.QUIZ -> IslamicQuizSubView(
                    bestScore = quizBestScore,
                    onNewBestScore = onUpdateQuizBestScore
                )
                IslamicToolSubView.ESSENTIAL_GUIDES -> EssentialGuidesSubView(onShowMessage = onShowMessage)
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

            // Minimal 24-Hour Daily Prayer Timeline
            item(key = "tools_daily_waqt_timeline") {
                val nowCal = remember { java.util.Calendar.getInstance() }
                val prayerTimes = remember(settings.prayerCityId, settings.gpsLatitude, settings.gpsLongitude) {
                    val city = com.example.util.PrayerTimeCalculator.cityById(settings.prayerCityId)
                    val lat = settings.gpsLatitude ?: city.latitude
                    val lng = settings.gpsLongitude ?: city.longitude
                    com.example.util.PrayerTimeCalculator.calculate(lat, lng, nowCal)
                }
                val nowMin = nowCal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + nowCal.get(java.util.Calendar.MINUTE)
                val activeWaqtId = remember(nowMin, prayerTimes) {
                    when {
                        nowMin < prayerTimes.fajrMinutes -> "isha"
                        nowMin < prayerTimes.zuhrMinutes -> "fajr"
                        nowMin < prayerTimes.asrMinutes -> "zuhr"
                        nowMin < prayerTimes.maghribMinutes -> "asr"
                        nowMin < prayerTimes.ishaMinutes -> "maghrib"
                        else -> "isha"
                    }
                }
                val itemsList = listOf(
                    Triple("fajr", if (lang == AppLanguage.ENGLISH) "Fajr" else if (lang == AppLanguage.URDU) "فجر" else "ফজর", prayerTimes.fajrMinutes),
                    Triple("zuhr", if (lang == AppLanguage.ENGLISH) "Zuhr" else if (lang == AppLanguage.URDU) "ظہر" else "যোহর", prayerTimes.zuhrMinutes),
                    Triple("asr", if (lang == AppLanguage.ENGLISH) "Asr" else if (lang == AppLanguage.URDU) "عصر" else "আসর", prayerTimes.asrMinutes),
                    Triple("maghrib", if (lang == AppLanguage.ENGLISH) "Maghrib" else if (lang == AppLanguage.URDU) "مغرب" else "মাগরিব", prayerTimes.maghribMinutes),
                    Triple("isha", if (lang == AppLanguage.ENGLISH) "Isha" else if (lang == AppLanguage.URDU) "عشاء" else "এশা", prayerTimes.ishaMinutes)
                )
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tools_waqt_timeline_card"),
                    cornerRadius = 18.dp,
                    onClick = onOpenQiblaAndPrayer,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsList.forEach { (id, label, mins) ->
                            val isActive = id == activeWaqtId
                            val isPast = nowMin >= mins && !isActive
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isActive -> colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.16f)
                                    else -> colors.glassSurface.copy(alpha = if (isPast) 0.45f else 0.85f)
                                },
                                border = BorderStroke(
                                    width = if (isActive) 1.2.dp else 0.6.dp,
                                    color = if (isActive) colors.primaryAccent else colors.glassBorder.copy(alpha = 0.6f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            isActive -> colors.primaryAccent
                                            isPast -> colors.mutedText
                                            else -> colors.titleText
                                        },
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = com.example.util.PrayerTimeCalculator.formatMinutes12Hour(mins, lang)
                                            .replace(" AM", "").replace(" PM", ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isActive) colors.titleText else colors.mutedText,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Unified Saved Hub Banner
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

            // Primary 2-Column Tool Grid
            item(key = "tools_grid_row_1") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolGridCard(
                        icon = Icons.Filled.Explore,
                        accent = colors.primaryAccent,
                        title = if (lang == AppLanguage.ENGLISH) "Qibla & Prayer" else "কিবলা ও নামায",
                        subtitle = if (lang == AppLanguage.ENGLISH) "Forbidden times & Tahajjud" else "নিষিদ্ধ সময় ও তাহাজ্জুদ",
                        onClick = onOpenQiblaAndPrayer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_qibla_card")
                    )
                    ToolGridCard(
                        icon = Icons.Filled.WbTwilight,
                        accent = Color(0xFFD97706),
                        title = if (lang == AppLanguage.ENGLISH) "Masnoon Adhkar" else "সকাল-সন্ধ্যার আযকার",
                        subtitle = if (lang == AppLanguage.ENGLISH) "Interactive count cards" else "আয়াতুল কুরসী ও মাসনূন দোয়া",
                        onClick = { activeSubView = IslamicToolSubView.ADHKAR },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_adhkar_card")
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
                        title = if (lang == AppLanguage.ENGLISH) "Chilla Tracker" else "চিল্লা ও খতম ট্র্যাকার",
                        subtitle = if (lang == AppLanguage.ENGLISH) "${chillaItems.size} active trackers" else "${formatDigits(chillaItems.size, lang)}টি চালু চিল্লা (৭/২১/৪০ দিন)",
                        onClick = { activeSubView = IslamicToolSubView.CHILLA },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_chilla_card")
                    )
                    ToolGridCard(
                        icon = Icons.Filled.Favorite,
                        accent = Color(0xFFDB2777),
                        title = if (lang == AppLanguage.ENGLISH) "Personal Dua Board" else "ব্যক্তিগত দোয়া বোর্ড",
                        subtitle = if (lang == AppLanguage.ENGLISH) "${personalDuas.size} saved duas" else "মা-বাবা ও হাজতের ${formatDigits(personalDuas.size, lang)}টি দোয়া",
                        onClick = { activeSubView = IslamicToolSubView.PERSONAL_DUA },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_personal_dua_card")
                    )
                }
            }

            item(key = "tools_grid_row_3") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolGridCard(
                        icon = Icons.Filled.AutoAwesome,
                        accent = Color(0xFF7C3AED),
                        title = if (lang == AppLanguage.ENGLISH) "99 Names of Allah" else "আল্লাহর ৯৯ নাম",
                        subtitle = if (lang == AppLanguage.ENGLISH) "Meaning, virtue & audio" else "আসমাউল হুসনা অর্থ ও অডিও",
                        onClick = { activeSubView = IslamicToolSubView.ASMAUL_HUSNA },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_asmaul_husna_card")
                    )
                    ToolGridCard(
                        icon = Icons.Filled.Insights,
                        accent = colors.doneAccent,
                        title = if (lang == AppLanguage.ENGLISH) "Amal Streak" else "আমল স্ট্রিক ও রিপোর্ট",
                        subtitle = if (lang == AppLanguage.ENGLISH) "Daily consistency stats" else "দৈনিক আমলের ধারাবাহিকতা",
                        onClick = onOpenAmalStats,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_amal_stats_card")
                    )
                }
            }

            item(key = "tools_more_toggle") {
                Surface(
                    onClick = { showMoreTools = !showMoreTools },
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("tools_more_toggle_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (lang == AppLanguage.ENGLISH) {
                                "More Tools & Calculators (Qaza, Zakat, Quiz, PDF)"
                            } else {
                                "আরও টুলস ও হিসাব (কাযা, যাকাত, কুইজ, PDF)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (showMoreTools) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = colors.primaryAccent
                        )
                    }
                }
            }

            item(key = "tools_more_collapsible") {
                AnimatedVisibility(visible = showMoreTools) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ToolGridCard(
                                icon = Icons.Filled.Calculate,
                                accent = Color(0xFF0284C7),
                                title = if (lang == AppLanguage.ENGLISH) "Qaza, Zakat & Miras" else "কাযা, যাকাত ও মীরাস",
                                subtitle = if (lang == AppLanguage.ENGLISH) "Qaza: ${qazaCounts.total}, Hanafi calc" else "কাযা ${formatDigits(qazaCounts.total, lang)}, হানাফী হিসাব",
                                onClick = { activeSubView = IslamicToolSubView.CALCULATORS },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tool_calculators_card")
                            )
                            ToolGridCard(
                                icon = Icons.Filled.Quiz,
                                accent = Color(0xFF059669),
                                title = if (lang == AppLanguage.ENGLISH) "Daily Mas'ala Quiz" else "দৈনিক মাসআলা কুইজ",
                                subtitle = if (lang == AppLanguage.ENGLISH) "Best score: $quizBestScore/10" else "সর্বোচ্চ স্কোর: ${formatDigits(quizBestScore, lang)}/১০",
                                onClick = { activeSubView = IslamicToolSubView.QUIZ },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tool_quiz_card")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ToolGridCard(
                                icon = Icons.Filled.MenuBook,
                                accent = colors.secondaryAccent,
                                title = if (lang == AppLanguage.ENGLISH) "Essential Guides" else "জরুরি দ্বীনি গাইড",
                                subtitle = if (lang == AppLanguage.ENGLISH) "6 Kalimas, Namaz, Janaza" else "৬ কলেমা, নামায, জানাযা ও সফর",
                                onClick = { activeSubView = IslamicToolSubView.ESSENTIAL_GUIDES },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tool_guides_card")
                            )
                            ToolGridCard(
                                icon = Icons.Filled.PictureAsPdf,
                                accent = Color(0xFFD9383A),
                                title = if (lang == AppLanguage.ENGLISH) "Routine PDF" else "রুটিন PDF এক্সপোর্ট",
                                subtitle = if (lang == AppLanguage.ENGLISH) "Share daily wazifa PDF" else "দৈনিক ওযীফা শেয়ার করুন",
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
                                            if (lang == AppLanguage.ENGLISH) "Routine PDF ready to share" else "আপনার ওযীফা রুটিন PDF তৈরি হয়েছে"
                                        } else {
                                            if (lang == AppLanguage.ENGLISH) "Could not export PDF" else "PDF তৈরি করা যায়নি"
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
            }
        }
    }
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
        modifier = modifier.heightIn(min = 114.dp),
        cornerRadius = 18.dp,
        strongSurface = true,
        borderColor = accent.copy(alpha = 0.25f),
        onClick = onClick,
        contentPadding = PaddingValues(13.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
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
    IslamicToolSubView.SAVED_HUB -> if (lang == AppLanguage.ENGLISH) "Unified Saved Hub" else "আমার সংরক্ষণ (বুকমার্ক ও নোট)"
    IslamicToolSubView.ADHKAR -> if (lang == AppLanguage.ENGLISH) "Morning & Evening Adhkar" else "সকাল-সন্ধ্যার মাসনূন আযকার"
    IslamicToolSubView.CHILLA -> if (lang == AppLanguage.ENGLISH) "Chilla & Khatam Tracker" else "চিল্লা ও খতম ট্র্যাকার"
    IslamicToolSubView.PERSONAL_DUA -> if (lang == AppLanguage.ENGLISH) "Personal Dua Board" else "আমার ব্যক্তিগত দোয়া বোর্ড"
    IslamicToolSubView.ASMAUL_HUSNA -> if (lang == AppLanguage.ENGLISH) "99 Names of Allah" else "আল্লাহর ৯৯টি পবিত্র নাম"
    IslamicToolSubView.CALCULATORS -> if (lang == AppLanguage.ENGLISH) "Qaza, Zakat & Miras" else "কাযা, যাকাত ও মীরাস"
    IslamicToolSubView.QUIZ -> if (lang == AppLanguage.ENGLISH) "Daily Islamic Quiz" else "দৈনিক মাসআলা ও সুন্নাত কুইজ"
    IslamicToolSubView.ESSENTIAL_GUIDES -> if (lang == AppLanguage.ENGLISH) "Essential Islamic Guides" else "জরুরি দ্বীনি গাইড"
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
                if (lang == AppLanguage.ENGLISH) "All" else "সব",
                if (lang == AppLanguage.ENGLISH) "Quran (${quranBookmarks.size})" else "কুরআন (${formatDigits(quranBookmarks.size, lang)})",
                if (lang == AppLanguage.ENGLISH) "Wazifa (${savedAmals.size})" else "ওযীফা (${formatDigits(savedAmals.size, lang)})",
                if (lang == AppLanguage.ENGLISH) "Library (${savedLibrary.size})" else "লাইব্রেরি (${formatDigits(savedLibrary.size, lang)})"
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
                    text = if (lang == AppLanguage.ENGLISH) "Quran Bookmarks" else "কুরআন বুকমার্ক",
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
                                text = "পারা ${formatDigits(bm.juzNumber, lang)}, আয়াত ${formatDigits(bm.ayahNumber, lang)}, পৃষ্ঠা ${formatDigits(bm.pageNumber, lang)}",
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
                    text = if (lang == AppLanguage.ENGLISH) "Daily Wazifa Bookmarks" else "দৈনিক ওযীফা বুকমার্ক",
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
                    text = if (lang == AppLanguage.ENGLISH) "Library Bookmarks & Notes" else "লাইব্রেরি বুকমার্ক ও নোট",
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
                                text = "নোট: $note",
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
                        text = if (lang == AppLanguage.ENGLISH) {
                            "No bookmarks yet. Bookmark any Quran ayah, daily wazifa, or library item to view them all here."
                        } else {
                            "এখনো কোনো বুকমার্ক সংরক্ষণ করা হয়নি। কুরআন, দৈনিক ওযীফা বা লাইব্রেরির যেকোনো আমল বুকমার্ক করলে এখানে একসাথে দেখতে পাবেন।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText
                    )
                }
            }
        }
    }
}
