package com.example.ui.screens

import com.example.ui.theme.contrastOnAccent

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.derivedStateOf
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.layout.ContentScale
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
import com.example.data.model.IslamicContentBank
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajItem
import com.example.data.repository.ChapterTranslationResult
import com.example.data.repository.TranslatedBookChapter
import com.example.i18n.formatDigits
import com.example.ui.components.HaizMaskedArabicChip
import com.example.ui.components.HaizQuranAdabCard
import com.example.ui.components.IslamicRichText
import com.example.ui.components.isHaizModeActive
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.rememberBookCoverBitmap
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

private val BOOK_TITLE_MONTH_PREFIX_REGEX = Regex(
    """^(মুহাররম|মহররম|সফর|রবিউল\s*আউ[য়য়]াল|রবিউস\s*সানি|রবিউল\s*আখের|জমাদিউল\s*আউ[য়য়]াল|জমাদিউস\s*সানি|জমাদিউল\s*উখরা|রজব|শাবান|শা[’']?বান|রম[যজ]ান|শা[ওয]য়াল|শাওয়াল|জিলকদ|জিলক্বদ|জিলহজ|জিলহজ্জ|যিলহজ্জ|محرم|صفر|ربیع\s*الاول|ربیع\s*الثانی|جمادی\s*الاولی|جمادی\s*الاخری|رجب|شعبان|رمضان|شوال|ذو\s*القعدہ|ذو\s*الحجہ)\s*[:ঃ—\-–]\s*"""
)

private val BOOK_TITLE_NOISE_REGEX = Regex(
    """\s*\((বাংলা\s*(ফাইনাল|ফাইল|অনুবাদ\s*ও\s*নোট|অনুবাদ|নোট)|اردو\s*(فائنل|ترجمہ\s*و\s*نوٹس|نوٹس)|এআই\s*অনূদিত)\)\s*"""
)

private val BOOK_TITLE_PUNCT_REGEX = Regex("""[•|:ঃ]""")
private val BOOK_MULTI_SPACE_REGEX = Regex("""\s{2,}""")
private val CLEAN_TITLE_CACHE = java.util.concurrent.ConcurrentHashMap<String, String>()
private val CLEAN_SUBTITLE_CACHE = java.util.concurrent.ConcurrentHashMap<String, String>()

internal fun cleanBookDisplayTitle(collection: RuhaniCollectionMeta): String {
    val raw = collection.title
    val key = "${collection.id}\u0000$raw"
    CLEAN_TITLE_CACHE[key]?.let { return it }
    var title = raw.trim()
    title = BOOK_TITLE_NOISE_REGEX.replace(title, " ").trim()
    title = BOOK_TITLE_MONTH_PREFIX_REGEX.replace(title, "").trim()
    title = BOOK_TITLE_PUNCT_REGEX.replace(title, " ")
    title = BOOK_MULTI_SPACE_REGEX.replace(title, " ")
        .trim(' ', '•', '|', '—', '-', ':', 'ঃ', '*')
    val result = title.ifBlank { raw.trim() }
    if (CLEAN_TITLE_CACHE.size < 1024) CLEAN_TITLE_CACHE[key] = result
    return result
}

private val URDU_BOOK_HELP_SUBTITLES: Map<String, String> = mapOf(
    "bahar_e_shariat_ur_vol1" to "বাহারে শরীয়ত ১ম খণ্ড (উর্দু মূল)",
    "bahar_e_shariat_ur_vol2" to "বাহারে শরীয়ত ২য় খণ্ড (উর্দু মূল)",
    "bahar_e_shariat_ur_vol3" to "বাহারে শরীয়ত ৩য় খণ্ড (উর্দু মূল)",
    "hadith_note_chahal_ahadees_ur" to "ফয়যানে চেহেল হাদীস — ৪০টি হাদীস (উর্দু)",
    "hadith_note_40_farameen_ur" to "৪০ ফরমান-এ-মুস্তফা ﷺ (উর্দু)",
    "hadith_note_anwaar_ul_hadees_ur" to "আনওয়ারুল হাদীস — খণ্ড ১–৩ (উর্দু)",
    "hadith_note_riaz_us_saliheen_v1_ur" to "ফয়যানে রিয়াদুস সালিহীন ১ম খণ্ড (উর্দু)"
)

internal fun cleanBookDisplaySubtitle(collection: RuhaniCollectionMeta): String {
    val raw = collection.subtitle
    val key = "${collection.id}\u0000$raw"
    CLEAN_SUBTITLE_CACHE[key]?.let { return it }
    var sub = raw.trim()
    sub = BOOK_TITLE_NOISE_REGEX.replace(sub, " ").trim()
    sub = sub.replace("এটি এআই দ্বারা অনূদিত।", "")
        .replace("এটি এআই দ্বারা অনূদিত", "")
    sub = BOOK_MULTI_SPACE_REGEX.replace(sub, " ")
        .trim(' ', '•', '|', '—', '-', '।')
    val bnHelp = URDU_BOOK_HELP_SUBTITLES[collection.id]
    val result = if (bnHelp != null && !sub.any { it in '\u0980'..'\u09FF' }) {
        bnHelp
    } else {
        sub
    }
    if (CLEAN_SUBTITLE_CACHE.size < 1024) CLEAN_SUBTITLE_CACHE[key] = result
    return result
}

internal fun isAiTranslatedBook(collection: RuhaniCollectionMeta): Boolean {
    val id = collection.id.lowercase()
    val raw = "${collection.title} ${collection.subtitle}"
    return id.contains("_bn") ||
        id.startsWith("hadith_note_") ||
        raw.contains("অনুবাদ") ||
        raw.contains("অনূদিত") ||
        raw.contains("এআই")
}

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
    BookCoverPalette(Color(0xFFB5326B), Color(0xFF561534), Color(0xFF3A0D23), Color(0xFFF8D6E4)),
    // 7: Forest Jade Olive
    BookCoverPalette(Color(0xFF2E6F40), Color(0xFF13331D), Color(0xFF0B2112), Color(0xFFEAD38E)),
    // 8: Terracotta Rust Bronze
    BookCoverPalette(Color(0xFF9E472A), Color(0xFF471C0F), Color(0xFF2E1108), Color(0xFFF4D392)),
    // 9: Midnight Slate Indigo
    BookCoverPalette(Color(0xFF34497A), Color(0xFF141E38), Color(0xFF0C1324), Color(0xFFE5CE92))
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
        isWomenBookIdOrTitle(id, col.title) -> BOOK_COVER_PALETTES[6]
        id.startsWith("bahar_e_shariat_") -> BOOK_COVER_PALETTES[5]
        id.startsWith("hadith_note_") -> BOOK_COVER_PALETTES[9]
        id.startsWith("namaz_") || "witr" in id || "ahkam" in id -> BOOK_COVER_PALETTES[2]
        id in setOf("rog_chikitsa", "osustho_abid", "gharelu_ilaj", "rohani_tibbi_ilaj", "methi_50", "tandrust_formula") -> BOOK_COVER_PALETTES[1]
        "durood" in id || "istighfar" in id || "qaseeda" in id -> BOOK_COVER_PALETTES[4]
        isAmalCollectionId(id) -> BOOK_COVER_PALETTES[if (abs(id.hashCode()) % 2 == 0) 0 else 7]
        id.startsWith("muharram_") -> BOOK_COVER_PALETTES[3]
        id.startsWith("ramadan_") -> BOOK_COVER_PALETTES[0]
        id.startsWith("rabiul_awwal_") -> BOOK_COVER_PALETTES[4]
        id.startsWith("safar_") || id.startsWith("rabiul_akhir_") -> BOOK_COVER_PALETTES[8]
        id.startsWith("rajab_") || id.startsWith("shaban_") -> BOOK_COVER_PALETTES[5]
        id.startsWith("zilhajj_") || id.startsWith("shawwal_") -> BOOK_COVER_PALETTES[1]
        else -> {
            val nonWomenIndices = listOf(0, 1, 2, 3, 4, 5, 7, 8, 9)
            BOOK_COVER_PALETTES[nonWomenIndices[abs(id.hashCode()) % nonWomenIndices.size]]
        }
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
        else -> {
            val entries = listOf(
                CoverMotif.CLASSIC_STAR,
                CoverMotif.MUSHAF_BOOK,
                CoverMotif.DUROOD_SUNBURST,
                CoverMotif.NAMAZ_DOME,
                CoverMotif.HIJRI_CRESCENT
            )
            entries[abs(id.hashCode()) % entries.size]
        }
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
    val coverBitmap = rememberBookCoverBitmap(collection.id)
    val displayTitle = remember(collection.id, collection.title) { cleanBookDisplayTitle(collection) }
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
        if (coverBitmap != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    bitmap = coverBitmap,
                    contentDescription = displayTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Subtle physical book spine shadow & crease on left edge + hairline gold border
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(12.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.42f),
                                    Color.White.copy(alpha = 0.14f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                // Subtle dark bottom gradient + clean title/count footer strip for instant scanability
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f),
                                    Color.Black.copy(alpha = 0.90f)
                                )
                            )
                        )
                        .padding(start = 12.dp, end = 8.dp, top = 16.dp, bottom = 7.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp
                            ),
                            color = Color(0xFFFFFBF2),
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = countLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = palette.goldAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            val bookLangTag = collection.language.lowercase()
                            val shortLangBadge = when (bookLangTag) {
                                "ur" -> "UR"
                                "en" -> "EN"
                                else -> "BN"
                            }
                            Surface(
                                shape = CircleShape,
                                color = palette.goldAccent.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = shortLangBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = Color(0xFFFFFBF2),
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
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
                    drawRect(
                        color = palette.spineColor,
                        topLeft = Offset.Zero,
                        size = Size(spineW, size.height)
                    )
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
                        drawCoverMotifArtwork(
                            motif = motif,
                            cx = cx,
                            cy = padY + frameH * 0.54f,
                            frameW = frameW,
                            accent = palette.goldAccent
                        )
                    }
                }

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
                        text = displayTitle,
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
        val totalParts: Int,
        val isChapterEnd: Boolean = false
    ) : ReaderBookPage
}

private fun isArabicLetterOrMark(ch: Char): Boolean {
    val c = ch.code
    return c in 0x0600..0x06FF ||
        c in 0x0750..0x077F ||
        c in 0x08A0..0x08FF ||
        c in 0xFB50..0xFDFF ||
        c in 0xFE70..0xFEFF
}

