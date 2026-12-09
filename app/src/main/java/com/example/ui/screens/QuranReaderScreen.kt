package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranLastRead
import com.example.data.model.QuranReaderRequest
import com.example.data.model.QuranVerse
import com.example.i18n.formatDigits
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlinx.coroutines.flow.distinctUntilChanged

private data class QuranPageGroup(
    val pageNumber: Int,
    val juzNumber: Int,
    val verses: List<QuranVerse>
)

private data class SurahVerseSegment(
    val surahNumber: Int,
    val startsWithFirstAyah: Boolean,
    val verses: List<QuranVerse>
)

private const val BISMILLAH_INDOPAK = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"

@Composable
fun QuranReaderScreen(
    request: QuranReaderRequest,
    chapters: List<QuranChapter>,
    bookmarks: List<QuranBookmark>,
    onLoadVerses: suspend (QuranReaderRequest) -> List<QuranVerse>,
    onLoadTranslations: suspend (List<QuranVerse>, AppLanguage) -> Map<String, String>,
    onSaveLastRead: (QuranLastRead) -> Unit,
    onToggleBookmark: (QuranBookmark) -> Unit,
    onStepArabicSize: (Float) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language

    var verses by remember(request) { mutableStateOf<List<QuranVerse>>(emptyList()) }
    var translations by remember(request, lang) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isLoading by remember(request) { mutableStateOf(true) }
    var showTranslation by remember(request) { mutableStateOf(request.withTranslation) }
    var controlsHidden by remember { mutableStateOf(false) }

    BackHandler {
        if (controlsHidden) {
            controlsHidden = false
        } else {
            onClose()
        }
    }

    LaunchedEffect(request) {
        isLoading = true
        verses = onLoadVerses(request)
        isLoading = false
    }

    LaunchedEffect(verses, lang, showTranslation) {
        if (verses.isNotEmpty() && showTranslation) {
            translations = onLoadTranslations(verses, lang)
        }
    }

    val chapterMap = remember(chapters) { chapters.associateBy { it.id } }

    // Group verses into authentic 15-line Hafizi 604-page Mushaf pages
    val pages = remember(verses) {
        if (verses.isEmpty()) emptyList()
        else {
            val grouped = linkedMapOf<Int, MutableList<QuranVerse>>()
            for (v in verses) {
                grouped.getOrPut(v.pageNumber) { mutableListOf() }.add(v)
            }
            grouped.entries.map { (pageNo, pageVerses) ->
                QuranPageGroup(
                    pageNumber = pageNo,
                    juzNumber = pageVerses.first().juzNumber,
                    verses = pageVerses
                )
            }
        }
    }

    val listState = rememberLazyListState()

    // Jump to saved initial page if resuming from Continue Reading or Bookmark
    LaunchedEffect(pages, request.initialPage) {
        val targetPage = request.initialPage
        if (targetPage != null && pages.isNotEmpty()) {
            val idx = pages.indexOfFirst { it.pageNumber == targetPage }
            if (idx >= 0) {
                listState.scrollToItem(idx)
            }
        }
    }

    // Track current visible page and auto-save Last Read position
    val currentPage by remember(pages) {
        derivedStateOf {
            pages.getOrNull(listState.firstVisibleItemIndex) ?: pages.firstOrNull()
        }
    }

    LaunchedEffect(pages) {
        if (pages.isEmpty()) return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { idx ->
                val page = pages.getOrNull(idx) ?: return@collect
                val firstVerse = page.verses.firstOrNull() ?: return@collect
                onSaveLastRead(
                    QuranLastRead(
                        mode = request.mode,
                        targetId = request.targetId,
                        surahNumber = firstVerse.surahNumber,
                        ayahNumber = firstVerse.ayahNumber,
                        pageNumber = page.pageNumber,
                        juzNumber = firstVerse.juzNumber
                    )
                )
            }
    }

    val currentBookmarkCandidate = currentPage?.let { page ->
        val firstVerse = page.verses.firstOrNull()
        if (firstVerse != null) {
            QuranBookmark(
                id = "${request.mode}_${request.targetId}_p${page.pageNumber}",
                mode = request.mode,
                targetId = request.targetId,
                surahNumber = firstVerse.surahNumber,
                ayahNumber = firstVerse.ayahNumber,
                pageNumber = page.pageNumber,
                juzNumber = firstVerse.juzNumber
            )
        } else null
    }

    val isCurrentPageBookmarked = currentBookmarkCandidate != null &&
        bookmarks.any { it.id == currentBookmarkCandidate.id }

    val headerTitle = remember(request, chapterMap, lang) {
        if (request.mode == "surah") {
            chapterMap[request.targetId]?.localizedName(lang)
                ?: "${strings.quranTabSurah} ${formatDigits(request.targetId, lang)}"
        } else {
            "${strings.quranParaPrefix} ${formatDigits(request.targetId, lang)}"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_reader_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.primaryAccent)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        controlsHidden = !controlsHidden
                    },
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = if (controlsHidden) 38.dp else 102.dp,
                    bottom = 44.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(pages, key = { "mushaf_page_${it.pageNumber}" }) { pageGroup ->
                    if (showTranslation) {
                        TranslationMushafPageCard(
                            pageGroup = pageGroup,
                            chapterMap = chapterMap,
                            translations = translations
                        )
                    } else {
                        FifteenLineMushafPageCard(
                            pageGroup = pageGroup,
                            chapterMap = chapterMap
                        )
                    }
                }
            }
        }

        // Collapsible Sticky Liquid Glass Top Bar
        AnimatedVisibility(
            visible = !controlsHidden,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .widthIn(max = 720.dp),
                shape = RoundedCornerShape(22.dp),
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, colors.glassBorder),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_reader_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backDesc,
                            tint = colors.titleText
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        currentPage?.let { page ->
                            Text(
                                text = "${strings.quranPagePrefix} ${formatDigits(page.pageNumber, lang)} • ${strings.quranParaPrefix} ${formatDigits(page.juzNumber, lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                    }

                    IconButton(
                        onClick = { onStepArabicSize(-2f) },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("quran_font_decrease")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextDecrease,
                            contentDescription = strings.decreaseFontDesc,
                            tint = colors.bodyText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { onStepArabicSize(2f) },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("quran_font_increase")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextIncrease,
                            contentDescription = strings.increaseFontDesc,
                            tint = colors.bodyText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { showTranslation = !showTranslation },
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("quran_toggle_translation")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = strings.translationBtn,
                            tint = if (showTranslation) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { currentBookmarkCandidate?.let(onToggleBookmark) },
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("quran_reader_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isCurrentPageBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isCurrentPageBookmarked) strings.bookmarkRemoveDesc else strings.bookmarkAddDesc,
                            tint = if (isCurrentPageBookmarked) colors.primaryAccent else colors.bodyText,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = { controlsHidden = true },
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("quran_hide_bars_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = strings.hideBarsDesc,
                            tint = colors.bodyText,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }

        // Floating restore button when in distraction-free full-screen reading mode
        AnimatedVisibility(
            visible = controlsHidden,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 8.dp, end = 12.dp)
        ) {
            Surface(
                onClick = { controlsHidden = false },
                shape = CircleShape,
                color = colors.glassSurfaceStrong.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier
                    .size(44.dp)
                    .testTag("quran_show_bars_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.FullscreenExit,
                        contentDescription = strings.showBarsDesc,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Bottom unobtrusive page indicator when controls are hidden
        AnimatedVisibility(
            visible = controlsHidden && currentPage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 10.dp)
        ) {
            currentPage?.let { page ->
                Surface(
                    shape = CircleShape,
                    color = colors.glassSurfaceStrong.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, colors.glassBorder)
                ) {
                    Text(
                        text = "${strings.quranPagePrefix} ${formatDigits(page.pageNumber, lang)} • ${strings.quranParaPrefix} ${formatDigits(page.juzNumber, lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FifteenLineMushafPageCard(
    pageGroup: QuranPageGroup,
    chapterMap: Map<Int, QuranChapter>
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language

    val segments = remember(pageGroup) { splitPageIntoSurahSegments(pageGroup.verses) }
    val firstSurahName = chapterMap[pageGroup.verses.firstOrNull()?.surahNumber]?.localizedName(lang).orEmpty()

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mushaf_page_card_${pageGroup.pageNumber}"),
        cornerRadius = 22.dp,
        strongSurface = true,
        borderColor = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.24f),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mushaf Page Top Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.quranParaPrefix} ${formatDigits(pageGroup.juzNumber, lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = firstSurahName,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${strings.quranPagePrefix} ${formatDigits(pageGroup.pageNumber, lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.65f))

            // Flowing Indo-Pak 15-Line Mushaf Body
            segments.forEach { segment ->
                val chapter = chapterMap[segment.surahNumber]
                if (segment.startsWithFirstAyah && chapter != null) {
                    SurahOrnateHeader(chapter = chapter)
                    if (chapter.hasBismillahPre && chapter.id != 1 && chapter.id != 9) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = BISMILLAH_INDOPAK,
                                fontFamily = fonts.arabic,
                                fontSize = (settings.arabicFontSizeSp - 2f).coerceAtLeast(18f).sp,
                                lineHeight = ((settings.arabicFontSizeSp - 2f).coerceAtLeast(18f) * settings.arabicLineHeightMultiplier).sp,
                                color = colors.primaryAccent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            )
                        }
                    }
                }

                val flowingText = remember(segment.verses, colors.primaryAccent, colors.titleText) {
                    buildAnnotatedString {
                        segment.verses.forEachIndexed { idx, v ->
                            withStyle(SpanStyle(color = colors.titleText)) {
                                append(v.textIndoPak.trim())
                            }
                            append(" ")
                            withStyle(
                                SpanStyle(
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            ) {
                                append("﴿${toArabicIndicDigits(v.ayahNumber)}﴾")
                            }
                            if (idx < segment.verses.lastIndex) {
                                append(" ")
                            }
                        }
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = flowingText,
                        fontFamily = fonts.arabic,
                        fontSize = settings.arabicFontSizeSp.sp,
                        lineHeight = (settings.arabicFontSizeSp * settings.arabicLineHeightMultiplier).sp,
                        textAlign = TextAlign.Justify,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Bottom Page Footnote
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f)
                ) {
                    Text(
                        text = "— ${formatDigits(pageGroup.pageNumber, lang)} —",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TranslationMushafPageCard(
    pageGroup: QuranPageGroup,
    chapterMap: Map<Int, QuranChapter>,
    translations: Map<String, String>
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("translation_page_card_${pageGroup.pageNumber}"),
        cornerRadius = 22.dp,
        strongSurface = true,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${strings.quranParaPrefix} ${formatDigits(pageGroup.juzNumber, lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${strings.quranPagePrefix} ${formatDigits(pageGroup.pageNumber, lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            pageGroup.verses.forEachIndexed { index, verse ->
                val chapter = chapterMap[verse.surahNumber]
                if (verse.ayahNumber == 1 && chapter != null) {
                    SurahOrnateHeader(chapter = chapter)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)
                        ) {
                            Text(
                                text = "${formatDigits(verse.surahNumber, lang)}:${formatDigits(verse.ayahNumber, lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "${verse.textIndoPak.trim()} ﴿${toArabicIndicDigits(verse.ayahNumber)}﴾",
                            fontFamily = fonts.arabic,
                            fontSize = settings.arabicFontSizeSp.sp,
                            lineHeight = (settings.arabicFontSizeSp * settings.arabicLineHeightMultiplier).sp,
                            color = colors.titleText,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val trText = translations[verse.verseKey]
                    Text(
                        text = trText ?: strings.quranTranslationNotReady,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = settings.bodyFontSizeSp.sp,
                            lineHeight = (settings.bodyFontSizeSp * 1.48f).sp
                        ),
                        color = if (trText != null) colors.bodyText else colors.mutedText
                    )
                }

                if (index < pageGroup.verses.lastIndex) {
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.55f))
                }
            }
        }
    }
}

@Composable
private fun SurahOrnateHeader(chapter: QuranChapter) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val lang = LocalAppSettings.current.language

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = chapter.localizedName(lang),
                style = MaterialTheme.typography.titleSmall,
                color = colors.titleText,
                fontWeight = FontWeight.Bold
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = "سُورَةُ ${chapter.arabicName}",
                    fontFamily = fonts.arabic,
                    fontSize = 20.sp,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun splitPageIntoSurahSegments(verses: List<QuranVerse>): List<SurahVerseSegment> {
    if (verses.isEmpty()) return emptyList()
    val result = mutableListOf<SurahVerseSegment>()
    var currentSurah = verses.first().surahNumber
    var currentList = mutableListOf<QuranVerse>()

    for (v in verses) {
        if (v.surahNumber != currentSurah) {
            result.add(
                SurahVerseSegment(
                    surahNumber = currentSurah,
                    startsWithFirstAyah = currentList.firstOrNull()?.ayahNumber == 1,
                    verses = currentList
                )
            )
            currentSurah = v.surahNumber
            currentList = mutableListOf(v)
        } else {
            currentList.add(v)
        }
    }
    if (currentList.isNotEmpty()) {
        result.add(
            SurahVerseSegment(
                surahNumber = currentSurah,
                startsWithFirstAyah = currentList.firstOrNull()?.ayahNumber == 1,
                verses = currentList
            )
        )
    }
    return result
}

private fun toArabicIndicDigits(number: Int): String {
    return number.toString().map { ch ->
        if (ch in '0'..'9') ('٠'.code + (ch - '0')).toChar() else ch
    }.joinToString("")
}
