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
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.HadithTranslationLanguage
import com.example.data.repository.HadithBabMeta
import com.example.data.repository.HadithChapterMeta
import com.example.data.repository.HadithCollectionMeta
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Dedicated Hadith Library screen.
 * Hierarchy: Collection -> Chapter -> Bab -> Hadith entries (strictly Arabic RTL + Bangla/Urdu ONLY).
 * Zero fake/sample Hadith rows: unavailable chapters clearly show "কামিং সুন (Coming Soon)".
 */
@Composable
fun HadithLibraryScreen(
    collections: List<HadithCollectionMeta>,
    bookmarks: List<HadithBookmarkEntity>,
    readingStates: List<HadithReadingStateEntity>,
    observeEntriesForBab: (collectionId: String, chapterId: String, babId: String) -> Flow<List<HadithEntryEntity>>,
    onSearchEntries: suspend (String) -> List<HadithEntryEntity>,
    onToggleBookmark: (hadithId: String, collectionId: String, chapterId: String, babId: String, titleBn: String) -> Unit,
    onSaveLastRead: (collectionId: String, chapterId: String, babId: String, hadithId: String) -> Unit,
    onSelectTranslationLang: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val scope = rememberCoroutineScope()

    val translationLang = HadithTranslationLanguage.fromCode(settings.hadithTranslationLang)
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
    BackHandler(onBack = handleBack)

    val titleText = when {
        selectedBab != null -> selectedBab!!.titleBn
        selectedChapter != null -> selectedChapter!!.titleBn
        selectedCollection != null -> selectedCollection!!.titleBn
        else -> "হাদিস লাইব্রেরি"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            IconButton(onClick = handleBack, modifier = Modifier.testTag("hadith_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "পেছনে যান", tint = colors.titleText)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.titleText
                )
                Text(
                    text = "আরবি মূল + বাংলা / উর্দু অনুবাদ",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
            // Strictly Bangla / Urdu language switch only (NO English)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("bn" to "বাংলা", "ur" to "اردو").forEach { (code, label) ->
                    val active = translationLang.code == code
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) colors.primaryAccent.copy(alpha = 0.18f) else colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectTranslationLang(code) }
                            .testTag("hadith_lang_$code")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
                placeholder = { Text("হাদিস নম্বর বা শব্দ দিয়ে খুঁজুন (আরবি / বাংলা / উর্দু)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        Text(
                            text = "খুঁজুন",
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
                listOf(
                    "browse" to "কিতাবসমূহ",
                    "bookmarks" to "বুকমার্ক (${bookmarks.size})",
                    "history" to "সর্বশেষ পঠিত (${readingStates.size})"
                ).forEach { (key, label) ->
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
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (searchResults.isEmpty()) {
                    item {
                        ComingSoonCard(
                            title = "অনুসন্ধানের ফলাফল — কামিং সুন",
                            note = "যাচাইকৃত হাদিস ডেটাসেট (মাকতাবাতুল মদীনা ও কপিরাইট অনুমতি সাপেক্ষে) যুক্ত হলে আরবি, বাংলা ও উর্দু সার্চ ফলাফল এখানে দেখা যাবে।"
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
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (entries.isEmpty()) {
                        item {
                            ComingSoonCard(
                                title = "${col.titleBn} • ${ch.titleBn} • ${bab.titleBn}",
                                note = "কামিং সুন (Coming Soon): ${col.publisherNoteBn} কোনো নমুনা বা বানানো হাদিস এখানে দেখানো হয়নি।"
                            )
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
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ch.babs, key = { it.babId }) { bab ->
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
                                    Text(bab.titleBn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.titleText)
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = bab.titleUr,
                                            fontFamily = fonts.urdu,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText
                                        )
                                    }
                                }
                                ComingSoonPill()
                            }
                        }
                    }
                }
            }
            selectedCollection != null -> {
                val col = selectedCollection!!
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        ComingSoonCard(
                            title = col.titleBn,
                            note = "${col.compilerBn} — ${col.publisherNoteBn}"
                        )
                    }
                    items(col.chapters, key = { it.chapterId }) { ch ->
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
                                    Text(ch.titleBn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.titleText)
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = ch.titleUr,
                                            fontFamily = fonts.urdu,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText
                                        )
                                    }
                                }
                                if (ch.comingSoon) {
                                    ComingSoonPill()
                                } else {
                                    AvailableNotePill()
                                }
                            }
                        }
                    }
                }
            }
            activeTab == "bookmarks" -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (bookmarks.isEmpty()) {
                        item {
                            ComingSoonCard(
                                title = "কোনো হাদিস বুকমার্ক নেই",
                                note = "যাচাইকৃত হাদিস যুক্ত হলে আপনি বুকমার্ক করে এখানে সংরক্ষণ করতে পারবেন।"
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
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (readingStates.isEmpty()) {
                        item {
                            ComingSoonCard(
                                title = "সর্বশেষ পঠিত তালিকা খালি",
                                note = "যেকোনো কিতাব বা অধ্যায় খুললে আপনার সর্বশেষ অবস্থান স্বয়ংক্রিয়ভাবে এখানে সংরক্ষিত থাকবে।"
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
                                        Text(col?.titleBn ?: state.collectionId, fontWeight = FontWeight.Bold, color = colors.titleText)
                                        Text("অধ্যায়: ${state.lastChapterId}", style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        ComingSoonCard(
                            title = "হাদিস লাইব্রেরি — উৎস ও স্বচ্ছতা নোট",
                            note = "প্রদত্ত Google Drive ফাইল থেকে ৪টি কিতাবের ১৪১টি বাংলা ও উর্দু অধ্যয়ন নোট যুক্ত আছে (মূল কিতাবের হুবহু অনুলিপি নয়)। সহীহ বুখারী, সহীহ মুসলিম ও মিশকাতুল মাসাবীহের মূল ফাইল যুক্ত হলে সেগুলো প্রদর্শিত হবে — কোনো নমুনা বা কাল্পনিক হাদিস যুক্ত করা হয়নি।"
                        )
                    }
                    items(collections, key = { it.collectionId }) { col ->
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedCollection = col }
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
                                        text = col.titleBn,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = colors.titleText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (col.comingSoon) {
                                        ComingSoonPill()
                                    } else {
                                        AvailableNotePill()
                                    }
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = col.arabicTitle,
                                        fontFamily = fonts.arabic,
                                        fontSize = 18.sp,
                                        color = colors.secondaryAccent,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Text(col.compilerBn, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                            }
                        }
                    }
                }
            }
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
                    text = "${entry.collectionNameBn} • হাদিস ${entry.hadithNumber}",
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
private fun ComingSoonCard(title: String, note: String) {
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
private fun ComingSoonPill() {
    val colors = LocalLiquidGlassColors.current
    Surface(
        color = colors.secondaryAccent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.35f))
    ) {
        Text(
            text = "ফাইল অপেক্ষমাণ",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = colors.secondaryAccent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun AvailableNotePill() {
    val colors = LocalLiquidGlassColors.current
    Surface(
        color = colors.doneAccent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.35f))
    ) {
        Text(
            text = "অধ্যয়ন নোট",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = colors.doneAccent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
