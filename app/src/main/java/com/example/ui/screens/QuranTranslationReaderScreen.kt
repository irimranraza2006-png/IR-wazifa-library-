package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranJuzMeta
import com.example.data.model.QuranLastRead
import com.example.data.model.QuranParaTranslationBundle
import com.example.data.model.QuranReaderRequest
import com.example.data.model.QuranTranslatedAyah
import com.example.data.model.QuranTranslationSurahMeta
import com.example.i18n.formatDigits
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import com.example.ui.components.ArabicAyahWithCircleMarker
import com.example.ui.components.GlassPillButton
import com.example.ui.components.IslamicRichText
import com.example.ui.components.IslamicShareCardDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranTafsirModalSheet
import com.example.ui.components.ShareCardPayload
import com.example.ui.components.StructuredProseView
import com.example.ui.components.SurahQueueBanner
import com.example.ui.components.TafsirSheetRequest
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.formatSurahLabelWithoutTransliteration
import com.example.ui.components.shareTextChooser
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.util.QuranAudioPlayer
import com.example.util.QuranVolumeKeyBridge
import com.example.util.VolumeKeyDirection

private sealed interface TranslationListRow {
    val stableKey: String

    data class SurahIntro(
        val meta: QuranTranslationSurahMeta,
        val chapter: QuranChapter?
    ) : TranslationListRow {
        override val stableKey: String = "surah_intro_${meta.surahNumber}"
    }

    data class AyahRow(
        val ayah: QuranTranslatedAyah
    ) : TranslationListRow {
        override val stableKey: String = "ayah_${ayah.key}"
    }

    data class MushafArabicBlock(
        val surahNumber: Int,
        val ayahs: List<QuranTranslatedAyah>
    ) : TranslationListRow {
        override val stableKey: String = "mushaf_block_$surahNumber"
    }

    data class PartialFooter(
        val surahNumber: Int,
        val loadedFrom: Int,
        val loadedTo: Int,
        val totalAyahs: Int
    ) : TranslationListRow {
        override val stableKey: String = "partial_footer_$surahNumber"
    }
}

