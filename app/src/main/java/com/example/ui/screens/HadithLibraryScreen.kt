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
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
    packStatusMessage: String? = null,
    onCheckOnlinePacks: () -> Unit = {},
    onDownloadPack: (HadithCollectionMeta) -> Unit = {},
    observeEntriesForBab: (collectionId: String, chapterId: String, babId: String) -> Flow<List<HadithEntryEntity>>,
    onSearchEntries: suspend (String) -> List<HadithEntryEntity>,
    onToggleBookmark: (hadithId: String, collectionId: String, chapterId: String, babId: String, titleBn: String) -> Unit,
    onSaveLastRead: (collectionId: String, chapterId: String, babId: String, hadithId: String) -> Unit,
    onSelectTranslationLang: (String) -> Unit,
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
    var activeTab by remember { mutableStateOf("browse") }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<HadithEntryEntity>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }

    val handleBack = {
        when {
            selectedBab != null -> selectedBab = null
            selectedChapter != null -> selectedChapter = null
            selectedCollection != null -> selectedCollection = null
            else -> onClose()
        }
    }
    BackHandler(enabled = selectedCollection != null || !isEmbeddedTab, onBack = handleBack)

    val listBottomPadding = if (isEmbeddedTab) 96.dp else 24.dp

    val titleText = when {
        selectedBab != null -> if (isUrduUi) selectedBab!!.titleUr else selectedBab!!.titleBn
        selectedChapter != null -> if (isUrduUi) selectedChapter!!.titleUr else selectedChapter!!.titleBn
        selectedCollection != null -> if (isUrduUi) selectedCollection!!.titleUr else selectedCollection!!.titleBn
        else -> when (appLang) {
            AppLanguage.URDU -> "حدیث لائبریری"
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
                            showBoth = settings.hadithShowBothTranslations,
                            arabicSizeSp = settings.hadithArabicFontSizeSp,
                            translationSizeSp = settings.hadithTranslationFontSizeSp,
                            bookmarked = bookmarks.any { it.hadithId == entry.hadithId },
                            onToggleBookmark = {
                                onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                            }
                        )
                    }
                }
            }
            return@Column
        }

        when {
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
                                showBoth = settings.hadithShowBothTranslations,
                                arabicSizeSp = settings.hadithArabicFontSizeSp,
                                translationSizeSp = settings.hadithTranslationFontSizeSp,
                                bookmarked = bookmarks.any { it.hadithId == entry.hadithId },
                                onToggleBookmark = {
                                    onToggleBookmark(entry.hadithId, entry.collectionId, entry.chapterId, entry.babId, entry.hadithNumber)
                                }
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
                    if (col.isDownloadable) {
                        item {
                            if (remotePack != null) {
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
                                        Text("ডাউনলোড হচ্ছে...")
                                    } else {
                                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            if (localCount > 0) "প্যাক আপডেট করুন (${remotePack.entryCount}টি হাদিস)"
                                            else "ডাউনলোড করুন (${remotePack.entryCount}টি হাদিস)"
                                        )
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
                    if (!packStatusMessage.isNullOrBlank()) {
                        item {
                            InfoBannerCard(
                                title = if (isUrduUi) "آن لائن پیک اسٹیٹس" else "অনলাইন প্যাক আপডেট",
                                note = packStatusMessage
                            )
                        }
                    }
                    item {
                        Text(
                            text = if (isUrduUi) "دستیاب کتب (آف لائن)" else "অফলাইনে প্রস্তুত কিতাবসমূহ",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }
                    items(offlineBooks, key = { it.collectionId }) { col ->
                        val localCount = collectionCounts[col.collectionId] ?: 0
                        HadithCollectionCard(
                            col = col,
                            isUrduUi = isUrduUi,
                            badgeText = if (localCount > 0) {
                                if (isUrduUi) "$localCount احادیث" else "${localCount}টি"
                            } else if (col.isStudyNote) {
                                if (isUrduUi) "نوٹس" else "নোট"
                            } else {
                                if (isUrduUi) "دستیاب" else "প্রস্তুত"
                            },
                            isReady = true,
                            onClick = { selectedCollection = col }
                        )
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
                        HadithCollectionCard(
                            col = col,
                            isUrduUi = isUrduUi,
                            badgeText = when {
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
    showBoth: Boolean,
    arabicSizeSp: Float,
    translationSizeSp: Float,
    bookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, strongSurface = true, contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${entry.collectionNameBn} • #${entry.hadithNumber}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent,
                    modifier = Modifier.weight(1f)
                )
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
            if (showBoth || preferredLang == HadithTranslationLanguage.BANGLA) {
                Text(
                    text = entry.banglaTranslation,
                    fontSize = translationSizeSp.sp,
                    color = colors.bodyText
                )
            }
            if (showBoth || preferredLang == HadithTranslationLanguage.URDU) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = entry.urduTranslation,
                        fontFamily = fonts.urdu,
                        fontSize = translationSizeSp.sp,
                        color = colors.mutedText,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (entry.reference.isNotBlank() || entry.grading.isNotBlank()) {
                Text(
                    text = listOf(entry.reference, entry.grading).filter { it.isNotBlank() }.joinToString(" | "),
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
