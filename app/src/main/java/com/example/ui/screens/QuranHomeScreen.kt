package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.IslamicContentBank
import com.example.data.model.QuranChapter
import com.example.data.model.QuranJuzMeta
import com.example.data.model.QuranLastRead
import com.example.data.model.QuranSearchResult
import com.example.i18n.formatDigits
import com.example.ui.QuranUiState
import com.example.ui.components.ArabicAyahWithCircleMarker
import com.example.ui.components.GlassPillButton
import com.example.ui.components.IslamicRichText
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranTafsirModalSheet
import com.example.ui.components.TafsirSheetRequest
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.formatSurahLabelWithoutTransliteration
import com.example.ui.components.shareTextChooser
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlinx.coroutines.delay

@Composable
fun QuranHomeScreen(
    quran: QuranUiState,
    onOpenJuz: (juz: Int, withTranslation: Boolean) -> Unit,
    onOpenSurah: (surahId: Int, withTranslation: Boolean) -> Unit,
    onOpenLastRead: (QuranLastRead) -> Unit,
    onToggleKhatamPara: (Int) -> Unit,
    onResetKhatam: () -> Unit,
    khatamGoalDays: Int = 30,
    selectedQariId: String = "ar.alafasy",
    onSelectKhatamGoalDays: (Int) -> Unit = {},
    onSelectQari: (String) -> Unit = {},
    onSearchQuran: suspend (String) -> List<QuranSearchResult>,
    onOpenSearchResult: (QuranSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language

    // 0 = Para (1-30), 1 = Surah (1-114), 2 = Read with Translation (Kanz-ul-Iman)
    var selectedMode by rememberSaveable { mutableIntStateOf(0) }
    // Inside Translation tab: 0 = By Para (1-30), 1 = By Surah (1-114)
    var translationSubTab by rememberSaveable { mutableIntStateOf(0) }
    var khatamExpanded by rememberSaveable { mutableStateOf(false) }

    // Global Search state for Quran & Tafsir
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<QuranSearchResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var activeTafsirRequest by remember { mutableStateOf<TafsirSheetRequest?>(null) }

    val trimmedQuery = searchQuery.trim()
    LaunchedEffect(trimmedQuery) {
        if (trimmedQuery.length < 2) {
            searchResults = emptyList()
            isSearching = false
        } else {
            isSearching = true
            delay(250L)
            searchResults = onSearchQuran(trimmedQuery)
            isSearching = false
        }
    }

    val chapterById = remember(quran.chapters) {
        quran.chapters.associateBy { it.id }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_home_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact 1-line Header
            item(key = "quran_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = strings.quranTitle,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.quranTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.quranSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Global Quran & Tafsir Search Bar
            item(key = "quran_global_search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = strings.quranSearchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = colors.primaryAccent
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("quran_search_clear_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = strings.clearSearchDesc,
                                    tint = colors.mutedText
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.glassSurfaceStrong,
                        unfocusedContainerColor = colors.glassSurface,
                        focusedBorderColor = colors.primaryAccent,
                        unfocusedBorderColor = colors.glassBorder,
                        focusedTextColor = colors.titleText,
                        unfocusedTextColor = colors.titleText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_global_search_input")
                )
            }

            if (trimmedQuery.length >= 2) {
                if (isSearching) {
                    item(key = "quran_search_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = colors.primaryAccent)
                        }
                    }
                } else if (searchResults.isEmpty()) {
                    item(key = "quran_search_empty") {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_search_no_results_card"),
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Text(
                                text = strings.quranSearchNoResults,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    item(key = "quran_search_count") {
                        Text(
                            text = "${formatDigits(searchResults.size, lang)} ${strings.quranSearchResultsCountSuffix}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                    items(searchResults, key = { "q_search_${it.surahNumber}_${it.ayahNumber}" }) { result ->
                        QuranSearchResultCard(
                            result = result,
                            chapter = chapterById[result.surahNumber],
                            onOpenAyah = { onOpenSearchResult(result) },
                            onReadTafsir = {
                                result.tafsirEntry?.let { entry ->
                                    activeTafsirRequest = TafsirSheetRequest(
                                        surahNumber = result.surahNumber,
                                        ayahNumber = result.ayahNumber,
                                        arabicAyahText = result.arabicText,
                                        ayahEntry = entry
                                    )
                                }
                            }
                        )
                    }
                }
            } else {
                // Continue Reading Card (Last Read Auto-Saved)
                if (quran.lastRead != null) {
                    item(key = "quran_last_read") {
                        val last = quran.lastRead
                        val lastChapter = chapterById[last.surahNumber]
                        val surahName = if (lastChapter != null) {
                            formatSurahLabelWithoutTransliteration(
                                chapter = lastChapter,
                                lang = lang,
                                formattedNumber = formatDigits(lastChapter.id, lang)
                            )
                        } else {
                            "${strings.quranParaPrefix} ${formatDigits(last.juzNumber, lang)}"
                        }
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_continue_reading_card"),
                            cornerRadius = 20.dp,
                            borderColor = colors.primaryAccent.copy(alpha = 0.50f),
                            strongSurface = true,
                            onClick = { onOpenLastRead(last) },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = strings.quranContinueReading,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.quranContinueReading,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    IslamicRichText(
                                        text = surahName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.titleText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val lastMetaText = if (last.withTranslation && last.pageNumber <= 0) {
                                        "${strings.quranParaPrefix} ${formatDigits(last.juzNumber, lang)} • ${strings.quranTranslationModeTag} • ${strings.ayahLabel} ${formatDigits(last.ayahNumber, lang)}"
                                    } else {
                                        "${strings.quranParaPrefix} ${formatDigits(last.juzNumber, lang)} • ${strings.quranPagePrefix} ${formatDigits(last.pageNumber, lang)} • ${strings.ayahLabel} ${formatDigits(last.ayahNumber, lang)}"
                                    }
                                    Text(
                                        text = lastMetaText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText
                                    )
                                }
                                if (lastChapter != null) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = lastChapter.arabicName,
                                            fontFamily = fonts.arabic,
                                            fontSize = 18.sp,
                                            color = colors.primaryAccent,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 30-Para Quran Khatam Progress Tracker Card
                item(key = "quran_khatam_tracker") {
                    val completedCount = quran.khatamParas.size.coerceIn(0, 30)
                    val isComplete = completedCount == 30
                    val accent = if (isComplete) colors.doneAccent else colors.primaryAccent
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_khatam_card"),
                        cornerRadius = 20.dp,
                        borderColor = accent.copy(alpha = 0.35f),
                        onClick = { khatamExpanded = !khatamExpanded },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(accent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = strings.khatamTitle,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.khatamTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isComplete) {
                                            strings.khatamCompleteMsg
                                        } else {
                                            "${formatDigits(completedCount, lang)} / ${formatDigits(30, lang)} ${strings.khatamCompletedSuffix}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isComplete) colors.doneAccent else colors.mutedText
                                    )
                                }
                                Icon(
                                    imageVector = if (khatamExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = colors.mutedText
                                )
                            }

                            LinearProgressIndicator(
                                progress = { completedCount / 30f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = accent,
                                trackColor = colors.glassBorder.copy(alpha = 0.7f),
                                strokeCap = StrokeCap.Round
                            )

                            // Daily Khatam Planner (15 / 30 / 60 days) + Qari Selector
                            val remainingPages = ((30 - completedCount) * 20).coerceAtLeast(0)
                            val safeDays = khatamGoalDays.coerceAtLeast(1)
                            val pagesPerDay = if (remainingPages == 0) 0 else ((remainingPages + safeDays - 1) / safeDays).coerceAtLeast(1)
                            val pagesPerWaqt = if (pagesPerDay == 0) 0 else ((pagesPerDay + 4) / 5).coerceAtLeast(1)

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.glassSurface.copy(alpha = 0.65f),
                                border = BorderStroke(0.75.dp, colors.glassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (lang == AppLanguage.ENGLISH) {
                                                "Daily Goal: ~$pagesPerDay pages/day (~$pagesPerWaqt/Waqt)"
                                            } else {
                                                "দৈনিক লক্ষ্য: প্রায় ${formatDigits(pagesPerDay, lang)} পৃষ্ঠা/দিন (প্রতি ওয়াক্তে ~${formatDigits(pagesPerWaqt, lang)} পৃষ্ঠা)"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(15, 30, 60).forEach { goal ->
                                            val sel = khatamGoalDays == goal
                                            Surface(
                                                onClick = { onSelectKhatamGoalDays(goal) },
                                                shape = CircleShape,
                                                color = if (sel) colors.primaryAccent else colors.glassSurfaceStrong,
                                                border = BorderStroke(0.8.dp, if (sel) colors.primaryAccent else colors.glassBorder)
                                            ) {
                                                Text(
                                                    text = if (lang == AppLanguage.ENGLISH) "${goal}d" else "${formatDigits(goal, lang)} দিন",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (sel) Color.White else colors.titleText,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IslamicContentBank.QARI_OPTIONS.forEach { qari ->
                                            val sel = selectedQariId == qari.id
                                            Surface(
                                                onClick = { onSelectQari(qari.id) },
                                                shape = CircleShape,
                                                color = if (sel) colors.doneAccent.copy(alpha = 0.20f) else colors.glassSurfaceStrong,
                                                border = BorderStroke(0.8.dp, if (sel) colors.doneAccent else colors.glassBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = when (qari.id) {
                                                        "ar.alafasy" -> if (lang == AppLanguage.ENGLISH) "Alafasy" else "আল-আফাসী"
                                                        "ar.husary" -> if (lang == AppLanguage.ENGLISH) "Husary" else "আল-হুসারী"
                                                        else -> if (lang == AppLanguage.ENGLISH) "Sudais" else "আস-সুদাইস"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (sel) colors.doneAccent else colors.mutedText,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(visible = khatamExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = strings.khatamSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                    val paraRows = remember { (1..30).toList().chunked(6) }
                                    paraRows.forEach { rowParas ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowParas.forEach { paraNum ->
                                                val done = paraNum in quran.khatamParas
                                                Surface(
                                                    onClick = { onToggleKhatamPara(paraNum) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (done) {
                                                        colors.doneAccent.copy(alpha = if (colors.isDark) 0.26f else 0.16f)
                                                    } else {
                                                        colors.glassSurfaceStrong
                                                    },
                                                    border = BorderStroke(
                                                        width = 1.dp,
                                                        color = if (done) colors.doneAccent else colors.glassBorder
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 42.dp)
                                                        .testTag("khatam_para_$paraNum")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = formatDigits(paraNum, lang),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = if (done) colors.doneAccent else colors.titleText,
                                                            fontWeight = if (done) FontWeight.Bold else FontWeight.Medium
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (completedCount > 0) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            TextButton(
                                                onClick = onResetKhatam,
                                                modifier = Modifier.testTag("khatam_reset_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Refresh,
                                                    contentDescription = null,
                                                    tint = colors.mutedText,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.size(4.dp))
                                                Text(
                                                    text = strings.khatamResetBtn,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colors.mutedText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3 Mode Selector Tabs: Para | Surah | Translation
                item(key = "quran_mode_selector") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassPillButton(
                            onClick = { selectedMode = 0 },
                            selected = selectedMode == 0,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quran_tab_para"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = strings.quranTabPara,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selectedMode == 0) colors.primaryAccent else colors.bodyText,
                                fontWeight = if (selectedMode == 0) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                        GlassPillButton(
                            onClick = { selectedMode = 1 },
                            selected = selectedMode == 1,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quran_tab_surah"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = strings.quranTabSurah,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selectedMode == 1) colors.primaryAccent else colors.bodyText,
                                fontWeight = if (selectedMode == 1) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                        GlassPillButton(
                            onClick = { selectedMode = 2 },
                            selected = selectedMode == 2,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quran_tab_translation"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = strings.quranTabTranslation,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selectedMode == 2) colors.primaryAccent else colors.bodyText,
                                fontWeight = if (selectedMode == 2) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Content based on selected mode
                when (selectedMode) {
                    0 -> {
                        items(quran.juzList, key = { "juz_${it.juz}" }) { juzMeta ->
                            JuzListCard(
                                juzMeta = juzMeta,
                                arabicFont = fonts.arabic,
                                onClick = { onOpenJuz(juzMeta.juz, false) }
                            )
                        }
                    }

                    1 -> {
                        items(quran.chapters, key = { "surah_${it.id}" }) { chapter ->
                            SurahListCard(
                                chapter = chapter,
                                arabicFont = fonts.arabic,
                                onClick = { onOpenSurah(chapter.id, false) }
                            )
                        }
                    }

                    else -> {
                        item(key = "translation_sub_tabs") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlassPillButton(
                                    onClick = { translationSubTab = 0 },
                                    selected = translationSubTab == 0,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quran_tr_subtab_para"),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = strings.quranByParaTab,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (translationSubTab == 0) colors.primaryAccent else colors.bodyText,
                                        fontWeight = if (translationSubTab == 0) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                }
                                GlassPillButton(
                                    onClick = { translationSubTab = 1 },
                                    selected = translationSubTab == 1,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quran_tr_subtab_surah"),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = strings.quranBySurahTab,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (translationSubTab == 1) colors.primaryAccent else colors.bodyText,
                                        fontWeight = if (translationSubTab == 1) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        if (translationSubTab == 0) {
                            items(quran.juzList, key = { "tr_juz_${it.juz}" }) { juzMeta ->
                                TranslationJuzCard(
                                    juzMeta = juzMeta,
                                    isAvailable = true,
                                    arabicFont = fonts.arabic,
                                    onClick = { onOpenJuz(juzMeta.juz, true) }
                                )
                            }
                        } else {
                            items(quran.chapters, key = { "tr_surah_${it.id}" }) { chapter ->
                                val availRange = quran.availableTranslationSurahs[chapter.id] ?: (1..chapter.ayahCount)
                                TranslationSurahCard(
                                    chapter = chapter,
                                    availableRange = availRange,
                                    arabicFont = fonts.arabic,
                                    onClick = { onOpenSurah(chapter.id, true) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeTafsirRequest?.let { tafsirReq ->
        QuranTafsirModalSheet(
            request = tafsirReq,
            chapter = chapterById[tafsirReq.surahNumber],
            onDismiss = { activeTafsirRequest = null }
        )
    }
}

@Composable
private fun QuranSearchResultCard(
    result: QuranSearchResult,
    chapter: QuranChapter?,
    onOpenAyah: () -> Unit,
    onReadTafsir: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val context = LocalContext.current
    val quranLang = settings.quranLanguage
    val tafsirLang = settings.tafsirLanguage
    val isRtlLang = quranLang == AppLanguage.URDU

    val surahDisplayLabel = remember(chapter, result.surahNumber, quranLang) {
        formatSurahLabelWithoutTransliteration(
            chapter = chapter,
            lang = quranLang,
            formattedNumber = formatDigits(result.surahNumber, quranLang)
        )
    }
    val formattedCopyShareText = remember(surahDisplayLabel, result, quranLang, strings) {
        buildString {
            append(surahDisplayLabel)
            append(" • ")
            append(strings.ayahLabel)
            append(" ")
            append(formatDigits(result.surahNumber, quranLang))
            append(":")
            append(formatDigits(result.ayahNumber, quranLang))
            append("\n\n")
            append(result.arabicText.trim())
            if (result.translationText.isNotBlank()) {
                append("\n\n")
                append(result.translationText.trim())
            }
        }
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_search_result_${result.surahNumber}_${result.ayahNumber}"),
        cornerRadius = 18.dp,
        onClick = onOpenAyah,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IslamicRichText(
                    text = "$surahDisplayLabel • ${strings.ayahLabel} ${formatDigits(result.surahNumber, quranLang)}:${formatDigits(result.ayahNumber, quranLang)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f)
                ) {
                    Text(
                        text = "${strings.quranParaPrefix} ${formatDigits(result.paraNumber, quranLang)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (result.arabicText.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ArabicAyahWithCircleMarker(
                        arabicText = result.arabicText,
                        ayahNumber = result.ayahNumber,
                        fontSizeSp = (settings.arabicFontSizeSp - 2f).coerceAtLeast(20f),
                        lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                        textColor = colors.titleText,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (result.translationText.isNotBlank()) {
                HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.50f))
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (isRtlLang) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    IslamicRichText(
                        text = result.translationText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = settings.bodyFontSizeSp.sp,
                            lineHeight = (settings.bodyFontSizeSp * 1.48f).sp
                        ),
                        color = colors.bodyText,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!result.tafsirSnippet.isNullOrBlank()) {
                val isTafsirRtl = tafsirLang == AppLanguage.URDU
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.12f else 0.07f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isTafsirRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = strings.quranTafsirTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            IslamicRichText(
                                text = result.tafsirSnippet,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.bodyText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            val hasTafsir = remember(result.tafsirEntry, tafsirLang) {
                result.tafsirEntry?.resolveForDisplay(tafsirLang) != null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            copyTextToClipboard(
                                context = context,
                                label = "$surahDisplayLabel ${result.surahNumber}:${result.ayahNumber}",
                                text = formattedCopyShareText,
                                toastMsg = strings.copiedToClipboardMsg
                            )
                        },
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("search_copy_btn_${result.surahNumber}_${result.ayahNumber}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = strings.copyBtnLabel,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = strings.copyBtnLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            shareTextChooser(
                                context = context,
                                title = "$surahDisplayLabel (${result.surahNumber}:${result.ayahNumber})",
                                text = formattedCopyShareText
                            )
                        },
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("search_share_btn_${result.surahNumber}_${result.ayahNumber}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = strings.shareBtnLabel,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = strings.shareBtnLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                if (hasTafsir) {
                    Surface(
                        onClick = onReadTafsir,
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("search_tafsir_btn_${result.surahNumber}_${result.ayahNumber}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = strings.quranReadTafsirBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier.testTag("search_tafsir_unavailable_${result.surahNumber}_${result.ayahNumber}")
                    ) {
                        Text(
                            text = strings.quranTafsirNotAvailableBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JuzListCard(
    juzMeta: QuranJuzMeta,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_juz_card_${juzMeta.juz}"),
        cornerRadius = 15.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatDigits(juzMeta.juz, lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.quranParaPrefix} ${formatDigits(juzMeta.juz, lang)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${strings.quranPagePrefix} ${formatDigits(juzMeta.startPage, lang)}–${formatDigits(juzMeta.endPage, lang)} • ${formatDigits(juzMeta.ayahCount, lang)} ${strings.totalAyahsSuffix}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = juzMeta.arabicName,
                    fontFamily = arabicFont,
                    fontSize = 20.sp,
                    color = colors.primaryAccent,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SurahListCard(
    chapter: QuranChapter,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_surah_card_${chapter.id}"),
        cornerRadius = 15.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatDigits(chapter.id, lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                IslamicRichText(
                    text = formatSurahLabelWithoutTransliteration(
                        chapter = chapter,
                        lang = lang,
                        formattedNumber = formatDigits(chapter.id, lang)
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.titleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val revLabel = if (chapter.isMakki) strings.quranMakki else strings.quranMadani
                Text(
                    text = "$revLabel • ${formatDigits(chapter.ayahCount, lang)} ${strings.totalAyahsSuffix} • ${strings.quranParaPrefix} ${formatDigits(chapter.startJuz, lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = chapter.arabicName,
                    fontFamily = arabicFont,
                    fontSize = 20.sp,
                    color = colors.primaryAccent,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TranslationJuzCard(
    juzMeta: QuranJuzMeta,
    isAvailable: Boolean,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_translation_juz_${juzMeta.juz}"),
        cornerRadius = 18.dp,
        onClick = onClick,
        borderColor = if (isAvailable) colors.primaryAccent.copy(alpha = 0.35f) else colors.glassBorder,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatDigits(juzMeta.juz, lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.quranParaPrefix} ${formatDigits(juzMeta.juz, lang)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${strings.quranPagePrefix} ${formatDigits(juzMeta.startPage, lang)}–${formatDigits(juzMeta.endPage, lang)} • ${formatDigits(juzMeta.ayahCount, lang)} ${strings.totalAyahsSuffix}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isAvailable) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = juzMeta.arabicName,
                        fontFamily = arabicFont,
                        fontSize = 20.sp,
                        color = colors.primaryAccent,
                        maxLines = 1
                    )
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = colors.mutedText.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = strings.quranComingSoonBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TranslationSurahCard(
    chapter: QuranChapter,
    availableRange: IntRange?,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language
    val isAvailable = availableRange != null

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_translation_surah_${chapter.id}"),
        cornerRadius = 18.dp,
        onClick = onClick,
        borderColor = if (isAvailable) colors.primaryAccent.copy(alpha = 0.35f) else colors.glassBorder,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatDigits(chapter.id, lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                IslamicRichText(
                    text = formatSurahLabelWithoutTransliteration(
                        chapter = chapter,
                        lang = lang,
                        formattedNumber = formatDigits(chapter.id, lang)
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.titleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val revLabel = if (chapter.isMakki) strings.quranMakki else strings.quranMadani
                val subtitleText = if (availableRange != null && availableRange.last < chapter.ayahCount) {
                    "$revLabel • ${strings.ayahLabel} ${formatDigits(availableRange.first, lang)}–${formatDigits(availableRange.last, lang)} / ${formatDigits(chapter.ayahCount, lang)}"
                } else {
                    "$revLabel • ${formatDigits(chapter.ayahCount, lang)} ${strings.totalAyahsSuffix} • ${strings.quranParaPrefix} ${formatDigits(chapter.startJuz, lang)}"
                }
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = chapter.arabicName,
                        fontFamily = arabicFont,
                        fontSize = 20.sp,
                        color = if (isAvailable) colors.primaryAccent else colors.mutedText,
                        maxLines = 1
                    )
                }
                if (!isAvailable) {
                    Surface(
                        shape = CircleShape,
                        color = colors.mutedText.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = strings.quranComingSoonBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}
