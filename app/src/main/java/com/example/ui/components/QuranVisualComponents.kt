package com.example.ui.components

import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.QuranChapter
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.MixedScriptBidiHelper
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ARABIC_OR_URDU_RUN_REGEX =
    Regex("""[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\uFB50-\uFDFF\uFE70-\uFEFF]+(?:\s+[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\uFB50-\uFDFF\uFE70-\uFEFF]+)*""")
private val BANGLA_RUN_REGEX =
    Regex("""[\u0980-\u09FF]+(?:\s+[\u0980-\u09FF]+)*""")
private val URDU_MARKER_CHARS = setOf('ے', 'پ', 'ٹ', 'ڈ', 'ڑ', 'ں', 'ہ', 'ک', 'گ', 'چ', 'ژ', 'ھ', '۔')
private val AYAH_END_GLYPH_REGEX = Regex("""\s*\u06DD([\u0660-\u0669\u06F0-\u06F90-9]*)\s*""")
private val STRAY_CONTROL_REGEX = Regex("""[\u200B\u200E\u200F\u202A-\u202E\u2066-\u2069\uFEFF]""")
private val QURAN_PUA_REGEX = Regex("""[\uE000-\uF8FF]""")
private val QURAN_ALT_SPACE_REGEX = Regex("""[\u00A0\u2002\u2003]""")
private val SPACE_BEFORE_ARABIC_MARK_REGEX = Regex("""\s+([\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED])""")
private val EMPTY_BRACKET_REGEX = Regex("""\(\s*\)|\[\s*]|\{\s*\}""")

private val STRAY_SYMBOLS_REGEX = Regex("""[{}«»﴿﴾*#●▪▫►▸★☆✦❖]+""")
private val REPEATED_DASHES_REGEX = Regex("""\s*[-_]{3,}\s*""")
private val DUPLICATE_DANDA_REGEX = Regex("""।{2,}""")
private val DUPLICATE_COMMA_REGEX = Regex(""",{2,}""")
private val DUPLICATE_COLON_REGEX = Regex(""":{2,}""")
private val DOUBLE_DOT_REGEX = Regex("""(?<!\.)\.{2}(?!\.)""")
private val SPACE_BEFORE_PUNCT_REGEX = Regex("""\s+([,।?!:;])""")
private val INLINE_BULLET_DOT_REGEX = Regex("""\s*[•]+\s*""")
private val LINE_LEAD_DASH_REGEX = Regex("""(?m)^\s*[-–—]\s+""")
private val EXTRA_PAREN_SPACE_OPEN = Regex("""\(\s+""")
private val EXTRA_PAREN_SPACE_CLOSE = Regex("""\s+\)""")
private val REFERENCE_PAREN_REGEX = Regex("""\(\s*(সূত্র|حوالہ|Ref|Source)\s*[:：]\s*([^)]+)\)""", RegexOption.IGNORE_CASE)
private val INLINE_NUMBER_SPLIT_REGEX = Regex("""(?<!\n)\s+(?=(?:[০-৯0-9]{1,2}[.)]|•)\s+)""")
private val MULTI_SPACE_REGEX = Regex("""[ \t]{2,}""")
private val LINE_EDGE_SPACE_REGEX = Regex(""" *\n *""")
private val MULTI_NEWLINE_REGEX = Regex("""\n{3,}""")
private val BULLET_NUM_PREFIX_REGEX = Regex("""^[০-৯0-9]{1,2}[.)]\s+.*""")

private val structuredProseCache = LruCache<String, List<StructuredProseLine>>(160)
private val islamicRichTextCache = LruCache<String, AnnotatedString>(240)

