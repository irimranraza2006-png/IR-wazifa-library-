package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuranChapter
import com.example.data.model.QuranJuzMeta
import com.example.data.model.QuranVerse
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

private const val BISMILLAH_HAFEZI = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"
private const val TOTAL_HAFEZI_LINES = 15

@Immutable
data class HafeziPalette(
    val paperBg: Color,
    val borderPrimary: Color,
    val borderSecondary: Color,
    val ruleLineColor: Color,
    val marginLineColor: Color,
    val inkColor: Color,
    val accentInk: Color,
    val paraHighlightBg: Color,
    val cartoucheBg: Color,
    val headerStripBg: Color,
    val medallionRing: Color,
    val medallionFill: Color
)

@Composable
fun rememberHafeziPalette(isDark: Boolean): HafeziPalette {
    val eyeComfortMode = LocalAppSettings.current.eyeComfortMode
    return remember(isDark, eyeComfortMode) {
        when (eyeComfortMode) {
            com.example.data.model.EyeComfortMode.OLED_GLASS -> HafeziPalette(
                paperBg = Color(0xFF03060C),
                borderPrimary = Color(0xFF38BDF8),
                borderSecondary = Color(0xFF60A5FA),
                ruleLineColor = Color(0xFF38BDF8).copy(alpha = 0.20f),
                marginLineColor = Color(0xFF38BDF8).copy(alpha = 0.35f),
                inkColor = Color(0xFFF1F5F9),
                accentInk = Color(0xFF7DD3FC),
                paraHighlightBg = Color(0xFF0C182E),
                cartoucheBg = Color(0xFF0A1426),
                headerStripBg = Color(0xFF08101F),
                medallionRing = Color(0xFF38BDF8),
                medallionFill = Color(0x2238BDF8)
            )
            com.example.data.model.EyeComfortMode.WARM_SEPIA -> if (isDark) {
                HafeziPalette(
                    paperBg = Color(0xFF1A140D),
                    borderPrimary = Color(0xFFF5B041),
                    borderSecondary = Color(0xFFD97706),
                    ruleLineColor = Color(0xFFF5B041).copy(alpha = 0.22f),
                    marginLineColor = Color(0xFFF5B041).copy(alpha = 0.38f),
                    inkColor = Color(0xFFFDF6E9),
                    accentInk = Color(0xFFFBBF24),
                    paraHighlightBg = Color(0xFF2B2014),
                    cartoucheBg = Color(0xFF251C12),
                    headerStripBg = Color(0xFF21180F),
                    medallionRing = Color(0xFFF5B041),
                    medallionFill = Color(0x24F5B041)
                )
            } else {
                HafeziPalette(
                    paperBg = Color(0xFFFFFBF2),
                    borderPrimary = Color(0xFF9A5B13),
                    borderSecondary = Color(0xFFB46917),
                    ruleLineColor = Color(0xFF9A5B13).copy(alpha = 0.22f),
                    marginLineColor = Color(0xFF9A5B13).copy(alpha = 0.38f),
                    inkColor = Color(0xFF2B1D0E),
                    accentInk = Color(0xFF9A5B13),
                    paraHighlightBg = Color(0xFFF5E6C8),
                    cartoucheBg = Color(0xFFF9F0DC),
                    headerStripBg = Color(0xFFF7EBD3),
                    medallionRing = Color(0xFF9A5B13),
                    medallionFill = Color(0x189A5B13)
                )
            }
            com.example.data.model.EyeComfortMode.OFF -> if (isDark) {
                HafeziPalette(
                    paperBg = Color(0xFF091122),
                    borderPrimary = Color(0xFF38BDF8),
                    borderSecondary = Color(0xFFFBBF24),
                    ruleLineColor = Color(0xFF38BDF8).copy(alpha = 0.22f),
                    marginLineColor = Color(0xFF38BDF8).copy(alpha = 0.38f),
                    inkColor = Color(0xFFF8FAFC),
                    accentInk = Color(0xFF7DD3FC),
                    paraHighlightBg = Color(0xFF132647),
                    cartoucheBg = Color(0xFF10203B),
                    headerStripBg = Color(0xFF0E1B33),
                    medallionRing = Color(0xFF38BDF8),
                    medallionFill = Color(0x2238BDF8)
                )
            } else {
                HafeziPalette(
                    paperBg = Color(0xFFFFFFFF),
                    borderPrimary = Color(0xFF0369A1),
                    borderSecondary = Color(0xFF2563EB),
                    ruleLineColor = Color(0xFF0284C7).copy(alpha = 0.22f),
                    marginLineColor = Color(0xFF0284C7).copy(alpha = 0.40f),
                    inkColor = Color(0xFF0F172A),
                    accentInk = Color(0xFF0369A1),
                    paraHighlightBg = Color(0xFFE0F2FE),
                    cartoucheBg = Color(0xFFEFF6FF),
                    headerStripBg = Color(0xFFF0F7FF),
                    medallionRing = Color(0xFF0284C7),
                    medallionFill = Color(0x160284C7)
                )
            }
        }
    }
}

