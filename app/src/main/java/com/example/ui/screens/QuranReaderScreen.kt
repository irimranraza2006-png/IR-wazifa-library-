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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranLastRead
import com.example.data.model.QuranReaderRequest
import com.example.data.model.QuranTapTranslationResult
import com.example.data.model.QuranVerse
import com.example.i18n.formatDigits
import com.example.ui.components.ArabicAyahWithCircleMarker
import com.example.ui.components.IslamicRichText
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranAyahMedallion
import com.example.ui.components.QuranTafsirModalSheet
import com.example.ui.components.TafsirSheetRequest
import com.example.ui.components.formatSurahLabelWithoutTransliteration
import com.example.ui.components.toArabicIndicDigits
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    request: QuranReaderRequest,
    chapters: List<QuranChapter>,
    bookmarks: List<QuranBookmark>,
    onLoadVerses: suspend (QuranReaderRequest) -> List<QuranVerse>,
    onLookupTapTranslation: suspend (QuranVerse, AppLanguage) -> QuranTapTranslationResult,
    onOpenTranslationMode: () -> Unit,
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
    val tapToTranslateEnabled = settings.tapToTranslateQuran

    var verses by remember(request) { mutableStateOf<List<QuranVerse>>(emptyList()) }
    var isLoading by remember(request) { mutableStateOf(true) }
    var controlsHidden by remember { mutableStateOf(false) }

    // Optional Tap-to-Translate Bottom Sheet State (active only when settings.tapToTranslateQuran is ON)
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

    LaunchedEffect(tappedVerse, lang) {
        val target = tappedVerse
        if (target != null) {
            isTapTranslationLoading = true
            tapTranslationResult = onLookupTapTranslation(target, lang)
            isTapTranslationLoading = false
        } else {
            tapTranslationResult = null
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
                val offset = if (tapToTranslateEnabled) 1 else 0
                listState.scrollToItem(idx + offset)
            }
        }
    }

    // Track current visible page and auto-save Last Read position
    val currentPage by remember(pages, tapToTranslateEnabled) {
        derivedStateOf {
            val offset = if (tapToTranslateEnabled) 1 else 0
            val pageIdx = (listState.firstVisibleItemIndex - offset).coerceAtLeast(0)
            pages.getOrNull(pageIdx) ?: pages.firstOrNull()
        }
    }

    LaunchedEffect(pages, tapToTranslateEnabled) {
        if (pages.isEmpty()) return@LaunchedEffect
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
        } else {
            val listModifier = if (tapToTranslateEnabled) {
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            } else {
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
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
                    start = 12.dp,
                    end = 12.dp,
                    top = if (controlsHidden) 38.dp else 102.dp,
                    bottom = 44.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (tapToTranslateEnabled) {
                    item(key = "tap_to_translate_hint") {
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
                }

                items(pages, key = { "mushaf_page_${it.pageNumber}" }) { pageGroup ->
                    FifteenLineMushafPageCard(
                        pageGroup = pageGroup,
                        chapterMap = chapterMap,
                        tapToTranslateEnabled = tapToTranslateEnabled,
                        onTapVerse = { verse -> tappedVerse = verse }
                    )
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
                        IslamicRichText(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText,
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
                        onClick = onOpenTranslationMode,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("quran_open_translation_reader")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = strings.quranTabTranslation,
                            tint = colors.primaryAccent,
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

    // Optional Tap-to-Translate Bottom Sheet
    tappedVerse?.let { activeVerse ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val tappedChapter = chapterMap[activeVerse.surahNumber]
        val surahName = formatSurahLabelWithoutTransliteration(
            chapter = tappedChapter,
            lang = lang,
            formattedNumber = formatDigits(activeVerse.surahNumber, lang)
        )
        val isRtlLang = lang == AppLanguage.URDU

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
                // Header Row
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
                            text = "${strings.quranParaPrefix} ${formatDigits(activeVerse.juzNumber, lang)} • ${strings.ayahLabel} [${formatDigits(activeVerse.surahNumber, lang)}:${formatDigits(activeVerse.ayahNumber, lang)}]",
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

                // Arabic Ayah with Circular Quranic Ayah Medallion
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

                        val tafsirEntry = res.tafsir
                        val hasTafsir = remember(tafsirEntry, lang) {
                            tafsirEntry?.resolveForDisplay(lang) != null
                        }
                        if (hasTafsir && tafsirEntry != null) {
                            val tafsirBtnLabel = remember(tafsirEntry, lang, strings) {
                                if (tafsirEntry.fromAyah <= 0) {
                                    strings.quranSurahTafsirIntroBtn
                                } else if (tafsirEntry.isGrouped) {
                                    val f = formatDigits(tafsirEntry.fromAyah, lang)
                                    val t = formatDigits(tafsirEntry.toAyah, lang)
                                    "${strings.quranReadTafsirBtn} ($f–$t)"
                                } else {
                                    strings.quranReadTafsirBtn
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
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
}

@Composable
private fun FifteenLineMushafPageCard(
    pageGroup: QuranPageGroup,
    chapterMap: Map<Int, QuranChapter>,
    tapToTranslateEnabled: Boolean,
    onTapVerse: (QuranVerse) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language

    val segments = remember(pageGroup) { splitPageIntoSurahSegments(pageGroup.verses) }
    val firstVerseSurah = pageGroup.verses.firstOrNull()?.surahNumber
    val firstChapter = firstVerseSurah?.let { chapterMap[it] }
    val firstSurahName = if (firstVerseSurah != null) {
        formatSurahLabelWithoutTransliteration(
            chapter = firstChapter,
            lang = lang,
            formattedNumber = formatDigits(firstVerseSurah, lang)
        )
    } else ""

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
                IslamicRichText(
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

                val medallionSizeSp = (settings.arabicFontSizeSp * 1.15f).coerceIn(22f, 42f)
                val medallionInlineContent = remember(
                    segment.verses,
                    medallionSizeSp,
                    colors.primaryAccent,
                    fonts.arabic
                ) {
                    segment.verses.associate { v ->
                        val digits = toArabicIndicDigits(v.ayahNumber)
                        "medallion_${v.verseKey}" to InlineTextContent(
                            placeholder = Placeholder(
                                width = medallionSizeSp.sp,
                                height = medallionSizeSp.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                            )
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                QuranAyahMedallion(
                                    numberText = digits,
                                    size = (medallionSizeSp * 0.94f).dp,
                                    ringColor = colors.primaryAccent,
                                    fillColor = colors.primaryAccent.copy(alpha = 0.12f),
                                    textColor = colors.primaryAccent,
                                    fontFamily = fonts.arabic
                                )
                            }
                        }
                    }
                }

                val flowingText = remember(
                    segment.verses,
                    colors.primaryAccent,
                    colors.titleText,
                    tapToTranslateEnabled
                ) {
                    buildAnnotatedString {
                        segment.verses.forEachIndexed { idx, v ->
                            if (tapToTranslateEnabled) {
                                withLink(
                                    LinkAnnotation.Clickable(
                                        tag = v.verseKey,
                                        styles = TextLinkStyles(
                                            style = SpanStyle(color = colors.titleText),
                                            pressedStyle = SpanStyle(
                                                color = colors.primaryAccent,
                                                background = colors.primaryAccent.copy(alpha = 0.14f)
                                            )
                                        ),
                                        linkInteractionListener = { onTapVerse(v) }
                                    )
                                ) {
                                    append(v.textIndoPak.trim())
                                    append(" ")
                                    appendInlineContent("medallion_${v.verseKey}", "۝")
                                }
                            } else {
                                withStyle(SpanStyle(color = colors.titleText)) {
                                    append(v.textIndoPak.trim())
                                }
                                append(" ")
                                appendInlineContent("medallion_${v.verseKey}", "۝")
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
                        inlineContent = medallionInlineContent,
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
            IslamicRichText(
                text = formatSurahLabelWithoutTransliteration(
                    chapter = chapter,
                    lang = lang,
                    formattedNumber = formatDigits(chapter.id, lang)
                ),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.titleText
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
