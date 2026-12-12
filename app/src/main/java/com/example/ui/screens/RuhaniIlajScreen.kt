package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomAmalEntity
import com.example.data.model.ProfileData
import com.example.data.model.QuranReference
import com.example.data.model.QuranReferenceExtractor
import com.example.data.model.RuhaniAiChatUiState
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.i18n.formatDigits
import com.example.ui.components.AssignRuhaniToWaqtSheet
import com.example.ui.components.IslamicRichText
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranDeepLinkRow
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

private val QUICK_SYMPTOM_CHIPS = listOf(
    "নামায",
    "অযু",
    "গোসল",
    "জানাযা",
    "জুমা",
    "ঈদ",
    "কাযা",
    "মাথা ব্যথা",
    "জ্বর",
    "ঘুম",
    "বদনযর",
    "যাদু",
    "ঋণ",
    "রিজিক",
    "স্মরণশক্তি",
    "দাঁত",
    "কিডনী",
    "ব্লাড প্রেসার",
    "সর্দি",
    "শত্রু",
    "দুশ্চিন্তা",
    "সন্তান",
    "পেটে ব্যথা",
    "চুল"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RuhaniIlajScreen(
    catalog: RuhaniIlajCatalog,
    profiles: List<ProfileData>,
    customAmals: List<CustomAmalEntity>,
    isSyncingOnline: Boolean,
    initialQuery: String = "",
    initialAiChatMode: Boolean = false,
    aiChatState: RuhaniAiChatUiState = RuhaniAiChatUiState(),
    onSendAiMessage: (String) -> Unit = {},
    onStopAiGeneration: () -> Unit = {},
    onRetryAiMessage: () -> Unit = {},
    onClearAiChat: () -> Unit = {},
    onSyncOnline: () -> Unit,
    onSyncSingleItemToWaqts: (RuhaniIlajItem, List<Pair<String, String>>, Int) -> Unit,
    onAssignBatchToWaqts: (List<RuhaniIlajItem>, List<Pair<String, String>>) -> Unit,
    onOpenQuickCounter: (RuhaniIlajItem) -> Unit,
    onOpenQuranReference: (QuranReference) -> Unit = {},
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
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var selectedCollection by remember { mutableStateOf("all") } // "all", "asma_wazaif", "rog_chikitsa", "osustho_abid"
    var selectedCategory by remember { mutableStateOf(RuhaniCategory.ALL) }
    var showDuroodIntro by remember { mutableStateOf(false) }

    // Multi-select batch assignment state
    var multiSelectMode by remember { mutableStateOf(false) }
    val selectedBatchIds = remember { mutableStateListOf<String>() }

    // Active assignment bottom sheet targets
    var sheetItems by remember { mutableStateOf<List<RuhaniIlajItem>?>(null) }

    val itemById = remember(catalog.items) { catalog.items.associateBy { it.id } }

    BackHandler {
        if (multiSelectMode) {
            multiSelectMode = false
            selectedBatchIds.clear()
        } else {
            onClose()
        }
    }

    // Count how many Waqts each Ruhani Ilaj item is already assigned to
    val assignedCountByItemId = remember(customAmals) {
        val counts = mutableMapOf<String, Int>()
        customAmals.forEach { entity ->
            if (entity.id.startsWith("ruhani_")) {
                // id format: ruhani_{itemId}_{profileId}__{sectionId}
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

    val filteredItems = remember(catalog.items, query, selectedCollection, selectedCategory) {
        catalog.items.filter { item ->
            val matchCollection = selectedCollection == "all" || item.collectionId == selectedCollection
            val matchCategory = selectedCategory == RuhaniCategory.ALL || item.category == selectedCategory
            matchCollection && matchCategory && item.matchesQuery(query)
        }
    }

    val activeCollectionMeta = remember(catalog.collections, selectedCollection) {
        if (selectedCollection == "all") catalog.collections
        else catalog.collections.filter { it.id == selectedCollection }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Minimal Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        if (multiSelectMode) {
                            multiSelectMode = false
                            selectedBatchIds.clear()
                        } else {
                            onClose()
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

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (showAiChat) strings.ruhaniModeAiChat else strings.ruhaniTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (showAiChat) {
                            "${if (aiChatState.isOnlineAvailable) strings.ruhaniAiOnlineBadge else strings.ruhaniAiOfflineBadge} • ${formatDigits(catalog.items.size, lang)} ${strings.amalsCountSuffix}"
                        } else {
                            "${formatDigits(filteredItems.size, lang)} / ${formatDigits(catalog.items.size, lang)} ${strings.amalsCountSuffix}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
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
                } else {
                    // Multi-select toggle pill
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

                    // Online sync button (Hybrid Offline + Online)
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

            // 2-Segment Mode Switcher: AI Chat vs Books & Library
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
                            .heightIn(min = 40.dp)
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
                            .heightIn(min = 40.dp)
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
                                text = "${strings.ruhaniModeLibrary} (${formatDigits(catalog.items.size, lang)})",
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

            if (showAiChat) {
                RuhaniAiChatPane(
                    chatState = aiChatState,
                    itemById = itemById,
                    assignedCountByItemId = assignedCountByItemId,
                    totalLibraryCount = catalog.items.size,
                    onSendMessage = onSendAiMessage,
                    onStopGenerating = onStopAiGeneration,
                    onRetryLast = onRetryAiMessage,
                    onAddToWaqt = { item -> sheetItems = listOf(item) },
                    onOpenCounter = onOpenQuickCounter,
                    onOpenQuranReference = onOpenQuranReference,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.weight(1f)
                )
            } else {
                // Main scrollable list
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = if (multiSelectMode && selectedBatchIds.isNotEmpty()) 112.dp else 136.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                // Live Search Input
                item(key = "ruhani_search_bar") {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                text = strings.ruhaniSearchPlaceholder,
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
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { query = "" },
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
                            .fillMaxWidth()
                            .testTag("ruhani_search_input")
                    )
                }

                // Quick Symptom Suggestion Chips (1-tap search for common problems)
                item(key = "ruhani_quick_symptoms") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        QUICK_SYMPTOM_CHIPS.forEach { symptom ->
                            val isSelected = query.trim().equals(symptom, ignoreCase = true)
                            Surface(
                                onClick = { query = if (isSelected) "" else symptom },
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
                                    text = symptom,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.White else colors.primaryAccent,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Collection Switcher Tabs
                item(key = "ruhani_collection_tabs") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CollectionFilterChip(
                            label = "${strings.ruhaniAllTab} (${formatDigits(catalog.items.size, lang)})",
                            selected = selectedCollection == "all",
                            onClick = { selectedCollection = "all" },
                            testTag = "ruhani_tab_all"
                        )
                        CollectionFilterChip(
                            label = strings.ruhaniAsmaTab,
                            selected = selectedCollection == "asma_wazaif",
                            onClick = { selectedCollection = "asma_wazaif" },
                            testTag = "ruhani_tab_asma"
                        )
                        CollectionFilterChip(
                            label = strings.ruhaniRogTab,
                            selected = selectedCollection == "rog_chikitsa",
                            onClick = { selectedCollection = "rog_chikitsa" },
                            testTag = "ruhani_tab_rog"
                        )
                        CollectionFilterChip(
                            label = strings.ruhaniOsusthoTab,
                            selected = selectedCollection == "osustho_abid",
                            onClick = { selectedCollection = "osustho_abid" },
                            testTag = "ruhani_tab_osustho"
                        )
                        CollectionFilterChip(
                            label = strings.ruhaniPanjSurahTab,
                            selected = selectedCollection == "panj_surah",
                            onClick = { selectedCollection = "panj_surah" },
                            testTag = "ruhani_tab_panj_surah"
                        )
                        CollectionFilterChip(
                            label = strings.ruhaniNamazAhkamTab,
                            selected = selectedCollection == "namaz_ahkam",
                            onClick = { selectedCollection = "namaz_ahkam" },
                            testTag = "ruhani_tab_namaz_ahkam"
                        )
                        val knownCollectionIds = remember {
                            setOf("asma_wazaif", "rog_chikitsa", "osustho_abid", "panj_surah", "namaz_ahkam")
                        }
                        catalog.collections
                            .filter { it.id.isNotBlank() && it.id !in knownCollectionIds }
                            .forEach { extraCol ->
                                CollectionFilterChip(
                                    label = "${extraCol.title} (${formatDigits(extraCol.count.coerceAtLeast(1), lang)})",
                                    selected = selectedCollection == extraCol.id,
                                    onClick = { selectedCollection = extraCol.id },
                                    testTag = "ruhani_tab_${extraCol.id}"
                                )
                            }
                    }
                }

                // Category Filter Row
                item(key = "ruhani_category_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        val cats = listOf(
                            RuhaniCategory.ALL to strings.ruhaniAllTab,
                            RuhaniCategory.HEALTH to strings.ruhaniCatHealth,
                            RuhaniCategory.PROTECTION to strings.ruhaniCatProtection,
                            RuhaniCategory.RIZQ to strings.ruhaniCatRizq,
                            RuhaniCategory.FAMILY to strings.ruhaniCatFamily,
                            RuhaniCategory.HEART to strings.ruhaniCatHeart,
                            RuhaniCategory.HERBAL to strings.ruhaniCatHerbal
                        )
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

                // Collapsible Durood Sharif Virtues & Attar Dua Intro Card
                if (query.isBlank() && activeCollectionMeta.isNotEmpty()) {
                    item(key = "ruhani_durood_intro_card") {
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
                                        activeCollectionMeta.forEach { meta ->
                                            if (meta.intro.isNotBlank()) {
                                                IslamicRichText(
                                                    text = meta.intro,
                                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                                    color = colors.bodyText
                                                )
                                            }
                                            if (meta.hadiths.isNotEmpty()) {
                                                meta.hadiths.forEach { hadith ->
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
                    }
                }

                // Empty search state
                if (filteredItems.isEmpty()) {
                    item(key = "ruhani_empty_state") {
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
                                    text = strings.noResultsFound,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Ruhani Ilaj Remedy Cards
                items(filteredItems, key = { it.id }) { item ->
                    val assignedCount = assignedCountByItemId[item.id] ?: 0
                    val isSelectedInBatch = item.id in selectedBatchIds

                    RuhaniIlajCard(
                        item = item,
                        assignedWaqtCount = assignedCount,
                        multiSelectMode = multiSelectMode,
                        isSelectedInBatch = isSelectedInBatch,
                        onToggleBatchSelect = {
                            if (isSelectedInBatch) selectedBatchIds.remove(item.id)
                            else selectedBatchIds.add(item.id)
                        },
                        onAddToWaqt = { sheetItems = listOf(item) },
                        onOpenCounter = { onOpenQuickCounter(item) },
                        onOpenQuranReference = onOpenQuranReference,
                        onCopy = {
                            val formatted = formatRuhaniShareText(item)
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText(item.title, formatted))
                            onShowMessage(strings.copiedToClipboardMsg)
                        },
                        onShare = {
                            val formatted = formatRuhaniShareText(item)
                            runCatching {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, item.title)
                                    putExtra(Intent.EXTRA_TEXT, formatted)
                                }
                                context.startActivity(Intent.createChooser(intent, strings.shareBtnLabel))
                            }
                        }
                    )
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
                            val orderedSelected = selectedBatchIds.mapNotNull { id ->
                                catalog.items.firstOrNull { it.id == id }
                            }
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
                            .heightIn(min = 44.dp)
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

    // Multi-Waqt 1-Click Assignment Sheet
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
}

@Composable
private fun CollectionFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primaryAccent else colors.glassSurface,
        border = BorderStroke(
            1.dp,
            if (selected) colors.primaryAccent else colors.glassBorder
        ),
        modifier = Modifier
            .heightIn(min = 38.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else colors.titleText,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun RuhaniIlajCard(
    item: RuhaniIlajItem,
    assignedWaqtCount: Int,
    multiSelectMode: Boolean,
    isSelectedInBatch: Boolean,
    onToggleBatchSelect: () -> Unit,
    onAddToWaqt: () -> Unit,
    onOpenCounter: () -> Unit,
    onOpenQuranReference: (QuranReference) -> Unit,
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
            // Header row: Serial badge + Title + Multi-select checkbox or Count badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isPrimaryCol = item.collectionId == "asma_wazaif" || item.collectionId == "namaz_ahkam"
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

            // Arabic Dhikr / Dua Display Box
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

            // Faithful Bangla Treatment / Wazifa Body
            IslamicRichText(
                text = item.body,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = settings.bodyFontSizeSp.sp,
                    lineHeight = (settings.bodyFontSizeSp * 1.52f).sp
                ),
                color = colors.bodyText
            )

            // 1-Tap Direct Quran Surah / Ayah Deep-Link Chips
            val quranRefs = remember(item.id) {
                QuranReferenceExtractor.extractReferences("${item.title}\n${item.body}")
            }
            if (quranRefs.isNotEmpty() && !multiSelectMode) {
                QuranDeepLinkRow(
                    references = quranRefs,
                    onOpenQuranReference = onOpenQuranReference
                )
            }

            // Action Row: Add to Waqt (Multi-Waqt) + Counter + Copy + Share
            if (!multiSelectMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isAssigned = assignedWaqtCount > 0
                    val waqtBtnColor = if (isAssigned) colors.doneAccent else colors.primaryAccent
                    Surface(
                        onClick = onAddToWaqt,
                        shape = CircleShape,
                        color = waqtBtnColor.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                        border = BorderStroke(1.dp, waqtBtnColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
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
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (item.countTarget > 1) {
                        Surface(
                            onClick = onOpenCounter,
                            shape = CircleShape,
                            color = colors.glassSurface,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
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
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = strings.copyBtnLabel,
                            tint = colors.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = strings.shareBtnLabel,
                            tint = colors.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatRuhaniShareText(item: RuhaniIlajItem): String = buildString {
    append("• ")
    append(item.title)
    if (item.arabic.isNotBlank()) {
        append("\n")
        append(item.arabic)
    }
    append("\n\n")
    append(item.body)
    if (item.source.isNotBlank()) {
        append("\n\n— ")
        append(item.source)
    }
}