sealed interface HafeziLineSlot {
    data class SurahHeaderSlot(val chapter: QuranChapter) : HafeziLineSlot
    data object BismillahSlot : HafeziLineSlot
    data class VerseTokensSlot(
        val tokens: List<HafeziToken>,
        val isParaOpeningLine: Boolean = false
    ) : HafeziLineSlot
}

data class HafeziToken(
    val text: String,
    val verse: QuranVerse,
    val isAyahEnd: Boolean = false
)

private data class PageSurahBlock(
    val surahNumber: Int,
    val startsWithFirstAyah: Boolean,
    val verses: List<QuranVerse>
)

private fun splitVersesIntoSurahBlocks(verses: List<QuranVerse>): List<PageSurahBlock> {
    if (verses.isEmpty()) return emptyList()
    val result = mutableListOf<PageSurahBlock>()
    var currentSurah = verses.first().surahNumber
    var bucket = mutableListOf<QuranVerse>()
    for (v in verses) {
        if (v.surahNumber != currentSurah) {
            result.add(PageSurahBlock(currentSurah, bucket.first().ayahNumber == 1, bucket))
            currentSurah = v.surahNumber
            bucket = mutableListOf(v)
        } else {
            bucket.add(v)
        }
    }
    if (bucket.isNotEmpty()) {
        result.add(PageSurahBlock(currentSurah, bucket.first().ayahNumber == 1, bucket))
    }
    return result
}

private fun visualWeight(token: HafeziToken): Int {
    if (token.isAyahEnd) return 4
    var count = 0
    for (ch in token.text) {
        if (ch !in '\u064B'..'\u065F' && ch != '\u0670' && ch !in '\u06D6'..'\u06ED') {
            count++
        }
    }
    return count.coerceAtLeast(1) + 1
}

private fun partitionTokensIntoExactLines(
    tokens: List<HafeziToken>,
    targetLineCount: Int
): List<List<HafeziToken>> {
    if (targetLineCount <= 0 || tokens.isEmpty()) return emptyList()
    val safeTarget = targetLineCount.coerceAtMost(tokens.size)
    if (safeTarget == 1) return listOf(tokens)

    val weights = tokens.map { visualWeight(it) }
    val lines = mutableListOf<List<HafeziToken>>()
    var startIdx = 0
    for (lineIdx in 0 until safeTarget) {
        val remainingLines = safeTarget - lineIdx
        if (remainingLines == 1) {
            if (startIdx < tokens.size) {
                lines.add(tokens.subList(startIdx, tokens.size))
            }
            break
        }
        val remainingTokens = tokens.size - startIdx
        if (remainingTokens <= 0) break

        val remainingWeight = weights.subList(startIdx, tokens.size).sum()
        val idealWeight = (remainingWeight.toFloat() / remainingLines.toFloat()).coerceAtLeast(1f)

        var accum = 0
        var endIdx = startIdx
        val maxAllowedEnd = (tokens.size - (remainingLines - 1)).coerceAtLeast(startIdx + 1)

        while (endIdx < maxAllowedEnd) {
            val w = weights[endIdx]
            if (endIdx > startIdx && accum + w > idealWeight * 1.08f) {
                val diffWithout = kotlin.math.abs(idealWeight - accum)
                val diffWith = kotlin.math.abs((accum + w) - idealWeight)
                if (diffWithout <= diffWith) break
            }
            accum += w
            endIdx++
            if (accum >= idealWeight) break
        }
        if (endIdx < maxAllowedEnd && tokens[endIdx].isAyahEnd) {
            endIdx++
        }
        if (endIdx <= startIdx) endIdx = (startIdx + 1).coerceAtMost(tokens.size)
        lines.add(tokens.subList(startIdx, endIdx))
        startIdx = endIdx
    }
    return lines.filter { it.isNotEmpty() }
}

/**
 * Builds the authentic Bangladeshi 15-Line Hafezi Mushaf slot layout for a page:
 * - Page 1 (Al-Fatihah) & Page 2 (Al-Baqarah 1–5): Illuminated 7-line opening frame
 * - All standard pages (3..604): 15-line balanced Mushaf layout (Surah header = 2 slots,
 *   Bismillah = 1 slot, remaining slots evenly balanced without stretching short fragments).
 */
