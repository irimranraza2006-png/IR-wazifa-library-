package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajItem
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs

private val AMAL_COLLECTION_IDS = setOf(
    "asma_wazaif",
    "rog_chikitsa",
    "osustho_abid",
    "panj_surah",
    "quran_hadith_duas",
    "chalish_rohani_ilaj",
    "gharelu_ilaj",
    "gharelo_jhagron",
    "gunahon_ki_dawa",
    "durood_fazail",
    "fazail_istighfar",
    "adaab_e_dua"
)

internal fun isAmalCollectionId(id: String): Boolean = id in AMAL_COLLECTION_IDS

private data class BookCoverPalette(
    val topColor: Color,
    val bottomColor: Color,
    val spineColor: Color,
    val goldAccent: Color,
    val titleColor: Color = Color(0xFFFFFBF2)
)

private val BOOK_COVER_PALETTES = listOf(
    // Deep Emerald (Classic Islamic Kitab)
    BookCoverPalette(Color(0xFF145943), Color(0xFF0A3226), Color(0xFF072119), Color(0xFFE7C77E)),
    // Royal Midnight Teal
    BookCoverPalette(Color(0xFF125264), Color(0xFF092A35), Color(0xFF061B23), Color(0xFFE6C886)),
    // Deep Sapphire
    BookCoverPalette(Color(0xFF1E3B6B), Color(0xFF0E1D38), Color(0xFF091326), Color(0xFFEAD091)),
    // Warm Burgundy Maroon
    BookCoverPalette(Color(0xFF6B2332), Color(0xFF391019), Color(0xFF260910), Color(0xFFECC984)),
    // Antique Bronze Amber
    BookCoverPalette(Color(0xFF6A481D), Color(0xFF3A250C), Color(0xFF271807), Color(0xFFF0D594)),
    // Imperial Plum Indigo
    BookCoverPalette(Color(0xFF432656), Color(0xFF22112E), Color(0xFF160B1E), Color(0xFFE9C988))
)

private fun coverPaletteFor(col: RuhaniCollectionMeta): BookCoverPalette {
    val id = col.id
    return when {
        isAmalCollectionId(id) -> BOOK_COVER_PALETTES[0] // Emerald for wazaif/duas
        id.startsWith("muharram_") -> BOOK_COVER_PALETTES[3] // Burgundy for Muharram/Karbala
        id.startsWith("ramadan_") -> BOOK_COVER_PALETTES[0] // Emerald for Ramadan
        id.startsWith("rabiul_awwal_") -> BOOK_COVER_PALETTES[4] // Gold-Bronze for Milad/Rabiul Awwal
        id.startsWith("safar_") || id.startsWith("rabiul_akhir_") -> BOOK_COVER_PALETTES[2] // Sapphire
        id.startsWith("rajab_") || id.startsWith("shaban_") -> BOOK_COVER_PALETTES[5] // Plum
        id.startsWith("zilhajj_") || id.startsWith("shawwal_") -> BOOK_COVER_PALETTES[1] // Teal
        else -> BOOK_COVER_PALETTES[abs(id.hashCode()) % BOOK_COVER_PALETTES.size]
    }
}

private fun bookTypeBadgeFor(col: RuhaniCollectionMeta, lang: AppLanguage): String {
    val id = col.id.lowercase()
    val t = col.title.lowercase()
    return when {
        id == "panj_surah" -> when (lang) {
            AppLanguage.BANGLA -> "পাঞ্জেসূরা"
            AppLanguage.URDU -> "پنج سورہ"
            AppLanguage.ENGLISH -> "Surahs"
        }
        isAmalCollectionId(id) -> when (lang) {
            AppLanguage.BANGLA -> "ওযীফা ও দোয়া"
            AppLanguage.URDU -> "وظائف و دعا"
            AppLanguage.ENGLISH -> "Wazaif"
        }
        "mahnama" in id || "mahanama" in id || "মাহনামা" in t || "khawateen" in id -> when (lang) {
            AppLanguage.BANGLA -> "মাহনামা"
            AppLanguage.URDU -> "ماہنامہ"
            AppLanguage.ENGLISH -> "Magazine"
        }
        else -> when (lang) {
            AppLanguage.BANGLA -> "কিতাব"
            AppLanguage.URDU -> "کتاب"
            AppLanguage.ENGLISH -> "Book"
        }
    }
}