private fun sanitizeQuranicSegment(text: String): String {
    if (text.isEmpty()) return ""
    return text
        .replace(STRAY_CONTROL_REGEX, "")
        .replace(QURAN_PUA_REGEX, "")
        .replace('\uFE8E', '\u0627')
        .replace(QURAN_ALT_SPACE_REGEX, " ")
        .replace(SPACE_BEFORE_ARABIC_MARK_REGEX, "$1")
        .replace(MULTI_SPACE_REGEX, " ")
}

/**
 * Sanitizes Quranic Arabic text so custom fonts never produce tofu/CJK fallback glyphs,
 * isolated dotted circles before waqf marks, or colliding control characters.
 */
fun sanitizeQuranicArabicText(text: String): String {
    if (text.isEmpty()) return ""
    return sanitizeQuranicSegment(text)
        .replace("\u06DD", "")
        .trim()
}

/**
 * Cleans stray brackets, braces, decorative symbols, duplicate punctuation, and awkward whitespace
 * from localized prose while cleanly unwrapping parenthesized source references.
 */
private val DETACHED_BN_E_KA_REGEX =
    Regex("""(?:(?<=^)|(?<=[\s\u0600-\u06FF\u0750-\u077F\uFB50-\uFDFF\uFE70-\uFEFF]))ে\s+ক(?=[\s.,।;:?!)]|$)""")
private val LEADING_BN_COMBINING_REGEX =
    Regex("""(?m)(^|[\s(\["\u0600-\u06FF\u0750-\u077F\uFB50-\uFDFF\uFE70-\uFEFF])[\u09BE-\u09CD\u09D7]+""")
private val ORPHAN_ARABIC_MARK_IN_PROSE_REGEX =
    Regex("""(?m)(^|[\s\u0980-\u09FF])[\u064B-\u065F\u0670]+(?=[\s\u0980-\u09FF]|$)""")

fun cleanDisplayProse(text: String): String {
    if (text.isEmpty()) return ""
    return text
        .replace(STRAY_CONTROL_REGEX, "")
        .replace("\uFFFD", "")
        .replace("□", "")
        .replace("■", "")
        .replace("◌", "")
        .replace("Ò", "")
        .replace(DETACHED_BN_E_KA_REGEX, "কে")
        .replace(ORPHAN_ARABIC_MARK_IN_PROSE_REGEX, "$1")
        .replace(LEADING_BN_COMBINING_REGEX, "$1")
        .replace(EMPTY_BRACKET_REGEX, "")
        .replace(STRAY_SYMBOLS_REGEX, "")
        .replace(REPEATED_DASHES_REGEX, "\n")
        .replace("[", "")
        .replace("]", "")
        .replace(EXTRA_PAREN_SPACE_OPEN, "(")
        .replace(EXTRA_PAREN_SPACE_CLOSE, ")")
        .replace(REFERENCE_PAREN_REGEX) { mr ->
            val label = mr.groupValues[1].trim()
            val ref = mr.groupValues[2].trim()
            "\n$label: $ref"
        }
        .replace(LINE_LEAD_DASH_REGEX, "- ")
        .replace(Regex("(?m)^\\s*[•]+\\s*"), "- ")
        .replace(INLINE_BULLET_DOT_REGEX, ", ")
        .replace(DUPLICATE_DANDA_REGEX, "।")
        .replace(DUPLICATE_COMMA_REGEX, ",")
        .replace(DUPLICATE_COLON_REGEX, ":")
        .replace(DOUBLE_DOT_REGEX, ".")
        .replace(SPACE_BEFORE_PUNCT_REGEX, "$1")
        .replace(MULTI_SPACE_REGEX, " ")
        .replace(LINE_EDGE_SPACE_REGEX, "\n")
        .replace(Regex("""(?m)^[।,;:ঃ،]+[\s]*"""), "")
        .replace(MULTI_NEWLINE_REGEX, "\n\n")
        .trim()
}

data class StructuredProseLine(
    val text: String,
    val isBulletPoint: Boolean = false,
    val isReference: Boolean = false,
    val isHeading: Boolean = false
)