fun buildHafeziPageSlots(
    pageNumber: Int,
    verses: List<QuranVerse>,
    chapterMap: Map<Int, QuranChapter>,
    isParaStartPage: Boolean
): Pair<Boolean, List<HafeziLineSlot>> {
    val isIlluminatedOpeningPage = pageNumber == 1 || pageNumber == 2
    val targetTotalSlots = if (isIlluminatedOpeningPage) 7 else TOTAL_HAFEZI_LINES
    val blocks = splitVersesIntoSurahBlocks(verses)

    data class BlockPlan(
        val block: PageSurahBlock,
        val chapter: QuranChapter?,
        val hasSurahHeader: Boolean,
        val hasBismillah: Boolean,
        val tokens: List<HafeziToken>,
        val wordCount: Int,
        val totalWeight: Int
    )

    val plans = blocks.map { block ->
        val chapter = chapterMap[block.surahNumber]
        val hasHeader = block.startsWithFirstAyah && chapter != null
        val hasBismillah = hasHeader && chapter != null && chapter.hasBismillahPre && chapter.id != 1 && chapter.id != 9
        var wordsInBlock = 0
        val tokens = buildList {
            for (v in block.verses) {
                val clean = sanitizeQuranicArabicText(v.textIndoPak)
                val words = clean.split(Regex("""\s+""")).filter { it.isNotBlank() }
                wordsInBlock += words.size
                for (w in words) {
                    add(HafeziToken(text = w, verse = v, isAyahEnd = false))
                }
                add(HafeziToken(text = toArabicIndicDigits(v.ayahNumber), verse = v, isAyahEnd = true))
            }
        }
        BlockPlan(
            block = block,
            chapter = chapter,
            hasSurahHeader = hasHeader,
            hasBismillah = hasBismillah,
            tokens = tokens,
            wordCount = wordsInBlock.coerceAtLeast(1),
            totalWeight = tokens.sumOf { visualWeight(it) }.coerceAtLeast(1)
        )
    }

    val headerSlotsCount = plans.sumOf { p ->
        (if (p.hasSurahHeader) (if (isIlluminatedOpeningPage) 1 else 2) else 0) +
            (if (p.hasBismillah) 1 else 0)
    }
    val rawBudget = (targetTotalSlots - headerSlotsCount).coerceAtLeast(plans.size)

    // Safety guard: never stretch sparse fragments across 15 lines (1 word per line)
    val totalWordsOnPage = plans.sumOf { it.wordCount }.coerceAtLeast(1)
    val maxNaturalLines = if (isIlluminatedOpeningPage) {
        rawBudget
    } else if (totalWordsOnPage < 42) {
        (totalWordsOnPage / 5).coerceAtLeast(plans.size)
    } else {
        rawBudget
    }
    val verseLineBudget = rawBudget.coerceAtMost(maxNaturalLines)

    val totalTokenWeight = plans.sumOf { it.totalWeight }.coerceAtLeast(1)
    val allocatedLines = IntArray(plans.size) { 1 }
    var remainingBudget = (verseLineBudget - plans.size).coerceAtLeast(0)
    if (remainingBudget > 0 && plans.isNotEmpty()) {
        val exactExtras = plans.map { p -> (p.totalWeight.toFloat() / totalTokenWeight) * remainingBudget }
        for (i in plans.indices) {
            val whole = exactExtras[i].toInt()
            allocatedLines[i] += whole
            remainingBudget -= whole
        }
        val order = plans.indices.sortedByDescending { exactExtras[it] - exactExtras[it].toInt() }
        var k = 0
        while (remainingBudget > 0 && order.isNotEmpty()) {
            allocatedLines[order[k % order.size]]++
            remainingBudget--
            k++
        }
    }

    val slots = mutableListOf<HafeziLineSlot>()
    var highlightedFirstVerseLine = false
    for (i in plans.indices) {
        val plan = plans[i]
        if (plan.hasSurahHeader && plan.chapter != null) {
            slots.add(HafeziLineSlot.SurahHeaderSlot(plan.chapter))
        }
        if (plan.hasBismillah) {
            slots.add(HafeziLineSlot.BismillahSlot)
        }
        // Also prevent an individual tiny block from stretching 1 word per line
        val safeBlockLines = allocatedLines[i].coerceAtMost(
            if (plan.wordCount < 14 && !isIlluminatedOpeningPage) {
                (plan.wordCount / 4).coerceAtLeast(1)
            } else {
                allocatedLines[i]
            }
        )
        val lineChunks = partitionTokensIntoExactLines(plan.tokens, safeBlockLines)
        for (chunk in lineChunks) {
            val highlight = isParaStartPage && !highlightedFirstVerseLine && !isIlluminatedOpeningPage
            if (highlight) highlightedFirstVerseLine = true
            slots.add(HafeziLineSlot.VerseTokensSlot(chunk, isParaOpeningLine = highlight))
        }
    }

    return isIlluminatedOpeningPage to slots
}

private fun manzilForSurah(surahNumber: Int): Int = when {
    surahNumber <= 4 -> 1
    surahNumber <= 9 -> 2
    surahNumber <= 16 -> 3
    surahNumber <= 25 -> 4
    surahNumber <= 36 -> 5
    surahNumber <= 49 -> 6
    else -> 7
}

