package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLanguage
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranJuzMeta
import com.example.data.model.QuranLastRead
import com.example.data.model.QuranReaderRequest
import com.example.data.model.QuranReadingMode
import com.example.data.model.QuranTapTranslationResult
import com.example.data.model.QuranVerse
import com.example.data.model.IslamicContentBank
import com.example.i18n.formatDigits
import com.example.ui.components.ArabicAyahWithCircleMarker
import com.example.ui.components.AuthenticHafeziPageView
import com.example.ui.components.ContinuousQuranSurahCanvas
import com.example.ui.components.GlassPillButton
import com.example.ui.components.IslamicRichText
import com.example.util.QuranAudioPlayer
import com.example.util.QuranVolumeKeyBridge
import com.example.util.VolumeKeyDirection
import com.example.ui.components.QuranTafsirModalSheet
import com.example.ui.components.SurahQueueBanner
import com.example.ui.components.TafsirSheetRequest
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.formatSurahLabelWithoutTransliteration
import com.example.ui.components.shareTextChooser
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private data class QuranPageGroup(
    val pageNumber: Int,
    val juzNumber: Int,
    val verses: List<QuranVerse>
)

private data class ContinuousSurahChunk(
    val surahNumber: Int,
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
    onSetArabicSize: (Float) -> Unit = {},
    onTogglePinchZoom: (Boolean) -> Unit = {},
    onSetReadingMode: (QuranReadingMode) -> Unit = {},
    onToggleTapToTranslate: (Boolean) -> Unit = {},
    onSetQuranLanguage: (AppLanguage) -> Unit = {},
    onSetTafsirLanguage: (AppLanguage) -> Unit = {},
    onSetEyeComfortMode: (com.example.data.model.EyeComfortMode) -> Unit = {},
    onSetSelectedQariId: (String) -> Unit = {},
    onJumpToPage: (Int) -> Unit = {},
    onAskAiAboutAyah: (String) -> Unit = {},
    onJumpQueueIndex: (Int) -> Unit = {},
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
    var showReadingSettingsSheet by remember { mutableStateOf(false) }
    var pinchZoomScale by remember { mutableFloatStateOf(1f) }
    val pinchZoomEnabled = settings.quranPinchZoomEnabled
    var autoScrollEnabled by remember { mutableStateOf(false) }
    var autoScrollHudVisible by remember { mutableStateOf(false) }
    var autoScrollSpeed by remember { mutableFloatStateOf(1.0f) }
    var ayahSliderValue by remember(request, verses.size) {
        mutableFloatStateOf((request.initialAyah ?: verses.firstOrNull()?.ayahNumber ?: 1).toFloat())
    }

    var tappedVerse by remember { mutableStateOf<QuranVerse?>(null) }
    var tapTranslationResult by remember { mutableStateOf<QuranTapTranslationResult?>(null) }
    var isTapTranslationLoading by remember { mutableStateOf(false) }
    var activeTafsirRequest by remember { mutableStateOf<TafsirSheetRequest?>(null) }

    BackHandler {
        when {
            showReadingSettingsSheet -> showReadingSettingsSheet = false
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

    val surahChunks = remember(verses) {
        if (verses.isEmpty()) emptyList()
        else {
            val grouped = linkedMapOf<Int, MutableList<QuranVerse>>()
            for (v in verses) {
                grouped.getOrPut(v.surahNumber) { mutableListOf() }.add(v)
            }
            grouped.entries.map { (surahNo, list) ->
                ContinuousSurahChunk(surahNumber = surahNo, verses = list)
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
    val continuousListState = rememberLazyListState()
    val pagerState = rememberPagerState(initialPage = initialPageIndex) { pages.size }

    val volumeBridgeActive = !com.example.ui.components.isHaizModeActive(settings) &&
        !isLoading &&
        pages.isNotEmpty() &&
        !showReadingSettingsSheet &&
        !showGoToPageDialog &&
        tappedVerse == null &&
        activeTafsirRequest == null

    DisposableEffect(volumeBridgeActive) {
        if (volumeBridgeActive) {
            QuranVolumeKeyBridge.acquire()
            onDispose { QuranVolumeKeyBridge.release() }
        } else {
            onDispose { }
        }
    }

    val latestReadingMode by rememberUpdatedState(readingMode)
    val latestPagesSize by rememberUpdatedState(pages.size)
    LaunchedEffect(volumeBridgeActive) {
        if (!volumeBridgeActive) return@LaunchedEffect
        QuranVolumeKeyBridge.events.collect { dir ->
            when (latestReadingMode) {
                QuranReadingMode.PAGE_SLIDE -> {
                    val cur = pagerState.currentPage
                    val next = if (dir == VolumeKeyDirection.DOWN) cur + 1 else cur - 1
                    if (next in 0 until latestPagesSize) {
                        pagerState.animateScrollToPage(next)
                    }
                }
                QuranReadingMode.VERTICAL_SCROLL -> {
                    val viewport = listState.layoutInfo.viewportSize.height.takeIf { it > 0 } ?: 1050
                    val delta = (viewport * 0.72f) * if (dir == VolumeKeyDirection.DOWN) 1f else -1f
                    listState.animateScrollBy(delta)
                }
                QuranReadingMode.SURAH_CONTINUOUS -> {
                    val viewport = continuousListState.layoutInfo.viewportSize.height.takeIf { it > 0 } ?: 1050
                    val delta = (viewport * 0.72f) * if (dir == VolumeKeyDirection.DOWN) 1f else -1f
                    continuousListState.animateScrollBy(delta)
                }
            }
        }
    }

    LaunchedEffect(pages, surahChunks, initialPageIndex, readingMode, focusedVerse) {
        if (pages.isEmpty()) return@LaunchedEffect
        when (readingMode) {
            QuranReadingMode.PAGE_SLIDE -> {
                if (pagerState.currentPage != initialPageIndex && initialPageIndex in pages.indices) {
                    pagerState.scrollToPage(initialPageIndex)
                }
            }
            QuranReadingMode.VERTICAL_SCROLL -> {
                val offset = (if (tapToTranslateEnabled) 1 else 0) + (if (focusedVerse != null) 1 else 0)
                listState.scrollToItem(initialPageIndex + offset)
            }
            QuranReadingMode.SURAH_CONTINUOUS -> {
                val targetSurah = focusedVerse?.surahNumber ?: pages.getOrNull(initialPageIndex)?.verses?.firstOrNull()?.surahNumber
                val chunkIdx = surahChunks.indexOfFirst { it.surahNumber == targetSurah }.coerceAtLeast(0)
                val offset = (if (tapToTranslateEnabled) 1 else 0) + (if (focusedVerse != null) 1 else 0)
                continuousListState.scrollToItem(chunkIdx + offset)
            }
        }
    }

    val currentPage by remember(pages, surahChunks, readingMode, tapToTranslateEnabled) {
        derivedStateOf {
            if (pages.isEmpty()) null
            else when (readingMode) {
                QuranReadingMode.PAGE_SLIDE -> pages.getOrNull(pagerState.currentPage) ?: pages.firstOrNull()
                QuranReadingMode.VERTICAL_SCROLL -> {
                    val offset = if (tapToTranslateEnabled) 1 else 0
                    val pageIdx = (listState.firstVisibleItemIndex - offset).coerceAtLeast(0)
                    pages.getOrNull(pageIdx) ?: pages.firstOrNull()
                }
                QuranReadingMode.SURAH_CONTINUOUS -> {
                    val offset = if (tapToTranslateEnabled) 1 else 0
                    val chunkIdx = (continuousListState.firstVisibleItemIndex - offset).coerceAtLeast(0)
                    val firstSurah = surahChunks.getOrNull(chunkIdx)?.verses?.firstOrNull()
                    val matchedPage = firstSurah?.let { fv -> pages.firstOrNull { it.pageNumber == fv.pageNumber } }
                    matchedPage ?: pages.firstOrNull()
                }
            }
        }
    }

    // Auto-save Last Read position in Slide, Scroll, and Continuous modes
    LaunchedEffect(pages, surahChunks, readingMode, tapToTranslateEnabled) {
        if (pages.isEmpty()) return@LaunchedEffect
        when (readingMode) {
            QuranReadingMode.PAGE_SLIDE -> {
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
            }
            QuranReadingMode.VERTICAL_SCROLL -> {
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
            QuranReadingMode.SURAH_CONTINUOUS -> {
                snapshotFlow { continuousListState.firstVisibleItemIndex }
                    .distinctUntilChanged()
                    .collect { rawIdx ->
                        val offset = if (tapToTranslateEnabled) 1 else 0
                        val idx = (rawIdx - offset).coerceAtLeast(0)
                        val chunk = surahChunks.getOrNull(idx) ?: return@collect
                        val firstVerse = chunk.verses.firstOrNull() ?: return@collect
                        onSaveLastRead(
                            QuranLastRead(
                                mode = request.mode,
                                targetId = request.targetId,
                                surahNumber = firstVerse.surahNumber,
                                ayahNumber = firstVerse.ayahNumber,
                                pageNumber = firstVerse.pageNumber,
                                juzNumber = firstVerse.juzNumber
                            )
                        )
                    }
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

    val bookmarkIdSet = remember(bookmarks) {
        bookmarks.mapTo(HashSet(bookmarks.size)) { it.id }
    }
    val isCurrentPageBookmarked = currentBookmarkCandidate != null &&
        currentBookmarkCandidate.id in bookmarkIdSet

    val headerTitle = remember(request, chapterMap, lang) {
        if (request.mode == "surah") {
            val chapter = chapterMap[request.targetId]
            val label = formatSurahLabelWithoutTransliteration(
                chapter = chapter,
                lang = lang,
                formattedNumber = formatDigits(request.targetId, lang)
            )
            val arName = chapter?.arabicName.orEmpty()
            if (arName.isNotBlank() && lang != AppLanguage.URDU) "$label ($arName)" else label
        } else {
            "${strings.quranParaPrefix} ${formatDigits(request.targetId, lang)}"
        }
    }

    LaunchedEffect(autoScrollEnabled, autoScrollSpeed, readingMode, isLoading, pages.size) {
        if (!autoScrollEnabled || isLoading) return@LaunchedEffect
        if (readingMode == QuranReadingMode.PAGE_SLIDE) {
            while (autoScrollEnabled) {
                val waitMs = (18_000f / autoScrollSpeed.coerceIn(0.5f, 3.0f)).toLong().coerceIn(4_500L, 42_000L)
                kotlinx.coroutines.delay(waitMs)
                if (!autoScrollEnabled) break
                val next = pagerState.currentPage + 1
                if (next in pages.indices) {
                    pagerState.animateScrollToPage(next)
                } else {
                    autoScrollEnabled = false
                    break
                }
            }
        } else {
            var lastNanos = 0L
            while (autoScrollEnabled) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.06f)
                        val deltaPx = dtSec * 44f * autoScrollSpeed
                        coroutineScope.launch {
                            when (readingMode) {
                                QuranReadingMode.SURAH_CONTINUOUS -> {
                                    if (continuousListState.canScrollForward) {
                                        continuousListState.scrollBy(deltaPx)
                                    } else {
                                        autoScrollEnabled = false
                                    }
                                }
                                QuranReadingMode.VERTICAL_SCROLL -> {
                                    if (listState.canScrollForward) {
                                        listState.scrollBy(deltaPx)
                                    } else {
                                        autoScrollEnabled = false
                                    }
                                }
                                QuranReadingMode.PAGE_SLIDE -> Unit
                            }
                        }
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    val latestQuranFontSizeSp by rememberUpdatedState(settings.quranArabicFontSizeSp.coerceIn(16f, 34f))
    val baseMushafFontSp = settings.quranArabicFontSizeSp.coerceIn(16f, 34f)
    val stepMushafFontSize: (Float) -> Unit = { delta ->
        pinchZoomScale = 1f
        onSetArabicSize((baseMushafFontSp + delta).coerceIn(16f, 34f))
    }

    // Reset live pinch scale only after persisted size actually updates to avoid snap-back flicker
    LaunchedEffect(settings.quranArabicFontSizeSp) {
        pinchZoomScale = 1f
    }

    val pinchZoomModifier = if (!pinchZoomEnabled) {
        Modifier
    } else {
        Modifier.pointerInput(pinchZoomEnabled) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                var accumulatedZoom = 1f
                var zoomActivated = false
                do {
                    val event = awaitPointerEvent()
                    val pressedCount = event.changes.count { it.pressed }
                    if (pressedCount >= 2) {
                        val stepZoom = event.calculateZoom()
                        if (stepZoom != 1f && stepZoom.isFinite()) {
                            accumulatedZoom = (accumulatedZoom * stepZoom).coerceIn(0.65f, 1.55f)
                            if (!zoomActivated && abs(accumulatedZoom - 1f) >= 0.16f) {
                                zoomActivated = true
                            }
                            if (zoomActivated) {
                                pinchZoomScale = accumulatedZoom.coerceIn(0.75f, 1.40f)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                } while (event.changes.any { it.pressed })

                if (zoomActivated) {
                    val nextEffective = (latestQuranFontSizeSp * pinchZoomScale).coerceIn(16f, 34f)
                    if (abs(nextEffective - latestQuranFontSizeSp) >= 0.5f) {
                        onSetArabicSize(nextEffective)
                    } else {
                        pinchZoomScale = 1f
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(pinchZoomModifier)
            .testTag("quran_reader_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        if (com.example.ui.components.isHaizModeActive(settings)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                com.example.ui.components.HaizQuranAdabCard(
                    lang = lang,
                    compact = false,
                    onDismissToAllowed = onClose
                )
            }
        } else if (isLoading) {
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
                        beyondViewportPageCount = 1,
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
                                    fontScaleMultiplier = pinchZoomScale,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        } else if (readingMode == QuranReadingMode.SURAH_CONTINUOUS && surahChunks.isNotEmpty()) {
            // Distraction-free Continuous Surah flowing Quran canvas
            val listModifier = if (tapToTranslateEnabled) {
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp)
            } else {
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        controlsHidden = !controlsHidden
                    }
            }

            LazyColumn(
                state = continuousListState,
                modifier = listModifier.testTag("quran_continuous_surah_list"),
                contentPadding = PaddingValues(
                    start = 10.dp,
                    end = 10.dp,
                    top = if (controlsHidden) 24.dp else 74.dp,
                    bottom = 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (focusedVerse != null) {
                    item(key = "focused_ayah_banner_cont") {
                        FocusedAyahBanner(
                            verse = focusedVerse,
                            onTap = { tappedVerse = focusedVerse }
                        )
                    }
                }
                if (tapToTranslateEnabled) {
                    item(key = "tap_to_translate_hint_cont") {
                        TapToTranslateHintBanner()
                    }
                }
                items(surahChunks, key = { "cont_surah_${it.surahNumber}" }, contentType = { "quran_cont_surah" }) { chunk ->
                    ContinuousQuranSurahCanvas(
                        surahNumber = chunk.surahNumber,
                        chapter = chapterMap[chunk.surahNumber],
                        verses = chunk.verses,
                        tapToTranslateEnabled = tapToTranslateEnabled,
                        onTapVerse = { verse -> tappedVerse = verse },
                        fontScaleMultiplier = pinchZoomScale
                    )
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

                items(pages, key = { "mushaf_page_${it.pageNumber}" }, contentType = { "quran_mushaf_page" }) { pageGroup ->
                    AuthenticHafeziPageView(
                        pageNumber = pageGroup.pageNumber,
                        juzNumber = pageGroup.juzNumber,
                        verses = pageGroup.verses,
                        chapterMap = chapterMap,
                        juzMeta = juzMap[pageGroup.juzNumber],
                        tapToTranslateEnabled = tapToTranslateEnabled,
                        onTapVerse = { verse -> tappedVerse = verse },
                        fontScaleMultiplier = pinchZoomScale,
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
                        modifier = Modifier.testTag("quran_reader_back_btn")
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
                            val modeTag = when (readingMode) {
                                QuranReadingMode.PAGE_SLIDE -> strings.quranReadingModeSlide
                                QuranReadingMode.VERTICAL_SCROLL -> strings.quranReadingModeScroll
                                QuranReadingMode.SURAH_CONTINUOUS -> strings.quranReadingModeContinuous
                            }
                            Text(
                                text = "${strings.quranPagePrefix} ${formatDigits(page.pageNumber, lang)}, $modeTag",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = { currentBookmarkCandidate?.let(onToggleBookmark) },
                        modifier = Modifier.testTag("quran_reader_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isCurrentPageBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isCurrentPageBookmarked) strings.bookmarkRemoveDesc else strings.bookmarkAddDesc,
                            tint = if (isCurrentPageBookmarked) colors.primaryAccent else colors.bodyText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = { showReadingSettingsSheet = true },
                        modifier = Modifier.testTag("quran_reader_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = strings.quranReadingModeTitle,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { controlsHidden = true },
                        modifier = Modifier.testTag("quran_hide_bars_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = strings.hideBarsDesc,
                            tint = colors.bodyText,
                            modifier = Modifier.size(20.dp)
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

        // Compact Bottom Mini-Pill Navigator + Optional Sequential Surah Queue Banner
        AnimatedVisibility(
            visible = !controlsHidden && currentPage != null,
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
            val effectiveFontSp = (baseMushafFontSp * pinchZoomScale).coerceIn(16f, 32f).toInt()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (request.surahQueue.size > 1) {
                    SurahQueueBanner(
                        request = request,
                        onJumpIndex = onJumpQueueIndex,
                        onFinish = onClose,
                        modifier = Modifier.widthIn(max = 560.dp)
                    )
                }
            Surface(
                shape = CircleShape,
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, colors.glassBorder),
                shadowElevation = 4.dp,
                modifier = Modifier.testTag("quran_page_navigator_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (readingMode == QuranReadingMode.PAGE_SLIDE && pages.size > 1) {
                        IconButton(
                            onClick = {
                                if (canPrev) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(curIdx - 1) }
                                }
                            },
                            enabled = canPrev,
                            modifier = Modifier
                                .size(48.dp)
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
                                .padding(horizontal = 6.dp, vertical = 10.dp)
                        )

                        IconButton(
                            onClick = {
                                if (canNext) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(curIdx + 1) }
                                }
                            },
                            enabled = canNext,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quran_next_page_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = strings.quranNextPageBtn,
                                tint = if (canNext) colors.primaryAccent else colors.mutedText.copy(alpha = 0.40f),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .size(width = 1.dp, height = 22.dp)
                        )
                    }

                    IconButton(
                        onClick = { stepMushafFontSize(-2f) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_quick_font_dec_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextDecrease,
                            contentDescription = strings.decreaseFontDesc,
                            tint = colors.bodyText,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Text(
                        text = "${formatDigits(effectiveFontSp, lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (pinchZoomScale != 1f) colors.primaryAccent else colors.mutedText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable(enabled = pinchZoomScale != 1f) { pinchZoomScale = 1f }
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                            .testTag("quran_quick_font_size_label")
                    )

                    IconButton(
                        onClick = { stepMushafFontSize(2f) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_quick_font_inc_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextIncrease,
                            contentDescription = strings.increaseFontDesc,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    if (autoScrollHudVisible) {
                        com.example.ui.components.QuranAutoScrollHud(
                            isRunning = autoScrollEnabled,
                            speed = autoScrollSpeed,
                            fontSizeSp = effectiveFontSp,
                            onToggleRunning = { autoScrollEnabled = !autoScrollEnabled },
                            onStepSpeed = { delta ->
                                autoScrollSpeed = (autoScrollSpeed + delta).coerceIn(0.5f, 3.0f)
                            },
                            onStepFontSize = stepMushafFontSize,
                            onDismiss = {
                                autoScrollEnabled = false
                                autoScrollHudVisible = false
                            },
                            showFontControls = false,
                            testTagPrefix = "quran_reader_autoscroll_hud"
                        )
                    }

                    IconButton(
                        onClick = {
                            if (!autoScrollHudVisible) {
                                autoScrollHudVisible = true
                                autoScrollEnabled = true
                            } else {
                                autoScrollEnabled = !autoScrollEnabled
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_quick_autoscroll_btn")
                    ) {
                        Icon(
                            imageVector = if (autoScrollEnabled) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (autoScrollEnabled) "Pause auto-scroll" else "Start auto-scroll",
                            tint = if (autoScrollEnabled) colors.doneAccent else colors.bodyText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            }
        }

        // Fullscreen Auto-Scroll HUD or unobtrusive page indicator when controls are hidden
        AnimatedVisibility(
            visible = controlsHidden && currentPage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 10.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (autoScrollHudVisible) {
                    val effectiveFontSp = (baseMushafFontSp * pinchZoomScale).coerceIn(16f, 32f).toInt()
                    com.example.ui.components.QuranAutoScrollHud(
                        isRunning = autoScrollEnabled,
                        speed = autoScrollSpeed,
                        fontSizeSp = effectiveFontSp,
                        onToggleRunning = { autoScrollEnabled = !autoScrollEnabled },
                        onStepSpeed = { delta ->
                            autoScrollSpeed = (autoScrollSpeed + delta).coerceIn(0.5f, 3.0f)
                        },
                        onStepFontSize = stepMushafFontSize,
                        onDismiss = {
                            autoScrollEnabled = false
                            autoScrollHudVisible = false
                        },
                        showFontControls = true,
                        testTagPrefix = "quran_reader_fs_autoscroll_hud"
                    )
                }
                currentPage?.let { page ->
                    Surface(
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, colors.glassBorder)
                    ) {
                        Text(
                            text = "${strings.quranPagePrefix} ${formatDigits(page.pageNumber, lang)}, ${strings.quranParaPrefix} ${formatDigits(page.juzNumber, lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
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
                val sheetContext = LocalContext.current
                val sheetAudioState by QuranAudioPlayer.state.collectAsStateWithLifecycle()
                val sheetAudioKey = "${activeVerse.surahNumber}:${activeVerse.ayahNumber}"
                val isSheetPlaying = sheetAudioState.activeKey == sheetAudioKey && sheetAudioState.isPlaying
                val isSheetPreparing = sheetAudioState.activeKey == sheetAudioKey && sheetAudioState.isPreparing
                DisposableEffect(Unit) {
                    onDispose { QuranAudioPlayer.stop() }
                }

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
                            text = "${strings.quranParaPrefix} ${formatDigits(activeVerse.juzNumber, quranLang)}, ${strings.ayahLabel} ${formatDigits(activeVerse.surahNumber, quranLang)}:${formatDigits(activeVerse.ayahNumber, quranLang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                QuranAudioPlayer.togglePlayAyah(
                                    context = sheetContext,
                                    surahId = activeVerse.surahNumber,
                                    ayahNumber = activeVerse.ayahNumber,
                                    qariId = settings.selectedQariId,
                                    useStandardHafsNumbering = true
                                )
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sheet_play_ayah_btn")
                        ) {
                            if (isSheetPreparing) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (isSheetPlaying) Icons.Filled.StopCircle else Icons.Filled.PlayArrow,
                                    contentDescription = "Listen Ayah",
                                    tint = if (isSheetPlaying) colors.doneAccent else colors.primaryAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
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
                            fontSizeSp = settings.quranArabicFontSizeSp.coerceIn(18f, 32f),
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
                                    lineHeight = (settings.bodyFontSizeSp * 1.62f).sp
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

                        HorizontalDivider(
                            color = colors.glassBorder.copy(alpha = 0.55f),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )

                        // Strict language-matched Tafsir affordance + Copy/Share buttons:
                        // Bangla -> Para 1..26 opens Bangla Tafsir; Para 27..30 shows Coming Soon
                        // Urdu -> Opens Urdu Tafsir
                        val context = LocalContext.current
                        val shareFormattedText = remember(surahName, activeVerse, res, quranLang, strings) {
                            buildString {
                                append(surahName)
                                append(", ")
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
        val tafsirLang = settings.tafsirLanguage
        val activeVerseIdx = remember(verses, tafsirReq.surahNumber, tafsirReq.ayahNumber) {
            val ayahNum = tafsirReq.ayahNumber ?: -1
            verses.indexOfFirst { it.surahNumber == tafsirReq.surahNumber && it.ayahNumber == ayahNum }
        }
        val canPrev = activeVerseIdx > 0
        val canNext = activeVerseIdx in 0 until verses.lastIndex

        fun navigateRelativeAyah(delta: Int) {
            val nextIdx = (activeVerseIdx + delta).coerceIn(0, verses.lastIndex)
            val targetVerse = verses.getOrNull(nextIdx) ?: return
            coroutineScope.launch {
                val res = onLookupTapTranslation(targetVerse, settings.quranLanguage)
                val entry = res.tafsir
                if (entry?.resolveForDisplay(tafsirLang) != null) {
                    tappedVerse = targetVerse
                    tapTranslationResult = res
                    activeTafsirRequest = TafsirSheetRequest(
                        surahNumber = targetVerse.surahNumber,
                        ayahNumber = if (entry.fromAyah > 0) targetVerse.ayahNumber else null,
                        arabicAyahText = res.arabicText.ifBlank { targetVerse.textIndoPak },
                        ayahEntry = entry
                    )
                }
            }
        }

        QuranTafsirModalSheet(
            request = tafsirReq,
            chapter = chapterMap[tafsirReq.surahNumber],
            useStandardHafsNumbering = true,
            canPrevAyah = canPrev,
            canNextAyah = canNext,
            onPrevAyah = { navigateRelativeAyah(-1) },
            onNextAyah = { navigateRelativeAyah(1) },
            onSelectTafsirLanguage = onSetTafsirLanguage,
            onAskAiAboutAyah = { prompt ->
                activeTafsirRequest = null
                tappedVerse = null
                onAskAiAboutAyah(prompt)
            },
            onDismiss = { activeTafsirRequest = null }
        )
    }

    if (showReadingSettingsSheet) {
        val settingsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showReadingSettingsSheet = false },
            sheetState = settingsSheetState,
            containerColor = colors.glassSurfaceStrong,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            modifier = Modifier.testTag("quran_reading_settings_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = strings.quranReadingModeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        QuranReadingMode.PAGE_SLIDE to strings.quranReadingModeSlide,
                        QuranReadingMode.VERTICAL_SCROLL to strings.quranReadingModeScroll,
                        QuranReadingMode.SURAH_CONTINUOUS to strings.quranReadingModeContinuous
                    ).forEach { (modeOption, label) ->
                        val selected = readingMode == modeOption
                        GlassPillButton(
                            onClick = { onSetReadingMode(modeOption) },
                            selected = selected,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quran_mode_option_${modeOption.key}"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) colors.primaryAccent else colors.bodyText,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Arabic Font Size + Pinch Zoom Reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.arabicSizeLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold
                        )
                        val effectiveSp = (baseMushafFontSp * pinchZoomScale).coerceIn(16f, 32f).toInt()
                        Text(
                            text = "${formatDigits(effectiveSp, lang)} sp",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (pinchZoomScale != 1f || abs(settings.quranArabicFontSizeSp - 20f) >= 0.5f) {
                            GlassPillButton(
                                onClick = {
                                    pinchZoomScale = 1f
                                    onSetArabicSize(20f)
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("quran_sheet_font_reset")
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "ডিফল্ট"
                                        AppLanguage.URDU -> "ڈیفالٹ"
                                        AppLanguage.ENGLISH -> "Default"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(
                            onClick = { stepMushafFontSize(-2f) },
                            modifier = Modifier.testTag("quran_sheet_font_dec")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextDecrease,
                                contentDescription = strings.decreaseFontDesc,
                                tint = colors.bodyText
                            )
                        }
                        IconButton(
                            onClick = { stepMushafFontSize(2f) },
                            modifier = Modifier.testTag("quran_sheet_font_inc")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextIncrease,
                                contentDescription = strings.increaseFontDesc,
                                tint = colors.primaryAccent
                            )
                        }
                    }
                }

                // Pinch-to-Zoom Switch (Locked by default to prevent accidental palm/touch resize)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "পিঞ্চ জুম (২ আঙুলে)"
                                    AppLanguage.URDU -> "پنچ زوم (دو انگلیوں سے)"
                                    AppLanguage.ENGLISH -> "Pinch to Zoom"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "বন্ধ থাকলে হাত লাগলে লেখা বড় বা ছোট হবে না"
                                    AppLanguage.URDU -> "بند رکھنے سے معمولی چھونے سے خط بڑا چھوٹا نہیں ہوگا"
                                    AppLanguage.ENGLISH -> "Keep off to avoid accidental touch resizing"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                        Switch(
                            checked = pinchZoomEnabled,
                            onCheckedChange = { enabled ->
                                onTogglePinchZoom(enabled)
                                if (!enabled) pinchZoomScale = 1f
                            },
                            modifier = Modifier.testTag("quran_sheet_pinch_zoom_switch")
                        )
                    }
                }

                // Tap-to-Translate Switch
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        ) {
                            Text(
                                text = strings.tapToTranslateToggle,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Switch(
                            checked = tapToTranslateEnabled,
                            onCheckedChange = onToggleTapToTranslate,
                            modifier = Modifier.testTag("quran_sheet_tap_translate_switch")
                        )
                    }
                }

                // Independent Quran Translation Language
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "কুরআনের অনুবাদের ভাষা"
                            AppLanguage.URDU -> "قرآن ترجمہ کی زبان"
                            AppLanguage.ENGLISH -> "Quran Translation Language"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { option ->
                            val selected = settings.quranLanguage == option
                            GlassPillButton(
                                onClick = { onSetQuranLanguage(option) },
                                selected = selected,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quran_sheet_tr_lang_${option.code}"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = option.nativeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.primaryAccent else colors.bodyText,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Independent Tafsir Language
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "তাফসীরের ভাষা"
                            AppLanguage.URDU -> "تفسیر کی زبان"
                            AppLanguage.ENGLISH -> "Tafsir Language"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { option ->
                            val selected = settings.tafsirLanguage == option
                            GlassPillButton(
                                onClick = { onSetTafsirLanguage(option) },
                                selected = selected,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quran_sheet_tafsir_lang_${option.code}"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = option.nativeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.primaryAccent else colors.bodyText,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 1-Tap Paper Tone Comfort Switcher
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "পড়ার পেপার টোন"
                            AppLanguage.URDU -> "مطالعہ پیپر ٹون"
                            AppLanguage.ENGLISH -> "Paper Tone"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            com.example.data.model.EyeComfortMode.OFF to (if (lang == AppLanguage.ENGLISH) "Classic" else if (lang == AppLanguage.URDU) "کلاسک" else "সাধারণ"),
                            com.example.data.model.EyeComfortMode.WARM_SEPIA to (if (lang == AppLanguage.ENGLISH) "Cream" else if (lang == AppLanguage.URDU) "سیپیا" else "সেপিয়া"),
                            com.example.data.model.EyeComfortMode.OLED_GLASS to "OLED"
                        ).forEach { (tone, label) ->
                            val selected = settings.eyeComfortMode == tone
                            GlassPillButton(
                                onClick = { onSetEyeComfortMode(tone) },
                                selected = selected,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quran_sheet_paper_${tone.key}"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.primaryAccent else colors.bodyText,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Compact Qari (Reciter) 1-line selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "ক্বারী (তিলাওয়াত)"
                            AppLanguage.URDU -> "قاری (تلاوت)"
                            AppLanguage.ENGLISH -> "Reciter (Qari)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IslamicContentBank.QARI_OPTIONS.forEach { qari ->
                            val selected = settings.selectedQariId == qari.id
                            val shortName = when (qari.id) {
                                "ar.alafasy" -> when (lang) {
                                    AppLanguage.BANGLA -> "আফাসী"
                                    AppLanguage.URDU -> "عفاسی"
                                    AppLanguage.ENGLISH -> "Alafasy"
                                }
                                "ar.husary" -> when (lang) {
                                    AppLanguage.BANGLA -> "হুসারী"
                                    AppLanguage.URDU -> "حصری"
                                    AppLanguage.ENGLISH -> "Husary"
                                }
                                else -> when (lang) {
                                    AppLanguage.BANGLA -> "সুদাইস"
                                    AppLanguage.URDU -> "سدیس"
                                    AppLanguage.ENGLISH -> "Sudais"
                                }
                            }
                            GlassPillButton(
                                onClick = { onSetSelectedQariId(qari.id) },
                                selected = selected,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quran_sheet_qari_${qari.id}"),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = shortName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.primaryAccent else colors.bodyText,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Auto-Scroll Toggle & Speed Selector (available across all reading modes)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "অটো-স্ক্রল / অটো-পৃষ্ঠা (স্বয়ংক্রিয় পড়া)"
                                AppLanguage.URDU -> "آٹو اسکرول / خودکار مطالعہ"
                                AppLanguage.ENGLISH -> "Auto-Scroll / Auto-Advance"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Switch(
                            checked = autoScrollEnabled,
                            onCheckedChange = { enabled ->
                                autoScrollEnabled = enabled
                                if (enabled) autoScrollHudVisible = true
                            },
                            modifier = Modifier.testTag("quran_sheet_autoscroll_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            0.6f to (if (lang == AppLanguage.ENGLISH) "Slow" else if (lang == AppLanguage.URDU) "آہستہ" else "ধীর"),
                            1.0f to (if (lang == AppLanguage.ENGLISH) "Medium" else if (lang == AppLanguage.URDU) "درمیانہ" else "মাঝারি"),
                            1.6f to (if (lang == AppLanguage.ENGLISH) "Fast" else if (lang == AppLanguage.URDU) "تیز" else "দ্রুত")
                        ).forEach { (spd, label) ->
                            val selected = kotlin.math.abs(autoScrollSpeed - spd) < 0.1f
                            GlassPillButton(
                                onClick = {
                                    autoScrollSpeed = spd
                                    autoScrollEnabled = true
                                    autoScrollHudVisible = true
                                },
                                selected = selected,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quran_autoscroll_speed_${spd}"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.primaryAccent else colors.bodyText,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Ayah Jump Slider inside Surah mode
                if (request.mode == "surah" && verses.size > 1) {
                    val minAyah = verses.first().ayahNumber
                    val maxAyah = verses.last().ayahNumber
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "আয়াতে যান: ${formatDigits(ayahSliderValue.toInt(), lang)} / ${formatDigits(maxAyah, lang)}"
                                    AppLanguage.URDU -> "آیت پر جائیں: ${formatDigits(ayahSliderValue.toInt(), lang)} / ${formatDigits(maxAyah, lang)}"
                                    AppLanguage.ENGLISH -> "Jump to Ayah: ${ayahSliderValue.toInt()} / $maxAyah"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = {
                                    val targetAyah = ayahSliderValue.toInt().coerceIn(minAyah, maxAyah)
                                    val targetVerse = verses.firstOrNull { it.ayahNumber >= targetAyah }
                                    val targetPageIdx = if (targetVerse != null) {
                                        pages.indexOfFirst { it.pageNumber == targetVerse.pageNumber }
                                    } else -1
                                    showReadingSettingsSheet = false
                                    if (targetPageIdx >= 0) {
                                        coroutineScope.launch {
                                            when (readingMode) {
                                                QuranReadingMode.PAGE_SLIDE -> pagerState.animateScrollToPage(targetPageIdx)
                                                QuranReadingMode.VERTICAL_SCROLL -> listState.animateScrollToItem(targetPageIdx)
                                                QuranReadingMode.SURAH_CONTINUOUS -> continuousListState.animateScrollToItem(0)
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("quran_ayah_jump_go_btn")
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "যান"
                                        AppLanguage.URDU -> "جائیں"
                                        AppLanguage.ENGLISH -> "Go"
                                    },
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Slider(
                            value = ayahSliderValue.coerceIn(minAyah.toFloat(), maxAyah.toFloat()),
                            onValueChange = { ayahSliderValue = it },
                            valueRange = minAyah.toFloat()..maxAyah.toFloat(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_ayah_jump_slider")
                        )
                    }
                }

                // Quick actions: Translation View & Go to Page
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassPillButton(
                        onClick = {
                            showReadingSettingsSheet = false
                            onOpenTranslationMode()
                        },
                        selected = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_open_translation_reader"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = " ${strings.quranTabTranslation}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    GlassPillButton(
                        onClick = {
                            showReadingSettingsSheet = false
                            showGoToPageDialog = true
                        },
                        selected = false,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_sheet_go_to_page_btn"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = colors.titleText,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = " ${strings.quranGoToPageTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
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
                    fontSizeSp = settings.quranArabicFontSizeSp.coerceIn(18f, 30f),
                    lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                    textColor = colors.titleText,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

