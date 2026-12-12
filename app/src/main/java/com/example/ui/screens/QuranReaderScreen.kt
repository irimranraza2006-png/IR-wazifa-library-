package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranJuzMeta
import com.example.data.model.QuranLastRead
import com.example.data.model.QuranReaderRequest
import com.example.data.model.QuranReadingMode
import com.example.data.model.QuranTapTranslationResult
import com.example.data.model.QuranVerse
import com.example.i18n.formatDigits
import com.example.ui.components.ArabicAyahWithCircleMarker
import com.example.ui.components.AuthenticHafeziPageView
import com.example.ui.components.IslamicRichText
import com.example.ui.components.QuranTafsirModalSheet
import com.example.ui.components.TafsirSheetRequest
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.formatSurahLabelWithoutTransliteration
import com.example.ui.components.shareTextChooser
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private data class QuranPageGroup(
    val pageNumber: Int,
    val juzNumber: Int,
    val verses: List<QuranVerse>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    request: QuranReaderRequest,
    chapters: List<QuranChapter>,
    juzList: List<QuranJuzMeta> = emptyList(),
    bookmarks: List<QuranBookmark>,
    onLoadVerses: suspend (QuranReaderRequest) -> List<QuranVerse>,
    onLookupTapTranslation: suspend (QuranVerse, AppLanguage) -> QuranTapTranslationResult,
    onOpenTranslationMode: () -> Unit,
    onSaveLastRead: (QuranLastRead) -> Unit,
    onToggleBookmark: (QuranBookmark) -> Unit,
    onStepArabicSize: (Float) -> Unit,
    onSetReadingMode: (QuranReadingMode) -> Unit = {},
    onJumpToPage: (Int) -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val tapToTranslateEnabled = settings.tapToTranslateQuran
    val readingMode = settings.quranReadingMode
    val coroutineScope = rememberCoroutineScope()

    var verses by remember(request) { mutableStateOf<List<QuranVerse>>(emptyList()) }
    var isLoading by remember(request) { mutableStateOf(true) }
    var controlsHidden by remember { mutableStateOf(false) }
    var showGoToPageDialog by remember { mutableStateOf(false) }

    var tappedVerse by remember { mutableStateOf<QuranVerse?>(null) }
    var tapTranslationResult by remember { mutableStateOf<QuranTapTranslationResult?>(null) }
    var isTapTranslationLoading by remember { mutableStateOf(false) }
    var activeTafsirRequest by remember { mutableStateOf<TafsirSheetRequest?>(null) }

    BackHandler {
        when {
            activeTafsirRequest != null -> activeTafsirRequest = null
            tappedVerse != null -> {
                tappedVerse = null
                tapTranslationResult = null
            }
            controlsHidden -> controlsHidden = false
            else -> onClose()
        }
    }

    LaunchedEffect(request) {
        isLoading = true
        verses = onLoadVerses(request)
        isLoading = false
    }

    LaunchedEffect(tappedVerse, settings.quranLanguage) {
        val target = tappedVerse
        if (target != null) {
            isTapTranslationLoading = true
            tapTranslationResult = onLookupTapTranslation(target, settings.quranLanguage)
            isTapTranslationLoading = false
        } else {
            tapTranslationResult = null
        }
    }

    val chapterMap = remember(chapters) { chapters.associateBy { it.id } }
    val juzMap = remember(juzList) { juzList.associateBy { it.juz } }

    // Group verses into authentic 15-line Bangladeshi Hafizi Mushaf pages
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

    val focusedVerse = remember(verses, request.initialSurah, request.initialAyah) {
        val targetAyah = request.initialAyah ?: return@remember null
        val targetSurah = request.initialSurah ?: request.targetId
        verses.firstOrNull { it.surahNumber == targetSurah && it.ayahNumber == targetAyah }
            ?: verses.firstOrNull { it.ayahNumber == targetAyah }
    }

    val initialPageIndex = remember(pages, request.initialPage, focusedVerse) {
        val targetPage = request.initialPage ?: focusedVerse?.pageNumber
        if (targetPage != null && pages.isNotEmpty()) {
            pages.indexOfFirst { it.pageNumber == targetPage }.coerceAtLeast(0)
        } else 0
    }

    val listState = rememberLazyListState()
    val pagerState = rememberPagerState(initialPage = initialPageIndex) { pages.size }

    LaunchedEffect(pages, initialPageIndex, readingMode) {
        if (pages.isEmpty()) return@LaunchedEffect
        if (readingMode == QuranReadingMode.PAGE_SLIDE) {
            if (pagerState.currentPage != initialPageIndex && initialPageIndex in pages.indices) {
                pagerState.scrollToPage(initialPageIndex)
            }
        } else {
            val offset = (if (tapToTranslateEnabled) 1 else 0) + (if (focusedVerse != null) 1 else 0)
            listState.scrollToItem(initialPageIndex + offset)
        }
    }

    val currentPage by remember(pages, readingMode, tapToTranslateEnabled) {
        derivedStateOf {
            if (pages.isEmpty()) null
            else if (readingMode == QuranReadingMode.PAGE_SLIDE) {
                pages.getOrNull(pagerState.currentPage) ?: pages.firstOrNull()
            } else {
                val offset = if (tapToTranslateEnabled) 1 else 0
                val pageIdx = (listState.firstVisibleItemIndex - offset).coerceAtLeast(0)
                pages.getOrNull(pageIdx) ?: pages.firstOrNull()
            }
        }
    }

    // Auto-save Last Read position in both Slide and Scroll modes
    LaunchedEffect(pages, readingMode, tapToTranslateEnabled) {
        if (pages.isEmpty()) return@LaunchedEffect
        if (readingMode == QuranReadingMode.PAGE_SLIDE) {
            snapshotFlow { pagerState.currentPage }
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
        } else {
            snapshotFlow { listState.firstVisibleItemIndex }
                .distinctUntilChanged()
                .collect { rawIdx ->
                    val offset = if (tapToTranslateEnabled) 1 else 0
                    val idx = (rawIdx - offset).coerceAtLeast(0)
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
            val chapter = chapterMap[request.targetId]
            val label = formatSurahLabelWithoutTransliteration(
                chapter = chapter,
                lang = lang,
                formattedNumber = formatDigits(request.targetId, lang)
            )
            val arName = chapter?.arabicName.orEmpty()
            if (arName.isNotBlank() && lang != AppLanguage.URDU) "$label • $arName" else label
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
        } else if (readingMode == QuranReadingMode.PAGE_SLIDE && pages.isNotEmpty()) {
            // Authentic RTL Page-Turning Bangladeshi 15-Line Hafezi Mushaf (Portrait & Landscape ready)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 920.dp)
            ) {
                val isLandscape = maxWidth > maxHeight
                val topInset = if (controlsHidden) 20.dp else 72.dp
                val bottomInset = if (!controlsHidden && pages.size > 1) 56.dp else 18.dp

                // Force RTL layout direction on HorizontalPager so swiping Left-to-Right turns to the NEXT Arabic page naturally
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("quran_mushaf_pager"),
                        pageSpacing = 10.dp,
                        contentPadding = PaddingValues(
                            start = if (isLandscape) 14.dp else 6.dp,
                            end = if (isLandscape) 14.dp else 6.dp,
                            top = topInset,
                            bottom = bottomInset
                        )
                    ) { pageIdx ->
                        val pageGroup = pages[pageIdx]
                        val pageScrollState = rememberScrollState()
                        val pageModifier = if (tapToTranslateEnabled) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    controlsHidden = !controlsHidden
                                }
                        }

                        // Restore user's UI layout direction inside the page container (Arabic blocks enforce RTL internally)
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            Column(
                                modifier = pageModifier
                                    .verticalScroll(pageScrollState),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (focusedVerse != null && pageGroup.pageNumber == focusedVerse.pageNumber) {
                                    FocusedAyahBanner(
                                        verse = focusedVerse,
                                        onTap = { tappedVerse = focusedVerse }
                                    )
                                }
                                if (tapToTranslateEnabled && pageIdx == 0) {
                                    TapToTranslateHintBanner()
                                }
                                AuthenticHafeziPageView(
                                    pageNumber = pageGroup.pageNumber,
                                    juzNumber = pageGroup.juzNumber,
                                    verses = pageGroup.verses,
                                    chapterMap = chapterMap,
                                    juzMeta = juzMap[pageGroup.juzNumber],
                                    tapToTranslateEnabled = tapToTranslateEnabled,
                                    onTapVerse = { verse -> tappedVerse = verse },
                                    fillViewportHeight = !isLandscape,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Continuous Vertical Scroll Mode (15-Line Bangladeshi Hafezi pages stacked smoothly)
            val listModifier = if (tapToTranslateEnabled) {
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 920.dp)
            } else {
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 920.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        controlsHidden = !controlsHidden
                    }
            }

            LazyColumn(
                state = listState,
                modifier = listModifier,
                contentPadding = PaddingValues(
                    start = 8.dp,
                    end = 8.dp,
                    top = if (controlsHidden) 24.dp else 74.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (focusedVerse != null) {
                    item(key = "focused_ayah_banner") {
                        FocusedAyahBanner(
                            verse = focusedVerse,
                            onTap = { tappedVerse = focusedVerse }
                        )
                    }
                }
                if (tapToTranslateEnabled) {
                    item(key = "tap_to_translate_hint") {
                        TapToTranslateHintBanner()
                    }
                }

                items(pages, key = { "mushaf_page_${it.pageNumber}" }) { pageGroup ->
                    AuthenticHafeziPageView(
                        pageNumber = pageGroup.pageNumber,
                        juzNumber = pageGroup.juzNumber,
                        verses = pageGroup.verses,
                        chapterMap = chapterMap,
                        juzMeta = juzMap[pageGroup.juzNumber],
                        tapToTranslateEnabled = tapToTranslateEnabled,
                        onTapVerse = { verse -> tappedVerse = verse },
                        fillViewportHeight = false
                    )
                }
            }
        }

        // Ultra-Slim Single-Line Reader Toolbar (~52dp, maximizes Quran reading canvas)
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
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .widthIn(max = 880.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, colors.glassBorder),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("quran_reader_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backDesc,
                            tint = colors.titleText,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Tappable Header (opens Go-to-Page 1..604 jump dialog)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showGoToPageDialog = true }
                            .padding(horizontal = 2.dp, vertical = 4.dp)
                            .testTag("quran_go_to_page_trigger")
                    ) {
                        IslamicRichText(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        currentPage?.let { page ->
                            Text(
                                text = "${strings.quranPagePrefix} ${formatDigits(page.pageNumber, lang)} ▾",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 1-Tap Slide <-> Scroll Toggle Icon
                    val isSlide = readingMode == QuranReadingMode.PAGE_SLIDE
                    IconButton(
                        onClick = {
                            onSetReadingMode(
                                if (isSlide) QuranReadingMode.VERTICAL_SCROLL else QuranReadingMode.PAGE_SLIDE
                            )
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag(if (isSlide) "quran_mode_scroll_btn" else "quran_mode_slide_btn")
                    ) {
                        Icon(
                            imageVector = if (isSlide) Icons.Filled.SwapHoriz else Icons.Filled.ViewDay,
                            contentDescription = if (isSlide) strings.quranReadingModeSlide else strings.quranReadingModeScroll,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenTranslationMode,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("quran_open_translation_reader")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = strings.quranTabTranslation,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { currentBookmarkCandidate?.let(onToggleBookmark) },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("quran_reader_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isCurrentPageBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isCurrentPageBookmarked) strings.bookmarkRemoveDesc else strings.bookmarkAddDesc,
                            tint = if (isCurrentPageBookmarked) colors.primaryAccent else colors.bodyText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { controlsHidden = true },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("quran_hide_bars_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = strings.hideBarsDesc,
                            tint = colors.bodyText,
                            modifier = Modifier.size(19.dp)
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
                color = colors.glassSurfaceStrong.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier
                    .size(48.dp)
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

        // Compact Bottom Mini-Pill Navigator in PAGE_SLIDE Mode
        AnimatedVisibility(
            visible = !controlsHidden && readingMode == QuranReadingMode.PAGE_SLIDE && pages.size > 1,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val curIdx = pagerState.currentPage
            val canPrev = curIdx > 0
            val canNext = curIdx < pages.lastIndex
            Surface(
                shape = CircleShape,
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, colors.glassBorder),
                shadowElevation = 4.dp,
                modifier = Modifier.testTag("quran_page_navigator_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (canPrev) {
                                coroutineScope.launch { pagerState.animateScrollToPage(curIdx - 1) }
                            }
                        },
                        enabled = canPrev,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("quran_prev_page_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = strings.quranPrevPageBtn,
                            tint = if (canPrev) colors.primaryAccent else colors.mutedText.copy(alpha = 0.40f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "${formatDigits(curIdx + 1, lang)} / ${formatDigits(pages.size, lang)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { showGoToPageDialog = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )

                    IconButton(
                        onClick = {
                            if (canNext) {
                                coroutineScope.launch { pagerState.animateScrollToPage(curIdx + 1) }
                            }
                        },
                        enabled = canNext,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("quran_next_page_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = strings.quranNextPageBtn,
                            tint = if (canNext) colors.primaryAccent else colors.mutedText.copy(alpha = 0.40f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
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
                    color = colors.glassSurfaceStrong.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, colors.glassBorder)
                ) {
                    Text(
                        text = "${strings.quranPagePrefix} ${formatDigits(page.pageNumber, lang)} • ${strings.quranParaPrefix} ${formatDigits(page.juzNumber, lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    // Optional Tap-to-Translate Bottom Sheet
    tappedVerse?.let { activeVerse ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val tappedChapter = chapterMap[activeVerse.surahNumber]
        val quranLang = settings.quranLanguage
        val tafsirLang = settings.tafsirLanguage
        val surahName = formatSurahLabelWithoutTransliteration(
            chapter = tappedChapter,
            lang = quranLang,
            formattedNumber = formatDigits(activeVerse.surahNumber, quranLang)
        )
        val isRtlLang = quranLang == AppLanguage.URDU

        ModalBottomSheet(
            onDismissRequest = {
                tappedVerse = null
                tapTranslationResult = null
            },
            sheetState = sheetState,
            containerColor = colors.glassSurfaceStrong,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier.testTag("tap_to_translate_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        IslamicRichText(
                            text = surahName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText
                        )
                        Text(
                            text = "${strings.quranParaPrefix} ${formatDigits(activeVerse.juzNumber, quranLang)} • ${strings.ayahLabel} ${formatDigits(activeVerse.surahNumber, quranLang)}:${formatDigits(activeVerse.ayahNumber, quranLang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                    ) {
                        Text(
                            text = strings.kanzulImanBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        ArabicAyahWithCircleMarker(
                            arabicText = tapTranslationResult?.arabicText?.ifBlank { activeVerse.textIndoPak }
                                ?: activeVerse.textIndoPak,
                            ayahNumber = activeVerse.ayahNumber,
                            fontSizeSp = settings.arabicFontSizeSp,
                            lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                            textColor = colors.titleText,
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                when {
                    isTapTranslationLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = colors.primaryAccent,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                        }
                    }

                    tapTranslationResult?.isAvailable == true &&
                        !tapTranslationResult?.translationText.isNullOrBlank() -> {
                        val res = tapTranslationResult!!
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (isRtlLang) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            IslamicRichText(
                                text = res.translationText.orEmpty(),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = settings.bodyFontSizeSp.sp,
                                    lineHeight = (settings.bodyFontSizeSp * 1.54f).sp
                                ),
                                color = colors.bodyText,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (!res.shanENuzulText.isNullOrBlank()) {
                            ShanENuzulBox(
                                title = strings.quranShanENuzulTitle,
                                body = res.shanENuzulText,
                                isRtl = isRtlLang
                            )
                        }

                        // Strict language-matched Tafsir affordance + Copy/Share buttons:
                        // Bangla -> Para 1..26 opens Bangla Tafsir; Para 27..30 shows Coming Soon
                        // Urdu -> Opens Urdu Tafsir
                        val context = LocalContext.current
                        val shareFormattedText = remember(surahName, activeVerse, res, quranLang, strings) {
                            buildString {
                                append(surahName)
                                append(" • ")
                                append(strings.ayahLabel)
                                append(" ")
                                append(formatDigits(activeVerse.surahNumber, quranLang))
                                append(":")
                                append(formatDigits(activeVerse.ayahNumber, quranLang))
                                append("\n\n")
                                append(res.arabicText.ifBlank { activeVerse.textIndoPak }.trim())
                                if (!res.translationText.isNullOrBlank()) {
                                    append("\n\n")
                                    append(res.translationText.trim())
                                }
                                if (!res.shanENuzulText.isNullOrBlank()) {
                                    append("\n\n[")
                                    append(strings.quranShanENuzulTitle)
                                    append("]\n")
                                    append(res.shanENuzulText.trim())
                                }
                            }
                        }

                        val tafsirEntry = res.tafsir
                        val hasTafsirForLang = remember(tafsirEntry, tafsirLang) {
                            tafsirEntry?.resolveForDisplay(tafsirLang) != null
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
                                            label = "$surahName ${activeVerse.verseKey}",
                                            text = shareFormattedText,
                                            toastMsg = strings.copiedToClipboardMsg
                                        )
                                    },
                                    shape = CircleShape,
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("sheet_copy_ayah_btn")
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
                                            title = "$surahName (${activeVerse.verseKey})",
                                            text = shareFormattedText
                                        )
                                    },
                                    shape = CircleShape,
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("sheet_share_ayah_btn")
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

                            if (hasTafsirForLang && tafsirEntry != null) {
                                val range = tafsirEntry.rangeFor(tafsirLang)
                                val tafsirBtnLabel = remember(tafsirEntry, range, tafsirLang, strings) {
                                    if (tafsirEntry.fromAyah <= 0) {
                                        strings.quranSurahTafsirIntroBtn
                                    } else if (range.last > range.first) {
                                        val f = formatDigits(range.first, tafsirLang)
                                        val t = formatDigits(range.last, tafsirLang)
                                        "${strings.quranReadTafsirBtn} ($f–$t)"
                                    } else {
                                        strings.quranReadTafsirBtn
                                    }
                                }
                                Surface(
                                    onClick = {
                                        activeTafsirRequest = TafsirSheetRequest(
                                            surahNumber = activeVerse.surahNumber,
                                            ayahNumber = if (tafsirEntry.fromAyah > 0) activeVerse.ayahNumber else null,
                                            arabicAyahText = res.arabicText.ifBlank { activeVerse.textIndoPak },
                                            ayahEntry = tafsirEntry
                                        )
                                    },
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("sheet_read_tafsir_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = tafsirBtnLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.mutedText.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier.testTag("sheet_tafsir_unavailable_badge")
                                ) {
                                    Text(
                                        text = strings.quranTafsirNotAvailableBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                            border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.30f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = strings.quranComingSoonFull,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.quranComingSoonDialogBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.bodyText
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    activeTafsirRequest?.let { tafsirReq ->
        QuranTafsirModalSheet(
            request = tafsirReq,
            chapter = chapterMap[tafsirReq.surahNumber],
            onDismiss = { activeTafsirRequest = null }
        )
    }

    if (showGoToPageDialog) {
        var pageInput by remember {
            mutableStateOf((currentPage?.pageNumber ?: 1).toString())
        }
        val parsedPage = pageInput.trim().toIntOrNull()
        val isValidPage = parsedPage != null && parsedPage in 1..604

        AlertDialog(
            onDismissRequest = { showGoToPageDialog = false },
            title = {
                Text(
                    text = strings.quranGoToPageTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { raw ->
                        pageInput = raw.filter { it.isDigit() }.take(3)
                    },
                    label = { Text(strings.quranGoToPageHint) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = pageInput.isNotEmpty() && !isValidPage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_go_to_page_input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = isValidPage,
                    onClick = {
                        val target = parsedPage ?: return@TextButton
                        showGoToPageDialog = false
                        val localIdx = pages.indexOfFirst { it.pageNumber == target }
                        if (localIdx >= 0) {
                            coroutineScope.launch {
                                if (readingMode == QuranReadingMode.PAGE_SLIDE) {
                                    pagerState.animateScrollToPage(localIdx)
                                } else {
                                    val offset = if (tapToTranslateEnabled) 1 else 0
                                    listState.animateScrollToItem(localIdx + offset)
                                }
                            }
                        } else {
                            onJumpToPage(target)
                        }
                    },
                    modifier = Modifier.testTag("quran_go_to_page_confirm_btn")
                ) {
                    Text(strings.quranGoBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoToPageDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun TapToTranslateHintBanner() {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tap_to_translate_hint_banner"),
        shape = RoundedCornerShape(14.dp),
        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.TouchApp,
                contentDescription = null,
                tint = colors.primaryAccent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = strings.tapAyahHintBanner,
                style = MaterialTheme.typography.labelMedium,
                color = colors.primaryAccent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FocusedAyahBanner(
    verse: QuranVerse,
    onTap: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val accent = colors.secondaryAccent

    Surface(
        onClick = onTap,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_focused_ayah_banner"),
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
        border = BorderStroke(1.1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${strings.ayahLabel} ${formatDigits(verse.surahNumber, lang)}:${formatDigits(verse.ayahNumber, lang)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = strings.quranFocusedAyahBannerHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    fontWeight = FontWeight.Medium
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ArabicAyahWithCircleMarker(
                    arabicText = verse.textIndoPak,
                    ayahNumber = verse.ayahNumber,
                    fontSizeSp = (settings.arabicFontSizeSp - 2f).coerceIn(20f, 30f),
                    lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                    textColor = colors.titleText,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