@Composable
fun AuthenticHafeziPageView(
    pageNumber: Int,
    juzNumber: Int,
    verses: List<QuranVerse>,
    chapterMap: Map<Int, QuranChapter>,
    juzMeta: QuranJuzMeta?,
    tapToTranslateEnabled: Boolean,
    onTapVerse: (QuranVerse) -> Unit,
    modifier: Modifier = Modifier,
    fillViewportHeight: Boolean = false,
    fontScaleMultiplier: Float = 1f
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language
    val palette = rememberHafeziPalette(colors.isDark)

    val isParaStartPage = juzMeta != null && juzMeta.startPage == pageNumber
    val firstVerse = verses.firstOrNull()
    val firstChapter = firstVerse?.surahNumber?.let { chapterMap[it] }
    val manzilNum = firstVerse?.surahNumber?.let { manzilForSurah(it) } ?: 1

    val (isOpeningPage, slots) = remember(pageNumber, verses, chapterMap, isParaStartPage) {
        buildHafeziPageSlots(pageNumber, verses, chapterMap, isParaStartPage)
    }

    // Honor user's chosen Arabic font size * pinch zoom multiplier.
    // Fit lines cleanly to a uniform 1-line Mushaf size at default scale (<= 22sp),
    // and let the whole page genuinely enlarge (with wrapping) whenever the user increases size or zooms.
    val targetFontSp = (settings.arabicFontSizeSp * fontScaleMultiplier).coerceIn(16f, 46f)
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mushaf_page_card_$pageNumber")
    ) {
        val isLandscape = maxWidth > 540.dp
        val outerPadding = if (isLandscape) 12.dp else 7.dp
        val frameHorizontalPadding = if (isOpeningPage) 16.dp else 13.dp
        val lineHorizontalChrome = (outerPadding + 2.dp + frameHorizontalPadding + 4.dp) * 2
        val lineMaxWidthPx = with(density) {
            (maxWidth - lineHorizontalChrome).coerceAtLeast(120.dp).toPx()
        }

        val (uniformFontSp, displaySlots, isReflowed) = remember(slots, lineMaxWidthPx, targetFontSp, fonts.arabic) {
            val verseLines = slots.filterIsInstance<HafeziLineSlot.VerseTokensSlot>()
            if (verseLines.isEmpty()) {
                Triple(targetFontSp, slots, false)
            } else {
                val naturalFitSp = solveUniformMushafPageFontSp(
                    verseLines = verseLines,
                    maxWidthPx = lineMaxWidthPx,
                    targetFontSp = 22f,
                    fontFamily = fonts.arabic,
                    textMeasurer = textMeasurer
                )
                if (targetFontSp > naturalFitSp + 0.5f) {
                    // Reflow contiguous verse tokens into strictly 1-line ruled rows at the larger font size
                    val reflowed = reflowSlotsToSingleLineRows(
                        slots = slots,
                        fontSizeSp = targetFontSp,
                        maxWidthPx = lineMaxWidthPx,
                        fontFamily = fonts.arabic,
                        textMeasurer = textMeasurer
                    )
                    Triple(targetFontSp, reflowed, true)
                } else {
                    val solved = solveUniformMushafPageFontSp(
                        verseLines = verseLines,
                        maxWidthPx = lineMaxWidthPx,
                        targetFontSp = targetFontSp,
                        fontFamily = fonts.arabic,
                        textMeasurer = textMeasurer
                    )
                    Triple(solved, slots, false)
                }
            }
        }

        val lineHeightDp: Dp = remember(uniformFontSp, isLandscape, fillViewportHeight) {
            val base = (uniformFontSp * if (isLandscape) 1.98f else 1.88f)
            base.coerceIn(36f, 82f).dp
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = palette.paperBg,
            border = BorderStroke(1.dp, palette.borderPrimary.copy(alpha = 0.42f)),
            shadowElevation = if (colors.isDark) 4.dp else 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = outerPadding, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Clean Mushaf Page Header Strip (Surah | Page No. | Para Name)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.headerStripBg)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val surahDisplay = if (firstChapter != null) {
                        "${formatDigits(firstChapter.id, lang)}. ${firstChapter.arabicName}"
                    } else ""
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = surahDisplay,
                            fontFamily = fonts.arabic,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "${formatDigits(pageNumber, lang)}  |  ${toArabicIndicDigits(pageNumber)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentInk,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    val paraRightText = if (juzMeta != null) {
                        "${juzMeta.arabicName} (${toArabicIndicDigits(juzNumber)})"
                    } else {
                        "${strings.quranParaPrefix} ${formatDigits(juzNumber, lang)}"
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = paraRightText,
                            fontFamily = fonts.arabic,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentInk,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Ornate Double Geometric Bangladeshi Hafezi Outer Frame + Khata Notebook Ruled Lines & Side Margins
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        val outerStroke = 1.6.dp.toPx()
                        val innerInset = 5.dp.toPx()
                        val marginInset = 11.dp.toPx()
                        val cornerR = 6.dp.toPx()

                        drawRoundRect(
                            color = palette.borderPrimary,
                            topLeft = Offset(outerStroke / 2f, outerStroke / 2f),
                            size = Size(w - outerStroke, h - outerStroke),
                            cornerRadius = CornerRadius(cornerR, cornerR),
                            style = Stroke(width = outerStroke)
                        )
                        drawRoundRect(
                            color = palette.borderSecondary.copy(alpha = 0.70f),
                            topLeft = Offset(innerInset, innerInset),
                            size = Size(w - innerInset * 2f, h - innerInset * 2f),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            style = Stroke(width = 0.9.dp.toPx())
                        )

                        // Crisp left & right notebook-style vertical margin lines inside the frame
                        drawLine(
                            color = palette.marginLineColor,
                            start = Offset(marginInset, innerInset + 2.dp.toPx()),
                            end = Offset(marginInset, h - innerInset - 2.dp.toPx()),
                            strokeWidth = 0.85.dp.toPx()
                        )
                        drawLine(
                            color = palette.marginLineColor,
                            start = Offset(w - marginInset, innerInset + 2.dp.toPx()),
                            end = Offset(w - marginInset, h - innerInset - 2.dp.toPx()),
                            strokeWidth = 0.85.dp.toPx()
                        )

                        val cornerPts = listOf(
                            Offset(innerInset, innerInset),
                            Offset(w - innerInset, innerInset),
                            Offset(innerInset, h - innerInset),
                            Offset(w - innerInset, h - innerInset)
                        )
                        val d = 3.5.dp.toPx()
                        cornerPts.forEach { c ->
                            val diamond = Path().apply {
                                moveTo(c.x, c.y - d)
                                lineTo(c.x + d, c.y)
                                lineTo(c.x, c.y + d)
                                lineTo(c.x - d, c.y)
                                close()
                            }
                            drawPath(diamond, color = palette.borderPrimary)
                        }

                        if (isOpeningPage) {
                            val crownW = w * 0.42f
                            val crownH = 14.dp.toPx()
                            val cx = w / 2f
                            val arch = Path().apply {
                                moveTo(cx - crownW / 2f, innerInset)
                                quadraticTo(cx, innerInset + crownH, cx + crownW / 2f, innerInset)
                            }
                            drawPath(
                                path = arch,
                                color = palette.borderSecondary.copy(alpha = 0.60f),
                                style = Stroke(width = 1.4.dp.toPx())
                            )
                        }
                    }

                    // Ruled Khata-style Manuscript Content (crisp horizontal ruled lines between every row)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (isOpeningPage) 16.dp else 13.dp,
                                vertical = if (isOpeningPage) 14.dp else 10.dp
                            ),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        if (isParaStartPage && !isOpeningPage) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الْجُزْءُ (${toArabicIndicDigits(juzNumber)})",
                                    fontFamily = fonts.arabic,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accentInk
                                )
                                Text(
                                    text = "${strings.quranParaPrefix} ${formatDigits(juzNumber, lang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accentInk,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        HorizontalDivider(
                            color = palette.ruleLineColor,
                            thickness = 0.75.dp
                        )

                        displaySlots.forEach { slot ->
                            when (slot) {
                                is HafeziLineSlot.SurahHeaderSlot -> {
                                    HafeziSurahCartouche(
                                        chapter = slot.chapter,
                                        palette = palette,
                                        height = if (isOpeningPage) lineHeightDp * 1.25f else (lineHeightDp * 1.48f).coerceIn(50.dp, 72.dp)
                                    )
                                }

                                is HafeziLineSlot.BismillahSlot -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = lineHeightDp)
                                            .padding(vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = BISMILLAH_HAFEZI,
                                                fontFamily = fonts.arabic,
                                                fontSize = uniformFontSp.coerceIn(18f, 34f).sp,
                                                lineHeight = (uniformFontSp.coerceIn(18f, 34f) * 1.65f).sp,
                                                color = palette.accentInk,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                is HafeziLineSlot.VerseTokensSlot -> {
                                    HafeziManuscriptLine(
                                        tokens = slot.tokens,
                                        minRowHeight = lineHeightDp,
                                        pageFontSp = uniformFontSp,
                                        maxLineWidthPx = lineMaxWidthPx,
                                        lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                                        isParaHighlight = slot.isParaOpeningLine,
                                        isCentered = isOpeningPage,
                                        forceSingleLine = isReflowed,
                                        palette = palette,
                                        tapToTranslateEnabled = tapToTranslateEnabled,
                                        onTapVerse = onTapVerse
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = palette.ruleLineColor,
                                thickness = 0.75.dp
                            )
                        }
                    }
                }

                // Subtle Bottom Manzil Footer (no duplicate Page/Para text)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "منزل ${toArabicIndicDigits(manzilNum)}",
                            fontFamily = fonts.arabic,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.accentInk.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean, ornate Bangladeshi Hafezi Surah Banner Ribbon (no nested boxy cards inside).
 */
