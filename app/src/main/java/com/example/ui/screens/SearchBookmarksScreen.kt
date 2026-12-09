package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalItem
import com.example.i18n.formatDigits
import com.example.ui.SearchHit
import com.example.ui.ShajrahUiState
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

@Composable
fun SearchBookmarksScreen(
    uiState: ShajrahUiState,
    onQueryChange: (String) -> Unit,
    onToggleBookmarksOnly: (Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenAmal: (profileId: String, amalId: String) -> Unit,
    onOpenCounter: (String) -> Unit,
    onOpenFocusSurah: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val fonts = LocalAppFonts.current
    val language = uiState.settings.language

    val filteredHits = remember(
        uiState.profiles,
        uiState.bookmarkIds,
        uiState.searchQuery,
        uiState.showBookmarksOnly
    ) {
        val base = uiState.allAmalsWithProfile
        val scoped = if (uiState.showBookmarksOnly) {
            base.filter { it.amal.id in uiState.bookmarkIds }
        } else {
            base
        }
        val q = uiState.searchQuery.trim()
        if (q.isEmpty()) {
            scoped
        } else {
            scoped.filter { hit -> matchesAmal(hit.amal, q) || hit.profile.title.matchesQuery(q) }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = strings.navSearchSaved,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.titleText,
                fontWeight = FontWeight.Bold
            )

            // Liquid Glass Search Bar
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                strongSurface = true,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = strings.searchPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = fonts.activeUi,
                                fontSize = 15.sp,
                                color = colors.titleText
                            ),
                            cursorBrush = SolidColor(colors.primaryAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input")
                        )
                    }
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("clear_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = strings.clearSearchDesc,
                                tint = colors.mutedText
                            )
                        }
                    }
                }
            }

            // Segmented Filter Pills: All Results / Saved Bookmarks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassPillButton(
                    onClick = { onToggleBookmarksOnly(false) },
                    selected = !uiState.showBookmarksOnly,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_all_tab")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = if (!uiState.showBookmarksOnly) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.tabAllResults,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (!uiState.showBookmarksOnly) colors.primaryAccent else colors.bodyText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                GlassPillButton(
                    onClick = { onToggleBookmarksOnly(true) },
                    selected = uiState.showBookmarksOnly,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_bookmarks_tab")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bookmarks,
                            contentDescription = null,
                            tint = if (uiState.showBookmarksOnly) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${strings.tabBookmarks} (${formatDigits(uiState.bookmarkIds.size, language)})",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (uiState.showBookmarksOnly) colors.primaryAccent else colors.bodyText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Results List or Empty State
            if (filteredHits.isEmpty()) {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.showBookmarksOnly) Icons.Outlined.BookmarkBorder else Icons.Filled.Search,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = if (uiState.showBookmarksOnly) strings.noBookmarksYet else strings.noResultsFound,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        if (uiState.showBookmarksOnly) {
                            Text(
                                text = strings.noBookmarksHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredHits, key = { "${it.profile.id}_${it.amal.id}" }) { hit ->
                        SearchResultGlassCard(
                            hit = hit,
                            isBookmarked = hit.amal.id in uiState.bookmarkIds,
                            onOpen = { onOpenAmal(hit.profile.id, hit.amal.id) },
                            onToggleBookmark = { onToggleBookmark(hit.amal.id) },
                            onOpenCounter = { onOpenCounter(hit.amal.id) },
                            onOpenFocus = { onOpenFocusSurah(hit.amal.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultGlassCard(
    hit: SearchHit,
    isBookmarked: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenCounter: () -> Unit,
    onOpenFocus: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val fonts = LocalAppFonts.current
    val language = com.example.ui.theme.LocalAppSettings.current.language

    val amal = hit.amal
    val previewArabic = remember(amal.id) {
        amal.arabicBlocks.firstOrNull()?.arabic
            ?: amal.ayahs.firstOrNull()?.arabic
            ?: ""
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_result_${amal.id}"),
        cornerRadius = 20.dp,
        onClick = onOpen,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f))
                            .border(1.dp, colors.glassBorder, CircleShape)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = hit.profile.title.get(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = amal.title.get(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isBookmarked) strings.bookmarkRemoveDesc else strings.bookmarkAddDesc,
                        tint = if (isBookmarked) colors.primaryAccent else colors.mutedText
                    )
                }
            }

            if (previewArabic.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = previewArabic,
                        fontFamily = fonts.arabic,
                        fontSize = 19.sp,
                        lineHeight = 32.sp,
                        color = colors.bodyText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (amal.hasCounter) {
                    GlassPillButton(
                        onClick = onOpenCounter,
                        selected = true,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TouchApp,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.counterBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (amal.isLongSurah) {
                    GlassPillButton(
                        onClick = onOpenFocus,
                        selected = true,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.readingFocusBtn,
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

private fun matchesAmal(amal: AmalItem, query: String): Boolean {
    if (amal.title.matchesQuery(query)) return true
    if (amal.translation.matchesQuery(query)) return true
    if (amal.virtue.matchesQuery(query)) return true
    if (amal.arabicBlocks.any {
            it.arabic.contains(query, ignoreCase = true) ||
                it.translation.matchesQuery(query) ||
                (it.subTitle?.matchesQuery(query) == true)
        }
    ) return true
    if (amal.ayahs.any {
            it.arabic.contains(query, ignoreCase = true) ||
                it.translation.matchesQuery(query)
        }
    ) return true
    return false
}
