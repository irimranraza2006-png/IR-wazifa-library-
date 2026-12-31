package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalItem
import com.example.data.model.AmalProgress
import com.example.data.model.AppLanguage
import com.example.data.model.ProfileData
import com.example.i18n.formatDigits
import com.example.ui.components.ArabicAyahWithCircleMarker
import com.example.ui.components.ConfirmDeleteAmalDialog
import com.example.ui.components.CustomAmalDialog
import com.example.ui.components.GlassPillButton
import com.example.ui.components.IslamicRichText
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranicArabicText
import com.example.ui.components.StructuredProseView
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.contrastOnAccent

import androidx.compose.ui.platform.LocalContext
import com.example.data.local.NamazDailyLogEntity
import com.example.data.local.NaflDailyLogEntity
import com.example.data.model.HanafiPrayerSpecs
import com.example.data.model.PrayerFardStatus
import com.example.data.model.UserGenderMode
import com.example.ui.components.NamazWaqtTrackingCard
import com.example.ui.components.PreviousWaqtQazaAlertCard
import com.example.ui.components.performHapticTap
import com.example.util.AmalStepHelper
import com.example.util.PrayerQazaMotivationHelper
import com.example.util.PrayerTimeCalculator
import com.example.util.SurahLinkResolver
import com.example.util.TimeAwareAmalEngine
import java.util.Calendar

private val AMAL_TITLE_ARABIC_PAREN_REGEX = Regex("""^(.*?)\s*\(([\u0600-\u06FF\s]+)\)\s*$""")

private data class ProfileUndoCompletion(
    val amal: AmalItem,
    val viaCounter: Boolean,
    val prevCount: Int,
    val targetCount: Int
)

