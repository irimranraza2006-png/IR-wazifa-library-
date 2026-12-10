package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.QuranChapter
import com.example.data.model.QuranSurahTafsirIntro
import com.example.data.model.QuranTafsirEntry
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

data class TafsirSheetRequest(
    val surahNumber: Int,
    val ayahNumber: Int? = null, // null when viewing Surah-level Tafsir Introduction
    val arabicAyahText: String = "",
    val ayahEntry: QuranTafsirEntry? = null,
    val surahIntro: QuranSurahTafsirIntro? = null
)

private val LEADING_BRACE_CLAUSE_REGEX = Regex("""^\{([^}]+)\}\s*(.*)$""", RegexOption.DOT_MATCHES_ALL)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranTafsirModalSheet(
    request: TafsirSheetRequest,
    chapter: QuranChapter?,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val uiLang = settings.language

    val resolved: Pair<String, AppLanguage> = remember(request, uiLang) {
        request.ayahEntry?.resolveForDisplay(uiLang)
            ?: request.surahIntro?.resolveForDisplay(uiLang)
            ?: ("" to AppLanguage.URDU)
    }
    val rawTafsirText = resolved.first
    val tafsirLang = resolved.second
    if (rawTafsirText.isBlank()) {
        onDismiss()
        return
    }

    val isTafsirRtl = tafsirLang == AppLanguage.URDU
    val tafsirFont = when (tafsirLang) {
        AppLanguage.URDU -> fonts.urdu
        AppLanguage.BANGLA -> fonts.bangla
        AppLanguage.ENGLISH -> fonts.english
    }
    val sourceLabel = remember(request, uiLang) {
        val src = request.ayahEntry?.source ?: request.surahIntro?.source
        src?.get(uiLang)?.takeIf { it.isNotBlank() }
            ?: src?.ur?.takeIf { it.isNotBlank() }
            ?: strings.quranTafsirTitle
    }

    val surahLabel = remember(request.surahNumber, chapter, uiLang) {
        formatSurahLabelWithoutTransliteration(
            chapter = chapter,
            lang = uiLang,
            formattedNumber = formatDigits(request.surahNumber, uiLang)
        )
    }

    val referenceBadge = remember(request, uiLang, strings) {
        val entry = request.ayahEntry
        when {
            entry == null || request.ayahNumber == null || entry.fromAyah <= 0 -> {
                strings.quranSurahTafsirIntroBtn
            }
            entry.isGrouped -> {
                val sFmt = formatDigits(entry.surahNumber, uiLang)
                val fromFmt = formatDigits(entry.fromAyah, uiLang)
                val toFmt = formatDigits(entry.toAyah, uiLang)
                "${strings.quranCombinedAyahsPrefix} [$sFmt:$fromFmt–$toFmt]"
            }
            else -> {
                val sFmt = formatDigits(entry.surahNumber, uiLang)
                val aFmt = formatDigits(entry.fromAyah, uiLang)
                "${strings.ayahLabel} [$sFmt:$aFmt]"
            }
        }
    }

    val paragraphs = remember(rawTafsirText) {
        rawTafsirText.split("\n\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    // Dedicated reading size for Tafsir (Urdu Nastaliq needs comfortable sizing & generous line-height)
    var tafsirFontSizeSp by remember(settings.bodyFontSizeSp, tafsirLang) {
        mutableFloatStateOf(
            if (tafsirLang == AppLanguage.URDU) {
                (settings.bodyFontSizeSp + 2f).coerceIn(16f, 28f)
            } else {
                settings.bodyFontSizeSp.coerceIn(14f, 26f)
            }
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassSurfaceStrong,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier
            .fillMaxHeight(0.90f)
            .testTag("quran_tafsir_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Sticky Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.quranTafsirTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IslamicRichText(
                        text = "$surahLabel • $referenceBadge",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { tafsirFontSizeSp = (tafsirFontSizeSp - 2f).coerceAtLeast(14f) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tafsir_font_decrease_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextDecrease,
                        contentDescription = strings.decreaseFontDesc,
                        tint = colors.bodyText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { tafsirFontSizeSp = (tafsirFontSizeSp + 2f).coerceAtMost(32f) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tafsir_font_increase_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextIncrease,
                        contentDescription = strings.increaseFontDesc,
                        tint = colors.bodyText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tafsir_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.close,
                        tint = colors.titleText,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // Source Badge Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.11f),
                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f))
                ) {
                    IslamicRichText(
                        text = sourceLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.primaryAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(
                color = colors.glassBorder.copy(alpha = 0.65f),
                modifier = Modifier.padding(top = 6.dp)
            )

            // Scrollable Tafsir Content (LazyColumn for smooth performance on long Tafsir entries)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Contextual Arabic Ayah card at top when viewing an ayah's Tafsir
                val activeAyahNum = request.ayahNumber
                if (activeAyahNum != null && activeAyahNum > 0 && request.arabicAyahText.isNotBlank()) {
                    item(key = "tafsir_context_arabic") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.glassSurface,
                            border = BorderStroke(1.dp, colors.glassBorder)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                ArabicAyahWithCircleMarker(
                                    arabicText = request.arabicAyahText,
                                    ayahNumber = activeAyahNum,
                                    fontSizeSp = (settings.arabicFontSizeSp - 2f).coerceAtLeast(20f),
                                    lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                                    textColor = colors.titleText,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }

                itemsIndexed(
                    items = paragraphs,
                    key = { idx, _ -> "tafsir_p_$idx" }
                ) { idx, paragraph ->
                    TafsirParagraphItem(
                        paragraph = paragraph,
                        isFirst = idx == 0,
                        isRtl = isTafsirRtl,
                        bodyFont = tafsirFont,
                        arabicFont = fonts.arabic,
                        fontSizeSp = tafsirFontSizeSp,
                        titleColor = colors.titleText,
                        bodyColor = colors.bodyText,
                        accentColor = colors.primaryAccent,
                        surfaceColor = colors.glassSurface,
                        borderColor = colors.glassBorder
                    )
                }

                item(key = "tafsir_bottom_spacer") {
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun TafsirParagraphItem(
    paragraph: String,
    isFirst: Boolean,
    isRtl: Boolean,
    bodyFont: FontFamily,
    arabicFont: FontFamily,
    fontSizeSp: Float,
    titleColor: Color,
    bodyColor: Color,
    accentColor: Color,
    surfaceColor: Color,
    borderColor: Color
) {
    val lineHeightSp = if (isRtl) (fontSizeSp * 2.05f).sp else (fontSizeSp * 1.56f).sp
    val clauseMatch = remember(paragraph) { LEADING_BRACE_CLAUSE_REGEX.matchEntire(paragraph) }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        if (clauseMatch != null) {
            val headerContent = clauseMatch.groupValues[1].trim()
            val bodyRemainder = clauseMatch.groupValues[2].trim()
            val colonIndex = headerContent.indexOf(':').takeIf { it >= 0 }
                ?: headerContent.indexOf('：')

            val formattedHeader: AnnotatedString = remember(
                headerContent,
                colonIndex,
                arabicFont,
                bodyFont,
                accentColor,
                titleColor,
                fontSizeSp
            ) {
                buildAnnotatedString {
                    if (colonIndex >= 0) {
                        val arabicPhrase = headerContent.substring(0, colonIndex).trim()
                        val meaningPhrase = headerContent.substring(colonIndex + 1).trim()
                        withStyle(
                            SpanStyle(
                                fontFamily = arabicFont,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                fontSize = (fontSizeSp + 2.5f).sp
                            )
                        ) {
                            append(arabicPhrase)
                        }
                        if (meaningPhrase.isNotBlank()) {
                            withStyle(
                                SpanStyle(
                                    fontFamily = bodyFont,
                                    fontWeight = FontWeight.SemiBold,
                                    color = titleColor,
                                    fontSize = fontSizeSp.sp
                                )
                            ) {
                                append(" : ")
                                append(meaningPhrase)
                            }
                        }
                    } else {
                        withStyle(
                            SpanStyle(
                                fontFamily = arabicFont,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                fontSize = (fontSizeSp + 2.5f).sp
                            )
                        ) {
                            append(headerContent)
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = surfaceColor.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.24f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formattedHeader,
                        lineHeight = if (isRtl) (fontSizeSp * 2.1f).sp else (fontSizeSp * 1.55f).sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (bodyRemainder.isNotBlank()) {
                        HorizontalDivider(color = borderColor.copy(alpha = 0.45f))
                        Text(
                            text = bodyRemainder,
                            fontFamily = bodyFont,
                            fontSize = fontSizeSp.sp,
                            lineHeight = lineHeightSp,
                            color = bodyColor,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            val isHeadingLine = paragraph.length <= 75 &&
                (paragraph.endsWith(":") || paragraph.endsWith("؟") || isFirst)
            Text(
                text = paragraph,
                fontFamily = bodyFont,
                fontSize = if (isHeadingLine) (fontSizeSp + 1.5f).sp else fontSizeSp.sp,
                lineHeight = lineHeightSp,
                fontWeight = if (isHeadingLine) FontWeight.Bold else FontWeight.Normal,
                color = if (isHeadingLine) accentColor else bodyColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
            )
        }
    }
}
