package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CloudDownload
import android.content.Intent
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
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
    remotePacks: Map<String, HadithPackDownloadManager.RemoteHadithPack> = emptyMap(),
    isCheckingPacks: Boolean = false,
    downloadingPackId: String? = null,
    downloadProgress: HadithPackDownloadManager.HadithDownloadProgress? = null,
    packStatusMessage: String? = null,
    onCheckOnlinePacks: () -> Unit = {},
    onDownloadPack: (HadithCollectionMeta) -> Unit = {},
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
    // Automatically follow Settings language (Urdu -> UR, Bangla/English -> BN)
    val translationLang = if (isUrduUi) HadithTranslationLanguage.URDU else HadithTranslationLanguage.BANGLA

    var selectedCollection by remember { mutableStateOf<HadithCollectionMeta?>(null) }
    var selectedChapter by remember { mutableStateOf<HadithChapterMeta?>(null) }
    var selectedBab by remember { mutableStateOf<HadithBabMeta?>(null) }
    var selectedDynamicSection by remember { mutableStateOf<HadithSectionSummary?>(null) }
    var showAllDownloadedForCollection by remember { mutableStateOf(false) }
    var collectionLoadLimit by remember { mutableStateOf(500) }
    var inBookQuery by remember { mutableStateOf("") }
    var inBookResults by remember { mutableStateOf<List<HadithEntryEntity>>(emptyList()) }
    var hasInBookSearched by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("browse") }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<HadithEntryEntity>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }
    var shareCardPayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var packPendingDelete by remember { mutableStateOf<HadithCollectionMeta?>(null) }

    LaunchedEffect(selectedCollection?.collectionId) {
        collectionLoadLimit = 500
        inBookQuery = ""
        inBookResults = emptyList()
        hasInBookSearched = false
        selectedDynamicSection = null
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

    if (shareCardPayload != null) {
        IslamicShareCardDialog(
            payload = shareCardPayload!!,
            onDismiss = { shareCardPayload = null }
        )
    }

    if (packPendingDelete != null) {
        val target = packPendingDelete!!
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
                        AppLanguage.URDU -> "${target.titleUr} کا ڈاؤن لوڈ شدہ ڈیٹا فون سے حذف ہو جائے گا۔ آپ بعد میں دوبارہ ڈاؤن لوڈ کر سکتے ہیں۔"
                        AppLanguage.ENGLISH -> "Downloaded data for ${target.titleBn} will be removed to free up space. You can re-download anytime."
                        else -> "${target.titleBn}-এর ডাউনলোডকৃত হাদিসগুলো ফোন থেকে মুছে স্টোরেজ খালি করা হবে। প্রয়োজনে পরে আবার ডাউনলোড করতে পারবেন।"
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

    val listBottomPadding = if (isEmbeddedTab) 96.dp else 24.dp

    val titleText = when {
        selectedDynamicSection != null -> selectedDynamicSection!!.volume.ifBlank { selectedDynamicSection!!.chapterId }
        selectedBab != null -> if (isUrduUi) selectedBab!!.titleUr else selectedBab!!.titleBn
        selectedChapter != null -> if (isUrduUi) selectedChapter!!.titleUr else selectedChapter!!.titleBn
        selectedCollection != null -> if (isUrduUi) selectedCollection!!.titleUr else selectedCollection!!.titleBn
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
                        contentDescription = if (isUrduUi) "واپس جائیں" else "পেছনে যান",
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
                    text = when (appLang) {
                        AppLanguage.URDU -> "عربی متن + اردو ترجمہ (سیٹنگز کے مطابق)"
                        else -> "আরবি মূল + বাংলা অনুবাদ (সেটিংস অনুযায়ী)"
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
                            contentDescription = "অনলাইন প্যাক যাচাই করুন",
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
                        if (isUrduUi) "حدیث نمبر یا لفظ سے تلاش کریں" else "হাদিস নম্বর বা শব্দ দিয়ে খুঁজুন"
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        Text(
                            text = if (isUrduUi) "تلاش" else "খুঁজুন",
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
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    "browse" to if (isUrduUi) "کتابیں" else "কিতাবসমূহ",
                    "bookmarks" to if (isUrduUi) "محفوظ (${bookmarks.size})" else "বুকমার্ক (${bookmarks.size})",
                    "history" to if (isUrduUi) "حالیہ (${readingStates.size})" else "সর্বশেষ (${readingStates.size})"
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
                            title = if (isUrduUi) "کوئی نتیجہ نہیں ملا" else "কোনো ফলাফল পাওয়া যায়নি",
                            note = if (isUrduUi) {
                                "آف لائن کتب میں اس لفظ سے کوئی حدیث نہیں ملی۔"
                            } else {
                                "অফলাইন হাদিসগুলোতে এই শব্দ দিয়ে কোনো ফলাফল মেলেনি।"
                            }
                        )
                    }
                } else {
                    items(searchResults, key = { it.hadithId }) { entry ->
                        HadithEntryCard(
                            entry = entry,
                            preferredLang = translationLang,
                            appLang = appLang,
                            showBoth = settings.hadithShowBothTranslations,
                            arabicSizeSp = settings.hadithArabicFontSizeSp,
                            translationSizeSp = settings.hadithTranslationFontSizeSp,
                            bookmarked = bookmarks.any { it.hadithId == entry.hadithId },
                            onToggleBookmark = {
                                onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                            },
                            onShareCard = { payload -> shareCardPayload = payload },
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
                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        InfoBannerCard(
                            title = "${if (isUrduUi) col.titleUr else col.titleBn} • ${sec.volume.ifBlank { sec.chapterId }}",
                            note = if (isUrduUi) "${entries.size} احادیث" else "${entries.size}টি হাদিস • আরবি মূল ও অনুবাদ"
                        )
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
                    items(entries, key = { it.hadithId }) { entry ->
                        HadithEntryCard(
                            entry = entry,
                            preferredLang = translationLang,
                            appLang = appLang,
                            showBoth = settings.hadithShowBothTranslations,
                            arabicSizeSp = settings.hadithArabicFontSizeSp,
                            translationSizeSp = settings.hadithTranslationFontSizeSp,
                            bookmarked = bookmarks.any { it.hadithId == entry.hadithId },
                            onToggleBookmark = {
                                onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                            },
                            onShareCard = { payload -> shareCardPayload = payload },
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
                LazyColumn(
                    contentPadding = PaddingValues(bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        InfoBannerCard(
                            title = if (isUrduUi) "${col.titleUr} (${entries.size}/${totalCount})" else "${col.titleBn} (${entries.size}/${totalCount}টি লোডকৃত)",
                            note = "মূল আরবি + বাংলা, উর্দু ও ইংরেজি অনুবাদ • উৎস: fawazahmed0/hadith-api (ওপেন-সোর্স CDN — মাকতাবাতুল মদীনার অফিশিয়াল সংস্করণ নয়)।"
                        )
                    }
                    items(entries, key = { it.hadithId }) { entry ->
                        HadithEntryCard(
                            entry = entry,
                            preferredLang = translationLang,
                            appLang = appLang,
                            showBoth = settings.hadithShowBothTranslations,
                            arabicSizeSp = settings.hadithArabicFontSizeSp,
                            translationSizeSp = settings.hadithTranslationFontSizeSp,
                            bookmarked = bookmarks.any { it.hadithId == entry.hadithId },
                            onToggleBookmark = {
                                onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                            },
                            onShareCard = { payload -> shareCardPayload = payload },
                            onTranslateEntry = onTranslateEntry
                        )
                    }
                    if (totalCount > entries.size || entries.size >= collectionLoadLimit) {
                        item(key = "hadith_load_more") {
                            OutlinedButton(
                                onClick = { collectionLoadLimit += 500 },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("hadith_load_more_${col.collectionId}")
                            ) {
                                Text(
                                    text = when (appLang) {
                                        AppLanguage.URDU -> "مزید ۵۰۰ احادیث لوڈ کریں"
                                        AppLanguage.ENGLISH -> "Load 500 More Hadiths"
                                        else -> "আরও ৫০০টি হাদিস লোড করুন"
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
                                    title = "${if (isUrduUi) col.titleUr else col.titleBn} • ${if (isUrduUi) bab.titleUr else bab.titleBn}",
                                    note = col.publisherNoteBn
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
                                                if (downloadingPackId == col.collectionId) "ডাউনলোড হচ্ছে..."
                                                else "অনলাইন প্যাক ডাউনলোড করুন (${remote.entryCount}টি হাদিস)"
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
                                            Text(if (isCheckingPacks) "যাচাই হচ্ছে..." else "অনলাইন প্যাক চেক করুন")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(entries, key = { it.hadithId }) { entry ->
                            HadithEntryCard(
                                entry = entry,
                                preferredLang = translationLang,
                                appLang = appLang,
                                showBoth = settings.hadithShowBothTranslations,
                                arabicSizeSp = settings.hadithArabicFontSizeSp,
                                translationSizeSp = settings.hadithTranslationFontSizeSp,
                                bookmarked = bookmarks.any { it.hadithId == entry.hadithId },
                                onToggleBookmark = {
                                    onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                                },
                                onShareCard = { payload -> shareCardPayload = payload },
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
                    items(ch.babs, key = { it.babId }) { bab ->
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
                                        text = if (isUrduUi) bab.titleUr else bab.titleBn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.titleText
                                    )
                                }
                                StatusPill(
                                    label = if (localReady) {
                                        if (isUrduUi) "دستیاب" else "প্রস্তুত"
                                    } else {
                                        if (isUrduUi) "پیک" else "অনলাইন"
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
                            title = if (isUrduUi) col.titleUr else col.titleBn,
                            note = "${col.compilerBn}\n${col.publisherNoteBn}"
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
                                    title = if (isUrduUi) "کوئی نتیجہ نہیں ملا" else "কোনো ফলাফল পাওয়া যায়নি",
                                    note = if (isUrduUi) "اس کتاب میں کوئی مطابقت نہیں ملی۔" else "এই কিতাবে এই শব্দ বা নম্বরে কোনো হাদিস মেলেনি।"
                                )
                            }
                        } else {
                            items(inBookResults, key = { "inbook_${it.hadithId}" }) { entry ->
                                HadithEntryCard(
                                    entry = entry,
                                    preferredLang = translationLang,
                                    appLang = appLang,
                                    showBoth = settings.hadithShowBothTranslations,
                                    arabicSizeSp = settings.hadithArabicFontSizeSp,
                                    translationSizeSp = settings.hadithTranslationFontSizeSp,
                                    bookmarked = bookmarks.any { it.hadithId == entry.hadithId },
                                    onToggleBookmark = {
                                        onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                                    },
                                    onShareCard = { payload -> shareCardPayload = payload },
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
                                                contentDescription = "প্যাক মুছুন",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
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
                                                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent, contentColor = Color.White),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("hadith_download_${col.collectionId}")
                                            ) {
                                                if (isDownloading) {
                                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    val pctLabel = activeProg?.let {
                                                        "ডাউনলোড: ${it.downloadedPercent}% • বাকি: ${it.remainingPercent}%"
                                                    } ?: "ডাউনলোড হচ্ছে..."
                                                    Text(pctLabel)
                                                } else {
                                                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("ডাউনলোড করুন (${remotePack.entryCount}টি হাদিস)")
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
                                                                text = "${activeProg.downloadedPercent}% (বাকি ${activeProg.remainingPercent}%)",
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
                                            Text(if (isCheckingPacks) "যাচাই হচ্ছে..." else "অনলাইন প্যাক চেক করুন")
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
                            items(sectionSummaries, key = { "${it.chapterId}_${it.babId}" }) { sec ->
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
                            items(col.chapters, key = { it.chapterId }) { ch ->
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
                                                text = if (isUrduUi) ch.titleUr else ch.titleBn,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.titleText
                                            )
                                        }
                                        StatusPill(
                                            label = if (localReady) {
                                                if (isUrduUi) "دستیاب" else "অফলাইন"
                                            } else {
                                                if (isUrduUi) "آن لائن" else "অনলাইন প্যাক"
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
                                title = if (isUrduUi) "کوئی بک مارک نہیں" else "কোনো হাদিস বুকমার্ক নেই",
                                note = if (isUrduUi) "کسی بھی حدیث کو محفوظ کرنے کے لیے بک مارک آئیکن دبائیں۔" else "যেকোনো হাদিস সংরক্ষণ করতে বুকমার্ক আইকনে ট্যাপ করুন।"
                            )
                        }
                    } else {
                        items(bookmarks, key = { it.hadithId }) { bm ->
                            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = colors.secondaryAccent)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(bm.titleBn.ifBlank { bm.hadithId }, color = colors.titleText, modifier = Modifier.weight(1f))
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
                                title = if (isUrduUi) "حالیہ مطالعہ خالی ہے" else "সর্বশেষ পঠিত তালিকা খালি",
                                note = if (isUrduUi) "کتاب کھولنے پر آخری مقام یہاں محفوظ رہے گا۔" else "যেকোনো কিতাব বা অধ্যায় খুললে সর্বশেষ অবস্থান এখানে সংরক্ষিত থাকবে।"
                            )
                        }
                    } else {
                        items(readingStates, key = { it.collectionId }) { state ->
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
                                            text = col?.let { if (isUrduUi) it.titleUr else it.titleBn } ?: state.collectionId,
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
                                        Text(
                                            text = "${dlCol?.titleBn ?: downloadProgress.collectionId} • ${downloadProgress.stageBn}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.titleText,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${downloadProgress.downloadedPercent}% / বাকি ${downloadProgress.remainingPercent}%",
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
                                title = if (isUrduUi) "آن لائن پیک اسٹیٹس" else "অনলাইন প্যাক আপডেট",
                                note = packStatusMessage
                            )
                        }
                    }
                    val downloadedCanonical = offlineBooks.filter { (collectionCounts[it.collectionId] ?: 0) > 0 }
                    if (downloadedCanonical.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isUrduUi) "ڈاؤن لوڈ شدہ کتب" else "ডাউনলোডকৃত কিতাবসমূহ",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.doneAccent,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                            )
                        }
                        items(downloadedCanonical, key = { it.collectionId }) { col ->
                            val localCount = collectionCounts[col.collectionId] ?: 0
                            HadithCollectionCard(
                                col = col,
                                isUrduUi = isUrduUi,
                                badgeText = if (isUrduUi) "$localCount احادیث" else "${localCount}টি",
                                isReady = true,
                                showDeleteAction = true,
                                onDeleteClick = { packPendingDelete = col },
                                onClick = { selectedCollection = col }
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isUrduUi) "صحاح ستہ و مشکٰوۃ (آن لائن پیک)" else "সিহাহ সিত্তাহ ও মিশকাত (অনলাইন ডাউনলোড)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.secondaryAccent,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (isCheckingPacks) "যাচাই..." else "চেক করুন",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryAccent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(enabled = !isCheckingPacks) { onCheckOnlinePacks() }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                    items(canonicalOnlineBooks.filter { (collectionCounts[it.collectionId] ?: 0) == 0 }, key = { "dl_${it.collectionId}" }) { col ->
                        val remote = remotePacks[col.collectionId]
                        val activeProg = if (downloadingPackId == col.collectionId && downloadProgress?.collectionId == col.collectionId) downloadProgress else null
                        HadithCollectionCard(
                            col = col,
                            isUrduUi = isUrduUi,
                            badgeText = when {
                                activeProg != null -> "${activeProg.downloadedPercent}%"
                                downloadingPackId == col.collectionId -> "..."
                                remote != null -> if (isUrduUi) "ڈاؤن لوڈ" else "ডাউনলোড"
                                else -> if (isUrduUi) "آن لائن" else "অপেক্ষমাণ"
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
    isUrduUi: Boolean,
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
                Icon(Icons.Filled.MenuBook, contentDescription = col.titleBn, tint = colors.primaryAccent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isUrduUi) col.titleUr else col.titleBn,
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
                            contentDescription = "Delete offline pack",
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
            Text(col.compilerBn, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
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
    onToggleBookmark: () -> Unit,
    onShareCard: (ShareCardPayload) -> Unit = {},
    onTranslateEntry: (suspend (HadithEntryEntity, AppLanguage) -> String?)? = null
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var isTranslating by remember(entry.hadithId) { mutableStateOf(false) }
    var translateError by remember(entry.hadithId) { mutableStateOf(false) }
    var localTranslatedText by remember(entry.hadithId, appLang) { mutableStateOf<String?>(null) }

    val targetLang = when {
        appLang == AppLanguage.ENGLISH -> AppLanguage.ENGLISH
        appLang == AppLanguage.URDU || preferredLang == HadithTranslationLanguage.URDU -> AppLanguage.URDU
        else -> AppLanguage.BANGLA
    }

    val effectiveBn = if (targetLang == AppLanguage.BANGLA && !localTranslatedText.isNullOrBlank()) {
        localTranslatedText!!
    } else entry.banglaTranslation
    val effectiveUr = if (targetLang == AppLanguage.URDU && !localTranslatedText.isNullOrBlank()) {
        localTranslatedText!!
    } else entry.urduTranslation
    val effectiveEn = if (targetLang == AppLanguage.ENGLISH && !localTranslatedText.isNullOrBlank()) {
        localTranslatedText!!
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
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, strongSurface = true, contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${entry.collectionNameBn} • #$displayNumber",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { clipboard.setText(AnnotatedString(shareText)) }) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "হাদিস কপি করুন",
                        tint = colors.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = {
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
                ) {
                    Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = "হাদিস ছবি কার্ড তৈরি করুন",
                        tint = colors.secondaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = {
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
                    }
                }) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "হাদিস শেয়ার করুন",
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "হাদিস বুকমার্ক",
                        tint = if (bookmarked) colors.secondaryAccent else colors.mutedText
                    )
                }
            }
            if (entry.arabicText.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = entry.arabicText,
                        fontFamily = fonts.arabic,
                        fontSize = arabicSizeSp.sp,
                        lineHeight = (arabicSizeSp * 1.75f).sp,
                        color = colors.titleText,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Show target-language text first; fall back cleanly to any available language so card is never blank.
            val showBangla = effectiveBn.isNotBlank() && (
                showBoth ||
                    targetLang == AppLanguage.BANGLA ||
                    (targetLang == AppLanguage.URDU && effectiveUr.isBlank()) ||
                    (targetLang == AppLanguage.ENGLISH && effectiveEn.isBlank())
                )
            val showUrdu = effectiveUr.isNotBlank() && (
                showBoth ||
                    targetLang == AppLanguage.URDU ||
                    (targetLang == AppLanguage.BANGLA && effectiveBn.isBlank() && effectiveEn.isBlank()) ||
                    (targetLang == AppLanguage.ENGLISH && effectiveEn.isBlank() && effectiveBn.isBlank())
                )
            val showEnglish = effectiveEn.isNotBlank() && (
                showBoth ||
                    targetLang == AppLanguage.ENGLISH ||
                    (targetLang == AppLanguage.BANGLA && effectiveBn.isBlank()) ||
                    (targetLang == AppLanguage.URDU && effectiveUr.isBlank() && effectiveBn.isBlank())
                )

            if (showBangla) {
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
                Text(
                    text = effectiveBn,
                    fontSize = translationSizeSp.sp,
                    color = colors.bodyText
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
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = effectiveUr,
                        fontFamily = fonts.urdu,
                        fontSize = translationSizeSp.sp,
                        color = if (targetLang == AppLanguage.URDU || !showBangla) colors.bodyText else colors.mutedText,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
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
                Text(
                    text = effectiveEn,
                    fontSize = (translationSizeSp - 0.5f).coerceAtLeast(13f).sp,
                    color = colors.bodyText
                )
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

            if (entry.grading.isNotBlank()) {
                val gradeLine = buildList {
                    add(entry.grading)
                    if (entry.gradingSource.isNotBlank()) add(entry.gradingSource)
                }.joinToString(" • ")
                Text(
                    text = gradeLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
        }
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
