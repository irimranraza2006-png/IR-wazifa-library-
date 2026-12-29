package com.example.ui.screens

import com.example.ui.theme.contrastOnAccent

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HadithBookmarkEntity
import com.example.data.model.AmalItem
import com.example.data.model.AppLanguage
import com.example.data.model.ProfileData
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranLastRead
import com.example.data.model.RuhaniIlajItem
import com.example.data.repository.HadithCollectionMeta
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
    hadithBookmarks: List<HadithBookmarkEntity> = emptyList(),
    hadithCollections: List<HadithCollectionMeta> = emptyList(),
    studyNotes: Map<String, String> = emptyMap(),
    quranLastRead: QuranLastRead? = null,
    quranKhatamCount: Int = 0,
    hadithLastReadCount: Int = 0,
    onOpenHadithBookmark: (HadithBookmarkEntity) -> Unit = {},
    onRemoveHadithBookmark: (HadithBookmarkEntity) -> Unit = {},
    onSaveStudyNote: (noteKey: String, note: String) -> Unit = { _, _ -> },
    onResumeQuran: () -> Unit = {},
    onOpenHadithTab: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language
    val wazifaLang = settings.wazifaLanguage

    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var recentQueries by remember {
        mutableStateOf(loadRecentSearchQueries(context))
    }
    fun rememberQuery(raw: String) {
        val cleaned = raw.trim()
        if (cleaned.length < 2) return
        val updated = saveRecentSearchQuery(context, cleaned)
        recentQueries = updated
    }
    val quickTopicChips = remember(lang) {
        when (lang) {
            AppLanguage.URDU -> listOf("درود", "سورۃ الکہف", "نماز", "شفا", "نیک اعمال")
            AppLanguage.ENGLISH -> listOf("Durood", "Surah Kahf", "Namaz", "Healing", "Nayk Aamal")
            AppLanguage.BANGLA -> listOf("দরূদ", "সূরা কাহাফ", "নামাজ", "রোগমুক্তি", "নেক আমল")
        }
    }
    // 0 = অজিফা (Wazifa), 1 = কুরআন (Quran), 2 = হাদিস (Hadith)
    var selectedBookmarkSubTab by rememberSaveable { mutableIntStateOf(0) }
    var editingNoteKey by remember { mutableStateOf<String?>(null) }
    var editingNoteTitle by remember { mutableStateOf("") }
    var editingNoteDraft by remember { mutableStateOf("") }

    val allIndexedAmals = remember(profiles) {
        profiles.flatMap { profile ->
            profile.allAmals.map { amal -> IndexedAmalEntry(profile = profile, amal = amal) }
        }
    }

    val bookmarkedAmals = remember(allIndexedAmals, wazifaBookmarkIds) {
        allIndexedAmals.filter { it.amal.id in wazifaBookmarkIds }
    }

    val trimmedQuery = searchQuery.trim()
    var debouncedQuery by remember { mutableStateOf("") }
    LaunchedEffect(trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            debouncedQuery = ""
        } else {
            kotlinx.coroutines.delay(180L)
            debouncedQuery = trimmedQuery
        }
    }
    val filteredSearchAmals = remember(allIndexedAmals, debouncedQuery) {
        if (debouncedQuery.isEmpty()) {
            emptyList()
        } else {
            allIndexedAmals.filter { entry ->
                val amal = entry.amal
                amal.title.matchesQuery(debouncedQuery) ||
                    amal.translation.matchesQuery(debouncedQuery) ||
                    amal.virtue.matchesQuery(debouncedQuery) ||
                    amal.arabicBlocks.any { it.arabic.contains(debouncedQuery, ignoreCase = true) || it.translation.matchesQuery(debouncedQuery) } ||
                    amal.ayahs.any { it.arabic.contains(debouncedQuery, ignoreCase = true) || it.translation.matchesQuery(debouncedQuery) }
            }
        }
    }

    val filteredRuhaniResults by produceState<List<RuhaniIlajItem>>(
        initialValue = emptyList(),
        debouncedQuery
    ) {
        value = if (debouncedQuery.length < 2) {
            emptyList()
        } else {
            onSearchRuhaniItems(debouncedQuery).take(12)
        }
    }

    val chapterById = remember(quranChapters) {
        quranChapters.associateBy { it.id }
    }

    if (editingNoteKey != null) {
        val targetKey = editingNoteKey!!
        AlertDialog(
            onDismissRequest = { editingNoteKey = null },
            title = {
                Text(
                    text = editingNoteTitle,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = editingNoteDraft,
                    onValueChange = { editingNoteDraft = it },
                    placeholder = {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "اپنا ذاتی نوٹ لکھیں..."
                                AppLanguage.ENGLISH -> "Write a short personal note..."
                                AppLanguage.BANGLA -> "আপনার সংক্ষিপ্ত ব্যক্তিগত নোট লিখুন..."
                            }
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("unified_bookmark_note_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveStudyNote(targetKey, editingNoteDraft)
                        editingNoteKey = null
                    },
                    modifier = Modifier.testTag("unified_bookmark_note_save")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "محفوظ کریں"
                            AppLanguage.ENGLISH -> "Save"
                            AppLanguage.BANGLA -> "সংরক্ষণ"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                Row {
                    if (!studyNotes[targetKey].isNullOrBlank()) {
                        TextButton(
                            onClick = {
                                onSaveStudyNote(targetKey, "")
                                editingNoteKey = null
                            }
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "حذف"
                                    AppLanguage.ENGLISH -> "Delete"
                                    AppLanguage.BANGLA -> "মুছুন"
                                },
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    TextButton(onClick = { editingNoteKey = null }) {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "منسوخ"
                                AppLanguage.ENGLISH -> "Cancel"
                                AppLanguage.BANGLA -> "বাতিল"
                            }
                        )
                    }
                }
            }
        )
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
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { rememberQuery(searchQuery) }),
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

            if (trimmedQuery.isEmpty()) {
                item(key = "search_recent_and_quick_chips") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (recentQueries.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.History,
                                        contentDescription = null,
                                        tint = colors.mutedText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "حالیہ تلاش"
                                            AppLanguage.ENGLISH -> "Recent Searches"
                                            AppLanguage.BANGLA -> "সাম্প্রতিক অনুসন্ধান"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = colors.mutedText
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        clearRecentSearchQueries(context)
                                        recentQueries = emptyList()
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("search_history_clear_btn")
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "صاف کریں"
                                            AppLanguage.ENGLISH -> "Clear"
                                            AppLanguage.BANGLA -> "মুছুন"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primaryAccent
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(recentQueries, key = { "recent_$it" }, contentType = { "recent_chip" }) { q ->
                                    Surface(
                                        onClick = {
                                            searchQuery = q
                                            rememberQuery(q)
                                        },
                                        shape = CircleShape,
                                        color = colors.glassSurfaceStrong,
                                        border = BorderStroke(1.dp, colors.glassBorder),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = q,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.titleText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickTopicChips, key = { "quick_$it" }, contentType = { "quick_chip" }) { topic ->
                                Surface(
                                    onClick = {
                                        searchQuery = topic
                                        rememberQuery(topic)
                                    },
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = topic,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.primaryAccent,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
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
                                color = colors.primaryAccent.contrastOnAccent(),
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
                        items(filteredRuhaniResults, key = { "search_ruhani_${it.id}" }, contentType = { "ruhani_result" }) { rItem ->
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 16.dp,
                                borderColor = colors.doneAccent.copy(alpha = 0.35f),
                                onClick = {
                                    rememberQuery(trimmedQuery)
                                    onOpenRuhaniItem(rItem)
                                },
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
                    items(filteredSearchAmals, key = { "search_amal_${it.profile.id}_${it.amal.id}" }, contentType = { "amal_result" }) { entry ->
                        WazifaBookmarkOrSearchCard(
                            entry = entry,
                            isBookmarked = entry.amal.id in wazifaBookmarkIds,
                            onClick = {
                                rememberQuery(trimmedQuery)
                                onOpenAmal(entry.profile.id, entry.amal.id)
                            },
                            onToggleBookmark = { onToggleWazifaBookmark(entry.amal.id) }
                        )
                    }
                }
            } else {
                // Compact Reading Progress Summary (Quran & Hadith)
                if (quranLastRead != null || quranKhatamCount > 0 || hadithLastReadCount > 0) {
                    item(key = "unified_reading_progress_card") {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unified_reading_progress_card"),
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "مطالعہ کی پیشرفت"
                                        AppLanguage.ENGLISH -> "Reading Progress"
                                        AppLanguage.BANGLA -> "পড়ার অগ্রগতি"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.primaryAccent
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (quranLastRead != null || quranKhatamCount > 0) {
                                        Surface(
                                            onClick = onResumeQuran,
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.primaryAccent.copy(alpha = 0.10f),
                                            border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.URDU -> "قرآن پاک"
                                                        AppLanguage.ENGLISH -> "Quran"
                                                        AppLanguage.BANGLA -> "কুরআন"
                                                    },
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.titleText
                                                )
                                                val qMeta = if (quranLastRead != null) {
                                                    "${strings.quranParaPrefix} ${formatDigits(quranLastRead.juzNumber, lang)} • ${strings.ayahLabel} ${formatDigits(quranLastRead.ayahNumber, lang)}"
                                                } else {
                                                    "${formatDigits(quranKhatamCount, lang)}/${formatDigits(30, lang)} ${strings.quranParaPrefix}"
                                                }
                                                Text(
                                                    text = qMeta,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.mutedText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    if (hadithLastReadCount > 0) {
                                        Surface(
                                            onClick = onOpenHadithTab,
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.secondaryAccent.copy(alpha = 0.10f),
                                            border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.25f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.URDU -> "حدیث لائبریری"
                                                        AppLanguage.ENGLISH -> "Hadith"
                                                        AppLanguage.BANGLA -> "হাদিস"
                                                    },
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.titleText
                                                )
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.URDU -> "${formatDigits(hadithLastReadCount, lang)} کتب زیرِ مطالعہ"
                                                        AppLanguage.ENGLISH -> "${formatDigits(hadithLastReadCount, lang)} active books"
                                                        AppLanguage.BANGLA -> "${formatDigits(hadithLastReadCount, lang)}টি কিতাব পঠিত"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.mutedText,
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

                // Unified Bookmark Sub-Tabs: অজিফা | কুরআন | হাদিস
                item(key = "unified_bookmark_subtabs") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GlassPillButton(
                            onClick = { selectedBookmarkSubTab = 0 },
                            selected = selectedBookmarkSubTab == 0,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("subtab_wazifa_bookmarks"),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${strings.subTabWazifaBookmarks} (${formatDigits(bookmarkedAmals.size, lang)})",
                                style = MaterialTheme.typography.labelMedium,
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
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${strings.subTabQuranBookmarks} (${formatDigits(quranBookmarks.size, lang)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selectedBookmarkSubTab == 1) colors.primaryAccent else colors.bodyText,
                                fontWeight = if (selectedBookmarkSubTab == 1) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        GlassPillButton(
                            onClick = { selectedBookmarkSubTab = 2 },
                            selected = selectedBookmarkSubTab == 2,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("subtab_hadith_bookmarks"),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            val hadithTabLabel = when (lang) {
                                AppLanguage.URDU -> "حدیث"
                                AppLanguage.ENGLISH -> "Hadith"
                                AppLanguage.BANGLA -> "হাদিস"
                            }
                            Text(
                                text = "$hadithTabLabel (${formatDigits(hadithBookmarks.size, lang)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selectedBookmarkSubTab == 2) colors.primaryAccent else colors.bodyText,
                                fontWeight = if (selectedBookmarkSubTab == 2) FontWeight.Bold else FontWeight.Medium,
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
                        items(bookmarkedAmals, key = { "bm_amal_${it.profile.id}_${it.amal.id}" }, contentType = { "bm_amal" }) { entry ->
                            WazifaBookmarkOrSearchCard(
                                entry = entry,
                                isBookmarked = true,
                                onClick = { onOpenAmal(entry.profile.id, entry.amal.id) },
                                onToggleBookmark = { onToggleWazifaBookmark(entry.amal.id) }
                            )
                        }
                    }
                } else if (selectedBookmarkSubTab == 1) {
                    if (quranBookmarks.isEmpty()) {
                        item(key = "no_quran_bookmarks") {
                            EmptyBookmarkStateCard(
                                title = strings.noQuranBookmarksYet,
                                hint = strings.noQuranBookmarksHint,
                                testTag = "empty_quran_bookmarks_card"
                            )
                        }
                    } else {
                        items(quranBookmarks, key = { "bm_quran_${it.id}" }, contentType = { "bm_quran" }) { bm ->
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
                            val qNoteKey = "quran:${bm.id}"
                            val qNote = studyNotes[qNoteKey].orEmpty()
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("unified_quran_bookmark_${bm.id}"),
                                cornerRadius = 18.dp,
                                onClick = { onOpenQuranBookmark(bm) },
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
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
                                        IconButton(
                                            onClick = {
                                                editingNoteKey = qNoteKey
                                                editingNoteTitle = surahName
                                                editingNoteDraft = qNote
                                            },
                                            modifier = Modifier.testTag("edit_quran_note_${bm.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.EditNote,
                                                contentDescription = when (lang) {
                                                    AppLanguage.URDU -> "ذاتی نوٹ"
                                                    AppLanguage.ENGLISH -> "Study note"
                                                    AppLanguage.BANGLA -> "ব্যক্তিগত নোট"
                                                },
                                                tint = if (qNote.isNotBlank()) colors.primaryAccent else colors.mutedText
                                            )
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
                                    if (qNote.isNotBlank()) {
                                        Text(
                                            text = qNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.primaryAccent,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(start = 50.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (hadithBookmarks.isEmpty()) {
                        item(key = "no_hadith_bookmarks") {
                            EmptyBookmarkStateCard(
                                title = when (lang) {
                                    AppLanguage.URDU -> "کوئی حدیث بک مارک نہیں"
                                    AppLanguage.ENGLISH -> "No Hadith Bookmarks Yet"
                                    AppLanguage.BANGLA -> "কোনো হাদিস বুকমার্ক নেই"
                                },
                                hint = when (lang) {
                                    AppLanguage.URDU -> "حدیث ٹیب میں کسی بھی حدیث کو محفوظ کریں، وہ یہاں نظر آئے گی۔"
                                    AppLanguage.ENGLISH -> "Bookmark any hadith in the Hadith tab to access it here."
                                    AppLanguage.BANGLA -> "হাদিস ট্যাবে যেকোনো হাদিস বুকমার্ক করলে তা এখানে দেখা যাবে।"
                                },
                                testTag = "empty_hadith_bookmarks_card"
                            )
                        }
                    } else {
                        items(hadithBookmarks, key = { "bm_hadith_${it.hadithId}" }, contentType = { "bm_hadith" }) { bm ->
                            val bmCol = hadithCollections.firstOrNull { it.collectionId == bm.collectionId }
                            val hTitle = bmCol?.localizedTitle(lang) ?: bm.collectionId
                            val hNoteKey = "hadith:${bm.hadithId}"
                            val hNote = studyNotes[hNoteKey].orEmpty()
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("unified_hadith_bookmark_${bm.hadithId}"),
                                cornerRadius = 18.dp,
                                onClick = { onOpenHadithBookmark(bm) },
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Bookmark,
                                                contentDescription = null,
                                                tint = colors.secondaryAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = hTitle,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.titleText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "#${bm.titleBn.trimStart('0').ifBlank { bm.hadithId }}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.mutedText
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                editingNoteKey = hNoteKey
                                                editingNoteTitle = "$hTitle #${bm.titleBn.trimStart('0').ifBlank { bm.hadithId }}"
                                                editingNoteDraft = hNote
                                            },
                                            modifier = Modifier.testTag("edit_hadith_note_${bm.hadithId}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.EditNote,
                                                contentDescription = when (lang) {
                                                    AppLanguage.URDU -> "ذاتی نوٹ"
                                                    AppLanguage.ENGLISH -> "Study note"
                                                    AppLanguage.BANGLA -> "ব্যক্তিগত নোট"
                                                },
                                                tint = if (hNote.isNotBlank()) colors.primaryAccent else colors.mutedText
                                            )
                                        }
                                        IconButton(
                                            onClick = { onRemoveHadithBookmark(bm) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("remove_unified_hadith_bookmark_${bm.hadithId}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = strings.bookmarkRemoveDesc,
                                                tint = colors.mutedText
                                            )
                                        }
                                    }
                                    if (hNote.isNotBlank()) {
                                        Text(
                                            text = hNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.primaryAccent,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(start = 50.dp)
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

private const val SEARCH_HISTORY_PREF = "search_history_prefs"
private const val SEARCH_HISTORY_KEY = "recent_queries_csv"
private const val MAX_RECENT_QUERIES = 8
private const val SEARCH_HISTORY_SEP = "\u001F"

private fun loadRecentSearchQueries(context: android.content.Context): List<String> {
    val prefs = context.getSharedPreferences(SEARCH_HISTORY_PREF, android.content.Context.MODE_PRIVATE)
    return prefs.getString(SEARCH_HISTORY_KEY, "").orEmpty()
        .split(SEARCH_HISTORY_SEP)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}

private fun saveRecentSearchQuery(context: android.content.Context, query: String): List<String> {
    val cleaned = query.trim()
    if (cleaned.length < 2) return loadRecentSearchQueries(context)
    val updated = (listOf(cleaned) + loadRecentSearchQueries(context).filterNot { it.equals(cleaned, ignoreCase = true) })
        .take(MAX_RECENT_QUERIES)
    context.getSharedPreferences(SEARCH_HISTORY_PREF, android.content.Context.MODE_PRIVATE)
        .edit()
        .putString(SEARCH_HISTORY_KEY, updated.joinToString(SEARCH_HISTORY_SEP))
        .apply()
    return updated
}

private fun clearRecentSearchQueries(context: android.content.Context) {
    context.getSharedPreferences(SEARCH_HISTORY_PREF, android.content.Context.MODE_PRIVATE)
        .edit()
        .remove(SEARCH_HISTORY_KEY)
        .apply()
}

