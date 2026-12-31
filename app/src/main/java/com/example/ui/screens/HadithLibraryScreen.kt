package com.example.ui.screens

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import android.content.Intent
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.ui.platform.LocalContext
import com.example.util.ClipboardHelper
import com.example.ui.components.DailyHadithCard
import com.example.ui.components.IslamicShareCardDialog
import com.example.ui.components.ShareCardPayload
import com.example.util.HijriDateHelper
import com.example.util.PrayerQazaMotivationHelper
import java.util.Calendar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HadithBookmarkEntity
import com.example.data.local.HadithEntryEntity
import com.example.data.local.HadithReadingStateEntity
import com.example.data.local.HadithSectionSummary
import com.example.data.model.AppLanguage
import com.example.data.model.HadithTranslationLanguage
import com.example.data.repository.HadithBabMeta
import com.example.data.repository.HadithChapterMeta
import com.example.data.repository.HadithCollectionMeta
import com.example.data.repository.HadithPackDownloadManager
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Dedicated Hadith Library screen (also mounted directly as MainTab.HADITH).
 * Hierarchy: Collection -> Chapter -> Bab -> Entries (Arabic RTL + Bangla/Urdu following Settings language).
 * Supports real on-demand HTTPS pack downloading for Sihah Sittah & Mishkatul Masabih (ZERO fake rows).
 */