@Composable
fun QuranTranslationReaderScreen(
    request: QuranReaderRequest,
    chapters: List<QuranChapter>,
    juzList: List<QuranJuzMeta>,
    bookmarks: List<QuranBookmark>,
    onLoadBundle: suspend (QuranReaderRequest) -> QuranParaTranslationBundle?,
    onSaveLastRead: (QuranLastRead) -> Unit,
    onToggleBookmark: (QuranBookmark) -> Unit,
    onNavigateTarget: (mode: String, targetId: Int) -> Unit,
    onStepArabicSize: (Float) -> Unit,
    onSetQuranLanguage: (AppLanguage) -> Unit = {},
    onSetTafsirLanguage: (AppLanguage) -> Unit = {},
    onSetSelectedQariId: (String) -> Unit = {},
    onAskAiAboutAyah: (String) -> Unit = {},
    onSaveSocialHandle: (String) -> Unit = {},
    onJumpQueueIndex: (Int) -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language

    var bundle by remember(request) { mutableStateOf<QuranParaTranslationBundle?>(null) }
    var isLoading by remember(request) { mutableStateOf(true) }
    var controlsHidden by remember { mutableStateOf(false) }
    var showTranslationAndTafsir by remember(request) { mutableStateOf(true) }
    var activeTafsirRequest by remember { mutableStateOf<TafsirSheetRequest?>(null) }
    var shareCardPayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var showQariMenu by remember { mutableStateOf(false) }
    var autoScrollEnabled by remember { mutableStateOf(false) }
    var autoScrollHudVisible by remember { mutableStateOf(false) }
    var autoScrollSpeed by remember { mutableFloatStateOf(1.0f) }
    val coroutineScope = rememberCoroutineScope()

    val context = LocalContext.current
    val audioState by QuranAudioPlayer.state.collectAsStateWithLifecycle()
    LaunchedEffect(audioState.errorMessage) {
        val err = audioState.errorMessage
        if (!err.isNullOrBlank()) {
            android.widget.Toast.makeText(context, err, android.widget.Toast.LENGTH_SHORT).show()
            QuranAudioPlayer.clearError()
        }
    }
    DisposableEffect(Unit) {
        onDispose { QuranAudioPlayer.stop() }
    }

    BackHandler {
        when {
            shareCardPayload != null -> shareCardPayload = null
            activeTafsirRequest != null -> activeTafsirRequest = null
            controlsHidden -> controlsHidden = false
            else -> onClose()
        }
    }

    LaunchedEffect(request) {
        isLoading = true
        bundle = onLoadBundle(request)
        isLoading = false
    }

    val chapterMap = remember(chapters) { chapters.associateBy { it.id } }
    val juzMap = remember(juzList) { juzList.associateBy { it.juz } }

    val headerTitle = remember(request, chapterMap, juzMap, lang) {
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
            val arName = juzMap[request.targetId]?.arabicName.orEmpty()
            if (arName.isNotBlank()) {
                "${strings.quranParaPrefix} ${formatDigits(request.targetId, lang)} ($arName)"
            } else {
                "${strings.quranParaPrefix} ${formatDigits(request.targetId, lang)}"
            }
        }
    }

    val listRows = remember(bundle, chapterMap, request, showTranslationAndTafsir) {
        val b = bundle ?: return@remember emptyList<TranslationListRow>()
        val metaBySurah = b.surahs.associateBy { it.surahNumber }
        val grouped = linkedMapOf<Int, MutableList<QuranTranslatedAyah>>()
        for (ayah in b.ayahs) {
            grouped.getOrPut(ayah.surahNumber) { mutableListOf() }.add(ayah)
        }
        val rows = mutableListOf<TranslationListRow>()
        for ((surahNum, surahAyahs) in grouped) {
            val meta = metaBySurah[surahNum]
            if (meta != null) {
                rows.add(TranslationListRow.SurahIntro(meta = meta, chapter = chapterMap[surahNum]))
            }
            if (!showTranslationAndTafsir) {
                rows.add(TranslationListRow.MushafArabicBlock(surahNumber = surahNum, ayahs = surahAyahs))
            } else {
                for (ayah in surahAyahs) {
                    rows.add(TranslationListRow.AyahRow(ayah = ayah))
                }
            }
        }
        if (request.mode == "surah") {
            val chapter = chapterMap[request.targetId]
            if (chapter != null && b.ayahs.isNotEmpty() && b.ayahs.size < chapter.ayahCount) {
                rows.add(
                    TranslationListRow.PartialFooter(
                        surahNumber = chapter.id,
                        loadedFrom = b.ayahs.minOf { it.ayahNumber },
                        loadedTo = b.ayahs.maxOf { it.ayahNumber },
                        totalAyahs = chapter.ayahCount
                    )
                )
            }
        }
        rows
    }

    val audioQueueItems = remember(bundle) {
        bundle?.ayahs?.map { it.surahNumber to it.ayahNumber }.orEmpty()
    }
    val audioQueueTag = remember(request.mode, request.targetId) {
        "tr_queue_${request.mode}_${request.targetId}"
    }
    val isQueueActive = audioState.isQueueMode &&
        audioState.queueTag == audioQueueTag &&
        (audioState.isPlaying || audioState.isPreparing)

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_translation_reader_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primaryAccent)
                }
            }

            bundle == null || listRows.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp),
                        cornerRadius = 24.dp,
                        strongSurface = true,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = strings.quranComingSoonFull,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = strings.quranComingSoonDialogBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.bodyText,
                                textAlign = TextAlign.Center
                            )
                            GlassPillButton(
                                onClick = onClose,
                                selected = true,
                                modifier = Modifier.testTag("quran_tr_coming_soon_back_btn")
                            ) {
                                Text(
                                    text = strings.backDesc,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                val activeBundle = bundle!!
                val listState = rememberLazyListState()
                val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }

                val volumeBridgeActive = !audioState.isPlaying &&
                    !audioState.isPreparing &&
                    activeTafsirRequest == null &&
                    shareCardPayload == null

                DisposableEffect(volumeBridgeActive) {
                    if (volumeBridgeActive) {
                        QuranVolumeKeyBridge.acquire()
                        onDispose { QuranVolumeKeyBridge.release() }
                    } else {
                        onDispose { }
                    }
                }

                LaunchedEffect(volumeBridgeActive) {
                    if (!volumeBridgeActive) return@LaunchedEffect
                    QuranVolumeKeyBridge.events.collect { dir ->
                        val viewport = listState.layoutInfo.viewportSize.height.takeIf { it > 0 } ?: 1050
                        val delta = (viewport * 0.72f) * if (dir == VolumeKeyDirection.DOWN) 1f else -1f
                        listState.animateScrollBy(delta)
                    }
                }

                LaunchedEffect(autoScrollEnabled, autoScrollSpeed, listRows.size) {
                    if (!autoScrollEnabled || listRows.isEmpty()) return@LaunchedEffect
                    var lastNanos = 0L
                    while (autoScrollEnabled) {
                        withFrameNanos { frameNanos ->
                            if (lastNanos != 0L) {
                                val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.06f)
                                val deltaPx = dtSec * 44f * autoScrollSpeed
                                coroutineScope.launch {
                                    if (listState.canScrollForward) {
                                        listState.scrollBy(deltaPx)
                                    } else {
                                        autoScrollEnabled = false
                                    }
                                }
                            }
                            lastNanos = frameNanos
                        }
                    }
                }

                LaunchedEffect(listRows, request.initialSurah, request.initialAyah) {
                    val targetAyah = request.initialAyah
                    if (targetAyah != null && listRows.isNotEmpty()) {
                        val targetSurah = request.initialSurah ?: request.targetId
                        val targetIdx = listRows.indexOfFirst { row ->
                            row is TranslationListRow.AyahRow &&
                                row.ayah.surahNumber == targetSurah &&
                                row.ayah.ayahNumber == targetAyah
                        }
                        if (targetIdx >= 0) {
                            listState.scrollToItem(targetIdx)
                        }
                    }
                }

                // Auto-save last read position in Translation mode as the user reads
                LaunchedEffect(listState, listRows, activeBundle.para, request.mode, request.targetId) {
                    if (listRows.isEmpty()) return@LaunchedEffect
                    snapshotFlow { listState.firstVisibleItemIndex }
                        .distinctUntilChanged()
                        .collect { firstIdx ->
                            delay(650L)
                            val anchorAyah = listRows
                                .drop(firstIdx.coerceAtLeast(0))
                                .filterIsInstance<TranslationListRow.AyahRow>()
                                .firstOrNull()?.ayah
                                ?: listRows.filterIsInstance<TranslationListRow.AyahRow>().firstOrNull()?.ayah
                            if (anchorAyah != null) {
                                onSaveLastRead(
                                    QuranLastRead(
                                        mode = request.mode,
                                        targetId = request.targetId,
                                        surahNumber = anchorAyah.surahNumber,
                                        ayahNumber = anchorAyah.ayahNumber,
                                        pageNumber = 0,
                                        juzNumber = if (request.mode == "juz") request.targetId else activeBundle.para,
                                        withTranslation = true
                                    )
                                )
                            }
                        }
                }

                val maxTarget = if (request.mode == "surah") 114 else 30
                val hasPrev = request.targetId > 1
                val hasNext = request.targetId < maxTarget

                val statusTopPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = if (controlsHidden) statusTopPad + 20.dp else statusTopPad + 124.dp,
                        bottom = 36.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(listRows, key = { it.stableKey }) { row ->
                        when (row) {
                            is TranslationListRow.SurahIntro -> {
                                val bismKey = "${row.meta.surahNumber}:0"
                                val isBismPlaying = audioState.activeKey == bismKey && audioState.isPlaying
                                val isBismPreparing = audioState.activeKey == bismKey && audioState.isPreparing
                                SurahTranslationIntroCard(
                                    meta = row.meta,
                                    chapter = row.chapter,
                                    showTranslationAndTafsir = showTranslationAndTafsir,
                                    isPlayingBismillah = isBismPlaying,
                                    isPreparingBismillah = isBismPreparing,
                                    onToggleBismillahAudio = if (row.meta.surahNumber == 1) {
                                        {
                                            QuranAudioPlayer.togglePlayAyah(
                                                context = context,
                                                surahId = 1,
                                                ayahNumber = 0,
                                                qariId = settings.selectedQariId,
                                                useStandardHafsNumbering = false
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onReadSurahTafsirIntro = {
                                        row.meta.tafsirIntro?.let { intro ->
                                            activeTafsirRequest = TafsirSheetRequest(
                                                surahNumber = row.meta.surahNumber,
                                                ayahNumber = null,
                                                surahIntro = intro
                                            )
                                        }
                                    }
                                )
                            }

                            is TranslationListRow.AyahRow -> {
                                val bookmarkId = "tr_${row.ayah.surahNumber}_${row.ayah.ayahNumber}"
                                val isBookmarked = bookmarkId in bookmarkedIds
                                val ayahAudioKey = "${row.ayah.surahNumber}:${row.ayah.ayahNumber}"
                                val isThisPlaying = audioState.activeKey == ayahAudioKey && audioState.isPlaying
                                val isThisPreparing = audioState.activeKey == ayahAudioKey && audioState.isPreparing
                                TranslatedAyahCard(
                                    ayah = row.ayah,
                                    chapter = chapterMap[row.ayah.surahNumber],
                                    isBookmarked = isBookmarked,
                                    showTranslationAndTafsir = showTranslationAndTafsir,
                                    isPlayingAudio = isThisPlaying,
                                    isPreparingAudio = isThisPreparing,
                                    onToggleAudio = {
                                        QuranAudioPlayer.togglePlayAyah(
                                            context = context,
                                            surahId = row.ayah.surahNumber,
                                            ayahNumber = row.ayah.ayahNumber,
                                            qariId = settings.selectedQariId,
                                            useStandardHafsNumbering = false
                                        )
                                    },
                                    onShareGraphicCard = { payload -> shareCardPayload = payload },
                                    onToggleBookmark = {
                                        onToggleBookmark(
                                            QuranBookmark(
                                                id = bookmarkId,
                                                mode = request.mode,
                                                targetId = request.targetId,
                                                surahNumber = row.ayah.surahNumber,
                                                ayahNumber = row.ayah.ayahNumber,
                                                pageNumber = 0,
                                                juzNumber = if (request.mode == "juz") request.targetId else activeBundle.para,
                                                withTranslation = true
                                            )
                                        )
                                    },
                                    onReadTafsir = {
                                        row.ayah.tafsir?.let { entry ->
                                            activeTafsirRequest = TafsirSheetRequest(
                                                surahNumber = row.ayah.surahNumber,
                                                ayahNumber = row.ayah.ayahNumber,
                                                arabicAyahText = row.ayah.arabic,
                                                ayahEntry = entry
                                            )
                                        }
                                    }
                                )
                            }

                            is TranslationListRow.MushafArabicBlock -> {
                                if (com.example.ui.components.isHaizModeActive(settings)) {
                                    com.example.ui.components.HaizQuranAdabCard(
                                        lang = lang,
                                        compact = false,
                                        onDismissToAllowed = onClose,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                } else {
                                    val isFatiha = row.surahNumber == 1
                                    val density = LocalDensity.current
                                    val arFontSizeSp = (settings.quranArabicFontSizeSp + if (isFatiha) 2f else 1f).coerceIn(18f, 34f)
                                    val arLineHeightSp = arFontSizeSp * maxOf(settings.arabicLineHeightMultiplier, if (isFatiha) 2.15f else 2.08f)
                                    val medallionSizeSp = (arFontSizeSp * 1.36f).coerceIn(26f, 48f)
                                    val placeholderWidthSp = medallionSizeSp * 1.28f
                                    val medallionDp = remember(medallionSizeSp, density) {
                                        with(density) { (medallionSizeSp * 0.88f).sp.toDp() }
                                    }
                                    val ringColor = colors.primaryAccent
                                    val fillColor = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.09f)

                                    val inlineMarkers = remember(row.ayahs, medallionSizeSp, placeholderWidthSp, medallionDp, ringColor, fillColor) {
                                        buildMap<String, InlineTextContent> {
                                            row.ayahs.forEach { ayah ->
                                                val key = "tr_ayah_m_${row.surahNumber}_${ayah.ayahNumber}"
                                                put(
                                                    key,
                                                    InlineTextContent(
                                                        placeholder = Placeholder(
                                                            width = placeholderWidthSp.sp,
                                                            height = medallionSizeSp.sp,
                                                            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                                                        )
                                                    ) {
                                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                            com.example.ui.components.QuranAyahMedallion(
                                                                numberText = com.example.ui.components.toArabicIndicDigits(ayah.ayahNumber),
                                                                size = medallionDp,
                                                                ringColor = ringColor,
                                                                fillColor = fillColor,
                                                                textColor = ringColor
                                                            )
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    val annotatedArabic = remember(row.ayahs, row.surahNumber, settings.arabicFontKey) {
                                        buildAnnotatedString {
                                            row.ayahs.forEachIndexed { idx, ayah ->
                                                if (idx > 0) append("  ")
                                                val normalized = com.example.ui.components.normalizeQuranSukunForFont(
                                                    ayah.arabic.trim(),
                                                    settings.arabicFontKey
                                                )
                                                append(normalized)
                                                append("\u200F\u00A0")
                                                appendInlineContent("tr_ayah_m_${row.surahNumber}_${ayah.ayahNumber}", "۝")
                                                append("\u00A0\u200F")
                                            }
                                        }
                                    }

                                    if (isFatiha) {
                                        // Centered ornamental Mushaf frame for Surah Al-Fatiha
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillParentMaxHeight(0.68f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(26.dp),
                                                color = colors.arabicSurface,
                                                border = BorderStroke(1.6.dp, colors.primaryAccent.copy(alpha = 0.55f)),
                                                shadowElevation = 4.dp,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 4.dp, vertical = 12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(7.dp)
                                                        .border(
                                                            BorderStroke(0.9.dp, colors.primaryAccent.copy(alpha = 0.30f)),
                                                            RoundedCornerShape(20.dp)
                                                        )
                                                        .padding(horizontal = 18.dp, vertical = 22.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                                    ) {
                                                        // Top ornamental divider
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(0.75f),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.primaryAccent.copy(alpha = 0.45f))
                                                            Text(text = "۞", color = colors.primaryAccent, fontSize = 15.sp)
                                                            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.primaryAccent.copy(alpha = 0.45f))
                                                        }

                                                        SelectionContainer {
                                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                                Text(
                                                                    text = annotatedArabic,
                                                                    inlineContent = inlineMarkers,
                                                                    fontFamily = fonts.arabic,
                                                                    fontSize = arFontSizeSp.sp,
                                                                    lineHeight = arLineHeightSp.sp,
                                                                    color = colors.titleText,
                                                                    textAlign = TextAlign.Center,
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .testTag("quran_tr_mushaf_arabic_block_${row.surahNumber}")
                                                                )
                                                            }
                                                        }

                                                        // Bottom ornamental divider
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(0.75f),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.primaryAccent.copy(alpha = 0.45f))
                                                            Text(text = "۞", color = colors.primaryAccent, fontSize = 15.sp)
                                                            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.primaryAccent.copy(alpha = 0.45f))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        SelectionContainer {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = annotatedArabic,
                                                    inlineContent = inlineMarkers,
                                                    fontFamily = fonts.arabic,
                                                    fontSize = arFontSizeSp.sp,
                                                    lineHeight = arLineHeightSp.sp,
                                                    color = colors.titleText,
                                                    textAlign = TextAlign.Start,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                                        .testTag("quran_tr_mushaf_arabic_block_${row.surahNumber}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            is TranslationListRow.PartialFooter -> {
                                LiquidGlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quran_partial_surah_note"),
                                    cornerRadius = 18.dp,
                                    borderColor = colors.primaryAccent.copy(alpha = 0.40f),
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Info,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "${strings.quranPartialSurahNote} (${formatDigits(row.loadedFrom, lang)}–${formatDigits(row.loadedTo, lang)} / ${formatDigits(row.totalAyahs, lang)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.bodyText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Sequential Surah Queue Banner OR Prev/Next Para/Surah navigation
                    if (request.surahQueue.size > 1) {
                        item(key = "tr_surah_queue_bar") {
                            SurahQueueBanner(
                                request = request,
                                onJumpIndex = onJumpQueueIndex,
                                onFinish = onClose,
                                modifier = Modifier.navigationBarsPadding()
                            )
                        }
                    }
                    item(key = "tr_prev_next_nav") {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .testTag("quran_tr_prev_next_bar"),
                            cornerRadius = 20.dp,
                            strongSurface = true,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlassPillButton(
                                    onClick = { if (hasPrev) onNavigateTarget(request.mode, request.targetId - 1) },
                                    selected = false,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quran_tr_prev_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = null,
                                        tint = if (hasPrev) colors.primaryAccent else colors.mutedText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (request.mode == "surah") strings.quranPrevSurahBtn else strings.quranPrevParaBtn,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (hasPrev) colors.titleText else colors.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                GlassPillButton(
                                    onClick = { if (hasNext) onNavigateTarget(request.mode, request.targetId + 1) },
                                    selected = hasNext,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quran_tr_next_btn")
                                ) {
                                    Text(
                                        text = if (request.mode == "surah") strings.quranNextSurahBtn else strings.quranNextParaBtn,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (hasNext) colors.primaryAccent else colors.mutedText,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = if (hasNext) colors.primaryAccent else colors.mutedText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Collapsible Sticky Liquid Glass Top Bar + Clean Scrollable Action Strip
        AnimatedVisibility(
            visible = !controlsHidden,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.glassSurfaceStrong.copy(alpha = if (colors.isDark) 0.96f else 0.97f))
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 2.dp)
                        .widthIn(max = 720.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    shadowElevation = 2.dp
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
                                .size(48.dp)
                                .testTag("quran_tr_reader_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backDesc,
                                tint = colors.titleText,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp)
                        ) {
                            IslamicRichText(
                                text = headerTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.titleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Hifz Memorization Repeat Cycle Pill (1x / 3x / 5x / 7x)
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .padding(end = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                onClick = { QuranAudioPlayer.cycleRepeatTarget() },
                                shape = CircleShape,
                                color = if (audioState.repeatTarget > 1) colors.doneAccent.copy(alpha = 0.20f) else colors.glassSurface,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (audioState.repeatTarget > 1) colors.doneAccent else colors.glassBorder
                                ),
                                modifier = Modifier
                                    .heightIn(min = 34.dp)
                                    .testTag("quran_hifz_repeat_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Repeat,
                                        contentDescription = "Hifz Repeat",
                                        tint = if (audioState.repeatTarget > 1) colors.doneAccent else colors.mutedText,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${audioState.repeatTarget}x",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (audioState.repeatTarget > 1) colors.doneAccent else colors.titleText,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { onStepArabicSize(-2f) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quran_tr_font_dec_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextDecrease,
                                contentDescription = strings.arabicSizeLabel,
                                tint = colors.bodyText,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { onStepArabicSize(2f) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quran_tr_font_inc_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextIncrease,
                                contentDescription = strings.arabicSizeLabel,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { controlsHidden = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quran_tr_hide_bars_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fullscreen,
                                contentDescription = strings.hideBarsDesc,
                                tint = colors.bodyText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Clean Horizontally Scrollable Action & Language Strip (never wraps or collides!)
                Row(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showTranslationAndTafsir = !showTranslationAndTafsir },
                        shape = CircleShape,
                        color = if (showTranslationAndTafsir) colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f) else colors.glassSurface,
                        border = BorderStroke(
                            1.dp,
                            if (showTranslationAndTafsir) colors.primaryAccent else colors.glassBorder
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quran_tr_toggle_meaning_btn")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> if (showTranslationAndTafsir) "অর্থ: চালু" else "শুধু আরবি"
                                    AppLanguage.URDU -> if (showTranslationAndTafsir) "ترجمہ: آن" else "صرف عربی"
                                    AppLanguage.ENGLISH -> if (showTranslationAndTafsir) "Meaning: ON" else "Arabic"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (showTranslationAndTafsir) colors.primaryAccent else colors.bodyText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (audioQueueItems.isNotEmpty()) {
                        Surface(
                            onClick = {
                                QuranAudioPlayer.togglePlayQueue(
                                    context = context,
                                    queueTag = audioQueueTag,
                                    items = audioQueueItems,
                                    qariId = settings.selectedQariId,
                                    useStandardHafsNumbering = false
                                )
                            },
                            shape = CircleShape,
                            color = if (isQueueActive) colors.doneAccent.copy(alpha = if (colors.isDark) 0.28f else 0.16f) else colors.glassSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isQueueActive) colors.doneAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quran_tr_play_all_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isQueueActive) Icons.Filled.StopCircle else Icons.Filled.PlayArrow,
                                    contentDescription = if (isQueueActive) "Stop" else "Play",
                                    tint = if (isQueueActive) colors.doneAccent else colors.primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> if (isQueueActive) "বন্ধ" else "শুনুন"
                                        AppLanguage.URDU -> if (isQueueActive) "بند" else "سنیں"
                                        AppLanguage.ENGLISH -> if (isQueueActive) "Stop" else "Play"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isQueueActive) colors.doneAccent else colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Auto-Scroll Toggle Pill (distinct SwapVert icon & concise label)
                    Surface(
                        onClick = {
                            if (!autoScrollHudVisible) {
                                autoScrollHudVisible = true
                                autoScrollEnabled = true
                            } else {
                                autoScrollEnabled = !autoScrollEnabled
                            }
                        },
                        shape = CircleShape,
                        color = if (autoScrollEnabled) colors.doneAccent.copy(alpha = if (colors.isDark) 0.28f else 0.16f) else colors.glassSurface,
                        border = BorderStroke(
                            1.dp,
                            if (autoScrollEnabled) colors.doneAccent else colors.glassBorder
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quran_tr_autoscroll_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 11.dp)
                        ) {
                            Icon(
                                imageVector = if (autoScrollEnabled) Icons.Filled.Pause else Icons.Filled.SwapVert,
                                contentDescription = if (autoScrollEnabled) "Pause auto-scroll" else "Start auto-scroll",
                                tint = if (autoScrollEnabled) colors.doneAccent else colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> if (autoScrollEnabled) "থামান" else "স্ক্রল"
                                    AppLanguage.URDU -> if (autoScrollEnabled) "روکیں" else "اسکرول"
                                    AppLanguage.ENGLISH -> if (autoScrollEnabled) "Pause" else "Scroll"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (autoScrollEnabled) colors.doneAccent else colors.titleText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Compact Qari selector dropdown pill
                    val shortQariLabel = when (settings.selectedQariId) {
                        "ar.husary" -> when (lang) {
                            AppLanguage.BANGLA -> "হুসারী"
                            AppLanguage.URDU -> "حصری"
                            AppLanguage.ENGLISH -> "Husary"
                        }
                        "ar.sudais" -> when (lang) {
                            AppLanguage.BANGLA -> "সুদাইস"
                            AppLanguage.URDU -> "سدیس"
                            AppLanguage.ENGLISH -> "Sudais"
                        }
                        else -> when (lang) {
                            AppLanguage.BANGLA -> "আফাসী"
                            AppLanguage.URDU -> "عفاسی"
                            AppLanguage.ENGLISH -> "Alafasy"
                        }
                    }
                    Box {
                        Surface(
                            onClick = { showQariMenu = true },
                            shape = CircleShape,
                            color = colors.glassSurface,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quran_tr_qari_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 11.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RecordVoiceOver,
                                    contentDescription = when (lang) {
                                        AppLanguage.BANGLA -> "ক্বারী"
                                        AppLanguage.URDU -> "قاری"
                                        AppLanguage.ENGLISH -> "Qari"
                                    },
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = shortQariLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showQariMenu,
                            onDismissRequest = { showQariMenu = false }
                        ) {
                            IslamicContentBank.QARI_OPTIONS.forEach { qari ->
                                val selected = settings.selectedQariId == qari.id
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (lang == AppLanguage.ENGLISH) qari.nameEn else qari.nameBn,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selected) colors.primaryAccent else colors.titleText
                                        )
                                    },
                                    onClick = {
                                        showQariMenu = false
                                        onSetSelectedQariId(qari.id)
                                    },
                                    modifier = Modifier.testTag("quran_tr_qari_option_${qari.id}")
                                )
                            }
                        }
                    }

                    AppLanguage.entries.forEach { option ->
                        val isSelected = settings.quranLanguage == option
                        Surface(
                            onClick = {
                                showTranslationAndTafsir = true
                                onSetQuranLanguage(option)
                            },
                            shape = CircleShape,
                            color = if (isSelected && showTranslationAndTafsir) colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.18f) else colors.glassSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected && showTranslationAndTafsir) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quran_tr_lang_chip_${option.code}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = if (option == AppLanguage.ENGLISH) "EN" else option.nativeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected && showTranslationAndTafsir) colors.primaryAccent else colors.bodyText,
                                    fontWeight = if (isSelected && showTranslationAndTafsir) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = colors.glassBorder.copy(alpha = 0.55f),
                    thickness = 0.8.dp
                )
            }
        }

        // Restore Controls Button in Fullscreen Mode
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
                    .testTag("quran_tr_show_bars_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.FullscreenExit,
                        contentDescription = strings.showBarsDesc,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        // Floating Auto-Scroll Speed + Font Size HUD (stays accessible in both normal & fullscreen reading)
        AnimatedVisibility(
            visible = autoScrollHudVisible && !isLoading && bundle != null,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            com.example.ui.components.QuranAutoScrollHud(
                isRunning = autoScrollEnabled,
                speed = autoScrollSpeed,
                fontSizeSp = settings.quranArabicFontSizeSp.coerceIn(16f, 34f).toInt(),
                onToggleRunning = { autoScrollEnabled = !autoScrollEnabled },
                onStepSpeed = { delta ->
                    autoScrollSpeed = (autoScrollSpeed + delta).coerceIn(0.5f, 3.0f)
                },
                onStepFontSize = onStepArabicSize,
                onDismiss = {
                    autoScrollEnabled = false
                    autoScrollHudVisible = false
                },
                showFontControls = true,
                testTagPrefix = "quran_tr_autoscroll_hud"
            )
        }

        // Bottom spacing inset support
        shareCardPayload?.let { payload ->
            IslamicShareCardDialog(
                payload = payload,
                onDismiss = { shareCardPayload = null },
                onSaveSocialHandle = onSaveSocialHandle
            )
        }
        Spacer(modifier = Modifier.navigationBarsPadding())
    }

    // Rich Tafsir Reader Sheet (shown ONLY for Ayahs/Surahs that have Tafsir data)
    activeTafsirRequest?.let { tafsirReq ->
        val tafsirLang = settings.tafsirLanguage
        val tafsirAyahs = remember(bundle, tafsirLang) {
            bundle?.ayahs?.filter { it.tafsir?.resolveForDisplay(tafsirLang) != null }.orEmpty()
        }
        val activeIdx = remember(tafsirAyahs, tafsirReq.surahNumber, tafsirReq.ayahNumber) {
            val ayahNum = tafsirReq.ayahNumber ?: -1
            tafsirAyahs.indexOfFirst { it.surahNumber == tafsirReq.surahNumber && it.ayahNumber == ayahNum }
        }
        QuranTafsirModalSheet(
            request = tafsirReq,
            chapter = chapterMap[tafsirReq.surahNumber],
            useStandardHafsNumbering = false,
            canPrevAyah = activeIdx > 0,
            canNextAyah = activeIdx in 0 until tafsirAyahs.lastIndex,
            onPrevAyah = {
                val target = tafsirAyahs.getOrNull(activeIdx - 1) ?: return@QuranTafsirModalSheet
                activeTafsirRequest = TafsirSheetRequest(
                    surahNumber = target.surahNumber,
                    ayahNumber = target.ayahNumber,
                    arabicAyahText = target.arabic,
                    ayahEntry = target.tafsir
                )
            },
            onNextAyah = {
                val target = tafsirAyahs.getOrNull(activeIdx + 1) ?: return@QuranTafsirModalSheet
                activeTafsirRequest = TafsirSheetRequest(
                    surahNumber = target.surahNumber,
                    ayahNumber = target.ayahNumber,
                    arabicAyahText = target.arabic,
                    ayahEntry = target.tafsir
                )
            },
            onSelectTafsirLanguage = onSetTafsirLanguage,
            onAskAiAboutAyah = { prompt ->
                activeTafsirRequest = null
                onAskAiAboutAyah(prompt)
            },
            onDismiss = { activeTafsirRequest = null }
        )
    }
}

@Composable
private fun SurahTranslationIntroCard(
    meta: QuranTranslationSurahMeta,
    chapter: QuranChapter?,
    showTranslationAndTafsir: Boolean = true,
    isPlayingBismillah: Boolean = false,
    isPreparingBismillah: Boolean = false,
    onToggleBismillahAudio: (() -> Unit)? = null,
    onReadSurahTafsirIntro: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.quranLanguage
    val tafsirLang = settings.tafsirLanguage
    val isRtlLang = lang == AppLanguage.URDU

    val titleText = if (lang == AppLanguage.URDU) {
        chapter?.let {
            formatSurahLabelWithoutTransliteration(
                chapter = it,
                lang = lang,
                formattedNumber = formatDigits(meta.surahNumber, lang)
            )
        } ?: meta.headerTitle.get(lang)
    } else {
        formatSurahLabelWithoutTransliteration(
            chapter = chapter,
            lang = lang,
            formattedNumber = formatDigits(meta.surahNumber, lang)
        )
    }
    val metaText = meta.headerMeta.get(lang)
    val surahShan = meta.shanENuzul.get(lang).trim()
    val bismillahTr = meta.bismillahTranslation.get(lang).trim()

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_tr_surah_header_${meta.surahNumber}"),
        cornerRadius = 22.dp,
        strongSurface = true,
        borderColor = colors.primaryAccent.copy(alpha = 0.45f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Surah Header Title + Arabic Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isRtlLang) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        IslamicRichText(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (metaText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = metaText,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                if (chapter != null) {
                    Spacer(modifier = Modifier.width(10.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "سُورَةُ ${chapter.arabicName}",
                            fontFamily = fonts.arabic,
                            fontSize = 22.sp,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Surah-level Shan-e-Nuzul (strictly shown ONLY when non-empty and meaning toggle is ON)
            if (showTranslationAndTafsir && surahShan.isNotBlank()) {
                ShanENuzulBox(
                    title = strings.quranSurahShanENuzulTitle,
                    body = surahShan,
                    isRtl = isRtlLang
                )
            }

            // Surah-level Tafsir Intro Button (strictly shown ONLY when Tafsir intro exists and meaning toggle is ON)
            val hasSurahTafsirIntro = remember(meta.tafsirIntro, tafsirLang) {
                meta.tafsirIntro?.resolveForDisplay(tafsirLang) != null
            }
            if (showTranslationAndTafsir && hasSurahTafsirIntro) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        onClick = onReadSurahTafsirIntro,
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quran_surah_tafsir_intro_btn_${meta.surahNumber}")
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
                                text = strings.quranSurahTafsirIntroBtn,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Bismillah Arabic + Translation
            if (meta.bismillahArabic.isNotBlank()) {
                HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.65f))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = com.example.ui.components.normalizeQuranSukunForFont(
                                meta.bismillahArabic,
                                settings.arabicFontKey
                            ),
                            fontFamily = fonts.arabic,
                            fontSize = settings.quranArabicFontSizeSp.coerceIn(18f, 32f).sp,
                            lineHeight = (settings.quranArabicFontSizeSp.coerceIn(18f, 32f) * maxOf(settings.arabicLineHeightMultiplier, 1.95f)).sp,
                            color = colors.primaryAccent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (showTranslationAndTafsir && bismillahTr.isNotBlank()) {
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (isRtlLang) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            IslamicRichText(
                                text = bismillahTr,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = settings.bodyFontSizeSp.sp,
                                    lineHeight = (settings.bodyFontSizeSp * 1.48f).sp
                                ),
                                color = colors.bodyText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (onToggleBismillahAudio != null) {
                        Surface(
                            onClick = onToggleBismillahAudio,
                            shape = CircleShape,
                            color = if (isPlayingBismillah) colors.doneAccent.copy(alpha = 0.20f) else colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                            border = BorderStroke(
                                1.dp,
                                if (isPlayingBismillah) colors.doneAccent else colors.primaryAccent.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quran_tr_bismillah_audio_btn_${meta.surahNumber}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isPreparingBismillah) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = colors.primaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isPlayingBismillah) Icons.Filled.StopCircle else Icons.Filled.PlayArrow,
                                        contentDescription = "Play Bismillah",
                                        tint = if (isPlayingBismillah) colors.doneAccent else colors.primaryAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> if (isPlayingBismillah) "থামান (১:১)" else "বিসমিল্লাহ শুনুন (আয়াত ১)"
                                        AppLanguage.URDU -> if (isPlayingBismillah) "روکیں" else "بسم اللہ سنیں"
                                        AppLanguage.ENGLISH -> if (isPlayingBismillah) "Stop" else "Listen Bismillah"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPlayingBismillah) colors.doneAccent else colors.primaryAccent,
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

@Composable
private fun TranslatedAyahCard(
    ayah: QuranTranslatedAyah,
    chapter: QuranChapter?,
    isBookmarked: Boolean,
    showTranslationAndTafsir: Boolean = true,
    isPlayingAudio: Boolean = false,
    isPreparingAudio: Boolean = false,
    onToggleAudio: () -> Unit = {},
    onShareGraphicCard: (ShareCardPayload) -> Unit = {},
    onToggleBookmark: () -> Unit,
    onReadTafsir: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val context = LocalContext.current
    val lang = settings.quranLanguage
    val tafsirLang = settings.tafsirLanguage
    val isRtlLang = lang == AppLanguage.URDU

    val translationText = ayah.translation.get(lang).trim()
    val shanText = ayah.shanENuzul.get(lang).trim()
    val surahDisplayLabel = remember(chapter, ayah.surahNumber, lang) {
        formatSurahLabelWithoutTransliteration(
            chapter = chapter,
            lang = lang,
            formattedNumber = formatDigits(ayah.surahNumber, lang)
        )
    }
    val formattedCopyShareText = remember(surahDisplayLabel, ayah.surahNumber, ayah.ayahNumber, ayah.arabic, translationText, shanText, lang, strings) {
        buildString {
            append(surahDisplayLabel)
            append(", ")
            append(strings.ayahLabel)
            append(" ")
            append(formatDigits(ayah.surahNumber, lang))
            append(":")
            append(formatDigits(ayah.ayahNumber, lang))
            append("\n\n")
            append(ayah.arabic.trim())
            if (translationText.isNotBlank()) {
                append("\n\n")
                append(translationText)
            }
            if (shanText.isNotBlank()) {
                append("\n\n[")
                append(strings.quranShanENuzulTitle)
                append("]\n")
                append(shanText)
            }
        }
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_tr_ayah_${ayah.key}"),
        cornerRadius = 20.dp,
        strongSurface = false,
        contentPadding = PaddingValues(15.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Clean Surah:Ayah pill + optional Shan-e-Nuzul indicator + Ayah Bookmark toggle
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
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.09f)
                    ) {
                        Text(
                            text = "${formatDigits(ayah.surahNumber, lang)}:${formatDigits(ayah.ayahNumber, lang)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (IslamicContentBank.isSajdahAyah(ayah.surahNumber, ayah.ayahNumber)) {
                        Surface(
                            shape = CircleShape,
                            color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                            border = BorderStroke(0.85.dp, colors.secondaryAccent.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = if (lang == AppLanguage.ENGLISH) "Sajdah Tilawat" else "সিজদাহ তিলাওয়াত",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (shanText.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = colors.doneAccent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = strings.quranShanENuzulTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.doneAccent,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleAudio,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_tr_audio_btn_${ayah.key}")
                    ) {
                        if (isPreparingAudio) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlayingAudio) Icons.Filled.StopCircle else Icons.Filled.PlayArrow,
                                contentDescription = "Recite Ayah",
                                tint = if (isPlayingAudio) colors.doneAccent else colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_tr_bookmark_btn_${ayah.key}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) strings.bookmarkRemoveDesc else strings.bookmarkAddDesc,
                            tint = if (isBookmarked) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Full-Harakat Arabic Ayah inside scaled Liquid Glass Text Box (masked in Haiz/Nifas pause mode)
            val boxScale = settings.textBoxSizeScale
            if (com.example.ui.components.isHaizModeActive(settings)) {
                com.example.ui.components.HaizMaskedArabicChip(lang = lang)
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape((14f * boxScale).dp),
                    color = colors.arabicSurface,
                    border = BorderStroke(1.dp, colors.glassBorder.copy(alpha = 0.55f))
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        ArabicAyahWithCircleMarker(
                            arabicText = ayah.arabic,
                            ayahNumber = ayah.ayahNumber,
                            fontSizeSp = settings.quranArabicFontSizeSp.coerceIn(18f, 34f),
                            lineHeightMultiplier = maxOf(settings.arabicLineHeightMultiplier, 1.98f),
                            textColor = colors.titleText,
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = (14f * boxScale).dp,
                                    vertical = (12f * boxScale).dp
                                )
                        )
                    }
                }
            }

            if (showTranslationAndTafsir) {
                // Verbatim Kanz-ul-Iman Translation with crisp Arabic styling for honorifics & صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (isRtlLang) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    IslamicRichText(
                        text = translationText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = settings.bodyFontSizeSp.sp,
                            lineHeight = (settings.bodyFontSizeSp * 1.54f).sp
                        ),
                        color = colors.bodyText,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Ayah-level Shan-e-Nuzul (strictly rendered ONLY when present — never empty!)
                if (shanText.isNotBlank()) {
                    ShanENuzulBox(
                        title = strings.quranShanENuzulTitle,
                        body = shanText,
                        isRtl = isRtlLang
                    )
                }
            }

            // Action row: Copy + Share + Strict language-matched Tafsir action
            val tafsirEntry = ayah.tafsir
            val hasTafsir = remember(tafsirEntry, tafsirLang) {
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
                                label = "$surahDisplayLabel ${ayah.key}",
                                text = formattedCopyShareText,
                                toastMsg = strings.copiedToClipboardMsg
                            )
                        },
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quran_copy_btn_${ayah.key}")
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
                            onShareGraphicCard(
                                ShareCardPayload(
                                    title = "$surahDisplayLabel (${formatDigits(ayah.surahNumber, lang)}:${formatDigits(ayah.ayahNumber, lang)})",
                                    arabic = ayah.arabic.trim(),
                                    body = translationText,
                                    source = when (lang) {
                                        AppLanguage.URDU -> "القرآن الكريم، $surahDisplayLabel"
                                        AppLanguage.ENGLISH -> "Al-Quran, $surahDisplayLabel"
                                        AppLanguage.BANGLA -> "আল-কুরআন, $surahDisplayLabel"
                                    }
                                )
                            )
                        },
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quran_share_btn_${ayah.key}")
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

                if (showTranslationAndTafsir && hasTafsir && tafsirEntry != null) {
                    val btnLabel = remember(tafsirEntry, tafsirLang, strings) {
                        val range = tafsirEntry.rangeFor(tafsirLang)
                        if (tafsirEntry.isGroupedFor(tafsirLang)) {
                            val f = formatDigits(range.first, tafsirLang)
                            val t = formatDigits(range.last, tafsirLang)
                            "${strings.quranReadTafsirBtn} ($f–$t)"
                        } else {
                            strings.quranReadTafsirBtn
                        }
                    }
                    Surface(
                        onClick = onReadTafsir,
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quran_tafsir_btn_${ayah.key}")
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
                                text = btnLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else if (showTranslationAndTafsir) {
                    Surface(
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier.testTag("quran_tafsir_unavailable_${ayah.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = colors.mutedText,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = strings.quranTafsirNotAvailableBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ShanENuzulBox(
    title: String,
    body: String,
    isRtl: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val boxScale = settings.textBoxSizeScale

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape((14f * boxScale).dp),
        color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.12f else 0.07f),
        border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.24f))
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = (12f * boxScale).dp,
                        vertical = (10f * boxScale).dp
                    ),
                verticalArrangement = Arrangement.spacedBy((5f * boxScale).dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.HistoryEdu,
                        contentDescription = null,
                        tint = colors.doneAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.doneAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                StructuredProseView(
                    text = body,
                    bodyStyle = MaterialTheme.typography.bodySmall.copy(
                        fontSize = (settings.bodyFontSizeSp - 1f).coerceAtLeast(13f).sp,
                        lineHeight = ((settings.bodyFontSizeSp - 1f).coerceAtLeast(13f) * 1.50f).sp
                    ),
                    bodyColor = colors.bodyText,
                    accentColor = colors.doneAccent,
                    mutedColor = colors.mutedText,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
