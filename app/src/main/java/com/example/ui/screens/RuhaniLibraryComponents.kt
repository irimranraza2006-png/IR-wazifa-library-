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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.layout.ContentScale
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
import com.example.ui.theme.contrastOnAccent
import com.example.util.BookCoverAssetLoader
import com.example.util.HijriDateAmalEngine
import com.example.util.HijriDateHelper
import com.example.util.rememberBookCoverBitmap


@Composable
internal fun BookShelfCard(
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
            val cleanCardTitle = remember(collection.id, collection.title) { cleanBookDisplayTitle(collection) }
            val cleanCardSub = remember(collection.id, collection.subtitle) { cleanBookDisplaySubtitle(collection) }
            val shelfCoverBitmap = rememberBookCoverBitmap(collection.id)
            if (shelfCoverBitmap != null) {
                Surface(
                    shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp),
                    shadowElevation = 3.dp,
                    border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.35f)),
                    modifier = Modifier.size(width = 48.dp, height = 64.dp)
                ) {
                    Image(
                        bitmap = shelfCoverBitmap,
                        contentDescription = cleanCardTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = if (colors.isDark) 0.20f else 0.11f))
                        .border(
                            width = 0.8.dp,
                            color = accentColor.copy(alpha = if (colors.isDark) 0.34f else 0.22f),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = cleanCardTitle,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = cleanCardTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (cleanCardSub.isNotBlank()) {
                    Text(
                        text = cleanCardSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = if (colors.isDark) 0.20f else 0.11f)
                    ) {
                        Text(
                            text = "${formatDigits(index, lang)}. ${formatDigits(actualItemCount, lang)} ${strings.amalsCountSuffix}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (collection.author.isNotBlank()) {
                        Text(
                            text = collection.author,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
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
internal fun LibraryQuickGuidePillCard(
    title: String,
    subtitle: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier
            .heightIn(min = 66.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun EmptyRuhaniSearchCard(message: String) {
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
internal fun RuhaniIlajCard(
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
    onOpenInBook: (() -> Unit)? = null,
    onOpenQuranReference: (QuranReference) -> Unit,
    onToggleBookmark: () -> Unit = {},
    onOpenNoteEditor: () -> Unit = {},
    onStartChilla: () -> Unit = {},
    onAddToDuaBoard: () -> Unit = {},
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onReportIssue: () -> Unit = {}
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
                                    when (lang) {
                                        AppLanguage.URDU -> "قرآن"
                                        AppLanguage.ENGLISH -> "Quran"
                                        AppLanguage.BANGLA -> "কুরআন"
                                    } to colors.doneAccent
                                item.collectionId == "quran_hadith_duas" || srcLower.contains("হাদিস") || srcLower.contains("হাদীস") || srcLower.contains("বুখারি") || srcLower.contains("মুসলিম") ->
                                    when (lang) {
                                        AppLanguage.URDU -> "صحیح حدیث"
                                        AppLanguage.ENGLISH -> "Hadith"
                                        AppLanguage.BANGLA -> "সহীহ হাদীস"
                                    } to colors.primaryAccent
                                item.collectionId == "namaz_ahkam" ->
                                    when (lang) {
                                        AppLanguage.URDU -> "فقہ حنفی"
                                        AppLanguage.ENGLISH -> "Hanafi Fiqh"
                                        AppLanguage.BANGLA -> "হানাফী ফিকহ"
                                    } to colors.secondaryAccent
                                else ->
                                    when (lang) {
                                        AppLanguage.URDU -> "روحانی عمل"
                                        AppLanguage.ENGLISH -> "Verified"
                                        AppLanguage.BANGLA -> "রূহানী আমল"
                                    } to colors.primaryAccent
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
                                    text = when (lang) {
                                        AppLanguage.URDU -> "${formatDigits(item.countTarget, lang)} بار"
                                        AppLanguage.ENGLISH -> "${item.countTarget}x"
                                        AppLanguage.BANGLA -> "${formatDigits(item.countTarget, lang)} বার"
                                    },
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
                val arabicBlockKind = remember(item.arabic, settings.language) {
                    com.example.util.MixedScriptBidiHelper.detectScriptKind(item.arabic, settings.language)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.arabicSurface,
                    border = BorderStroke(0.75.dp, colors.glassBorder.copy(alpha = 0.65f))
                ) {
                    when (arabicBlockKind) {
                        com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE -> {
                            val blockSp = (settings.arabicFontSizeSp - 2f).coerceIn(19f, 30f)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = com.example.util.MixedScriptBidiHelper.isolateMixedScriptForBidi(
                                        item.arabic,
                                        primaryIsRtl = true
                                    ),
                                    fontFamily = fonts.arabic,
                                    fontSize = blockSp.sp,
                                    lineHeight = (blockSp * 2.02f).sp,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                        com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE -> {
                            val urduSp = (settings.bodyFontSizeSp + 1f).coerceIn(15f, 22f)
                            IslamicRichText(
                                text = item.arabic,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = fonts.urdu,
                                    fontSize = urduSp.sp,
                                    lineHeight = (urduSp * 2.25f).sp
                                ),
                                color = colors.titleText,
                                arabicColor = colors.primaryAccent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                        else -> {
                            val mixedSp = settings.bodyFontSizeSp.coerceIn(14.5f, 22f)
                            IslamicRichText(
                                text = item.arabic,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = mixedSp.sp,
                                    lineHeight = (mixedSp * 1.92f).sp
                                ),
                                color = colors.titleText,
                                arabicColor = colors.primaryAccent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            val cardParas = remember(item.id, item.body) {
                item.body
                    .split(Regex("""\r?\n+"""))
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .flatMap { splitTrailingAndInlineCitations(it) }
            }
            val refSp = (settings.bodyFontSizeSp - 3.5f).coerceIn(11f, 14.5f)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cardParas.forEachIndexed { idx, rawPara ->
                    val nextPara = cardParas.getOrNull(idx + 1)
                    when (classifyReaderParagraph(rawPara, lang, nextPara)) {
                        ReaderParagraphKind.SUBHEADING -> {
                            Text(
                                text = rawPara.removePrefix("### ").removePrefix("## ").removePrefix("# ").trim(),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = (settings.bodyFontSizeSp + 0.5f).coerceIn(15f, 22f).sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.primaryAccent
                            )
                        }
                        ReaderParagraphKind.REFERENCE -> {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.10f else 0.06f),
                                border = BorderStroke(0.6.dp, colors.glassBorder.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = colors.primaryAccent.copy(alpha = 0.78f),
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(12.dp)
                                    )
                                    IslamicRichText(
                                        text = rawPara,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = refSp.sp,
                                            lineHeight = (refSp * 1.48f).sp
                                        ),
                                        color = colors.mutedText,
                                        arabicColor = colors.primaryAccent.copy(alpha = 0.85f),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        ReaderParagraphKind.ARABIC_VERSE -> {
                            val blockSp = (settings.arabicFontSizeSp - 2f).coerceIn(18f, 28f)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = com.example.ui.components.formatIslamicRichText(
                                        text = rawPara,
                                        arabicFont = fonts.arabic,
                                        primaryIsRtl = true
                                    ),
                                    fontFamily = fonts.arabic,
                                    fontSize = blockSp.sp,
                                    lineHeight = (blockSp * 2.02f).sp,
                                    color = colors.titleText,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        ReaderParagraphKind.URDU_PROSE -> {
                            val urduSp = (settings.bodyFontSizeSp + 0.5f).coerceIn(14.5f, 22f)
                            IslamicRichText(
                                text = rawPara,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = fonts.urdu,
                                    fontSize = urduSp.sp,
                                    lineHeight = (urduSp * 2.15f).sp
                                ),
                                color = colors.bodyText
                            )
                        }
                        ReaderParagraphKind.BODY -> {
                            IslamicRichText(
                                text = rawPara,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = settings.bodyFontSizeSp.sp,
                                    lineHeight = (settings.bodyFontSizeSp * 1.52f).sp
                                ),
                                color = colors.bodyText
                            )
                        }
                    }
                }
            }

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

                        if (onOpenInBook != null) {
                            Surface(
                                onClick = onOpenInBook,
                                shape = CircleShape,
                                color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                                border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.40f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ruhani_open_in_book_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = colors.doneAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "বইয়ে পড়ুন"
                                            AppLanguage.URDU -> "کتاب میں پڑھیں"
                                            AppLanguage.ENGLISH -> "Read in Book"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.doneAccent,
                                        fontWeight = FontWeight.Bold,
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
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (lang) {
                                                AppLanguage.BANGLA -> "দোয়া বোর্ডে যোগ করুন"
                                                AppLanguage.URDU -> "ذاتی دعا بورڈ میں شامل کریں"
                                                AppLanguage.ENGLISH -> "Add to Dua Board"
                                            }
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.Favorite,
                                            contentDescription = null,
                                            tint = colors.secondaryAccent
                                        )
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        onAddToDuaBoard()
                                    },
                                    modifier = Modifier.testTag("ruhani_add_dua_board_${item.id}")
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (lang) {
                                                AppLanguage.BANGLA -> "ভুল রিপোর্ট করুন"
                                                AppLanguage.URDU -> "غلطی کی رپورٹ کریں"
                                                AppLanguage.ENGLISH -> "Report an Issue"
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
                                    modifier = Modifier.testTag("ruhani_report_btn_${item.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun HijriTwelveMonthGuideCard(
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
                                    color = if (active) colors.secondaryAccent.contrastOnAccent() else colors.titleText,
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
                                    tint = colors.primaryAccent.contrastOnAccent(),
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
                                    color = colors.primaryAccent.contrastOnAccent(),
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

internal fun formatRuhaniShareText(item: RuhaniIlajItem): String = buildString {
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
internal fun RuhaniFocusReaderOverlay(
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
                    val focusArabicKind = remember(item.arabic, settings.language) {
                        com.example.util.MixedScriptBidiHelper.detectScriptKind(item.arabic, settings.language)
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = surfaceColor,
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        when (focusArabicKind) {
                            com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE -> {
                                val focusSp = (settings.arabicFontSizeSp + 2f).coerceIn(22f, 34f)
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = com.example.util.MixedScriptBidiHelper.isolateMixedScriptForBidi(
                                            item.arabic,
                                            primaryIsRtl = true
                                        ),
                                        fontFamily = fonts.arabic,
                                        fontSize = focusSp.sp,
                                        lineHeight = (focusSp * 2.05f).sp,
                                        color = textColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 16.dp)
                                    )
                                }
                            }
                            com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE -> {
                                val urduSp = (settings.bodyFontSizeSp + 2f).coerceIn(16f, 24f)
                                IslamicRichText(
                                    text = item.arabic,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = fonts.urdu,
                                        fontSize = urduSp.sp,
                                        lineHeight = (urduSp * 2.25f).sp
                                    ),
                                    color = textColor,
                                    arabicColor = accentColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                )
                            }
                            else -> {
                                val mixedSp = (settings.bodyFontSizeSp + 1f).coerceIn(15.5f, 24f)
                                IslamicRichText(
                                    text = item.arabic,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = mixedSp.sp,
                                        lineHeight = (mixedSp * 1.92f).sp
                                    ),
                                    color = textColor,
                                    arabicColor = accentColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                )
                            }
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