/**
 * Converts cleaned multi-sentence prose (Amal instructions, virtues, guidelines) into crisp
 * scannable points and subtle reference lines so readers clearly see what to read and how.
 */
fun parseStructuredProseLines(rawText: String): List<StructuredProseLine> {
    if (rawText.isBlank()) return emptyList()
    structuredProseCache.get(rawText)?.let { return it }
    val preExpanded = rawText.replace(INLINE_NUMBER_SPLIT_REGEX, "\n")
    val cleaned = cleanDisplayProse(preExpanded)
    if (cleaned.isBlank()) return emptyList()
    val parsed = cleaned.split('\n')
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .map { line ->
            val isRef = line.startsWith("সূত্র:") ||
                line.startsWith("حوالہ:") ||
                line.startsWith("Ref:") ||
                line.startsWith("Source:")
            val isBullet = !isRef && (
                line.startsWith("- ") ||
                    BULLET_NUM_PREFIX_REGEX.matches(line)
                )
            val normalizedText = if (line.startsWith("- ")) {
                line.removePrefix("-").trim()
            } else {
                line
            }
            val isHeading = !isRef && !isBullet && normalizedText.length <= 48 &&
                (normalizedText.endsWith(":") || normalizedText.endsWith("："))
            StructuredProseLine(
                text = normalizedText,
                isBulletPoint = isBullet,
                isReference = isRef,
                isHeading = isHeading
            )
        }
    structuredProseCache.put(rawText, parsed)
    return parsed
}

private val HARAKAT_MARKS_REGEX = Regex("[\\u064B-\\u0652\\u0670]")

/**
 * Formats multi-script Islamic text (Bangla + Arabic + Urdu + English) so EVERY script
 * renders strictly in its own configured font (`fonts.bangla`, `fonts.arabic`, `fonts.urdu`, `fonts.english`)
 * with Unicode BiDi isolation and zero cross-script glyph corruption or alignment flips.
 */
