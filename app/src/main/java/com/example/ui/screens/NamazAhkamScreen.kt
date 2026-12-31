package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.util.ClipboardHelper
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.NamazAhkamStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.NamazAhkamBook
import com.example.data.model.NamazAhkamCatalog
import com.example.data.model.NamazAhkamChapter
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.UserGenderMode
import com.example.data.repository.BookChapterTranslator
import com.example.data.repository.ChapterTranslationResult
import com.example.data.repository.TranslatedBookChapter
import com.example.i18n.formatDigits
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent

@Composable
fun NamazAhkamScreen(
    settings: AppSettings,
    catalog: NamazAhkamCatalog,
    store: NamazAhkamStore,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val context = LocalContext.current
    var lang by remember(settings.language) { mutableStateOf(settings.language) }

    var selectedGender by remember(settings.userGenderMode) { mutableStateOf(settings.userGenderMode) }
    val activeBook: NamazAhkamBook = remember(catalog, selectedGender) { catalog.bookFor(selectedGender) }
    var searchQuery by remember { mutableStateOf("") }
    var openChapterId by remember { mutableStateOf<String?>(null) }
    var targetSectionIndex by remember { mutableIntStateOf(0) }
    var bookmarkRevision by remember { mutableIntStateOf(0) }
    var showTaharahKitab by remember { mutableStateOf(false) }

    val bookmarks = remember(selectedGender, bookmarkRevision) { store.getBookmarks(selectedGender) }
    val lastReadId = remember(selectedGender, openChapterId) { store.getLastReadChapterId(selectedGender) }

    val openChapter: NamazAhkamChapter? = remember(activeBook, openChapterId) {
        openChapterId?.let { id -> activeBook.chapters.firstOrNull { it.id == id } }
    }

    BackHandler {
        when {
            showTaharahKitab -> showTaharahKitab = false
            openChapter != null -> openChapterId = null
            else -> onBack()
        }
    }

    val searchHits = remember(searchQuery, selectedGender) {
        val q = searchQuery.trim()
        if (q.length >= 2) {
            store.search(q, preferredGender = selectedGender, includeOtherBook = false, limit = 30)
        } else {
            emptyList()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("namaz_ahkam_screen")
    ) {
        if (showTaharahKitab) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showTaharahKitab = false },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = colors.titleText)
                }
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "کتاب الطہارت و نجاست"
                        AppLanguage.ENGLISH -> "Taharah & Purification Kitab"
                        AppLanguage.BANGLA -> "পাক-নাপাকি ও কাপড় পাক কিতাব"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TaharahKitabView(
                onShowMessage = onShowMessage
            )
        } else if (openChapter != null) {
            val chapterIdx = activeBook.chapters.indexOfFirst { it.id == openChapter.id }
            val isBookmarked = openChapter.id in bookmarks
            val listState = rememberLazyListState()
            val translationWrapper = remember(openChapter, activeBook.id) {
                RuhaniIlajItem(
                    id = openChapter.id,
                    collectionId = "namaz_ahkam",
                    serial = chapterIdx + 1,
                    title = openChapter.title,
                    arabic = "",
                    body = openChapter.sections.joinToString("\n\n") { sec ->
                        if (sec.heading.isNotBlank()) "${sec.heading}\n${sec.content}" else sec.content
                    },
                    source = activeBook.title,
                    category = RuhaniCategory.ALL,
                    countTarget = 1,
                    suggestedTargets = emptyList(),
                    keywords = emptyList()
                )
            }
            val hasBundledLang = remember(openChapter.id, lang) {
                openChapter.hasBundledTranslation(lang)
            }
            var translatedChapter by remember(openChapter.id, lang) {
                mutableStateOf<TranslatedBookChapter?>(
                    if (lang == AppLanguage.BANGLA || hasBundledLang) null
                    else BookChapterTranslator.getCachedTranslation(context, translationWrapper, lang)
                )
            }
            var isTranslating by remember(openChapter.id, lang) { mutableStateOf(false) }
            var translateFailed by remember(openChapter.id, lang) { mutableStateOf(false) }

            LaunchedEffect(openChapter.id, lang, hasBundledLang) {
                if (lang == AppLanguage.BANGLA || hasBundledLang) {
                    translatedChapter = null
                    isTranslating = false
                    translateFailed = false
                    return@LaunchedEffect
                }
                val cached = BookChapterTranslator.getCachedTranslation(context, translationWrapper, lang)
                if (cached != null) {
                    translatedChapter = cached
                    isTranslating = false
                    translateFailed = false
                    return@LaunchedEffect
                }
                isTranslating = true
                translateFailed = false
                when (val res = BookChapterTranslator.translateChapter(context, activeBook.title, translationWrapper, lang)) {
                    is ChapterTranslationResult.Success -> {
                        translatedChapter = res.chapter
                        translateFailed = false
                    }
                    is ChapterTranslationResult.Error -> {
                        translateFailed = true
                    }
                }
                isTranslating = false
            }

            LaunchedEffect(openChapter.id, targetSectionIndex) {
                store.saveLastReadChapterId(selectedGender, openChapter.id)
                if (targetSectionIndex > 0) {
                    listState.scrollToItem(targetSectionIndex.coerceAtMost(openChapter.sections.lastIndex.coerceAtLeast(0)))
                } else {
                    listState.scrollToItem(0)
                }
            }

            // Reader Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { openChapterId = null },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("namaz_reader_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to chapters",
                        tint = colors.titleText
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = translatedChapter?.title?.ifBlank { openChapter.localizedTitle(lang) }
                            ?: openChapter.localizedTitle(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activeBook.localizedTitle(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        val added = store.toggleBookmark(selectedGender, openChapter.id)
                        bookmarkRevision++
                        onShowMessage(
                            if (added) {
                                when (lang) {
                                    AppLanguage.URDU -> "باب بک مارک ہو گیا"
                                    AppLanguage.ENGLISH -> "Chapter bookmarked"
                                    AppLanguage.BANGLA -> "অধ্যায়টি বুকমার্ক করা হয়েছে"
                                }
                            } else {
                                when (lang) {
                                    AppLanguage.URDU -> "بک مارک ہٹا دیا گیا"
                                    AppLanguage.ENGLISH -> "Bookmark removed"
                                    AppLanguage.BANGLA -> "বুকমার্ক সরানো হয়েছে"
                                }
                            }
                        )
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("namaz_reader_bookmark_btn")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Toggle bookmark",
                        tint = if (isBookmarked) colors.primaryAccent else colors.mutedText
                    )
                }
            }

            // Compact inline BN | UR | EN chips inside reader
            NamazCompactLangChips(
                selected = lang,
                onSelect = { lang = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            if (isTranslating) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .height(3.dp),
                    color = colors.primaryAccent
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val activeTranslated = translatedChapter
                if (activeTranslated != null && lang != AppLanguage.BANGLA) {
                    item(key = "translated_chapter_card") {
                        val isRtl = lang == AppLanguage.URDU
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 18.dp,
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = activeTranslated.title.ifBlank { openChapter.localizedTitle(lang) },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val blocks = remember(activeTranslated.body) {
                                        activeTranslated.body.split(Regex("\\n{2,}"))
                                            .map { it.trim() }
                                            .filter { it.isNotEmpty() }
                                    }
                                    blocks.forEach { block ->
                                        com.example.ui.components.IslamicRichText(
                                            text = block,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = settings.bodyFontSizeSp.coerceIn(14f, 22f).sp,
                                                lineHeight = (settings.bodyFontSizeSp * 1.65f).coerceIn(22f, 36f).sp
                                            ),
                                            color = colors.bodyText,
                                            arabicColor = colors.primaryAccent,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                if (translateFailed && lang != AppLanguage.BANGLA && !hasBundledLang) {
                    item(key = "translate_offline_note") {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "انٹرنیٹ نہ ہونے پر اصل متن دکھایا جا رہا ہے۔"
                                AppLanguage.ENGLISH -> "Showing original text (connect once to cache translation)."
                                AppLanguage.BANGLA -> ""
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
                itemsIndexed(
                    items = openChapter.sections,
                    key = { idx, _ -> "${openChapter.id}_sec_$idx" }
                ) { idx, section ->
                    val displayHeading = if (hasBundledLang) section.localizedHeading(lang) else section.heading
                    val displayContent = if (hasBundledLang) section.localizedContent(lang) else section.content
                    val isRtlSection = hasBundledLang && lang == AppLanguage.URDU
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isRtlSection) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = displayHeading,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        val sourceLabel = when (lang) {
                                            AppLanguage.URDU -> "حوالہ"
                                            AppLanguage.ENGLISH -> "Source"
                                            AppLanguage.BANGLA -> "সূত্র"
                                        }
                                        val copyTxt = "${openChapter.localizedTitle(lang)} — $displayHeading\n\n$displayContent\n\n$sourceLabel: ${activeBook.localizedTitle(lang)}"
                                        if (ClipboardHelper.copyText(context, copyTxt)) {
                                            onShowMessage(
                                                when (lang) {
                                                    AppLanguage.URDU -> "حصہ کاپی ہو گیا"
                                                    AppLanguage.ENGLISH -> "Section copied"
                                                    AppLanguage.BANGLA -> "অংশটি কপি করা হয়েছে"
                                                }
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("namaz_copy_sec_$idx")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "Copy section",
                                        tint = colors.mutedText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Render lines cleanly: Arabic-only lines get larger RTL Arabic styling
                            val blocks = remember(displayContent) {
                                displayContent.split(Regex("\\n{2,}"))
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() }
                            }
                            blocks.forEach { block ->
                                val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
                                lines.forEach { line ->
                                    if (isStandaloneArabicLine(line, lang)) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.07f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = line,
                                                    fontFamily = fonts.arabic,
                                                    fontSize = (settings.arabicFontSizeSp * 0.85f).coerceIn(19f, 30f).sp,
                                                    lineHeight = ((settings.arabicFontSizeSp * 0.85f).coerceIn(19f, 30f) * 1.95f).sp,
                                                    color = colors.titleText,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        com.example.ui.components.IslamicRichText(
                                            text = line,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = settings.bodyFontSizeSp.coerceIn(14f, 22f).sp,
                                                lineHeight = (settings.bodyFontSizeSp * 1.65f).coerceIn(22f, 36f).sp
                                            ),
                                            color = colors.bodyText,
                                            arabicColor = colors.primaryAccent,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                }
                }

                // Prev / Next & Share Footer
                item(key = "chapter_nav_footer") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (chapterIdx > 0) {
                                        targetSectionIndex = 0
                                        openChapterId = activeBook.chapters[chapterIdx - 1].id
                                    }
                                },
                                enabled = chapterIdx > 0,
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("namaz_prev_chapter_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    when (lang) {
                                        AppLanguage.URDU -> "پچھلا"
                                        AppLanguage.ENGLISH -> "Previous"
                                        AppLanguage.BANGLA -> "পূর্ববর্তী"
                                    }
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val preview = openChapter.sections.take(2).joinToString("\n\n") {
                                        "${it.localizedHeading(lang)}\n${it.localizedContent(lang).take(400)}"
                                    }
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${activeBook.localizedTitle(lang)}\n${openChapter.localizedTitle(lang)}\n\n$preview")
                                    }
                                    val chooserTitle = when (lang) {
                                        AppLanguage.URDU -> "شیئر کریں"
                                        AppLanguage.ENGLISH -> "Share"
                                        AppLanguage.BANGLA -> "শেয়ার করুন"
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
                                },
                                shape = CircleShape,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("namaz_share_chapter_btn")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
                            }
                            OutlinedButton(
                                onClick = {
                                    if (chapterIdx in 0 until activeBook.chapters.lastIndex) {
                                        targetSectionIndex = 0
                                        openChapterId = activeBook.chapters[chapterIdx + 1].id
                                    }
                                },
                                enabled = chapterIdx in 0 until activeBook.chapters.lastIndex,
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("namaz_next_chapter_btn")
                            ) {
                                Text(
                                    when (lang) {
                                        AppLanguage.URDU -> "اگلا"
                                        AppLanguage.ENGLISH -> "Next"
                                        AppLanguage.BANGLA -> "পরবর্তী"
                                    }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        } else {
            // Chapter List + Search Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("namaz_ahkam_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.titleText
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "نماز کے احکام و مسائل"
                            AppLanguage.ENGLISH -> "Salah Rulings & Mas'ala"
                            AppLanguage.BANGLA -> "নামাযের আহকাম ও মাসায়েল"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (selectedGender == UserGenderMode.FEMALE) {
                            when (lang) {
                                AppLanguage.URDU -> "حنفی فقہ • خواتین کی مقررہ کتاب (${formatDigits(activeBook.chapters.size, lang)} ابواب)"
                                AppLanguage.ENGLISH -> "Hanafi Fiqh • Women's Guide (${activeBook.chapters.size} chapters)"
                                AppLanguage.BANGLA -> "হানাফী ফিকহ • মহিলাদের নির্ধারিত কিতাব (${formatDigits(activeBook.chapters.size, lang)} অধ্যায়)"
                            }
                        } else {
                            when (lang) {
                                AppLanguage.URDU -> "حنفی فقہ • مردوں کی مقررہ کتاب (${formatDigits(activeBook.chapters.size, lang)} ابواب)"
                                AppLanguage.ENGLISH -> "Hanafi Fiqh • Men's Guide (${activeBook.chapters.size} chapters)"
                                AppLanguage.BANGLA -> "হানাফী ফিকহ • পুরুষদের নির্ধারিত কিতাব (${formatDigits(activeBook.chapters.size, lang)} অধ্যায়)"
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
            }

            // Compact inline BN | UR | EN chips on chapter list
            NamazCompactLangChips(
                selected = lang,
                onSelect = { lang = it },
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        if (selectedGender == UserGenderMode.FEMALE) {
                            when (lang) {
                                AppLanguage.URDU -> "وضو، غسل، نماز، پردہ، حیض، قضا تلاش کریں..."
                                AppLanguage.ENGLISH -> "Search Wudu, Ghusl, Salah, hijab, Qaza..."
                                AppLanguage.BANGLA -> "অযু, গোসল, নামায, পর্দা, হায়েয, কাযা খুঁজুন..."
                            }
                        } else {
                            when (lang) {
                                AppLanguage.URDU -> "وضو، غسل، نماز، جمعہ، جنازہ، قضا تلاش کریں..."
                                AppLanguage.ENGLISH -> "Search Wudu, Ghusl, Salah, Jummah, Janazah..."
                                AppLanguage.BANGLA -> "অযু, গোসল, নামায, জুমুআ, জানাযা, কাযা খুঁজুন..."
                            }
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = colors.primaryAccent) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primaryAccent,
                    unfocusedBorderColor = colors.glassBorder,
                    focusedContainerColor = colors.glassSurfaceStrong,
                    unfocusedContainerColor = colors.glassSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("namaz_search_input")
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (searchQuery.trim().length >= 2) {
                    if (searchHits.isEmpty()) {
                        item(key = "no_hits") {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 18.dp,
                                contentPadding = PaddingValues(20.dp)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "اس لفظ پر کوئی مسئلہ نہیں ملا۔ دوسرا لفظ لکھ کر کوشش کریں۔"
                                        AppLanguage.ENGLISH -> "No rulings found for this search. Try another keyword."
                                        AppLanguage.BANGLA -> "এই শব্দে কোনো মাসআলা পাওয়া যায়নি। অন্য শব্দ লিখে চেষ্টা করুন।"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.mutedText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = searchHits,
                            key = { idx, hit -> "${hit.chapter.id}_${hit.sectionIndex}_$idx" }
                        ) { _, hit ->
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedGender = hit.book.gender
                                        targetSectionIndex = hit.sectionIndex
                                        openChapterId = hit.chapter.id
                                    },
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${hit.book.localizedTitle(lang)} • ${hit.chapter.localizedTitle(lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = hit.section.localizedHeading(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = hit.snippet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item(key = "namaz_taharah_kitab_bar") {
                        Surface(
                            onClick = { showTaharahKitab = true },
                            shape = RoundedCornerShape(16.dp),
                            color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.20f else 0.10f),
                            border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("namaz_ahkam_open_taharah_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = colors.doneAccent, modifier = Modifier.size(20.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "کتاب الطہارت و نجاست"
                                        AppLanguage.ENGLISH -> "Taharah & Purification Kitab"
                                        AppLanguage.BANGLA -> "পাক-নাপাকি ও কাপড় পাক কিতাব"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.doneAccent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    item(key = "book_banner") {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            strongSurface = true,
                            borderColor = colors.primaryAccent.copy(alpha = 0.35f),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(26.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeBook.localizedTitle(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = activeBook.localizedSubtitle(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(
                        items = activeBook.chapters,
                        key = { _, ch -> ch.id }
                    ) { idx, chapter ->
                        val isLastRead = chapter.id == lastReadId
                        val isBookmarked = chapter.id in bookmarks
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("namaz_chapter_${idx + 1}")
                                .clickable {
                                    targetSectionIndex = 0
                                    openChapterId = chapter.id
                                },
                            cornerRadius = 18.dp,
                            borderColor = if (isLastRead) colors.primaryAccent.copy(alpha = 0.45f) else colors.glassBorder,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = formatDigits(idx + 1, lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = chapter.localizedTitle(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "${formatDigits(chapter.sections.size, lang)} حصے"
                                                AppLanguage.ENGLISH -> "${chapter.sections.size} sections"
                                                AppLanguage.BANGLA -> "${formatDigits(chapter.sections.size, lang)}টি পরিচ্ছেদ"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
                                        if (isLastRead) {
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "• آخری مطالعہ"
                                                    AppLanguage.ENGLISH -> "• Last read"
                                                    AppLanguage.BANGLA -> "• সর্বশেষ পড়া"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primaryAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                if (isBookmarked) {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmark,
                                        contentDescription = "Bookmarked",
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.mutedText
                                )
                            }
                        }
                    }
                }

                item(key = "bottom_pad") {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

private fun isStandaloneArabicLine(
    line: String,
    activeLanguage: com.example.data.model.AppLanguage = com.example.data.model.AppLanguage.BANGLA
): Boolean = com.example.util.MixedScriptBidiHelper.isPureStandaloneArabicBlock(line, activeLanguage)

@Composable
private fun NamazCompactLangChips(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            AppLanguage.BANGLA to "BN",
            AppLanguage.URDU to "UR",
            AppLanguage.ENGLISH to "EN"
        ).forEach { (option, code) ->
            val isSelected = selected == option
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) colors.primaryAccent else colors.glassSurfaceStrong,
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (isSelected) colors.primaryAccent else colors.glassBorder
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(28.dp)
                    .testTag("namaz_lang_chip_${code.lowercase()}")
                    .clickable { onSelect(option) }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) colors.primaryAccent.contrastOnAccent() else colors.titleText
                    )
                }
            }
        }
    }
}
