package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.ShajraDocument
import com.example.i18n.formatDigits
import com.example.ui.components.IslamicRichText
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

@Composable
fun ShajraAaliyaScreen(
    document: ShajraDocument?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current

    // Strictly follows the user's app-wide Settings language (English -> Roman Urdu, Bangla -> Bangla, Urdu -> Urdu)
    val displayLang = settings.language
    var verseFontSizeSp by remember(settings.bodyFontSizeSp, displayLang) {
        mutableFloatStateOf(
            when (displayLang) {
                AppLanguage.URDU -> (settings.bodyFontSizeSp + 4.5f).coerceIn(18f, 32f)
                AppLanguage.BANGLA -> (settings.bodyFontSizeSp + 2.0f).coerceIn(15f, 28f)
                AppLanguage.ENGLISH -> (settings.bodyFontSizeSp + 1.0f).coerceIn(15f, 26f)
            }
        )
    }

    BackHandler { onClose() }

    val isUrdu = displayLang == AppLanguage.URDU
    val activeVerseFont = when (displayLang) {
        AppLanguage.BANGLA -> fonts.bangla
        AppLanguage.URDU -> fonts.urdu
        AppLanguage.ENGLISH -> fonts.english
    }
    val verseLineHeight = when (displayLang) {
        AppLanguage.URDU -> (verseFontSizeSp * 2.25f).sp
        AppLanguage.BANGLA -> (verseFontSizeSp * 1.66f).sp
        AppLanguage.ENGLISH -> (verseFontSizeSp * 1.58f).sp
    }

    val paperColor = if (colors.isDark) Color(0xFF0E1A26) else Color(0xFFFDFBF6)
    val pageDividerColor = if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF1E563B).copy(alpha = 0.16f)
    val paperTextColor = if (colors.isDark) Color(0xFFF1F5F9) else Color(0xFF111827)

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("shajra_aaliya_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 74.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (document != null) {
                // Single unbroken PDF / book-style sheet (no hero box, no per-couplet cards, no serial numbers)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shajra_pdf_page_sheet"),
                    shape = RoundedCornerShape(14.dp),
                    color = paperColor,
                    border = BorderStroke(1.dp, pageDividerColor),
                    shadowElevation = if (colors.isDark) 4.dp else 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Bismillah header at the top of the page
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = document.bismillah,
                                fontFamily = fonts.arabic,
                                fontSize = 23.sp,
                                lineHeight = 38.sp,
                                color = colors.primaryAccent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Subtle single-line document subtitle below Bismillah (plain typography, no box)
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            Text(
                                text = document.fullTitle.get(displayLang),
                                fontFamily = activeVerseFont,
                                fontSize = if (isUrdu) 17.sp else 14.sp,
                                lineHeight = if (isUrdu) 30.sp else 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primaryAccent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(
                            color = colors.primaryAccent.copy(alpha = 0.28f),
                            thickness = 1.dp
                        )

                        // Serial couplets separated cleanly with horizontal dividers like a PDF page
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            document.couplets.forEachIndexed { index, couplet ->
                                val lines = remember(couplet, displayLang) {
                                    couplet.textFor(displayLang)
                                        .split("\n")
                                        .map { it.trim() }
                                        .filter { it.isNotBlank() }
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 13.dp)
                                        .testTag("shajra_couplet_row_${couplet.number}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(if (isUrdu) 6.dp else 4.dp)
                                ) {
                                    lines.forEach { line ->
                                        Text(
                                            text = line,
                                            fontFamily = activeVerseFont,
                                            fontSize = verseFontSizeSp.sp,
                                            lineHeight = verseLineHeight,
                                            fontWeight = FontWeight.Medium,
                                            color = paperTextColor,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                if (index < document.couplets.lastIndex) {
                                    HorizontalDivider(
                                        color = pageDividerColor,
                                        thickness = 0.75.dp
                                    )
                                }
                            }
                        }

                        // Clean footnotes at the bottom of the page
                        if (document.notes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(
                                color = colors.primaryAccent.copy(alpha = 0.28f),
                                thickness = 1.dp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shajra_notes_section"),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.shajraNotesTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                document.notes.forEachIndexed { idx, note ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "${formatDigits(idx + 1, displayLang)}.",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IslamicRichText(
                                            text = note,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = settings.bodyFontSizeSp.sp,
                                                lineHeight = (settings.bodyFontSizeSp * 1.55f).sp
                                            ),
                                            color = colors.bodyText,
                                            arabicColor = paperTextColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clean 1-Line Sticky Top Toolbar
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .widthIn(max = 760.dp),
            shape = RoundedCornerShape(18.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.glassBorder),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("shajra_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backDesc,
                        tint = colors.titleText
                    )
                }

                Text(
                    text = document?.title?.get(displayLang) ?: strings.shajraCardTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { verseFontSizeSp = (verseFontSizeSp - 2f).coerceAtLeast(14f) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("shajra_font_decrease_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextDecrease,
                        contentDescription = strings.decreaseFontDesc,
                        tint = colors.bodyText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { verseFontSizeSp = (verseFontSizeSp + 2f).coerceAtMost(36f) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("shajra_font_increase_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextIncrease,
                        contentDescription = strings.increaseFontDesc,
                        tint = colors.bodyText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