fun formatIslamicRichText(
    text: String,
    arabicFont: FontFamily,
    urduFont: FontFamily = arabicFont,
    banglaFont: FontFamily? = null,
    preferUrduForArabicScript: Boolean = false,
    arabicColor: Color? = null,
    arabicFontSize: TextUnit = TextUnit.Unspecified,
    primaryIsRtl: Boolean? = null,
    wholeTextIsUrdu: Boolean = false,
    highlightQuery: String = "",
    highlightColor: Color = Color(0x66FFD54F)
): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString("")
    val activeLang = if (preferUrduForArabicScript) AppLanguage.URDU else AppLanguage.BANGLA
    val detectedKind = MixedScriptBidiHelper.detectScriptKind(text, activeLang)
    val resolvedPrimaryRtl = primaryIsRtl ?: (
        detectedKind == MixedScriptBidiHelper.ScriptKind.URDU_PROSE ||
            detectedKind == MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE
        )
    val resolvedWholeUrdu = wholeTextIsUrdu || detectedKind == MixedScriptBidiHelper.ScriptKind.URDU_PROSE
    val trimmedQuery = highlightQuery.trim()

    val cacheKey = "${System.identityHashCode(arabicFont)}:${System.identityHashCode(urduFont)}:${System.identityHashCode(banglaFont)}:$preferUrduForArabicScript:$resolvedPrimaryRtl:$resolvedWholeUrdu:${arabicColor?.value ?: 0UL}:${arabicFontSize.value}:$trimmedQuery:${highlightColor.value}:$text"
    islamicRichTextCache.get(cacheKey)?.let { return it }

    val cleaned = cleanDisplayProse(text)
    val bidiSafe = MixedScriptBidiHelper.isolateMixedScriptForBidi(cleaned, primaryIsRtl = resolvedPrimaryRtl)

    val built = buildAnnotatedString {
        append(bidiSafe)
        // Style Bangla runs with the dedicated Bangla font if provided
        if (banglaFont != null) {
            for (m in BANGLA_RUN_REGEX.findAll(bidiSafe)) {
                addStyle(
                    style = SpanStyle(fontFamily = banglaFont),
                    start = m.range.first,
                    end = m.range.last + 1
                )
            }
        }
        // Style Arabic / Urdu runs with their respective dedicated fonts
        for (match in ARABIC_OR_URDU_RUN_REGEX.findAll(bidiSafe)) {
            val span = match.value
            val isUrduRun = MixedScriptBidiHelper.isUrduRunInMixedText(
                span = span,
                preferUrduForArabicScript = preferUrduForArabicScript,
                wholeTextIsUrdu = resolvedWholeUrdu
            )
            val targetFont = if (isUrduRun) urduFont else arabicFont
            addStyle(
                style = SpanStyle(
                    fontFamily = targetFont,
                    color = if (isUrduRun) Color.Unspecified else (arabicColor ?: Color.Unspecified),
                    fontSize = if (isUrduRun) TextUnit.Unspecified else arabicFontSize
                ),
                start = match.range.first,
                end = match.range.last + 1
            )
        }
        // Guarantee ﷺ ligature always renders with a crisp calligraphic glyph across all font presets
        val sawSymbolSize = if (arabicFontSize != TextUnit.Unspecified) {
            (arabicFontSize.value * 1.14f).sp
        } else {
            TextUnit.Unspecified
        }
        var sawIdx = bidiSafe.indexOf('ﷺ')
        while (sawIdx >= 0) {
            addStyle(
                style = SpanStyle(
                    fontFamily = com.example.ui.theme.FontCatalog.honorificSymbolFont,
                    color = arabicColor ?: Color.Unspecified,
                    fontSize = sawSymbolSize
                ),
                start = sawIdx,
                end = sawIdx + 1
            )
            sawIdx = bidiSafe.indexOf('ﷺ', sawIdx + 1)
        }
        // Highlight search query matches (case-insensitive)
        if (trimmedQuery.length >= 2) {
            var searchStart = 0
            while (searchStart < bidiSafe.length) {
                val matchIdx = bidiSafe.indexOf(trimmedQuery, startIndex = searchStart, ignoreCase = true)
                if (matchIdx < 0) break
                val matchEnd = (matchIdx + trimmedQuery.length).coerceAtMost(bidiSafe.length)
                addStyle(
                    style = SpanStyle(
                        background = highlightColor,
                        fontWeight = FontWeight.Bold
                    ),
                    start = matchIdx,
                    end = matchEnd
                )
                searchStart = matchEnd
            }
        }
    }
    islamicRichTextCache.put(cacheKey, built)
    return built
}

