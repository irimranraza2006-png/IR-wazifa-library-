package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.QuranChapter
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ARABIC_RUN_REGEX =
    Regex("""[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\uFB50-\uFDFF\uFE70-\uFEFF]+(?:\s+[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\uFB50-\uFDFF\uFE70-\uFEFF]+)*""")

/**
 * Formats mixed Bangla/English + Arabic text so `ﷺ` and Arabic honorifics/titles
 * (`عَلَيْهِ السَّلَامُ`, `رَضِيَ اللَّهُ عَنْهُ`, `رَحْمَةُ اللَّهِ عَلَيْهِ`, Arabic Surah/Para names)
 * always render with the dedicated Quranic Arabic font (`amiri.ttf`) instead of UI Latin/Bengali fallback.
 */
fun formatIslamicRichText(
    text: String,
    arabicFont: FontFamily,
    arabicColor: Color? = null,
    arabicFontSize: TextUnit = TextUnit.Unspecified
): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString("")
    return buildAnnotatedString {
        var cursor = 0
        for (match in ARABIC_RUN_REGEX.findAll(text)) {
            if (match.range.first > cursor) {
                append(text.substring(cursor, match.range.first))
            }
            val span = match.value
            pushStyle(
                SpanStyle(
                    fontFamily = arabicFont,
                    color = arabicColor ?: Color.Unspecified,
                    fontSize = arabicFontSize
                )
            )
            append(span)
            pop()
            cursor = match.range.last + 1
        }
        if (cursor < text.length) {
            append(text.substring(cursor))
        }
    }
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
    overflow: TextOverflow = TextOverflow.Clip
) {
    val fonts = LocalAppFonts.current
    val effectiveStyle = LocalTextStyle.current.merge(style)
    val resolvedArabicSize = remember(arabicFontSize, effectiveStyle.fontSize) {
        if (arabicFontSize != TextUnit.Unspecified) {
            arabicFontSize
        } else if (effectiveStyle.fontSize != TextUnit.Unspecified) {
            (effectiveStyle.fontSize.value * 1.12f).sp
        } else {
            TextUnit.Unspecified
        }
    }
    val annotated = remember(text, fonts.arabic, arabicColor, resolvedArabicSize) {
        formatIslamicRichText(
            text = text,
            arabicFont = fonts.arabic,
            arabicColor = arabicColor,
            arabicFontSize = resolvedArabicSize
        )
    }
    Text(
        text = annotated,
        modifier = modifier,
        style = effectiveStyle,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow
    )
}

/**
 * Circular scalloped Quranic Ayah rosette medallion (like printed Mushaf end-of-ayah markers)
 * with the ayah number cleanly centered inside the circle.
 */
@Composable
fun QuranAyahMedallion(
    numberText: String,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    ringColor: Color = LocalLiquidGlassColors.current.primaryAccent,
    fillColor: Color = LocalLiquidGlassColors.current.primaryAccent.copy(alpha = 0.13f),
    textColor: Color = LocalLiquidGlassColors.current.primaryAccent,
    fontFamily: FontFamily = LocalAppFonts.current.arabic
) {
    val digitCount = numberText.length
    val numberFontSize = remember(size, digitCount) {
        val base = size.value * when {
            digitCount >= 3 -> 0.34f
            digitCount == 2 -> 0.40f
            else -> 0.46f
        }
        base.coerceAtLeast(9f).sp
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
            val innerR = outerR * 0.78f
            val strokeThin = (minOf(w, h) * 0.045f).coerceAtLeast(1.1f)

            // Subtle 8-point scalloped Quranic rosette silhouette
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
                color = ringColor.copy(alpha = 0.88f),
                style = Stroke(width = strokeThin)
            )
            drawCircle(
                color = ringColor.copy(alpha = 0.55f),
                radius = innerR,
                center = Offset(cx, cy),
                style = Stroke(width = (strokeThin * 0.72f).coerceAtLeast(0.8f))
            )
        }
        Text(
            text = numberText,
            fontFamily = fontFamily,
            fontSize = numberFontSize,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center,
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
    val fonts = LocalAppFonts.current
    val digits = remember(ayahNumber) { toArabicIndicDigits(ayahNumber) }
    val sizeSp = remember(fontSizeSp) { (fontSizeSp * 1.18f).coerceIn(22f, 44f) }
    return remember(key, digits, sizeSp, ringColor, fonts.arabic) {
        mapOf(
            key to InlineTextContent(
                placeholder = Placeholder(
                    width = sizeSp.sp,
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
                        size = (sizeSp * 0.96f).dp,
                        ringColor = ringColor,
                        fillColor = ringColor.copy(alpha = 0.12f),
                        textColor = ringColor,
                        fontFamily = fonts.arabic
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
    val inlineKey = "ayah_medallion_$ayahNumber"
    val inlineContent = rememberInlineAyahMedallionContent(
        key = inlineKey,
        ayahNumber = ayahNumber,
        fontSizeSp = fontSizeSp,
        ringColor = colors.primaryAccent
    )
    val annotated = remember(arabicText, inlineKey) {
        buildAnnotatedString {
            append(arabicText.trim())
            append(" ")
            appendInlineContent(inlineKey, "۝")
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
 * Formats a Surah title for UI without writing Arabic pronunciations in Bangla.
 * In Bangla & English, displays Surah number + its translated meaning (if non-transliteration),
 * while the Arabic Surah name (`سُورَةُ ...`) is always rendered in Arabic script.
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
            val meaning = chapter.meaningBn.trim()
            if (meaning.isNotBlank() && meaning != chapter.banglaName) {
                "$surahPrefix $formattedNumber • $meaning"
            } else {
                "$surahPrefix $formattedNumber"
            }
        }
        AppLanguage.ENGLISH -> {
            val meaning = chapter.meaningEn.trim()
            if (meaning.isNotBlank()) {
                "$surahPrefix $formattedNumber • $meaning"
            } else {
                "$surahPrefix $formattedNumber"
            }
        }
    }
}
