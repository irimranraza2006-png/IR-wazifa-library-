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
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import com.example.data.repository.FuzzySearchEngine
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajItem
import com.example.i18n.formatDigits
import com.example.ui.components.HaizMaskedArabicChip
import com.example.ui.components.HaizQuranAdabCard
import com.example.ui.components.IslamicRichText
import com.example.ui.components.isHaizModeActive
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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
    // 0: Deep Emerald (Classic Wazaif & Dua Kitab)
    BookCoverPalette(Color(0xFF157A5B), Color(0xFF0A3226), Color(0xFF072119), Color(0xFFEBD08A)),
    // 1: Royal Midnight Teal (Remedies / Gharelu Ilaj / Zilhajj)
    BookCoverPalette(Color(0xFF156E84), Color(0xFF082E3A), Color(0xFF051C24), Color(0xFFE8CA86)),
    // 2: Deep Sapphire (Namaz & Masala / Safar)
    BookCoverPalette(Color(0xFF255094), Color(0xFF0E2040), Color(0xFF081429), Color(0xFFECD394)),
    // 3: Warm Burgundy Maroon (Muharram / Karbala)
    BookCoverPalette(Color(0xFF8A2B40), Color(0xFF3E111B), Color(0xFF290911), Color(0xFFF0CF8B)),
    // 4: Antique Bronze Amber (Rabiul Awwal / Durood / Milad)
    BookCoverPalette(Color(0xFF936021), Color(0xFF422709), Color(0xFF291805), Color(0xFFF5DB99)),
    // 5: Imperial Plum Indigo (Rajab / Shaban)
    BookCoverPalette(Color(0xFF623382), Color(0xFF281238), Color(0xFF1A0B24), Color(0xFFECCA8D)),
    // 6: Soft Royal Rose-Berry (Women's / Khawateen / Family Books)
    BookCoverPalette(Color(0xFFB5326B), Color(0xFF561534), Color(0xFF3A0D23), Color(0xFFF8D6E4))
)

private fun isWomenBookIdOrTitle(id: String, title: String): Boolean {
    val combined = (id + " " + title).lowercase()
    return listOf(
        "khawateen", "aurat", "mahila", "islami_bheno", "jannati_auratein",
        "gharelo_jhagron", "naam_rakhnay", "খাওয়াতীন", "খাওয়াতীন", "মহিলা", "নারী", "পর্দা", "সন্তান"
    ).any { it in combined }
}

private fun coverPaletteFor(col: RuhaniCollectionMeta): BookCoverPalette {
    val id = col.id.lowercase()
    return when {
        isWomenBookIdOrTitle(id, col.title) -> BOOK_COVER_PALETTES[6] // Soft Royal Rose for Women/Khawateen
        id.startsWith("namaz_") || "witr" in id || "ahkam" in id -> BOOK_COVER_PALETTES[2] // Sapphire for Namaz/Masala
        id in setOf("rog_chikitsa", "osustho_abid", "gharelu_ilaj", "rohani_tibbi_ilaj", "methi_50", "tandrust_formula") -> BOOK_COVER_PALETTES[1] // Teal for Remedies
        "durood" in id || "istighfar" in id || "qaseeda" in id -> BOOK_COVER_PALETTES[4] // Gold-Bronze for Durood/Istighfar
        isAmalCollectionId(id) -> BOOK_COVER_PALETTES[0] // Emerald for wazaif/duas
        id.startsWith("muharram_") -> BOOK_COVER_PALETTES[3] // Burgundy for Muharram/Karbala
        id.startsWith("ramadan_") -> BOOK_COVER_PALETTES[0] // Emerald for Ramadan
        id.startsWith("rabiul_awwal_") -> BOOK_COVER_PALETTES[4] // Gold-Bronze for Milad/Rabiul Awwal
        id.startsWith("safar_") || id.startsWith("rabiul_akhir_") -> BOOK_COVER_PALETTES[2] // Sapphire
        id.startsWith("rajab_") || id.startsWith("shaban_") -> BOOK_COVER_PALETTES[5] // Plum
        id.startsWith("zilhajj_") || id.startsWith("shawwal_") -> BOOK_COVER_PALETTES[1] // Teal
        else -> BOOK_COVER_PALETTES[abs(id.hashCode()) % 6]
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
            AppLanguage.BANGLA -> "${formatDigits(itemCount, lang)}টি বিষয়"
            AppLanguage.URDU -> "${formatDigits(itemCount, lang)} موضوعات"
            AppLanguage.ENGLISH -> "$itemCount topics"
        }
    }
}

private enum class CoverMotif {
    WOMEN_FLORAL, NAMAZ_DOME, REMEDIES_LEAF, MUSHAF_BOOK, DUROOD_SUNBURST, HIJRI_CRESCENT, CLASSIC_STAR
}

private fun coverMotifFor(col: RuhaniCollectionMeta): CoverMotif {
    val id = col.id.lowercase()
    return when {
        isWomenBookIdOrTitle(id, col.title) -> CoverMotif.WOMEN_FLORAL
        id.startsWith("namaz_") || "witr" in id || "ahkam" in id -> CoverMotif.NAMAZ_DOME
        id in setOf("rog_chikitsa", "osustho_abid", "gharelu_ilaj", "rohani_tibbi_ilaj", "methi_50", "tandrust_formula") -> CoverMotif.REMEDIES_LEAF
        id == "panj_surah" || id.startsWith("bahar_e_shariat_") || "quran" in id -> CoverMotif.MUSHAF_BOOK
        "durood" in id || "istighfar" in id || "qaseeda" in id -> CoverMotif.DUROOD_SUNBURST
        id.startsWith("muharram_") || id.startsWith("safar_") || id.startsWith("rabiul_") ||
            id.startsWith("rajab_") || id.startsWith("shaban_") || id.startsWith("ramadan_") ||
            id.startsWith("shawwal_") || id.startsWith("zilhajj_") -> CoverMotif.HIJRI_CRESCENT
        else -> CoverMotif.CLASSIC_STAR
    }
}

private fun DrawScope.drawRubAlHizb(center: Offset, radius: Float, color: Color, strokeWidth: Float) {
    val half = radius * 0.72f
    drawRect(
        color = color,
        topLeft = Offset(center.x - half, center.y - half),
        size = Size(half * 2f, half * 2f),
        style = Stroke(width = strokeWidth)
    )
    rotate(degrees = 45f, pivot = center) {
        drawRect(
            color = color,
            topLeft = Offset(center.x - half, center.y - half),
            size = Size(half * 2f, half * 2f),
            style = Stroke(width = strokeWidth)
        )
    }
}

