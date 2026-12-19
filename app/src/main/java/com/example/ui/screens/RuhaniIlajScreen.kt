package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.util.ArabicAudioPlayer
import kotlinx.coroutines.launch
import com.example.data.local.CustomAmalEntity
import com.example.data.model.ProfileData
import com.example.data.model.QuranReference
import com.example.data.model.QuranReferenceExtractor
import com.example.data.model.RuhaniAiChatUiState
import com.example.data.model.RuhaniAiResponseStyle
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.components.AssignRuhaniToWaqtSheet
import com.example.ui.components.IslamicRichText
import com.example.ui.components.IslamicShareCardDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranDeepLinkRow
import com.example.ui.components.ShareCardPayload
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.util.HijriDateAmalEngine
import com.example.util.HijriDateHelper

private fun quickChipsForBook(collectionId: String?): List<String> = when (collectionId) {
    "namaz_ahkam" -> listOf(
        "অযু", "গোসল", "তায়াম্মুম", "আযান", "কলেমা", "নামায", "মুসাফির", "কাযা", "জানাযা", "জুমা", "ঈদ", "ইছালে সাওয়াব"
    )
    "quran_hadith_duas" -> listOf(
        "কুরআনের দোয়া", "হাদীসের দোয়া", "ক্ষমা", "রিজিক", "দুশ্চিন্তা", "সুস্থতা", "জ্ঞান", "পিতা-মাতা", "ঈমান", "জান্নাত"
    )
    "asma_wazaif" -> listOf(
        "রিজিক", "দুশ্চিন্তা", "সুস্থতা", "শত্রু", "স্মরণশক্তি", "সন্তান", "ঘুম", "ঋণ"
    )
    "panj_surah" -> listOf(
        "বিসমিল্লাহ", "দরূদ", "মাথা ব্যথা", "জ্বর", "রিজিক", "বদনযর", "যাদু", "নফল", "রোযা", "ইছালে সাওয়াব"
    )
    else -> listOf(
        "মাথা ব্যথা", "জ্বর", "ঘুম", "বদনযর", "যাদু", "ঋণ", "রিজিক", "স্মরণশক্তি", "দাঁত", "কিডনী", "ব্লাড প্রেসার", "সর্দি", "পেটে ব্যথা", "চুল"
    )
}