@Composable
private fun HafeziSurahCartouche(
    chapter: QuranChapter,
    palette: HafeziPalette,
    height: Dp
) {
    val fonts = LocalAppFonts.current
    val revArabic = if (chapter.isMakki) "مَكِّيَّةٌ" else "مَدَنِيَّةٌ"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        palette.cartoucheBg,
                        palette.paraHighlightBg.copy(alpha = 0.85f),
                        palette.cartoucheBg
                    )
                )
            )
            .border(1.dp, palette.borderPrimary.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$revArabic، ${toArabicIndicDigits(chapter.id)}",
                    fontFamily = fonts.arabic,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accentInk,
                    maxLines = 1
                )

                Text(
                    text = "سُورَةُ ${chapter.arabicName}",
                    fontFamily = fonts.arabic,
                    fontSize = (height.value * 0.36f).coerceIn(19f, 26f).sp,
                    lineHeight = (height.value * 0.56f).coerceIn(28f, 38f).sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.inkColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )

                Text(
                    text = "آيَاتُهَا ${toArabicIndicDigits(chapter.ayahCount)}",
                    fontFamily = fonts.arabic,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accentInk,
                    maxLines = 1
                )
            }
        }
    }
}

private fun buildMushafMeasurePayload(
    tokens: List<HafeziToken>,
    fontSizeSp: Float
): Pair<AnnotatedString, List<AnnotatedString.Range<Placeholder>>> {
    val medallionSizeSp = (fontSizeSp * 1.06f).coerceIn(17f, 32f)
    val placeholders = mutableListOf<AnnotatedString.Range<Placeholder>>()
    val text = buildAnnotatedString {
        tokens.forEachIndexed { idx, tk ->
            if (tk.isAyahEnd) {
                append("\u00A0")
                val start = length
                append("۝")
                val end = length
                placeholders.add(
                    AnnotatedString.Range(
                        item = Placeholder(
                            width = medallionSizeSp.sp,
                            height = medallionSizeSp.sp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                        ),
                        start = start,
                        end = end
                    )
                )
                if (idx < tokens.lastIndex) append(" ")
            } else {
                append(tk.text)
                if (idx < tokens.lastIndex && !tokens[idx + 1].isAyahEnd) {
                    append(" ")
                }
            }
        }
    }
    return text to placeholders
}

