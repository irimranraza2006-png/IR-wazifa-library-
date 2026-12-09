package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranJuzMeta
import com.example.data.model.QuranLastRead
import com.example.i18n.formatDigits
import com.example.ui.QuranUiState
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

@Composable
fun QuranHomeScreen(
    quran: QuranUiState,
    onOpenJuz: (juz: Int, withTranslation: Boolean) -> Unit,
    onOpenSurah: (surahId: Int, withTranslation: Boolean) -> Unit,
    onOpenLastRead: (QuranLastRead) -> Unit,
    onOpenBookmark: (QuranBookmark) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onSyncTranslations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language

    // 0 = Para (1-30), 1 = Surah (1-114), 2 = Translation
    var selectedMode by rememberSaveable { mutableIntStateOf(0) }

    val chapterById = remember(quran.chapters) {
        quran.chapters.associateBy { it.id }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_home_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact Header
            item(key = "quran_header") {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = strings.quranTitle,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.quranTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.quranSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Continue Reading Card (Last Read Auto-Saved)
            if (quran.lastRead != null) {
                item(key = "quran_last_read") {
                    val last = quran.lastRead
                    val surahName = chapterById[last.surahNumber]?.localizedName(lang)
                        ?: "${strings.quranParaPrefix} ${formatDigits(last.juzNumber, lang)}"
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_continue_reading_card"),
                        cornerRadius = 20.dp,
                        borderColor = colors.primaryAccent.copy(alpha = 0.50f),
                        strongSurface = true,
                        onClick = { onOpenLastRead(last) },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = strings.quranContinueReading,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.quranContinueReading,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = surahName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${strings.quranParaPrefix} ${formatDigits(last.juzNumber, lang)} • ${strings.quranPagePrefix} ${formatDigits(last.pageNumber, lang)} • ${strings.ayahLabel} ${formatDigits(last.ayahNumber, lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }
                }
            }

            // Saved Quran Bookmarks Strip
            if (quran.bookmarks.isNotEmpty()) {
                item(key = "quran_bookmarks_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.quranSavedBookmarks,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.mutedText,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(quran.bookmarks, key = { it.id }) { bm ->
                                val surahName = chapterById[bm.surahNumber]?.localizedName(lang)
                                    ?: "${strings.quranParaPrefix} ${formatDigits(bm.juzNumber, lang)}"
                                Surface(
                                    onClick = { onOpenBookmark(bm) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier.testTag("quran_bookmark_${bm.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Bookmark,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Column {
                                            Text(
                                                text = surahName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "${strings.quranParaPrefix} ${formatDigits(bm.juzNumber, lang)} • ${strings.quranPagePrefix} ${formatDigits(bm.pageNumber, lang)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mutedText
                                            )
                                        }
                                        IconButton(
                                            onClick = { onRemoveBookmark(bm.id) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = strings.bookmarkRemoveDesc,
                                                tint = colors.mutedText,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3 Mode Selector Tabs: Para | Surah | Translation
            item(key = "quran_mode_selector") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassPillButton(
                        onClick = { selectedMode = 0 },
                        selected = selectedMode == 0,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_tab_para"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = strings.quranTabPara,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedMode == 0) colors.primaryAccent else colors.bodyText,
                            fontWeight = if (selectedMode == 0) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                    GlassPillButton(
                        onClick = { selectedMode = 1 },
                        selected = selectedMode == 1,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_tab_surah"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = strings.quranTabSurah,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedMode == 1) colors.primaryAccent else colors.bodyText,
                            fontWeight = if (selectedMode == 1) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                    GlassPillButton(
                        onClick = { selectedMode = 2 },
                        selected = selectedMode == 2,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_tab_translation"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = strings.quranTabTranslation,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedMode == 2) colors.primaryAccent else colors.bodyText,
                            fontWeight = if (selectedMode == 2) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Content based on selected mode
            when (selectedMode) {
                0 -> {
                    items(quran.juzList, key = { "juz_${it.juz}" }) { juzMeta ->
                        JuzListCard(
                            juzMeta = juzMeta,
                            arabicFont = fonts.arabic,
                            onClick = { onOpenJuz(juzMeta.juz, false) }
                        )
                    }
                }

                1 -> {
                    items(quran.chapters, key = { "surah_${it.id}" }) { chapter ->
                        SurahListCard(
                            chapter = chapter,
                            arabicFont = fonts.arabic,
                            onClick = { onOpenSurah(chapter.id, false) }
                        )
                    }
                }

                else -> {
                    item(key = "translation_coming_soon_banner") {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_translation_banner"),
                            cornerRadius = 22.dp,
                            strongSurface = true,
                            borderColor = colors.primaryAccent.copy(alpha = 0.45f)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Translate,
                                            contentDescription = strings.quranTabTranslation,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.quranComingSoonTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (quran.syncedTranslationParas.isNotEmpty()) {
                                            Text(
                                                text = "${formatDigits(quran.syncedTranslationParas.size, lang)} / ${formatDigits(30, lang)} ${strings.quranParaPrefix}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.doneAccent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = strings.quranComingSoonBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.bodyText
                                )
                                GlassPillButton(
                                    onClick = onSyncTranslations,
                                    selected = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quran_sync_translations_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (quran.isSyncingTranslations) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = colors.primaryAccent
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.CloudDownload,
                                                contentDescription = null,
                                                tint = colors.primaryAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.quranSyncTranslationsBtn,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(quran.juzList, key = { "tr_juz_${it.juz}" }) { juzMeta ->
                        val isSynced = juzMeta.juz in quran.syncedTranslationParas
                        TranslationJuzCard(
                            juzMeta = juzMeta,
                            isSynced = isSynced,
                            onClick = { onOpenJuz(juzMeta.juz, true) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JuzListCard(
    juzMeta: QuranJuzMeta,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_juz_card_${juzMeta.juz}"),
        cornerRadius = 18.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatDigits(juzMeta.juz, lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.quranParaPrefix} ${formatDigits(juzMeta.juz, lang)} • ${juzMeta.localizedName(lang)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${strings.quranPagePrefix} ${formatDigits(juzMeta.startPage, lang)}–${formatDigits(juzMeta.endPage, lang)} • ${formatDigits(juzMeta.ayahCount, lang)} ${strings.totalAyahsSuffix}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = juzMeta.arabicName,
                    fontFamily = arabicFont,
                    fontSize = 20.sp,
                    color = colors.primaryAccent,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SurahListCard(
    chapter: QuranChapter,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_surah_card_${chapter.id}"),
        cornerRadius = 18.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatDigits(chapter.id, lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.localizedName(lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val revLabel = if (chapter.isMakki) strings.quranMakki else strings.quranMadani
                Text(
                    text = "$revLabel • ${formatDigits(chapter.ayahCount, lang)} ${strings.totalAyahsSuffix} • ${strings.quranParaPrefix} ${formatDigits(chapter.startJuz, lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = chapter.arabicName,
                    fontFamily = arabicFont,
                    fontSize = 20.sp,
                    color = colors.primaryAccent,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TranslationJuzCard(
    juzMeta: QuranJuzMeta,
    isSynced: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_translation_juz_${juzMeta.juz}"),
        cornerRadius = 18.dp,
        onClick = onClick,
        borderColor = if (isSynced) colors.doneAccent.copy(alpha = 0.55f) else colors.glassBorder,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        (if (isSynced) colors.doneAccent else colors.primaryAccent)
                            .copy(alpha = if (colors.isDark) 0.20f else 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatDigits(juzMeta.juz, lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSynced) colors.doneAccent else colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.quranParaPrefix} ${formatDigits(juzMeta.juz, lang)} • ${juzMeta.localizedName(lang)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${strings.quranPagePrefix} ${formatDigits(juzMeta.startPage, lang)}–${formatDigits(juzMeta.endPage, lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
            Surface(
                shape = CircleShape,
                color = if (isSynced) {
                    colors.doneAccent.copy(alpha = 0.18f)
                } else {
                    colors.mutedText.copy(alpha = 0.12f)
                }
            ) {
                Text(
                    text = if (isSynced) strings.translationBtn else strings.quranComingSoonBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSynced) colors.doneAccent else colors.mutedText,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
