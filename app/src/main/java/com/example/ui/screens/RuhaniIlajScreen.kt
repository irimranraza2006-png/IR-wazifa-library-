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
import androidx.compose.material.icons.automirrored.filled.List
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
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ViewAgenda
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
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.runtime.derivedStateOf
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
import kotlinx.coroutines.launch
import com.example.data.local.CustomAmalEntity
import com.example.data.model.ProfileData
import com.example.data.model.QuranReference
import com.example.data.model.QuranReferenceExtractor
import com.example.data.model.RuhaniAiChatUiState
import com.example.data.model.RuhaniAiResponseStyle
import com.example.data.model.RuhaniAiScope
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.AppLanguage
import com.example.data.repository.ChapterTranslationResult
import com.example.i18n.formatDigits
import com.example.ui.components.AssignRuhaniToWaqtSheet
import com.example.ui.components.BatchOfflineDownloadBanner
import com.example.ui.components.BatchOfflineDownloadDialog
import com.example.ui.components.BatchOfflineDownloadState
import com.example.ui.components.IslamicRichText
import com.example.ui.components.IslamicShareCardDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranDeepLinkRow
import com.example.ui.components.ShareCardPayload
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.contrastOnAccent
import com.example.util.HijriDateAmalEngine
import com.example.util.HijriDateHelper