@Composable
fun HadithLibraryScreen(
    collections: List<HadithCollectionMeta>,
    bookmarks: List<HadithBookmarkEntity>,
    readingStates: List<HadithReadingStateEntity>,
    collectionCounts: Map<String, Int> = emptyMap(),
    translationStatuses: Map<String, HadithPackDownloadManager.HadithTranslationStatus> = emptyMap(),
    remotePacks: Map<String, HadithPackDownloadManager.RemoteHadithPack> = emptyMap(),
    isCheckingPacks: Boolean = false,
    downloadingPackId: String? = null,
    downloadProgress: HadithPackDownloadManager.HadithDownloadProgress? = null,
    packStatusMessage: String? = null,
    onCheckOnlinePacks: () -> Unit = {},
    onDownloadPack: (HadithCollectionMeta) -> Unit = {},
    onDownloadTranslation: (HadithCollectionMeta, AppLanguage) -> Unit = { _, _ -> },
    onEnsureArabicCore: (HadithCollectionMeta) -> Unit = {},
    onDeletePack: (HadithCollectionMeta) -> Unit = {},
    observeEntriesForBab: (collectionId: String, chapterId: String, babId: String) -> Flow<List<HadithEntryEntity>>,
    observeEntriesForCollection: (collectionId: String) -> Flow<List<HadithEntryEntity>> = { kotlinx.coroutines.flow.emptyFlow() },
    observeEntriesForCollectionPaged: (collectionId: String, limit: Int) -> Flow<List<HadithEntryEntity>> = { id, _ -> observeEntriesForCollection(id) },
    observeSectionSummaries: (collectionId: String) -> Flow<List<HadithSectionSummary>> = { kotlinx.coroutines.flow.emptyFlow() },
    onSearchEntries: suspend (String) -> List<HadithEntryEntity>,
    onSearchCollectionEntries: suspend (collectionId: String, query: String) -> List<HadithEntryEntity> = { _, q -> onSearchEntries(q) },
    onToggleBookmark: (hadithId: String, collectionId: String, chapterId: String, babId: String, titleBn: String) -> Unit,
    onSaveLastRead: (collectionId: String, chapterId: String, babId: String, hadithId: String) -> Unit,
    onSelectTranslationLang: (String) -> Unit,
    onTranslateEntry: (suspend (HadithEntryEntity, AppLanguage) -> String?)? = null,
    studyNotes: Map<String, String> = emptyMap(),
    onSaveStudyNote: (noteKey: String, note: String) -> Unit = { _, _ -> },
    pendingBookmarkTarget: HadithBookmarkEntity? = null,
    onPendingBookmarkConsumed: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    isEmbeddedTab: Boolean = false,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val scope = rememberCoroutineScope()
    val appLang = settings.language
    val isUrduUi = appLang == AppLanguage.URDU
    // Respect user's selected Hadith translation language (BN/UR/EN) from Settings
    val translationLang = remember(settings.hadithTranslationLang) {
        HadithTranslationLanguage.fromCode(settings.hadithTranslationLang)
    }

    var selectedCollection by remember { mutableStateOf<HadithCollectionMeta?>(null) }
    var selectedChapter by remember { mutableStateOf<HadithChapterMeta?>(null) }
    var selectedBab by remember { mutableStateOf<HadithBabMeta?>(null) }
    var selectedDynamicSection by remember { mutableStateOf<HadithSectionSummary?>(null) }
    var skipNextDynamicReset by remember { mutableStateOf(false) }
    var showAllDownloadedForCollection by remember { mutableStateOf(false) }
    var collectionLoadLimit by remember { mutableStateOf(60) }
    var inBookQuery by remember { mutableStateOf("") }
    var inBookResults by remember { mutableStateOf<List<HadithEntryEntity>>(emptyList()) }
    var hasInBookSearched by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("browse") }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<HadithEntryEntity>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }
    var shareCardPayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var packPendingDelete by remember { mutableStateOf<HadithCollectionMeta?>(null) }
    var noteTargetEntry by remember { mutableStateOf<HadithEntryEntity?>(null) }
    var noteDraft by remember { mutableStateOf("") }
    var reportTargetEntry by remember { mutableStateOf<HadithEntryEntity?>(null) }
    var entryFilterMode by remember { mutableStateOf(HadithEntryFilter.ALL) }
    val bookmarkedIdSet = remember(bookmarks) {
        bookmarks.mapTo(HashSet(bookmarks.size)) { it.hadithId }
    }

    LaunchedEffect(searchQuery, selectedCollection?.collectionId) {
        if (selectedCollection != null) return@LaunchedEffect
        val q = searchQuery.trim()
        if (q.length < 2) {
            if (q.isEmpty()) {
                searchResults = emptyList()
                hasSearched = false
            }
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(220L)
        searchResults = onSearchEntries(q)
        hasSearched = true
    }

    LaunchedEffect(inBookQuery, selectedCollection?.collectionId) {
        val col = selectedCollection ?: return@LaunchedEffect
        val q = inBookQuery.trim()
        if (q.length < 2) {
            if (q.isEmpty()) {
                inBookResults = emptyList()
                hasInBookSearched = false
            }
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(220L)
        inBookResults = onSearchCollectionEntries(col.collectionId, q)
        hasInBookSearched = true
    }

    LaunchedEffect(pendingBookmarkTarget, collections) {
        val target = pendingBookmarkTarget ?: return@LaunchedEffect
        val col = collections.firstOrNull { it.collectionId == target.collectionId }
        if (col != null) {
            val ch = col.chapters.firstOrNull { it.chapterId == target.chapterId }
            val bab = ch?.babs?.firstOrNull { it.babId == target.babId }
            if (ch != null && bab != null) {
                selectedChapter = ch
                selectedBab = bab
                selectedDynamicSection = null
                showAllDownloadedForCollection = false
            } else {
                selectedChapter = null
                selectedBab = null
                selectedDynamicSection = HadithSectionSummary(
                    chapterId = target.chapterId,
                    babId = target.babId,
                    volume = target.titleBn.ifBlank { target.chapterId },
                    count = 0
                )
                skipNextDynamicReset = selectedCollection?.collectionId != col.collectionId
            }
            selectedCollection = col
            activeTab = "browse"
            hasSearched = false
        }
        onPendingBookmarkConsumed()
    }

    LaunchedEffect(selectedCollection?.collectionId) {
        collectionLoadLimit = 60
        inBookQuery = ""
        inBookResults = emptyList()
        hasInBookSearched = false
        entryFilterMode = HadithEntryFilter.ALL
        if (skipNextDynamicReset) {
            skipNextDynamicReset = false
        } else {
            selectedDynamicSection = null
        }
        selectedCollection?.let { col ->
            if (col.isDownloadable) {
                onEnsureArabicCore(col)
            }
        }
    }

    val handleBack = {
        when {
            hasInBookSearched -> {
                hasInBookSearched = false
                inBookQuery = ""
                inBookResults = emptyList()
            }
            selectedDynamicSection != null -> selectedDynamicSection = null
            showAllDownloadedForCollection -> showAllDownloadedForCollection = false
            selectedBab != null -> selectedBab = null
            selectedChapter != null -> selectedChapter = null
            selectedCollection != null -> selectedCollection = null
            else -> onClose()
        }
    }
    BackHandler(enabled = selectedCollection != null || !isEmbeddedTab, onBack = handleBack)

    shareCardPayload?.let { payload ->
        IslamicShareCardDialog(
            payload = payload,
            onDismiss = { shareCardPayload = null }
        )
    }

    reportTargetEntry?.let { entry ->
        val numLbl = entry.hadithNumber.trimStart('0').ifBlank { entry.hadithNumber }
        val localizedBookTitle = selectedCollection?.takeIf { it.collectionId == entry.collectionId }
            ?.localizedTitle(appLang)
            ?.takeIf { it.isNotBlank() }
            ?: entry.collectionNameBn
        val localizedEntryTitle = when (appLang) {
            AppLanguage.URDU -> "حدیث #$numLbl"
            AppLanguage.ENGLISH -> "Hadith #$numLbl"
            AppLanguage.BANGLA -> "হাদিস #$numLbl"
        }
        com.example.ui.components.BookErrorReportDialog(
            language = appLang,
            bookTitle = localizedBookTitle,
            entryTitle = localizedEntryTitle,
            entryId = entry.hadithId,
            snippet = when (appLang) {
                AppLanguage.URDU -> entry.urduTranslation.ifBlank { entry.arabicText }.ifBlank { entry.banglaTranslation }
                AppLanguage.ENGLISH -> entry.sharh.ifBlank { entry.arabicText }.ifBlank { entry.banglaTranslation }
                AppLanguage.BANGLA -> entry.banglaTranslation.ifBlank { entry.arabicText }
            }.take(140),
            settings = settings,
            onShowMessage = onShowMessage,
            onDismiss = { reportTargetEntry = null }
        )
    }

    packPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { packPendingDelete = null },
            title = {
                Text(
                    text = when (appLang) {
                        AppLanguage.URDU -> "آف لائن پیکیج حذف کریں؟"
                        AppLanguage.ENGLISH -> "Delete Offline Book?"
                        else -> "অফলাইন কিতাব মুছবেন?"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = when (appLang) {
                        AppLanguage.URDU -> "${target.localizedTitle(appLang)} کا ڈاؤن لوڈ شدہ ڈیٹا فون سے حذف ہو جائے گا۔ آپ بعد میں دوبارہ ڈاؤن لوڈ کر سکتے ہیں۔"
                        AppLanguage.ENGLISH -> "Downloaded data for ${target.localizedTitle(appLang)} will be removed to free up space. You can re-download anytime."
                        else -> "${target.localizedTitle(appLang)}-এর ডাউনলোডকৃত হাদিসগুলো ফোন থেকে মুছে স্টোরেজ খালি করা হবে। প্রয়োজনে পরে আবার ডাউনলোড করতে পারবেন।"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePack(target)
                        if (selectedCollection?.collectionId == target.collectionId) {
                            selectedCollection = null
                            selectedDynamicSection = null
                            showAllDownloadedForCollection = false
                        }
                        packPendingDelete = null
                    },
                    modifier = Modifier.testTag("hadith_confirm_delete_btn")
                ) {
                    Text(
                        text = when (appLang) {
                            AppLanguage.URDU -> "حذف کریں"
                            AppLanguage.ENGLISH -> "Delete"
                            else -> "মুছে ফেলুন"
                        },
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { packPendingDelete = null }) {
                    Text(
                        text = when (appLang) {
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                            else -> "বাতিল"
                        }
                    )
                }
            }
        )
    }

    noteTargetEntry?.let { target ->
        val noteKey = "hadith:${target.hadithId}"
        val numLabel = target.hadithNumber.trimStart('0').ifBlank { target.hadithNumber }
        AlertDialog(
            onDismissRequest = { noteTargetEntry = null },
            title = {
                Text(
                    text = when (appLang) {
                        AppLanguage.URDU -> "ذاتی نوٹ — #${numLabel}"
                        AppLanguage.ENGLISH -> "Study Note — #${numLabel}"
                        AppLanguage.BANGLA -> "ব্যক্তিগত নোট — #${numLabel}"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = {
                        Text(
                            when (appLang) {
                                AppLanguage.URDU -> "اس حدیث کے متعلق اپنا نوٹ لکھیں..."
                                AppLanguage.ENGLISH -> "Write your note or reflection..."
                                AppLanguage.BANGLA -> "এই হাদিস সম্পর্কে আপনার নোট লিখুন..."
                            }
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hadith_note_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveStudyNote(noteKey, noteDraft)
                        noteTargetEntry = null
                    },
                    modifier = Modifier.testTag("hadith_note_save_btn")
                ) {
                    Text(
                        text = when (appLang) {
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
                    if (!studyNotes[noteKey].isNullOrBlank()) {
                        TextButton(
                            onClick = {
                                onSaveStudyNote(noteKey, "")
                                noteTargetEntry = null
                            }
                        ) {
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> "حذف"
                                    AppLanguage.ENGLISH -> "Delete"
                                    AppLanguage.BANGLA -> "মুছুন"
                                },
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    TextButton(onClick = { noteTargetEntry = null }) {
                        Text(
                            text = when (appLang) {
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

    val listBottomPadding = if (isEmbeddedTab) 96.dp else 24.dp

    val titleText = when {
        selectedDynamicSection != null -> selectedDynamicSection!!.volume.ifBlank { selectedDynamicSection!!.chapterId }
        selectedBab != null -> selectedBab!!.localizedTitle(appLang)
        selectedChapter != null -> selectedChapter!!.localizedTitle(appLang)
        selectedCollection != null -> selectedCollection!!.localizedTitle(appLang)
        else -> when (appLang) {
            AppLanguage.URDU -> "حدیث لائبریری"
            AppLanguage.ENGLISH -> "Hadith Library"
            else -> "হাদিস লাইব্রেরি"
        }
    }

    val offlineBooks = remember(collections, collectionCounts) {
        collections.filter { !it.isDownloadable || (collectionCounts[it.collectionId] ?: 0) > 0 }
    }
    val canonicalOnlineBooks = remember(collections) {
        collections.filter { it.isDownloadable }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .then(if (!isEmbeddedTab) Modifier.navigationBarsPadding() else Modifier)
            .widthIn(max = 760.dp)
            .padding(horizontal = 16.dp)
    ) {
        // Clean Header — automatically follows Settings language (no redundant BN/UR switch clutter)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            if (selectedCollection != null || !isEmbeddedTab) {
                IconButton(onClick = handleBack, modifier = Modifier.testTag("hadith_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = when (appLang) {
                            AppLanguage.URDU -> "واپس جائیں"
                            AppLanguage.ENGLISH -> "Go back"
                            AppLanguage.BANGLA -> "পেছনে যান"
                        },
                        tint = colors.titleText
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.titleText
                )
                Text(
                    text = when (translationLang) {
                        HadithTranslationLanguage.URDU -> when (appLang) {
                            AppLanguage.URDU -> "عربی متن + اردو ترجمہ (سیٹنگز کے مطابق)"
                            AppLanguage.ENGLISH -> "Arabic text + Urdu translation (from Settings)"
                            AppLanguage.BANGLA -> "আরবি মূল + উর্দু অনুবাদ (সেটিংস অনুযায়ী)"
                        }
                        HadithTranslationLanguage.ENGLISH -> when (appLang) {
                            AppLanguage.URDU -> "عربی متن + انگریزی ترجمہ (سیٹنگز کے مطابق)"
                            AppLanguage.ENGLISH -> "Arabic text + English translation (from Settings)"
                            AppLanguage.BANGLA -> "আরবি মূল + ইংরেজি অনুবাদ (সেটিংস অনুযায়ী)"
                        }
                        HadithTranslationLanguage.BANGLA -> when (appLang) {
                            AppLanguage.URDU -> "عربی متن + بنگلہ ترجمہ (سیٹنگز کے مطابق)"
                            AppLanguage.ENGLISH -> "Arabic text + Bangla translation (from Settings)"
                            AppLanguage.BANGLA -> "আরবি মূল + বাংলা অনুবাদ (সেটিংস অনুযায়ী)"
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
            if (selectedCollection == null) {
                IconButton(
                    onClick = onCheckOnlinePacks,
                    enabled = !isCheckingPacks,
                    modifier = Modifier.testTag("hadith_check_online_btn")
                ) {
                    if (isCheckingPacks) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.primaryAccent
                        )
                    } else {
                        Icon(
                            Icons.Filled.CloudSync,
                            contentDescription = when (appLang) {
                            AppLanguage.URDU -> "آن لائن پیک چیک کریں"
                            AppLanguage.ENGLISH -> "Check online packs"
                            AppLanguage.BANGLA -> "অনলাইন প্যাক যাচাই করুন"
                        },
                            tint = colors.primaryAccent
                        )
                    }
                }
            }
        }

        if (selectedCollection == null) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    if (it.isBlank()) {
                        searchResults = emptyList()
                        hasSearched = false
                    }
                },
                placeholder = {
                    Text(
                        when (appLang) {
                            AppLanguage.URDU -> "حدیث نمبر یا لفظ سے تلاش کریں"
                            AppLanguage.ENGLISH -> "Search by hadith number or keyword"
                            AppLanguage.BANGLA -> "হাদিস নম্বর বা শব্দ দিয়ে খুঁজুন"
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        Text(
                            text = when (appLang) {
                                AppLanguage.URDU -> "تلاش"
                                AppLanguage.ENGLISH -> "Search"
                                AppLanguage.BANGLA -> "খুঁজুন"
                            },
                            color = colors.primaryAccent,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    scope.launch {
                                        searchResults = onSearchEntries(searchQuery)
                                        hasSearched = true
                                    }
                                }
                                .padding(horizontal = 8.dp)
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hadith_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Quick Topic / Heart-State Filter Chips (runs real FTS/keyword search)
            val moodTopics = remember(appLang) {
                listOf(
                    when (appLang) {
                        AppLanguage.URDU -> "صبر"
                        AppLanguage.ENGLISH -> "patience"
                        AppLanguage.BANGLA -> "সবর"
                    } to when (appLang) {
                        AppLanguage.URDU -> "صبر"
                        AppLanguage.ENGLISH -> "Patience"
                        AppLanguage.BANGLA -> "সবর"
                    },
                    when (appLang) {
                        AppLanguage.URDU -> "دعا"
                        AppLanguage.ENGLISH -> "dua"
                        AppLanguage.BANGLA -> "দোয়া"
                    } to when (appLang) {
                        AppLanguage.URDU -> "دعا"
                        AppLanguage.ENGLISH -> "Dua"
                        AppLanguage.BANGLA -> "দোয়া"
                    },
                    when (appLang) {
                        AppLanguage.URDU -> "رزق"
                        AppLanguage.ENGLISH -> "rizq"
                        AppLanguage.BANGLA -> "রিযিক"
                    } to when (appLang) {
                        AppLanguage.URDU -> "رزق"
                        AppLanguage.ENGLISH -> "Rizq"
                        AppLanguage.BANGLA -> "রিযিক"
                    },
                    when (appLang) {
                        AppLanguage.URDU -> "والدین"
                        AppLanguage.ENGLISH -> "parents"
                        AppLanguage.BANGLA -> "পিতা-মাতা"
                    } to when (appLang) {
                        AppLanguage.URDU -> "والدین"
                        AppLanguage.ENGLISH -> "Parents"
                        AppLanguage.BANGLA -> "পিতা-মাতা"
                    },
                    when (appLang) {
                        AppLanguage.URDU -> "توکل"
                        AppLanguage.ENGLISH -> "trust"
                        AppLanguage.BANGLA -> "তাওয়াক্কুল"
                    } to when (appLang) {
                        AppLanguage.URDU -> "توکل"
                        AppLanguage.ENGLISH -> "Tawakkul"
                        AppLanguage.BANGLA -> "তাওয়াক্কুল"
                    },
                    when (appLang) {
                        AppLanguage.URDU -> "اخلاق"
                        AppLanguage.ENGLISH -> "character"
                        AppLanguage.BANGLA -> "আখলাক"
                    } to when (appLang) {
                        AppLanguage.URDU -> "اخلاق"
                        AppLanguage.ENGLISH -> "Akhlaq"
                        AppLanguage.BANGLA -> "আখলাক"
                    }
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                moodTopics.forEach { (queryKey, chipLabel) ->
                    val active = hasSearched && searchQuery.equals(queryKey, ignoreCase = true)
                    Surface(
                        onClick = {
                            if (active) {
                                searchQuery = ""
                                searchResults = emptyList()
                                hasSearched = false
                            } else {
                                searchQuery = queryKey
                                scope.launch {
                                    searchResults = onSearchEntries(queryKey)
                                    hasSearched = true
                                }
                            }
                        },
                        shape = androidx.compose.foundation.shape.CircleShape,
                        color = if (active) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hadith_mood_chip_$queryKey")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    "browse" to when (appLang) {
                        AppLanguage.URDU -> "کتابیں"
                        AppLanguage.ENGLISH -> "Books"
                        AppLanguage.BANGLA -> "কিতাবসমূহ"
                    },
                    "bookmarks" to when (appLang) {
                        AppLanguage.URDU -> "محفوظ (${bookmarks.size})"
                        AppLanguage.ENGLISH -> "Saved (${bookmarks.size})"
                        AppLanguage.BANGLA -> "বুকমার্ক (${bookmarks.size})"
                    },
                    "history" to when (appLang) {
                        AppLanguage.URDU -> "حالیہ (${readingStates.size})"
                        AppLanguage.ENGLISH -> "Recent (${readingStates.size})"
                        AppLanguage.BANGLA -> "সর্বশেষ (${readingStates.size})"
                    }
                )
                tabs.forEach { (key, label) ->
                    val active = activeTab == key
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) colors.secondaryAccent.copy(alpha = 0.18f) else colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, if (active) colors.secondaryAccent else colors.glassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clickable { activeTab = key }
                            .testTag("hadith_tab_$key")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                            color = if (active) colors.secondaryAccent else colors.titleText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (hasSearched && selectedCollection == null) {
            LazyColumn(
                contentPadding = PaddingValues(bottom = listBottomPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (searchResults.isEmpty()) {
                    item {
                        InfoBannerCard(
                            title = when (appLang) {
                                AppLanguage.URDU -> "کوئی نتیجہ نہیں ملا"
                                AppLanguage.ENGLISH -> "No Results Found"
                                AppLanguage.BANGLA -> "কোনো ফলাফল পাওয়া যায়নি"
                            },
                            note = when (appLang) {
                                AppLanguage.URDU -> "آف لائن کتب میں اس لفظ سے کوئی حدیث نہیں ملی۔"
                                AppLanguage.ENGLISH -> "No matching hadith was found in your offline books."
                                AppLanguage.BANGLA -> "অফলাইন হাদিসগুলোতে এই শব্দ দিয়ে কোনো ফলাফল মেলেনি।"
                            }
                        )
                    }
                } else {
                    items(searchResults, key = { it.hadithId }, contentType = { "hadith_entry" }) { entry ->
                        HadithEntryCard(
                            entry = entry,
                            preferredLang = translationLang,
                            appLang = appLang,
                            showBoth = settings.hadithShowBothTranslations,
                            arabicSizeSp = settings.hadithArabicFontSizeSp,
                            translationSizeSp = settings.hadithTranslationFontSizeSp,
                            bookmarked = entry.hadithId in bookmarkedIdSet,
                            highlightQuery = searchQuery,
                            personalNote = studyNotes["hadith:${entry.hadithId}"].orEmpty(),
                            onEditNote = {
                                noteDraft = studyNotes["hadith:${entry.hadithId}"].orEmpty()
                                noteTargetEntry = entry
                            },
                            onToggleBookmark = {
                                onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                            },
                            onShareCard = { payload -> shareCardPayload = payload },
                            onReportIssue = { reportTargetEntry = entry },
                            onTranslateEntry = onTranslateEntry
                        )
                    }
                }
            }
            return@Column
        }

        when {
            selectedDynamicSection != null && selectedCollection != null -> {
                val col = selectedCollection!!
                val sec = selectedDynamicSection!!
                LaunchedEffect(col.collectionId, sec.chapterId, sec.babId) {
                    onSaveLastRead(col.collectionId, sec.chapterId, sec.babId, "")
                }
                val entries by remember(col.collectionId, sec.chapterId, sec.babId) {
                    observeEntriesForBab(col.collectionId, sec.chapterId, sec.babId)
                }.collectAsState(initial = emptyList())
                val hasMissingRows = entries.any {
                    it.arabicText.isBlank() && it.banglaTranslation.isBlank() && it.urduTranslation.isBlank() && it.sharh.isBlank()
                }
                val filteredEntries = remember(entries, entryFilterMode) {
                    applyHadithEntryFilter(entries, entryFilterMode)
                }
                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        InfoBannerCard(
                            title = "${col.localizedTitle(appLang)} • ${sec.volume.ifBlank { sec.chapterId }}",
                            note = when (appLang) {
                                AppLanguage.URDU -> "${filteredEntries.size}/${entries.size} احادیث"
                                AppLanguage.ENGLISH -> "${filteredEntries.size}/${entries.size} Hadiths • Arabic text & translation"
                                AppLanguage.BANGLA -> "${filteredEntries.size}/${entries.size}টি হাদিস • আরবি মূল ও অনুবাদ"
                            }
                        )
                    }
                    if (entries.size > 1) {
                        item(key = "hadith_filter_dynamic") {
                            HadithEntryFilterRow(
                                activeFilter = entryFilterMode,
                                onSelectFilter = { entryFilterMode = it },
                                appLang = appLang
                            )
                        }
                    }
                    if (hasMissingRows && col.isDownloadable) {
                        item(key = "missing_text_banner_${sec.chapterId}") {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.Info, contentDescription = null, tint = colors.secondaryAccent, modifier = Modifier.size(20.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = when (appLang) {
                                                AppLanguage.URDU -> "بعض احادیث کا متن پیک میں خالی ہے"
                                                AppLanguage.ENGLISH -> "Some entries lack text in this pack"
                                                else -> "কিছু হাদিসের পাঠ মূল প্যাকে অনুপলব্ধ"
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = colors.titleText
                                        )
                                        Text(
                                            text = when (appLang) {
                                                AppLanguage.URDU -> "اوپن سورس پیک دوبارہ ڈاؤن لوڈ کر کے دیکھیں۔"
                                                AppLanguage.ENGLISH -> "Try re-downloading the pack to fetch updated text."
                                                else -> "আপডেটকৃত পাঠ আনতে প্যাকটি পুনরায় ডাউনলোড করে দেখতে পারেন।"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText
                                        )
                                    }
                                    TextButton(
                                        onClick = { onDownloadPack(col) },
                                        enabled = downloadingPackId != col.collectionId,
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            when (appLang) {
                                                AppLanguage.URDU -> "ری ڈاؤنلوڈ"
                                                AppLanguage.ENGLISH -> "Retry"
                                                else -> "পুনরায়"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            color = colors.primaryAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                    items(filteredEntries, key = { it.hadithId }, contentType = { "hadith_entry" }) { entry ->
                        HadithEntryCard(
                            entry = entry,
                            preferredLang = translationLang,
                            appLang = appLang,
                            showBoth = settings.hadithShowBothTranslations,
                            arabicSizeSp = settings.hadithArabicFontSizeSp,
                            translationSizeSp = settings.hadithTranslationFontSizeSp,
                            bookmarked = entry.hadithId in bookmarkedIdSet,
                            personalNote = studyNotes["hadith:${entry.hadithId}"].orEmpty(),
                            onEditNote = {
                                noteDraft = studyNotes["hadith:${entry.hadithId}"].orEmpty()
                                noteTargetEntry = entry
                            },
                            onToggleBookmark = {
                                onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                            },
                            onShareCard = { payload -> shareCardPayload = payload },
                            onReportIssue = { reportTargetEntry = entry },
                            onTranslateEntry = onTranslateEntry
                        )
                    }
                }
            }
            showAllDownloadedForCollection && selectedCollection != null -> {
                val col = selectedCollection!!
                val totalCount = collectionCounts[col.collectionId] ?: 0
                val entries by remember(col.collectionId, collectionLoadLimit) {
                    observeEntriesForCollectionPaged(col.collectionId, collectionLoadLimit)
                }.collectAsState(initial = emptyList())
                val filteredEntries = remember(entries, entryFilterMode) {
                    applyHadithEntryFilter(entries, entryFilterMode)
                }
                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        InfoBannerCard(
                            title = when (appLang) {
                                AppLanguage.URDU -> "${col.localizedTitle(appLang)} (${filteredEntries.size}/$totalCount)"
                                AppLanguage.ENGLISH -> "${col.localizedTitle(appLang)} (${filteredEntries.size}/$totalCount loaded)"
                                AppLanguage.BANGLA -> "${col.localizedTitle(appLang)} (${filteredEntries.size}/${totalCount}টি লোডকৃত)"
                            },
                            note = when (appLang) {
                                AppLanguage.URDU -> "اصل عربی + اردو، بنگلہ اور انگریزی ترجمہ • حوالہ: fawazahmed0/hadith-api (اوپن سورس CDN — مکتبۃ المدینہ کا آفیشل ایڈیشن نہیں)۔"
                                AppLanguage.ENGLISH -> "Original Arabic + Bangla, Urdu & English translations • Source: fawazahmed0/hadith-api (open-source CDN, not an official Maktaba-tul-Madina edition)."
                                AppLanguage.BANGLA -> "মূল আরবি + বাংলা, উর্দু ও ইংরেজি অনুবাদ • উৎস: fawazahmed0/hadith-api (ওপেন-সোর্স CDN — মাকতাবাতুল মদীনার অফিশিয়াল সংস্করণ নয়)।"
                            }
                        )
                    }
                    if (entries.size > 1) {
                        item(key = "hadith_filter_all") {
                            HadithEntryFilterRow(
                                activeFilter = entryFilterMode,
                                onSelectFilter = { entryFilterMode = it },
                                appLang = appLang
                            )
                        }
                    }
                    items(filteredEntries, key = { it.hadithId }, contentType = { "hadith_entry" }) { entry ->
                        HadithEntryCard(
                            entry = entry,
                            preferredLang = translationLang,
                            appLang = appLang,
                            showBoth = settings.hadithShowBothTranslations,
                            arabicSizeSp = settings.hadithArabicFontSizeSp,
                            translationSizeSp = settings.hadithTranslationFontSizeSp,
                            bookmarked = entry.hadithId in bookmarkedIdSet,
                            personalNote = studyNotes["hadith:${entry.hadithId}"].orEmpty(),
                            onEditNote = {
                                noteDraft = studyNotes["hadith:${entry.hadithId}"].orEmpty()
                                noteTargetEntry = entry
                            },
                            onToggleBookmark = {
                                onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                            },
                            onShareCard = { payload -> shareCardPayload = payload },
                            onReportIssue = { reportTargetEntry = entry },
                            onTranslateEntry = onTranslateEntry
                        )
                    }
                    if (totalCount > entries.size || entries.size >= collectionLoadLimit) {
                        item(key = "hadith_load_more") {
                            OutlinedButton(
                                onClick = { collectionLoadLimit += 60 },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("hadith_load_more_${col.collectionId}")
                            ) {
                                Text(
                                    text = when (appLang) {
                                        AppLanguage.URDU -> "مزید ۶۰ احادیث لوڈ کریں"
                                        AppLanguage.ENGLISH -> "Load 60 More Hadiths"
                                        else -> "আরও ৬০টি হাদিস লোড করুন"
                                    },
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            selectedBab != null && selectedChapter != null && selectedCollection != null -> {
                val col = selectedCollection!!
                val ch = selectedChapter!!
                val bab = selectedBab!!
                LaunchedEffect(col.collectionId, ch.chapterId, bab.babId) {
                    onSaveLastRead(col.collectionId, ch.chapterId, bab.babId, "")
                }
                val entries by remember(col.collectionId, ch.chapterId, bab.babId) {
                    observeEntriesForBab(col.collectionId, ch.chapterId, bab.babId)
                }.collectAsState(initial = emptyList())

                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (entries.isEmpty()) {
                        item {
                            val remote = remotePacks[col.collectionId]
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                InfoBannerCard(
                                    title = "${col.localizedTitle(appLang)} • ${bab.localizedTitle(appLang)}",
                                    note = col.localizedPublisherNote(appLang)
                                )
                                if (col.isDownloadable) {
                                    if (remote != null) {
                                        Button(
                                            onClick = { onDownloadPack(col) },
                                            enabled = downloadingPackId != col.collectionId,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                if (downloadingPackId == col.collectionId) {
                                                    when (appLang) {
                                                        AppLanguage.URDU -> "ڈاؤن لوڈ ہو رہا ہے..."
                                                        AppLanguage.ENGLISH -> "Downloading..."
                                                        AppLanguage.BANGLA -> "ডাউনলোড হচ্ছে..."
                                                    }
                                                } else {
                                                    when (appLang) {
                                                        AppLanguage.URDU -> "آن لائن پیک ڈاؤن لوڈ کریں (${remote.entryCount} احادیث)"
                                                        AppLanguage.ENGLISH -> "Download Online Pack (${remote.entryCount} Hadiths)"
                                                        AppLanguage.BANGLA -> "অনলাইন প্যাক ডাউনলোড করুন (${remote.entryCount}টি হাদিস)"
                                                    }
                                                }
                                            )
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = onCheckOnlinePacks,
                                            enabled = !isCheckingPacks,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                if (isCheckingPacks) {
                                                    when (appLang) {
                                                        AppLanguage.URDU -> "چیک ہو رہا ہے..."
                                                        AppLanguage.ENGLISH -> "Checking..."
                                                        AppLanguage.BANGLA -> "যাচাই হচ্ছে..."
                                                    }
                                                } else {
                                                    when (appLang) {
                                                        AppLanguage.URDU -> "آن لائن پیک چیک کریں"
                                                        AppLanguage.ENGLISH -> "Check Online Packs"
                                                        AppLanguage.BANGLA -> "অনলাইন প্যাক চেক করুন"
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val filteredEntries = applyHadithEntryFilter(entries, entryFilterMode)
                        if (entries.size > 1) {
                            item(key = "hadith_filter_bab") {
                                HadithEntryFilterRow(
                                    activeFilter = entryFilterMode,
                                    onSelectFilter = { entryFilterMode = it },
                                    appLang = appLang
                                )
                            }
                        }
                        items(filteredEntries, key = { it.hadithId }, contentType = { "hadith_entry" }) { entry ->
                            HadithEntryCard(
                                entry = entry,
                                preferredLang = translationLang,
                                appLang = appLang,
                                showBoth = settings.hadithShowBothTranslations,
                                arabicSizeSp = settings.hadithArabicFontSizeSp,
                                translationSizeSp = settings.hadithTranslationFontSizeSp,
                                bookmarked = entry.hadithId in bookmarkedIdSet,
                                personalNote = studyNotes["hadith:${entry.hadithId}"].orEmpty(),
                                onEditNote = {
                                    noteDraft = studyNotes["hadith:${entry.hadithId}"].orEmpty()
                                    noteTargetEntry = entry
                                },
                                onToggleBookmark = {
                                    onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                                },
                                onShareCard = { payload -> shareCardPayload = payload },
                                onReportIssue = { reportTargetEntry = entry },
                                onTranslateEntry = onTranslateEntry
                            )
                        }
                    }
                }
            }
            selectedChapter != null && selectedCollection != null -> {
                val ch = selectedChapter!!
                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ch.babs, key = { it.babId }, contentType = { "hadith_bab" }) { bab ->
                        val localReady = !bab.comingSoon || (collectionCounts[selectedCollection!!.collectionId] ?: 0) > 0
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedBab = bab }
                                .testTag("hadith_bab_${bab.babId}"),
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = colors.secondaryAccent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bab.localizedTitle(appLang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.titleText
                                    )
                                }
                                StatusPill(
                                    label = if (localReady) {
                                        when (appLang) {
                                            AppLanguage.URDU -> "دستیاب"
                                            AppLanguage.ENGLISH -> "Ready"
                                            AppLanguage.BANGLA -> "প্রস্তুত"
                                        }
                                    } else {
                                        when (appLang) {
                                            AppLanguage.URDU -> "پیک"
                                            AppLanguage.ENGLISH -> "Online"
                                            AppLanguage.BANGLA -> "অনলাইন"
                                        }
                                    },
                                    isReady = localReady
                                )
                            }
                        }
                    }
                }
            }
            selectedCollection != null -> {
                val col = selectedCollection!!
                val localCount = collectionCounts[col.collectionId] ?: 0
                val remotePack = remotePacks[col.collectionId]
                val isDownloading = downloadingPackId == col.collectionId
                val sectionSummaries by remember(col.collectionId) {
                    observeSectionSummaries(col.collectionId)
                }.collectAsState(initial = emptyList())
                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        InfoBannerCard(
                            title = col.localizedTitle(appLang),
                            note = "${col.localizedCompiler(appLang)}\n${col.localizedPublisherNote(appLang)}"
                        )
                    }
                    if (localCount > 0) {
                        item(key = "collection_search_bar") {
                            OutlinedTextField(
                                value = inBookQuery,
                                onValueChange = {
                                    inBookQuery = it
                                    if (it.isBlank()) {
                                        inBookResults = emptyList()
                                        hasInBookSearched = false
                                    }
                                },
                                placeholder = {
                                    Text(
                                        when (appLang) {
                                            AppLanguage.URDU -> "اس کتاب میں حدیث نمبر یا لفظ تلاش کریں"
                                            AppLanguage.ENGLISH -> "Search within this book (# or keyword)"
                                            else -> "এই কিতাবের ভেতর হাদিস নম্বর বা শব্দ খুঁজুন"
                                        }
                                    )
                                },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (inBookQuery.isNotBlank()) {
                                        Text(
                                            text = if (isUrduUi) "تلاش" else if (appLang == AppLanguage.ENGLISH) "Go" else "খুঁজুন",
                                            color = colors.primaryAccent,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable {
                                                    scope.launch {
                                                        inBookResults = onSearchCollectionEntries(col.collectionId, inBookQuery)
                                                        hasInBookSearched = true
                                                    }
                                                }
                                                .padding(horizontal = 8.dp)
                                        )
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hadith_collection_search_input")
                            )
                        }
                    }
                    if (hasInBookSearched) {
                        if (inBookResults.isEmpty()) {
                            item {
                                InfoBannerCard(
                                    title = when (appLang) {
                                        AppLanguage.URDU -> "کوئی نتیجہ نہیں ملا"
                                        AppLanguage.ENGLISH -> "No Results Found"
                                        AppLanguage.BANGLA -> "কোনো ফলাফল পাওয়া যায়নি"
                                    },
                                    note = when (appLang) {
                                        AppLanguage.URDU -> "اس کتاب میں کوئی مطابقت نہیں ملی۔"
                                        AppLanguage.ENGLISH -> "No matching hadith was found in this book."
                                        AppLanguage.BANGLA -> "এই কিতাবে এই শব্দ বা নম্বরে কোনো হাদিস মেলেনি।"
                                    }
                                )
                            }
                        } else {
                            items(inBookResults, key = { "inbook_${it.hadithId}" }, contentType = { "hadith_entry" }) { entry ->
                                HadithEntryCard(
                                    entry = entry,
                                    preferredLang = translationLang,
                                    appLang = appLang,
                                    showBoth = settings.hadithShowBothTranslations,
                                    arabicSizeSp = settings.hadithArabicFontSizeSp,
                                    translationSizeSp = settings.hadithTranslationFontSizeSp,
                                    bookmarked = entry.hadithId in bookmarkedIdSet,
                                    highlightQuery = inBookQuery,
                                    personalNote = studyNotes["hadith:${entry.hadithId}"].orEmpty(),
                                    onEditNote = {
                                        noteDraft = studyNotes["hadith:${entry.hadithId}"].orEmpty()
                                        noteTargetEntry = entry
                                    },
                                    onToggleBookmark = {
                                        onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                                    },
                                    onShareCard = { payload -> shareCardPayload = payload },
                                    onReportIssue = { reportTargetEntry = entry },
                                    onTranslateEntry = onTranslateEntry
                                )
                            }
                        }
                    } else {
                        if (col.isDownloadable) {
                            if (localCount > 0) {
                                item(key = "downloaded_actions_row") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { showAllDownloadedForCollection = true },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("hadith_open_all_${col.collectionId}")
                                        ) {
                                            Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                when (appLang) {
                                                    AppLanguage.URDU -> "سب پڑھیں ($localCount)"
                                                    AppLanguage.ENGLISH -> "Browse All ($localCount)"
                                                    else -> "সব একসাথে ($localCount)"
                                                }
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { packPendingDelete = col },
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("hadith_delete_in_book_${col.collectionId}")
                                        ) {
                                            Icon(
                                                Icons.Filled.DeleteOutline,
                                                contentDescription = when (appLang) {
                                                AppLanguage.URDU -> "پیک حذف کریں"
                                                AppLanguage.ENGLISH -> "Delete pack"
                                                AppLanguage.BANGLA -> "প্যাক মুছুন"
                                            },
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                item(key = "hadith_lang_translation_chips") {
                                    val tStatus = translationStatuses[col.collectionId]
                                        ?: HadithPackDownloadManager.HadithTranslationStatus()
                                    val activeProg = if (isDownloading && downloadProgress?.collectionId == col.collectionId) downloadProgress else null
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = when (appLang) {
                                                    AppLanguage.URDU -> "ترجمہ پیک"
                                                    AppLanguage.ENGLISH -> "Translations"
                                                    AppLanguage.BANGLA -> "অনুবাদ প্যাক"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.mutedText
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                listOf(
                                                    Triple("BN", AppLanguage.BANGLA, tStatus.hasBn),
                                                    Triple("UR", AppLanguage.URDU, tStatus.hasUr),
                                                    Triple("EN", AppLanguage.ENGLISH, tStatus.hasEn)
                                                ).forEach { (code, targetLang, isReady) ->
                                                    val hasRemoteUrl = when (targetLang) {
                                                        AppLanguage.BANGLA -> !remotePack?.banglaUrl.isNullOrBlank()
                                                        AppLanguage.URDU -> !remotePack?.urduUrl.isNullOrBlank()
                                                        AppLanguage.ENGLISH -> !remotePack?.englishUrl.isNullOrBlank() || remotePack?.isAhmedBasetFormat == true
                                                    }
                                                    if (isReady || hasRemoteUrl) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .minimumInteractiveComponentSize()
                                                                .clickable(enabled = !isDownloading) {
                                                                    onDownloadTranslation(col, targetLang)
                                                                }
                                                                .testTag("hadith_tr_chip_${col.collectionId}_${code.lowercase()}")
                                                        ) {
                                                            Surface(
                                                                shape = RoundedCornerShape(999.dp),
                                                                color = if (isReady) {
                                                                    colors.doneAccent.copy(alpha = 0.16f)
                                                                } else {
                                                                    colors.primaryAccent.copy(alpha = 0.12f)
                                                                },
                                                                border = BorderStroke(
                                                                    0.8.dp,
                                                                    if (isReady) colors.doneAccent.copy(alpha = 0.5f)
                                                                    else colors.primaryAccent.copy(alpha = 0.35f)
                                                                )
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = if (isReady) Icons.Filled.Check else Icons.Filled.CloudDownload,
                                                                        contentDescription = null,
                                                                        tint = if (isReady) colors.doneAccent else colors.primaryAccent,
                                                                        modifier = Modifier.size(12.dp)
                                                                    )
                                                                    Text(
                                                                        text = code,
                                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                                            fontSize = 10.sp,
                                                                            fontWeight = FontWeight.ExtraBold
                                                                        ),
                                                                        color = if (isReady) colors.doneAccent else colors.primaryAccent
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (activeProg != null) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = activeProg.stageBn,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.titleText,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = "${activeProg.downloadedPercent}%",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = colors.primaryAccent
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { (activeProg.downloadedPercent / 100f).coerceIn(0f, 1f) },
                                                    color = colors.primaryAccent,
                                                    trackColor = colors.glassBorder,
                                                    modifier = Modifier.fillMaxWidth().height(5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (localCount == 0) {
                                item {
                                    if (remotePack != null) {
                                        val activeProg = if (isDownloading && downloadProgress?.collectionId == col.collectionId) downloadProgress else null
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { onDownloadPack(col) },
                                                enabled = !isDownloading,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = colors.primaryAccent,
                                                    contentColor = colors.primaryAccent.contrastOnAccent()
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("hadith_download_${col.collectionId}")
                                            ) {
                                                if (isDownloading) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(18.dp),
                                                        strokeWidth = 2.dp,
                                                        color = colors.primaryAccent.contrastOnAccent()
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    val pctLabel = activeProg?.let {
                                                        when (appLang) {
                                                            AppLanguage.URDU -> "ڈاؤن لوڈ: ${it.downloadedPercent}% • باقی: ${it.remainingPercent}%"
                                                            AppLanguage.ENGLISH -> "Downloading: ${it.downloadedPercent}% • Left: ${it.remainingPercent}%"
                                                            AppLanguage.BANGLA -> "ডাউনলোড: ${it.downloadedPercent}% • বাকি: ${it.remainingPercent}%"
                                                        }
                                                    } ?: when (appLang) {
                                                        AppLanguage.URDU -> "ڈاؤن لوڈ ہو رہا ہے..."
                                                        AppLanguage.ENGLISH -> "Downloading..."
                                                        AppLanguage.BANGLA -> "ডাউনলোড হচ্ছে..."
                                                    }
                                                    Text(pctLabel)
                                                } else {
                                                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        when (appLang) {
                                                            AppLanguage.URDU -> "ڈاؤن لوڈ کریں (${remotePack.entryCount} احادیث)"
                                                            AppLanguage.ENGLISH -> "Download (${remotePack.entryCount} hadiths)"
                                                            AppLanguage.BANGLA -> "ডাউনলোড করুন (${remotePack.entryCount}টি হাদিস)"
                                                        }
                                                    )
                                                }
                                            }
                                            if (activeProg != null) {
                                                LiquidGlassCard(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("hadith_download_progress_card"),
                                                    cornerRadius = 14.dp,
                                                    contentPadding = PaddingValues(12.dp)
                                                ) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = activeProg.stageBn,
                                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                                color = colors.titleText,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            Text(
                                                                text = when (appLang) {
                                                                AppLanguage.URDU -> "${activeProg.downloadedPercent}% (باقی ${activeProg.remainingPercent}%)"
                                                                AppLanguage.ENGLISH -> "${activeProg.downloadedPercent}% (${activeProg.remainingPercent}% left)"
                                                                AppLanguage.BANGLA -> "${activeProg.downloadedPercent}% (বাকি ${activeProg.remainingPercent}%)"
                                                            },
                                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                color = colors.primaryAccent
                                                            )
                                                        }
                                                        LinearProgressIndicator(
                                                            progress = { (activeProg.downloadedPercent / 100f).coerceIn(0f, 1f) },
                                                            color = colors.primaryAccent,
                                                            trackColor = colors.glassBorder,
                                                            modifier = Modifier.fillMaxWidth().height(6.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = onCheckOnlinePacks,
                                            enabled = !isCheckingPacks,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("hadith_check_${col.collectionId}")
                                        ) {
                                            Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                if (isCheckingPacks) {
                                                    when (appLang) {
                                                        AppLanguage.URDU -> "چیک ہو رہا ہے..."
                                                        AppLanguage.ENGLISH -> "Checking..."
                                                        AppLanguage.BANGLA -> "যাচাই হচ্ছে..."
                                                    }
                                                } else {
                                                    when (appLang) {
                                                        AppLanguage.URDU -> "آن لائن پیک چیک کریں"
                                                        AppLanguage.ENGLISH -> "Check Online Packs"
                                                        AppLanguage.BANGLA -> "অনলাইন প্যাক চেক করুন"
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (col.isDownloadable && sectionSummaries.isNotEmpty()) {
                            item(key = "dynamic_sections_header") {
                                Text(
                                    text = when (appLang) {
                                        AppLanguage.URDU -> "ابواب و فصول (${sectionSummaries.size})"
                                        AppLanguage.ENGLISH -> "Downloaded Chapters (${sectionSummaries.size})"
                                        else -> "অধ্যায় ও বাবসমূহ (${sectionSummaries.size}টি)"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.primaryAccent,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(sectionSummaries, key = { "${it.chapterId}_${it.babId}" }, contentType = { "hadith_section" }) { sec ->
                                LiquidGlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedDynamicSection = sec }
                                        .testTag("hadith_dynamic_sec_${sec.chapterId}"),
                                    cornerRadius = 16.dp,
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = sec.volume.ifBlank { sec.chapterId },
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.titleText
                                            )
                                        }
                                        StatusPill(
                                            label = if (isUrduUi) "${sec.count} احادیث" else if (appLang == AppLanguage.ENGLISH) "${sec.count} Hadiths" else "${sec.count}টি হাদিস",
                                            isReady = true
                                        )
                                    }
                                }
                            }
                        } else {
                            items(col.chapters, key = { it.chapterId }, contentType = { "hadith_chapter" }) { ch ->
                                val localReady = !ch.comingSoon || localCount > 0
                                LiquidGlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedChapter = ch }
                                        .testTag("hadith_chapter_${ch.chapterId}"),
                                    cornerRadius = 16.dp,
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ch.localizedTitle(appLang),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.titleText
                                            )
                                        }
                                        StatusPill(
                                            label = if (localReady) {
                                                when (appLang) {
                                                    AppLanguage.URDU -> "دستیاب"
                                                    AppLanguage.ENGLISH -> "Offline"
                                                    AppLanguage.BANGLA -> "অফলাইন"
                                                }
                                            } else {
                                                when (appLang) {
                                                    AppLanguage.URDU -> "آن لائن"
                                                    AppLanguage.ENGLISH -> "Online Pack"
                                                    AppLanguage.BANGLA -> "অনলাইন প্যাক"
                                                }
                                            },
                                            isReady = localReady
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            activeTab == "bookmarks" -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (bookmarks.isEmpty()) {
                        item {
                            InfoBannerCard(
                                title = when (appLang) {
                                    AppLanguage.URDU -> "کوئی بک مارک نہیں"
                                    AppLanguage.ENGLISH -> "No Bookmarks Yet"
                                    AppLanguage.BANGLA -> "কোনো হাদিস বুকমার্ক নেই"
                                },
                                note = when (appLang) {
                                    AppLanguage.URDU -> "کسی بھی حدیث کو محفوظ کرنے کے لیے بک مارک آئیکن دبائیں۔"
                                    AppLanguage.ENGLISH -> "Tap the bookmark icon on any hadith to save it here."
                                    AppLanguage.BANGLA -> "যেকোনো হাদিস সংরক্ষণ করতে বুকমার্ক আইকনে ট্যাপ করুন।"
                                }
                            )
                        }
                    } else {
                        items(bookmarks, key = { it.hadithId }, contentType = { "hadith_bookmark" }) { bm ->
                            val bmCol = collections.firstOrNull { it.collectionId == bm.collectionId }
                            val bmNote = studyNotes["hadith:${bm.hadithId}"].orEmpty()
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (bmCol != null) {
                                            val ch = bmCol.chapters.firstOrNull { it.chapterId == bm.chapterId }
                                            val bab = ch?.babs?.firstOrNull { it.babId == bm.babId }
                                            if (ch != null && bab != null) {
                                                selectedChapter = ch
                                                selectedBab = bab
                                                selectedDynamicSection = null
                                            } else {
                                                selectedChapter = null
                                                selectedBab = null
                                                selectedDynamicSection = HadithSectionSummary(
                                                    chapterId = bm.chapterId,
                                                    babId = bm.babId,
                                                    volume = bm.titleBn.ifBlank { bm.chapterId },
                                                    count = 0
                                                )
                                                skipNextDynamicReset = selectedCollection?.collectionId != bmCol.collectionId
                                            }
                                            selectedCollection = bmCol
                                            activeTab = "browse"
                                        }
                                    }
                                    .testTag("hadith_bookmark_item_${bm.hadithId}"),
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = colors.secondaryAccent)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = bmCol?.localizedTitle(appLang) ?: bm.collectionId,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = colors.titleText
                                        )
                                        Text(
                                            text = "#${bm.titleBn.trimStart('0').ifBlank { bm.hadithId }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
                                        if (bmNote.isNotBlank()) {
                                            Text(
                                                text = bmNote,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.primaryAccent,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            onToggleBookmark(bm.hadithId, bm.collectionId, bm.chapterId, bm.babId, bm.titleBn)
                                        },
                                        modifier = Modifier.testTag("hadith_remove_bookmark_${bm.hadithId}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = when (appLang) {
                                                AppLanguage.URDU -> "بک مارک ہٹائیں"
                                                AppLanguage.ENGLISH -> "Remove bookmark"
                                                AppLanguage.BANGLA -> "বুকমার্ক সরান"
                                            },
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            activeTab == "history" -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (readingStates.isEmpty()) {
                        item {
                            InfoBannerCard(
                                title = when (appLang) {
                                    AppLanguage.URDU -> "حالیہ مطالعہ خالی ہے"
                                    AppLanguage.ENGLISH -> "No Reading History"
                                    AppLanguage.BANGLA -> "সর্বশেষ পঠিত তালিকা খালি"
                                },
                                note = when (appLang) {
                                    AppLanguage.URDU -> "کتاب کھولنے پر آخری مقام یہاں محفوظ رہے گا۔"
                                    AppLanguage.ENGLISH -> "Your last read location will be saved here automatically."
                                    AppLanguage.BANGLA -> "যেকোনো কিতাব বা অধ্যায় খুললে সর্বশেষ অবস্থান এখানে সংরক্ষিত থাকবে।"
                                }
                            )
                        }
                    } else {
                        items(readingStates, key = { it.collectionId }, contentType = { "hadith_history" }) { state ->
                            val col = collections.firstOrNull { it.collectionId == state.collectionId }
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (col != null) {
                                            selectedCollection = col
                                            selectedChapter = col.chapters.firstOrNull { it.chapterId == state.lastChapterId }
                                            selectedBab = selectedChapter?.babs?.firstOrNull { it.babId == state.lastBabId }
                                        }
                                    },
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.History, contentDescription = null, tint = colors.primaryAccent)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = col?.localizedTitle(appLang) ?: state.collectionId,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.titleText
                                        )
                                        Text(state.lastChapterId, style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val lastReadState = readingStates.firstOrNull()
                    val lastReadCol = lastReadState?.let { st -> collections.firstOrNull { it.collectionId == st.collectionId } }
                    if (lastReadState != null && lastReadCol != null && downloadingPackId == null) {
                        item(key = "hadith_continue_last_read", contentType = "hadith_continue_card") {
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedCollection = lastReadCol
                                        val ch = lastReadCol.chapters.firstOrNull { it.chapterId == lastReadState.lastChapterId }
                                        val bab = ch?.babs?.firstOrNull { it.babId == lastReadState.lastBabId }
                                        if (ch != null && bab != null) {
                                            selectedChapter = ch
                                            selectedBab = bab
                                            selectedDynamicSection = null
                                        } else if (lastReadState.lastChapterId.isNotBlank()) {
                                            selectedChapter = null
                                            selectedBab = null
                                            selectedDynamicSection = HadithSectionSummary(
                                                chapterId = lastReadState.lastChapterId,
                                                babId = lastReadState.lastBabId,
                                                volume = lastReadState.lastChapterId,
                                                count = 0
                                            )
                                            skipNextDynamicReset = true
                                        }
                                    }
                                    .testTag("hadith_continue_last_read_card"),
                                cornerRadius = 16.dp,
                                borderColor = colors.doneAccent.copy(alpha = 0.42f),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.History,
                                        contentDescription = null,
                                        tint = colors.doneAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = when (appLang) {
                                                AppLanguage.URDU -> "مطالعہ جاری رکھیں"
                                                AppLanguage.ENGLISH -> "Continue Last Read"
                                                AppLanguage.BANGLA -> "পড়া চালিয়ে যান"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = colors.doneAccent
                                        )
                                        Text(
                                            text = lastReadCol.localizedTitle(appLang),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = colors.titleText
                                        )
                                    }
                                    StatusPill(
                                        label = lastReadState.lastChapterId.ifBlank {
                                            when (appLang) {
                                                AppLanguage.URDU -> "جاری"
                                                AppLanguage.ENGLISH -> "Resume"
                                                AppLanguage.BANGLA -> "খুলুন"
                                            }
                                        },
                                        isReady = true
                                    )
                                }
                            }
                        }
                    }
                    if (downloadingPackId != null && downloadProgress != null) {
                        val dlCol = collections.firstOrNull { it.collectionId == downloadingPackId }
                        item(key = "hadith_active_download_banner") {
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hadith_active_download_banner"),
                                cornerRadius = 16.dp,
                                strongSurface = true,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val dlTitle = dlCol?.localizedTitle(appLang) ?: downloadProgress.collectionId.replace('_', ' ').replaceFirstChar { it.uppercase() }
                                        Text(
                                            text = "$dlTitle • ${downloadProgress.stageBn}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.titleText,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = when (appLang) {
                                            AppLanguage.URDU -> "${downloadProgress.downloadedPercent}% / باقی ${downloadProgress.remainingPercent}%"
                                            AppLanguage.ENGLISH -> "${downloadProgress.downloadedPercent}% / ${downloadProgress.remainingPercent}% left"
                                            AppLanguage.BANGLA -> "${downloadProgress.downloadedPercent}% / বাকি ${downloadProgress.remainingPercent}%"
                                        },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = colors.primaryAccent
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (downloadProgress.downloadedPercent / 100f).coerceIn(0f, 1f) },
                                        color = colors.primaryAccent,
                                        trackColor = colors.glassBorder,
                                        modifier = Modifier.fillMaxWidth().height(6.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (!packStatusMessage.isNullOrBlank()) {
                        item {
                            InfoBannerCard(
                                title = when (appLang) {
                                    AppLanguage.URDU -> "آن لائن پیک اسٹیٹس"
                                    AppLanguage.ENGLISH -> "Online Pack Status"
                                    AppLanguage.BANGLA -> "অনলাইন প্যাক আপডেট"
                                },
                                note = packStatusMessage
                            )
                        }
                    }
                    val downloadedCanonical = offlineBooks.filter { (collectionCounts[it.collectionId] ?: 0) > 0 }
                    if (downloadedCanonical.isNotEmpty()) {
                        item {
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> "ڈاؤن لوڈ شدہ کتب"
                                    AppLanguage.ENGLISH -> "Downloaded Books"
                                    AppLanguage.BANGLA -> "ডাউনলোডকৃত কিতাবসমূহ"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.doneAccent,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                            )
                        }
                        items(downloadedCanonical, key = { it.collectionId }, contentType = { "hadith_col" }) { col ->
                            val localCount = collectionCounts[col.collectionId] ?: 0
                            HadithCollectionCard(
                                col = col,
                                appLang = appLang,
                                badgeText = when (appLang) {
                                    AppLanguage.URDU -> "$localCount احادیث"
                                    AppLanguage.ENGLISH -> "$localCount"
                                    AppLanguage.BANGLA -> "${localCount}টি"
                                },
                                isReady = true,
                                showDeleteAction = true,
                                onDeleteClick = { packPendingDelete = col },
                                onClick = { selectedCollection = col }
                            )
                        }
                    }
                    item {
                        val missingPackCount = canonicalOnlineBooks.count { (collectionCounts[it.collectionId] ?: 0) == 0 }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> "صحاح ستہ و مشکٰوۃ (آن لائن پیک)"
                                    AppLanguage.ENGLISH -> "Sihah Sittah & Mishkat (Online Packs)"
                                    AppLanguage.BANGLA -> "সিহাহ সিত্তাহ ও মিশকাত (অনলাইন ডাউনলোড)"
                                } + if (missingPackCount > 0) " ($missingPackCount)" else "",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.secondaryAccent,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (isCheckingPacks) {
                                    when (appLang) {
                                        AppLanguage.URDU -> "چیک..."
                                        AppLanguage.ENGLISH -> "Checking..."
                                        AppLanguage.BANGLA -> "যাচাই..."
                                    }
                                } else {
                                    when (appLang) {
                                        AppLanguage.URDU -> "چیک کریں"
                                        AppLanguage.ENGLISH -> "Check"
                                        AppLanguage.BANGLA -> "চেক করুন"
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryAccent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(enabled = !isCheckingPacks) { onCheckOnlinePacks() }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                    items(canonicalOnlineBooks.filter { (collectionCounts[it.collectionId] ?: 0) == 0 }, key = { "dl_${it.collectionId}" }, contentType = { "hadith_col" }) { col ->
                        val remote = remotePacks[col.collectionId]
                        val activeProg = if (downloadingPackId == col.collectionId && downloadProgress?.collectionId == col.collectionId) downloadProgress else null
                        HadithCollectionCard(
                            col = col,
                            appLang = appLang,
                            badgeText = when {
                                activeProg != null -> "${activeProg.downloadedPercent}%"
                                downloadingPackId == col.collectionId -> "..."
                                remote != null -> when (appLang) {
                                    AppLanguage.URDU -> "ڈاؤن لوڈ"
                                    AppLanguage.ENGLISH -> "Download"
                                    AppLanguage.BANGLA -> "ডাউনলোড"
                                }
                                else -> when (appLang) {
                                    AppLanguage.URDU -> "آن لائن"
                                    AppLanguage.ENGLISH -> "Online"
                                    AppLanguage.BANGLA -> "অপেক্ষমাণ"
                                }
                            },
                            isReady = remote != null,
                            onClick = { selectedCollection = col }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HadithCollectionCard(
    col: HadithCollectionMeta,
    appLang: AppLanguage,
    badgeText: String,
    isReady: Boolean,
    showDeleteAction: Boolean = false,
    onDeleteClick: () -> Unit = {},
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("hadith_collection_${col.collectionId}"),
        cornerRadius = 16.dp,
        strongSurface = true,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.MenuBook, contentDescription = col.localizedTitle(appLang), tint = colors.primaryAccent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = col.localizedTitle(appLang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.titleText,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(label = badgeText, isReady = isReady)
                if (showDeleteAction) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.testTag("hadith_delete_pack_${col.collectionId}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = when (appLang) {
                                AppLanguage.URDU -> "آف لائن پیک حذف کریں"
                                AppLanguage.ENGLISH -> "Delete offline pack"
                                AppLanguage.BANGLA -> "অফলাইন প্যাক মুছুন"
                            },
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = col.arabicTitle,
                    fontFamily = fonts.arabic,
                    fontSize = 17.sp,
                    color = colors.secondaryAccent,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(col.localizedCompiler(appLang), style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
        }
    }
}

@Composable
private fun HadithEntryCard(
    entry: HadithEntryEntity,
    preferredLang: HadithTranslationLanguage,
    appLang: AppLanguage = AppLanguage.BANGLA,
    showBoth: Boolean,
    arabicSizeSp: Float,
    translationSizeSp: Float,
    bookmarked: Boolean,
    highlightQuery: String = "",
    personalNote: String = "",
    onEditNote: (() -> Unit)? = null,
    onToggleBookmark: () -> Unit,
    onShareCard: (ShareCardPayload) -> Unit = {},
    onReportIssue: (() -> Unit)? = null,
    onTranslateEntry: (suspend (HadithEntryEntity, AppLanguage) -> String?)? = null
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isTranslating by remember(entry.hadithId) { mutableStateOf(false) }
    var translateError by remember(entry.hadithId) { mutableStateOf(false) }
    var localTranslatedText by remember(entry.hadithId, preferredLang) { mutableStateOf<String?>(null) }

    val targetLang = when (preferredLang) {
        HadithTranslationLanguage.ENGLISH -> AppLanguage.ENGLISH
        HadithTranslationLanguage.URDU -> AppLanguage.URDU
        HadithTranslationLanguage.BANGLA -> AppLanguage.BANGLA
    }

    val nonBlankLocalTranslation = localTranslatedText?.takeIf { it.isNotBlank() }
    val effectiveBn = if (targetLang == AppLanguage.BANGLA && nonBlankLocalTranslation != null) {
        nonBlankLocalTranslation
    } else entry.banglaTranslation
    val effectiveUr = if (targetLang == AppLanguage.URDU && nonBlankLocalTranslation != null) {
        nonBlankLocalTranslation
    } else entry.urduTranslation
    val effectiveEn = if (targetLang == AppLanguage.ENGLISH && nonBlankLocalTranslation != null) {
        nonBlankLocalTranslation
    } else entry.sharh

    val hasTargetTranslation = when (targetLang) {
        AppLanguage.BANGLA -> effectiveBn.isNotBlank()
        AppLanguage.URDU -> effectiveUr.isNotBlank()
        AppLanguage.ENGLISH -> effectiveEn.isNotBlank()
    }
    val hasAnySourceText = entry.arabicText.isNotBlank() ||
        effectiveBn.isNotBlank() ||
        effectiveUr.isNotBlank() ||
        effectiveEn.isNotBlank()

    val primaryTranslation = when (targetLang) {
        AppLanguage.BANGLA -> effectiveBn.ifBlank { effectiveEn }.ifBlank { effectiveUr }
        AppLanguage.URDU -> effectiveUr.ifBlank { effectiveBn }.ifBlank { effectiveEn }
        AppLanguage.ENGLISH -> effectiveEn.ifBlank { effectiveBn }.ifBlank { effectiveUr }
    }
    val displayNumber = entry.hadithNumber.trimStart('0').ifBlank { entry.hadithNumber }
    val shareText = buildString {
        appendLine("${entry.collectionNameBn} • #$displayNumber")
        if (entry.arabicText.isNotBlank()) {
            appendLine()
            appendLine(entry.arabicText)
        }
        if (primaryTranslation.isNotBlank()) {
            appendLine()
            appendLine(primaryTranslation)
        }
        if (entry.reference.isNotBlank()) append(entry.reference)
    }
    var showMoreMenu by remember(entry.hadithId) { mutableStateOf(false) }
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, strongSurface = true, contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${entry.collectionNameBn} • #$displayNumber",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = when (appLang) {
                            AppLanguage.URDU -> "حدیث بک مارک"
                            AppLanguage.ENGLISH -> "Bookmark Hadith"
                            AppLanguage.BANGLA -> "হাদিস বুকমার্ক"
                        },
                        tint = if (bookmarked) colors.secondaryAccent else colors.mutedText
                    )
                }
                Box {
                    IconButton(
                        onClick = { showMoreMenu = true },
                        modifier = Modifier.testTag("hadith_more_menu_btn_${entry.hadithId}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = when (appLang) {
                                AppLanguage.URDU -> "مزید اختیارات"
                                AppLanguage.ENGLISH -> "More options"
                                AppLanguage.BANGLA -> "আরও অপশন"
                            },
                            tint = colors.mutedText
                        )
                    }
                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    when (appLang) {
                                        AppLanguage.URDU -> "حدیث کاپی کریں"
                                        AppLanguage.ENGLISH -> "Copy hadith"
                                        AppLanguage.BANGLA -> "হাদিস কপি করুন"
                                    }
                                )
                            },
                            leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                ClipboardHelper.copyText(context, shareText)
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    when (appLang) {
                                        AppLanguage.URDU -> "تصویری کارڈ بنائیں"
                                        AppLanguage.ENGLISH -> "Share as image card"
                                        AppLanguage.BANGLA -> "ছবি কার্ড তৈরি করুন"
                                    }
                                )
                            },
                            leadingIcon = { Icon(Icons.Filled.Image, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                onShareCard(
                                    ShareCardPayload(
                                        title = "${entry.collectionNameBn} • #$displayNumber",
                                        arabic = entry.arabicText,
                                        body = primaryTranslation,
                                        source = entry.reference.ifBlank { entry.grading }
                                    )
                                )
                            },
                            modifier = Modifier.testTag("hadith_card_image_share_${entry.hadithId}")
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    when (appLang) {
                                        AppLanguage.URDU -> "متن شیئر کریں"
                                        AppLanguage.ENGLISH -> "Share text"
                                        AppLanguage.BANGLA -> "শেয়ার করুন"
                                    }
                                )
                            },
                            leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            },
                                            null
                                        )
                                    )
                                }.onFailure { err ->
                                    Log.w("HadithLibraryScreen", "Failed to share hadith", err)
                                }
                            }
                        )
                        if (onEditNote != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when (appLang) {
                                            AppLanguage.URDU -> "ذاتی نوٹ"
                                            AppLanguage.ENGLISH -> "Study note"
                                            AppLanguage.BANGLA -> "ব্যক্তিগত নোট"
                                        }
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.EditNote,
                                        contentDescription = null,
                                        tint = if (personalNote.isNotBlank()) colors.primaryAccent else colors.mutedText
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onEditNote()
                                },
                                modifier = Modifier.testTag("hadith_note_btn_${entry.hadithId}")
                            )
                        }
                        if (onReportIssue != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when (appLang) {
                                            AppLanguage.URDU -> "غلطی کی رپورٹ کریں"
                                            AppLanguage.ENGLISH -> "Report an Issue"
                                            AppLanguage.BANGLA -> "ভুল রিপোর্ট করুন"
                                        }
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Flag,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706)
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onReportIssue()
                                },
                                modifier = Modifier.testTag("hadith_report_btn_${entry.hadithId}")
                            )
                        }
                    }
                }
            }
            val parsedBnParts = remember(effectiveBn) {
                val trimmed = effectiveBn.trim()
                val splitIdx = trimmed.indexOf("\n\n")
                if (splitIdx in 1..120) {
                    val head = trimmed.substring(0, splitIdx).trim()
                    val body = trimmed.substring(splitIdx + 2)
                        .trim()
                        .removePrefix("ভাবানুবাদ:")
                        .removePrefix("অনুবাদ:")
                        .trim()
                    head to body
                } else {
                    "" to trimmed.removePrefix("ভাবানুবাদ:").removePrefix("অনুবাদ:").trim()
                }
            }
            val hadithHeadingBn = if (targetLang == AppLanguage.BANGLA || showBoth) parsedBnParts.first else ""
            val cleanBodyBn = parsedBnParts.second.ifBlank { effectiveBn }

            if (hadithHeadingBn.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.08f),
                    border = BorderStroke(0.8.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    com.example.ui.components.IslamicRichText(
                        text = hadithHeadingBn,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.primaryAccent,
                        arabicColor = colors.primaryAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (entry.arabicText.isBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(0.7.dp, colors.glassBorder.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = when (appLang) {
                            AppLanguage.BANGLA -> "সংক্ষিপ্ত নোট ও সারসংক্ষেপ"
                            AppLanguage.URDU -> "مختصر نوٹ و خلاصہ"
                            AppLanguage.ENGLISH -> "Summary Note"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.mutedText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (entry.arabicText.isNotBlank()) {
                val scriptKind = remember(entry.arabicText, appLang) {
                    com.example.util.MixedScriptBidiHelper.detectScriptKind(entry.arabicText, appLang)
                }
                when (scriptKind) {
                    com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE -> {
                        val arabicAnnotated = remember(entry.arabicText, fonts.arabic, highlightQuery, colors.primaryAccent) {
                            com.example.ui.components.formatIslamicRichText(
                                text = entry.arabicText,
                                arabicFont = fonts.arabic,
                                primaryIsRtl = true,
                                highlightQuery = highlightQuery,
                                highlightColor = colors.primaryAccent.copy(alpha = 0.25f)
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = arabicAnnotated,
                                fontFamily = fonts.arabic,
                                fontSize = arabicSizeSp.sp,
                                lineHeight = (arabicSizeSp * 2.08f).sp,
                                color = colors.titleText,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }
                    com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE -> {
                        val urduAnnotated = remember(entry.arabicText, fonts.urdu, highlightQuery, colors.primaryAccent) {
                            com.example.ui.components.formatIslamicRichText(
                                text = entry.arabicText,
                                arabicFont = fonts.arabic,
                                urduFont = fonts.urdu,
                                preferUrduForArabicScript = true,
                                primaryIsRtl = true,
                                wholeTextIsUrdu = true,
                                highlightQuery = highlightQuery,
                                highlightColor = colors.primaryAccent.copy(alpha = 0.25f)
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = urduAnnotated,
                                fontFamily = fonts.urdu,
                                fontSize = arabicSizeSp.coerceAtMost(24f).sp,
                                lineHeight = (arabicSizeSp.coerceAtMost(24f) * 2.25f).sp,
                                color = colors.titleText,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }
                    else -> {
                        com.example.ui.components.IslamicRichText(
                            text = entry.arabicText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = translationSizeSp.sp,
                                lineHeight = (translationSizeSp * 1.92f).sp
                            ),
                            color = colors.titleText,
                            highlightQuery = highlightQuery,
                            highlightColor = colors.primaryAccent.copy(alpha = 0.25f),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Show target-language text first; fall back cleanly to any available language so card is never blank.
            val showBangla = cleanBodyBn.isNotBlank() && (
                showBoth ||
                    targetLang == AppLanguage.BANGLA ||
                    (targetLang == AppLanguage.URDU && effectiveUr.isBlank()) ||
                    (targetLang == AppLanguage.ENGLISH && effectiveEn.isBlank())
                )
            val showUrdu = effectiveUr.isNotBlank() && (
                showBoth ||
                    targetLang == AppLanguage.URDU ||
                    (targetLang == AppLanguage.BANGLA && cleanBodyBn.isBlank() && effectiveEn.isBlank()) ||
                    (targetLang == AppLanguage.ENGLISH && effectiveEn.isBlank() && cleanBodyBn.isBlank())
                )
            val showEnglish = effectiveEn.isNotBlank() && (
                showBoth ||
                    targetLang == AppLanguage.ENGLISH ||
                    (targetLang == AppLanguage.BANGLA && cleanBodyBn.isBlank()) ||
                    (targetLang == AppLanguage.URDU && effectiveUr.isBlank() && cleanBodyBn.isBlank())
                )

            if (showBangla) {
                if (entry.arabicText.isNotBlank()) {
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                }
                if (targetLang != AppLanguage.BANGLA && !showBoth) {
                    Text(
                        text = when (targetLang) {
                            AppLanguage.URDU -> "بنگالی ترجمہ (اردو متن دستیاب نہ ہونے پر):"
                            else -> "Bangla fallback (English unavailable in pack):"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                com.example.ui.components.IslamicRichText(
                    text = cleanBodyBn,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = translationSizeSp.sp,
                        lineHeight = (translationSizeSp * 1.72f).sp
                    ),
                    color = colors.bodyText,
                    arabicColor = colors.primaryAccent,
                    highlightQuery = highlightQuery,
                    highlightColor = colors.primaryAccent.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (showUrdu) {
                if (targetLang != AppLanguage.URDU && !showBoth) {
                    Text(
                        text = when (targetLang) {
                            AppLanguage.ENGLISH -> "Urdu fallback (English unavailable in pack):"
                            else -> "উর্দু পাঠ (এই হাদিসটির বাংলা অনুবাদ মূল প্যাকে অনুপলব্ধ):"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                com.example.ui.components.IslamicRichText(
                    text = effectiveUr,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = fonts.urdu,
                        fontSize = translationSizeSp.sp,
                        lineHeight = (translationSizeSp * 2.25f).sp
                    ),
                    color = if (targetLang == AppLanguage.URDU || !showBangla) colors.bodyText else colors.mutedText,
                    arabicColor = colors.primaryAccent,
                    highlightQuery = highlightQuery,
                    highlightColor = colors.primaryAccent.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (showEnglish) {
                if (targetLang != AppLanguage.ENGLISH && !showBoth) {
                    Text(
                        text = when (targetLang) {
                            AppLanguage.URDU -> "انگریزی ترجمہ (اردو متن دستیاب نہ ہونے پر):"
                            else -> "ইংরেজি পাঠ (এই হাদিসটির বাংলা অনুবাদ মূল প্যাকে অনুপলব্ধ):"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                com.example.ui.components.IslamicRichText(
                    text = effectiveEn,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = (translationSizeSp - 0.5f).coerceAtLeast(13f).sp,
                        lineHeight = ((translationSizeSp - 0.5f).coerceAtLeast(13f) * 1.56f).sp
                    ),
                    color = colors.bodyText,
                    arabicColor = colors.primaryAccent,
                    highlightQuery = highlightQuery,
                    highlightColor = colors.primaryAccent.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (personalNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.primaryAccent.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { if (onEditNote != null) it.clickable(onClick = onEditNote) else it }
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(16.dp)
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

            // Explicit message if open-source pack lacked ALL text for this entry number (e.g. Intro #9–#55)
            if (!hasAnySourceText) {
                Text(
                    text = when (targetLang) {
                        AppLanguage.URDU -> "اس نمبر کا متن اوپن سورس پیک میں خالی ہے۔"
                        AppLanguage.ENGLISH -> "Original text for this entry is empty in the open-source pack."
                        else -> "ওপেন-সোর্স মূল প্যাকে এই নম্বরটির পাঠ অনুপলব্ধ রয়েছে।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }

            // 1-Tap on-demand AI translation into active language (cached offline in Room after first tap)
            if (!hasTargetTranslation && hasAnySourceText && onTranslateEntry != null) {
                OutlinedButton(
                    onClick = {
                        if (isTranslating) return@OutlinedButton
                        isTranslating = true
                        translateError = false
                        scope.launch {
                            val result = onTranslateEntry(entry, targetLang)
                            isTranslating = false
                            if (!result.isNullOrBlank()) {
                                localTranslatedText = result
                            } else {
                                translateError = true
                            }
                        }
                    },
                    enabled = !isTranslating,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hadith_translate_btn_${entry.hadithId}")
                ) {
                    if (isTranslating) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (targetLang) {
                                AppLanguage.URDU -> "ترجمہ ہو رہا ہے..."
                                AppLanguage.ENGLISH -> "Translating..."
                                else -> "অনুবাদ হচ্ছে..."
                            }
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                translateError && targetLang == AppLanguage.URDU -> "دوبارہ کوشش کریں (انٹرنیٹ چیک کریں)"
                                translateError && targetLang == AppLanguage.ENGLISH -> "Retry translation (check internet)"
                                translateError -> "আবার চেষ্টা করুন (ইন্টারনেট প্রয়োজন)"
                                targetLang == AppLanguage.URDU -> "اردو میں ترجمہ کریں"
                                targetLang == AppLanguage.ENGLISH -> "Translate to English"
                                else -> "বাংলায় অনুবাদ করুন"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            if (entry.narrator.isNotBlank() || entry.grading.isNotBlank() || entry.reference.isNotBlank()) {
                val gradeLabel = buildList {
                    if (entry.grading.isNotBlank()) add(entry.grading)
                    if (entry.gradingSource.isNotBlank()) add(entry.gradingSource)
                }.joinToString(" • ")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (entry.narrator.isNotBlank()) {
                        val narratorPrefix = when (appLang) {
                            AppLanguage.URDU -> "راوی:"
                            AppLanguage.ENGLISH -> "Narrator:"
                            else -> "রাবী:"
                        }
                        HadithMetadataTagChip(
                            text = "$narratorPrefix ${entry.narrator}",
                            accent = colors.primaryAccent
                        )
                    }
                    if (gradeLabel.isNotBlank()) {
                        val gradePrefix = when (appLang) {
                            AppLanguage.URDU -> "تحقیق:"
                            AppLanguage.ENGLISH -> "Grade:"
                            else -> "তাহকীক:"
                        }
                        HadithMetadataTagChip(
                            text = "$gradePrefix $gradeLabel",
                            accent = colors.doneAccent
                        )
                    }
                    if (entry.reference.isNotBlank()) {
                        val refPrefix = when (appLang) {
                            AppLanguage.URDU -> "حوالہ:"
                            AppLanguage.ENGLISH -> "Ref:"
                            else -> "সূত্র:"
                        }
                        HadithMetadataTagChip(
                            text = "$refPrefix ${entry.reference}",
                            accent = colors.secondaryAccent
                        )
                    }
                }
            }
        }
    }
}

private enum class HadithEntryFilter {
    ALL,
    WITH_ARABIC_AND_TRANSLATION,
    WITH_GRADING
}

private fun applyHadithEntryFilter(
    entries: List<HadithEntryEntity>,
    filter: HadithEntryFilter
): List<HadithEntryEntity> = when (filter) {
    HadithEntryFilter.ALL -> entries
    HadithEntryFilter.WITH_ARABIC_AND_TRANSLATION -> entries.filter {
        it.arabicText.isNotBlank() && (
            it.banglaTranslation.isNotBlank() ||
                it.urduTranslation.isNotBlank() ||
                it.sharh.isNotBlank()
            )
    }
    HadithEntryFilter.WITH_GRADING -> entries.filter {
        it.grading.isNotBlank() || it.narrator.isNotBlank()
    }
}

@Composable
private fun HadithEntryFilterRow(
    activeFilter: HadithEntryFilter,
    onSelectFilter: (HadithEntryFilter) -> Unit,
    appLang: AppLanguage
) {
    val colors = LocalLiquidGlassColors.current
    val options = listOf(
        HadithEntryFilter.ALL to when (appLang) {
            AppLanguage.URDU -> "سب"
            AppLanguage.ENGLISH -> "All"
            AppLanguage.BANGLA -> "সব"
        },
        HadithEntryFilter.WITH_ARABIC_AND_TRANSLATION to when (appLang) {
            AppLanguage.URDU -> "عربی + ترجمہ"
            AppLanguage.ENGLISH -> "Arabic + Translation"
            AppLanguage.BANGLA -> "আরবি + অনুবাদ"
        },
        HadithEntryFilter.WITH_GRADING to when (appLang) {
            AppLanguage.URDU -> "راوی و تحقیق"
            AppLanguage.ENGLISH -> "Narrator & Graded"
            AppLanguage.BANGLA -> "রাবী ও তাহকীকযুক্ত"
        }
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (filter, label) ->
            val selected = activeFilter == filter
            Surface(
                onClick = { onSelectFilter(filter) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) colors.primaryAccent.copy(alpha = 0.16f) else colors.glassSurfaceStrong,
                border = BorderStroke(
                    1.dp,
                    if (selected) colors.primaryAccent.copy(alpha = 0.55f) else colors.glassBorder
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("hadith_filter_${filter.name.lowercase()}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) colors.primaryAccent else colors.mutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun HadithMetadataTagChip(
    text: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun InfoBannerCard(title: String, note: String) {
    val colors = LocalLiquidGlassColors.current
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = colors.secondaryAccent, modifier = Modifier.size(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.titleText)
                Text(note, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            }
        }
    }
}

@Composable
private fun StatusPill(label: String, isReady: Boolean) {
    val colors = LocalLiquidGlassColors.current
    val accent = if (isReady) colors.doneAccent else colors.secondaryAccent
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