private fun bookIconFor(collectionId: String): ImageVector = when (collectionId) {
    "asma_wazaif" -> Icons.Filled.AutoAwesome
    "rog_chikitsa" -> Icons.Filled.Spa
    "osustho_abid" -> Icons.Filled.LocalHospital
    "panj_surah" -> Icons.Filled.MenuBook
    "namaz_ahkam" -> Icons.Filled.Mosque
    "quran_hadith_duas" -> Icons.Filled.Favorite
    else -> Icons.Filled.Book
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RuhaniIlajScreen(
    catalog: RuhaniIlajCatalog,
    profiles: List<ProfileData>,
    customAmals: List<CustomAmalEntity>,
    ruhaniBookmarks: Set<String> = emptySet(),
    ruhaniNotes: Map<String, String> = emptyMap(),
    bookLastReadMap: Map<String, String> = emptyMap(),
    isSyncingOnline: Boolean,
    initialQuery: String = "",
    initialAiChatMode: Boolean = false,
    isEmbeddedTab: Boolean = false,
    aiChatState: RuhaniAiChatUiState = RuhaniAiChatUiState(),
    onSendAiMessage: (String) -> Unit = {},
    onSendAiImageMessage: (Uri, String) -> Unit = { _, _ -> },
    onStopAiGeneration: () -> Unit = {},
    onRetryAiMessage: () -> Unit = {},
    onClearAiChat: () -> Unit = {},
    onSelectAiResponseStyle: (RuhaniAiResponseStyle) -> Unit = {},
    onSwitchAiSession: (String) -> Unit = {},
    onRenameAiSession: (String, String) -> Unit = { _, _ -> },
    onDeleteAiSession: (String) -> Unit = {},
    onAddAiMemory: (String) -> Unit = {},
    onDeleteAiMemory: (String) -> Unit = {},
    onClearAiMemories: () -> Unit = {},
    onQuickAddAiItemToWaqt: (RuhaniIlajItem, String) -> Unit = { _, _ -> },
    onApplyAiBatchRoutine: (List<RuhaniIlajItem>, Map<String, List<String>>) -> Unit = { _, _ -> },
    onLoadBookItems: suspend (String) -> List<RuhaniIlajItem> = { emptyList() },
    onSearchItems: suspend (String) -> List<RuhaniIlajItem> = { emptyList() },
    onLoadItemsByIds: suspend (List<String>) -> List<RuhaniIlajItem> = { emptyList() },
    onSyncOnline: () -> Unit,
    onSyncSingleItemToWaqts: (RuhaniIlajItem, List<Pair<String, String>>, Int) -> Unit,
    onAssignBatchToWaqts: (List<RuhaniIlajItem>, List<Pair<String, String>>) -> Unit,
    onToggleRuhaniBookmark: (String) -> Unit = {},
    onSaveRuhaniNote: (String, String) -> Unit = { _, _ -> },
    onSaveBookLastRead: (String, String) -> Unit = { _, _ -> },
    onStepArabicSize: (Float) -> Unit = {},
    onSetBodySize: (Float) -> Unit = {},
    onStartChillaFromItem: (RuhaniIlajItem) -> Unit = {},
    onOpenQuickCounter: (RuhaniIlajItem) -> Unit,
    onOpenQuranReference: (QuranReference) -> Unit = {},
    onSaveSocialHandle: (String) -> Unit = {},
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val context = LocalContext.current

    var showAiChat by remember(initialAiChatMode) { mutableStateOf(initialAiChatMode) }
    var showSavedOnlyView by remember { mutableStateOf(false) }
    var bookBookmarksOnly by remember { mutableStateOf(false) }
    // null = Separate Bookshelf Hub (no mixing of books); non-null = strict isolated book reader
    var selectedBookId by remember { mutableStateOf<String?>(null) }
    // When launched with an explicit search query from global Search screen, allow viewing that query directly
    var externalSearchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var bookQuery by remember { mutableStateOf("") }
    var shelfQuery by remember { mutableStateOf("") }
    var shelfTab by remember { mutableStateOf(0) } // 0 = All, 1 = General, 2..10 = Monthly Shelves
    var showHijriMonthGuide by remember { mutableStateOf(false) }
    val currentHijriMonth = remember(settings) { HijriDateHelper.fromSettings(settings).month }
    var selectedHijriGuideMonth by remember(currentHijriMonth) { mutableStateOf(currentHijriMonth) }
    var selectedCategory by remember { mutableStateOf(RuhaniCategory.ALL) }
    var showDuroodIntro by remember { mutableStateOf(false) }
    var showBookFontControls by remember { mutableStateOf(false) }

    // Multi-select batch assignment state
    var multiSelectMode by remember { mutableStateOf(false) }
    val selectedBatchIds = remember { mutableStateListOf<String>() }

    // Active dialogs/sheets & Distraction-Free Focus Reader state
    var sheetItems by remember { mutableStateOf<List<RuhaniIlajItem>?>(null) }
    var shareCardPayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var noteEditingItem by remember { mutableStateOf<RuhaniIlajItem?>(null) }
    var focusReaderItems by remember { mutableStateOf<List<RuhaniIlajItem>>(emptyList()) }
    var focusReaderIndex by remember { mutableStateOf(-1) }
    fun openFocusReader(list: List<RuhaniIlajItem>, index: Int) {
        val target = list.getOrNull(index) ?: return
        focusReaderItems = list
        focusReaderIndex = index
        onSaveBookLastRead(target.collectionId, target.id)
    }

    val itemCountByBook = remember(catalog.collections) {
        catalog.collections.associate { it.id to it.count }
    }
    val selectedBookMeta = remember(catalog.collections, selectedBookId) {
        selectedBookId?.let { id -> catalog.collections.firstOrNull { it.id == id } }
    }

    val allChatRecommendedIds = remember(aiChatState.messages) {
        aiChatState.messages.flatMap { it.recommendedItemIds }.distinct()
    }
    val chatItemById by produceState<Map<String, RuhaniIlajItem>>(
        initialValue = emptyMap(),
        key1 = allChatRecommendedIds
    ) {
        value = if (allChatRecommendedIds.isEmpty()) emptyMap()
        else onLoadItemsByIds(allChatRecommendedIds).associateBy { it.id }
    }

    val savedIds = remember(ruhaniBookmarks, ruhaniNotes) {
        (ruhaniBookmarks + ruhaniNotes.keys).distinct()
    }
    val savedItems by produceState<List<RuhaniIlajItem>>(
        initialValue = emptyList(),
        key1 = savedIds,
        key2 = showSavedOnlyView
    ) {
        value = if (!showSavedOnlyView || savedIds.isEmpty()) emptyList()
        else onLoadItemsByIds(savedIds)
    }

    fun exitOpenedBook() {
        selectedBookId = null
        bookQuery = ""
        selectedCategory = RuhaniCategory.ALL
        bookBookmarksOnly = false
        showDuroodIntro = false
        multiSelectMode = false
        selectedBatchIds.clear()
    }

    val isInIsolatedBook = !showAiChat && !showSavedOnlyView && selectedBookId != null
    val isInExternalSearch = !showAiChat && !showSavedOnlyView && selectedBookId == null && externalSearchQuery.isNotBlank()

    val isAtEmbeddedRoot = isEmbeddedTab && !multiSelectMode && !showSavedOnlyView && !isInIsolatedBook && !isInExternalSearch

    BackHandler(enabled = !isAtEmbeddedRoot) {
        when {
            multiSelectMode -> {
                multiSelectMode = false
                selectedBatchIds.clear()
            }
            showSavedOnlyView -> showSavedOnlyView = false
            isInIsolatedBook -> exitOpenedBook()
            isInExternalSearch -> externalSearchQuery = ""
            showAiChat && !initialAiChatMode -> showAiChat = false
            else -> onClose()
        }
    }

    // Count how many Waqts each Ruhani Ilaj item is already assigned to
    val assignedCountByItemId = remember(customAmals) {
        val counts = mutableMapOf<String, Int>()
        customAmals.forEach { entity ->
            if (entity.id.startsWith("ruhani_")) {
                val afterPrefix = entity.id.removePrefix("ruhani_")
                val parts = afterPrefix.split("_")
                if (parts.size >= 2) {
                    val itemId = "${parts[0]}_${parts[1]}"
                    counts[itemId] = (counts[itemId] ?: 0) + 1
                }
            }
        }
        counts
    }

    // On-demand Room load for ONLY the currently opened book (zero full-catalog RAM pressure)
    val bookAllItems by produceState<List<RuhaniIlajItem>>(
        initialValue = emptyList(),
        key1 = selectedBookId,
        key2 = catalog.version
    ) {
        val id = selectedBookId
        value = if (id == null) emptyList() else onLoadBookItems(id)
    }
    val bookAvailableCategories = remember(bookAllItems) {
        bookAllItems.map { it.category }.distinct()
    }
    val filteredBookItems = remember(bookAllItems, bookQuery, selectedCategory, bookBookmarksOnly, ruhaniBookmarks, ruhaniNotes) {
        bookAllItems.filter { item ->
            val matchCat = selectedCategory == RuhaniCategory.ALL || item.category == selectedCategory
            val matchSaved = !bookBookmarksOnly || (item.id in ruhaniBookmarks || item.id in ruhaniNotes)
            matchCat && matchSaved && item.matchesQuery(bookQuery)
        }
    }

    // FTS4 search when jumped directly from Search tab with a prefilled query
    val externalSearchItems by produceState<List<RuhaniIlajItem>>(
        initialValue = emptyList(),
        key1 = externalSearchQuery,
        key2 = catalog.version
    ) {
        val q = externalSearchQuery.trim()
        value = if (q.isEmpty()) emptyList() else onSearchItems(q)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            if (!showAiChat) {
            // Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isAtEmbeddedRoot) {
                    IconButton(
                        onClick = {
                            when {
                                multiSelectMode -> {
                                    multiSelectMode = false
                                    selectedBatchIds.clear()
                                }
                                showSavedOnlyView -> showSavedOnlyView = false
                                isInIsolatedBook -> exitOpenedBook()
                                isInExternalSearch -> externalSearchQuery = ""
                                else -> onClose()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ruhani_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backDesc,
                            tint = colors.titleText
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            showAiChat -> strings.ruhaniModeAiChat
                            showSavedOnlyView -> when (lang) {
                                AppLanguage.BANGLA -> "সংরক্ষিত বুকমার্ক ও নোট"
                                AppLanguage.URDU -> "محفوظ بُک مارکس اور نوٹس"
                                AppLanguage.ENGLISH -> "Saved Bookmarks & Notes"
                            }
                            selectedBookMeta != null -> selectedBookMeta.title
                            else -> strings.ruhaniTitle
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            showAiChat ->
                                "${if (aiChatState.isOnlineAvailable) strings.ruhaniAiOnlineBadge else strings.ruhaniAiOfflineBadge} (${formatDigits(catalog.collections.size, lang)}টি বই, ${formatDigits(catalog.totalItemCount, lang)} ${strings.amalsCountSuffix})"
                            showSavedOnlyView ->
                                "${formatDigits(savedItems.size, lang)} ${strings.amalsCountSuffix}"
                            selectedBookMeta != null ->
                                "${formatDigits(filteredBookItems.size, lang)} / ${formatDigits(bookAllItems.size, lang)} ${strings.amalsCountSuffix}"
                            isInExternalSearch ->
                                "${formatDigits(externalSearchItems.size, lang)} ${strings.amalsCountSuffix}"
                            else ->
                                "${formatDigits(catalog.collections.size, lang)}টি কিতাব, ${formatDigits(catalog.totalItemCount, lang)} ${strings.amalsCountSuffix}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (showAiChat) {
                    if (aiChatState.messages.isNotEmpty()) {
                        Surface(
                            onClick = onClearAiChat,
                            shape = CircleShape,
                            color = colors.glassSurface,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .testTag("ruhani_ai_new_chat_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = strings.ruhaniAiNewChatDesc,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.ruhaniAiNewChatDesc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else if (isInIsolatedBook || isInExternalSearch) {
                    // Multi-select toggle pill inside a book
                    Surface(
                        onClick = {
                            multiSelectMode = !multiSelectMode
                            if (!multiSelectMode) selectedBatchIds.clear()
                        },
                        shape = CircleShape,
                        color = if (multiSelectMode) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(
                            1.dp,
                            if (multiSelectMode) colors.primaryAccent else colors.glassBorder
                        ),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .testTag("ruhani_multi_select_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Checklist,
                                contentDescription = strings.ruhaniMultiSelectBtn,
                                tint = if (multiSelectMode) Color.White else colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (multiSelectMode) strings.ruhaniMultiSelectDoneBtn else strings.ruhaniMultiSelectBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (multiSelectMode) Color.White else colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // Online sync button on the Bookshelf Hub
                    IconButton(
                        onClick = { if (!isSyncingOnline) onSyncOnline() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ruhani_sync_online_btn")
                    ) {
                        if (isSyncingOnline) {
                            CircularProgressIndicator(
                                color = colors.primaryAccent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.CloudSync,
                                contentDescription = strings.ruhaniSyncOnlineDesc,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Top 2-Segment Switcher: AI Chat (All Books) vs Separate Bookshelf
            if (!isInIsolatedBook) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = {
                                showAiChat = true
                                multiSelectMode = false
                                selectedBatchIds.clear()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (showAiChat) colors.primaryAccent else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ruhani_mode_ai_chat_tab")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (showAiChat) Color.White else colors.primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.ruhaniModeAiChat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (showAiChat) Color.White else colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = { showAiChat = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (!showAiChat) colors.primaryAccent else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ruhani_mode_library_tab")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = if (!showAiChat) Color.White else colors.secondaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${strings.ruhaniModeLibrary} (${formatDigits(catalog.collections.size, lang)})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (!showAiChat) Color.White else colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            }

            when {
                // 1. AI CHAT MODE (Searches ALL books together with verified answers)
                showAiChat -> {
                    RuhaniAiChatPane(
                        chatState = aiChatState,
                        itemById = chatItemById,
                        assignedCountByItemId = assignedCountByItemId,
                        totalLibraryCount = catalog.totalItemCount,
                        totalBooksCount = catalog.collections.size,
                        showLibrarySwitch = true,
                        onOpenLibrary = {
                            showAiChat = false
                            multiSelectMode = false
                            selectedBatchIds.clear()
                        },
                        onBack = if (!isEmbeddedTab) onClose else null,
                        onSendMessage = onSendAiMessage,
                        onSendImageMessage = onSendAiImageMessage,
                        onStopGenerating = onStopAiGeneration,
                        onRetryLast = onRetryAiMessage,
                        onSelectResponseStyle = onSelectAiResponseStyle,
                        onStartNewChat = onClearAiChat,
                        onSwitchSession = onSwitchAiSession,
                        onRenameSession = onRenameAiSession,
                        onDeleteSession = onDeleteAiSession,
                        onAddMemory = onAddAiMemory,
                        onDeleteMemory = onDeleteAiMemory,
                        onClearMemories = onClearAiMemories,
                        onQuickAddToSpecificWaqt = onQuickAddAiItemToWaqt,
                        onApplyBatchRoutine = onApplyAiBatchRoutine,
                        onAddToWaqt = { item -> sheetItems = listOf(item) },
                        onOpenCounter = onOpenQuickCounter,
                        onOpenBookItem = { item ->
                            showAiChat = false
                            showSavedOnlyView = false
                            externalSearchQuery = ""
                            selectedBookId = item.collectionId
                            bookQuery = ""
                            selectedCategory = RuhaniCategory.ALL
                            multiSelectMode = false
                            selectedBatchIds.clear()
                        },
                        onOpenQuranReference = onOpenQuranReference,
                        onShowMessage = onShowMessage,
                        bottomNavClearance = if (isEmbeddedTab) 86.dp else 0.dp,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 2. ISOLATED SINGLE-BOOK READER (Strict per-book view, zero cross-book mixing)
                selectedBookId != null && selectedBookMeta != null -> {
                    val activeBookId = selectedBookId!!
                    val activeBookChips = remember(activeBookId) { quickChipsForBook(activeBookId) }
                    val bookListState = rememberLazyListState()
                    val coroutineScope = rememberCoroutineScope()
                    LaunchedEffect(activeBookId) {
                        bookListState.scrollToItem(0)
                    }
                    val lastReadItemId = bookLastReadMap[activeBookId]
                    val savedResumeIdx = remember(filteredBookItems, lastReadItemId) {
                        if (lastReadItemId.isNullOrBlank()) -1
                        else filteredBookItems.indexOfFirst { it.id == lastReadItemId }
                    }
                    val hasIntroCard = bookQuery.isBlank() &&
                        (selectedBookMeta.intro.isNotBlank() || selectedBookMeta.hadiths.isNotEmpty())
                    val headerCount = 2 + // search bar + quick chips
                        (if (showBookFontControls) 1 else 0) +
                        (if (savedResumeIdx >= 0) 1 else 0) +
                        (if (bookAvailableCategories.size > 1) 1 else 0) +
                        (if (hasIntroCard) 1 else 0)

                    LazyColumn(
                        state = bookListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 6.dp,
                            bottom = if (multiSelectMode && selectedBatchIds.isNotEmpty()) 112.dp else 136.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Search inside THIS book ONLY + compact Font-Size toggle button
                        item(key = "book_search_bar") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = bookQuery,
                                    onValueChange = { bookQuery = it },
                                    placeholder = {
                                        Text(
                                            text = strings.ruhaniBookSearchPlaceholder,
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
                                        if (bookQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = { bookQuery = "" },
                                                modifier = Modifier.testTag("ruhani_clear_search_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Clear,
                                                    contentDescription = strings.clearSearchDesc,
                                                    tint = colors.mutedText
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.primaryAccent,
                                        unfocusedBorderColor = colors.glassBorder,
                                        focusedContainerColor = colors.glassSurfaceStrong,
                                        unfocusedContainerColor = colors.glassSurface,
                                        focusedTextColor = colors.titleText,
                                        unfocusedTextColor = colors.titleText
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ruhani_search_input")
                                )

                                Surface(
                                    onClick = { showBookFontControls = !showBookFontControls },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (showBookFontControls) {
                                        colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                                    } else {
                                        colors.glassSurface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (showBookFontControls) colors.primaryAccent else colors.glassBorder
                                    ),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("book_font_toggle_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.FormatSize,
                                            contentDescription = "Text Size",
                                            tint = if (showBookFontControls) colors.primaryAccent else colors.titleText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Collapsible Quick Font Size Bar (A- / Slider / A+)
                        if (showBookFontControls) {
                            item(key = "book_font_size_bar") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("book_font_size_bar")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                onSetBodySize((settings.bodyFontSizeSp - 1f).coerceIn(13f, 24f))
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("book_font_decrease_btn")
                                        ) {
                                            Text(
                                                text = "A-",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.primaryAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Slider(
                                            value = settings.bodyFontSizeSp.coerceIn(13f, 24f),
                                            onValueChange = { onSetBodySize(it) },
                                            valueRange = 13f..24f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = colors.primaryAccent,
                                                activeTrackColor = colors.primaryAccent
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("book_font_slider")
                                        )
                                        IconButton(
                                            onClick = {
                                                onSetBodySize((settings.bodyFontSizeSp + 1f).coerceIn(13f, 24f))
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("book_font_increase_btn")
                                        ) {
                                            Text(
                                                text = "A+",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.primaryAccent,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Last-Read Resume Banner inside this book
                        if (savedResumeIdx >= 0) {
                            item(key = "book_resume_last_read_banner") {
                                val resumeItem = filteredBookItems[savedResumeIdx]
                                Surface(
                                    onClick = {
                                        coroutineScope.launch {
                                            bookListState.animateScrollToItem(headerCount + savedResumeIdx)
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
                                    border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("book_resume_last_read_banner")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = colors.doneAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.BANGLA -> "শেষ পঠিত অংশ, পড়া চালিয়ে যান"
                                                    AppLanguage.URDU -> "آخری پڑھا ہوا حصہ، مطالعہ جاری رکھیں"
                                                    AppLanguage.ENGLISH -> "Last Read: Continue Reading"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.doneAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = resumeItem.title,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = colors.doneAccent
                                        )
                                    }
                                }
                            }
                        }

                        // Book-specific quick topic chips
                        item(key = "book_quick_chips") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                activeBookChips.forEach { chip ->
                                    val isSelected = bookQuery.trim().equals(chip, ignoreCase = true)
                                    Surface(
                                        onClick = { bookQuery = if (isSelected) "" else chip },
                                        shape = CircleShape,
                                        color = if (isSelected) {
                                            colors.primaryAccent
                                        } else {
                                            colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f)
                                        },
                                        border = BorderStroke(
                                            0.85.dp,
                                            if (isSelected) colors.primaryAccent else colors.primaryAccent.copy(alpha = 0.24f)
                                        )
                                    ) {
                                        Text(
                                            text = chip,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) Color.White else colors.primaryAccent,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Category Filter Chips (only categories present inside THIS book)
                        if (bookAvailableCategories.size > 1) {
                            item(key = "book_category_chips") {
                                val allCategoryLabels = mapOf(
                                    RuhaniCategory.HEALTH to strings.ruhaniCatHealth,
                                    RuhaniCategory.PROTECTION to strings.ruhaniCatProtection,
                                    RuhaniCategory.RIZQ to strings.ruhaniCatRizq,
                                    RuhaniCategory.FAMILY to strings.ruhaniCatFamily,
                                    RuhaniCategory.HEART to strings.ruhaniCatHeart,
                                    RuhaniCategory.HERBAL to strings.ruhaniCatHerbal
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    val cats = listOf(RuhaniCategory.ALL to strings.ruhaniAllTab) +
                                        bookAvailableCategories.mapNotNull { c ->
                                            allCategoryLabels[c]?.let { label -> c to label }
                                        }
                                    cats.forEach { (cat, label) ->
                                        val active = selectedCategory == cat
                                        Surface(
                                            onClick = { selectedCategory = cat },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (active) colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.26f else 0.16f) else colors.glassSurface,
                                            border = BorderStroke(
                                                1.dp,
                                                if (active) colors.secondaryAccent.copy(alpha = 0.65f) else colors.glassBorder
                                            )
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (active) colors.secondaryAccent else colors.mutedText,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Book Intro & Hadith Pearls (strictly for this single book)
                        if (bookQuery.isBlank() && (selectedBookMeta.intro.isNotBlank() || selectedBookMeta.hadiths.isNotEmpty())) {
                            item(key = "book_intro_card") {
                                LiquidGlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 18.dp,
                                    borderColor = colors.secondaryAccent.copy(alpha = 0.28f),
                                    onClick = { showDuroodIntro = !showDuroodIntro },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.MenuBook,
                                                    contentDescription = null,
                                                    tint = colors.secondaryAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = strings.ruhaniDuroodPearlsTitle,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = colors.titleText,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Icon(
                                                imageVector = if (showDuroodIntro) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                                contentDescription = null,
                                                tint = colors.mutedText
                                            )
                                        }

                                        AnimatedVisibility(
                                            visible = showDuroodIntro,
                                            enter = fadeIn() + expandVertically(),
                                            exit = fadeOut() + shrinkVertically()
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                if (selectedBookMeta.intro.isNotBlank()) {
                                                    IslamicRichText(
                                                        text = selectedBookMeta.intro,
                                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                                        color = colors.bodyText
                                                    )
                                                }
                                                selectedBookMeta.hadiths.forEach { hadith ->
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = colors.arabicSurface,
                                                        border = BorderStroke(0.75.dp, colors.glassBorder.copy(alpha = 0.65f)),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        IslamicRichText(
                                                            text = hadith,
                                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                                            color = colors.bodyText,
                                                            modifier = Modifier.padding(10.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredBookItems.isEmpty()) {
                            item(key = "book_empty_state") {
                                EmptyRuhaniSearchCard(strings.noResultsFound)
                            }
                        }

                        itemsIndexed(filteredBookItems, key = { _, it -> it.id }) { idx, item ->
                            val assignedCount = assignedCountByItemId[item.id] ?: 0
                            val isSelectedInBatch = item.id in selectedBatchIds

                            RuhaniIlajCard(
                                item = item,
                                assignedWaqtCount = assignedCount,
                                isBookmarked = item.id in ruhaniBookmarks,
                                personalNote = ruhaniNotes[item.id].orEmpty(),
                                multiSelectMode = multiSelectMode,
                                isSelectedInBatch = isSelectedInBatch,
                                onToggleBatchSelect = {
                                    if (isSelectedInBatch) selectedBatchIds.remove(item.id)
                                    else selectedBatchIds.add(item.id)
                                },
                                onAddToWaqt = {
                                    onSaveBookLastRead(item.collectionId, item.id)
                                    sheetItems = listOf(item)
                                },
                                onOpenCounter = {
                                    onSaveBookLastRead(item.collectionId, item.id)
                                    onOpenQuickCounter(item)
                                },
                                onOpenFocusMode = { openFocusReader(filteredBookItems, idx) },
                                onOpenQuranReference = onOpenQuranReference,
                                onToggleBookmark = {
                                    onSaveBookLastRead(item.collectionId, item.id)
                                    onToggleRuhaniBookmark(item.id)
                                },
                                onOpenNoteEditor = {
                                    onSaveBookLastRead(item.collectionId, item.id)
                                    noteEditingItem = item
                                },
                                onStartChilla = { onStartChillaFromItem(item) },
                                onCopy = {
                                    onSaveBookLastRead(item.collectionId, item.id)
                                    val formatted = formatRuhaniShareText(item)
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText(item.title, formatted))
                                    onShowMessage(strings.copiedToClipboardMsg)
                                },
                                onShare = {
                                    shareCardPayload = ShareCardPayload(
                                        title = item.title,
                                        arabic = item.arabic,
                                        body = item.body,
                                        source = item.source
                                    )
                                }
                            )
                        }
                    }
                }

                // 2B. SAVED BOOKMARKS & PERSONAL NOTES VIEW
                showSavedOnlyView -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (savedItems.isEmpty()) {
                            item(key = "saved_empty_state") {
                                EmptyRuhaniSearchCard(
                                    when (lang) {
                                        AppLanguage.BANGLA -> "এখনো কোনো দোয়া বা আমল বুকমার্ক বা নোট করা হয়নি"
                                        AppLanguage.URDU -> "ابھی تک کوئی عمل بُک مارک یا نوٹ نہیں کیا گیا"
                                        AppLanguage.ENGLISH -> "No bookmarked items or personal notes yet"
                                    }
                                )
                            }
                        }
                        itemsIndexed(savedItems, key = { _, it -> "saved_${it.id}" }) { idx, item ->
                            RuhaniIlajCard(
                                item = item,
                                assignedWaqtCount = assignedCountByItemId[item.id] ?: 0,
                                isBookmarked = item.id in ruhaniBookmarks,
                                personalNote = ruhaniNotes[item.id].orEmpty(),
                                multiSelectMode = false,
                                isSelectedInBatch = false,
                                onToggleBatchSelect = {},
                                onAddToWaqt = { sheetItems = listOf(item) },
                                onOpenCounter = { onOpenQuickCounter(item) },
                                onOpenFocusMode = { openFocusReader(savedItems, idx) },
                                onOpenQuranReference = onOpenQuranReference,
                                onToggleBookmark = { onToggleRuhaniBookmark(item.id) },
                                onOpenNoteEditor = { noteEditingItem = item },
                                onStartChilla = { onStartChillaFromItem(item) },
                                onCopy = {
                                    val formatted = formatRuhaniShareText(item)
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText(item.title, formatted))
                                    onShowMessage(strings.copiedToClipboardMsg)
                                },
                                onShare = {
                                    shareCardPayload = ShareCardPayload(
                                        title = item.title,
                                        arabic = item.arabic,
                                        body = item.body,
                                        source = item.source
                                    )
                                }
                            )
                        }
                    }
                }

                // 3. EXTERNAL SEARCH JUMP VIEW (when opened from global Search tab with an active query)
                isInExternalSearch -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 6.dp,
                            bottom = if (multiSelectMode && selectedBatchIds.isNotEmpty()) 112.dp else 136.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "ext_search_header") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = externalSearchQuery,
                                    onValueChange = { externalSearchQuery = it },
                                    placeholder = { Text(strings.ruhaniSearchPlaceholder) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Search, contentDescription = null, tint = colors.primaryAccent)
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { externalSearchQuery = "" }) {
                                            Icon(Icons.Filled.Clear, contentDescription = strings.clearSearchDesc, tint = colors.mutedText)
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.primaryAccent,
                                        unfocusedBorderColor = colors.glassBorder,
                                        focusedContainerColor = colors.glassSurfaceStrong,
                                        unfocusedContainerColor = colors.glassSurface,
                                        focusedTextColor = colors.titleText,
                                        unfocusedTextColor = colors.titleText
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (externalSearchItems.isEmpty()) {
                            item(key = "ext_empty") {
                                EmptyRuhaniSearchCard(strings.noResultsFound)
                            }
                        }

                        itemsIndexed(externalSearchItems, key = { _, it -> it.id }) { idx, item ->
                            val assignedCount = assignedCountByItemId[item.id] ?: 0
                            val isSelectedInBatch = item.id in selectedBatchIds

                            RuhaniIlajCard(
                                item = item,
                                assignedWaqtCount = assignedCount,
                                isBookmarked = item.id in ruhaniBookmarks,
                                personalNote = ruhaniNotes[item.id].orEmpty(),
                                multiSelectMode = multiSelectMode,
                                isSelectedInBatch = isSelectedInBatch,
                                onToggleBatchSelect = {
                                    if (isSelectedInBatch) selectedBatchIds.remove(item.id)
                                    else selectedBatchIds.add(item.id)
                                },
                                onAddToWaqt = { sheetItems = listOf(item) },
                                onOpenCounter = { onOpenQuickCounter(item) },
                                onOpenFocusMode = { openFocusReader(externalSearchItems, idx) },
                                onOpenQuranReference = onOpenQuranReference,
                                onToggleBookmark = { onToggleRuhaniBookmark(item.id) },
                                onOpenNoteEditor = { noteEditingItem = item },
                                onStartChilla = { onStartChillaFromItem(item) },
                                onCopy = {
                                    val formatted = formatRuhaniShareText(item)
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText(item.title, formatted))
                                    onShowMessage(strings.copiedToClipboardMsg)
                                },
                                onShare = {
                                    shareCardPayload = ShareCardPayload(
                                        title = item.title,
                                        arabic = item.arabic,
                                        body = item.body,
                                        source = item.source
                                    )
                                }
                            )
                        }
                    }
                }

                // 4. DEDICATED BOOKSHELF HUB: AI Chat Hero at VERY TOP + Every Book Completely Separate!
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("ruhani_bookshelf_list"),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // TOP HERO: AI Chat Option (searches across ALL books together with verification)
                        item(key = "bookshelf_top_ai_hero") {
                            Surface(
                                onClick = { showAiChat = true },
                                shape = RoundedCornerShape(22.dp),
                                color = colors.glassSurfaceStrong,
                                border = BorderStroke(1.3.dp, colors.primaryAccent.copy(alpha = 0.50f)),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ruhani_top_ai_hero_card")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.13f),
                                                    colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.06f)
                                                )
                                            )
                                        )
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(colors.primaryAccent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = strings.ruhaniModeAiChat,
                                                tint = Color.White,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.30f else 0.16f)
                                                ) {
                                                    Text(
                                                        text = if (aiChatState.isOnlineAvailable) strings.ruhaniAiOnlineBadge else strings.ruhaniAiOfflineBadge,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.primaryAccent,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "${formatDigits(catalog.collections.size, lang)}টি বই, ${formatDigits(catalog.totalItemCount, lang)}টি আমল",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.mutedText,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                            Text(
                                                text = strings.ruhaniAiHeroTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = strings.ruhaniAiHeroSubtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.bodyText,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = strings.ruhaniModeAiChat,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Saved Bookmarks & Personal Notes Quick Shortcut Pill
                        item(key = "bookshelf_saved_notes_card") {
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ruhani_saved_bookmarks_btn"),
                                cornerRadius = 18.dp,
                                borderColor = colors.secondaryAccent.copy(alpha = 0.35f),
                                onClick = { showSavedOnlyView = true },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(11.dp))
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
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "সংরক্ষিত বুকমার্ক ও ব্যক্তিগত নোট"
                                                AppLanguage.URDU -> "محفوظ بُک مارکس اور ذاتی نوٹس"
                                                AppLanguage.ENGLISH -> "Saved Bookmarks & Personal Notes"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "${formatDigits(ruhaniBookmarks.size, lang)}টি বুকমার্ক, ${formatDigits(ruhaniNotes.size, lang)}টি নোট"
                                                AppLanguage.URDU -> "${formatDigits(ruhaniBookmarks.size, lang)} بُک مارک، ${formatDigits(ruhaniNotes.size, lang)} نوٹس"
                                                AppLanguage.ENGLISH -> "${ruhaniBookmarks.size} bookmarks, ${ruhaniNotes.size} notes"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = colors.secondaryAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Monthly 12-Hijri Months Amal & Book Explorer (Compact Expandable Card)
                        item(key = "bookshelf_hijri_12_month_guide") {
                            HijriTwelveMonthGuideCard(
                                selectedMonth = selectedHijriGuideMonth,
                                expanded = showHijriMonthGuide,
                                collections = catalog.collections,
                                lang = lang,
                                onToggleExpand = { showHijriMonthGuide = !showHijriMonthGuide },
                                onSelectMonth = { selectedHijriGuideMonth = it },
                                onOpenMonthShelf = { monthNumber ->
                                    val tabForMonth = when (monthNumber) {
                                        1 -> 2
                                        2 -> 3
                                        3 -> 4
                                        4 -> 5
                                        5 -> 6
                                        6 -> 7
                                        7 -> 8
                                        8 -> 9
                                        9 -> 10
                                        10 -> 11
                                        11 -> 12
                                        12 -> 13
                                        else -> 0
                                    }
                                    val monthGuide = HijriDateAmalEngine.guideForMonth(monthNumber)
                                    val hasDedicatedBooks = catalog.collections.any { c ->
                                        monthGuide.collectionPrefixes.any { p -> p.endsWith("_") && c.id.startsWith(p) }
                                    }
                                    if (hasDedicatedBooks) {
                                        shelfTab = tabForMonth
                                        shelfQuery = ""
                                    } else {
                                        shelfTab = 0
                                        shelfQuery = monthGuide.titleBn
                                    }
                                },
                                onAskAiForMonth = { monthNumber ->
                                    val monthGuide = HijriDateAmalEngine.guideForMonth(monthNumber)
                                    val prompt = when (lang) {
                                        AppLanguage.BANGLA -> "${monthGuide.titleBn} মাসের বিশেষ তারিখ অনুযায়ী আমল, ফযীলত এবং ফজর থেকে এশা পর্যন্ত পূর্ণাঙ্গ রুটিন আমাদের কিতাবগুলো থেকে সাজিয়ে দিন।"
                                        AppLanguage.URDU -> "${monthGuide.titleUr} کے خاص دنوں کے اعمال، فضائل اور فجر تا عشاء مکمل روحانی معمول کتابوں سے ترتیب دیں۔"
                                        AppLanguage.ENGLISH -> "Organize the special dates, virtues, and a Fajr-to-Isha spiritual routine for the month of ${monthGuide.titleEn} from our books."
                                    }
                                    showAiChat = true
                                    onSendAiMessage(prompt)
                                }
                            )
                        }

                        // Section Header: Separate Books + Shelf Search & Filter
                        item(key = "bookshelf_section_header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, start = 2.dp, end = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = strings.ruhaniBookshelfHeading,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.ruhaniBookshelfSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText
                                    )
                                }

                                OutlinedTextField(
                                    value = shelfQuery,
                                    onValueChange = { shelfQuery = it },
                                    placeholder = {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "কিতাবের নাম খুঁজুন (${formatDigits(catalog.collections.size, lang)}টি বই)..."
                                                AppLanguage.URDU -> "کتاب تلاش کریں (${formatDigits(catalog.collections.size, lang)} کتب)..."
                                                AppLanguage.ENGLISH -> "Filter books by title (${catalog.collections.size})..."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Search, contentDescription = null, tint = colors.primaryAccent)
                                    },
                                    trailingIcon = {
                                        if (shelfQuery.isNotEmpty()) {
                                            IconButton(onClick = { shelfQuery = "" }) {
                                                Icon(Icons.Filled.Clear, contentDescription = strings.clearSearchDesc, tint = colors.mutedText)
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.primaryAccent,
                                        unfocusedBorderColor = colors.glassBorder,
                                        focusedContainerColor = colors.glassSurfaceStrong,
                                        unfocusedContainerColor = colors.glassSurface,
                                        focusedTextColor = colors.titleText,
                                        unfocusedTextColor = colors.titleText
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ruhani_bookshelf_filter_input")
                                )

                                val monthlyPrefixes = listOf(
                                    "muharram_",
                                    "safar_",
                                    "rabiul_awwal_",
                                    "rabiul_akhir_",
                                    "jamadi_awwal_",
                                    "jamadi_ukhra_",
                                    "rajab_",
                                    "shaban_",
                                    "ramadan_",
                                    "shawwal_",
                                    "zilqad_",
                                    "zilhajj_"
                                )
                                val muharramCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("muharram_") } }
                                val safarCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("safar_") } }
                                val rabiAwwalCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("rabiul_awwal_") } }
                                val rabiAkhirCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("rabiul_akhir_") } }
                                val jamadiAwwalCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("jamadi_awwal_") } }
                                val jamadiUkhraCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("jamadi_ukhra_") } }
                                val rajabCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("rajab_") } }
                                val shabanCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("shaban_") } }
                                val ramadanCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("ramadan_") } }
                                val shawwalCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("shawwal_") } }
                                val zilqadCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("zilqad_") } }
                                val zilhajjCount = remember(catalog.collections) { catalog.collections.count { it.id.startsWith("zilhajj_") } }
                                val coreCount = remember(catalog.collections) {
                                    catalog.collections.count { col -> monthlyPrefixes.none { col.id.startsWith(it) } }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Triple(0, if (lang == AppLanguage.ENGLISH) "All (${catalog.collections.size})" else "সব কিতাব (${formatDigits(catalog.collections.size, lang)})", colors.primaryAccent),
                                        Triple(1, if (lang == AppLanguage.ENGLISH) "Wazaif & Books ($coreCount)" else "রূহানী ও দোয়া (${formatDigits(coreCount, lang)})", colors.doneAccent),
                                        Triple(10, if (lang == AppLanguage.ENGLISH) "Ramadan ($ramadanCount)" else "রমযান (${formatDigits(ramadanCount, lang)})", colors.primaryAccent),
                                        Triple(2, if (lang == AppLanguage.ENGLISH) "Muharram ($muharramCount)" else "মুহাররম (${formatDigits(muharramCount, lang)})", colors.secondaryAccent),
                                        Triple(3, if (lang == AppLanguage.ENGLISH) "Safar ($safarCount)" else "সফর (${formatDigits(safarCount, lang)})", MaterialTheme.colorScheme.tertiary),
                                        Triple(4, if (lang == AppLanguage.ENGLISH) "Rabiul Awwal ($rabiAwwalCount)" else "রবিউল আউয়াল (${formatDigits(rabiAwwalCount, lang)})", colors.primaryAccent),
                                        Triple(5, if (lang == AppLanguage.ENGLISH) "Rabiul Akhir ($rabiAkhirCount)" else "রবিউস সানী (${formatDigits(rabiAkhirCount, lang)})", colors.doneAccent),
                                        Triple(6, if (lang == AppLanguage.ENGLISH) "Jamadi ul Awwal ($jamadiAwwalCount)" else "জুমাদাল উলা (${formatDigits(jamadiAwwalCount, lang)})", colors.secondaryAccent),
                                        Triple(7, if (lang == AppLanguage.ENGLISH) "Jamadi ul Ukhra ($jamadiUkhraCount)" else "জুমাদাল উখরা (${formatDigits(jamadiUkhraCount, lang)})", MaterialTheme.colorScheme.tertiary),
                                        Triple(8, if (lang == AppLanguage.ENGLISH) "Rajab ($rajabCount)" else "রজব (${formatDigits(rajabCount, lang)})", colors.primaryAccent),
                                        Triple(9, if (lang == AppLanguage.ENGLISH) "Shaban ($shabanCount)" else "শাবান (${formatDigits(shabanCount, lang)})", colors.doneAccent),
                                        Triple(11, if (lang == AppLanguage.ENGLISH) "Shawwal ($shawwalCount)" else "শাওয়াল (${formatDigits(shawwalCount, lang)})", colors.secondaryAccent),
                                        Triple(12, if (lang == AppLanguage.ENGLISH) "Zilqad ($zilqadCount)" else "জিলকদ (${formatDigits(zilqadCount, lang)})", MaterialTheme.colorScheme.tertiary),
                                        Triple(13, if (lang == AppLanguage.ENGLISH) "Zilhajj ($zilhajjCount)" else "জিলহজ (${formatDigits(zilhajjCount, lang)})", colors.primaryAccent)
                                    ).filter { (idx, _, _) ->
                                        when (idx) {
                                            2 -> muharramCount > 0
                                            3 -> safarCount > 0
                                            4 -> rabiAwwalCount > 0
                                            5 -> rabiAkhirCount > 0
                                            6 -> jamadiAwwalCount > 0
                                            7 -> jamadiUkhraCount > 0
                                            8 -> rajabCount > 0
                                            9 -> shabanCount > 0
                                            10 -> ramadanCount > 0
                                            11 -> shawwalCount > 0
                                            12 -> zilqadCount > 0
                                            13 -> zilhajjCount > 0
                                            else -> true
                                        }
                                    }.forEach { (idx, label, tabAccent) ->
                                        val selected = shelfTab == idx
                                        Surface(
                                            onClick = { shelfTab = idx },
                                            shape = CircleShape,
                                            color = if (selected) tabAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f) else colors.glassSurface,
                                            border = BorderStroke(1.dp, if (selected) tabAccent else colors.glassBorder),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("ruhani_shelf_tab_$idx")
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) tabAccent else colors.mutedText,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Individual Book Cards — Every Book Strictly Isolated!
                        val visibleCollections = catalog.collections.filter { col ->
                            val matchesShelf = when (shelfTab) {
                                1 -> listOf(
                                    "muharram_", "safar_", "rabiul_awwal_", "rabiul_akhir_",
                                    "jamadi_awwal_", "jamadi_ukhra_", "rajab_", "shaban_",
                                    "ramadan_", "shawwal_", "zilqad_", "zilhajj_"
                                ).none { col.id.startsWith(it) }
                                2 -> col.id.startsWith("muharram_")
                                3 -> col.id.startsWith("safar_")
                                4 -> col.id.startsWith("rabiul_awwal_")
                                5 -> col.id.startsWith("rabiul_akhir_")
                                6 -> col.id.startsWith("jamadi_awwal_")
                                7 -> col.id.startsWith("jamadi_ukhra_")
                                8 -> col.id.startsWith("rajab_")
                                9 -> col.id.startsWith("shaban_")
                                10 -> col.id.startsWith("ramadan_")
                                11 -> col.id.startsWith("shawwal_")
                                12 -> col.id.startsWith("zilqad_")
                                13 -> col.id.startsWith("zilhajj_")
                                else -> true
                            }
                            val q = shelfQuery.trim()
                            val matchesQuery = q.isEmpty() ||
                                col.title.contains(q, ignoreCase = true) ||
                                col.subtitle.contains(q, ignoreCase = true) ||
                                col.id.contains(q, ignoreCase = true)
                            matchesShelf && matchesQuery
                        }

                        if (visibleCollections.isEmpty()) {
                            item(key = "bookshelf_empty_filter") {
                                EmptyRuhaniSearchCard(strings.noResultsFound)
                            }
                        }

                        itemsIndexed(visibleCollections, key = { _, col -> col.id }) { index, col ->
                            val actualCount = itemCountByBook[col.id] ?: col.count
                            val accent = when (index % 3) {
                                0 -> colors.primaryAccent
                                1 -> colors.doneAccent
                                else -> colors.secondaryAccent
                            }
                            BookShelfCard(
                                index = index + 1,
                                collection = col,
                                actualItemCount = actualCount,
                                accentColor = accent,
                                icon = bookIconFor(col.id),
                                onOpenBook = {
                                    selectedBookId = col.id
                                    bookQuery = ""
                                    selectedCategory = RuhaniCategory.ALL
                                    showDuroodIntro = false
                                    multiSelectMode = false
                                    selectedBatchIds.clear()
                                }
                            )
                        }
                    }
                }
            }
        }

        // Sticky Floating Batch Action Bar when items are selected in Multi-Select Mode
        AnimatedVisibility(
            visible = !showAiChat && multiSelectMode && selectedBatchIds.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .testTag("ruhani_batch_bar"),
                shape = RoundedCornerShape(22.dp),
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.2.dp, colors.primaryAccent.copy(alpha = 0.55f)),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${formatDigits(selectedBatchIds.size, lang)} ${strings.amalsCountSuffix}",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.ruhaniAssignSheetSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            val activeLookup = (bookAllItems + externalSearchItems).associateBy { it.id }
                            val orderedSelected = selectedBatchIds.mapNotNull { id -> activeLookup[id] }
                            if (orderedSelected.isNotEmpty()) {
                                sheetItems = orderedSelected
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = Color.White
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ruhani_batch_assign_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddTask,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.ruhaniAddToWaqtBtn,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Multi-Waqt 1-Click Assignment Sheet (with real duplicate verification)
    sheetItems?.let { activeItems ->
        AssignRuhaniToWaqtSheet(
            items = activeItems,
            profiles = profiles,
            existingCustomAmals = customAmals,
            onConfirmSingle = { item, targets, count ->
                onSyncSingleItemToWaqts(item, targets, count)
            },
            onConfirmBatch = { batch, targets ->
                onAssignBatchToWaqts(batch, targets)
                multiSelectMode = false
                selectedBatchIds.clear()
            },
            onDismiss = { sheetItems = null }
        )
    }

    // Beautiful Shareable Islamic Graphic Card Dialog
    shareCardPayload?.let { payload ->
        IslamicShareCardDialog(
            payload = payload,
            onDismiss = { shareCardPayload = null },
            onShowMessage = onShowMessage,
            onSaveSocialHandle = onSaveSocialHandle
        )
    }

    // Personal Note Editor Dialog
    noteEditingItem?.let { item ->
        var noteDraft by remember(item.id) { mutableStateOf(ruhaniNotes[item.id].orEmpty()) }
        AlertDialog(
            onDismissRequest = { noteEditingItem = null },
            containerColor = colors.glassSurfaceStrong,
            title = {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "ব্যক্তিগত নোট লিখুন"
                        AppLanguage.URDU -> "ذاتی نوٹ لکھیں"
                        AppLanguage.ENGLISH -> "Personal Note"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryAccent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        placeholder = {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "যেমন: ফজরের পর ৭ দিন পড়েছি, আলহামদুলিল্লাহ উপকার হয়েছে..."
                                    AppLanguage.URDU -> "اپنا ذاتی تجربہ یا یادداشت یہاں لکھیں..."
                                    AppLanguage.ENGLISH -> "Add your personal reflection or reminder..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ruhani_note_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveRuhaniNote(item.id, noteDraft)
                        noteEditingItem = null
                        onShowMessage(
                            when (lang) {
                                AppLanguage.BANGLA -> if (noteDraft.isBlank()) "নোট মুছে ফেলা হয়েছে" else "ব্যক্তিগত নোট সংরক্ষিত হয়েছে"
                                AppLanguage.URDU -> if (noteDraft.isBlank()) "نوٹ حذف کر دیا گیا" else "ذاتی نوٹ محفوظ ہو گیا"
                                AppLanguage.ENGLISH -> if (noteDraft.isBlank()) "Note cleared" else "Personal note saved"
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                    modifier = Modifier.testTag("ruhani_note_save_btn")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "সংরক্ষণ"
                            AppLanguage.URDU -> "محفوظ کریں"
                            AppLanguage.ENGLISH -> "Save"
                        },
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!ruhaniNotes[item.id].isNullOrBlank()) {
                        TextButton(
                            onClick = {
                                onSaveRuhaniNote(item.id, "")
                                noteEditingItem = null
                                onShowMessage(
                                    when (lang) {
                                        AppLanguage.BANGLA -> "নোট মুছে ফেলা হয়েছে"
                                        AppLanguage.URDU -> "نوٹ حذف کر دیا گیا"
                                        AppLanguage.ENGLISH -> "Note removed"
                                    }
                                )
                            }
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "মুছুন"
                                    AppLanguage.URDU -> "حذف"
                                    AppLanguage.ENGLISH -> "Delete"
                                },
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    TextButton(onClick = { noteEditingItem = null }) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "বাতিল"
                                AppLanguage.URDU -> "منسوخ"
                                AppLanguage.ENGLISH -> "Cancel"
                            },
                            color = colors.mutedText
                        )
                    }
                }
            }
        )
    }

    // Distraction-Free Focus Reading Mode Overlay
    val focusItem = focusReaderItems.getOrNull(focusReaderIndex)
    if (focusItem != null) {
        RuhaniFocusReaderOverlay(
            item = focusItem,
            itemIndex = focusReaderIndex,
            totalItems = focusReaderItems.size,
            isBookmarked = focusItem.id in ruhaniBookmarks,
            onStepArabicSize = onStepArabicSize,
            onSetBodySize = onSetBodySize,
            onToggleBookmark = { onToggleRuhaniBookmark(focusItem.id) },
            onAddToWaqt = { sheetItems = listOf(focusItem) },
            onPrevious = {
                if (focusReaderIndex > 0) {
                    val prevIdx = focusReaderIndex - 1
                    focusReaderIndex = prevIdx
                    onSaveBookLastRead(focusReaderItems[prevIdx].collectionId, focusReaderItems[prevIdx].id)
                }
            },
            onNext = {
                if (focusReaderIndex < focusReaderItems.lastIndex) {
                    val nextIdx = focusReaderIndex + 1
                    focusReaderIndex = nextIdx
                    onSaveBookLastRead(focusReaderItems[nextIdx].collectionId, focusReaderItems[nextIdx].id)
                }
            },
            onShowMessage = onShowMessage,
            onClose = {
                focusReaderItems = emptyList()
                focusReaderIndex = -1
            }
        )
    }
}

@Composable
private fun BookShelfCard(
    index: Int,
    collection: RuhaniCollectionMeta,
    actualItemCount: Int,
    accentColor: Color,
    icon: ImageVector,
    onOpenBook: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ruhani_book_card_${collection.id}"),
        cornerRadius = 20.dp,
        strongSurface = true,
        borderColor = accentColor.copy(alpha = 0.34f),
        onClick = onOpenBook,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = collection.title,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                    ) {
                        Text(
                            text = "${formatDigits(index, lang)}. ${formatDigits(actualItemCount, lang)} ${strings.amalsCountSuffix}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (collection.subtitle.isNotBlank()) {
                    Text(
                        text = collection.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = strings.ruhaniOpenBookLabel,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun EmptyRuhaniSearchCard(message: String) {
    val colors = LocalLiquidGlassColors.current
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = colors.mutedText,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.titleSmall,
                color = colors.titleText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RuhaniIlajCard(
    item: RuhaniIlajItem,
    assignedWaqtCount: Int,
    isBookmarked: Boolean = false,
    personalNote: String = "",
    multiSelectMode: Boolean,
    isSelectedInBatch: Boolean,
    onToggleBatchSelect: () -> Unit,
    onAddToWaqt: () -> Unit,
    onOpenCounter: () -> Unit,
    onOpenFocusMode: () -> Unit = {},
    onOpenQuranReference: (QuranReference) -> Unit,
    onToggleBookmark: () -> Unit = {},
    onOpenNoteEditor: () -> Unit = {},
    onStartChilla: () -> Unit = {},
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language

    val borderCol = when {
        isSelectedInBatch -> colors.primaryAccent
        assignedWaqtCount > 0 -> colors.doneAccent.copy(alpha = 0.50f)
        else -> colors.glassBorder.copy(alpha = 0.80f)
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ruhani_card_${item.id}"),
        cornerRadius = 18.dp,
        borderColor = borderCol,
        borderWidth = if (isSelectedInBatch) 1.5.dp else 1.dp,
        onClick = if (multiSelectMode) onToggleBatchSelect else null,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isPrimaryCol = item.collectionId == "asma_wazaif" ||
                    item.collectionId == "namaz_ahkam" ||
                    item.collectionId == "quran_hadith_duas"
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            (if (isPrimaryCol) colors.primaryAccent else colors.secondaryAccent)
                                .copy(alpha = if (colors.isDark) 0.20f else 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = formatDigits(item.serial, lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isPrimaryCol) colors.primaryAccent else colors.secondaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val (badgeLabel, badgeColor) = remember(item.collectionId, item.source, lang) {
                            val srcLower = item.source.lowercase()
                            when {
                                item.collectionId == "panj_surah" || srcLower.contains("সূরা") || srcLower.contains("কুরআন") || srcLower.contains("quran") ->
                                    (if (lang == AppLanguage.ENGLISH) "Quran" else "কুরআন") to colors.doneAccent
                                item.collectionId == "quran_hadith_duas" || srcLower.contains("হাদিস") || srcLower.contains("হাদীস") || srcLower.contains("বুখারি") || srcLower.contains("মুসলিম") ->
                                    (if (lang == AppLanguage.ENGLISH) "Hadith" else "সহীহ হাদীস") to colors.primaryAccent
                                item.collectionId == "namaz_ahkam" ->
                                    (if (lang == AppLanguage.ENGLISH) "Hanafi Fiqh" else "হানাফী ফিকহ") to colors.secondaryAccent
                                else ->
                                    (if (lang == AppLanguage.ENGLISH) "Verified" else "রূহানী আমল") to colors.primaryAccent
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = badgeColor.copy(alpha = if (colors.isDark) 0.18f else 0.11f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = badgeColor,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = badgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = item.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (item.countTarget > 1) {
                            Surface(
                                shape = CircleShape,
                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.10f)
                            ) {
                                Text(
                                    text = "${formatDigits(item.countTarget, lang)} বার",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                if (multiSelectMode) {
                    Icon(
                        imageVector = if (isSelectedInBatch) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isSelectedInBatch) colors.primaryAccent else colors.mutedText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            if (item.arabic.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.arabicSurface,
                    border = BorderStroke(0.75.dp, colors.glassBorder.copy(alpha = 0.65f))
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = item.arabic,
                            fontFamily = fonts.arabic,
                            fontSize = (settings.arabicFontSizeSp - 2f).coerceIn(20f, 32f).sp,
                            lineHeight = ((settings.arabicFontSizeSp - 2f).coerceIn(20f, 32f) * 1.55f).sp,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            IslamicRichText(
                text = item.body,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = settings.bodyFontSizeSp.sp,
                    lineHeight = (settings.bodyFontSizeSp * 1.52f).sp
                ),
                color = colors.bodyText
            )

            val quranRefs = remember(item.id) {
                QuranReferenceExtractor.extractReferences("${item.title}\n${item.body}")
            }
            if (quranRefs.isNotEmpty() && !multiSelectMode) {
                QuranDeepLinkRow(
                    references = quranRefs,
                    onOpenQuranReference = onOpenQuranReference
                )
            }

            if (personalNote.isNotBlank() && !multiSelectMode) {
                Surface(
                    onClick = onOpenNoteEditor,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                    border = BorderStroke(0.85.dp, colors.secondaryAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = null,
                            tint = colors.secondaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = personalNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.titleText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (!multiSelectMode) {
                var showMoreMenu by remember(item.id) { mutableStateOf(false) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (item.isActionableAmal) {
                            val isAssigned = assignedWaqtCount > 0
                            val waqtBtnColor = if (isAssigned) colors.doneAccent else colors.primaryAccent
                            Surface(
                                onClick = onAddToWaqt,
                                shape = CircleShape,
                                color = waqtBtnColor.copy(alpha = if (colors.isDark) 0.20f else 0.11f),
                                border = BorderStroke(1.dp, waqtBtnColor.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ruhani_add_waqt_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAssigned) Icons.Filled.CheckCircle else Icons.Filled.AddTask,
                                        contentDescription = null,
                                        tint = waqtBtnColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isAssigned) {
                                            "${strings.ruhaniAddedBadgePrefix} (${formatDigits(assignedWaqtCount, lang)})"
                                        } else {
                                            strings.ruhaniAddToWaqtBtn
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = waqtBtnColor,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        } else {
                            Surface(
                                onClick = onOpenFocusMode,
                                shape = CircleShape,
                                color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                                border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.36f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ruhani_focus_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Fullscreen,
                                        contentDescription = "Focus Reading Mode",
                                        tint = colors.secondaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "ফোকাস পঠন"
                                            AppLanguage.URDU -> "فوکس مطالعہ"
                                            AppLanguage.ENGLISH -> "Focus Read"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.secondaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        if (item.countTarget > 1) {
                            Surface(
                                onClick = onOpenCounter,
                                shape = CircleShape,
                                color = colors.glassSurface,
                                border = BorderStroke(1.dp, colors.glassBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ruhani_counter_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TouchApp,
                                        contentDescription = strings.counterBtn,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.counterBtn,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ruhani_bookmark_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isBookmarked) colors.secondaryAccent else colors.mutedText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ruhani_share_card_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = strings.shareBtnLabel,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showMoreMenu = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("ruhani_more_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = "More actions",
                                    tint = colors.mutedText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showMoreMenu,
                                onDismissRequest = { showMoreMenu = false }
                            ) {
                                if (item.isActionableAmal) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "ফোকাস পঠন"
                                                    AppLanguage.URDU -> "فوکس مطالعہ"
                                                    AppLanguage.ENGLISH -> "Focus Reading"
                                                }
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Fullscreen, contentDescription = null)
                                        },
                                        onClick = {
                                            showMoreMenu = false
                                            onOpenFocusMode()
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (lang) {
                                                AppLanguage.BANGLA -> "ব্যক্তিগত নোট"
                                                AppLanguage.URDU -> "ذاتی نوٹ"
                                                AppLanguage.ENGLISH -> "Personal Note"
                                            }
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Filled.EditNote, contentDescription = null)
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        onOpenNoteEditor()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.copyBtnLabel) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null)
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        onCopy()
                                    }
                                )
                                if (item.isActionableAmal) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "৪০ দিনের চিল্লা শুরু"
                                                    AppLanguage.URDU -> "۴۰ دن کا چلہ"
                                                    AppLanguage.ENGLISH -> "Start 40-Day Chilla"
                                                }
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Flag, contentDescription = null)
                                        },
                                        onClick = {
                                            showMoreMenu = false
                                            onStartChilla()
                                        }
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

@Composable
private fun HijriTwelveMonthGuideCard(
    selectedMonth: Int,
    expanded: Boolean,
    collections: List<RuhaniCollectionMeta>,
    lang: AppLanguage,
    onToggleExpand: () -> Unit,
    onSelectMonth: (Int) -> Unit,
    onOpenMonthShelf: (Int) -> Unit,
    onAskAiForMonth: (Int) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val activeGuide = remember(selectedMonth) { HijriDateAmalEngine.guideForMonth(selectedMonth) }
    val matchingBookCount = remember(collections, activeGuide) {
        collections.count { c ->
            activeGuide.collectionPrefixes.any { p -> p.endsWith("_") && c.id.startsWith(p) }
        }
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_12_month_guide_card"),
        cornerRadius = 20.dp,
        borderColor = colors.secondaryAccent.copy(alpha = 0.42f),
        onClick = onToggleExpand,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = colors.secondaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "হিজরি ১২ মাসের আমল ও কিতাব গাইড"
                            AppLanguage.URDU -> "ہجری ۱۲ مہینوں کے اعمال و کتب گائیڈ"
                            AppLanguage.ENGLISH -> "12 Hijri Months Amal & Books Guide"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "${activeGuide.titleBn}: বিশেষ তারিখ, কিতাব ও রুটিন"
                            AppLanguage.URDU -> "${activeGuide.titleUr}: خاص ایام، کتب اور معمول"
                            AppLanguage.ENGLISH -> "${activeGuide.titleEn}: special dates & monthly books"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = colors.secondaryAccent
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        for (m in 1..12) {
                            val g = HijriDateAmalEngine.guideForMonth(m)
                            val active = m == selectedMonth
                            val label = when (lang) {
                                AppLanguage.BANGLA -> "${formatDigits(m, lang)}. ${g.titleBn}"
                                AppLanguage.URDU -> "${formatDigits(m, lang)}. ${g.titleUr}"
                                AppLanguage.ENGLISH -> "$m. ${g.titleEn}"
                            }
                            Surface(
                                onClick = { onSelectMonth(m) },
                                shape = CircleShape,
                                color = if (active) colors.secondaryAccent else colors.glassSurface,
                                border = BorderStroke(1.dp, if (active) colors.secondaryAccent else colors.glassBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("hijri_guide_month_$m")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else colors.titleText,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(0.9.dp, colors.glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> activeGuide.noteBn
                                    AppLanguage.URDU -> activeGuide.noteUr
                                    AppLanguage.ENGLISH -> activeGuide.noteEn
                                },
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                color = colors.bodyText
                            )
                            if (activeGuide.specialDaysBn.isNotEmpty()) {
                                activeGuide.specialDaysBn.entries.sortedBy { it.key }.forEach { (_, desc) ->
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.labelMedium.copy(lineHeight = 19.sp),
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (matchingBookCount > 0) {
                            Surface(
                                onClick = { onOpenMonthShelf(selectedMonth) },
                                shape = CircleShape,
                                color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                                border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.50f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hijri_guide_open_books_$selectedMonth")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = colors.secondaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "${formatDigits(matchingBookCount, lang)}টি বই দেখুন"
                                            AppLanguage.URDU -> "${formatDigits(matchingBookCount, lang)} کتب دیکھیں"
                                            AppLanguage.ENGLISH -> "View $matchingBookCount Books"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.secondaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { onAskAiForMonth(selectedMonth) },
                            shape = CircleShape,
                            color = colors.primaryAccent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("hijri_guide_ask_ai_$selectedMonth")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "AI রুটিন ও আমল"
                                        AppLanguage.URDU -> "AI معمول و اعمال"
                                        AppLanguage.ENGLISH -> "AI Routine & Amals"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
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

private fun formatRuhaniShareText(item: RuhaniIlajItem): String = buildString {
    append(item.title)
    if (item.arabic.isNotBlank()) {
        append("\n")
        append(item.arabic)
    }
    append("\n\n")
    append(item.body)
    if (item.source.isNotBlank()) {
        append("\n\nসূত্র: ")
        append(item.source)
    }
}

@Composable
private fun RuhaniFocusReaderOverlay(
    item: RuhaniIlajItem,
    itemIndex: Int,
    totalItems: Int,
    isBookmarked: Boolean,
    onStepArabicSize: (Float) -> Unit,
    onSetBodySize: (Float) -> Unit,
    onToggleBookmark: () -> Unit,
    onAddToWaqt: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language
    val context = LocalContext.current

    var sepiaTheme by remember { mutableStateOf(!colors.isDark) }
    val playingAudioId by ArabicAudioPlayer.playingId.collectAsStateWithLifecycle()
    val audioKey = "focus_${item.id}"
    val isPlaying = playingAudioId == audioKey

    DisposableEffect(Unit) {
        onDispose { ArabicAudioPlayer.stop() }
    }

    val bgColor = if (sepiaTheme) Color(0xFFFBF5E9) else Color(0xFF0A1424)
    val surfaceColor = if (sepiaTheme) Color(0xFFF3E9D4) else Color(0xFF132238)
    val textColor = if (sepiaTheme) Color(0xFF2D2115) else Color(0xFFF1F5F9)
    val mutedColor = if (sepiaTheme) Color(0xFF6B5338) else Color(0xFF94A3B8)
    val accentColor = if (sepiaTheme) Color(0xFF0F766E) else colors.primaryAccent

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ruhani_focus_reader_overlay"),
        color = bgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar: Close, Index badge, Font steppers, Sepia/Night toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("focus_reader_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close Focus Reader",
                        tint = textColor
                    )
                }

                Text(
                    text = "${formatDigits(itemIndex + 1, lang)} / ${formatDigits(totalItems, lang)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onStepArabicSize(-2f)
                            onSetBodySize((settings.bodyFontSizeSp - 1.5f).coerceIn(13f, 26f))
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("focus_reader_font_dec")
                    ) {
                        Text("A-", color = textColor, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = {
                            onStepArabicSize(2f)
                            onSetBodySize((settings.bodyFontSizeSp + 1.5f).coerceIn(13f, 26f))
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("focus_reader_font_inc")
                    ) {
                        Text("A+", color = textColor, fontWeight = FontWeight.ExtraBold)
                    }
                    IconButton(
                        onClick = { sepiaTheme = !sepiaTheme },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("focus_reader_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (sepiaTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = "Toggle Reading Theme",
                            tint = accentColor
                        )
                    }
                }
            }

            // Scrollable Focus Reading Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 32.sp),
                    color = textColor,
                    fontWeight = FontWeight.ExtraBold
                )

                if (item.source.isNotBlank()) {
                    Text(
                        text = item.source,
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (item.arabic.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = surfaceColor,
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = item.arabic,
                                fontFamily = fonts.arabic,
                                fontSize = (settings.arabicFontSizeSp + 4f).coerceIn(24f, 40f).sp,
                                lineHeight = ((settings.arabicFontSizeSp + 4f).coerceIn(24f, 40f) * 1.65f).sp,
                                color = textColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 16.dp)
                            )
                        }
                    }
                }

                val bodySp = (settings.bodyFontSizeSp + 2f).coerceIn(16f, 28f)
                IslamicRichText(
                    text = item.body,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = bodySp.sp,
                        lineHeight = (bodySp * 1.68f).sp
                    ),
                    color = textColor
                )

                Spacer(modifier = Modifier.size(12.dp))
            }

            // Bottom Focus Controls: Prev / Listen / Bookmark / Add to Waqt / Next
            Surface(
                color = surfaceColor,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onPrevious,
                        enabled = itemIndex > 0,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("focus_reader_prev_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "Previous",
                            tint = if (itemIndex > 0) textColor else mutedColor.copy(alpha = 0.35f)
                        )
                    }

                    Surface(
                        onClick = {
                            val spoken = buildString {
                                append(item.title)
                                if (item.arabic.isNotBlank()) append(". ").append(item.arabic)
                                if (item.body.isNotBlank()) append(". ").append(item.body)
                            }
                            ArabicAudioPlayer.toggleSpeakMultilingual(
                                context = context,
                                id = audioKey,
                                rawText = spoken,
                                appLanguage = lang,
                                onError = onShowMessage
                            )
                        },
                        shape = CircleShape,
                        color = if (isPlaying) colors.secondaryAccent else accentColor,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("focus_reader_audio_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> if (isPlaying) "থামান" else "শুনুন"
                                    AppLanguage.URDU -> if (isPlaying) "روکیں" else "سنیں"
                                    AppLanguage.ENGLISH -> if (isPlaying) "Stop" else "Listen"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("focus_reader_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) colors.secondaryAccent else mutedColor
                        )
                    }

                    if (item.isActionableAmal) {
                        IconButton(
                            onClick = onAddToWaqt,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("focus_reader_add_waqt_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddTask,
                                contentDescription = "Add to Waqt",
                                tint = accentColor
                            )
                        }
                    }

                    IconButton(
                        onClick = onNext,
                        enabled = itemIndex < totalItems - 1,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("focus_reader_next_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Next",
                            tint = if (itemIndex < totalItems - 1) textColor else mutedColor.copy(alpha = 0.35f)
                        )
                    }
                }
            }
        }
    }
}