private fun isSafeParagraphSplitIndex(text: String, splitAfterIdx: Int): Boolean {
    if (splitAfterIdx <= 0 || splitAfterIdx >= text.lastIndex) return true
    // Never split right between two Arabic tokens (keeps honorifics like صَلَّى اللّٰهُ عَلَيْهِ وَآلِهٖ وَسَلَّمَ intact)
    val leftChar = text.substring(0, splitAfterIdx + 1).trimEnd().lastOrNull()
    val rightChar = text.substring(splitAfterIdx + 1).trimStart().firstOrNull()
    if (leftChar != null && rightChar != null && isArabicLetterOrMark(leftChar) && isArabicLetterOrMark(rightChar)) {
        return false
    }
    // Never split inside a short parenthetical (...)
    val lookBackStart = (splitAfterIdx - 90).coerceAtLeast(0)
    val prefix = text.substring(lookBackStart, splitAfterIdx + 1)
    val lastOpen = prefix.lastIndexOf('(')
    val lastClose = prefix.lastIndexOf(')')
    if (lastOpen > lastClose) {
        return false
    }
    return true
}

internal enum class ReaderParagraphKind {
    SUBHEADING,
    REFERENCE,
    ARABIC_VERSE,
    URDU_PROSE,
    BODY
}

private val CITATION_HEADER_REGEX = Regex(
    """^(?:সূত্র|তথ্যসূত্র|রেফারেন্স|পাদটীকা|টীকা|মাসদার|মাখায|উৎস|حوالہ|حاشیہ|تخریج|المرجع\s*السابق|Source|Reference)s?\s*[:ঃ\-–—]?""",
    RegexOption.IGNORE_CASE
)

private val CITATION_KEYWORD_REGEX = Regex(
    """(?:পারা\s*[:ঃ]?|সূরা\s*[:ঃ\-]?|আয়াত|আয়াত|বুখারী|বুখারি|মুসলিম|তিরমিযী|তিরমিজি|আবু\s*দাউদ|নাসাঈ|ইবনে\s*মাজাহ|মুসনাদ|তাফসীর|ফতোয়া|ফতোওয়া|ফাতাওয়া|বাহারে\s*শর[ীি]য়?[াআ]?ত|মিরআত|মিরকাত|হাদীস|হাদিস|খণ্ড|খন্ড|পৃষ্ঠা|পৃ\.|পৃঃ|শামী|হিদায়া|আলমগীরী|হিন্দিয়্যা|হিন্দিয়া|দুররে\s*মুখতার|রদ্দুল\s*মুহতার|ইহইয়া|ওয়াসায়িলে|ওয়াসায়িলে|হাদায়িকে|হাদায়িকে|যওকে\s*নাত|দিওয়ানে|মিশকাত|তাবারানী|বাইহাকী|হাকিম|মুস্তাদরাক|কানযুল|ফয়যানে|ফয়যানে|তাযকিরাত|সীরাতে|সাওয়ানেহে|মলফুযাত|হিলইয়াতুল|শুআবুল|তারগীব|মাজমাউয|দারুল\s*ফিক|দারুল\s*কুতুব|খাযায়িনুল|নূরুল\s*ইরফান|জযবুল\s*কুলুব|নুযহাতুল|রওজুল\s*ফায়িক|বাহজাতুল|মাকাসিদুল|পূর্বোক্ত\s*সূত্র|সংক্ষেপিত|সংক্ষিপ্ত|المرجع\s*السابق|بخاری|مسلم|ترمذی|ابو\s*داؤد|نسائی|ابن\s*ماجہ|مجمع\s*الزوائد|شعب\s*الایمان|الترغیب|رد\s*المحتار|الدر\s*المختار|الفتاوى|تفسیر|حدیث|سورة|مراۃ|بہارِ\s*شریعت|فتاویٰ\s*رضویہ|ملفوظات)""",
    RegexOption.IGNORE_CASE
)

private val CITATION_INSTRUCTION_EXCLUSION_REGEX = Regex(
    """(?:অবশ্যই\s*পড়ুন|আমল\s*করতে\s*থাকুন|ব্যবহার\s*করা\s*যাবে|আমল\s*করুন|গড়গড়া\s*করা\s*যাবে\s*না|পাঠ\s*করুন|অর্থাৎ|উদাহরণস্বরূপ|বিশেষ\s*দ্রষ্টব্য)""",
    RegexOption.IGNORE_CASE
)

private val NUMBERED_FOOTNOTE_REGEX = Regex(
    """^(?:[(*]?[০-৯0-9۰-۹]+[)*.\]]|\*+)\s*.+"""
)

internal fun isStandaloneCitationBlock(rawText: String): Boolean {
    val t = rawText.trim()
    if (t.isBlank() || t.length > 340) return false
    if (CITATION_HEADER_REGEX.containsMatchIn(t)) return true

    val startsParen = t.startsWith("(") || t.startsWith("[") || t.startsWith("*(")
    val endsParen = t.endsWith(")") || t.endsWith("]") || t.endsWith(")।") || t.endsWith(").") ||
        t.endsWith("]।") || t.endsWith("].") || t.endsWith(")۔")
    if (startsParen && endsParen) {
        if (CITATION_INSTRUCTION_EXCLUSION_REGEX.containsMatchIn(t) && !CITATION_KEYWORD_REGEX.containsMatchIn(t)) {
            return false
        }
        val hasCitationKw = CITATION_KEYWORD_REGEX.containsMatchIn(t)
        val hasRefVolPage = Regex("""[০-৯0-9۰-۹]+\s*/\s*[০-৯0-9۰-۹]+|পৃ\.|পৃষ্ঠা|খণ্ড|খন্ড|হাদীস|হাদিস|ص\s*[۰-৯0-9]+|ج\s*[۰-৯0-9]+""").containsMatchIn(t)
        if (hasCitationKw || hasRefVolPage) return true
    }

    if (NUMBERED_FOOTNOTE_REGEX.matches(t) && t.length <= 260 && CITATION_KEYWORD_REGEX.containsMatchIn(t)) {
        return true
    }
    return false
}

internal fun splitTrailingAndInlineCitations(paragraph: String): List<String> {
    val trimmed = paragraph.trim()
    if (trimmed.isEmpty()) return emptyList()
    if (isStandaloneCitationBlock(trimmed)) return listOf(trimmed)

    // Split "...।" followed by a parenthetical citation (optionally followed by another sentence)
    val pattern = Regex("""([।?!\.۔]["”’'\)]?)[ \t]+(\([^()\n]{4,240}\)[।\.۔]?)""")
    val out = mutableListOf<String>()
    var cursor = 0
    for (match in pattern.findAll(trimmed)) {
        val cit = match.groupValues[2].trim()
        if (!isStandaloneCitationBlock(cit)) continue
        val endOfBody = match.range.first + match.groupValues[1].length
        val bodyPart = trimmed.substring(cursor, endOfBody).trim()
        if (bodyPart.isNotEmpty()) out += bodyPart
        out += cit
        cursor = match.range.last + 1
    }
    if (cursor == 0) return listOf(trimmed)
    val tail = trimmed.substring(cursor).trim()
    if (tail.isNotEmpty()) out += tail
    return out
}

internal fun isSubheadingBlock(rawText: String, nextPara: String? = null): Boolean {
    val raw = rawText.trim()
    if (raw.isEmpty() || raw.length > 88) return false
    if (raw.startsWith("### ") || raw.startsWith("## ") || raw.startsWith("# ")) return true
    if (isStandaloneCitationBlock(raw)) return false
    if (raw.startsWith("•") || raw.startsWith("●") || raw.startsWith("-") || raw.startsWith("*")) return false
    if (raw.startsWith("(") || raw.startsWith("[")) return false
    val last = raw.lastOrNull() ?: return false
    if (last in setOf('।', '۔', '.', ',', '?', '!', '؟', ';')) return false
    if (looksMostlyArabic(raw)) return false
    // Recognise explicit topic/hadith/masala headings or colon-terminated short titles when followed by body
    val looksLikeTopicLabel = Regex(
        """^(?:হাদিস|হাদীস|মাসআলা|মাসয়ালা|ফযীলত|ফজিলত|অধ্যায়|অধ্যায়|পরিচ্ছেদ|পর্ব|বিষয়|বিষয়|উপসংহার|ব্যাখ্যা|সতর্কতা|শিক্ষা|উপকারিতা|প্রশ্ন|حدیث|مسئلہ|فصل|باب|نوٹ)\b"""
    ).containsMatchIn(raw)
    if (looksLikeTopicLabel) return true
    if (last == ':' || last == 'ঃ') {
        return raw.length <= 68 && !raw.contains('।') && nextPara != null
    }
    // Clean standalone title line (e.g. concise phrase with no terminal sentence punctuation) followed by a longer paragraph
    val words = raw.split(Regex("""\s+""")).size
    return words in 2..9 && raw.length in 6..58 && nextPara != null && nextPara.length >= 45
}

internal fun classifyReaderParagraph(
    para: String,
    lang: AppLanguage,
    nextPara: String? = null
): ReaderParagraphKind {
    if (isStandaloneCitationBlock(para)) return ReaderParagraphKind.REFERENCE
    val scriptKind = com.example.util.MixedScriptBidiHelper.detectScriptKind(para, lang)
    if (scriptKind == com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE) {
        return ReaderParagraphKind.ARABIC_VERSE
    }
    if (scriptKind == com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE) {
        // Explicit Urdu headings starting with ### or حديث نمبر
        val cleaned = para.trim()
        if (cleaned.startsWith("### ") || cleaned.startsWith("## ") ||
            (cleaned.length <= 72 && Regex("""^(?:حدیث|مسئلہ|فصل|باب)\b""").containsMatchIn(cleaned) && !cleaned.endsWith("۔"))
        ) {
            return ReaderParagraphKind.SUBHEADING
        }
        return ReaderParagraphKind.URDU_PROSE
    }
    if (isSubheadingBlock(para, nextPara)) return ReaderParagraphKind.SUBHEADING
    return ReaderParagraphKind.BODY
}