private fun quickChipsForBook(collectionId: String?, lang: AppLanguage): List<Pair<String, String>> = when (collectionId) {
    "namaz_ahkam" -> listOf(
        Triple("অযু", "وضو", "Wudu") to "অযু",
        Triple("গোসল", "غسل", "Ghusl") to "গোসল",
        Triple("তায়াম্মুম", "تیمم", "Tayammum") to "তায়াম্মুম",
        Triple("আযান", "اذان", "Adhan") to "আযান",
        Triple("কলেমা", "کلمہ", "Kalima") to "কলেমা",
        Triple("নামায", "نماز", "Salah") to "নামায",
        Triple("মুসাফির", "مسافر", "Traveler") to "মুসাফির",
        Triple("কাযা", "قضا", "Qaza") to "কাযা",
        Triple("জানাযা", "جنازہ", "Janazah") to "জানাযা",
        Triple("জুমা", "جمعہ", "Jumu'ah") to "জুমা",
        Triple("ঈদ", "عید", "Eid") to "ঈদ",
        Triple("ইছালে সাওয়াব", "ایصالِ ثواب", "Isal-e-Sawab") to "ইছালে সাওয়াব"
    )
    "quran_hadith_duas" -> listOf(
        Triple("কুরআনের দোয়া", "قرآنی دعا", "Quranic Dua") to "কুরআনের দোয়া",
        Triple("হাদীসের দোয়া", "حدیث کی دعا", "Hadith Dua") to "হাদীসের দোয়া",
        Triple("ক্ষমা", "مغفرت", "Forgiveness") to "ক্ষমা",
        Triple("রিজিক", "رزق", "Rizq") to "রিজিক",
        Triple("দুশ্চিন্তা", "پریشانی", "Anxiety") to "দুশ্চিন্তা",
        Triple("সুস্থতা", "شفا", "Healing") to "সুস্থতা",
        Triple("জ্ঞান", "علم", "Knowledge") to "জ্ঞান",
        Triple("পিতা-মাতা", "والدین", "Parents") to "পিতা-মাতা",
        Triple("ঈমান", "ایمان", "Iman") to "ঈমান",
        Triple("জান্নাত", "جنت", "Jannah") to "জান্নাত"
    )
    "asma_wazaif" -> listOf(
        Triple("রিজিক", "رزق", "Rizq") to "রিজিক",
        Triple("দুশ্চিন্তা", "پریشانی", "Worry") to "দুশ্চিন্তা",
        Triple("সুস্থতা", "شفا", "Healing") to "সুস্থতা",
        Triple("শত্রু", "دشمن", "Enemies") to "শত্রু",
        Triple("স্মরণশক্তি", "حافظہ", "Memory") to "স্মরণশক্তি",
        Triple("সন্তান", "اولاد", "Children") to "সন্তান",
        Triple("ঘুম", "نیند", "Sleep") to "ঘুম",
        Triple("ঋণ", "قرض", "Debt") to "ঋণ"
    )
    "panj_surah" -> listOf(
        Triple("বিসমিল্লাহ", "بسم اللہ", "Bismillah") to "বিসমিল্লাহ",
        Triple("দরূদ", "درود", "Durood") to "দরূদ",
        Triple("মাথা ব্যথা", "سر درد", "Headache") to "মাথা ব্যথা",
        Triple("জ্বর", "بخار", "Fever") to "জ্বর",
        Triple("রিজিক", "رزق", "Rizq") to "রিজিক",
        Triple("বদনযর", "نظرِ بد", "Evil Eye") to "বদনযর",
        Triple("যাদু", "جادو", "Magic") to "যাদু",
        Triple("নফল", "نفل", "Nafl") to "নফল",
        Triple("রোযা", "روزہ", "Fasting") to "রোযা",
        Triple("ইছালে সাওয়াব", "ایصالِ ثواب", "Isal-e-Sawab") to "ইছালে সাওয়াব"
    )
    else -> listOf(
        Triple("মাথা ব্যথা", "سر درد", "Headache") to "মাথা ব্যথা",
        Triple("জ্বর", "بخار", "Fever") to "জ্বর",
        Triple("ঘুম", "نیند", "Sleep") to "ঘুম",
        Triple("বদনযর", "نظرِ بد", "Evil Eye") to "বদনযর",
        Triple("যাদু", "جادو", "Magic") to "যাদু",
        Triple("ঋণ", "قرض", "Debt") to "ঋণ",
        Triple("রিজিক", "رزق", "Rizq") to "রিজিক",
        Triple("স্মরণশক্তি", "حافظہ", "Memory") to "স্মরণশক্তি",
        Triple("দাঁত", "دانت", "Tooth") to "দাঁত",
        Triple("কিডনী", "گردہ", "Kidney") to "কিডনী",
        Triple("ব্লাড প্রেসার", "بلڈ پریشر", "Blood Pressure") to "ব্লাড প্রেসার",
        Triple("সর্দি", "زکام", "Cold") to "সর্দি",
        Triple("পেটে ব্যথা", "پیٹ درد", "Stomach") to "পেটে ব্যথা",
        Triple("চুল", "بال", "Hair") to "চুল"
    )
}.map { (labels, query) ->
    val display = when (lang) {
        AppLanguage.BANGLA -> labels.first
        AppLanguage.URDU -> labels.second
        AppLanguage.ENGLISH -> labels.third
    }
    display to query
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

private enum class LibraryQuickGuide {
    TAHARAH_KITAB,
    ASMAUL_HUSNA,
    ESSENTIAL_GUIDES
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
    scopedAiChatState: RuhaniAiChatUiState = RuhaniAiChatUiState(),
    onOpenScopedAi: (RuhaniAiScope) -> Unit = {},
    onSendScopedAiMessage: (String, RuhaniAiScope) -> Unit = { _, _ -> },
    onStopScopedAiGeneration: (String) -> Unit = {},
    onRetryScopedAiMessage: (RuhaniAiScope) -> Unit = {},
    onClearScopedAiChat: (String) -> Unit = {},
    onSelectScopedAiResponseStyle: (RuhaniAiResponseStyle) -> Unit = {},
    onToggleStrictSourceLock: (Boolean) -> Unit = {},
    onLoadBookItems: suspend (String) -> List<RuhaniIlajItem> = { emptyList() },
    onSearchItems: suspend (String) -> List<RuhaniIlajItem> = { emptyList() },
    onLoadItemsByIds: suspend (List<String>) -> List<RuhaniIlajItem> = { emptyList() },
    onTranslateBookChapter: (suspend (String, RuhaniIlajItem, AppLanguage) -> ChapterTranslationResult)? = null,
    onSyncOnline: () -> Unit,
    onSyncSingleItemToWaqts: (RuhaniIlajItem, List<Pair<String, String>>, Int, Boolean) -> Unit,
    onAssignBatchToWaqts: (List<RuhaniIlajItem>, List<Pair<String, String>>, Boolean) -> Unit,
    onToggleRuhaniBookmark: (String) -> Unit = {},
    onSaveRuhaniNote: (String, String) -> Unit = { _, _ -> },
    onSaveBookLastRead: (String, String) -> Unit = { _, _ -> },
    onStepArabicSize: (Float) -> Unit = {},
    onSetBodySize: (Float) -> Unit = {},
    onStartChillaFromItem: (RuhaniIlajItem) -> Unit = {},
    onAddToPersonalDua: (RuhaniIlajItem) -> Unit = {},
    onOpenQuickCounter: (RuhaniIlajItem) -> Unit,
    onOpenQuranReference: (QuranReference) -> Unit = {},
    onSaveSocialHandle: (String) -> Unit = {},
    onShowMessage: (String) -> Unit,
    onFullScreenReaderChanged: (Boolean) -> Unit = {},
    onEmbeddedRootChanged: (Boolean) -> Unit = {},
    initialSectorKey: String? = null,
    onInitialSectorConsumed: () -> Unit = {},
    initialBookId: String? = null,
    initialTargetSerial: Int? = null,
    onInitialBookTargetConsumed: () -> Unit = {},
    onOpenNamazAhkam: () -> Unit = {},
    onOpenUserProfile: () -> Unit = {},
    batchDownloadState: BatchOfflineDownloadState = BatchOfflineDownloadState(),
    onStartBatchDownload: (Set<AppLanguage>, Boolean) -> Unit = { _, _ -> },
    onEnqueueBatchDownload: (Set<AppLanguage>) -> Unit = {},
    onPauseBatchDownload: () -> Unit = {},
    onResumeBatchDownload: () -> Unit = {},
    onCancelBatchDownload: () -> Unit = {},
    onToggleBatchWifiOnly: (Boolean) -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val bookLang = settings.libraryLanguage
    val context = LocalContext.current

    var showAiChat by remember(initialAiChatMode) { mutableStateOf(initialAiChatMode) }
    var activeAiScope by remember { mutableStateOf<RuhaniAiScope?>(null) }
    var activeLibraryGuide by remember { mutableStateOf<LibraryQuickGuide?>(null) }
    var selectedSector by remember { mutableStateOf<LibrarySector?>(null) }
    var baharIndexBookId by remember { mutableStateOf<String?>(null) }
    var baharIndexQuery by remember { mutableStateOf("") }
    var cameFromBaharIndex by remember { mutableStateOf(false) }
    var showBaharComingSoon by remember { mutableStateOf(false) }
    var baharComingSoonVolume by remember { mutableStateOf<Int?>(null) }
    var selectedMonthNumber by remember { mutableStateOf<Int?>(null) }
    var cameFromMonthNumber by remember { mutableStateOf<Int?>(null) }
    var isShelfSearchExpanded by remember { mutableStateOf(false) }
    var showSavedOnlyView by remember { mutableStateOf(false) }
    var bookBookmarksOnly by remember { mutableStateOf(false) }
    // null = Separate Bookshelf Hub (no mixing of books); non-null = strict isolated book reader
    var selectedBookId by remember { mutableStateOf<String?>(null) }
    var directExternalBookLaunch by remember { mutableStateOf(!isEmbeddedTab && !initialBookId.isNullOrBlank()) }
    var directExternalSearchLaunch by remember { mutableStateOf(!isEmbeddedTab && initialQuery.isNotBlank()) }
    // When launched with an explicit search query from global Search / Quiz / Urs, allow viewing that query directly
    var externalSearchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var bookQuery by remember { mutableStateOf("") }
    var debouncedBookQuery by remember { mutableStateOf("") }
    LaunchedEffect(bookQuery) {
        val next = bookQuery.trim()
        if (next.isEmpty()) {
            debouncedBookQuery = ""
        } else {
            kotlinx.coroutines.delay(180L)
            debouncedBookQuery = next
        }
    }
    var shelfQuery by remember { mutableStateOf("") }
    var shelfCategoryFilter by remember { mutableStateOf("all") } // all 12 catalog categories
    var showTopicFilters by remember { mutableStateOf(false) }
    var selectedMagazineBrand by remember { mutableStateOf(MagazineBrandFilter.ALL) }
    var selectedSeerahSubGroup by remember { mutableStateOf(SeerahSubGroup.ALL) }
    val shelfListState = rememberLazyListState()
    val currentHijriMonth = remember(settings) { HijriDateHelper.fromSettings(settings).month }
    var selectedCategory by remember { mutableStateOf(RuhaniCategory.ALL) }
    var showDuroodIntro by remember { mutableStateOf(false) }
    var showBatchDownloadDialog by remember { mutableStateOf(false) }

    val languageVisibleCollections = remember(catalog.collections, bookLang) {
        filterCollectionsForLanguage(catalog.collections, bookLang)
    }

    LaunchedEffect(initialSectorKey) {
        if (!initialSectorKey.isNullOrBlank()) {
            val target = LibrarySector.fromKey(initialSectorKey)
            val baharEmpty = target == LibrarySector.BAHAR_E_SHARIAT &&
                !catalog.isLoading &&
                booksForSector(target, catalog.collections).isEmpty()
            if (baharEmpty) {
                showBaharComingSoon = true
            } else if (target != null) {
                selectedSector = target
                activeLibraryGuide = null
                selectedMonthNumber = null
                selectedBookId = null
                showAiChat = false
                activeAiScope = null
                showSavedOnlyView = false
            }
            onInitialSectorConsumed()
        }
    }
    var showBookSearchBar by remember { mutableStateOf(false) }
    var isBaharSearchExpanded by remember { mutableStateOf(false) }
    var showBookFontControls by remember { mutableStateOf(false) }
    var isBookPdfMode by remember { mutableStateOf(false) }
    var showBookTocDialog by remember { mutableStateOf(false) }
    var forceAmalCardMode by remember { mutableStateOf(false) }
    var pendingTargetSerial by remember { mutableStateOf<Int?>(null) }

    // Multi-select batch assignment state
    var multiSelectMode by remember { mutableStateOf(false) }
    val selectedBatchIds = remember { mutableStateListOf<String>() }

    // Active dialogs/sheets & Distraction-Free Focus Reader state
    var sheetItems by remember { mutableStateOf<List<RuhaniIlajItem>?>(null) }
    var shareCardPayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var noteEditingItem by remember { mutableStateOf<RuhaniIlajItem?>(null) }
    var reportTargetItem by remember { mutableStateOf<RuhaniIlajItem?>(null) }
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

    val scopedRecommendedIds = remember(scopedAiChatState.messages) {
        scopedAiChatState.messages.flatMap { it.recommendedItemIds }.distinct()
    }
    val scopedChatItemById by produceState<Map<String, RuhaniIlajItem>>(
        initialValue = emptyMap(),
        key1 = scopedRecommendedIds
    ) {
        value = if (scopedRecommendedIds.isEmpty()) emptyMap()
        else onLoadItemsByIds(scopedRecommendedIds).associateBy { it.id }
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

    fun openBook(
        colId: String,
        fromMonth: Int? = null,
        fromBaharIndex: Boolean = false,
        respectExactEdition: Boolean = false
    ) {
        val resolvedId = if (respectExactEdition) colId
        else resolveCollectionIdForLanguage(catalog.collections, colId, bookLang)
        cameFromMonthNumber = fromMonth
        cameFromBaharIndex = fromBaharIndex
        selectedBookId = resolvedId
        bookQuery = ""
        showBookSearchBar = false
        showBookFontControls = false
        selectedCategory = RuhaniCategory.ALL
        bookBookmarksOnly = false
        showDuroodIntro = false
        forceAmalCardMode = isAmalCollectionId(resolvedId)
        isBookPdfMode = !isAmalCollectionId(resolvedId)
        multiSelectMode = false
        selectedBatchIds.clear()
    }

    fun openBaharIndex(colId: String, respectExactEdition: Boolean = false) {
        baharIndexBookId = if (respectExactEdition) colId
        else resolveCollectionIdForLanguage(catalog.collections, colId, bookLang)
        baharIndexQuery = ""
        isBaharSearchExpanded = false
        selectedBookId = null
        showAiChat = false
        activeAiScope = null
        showSavedOnlyView = false
    }

    LaunchedEffect(initialBookId, initialTargetSerial) {
        val targetId = initialBookId
        if (!targetId.isNullOrBlank()) {
            selectedSector = null
            baharIndexBookId = null
            selectedMonthNumber = null
            showAiChat = false
            activeAiScope = null
            showSavedOnlyView = false
            externalSearchQuery = ""
            pendingTargetSerial = initialTargetSerial
            if (!isEmbeddedTab) directExternalBookLaunch = true
            openBook(targetId)
            onInitialBookTargetConsumed()
        }
    }

    fun exitOpenedBook() {
        if (directExternalBookLaunch && !isEmbeddedTab) {
            directExternalBookLaunch = false
            selectedBookId = null
            onClose()
            return
        }
        selectedBookId = null
        bookQuery = ""
        showBookSearchBar = false
        showBookFontControls = false
        selectedCategory = RuhaniCategory.ALL
        bookBookmarksOnly = false
        showDuroodIntro = false
        forceAmalCardMode = false
        multiSelectMode = false
        selectedBatchIds.clear()
        if (cameFromBaharIndex) {
            cameFromBaharIndex = false
        } else {
            baharIndexBookId = null
            isBaharSearchExpanded = false
        }
        if (cameFromMonthNumber != null) {
            selectedMonthNumber = cameFromMonthNumber
            cameFromMonthNumber = null
        }
    }

    fun openScopedAi(scope: RuhaniAiScope) {
        onOpenScopedAi(scope)
        activeAiScope = scope
        multiSelectMode = false
        selectedBatchIds.clear()
    }

    val isInScopedAi = activeAiScope != null
    val isInQuickGuide = !isInScopedAi && !showAiChat && !showSavedOnlyView && activeLibraryGuide != null
    val isInIsolatedBook = !isInScopedAi && !isInQuickGuide && !showAiChat && !showSavedOnlyView && selectedBookId != null
    val isInBaharIndex = !isInScopedAi && !isInQuickGuide && !showAiChat && !showSavedOnlyView && !isInIsolatedBook && baharIndexBookId != null
    val isReadingFullScreenBook = isInIsolatedBook && selectedBookMeta != null &&
        (!isAmalCollectionId(selectedBookId!!) || !forceAmalCardMode)
    val isInMonthDetail = !isInScopedAi && !isInQuickGuide && !showAiChat && !showSavedOnlyView && selectedBookId == null && baharIndexBookId == null && selectedMonthNumber != null
    val isInExternalSearch = !isInScopedAi && !isInQuickGuide && !showAiChat && !showSavedOnlyView && selectedBookId == null && baharIndexBookId == null && selectedMonthNumber == null && externalSearchQuery.isNotBlank()

    LaunchedEffect(isReadingFullScreenBook) {
        onFullScreenReaderChanged(isReadingFullScreenBook)
    }
    DisposableEffect(Unit) {
        onDispose { onFullScreenReaderChanged(false) }
    }

    val isAtEmbeddedRoot = isEmbeddedTab &&
        !isInScopedAi &&
        !isInQuickGuide &&
        !showAiChat &&
        !multiSelectMode &&
        !showSavedOnlyView &&
        !isInIsolatedBook &&
        !isInBaharIndex &&
        !isInMonthDetail &&
        selectedSector == null &&
        shelfCategoryFilter == "all" &&
        !isInExternalSearch &&
        !isShelfSearchExpanded

    LaunchedEffect(isAtEmbeddedRoot) {
        onEmbeddedRootChanged(isAtEmbeddedRoot)
    }
    DisposableEffect(Unit) {
        onDispose { onEmbeddedRootChanged(true) }
    }

    BackHandler(enabled = !isAtEmbeddedRoot) {
        when {
            isInScopedAi -> activeAiScope = null
            isInQuickGuide -> activeLibraryGuide = null
            multiSelectMode -> {
                multiSelectMode = false
                selectedBatchIds.clear()
            }
            showSavedOnlyView -> showSavedOnlyView = false
            isInIsolatedBook -> exitOpenedBook()
            isInBaharIndex -> {
                baharIndexBookId = null
                baharIndexQuery = ""
                isBaharSearchExpanded = false
            }
            isInMonthDetail -> selectedMonthNumber = null
            selectedSector != null -> selectedSector = null
            shelfCategoryFilter != "all" -> shelfCategoryFilter = "all"
            isInExternalSearch -> {
                if (directExternalSearchLaunch && !isEmbeddedTab) {
                    directExternalSearchLaunch = false
                    externalSearchQuery = ""
                    onClose()
                } else {
                    externalSearchQuery = ""
                }
            }
            isShelfSearchExpanded -> {
                isShelfSearchExpanded = false
                shelfQuery = ""
            }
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

    // On-demand Room load for ONLY the currently opened book (re-queries once background indexing completes)
    val bookAllItems by produceState<List<RuhaniIlajItem>>(
        initialValue = emptyList(),
        key1 = selectedBookId,
        key2 = catalog.version,
        key3 = catalog.totalItemCount to catalog.isLoading
    ) {
        val id = selectedBookId
        value = if (id == null) emptyList() else onLoadBookItems(id).sortedBy { it.serial }
    }
    val bookAvailableCategories = remember(bookAllItems) {
        bookAllItems.map { it.category }.distinct()
    }
    val filteredBookItems = remember(bookAllItems, debouncedBookQuery, selectedCategory, bookBookmarksOnly, ruhaniBookmarks, ruhaniNotes) {
        bookAllItems.filter { item ->
            val matchCat = selectedCategory == RuhaniCategory.ALL || item.category == selectedCategory
            val matchSaved = !bookBookmarksOnly || (item.id in ruhaniBookmarks || item.id in ruhaniNotes)
            matchCat && matchSaved && item.matchesQuery(debouncedBookQuery)
        }
    }

    // FTS4 search when jumped directly from Search tab with a prefilled query
    val externalSearchItems by produceState<List<RuhaniIlajItem>>(
        initialValue = emptyList(),
        key1 = externalSearchQuery,
        key2 = catalog.version,
        key3 = catalog.totalItemCount to catalog.isLoading
    ) {
        val q = externalSearchQuery.trim()
        value = if (q.isEmpty()) emptyList() else onSearchItems(q)
    }

    val baharItems by produceState<List<RuhaniIlajItem>>(
        initialValue = emptyList(),
        key1 = baharIndexBookId,
        key2 = catalog.version
    ) {
        val activeBaharId = baharIndexBookId
        value = if (activeBaharId == null) emptyList() else onLoadBookItems(activeBaharId).sortedBy { it.serial }
    }
    val baharLastReadItem = remember(baharIndexBookId, baharItems, bookLastReadMap) {
        val lastId = baharIndexBookId?.let { bookLastReadMap[it] }
        if (lastId.isNullOrBlank()) null else baharItems.firstOrNull { it.id == lastId }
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
            if (!showAiChat && !isInScopedAi && !isReadingFullScreenBook) {
            // Clean Minimal Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (!isAtEmbeddedRoot) {
                    IconButton(
                        onClick = {
                            when {
                                isInQuickGuide -> activeLibraryGuide = null
                                multiSelectMode -> {
                                    multiSelectMode = false
                                    selectedBatchIds.clear()
                                }
                                showSavedOnlyView -> showSavedOnlyView = false
                                isInIsolatedBook -> exitOpenedBook()
                                isInBaharIndex -> {
                                    baharIndexBookId = null
                                    baharIndexQuery = ""
                                    isBaharSearchExpanded = false
                                }
                                isInMonthDetail -> selectedMonthNumber = null
                                selectedSector != null -> selectedSector = null
                                isInExternalSearch -> externalSearchQuery = ""
                                isShelfSearchExpanded -> {
                                    isShelfSearchExpanded = false
                                    shelfQuery = ""
                                }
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

                val baharIndexMeta = remember(catalog.collections, baharIndexBookId) {
                    baharIndexBookId?.let { id -> catalog.collections.firstOrNull { it.id == id } }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isInQuickGuide -> when (activeLibraryGuide) {
                                LibraryQuickGuide.TAHARAH_KITAB -> when (lang) {
                                    AppLanguage.BANGLA -> "পাক ও নাপাকের কিতাব"
                                    AppLanguage.URDU -> "کتاب الطہارت و نجاست"
                                    AppLanguage.ENGLISH -> "Book of Purity (Taharah)"
                                }
                                LibraryQuickGuide.ASMAUL_HUSNA -> when (lang) {
                                    AppLanguage.BANGLA -> "আল্লাহর ৯৯টি নাম"
                                    AppLanguage.URDU -> "اسماء الحسنیٰ (۹۹ نام)"
                                    AppLanguage.ENGLISH -> "99 Names of Allah"
                                }
                                LibraryQuickGuide.ESSENTIAL_GUIDES -> when (lang) {
                                    AppLanguage.BANGLA -> "জরুরি দ্বীনি গাইড"
                                    AppLanguage.URDU -> "ضروری دینی گائیڈ"
                                    AppLanguage.ENGLISH -> "Essential Islamic Guides"
                                }
                                null -> "লাইব্রেরি"
                            }
                            showSavedOnlyView -> when (lang) {
                                AppLanguage.BANGLA -> "বুকমার্ক ও নোট"
                                AppLanguage.URDU -> "بُک مارکس اور نوٹس"
                                AppLanguage.ENGLISH -> "Bookmarks & Notes"
                            }
                            selectedBookMeta != null -> cleanBookDisplayTitle(selectedBookMeta)
                            baharIndexMeta != null -> cleanBookDisplayTitle(baharIndexMeta)
                            selectedMonthNumber != null -> shortMonthLabelFor(selectedMonthNumber!!, lang)
                            else -> when (lang) {
                                AppLanguage.BANGLA -> "লাইব্রেরি"
                                AppLanguage.URDU -> "لائبریری"
                                AppLanguage.ENGLISH -> "Library"
                            }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            isInQuickGuide -> when (activeLibraryGuide) {
                                LibraryQuickGuide.TAHARAH_KITAB -> "হানাফী তাহারাত, কাপড়-শরীর পাক ও তায়াম্মুম"
                                LibraryQuickGuide.ASMAUL_HUSNA -> "অর্থ, ফযীলত ও দৈনন্দিন আমল"
                                LibraryQuickGuide.ESSENTIAL_GUIDES -> "৬ কলেমা, নামায, জুমুআহ, জানাযা ও সফর"
                                null -> ""
                            }
                            showSavedOnlyView ->
                                "${formatDigits(savedItems.size, lang)} ${strings.amalsCountSuffix}"
                            selectedBookMeta != null ->
                                "${formatDigits(filteredBookItems.size, lang)} / ${formatDigits(bookAllItems.size, lang)} ${strings.amalsCountSuffix}"
                            baharIndexMeta != null -> when (lang) {
                                AppLanguage.BANGLA -> "সূচিপত্র (বাবভিত্তিক) • ${formatDigits(baharIndexMeta.count, lang)}টি বাব"
                                AppLanguage.URDU -> "فہرستِ ابواب • ${formatDigits(baharIndexMeta.count, lang)} ابواب"
                                AppLanguage.ENGLISH -> "Chapter Index • ${baharIndexMeta.count} chapters"
                            }
                            selectedMonthNumber != null -> {
                                val mCount = dedicatedBooksForMonth(selectedMonthNumber!!, languageVisibleCollections).size
                                when (lang) {
                                    AppLanguage.BANGLA -> "${arabicMonthNameFor(selectedMonthNumber!!)} • ${formatDigits(mCount, lang)}টি বই"
                                    AppLanguage.URDU -> "${arabicMonthNameFor(selectedMonthNumber!!)} • ${formatDigits(mCount, lang)} کتب"
                                    AppLanguage.ENGLISH -> "${arabicMonthNameFor(selectedMonthNumber!!)} • $mCount books"
                                }
                            }
                            isInExternalSearch ->
                                "${formatDigits(externalSearchItems.size, lang)} ${strings.amalsCountSuffix}"
                            else -> when (lang) {
                                AppLanguage.BANGLA -> "১২ মাস • ${formatDigits(languageVisibleCollections.size, lang)}টি কিতাব"
                                AppLanguage.URDU -> "۱۲ ماہ • ${formatDigits(languageVisibleCollections.size, lang)} کتب"
                                AppLanguage.ENGLISH -> "12 Months • ${languageVisibleCollections.size} Books"
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (showAiChat) {
                    if (aiChatState.messages.isNotEmpty()) {
                        IconButton(
                            onClick = onClearAiChat,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ruhani_ai_new_chat_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = strings.ruhaniAiNewChatDesc,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else if (isInIsolatedBook && selectedBookMeta != null) {
                    IconButton(
                        onClick = {
                            showBookSearchBar = !showBookSearchBar
                            if (!showBookSearchBar) bookQuery = ""
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("book_search_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (showBookSearchBar) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = strings.ruhaniBookSearchPlaceholder,
                            tint = if (showBookSearchBar || bookQuery.isNotEmpty()) colors.primaryAccent else colors.titleText,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = { openScopedAi(buildBookAiScope(selectedBookMeta, lang)) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("book_scoped_ai_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = when (lang) {
                                AppLanguage.BANGLA -> "এই বই নিয়ে এআই চ্যাট"
                                AppLanguage.URDU -> "اس کتاب کے بارے میں AI"
                                AppLanguage.ENGLISH -> "Book AI"
                            },
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            multiSelectMode = !multiSelectMode
                            if (!multiSelectMode) selectedBatchIds.clear()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ruhani_multi_select_toggle")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (multiSelectMode) colors.primaryAccent
                                    else Color.Transparent
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Checklist,
                                contentDescription = if (multiSelectMode) strings.ruhaniMultiSelectDoneBtn else strings.ruhaniMultiSelectBtn,
                                tint = if (multiSelectMode) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                } else if (isInExternalSearch) {
                    IconButton(
                        onClick = {
                            multiSelectMode = !multiSelectMode
                            if (!multiSelectMode) selectedBatchIds.clear()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ruhani_multi_select_toggle")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (multiSelectMode) colors.primaryAccent
                                    else Color.Transparent
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Checklist,
                                contentDescription = if (multiSelectMode) strings.ruhaniMultiSelectDoneBtn else strings.ruhaniMultiSelectBtn,
                                tint = if (multiSelectMode) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                } else if (isInBaharIndex && baharIndexBookId != null) {
                    val activeBaharId = baharIndexBookId!!
                    IconButton(
                        onClick = {
                            isBaharSearchExpanded = !isBaharSearchExpanded
                            if (!isBaharSearchExpanded) baharIndexQuery = ""
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bahar_index_search_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isBaharSearchExpanded) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = when (lang) {
                                AppLanguage.BANGLA -> "বাব খুঁজুন"
                                AppLanguage.URDU -> "باب تلاش کریں"
                                AppLanguage.ENGLISH -> "Search chapters"
                            },
                            tint = if (isBaharSearchExpanded || baharIndexQuery.isNotEmpty()) colors.primaryAccent else colors.titleText,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    if (baharIndexMeta != null) {
                        IconButton(
                            onClick = { openScopedAi(buildBookAiScope(baharIndexMeta, lang)) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bahar_scoped_ai_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = when (lang) {
                                    AppLanguage.BANGLA -> "এই বই নিয়ে এআই চ্যাট"
                                    AppLanguage.URDU -> "اس کتاب کے بارے میں AI"
                                    AppLanguage.ENGLISH -> "Book AI"
                                },
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            pendingTargetSerial = null
                            openBook(activeBaharId, fromMonth = null, fromBaharIndex = true, respectExactEdition = true)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bahar_index_read_start_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = when (lang) {
                                AppLanguage.BANGLA -> "শুরু থেকে পড়ুন"
                                AppLanguage.URDU -> "شروع سے پڑھیں"
                                AppLanguage.ENGLISH -> "Read from Start"
                            },
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    if (baharLastReadItem != null) {
                        IconButton(
                            onClick = {
                                pendingTargetSerial = baharLastReadItem.serial
                                openBook(activeBaharId, fromMonth = null, fromBaharIndex = true, respectExactEdition = true)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bahar_index_resume_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = when (lang) {
                                    AppLanguage.BANGLA -> "পড়া চালিয়ে যান"
                                    AppLanguage.URDU -> "جاری رکھیں"
                                    AppLanguage.ENGLISH -> "Resume"
                                },
                                tint = colors.doneAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else {
                    // Clean minimal icon actions: Search, Bookmarks, Sync
                    if (!isInMonthDetail && !showSavedOnlyView) {
                        IconButton(
                            onClick = {
                                isShelfSearchExpanded = !isShelfSearchExpanded
                                if (!isShelfSearchExpanded) shelfQuery = ""
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("library_search_toggle_btn")
                        ) {
                            Icon(
                                imageVector = if (isShelfSearchExpanded) Icons.Filled.Close else Icons.Filled.Search,
                                contentDescription = strings.ruhaniBookshelfHeading,
                                tint = if (isShelfSearchExpanded) colors.primaryAccent else colors.titleText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (!showSavedOnlyView) {
                        IconButton(
                            onClick = { showSavedOnlyView = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ruhani_saved_bookmarks_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (ruhaniBookmarks.isNotEmpty() || ruhaniNotes.isNotEmpty()) {
                                        Icons.Filled.Bookmark
                                    } else {
                                        Icons.Filled.BookmarkBorder
                                    },
                                    contentDescription = "Bookmarks & Notes",
                                    tint = if (ruhaniBookmarks.isNotEmpty() || ruhaniNotes.isNotEmpty()) {
                                        colors.secondaryAccent
                                    } else {
                                        colors.titleText
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                                val savedTotal = ruhaniBookmarks.size + ruhaniNotes.size
                                if (savedTotal > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.secondaryAccent,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(start = 10.dp)
                                    ) {
                                        Text(
                                            text = if (savedTotal > 99) "99+" else formatDigits(savedTotal, lang),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 10.sp),
                                            color = colors.secondaryAccent.contrastOnAccent(),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!isInMonthDetail && !showSavedOnlyView && !isInBaharIndex && !isInQuickGuide) {
                        IconButton(
                            onClick = { showBatchDownloadDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("library_batch_offline_download_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = when (lang) {
                                    AppLanguage.BANGLA -> "সব বই ও অনুবাদ অফলাইনে ডাউনলোড"
                                    AppLanguage.URDU -> "تمام کتب اور تراجم آف لائن ڈاؤن لوڈ"
                                    AppLanguage.ENGLISH -> "Batch offline download"
                                },
                                tint = if (batchDownloadState.isActiveOrPaused) colors.doneAccent else colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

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

            // Sleek collapsible inline book search bar (Library Home only)
            AnimatedVisibility(
                visible = isShelfSearchExpanded && !isInIsolatedBook && !isInMonthDetail && !showSavedOnlyView && !isInExternalSearch,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                OutlinedTextField(
                    value = shelfQuery,
                    onValueChange = { shelfQuery = it },
                    placeholder = {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "কিতাবের নাম খুঁজুন (${formatDigits(catalog.collections.size, lang)}টি বই)..."
                                AppLanguage.URDU -> "کتاب تلاش کریں (${formatDigits(catalog.collections.size, lang)} کتب)..."
                                AppLanguage.ENGLISH -> "Search books (${catalog.collections.size})..."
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
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("ruhani_bookshelf_filter_input")
                )
            }
            }

            when {
                // 0. FOCUSED SCOPED AI CHAT (Strictly isolated to a single Month or single Book)
                activeAiScope != null -> {
                    val scope = activeAiScope!!
                    RuhaniAiChatPane(
                        chatState = scopedAiChatState,
                        itemById = scopedChatItemById,
                        assignedCountByItemId = assignedCountByItemId,
                        totalLibraryCount = catalog.totalItemCount,
                        totalBooksCount = scope.allowedCollectionIds.size.coerceAtLeast(1),
                        showLibrarySwitch = false,
                        hideDrawerAndLibrary = true,
                        scopeTitle = scope.title,
                        scopeSubtitle = scope.subtitle,
                        customStarterPrompts = scope.starterPrompts,
                        onBack = { activeAiScope = null },
                        onSendMessage = { msg -> onSendScopedAiMessage(msg, scope) },
                        onSendImageMessage = { _, _ ->
                            onShowMessage(
                                when (lang) {
                                    AppLanguage.BANGLA -> "ছবি বিশ্লেষণের জন্য মূল এআই চ্যাট ব্যবহার করুন।"
                                    AppLanguage.URDU -> "تصویر کے لیے مرکزی AI چیٹ استعمال کریں۔"
                                    AppLanguage.ENGLISH -> "Use Global AI chat for photo analysis."
                                }
                            )
                        },
                        onStopGenerating = { onStopScopedAiGeneration(scope.key) },
                        onRetryLast = { onRetryScopedAiMessage(scope) },
                        onSelectResponseStyle = onSelectScopedAiResponseStyle,
                        onStartNewChat = { onClearScopedAiChat(scope.key) },
                        onQuickAddToSpecificWaqt = onQuickAddAiItemToWaqt,
                        onApplyBatchRoutine = onApplyAiBatchRoutine,
                        onAddToWaqt = { item -> sheetItems = listOf(item) },
                        onOpenCounter = onOpenQuickCounter,
                        onOpenBookItem = { item ->
                            activeAiScope = null
                            pendingTargetSerial = item.serial
                            openBook(item.collectionId, fromMonth = selectedMonthNumber)
                        },
                        catalogCollections = catalog.collections,
                        onOpenBookBySource = { colId, serial ->
                            activeAiScope = null
                            pendingTargetSerial = serial
                            openBook(colId, fromMonth = selectedMonthNumber)
                        },
                        onOpenQuranReference = onOpenQuranReference,
                        onToggleStrictSourceLock = onToggleStrictSourceLock,
                        onShowMessage = onShowMessage,
                        bottomNavClearance = if (isEmbeddedTab) 86.dp else 0.dp,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 1. GLOBAL AI CHAT MODE (Searches ALL books together with verified answers)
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
                            pendingTargetSerial = item.serial
                            openBook(item.collectionId)
                        },
                        catalogCollections = catalog.collections,
                        onOpenBookBySource = { colId, serial ->
                            showAiChat = false
                            showSavedOnlyView = false
                            externalSearchQuery = ""
                            pendingTargetSerial = serial
                            openBook(colId)
                        },
                        onOpenQuranReference = onOpenQuranReference,
                        onToggleStrictSourceLock = onToggleStrictSourceLock,
                        onShowMessage = onShowMessage,
                        bottomNavClearance = if (isEmbeddedTab) 86.dp else 0.dp,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 1.5 QUICK REFERENCE BOOKS (Pak-Napaki Kitab, 99 Names of Allah, Essential Deeni Guide)
                isInQuickGuide -> {
                    when (activeLibraryGuide) {
                        LibraryQuickGuide.TAHARAH_KITAB -> TaharahKitabView(
                            onShowMessage = onShowMessage,
                            modifier = Modifier.weight(1f)
                        )
                        LibraryQuickGuide.ASMAUL_HUSNA -> Box(modifier = Modifier.weight(1f)) {
                            AsmaulHusnaSubView(onShowMessage = onShowMessage)
                        }
                        LibraryQuickGuide.ESSENTIAL_GUIDES -> Box(modifier = Modifier.weight(1f)) {
                            EssentialGuidesSubView(onShowMessage = onShowMessage)
                        }
                        null -> Unit
                    }
                }

                // 2A. FULL-SCREEN DISTRACTION-FREE BOOK READER (Default for all real books; vertical scroll + selectable text!)
                isReadingFullScreenBook && selectedBookMeta != null -> {
                    val activeBookId = selectedBookId!!
                    val siblingEditions = remember(catalog.collections, activeBookId) {
                        siblingEditionsForBook(catalog.collections, activeBookId)
                    }
                    androidx.compose.runtime.key(activeBookId) {
                        FullScreenBookReader(
                            collection = selectedBookMeta,
                            chapters = bookAllItems,
                            isLoadingChapters = catalog.isLoading && bookAllItems.isEmpty(),
                            lastReadItemId = bookLastReadMap[activeBookId],
                            bookmarkedIds = ruhaniBookmarks,
                            lang = lang,
                            preferredBookLang = bookLang,
                            availableEditions = siblingEditions,
                            onSelectEdition = { targetId, targetSerial ->
                                pendingTargetSerial = targetSerial
                                openBook(
                                    colId = targetId,
                                    fromMonth = cameFromMonthNumber,
                                    fromBaharIndex = cameFromBaharIndex,
                                    respectExactEdition = true
                                )
                            },
                            onSetBodySize = onSetBodySize,
                            onToggleBookmark = { itemId ->
                                onSaveBookLastRead(activeBookId, itemId)
                                onToggleRuhaniBookmark(itemId)
                            },
                            onSaveLastRead = { itemId ->
                                onSaveBookLastRead(activeBookId, itemId)
                            },
                            onOpenBookAi = { activeChapter ->
                                openScopedAi(
                                    buildBookAiScope(
                                        book = selectedBookMeta,
                                        lang = lang,
                                        activeItemId = activeChapter?.id,
                                        activeChapterTitle = activeChapter?.title
                                    )
                                )
                            },
                            onTranslateChapter = onTranslateBookChapter,
                            onShowMessage = onShowMessage,
                            onBack = { exitOpenedBook() },
                            onSwitchToAmalCards = if (isAmalCollectionId(activeBookId)) {
                                {
                                    forceAmalCardMode = true
                                    isBookPdfMode = false
                                }
                            } else null,
                            initialTargetSerial = pendingTargetSerial,
                            onTargetSerialConsumed = { pendingTargetSerial = null },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2B. ISOLATED AMAL/WAZAIF COLLECTION VIEW (for dua/wazifa books with Waqt + Counter tools)
                selectedBookId != null && selectedBookMeta != null -> {
                    val activeBookId = selectedBookId!!
                    val activeBookChips = remember(activeBookId, lang) { quickChipsForBook(activeBookId, lang) }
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
                    val showSearchRow = showBookSearchBar || bookQuery.isNotEmpty()
                    val hasChipsRow = activeBookChips.isNotEmpty() || bookAvailableCategories.size > 1
                    val headerCount = 1 + // book_compact_toolbar
                        (if (showSearchRow) 1 else 0) +
                        (if (showBookFontControls) 1 else 0) +
                        (if (hasChipsRow) 1 else 0) +
                        (if (hasIntroCard && showDuroodIntro) 1 else 0)

                    LazyColumn(
                        state = bookListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = if (multiSelectMode && selectedBatchIds.isNotEmpty()) 112.dp else 136.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(if (isBookPdfMode) 4.dp else 10.dp)
                    ) {
                        // Single sleek icon-only micro-toolbar row
                        item(key = "book_compact_toolbar") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.glassSurfaceStrong,
                                border = BorderStroke(0.75.dp, colors.glassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("book_compact_toolbar")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (isBookPdfMode) {
                                                forceAmalCardMode = true
                                                isBookPdfMode = false
                                            } else {
                                                forceAmalCardMode = false
                                                isBookPdfMode = true
                                            }
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("book_mode_toggle_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (isBookPdfMode) Icons.Filled.ViewAgenda else Icons.Filled.MenuBook,
                                            contentDescription = if (isBookPdfMode) "Card view" else "Book view",
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    if (filteredBookItems.size > 1) {
                                        IconButton(
                                            onClick = { showBookTocDialog = true },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("book_toc_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.List,
                                                contentDescription = when (lang) {
                                                    AppLanguage.BANGLA -> "সূচিপত্র"
                                                    AppLanguage.URDU -> "فہرست"
                                                    AppLanguage.ENGLISH -> "Contents"
                                                },
                                                tint = colors.titleText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    if (savedResumeIdx >= 0) {
                                        IconButton(
                                            onClick = {
                                                coroutineScope.launch {
                                                    bookListState.animateScrollToItem(headerCount + savedResumeIdx)
                                                }
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("book_resume_last_read_banner")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PlayArrow,
                                                contentDescription = when (lang) {
                                                    AppLanguage.BANGLA -> "শেষ পঠিত অংশ থেকে পড়ুন"
                                                    AppLanguage.URDU -> "آخری پڑھا ہوا حصہ"
                                                    AppLanguage.ENGLISH -> "Resume last read"
                                                },
                                                tint = colors.doneAccent,
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { bookBookmarksOnly = !bookBookmarksOnly },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("book_bookmarks_filter_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (bookBookmarksOnly) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = when (lang) {
                                                AppLanguage.BANGLA -> "সংরক্ষিত বুকমার্ক"
                                                AppLanguage.URDU -> "محفوظ بُک مارکس"
                                                AppLanguage.ENGLISH -> "Saved items"
                                            },
                                            tint = if (bookBookmarksOnly) colors.secondaryAccent else colors.titleText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { showBookFontControls = !showBookFontControls },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("book_font_toggle_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FormatSize,
                                            contentDescription = "Text Size",
                                            tint = if (showBookFontControls) colors.primaryAccent else colors.titleText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    if (hasIntroCard) {
                                        IconButton(
                                            onClick = { showDuroodIntro = !showDuroodIntro },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("book_intro_toggle_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Info,
                                                contentDescription = strings.ruhaniDuroodPearlsTitle,
                                                tint = if (showDuroodIntro) colors.secondaryAccent else colors.mutedText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.weight(1f))

                                    Text(
                                        text = formatDigits(filteredBookItems.size, lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(end = 10.dp)
                                    )
                                }
                            }
                        }

                        // Collapsible Book Search Bar (opened from Top Bar search icon)
                        if (showSearchRow) {
                            item(key = "book_search_bar") {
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
                                        .testTag("ruhani_search_input")
                                )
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

                        // Single unified scrollable chip row (Categories + Quick topics)
                        if (hasChipsRow) {
                            item(key = "book_combined_chips") {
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
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (bookAvailableCategories.size > 1) {
                                        val cats = listOf(RuhaniCategory.ALL to strings.ruhaniAllTab) +
                                            bookAvailableCategories.mapNotNull { c ->
                                                allCategoryLabels[c]?.let { label -> c to label }
                                            }
                                        cats.forEach { (cat, label) ->
                                            val active = selectedCategory == cat
                                            Surface(
                                                onClick = { selectedCategory = cat },
                                                shape = CircleShape,
                                                color = if (active) colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.26f else 0.16f) else colors.glassSurface,
                                                border = BorderStroke(
                                                    0.85.dp,
                                                    if (active) colors.secondaryAccent.copy(alpha = 0.65f) else colors.glassBorder
                                                ),
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (active) colors.secondaryAccent else colors.mutedText,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    activeBookChips.forEach { (chipLabel, chipQuery) ->
                                        val isSelected = bookQuery.trim().equals(chipQuery, ignoreCase = true)
                                        Surface(
                                            onClick = { bookQuery = if (isSelected) "" else chipQuery },
                                            shape = CircleShape,
                                            color = if (isSelected) {
                                                colors.primaryAccent
                                            } else {
                                                colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f)
                                            },
                                            border = BorderStroke(
                                                0.85.dp,
                                                if (isSelected) colors.primaryAccent else colors.primaryAccent.copy(alpha = 0.24f)
                                            ),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                text = chipLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) colors.primaryAccent.contrastOnAccent() else colors.primaryAccent,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Book Intro & Hadith Pearls (shown only when Info icon is tapped)
                        if (hasIntroCard && showDuroodIntro) {
                            item(key = "book_intro_card") {
                                LiquidGlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 16.dp,
                                    borderColor = colors.secondaryAccent.copy(alpha = 0.28f),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        if (filteredBookItems.isEmpty()) {
                            item(key = "book_empty_state") {
                                EmptyRuhaniSearchCard(strings.noResultsFound)
                            }
                        }

                        itemsIndexed(
                            items = filteredBookItems,
                            key = { _, it -> it.id },
                            contentType = { _, _ -> if (isBookPdfMode) "book_pdf_entry" else "book_card_entry" }
                        ) { idx, item ->
                            val assignedCount = assignedCountByItemId[item.id] ?: 0
                            val isSelectedInBatch = item.id in selectedBatchIds

                            if (isBookPdfMode) {
                                PdfStyleBookEntry(
                                    serialNumber = item.serial.takeIf { it > 0 } ?: (idx + 1),
                                    title = item.title,
                                    arabic = item.arabic,
                                    body = item.body,
                                    isBookmarked = item.id in ruhaniBookmarks,
                                    bodyFontSizeSp = settings.bodyFontSizeSp,
                                    arabicFontSizeSp = settings.arabicFontSizeSp,
                                    arabicLineHeightMultiplier = settings.arabicLineHeightMultiplier,
                                    lang = lang,
                                    onToggleBookmark = {
                                        onSaveBookLastRead(item.collectionId, item.id)
                                        onToggleRuhaniBookmark(item.id)
                                    }
                                )
                            } else {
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
                                    onAddToDuaBoard = { onAddToPersonalDua(item) },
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
                                    },
                                    onReportIssue = { reportTargetItem = item }
                                )
                            }
                        }
                    }

                    if (showBookTocDialog) {
                        BookTableOfContentsDialog(
                            bookTitle = selectedBookMeta.title,
                            items = filteredBookItems,
                            lang = lang,
                            onJumpToIndex = { targetIdx ->
                                coroutineScope.launch {
                                    bookListState.animateScrollToItem(headerCount + targetIdx)
                                }
                            },
                            onDismiss = { showBookTocDialog = false }
                        )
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
                        itemsIndexed(
                            items = savedItems,
                            key = { _, it -> "saved_${it.id}" },
                            contentType = { _, _ -> "saved_item" }
                        ) { idx, item ->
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
                                onAddToDuaBoard = { onAddToPersonalDua(item) },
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
                                },
                                onReportIssue = { reportTargetItem = item }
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

                        itemsIndexed(
                            items = externalSearchItems,
                            key = { _, it -> it.id },
                            contentType = { _, _ -> "ext_search_item" }
                        ) { idx, item ->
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
                                onOpenInBook = {
                                    externalSearchQuery = ""
                                    pendingTargetSerial = item.serial
                                    openBook(item.collectionId)
                                },
                                onOpenQuranReference = onOpenQuranReference,
                                onToggleBookmark = { onToggleRuhaniBookmark(item.id) },
                                onOpenNoteEditor = { noteEditingItem = item },
                                onStartChilla = { onStartChillaFromItem(item) },
                                onAddToDuaBoard = { onAddToPersonalDua(item) },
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
                                },
                                onReportIssue = { reportTargetItem = item }
                            )
                        }
                    }
                }

                // 3.5 BAHAR-E-SHARIAT BAB / CHAPTER INDEX SCREEN (before opening FullScreenBookReader)
                baharIndexBookId != null && selectedBookId == null -> {
                    val activeBaharId = baharIndexBookId!!
                    var debouncedBaharIndexQuery by remember { mutableStateOf("") }
                    LaunchedEffect(baharIndexQuery) {
                        val next = baharIndexQuery.trim()
                        if (next.isEmpty()) {
                            debouncedBaharIndexQuery = ""
                        } else {
                            kotlinx.coroutines.delay(180L)
                            debouncedBaharIndexQuery = next
                        }
                    }
                    val filteredBaharChapters = remember(baharItems, debouncedBaharIndexQuery) {
                        val q = debouncedBaharIndexQuery
                        if (q.isEmpty()) baharItems
                        else baharItems.filter {
                            it.title.contains(q, ignoreCase = true) ||
                                it.body.contains(q, ignoreCase = true) ||
                                it.serial.toString().contains(q)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("bahar_bab_index_list"),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 124.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isBaharSearchExpanded || baharIndexQuery.isNotEmpty()) {
                            item(key = "bahar_index_search_row") {
                                OutlinedTextField(
                                    value = baharIndexQuery,
                                    onValueChange = { baharIndexQuery = it },
                                    placeholder = {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "বাব বা মাসআলার বিষয় খুঁজুন..."
                                                AppLanguage.URDU -> "باب یا مسئلہ تلاش کریں..."
                                                AppLanguage.ENGLISH -> "Search chapters or topics..."
                                            },
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = colors.primaryAccent) },
                                    trailingIcon = {
                                        if (baharIndexQuery.isNotEmpty()) {
                                            IconButton(onClick = { baharIndexQuery = "" }) {
                                                Icon(Icons.Filled.Clear, contentDescription = strings.clearSearchDesc)
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bahar_index_search_input")
                                )
                            }
                        }

                        if (filteredBaharChapters.isEmpty()) {
                            item(key = "bahar_index_empty") {
                                EmptyRuhaniSearchCard(strings.noResultsFound)
                            }
                        } else {
                            itemsIndexed(
                                items = filteredBaharChapters,
                                key = { _, it -> "bahar_idx_${it.id}" },
                                contentType = { _, _ -> "bahar_idx" }
                            ) { idx, chItem ->
                                val num = chItem.serial.takeIf { it > 0 } ?: (idx + 1)
                                Surface(
                                    onClick = {
                                        pendingTargetSerial = chItem.serial
                                        openBook(activeBaharId, fromMonth = null, fromBaharIndex = true, respectExactEdition = true)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(0.9.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bahar_bab_row_$num")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = colors.primaryAccent.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = formatDigits(num, lang),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.primaryAccent,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = chItem.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val preview = chItem.body.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty().trim()
                                            if (preview.isNotBlank()) {
                                                Text(
                                                    text = preview,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.mutedText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = colors.primaryAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. MONTH DETAIL VIEW: Clean serial 2-column book grid for ONLY the opened Hijri month + Scoped Month AI
                selectedMonthNumber != null -> {
                    val activeMonth = selectedMonthNumber!!
                    val monthBooks = remember(activeMonth, languageVisibleCollections) {
                        dedicatedBooksForMonth(activeMonth, languageVisibleCollections)
                    }
                    val refBooks = remember(activeMonth, languageVisibleCollections) {
                        referenceBooksForMonth(activeMonth, languageVisibleCollections)
                    }
                    val monthRows = remember(monthBooks) { monthBooks.chunked(2) }
                    val refRows = remember(refBooks) { refBooks.chunked(2) }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("library_month_detail_list"),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "month_detail_header") {
                            MonthDetailHeaderCard(
                                month = activeMonth,
                                dedicatedBookCount = monthBooks.size,
                                refBookCount = refBooks.size,
                                lang = lang,
                                onAskMonthAi = {
                                    openScopedAi(buildMonthAiScope(activeMonth, catalog.collections, lang))
                                }
                            )
                        }

                        if (monthBooks.isNotEmpty()) {
                            item(key = "month_books_section_header") {
                                LibrarySectionHeader(
                                    title = when (lang) {
                                        AppLanguage.BANGLA -> "এই মাসের কিতাবসমূহ (সিরিয়াল অনুযায়ী)"
                                        AppLanguage.URDU -> "اس مہینے کی کتب (ترتیب وار)"
                                        AppLanguage.ENGLISH -> "Books for this month"
                                    },
                                    countBadge = when (lang) {
                                        AppLanguage.BANGLA -> "${formatDigits(monthBooks.size, lang)}টি বই"
                                        AppLanguage.URDU -> "${formatDigits(monthBooks.size, lang)} کتب"
                                        AppLanguage.ENGLISH -> "${monthBooks.size} books"
                                    }
                                )
                            }

                            itemsIndexed(
                                items = monthRows,
                                key = { rowIdx, _ -> "month_row_$rowIdx" },
                                contentType = { _, _ -> "month_row" }
                            ) { rowIdx, rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { col ->
                                        PortraitBookCoverCard(
                                            collection = col,
                                            itemCount = itemCountByBook[col.id] ?: col.count,
                                            lang = lang,
                                            onOpenBook = { openBook(col.id, fromMonth = activeMonth) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowItems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            item(key = "month_empty_books_notice") {
                                EmptyMonthGuidePlaceholder(
                                    monthTitle = shortMonthLabelFor(activeMonth, lang),
                                    lang = lang
                                )
                            }
                        }

                        if (refBooks.isNotEmpty()) {
                            item(key = "month_ref_books_header") {
                                LibrarySectionHeader(
                                    title = when (lang) {
                                        AppLanguage.BANGLA -> "রেফারেন্স কিতাবসমূহ"
                                        AppLanguage.URDU -> "ریفرنس کتب"
                                        AppLanguage.ENGLISH -> "Reference Books"
                                    },
                                    countBadge = formatDigits(refBooks.size, lang)
                                )
                            }
                            itemsIndexed(
                                items = refRows,
                                key = { rowIdx, _ -> "month_ref_row_$rowIdx" },
                                contentType = { _, _ -> "month_ref_row" }
                            ) { rowIdx, rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { col ->
                                        PortraitBookCoverCard(
                                            collection = col,
                                            itemCount = itemCountByBook[col.id] ?: col.count,
                                            lang = lang,
                                            onOpenBook = { openBook(col.id, fromMonth = activeMonth) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowItems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. CLEAN LIBRARY HOME: Gender-Ordered Sectors + Women's Namaz Banner + 12-Month Grid + Core Books
                else -> {
                    val cleanTitleById = remember(languageVisibleCollections) {
                        languageVisibleCollections.associate { it.id to cleanBookDisplayTitle(it) }
                    }
                    var debouncedShelfQuery by remember { mutableStateOf(shelfQuery.trim()) }
                    LaunchedEffect(shelfQuery) {
                        val next = shelfQuery.trim()
                        if (next.isEmpty()) {
                            debouncedShelfQuery = ""
                        } else {
                            kotlinx.coroutines.delay(180L)
                            debouncedShelfQuery = next
                        }
                    }
                    val trimmedSearch = debouncedShelfQuery
                    val hasMetadataFilter = shelfCategoryFilter != "all"
                    val isFilteringBooks = trimmedSearch.isNotEmpty() || hasMetadataFilter
                    val isFemaleMode = settings.userGenderMode == com.example.data.model.UserGenderMode.FEMALE
                    val genderAllowedCollections = remember(languageVisibleCollections, settings.userGenderMode) {
                        languageVisibleCollections.filter { isBookAllowedForGender(it, settings.userGenderMode) }
                    }
                    val activeSector = selectedSector?.takeUnless { !isFemaleMode && it == LibrarySector.WOMEN }
                    val coreBooks = remember(genderAllowedCollections) {
                        coreNonMonthlyBooks(genderAllowedCollections)
                    }
                    val displayedBooks = remember(
                        isFilteringBooks,
                        trimmedSearch,
                        shelfCategoryFilter,
                        selectedSeerahSubGroup,
                        selectedMagazineBrand,
                        activeSector,
                        genderAllowedCollections,
                        coreBooks,
                        cleanTitleById
                    ) {
                        when {
                            isFilteringBooks -> genderAllowedCollections.filter { col ->
                                val matchCat = when (shelfCategoryFilter) {
                                    "all" -> true
                                    "magazine" -> isMagazineCollection(col)
                                    else -> col.category.equals(shelfCategoryFilter, ignoreCase = true)
                                }
                                val matchSeerahSub = shelfCategoryFilter != "seerah_occasions" ||
                                    selectedSeerahSubGroup == SeerahSubGroup.ALL ||
                                    classifySeerahSubGroup(col) == selectedSeerahSubGroup
                                val matchMagBrand = shelfCategoryFilter != "magazine" ||
                                    selectedMagazineBrand == MagazineBrandFilter.ALL ||
                                    filterMagazinesByBrand(listOf(col), selectedMagazineBrand).isNotEmpty()
                                val cachedTitle = cleanTitleById[col.id] ?: col.title
                                val matchText = trimmedSearch.isEmpty() ||
                                    col.title.contains(trimmedSearch, ignoreCase = true) ||
                                    cachedTitle.contains(trimmedSearch, ignoreCase = true) ||
                                    col.subtitle.contains(trimmedSearch, ignoreCase = true) ||
                                    col.author.contains(trimmedSearch, ignoreCase = true) ||
                                    col.id.contains(trimmedSearch, ignoreCase = true)
                                matchCat && matchSeerahSub && matchMagBrand && matchText
                            }
                            activeSector == LibrarySector.MAGAZINES ->
                                filterMagazinesByBrand(booksForSector(LibrarySector.MAGAZINES, genderAllowedCollections), selectedMagazineBrand)
                            activeSector != null -> booksForSector(activeSector, genderAllowedCollections)
                            else -> coreBooks
                        }
                    }
                    val bookRows = remember(displayedBooks) { displayedBooks.chunked(2) }
                    val currentMonthBookCount = remember(currentHijriMonth, genderAllowedCollections) {
                        dedicatedBooksForMonth(currentHijriMonth, genderAllowedCollections).size
                    }
                    val magazineCount = remember(genderAllowedCollections) {
                        genderAllowedCollections.count { isMagazineCollection(it) }
                    }
                    val categoryCounts = remember(genderAllowedCollections) {
                        val map = mutableMapOf<String, Int>()
                        genderAllowedCollections.forEach { col ->
                            val key = if (isMagazineCollection(col)) "magazine" else col.category.lowercase()
                            map[key] = (map[key] ?: 0) + 1
                        }
                        map
                    }
                    val seerahSubGroupCounts = remember(genderAllowedCollections) {
                        val seerahAll = genderAllowedCollections.filter { it.category.equals("seerah_occasions", ignoreCase = true) }
                        buildMap {
                            put(SeerahSubGroup.ALL, seerahAll.size)
                            SeerahSubGroup.entries.filter { it != SeerahSubGroup.ALL }.forEach { grp ->
                                put(grp, seerahAll.count { classifySeerahSubGroup(it) == grp })
                            }
                        }
                    }
                    val magazineBrandCounts = remember(genderAllowedCollections) {
                        val mags = genderAllowedCollections.filter { isMagazineCollection(it) }
                        mapOf(
                            MagazineBrandFilter.ALL to mags.size,
                            MagazineBrandFilter.FAIZAN_E_MADINA to mags.count { !isKhawateenMagazine(it) },
                            MagazineBrandFilter.KHAWATEEN to mags.count { isKhawateenMagazine(it) }
                        )
                    }

                    if (showBaharComingSoon) {
                        BaharEShariatComingSoonDialog(
                            lang = lang,
                            volumeNumber = baharComingSoonVolume,
                            onDismiss = {
                                showBaharComingSoon = false
                                baharComingSoonVolume = null
                            }
                        )
                    }

                    LazyColumn(
                        state = shelfListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("ruhani_bookshelf_list"),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (batchDownloadState.isActiveOrPaused || batchDownloadState.isCompleted) {
                            item(key = "batch_offline_download_banner", contentType = "batch_offline_banner") {
                                BatchOfflineDownloadBanner(
                                    state = batchDownloadState,
                                    language = lang,
                                    onOpenDialog = { showBatchDownloadDialog = true },
                                    onTogglePause = {
                                        if (batchDownloadState.isPaused || batchDownloadState.waitingForWifi) {
                                            onResumeBatchDownload()
                                        } else {
                                            onPauseBatchDownload()
                                        }
                                    }
                                )
                            }
                        }
                        if (activeSector != null && !isFilteringBooks) {
                            item(key = "sector_back_bar") {
                                Surface(
                                    onClick = { selectedSector = null },
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(0.9.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("library_sector_back_btn")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back to Library sectors",
                                            tint = colors.primaryAccent
                                        )
                                        Text(
                                            text = sectorTitleFor(activeSector, lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            if (isFemaleMode && (activeSector == LibrarySector.WOMEN || activeSector == LibrarySector.NAMAZ_MASALA)) {
                                item(key = "sector_namaz_guide_banner") {
                                    WomenNamazGuideBanner(
                                        lang = lang,
                                        onOpenNamazAhkam = onOpenNamazAhkam
                                    )
                                }
                            }
                            if (isFemaleMode && activeSector == LibrarySector.WOMEN) {
                                item(key = "sector_women_private_shortcut") {
                                    val rose = if (colors.isDark) Color(0xFFF472B6) else Color(0xFFBE185D)
                                    Surface(
                                        onClick = onOpenUserProfile,
                                        shape = RoundedCornerShape(16.dp),
                                        color = colors.glassSurfaceStrong,
                                        border = BorderStroke(1.dp, rose.copy(alpha = 0.42f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .testTag("library_women_private_shortcut")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = rose)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.URDU -> "ذاتی عذر، غسل اور قضا روزے"
                                                        AppLanguage.ENGLISH -> "Private Pause, Ghusl & Qaza Fasts"
                                                        AppLanguage.BANGLA -> "ব্যক্তিগত ওজর, গোসল ও কাযা রোযা"
                                                    },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = colors.titleText,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.URDU -> "اپنے پروفائل پینل میں محفوظ طریقے سے منظم کریں"
                                                        AppLanguage.ENGLISH -> "Manage privately in your profile panel"
                                                        AppLanguage.BANGLA -> "আপনার প্রোফাইল প্যানেলে নিরাপদে নিয়ন্ত্রণ করুন"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.mutedText
                                                )
                                            }
                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = rose)
                                        }
                                    }
                                }
                            }
                            if (activeSector == LibrarySector.BAHAR_E_SHARIAT) {
                                item(key = "sector_bahar_volumes_hub") {
                                    val bnVolCount = itemCountByBook["bahar_e_shariat_bn_vol1"]
                                        ?: catalog.collections.firstOrNull { it.id == "bahar_e_shariat_bn_vol1" }?.count ?: 198
                                    val urVolCount = itemCountByBook["bahar_e_shariat_ur_vol1"]
                                        ?: catalog.collections.firstOrNull { it.id == "bahar_e_shariat_ur_vol1" }?.count ?: 163
                                    val enVol1Count = itemCountByBook["bahar_e_shariat_en_vol1"]
                                        ?: catalog.collections.firstOrNull { it.id == "bahar_e_shariat_en_vol1" }?.count ?: 198
                                    val bnVol2Count = itemCountByBook["bahar_e_shariat_bn_vol2"]
                                        ?: catalog.collections.firstOrNull { it.id == "bahar_e_shariat_bn_vol2" }?.count ?: 40
                                    val urVol2Count = itemCountByBook["bahar_e_shariat_ur_vol2"]
                                        ?: catalog.collections.firstOrNull { it.id == "bahar_e_shariat_ur_vol2" }?.count ?: 42
                                    val enVol2Count = itemCountByBook["bahar_e_shariat_en_vol2"]
                                        ?: catalog.collections.firstOrNull { it.id == "bahar_e_shariat_en_vol2" }?.count ?: 40
                                    val bnVol3Count = itemCountByBook["bahar_e_shariat_bn_vol3"]
                                        ?: catalog.collections.firstOrNull { it.id == "bahar_e_shariat_bn_vol3" }?.count ?: 22
                                    val urVol3Count = itemCountByBook["bahar_e_shariat_ur_vol3"]
                                        ?: catalog.collections.firstOrNull { it.id == "bahar_e_shariat_ur_vol3" }?.count ?: 22
                                    val enVol3Count = itemCountByBook["bahar_e_shariat_en_vol3"]
                                        ?: catalog.collections.firstOrNull { it.id == "bahar_e_shariat_en_vol3" }?.count ?: 22
                                    BaharEShariatVolumesHub(
                                        lang = lang,
                                        bnCount = bnVolCount,
                                        urCount = urVolCount,
                                        enVol1Count = enVol1Count,
                                        bnVol2Count = bnVol2Count,
                                        urVol2Count = urVol2Count,
                                        enVol2Count = enVol2Count,
                                        bnVol3Count = bnVol3Count,
                                        urVol3Count = urVol3Count,
                                        enVol3Count = enVol3Count,
                                        onOpenBanglaVol1 = { openBaharIndex("bahar_e_shariat_bn_vol1", respectExactEdition = true) },
                                        onOpenUrduVol1 = { openBaharIndex("bahar_e_shariat_ur_vol1", respectExactEdition = true) },
                                        onOpenVolumeBook = { bookId -> openBaharIndex(bookId) },
                                        onOpenExactVolumeBook = { bookId -> openBaharIndex(bookId, respectExactEdition = true) }
                                    )
                                }
                            }
                            if (activeSector == LibrarySector.MONTHLY_12) {
                                item(key = "sector_monthly_12_grid") {
                                    HijriMonthFourColumnGrid(
                                        currentMonth = currentHijriMonth,
                                        collections = languageVisibleCollections,
                                        lang = lang,
                                        onSelectMonth = { monthNum ->
                                            selectedMonthNumber = monthNum
                                            isShelfSearchExpanded = false
                                            shelfQuery = ""
                                        }
                                    )
                                }
                            }
                        } else if (!isFilteringBooks) {
                            if (isFemaleMode) {
                                item(key = "female_top_namaz_banner") {
                                    WomenNamazGuideBanner(
                                        lang = lang,
                                        onOpenNamazAhkam = onOpenNamazAhkam
                                    )
                                }
                            }

                            val continueReadingBooks = bookLastReadMap.keys.reversed().mapNotNull { bookId ->
                                genderAllowedCollections.firstOrNull { it.id == bookId }
                            }.take(3)
                            if (continueReadingBooks.isNotEmpty()) {
                                item(key = "home_continue_reading_shelf") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        continueReadingBooks.forEach { col ->
                                            val total = itemCountByBook[col.id] ?: col.count
                                            Surface(
                                                onClick = { openBook(col.id, fromMonth = null) },
                                                shape = RoundedCornerShape(12.dp),
                                                color = colors.glassSurfaceStrong,
                                                border = BorderStroke(0.8.dp, colors.primaryAccent.copy(alpha = 0.30f)),
                                                modifier = Modifier
                                                    .width(166.dp)
                                                    .heightIn(min = 46.dp)
                                                    .testTag("continue_reading_card_${col.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(26.dp)
                                                            .clip(RoundedCornerShape(7.dp))
                                                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.PlayArrow,
                                                            contentDescription = null,
                                                            tint = colors.primaryAccent,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                        Text(
                                                            text = cleanBookDisplayTitle(col),
                                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = colors.titleText,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = when (lang) {
                                                                AppLanguage.BANGLA -> "পড়ুন • ${formatDigits(total, lang)}"
                                                                AppLanguage.URDU -> "جاری • ${formatDigits(total, lang)}"
                                                                AppLanguage.ENGLISH -> "Resume • $total"
                                                            },
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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

                            item(key = "home_month_and_magazine_row") {
                                if (magazineCount > 0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CurrentHijriMonthBanner(
                                            month = currentHijriMonth,
                                            bookCount = currentMonthBookCount,
                                            lang = lang,
                                            onClick = { selectedMonthNumber = currentHijriMonth },
                                            modifier = Modifier.weight(1f)
                                        )
                                        MonthlyMagazinesShelfBanner(
                                            magazineCount = magazineCount,
                                            lang = lang,
                                            onClick = { selectedSector = LibrarySector.MAGAZINES },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    CurrentHijriMonthBanner(
                                        month = currentHijriMonth,
                                        bookCount = currentMonthBookCount,
                                        lang = lang,
                                        onClick = { selectedMonthNumber = currentHijriMonth }
                                    )
                                }
                            }

                            item(key = "library_sectors_header_bar") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "কিতাবের বিভাগসমূহ"
                                            AppLanguage.URDU -> "کتب کے شعبہ جات"
                                            AppLanguage.ENGLISH -> "Library Shelves"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val filterActive = showTopicFilters || shelfCategoryFilter != "all"
                                    Surface(
                                        onClick = { showTopicFilters = !showTopicFilters },
                                        shape = CircleShape,
                                        color = if (filterActive) colors.secondaryAccent.copy(alpha = 0.16f) else colors.glassSurface,
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (filterActive) colors.secondaryAccent else colors.glassBorder
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("library_topic_filter_toggle_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Tune,
                                                contentDescription = null,
                                                tint = if (filterActive) colors.secondaryAccent else colors.mutedText,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.BANGLA -> if (filterActive) "ফিল্টার বন্ধ" else "বিষয় ফিল্টার"
                                                    AppLanguage.URDU -> if (filterActive) "فلٹر بند" else "موضوع فلٹر"
                                                    AppLanguage.ENGLISH -> if (filterActive) "Hide Filters" else "Topics"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (filterActive) colors.secondaryAccent else colors.mutedText,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            if (showTopicFilters || shelfCategoryFilter != "all") {
                                item(key = "library_metadata_filter_chips") {
                                    val catChips = listOf(
                                        "all" to when (lang) {
                                            AppLanguage.BANGLA -> "সব বিষয়"
                                            AppLanguage.URDU -> "تمام"
                                            AppLanguage.ENGLISH -> "All Topics"
                                        },
                                        "seerah_occasions" to when (lang) {
                                            AppLanguage.BANGLA -> "সীরাত ও উরস"
                                            AppLanguage.URDU -> "سیرت و عرس"
                                            AppLanguage.ENGLISH -> "Seerah & Urs"
                                        },
                                        "magazine" to when (lang) {
                                            AppLanguage.BANGLA -> "মাহনামা"
                                            AppLanguage.URDU -> "ماہنامہ"
                                            AppLanguage.ENGLISH -> "Magazine"
                                        },
                                        "fiqh" to when (lang) {
                                            AppLanguage.BANGLA -> "ফিকহ"
                                            AppLanguage.URDU -> "فقہ"
                                            AppLanguage.ENGLISH -> "Fiqh"
                                        },
                                        "heart" to when (lang) {
                                            AppLanguage.BANGLA -> "ইসলাহে বাতেন"
                                            AppLanguage.URDU -> "اصلاحِ قلب"
                                            AppLanguage.ENGLISH -> "Heart & Adab"
                                        },
                                        "hadith" to when (lang) {
                                            AppLanguage.BANGLA -> "হাদীস"
                                            AppLanguage.URDU -> "حدیث"
                                            AppLanguage.ENGLISH -> "Hadith"
                                        },
                                        "wazifa_dua" to when (lang) {
                                            AppLanguage.BANGLA -> "ওযীফা ও দোয়া"
                                            AppLanguage.URDU -> "وظائف و دعا"
                                            AppLanguage.ENGLISH -> "Wazifa & Dua"
                                        },
                                        "ruhani_ilaj" to when (lang) {
                                            AppLanguage.BANGLA -> "রূহানী ইলাজ"
                                            AppLanguage.URDU -> "روحانی علاج"
                                            AppLanguage.ENGLISH -> "Ruhani Ilaj"
                                        },
                                        "quran" to when (lang) {
                                            AppLanguage.BANGLA -> "কুরআন"
                                            AppLanguage.URDU -> "قرآن"
                                            AppLanguage.ENGLISH -> "Quran"
                                        },
                                        "rizq" to when (lang) {
                                            AppLanguage.BANGLA -> "রিযিক ও বরকত"
                                            AppLanguage.URDU -> "رزق و برکت"
                                            AppLanguage.ENGLISH -> "Rizq"
                                        },
                                        "health" to when (lang) {
                                            AppLanguage.BANGLA -> "স্বাস্থ্য"
                                            AppLanguage.URDU -> "صحت"
                                            AppLanguage.ENGLISH -> "Health"
                                        },
                                        "family" to when (lang) {
                                            AppLanguage.BANGLA -> "পরিবার"
                                            AppLanguage.URDU -> "خاندان"
                                            AppLanguage.ENGLISH -> "Family"
                                        },
                                        "protection" to when (lang) {
                                            AppLanguage.BANGLA -> "সুরক্ষা"
                                            AppLanguage.URDU -> "حفاظت"
                                            AppLanguage.ENGLISH -> "Protection"
                                        }
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        catChips.forEach { (key, lbl) ->
                                            val active = shelfCategoryFilter == key
                                            val count = if (key == "all") genderAllowedCollections.size else (categoryCounts[key] ?: 0)
                                            if (key == "all" || count > 0) {
                                                Surface(
                                                    onClick = {
                                                        shelfCategoryFilter = key
                                                        if (key != "seerah_occasions") selectedSeerahSubGroup = SeerahSubGroup.ALL
                                                    },
                                                    shape = CircleShape,
                                                    color = if (active) colors.secondaryAccent else colors.glassSurface,
                                                    border = BorderStroke(0.85.dp, if (active) colors.secondaryAccent else colors.glassBorder),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("library_filter_cat_$key")
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    ) {
                                                        Text(
                                                            text = "$lbl (${formatDigits(count, lang)})",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (active) colors.secondaryAccent.contrastOnAccent() else colors.titleText,
                                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "home_library_sector_grid") {
                                LibrarySectorGrid(
                                    genderMode = settings.userGenderMode,
                                    accentPalette = settings.accentPalette,
                                    collections = genderAllowedCollections,
                                    lang = lang,
                                    onSelectSector = { sector ->
                                        if (sector == LibrarySector.BAHAR_E_SHARIAT &&
                                            booksForSector(sector, genderAllowedCollections).isEmpty()
                                        ) {
                                            showBaharComingSoon = true
                                        } else {
                                            selectedSector = sector
                                        }
                                    }
                                )
                            }

                            item(key = "home_library_quick_guides") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LibraryQuickGuidePillCard(
                                        title = when (lang) {
                                            AppLanguage.BANGLA -> "পাক ও নাপাকের কিতাব"
                                            AppLanguage.URDU -> "کتاب الطہارت"
                                            AppLanguage.ENGLISH -> "Taharah Kitab"
                                        },
                                        subtitle = when (lang) {
                                            AppLanguage.URDU -> "طہارت اور مسائل"
                                            AppLanguage.ENGLISH -> "Purification & rulings"
                                            AppLanguage.BANGLA -> "তাহারাত ও মাসআলা"
                                        },
                                        accent = colors.primaryAccent,
                                        tag = "library_home_taharah_btn",
                                        onClick = { activeLibraryGuide = LibraryQuickGuide.TAHARAH_KITAB },
                                        modifier = Modifier.width(156.dp)
                                    )
                                    LibraryQuickGuidePillCard(
                                        title = when (lang) {
                                            AppLanguage.BANGLA -> "আল্লাহর ৯৯টি নাম"
                                            AppLanguage.URDU -> "اسماء الحسنیٰ"
                                            AppLanguage.ENGLISH -> "99 Names"
                                        },
                                        subtitle = when (lang) {
                                            AppLanguage.URDU -> "اسماء الحسنیٰ"
                                            AppLanguage.ENGLISH -> "Asmaul Husna"
                                            AppLanguage.BANGLA -> "আসমাউল হুসনা"
                                        },
                                        accent = colors.doneAccent,
                                        tag = "library_home_asma_btn",
                                        onClick = { activeLibraryGuide = LibraryQuickGuide.ASMAUL_HUSNA },
                                        modifier = Modifier.width(150.dp)
                                    )
                                    LibraryQuickGuidePillCard(
                                        title = when (lang) {
                                            AppLanguage.BANGLA -> "জরুরি দ্বীনি গাইড"
                                            AppLanguage.URDU -> "ضروری دینی گائیڈ"
                                            AppLanguage.ENGLISH -> "Deeni Guide"
                                        },
                                        subtitle = when (lang) {
                                            AppLanguage.URDU -> "نماز، جمعہ اور سفر"
                                            AppLanguage.ENGLISH -> "Salah, Jummah & travel"
                                            AppLanguage.BANGLA -> "নামায, জুমুআহ ও সফর"
                                        },
                                        accent = colors.secondaryAccent,
                                        tag = "library_home_guides_btn",
                                        onClick = { activeLibraryGuide = LibraryQuickGuide.ESSENTIAL_GUIDES },
                                        modifier = Modifier.width(154.dp)
                                    )
                                }
                            }

                            if (!isFilteringBooks && catalog.isLoading && catalog.collections.isEmpty()) {
                                item(key = "home_catalog_loading_chip") {
                                    LiquidGlassCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        cornerRadius = 18.dp,
                                        contentPadding = PaddingValues(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = colors.primaryAccent,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.BANGLA -> "লাইব্রেরির কিতাবসমূহ প্রস্তুত হচ্ছে..."
                                                    AppLanguage.URDU -> "لائبریری کی کتب تیار ہو رہی ہیں..."
                                                    AppLanguage.ENGLISH -> "Preparing library books..."
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            } else if (!isFilteringBooks && catalog.collections.isEmpty()) {
                                item(key = "home_catalog_retry_card") {
                                    LiquidGlassCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        cornerRadius = 20.dp,
                                        contentPadding = PaddingValues(20.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.BANGLA -> "কিতাব লোড করা যায়নি, আবার চেষ্টা করুন"
                                                    AppLanguage.URDU -> "کتب لوڈ نہ ہو سکیں، دوبارہ کوشش کریں"
                                                    AppLanguage.ENGLISH -> "Could not load books. Please retry."
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.Center
                                            )
                                            Button(
                                                onClick = onSyncOnline,
                                                shape = CircleShape,
                                                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("library_retry_load_btn")
                                            ) {
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.BANGLA -> "পুনরায় লোড করুন"
                                                        AppLanguage.URDU -> "دوبارہ لوڈ کریں"
                                                        AppLanguage.ENGLISH -> "Retry Loading"
                                                    },
                                                    color = colors.primaryAccent.contrastOnAccent(),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Only list book cards when searching or viewing inside a specific non-monthly sector
                        // (prevents duplicate unsorted core books dump on the top-level Library hub)
                        if (isFilteringBooks || (activeSector != null && activeSector != LibrarySector.MONTHLY_12 && activeSector != LibrarySector.BAHAR_E_SHARIAT)) {
                            // Clean back/reset bar when viewing filtered topic index results
                            if (isFilteringBooks && hasMetadataFilter) {
                                item(key = "filtered_topic_reset_bar") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            onClick = {
                                                shelfCategoryFilter = "all"
                                                selectedSeerahSubGroup = SeerahSubGroup.ALL
                                                selectedMagazineBrand = MagazineBrandFilter.ALL
                                            },
                                            shape = CircleShape,
                                            color = colors.glassSurfaceStrong,
                                            border = BorderStroke(1.dp, colors.glassBorder),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("library_clear_topic_filter_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "Clear filter",
                                                    tint = colors.primaryAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.BANGLA -> "সব বিষয়"
                                                        AppLanguage.URDU -> "تمام"
                                                        AppLanguage.ENGLISH -> "All Topics"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.titleText,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        if (shelfCategoryFilter == "seerah_occasions") {
                                            SeerahSubGroup.entries.forEach { grp ->
                                                val active = selectedSeerahSubGroup == grp
                                                val gCount = seerahSubGroupCounts[grp] ?: 0
                                                Surface(
                                                    onClick = { selectedSeerahSubGroup = grp },
                                                    shape = CircleShape,
                                                    color = if (active) colors.primaryAccent else colors.glassSurface,
                                                    border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("seerah_subgroup_${grp.key}")
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                    ) {
                                                        Text(
                                                            text = "${grp.label(lang)} (${formatDigits(gCount, lang)})",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (active) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Brand filter pills for Magazines (either inside Magazine sector or magazine topic filter)
                            if (activeSector == LibrarySector.MAGAZINES || (isFilteringBooks && shelfCategoryFilter == "magazine")) {
                                item(key = "magazine_brand_filter_row") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MagazineBrandFilter.entries.forEach { brand ->
                                            val active = selectedMagazineBrand == brand
                                            val bCount = magazineBrandCounts[brand] ?: 0
                                            Surface(
                                                onClick = { selectedMagazineBrand = brand },
                                                shape = CircleShape,
                                                color = if (active) colors.primaryAccent else colors.glassSurface,
                                                border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("magazine_brand_chip_${brand.key}")
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                ) {
                                                    Text(
                                                        text = "${brand.label(lang)} (${formatDigits(bCount, lang)})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (active) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "home_core_books_header") {
                                LibrarySectionHeader(
                                    title = when {
                                        isFilteringBooks && shelfCategoryFilter == "seerah_occasions" && selectedSeerahSubGroup != SeerahSubGroup.ALL ->
                                            selectedSeerahSubGroup.label(lang)
                                        isFilteringBooks -> when (lang) {
                                            AppLanguage.BANGLA -> "বিষয়ভিত্তিক সূচিপত্র"
                                            AppLanguage.URDU -> "موضوعاتی فہرست"
                                            AppLanguage.ENGLISH -> "Topic Index"
                                        }
                                        activeSector != null -> sectorTitleFor(activeSector, lang)
                                        else -> ""
                                    },
                                    countBadge = when (lang) {
                                        AppLanguage.BANGLA -> "${formatDigits(displayedBooks.size, lang)}টি বই"
                                        AppLanguage.URDU -> "${formatDigits(displayedBooks.size, lang)} کتب"
                                        AppLanguage.ENGLISH -> "${displayedBooks.size} books"
                                    }
                                )
                            }

                            if (displayedBooks.isEmpty()) {
                                item(key = "bookshelf_empty_filter") {
                                    EmptyRuhaniSearchCard(strings.noResultsFound)
                                }
                            } else if (activeSector == LibrarySector.MAGAZINES && !isFilteringBooks) {
                                // Group monthly magazines cleanly by 12 Hijri months (current Hijri month first!)
                                val orderedMonths = orderedHijriMonthsFrom(currentHijriMonth)
                                orderedMonths.forEach { monthNum ->
                                    val monthIssues = displayedBooks.filter { hijriMonthNumberFor(it) == monthNum }
                                    if (monthIssues.isNotEmpty()) {
                                        item(key = "mag_month_header_$monthNum") {
                                            val isCurrent = monthNum == currentHijriMonth
                                            val label = shortMonthLabelFor(monthNum, lang)
                                            val headerTitle = if (isCurrent) {
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "$label (চলতি মাস)"
                                                    AppLanguage.URDU -> "$label (موجودہ مہینہ)"
                                                    AppLanguage.ENGLISH -> "$label (Current Month)"
                                                }
                                            } else {
                                                label
                                            }
                                            LibrarySectionHeader(
                                                title = headerTitle,
                                                countBadge = when (lang) {
                                                    AppLanguage.BANGLA -> "${formatDigits(monthIssues.size, lang)}টি সংখ্যা"
                                                    AppLanguage.URDU -> "${formatDigits(monthIssues.size, lang)} شمارے"
                                                    AppLanguage.ENGLISH -> "${monthIssues.size} issues"
                                                }
                                            )
                                        }
                                        val monthRows = monthIssues.chunked(2)
                                        itemsIndexed(
                                            items = monthRows,
                                            key = { rowIdx, _ -> "mag_month_${monthNum}_row_$rowIdx" },
                                            contentType = { _, _ -> "mag_month_row" }
                                        ) { _, rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowItems.forEach { col ->
                                                    PortraitBookCoverCard(
                                                        collection = col,
                                                        itemCount = itemCountByBook[col.id] ?: col.count,
                                                        lang = lang,
                                                        onOpenBook = {
                                                            val total = itemCountByBook[col.id] ?: col.count
                                                            if (total >= 2) openBaharIndex(col.id)
                                                            else openBook(col.id, fromMonth = null)
                                                        },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                if (rowItems.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    items = bookRows,
                                    key = { rowIdx, _ -> "home_book_row_$rowIdx" },
                                    contentType = { _, _ -> "home_book_row" }
                                ) { _, rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowItems.forEach { col ->
                                            PortraitBookCoverCard(
                                                collection = col,
                                                itemCount = itemCountByBook[col.id] ?: col.count,
                                                lang = lang,
                                                onOpenBook = {
                                                    val total = itemCountByBook[col.id] ?: col.count
                                                    if (total >= 2) openBaharIndex(col.id)
                                                    else openBook(col.id, fromMonth = null)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowItems.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sleek subtle Global AI Chat shortcut pill on Library Home (outside months/books)
        AnimatedVisibility(
            visible = !showAiChat && !isInScopedAi && !isInQuickGuide && !isInIsolatedBook && !showSavedOnlyView && !isInExternalSearch && !multiSelectMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = if (isEmbeddedTab) 96.dp else 20.dp)
        ) {
            Surface(
                onClick = {
                    onClearAiChat()
                    showAiChat = true
                },
                shape = CircleShape,
                color = colors.primaryAccent,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                modifier = Modifier
                    .size(52.dp)
                    .testTag("global_ai_fab")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = when (lang) {
                            AppLanguage.BANGLA -> "রূহানী এআই"
                            AppLanguage.URDU -> "روحانی AI"
                            AppLanguage.ENGLISH -> "Ruhani AI"
                        },
                        tint = colors.primaryAccent.contrastOnAccent(),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Sticky Floating Batch Action Bar when items are selected in Multi-Select Mode
        AnimatedVisibility(
            visible = !showAiChat && !isInScopedAi && multiSelectMode && selectedBatchIds.isNotEmpty(),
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
                            contentColor = colors.primaryAccent.contrastOnAccent()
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
            onConfirmSingle = { item, targets, count, allowDuplicates ->
                onSyncSingleItemToWaqts(item, targets, count, allowDuplicates)
            },
            onConfirmBatch = { batch, targets, allowDuplicates ->
                onAssignBatchToWaqts(batch, targets, allowDuplicates)
                multiSelectMode = false
                selectedBatchIds.clear()
            },
            onDismiss = { sheetItems = null }
        )
    }

    if (showBatchDownloadDialog) {
        BatchOfflineDownloadDialog(
            state = batchDownloadState,
            defaultLanguage = bookLang,
            onStart = onStartBatchDownload,
            onEnqueueLanguages = onEnqueueBatchDownload,
            onPause = onPauseBatchDownload,
            onResume = onResumeBatchDownload,
            onCancel = onCancelBatchDownload,
            onToggleWifiOnly = onToggleBatchWifiOnly,
            onDismiss = { showBatchDownloadDialog = false }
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

    reportTargetItem?.let { item ->
        val resolvedBookTitle = catalog.collections.firstOrNull { it.id == item.collectionId }?.title
            ?.ifBlank { null } ?: item.source
        com.example.ui.components.BookErrorReportDialog(
            language = lang,
            bookTitle = resolvedBookTitle,
            entryTitle = item.title,
            entryId = item.id,
            snippet = item.body.ifBlank { item.arabic }.take(140),
            settings = settings,
            onShowMessage = onShowMessage,
            onDismiss = { reportTargetItem = null }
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
                                    AppLanguage.BANGLA -> "যেমন: ফজরের পর ৭ দিন পড়েছি، الْحَمْدُ لِلّٰهِ উপকার হয়েছে..."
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
                        color = colors.primaryAccent.contrastOnAccent()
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