private fun DrawScope.drawCoverMotifArtwork(
    motif: CoverMotif,
    cx: Float,
    cy: Float,
    frameW: Float,
    accent: Color
) {
    val r = frameW * 0.34f
    when (motif) {
        CoverMotif.WOMEN_FLORAL -> {
            // Subtle lotus petals + crescent watermark
            for (i in 0 until 8) {
                val angle = i * (PI / 4.0)
                val px = cx + (r * 0.42f * cos(angle)).toFloat()
                val py = cy + (r * 0.42f * sin(angle)).toFloat()
                drawCircle(
                    color = accent.copy(alpha = 0.09f),
                    radius = r * 0.36f,
                    center = Offset(px, py)
                )
            }
            drawCircle(color = accent.copy(alpha = 0.16f), radius = r * 0.92f, center = Offset(cx, cy), style = Stroke(1.dp.toPx()))
            drawCircle(color = accent.copy(alpha = 0.24f), radius = r * 0.26f, center = Offset(cx, cy), style = Stroke(1.dp.toPx()))
        }
        CoverMotif.NAMAZ_DOME -> {
            // Mihrab pointed arch & mosque dome silhouette
            val archW = r * 1.45f
            val archH = r * 1.75f
            val archPath = Path().apply {
                moveTo(cx - archW / 2f, cy + archH * 0.45f)
                lineTo(cx - archW / 2f, cy - archH * 0.08f)
                quadraticTo(cx - archW * 0.45f, cy - archH * 0.48f, cx, cy - archH * 0.62f)
                quadraticTo(cx + archW * 0.45f, cy - archH * 0.48f, cx + archW / 2f, cy - archH * 0.08f)
                lineTo(cx + archW / 2f, cy + archH * 0.45f)
                close()
            }
            drawPath(archPath, color = accent.copy(alpha = 0.08f))
            drawPath(archPath, color = accent.copy(alpha = 0.22f), style = Stroke(1.1.dp.toPx()))
            // Crescent finial atop dome
            drawCircle(color = accent.copy(alpha = 0.30f), radius = 3.2.dp.toPx(), center = Offset(cx, cy - archH * 0.72f))
        }
        CoverMotif.REMEDIES_LEAF -> {
            // Botanical symmetrical olive/herbal leaves inside circle
            drawCircle(color = accent.copy(alpha = 0.07f), radius = r * 1.0f, center = Offset(cx, cy))
            drawCircle(color = accent.copy(alpha = 0.16f), radius = r * 1.0f, center = Offset(cx, cy), style = Stroke(0.9.dp.toPx()))
            val leaf = Path().apply {
                moveTo(cx, cy + r * 0.55f)
                quadraticTo(cx - r * 0.52f, cy, cx, cy - r * 0.55f)
                quadraticTo(cx + r * 0.52f, cy, cx, cy + r * 0.55f)
                close()
            }
            drawPath(leaf, color = accent.copy(alpha = 0.13f))
            drawPath(leaf, color = accent.copy(alpha = 0.24f), style = Stroke(1.dp.toPx()))
            drawLine(accent.copy(alpha = 0.22f), Offset(cx, cy - r * 0.45f), Offset(cx, cy + r * 0.55f), 0.9.dp.toPx())
        }
        CoverMotif.MUSHAF_BOOK -> {
            // Open Quran/Kitab wings + 8-pointed Rub al-Hizb
            drawRubAlHizb(Offset(cx, cy - r * 0.15f), r * 0.65f, accent.copy(alpha = 0.18f), 1.dp.toPx())
            val bookPath = Path().apply {
                moveTo(cx - r * 0.9f, cy + r * 0.42f)
                quadraticTo(cx - r * 0.45f, cy + r * 0.22f, cx, cy + r * 0.42f)
                quadraticTo(cx + r * 0.45f, cy + r * 0.22f, cx + r * 0.9f, cy + r * 0.42f)
                lineTo(cx + r * 0.9f, cy + r * 0.72f)
                quadraticTo(cx + r * 0.45f, cy + r * 0.55f, cx, cy + r * 0.72f)
                quadraticTo(cx - r * 0.45f, cy + r * 0.55f, cx - r * 0.9f, cy + r * 0.72f)
                close()
            }
            drawPath(bookPath, color = accent.copy(alpha = 0.12f))
            drawPath(bookPath, color = accent.copy(alpha = 0.24f), style = Stroke(1.dp.toPx()))
        }
        CoverMotif.DUROOD_SUNBURST -> {
            // 12-ray luminous medallion
            for (i in 0 until 12) {
                val angle = i * (PI / 6.0)
                val x1 = cx + (r * 0.4f * cos(angle)).toFloat()
                val y1 = cy + (r * 0.4f * sin(angle)).toFloat()
                val x2 = cx + (r * 1.05f * cos(angle)).toFloat()
                val y2 = cy + (r * 1.05f * sin(angle)).toFloat()
                drawLine(accent.copy(alpha = 0.18f), Offset(x1, y1), Offset(x2, y2), 1.dp.toPx())
            }
            drawCircle(color = accent.copy(alpha = 0.12f), radius = r * 0.65f, center = Offset(cx, cy))
            drawCircle(color = accent.copy(alpha = 0.26f), radius = r * 0.65f, center = Offset(cx, cy), style = Stroke(1.1.dp.toPx()))
        }
        CoverMotif.HIJRI_CRESCENT -> {
            // Crescent moon + small evening star
            drawCircle(color = accent.copy(alpha = 0.14f), radius = r * 0.85f, center = Offset(cx, cy), style = Stroke(0.9.dp.toPx()))
            val moonOuter = r * 0.55f
            drawCircle(color = accent.copy(alpha = 0.16f), radius = moonOuter, center = Offset(cx - r * 0.08f, cy))
            drawCircle(color = Color.Black.copy(alpha = 0.18f), radius = moonOuter * 0.82f, center = Offset(cx + r * 0.12f, cy - r * 0.08f))
            drawCircle(color = accent.copy(alpha = 0.35f), radius = 3.dp.toPx(), center = Offset(cx + r * 0.38f, cy - r * 0.28f))
        }
        CoverMotif.CLASSIC_STAR -> {
            drawCircle(color = accent.copy(alpha = 0.07f), radius = r * 1.05f, center = Offset(cx, cy))
            drawRubAlHizb(Offset(cx, cy), r * 0.92f, accent.copy(alpha = 0.20f), 1.dp.toPx())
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
    val motif = remember(collection.id, collection.title) { coverMotifFor(collection) }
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
                    Brush.linearGradient(
                        colors = listOf(
                            palette.topColor,
                            palette.topColor.copy(alpha = 0.88f),
                            palette.bottomColor
                        ),
                        start = Offset.Zero,
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
        ) {
            // Subtle realistic spine strip on left + classic Islamic double gold border & per-topic motif illustration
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

                // Outer delicate gold frame inside cover area + inner hairline border
                val padX = spineW + 8.dp.toPx()
                val padY = 8.dp.toPx()
                val frameW = size.width - padX - 8.dp.toPx()
                val frameH = size.height - padY * 2f
                if (frameW > 20f && frameH > 20f) {
                    drawRoundRect(
                        color = palette.goldAccent.copy(alpha = 0.48f),
                        topLeft = Offset(padX, padY),
                        size = Size(frameW, frameH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawRoundRect(
                        color = palette.goldAccent.copy(alpha = 0.20f),
                        topLeft = Offset(padX + 3.dp.toPx(), padY + 3.dp.toPx()),
                        size = Size(frameW - 6.dp.toPx(), frameH - 6.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        style = Stroke(width = 0.6.dp.toPx())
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
                    drawPath(diamond, color = palette.goldAccent.copy(alpha = 0.64f))
                    // Per-topic Islamic watermark illustration
                    drawCoverMotifArtwork(
                        motif = motif,
                        cx = cx,
                        cy = padY + frameH * 0.54f,
                        frameW = frameW,
                        accent = palette.goldAccent
                    )
                }
            }

            // Subtle glowing top-right corner highlight & clean category pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 15.dp, end = 14.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = typeBadge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 14.dp, top = 42.dp, bottom = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    ),
                    color = palette.titleColor,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(1.dp)
                        .background(palette.goldAccent.copy(alpha = 0.60f))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.78f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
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

private sealed interface ReaderBookPage {
    val pageNumber: Int
    val chapterIdx: Int

    data class TitleCoverPage(
        override val pageNumber: Int
    ) : ReaderBookPage {
        override val chapterIdx: Int = 0
    }

    data class ChapterContentPage(
        override val pageNumber: Int,
        override val chapterIdx: Int,
        val chapter: RuhaniIlajItem,
        val showChapterHeading: Boolean,
        val showArabicBlock: Boolean,
        val bodyParagraphs: List<String>,
        val partIndex: Int,
        val totalParts: Int
    ) : ReaderBookPage
}

private fun splitLongParagraph(para: String, maxChars: Int): List<String> {
    if (para.length <= maxChars) return listOf(para)
    val result = mutableListOf<String>()
    var remaining = para.trim()
    while (remaining.length > maxChars) {
        val window = remaining.substring(0, maxChars)
        val cutAt = listOf('।', '۔', '.', '?', '!', '\n', ' ')
            .map { ch -> window.lastIndexOf(ch) }
            .filter { it >= (maxChars * 0.45f).toInt() }
            .maxOrNull() ?: maxChars
        val splitIdx = (cutAt + 1).coerceIn(1, remaining.length)
        result += remaining.substring(0, splitIdx).trim()
        remaining = remaining.substring(splitIdx).trim()
    }
    if (remaining.isNotEmpty()) result += remaining
    return result
}

private fun paginateChaptersForReader(
    chapters: List<RuhaniIlajItem>,
    bodyFontSp: Float
): Pair<List<ReaderBookPage>, Map<Int, Int>> {
    val pages = mutableListOf<ReaderBookPage>()
    val chapterStartPage = mutableMapOf<Int, Int>()
    pages += ReaderBookPage.TitleCoverPage(pageNumber = 1)

    val pageBudget = ((1100f * (17f / bodyFontSp.coerceIn(14f, 24f))).toInt()).coerceIn(600, 1400)
    var pageCounter = 2

    chapters.forEachIndexed { chIdx, chapter ->
        chapterStartPage[chIdx] = pages.size
        val rawParas = chapter.body
            .split("\n\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .flatMap { splitLongParagraph(it, (pageBudget * 0.88f).toInt()) }

        if (rawParas.isEmpty()) {
            pages += ReaderBookPage.ChapterContentPage(
                pageNumber = pageCounter++,
                chapterIdx = chIdx,
                chapter = chapter,
                showChapterHeading = true,
                showArabicBlock = chapter.arabic.isNotBlank(),
                bodyParagraphs = emptyList(),
                partIndex = 1,
                totalParts = 1
            )
            return@forEachIndexed
        }

        val chunks = mutableListOf<List<String>>()
        val current = mutableListOf<String>()
        var charAcc = if (chapter.arabic.isNotBlank()) (chapter.arabic.length * 1.35f).toInt().coerceAtMost(420) else 0
        rawParas.forEach { para ->
            if (current.isNotEmpty() && charAcc + para.length > pageBudget) {
                chunks += current.toList()
                current.clear()
                charAcc = 0
            }
            current += para
            charAcc += para.length + 60
        }
        if (current.isNotEmpty()) chunks += current.toList()

        chunks.forEachIndexed { pIdx, paras ->
            pages += ReaderBookPage.ChapterContentPage(
                pageNumber = pageCounter++,
                chapterIdx = chIdx,
                chapter = chapter,
                showChapterHeading = true,
                showArabicBlock = (pIdx == 0) && chapter.arabic.isNotBlank(),
                bodyParagraphs = paras,
                partIndex = pIdx + 1,
                totalParts = chunks.size
            )
        }
    }
    return pages to chapterStartPage
}

@OptIn(FlowPreview::class)
@Composable
internal fun FullScreenBookReader(
    collection: RuhaniCollectionMeta,
    chapters: List<RuhaniIlajItem>,
    isLoadingChapters: Boolean = false,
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
    initialTargetSerial: Int? = null,
    onTargetSerialConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val systemColors = LocalLiquidGlassColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var readerTheme by remember(systemColors.isDark) {
        mutableStateOf(if (systemColors.isDark) BookReaderTheme.NIGHT else BookReaderTheme.CREAM)
    }
    var showAppearanceBar by remember { mutableStateOf(false) }
    var isFullScreenChromeHidden by remember { mutableStateOf(false) }
    var showTocDialog by remember { mutableStateOf(false) }
    var showJumpPageDialog by remember { mutableStateOf(false) }
    var jumpPageInput by remember { mutableStateOf("") }
    var readerFontStyleKey by remember { mutableStateOf("default") }
    var verticalPdfScrollMode by remember { mutableStateOf(true) }
    var tocQuery by remember { mutableStateOf("") }

    val bodySp = settings.bodyFontSizeSp.coerceIn(14f, 24f)
    val arabicSp = settings.arabicFontSizeSp.coerceIn(20f, 36f)
    val arabicLineHeightSp = arabicSp * settings.arabicLineHeightMultiplier.coerceAtLeast(1.90f)
    val haizActive = isHaizModeActive(settings)

    val orderedChapters = remember(chapters) {
        chapters.sortedBy { it.serial }
    }
    val (pages, chapterStartPages) = remember(orderedChapters, bodySp) {
        paginateChaptersForReader(orderedChapters, bodySp)
    }
    val totalPages = pages.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val verticalListState = rememberLazyListState()

    val savedChapterIdx = remember(orderedChapters, lastReadItemId) {
        if (lastReadItemId.isNullOrBlank()) -1
        else orderedChapters.indexOfFirst { it.id == lastReadItemId }
    }
    val savedStartPage = remember(savedChapterIdx, chapterStartPages) {
        chapterStartPages[savedChapterIdx] ?: 0
    }

    // Jump directly to a cited chapter when opened from an AI source chip or search
    LaunchedEffect(initialTargetSerial, orderedChapters, chapterStartPages) {
        val serial = initialTargetSerial ?: return@LaunchedEffect
        if (orderedChapters.isEmpty()) return@LaunchedEffect
        val targetChIdx = orderedChapters.indexOfFirst { it.serial == serial }
            .takeIf { it >= 0 }
            ?: (serial - 1).takeIf { it in orderedChapters.indices }
        if (targetChIdx != null) {
            val targetPage = (chapterStartPages[targetChIdx] ?: 0).coerceIn(0, totalPages - 1)
            pagerState.scrollToPage(targetPage)
        }
        onTargetSerialConsumed()
    }

    val currentPageObj = pages.getOrNull(pagerState.currentPage)
    val currentChapterIdx = (currentPageObj?.chapterIdx ?: 0).coerceIn(0, (orderedChapters.size - 1).coerceAtLeast(0))
    val currentChapter = orderedChapters.getOrNull(currentChapterIdx)
    val isCurrentBookmarked = currentChapter?.id?.let { it in bookmarkedIds } == true

    // Silently auto-save reading position as user swipes or scrubs pages
    LaunchedEffect(pagerState, pages, orderedChapters) {
        if (orderedChapters.isEmpty()) return@LaunchedEffect
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .debounce(700L)
            .collect { pageIdx ->
                val chIdx = pages.getOrNull(pageIdx)?.chapterIdx ?: 0
                orderedChapters.getOrNull(chIdx)?.let { onSaveLastRead(it.id) }
            }
    }

    var scrubberDragging by remember { mutableStateOf(false) }
    var scrubberFraction by remember { mutableFloatStateOf(0f) }
    var scrubberTrackHeightPx by remember { mutableFloatStateOf(1f) }
    val activeScrubberFraction = if (scrubberDragging) {
        scrubberFraction
    } else if (totalPages > 1) {
        pagerState.currentPage.toFloat() / (totalPages - 1).toFloat()
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(readerTheme.bg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Minimal Clean Top Reader Bar (toggles on single tap of the page)
            AnimatedVisibility(
                visible = !isFullScreenChromeHidden,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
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
                                val cleanSubtitle = remember(currentChapter?.title, pagerState.currentPage, totalPages, lang, collection.id) {
                                    val chTitle = currentChapter?.title?.trim().orEmpty()
                                    val hideUrduLeak = lang != AppLanguage.URDU &&
                                        !"bahar_e_shariat_ur".let { it in collection.id } &&
                                        looksUrduOnlyHeading(chTitle)
                                    val label = if (chTitle.isNotBlank() && !hideUrduLeak) chTitle else ""
                                    val pgBadge = when (lang) {
                                        AppLanguage.BANGLA -> "পৃষ্ঠা ${formatDigits(pagerState.currentPage + 1, lang)} / ${formatDigits(totalPages, lang)}"
                                        AppLanguage.URDU -> "صفحہ ${formatDigits(pagerState.currentPage + 1, lang)} / ${formatDigits(totalPages, lang)}"
                                        AppLanguage.ENGLISH -> "Page ${pagerState.currentPage + 1} / $totalPages"
                                    }
                                    if (label.isNotBlank()) "$pgBadge • $label" else pgBadge
                                }
                                Text(
                                    text = cleanSubtitle,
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
                                    .testTag("book_reader_search_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = when (lang) {
                                        AppLanguage.BANGLA -> "মাসআলা খুঁজুন"
                                        AppLanguage.URDU -> "مسئلہ تلاش کریں"
                                        AppLanguage.ENGLISH -> "Search in book"
                                    },
                                    tint = readerTheme.text,
                                    modifier = Modifier.size(20.dp)
                                )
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
                                    modifier = Modifier.size(20.dp)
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
                                                AppLanguage.BANGLA -> "এই অংশটি কপি করা হয়েছে"
                                                AppLanguage.URDU -> "یہ حصہ کاپی ہو گیا"
                                                AppLanguage.ENGLISH -> "Section copied"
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
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = { currentChapter?.let { onToggleBookmark(it.id) } },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("book_reader_bookmark_btn")
                            ) {
                                Icon(
                                    imageVector = if (isCurrentBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (isCurrentBookmarked) readerTheme.accent else readerTheme.text,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = onOpenBookAi,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("book_reader_ai_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = when (lang) {
                                        AppLanguage.BANGLA -> "এই বই নিয়ে প্রশ্ন"
                                        AppLanguage.URDU -> "اس کتاب پر سوال"
                                        AppLanguage.ENGLISH -> "Ask AI"
                                    },
                                    tint = readerTheme.accent,
                                    modifier = Modifier.size(19.dp)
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
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Thin live reading progress indicator bar
                    val readProgress = if (totalPages > 1) {
                        ((pagerState.currentPage + 1).toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
                    } else 1f
                    LinearProgressIndicator(
                        progress = { readProgress },
                        color = readerTheme.accent,
                        trackColor = readerTheme.divider.copy(alpha = 0.35f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .testTag("book_reader_progress_bar")
                    )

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
                                // Font Style switcher
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val fontChoices = listOf(
                                        "default" to when (lang) {
                                            AppLanguage.BANGLA -> "স্ট্যান্ডার্ড"
                                            AppLanguage.URDU -> "معیاری"
                                            AppLanguage.ENGLISH -> "Standard"
                                        },
                                        "serif" to when (lang) {
                                            AppLanguage.BANGLA -> "ক্লাসিক"
                                            AppLanguage.URDU -> "کلاسک"
                                            AppLanguage.ENGLISH -> "Serif"
                                        },
                                        "sans" to when (lang) {
                                            AppLanguage.BANGLA -> "ক্লিন"
                                            AppLanguage.URDU -> "سادہ"
                                            AppLanguage.ENGLISH -> "Clean"
                                        }
                                    )
                                    fontChoices.forEach { (key, label) ->
                                        val selected = readerFontStyleKey == key
                                        Surface(
                                            onClick = { readerFontStyleKey = key },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) readerTheme.accent.copy(alpha = 0.16f) else readerTheme.bg,
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) readerTheme.accent else readerTheme.divider
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("book_reader_font_style_$key")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = label,
                                                    fontFamily = when (key) {
                                                        "serif" -> FontFamily.Serif
                                                        "sans" -> FontFamily.SansSerif
                                                        else -> FontFamily.Default
                                                    },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) readerTheme.accent else readerTheme.text,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                                // Reading Direction Toggle: Continuous PDF Vertical Scroll vs Horizontal Page Flip
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        true to when (lang) {
                                            AppLanguage.BANGLA -> "লম্বালম্বি (PDF স্ক্রল)"
                                            AppLanguage.URDU -> "عمودی اسکرول (PDF)"
                                            AppLanguage.ENGLISH -> "Vertical (PDF Scroll)"
                                        },
                                        false to when (lang) {
                                            AppLanguage.BANGLA -> "ডান-বাম (পৃষ্ঠা উল্টানো)"
                                            AppLanguage.URDU -> "بائیں دائیں (صفحہ)"
                                            AppLanguage.ENGLISH -> "Left/Right Flip"
                                        }
                                    ).forEach { (isVertical, label) ->
                                        val selected = verticalPdfScrollMode == isVertical
                                        Surface(
                                            onClick = { verticalPdfScrollMode = isVertical },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) readerTheme.accent else readerTheme.bg,
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) readerTheme.accent else readerTheme.divider
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag(if (isVertical) "book_reader_mode_vertical" else "book_reader_mode_horizontal")
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) Color.White else readerTheme.text,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // PDF-Style Framed Horizontal Paginated Reader + Right-Side Vertical Page Scrubber
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .let { if (isFullScreenChromeHidden) it.statusBarsPadding() else it }
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                if (verticalPdfScrollMode) {
                    LazyColumn(
                        state = verticalListState,
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = if (!isFullScreenChromeHidden && totalPages > 1) 24.dp else 12.dp,
                            top = 10.dp,
                            bottom = 28.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("full_screen_book_vertical_list")
                    ) {
                        itemsIndexed(pages, key = { idx, _ -> "vpage_$idx" }) { _, page ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = readerTheme.bg,
                                shadowElevation = 2.dp,
                                border = BorderStroke(1.dp, readerTheme.divider.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .widthIn(max = 740.dp)
                                    .fillMaxWidth()
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onTap = { isFullScreenChromeHidden = !isFullScreenChromeHidden }
                                        )
                                    }
                            ) {
                                SelectionContainer {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = collection.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = readerTheme.muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${formatDigits(page.pageNumber, lang)} / ${formatDigits(totalPages, lang)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = readerTheme.accent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        HorizontalDivider(color = readerTheme.divider.copy(alpha = 0.5f))
                                        when (page) {
                                            is ReaderBookPage.TitleCoverPage -> {
                                                Text(
                                                    text = collection.title,
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    color = readerTheme.text,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                                )
                                                if (collection.subtitle.isNotBlank()) {
                                                    Text(
                                                        text = collection.subtitle,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = readerTheme.muted,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.BANGLA -> "নিচে স্ক্রল করে PDF-এর মতো পুরো বই পড়ুন • ডান-বাম মোড উপরে 'Aa' থেকে বদলাতে পারবেন"
                                                        AppLanguage.URDU -> "نیچے اسکرول کر کے پوری کتاب پڑھیں"
                                                        AppLanguage.ENGLISH -> "Scroll vertically like a PDF • Switch to flip mode under Aa"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = readerTheme.accent,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                                                )
                                                if (savedStartPage > 0) {
                                                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                                        Surface(
                                                            onClick = { scope.launch { verticalListState.animateScrollToItem(savedStartPage) } },
                                                            shape = CircleShape,
                                                            color = readerTheme.accent,
                                                            modifier = Modifier.heightIn(min = 48.dp)
                                                        ) {
                                                            Text(
                                                                text = if (lang == AppLanguage.URDU) "پڑھنا جاری رکھیں" else "পড়া চালিয়ে যান",
                                                                color = Color.White,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            is ReaderBookPage.ChapterContentPage -> {
                                                val ch = page.chapter
                                                val isQuranChapter = collection.id == "panj_surah" ||
                                                    "surah" in ch.title.lowercase() ||
                                                    "সূরা" in ch.title
                                                if (page.showChapterHeading && ch.title.isNotBlank()) {
                                                    Text(
                                                        text = ch.title,
                                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 26.sp),
                                                        color = readerTheme.accent,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                                if (page.showArabicBlock && ch.arabic.isNotBlank()) {
                                                    if (haizActive && isQuranChapter) {
                                                        HaizMaskedArabicChip(lang = lang)
                                                    } else {
                                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                            Text(
                                                                text = ch.arabic,
                                                                fontFamily = fonts.arabic,
                                                                fontSize = arabicSp.sp,
                                                                lineHeight = arabicLineHeightSp.sp,
                                                                color = readerTheme.text,
                                                                textAlign = TextAlign.Right,
                                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                page.bodyParagraphs.forEach { para ->
                                                    val isArabicOrUrdu = remember(para) { looksMostlyArabic(para) }
                                                    if (isArabicOrUrdu) {
                                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                            Text(
                                                                text = para,
                                                                fontFamily = if ("bahar_e_shariat_ur" in collection.id || lang == AppLanguage.URDU) fonts.urdu else fonts.arabic,
                                                                fontSize = (arabicSp - 2f).coerceIn(18f, 32f).sp,
                                                                lineHeight = ((arabicSp - 2f).coerceIn(18f, 32f) * 1.90f).sp,
                                                                color = readerTheme.text,
                                                                textAlign = TextAlign.Right,
                                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                                            )
                                                        }
                                                    } else {
                                                        val chosenBodyFont = when (readerFontStyleKey) {
                                                            "serif" -> FontFamily.Serif
                                                            "sans" -> FontFamily.SansSerif
                                                            else -> null
                                                        }
                                                        IslamicRichText(
                                                            text = para,
                                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                                fontSize = bodySp.sp,
                                                                lineHeight = (bodySp * 1.78f).sp,
                                                                fontFamily = chosenBodyFont
                                                            ),
                                                            color = readerTheme.text,
                                                            arabicColor = readerTheme.accent,
                                                            textAlign = TextAlign.Start,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("full_screen_book_pager")
                ) { pageIdx ->
                    val page = pages[pageIdx]
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 12.dp,
                                end = if (!isFullScreenChromeHidden && totalPages > 1) 24.dp else 12.dp,
                                top = 10.dp,
                                bottom = 10.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Authentic 4-Sided Framed PDF Sheet
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = readerTheme.bg,
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.2.dp, readerTheme.divider.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .widthIn(max = 740.dp)
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onTap = { isFullScreenChromeHidden = !isFullScreenChromeHidden }
                                    )
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                // Subtle PDF Running Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = collection.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = readerTheme.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${formatDigits(page.pageNumber, lang)} / ${formatDigits(totalPages, lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = readerTheme.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                HorizontalDivider(color = readerTheme.divider.copy(alpha = 0.55f))

                                // Scrollable Page Content Area (inside 4-sided frame)
                                SelectionContainer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        when (page) {
                                            is ReaderBookPage.TitleCoverPage -> {
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = collection.title,
                                                        style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 34.sp),
                                                        color = readerTheme.text,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                    if (collection.subtitle.isNotBlank()) {
                                                        Text(
                                                            text = collection.subtitle,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = readerTheme.muted,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                    Text(
                                                        text = when (lang) {
                                                            AppLanguage.BANGLA -> "${bookMetaCountLabel(collection, orderedChapters.size, lang)} • ${formatDigits(totalPages, lang)} পৃষ্ঠা"
                                                            AppLanguage.URDU -> "${bookMetaCountLabel(collection, orderedChapters.size, lang)} • ${formatDigits(totalPages, lang)} صفحات"
                                                            AppLanguage.ENGLISH -> "${bookMetaCountLabel(collection, orderedChapters.size, lang)} • $totalPages pages"
                                                        },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = readerTheme.muted,
                                                        textAlign = TextAlign.Center
                                                    )

                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 8.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Box(modifier = Modifier.width(56.dp).height(1.dp).background(readerTheme.divider))
                                                        Text("  ✦  ", color = readerTheme.accent, fontSize = 15.sp)
                                                        Box(modifier = Modifier.width(56.dp).height(1.dp).background(readerTheme.divider))
                                                    }

                                                    if (orderedChapters.isEmpty() && isLoadingChapters) {
                                                        Row(
                                                            modifier = Modifier.padding(top = 12.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            CircularProgressIndicator(
                                                                color = readerTheme.accent,
                                                                strokeWidth = 2.5.dp,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                            Text(
                                                                text = when (lang) {
                                                                    AppLanguage.BANGLA -> "কিতাবের অধ্যায়গুলো লোড হচ্ছে..."
                                                                    AppLanguage.URDU -> "کتاب کے ابواب لوڈ ہو رہے ہیں..."
                                                                    AppLanguage.ENGLISH -> "Loading chapters..."
                                                                },
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = readerTheme.muted
                                                            )
                                                        }
                                                    }

                                                    if (haizActive && (collection.id == "panj_surah" || "surah" in collection.id || "quran" in collection.id)) {
                                                        HaizQuranAdabCard(
                                                            lang = lang,
                                                            compact = true,
                                                            modifier = Modifier.padding(top = 4.dp)
                                                        )
                                                    }

                                                    if (savedStartPage > 0) {
                                                        Surface(
                                                            onClick = {
                                                                scope.launch { pagerState.animateScrollToPage(savedStartPage) }
                                                            },
                                                            shape = CircleShape,
                                                            color = readerTheme.accent,
                                                            modifier = Modifier
                                                                .padding(top = 6.dp)
                                                                .heightIn(min = 48.dp)
                                                                .testTag("book_reader_resume_btn")
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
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
                                                                        AppLanguage.BANGLA -> "পড়া চালিয়ে যান"
                                                                        AppLanguage.URDU -> "پڑھنا جاری رکھیں"
                                                                        AppLanguage.ENGLISH -> "Continue Reading"
                                                                    },
                                                                    style = MaterialTheme.typography.labelLarge,
                                                                    color = Color.White,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }
                                                    } else if (totalPages > 1) {
                                                        Surface(
                                                            onClick = {
                                                                scope.launch { pagerState.animateScrollToPage(1) }
                                                            },
                                                            shape = CircleShape,
                                                            color = readerTheme.accent.copy(alpha = 0.14f),
                                                            border = BorderStroke(1.dp, readerTheme.accent.copy(alpha = 0.4f)),
                                                            modifier = Modifier
                                                                .padding(top = 6.dp)
                                                                .heightIn(min = 48.dp)
                                                                .testTag("book_reader_start_btn")
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Text(
                                                                    text = when (lang) {
                                                                        AppLanguage.BANGLA -> "পড়া শুরু করুন"
                                                                        AppLanguage.URDU -> "پڑھنا شروع کریں"
                                                                        AppLanguage.ENGLISH -> "Start Reading"
                                                                    },
                                                                    style = MaterialTheme.typography.labelLarge,
                                                                    color = readerTheme.accent,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                                Icon(
                                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                                    contentDescription = null,
                                                                    tint = readerTheme.accent,
                                                                    modifier = Modifier.size(18.dp)
                                                                )
                                                            }
                                                        }
                                                    }

                                                    Text(
                                                        text = when (lang) {
                                                            AppLanguage.BANGLA -> "ডান-বাম সোয়াইপ করে পৃষ্ঠা উল্টান • ট্যাপ করলে ফুল-স্ক্রিন হবে"
                                                            AppLanguage.URDU -> "بائیں دائیں سوائپ سے صفحہ پلٹیں • ٹیپ سے فل اسکرین"
                                                            AppLanguage.ENGLISH -> "Swipe left/right to turn pages • Tap anywhere for fullscreen"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = readerTheme.muted,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(top = 10.dp)
                                                    )
                                                }
                                            }

                                            is ReaderBookPage.ChapterContentPage -> {
                                                val ch = page.chapter
                                                val isQuranChapter = collection.id == "panj_surah" ||
                                                    "surah" in ch.title.lowercase() ||
                                                    "সূরা" in ch.title
                                                if (page.showChapterHeading && ch.title.isNotBlank()) {
                                                    Column(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        val headingText = if (page.totalParts > 1) {
                                                            "${ch.title} (${formatDigits(page.partIndex, lang)}/${formatDigits(page.totalParts, lang)})"
                                                        } else {
                                                            ch.title
                                                        }
                                                        Text(
                                                            text = headingText,
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                fontSize = 18.sp,
                                                                lineHeight = 26.sp
                                                            ),
                                                            color = readerTheme.accent,
                                                            fontWeight = FontWeight.Bold,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .width(44.dp)
                                                                .height(1.5.dp)
                                                                .background(readerTheme.accent.copy(alpha = 0.45f))
                                                        )
                                                    }
                                                }

                                                if (page.showArabicBlock && ch.arabic.isNotBlank()) {
                                                    if (haizActive && isQuranChapter) {
                                                        HaizMaskedArabicChip(lang = lang)
                                                    } else {
                                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                            Text(
                                                                text = ch.arabic,
                                                                fontFamily = fonts.arabic,
                                                                fontSize = arabicSp.sp,
                                                                lineHeight = arabicLineHeightSp.sp,
                                                                color = readerTheme.text,
                                                                textAlign = TextAlign.Right,
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                page.bodyParagraphs.forEach { para ->
                                                    val isArabicOrUrdu = remember(para) { looksMostlyArabic(para) }
                                                    if (isArabicOrUrdu) {
                                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                            Text(
                                                                text = para,
                                                                fontFamily = if ("bahar_e_shariat_urdu" in collection.id || lang == AppLanguage.URDU) fonts.urdu else fonts.arabic,
                                                                fontSize = (arabicSp - 2f).coerceIn(18f, 32f).sp,
                                                                lineHeight = ((arabicSp - 2f).coerceIn(18f, 32f) * 1.90f).sp,
                                                                color = readerTheme.text,
                                                                textAlign = TextAlign.Right,
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(vertical = 2.dp)
                                                            )
                                                        }
                                                    } else {
                                                        val chosenBodyFont = when (readerFontStyleKey) {
                                                            "serif" -> FontFamily.Serif
                                                            "sans" -> FontFamily.SansSerif
                                                            else -> null
                                                        }
                                                        IslamicRichText(
                                                            text = para,
                                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                                fontSize = bodySp.sp,
                                                                lineHeight = (bodySp * 1.78f).sp,
                                                                fontFamily = chosenBodyFont
                                                            ),
                                                            color = readerTheme.text,
                                                            arabicColor = readerTheme.accent,
                                                            textAlign = TextAlign.Start,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = readerTheme.divider.copy(alpha = 0.45f))
                                // Centered Page Footer Badge
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "— পৃষ্ঠা ${formatDigits(page.pageNumber, lang)} / ${formatDigits(totalPages, lang)} —"
                                            AppLanguage.URDU -> "— صفحہ ${formatDigits(page.pageNumber, lang)} / ${formatDigits(totalPages, lang)} —"
                                            AppLanguage.ENGLISH -> "— Page ${page.pageNumber} of $totalPages —"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = readerTheme.muted,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                // Right-Side Vertical Page Scrubber (Fast PDF Scrollbar + Live Floating Tooltip)
                if (!isFullScreenChromeHidden && totalPages > 1) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight(0.76f)
                            .width(26.dp)
                            .padding(end = 4.dp)
                            .onSizeChanged { scrubberTrackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                            .pointerInput(totalPages) {
                                detectTapGestures { offset ->
                                    val frac = (offset.y / scrubberTrackHeightPx).coerceIn(0f, 1f)
                                    val target = (frac * (totalPages - 1)).roundToInt().coerceIn(0, totalPages - 1)
                                    scope.launch {
                                        if (verticalPdfScrollMode) verticalListState.scrollToItem(target)
                                        else pagerState.scrollToPage(target)
                                    }
                                }
                            }
                            .pointerInput(totalPages) {
                                detectVerticalDragGestures(
                                    onDragStart = { offset ->
                                        scrubberDragging = true
                                        scrubberFraction = (offset.y / scrubberTrackHeightPx).coerceIn(0f, 1f)
                                    },
                                    onVerticalDrag = { change, _ ->
                                        change.consume()
                                        val frac = (change.position.y / scrubberTrackHeightPx).coerceIn(0f, 1f)
                                        scrubberFraction = frac
                                        val target = (frac * (totalPages - 1)).roundToInt().coerceIn(0, totalPages - 1)
                                        scope.launch {
                                            if (verticalPdfScrollMode) verticalListState.scrollToItem(target)
                                            else if (target != pagerState.currentPage) pagerState.scrollToPage(target)
                                        }
                                    },
                                    onDragEnd = { scrubberDragging = false },
                                    onDragCancel = { scrubberDragging = false }
                                )
                            }
                            .testTag("book_reader_page_scrubber")
                    ) {
                        val trackHeightDp = maxHeight
                        val thumbHeightDp = 36.dp
                        val usablePx = with(density) { (trackHeightDp - thumbHeightDp).toPx().coerceAtLeast(1f) }
                        val thumbOffsetPx = (activeScrubberFraction * usablePx).roundToInt()

                        // Thin track line
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .width(3.dp)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(readerTheme.divider.copy(alpha = 0.55f))
                        )

                        // Draggable Pill Thumb
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset { IntOffset(0, thumbOffsetPx) }
                                .width(10.dp)
                                .height(thumbHeightDp)
                                .clip(CircleShape)
                                .background(readerTheme.accent)
                                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                        )

                        // Live page tooltip when scrubbing
                        if (scrubberDragging) {
                            val activePg = (activeScrubberFraction * (totalPages - 1)).roundToInt().coerceIn(0, totalPages - 1) + 1
                            Surface(
                                shape = CircleShape,
                                color = readerTheme.accent,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset { IntOffset(with(density) { (-30).dp.roundToPx() }, thumbOffsetPx) }
                            ) {
                                Text(
                                    text = "${formatDigits(activePg, lang)}/${formatDigits(totalPages, lang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Floating Exit-Fullscreen chip when chrome is hidden
                if (isFullScreenChromeHidden) {
                    Surface(
                        onClick = { isFullScreenChromeHidden = false },
                        shape = CircleShape,
                        color = readerTheme.barBg.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, readerTheme.divider),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 14.dp)
                            .size(48.dp)
                            .testTag("book_reader_exit_fullscreen_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.FullscreenExit,
                                contentDescription = "Show toolbar",
                                tint = readerTheme.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Compact Bottom PDF Navigation Bar
            AnimatedVisibility(
                visible = !isFullScreenChromeHidden && totalPages > 1,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    color = readerTheme.barBg,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                if (pagerState.currentPage > 0) {
                                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                                }
                            },
                            enabled = pagerState.currentPage > 0,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("book_reader_prev_page_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous page",
                                tint = if (pagerState.currentPage > 0) readerTheme.accent else readerTheme.muted.copy(alpha = 0.4f)
                            )
                        }

                        val progressPct = if (totalPages > 0) {
                            (((pagerState.currentPage + 1).toFloat() / totalPages.toFloat()) * 100f).roundToInt()
                        } else 100
                        Surface(
                            onClick = {
                                jumpPageInput = (pagerState.currentPage + 1).toString()
                                showJumpPageDialog = true
                            },
                            shape = CircleShape,
                            color = readerTheme.accent.copy(alpha = 0.12f),
                            border = BorderStroke(0.9.dp, readerTheme.accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("book_reader_jump_page_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "পৃষ্ঠা ${formatDigits(pagerState.currentPage + 1, lang)} / ${formatDigits(totalPages, lang)} (${formatDigits(progressPct, lang)}%)"
                                        AppLanguage.URDU -> "صفحہ ${formatDigits(pagerState.currentPage + 1, lang)} / ${formatDigits(totalPages, lang)} (${formatDigits(progressPct, lang)}%)"
                                        AppLanguage.ENGLISH -> "Page ${pagerState.currentPage + 1} / $totalPages ($progressPct%)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = readerTheme.accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { isFullScreenChromeHidden = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("book_reader_fullscreen_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Fullscreen,
                                    contentDescription = "Fullscreen mode",
                                    tint = readerTheme.muted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (pagerState.currentPage < totalPages - 1) {
                                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                                    }
                                },
                                enabled = pagerState.currentPage < totalPages - 1,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("book_reader_next_page_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next page",
                                    tint = if (pagerState.currentPage < totalPages - 1) readerTheme.accent else readerTheme.muted.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showJumpPageDialog) {
        var sliderPage by remember(totalPages) {
            mutableFloatStateOf((pagerState.currentPage + 1).toFloat())
        }
        AlertDialog(
            onDismissRequest = { showJumpPageDialog = false },
            containerColor = readerTheme.barBg,
            title = {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "নির্দিষ্ট পৃষ্ঠায় যান"
                        AppLanguage.URDU -> "مطلوبہ صفحے پر جائیں"
                        AppLanguage.ENGLISH -> "Jump to Page"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = readerTheme.text,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = jumpPageInput,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() }.take(5)
                            jumpPageInput = filtered
                            filtered.toIntOrNull()?.let { n ->
                                sliderPage = n.coerceIn(1, totalPages).toFloat()
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "পৃষ্ঠা নম্বর (১–${formatDigits(totalPages, lang)})"
                                    AppLanguage.URDU -> "صفحہ نمبر (1–$totalPages)"
                                    AppLanguage.ENGLISH -> "Page number (1–$totalPages)"
                                }
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = readerTheme.accent,
                            unfocusedBorderColor = readerTheme.divider,
                            focusedTextColor = readerTheme.text,
                            unfocusedTextColor = readerTheme.text
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("book_reader_jump_page_input")
                    )
                    if (totalPages > 1) {
                        Slider(
                            value = sliderPage,
                            onValueChange = {
                                sliderPage = it
                                jumpPageInput = it.roundToInt().coerceIn(1, totalPages).toString()
                            },
                            valueRange = 1f..totalPages.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = readerTheme.accent,
                                activeTrackColor = readerTheme.accent
                            )
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = (jumpPageInput.toIntOrNull() ?: sliderPage.roundToInt())
                            .coerceIn(1, totalPages) - 1
                        showJumpPageDialog = false
                        scope.launch { pagerState.scrollToPage(target) }
                    },
                    modifier = Modifier.testTag("book_reader_jump_page_go_btn")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "যান"
                            AppLanguage.URDU -> "جائیں"
                            AppLanguage.ENGLISH -> "Go"
                        },
                        color = readerTheme.accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpPageDialog = false }) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "বাতিল"
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                        },
                        color = readerTheme.muted
                    )
                }
            }
        )
    }

    if (showTocDialog) {
        val rawTocQuery = remember(tocQuery) { tocQuery.trim() }
        val normQuery = remember(tocQuery) { normalizeReaderSearchQuery(tocQuery) }
        val filteredToc = remember(orderedChapters, rawTocQuery) {
            if (rawTocQuery.isEmpty()) orderedChapters.mapIndexed { i, c -> i to c }
            else orderedChapters.mapIndexedNotNull { i, c ->
                val score = FuzzySearchEngine.scoreCandidate(
                    rawQuery = rawTocQuery,
                    title = c.title,
                    body = c.body,
                    arabic = c.arabic,
                    source = c.source,
                    keywords = c.keywords
                )
                if (score > 0) Triple(i, c, score) else null
            }.sortedByDescending { it.third }.map { it.first to it.second }
        }
        AlertDialog(
            onDismissRequest = { showTocDialog = false },
            containerColor = readerTheme.barBg,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "সূচিপত্র ও মাসআলা অনুসন্ধান"
                            AppLanguage.URDU -> "فہرستِ ابواب و تلاش"
                            AppLanguage.ENGLISH -> "Contents & Topic Search"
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
                        trailingIcon = {
                            if (tocQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { tocQuery = "" },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear",
                                        tint = readerTheme.muted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "মাসআলা বা বিষয় খুঁজুন..."
                                    AppLanguage.URDU -> "مسئلہ یا موضوع تلاش کریں..."
                                    AppLanguage.ENGLISH -> "Search masala or topic..."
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
                if (filteredToc.isEmpty()) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "কোনো মিল পাওয়া যায়নি"
                            AppLanguage.URDU -> "کوئی نتیجہ نہیں ملا"
                            AppLanguage.ENGLISH -> "No matching sections found"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = readerTheme.muted,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(filteredToc, key = { _, pair -> "rtoc_${pair.second.id}" }) { _, (origIdx, ch) ->
                            val isCurrent = origIdx == currentChapterIdx
                            val targetPageIdx = remember(pages, chapterStartPages, origIdx, normQuery) {
                                if (normQuery.isNotEmpty()) {
                                    val matchedPage = pages.indexOfFirst { p ->
                                        p is ReaderBookPage.ChapterContentPage &&
                                            p.chapterIdx == origIdx &&
                                            (p.bodyParagraphs.any { normalizeReaderSearchQuery(it).contains(normQuery) } ||
                                                normalizeReaderSearchQuery(p.chapter.arabic).contains(normQuery))
                                    }
                                    if (matchedPage >= 0) matchedPage else (chapterStartPages[origIdx] ?: 0)
                                } else {
                                    chapterStartPages[origIdx] ?: 0
                                }
                            }
                            val snippet = remember(ch.body, normQuery) {
                                if (normQuery.isEmpty()) "" else extractSearchSnippet(ch.body, normQuery)
                            }
                            Surface(
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(targetPageIdx.coerceIn(0, totalPages - 1))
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
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = ch.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = readerTheme.text,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (snippet.isNotBlank()) {
                                            Text(
                                                text = snippet,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = readerTheme.muted,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Text(
                                        text = formatDigits(targetPageIdx + 1, lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = readerTheme.muted
                                    )
                                }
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

private fun normalizeReaderSearchQuery(raw: String): String = raw
    .trim()
    .lowercase()
    .replace("য়", "য়")
    .replace("ড়", "ড়")
    .replace("ঢ়", "ঢ়")
    .replace("নামাজ", "নামায")
    .replace("দোয়া", "দোয়া")
    .replace("ওজু", "অযু")
    .replace("অজু", "অযু")
    .replace("ওযু", "অযু")
    .replace("জানাজা", "জানাযা")
    .replace("কাজা", "কাযা")
    .replace("জাদু", "যাদু")

private fun extractSearchSnippet(body: String, normQuery: String): String {
    if (body.isBlank() || normQuery.isBlank()) return ""
    val normalizedBody = normalizeReaderSearchQuery(body)
    val idx = normalizedBody.indexOf(normQuery)
    if (idx < 0) return ""
    val start = (idx - 35).coerceAtLeast(0)
    val end = (idx + normQuery.length + 65).coerceAtMost(body.length)
    val slice = body.substring(start, end).replace('\n', ' ').trim()
    return buildString {
        if (start > 0) append("…")
        append(slice)
        if (end < body.length) append("…")
    }
}

private fun looksUrduOnlyHeading(text: String): Boolean {
    if (text.length < 8) return false
    val urduSpecificChars = setOf('پ', 'چ', 'ژ', 'گ', 'ٹ', 'ڈ', 'ڑ', 'ے', 'ہ', 'ھ', 'ک', 'ی')
    var urduCount = 0
    var hasBanglaOrLatin = false
    for (ch in text) {
        when {
            ch in urduSpecificChars -> urduCount++
            ch in '\u0980'..'\u09FF' || ch in 'A'..'Z' || ch in 'a'..'z' -> hasBanglaOrLatin = true
        }
    }
    return !hasBanglaOrLatin && urduCount >= 2 && looksMostlyArabic(text)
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