private fun bookMetaCountLabel(col: RuhaniCollectionMeta, itemCount: Int, lang: AppLanguage): String {
    return if (isAmalCollectionId(col.id)) {
        when (lang) {
            AppLanguage.BANGLA -> "${formatDigits(itemCount, lang)}টি আমল"
            AppLanguage.URDU -> "${formatDigits(itemCount, lang)} اعمال"
            AppLanguage.ENGLISH -> "$itemCount amals"
        }
    } else {
        when (lang) {
            AppLanguage.BANGLA -> "${formatDigits(itemCount, lang)} অধ্যায়"
            AppLanguage.URDU -> "${formatDigits(itemCount, lang)} ابواب"
            AppLanguage.ENGLISH -> "$itemCount ch."
        }
    }
}

@Composable
internal fun PortraitBookCoverCard(
    collection: RuhaniCollectionMeta,
    itemCount: Int,
    lang: AppLanguage,
    onOpenBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(collection.id) { coverPaletteFor(collection) }
    val typeBadge = remember(collection.id, collection.title, lang) { bookTypeBadgeFor(collection, lang) }
    val countLabel = remember(collection.id, itemCount, lang) { bookMetaCountLabel(collection, itemCount, lang) }
    val coverShape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 14.dp, bottomEnd = 14.dp)

    Surface(
        onClick = onOpenBook,
        shape = coverShape,
        color = palette.bottomColor,
        shadowElevation = 5.dp,
        modifier = modifier
            .aspectRatio(0.76f)
            .shadow(elevation = 4.dp, shape = coverShape, clip = false)
            .testTag("library_book_card_${collection.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.topColor, palette.bottomColor)
                    )
                )
        ) {
            // Subtle realistic spine strip on left + classic Islamic double gold border & medallion
            Canvas(modifier = Modifier.fillMaxSize()) {
                val spineW = 10.dp.toPx()
                // Spine darker band
                drawRect(
                    color = palette.spineColor,
                    topLeft = Offset.Zero,
                    size = Size(spineW, size.height)
                )
                // Spine highlight crease
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(spineW, 0f),
                    end = Offset(spineW, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = Color.Black.copy(alpha = 0.35f),
                    start = Offset(spineW + 1.5.dp.toPx(), 0f),
                    end = Offset(spineW + 1.5.dp.toPx(), size.height),
                    strokeWidth = 1.dp.toPx()
                )

                // Outer delicate gold frame inside cover area
                val padX = spineW + 9.dp.toPx()
                val padY = 9.dp.toPx()
                val frameW = size.width - padX - 8.dp.toPx()
                val frameH = size.height - padY * 2f
                if (frameW > 20f && frameH > 20f) {
                    drawRoundRect(
                        color = palette.goldAccent.copy(alpha = 0.42f),
                        topLeft = Offset(padX, padY),
                        size = Size(frameW, frameH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    // Subtle ornamental arch diamond at top-center
                    val cx = padX + frameW / 2f
                    val topY = padY + 12.dp.toPx()
                    val diamond = Path().apply {
                        moveTo(cx, topY - 4.dp.toPx())
                        lineTo(cx + 5.dp.toPx(), topY)
                        lineTo(cx, topY + 4.dp.toPx())
                        lineTo(cx - 5.dp.toPx(), topY)
                        close()
                    }
                    drawPath(diamond, color = palette.goldAccent.copy(alpha = 0.60f))
                    // Faint background watermark circle at lower center
                    drawCircle(
                        color = palette.goldAccent.copy(alpha = 0.06f),
                        radius = frameW * 0.42f,
                        center = Offset(cx, padY + frameH * 0.52f)
                    )
                    drawCircle(
                        color = palette.goldAccent.copy(alpha = 0.14f),
                        radius = frameW * 0.34f,
                        center = Offset(cx, padY + frameH * 0.52f),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 14.dp, top = 28.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Book Type Ribbon Badge
                Surface(
                    shape = CircleShape,
                    color = palette.goldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(0.7.dp, palette.goldAccent.copy(alpha = 0.52f))
                ) {
                    Text(
                        text = typeBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                // Centered Bold Book Title
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    ),
                    color = palette.titleColor,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )

                // Footer ornament & chapter count
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(1.dp)
                            .background(palette.goldAccent.copy(alpha = 0.55f))
                    )
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = palette.goldAccent.copy(alpha = 0.92f),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

internal enum class BookReaderTheme(
    val bg: Color,
    val barBg: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val divider: Color
) {
    CREAM(
        bg = Color(0xFFF8F1E1),
        barBg = Color(0xFFEFE5CF),
        text = Color(0xFF231F18),
        muted = Color(0xFF6B604E),
        accent = Color(0xFF0F5E46),
        divider = Color(0xFFD5C7AA)
    ),
    LIGHT(
        bg = Color(0xFFFFFFFF),
        barBg = Color(0xFFF4F6F8),
        text = Color(0xFF1A1D21),
        muted = Color(0xFF5E6670),
        accent = Color(0xFF0F6B50),
        divider = Color(0xFFE0E5EB)
    ),
    NIGHT(
        bg = Color(0xFF11151D),
        barBg = Color(0xFF191F2B),
        text = Color(0xFFE4E6EB),
        muted = Color(0xFF9AA3B2),
        accent = Color(0xFF55C49F),
        divider = Color(0xFF273041)
    )
}

@OptIn(FlowPreview::class)
@Composable
internal fun FullScreenBookReader(
    collection: RuhaniCollectionMeta,
    chapters: List<RuhaniIlajItem>,
    lastReadItemId: String?,
    bookmarkedIds: Set<String>,
    lang: AppLanguage,
    onSetBodySize: (Float) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSaveLastRead: (String) -> Unit,
    onOpenBookAi: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    onSwitchToAmalCards: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val systemColors = LocalLiquidGlassColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var readerTheme by remember(systemColors.isDark) {
        mutableStateOf(if (systemColors.isDark) BookReaderTheme.NIGHT else BookReaderTheme.CREAM)
    }
    var showAppearanceBar by remember { mutableStateOf(false) }
    var showTocDialog by remember { mutableStateOf(false) }
    var tocQuery by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    val hasCoverHeader = true
    val coverOffset = if (hasCoverHeader) 1 else 0

    val savedIdx = remember(chapters, lastReadItemId) {
        if (lastReadItemId.isNullOrBlank()) -1
        else chapters.indexOfFirst { it.id == lastReadItemId }
    }

    // Current visible chapter index (0-based)
    val currentChapterIdx by remember {
        derivedStateOf {
            val raw = (listState.firstVisibleItemIndex - coverOffset).coerceAtLeast(0)
            raw.coerceAtMost((chapters.size - 1).coerceAtLeast(0))
        }
    }

    val progressFraction by remember {
        derivedStateOf {
            if (chapters.isEmpty()) 0f
            else ((currentChapterIdx + 1).toFloat() / chapters.size.toFloat()).coerceIn(0f, 1f)
        }
    }

    // Silently auto-save reading position as user scrolls through the book
    LaunchedEffect(listState, chapters) {
        if (chapters.isEmpty()) return@LaunchedEffect
        snapshotFlow { currentChapterIdx }
            .distinctUntilChanged()
            .debounce(900L)
            .collect { idx ->
                chapters.getOrNull(idx)?.let { onSaveLastRead(it.id) }
            }
    }

    val currentChapter = chapters.getOrNull(currentChapterIdx)
    val isCurrentBookmarked = currentChapter?.id?.let { it in bookmarkedIds } == true
    val bodySp = settings.bodyFontSizeSp.coerceIn(14f, 24f)
    val arabicSp = settings.arabicFontSizeSp.coerceIn(20f, 36f)
    val arabicLineHeightSp = arabicSp * settings.arabicLineHeightMultiplier.coerceAtLeast(1.90f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(readerTheme.bg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Minimal Clean Top Reader Bar
            Surface(
                color = readerTheme.barBg,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("book_reader_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = readerTheme.text
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = collection.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = readerTheme.text,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentChapter?.title ?: bookMetaCountLabel(collection, chapters.size, lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = readerTheme.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (onSwitchToAmalCards != null) {
                        TextButton(
                            onClick = onSwitchToAmalCards,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("book_reader_amal_cards_btn")
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "আমল"
                                    AppLanguage.URDU -> "اعمال"
                                    AppLanguage.ENGLISH -> "Amals"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = readerTheme.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = { showTocDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("book_reader_toc_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = "Table of Contents",
                            tint = readerTheme.text,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            currentChapter?.let { ch ->
                                val fullCopy = buildString {
                                    append(collection.title)
                                    append("\n")
                                    append(ch.title)
                                    append("\n\n")
                                    if (ch.arabic.isNotBlank()) {
                                        append(ch.arabic)
                                        append("\n\n")
                                    }
                                    append(ch.body)
                                }
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText(ch.title, fullCopy))
                                onShowMessage(
                                    when (lang) {
                                        AppLanguage.BANGLA -> "এই অধ্যায়টি কপি করা হয়েছে"
                                        AppLanguage.URDU -> "یہ باب کاپی ہو گیا"
                                        AppLanguage.ENGLISH -> "Chapter copied"
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("book_reader_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy chapter",
                            tint = readerTheme.text,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            currentChapter?.let { onToggleBookmark(it.id) }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("book_reader_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isCurrentBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isCurrentBookmarked) readerTheme.accent else readerTheme.text,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = { showAppearanceBar = !showAppearanceBar },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("book_reader_appearance_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FormatSize,
                            contentDescription = "Font and Theme",
                            tint = if (showAppearanceBar) readerTheme.accent else readerTheme.text,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Collapsible Font & Paper Theme Strip
            AnimatedVisibility(
                visible = showAppearanceBar,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    color = readerTheme.barBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { onSetBodySize((bodySp - 1f).coerceIn(14f, 24f)) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Text("A−", fontWeight = FontWeight.Bold, color = readerTheme.accent)
                            }
                            Slider(
                                value = bodySp,
                                onValueChange = { onSetBodySize(it) },
                                valueRange = 14f..24f,
                                colors = SliderDefaults.colors(
                                    thumbColor = readerTheme.accent,
                                    activeTrackColor = readerTheme.accent
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onSetBodySize((bodySp + 1f).coerceIn(14f, 24f)) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Text("A+", fontWeight = FontWeight.ExtraBold, color = readerTheme.accent)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val themeOptions = listOf(
                                BookReaderTheme.LIGHT to when (lang) {
                                    AppLanguage.BANGLA -> "সাদা"
                                    AppLanguage.URDU -> "سفید"
                                    AppLanguage.ENGLISH -> "Light"
                                },
                                BookReaderTheme.CREAM to when (lang) {
                                    AppLanguage.BANGLA -> "পেপার"
                                    AppLanguage.URDU -> "پیپر"
                                    AppLanguage.ENGLISH -> "Paper"
                                },
                                BookReaderTheme.NIGHT to when (lang) {
                                    AppLanguage.BANGLA -> "রাত"
                                    AppLanguage.URDU -> "رات"
                                    AppLanguage.ENGLISH -> "Night"
                                }
                            )
                            themeOptions.forEach { (theme, label) ->
                                val selected = readerTheme == theme
                                Surface(
                                    onClick = { readerTheme = theme },
                                    shape = RoundedCornerShape(12.dp),
                                    color = theme.bg,
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) readerTheme.accent else readerTheme.divider
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = theme.text,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Full-Screen Flowing Selectable Book Pages (Vertical Scroll)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                SelectionContainer {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxSize()
                            .testTag("full_screen_book_scroll"),
                        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 112.dp)
                    ) {
                        // Dignified Book Title Page
                        item(key = "book_title_page") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = readerTheme.accent.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = bookTypeBadgeFor(collection, lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = readerTheme.accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = collection.title,
                                    style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 32.sp),
                                    color = readerTheme.text,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = bookMetaCountLabel(collection, chapters.size, lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = readerTheme.muted
                                )

                                if (savedIdx > 0) {
                                    Surface(
                                        onClick = {
                                            scope.launch {
                                                listState.animateScrollToItem(coverOffset + savedIdx)
                                            }
                                        },
                                        shape = CircleShape,
                                        color = readerTheme.accent,
                                        modifier = Modifier
                                            .padding(top = 8.dp)
                                            .heightIn(min = 48.dp)
                                            .testTag("book_reader_resume_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PlayArrow,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.BANGLA -> "অধ্যায় ${formatDigits(savedIdx + 1, lang)} থেকে পড়া চালিয়ে যান"
                                                    AppLanguage.URDU -> "باب ${formatDigits(savedIdx + 1, lang)} سے جاری رکھیں"
                                                    AppLanguage.ENGLISH -> "Resume Chapter ${savedIdx + 1}"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(modifier = Modifier.width(48.dp).height(1.dp).background(readerTheme.divider))
                                    Text(
                                        text = "  ✦  ",
                                        color = readerTheme.accent,
                                        fontSize = 14.sp
                                    )
                                    Box(modifier = Modifier.width(48.dp).height(1.dp).background(readerTheme.divider))
                                }

                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "যেকোনো লেখা চেপে ধরে সিলেক্ট ও কপি করতে পারবেন"
                                        AppLanguage.URDU -> "کسی بھی تحریر کو دبا کر کاپی کیا جا سکتا ہے"
                                        AppLanguage.ENGLISH -> "Long-press any text to select and copy"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = readerTheme.muted.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Seamless Book Chapters (Zero card clutter!)
                        itemsIndexed(chapters, key = { _, ch -> "reader_${ch.id}" }) { idx, chapter ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = if (idx == 0) 6.dp else 28.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Subtle Chapter Header
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.Start,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "অধ্যায় ${formatDigits(idx + 1, lang)}"
                                            AppLanguage.URDU -> "باب ${formatDigits(idx + 1, lang)}"
                                            AppLanguage.ENGLISH -> "Chapter ${idx + 1}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = readerTheme.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = chapter.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = (bodySp + 3.5f).sp,
                                            lineHeight = (bodySp * 1.65f + 4f).sp
                                        ),
                                        color = readerTheme.text,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Arabic block (always RTL with generous line height to protect harakat)
                                if (chapter.arabic.isNotBlank()) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = chapter.arabic,
                                            fontFamily = fonts.arabic,
                                            fontSize = arabicSp.sp,
                                            lineHeight = arabicLineHeightSp.sp,
                                            color = readerTheme.text,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp)
                                        )
                                    }
                                }

                                // Clean Flowing Prose Paragraphs (plain Text so SelectionContainer spans seamlessly across entire book!)
                                if (chapter.body.isNotBlank()) {
                                    val paragraphs = remember(chapter.body) {
                                        chapter.body.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
                                    }
                                    paragraphs.forEach { para ->
                                        val isArabicPara = remember(para) { looksMostlyArabic(para) }
                                        if (isArabicPara) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = para,
                                                    fontFamily = fonts.arabic,
                                                    fontSize = (arabicSp - 1f).coerceIn(19f, 34f).sp,
                                                    lineHeight = ((arabicSp - 1f).coerceIn(19f, 34f) * 1.92f).sp,
                                                    color = readerTheme.text,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp)
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = para,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontSize = bodySp.sp,
                                                    lineHeight = (bodySp * 1.78f).sp
                                                ),
                                                color = readerTheme.text,
                                                textAlign = TextAlign.Start,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }

                                // Gentle page ornament divider between chapters
                                if (idx < chapters.lastIndex) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Box(modifier = Modifier.width(64.dp).height(0.8.dp).background(readerTheme.divider))
                                        Text(
                                            text = "  •  ",
                                            color = readerTheme.accent.copy(alpha = 0.7f),
                                            fontSize = 14.sp
                                        )
                                        Box(modifier = Modifier.width(64.dp).height(0.8.dp).background(readerTheme.divider))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Minimal Bottom Progress Strip + Subtle Book AI Button
            Surface(
                color = readerTheme.barBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        color = readerTheme.accent,
                        trackColor = readerTheme.divider.copy(alpha = 0.6f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val pct = (progressFraction * 100f).toInt()
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "অধ্যায় ${formatDigits(currentChapterIdx + 1, lang)} / ${formatDigits(chapters.size, lang)}  •  ${formatDigits(pct, lang)}%"
                                AppLanguage.URDU -> "باب ${formatDigits(currentChapterIdx + 1, lang)} / ${formatDigits(chapters.size, lang)}  •  ${formatDigits(pct, lang)}%"
                                AppLanguage.ENGLISH -> "Ch ${currentChapterIdx + 1} / ${chapters.size}  •  $pct%"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = readerTheme.muted,
                            fontWeight = FontWeight.SemiBold
                        )

                        Surface(
                            onClick = onOpenBookAi,
                            shape = CircleShape,
                            color = readerTheme.accent.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, readerTheme.accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("book_reader_ai_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = readerTheme.accent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "এই বই নিয়ে প্রশ্ন"
                                        AppLanguage.URDU -> "اس کتاب پر سوال"
                                        AppLanguage.ENGLISH -> "Ask AI"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = readerTheme.accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTocDialog) {
        val filteredToc = remember(chapters, tocQuery) {
            val q = tocQuery.trim()
            if (q.isEmpty()) chapters.mapIndexed { i, c -> i to c }
            else chapters.mapIndexedNotNull { i, c ->
                if (c.title.contains(q, ignoreCase = true) || c.body.contains(q, ignoreCase = true)) i to c else null
            }
        }
        AlertDialog(
            onDismissRequest = { showTocDialog = false },
            containerColor = readerTheme.barBg,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "সূচিপত্র"
                            AppLanguage.URDU -> "فہرستِ ابواب"
                            AppLanguage.ENGLISH -> "Table of Contents"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = readerTheme.text,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = tocQuery,
                        onValueChange = { tocQuery = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = readerTheme.accent, modifier = Modifier.size(18.dp))
                        },
                        placeholder = {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "অধ্যায় খুঁজুন..."
                                    AppLanguage.URDU -> "باب تلاش کریں..."
                                    AppLanguage.ENGLISH -> "Search chapter..."
                                },
                                color = readerTheme.muted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = readerTheme.accent,
                            unfocusedBorderColor = readerTheme.divider,
                            focusedTextColor = readerTheme.text,
                            unfocusedTextColor = readerTheme.text
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(filteredToc, key = { _, pair -> "rtoc_${pair.second.id}" }) { _, (origIdx, ch) ->
                        val isCurrent = origIdx == currentChapterIdx
                        Surface(
                            onClick = {
                                scope.launch {
                                    listState.animateScrollToItem(coverOffset + origIdx)
                                }
                                showTocDialog = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isCurrent) readerTheme.accent.copy(alpha = 0.16f) else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = formatDigits(origIdx + 1, lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = readerTheme.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ch.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = readerTheme.text,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTocDialog = false }) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "বন্ধ করুন"
                            AppLanguage.URDU -> "بند کریں"
                            AppLanguage.ENGLISH -> "Close"
                        },
                        color = readerTheme.accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

private fun looksMostlyArabic(text: String): Boolean {
    if (text.length < 10) return false
    var ar = 0
    var other = 0
    for (ch in text) {
        when {
            ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' -> ar++
            ch in '\u0980'..'\u09FF' || ch in 'A'..'Z' || ch in 'a'..'z' -> other++
        }
    }
    return ar >= 8 && ar > other * 1.4f
}