private fun normalizeSoftLineBreaks(body: String): List<String> {
    val hardParagraphs = body.split(Regex("""\r?\n\s*\r?\n+"""))
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    val sentenceEndChars = setOf('।', '۔', '.', '?', '!', '؟', ':', 'ঃ', '—', '–', ';')
    val result = mutableListOf<String>()

    for (para in hardParagraphs) {
        val lines = para.split(Regex("""\r?\n"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (lines.size <= 1) {
            result += splitTrailingAndInlineCitations(para)
            continue
        }
        val merged = StringBuilder(lines.first())
        for (i in 1 until lines.size) {
            val prev = merged.toString().trimEnd()
            val next = lines[i]
            val prevLast = prev.lastOrNull()
            val nextFirst = next.firstOrNull()
            val prevIsHeading = prev.startsWith("### ") || prev.startsWith("## ") || prev.startsWith("# ")
            val nextIsHeading = next.startsWith("### ") || next.startsWith("## ") || next.startsWith("# ")
            val nextStartsStruct = nextIsHeading ||
                next.startsWith("•") ||
                next.startsWith("●") ||
                next.startsWith("-") ||
                next.startsWith("*") ||
                next.startsWith("(") ||
                next.startsWith("[") ||
                next.startsWith("সূত্র:") ||
                next.startsWith("তথ্যসূত্র:") ||
                next.startsWith("রেফারেন্স:") ||
                next.startsWith("حوالہ:") ||
                Regex("""^[০-৯0-9]+[\.\):।]""").containsMatchIn(next)
            val prevBaseArabicLen = prev.count { it in '\u0621'..'\u064A' || it in '\u066E'..'\u06D3' }
            val nextBaseArabicLen = next.count { it in '\u0621'..'\u064A' || it in '\u066E'..'\u06D3' }
            val prevIsStandaloneArabic = prev.isNotBlank() &&
                prevBaseArabicLen >= 18 &&
                prev.none { it in '\u0980'..'\u09FF' || it in 'A'..'Z' || it in 'a'..'z' }
            val nextIsStandaloneArabic = next.isNotBlank() &&
                nextBaseArabicLen >= 18 &&
                next.none { it in '\u0980'..'\u09FF' || it in 'A'..'Z' || it in 'a'..'z' }
            val isHeadingBreak = prevIsHeading || (
                prev.length <= 36 && prevLast != null && !prevIsStandaloneArabic &&
                    !prev.endsWith(",") && !prev.endsWith("ও") && !prev.endsWith("এবং") && !prev.endsWith("যে") &&
                    !isArabicLetterOrMark(prevLast)
                )
            val nextContinuesBanglaAfterHonorific = prevLast != null &&
                isArabicLetterOrMark(prevLast) &&
                !prevIsStandaloneArabic &&
                nextFirst != null &&
                (nextFirst in '\u0980'..'\u09FF' || nextFirst in 'A'..'Z' || nextFirst in 'a'..'z')

            val shouldMerge = prevLast != null &&
                prevLast !in sentenceEndChars &&
                !prevIsHeading &&
                !nextStartsStruct &&
                !prevIsStandaloneArabic &&
                !nextIsStandaloneArabic &&
                (nextContinuesBanglaAfterHonorific || !isHeadingBreak)

            if (shouldMerge) {
                merged.append(' ').append(next)
            } else {
                result += splitTrailingAndInlineCitations(merged.toString().trim())
                merged.clear()
                merged.append(next)
            }
        }
        if (merged.isNotEmpty()) {
            result += splitTrailingAndInlineCitations(merged.toString().trim())
        }
    }
    return result
}

private fun organizeReaderParagraphs(body: String, maxCharsPerPara: Int = 620): List<String> {
    if (body.isBlank()) return emptyList()
    val rawBlocks = normalizeSoftLineBreaks(body)

    val formatted = mutableListOf<String>()
    for (block in rawBlocks) {
        if (block.length <= maxCharsPerPara) {
            formatted += block
            continue
        }
        var remaining = block
        while (remaining.length > maxCharsPerPara) {
            val minSentencePos = (maxCharsPerPara * 0.45f).toInt()
            val forwardLimit = (maxCharsPerPara + 220).coerceAtMost(remaining.length)
            val sentenceChars = listOf('।', '۔', '?', '!', '؟', '.')

            // 1. Prefer the last safe sentence boundary within maxCharsPerPara
            val insideWindow = remaining.substring(0, maxCharsPerPara)
            var cutAt = sentenceChars
                .flatMap { ch ->
                    buildList {
                        var idx = insideWindow.indexOf(ch, minSentencePos)
                        while (idx >= 0) {
                            val isDigitPeriod = ch == '.' && idx > 0 && remaining[idx - 1].isDigit()
                            if (!isDigitPeriod && isSafeParagraphSplitIndex(remaining, idx)) {
                                add(idx)
                            }
                            idx = insideWindow.indexOf(ch, idx + 1)
                        }
                    }
                }
                .maxOrNull()

            // 2. If none inside window, look slightly forward to finish the current sentence cleanly
            if (cutAt == null && forwardLimit > maxCharsPerPara) {
                val forwardWindow = remaining.substring(maxCharsPerPara, forwardLimit)
                cutAt = sentenceChars
                    .mapNotNull { ch ->
                        var idx = forwardWindow.indexOf(ch)
                        while (idx >= 0) {
                            val absIdx = maxCharsPerPara + idx
                            val isDigitPeriod = ch == '.' && absIdx > 0 && remaining[absIdx - 1].isDigit()
                            if (!isDigitPeriod && isSafeParagraphSplitIndex(remaining, absIdx)) {
                                return@mapNotNull absIdx
                            }
                            idx = forwardWindow.indexOf(ch, idx + 1)
                        }
                        null
                    }
                    .minOrNull()
            }

            // 3. Only as last resort (giant run-on text), break at a safe space/comma outside Arabic runs & parens
            if (cutAt == null) {
                val fallbackWindow = remaining.substring(0, forwardLimit)
                val safeFallback = listOf(';', '—', '–', ',', ' ')
                    .flatMap { ch ->
                        buildList {
                            var idx = fallbackWindow.indexOf(ch, (maxCharsPerPara * 0.65f).toInt())
                            while (idx >= 0) {
                                if (isSafeParagraphSplitIndex(remaining, idx)) add(idx)
                                idx = fallbackWindow.indexOf(ch, idx + 1)
                            }
                        }
                    }
                    .maxOrNull()
                cutAt = safeFallback ?: (forwardLimit - 1)
            }

            val splitIdx = (cutAt + 1).coerceIn(1, remaining.length)
            val chunk = remaining.substring(0, splitIdx).trim()
            if (chunk.isNotEmpty()) formatted += chunk
            remaining = remaining.substring(splitIdx).trim()
        }
        if (remaining.isNotEmpty()) formatted += remaining
    }
    return formatted
}

private fun paginateChaptersForReader(
    chapters: List<RuhaniIlajItem>,
    bodyFontSp: Float
): Pair<List<ReaderBookPage>, Map<Int, Int>> {
    val pages = mutableListOf<ReaderBookPage>()
    val chapterStartPage = mutableMapOf<Int, Int>()
    pages += ReaderBookPage.TitleCoverPage(pageNumber = 1)

    val pageBudget = ((1180f * (17f / bodyFontSp.coerceIn(14f, 24f))).toInt()).coerceIn(680, 1500)
    var pageCounter = 2

    chapters.forEachIndexed { chIdx, chapter ->
        chapterStartPage[chIdx] = pages.size
        val organizedParas = organizeReaderParagraphs(chapter.body, maxCharsPerPara = 620)

        if (organizedParas.isEmpty()) {
            pages += ReaderBookPage.ChapterContentPage(
                pageNumber = pageCounter++,
                chapterIdx = chIdx,
                chapter = chapter,
                showChapterHeading = true,
                showArabicBlock = chapter.arabic.isNotBlank(),
                bodyParagraphs = emptyList(),
                partIndex = 1,
                totalParts = 1,
                isChapterEnd = true
            )
            return@forEachIndexed
        }

        val chunks = mutableListOf<List<String>>()
        val current = mutableListOf<String>()
        var charAcc = if (chapter.arabic.isNotBlank()) (chapter.arabic.length * 1.35f).toInt().coerceAtMost(420) else 0
        organizedParas.forEach { para ->
            if (current.isNotEmpty() && charAcc + para.length > pageBudget) {
                chunks += current.toList()
                current.clear()
                charAcc = 0
            }
            current += para
            charAcc += para.length + 60
        }
        if (current.isNotEmpty()) chunks += current.toList()

        val totalChunks = chunks.size
        chunks.forEachIndexed { pIdx, paras ->
            pages += ReaderBookPage.ChapterContentPage(
                pageNumber = pageCounter++,
                chapterIdx = chIdx,
                chapter = chapter,
                showChapterHeading = (pIdx == 0),
                showArabicBlock = (pIdx == 0) && chapter.arabic.isNotBlank(),
                bodyParagraphs = paras,
                partIndex = pIdx + 1,
                totalParts = totalChunks,
                isChapterEnd = (pIdx == totalChunks - 1)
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
    preferredBookLang: AppLanguage = lang,
    availableEditions: List<RuhaniCollectionMeta> = emptyList(),
    onSelectEdition: ((String, Int?) -> Unit)? = null,
    onSetBodySize: (Float) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSaveLastRead: (String) -> Unit,
    onOpenBookAi: (RuhaniIlajItem?) -> Unit,
    onTranslateChapter: (suspend (String, RuhaniIlajItem, AppLanguage) -> ChapterTranslationResult)? = null,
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
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showTranslateMenu by remember { mutableStateOf(false) }
    var isFullScreenChromeHidden by remember { mutableStateOf(false) }
    var showTocDialog by remember { mutableStateOf(false) }
    var showJumpPageDialog by remember { mutableStateOf(false) }
    var jumpPageInput by remember { mutableStateOf("") }
    var readerFontStyleKey by remember { mutableStateOf("default") }
    var verticalPdfScrollMode by remember { mutableStateOf(true) }
    var tocQuery by remember { mutableStateOf("") }
    var activeSearchHighlight by remember { mutableStateOf("") }
    var activeTranslationLang by remember(collection.id) { mutableStateOf<AppLanguage?>(null) }
    var userDismissedAutoTranslate by remember(collection.id, preferredBookLang) { mutableStateOf(false) }
    var translatedChapterMap by remember(collection.id) { mutableStateOf<Map<String, TranslatedBookChapter>>(emptyMap()) }
    var isTranslatingChapter by remember(collection.id) { mutableStateOf(false) }
    var translationErrorMsg by remember(collection.id) { mutableStateOf<String?>(null) }
    var translationRetryTick by remember(collection.id) { mutableStateOf(0) }

    val currentColLangCode = remember(collection.id, collection.language) {
        effectiveBookLanguageCode(collection)
    }
    val hasOfflinePreferredEdition = remember(availableEditions, preferredBookLang) {
        availableEditions.any { effectiveBookLanguageCode(it) == preferredBookLang.code }
    }

    LaunchedEffect(
        collection.id,
        preferredBookLang,
        settings.autoTranslateBooksToAppLang,
        currentColLangCode,
        hasOfflinePreferredEdition,
        userDismissedAutoTranslate
    ) {
        if (currentColLangCode == preferredBookLang.code) {
            return@LaunchedEffect
        }
        if (
            settings.autoTranslateBooksToAppLang &&
            !userDismissedAutoTranslate &&
            onTranslateChapter != null &&
            !hasOfflinePreferredEdition &&
            activeTranslationLang == null
        ) {
            activeTranslationLang = preferredBookLang
            translationErrorMsg = null
        }
    }

    val bodySp = settings.bodyFontSizeSp.coerceIn(14f, 22f)
    val arabicSp = (settings.arabicFontSizeSp - 2f).coerceIn(19f, 30f)
    val arabicLineHeightSp = arabicSp * settings.arabicLineHeightMultiplier.coerceAtLeast(2.05f)
    val haizActive = isHaizModeActive(settings)

    val rawOrderedChapters = remember(chapters) {
        chapters.sortedBy { it.serial }
    }
    val orderedChapters = remember(rawOrderedChapters, activeTranslationLang, translatedChapterMap) {
        val targetLang = activeTranslationLang ?: return@remember rawOrderedChapters
        rawOrderedChapters.map { ch ->
            val key = "${ch.id}_${targetLang.name}"
            val tr = translatedChapterMap[key]
            if (tr != null) ch.copy(title = tr.title, body = tr.body) else ch
        }
    }
    val (pages, chapterStartPages) = remember(orderedChapters, bodySp) {
        paginateChaptersForReader(orderedChapters, bodySp)
    }
    val totalPages = pages.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val verticalListState = rememberLazyListState()
    val displayTitle = remember(collection.id, collection.title) { cleanBookDisplayTitle(collection) }
    val displaySubtitle = remember(collection.id, collection.subtitle) { cleanBookDisplaySubtitle(collection) }
    val showAiTranslatedBadge = remember(collection.id, collection.title, collection.subtitle) {
        isAiTranslatedBook(collection)
    }

    val activePageIndex by remember(verticalPdfScrollMode, totalPages) {
        derivedStateOf {
            val raw = if (verticalPdfScrollMode) verticalListState.firstVisibleItemIndex else pagerState.currentPage
            raw.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
        }
    }
    val matchedPageIndices = remember(pages, activeSearchHighlight) {
        val norm = normalizeReaderSearchQuery(activeSearchHighlight)
        if (norm.length < 2) {
            emptyList()
        } else {
            pages.mapIndexedNotNull { idx, page ->
                if (page is ReaderBookPage.ChapterContentPage && (
                        page.bodyParagraphs.any { normalizeReaderSearchQuery(it).contains(norm) } ||
                            (page.showArabicBlock && normalizeReaderSearchQuery(page.chapter.arabic).contains(norm))
                        )
                ) {
                    idx
                } else {
                    null
                }
            }
        }
    }

    suspend fun jumpReaderToPage(targetIdx: Int, animate: Boolean = false) {
        val safeTarget = targetIdx.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
        if (verticalPdfScrollMode) {
            if (animate) verticalListState.animateScrollToItem(safeTarget)
            else verticalListState.scrollToItem(safeTarget)
            pagerState.scrollToPage(safeTarget)
        } else {
            if (animate) pagerState.animateScrollToPage(safeTarget)
            else pagerState.scrollToPage(safeTarget)
            verticalListState.scrollToItem(safeTarget)
        }
    }

    // Keep LazyColumn and HorizontalPager page positions aligned when switching reading mode
    LaunchedEffect(verticalPdfScrollMode) {
        val target = if (verticalPdfScrollMode) pagerState.currentPage else verticalListState.firstVisibleItemIndex
        val safe = target.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
        if (verticalPdfScrollMode) {
            verticalListState.scrollToItem(safe)
        } else {
            pagerState.scrollToPage(safe)
        }
    }

    // Reset to Page 1 (cover) whenever a different book is opened without an explicit target serial
    LaunchedEffect(collection.id) {
        if (initialTargetSerial == null) {
            verticalListState.scrollToItem(0)
            pagerState.scrollToPage(0)
        }
    }

    // Jump directly to a cited/selected chapter when opened from TOC, AI source chip, or search
    LaunchedEffect(initialTargetSerial, orderedChapters, chapterStartPages, verticalPdfScrollMode) {
        val serial = initialTargetSerial ?: return@LaunchedEffect
        if (orderedChapters.isEmpty() || totalPages <= 0) return@LaunchedEffect
        val maxPage = (totalPages - 1).coerceAtLeast(0)
        val targetChIdx = orderedChapters.indexOfFirst { it.serial == serial }
            .takeIf { it >= 0 }
            ?: (serial - 1).takeIf { it in orderedChapters.indices }
        val targetPage = if (targetChIdx != null) {
            (chapterStartPages[targetChIdx] ?: 0).coerceIn(0, maxPage)
        } else {
            0
        }
        verticalListState.scrollToItem(targetPage)
        pagerState.scrollToPage(targetPage)
        onTargetSerialConsumed()
    }

    val currentPageObj = pages.getOrNull(activePageIndex)
    val currentChapterIdx = (currentPageObj?.chapterIdx ?: 0).coerceIn(0, (orderedChapters.size - 1).coerceAtLeast(0))
    val currentChapter = orderedChapters.getOrNull(currentChapterIdx)
    val isCurrentBookmarked = currentChapter?.id?.let { it in bookmarkedIds } == true

    // Auto-translate the active chapter whenever the user chooses a target translation language
    LaunchedEffect(activeTranslationLang, currentChapterIdx, rawOrderedChapters, translationRetryTick) {
        val targetLang = activeTranslationLang ?: return@LaunchedEffect
        val translator = onTranslateChapter ?: return@LaunchedEffect
        val sourceCh = rawOrderedChapters.getOrNull(currentChapterIdx) ?: return@LaunchedEffect
        val cacheKey = "${sourceCh.id}_${targetLang.name}"
        if (translatedChapterMap.containsKey(cacheKey)) {
            translationErrorMsg = null
            isTranslatingChapter = false
            return@LaunchedEffect
        }
        isTranslatingChapter = true
        translationErrorMsg = null
        when (val res = translator(displayTitle, sourceCh, targetLang)) {
            is ChapterTranslationResult.Success -> {
                translatedChapterMap = translatedChapterMap + (cacheKey to res.chapter)
                translationErrorMsg = null
            }
            is ChapterTranslationResult.Error -> {
                translationErrorMsg = res.message
            }
        }
        isTranslatingChapter = false
    }

    // Silently auto-save reading position as user scrolls or scrubs pages
    LaunchedEffect(verticalPdfScrollMode, verticalListState, pagerState, pages, orderedChapters) {
        if (orderedChapters.isEmpty()) return@LaunchedEffect
        snapshotFlow {
            if (verticalPdfScrollMode) verticalListState.firstVisibleItemIndex else pagerState.currentPage
        }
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
        (activePageIndex.toFloat() / (totalPages - 1).toFloat()).coerceIn(0f, 1f)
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

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                IslamicRichText(
                                    text = displayTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = readerTheme.text,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val cleanSubtitle = remember(currentChapter?.body, activePageIndex, totalPages, lang, orderedChapters.size) {
                                    val wordCount = currentChapter?.body?.trim()?.split(Regex("\\s+"))?.size ?: 0
                                    val estMin = (wordCount / 160).coerceAtLeast(1)
                                    val minBadge = when (lang) {
                                        AppLanguage.BANGLA -> "~${formatDigits(estMin, lang)} মি. পাঠ"
                                        AppLanguage.URDU -> "~${formatDigits(estMin, lang)} منٹ"
                                        AppLanguage.ENGLISH -> "~${estMin} min read"
                                    }
                                    val chBadge = when (lang) {
                                        AppLanguage.BANGLA -> "অধ্যায় ${formatDigits((currentChapterIdx + 1).coerceAtLeast(1), lang)}/${formatDigits(orderedChapters.size.coerceAtLeast(1), lang)}"
                                        AppLanguage.URDU -> "باب ${formatDigits((currentChapterIdx + 1).coerceAtLeast(1), lang)}/${formatDigits(orderedChapters.size.coerceAtLeast(1), lang)}"
                                        AppLanguage.ENGLISH -> "Ch. ${(currentChapterIdx + 1).coerceAtLeast(1)}/${orderedChapters.size.coerceAtLeast(1)}"
                                    }
                                    if (activePageIndex == 0) displaySubtitle.ifBlank { chBadge } else "$chBadge • $minBadge"
                                }
                                IslamicRichText(
                                    text = cleanSubtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        lineHeight = if (lang == AppLanguage.URDU) 22.sp else 16.sp
                                    ),
                                    color = readerTheme.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (onTranslateChapter != null || availableEditions.size > 1) {
                                Box {
                                    IconButton(
                                        onClick = { showTranslateMenu = true },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("book_reader_translate_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Translate,
                                            contentDescription = when (lang) {
                                                AppLanguage.BANGLA -> "ভাষা ও অনুবাদ"
                                                AppLanguage.URDU -> "زبان اور ترجمہ"
                                                AppLanguage.ENGLISH -> "Language & Translate"
                                            },
                                            tint = if (activeTranslationLang != null) readerTheme.accent else readerTheme.text,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showTranslateMenu,
                                        onDismissRequest = { showTranslateMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    when (lang) {
                                                        AppLanguage.BANGLA -> "মূল কিতাবের ভাষা (Original)"
                                                        AppLanguage.URDU -> "اصل متن (Original)"
                                                        AppLanguage.ENGLISH -> "Original Book Text"
                                                    },
                                                    fontWeight = if (activeTranslationLang == null) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (activeTranslationLang == null) readerTheme.accent else readerTheme.text
                                                )
                                            },
                                            onClick = {
                                                showTranslateMenu = false
                                                userDismissedAutoTranslate = true
                                                activeTranslationLang = null
                                                translationErrorMsg = null
                                            },
                                            modifier = Modifier.testTag("book_reader_translate_orig")
                                        )
                                        HorizontalDivider(color = readerTheme.muted.copy(alpha = 0.2f))
                                        listOf(
                                            AppLanguage.BANGLA to "বাংলা (Bangla)",
                                            AppLanguage.URDU to "اردو (Urdu)",
                                            AppLanguage.ENGLISH to "English"
                                        ).forEach { (choiceLang, label) ->
                                            val offlineEdition = availableEditions.firstOrNull {
                                                effectiveBookLanguageCode(it) == choiceLang.code
                                            }
                                            val isCurrentOffline = offlineEdition?.id == collection.id && activeTranslationLang == null
                                            val isActiveTranslation = activeTranslationLang == choiceLang
                                            val selected = isCurrentOffline || isActiveTranslation
                                            val modeBadge = when {
                                                offlineEdition != null -> when (lang) {
                                                    AppLanguage.BANGLA -> "অফলাইন"
                                                    AppLanguage.URDU -> "آف لائن"
                                                    AppLanguage.ENGLISH -> "Offline"
                                                }
                                                else -> when (lang) {
                                                    AppLanguage.BANGLA -> "অনুবাদ"
                                                    AppLanguage.URDU -> "ترجمہ"
                                                    AppLanguage.ENGLISH -> "Translate"
                                                }
                                            }
                                            DropdownMenuItem(
                                                text = {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text(
                                                            label,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (selected) readerTheme.accent else readerTheme.text
                                                        )
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = if (offlineEdition != null) readerTheme.accent.copy(alpha = 0.14f)
                                                            else readerTheme.muted.copy(alpha = 0.14f)
                                                        ) {
                                                            Text(
                                                                modeBadge,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = if (offlineEdition != null) readerTheme.accent else readerTheme.muted,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                },
                                                trailingIcon = if (selected) {
                                                    {
                                                        Icon(
                                                            imageVector = Icons.Filled.Check,
                                                            contentDescription = null,
                                                            tint = readerTheme.accent,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                } else null,
                                                onClick = {
                                                    showTranslateMenu = false
                                                    when {
                                                        isCurrentOffline -> {
                                                            userDismissedAutoTranslate = true
                                                            activeTranslationLang = null
                                                            translationErrorMsg = null
                                                        }
                                                        offlineEdition != null && onSelectEdition != null -> {
                                                            userDismissedAutoTranslate = false
                                                            activeTranslationLang = null
                                                            translationErrorMsg = null
                                                            onSelectEdition(offlineEdition.id, currentChapter?.serial)
                                                        }
                                                        onTranslateChapter != null -> {
                                                            userDismissedAutoTranslate = false
                                                            activeTranslationLang = choiceLang
                                                            translationErrorMsg = null
                                                            translationRetryTick++
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.testTag("book_reader_translate_${choiceLang.name.lowercase()}")
                                            )
                                        }
                                    }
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

                            Box {
                                IconButton(
                                    onClick = { showOverflowMenu = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("book_reader_more_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = when (lang) {
                                            AppLanguage.BANGLA -> "আরও অপশন"
                                            AppLanguage.URDU -> "مزید اختیارات"
                                            AppLanguage.ENGLISH -> "More options"
                                        },
                                        tint = readerTheme.text,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = showOverflowMenu,
                                    onDismissRequest = { showOverflowMenu = false }
                                ) {
                                    if (onSwitchToAmalCards != null) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    when (lang) {
                                                        AppLanguage.BANGLA -> "আমল কার্ড ভিউ"
                                                        AppLanguage.URDU -> "اعمال کارڈ ویو"
                                                        AppLanguage.ENGLISH -> "Amal Cards"
                                                    }
                                                )
                                            },
                                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = readerTheme.accent) },
                                            onClick = {
                                                showOverflowMenu = false
                                                onSwitchToAmalCards()
                                            },
                                            modifier = Modifier.testTag("book_reader_amal_cards_btn")
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "সূচিপত্র"
                                                    AppLanguage.URDU -> "فہرستِ ابواب"
                                                    AppLanguage.ENGLISH -> "Table of Contents"
                                                }
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            showTocDialog = true
                                        },
                                        modifier = Modifier.testTag("book_reader_toc_btn")
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.BANGLA -> if (isCurrentBookmarked) "বুকমার্ক সরান" else "বুকমার্ক করুন"
                                                    AppLanguage.URDU -> if (isCurrentBookmarked) "بک مارک ہٹائیں" else "بک مارک کریں"
                                                    AppLanguage.ENGLISH -> if (isCurrentBookmarked) "Remove Bookmark" else "Bookmark"
                                                }
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                if (isCurrentBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = null,
                                                tint = if (isCurrentBookmarked) readerTheme.accent else readerTheme.text
                                            )
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            currentChapter?.let { onToggleBookmark(it.id) }
                                        },
                                        modifier = Modifier.testTag("book_reader_bookmark_btn")
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "অধ্যায় কপি করুন"
                                                    AppLanguage.URDU -> "باب کاپی کریں"
                                                    AppLanguage.ENGLISH -> "Copy Chapter"
                                                }
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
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
                                        modifier = Modifier.testTag("book_reader_copy_btn")
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "এই বই নিয়ে প্রশ্ন"
                                                    AppLanguage.URDU -> "اس کتاب پر سوال"
                                                    AppLanguage.ENGLISH -> "Ask AI"
                                                }
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = readerTheme.accent) },
                                        onClick = {
                                            showOverflowMenu = false
                                            onOpenBookAi(currentChapter)
                                        },
                                        modifier = Modifier.testTag("book_reader_ai_btn")
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "ভুল / অস্পষ্ট লেখা রিপোর্ট করুন"
                                                    AppLanguage.URDU -> "غلطی یا غیر واضح متن کی اطلاع دیں"
                                                    AppLanguage.ENGLISH -> "Report Text Issue"
                                                }
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Filled.Flag, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            val chLabel = currentChapter?.title?.take(80).orEmpty()
                                            val pageNum = activePageIndex + 1
                                            val prefill = when (lang) {
                                                AppLanguage.BANGLA ->
                                                    "আসসালামু আলাইকুম! IR Wazifa Library অ্যাপের বইয়ে একটি লেখা সংশোধন/রিপোর্ট করতে চাই:\n" +
                                                        "বই: $displayTitle\n" +
                                                        "অধ্যায়: $chLabel\n" +
                                                        "পৃষ্ঠা: $pageNum / $totalPages\n" +
                                                        "সমস্যা: "
                                                AppLanguage.URDU ->
                                                    "السلام علیکم! IR Wazifa Library ایپ کی کتاب میں ایک متن کی اصلاح/اطلاع دینا چاہتا ہوں:\n" +
                                                        "کتاب: $displayTitle\n" +
                                                        "باب: $chLabel\n" +
                                                        "صفحہ: $pageNum / $totalPages\n" +
                                                        "مسئلہ: "
                                                AppLanguage.ENGLISH ->
                                                    "Assalamu Alaikum! I would like to report a text issue in IR Wazifa Library:\n" +
                                                        "Book: $displayTitle\n" +
                                                        "Chapter: $chLabel\n" +
                                                        "Page: $pageNum / $totalPages\n" +
                                                        "Issue: "
                                            }
                                            val intent = Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://wa.me/${IslamicContentBank.DEVELOPER_WHATSAPP_DIGITS}?text=${Uri.encode(prefill)}")
                                            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                            runCatching { context.startActivity(intent) }.onFailure {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                cm?.setPrimaryClip(ClipData.newPlainText("Book Issue Report", prefill))
                                                onShowMessage(
                                                    when (lang) {
                                                        AppLanguage.BANGLA -> "WhatsApp পাওয়া যায়নি; রিপোর্ট কপি হয়েছে—সেটিংসের ফিডব্যাকে পেস্ট করুন"
                                                        AppLanguage.URDU -> "WhatsApp دستیاب نہیں؛ رپورٹ کاپی ہو گئی—سیٹنگز کے فیڈبیک میں پیسٹ کریں"
                                                        AppLanguage.ENGLISH -> "WhatsApp not found; report copied—paste it in Settings feedback"
                                                    }
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("book_reader_report_issue_btn")
                                    )
                                }
                            }
                        }
                    }

                    // Thin live reading progress indicator bar
                    val readProgress = if (totalPages > 1) {
                        ((activePageIndex + 1).toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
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
                                                    color = if (selected) readerTheme.accent.contrastOnAccent() else readerTheme.text,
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

            // Dismissible search highlight indicator bar with prev/next match navigation
            AnimatedVisibility(
                visible = activeSearchHighlight.isNotBlank() && !isFullScreenChromeHidden,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val activeMatchPos = matchedPageIndices.indexOf(activePageIndex).takeIf { it >= 0 }
                    ?: matchedPageIndices.indexOfFirst { it >= activePageIndex }.takeIf { it >= 0 }
                    ?: 0
                Surface(
                    color = readerTheme.barBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = readerTheme.accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, readerTheme.accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("book_reader_highlight_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = readerTheme.accent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = buildString {
                                        append("\"$activeSearchHighlight\"")
                                        if (matchedPageIndices.isNotEmpty()) {
                                            append("  •  ${formatDigits(activeMatchPos + 1, lang)}/${formatDigits(matchedPageIndices.size, lang)}")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = readerTheme.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (matchedPageIndices.size > 1) {
                                    IconButton(
                                        onClick = {
                                            val prevIdx = if (activeMatchPos - 1 < 0) matchedPageIndices.lastIndex else activeMatchPos - 1
                                            scope.launch { jumpReaderToPage(matchedPageIndices[prevIdx], animate = true) }
                                        },
                                        modifier = Modifier.testTag("book_reader_prev_match_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = when (lang) {
                                                AppLanguage.BANGLA -> "আগের মিল"
                                                AppLanguage.URDU -> "پچھلا نتیجہ"
                                                AppLanguage.ENGLISH -> "Previous match"
                                            },
                                            tint = readerTheme.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val nextIdx = (activeMatchPos + 1) % matchedPageIndices.size
                                            scope.launch { jumpReaderToPage(matchedPageIndices[nextIdx], animate = true) }
                                        },
                                        modifier = Modifier.testTag("book_reader_next_match_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = when (lang) {
                                                AppLanguage.BANGLA -> "পরের মিল"
                                                AppLanguage.URDU -> "اگلا نتیجہ"
                                                AppLanguage.ENGLISH -> "Next match"
                                            },
                                            tint = readerTheme.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { activeSearchHighlight = "" },
                                    modifier = Modifier.testTag("book_reader_clear_highlight_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = when (lang) {
                                            AppLanguage.BANGLA -> "হাইলাইট সরান"
                                            AppLanguage.URDU -> "ہائی لائٹ ہٹائیں"
                                            AppLanguage.ENGLISH -> "Clear highlight"
                                        },
                                        tint = readerTheme.muted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Translation / Loading / Error status bar
            AnimatedVisibility(
                visible = (isTranslatingChapter || translationErrorMsg != null || activeTranslationLang != null) && !isFullScreenChromeHidden,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    color = readerTheme.barBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when {
                            isTranslatingChapter -> {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = readerTheme.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when (activeTranslationLang) {
                                        AppLanguage.URDU -> "باب کا اردو ترجمہ ہو رہا ہے (عربی متن محفوظ ہے)..."
                                        AppLanguage.ENGLISH -> "Translating chapter to English (Arabic text preserved)..."
                                        else -> "অধ্যায়টি বাংলায় অনূদিত হচ্ছে (মূল আরবি অপরিবর্তিত)..."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = readerTheme.text,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            translationErrorMsg != null -> {
                                Text(
                                    text = translationErrorMsg.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = { translationRetryTick++ },
                                    shape = CircleShape,
                                    color = readerTheme.accent.copy(alpha = 0.16f),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "دوبارہ"
                                                AppLanguage.ENGLISH -> "Retry"
                                                else -> "পুনরায়"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = readerTheme.accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        translationErrorMsg = null
                                        isTranslatingChapter = false
                                        userDismissedAutoTranslate = true
                                        activeTranslationLang = null
                                    },
                                    shape = CircleShape,
                                    color = readerTheme.divider.copy(alpha = 0.25f),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "اصل متن"
                                                AppLanguage.ENGLISH -> "Original"
                                                else -> "মূল পাঠ"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = readerTheme.text,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            activeTranslationLang != null -> {
                                val tName = when (activeTranslationLang) {
                                    AppLanguage.BANGLA -> "বাংলা"
                                    AppLanguage.URDU -> "اردو"
                                    AppLanguage.ENGLISH -> "English"
                                    null -> ""
                                }
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "AI ترجمہ ($tName) • اصل عربی متن محفوظ"
                                        AppLanguage.ENGLISH -> "Translated ($tName) • Arabic quotes preserved"
                                        else -> "অনূদিত পাঠ ($tName) • আরবি মতন অপরিবর্তিত"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = readerTheme.accent,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = {
                                        userDismissedAutoTranslate = true
                                        activeTranslationLang = null
                                        translationErrorMsg = null
                                    },
                                    shape = CircleShape,
                                    color = readerTheme.accent.copy(alpha = 0.14f),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "اصل متن"
                                                AppLanguage.ENGLISH -> "Original"
                                                else -> "মূল পাঠ"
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
                                        val cornerHeading = when (page) {
                                            is ReaderBookPage.TitleCoverPage -> displayTitle
                                            is ReaderBookPage.ChapterContentPage -> {
                                                if (page.showChapterHeading) {
                                                    page.chapter.title.ifBlank { displayTitle }
                                                } else {
                                                    when (lang) {
                                                        AppLanguage.BANGLA -> "চলমান অংশ (${formatDigits(page.partIndex, lang)}/${formatDigits(page.totalParts, lang)})"
                                                        AppLanguage.URDU -> "جاری حصہ (${formatDigits(page.partIndex, lang)}/${formatDigits(page.totalParts, lang)})"
                                                        AppLanguage.ENGLISH -> "Continued (${page.partIndex}/${page.totalParts})"
                                                    }
                                                }
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            IslamicRichText(
                                                text = displayTitle,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                color = readerTheme.muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)
                                            )
                                            IslamicRichText(
                                                text = cornerHeading,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = if (page is ReaderBookPage.ChapterContentPage && page.showChapterHeading) readerTheme.accent else readerTheme.muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        HorizontalDivider(color = readerTheme.divider.copy(alpha = 0.5f))
                                        when (page) {
                                            is ReaderBookPage.TitleCoverPage -> {
                                                val readerCoverBitmap = rememberBookCoverBitmap(collection.id)
                                                if (readerCoverBitmap != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(top = 8.dp, bottom = 4.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp),
                                                            shadowElevation = 6.dp,
                                                            border = BorderStroke(1.dp, readerTheme.accent.copy(alpha = 0.35f)),
                                                            modifier = Modifier
                                                                .width(140.dp)
                                                                .aspectRatio(0.74f)
                                                        ) {
                                                            Image(
                                                                bitmap = readerCoverBitmap,
                                                                contentDescription = displayTitle,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = displayTitle,
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    color = readerTheme.text,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 8.dp)
                                                )
                                                if (displaySubtitle.isNotBlank()) {
                                                    Text(
                                                        text = displaySubtitle,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = readerTheme.muted,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                                if (showAiTranslatedBadge && lang != AppLanguage.URDU) {
                                                    Box(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = readerTheme.accent.copy(alpha = 0.10f)
                                                        ) {
                                                            Text(
                                                                text = if (lang == AppLanguage.ENGLISH) {
                                                                    "Translated with AI assistance"
                                                                } else {
                                                                    "এটি এআই দ্বারা অনূদিত"
                                                                },
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = readerTheme.accent,
                                                                fontWeight = FontWeight.SemiBold,
                                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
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
                                                if (page.partIndex == 1 && ch.title.isNotBlank()) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(top = 4.dp, bottom = 8.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        val chapterNumLabel = when (lang) {
                                                            AppLanguage.BANGLA -> "— অধ্যায় ${formatDigits(page.chapterIdx + 1, lang)} —"
                                                            AppLanguage.URDU -> "— باب ${formatDigits(page.chapterIdx + 1, lang)} —"
                                                            AppLanguage.ENGLISH -> "— Chapter ${page.chapterIdx + 1} —"
                                                        }
                                                        Text(
                                                            text = chapterNumLabel,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                                            color = readerTheme.accent.copy(alpha = 0.85f)
                                                        )
                                                        IslamicRichText(
                                                            text = ch.title,
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                fontSize = 17.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                lineHeight = 24.sp
                                                            ),
                                                            color = readerTheme.accent,
                                                            arabicColor = readerTheme.accent,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(top = 4.dp, bottom = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .width(36.dp)
                                                                    .height(2.dp)
                                                                    .clip(RoundedCornerShape(1.dp))
                                                                    .background(readerTheme.accent)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(readerTheme.accent.copy(alpha = 0.6f))
                                                            )
                                                        }
                                                    }
                                                }
                                                if (page.showArabicBlock && ch.arabic.isNotBlank()) {
                                                    if (haizActive && isQuranChapter) {
                                                        HaizMaskedArabicChip(lang = lang)
                                                    } else {
                                                        val chArabicKind = remember(ch.arabic, lang) {
                                                            com.example.util.MixedScriptBidiHelper.detectScriptKind(ch.arabic, lang)
                                                        }
                                                        when (chArabicKind) {
                                                            com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE -> {
                                                                val arabicAnnotated = remember(ch.arabic, fonts.arabic, activeSearchHighlight, readerTheme.accent) {
                                                                    com.example.ui.components.formatIslamicRichText(
                                                                        text = ch.arabic,
                                                                        arabicFont = fonts.arabic,
                                                                        primaryIsRtl = true,
                                                                        highlightQuery = activeSearchHighlight,
                                                                        highlightColor = readerTheme.accent.copy(alpha = 0.28f)
                                                                    )
                                                                }
                                                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                                    Text(
                                                                        text = arabicAnnotated,
                                                                        fontFamily = fonts.arabic,
                                                                        fontSize = arabicSp.sp,
                                                                        lineHeight = arabicLineHeightSp.sp,
                                                                        color = readerTheme.text,
                                                                        textAlign = TextAlign.Right,
                                                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                                                    )
                                                                }
                                                            }
                                                            com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE -> {
                                                                val urduSp = (bodySp + 0.5f).coerceIn(14.5f, 22f)
                                                                IslamicRichText(
                                                                    text = ch.arabic,
                                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                                        fontSize = urduSp.sp,
                                                                        lineHeight = (urduSp * 2.25f).sp,
                                                                        fontFamily = fonts.urdu
                                                                    ),
                                                                    color = readerTheme.text,
                                                                    arabicColor = readerTheme.accent,
                                                                    highlightQuery = activeSearchHighlight,
                                                                    highlightColor = readerTheme.accent.copy(alpha = 0.28f),
                                                                    textAlign = TextAlign.Start,
                                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                                                )
                                                            }
                                                            else -> {
                                                                // Mixed Bangla/English text mistakenly placed in `arabic` field renders at uniform bodySp LTR
                                                                val chosenBodyFont = when (readerFontStyleKey) {
                                                                    "serif" -> FontFamily.Serif
                                                                    "sans" -> FontFamily.SansSerif
                                                                    else -> null
                                                                }
                                                                IslamicRichText(
                                                                    text = ch.arabic,
                                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                                        fontSize = bodySp.sp,
                                                                        lineHeight = (bodySp * 1.92f).sp,
                                                                        fontFamily = chosenBodyFont
                                                                    ),
                                                                    color = readerTheme.text,
                                                                    arabicColor = readerTheme.accent,
                                                                    highlightQuery = activeSearchHighlight,
                                                                    highlightColor = readerTheme.accent.copy(alpha = 0.28f),
                                                                    textAlign = TextAlign.Start,
                                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                ReaderChapterParagraphsAndFooter(
                                                    page = page,
                                                    lang = lang,
                                                    bodySp = bodySp,
                                                    arabicSp = arabicSp,
                                                    readerFontStyleKey = readerFontStyleKey,
                                                    readerTheme = readerTheme,
                                                    activeSearchHighlight = activeSearchHighlight
                                                )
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
                                // Subtle Running Header: Book title on left, Chapter / Continued on right
                                val horizCornerHeading = when (page) {
                                    is ReaderBookPage.TitleCoverPage -> displayTitle
                                    is ReaderBookPage.ChapterContentPage -> {
                                        if (page.showChapterHeading) {
                                            page.chapter.title.ifBlank { displayTitle }
                                        } else {
                                            when (lang) {
                                                AppLanguage.BANGLA -> "চলমান অংশ (${formatDigits(page.partIndex, lang)}/${formatDigits(page.totalParts, lang)})"
                                                AppLanguage.URDU -> "جاری حصہ (${formatDigits(page.partIndex, lang)}/${formatDigits(page.totalParts, lang)})"
                                                AppLanguage.ENGLISH -> "Continued (${page.partIndex}/${page.totalParts})"
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IslamicRichText(
                                        text = displayTitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = readerTheme.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)
                                    )
                                    IslamicRichText(
                                        text = horizCornerHeading,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (page is ReaderBookPage.ChapterContentPage && page.showChapterHeading) readerTheme.accent else readerTheme.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    val horizCoverBitmap = rememberBookCoverBitmap(collection.id)
                                                    if (horizCoverBitmap != null) {
                                                        Surface(
                                                            shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp),
                                                            shadowElevation = 6.dp,
                                                            border = BorderStroke(1.dp, readerTheme.accent.copy(alpha = 0.35f)),
                                                            modifier = Modifier
                                                                .width(136.dp)
                                                                .aspectRatio(0.74f)
                                                        ) {
                                                            Image(
                                                                bitmap = horizCoverBitmap,
                                                                contentDescription = displayTitle,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                        }
                                                    }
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
                                                        text = displayTitle,
                                                        style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 34.sp),
                                                        color = readerTheme.text,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                    if (displaySubtitle.isNotBlank()) {
                                                        Text(
                                                            text = displaySubtitle,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = readerTheme.muted,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                    if (showAiTranslatedBadge && lang != AppLanguage.URDU) {
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = readerTheme.accent.copy(alpha = 0.10f)
                                                        ) {
                                                            Text(
                                                                text = if (lang == AppLanguage.ENGLISH) {
                                                                    "Translated with AI assistance"
                                                                } else {
                                                                    "এটি এআই দ্বারা অনূদিত"
                                                                },
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = readerTheme.accent,
                                                                fontWeight = FontWeight.SemiBold,
                                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                                            )
                                                        }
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
                                                }
                                            }

                                            is ReaderBookPage.ChapterContentPage -> {
                                                val ch = page.chapter
                                                val isQuranChapter = collection.id == "panj_surah" ||
                                                    "surah" in ch.title.lowercase() ||
                                                    "সূরা" in ch.title
                                                if (page.partIndex == 1 && ch.title.isNotBlank()) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(top = 4.dp, bottom = 8.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        val chapterNumLabel = when (lang) {
                                                            AppLanguage.BANGLA -> "— অধ্যায় ${formatDigits(page.chapterIdx + 1, lang)} —"
                                                            AppLanguage.URDU -> "— باب ${formatDigits(page.chapterIdx + 1, lang)} —"
                                                            AppLanguage.ENGLISH -> "— Chapter ${page.chapterIdx + 1} —"
                                                        }
                                                        Text(
                                                            text = chapterNumLabel,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                                            color = readerTheme.accent.copy(alpha = 0.85f)
                                                        )
                                                        IslamicRichText(
                                                            text = ch.title,
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                fontSize = 17.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                lineHeight = 24.sp
                                                            ),
                                                            color = readerTheme.accent,
                                                            arabicColor = readerTheme.accent,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(top = 4.dp, bottom = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .width(36.dp)
                                                                    .height(2.dp)
                                                                    .clip(RoundedCornerShape(1.dp))
                                                                    .background(readerTheme.accent)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(readerTheme.accent.copy(alpha = 0.6f))
                                                            )
                                                        }
                                                    }
                                                }

                                                if (page.showArabicBlock && ch.arabic.isNotBlank()) {
                                                    if (haizActive && isQuranChapter) {
                                                        HaizMaskedArabicChip(lang = lang)
                                                    } else {
                                                        val chArabicKind = remember(ch.arabic, lang) {
                                                            com.example.util.MixedScriptBidiHelper.detectScriptKind(ch.arabic, lang)
                                                        }
                                                        when (chArabicKind) {
                                                            com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE -> {
                                                                val arabicAnnotated = remember(ch.arabic, fonts.arabic, activeSearchHighlight, readerTheme.accent) {
                                                                    com.example.ui.components.formatIslamicRichText(
                                                                        text = ch.arabic,
                                                                        arabicFont = fonts.arabic,
                                                                        primaryIsRtl = true,
                                                                        highlightQuery = activeSearchHighlight,
                                                                        highlightColor = readerTheme.accent.copy(alpha = 0.28f)
                                                                    )
                                                                }
                                                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                                    Text(
                                                                        text = arabicAnnotated,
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
                                                            com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE -> {
                                                                val urduSp = (bodySp + 0.5f).coerceIn(14.5f, 22f)
                                                                IslamicRichText(
                                                                    text = ch.arabic,
                                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                                        fontSize = urduSp.sp,
                                                                        lineHeight = (urduSp * 2.25f).sp,
                                                                        fontFamily = fonts.urdu
                                                                    ),
                                                                    color = readerTheme.text,
                                                                    arabicColor = readerTheme.accent,
                                                                    highlightQuery = activeSearchHighlight,
                                                                    highlightColor = readerTheme.accent.copy(alpha = 0.28f),
                                                                    textAlign = TextAlign.Start,
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .padding(vertical = 2.dp)
                                                                )
                                                            }
                                                            else -> {
                                                                val chosenBodyFont = when (readerFontStyleKey) {
                                                                    "serif" -> FontFamily.Serif
                                                                    "sans" -> FontFamily.SansSerif
                                                                    else -> null
                                                                }
                                                                IslamicRichText(
                                                                    text = ch.arabic,
                                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                                        fontSize = bodySp.sp,
                                                                        lineHeight = (bodySp * 1.92f).sp,
                                                                        fontFamily = chosenBodyFont
                                                                    ),
                                                                    color = readerTheme.text,
                                                                    arabicColor = readerTheme.accent,
                                                                    highlightQuery = activeSearchHighlight,
                                                                    highlightColor = readerTheme.accent.copy(alpha = 0.28f),
                                                                    textAlign = TextAlign.Start,
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .padding(vertical = 2.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                ReaderChapterParagraphsAndFooter(
                                                    page = page,
                                                    lang = lang,
                                                    bodySp = bodySp,
                                                    arabicSp = arabicSp,
                                                    readerFontStyleKey = readerFontStyleKey,
                                                    readerTheme = readerTheme,
                                                    activeSearchHighlight = activeSearchHighlight
                                                )
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = readerTheme.divider.copy(alpha = 0.45f))
                                // Two-sided Page Footer (Page number on left, reading % on right)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, start = 4.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "পৃষ্ঠা ${formatDigits(page.pageNumber, lang)} / ${formatDigits(totalPages, lang)}"
                                            AppLanguage.URDU -> "صفحہ ${formatDigits(page.pageNumber, lang)} / ${formatDigits(totalPages, lang)}"
                                            AppLanguage.ENGLISH -> "Page ${page.pageNumber} of $totalPages"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = readerTheme.muted,
                                        fontWeight = FontWeight.Medium
                                    )
                                    val readPercent = ((page.pageNumber.toFloat() / totalPages.coerceAtLeast(1)) * 100).toInt().coerceIn(1, 100)
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "${formatDigits(readPercent, lang)}%"
                                            AppLanguage.URDU -> "%${formatDigits(readPercent, lang)}"
                                            AppLanguage.ENGLISH -> "$readPercent%"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = readerTheme.muted,
                                        fontWeight = FontWeight.SemiBold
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
                            .width(30.dp)
                            .padding(end = 4.dp)
                            .onSizeChanged { scrubberTrackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                            .pointerInput(totalPages, verticalPdfScrollMode) {
                                detectTapGestures { offset ->
                                    val frac = (offset.y / scrubberTrackHeightPx).coerceIn(0f, 1f)
                                    val target = (frac * (totalPages - 1)).roundToInt().coerceIn(0, totalPages - 1)
                                    scrubberFraction = frac
                                    scope.launch {
                                        jumpReaderToPage(target, animate = false)
                                    }
                                }
                            }
                            .pointerInput(totalPages, verticalPdfScrollMode) {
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
                                            jumpReaderToPage(target, animate = false)
                                        }
                                    },
                                    onDragEnd = {
                                        val finalTarget = (scrubberFraction * (totalPages - 1)).roundToInt().coerceIn(0, totalPages - 1)
                                        scope.launch {
                                            jumpReaderToPage(finalTarget, animate = false)
                                            scrubberDragging = false
                                        }
                                    },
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

                    }

                    // Live horizontal page tooltip rendered OUTSIDE the narrow 30.dp scrubber track
                    if (scrubberDragging) {
                        val activePg = (activeScrubberFraction * (totalPages - 1)).roundToInt().coerceIn(0, totalPages - 1) + 1
                        val thumbPx = with(density) { 36.dp.toPx() }
                        val usableTrack = (scrubberTrackHeightPx - thumbPx).coerceAtLeast(1f)
                        val relY = ((activeScrubberFraction - 0.5f) * usableTrack).roundToInt()
                        Surface(
                            shape = CircleShape,
                            color = readerTheme.accent,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 40.dp)
                                .offset { IntOffset(0, relY) }
                        ) {
                            Text(
                                text = "${formatDigits(activePg, lang)} / ${formatDigits(totalPages, lang)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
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
                                if (activePageIndex > 0) {
                                    scope.launch { jumpReaderToPage(activePageIndex - 1, animate = true) }
                                }
                            },
                            enabled = activePageIndex > 0,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("book_reader_prev_page_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous page",
                                tint = if (activePageIndex > 0) readerTheme.accent else readerTheme.muted.copy(alpha = 0.4f)
                            )
                        }

                        val progressPct = if (totalPages > 0) {
                            (((activePageIndex + 1).toFloat() / totalPages.toFloat()) * 100f).roundToInt()
                        } else 100
                        Surface(
                            onClick = {
                                jumpPageInput = (activePageIndex + 1).toString()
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
                                        AppLanguage.BANGLA -> "পৃষ্ঠা ${formatDigits(activePageIndex + 1, lang)} / ${formatDigits(totalPages, lang)} (${formatDigits(progressPct, lang)}%)"
                                        AppLanguage.URDU -> "صفحہ ${formatDigits(activePageIndex + 1, lang)} / ${formatDigits(totalPages, lang)} (${formatDigits(progressPct, lang)}%)"
                                        AppLanguage.ENGLISH -> "Page ${activePageIndex + 1} / $totalPages ($progressPct%)"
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
                                    if (activePageIndex < totalPages - 1) {
                                        scope.launch { jumpReaderToPage(activePageIndex + 1, animate = true) }
                                    }
                                },
                                enabled = activePageIndex < totalPages - 1,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("book_reader_next_page_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next page",
                                    tint = if (activePageIndex < totalPages - 1) readerTheme.accent else readerTheme.muted.copy(alpha = 0.4f)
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
            mutableFloatStateOf((activePageIndex + 1).toFloat())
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
                        scope.launch { jumpReaderToPage(target, animate = false) }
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
                        if (rawTocQuery.isEmpty() && collection.intro.isNotBlank()) {
                            item(key = "toc_book_intro_card") {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = readerTheme.accent.copy(alpha = 0.08f),
                                    border = BorderStroke(0.8.dp, readerTheme.accent.copy(alpha = 0.24f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                ) {
                                    Text(
                                        text = collection.intro.trim(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = readerTheme.text,
                                        lineHeight = 16.sp,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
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
                            val sectionTag = remember(collection.category, ch.category, ch.arabic, ch.countTarget, lang) {
                                val colCat = collection.category.lowercase()
                                when {
                                    colCat == "quran" -> when (lang) {
                                        AppLanguage.URDU -> "قرآن"
                                        AppLanguage.ENGLISH -> "Quran"
                                        AppLanguage.BANGLA -> "কুরআন"
                                    }
                                    colCat == "hadith" -> when (lang) {
                                        AppLanguage.URDU -> "حدیث"
                                        AppLanguage.ENGLISH -> "Hadith"
                                        AppLanguage.BANGLA -> "হাদিস"
                                    }
                                    colCat == "fiqh" -> when (lang) {
                                        AppLanguage.URDU -> "فقہ"
                                        AppLanguage.ENGLISH -> "Fiqh"
                                        AppLanguage.BANGLA -> "ফিকহ"
                                    }
                                    ch.category == com.example.data.model.RuhaniCategory.HEALTH ||
                                        ch.category == com.example.data.model.RuhaniCategory.HERBAL -> when (lang) {
                                        AppLanguage.URDU -> "طب و صحت"
                                        AppLanguage.ENGLISH -> "Health"
                                        AppLanguage.BANGLA -> "স্বাস্থ্য"
                                    }
                                    ch.category == com.example.data.model.RuhaniCategory.PROTECTION -> when (lang) {
                                        AppLanguage.URDU -> "حفاظت"
                                        AppLanguage.ENGLISH -> "Protection"
                                        AppLanguage.BANGLA -> "হেফাজত"
                                    }
                                    ch.category == com.example.data.model.RuhaniCategory.RIZQ -> when (lang) {
                                        AppLanguage.URDU -> "رزق"
                                        AppLanguage.ENGLISH -> "Rizq"
                                        AppLanguage.BANGLA -> "রিযিক"
                                    }
                                    ch.category == com.example.data.model.RuhaniCategory.FAMILY -> when (lang) {
                                        AppLanguage.URDU -> "خاندان"
                                        AppLanguage.ENGLISH -> "Family"
                                        AppLanguage.BANGLA -> "পরিবার"
                                    }
                                    ch.arabic.isNotBlank() || ch.countTarget > 1 -> when (lang) {
                                        AppLanguage.URDU -> "دعا و وظیفہ"
                                        AppLanguage.ENGLISH -> "Dua & Wazifa"
                                        AppLanguage.BANGLA -> "দোয়া ও ওযীফা"
                                    }
                                    colCat == "seerah_occasions" -> when (lang) {
                                        AppLanguage.URDU -> "سیرت"
                                        AppLanguage.ENGLISH -> "Seerah"
                                        AppLanguage.BANGLA -> "সীরাত"
                                    }
                                    else -> ""
                                }
                            }
                            Surface(
                                onClick = {
                                    activeSearchHighlight = normQuery
                                    scope.launch {
                                        jumpReaderToPage(targetPageIdx.coerceIn(0, totalPages - 1), animate = true)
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
                                        if (sectionTag.isNotBlank() && snippet.isBlank()) {
                                            Text(
                                                text = sectionTag,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = readerTheme.accent.copy(alpha = 0.85f),
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        }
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
    return com.example.util.MixedScriptBidiHelper.isUrduParagraph(text, AppLanguage.URDU)
}

private fun looksMostlyArabic(text: String): Boolean {
    val kind = com.example.util.MixedScriptBidiHelper.detectScriptKind(text, AppLanguage.BANGLA)
    return kind == com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE ||
        kind == com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE
}

@Composable
private fun ReaderChapterParagraphsAndFooter(
    page: ReaderBookPage.ChapterContentPage,
    lang: AppLanguage,
    bodySp: Float,
    arabicSp: Float,
    readerFontStyleKey: String,
    readerTheme: BookReaderTheme,
    activeSearchHighlight: String
) {
    val fonts = LocalAppFonts.current
    val chosenBodyFont = when (readerFontStyleKey) {
        "serif" -> FontFamily.Serif
        "sans" -> FontFamily.SansSerif
        else -> null
    }
    val refSp = (bodySp - 3.5f).coerceIn(11f, 14.5f)
    val subHeadingSp = (bodySp + 0.5f).coerceIn(15f, 22.5f)
    val paras = page.bodyParagraphs

    paras.forEachIndexed { idx, rawPara ->
        val nextPara = paras.getOrNull(idx + 1)
        val kind = remember(rawPara, nextPara, lang) {
            classifyReaderParagraph(rawPara, lang, nextPara)
        }
        when (kind) {
            ReaderParagraphKind.SUBHEADING -> {
                val headingText = rawPara
                    .removePrefix("### ")
                    .removePrefix("## ")
                    .removePrefix("# ")
                    .trim()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = if (idx == 0) 2.dp else 8.dp, bottom = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    IslamicRichText(
                        text = headingText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = subHeadingSp.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = (subHeadingSp * 1.42f).sp,
                            fontFamily = chosenBodyFont
                        ),
                        color = readerTheme.accent,
                        arabicColor = readerTheme.accent,
                        highlightQuery = activeSearchHighlight,
                        highlightColor = readerTheme.accent.copy(alpha = 0.28f),
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(readerTheme.accent.copy(alpha = 0.55f))
                    )
                }
            }
            ReaderParagraphKind.REFERENCE -> {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = readerTheme.accent.copy(alpha = 0.055f),
                    border = BorderStroke(0.7.dp, readerTheme.divider.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 1.dp, bottom = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = readerTheme.accent.copy(alpha = 0.78f),
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .size(13.dp)
                        )
                        IslamicRichText(
                            text = rawPara,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = refSp.sp,
                                lineHeight = (refSp * 1.54f).sp,
                                fontFamily = chosenBodyFont
                            ),
                            color = readerTheme.muted,
                            arabicColor = readerTheme.accent.copy(alpha = 0.85f),
                            highlightQuery = activeSearchHighlight,
                            highlightColor = readerTheme.accent.copy(alpha = 0.28f),
                            textAlign = TextAlign.Start,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            ReaderParagraphKind.ARABIC_VERSE -> {
                val verseSp = (arabicSp - 2f).coerceIn(18f, 28f)
                val verseAnnotated = remember(rawPara, fonts.arabic, activeSearchHighlight, readerTheme.accent) {
                    com.example.ui.components.formatIslamicRichText(
                        text = rawPara,
                        arabicFont = fonts.arabic,
                        primaryIsRtl = true,
                        highlightQuery = activeSearchHighlight,
                        highlightColor = readerTheme.accent.copy(alpha = 0.28f)
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = verseAnnotated,
                        fontFamily = fonts.arabic,
                        fontSize = verseSp.sp,
                        lineHeight = (verseSp * 2.08f).sp,
                        color = readerTheme.text,
                        textAlign = TextAlign.Right,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    )
                }
            }
            ReaderParagraphKind.URDU_PROSE -> {
                val urduSp = (bodySp + 0.5f).coerceIn(14.5f, 22f)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    IslamicRichText(
                        text = rawPara,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = urduSp.sp,
                            lineHeight = (urduSp * 2.25f).sp,
                            fontFamily = fonts.urdu
                        ),
                        color = readerTheme.text,
                        arabicColor = readerTheme.accent,
                        highlightQuery = activeSearchHighlight,
                        highlightColor = readerTheme.accent.copy(alpha = 0.28f),
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    )
                }
            }
            ReaderParagraphKind.BODY -> {
                IslamicRichText(
                    text = rawPara,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = bodySp.sp,
                        lineHeight = (bodySp * 1.92f).sp,
                        fontFamily = chosenBodyFont
                    ),
                    color = readerTheme.text,
                    arabicColor = readerTheme.accent,
                    highlightQuery = activeSearchHighlight,
                    highlightColor = readerTheme.accent.copy(alpha = 0.28f),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (page.isChapterEnd) {
        val chapterSource = page.chapter.source.trim()
        val showFooterSource = remember(chapterSource, page.chapter.title, page.chapter.body) {
            if (chapterSource.isBlank()) {
                false
            } else {
                val normSrc = chapterSource.lowercase().replace(Regex("""[\s\p{Punct}]"""), "")
                val normTitle = page.chapter.title.lowercase().replace(Regex("""[\s\p{Punct}]"""), "")
                val normBody = page.chapter.body.lowercase().replace(Regex("""[\s\p{Punct}]"""), "")
                normSrc.length >= 4 && normSrc != normTitle && !normBody.contains(normSrc)
            }
        }
        if (showFooterSource) {
            val formattedSource = if (CITATION_HEADER_REGEX.containsMatchIn(chapterSource)) {
                chapterSource
            } else {
                val hasBangla = chapterSource.any { it in '\u0980'..'\u09FF' }
                val hasArabicOrUrdu = chapterSource.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }
                when {
                    hasArabicOrUrdu && !hasBangla -> "حوالہ: $chapterSource"
                    hasBangla -> "তথ্যসূত্র: $chapterSource"
                    else -> "Reference: $chapterSource"
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = readerTheme.accent.copy(alpha = 0.055f),
                border = BorderStroke(0.7.dp, readerTheme.divider.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = readerTheme.accent.copy(alpha = 0.78f),
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(13.dp)
                    )
                    IslamicRichText(
                        text = formattedSource,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = refSp.sp,
                            lineHeight = (refSp * 1.54f).sp,
                            fontFamily = chosenBodyFont
                        ),
                        color = readerTheme.muted,
                        arabicColor = readerTheme.accent.copy(alpha = 0.85f),
                        highlightQuery = activeSearchHighlight,
                        highlightColor = readerTheme.accent.copy(alpha = 0.28f),
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        val endMarker = when (lang) {
            AppLanguage.BANGLA -> "  ❖ সমাপ্ত ❖  "
            AppLanguage.URDU -> "  ❖ اختتام ❖  "
            AppLanguage.ENGLISH -> "  ❖ End of Chapter ❖  "
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.width(44.dp).height(1.dp).background(readerTheme.divider))
            Text(
                text = endMarker,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                color = readerTheme.accent.copy(alpha = 0.88f),
                fontWeight = FontWeight.Bold
            )
            Box(modifier = Modifier.width(44.dp).height(1.dp).background(readerTheme.divider))
        }
    }
}