private fun measureMushafLineWidthPx(
    tokens: List<HafeziToken>,
    fontSizeSp: Float,
    fontFamily: FontFamily,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
): Float {
    val (annotated, placeholders) = buildMushafMeasurePayload(tokens, fontSizeSp)
    return textMeasurer.measure(
        text = annotated,
        style = TextStyle(fontFamily = fontFamily, fontSize = fontSizeSp.sp),
        maxLines = 1,
        softWrap = false,
        placeholders = placeholders
    ).size.width.toFloat()
}

private fun solveUniformMushafPageFontSp(
    verseLines: List<HafeziLineSlot.VerseTokensSlot>,
    maxWidthPx: Float,
    targetFontSp: Float,
    fontFamily: FontFamily,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
): Float {
    val safeTargetPx = maxWidthPx * 0.94f
    val minSingleLineFloorSp = 14.5f
    var pageUniformSp = targetFontSp

    for (line in verseLines) {
        if (measureMushafLineWidthPx(line.tokens, pageUniformSp, fontFamily, textMeasurer) <= safeTargetPx) {
            continue
        }
        var lo = minSingleLineFloorSp
        var hi = pageUniformSp
        if (measureMushafLineWidthPx(line.tokens, lo, fontFamily, textMeasurer) > safeTargetPx) {
            pageUniformSp = lo
            break
        }
        var best = lo
        repeat(6) {
            val mid = (lo + hi) / 2f
            val w = measureMushafLineWidthPx(line.tokens, mid, fontFamily, textMeasurer)
            if (w <= safeTargetPx) {
                best = mid
                lo = mid
            } else {
                hi = mid
            }
        }
        if (best < pageUniformSp) {
            pageUniformSp = best
        }
    }
    return pageUniformSp
}

private fun reflowSlotsToSingleLineRows(
    slots: List<HafeziLineSlot>,
    fontSizeSp: Float,
    maxWidthPx: Float,
    fontFamily: FontFamily,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
): List<HafeziLineSlot> {
    val safeTargetPx = maxWidthPx * 0.94f
    val result = mutableListOf<HafeziLineSlot>()
    val pendingTokens = mutableListOf<HafeziToken>()
    var pendingHighlight = false

    fun flushPending() {
        if (pendingTokens.isEmpty()) return
        val currentRow = mutableListOf<HafeziToken>()
        var rowIsFirst = true
        for (tk in pendingTokens) {
            // Keep an ayah-end medallion attached to its preceding word if possible
            if (tk.isAyahEnd && currentRow.isNotEmpty()) {
                val candidate = currentRow + tk
                val w = measureMushafLineWidthPx(candidate, fontSizeSp, fontFamily, textMeasurer)
                if (w <= safeTargetPx || currentRow.size == 1) {
                    currentRow.add(tk)
                    continue
                } else {
                    val lastWord = currentRow.removeAt(currentRow.lastIndex)
                    result.add(
                        HafeziLineSlot.VerseTokensSlot(
                            tokens = currentRow.toList(),
                            isParaOpeningLine = rowIsFirst && pendingHighlight
                        )
                    )
                    rowIsFirst = false
                    currentRow.clear()
                    currentRow.add(lastWord)
                    currentRow.add(tk)
                    continue
                }
            }
            val candidate = currentRow + tk
            val w = measureMushafLineWidthPx(candidate, fontSizeSp, fontFamily, textMeasurer)
            if (currentRow.isNotEmpty() && w > safeTargetPx) {
                result.add(
                    HafeziLineSlot.VerseTokensSlot(
                        tokens = currentRow.toList(),
                        isParaOpeningLine = rowIsFirst && pendingHighlight
                    )
                )
                rowIsFirst = false
                currentRow.clear()
            }
            currentRow.add(tk)
        }
        if (currentRow.isNotEmpty()) {
            result.add(
                HafeziLineSlot.VerseTokensSlot(
                    tokens = currentRow.toList(),
                    isParaOpeningLine = rowIsFirst && pendingHighlight
                )
            )
        }
        pendingTokens.clear()
        pendingHighlight = false
    }

    for (slot in slots) {
        when (slot) {
            is HafeziLineSlot.VerseTokensSlot -> {
                if (slot.isParaOpeningLine && pendingTokens.isEmpty()) {
                    pendingHighlight = true
                }
                pendingTokens.addAll(slot.tokens)
            }
            else -> {
                flushPending()
                result.add(slot)
            }
        }
    }
    flushPending()
    return result
}