@Composable
fun ProfileDetailScreen(
    profile: ProfileData,
    progressMap: Map<String, AmalProgress>,
    bookmarkIds: Set<String>,
    highlightAmalId: String?,
    onBack: () -> Unit,
    onStepArabicSize: (Float) -> Unit,
    onToggleComplete: (AmalItem) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenCounter: (String) -> Unit,
    onQuickIncrementCounter: (amalId: String, nextCount: Int, target: Int) -> Unit = { _, _, _ -> },
    onOpenFocusSurah: (String) -> Unit,
    onSaveCustomAmal: (
        existingId: String?,
        profileId: String,
        sectionId: String,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int,
        allowDuplicates: Boolean
    ) -> Unit,
    onDeleteCustomAmal: (String) -> Unit,
    onOpenShajra: () -> Unit = {},
    onSetWazifaLanguage: (com.example.data.model.AppLanguage) -> Unit = {},
    onTogglePinAmal: (String) -> Unit = {},
    onHideAmal: (String) -> Unit = {},
    onRestoreHiddenAmals: (Set<String>) -> Unit = {},
    onOpenSurahQueue: (surahIds: List<Int>, startIndex: Int, initialAyah: Int?) -> Unit = { _, _, _ -> },
    namazLog: NamazDailyLogEntity? = null,
    naflLog: NaflDailyLogEntity? = null,
    onSetFardStatus: (PrayerFardStatus) -> Unit = {},
    onToggleSunnahCategory: (isMuakkadah: Boolean, rakats: Int, done: Boolean) -> Unit = { _, _, _ -> },
    onSetWitrStatus: (PrayerFardStatus) -> Unit = {},
    onAdjustNafl: (deltaRakats: Int, deltaPrayers: Int) -> Unit = { _, _ -> },
    todayNamazLogsByWaqt: Map<String, NamazDailyLogEntity> = emptyMap(),
    onMarkPreviousWaqtQazaDone: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val language = settings.language

    var guidelinesExpanded by remember(profile.id) { mutableStateOf(false) }
    val expandedCompletedSections = remember(profile.id) { mutableStateMapOf<String, Boolean>() }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingAmal by remember { mutableStateOf<AmalItem?>(null) }
    var pendingDeleteAmalId by remember { mutableStateOf<String?>(null) }
    var pendingHideAmal by remember { mutableStateOf<AmalItem?>(null) }
    var focusModeActive by remember(profile.id) { mutableStateOf(false) }
    var focusIndex by remember(profile.id) { mutableIntStateOf(0) }
    val dismissedExpiredIds = remember(profile.id) { mutableStateListOf<String>() }
    val recentlyCompletedKeepIds = remember(profile.id) { mutableStateListOf<String>() }
    var pendingUndo by remember(profile.id) { mutableStateOf<ProfileUndoCompletion?>(null) }

    LaunchedEffect(pendingUndo) {
        if (pendingUndo != null) {
            delay(3500L)
            pendingUndo = null
        }
    }

    val nowCal = remember(profile.id) { Calendar.getInstance() }
    val nowMinutesOfDay = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
    val city = remember(settings.prayerCityId) { PrayerTimeCalculator.cityById(settings.prayerCityId) }
    val prayerTimes = remember(settings.gpsLatitude, settings.gpsLongitude, city) {
        PrayerTimeCalculator.calculate(
            settings.gpsLatitude ?: city.latitude,
            settings.gpsLongitude ?: city.longitude,
            nowCal
        )
    }
    val expiryByAmalId = remember(profile, nowMinutesOfDay, prayerTimes, language) {
        buildMap {
            profile.sections.forEach { sec ->
                sec.amals.forEach { item ->
                    put(
                        item.id,
                        TimeAwareAmalEngine.classifyAmalTimeStatus(
                            amalId = item.id,
                            titleText = item.title.get(language),
                            profileId = profile.id,
                            nowMinutes = nowMinutesOfDay,
                            prayerTimes = prayerTimes
                        )
                    )
                }
            }
        }
    }

    BackHandler(enabled = focusModeActive) { focusModeActive = false }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val hiddenIds = settings.hiddenAmalIds
    val visibleTrackableAmals = remember(profile.trackableAmals, hiddenIds) {
        profile.trackableAmals.filter { it.id !in hiddenIds }
    }
    val hiddenInProfileIds = remember(profile.allAmals, hiddenIds) {
        profile.allAmals.map { it.id }.filter { it in hiddenIds }.toSet()
    }
    val completedCount = visibleTrackableAmals.count { progressMap[it.id]?.completed == true }
    val totalTrackable = visibleTrackableAmals.size.coerceAtLeast(1)
    val pendingTrackableAmals = remember(visibleTrackableAmals, progressMap) {
        visibleTrackableAmals.filter { progressMap[it.id]?.completed != true }
    }
    val remainingCount = pendingTrackableAmals.size
    val estimatedMinutes = remember(remainingCount) {
        (remainingCount * 2).coerceAtLeast(if (remainingCount > 0) 2 else 0)
    }

    // Scroll to highlighted amal if jumped from Search/Bookmarks
    LaunchedEffect(highlightAmalId, profile.id) {
        if (!highlightAmalId.isNullOrBlank()) {
            var idx = if (profile.guidelines.get(language).isNotBlank()) 1 else 0
            loop@ for (section in profile.sections) {
                idx += 1 // section header
                for (amal in section.amals) {
                    if (amal.id == highlightAmalId) {
                        listState.animateScrollToItem(idx)
                        break@loop
                    }
                    idx += 1
                }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sticky Liquid Glass Header
        LiquidGlassCard(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            cornerRadius = 22.dp,
            strongSurface = true,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backDesc,
                            tint = colors.titleText
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.title.get(language),
                            style = MaterialTheme.typography.titleMedium.copy(
                                lineHeight = if (language == AppLanguage.URDU) 34.sp else 24.sp
                            ),
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatDigits(completedCount, language)} / ${formatDigits(totalTrackable, language)} ${strings.completedLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = {
                            editingAmal = null
                            showAddEditDialog = true
                        },
                        shape = CircleShape,
                        color = colors.primaryAccent,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_add_amal_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = strings.addAmal,
                                tint = colors.primaryAccent.contrastOnAccent(),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Focused One-by-One Reading Mode when toggled on
        if (focusModeActive && profile.trackableAmals.isNotEmpty()) {
            val focusPool = if (pendingTrackableAmals.isNotEmpty()) pendingTrackableAmals else profile.trackableAmals
            val safeIdx = focusIndex.coerceIn(0, (focusPool.size - 1).coerceAtLeast(0))
            val currentFocusAmal = focusPool[safeIdx]
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    strongSurface = true,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (language) {
                                    com.example.data.model.AppLanguage.BANGLA -> "ফোকাস পাঠ (${formatDigits(safeIdx + 1, language)} / ${formatDigits(focusPool.size, language)})"
                                    com.example.data.model.AppLanguage.URDU -> "فوکس مطالعہ (${formatDigits(safeIdx + 1, language)} / ${formatDigits(focusPool.size, language)})"
                                    com.example.data.model.AppLanguage.ENGLISH -> "Focus Mode (${safeIdx + 1} / ${focusPool.size})"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { ((safeIdx + 1).toFloat() / focusPool.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                color = colors.doneAccent,
                                trackColor = colors.glassBorder.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            onClick = { focusModeActive = false },
                            shape = CircleShape,
                            color = colors.glassSurface,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("focus_mode_exit_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = when (language) {
                                        com.example.data.model.AppLanguage.BANGLA -> "তালিকায় ফিরুন"
                                        com.example.data.model.AppLanguage.URDU -> "فہرست"
                                        com.example.data.model.AppLanguage.ENGLISH -> "Exit"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                LaunchedEffect(highlightAmalId, focusPool) {
                    if (!highlightAmalId.isNullOrBlank()) {
                        val matchedIdx = focusPool.indexOfFirst { it.id == highlightAmalId }
                        if (matchedIdx >= 0 && matchedIdx != focusIndex) {
                            focusIndex = matchedIdx
                        }
                    }
                }

                AnimatedContent(
                    targetState = currentFocusAmal,
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = androidx.compose.animation.core.tween(320)) { it / 2 } + fadeIn(androidx.compose.animation.core.tween(240))) togetherWith
                            (slideOutHorizontally(animationSpec = androidx.compose.animation.core.tween(260)) { -it / 2 } + fadeOut(androidx.compose.animation.core.tween(180)))
                    },
                    label = "focus_amal_slide",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { animatedAmal ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item(key = "focus_card_${animatedAmal.id}") {
                            AmalGlassCard(
                                amal = animatedAmal,
                                progress = progressMap[animatedAmal.id],
                                isBookmarked = animatedAmal.id in bookmarkIds,
                                isPinned = animatedAmal.id in settings.pinnedAmalIds,
                                isHighlighted = false,
                                onToggleComplete = { onToggleComplete(animatedAmal) },
                                onToggleBookmark = { onToggleBookmark(animatedAmal.id) },
                                onTogglePin = { onTogglePinAmal(animatedAmal.id) },
                                onOpenCounter = { onOpenCounter(animatedAmal.id) },
                                onQuickIncrement = { nextCount, target ->
                                    onQuickIncrementCounter(animatedAmal.id, nextCount, target)
                                    if (nextCount >= target && pendingTrackableAmals.size > 1) {
                                        focusIndex = safeIdx.coerceAtMost((pendingTrackableAmals.size - 2).coerceAtLeast(0))
                                    }
                                },
                                onOpenFocusSurah = { onOpenFocusSurah(animatedAmal.id) },
                                onEditCustom = {
                                    editingAmal = animatedAmal
                                    showAddEditDialog = true
                                },
                                onDeleteCustom = { pendingDeleteAmalId = animatedAmal.id },
                                onRequestHide = { pendingHideAmal = animatedAmal },
                                onOpenShajra = onOpenShajra,
                                onOpenSurahQueue = onOpenSurahQueue
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { if (safeIdx > 0) focusIndex = safeIdx - 1 },
                        enabled = safeIdx > 0,
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .weight(0.36f)
                            .heightIn(min = 50.dp)
                            .testTag("focus_prev_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = when (language) {
                                    com.example.data.model.AppLanguage.BANGLA -> "পূর্ববর্তী"
                                    com.example.data.model.AppLanguage.URDU -> "پچھلا"
                                    com.example.data.model.AppLanguage.ENGLISH -> "Prev"
                                },
                                color = if (safeIdx > 0) colors.titleText else colors.mutedText.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            if (progressMap[currentFocusAmal.id]?.completed != true) {
                                onToggleComplete(currentFocusAmal)
                            }
                            if (pendingTrackableAmals.size <= 1) {
                                focusModeActive = false
                            } else {
                                focusIndex = (safeIdx).coerceAtMost((pendingTrackableAmals.size - 2).coerceAtLeast(0))
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.doneAccent,
                        modifier = Modifier
                            .weight(0.64f)
                            .heightIn(min = 50.dp)
                            .testTag("focus_done_next_btn")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.doneAccent.contrastOnAccent(),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (language) {
                                    com.example.data.model.AppLanguage.BANGLA -> if (remainingCount <= 1) "সম্পন্ন করুন" else "সম্পন্ন ও পরবর্তী"
                                    com.example.data.model.AppLanguage.URDU -> if (remainingCount <= 1) "مکمل کریں" else "مکمل اور اگلا"
                                    com.example.data.model.AppLanguage.ENGLISH -> if (remainingCount <= 1) "Mark Done" else "Done & Next"
                                },
                                color = colors.doneAccent.contrastOnAccent(),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        } else {
        // Scrollable Section & Amal Cards
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 720.dp)
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = 8.dp,
                bottom = 136.dp
            ),
            verticalArrangement = Arrangement.spacedBy((settings.cardDensity.spacingDp + 2).dp)
        ) {
            // Concise Amal Summary Strip + Focus Reading Mode Launcher
            if (profile.trackableAmals.isNotEmpty() && remainingCount > 0) {
                item(key = "amal_summary_strip") {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_summary_strip"),
                        cornerRadius = 18.dp,
                        strongSurface = true,
                        borderColor = colors.primaryAccent.copy(alpha = 0.28f),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (language) {
                                            com.example.data.model.AppLanguage.BANGLA -> "বাকি ${formatDigits(remainingCount, language)}টি আমল • ~${formatDigits(estimatedMinutes, language)} মি."
                                            com.example.data.model.AppLanguage.URDU -> "باقی ${formatDigits(remainingCount, language)} اعمال • ~${formatDigits(estimatedMinutes, language)} منٹ"
                                            com.example.data.model.AppLanguage.ENGLISH -> "$remainingCount remaining • ~$estimatedMinutes min"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when (language) {
                                            com.example.data.model.AppLanguage.BANGLA -> "ঘিজিমিজি ছাড়া একটি একটি করে পড়ুন"
                                            com.example.data.model.AppLanguage.URDU -> "یکسوئی سے ایک ایک کر کے پڑھیں"
                                            com.example.data.model.AppLanguage.ENGLISH -> "Read calmly one by one"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                                Surface(
                                    onClick = {
                                        focusIndex = 0
                                        focusModeActive = true
                                    },
                                    shape = CircleShape,
                                    color = colors.primaryAccent,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("profile_focus_mode_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = colors.primaryAccent.contrastOnAccent(),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = when (language) {
                                                com.example.data.model.AppLanguage.BANGLA -> "ফোকাস মোড"
                                                com.example.data.model.AppLanguage.URDU -> "فوکس موڈ"
                                                com.example.data.model.AppLanguage.ENGLISH -> "Focus Mode"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primaryAccent.contrastOnAccent(),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (completedCount.toFloat() / totalTrackable).coerceIn(0f, 1f) },
                                color = colors.doneAccent,
                                trackColor = colors.glassBorder.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }
            // Single-language selector for amal translation & virtue (independent of UI language)
            item(key = "wazifa_lang_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (language) {
                            com.example.data.model.AppLanguage.BANGLA -> "অনুবাদ ও ফযীলত:"
                            com.example.data.model.AppLanguage.URDU -> "ترجمہ و فضیلت:"
                            com.example.data.model.AppLanguage.ENGLISH -> "Meaning:"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        fontWeight = FontWeight.Medium
                    )
                    com.example.data.model.AppLanguage.entries.forEach { option ->
                        val isSelected = settings.wazifaLanguage == option
                        GlassPillButton(
                            onClick = { onSetWazifaLanguage(option) },
                            selected = isSelected,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("profile_wazifa_lang_${option.code}"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = option.nativeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) colors.primaryAccent else colors.bodyText,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Quick Section Jump Chips when multiple sections exist
            if (profile.sections.size > 1) {
                val guideTextForIdx = profile.guidelines.get(language)
                val pinnedAmalsForIdx = profile.allAmals.filter { it.id in settings.pinnedAmalIds && it.id !in hiddenIds }
                val showNamazTrackingForIdx = profile.id in HanafiPrayerSpecs.ALL.keys
                val isFemalePausedForIdx = settings.userGenderMode == UserGenderMode.FEMALE &&
                    settings.sistersPrivateLog.pauseActive
                val missedPrevForIdx = if (showNamazTrackingForIdx) {
                    PrayerQazaMotivationHelper.findMissedPreviousWaqt(
                        currentWaqtId = profile.id,
                        todayLogsByWaqt = todayNamazLogsByWaqt,
                        isFemalePaused = isFemalePausedForIdx
                    )
                } else null
                val sectionIndexMap = buildMap<String, Int> {
                    var idx = 0
                    if (profile.trackableAmals.isNotEmpty() && remainingCount > 0) idx++
                    idx++ // wazifa_lang_strip
                    idx++ // section_jump_strip
                    if (profile.trackableAmals.isNotEmpty() && completedCount >= profile.trackableAmals.size) idx++
                    if (pinnedAmalsForIdx.isNotEmpty()) idx += 1 + pinnedAmalsForIdx.size
                    if (guideTextForIdx.isNotBlank()) idx++
                    if (showNamazTrackingForIdx) {
                        if (missedPrevForIdx != null) idx++
                        idx++
                    }
                    profile.sections.forEach { sec ->
                        put(sec.id, idx)
                        val secPending = sec.amals.count { it.id == highlightAmalId || progressMap[it.id]?.completed != true }
                        val secCompleted = sec.amals.count { it.id != highlightAmalId && progressMap[it.id]?.completed == true }
                        idx += 1 + secPending
                        if (secCompleted > 0) {
                            idx += 1 + (if (expandedCompletedSections[sec.id] == true) secCompleted else 0)
                        }
                    }
                }
                item(key = "section_jump_strip") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 2.dp)
                            .testTag("profile_section_jump_strip"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        profile.sections.forEach { sec ->
                            val targetIdx = sectionIndexMap[sec.id] ?: 0
                            val secAllDone = sec.amals.isNotEmpty() && sec.amals.all { progressMap[it.id]?.completed == true }
                            Surface(
                                onClick = {
                                    scope.launch { listState.animateScrollToItem(targetIdx) }
                                },
                                shape = CircleShape,
                                color = if (secAllDone) {
                                    colors.doneAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)
                                } else {
                                    colors.glassSurface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (secAllDone) colors.doneAccent.copy(alpha = 0.42f) else colors.glassBorder
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_jump_chip_${sec.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (secAllDone) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = colors.doneAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = sec.title.get(language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (secAllDone) colors.doneAccent else colors.bodyText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Calm Waqt Completion Summary when all trackable amals are done
            if (profile.trackableAmals.isNotEmpty() && completedCount >= profile.trackableAmals.size) {
                item(key = "waqt_completed_summary") {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_completed_summary_card"),
                        cornerRadius = 18.dp,
                        borderColor = colors.doneAccent.copy(alpha = 0.50f),
                        strongSurface = true,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.doneAccent,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (language) {
                                        com.example.data.model.AppLanguage.BANGLA -> "مَا شَاءَ اللّٰهُ — এই ওয়াক্তের সব আমল সম্পন্ন"
                                        com.example.data.model.AppLanguage.URDU -> "ماشاءاللہ! اس وقت کے تمام اعمال مکمل"
                                        com.example.data.model.AppLanguage.ENGLISH -> "مَا شَاءَ اللّٰهُ — All amals for this waqt completed"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.doneAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when (language) {
                                        com.example.data.model.AppLanguage.BANGLA -> "আল্লাহ আপনার ইবাদত কবুল করুন"
                                        com.example.data.model.AppLanguage.URDU -> "اللہ آپ کی عبادت قبول فرمائے"
                                        com.example.data.model.AppLanguage.ENGLISH -> "May Allah accept your devotion"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }
                }
            }

            // Top Unhide-All / Hide-All bar when completed amals are hidden
            if (completedCount > 0) {
                val allCompletedVisible = profile.sections.all { sec ->
                    sec.amals.none { item ->
                        val p = progressMap[item.id]
                        p?.completed == true
                    } || expandedCompletedSections[sec.id] == true
                }
                item(key = "top_unhide_completed_bar") {
                    Surface(
                        onClick = {
                            val targetExpand = !allCompletedVisible
                            profile.sections.forEach { sec ->
                                expandedCompletedSections[sec.id] = targetExpand
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                        border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.30f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("top_unhide_completed_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.doneAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (language) {
                                    com.example.data.model.AppLanguage.BANGLA -> if (allCompletedVisible) {
                                        "সম্পন্ন আমলগুলো (${formatDigits(completedCount, language)}টি) • লুকান"
                                    } else {
                                        "সম্পন্ন ও লুকানো (${formatDigits(completedCount, language)}টি) • আনহাইড করুন"
                                    }
                                    com.example.data.model.AppLanguage.URDU -> if (allCompletedVisible) {
                                        "مکمل شدہ اعمال (${formatDigits(completedCount, language)}) • چھپائیں"
                                    } else {
                                        "مکمل و پوشیدہ (${formatDigits(completedCount, language)}) • دکھائیں"
                                    }
                                    com.example.data.model.AppLanguage.ENGLISH -> if (allCompletedVisible) {
                                        "Completed ($completedCount) • Hide all"
                                    } else {
                                        "Completed & hidden ($completedCount) • Show all"
                                    }
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.doneAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (allCompletedVisible) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (allCompletedVisible) "লুকান" else "দেখান",
                                tint = colors.doneAccent
                            )
                        }
                    }
                }
            }

            // Pinned Amals quick section inside this Waqt
            val pinnedAmals = profile.allAmals.filter { it.id in settings.pinnedAmalIds && it.id !in hiddenIds }
            if (pinnedAmals.isNotEmpty()) {
                item(key = "pinned_amals_header") {
                    Text(
                        text = when (language) {
                            com.example.data.model.AppLanguage.BANGLA -> "পিন করা আমল (${formatDigits(pinnedAmals.size, language)})"
                            com.example.data.model.AppLanguage.URDU -> "پن کردہ اعمال (${formatDigits(pinnedAmals.size, language)})"
                            com.example.data.model.AppLanguage.ENGLISH -> "Pinned Amals (${pinnedAmals.size})"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                }
                items(pinnedAmals, key = { "pinned_${it.id}" }) { amal ->
                    AmalGlassCard(
                        amal = amal,
                        progress = progressMap[amal.id],
                        isBookmarked = amal.id in bookmarkIds,
                        isPinned = true,
                        isHighlighted = amal.id == highlightAmalId,
                        onToggleComplete = { onToggleComplete(amal) },
                        onToggleBookmark = { onToggleBookmark(amal.id) },
                        onTogglePin = { onTogglePinAmal(amal.id) },
                        onOpenCounter = { onOpenCounter(amal.id) },
                        onQuickIncrement = { nextCount, target ->
                            onQuickIncrementCounter(amal.id, nextCount, target)
                        },
                        onOpenFocusSurah = { onOpenFocusSurah(amal.id) },
                        onEditCustom = {
                            editingAmal = amal
                            showAddEditDialog = true
                        },
                        onDeleteCustom = { pendingDeleteAmalId = amal.id },
                        onRequestHide = { pendingHideAmal = amal },
                        onOpenShajra = onOpenShajra,
                        onOpenSurahQueue = onOpenSurahQueue
                    )
                }
            }

            val guideText = profile.guidelines.get(language)
            if (guideText.isNotBlank()) {
                item(key = "guidelines_banner") {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guidelines_card"),
                        cornerRadius = 20.dp,
                        borderColor = colors.primaryAccent.copy(alpha = 0.35f),
                        onClick = { guidelinesExpanded = !guidelinesExpanded },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.guidelinesTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = if (guidelinesExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = colors.primaryAccent
                                )
                            }
                            AnimatedVisibility(
                                visible = guidelinesExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                StructuredProseView(
                                    text = guideText,
                                    bodyStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = settings.bodyFontSizeSp.sp,
                                        lineHeight = (settings.bodyFontSizeSp * 1.55f).sp
                                    ),
                                    bodyColor = colors.bodyText,
                                    accentColor = colors.primaryAccent,
                                    mutedColor = colors.mutedText
                                )
                            }
                        }
                    }
                }
            }

            val showNamazTracking = profile.id in HanafiPrayerSpecs.ALL.keys
            if (showNamazTracking) {
                val isFemalePaused = settings.userGenderMode == UserGenderMode.FEMALE &&
                    settings.sistersPrivateLog.pauseActive
                val missedPrev = PrayerQazaMotivationHelper.findMissedPreviousWaqt(
                    currentWaqtId = profile.id,
                    todayLogsByWaqt = todayNamazLogsByWaqt,
                    isFemalePaused = isFemalePaused
                )
                if (missedPrev != null) {
                    item(key = "prev_qaza_alert_${profile.id}") {
                        PreviousWaqtQazaAlertCard(
                            info = missedPrev,
                            onMarkQazaDone = { onMarkPreviousWaqtQazaDone(missedPrev.missedWaqtId) },
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }
                }
                item(key = "namaz_tracking_${profile.id}") {
                    NamazWaqtTrackingCard(
                        waqtId = profile.id,
                        log = namazLog,
                        naflLog = naflLog,
                        sunnahTrackingEnabled = settings.namazSunnahTrackingEnabled,
                        naflDailyGoalRakats = settings.naflDailyGoalRakats,
                        onSetFardStatus = onSetFardStatus,
                        onToggleSunnahCategory = onToggleSunnahCategory,
                        onSetWitrStatus = onSetWitrStatus,
                        onAdjustNafl = onAdjustNafl,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }
            }

            profile.sections.forEach { section ->
                item(key = "sec_${section.id}") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(18.dp)
                                    .clip(CircleShape)
                                    .background(colors.primaryAccent)
                            )
                            IslamicRichText(
                                text = section.title.get(language),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.titleText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        val note = section.note.get(language)
                        if (note.isNotBlank()) {
                            IslamicRichText(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                modifier = Modifier.padding(start = 11.dp)
                            )
                        }
                    }
                }

                val visibleSectionAmals = section.amals.filter { it.id !in hiddenIds }
                val activeUnfinished = visibleSectionAmals.filter { item ->
                    val status = expiryByAmalId[item.id] ?: TimeAwareAmalEngine.AmalTimeExpiry.ACTIVE
                    val autoSkipped = status == TimeAwareAmalEngine.AmalTimeExpiry.AUTO_SKIP_TAHAJJUD
                    val dismissed = item.id in dismissedExpiredIds
                    val p = progressMap[item.id]
                    val steps = AmalStepHelper.resolveSteps(item, language)
                    val done = if (steps.size > 1) {
                        val reqTotal = steps.sumOf { it.target }
                        p?.completed == true && (p.currentCount >= reqTotal)
                    } else {
                        p?.completed == true
                    }
                    !done && !autoSkipped && !dismissed
                }
                val pendingAmals = visibleSectionAmals.filter { item ->
                    val status = expiryByAmalId[item.id] ?: TimeAwareAmalEngine.AmalTimeExpiry.ACTIVE
                    val autoSkipped = status == TimeAwareAmalEngine.AmalTimeExpiry.AUTO_SKIP_TAHAJJUD
                    val dismissed = item.id in dismissedExpiredIds
                    val p = progressMap[item.id]
                    val steps = AmalStepHelper.resolveSteps(item, language)
                    val done = if (steps.size > 1) {
                        val reqTotal = steps.sumOf { it.target }
                        p?.completed == true && (p.currentCount >= reqTotal)
                    } else {
                        p?.completed == true
                    }
                    val keepVisibleAfterDone = false
                    item.id == highlightAmalId || (!autoSkipped && !dismissed && (!done || keepVisibleAfterDone))
                }
                val completedAmals = visibleSectionAmals.filter { item ->
                    item !in pendingAmals
                }
                val showCompletedSeparately = completedAmals.isNotEmpty()
                val visibleAmals = pendingAmals

                items(visibleAmals, key = { it.id }) { amal ->
                    val expiry = expiryByAmalId[amal.id] ?: TimeAwareAmalEngine.AmalTimeExpiry.ACTIVE
                    val curProg = progressMap[amal.id]
                    AmalGlassCard(
                        modifier = Modifier.animateItem(),
                        amal = amal,
                        progress = curProg,
                        isBookmarked = amal.id in bookmarkIds,
                        isPinned = amal.id in settings.pinnedAmalIds,
                        isHighlighted = amal.id == highlightAmalId,
                        isExpiredWazifa = expiry == TimeAwareAmalEngine.AmalTimeExpiry.EXPIRED_WAZIFA,
                        onDismissExpired = {
                            if (amal.id !in dismissedExpiredIds) dismissedExpiredIds.add(amal.id)
                        },
                        onToggleComplete = {
                            val wasDone = curProg?.completed == true
                            recentlyCompletedKeepIds.remove(amal.id)
                            if (!wasDone) {
                                val effectiveTarget = AmalStepHelper.effectiveTotalTarget(amal, language)
                                pendingUndo = ProfileUndoCompletion(
                                    amal = amal,
                                    viaCounter = false,
                                    prevCount = curProg?.currentCount ?: 0,
                                    targetCount = effectiveTarget
                                )
                            } else if (pendingUndo?.amal?.id == amal.id) {
                                pendingUndo = null
                            }
                            onToggleComplete(amal)
                        },
                        onToggleBookmark = { onToggleBookmark(amal.id) },
                        onTogglePin = { onTogglePinAmal(amal.id) },
                        onOpenCounter = { onOpenCounter(amal.id) },
                        onQuickIncrement = { nextCount, target ->
                            val prevCount = curProg?.currentCount ?: 0
                            val stepTotal = AmalStepHelper.effectiveTotalTarget(amal, language)
                            val effectiveTarget = if (stepTotal > target && AmalStepHelper.resolveSteps(amal, language).isNotEmpty()) stepTotal else target
                            val clampedNext = nextCount.coerceIn(0, effectiveTarget)
                            if (clampedNext == 0 || clampedNext >= effectiveTarget) {
                                recentlyCompletedKeepIds.remove(amal.id)
                            }
                            if (prevCount < effectiveTarget && clampedNext >= effectiveTarget) {
                                pendingUndo = ProfileUndoCompletion(
                                    amal = amal,
                                    viaCounter = true,
                                    prevCount = prevCount,
                                    targetCount = effectiveTarget
                                )
                            }
                            onQuickIncrementCounter(amal.id, clampedNext, effectiveTarget)
                        },
                        onOpenFocusSurah = { onOpenFocusSurah(amal.id) },
                        onEditCustom = {
                            editingAmal = amal
                            showAddEditDialog = true
                        },
                        onDeleteCustom = {
                            pendingDeleteAmalId = amal.id
                        },
                        onRequestHide = {
                            pendingHideAmal = amal
                        },
                        onOpenShajra = onOpenShajra,
                        onOpenSurahQueue = onOpenSurahQueue
                    )
                }

                if (showCompletedSeparately) {
                    val isExpanded = expandedCompletedSections[section.id] == true
                    val allSectionDone = pendingAmals.isEmpty()
                    item(key = "completed_toggle_${section.id}") {
                        Surface(
                            onClick = { expandedCompletedSections[section.id] = !isExpanded },
                            shape = RoundedCornerShape(14.dp),
                            color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                            border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("completed_toggle_${section.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.doneAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (allSectionDone) {
                                        when (language) {
                                            com.example.data.model.AppLanguage.URDU -> "اس باب کے تمام اعمال مکمل (${formatDigits(completedAmals.size, language)})"
                                            com.example.data.model.AppLanguage.ENGLISH -> "All ${completedAmals.size} completed in this section"
                                            else -> "এই অধ্যায়ের সবগুলো আমল সম্পন্ন (${formatDigits(completedAmals.size, language)}টি)"
                                        }
                                    } else {
                                        when (language) {
                                            com.example.data.model.AppLanguage.URDU -> "مکمل شدہ (${formatDigits(completedAmals.size, language)})"
                                            com.example.data.model.AppLanguage.ENGLISH -> "Completed (${completedAmals.size})"
                                            else -> "সম্পন্ন হয়েছে (${formatDigits(completedAmals.size, language)}টি)"
                                        }
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.doneAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (isExpanded) "লুকান" else "দেখুন",
                                    tint = colors.doneAccent
                                )
                            }
                        }
                    }
                    if (isExpanded) {
                        items(completedAmals, key = { it.id }) { amal ->
                            AmalGlassCard(
                                modifier = Modifier.animateItem(),
                                amal = amal,
                                progress = progressMap[amal.id],
                                isBookmarked = amal.id in bookmarkIds,
                                isPinned = amal.id in settings.pinnedAmalIds,
                                isHighlighted = amal.id == highlightAmalId,
                                onToggleComplete = { onToggleComplete(amal) },
                                onToggleBookmark = { onToggleBookmark(amal.id) },
                                onTogglePin = { onTogglePinAmal(amal.id) },
                                onOpenCounter = { onOpenCounter(amal.id) },
                                onQuickIncrement = { nextCount, target ->
                                    onQuickIncrementCounter(amal.id, nextCount, target)
                                },
                                onOpenFocusSurah = { onOpenFocusSurah(amal.id) },
                                onEditCustom = {
                                    editingAmal = amal
                                    showAddEditDialog = true
                                },
                                onDeleteCustom = {
                                    pendingDeleteAmalId = amal.id
                                },
                                onRequestHide = {
                                    pendingHideAmal = amal
                                },
                                onOpenShajra = onOpenShajra,
                                onOpenSurahQueue = onOpenSurahQueue
                            )
                        }
                    }
                }

            }

            if (profile.id == "fajr") {
                item(key = "fajr_shajra_card") {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .testTag("fajr_shajra_aaliya_card"),
                        cornerRadius = 20.dp,
                        borderColor = colors.primaryAccent.copy(alpha = 0.45f),
                        strongSurface = true,
                        onClick = onOpenShajra,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = when (language) {
                                        com.example.data.model.AppLanguage.BANGLA -> "শাজারায়ে আলীয়া কাদেরীয়া (২৩ শের)"
                                        com.example.data.model.AppLanguage.URDU -> "شجرہ عالیہ قادریہ (۲۳ اشعار)"
                                        com.example.data.model.AppLanguage.ENGLISH -> "Shajra-e-Aliya Qadiriya (23 Couplets)"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when (language) {
                                        com.example.data.model.AppLanguage.BANGLA -> "ফজরের নামাজের পর পাঠের জন্য পূর্ণ শাজারা ও অনুবাদ খুলুন"
                                        com.example.data.model.AppLanguage.URDU -> "نمازِ فجر کے بعد تلاوت کے لیے مکمل شجرہ اور ترجمہ کھولیں"
                                        com.example.data.model.AppLanguage.ENGLISH -> "Open full Shajra couplets and translation for after Fajr"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            if (hiddenInProfileIds.isNotEmpty()) {
                item(key = "restore_hidden_amals_footer") {
                    Surface(
                        onClick = { onRestoreHiddenAmals(hiddenInProfileIds) },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface.copy(alpha = if (colors.isDark) 0.55f else 0.78f),
                        border = BorderStroke(1.dp, colors.glassBorder.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(top = 6.dp)
                            .testTag("restore_hidden_amals_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Restore,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "লুকানো আমল ফিরিয়ে আনুন (${formatDigits(hiddenInProfileIds.size, language)}টি)"
                                    AppLanguage.URDU -> "چھپائے گئے اعمال واپس لائیں (${formatDigits(hiddenInProfileIds.size, language)})"
                                    AppLanguage.ENGLISH -> "Restore hidden amals (${hiddenInProfileIds.size})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        }
    }

        AnimatedVisibility(
            visible = pendingUndo != null,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .widthIn(max = 520.dp)
        ) {
            pendingUndo?.let { undo ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.titleText.copy(alpha = if (colors.isDark) 0.96f else 0.94f),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_undo_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = colors.doneAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "সম্পন্ন ও লুকানো হয়েছে"
                                AppLanguage.URDU -> "مکمل کر کے چھپا دیا گیا"
                                AppLanguage.ENGLISH -> "Completed & hidden"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.titleText.contrastOnAccent(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = {
                                if (undo.viaCounter) {
                                    onQuickIncrementCounter(undo.amal.id, undo.prevCount, undo.targetCount)
                                } else {
                                    onToggleComplete(undo.amal)
                                }
                                pendingUndo = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.doneAccent.copy(alpha = 0.22f),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("profile_undo_action_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "ফিরিয়ে আনুন"
                                        AppLanguage.URDU -> "واپس لائیں"
                                        AppLanguage.ENGLISH -> "Undo"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.doneAccent,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEditDialog) {
        CustomAmalDialog(
            profile = profile,
            editingAmal = editingAmal,
            onSave = { existingId, sectionId, title, arabic, translation, virtue, countTarget, allowDuplicates ->
                onSaveCustomAmal(
                    existingId,
                    profile.id,
                    sectionId,
                    title,
                    arabic,
                    translation,
                    virtue,
                    countTarget,
                    allowDuplicates
                )
                showAddEditDialog = false
                editingAmal = null
            },
            onDismiss = {
                showAddEditDialog = false
                editingAmal = null
            }
        )
    }

    pendingDeleteAmalId?.let { delId ->
        ConfirmDeleteAmalDialog(
            onConfirm = {
                onDeleteCustomAmal(delId)
                pendingDeleteAmalId = null
            },
            onDismiss = { pendingDeleteAmalId = null }
        )
    }

    pendingHideAmal?.let { hideTarget ->
        AlertDialog(
            onDismissRequest = { pendingHideAmal = null },
            containerColor = colors.glassSurfaceStrong,
            title = {
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "আসলেই কি সরিয়ে দিতে চান?"
                        AppLanguage.URDU -> "کیا آپ واقعی اسے ہٹانا چاہتے ہیں؟"
                        AppLanguage.ENGLISH -> "Remove this amal?"
                    },
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = hideTarget.title.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "এই আমলটি এই ওয়াক্তের তালিকা থেকে হাইড/সরিয়ে দেওয়া হবে। ভুল করে ট্যাপ হলে বাতিল করুন। পরে এই ওয়াক্তের নিচ থেকে আবার ফিরিয়ে আনতে পারবেন।"
                            AppLanguage.URDU -> "یہ عمل اس وقت کی فہرست سے ہٹا دیا جائے گا۔ اگر غلطی سے دب گیا ہو تو منسوخ کر دیں۔ بعد میں نیچے سے دوبارہ واپس لا سکتے ہیں۔"
                            AppLanguage.ENGLISH -> "This amal will be hidden from this waqt list. Cancel if tapped by mistake. You can restore it anytime from the bottom of this waqt."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onHideAmal(hideTarget.id)
                        pendingHideAmal = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_hide_amal_btn")
                ) {
                    Text(
                        when (language) {
                            AppLanguage.BANGLA -> "হ্যাঁ, সরিয়ে দিন"
                            AppLanguage.URDU -> "جی، ہٹا دیں"
                            AppLanguage.ENGLISH -> "Yes, Remove"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingHideAmal = null },
                    modifier = Modifier.testTag("cancel_hide_amal_btn")
                ) {
                    Text(strings.cancel, color = colors.mutedText)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AmalGlassCard(
    amal: AmalItem,
    progress: AmalProgress?,
    isBookmarked: Boolean,
    isPinned: Boolean = false,
    isHighlighted: Boolean,
    isExpiredWazifa: Boolean = false,
    onDismissExpired: () -> Unit = {},
    onToggleComplete: () -> Unit,
    onToggleBookmark: () -> Unit,
    onTogglePin: () -> Unit = {},
    onOpenCounter: () -> Unit,
    onQuickIncrement: (nextCount: Int, target: Int) -> Unit,
    onOpenFocusSurah: () -> Unit,
    onEditCustom: () -> Unit,
    onDeleteCustom: () -> Unit,
    onRequestHide: (() -> Unit)? = null,
    onOpenShajra: () -> Unit = {},
    onOpenSurahQueue: (surahIds: List<Int>, startIndex: Int, initialAyah: Int?) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val context = LocalContext.current
    val language = settings.wazifaLanguage

    val stepSpecs = remember(amal.id, language) { AmalStepHelper.resolveSteps(amal, language) }
    val isMultiStep = stepSpecs.size > 1
    var manualSelectedStepIdx by remember(amal.id) { mutableStateOf<Int?>(null) }
    var showAllStepBlocks by remember(amal.id) { mutableStateOf(false) }
    var lastCompletedStepHint by remember(amal.id) { mutableStateOf<String?>(null) }

    val rawCurrentCount = progress?.currentCount ?: 0
    val effectiveTotalTarget = if (isMultiStep) {
        stepSpecs.sumOf { it.target }
    } else {
        progress?.targetCount?.takeIf { it > 0 } ?: amal.countTarget.coerceAtLeast(1)
    }
    val stepState = remember(stepSpecs, rawCurrentCount, manualSelectedStepIdx) {
        if (isMultiStep) AmalStepHelper.computeState(stepSpecs, rawCurrentCount, manualSelectedStepIdx) else null
    }
    val isDone = if (isMultiStep) {
        (progress?.completed == true && rawCurrentCount >= effectiveTotalTarget) ||
            (stepState?.allStepsDone == true && rawCurrentCount >= effectiveTotalTarget)
    } else {
        progress?.completed == true
    }
    val currentCount = rawCurrentCount
    val targetCount = effectiveTotalTarget

    var showTranslation by remember(amal.id, settings.defaultShowTranslation) {
        mutableStateOf(settings.defaultShowTranslation || amal.isInfoOnly)
    }
    var showVirtue by remember(amal.id, settings.defaultShowVirtue) {
        mutableStateOf(settings.defaultShowVirtue || amal.id.startsWith("ruhani_"))
    }

    val translationText = amal.translation.get(language)
    val hasBlockTranslations = amal.arabicBlocks.any { it.translation.get(language).isNotBlank() }
    val hasAnyTranslation = translationText.isNotBlank() || hasBlockTranslations || amal.ayahs.isNotEmpty()
    val virtueText = amal.virtue.get(language)

    val borderCol = when {
        isHighlighted -> colors.primaryAccent
        isDone -> colors.doneAccent.copy(alpha = 0.45f)
        else -> colors.glassBorder.copy(alpha = 0.72f)
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("amal_card_${amal.id}"),
        cornerRadius = 18.dp,
        borderColor = borderCol,
        borderWidth = if (isHighlighted) 1.5.dp else 1.dp,
        contentPadding = PaddingValues(
            horizontal = settings.cardDensity.horizontalDp.dp,
            vertical = settings.cardDensity.verticalDp.dp
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Serial Pill + Title + Count Pill + Bookmark + Complete Checkmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top
                ) {
                    if (amal.serial.isNotBlank()) {
                        Text(
                            text = formatDigits(amal.serial, language),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val rawTitle = amal.title.get(language).trim()
                        val titleMatch = remember(rawTitle) { AMAL_TITLE_ARABIC_PAREN_REGEX.find(rawTitle) }
                        if (titleMatch != null && titleMatch.groupValues[1].isNotBlank()) {
                            val mainTitle = titleMatch.groupValues[1].trim()
                            val arabicBadge = titleMatch.groupValues[2].trim()
                            Text(
                                text = mainTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = if (language == AppLanguage.URDU) 34.sp else 24.sp
                                ),
                                color = colors.titleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.09f)
                            ) {
                                Text(
                                    text = arabicBadge,
                                    fontFamily = LocalAppFonts.current.arabic,
                                    fontSize = 14.sp,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            IslamicRichText(
                                text = rawTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = if (language == AppLanguage.URDU) 34.sp else 26.sp
                                ),
                                color = colors.titleText
                            )
                        }
                        if (isExpiredWazifa && !isDone) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFDC2626).copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                                    border = BorderStroke(0.8.dp, Color(0xFFDC2626).copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "সময় অতিক্রান্ত"
                                            AppLanguage.URDU -> "وقت گزر چکا"
                                            AppLanguage.ENGLISH -> "Time passed"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFDC2626),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    onClick = onDismissExpired,
                                    shape = CircleShape,
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(0.8.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("dismiss_expired_amal_${amal.id}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "লুকান"
                                                AppLanguage.URDU -> "چھپائیں"
                                                AppLanguage.ENGLISH -> "Hide"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.mutedText
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val countBadgeText = amal.countLabel.get(language)
                            val hideDuplicateCount = amal.hasCounter && countBadgeText.length <= 12
                            if (countBadgeText.isNotBlank() && !hideDuplicateCount) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = countBadgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (amal.isCustom) {
                                val isRuhani = amal.id.startsWith("ruhani_")
                                val badgeColor = if (isRuhani) colors.secondaryAccent else colors.doneAccent
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(badgeColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (isRuhani) strings.ruhaniAmalBadge else strings.customAmalBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            if (isPinned) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            if (isBookmarked) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                // Clean Action Icons: Complete Check + Overflow More menu (Pin / Bookmark / Edit / Delete)
                var showMoreMenu by remember(amal.id) { mutableStateOf(false) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleComplete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("complete_btn_${amal.id}")
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = if (isDone) strings.completedBadge else strings.markDone,
                            tint = if (isDone) colors.doneAccent else colors.mutedText,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { showMoreMenu = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("amal_more_btn_${amal.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = "More options",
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
                                        when (settings.language) {
                                            com.example.data.model.AppLanguage.BANGLA -> if (isPinned) "আনপিন করুন" else "উপরে পিন করুন"
                                            com.example.data.model.AppLanguage.URDU -> if (isPinned) "ان پن کریں" else "پن کریں"
                                            com.example.data.model.AppLanguage.ENGLISH -> if (isPinned) "Unpin" else "Pin to top"
                                        }
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = null,
                                        tint = if (isPinned) colors.primaryAccent else colors.mutedText
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onTogglePin()
                                },
                                modifier = Modifier.testTag("pin_btn_${amal.id}")
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(if (isBookmarked) strings.bookmarkRemoveDesc else strings.bookmarkAddDesc)
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        tint = if (isBookmarked) colors.primaryAccent else colors.mutedText
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onToggleBookmark()
                                },
                                modifier = Modifier.testTag("bookmark_btn_${amal.id}")
                            )
                            if (amal.isCustom) {
                                DropdownMenuItem(
                                    text = { Text(strings.editAmal) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = null,
                                            tint = colors.primaryAccent
                                        )
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        onEditCustom()
                                    },
                                    modifier = Modifier.testTag("edit_custom_${amal.id}")
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            strings.deleteAmal,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        onDeleteCustom()
                                    },
                                    modifier = Modifier.testTag("delete_custom_${amal.id}")
                                )
                            } else if (onRequestHide != null) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (settings.language) {
                                                AppLanguage.BANGLA -> "সরিয়ে দিন / হাইড করুন"
                                                AppLanguage.URDU -> "ہٹائیں / چھپائیں"
                                                AppLanguage.ENGLISH -> "Remove / Hide"
                                            },
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        onRequestHide()
                                    },
                                    modifier = Modifier.testTag("hide_amal_${amal.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Optional Bismillah
            if (!amal.bismillah.isNullOrBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = amal.bismillah,
                        fontFamily = fonts.arabic,
                        fontSize = (settings.arabicFontSizeSp - 2f).coerceAtLeast(18f).sp,
                        lineHeight = (settings.arabicFontSizeSp * settings.arabicLineHeightMultiplier).sp,
                        color = colors.primaryAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Sequential Multi-Step Switcher Bar (for multi-Surah, multi-Dua, multi-Wazifa, multi-phase Tasbih cards)
            if (isMultiStep && stepState != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("amal_multi_step_bar_${amal.id}"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val doneStepsCount = stepState.steps.indices.count {
                            stepState.stepCurrentCounts[it] >= stepState.steps[it].target
                        }
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "ধাপ ${formatDigits(stepState.activeStepIndex + 1, language)} / ${formatDigits(stepState.steps.size, language)} (সম্পন্ন ${formatDigits(doneStepsCount, language)})"
                                AppLanguage.URDU -> "مرحلہ ${formatDigits(stepState.activeStepIndex + 1, language)} / ${formatDigits(stepState.steps.size, language)} (مکمل ${formatDigits(doneStepsCount, language)})"
                                AppLanguage.ENGLISH -> "Step ${stepState.activeStepIndex + 1}/${stepState.steps.size} ($doneStepsCount done)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                        if (amal.arabicBlocks.size > 1) {
                            Surface(
                                onClick = { showAllStepBlocks = !showAllStepBlocks },
                                shape = CircleShape,
                                color = colors.glassSurfaceStrong,
                                border = BorderStroke(1.dp, colors.glassBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("amal_step_view_all_${amal.id}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (showAllStepBlocks) {
                                            when (language) {
                                                AppLanguage.BANGLA -> "শুধু বর্তমান ধাপ"
                                                AppLanguage.URDU -> "صرف موجودہ"
                                                AppLanguage.ENGLISH -> "Current only"
                                            }
                                        } else {
                                            when (language) {
                                                AppLanguage.BANGLA -> "সবগুলো দেখুন"
                                                AppLanguage.URDU -> "سب دیکھیں"
                                                AppLanguage.ENGLISH -> "View all"
                                            }
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    val stepRowState = rememberLazyListState()
                    LaunchedEffect(stepState.activeStepIndex, stepState.steps.size) {
                        if (stepState.steps.isNotEmpty()) {
                            stepRowState.animateScrollToItem(
                                index = stepState.activeStepIndex.coerceIn(0, stepState.steps.lastIndex)
                            )
                        }
                    }
                    LazyRow(
                        state = stepRowState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("amal_step_row_${amal.id}"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(stepState.steps, key = { idx, step -> "${amal.id}_step_${idx}_${step.label}" }) { idx, step ->
                            val sCount = stepState.stepCurrentCounts[idx]
                            val sDone = sCount >= step.target
                            val isActive = idx == stepState.activeStepIndex
                            val pillBg = when {
                                isActive && sDone -> colors.doneAccent
                                isActive -> colors.primaryAccent
                                sDone -> colors.doneAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f)
                                else -> colors.glassSurface
                            }
                            val pillFg = when {
                                isActive -> pillBg.contrastOnAccent()
                                sDone -> colors.doneAccent
                                else -> colors.bodyText
                            }
                            val pillBorder = when {
                                isActive -> pillBg
                                sDone -> colors.doneAccent.copy(alpha = 0.50f)
                                else -> colors.glassBorder
                            }
                            Surface(
                                onClick = {
                                    manualSelectedStepIdx = idx
                                    lastCompletedStepHint = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = pillBg,
                                border = BorderStroke(1.dp, pillBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("amal_step_chip_${amal.id}_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (sDone) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = pillFg,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = "${step.label} • ${formatDigits(sCount, language)}/${formatDigits(step.target, language)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = pillFg,
                                        fontWeight = if (isActive || sDone) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = lastCompletedStepHint != null && !stepState.allStepsDone) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.doneAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f))
                                .border(1.dp, colors.doneAccent.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.doneAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = lastCompletedStepHint.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.doneAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Standard Arabic Blocks (Always RTL, scaled by textBoxSizeScale; focuses active step in multi-step cards unless expanded)
            if (amal.arabicBlocks.isNotEmpty()) {
                val boxScale = settings.textBoxSizeScale
                val animatedStepKey = if (isMultiStep && stepState != null && !showAllStepBlocks && amal.arabicBlocks.size > 1) {
                    stepState.activeStepIndex
                } else {
                    -1
                }
                AnimatedContent(
                    targetState = animatedStepKey,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        if (targetState >= 0 && initialState >= 0 && targetState != initialState) {
                            (slideInHorizontally { width -> if (forward) width / 4 else -width / 4 } + fadeIn())
                                .togetherWith(
                                    slideOutHorizontally { width -> if (forward) -width / 4 else width / 4 } + fadeOut()
                                )
                        } else {
                            fadeIn() togetherWith fadeOut()
                        }
                    },
                    label = "amal_step_arabic_slide"
                ) { activeKey ->
                    val blocksToShow = if (activeKey >= 0 && stepState != null && activeKey in stepState.steps.indices) {
                        val activeBlockIdx = stepState.steps[activeKey].blockIndex
                        if (activeBlockIdx != null && activeBlockIdx in amal.arabicBlocks.indices) {
                            listOf(amal.arabicBlocks[activeBlockIdx])
                        } else {
                            amal.arabicBlocks
                        }
                    } else {
                        amal.arabicBlocks
                    }
                    Column(verticalArrangement = Arrangement.spacedBy((10f * boxScale).dp)) {
                        blocksToShow.forEach { block ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape((13f * boxScale).dp))
                                    .background(colors.arabicSurface)
                                    .border(
                                        0.75.dp,
                                        colors.glassBorder.copy(alpha = 0.38f),
                                        RoundedCornerShape((13f * boxScale).dp)
                                    )
                                    .padding(
                                        horizontal = (14f * boxScale).dp,
                                        vertical = (12f * boxScale).dp
                                    ),
                                verticalArrangement = Arrangement.spacedBy((8f * boxScale).dp)
                            ) {
                                val sub = block.subTitle?.get(language)
                                if (!sub.isNullOrBlank()) {
                                    IslamicRichText(
                                        text = sub,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = colors.primaryAccent
                                    )
                                }
                                if (!block.bismillah.isNullOrBlank()) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = block.bismillah,
                                            fontFamily = fonts.arabic,
                                            fontSize = (settings.arabicFontSizeSp - 3f).coerceAtLeast(17f).sp,
                                            lineHeight = (settings.arabicFontSizeSp * 1.82f).sp,
                                            color = colors.primaryAccent,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                if (block.arabic.isNotBlank()) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        QuranicArabicText(
                                            arabicText = block.arabic,
                                            fontSizeSp = settings.arabicFontSizeSp,
                                            lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                                            textColor = colors.titleText,
                                            textAlign = if (block.isPoetry) TextAlign.Center else TextAlign.Start,
                                            medallionColor = colors.primaryAccent,
                                            fontFamily = if (block.isPoetry) fonts.urdu else fonts.arabic,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                if (showTranslation && block.translation.get(language).isNotBlank()) {
                                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.6f))
                                    StructuredProseView(
                                        text = block.translation.get(language),
                                        bodyStyle = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = settings.bodyFontSizeSp.sp,
                                            lineHeight = (settings.bodyFontSizeSp * 1.55f).sp
                                        ),
                                        bodyColor = colors.bodyText,
                                        accentColor = colors.primaryAccent,
                                        mutedColor = colors.mutedText,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Long Surah Collapsible Card (Fast Isha scrolling — expands on tap or opens full-screen Focus Mode)
            if (amal.isLongSurah && amal.ayahs.isNotEmpty()) {
                var surahExpandedInline by remember(amal.id) { mutableStateOf(false) }
                val boxScale = settings.textBoxSizeScale

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape((14f * boxScale).dp))
                        .background(colors.arabicSurface)
                        .border(
                            1.dp,
                            colors.glassBorder.copy(alpha = 0.55f),
                            RoundedCornerShape((14f * boxScale).dp)
                        )
                        .padding((14f * boxScale).dp),
                    verticalArrangement = Arrangement.spacedBy((12f * boxScale).dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatDigits(amal.ayahs.size, language)} ${strings.totalAyahsSuffix}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        GlassPillButton(
                            onClick = onOpenFocusSurah,
                            selected = true,
                            modifier = Modifier.testTag("focus_mode_btn_${amal.id}"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.readingFocusBtn,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Subtle inline toggle pill so the Isha list stays light and ultra-responsive
                    GlassPillButton(
                        onClick = { surahExpandedInline = !surahExpandedInline },
                        selected = surahExpandedInline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("expand_surah_btn_${amal.id}"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (surahExpandedInline) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (surahExpandedInline) strings.collapseSurahBtn else strings.expandSurahBtn,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = surahExpandedInline,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HorizontalDivider(color = colors.glassBorder)
                            // Render EVERY Ayah completely when expanded (zero omissions!)
                            amal.ayahs.forEach { ayah ->
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            ArabicAyahWithCircleMarker(
                                                arabicText = ayah.arabic,
                                                ayahNumber = ayah.number,
                                                fontSizeSp = settings.arabicFontSizeSp,
                                                lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                                                textColor = colors.titleText,
                                                textAlign = TextAlign.Start,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    if (showTranslation) {
                                        val tr = ayah.translation.get(language)
                                        if (tr.isNotBlank()) {
                                            IslamicRichText(
                                                text = "${formatDigits(ayah.number, language)}. $tr",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontSize = settings.bodyFontSizeSp.sp,
                                                    lineHeight = (settings.bodyFontSizeSp * 1.55f).sp
                                                ),
                                                color = colors.bodyText,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    if (ayah.number < amal.ayahs.size) {
                                        HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Direct Sequential Surah Reading Action Bar (when amal references Quran Surahs)
            val surahLinks = remember(amal.id) { SurahLinkResolver.linksFor(amal.id) }
            if (surahLinks.isNotEmpty()) {
                val allSurahIds = remember(surahLinks) { surahLinks.map { it.surahNumber } }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = {
                            onOpenSurahQueue(allSurahIds, 0, surahLinks.first().startAyah)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.primaryAccent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("read_surah_queue_btn_${amal.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = colors.primaryAccent.contrastOnAccent(),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (surahLinks.size > 1) {
                                    when (settings.language) {
                                        com.example.data.model.AppLanguage.BANGLA -> "এই সূরাগুলো পড়ুন (${formatDigits(surahLinks.size, settings.language)}টি)"
                                        com.example.data.model.AppLanguage.URDU -> "یہ سورتیں پڑھیں (${formatDigits(surahLinks.size, settings.language)})"
                                        com.example.data.model.AppLanguage.ENGLISH -> "Read These Surahs (${surahLinks.size})"
                                    }
                                } else {
                                    when (settings.language) {
                                        com.example.data.model.AppLanguage.BANGLA -> "${surahLinks.first().label(settings.language)} পড়ুন"
                                        com.example.data.model.AppLanguage.URDU -> "${surahLinks.first().label(settings.language)} پڑھیں"
                                        com.example.data.model.AppLanguage.ENGLISH -> "Read ${surahLinks.first().label(settings.language)}"
                                    }
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent.contrastOnAccent(),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (surahLinks.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            surahLinks.forEachIndexed { idx, link ->
                                Surface(
                                    onClick = { onOpenSurahQueue(allSurahIds, idx, link.startAyah) },
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.09f),
                                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.32f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("read_surah_chip_${amal.id}_${link.surahNumber}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = link.label(settings.language),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Glass Action Pill Row: Translation, Virtue, Smart Counter, Custom Edit/Delete
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasAnyTranslation && !amal.isInfoOnly) {
                    GlassPillButton(
                        onClick = { showTranslation = !showTranslation },
                        selected = showTranslation,
                        modifier = Modifier.testTag("toggle_translation_${amal.id}"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = null,
                            tint = if (showTranslation) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.translationBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showTranslation) colors.primaryAccent else colors.bodyText,
                            fontWeight = if (showTranslation) FontWeight.Bold else FontWeight.Medium
                        )
                        Icon(
                            imageVector = if (showTranslation) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = if (showTranslation) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                if (virtueText.isNotBlank()) {
                    GlassPillButton(
                        onClick = { showVirtue = !showVirtue },
                        selected = showVirtue,
                        modifier = Modifier.testTag("toggle_virtue_${amal.id}"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = if (showVirtue) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.virtueBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showVirtue) colors.primaryAccent else colors.bodyText,
                            fontWeight = if (showVirtue) FontWeight.Bold else FontWeight.Medium
                        )
                        Icon(
                            imageVector = if (showVirtue) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = if (showVirtue) colors.primaryAccent else colors.mutedText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                if (amal.hasCounter) {
                    val accent = if (isDone) colors.doneAccent else colors.primaryAccent
                    val isSingleTapOneCount = targetCount == 1 && !isMultiStep
                    // Inline +1 quick counter pill (1-count amals complete & auto-collapse in 1 tap!)
                    GlassPillButton(
                        onClick = {
                            if (isDone && currentCount >= targetCount) {
                                manualSelectedStepIdx = null
                                lastCompletedStepHint = null
                                onQuickIncrement(0, effectiveTotalTarget)
                                if (settings.hapticEnabled) {
                                    performHapticTap(context, isComplete = false, isMilestone = false)
                                }
                            } else if (isSingleTapOneCount) {
                                onQuickIncrement(1, 1)
                                if (settings.hapticEnabled) {
                                    performHapticTap(context, isComplete = true, isMilestone = false)
                                }
                            } else if (isMultiStep && stepState != null) {
                                val prevState = stepState
                                val nextCumulative = AmalStepHelper.incrementStepCumulative(stepSpecs, currentCount)
                                val nextState = AmalStepHelper.computeState(stepSpecs, nextCumulative, null)
                                val prevActiveDone = prevState.stepCurrentCounts[prevState.activeStepIndex] >= prevState.activeStepTarget
                                val newStepFinished = !prevActiveDone &&
                                    nextState.stepCurrentCounts[prevState.activeStepIndex] >= prevState.activeStepTarget

                                if (newStepFinished && !nextState.allStepsDone) {
                                    manualSelectedStepIdx = null
                                    val doneLabel = prevState.activeStep.label
                                    val nextLabel = nextState.activeStep.label
                                    lastCompletedStepHint = when (language) {
                                        AppLanguage.BANGLA -> "$doneLabel সম্পন্ন — এখন $nextLabel পড়ুন"
                                        AppLanguage.URDU -> "$doneLabel مکمل — اب $nextLabel پڑھیں"
                                        AppLanguage.ENGLISH -> "$doneLabel done — now read $nextLabel"
                                    }
                                    if (settings.hapticEnabled) {
                                        performHapticTap(context, isComplete = false, isMilestone = true)
                                    }
                                } else {
                                    if (nextState.allStepsDone) lastCompletedStepHint = null
                                    if (settings.hapticEnabled) {
                                        performHapticTap(context, isComplete = nextState.allStepsDone, isMilestone = false)
                                    }
                                }
                                onQuickIncrement(nextCumulative, effectiveTotalTarget)
                            } else {
                                val next = (currentCount + 1).coerceAtMost(targetCount)
                                onQuickIncrement(next, targetCount)
                                if (settings.hapticEnabled) {
                                    val isComplete = next == targetCount
                                    val isMilestone = !isComplete && targetCount >= 50 && (next % 33 == 0 || next % 100 == 0)
                                    performHapticTap(context, isComplete = isComplete, isMilestone = isMilestone)
                                }
                            }
                        },
                        selected = isSingleTapOneCount || currentCount > 0,
                        accentColor = accent,
                        modifier = Modifier.testTag("inline_count_${amal.id}"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (isDone || isSingleTapOneCount) Icons.Filled.CheckCircle else Icons.Filled.Add,
                            contentDescription = if (isDone) strings.completedBadge else strings.markDone,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        val safeDisplayCount = currentCount.coerceAtMost(targetCount)
                        val pillText = when {
                            isSingleTapOneCount && isDone -> when (language) {
                                AppLanguage.BANGLA -> "সম্পন্ন ✓"
                                AppLanguage.URDU -> "مکمل ✓"
                                AppLanguage.ENGLISH -> "Done ✓"
                            }
                            isSingleTapOneCount -> when (language) {
                                AppLanguage.BANGLA -> "সম্পন্ন করুন (১ বার)"
                                AppLanguage.URDU -> "مکمل کریں (1 بار)"
                                AppLanguage.ENGLISH -> "Mark Done (1x)"
                            }
                            isMultiStep && stepState != null -> {
                                if (stepState.allStepsDone) {
                                    "${formatDigits(stepState.activeStepTarget, language)}/${formatDigits(stepState.activeStepTarget, language)}"
                                } else {
                                    "${formatDigits(stepState.activeStepCurrent, language)}/${formatDigits(stepState.activeStepTarget, language)}"
                                }
                            }
                            else -> "${formatDigits(safeDisplayCount, language)}/${formatDigits(targetCount, language)}"
                        }
                        Text(
                            text = pillText,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // Right-Thumb Floating Orb Launcher (only for >1 count or multi-step amals)
                    if (!isSingleTapOneCount) {
                        GlassPillButton(
                            onClick = onOpenCounter,
                            selected = false,
                            accentColor = accent,
                            modifier = Modifier.testTag("open_counter_${amal.id}"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = strings.counterBtn,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = strings.counterBtn,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                if (amal.id == "fajr_s2_5") {
                    GlassPillButton(
                        onClick = onOpenShajra,
                        selected = true,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_shajra_from_fajr_amal"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (settings.language) {
                                com.example.data.model.AppLanguage.BANGLA -> "শাজারায়ে আলীয়া কাদেরীয়া পড়ুন (২৩ শের)"
                                com.example.data.model.AppLanguage.URDU -> "شجرہ عالیہ قادریہ پڑھیں (۲۳ اشعار)"
                                com.example.data.model.AppLanguage.ENGLISH -> "Read Shajra-e-Aliya (23)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

            }

            // Expandable Whole-Amal Translation Panel (or Info-only panel like Urs dates / Advices / Madani Pearls)
            AnimatedVisibility(
                visible = showTranslation && translationText.isNotBlank(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.10f else 0.06f))
                        .padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!amal.isInfoOnly) {
                        Text(
                            text = strings.translationBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StructuredProseView(
                        text = translationText,
                        bodyStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = settings.bodyFontSizeSp.sp,
                            lineHeight = (settings.bodyFontSizeSp * 1.58f).sp
                        ),
                        bodyColor = colors.bodyText,
                        accentColor = colors.primaryAccent,
                        mutedColor = colors.mutedText
                    )
                }
            }

            // Expandable Virtue Panel
            AnimatedVisibility(
                visible = showVirtue && virtueText.isNotBlank(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.doneAccent.copy(alpha = if (colors.isDark) 0.11f else 0.06f))
                        .padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.virtueBtn,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.doneAccent,
                        fontWeight = FontWeight.Bold
                    )
                    StructuredProseView(
                        text = virtueText,
                        bodyStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = settings.bodyFontSizeSp.sp,
                            lineHeight = (settings.bodyFontSizeSp * 1.58f).sp
                        ),
                        bodyColor = colors.bodyText,
                        accentColor = colors.doneAccent,
                        mutedColor = colors.mutedText
                    )
                }
            }
        }
    }
}
