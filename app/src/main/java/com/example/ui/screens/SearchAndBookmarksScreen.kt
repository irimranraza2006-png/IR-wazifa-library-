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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalItem
import com.example.data.model.ProfileData
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.RuhaniIlajItem
import com.example.i18n.formatDigits
import com.example.ui.components.GlassPillButton
import com.example.ui.components.IslamicRichText
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.formatSurahLabelWithoutTransliteration
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

private data class IndexedAmalEntry(
    val profile: ProfileData,
    val amal: AmalItem
)

@Composable
fun SearchAndBookmarksScreen(
    profiles: List<ProfileData>,
    onSearchRuhaniItems: suspend (String) -> List<RuhaniIlajItem> = { emptyList() },
    wazifaBookmarkIds: Set<String>,
    quranBookmarks: List<QuranBookmark>,
    quranChapters: List<QuranChapter>,
    onOpenAmal: (profileId: String, amalId: String) -> Unit,
    onOpenRuhaniSearch: (query: String) -> Unit = {},
    onOpenRuhaniItem: (RuhaniIlajItem) -> Unit = { onOpenRuhaniSearch(it.title) },
    onOpenRuhaniAiChat: (query: String) -> Unit = {},
    onToggleWazifaBookmark: (amalId: String) -> Unit,
    onOpenQuranBookmark: (QuranBookmark) -> Unit,
    onRemoveQuranBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language
    val wazifaLang = settings.wazifaLanguage

    var searchQuery by rememberSaveable { mutableStateOf("") }
    // 0 = অজিফা বুকমার্ক (Wazifa Bookmarks), 1 = কুরআন বুকমার্ক (Quran Bookmarks)
    var selectedBookmarkSubTab by rememberSaveable { mutableIntStateOf(0) }

    val allIndexedAmals = remember(profiles) {
        profiles.flatMap { profile ->
            profile.allAmals.map { amal -> IndexedAmalEntry(profile = profile, amal = amal) }
        }
    }

    val bookmarkedAmals = remember(allIndexedAmals, wazifaBookmarkIds) {
        allIndexedAmals.filter { it.amal.id in wazifaBookmarkIds }
    }

    val trimmedQuery = searchQuery.trim()
    val filteredSearchAmals = remember(allIndexedAmals, trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            emptyList()
        } else {
            allIndexedAmals.filter { entry ->
                val amal = entry.amal
                amal.title.matchesQuery(trimmedQuery) ||
                    amal.translation.matchesQuery(trimmedQuery) ||
                    amal.virtue.matchesQuery(trimmedQuery) ||
                    amal.arabicBlocks.any { it.arabic.contains(trimmedQuery, ignoreCase = true) || it.translation.matchesQuery(trimmedQuery) } ||
                    amal.ayahs.any { it.arabic.contains(trimmedQuery, ignoreCase = true) || it.translation.matchesQuery(trimmedQuery) }
            }
        }
    }

    val filteredRuhaniResults by produceState<List<RuhaniIlajItem>>(
        initialValue = emptyList(),
        trimmedQuery
    ) {
        value = if (trimmedQuery.length < 2) {
            emptyList()
        } else {
            onSearchRuhaniItems(trimmedQuery).take(12)
        }
    }

    val chapterById = remember(quranChapters) {
        quranChapters.associateBy { it.id }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("search_and_bookmarks_screen"),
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
            // Header
            item(key = "search_bookmarks_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bookmarks,
                            contentDescription = strings.navSearchSaved,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.navSearchSaved,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${strings.subTabWazifaBookmarks} (${formatDigits(bookmarkedAmals.size, lang)}), ${strings.subTabQuranBookmarks} (${formatDigits(quranBookmarks.size, lang)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Wazifa Search Input
            item(key = "wazifa_search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = strings.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = colors.primaryAccent
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("wazifa_search_clear_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = strings.clearSearchDesc,
                                    tint = colors.mutedText
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.glassSurfaceStrong,
                        unfocusedContainerColor = colors.glassSurface,
                        focusedBorderColor = colors.primaryAccent,
                        unfocusedBorderColor = colors.glassBorder,
                        focusedTextColor = colors.titleText,
                        unfocusedTextColor = colors.titleText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wazifa_search_input")
                )
            }

            // Direct ChatGPT-Style Ruhani AI Assistant Entry Card right inside Search
            item(key = "search_ruhani_ai_shortcut") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_open_ai_chat_card"),
                    cornerRadius = 16.dp,
                    borderColor = colors.primaryAccent.copy(alpha = 0.42f),
                    onClick = { onOpenRuhaniAiChat(trimmedQuery) },
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = strings.ruhaniModeAiChat,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.ruhaniModeAiChat,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (trimmedQuery.isNotEmpty()) {
                                    "“$trimmedQuery”: ${strings.ruhaniAiOpenChatShortcut}"
                                } else {
                                    strings.ruhaniAiWelcomeSubtitle
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryAccent
                        ) {
                            Text(
                                text = strings.ruhaniAiOpenChatShortcut,
                                style = MaterialTheme.typography.labelSmall,
                                color = androidx.compose.ui.graphics.Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            if (trimmedQuery.isNotEmpty()) {
                if (filteredSearchAmals.isEmpty() && filteredRuhaniResults.isEmpty()) {
                    item(key = "wazifa_search_empty") {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wazifa_search_no_results"),
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Text(
                                text = strings.noResultsFound,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    if (filteredRuhaniResults.isNotEmpty()) {
                        item(key = "search_ruhani_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${strings.ruhaniTitle} (${formatDigits(filteredRuhaniResults.size, lang)})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.doneAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    onClick = { onOpenRuhaniSearch(trimmedQuery) },
                                    shape = CircleShape,
                                    color = colors.doneAccent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = strings.ruhaniOpenLibraryBtn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.doneAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        items(filteredRuhaniResults, key = { "search_ruhani_${it.id}" }) { rItem ->
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 16.dp,
                                borderColor = colors.doneAccent.copy(alpha = 0.35f),
                                onClick = { onOpenRuhaniItem(rItem) },
                                contentPadding = PaddingValues(13.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = rItem.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (rItem.arabic.isNotBlank()) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = rItem.arabic,
                                                    fontFamily = fonts.arabic,
                                                    fontSize = 15.sp,
                                                    lineHeight = 28.sp,
                                                    color = colors.primaryAccent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    IslamicRichText(
                                        text = rItem.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    items(filteredSearchAmals, key = { "search_amal_${it.profile.id}_${it.amal.id}" }) { entry ->
                        WazifaBookmarkOrSearchCard(
                            entry = entry,
                            isBookmarked = entry.amal.id in wazifaBookmarkIds,
                            onClick = { onOpenAmal(entry.profile.id, entry.amal.id) },
                            onToggleBookmark = { onToggleWazifaBookmark(entry.amal.id) }
                        )
                    }
                }
            } else {
                // Unified Bookmark Sub-Tabs: অজিফা বুকমার্ক | কুরআন বুকমার্ক
                item(key = "unified_bookmark_subtabs") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassPillButton(
                            onClick = { selectedBookmarkSubTab = 0 },
                            selected = selectedBookmarkSubTab == 0,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("subtab_wazifa_bookmarks"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${strings.subTabWazifaBookmarks} (${formatDigits(bookmarkedAmals.size, lang)})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedBookmarkSubTab == 0) colors.primaryAccent else colors.bodyText,
                                fontWeight = if (selectedBookmarkSubTab == 0) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        GlassPillButton(
                            onClick = { selectedBookmarkSubTab = 1 },
                            selected = selectedBookmarkSubTab == 1,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("subtab_quran_bookmarks"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${strings.subTabQuranBookmarks} (${formatDigits(quranBookmarks.size, lang)})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedBookmarkSubTab == 1) colors.primaryAccent else colors.bodyText,
                                fontWeight = if (selectedBookmarkSubTab == 1) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (selectedBookmarkSubTab == 0) {
                    if (bookmarkedAmals.isEmpty()) {
                        item(key = "no_wazifa_bookmarks") {
                            EmptyBookmarkStateCard(
                                title = strings.noBookmarksYet,
                                hint = strings.noBookmarksHint,
                                testTag = "empty_wazifa_bookmarks_card"
                            )
                        }
                    } else {
                        items(bookmarkedAmals, key = { "bm_amal_${it.profile.id}_${it.amal.id}" }) { entry ->
                            WazifaBookmarkOrSearchCard(
                                entry = entry,
                                isBookmarked = true,
                                onClick = { onOpenAmal(entry.profile.id, entry.amal.id) },
                                onToggleBookmark = { onToggleWazifaBookmark(entry.amal.id) }
                            )
                        }
                    }
                } else {
                    if (quranBookmarks.isEmpty()) {
                        item(key = "no_quran_bookmarks") {
                            EmptyBookmarkStateCard(
                                title = strings.noQuranBookmarksYet,
                                hint = strings.noQuranBookmarksHint,
                                testTag = "empty_quran_bookmarks_card"
                            )
                        }
                    } else {
                        items(quranBookmarks, key = { "bm_quran_${it.id}" }) { bm ->
                            val bmChapter = chapterById[bm.surahNumber]
                            val surahName = if (bmChapter != null) {
                                formatSurahLabelWithoutTransliteration(
                                    chapter = bmChapter,
                                    lang = lang,
                                    formattedNumber = formatDigits(bmChapter.id, lang)
                                )
                            } else {
                                "${strings.quranParaPrefix} ${formatDigits(bm.juzNumber, lang)}"
                            }
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("unified_quran_bookmark_${bm.id}"),
                                cornerRadius = 18.dp,
                                onClick = { onOpenQuranBookmark(bm) },
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        IslamicRichText(
                                            text = surahName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = colors.titleText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        val bmSubtitle = if (bm.withTranslation && bm.pageNumber <= 0) {
                                            "${strings.quranParaPrefix} ${formatDigits(bm.juzNumber, lang)}, ${strings.quranTranslationModeTag}, ${strings.ayahLabel} ${formatDigits(bm.ayahNumber, lang)}"
                                        } else {
                                            "${strings.quranParaPrefix} ${formatDigits(bm.juzNumber, lang)}, ${strings.quranPagePrefix} ${formatDigits(bm.pageNumber, lang)}, ${strings.ayahLabel} ${formatDigits(bm.ayahNumber, lang)}"
                                        }
                                        Text(
                                            text = bmSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText
                                        )
                                    }
                                    if (bmChapter != null) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = bmChapter.arabicName,
                                                fontFamily = fonts.arabic,
                                                fontSize = 18.sp,
                                                color = colors.primaryAccent,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onRemoveQuranBookmark(bm.id) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("remove_quran_bookmark_${bm.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = strings.bookmarkRemoveDesc,
                                            tint = colors.mutedText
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
}

@Composable
private fun WazifaBookmarkOrSearchCard(
    entry: IndexedAmalEntry,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val wazifaLang = settings.wazifaLanguage

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wazifa_item_card_${entry.amal.id}"),
        cornerRadius = 18.dp,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = entry.profile.title.get(wazifaLang),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("toggle_wazifa_bookmark_${entry.amal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = if (isBookmarked) strings.bookmarkRemoveDesc else strings.bookmarkAddDesc,
                        tint = if (isBookmarked) colors.primaryAccent else colors.mutedText
                    )
                }
            }

            IslamicRichText(
                text = entry.amal.title.get(wazifaLang),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.titleText
            )

            val previewArabic = remember(entry.amal) {
                entry.amal.arabicBlocks.firstOrNull { it.arabic.isNotBlank() }?.arabic
                    ?: entry.amal.ayahs.firstOrNull()?.arabic.orEmpty()
            }
            if (previewArabic.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = previewArabic,
                        fontFamily = fonts.arabic,
                        fontSize = 20.sp,
                        lineHeight = 37.sp,
                        color = colors.titleText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            val trText = remember(entry.amal, wazifaLang) {
                entry.amal.translation.get(wazifaLang).ifBlank {
                    entry.amal.arabicBlocks.firstOrNull { it.translation.get(wazifaLang).isNotBlank() }
                        ?.translation?.get(wazifaLang).orEmpty()
                }
            }
            if (trText.isNotBlank()) {
                Text(
                    text = trText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EmptyBookmarkStateCard(
    title: String,
    hint: String,
    testTag: String
) {
    val colors = LocalLiquidGlassColors.current
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Bookmark,
                contentDescription = null,
                tint = colors.primaryAccent,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.titleText,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText,
                textAlign = TextAlign.Center
            )
        }
    }
}
