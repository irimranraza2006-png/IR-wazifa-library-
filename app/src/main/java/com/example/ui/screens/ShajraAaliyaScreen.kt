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
    onOpenBookById: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current

    // Uses the dedicated Shajrah-e-Aaliya language setting (English -> Roman Urdu, Bangla -> Bangla, Urdu -> Urdu)
    val displayLang = settings.shajraLanguage
    val verseFontSizeSp = remember(settings.bodyFontSizeSp, displayLang) {
        when (displayLang) {
            AppLanguage.URDU -> (settings.bodyFontSizeSp + 4.5f).coerceIn(18f, 32f)
            AppLanguage.BANGLA -> (settings.bodyFontSizeSp + 2.0f).coerceIn(15f, 28f)
            AppLanguage.ENGLISH -> (settings.bodyFontSizeSp + 1.0f).coerceIn(15f, 26f)
        }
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

    val boxScale = settings.textBoxSizeScale
    val paperColor = colors.glassSurfaceStrong
    val pageDividerColor = if (colors.isDark) Color.White.copy(alpha = 0.14f) else colors.primaryAccent.copy(alpha = 0.18f)
    val paperTextColor = colors.titleText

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
                com.example.ui.components.LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shajra_pdf_page_sheet"),
                    cornerRadius = (18f * settings.cardSizeScale).dp,
                    strongSurface = true,
                    borderColor = pageDividerColor,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = (18f * boxScale).dp,
                        vertical = (20f * boxScale).dp
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Bismillah header at the top of the page (Always Arabic)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = document.bismillah,
                                fontFamily = fonts.arabic,
                                fontSize = settings.arabicFontSizeSp.coerceIn(20f, 32f).sp,
                                lineHeight = (settings.arabicFontSizeSp.coerceIn(20f, 32f) * 1.95f).sp,
                                color = colors.primaryAccent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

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
                                        .padding(vertical = (13f * boxScale).dp)
                                        .testTag("shajra_couplet_row_${couplet.number}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(if (isUrdu) (6f * boxScale).dp else (4f * boxScale).dp)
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

                        // Linked biographies & virtues books of the noble elders mentioned in the Shajrah
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(
                            color = colors.primaryAccent.copy(alpha = 0.28f),
                            thickness = 1.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shajra_related_books_section"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when (settings.language) {
                                    AppLanguage.URDU -> "سلسلہ و اولیاء کی متعلقہ کتابیں"
                                    AppLanguage.ENGLISH -> "Related Books of the Lineage"
                                    AppLanguage.BANGLA -> "সংশ্লিষ্ট বুযুর্গানে দ্বীনের কিতাবসমূহ"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            com.example.util.HijriDateAmalEngine.shajraLinkedBooks.forEach { ref ->
                                Surface(
                                    onClick = { onOpenBookById(ref.collectionId) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("shajra_book_${ref.collectionId}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = ref.labelFor(settings.language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = when (settings.language) {
                                                AppLanguage.URDU -> "پڑھیں →"
                                                AppLanguage.ENGLISH -> "Read →"
                                                AppLanguage.BANGLA -> "পড়ুন →"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primaryAccent,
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

        // Frosted Liquid Glass Sticky Top Header
        com.example.ui.components.LiquidGlassCard(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .widthIn(max = 760.dp),
            cornerRadius = 20.dp,
            strongSurface = true,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                )
            }
        }
    }
}