@Composable
fun IslamicRichText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    arabicColor: Color? = null,
    arabicFontSize: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    highlightQuery: String = "",
    highlightColor: Color = Color(0x66FFD54F)
) {
    val fonts = LocalAppFonts.current
    val activeLang = com.example.ui.theme.LocalAppSettings.current.language
    val isUrduUi = activeLang == AppLanguage.URDU
    val scriptKind = remember(text, activeLang) {
        MixedScriptBidiHelper.detectScriptKind(text, activeLang)
    }
    val paragraphIsRtl = scriptKind == MixedScriptBidiHelper.ScriptKind.URDU_PROSE ||
        scriptKind == MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE
    val wholeTextIsUrdu = scriptKind == MixedScriptBidiHelper.ScriptKind.URDU_PROSE

    val baseStyle = LocalTextStyle.current.merge(style)
    val hasInlineArabicInBangla = remember(text, scriptKind) {
        scriptKind == MixedScriptBidiHelper.ScriptKind.BANGLA_PROSE && ARABIC_OR_URDU_RUN_REGEX.containsMatchIn(text)
    }
    val adjustedLineHeight = remember(baseStyle.fontSize, baseStyle.lineHeight, wholeTextIsUrdu, hasInlineArabicInBangla) {
        if (baseStyle.fontSize == TextUnit.Unspecified) {
            baseStyle.lineHeight
        } else if (wholeTextIsUrdu) {
            val minNastaliqLine = baseStyle.fontSize.value * 2.25f
            val maxNastaliqLine = baseStyle.fontSize.value * 2.65f
            val currentLh = if (baseStyle.lineHeight != TextUnit.Unspecified) baseStyle.lineHeight.value else minNastaliqLine
            currentLh.coerceIn(minNastaliqLine, maxNastaliqLine).sp
        } else if (hasInlineArabicInBangla) {
            val minMixedLine = baseStyle.fontSize.value * 1.90f
            val currentLh = if (baseStyle.lineHeight != TextUnit.Unspecified) baseStyle.lineHeight.value else minMixedLine
            currentLh.coerceAtLeast(minMixedLine).sp
        } else {
            baseStyle.lineHeight
        }
    }
    val effectiveStyle = baseStyle.copy(
        fontFamily = when {
            wholeTextIsUrdu -> fonts.urdu
            scriptKind == MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE -> fonts.arabic
            scriptKind == MixedScriptBidiHelper.ScriptKind.BANGLA_PROSE -> baseStyle.fontFamily ?: fonts.bangla
            else -> baseStyle.fontFamily ?: fonts.english
        },
        lineHeight = adjustedLineHeight,
        lineHeightStyle = if (wholeTextIsUrdu || hasInlineArabicInBangla) {
            LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None
            )
        } else {
            baseStyle.lineHeightStyle
        },
        textDirection = if (paragraphIsRtl) TextDirection.Rtl else TextDirection.Ltr
    )
    val resolvedArabicSize = remember(arabicFontSize, effectiveStyle.fontSize) {
        if (arabicFontSize != TextUnit.Unspecified) {
            arabicFontSize
        } else if (effectiveStyle.fontSize != TextUnit.Unspecified) {
            (effectiveStyle.fontSize.value * 1.04f).sp
        } else {
            TextUnit.Unspecified
        }
    }
    val annotated = remember(
        text,
        fonts.arabic,
        fonts.urdu,
        fonts.bangla,
        isUrduUi,
        paragraphIsRtl,
        wholeTextIsUrdu,
        arabicColor,
        resolvedArabicSize,
        highlightQuery,
        highlightColor
    ) {
        formatIslamicRichText(
            text = text,
            arabicFont = fonts.arabic,
            urduFont = fonts.urdu,
            banglaFont = fonts.bangla,
            preferUrduForArabicScript = isUrduUi,
            arabicColor = arabicColor,
            arabicFontSize = resolvedArabicSize,
            primaryIsRtl = paragraphIsRtl,
            wholeTextIsUrdu = wholeTextIsUrdu,
            highlightQuery = highlightQuery,
            highlightColor = highlightColor
        )
    }
    val layoutDirection = if (paragraphIsRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val resolvedAlign = textAlign ?: TextAlign.Start
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Text(
            text = annotated,
            modifier = modifier,
            style = effectiveStyle,
            color = color,
            textAlign = resolvedAlign,
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

@Composable
fun StructuredProseView(
    text: String,
    bodyStyle: TextStyle,
    bodyColor: Color,
    accentColor: Color,
    mutedColor: Color,
    modifier: Modifier = Modifier
) {
    val lines = remember(text) { parseStructuredProseLines(text) }
    androidx.compose.foundation.layout.Column(
        modifier = modifier,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(5.dp)
    ) {
        lines.forEach { line ->
            when {
                line.isHeading -> {
                    IslamicRichText(
                        text = line.text,
                        style = bodyStyle.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                }
                line.isReference -> {
                    IslamicRichText(
                        text = line.text,
                        style = bodyStyle.copy(
                            fontSize = (bodyStyle.fontSize.value * 0.88f).coerceAtLeast(12f).sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = mutedColor
                    )
                }
                line.isBulletPoint -> {
                    androidx.compose.foundation.layout.Row(
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .size(5.dp)
                                .background(
                                    color = accentColor.copy(alpha = 0.85f),
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                        )
                        IslamicRichText(
                            text = line.text,
                            style = bodyStyle,
                            color = bodyColor,
                            arabicColor = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                else -> {
                    IslamicRichText(
                        text = line.text,
                        style = bodyStyle,
                        color = bodyColor,
                        arabicColor = accentColor
                    )
                }
            }
        }
    }
}

/**
 * Renders any Arabic/Quranic text block (such as Wazifa Surahs like Ikhlas/Falaq/Nas, Ayat al-Kursi,
 * Duas, or multi-ayah passages) replacing every raw `۝` (U+06DD) character with a clean,
 * non-overlapping scalloped circular `QuranAyahMedallion` rosette!
 */
@Composable
fun QuranicArabicText(
    arabicText: String,
    fontSizeSp: Float,
    lineHeightMultiplier: Float,
    textColor: Color,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    medallionColor: Color = LocalLiquidGlassColors.current.primaryAccent,
    fontFamily: FontFamily = LocalAppFonts.current.arabic
) {
    val settings = LocalAppSettings.current
    val normalizedText = remember(arabicText, settings.arabicFontKey) {
        normalizeQuranSukunForFont(arabicText, settings.arabicFontKey)
    }
    val hasAyahMarkers = remember(normalizedText) { normalizedText.contains('\u06DD') }
    if (!hasAyahMarkers) {
        val clean = remember(normalizedText) { sanitizeQuranicArabicText(normalizedText) }
        Text(
            text = clean,
            fontFamily = fontFamily,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
            color = textColor,
            textAlign = textAlign,
            modifier = modifier
        )
        return
    }

    val parsed = remember(normalizedText) {
        val markers = mutableListOf<Pair<String, String>>() // key -> digits
        var autoCounter = 1
        val annotated = buildAnnotatedString {
            var cursor = 0
            for (m in AYAH_END_GLYPH_REGEX.findAll(normalizedText)) {
                val segment = sanitizeQuranicSegment(normalizedText.substring(cursor, m.range.first))
                append(segment)
                val rawDigits = m.groupValues[1].trim()
                val displayDigits = if (rawDigits.isNotBlank()) rawDigits else toArabicIndicDigits(autoCounter)
                autoCounter++
                val key = "m_${markers.size}_$displayDigits"
                markers.add(key to displayDigits)
                append("\u200F\u00A0")
                appendInlineContent(key, "۝")
                append("\u00A0\u200F ")
                cursor = m.range.last + 1
            }
            if (cursor < normalizedText.length) {
                append(sanitizeQuranicSegment(normalizedText.substring(cursor)))
            }
        }
        annotated to markers
    }

    val density = LocalDensity.current
    val medallionSp = remember(fontSizeSp) { (fontSizeSp * 1.38f).coerceIn(28f, 52f) }
    val placeholderWidthSp = remember(medallionSp) { medallionSp * 1.24f }
    val medallionDp = remember(medallionSp, density) { with(density) { (medallionSp * 0.88f).sp.toDp() } }
    val inlineContent = remember(parsed.second, medallionSp, placeholderWidthSp, medallionDp, medallionColor) {
        parsed.second.associate { (key, digits) ->
            key to InlineTextContent(
                placeholder = Placeholder(
                    width = placeholderWidthSp.sp,
                    height = medallionSp.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    QuranAyahMedallion(
                        numberText = digits,
                        size = medallionDp,
                        ringColor = medallionColor,
                        fillColor = medallionColor.copy(alpha = 0.13f),
                        textColor = medallionColor
                    )
                }
            }
        }
    }

    Text(
        text = parsed.first,
        inlineContent = inlineContent,
        fontFamily = fontFamily,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
        color = textColor,
        textAlign = textAlign,
        modifier = modifier
    )
}

/**
 * Circular scalloped Quranic Ayah rosette medallion (like printed Bangladeshi Hafezi Mushaf markers)
 * with the ayah number cleanly centered inside the circle.
 */
/**
 * Dedicated bold Arabic-Indic numeral typeface guaranteed to contain crisp glyphs for U+0660..U+0669.
 * Indo-Pak fonts (naskh_nastaleeq_indopak, pdms_saleem_quran) leave U+0661..U+0669 empty, which caused
 * blank ayah medallions.
 */
private val AyahMedallionDigitFont: FontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic_bold, weight = FontWeight.Bold)
)

/**
 * Normalizes sukun/jazm marks so Indo-Pak comma/hook jazm renders properly even in fonts whose
 * U+06E1 and U+0652 glyphs are inverted (naskh_nastaleeq_indopak, muhammadi_bold).
 */
fun normalizeQuranSukunForFont(text: String, arabicFontKey: String): String {
    if (text.isEmpty()) return text
    return when (arabicFontKey) {
        "naskh_nastaleeq_indopak", "muhammadi_bold" -> text.replace('\u06E1', '\u0652')
        else -> text
    }
}

private fun containsArabicIndicOrExtendedDigits(text: String): Boolean {
    for (ch in text) {
        if (ch in '\u0660'..'\u0669' || ch in '\u06F0'..'\u06F9') return true
    }
    return false
}

@Composable
fun QuranAyahMedallion(
    numberText: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    ringColor: Color = LocalLiquidGlassColors.current.primaryAccent,
    fillColor: Color = LocalLiquidGlassColors.current.primaryAccent.copy(alpha = 0.13f),
    textColor: Color = LocalLiquidGlassColors.current.primaryAccent,
    fontFamily: FontFamily = LocalAppFonts.current.arabic
) {
    val digitCount = numberText.length
    val useSafeArabicDigitFont = remember(numberText) {
        containsArabicIndicOrExtendedDigits(numberText)
    }
    val resolvedFontFamily = if (useSafeArabicDigitFont) AyahMedallionDigitFont else fontFamily
    val numberFontSize = remember(size, digitCount) {
        val base = size.value * when {
            digitCount >= 3 -> 0.34f
            digitCount == 2 -> 0.41f
            else -> 0.48f
        }
        base.coerceAtLeast(9.5f).sp
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val outerR = minOf(w, h) * 0.46f
            val innerR = outerR * 0.77f
            val strokeThin = (minOf(w, h) * 0.048f).coerceAtLeast(1.05f)

            val petals = 8
            val steps = 64
            val path = Path()
            for (i in 0..steps) {
                val angle = (2.0 * PI * i) / steps
                val wave = 1.0 + 0.075 * cos(petals * angle)
                val r = outerR * wave.toFloat()
                val x = cx + r * cos(angle).toFloat()
                val y = cy + r * sin(angle).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()

            drawPath(path = path, color = fillColor)
            drawPath(
                path = path,
                color = ringColor.copy(alpha = 0.90f),
                style = Stroke(width = strokeThin)
            )
            drawCircle(
                color = ringColor.copy(alpha = 0.58f),
                radius = innerR,
                center = Offset(cx, cy),
                style = Stroke(width = (strokeThin * 0.72f).coerceAtLeast(0.8f))
            )
        }
        Text(
            text = numberText,
            style = TextStyle(
                fontFamily = resolvedFontFamily,
                fontSize = numberFontSize,
                lineHeight = numberFontSize,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                textDirection = TextDirection.Ltr
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

fun toArabicIndicDigits(number: Int): String {
    return number.toString().map { ch ->
        if (ch in '0'..'9') ('٠'.code + (ch - '0')).toChar() else ch
    }.joinToString("")
}

/**
 * Helper to create InlineTextContent map for an inline circular Ayah medallion inside Arabic text.
 */
@Composable
fun rememberInlineAyahMedallionContent(
    key: String,
    ayahNumber: Int,
    fontSizeSp: Float,
    ringColor: Color = LocalLiquidGlassColors.current.primaryAccent
): Map<String, InlineTextContent> {
    val density = LocalDensity.current
    val digits = remember(ayahNumber) { toArabicIndicDigits(ayahNumber) }
    val sizeSp = remember(fontSizeSp) { (fontSizeSp * 1.38f).coerceIn(28f, 52f) }
    val widthSp = remember(sizeSp) { sizeSp * 1.24f }
    val medallionDp = remember(sizeSp, density) { with(density) { (sizeSp * 0.88f).sp.toDp() } }
    return remember(key, digits, sizeSp, widthSp, medallionDp, ringColor) {
        mapOf(
            key to InlineTextContent(
                placeholder = Placeholder(
                    width = widthSp.sp,
                    height = sizeSp.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    QuranAyahMedallion(
                        numberText = digits,
                        size = medallionDp,
                        ringColor = ringColor,
                        fillColor = ringColor.copy(alpha = 0.13f),
                        textColor = ringColor
                    )
                }
            }
        )
    }
}

@Composable
fun ArabicAyahWithCircleMarker(
    arabicText: String,
    ayahNumber: Int,
    fontSizeSp: Float,
    lineHeightMultiplier: Float,
    textColor: Color,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val settings = LocalAppSettings.current
    val cleanText = remember(arabicText, settings.arabicFontKey) {
        normalizeQuranSukunForFont(sanitizeQuranicArabicText(arabicText), settings.arabicFontKey)
    }
    val inlineKey = "ayah_medallion_$ayahNumber"
    val inlineContent = rememberInlineAyahMedallionContent(
        key = inlineKey,
        ayahNumber = ayahNumber,
        fontSizeSp = fontSizeSp,
        ringColor = colors.primaryAccent
    )
    val annotated = remember(cleanText, inlineKey) {
        buildAnnotatedString {
            append(cleanText)
            append("\u200F\u00A0")
            appendInlineContent(inlineKey, "۝")
            append("\u00A0\u200F")
        }
    }
    Text(
        text = annotated,
        inlineContent = inlineContent,
        fontFamily = fonts.arabic,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
        color = textColor,
        textAlign = textAlign,
        modifier = modifier
    )
}

fun surahPrefixFor(lang: AppLanguage): String = when (lang) {
    AppLanguage.BANGLA -> "সূরা"
    AppLanguage.URDU -> "سورۃ"
    AppLanguage.ENGLISH -> "Surah"
}

/**
 * Formats a Surah title cleanly for UI without awkward transliteration clutter.
 */
fun formatSurahLabelWithoutTransliteration(
    chapter: QuranChapter?,
    lang: AppLanguage,
    formattedNumber: String,
    surahPrefix: String = surahPrefixFor(lang)
): String {
    if (chapter == null) return "$surahPrefix $formattedNumber"
    return when (lang) {
        AppLanguage.URDU -> {
            if (chapter.urduName.startsWith("سور")) chapter.urduName
            else "$surahPrefix ${chapter.urduName}"
        }
        AppLanguage.BANGLA -> {
            val bn = chapter.banglaName.trim()
            when {
                bn.startsWith("সূরা") -> bn
                bn.isNotBlank() -> "$surahPrefix $bn"
                else -> "$surahPrefix $formattedNumber"
            }
        }
        AppLanguage.ENGLISH -> {
            val meaning = chapter.meaningEn.trim()
            if (meaning.isNotBlank()) {
                "$surahPrefix $formattedNumber: $meaning"
            } else {
                "$surahPrefix $formattedNumber"
            }
        }
    }
}