/**
 * Renders one line of the 15-Line Bangladeshi Hafezi Mushaf using a uniform page-wide font size
 * so adjacent rows always maintain identical stroke thickness and clean alignment without clipping.
 */
@Composable
private fun HafeziManuscriptLine(
    tokens: List<HafeziToken>,
    minRowHeight: Dp,
    pageFontSp: Float,
    maxLineWidthPx: Float,
    lineHeightMultiplier: Float,
    isParaHighlight: Boolean,
    isCentered: Boolean,
    forceSingleLine: Boolean = false,
    palette: HafeziPalette,
    tapToTranslateEnabled: Boolean,
    onTapVerse: (QuranVerse) -> Unit
) {
    val fonts = LocalAppFonts.current
    val textMeasurer = rememberTextMeasurer()

    val lineWidthPx = remember(tokens, pageFontSp, fonts.arabic) {
        measureMushafLineWidthPx(tokens, pageFontSp, fonts.arabic, textMeasurer)
    }
    val allowWrap = remember(lineWidthPx, maxLineWidthPx, forceSingleLine) {
        !forceSingleLine && lineWidthPx > (maxLineWidthPx * 0.95f)
    }
    // Group each word token with its immediately following ayah-end medallion, preserving exact global indices
    val lineUnits = remember(tokens) {
        val units = mutableListOf<List<Pair<HafeziToken, Int>>>()
        var i = 0
        while (i < tokens.size) {
            val cur = tokens[i]
            if (!cur.isAyahEnd && i + 1 < tokens.size && tokens[i + 1].isAyahEnd) {
                units.add(listOf(cur to i, tokens[i + 1] to (i + 1)))
                i += 2
            } else {
                units.add(listOf(cur to i))
                i += 1
            }
        }
        units
    }
    // Use true edge-to-edge RTL word distribution for normal Mushaf lines so lines NEVER look pushed to the right!
    val useTrueFullWidthJustify = remember(isCentered, allowWrap, lineUnits, lineWidthPx, maxLineWidthPx) {
        !isCentered && !allowWrap && lineUnits.size >= 2 && lineWidthPx >= (maxLineWidthPx * 0.42f) && lineWidthPx <= (maxLineWidthPx * 1.02f)
    }

    val safeLineHeightSp = pageFontSp * lineHeightMultiplier.coerceAtLeast(1.90f)
    val medallionSizeSp = remember(pageFontSp) { (pageFontSp * 1.06f).coerceIn(17f, 32f) }

    val inlineContent = remember(tokens, medallionSizeSp, palette.medallionRing, palette.medallionFill, fonts.arabic) {
        buildMap<String, InlineTextContent> {
            tokens.forEachIndexed { idx, tk ->
                if (tk.isAyahEnd) {
                    val key = "hm_${tk.verse.verseKey}_$idx"
                    put(
                        key,
                        InlineTextContent(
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
                                    numberText = tk.text,
                                    size = (medallionSizeSp * 0.90f).dp,
                                    ringColor = palette.medallionRing,
                                    fillColor = palette.medallionFill,
                                    textColor = palette.medallionRing,
                                    fontFamily = fonts.arabic
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minRowHeight)
            .then(
                if (isParaHighlight) {
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.paraHighlightBg)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            if (useTrueFullWidthJustify) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    lineUnits.forEachIndexed { unitIdx, unitTokens ->
                        val unitText = remember(unitTokens, palette.inkColor, palette.accentInk, tapToTranslateEnabled) {
                            buildAnnotatedString {
                                unitTokens.forEachIndexed { ti, (tk, globalIdx) ->
                                    if (tk.isAyahEnd) {
                                        append("\u00A0")
                                        appendInlineContent("hm_${tk.verse.verseKey}_$globalIdx", "۝")
                                    } else if (tapToTranslateEnabled) {
                                        withLink(
                                            LinkAnnotation.Clickable(
                                                tag = "${tk.verse.verseKey}_u${unitIdx}_$ti",
                                                styles = TextLinkStyles(
                                                    style = SpanStyle(color = palette.inkColor),
                                                    pressedStyle = SpanStyle(
                                                        color = palette.accentInk,
                                                        background = palette.medallionFill
                                                    )
                                                ),
                                                linkInteractionListener = { onTapVerse(tk.verse) }
                                            )
                                        ) {
                                            append(tk.text)
                                        }
                                    } else {
                                        withStyle(SpanStyle(color = palette.inkColor)) {
                                            append(tk.text)
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = unitText,
                            inlineContent = inlineContent,
                            fontFamily = fonts.arabic,
                            fontSize = pageFontSp.sp,
                            lineHeight = safeLineHeightSp.sp,
                            color = palette.inkColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            } else {
                val annotatedLine = remember(tokens, palette.inkColor, palette.accentInk, tapToTranslateEnabled) {
                    buildAnnotatedString {
                        tokens.forEachIndexed { idx, tk ->
                            if (tk.isAyahEnd) {
                                append("\u00A0")
                                appendInlineContent("hm_${tk.verse.verseKey}_$idx", "۝")
                                if (idx < tokens.lastIndex) append(" ")
                            } else if (tapToTranslateEnabled) {
                                withLink(
                                    LinkAnnotation.Clickable(
                                        tag = "${tk.verse.verseKey}_$idx",
                                        styles = TextLinkStyles(
                                            style = SpanStyle(color = palette.inkColor),
                                            pressedStyle = SpanStyle(
                                                color = palette.accentInk,
                                                background = palette.medallionFill
                                            )
                                        ),
                                        linkInteractionListener = { onTapVerse(tk.verse) }
                                    )
                                ) {
                                    append(tk.text)
                                }
                                if (idx < tokens.lastIndex && !tokens[idx + 1].isAyahEnd) {
                                    append(" ")
                                }
                            } else {
                                withStyle(SpanStyle(color = palette.inkColor)) {
                                    append(tk.text)
                                }
                                if (idx < tokens.lastIndex && !tokens[idx + 1].isAyahEnd) {
                                    append(" ")
                                }
                            }
                        }
                    }
                }
                Text(
                    text = annotatedLine,
                    inlineContent = inlineContent,
                    fontFamily = fonts.arabic,
                    fontSize = pageFontSp.sp,
                    lineHeight = safeLineHeightSp.sp,
                    color = palette.inkColor,
                    textAlign = TextAlign.Center,
                    maxLines = if (allowWrap) Int.MAX_VALUE else 1,
                    softWrap = allowWrap,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Clean, distraction-free Continuous Surah flowing Quran canvas (zero page frames or artificial line breaks).
 */
@Composable
fun ContinuousQuranSurahCanvas(
    surahNumber: Int,
    chapter: QuranChapter?,
    verses: List<QuranVerse>,
    tapToTranslateEnabled: Boolean,
    onTapVerse: (QuranVerse) -> Unit,
    fontScaleMultiplier: Float = 1f,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val palette = rememberHafeziPalette(colors.isDark)

    val fontSizeSp = (settings.arabicFontSizeSp * fontScaleMultiplier).coerceIn(18f, 46f)
    val lineHeightSp = fontSizeSp * settings.arabicLineHeightMultiplier.coerceAtLeast(1.85f)
    val medallionSizeSp = (fontSizeSp * 1.06f).coerceIn(18f, 34f)
    val startsAtAyahOne = verses.firstOrNull()?.ayahNumber == 1
    val showBismillah = startsAtAyahOne && chapter != null && chapter.hasBismillahPre && surahNumber != 1 && surahNumber != 9

    val inlineContent = remember(verses, medallionSizeSp, palette.medallionRing, palette.medallionFill, fonts.arabic) {
        buildMap<String, InlineTextContent> {
            verses.forEach { v ->
                val key = "cont_${v.verseKey}"
                put(
                    key,
                    InlineTextContent(
                        placeholder = Placeholder(
                            width = medallionSizeSp.sp,
                            height = medallionSizeSp.sp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                        )
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            QuranAyahMedallion(
                                numberText = toArabicIndicDigits(v.ayahNumber),
                                size = (medallionSizeSp * 0.90f).dp,
                                ringColor = palette.medallionRing,
                                fillColor = palette.medallionFill,
                                textColor = palette.medallionRing,
                                fontFamily = fonts.arabic
                            )
                        }
                    }
                )
            }
        }
    }

    val paragraphText = remember(verses, palette.inkColor, palette.accentInk, tapToTranslateEnabled) {
        buildAnnotatedString {
            verses.forEachIndexed { idx, v ->
                val clean = sanitizeQuranicArabicText(v.textIndoPak)
                if (tapToTranslateEnabled) {
                    withLink(
                        LinkAnnotation.Clickable(
                            tag = "cont_tap_${v.verseKey}",
                            styles = TextLinkStyles(
                                style = SpanStyle(color = palette.inkColor),
                                pressedStyle = SpanStyle(
                                    color = palette.accentInk,
                                    background = palette.medallionFill
                                )
                            ),
                            linkInteractionListener = { onTapVerse(v) }
                        )
                    ) {
                        append(clean)
                    }
                } else {
                    withStyle(SpanStyle(color = palette.inkColor)) {
                        append(clean)
                    }
                }
                append("\u00A0")
                appendInlineContent("cont_${v.verseKey}", "۝")
                if (idx < verses.lastIndex) append(" ")
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("continuous_surah_canvas_$surahNumber"),
        shape = RoundedCornerShape(18.dp),
        color = palette.paperBg,
        border = BorderStroke(1.dp, palette.borderPrimary.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (startsAtAyahOne && chapter != null) {
                HafeziSurahCartouche(
                    chapter = chapter,
                    palette = palette,
                    height = 54.dp
                )
            }
            if (showBismillah) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = BISMILLAH_HAFEZI,
                        fontFamily = fonts.arabic,
                        fontSize = (fontSizeSp * 0.92f).coerceIn(19f, 34f).sp,
                        color = palette.accentInk,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = paragraphText,
                    inlineContent = inlineContent,
                    fontFamily = fonts.arabic,
                    fontSize = fontSizeSp.sp,
                    lineHeight = lineHeightSp.sp,
                    color = palette.inkColor,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

