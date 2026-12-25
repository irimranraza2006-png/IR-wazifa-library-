package com.example.ui.screens

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalItem
import com.example.data.model.AmalProgress
import com.example.data.model.AmalStreakCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.IslamicContentBank
import com.example.data.model.MoodDuaGroup
import com.example.data.model.ProfileData
import com.example.data.model.QuranLastRead
import com.example.data.model.RuhaniIlajCatalog
import com.example.i18n.detectCurrentWaqt
import com.example.i18n.formatDigits
import com.example.i18n.isFriday
import com.example.ui.ShajrahUiState
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.IslamicPatternCanvas
import com.example.ui.components.IslamicRichText
import com.example.ui.components.IslamicShareCardDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.ShareCardPayload
import com.example.ui.components.formatSurahLabelWithoutTransliteration
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WarningAmber
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.UserGenderMode
import com.example.util.UserAvatarCircle
import com.example.util.ForbiddenTimeType
import com.example.util.HijriDate
import com.example.util.HijriDateAmalEngine
import com.example.util.HijriDateAmalPlan
import com.example.util.HijriDateHelper
import com.example.util.PrayerTimeCalculator
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.example.util.ClipboardHelper
import com.example.ui.components.DailyHadithCard
import com.example.ui.components.PreviousWaqtQazaAlertCard
import com.example.util.PrayerQazaMotivationHelper
import com.example.util.JummahPhase
import com.example.util.RightNowKind
import com.example.util.TimeAwareAmalEngine
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HomeScreen(
    uiState: ShajrahUiState,
    onOpenProfile: (String) -> Unit,
    onOpenShajra: () -> Unit,
    onOpenRuhaniIlaj: () -> Unit = {},
    onOpenRuhaniAiChat: (String) -> Unit = {},
    onOpenFreeTasbih: () -> Unit = {},
    onOpenFreeTasbihPreset: (tasbihId: String, target: Int) -> Unit = { _, _ -> },
    openHijriPopupOnStart: Boolean = false,
    openHijriTomorrowOnStart: Boolean = false,
    hijriLaunchToken: Int = 0,
    onOpenQiblaAndPrayer: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenSurahKahf: () -> Unit = {},
    onOpenNaykAamal: () -> Unit = {},
    onOpenDailyQuiz: () -> Unit = {},
    onOpenGenderLibrary: () -> Unit = {},
    onOpenUserProfileSheet: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    naykAamalDoneCount: Int = 0,
    naykAamalDailyTotal: Int = 0,
    onToggleJummahChecklistItem: (String) -> Unit = {},
    onToggleAmalCompleted: (AmalItem) -> Unit = {},
    onResumeQuran: (QuranLastRead) -> Unit = {},
    onOpenRuhaniSearch: (String) -> Unit = {},
    onOpenRuhaniBookAt: (collectionId: String, serial: Int?) -> Unit = { _, _ -> },
    onAddRuhaniItemToWaqt: (RuhaniIlajItem, String) -> Unit = { _, _ -> },
    onSaveSocialHandle: (String) -> Unit = {},
    onMarkHijriPopupShown: (String) -> Unit = {},
    onLoadHijriPlans: suspend (AppSettings, RuhaniIlajCatalog) -> Pair<HijriDateAmalPlan, HijriDateAmalPlan> = { s, c ->
        HijriDateAmalEngine.forTodayAndTomorrow(settings = s, catalog = c, candidateItems = emptyList())
    },
    todayNamazLogs: List<com.example.data.local.NamazDailyLogEntity> = emptyList(),
    onMarkPreviousWaqtQazaDone: (String) -> Unit = {},
    onAutoCheckMissedWaqts: (com.example.util.DailyPrayerTimes) -> Unit = {},
    onFetchActiveNotice: suspend () -> com.example.data.repository.AdminNoticeItem? = { null },
    onDismissAdminNotice: (String) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val fonts = LocalAppFonts.current
    val language = uiState.settings.language
    val isFemaleMode = uiState.settings.userGenderMode == UserGenderMode.FEMALE
    val isFemalePausedHome = isFemaleMode && uiState.settings.sistersPrivateLog.pauseActive

    var moodSharePayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var showHijriTomorrowTab by remember { mutableStateOf(openHijriTomorrowOnStart) }
    var showHijriPopupDialog by remember { mutableStateOf(false) }
    var showFullYearUrsDialog by remember { mutableStateOf(false) }
    var showDualFatihaDialog by remember { mutableStateOf(false) }
    var hijriPopupDismissedLocally by remember { mutableStateOf(false) }
    var activeAdminNotice by remember { mutableStateOf<com.example.data.repository.AdminNoticeItem?>(null) }

    LaunchedEffect(openHijriPopupOnStart, openHijriTomorrowOnStart, hijriLaunchToken) {
        if (openHijriPopupOnStart) {
            showHijriTomorrowTab = openHijriTomorrowOnStart
            showHijriPopupDialog = true
        }
    }

    LaunchedEffect(Unit) {
        activeAdminNotice = runCatching { onFetchActiveNotice() }
            .onFailure { err -> Log.w("HomeScreen", "Failed to fetch active admin notice", err) }
            .getOrNull()
    }

    var nowCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            val fresh = Calendar.getInstance()
            val curMinute = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
            val freshMinute = fresh.get(Calendar.HOUR_OF_DAY) * 60 + fresh.get(Calendar.MINUTE)
            val curDay = nowCalendar.get(Calendar.YEAR) * 1000 + nowCalendar.get(Calendar.DAY_OF_YEAR)
            val freshDay = fresh.get(Calendar.YEAR) * 1000 + fresh.get(Calendar.DAY_OF_YEAR)
            if (freshMinute != curMinute || freshDay != curDay) {
                nowCalendar = fresh
            }
            val sec = fresh.get(Calendar.SECOND)
            delay(((60 - sec).coerceIn(10, 60) * 1000L) + 150L)
        }
    }

    val selectedCity = remember(uiState.settings.prayerCityId) {
        PrayerTimeCalculator.cityById(uiState.settings.prayerCityId)
    }
    val lat = uiState.settings.gpsLatitude ?: selectedCity.latitude
    val lng = uiState.settings.gpsLongitude ?: selectedCity.longitude
    val calendarDayStamp = nowCalendar.get(Calendar.YEAR) * 1000 + nowCalendar.get(Calendar.DAY_OF_YEAR)
    val calendarMinuteStamp = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
    val prayerTimes = remember(lat, lng, calendarDayStamp) {
        PrayerTimeCalculator.calculate(lat, lng, nowCalendar)
    }
    LaunchedEffect(prayerTimes, calendarMinuteStamp / 5) {
        onAutoCheckMissedWaqts(prayerTimes)
    }
    val todayLogsByWaqt = remember(todayNamazLogs) {
        todayNamazLogs.associateBy { it.waqtId }
    }
    val namazStatusByWaqt = remember(todayLogsByWaqt) {
        todayLogsByWaqt.mapValues { com.example.data.model.PrayerFardStatus.fromKey(it.value.fardStatus) }
    }
    val nextWaqt = remember(prayerTimes, calendarMinuteStamp) { prayerTimes.nextWaqtInfo(nowCalendar) }
    val activeWaqtRemaining = remember(prayerTimes, calendarMinuteStamp) { prayerTimes.activeWaqtRemainingInfo(nowCalendar) }
    val activeMakruh = remember(prayerTimes, calendarMinuteStamp) { prayerTimes.activeForbiddenWindow(nowCalendar) }
    val activePrayerWaqtId = remember(prayerTimes, calendarMinuteStamp) {
        runCatching { prayerTimes.activeWaqtId(nowCalendar) }
            .onFailure { err -> Log.w("HomeScreen", "Failed to resolve active prayer waqt", err) }
            .getOrElse { detectCurrentWaqt(nowCalendar) }
    }
    val currentWaqt = activePrayerWaqtId
    val fridayNow = remember(nowCalendar) { isFriday(nowCalendar) }
    val activeWaqtText = remember(currentWaqt, fridayNow, strings) {
        when {
            fridayNow && currentWaqt == "zuhr" -> strings.activeWaqtJuma
            currentWaqt == "fajr" -> strings.activeWaqtFajr
            currentWaqt == "zuhr" -> strings.activeWaqtZuhr
            currentWaqt == "asr" -> strings.activeWaqtAsr
            currentWaqt == "maghrib" -> strings.activeWaqtMaghrib
            else -> strings.activeWaqtIsha
        }
    }

    val dailyProfiles = remember(uiState.profiles) {
        uiState.profiles.filter { it.id != "juma" }
    }
    val dailyRows = remember(dailyProfiles) { dailyProfiles.chunked(2) }
    val jumaProfile = remember(uiState.profiles) {
        uiState.profiles.firstOrNull { it.id == "juma" }
    }
    val chapterMap = remember(uiState.quran.chapters) {
        uiState.quran.chapters.associateBy { it.id }
    }
    val hijriDate = remember(nowCalendar, uiState.settings, uiState.hijriSyncRevision) {
        HijriDateHelper.fromSettings(uiState.settings, nowCalendar)
    }
    val hijriText = remember(hijriDate, language) {
        hijriDate.formatted(language)
    }
    val secondaryDatesText = remember(nowCalendar, language) {
        val bangla = com.example.util.MultiCalendarHelper.toBanglaSolar(nowCalendar).formattedShort(language)
        val greg = com.example.util.MultiCalendarHelper.formatGregorianShort(nowCalendar, language)
        "$bangla  •  $greg"
    }
    val bdSyncBadge = remember(uiState.settings, language, uiState.hijriSyncRevision) {
        HijriDateHelper.bangladeshSyncBadge(uiState.settings, language)
    }
    val specialDayNote = remember(hijriDate, language, isFemalePausedHome) {
        val ursBanner = HijriDateAmalEngine.specialBannerForDate(hijriDate, language)
        val ayyamNote = if (!isFemalePausedHome) HijriDateHelper.specialIslamicDayNote(hijriDate, language) else null
        when {
            ursBanner != null && ayyamNote != null && !ursBanner.contains(ayyamNote.take(10)) && !ayyamNote.contains(ursBanner.take(10)) ->
                "$ursBanner • $ayyamNote"
            else -> ursBanner ?: ayyamNote
        }
    }
    val fallbackHijriPlans = remember(
        nowCalendar,
        uiState.settings,
        uiState.hijriSyncRevision,
        language
    ) {
        HijriDateAmalEngine.forTodayAndTomorrow(
            settings = uiState.settings,
            catalog = uiState.ruhaniCatalog,
            language = language,
            nowCalendar = nowCalendar,
            candidateItems = emptyList()
        )
    }
    val loadedHijriPlans by produceState<Pair<HijriDateAmalPlan, HijriDateAmalPlan>?>(
        initialValue = null,
        uiState.settings,
        uiState.hijriSyncRevision,
        uiState.ruhaniCatalog.totalItemCount,
        language
    ) {
        if (uiState.ruhaniCatalog.totalItemCount > 0) {
            value = onLoadHijriPlans(uiState.settings, uiState.ruhaniCatalog)
        }
    }
    val (todayHijriPlan, tomorrowHijriPlan) = loadedHijriPlans ?: fallbackHijriPlans

    LaunchedEffect(
        todayHijriPlan.stamp,
        todayHijriPlan.isSpecialOccasion,
        uiState.settings.lastShownHijriPopupStamp,
        uiState.settings.hijriAmalReminderEnabled,
        uiState.ruhaniCatalog.totalItemCount,
        todayHijriPlan.recommendedItems.size,
        uiState.isLoading
    ) {
        if (!uiState.isLoading &&
            uiState.settings.hijriAmalReminderEnabled &&
            todayHijriPlan.isSpecialOccasion &&
            uiState.ruhaniCatalog.totalItemCount > 0 &&
            todayHijriPlan.recommendedItems.isNotEmpty() &&
            !hijriPopupDismissedLocally &&
            uiState.settings.lastShownHijriPopupStamp != todayHijriPlan.stamp
        ) {
            showHijriPopupDialog = true
        }
    }

    val todayKey = remember { AmalStreakCalculator.todayDateKey() }
    val todayCompleted = remember(dailyProfiles, uiState.progressMap) {
        dailyProfiles.sumOf { p ->
            p.trackableAmals.count { uiState.progressMap[it.id]?.completed == true }
        }
    }
    val todayTotal = remember(dailyProfiles) {
        dailyProfiles.sumOf { it.trackableAmals.size }.coerceAtLeast(1)
    }
    val todayProgressRatio = (todayCompleted.toFloat() / todayTotal.toFloat()).coerceIn(0f, 1f)
    val streakSummary = remember(
        uiState.settings.dailyAmalHistory,
        todayKey,
        todayCompleted,
        uiState.settings.excusedDatesForStreak
    ) {
        val merged = uiState.settings.dailyAmalHistory.toMutableMap().apply {
            val prev = this[todayKey] ?: 0
            if (todayCompleted > prev) this[todayKey] = todayCompleted
        }
        AmalStreakCalculator.compute(
            history = merged,
            todayKey = todayKey,
            excusedDates = uiState.settings.excusedDatesForStreak
        )
    }
    val homeLocationLabel = if (
        uiState.settings.gpsLatitude != null &&
        uiState.settings.gpsLongitude != null &&
        uiState.settings.gpsLocationLabel.isNotBlank()
    ) {
        uiState.settings.gpsLocationLabel
    } else {
        selectedCity.displayName(language)
    }
    val focusProfile = remember(uiState.profiles, currentWaqt, fridayNow) {
        val targetId = if (fridayNow && currentWaqt == "zuhr") "juma" else currentWaqt
        uiState.profiles.firstOrNull { it.id == targetId }
            ?: uiState.profiles.firstOrNull { it.id == currentWaqt }
    }
    val seasonalMonthGuide = remember(hijriDate.month) {
        if (hijriDate.month in setOf(1, 7, 8, 9, 10, 12)) {
            HijriDateAmalEngine.guideForMonth(hijriDate.month)
        } else {
            null
        }
    }

    val isLowEndScroll = com.example.ui.components.rememberIsLowEndDevice()
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val maxCollapsePx = remember(density, uiState.settings.showHomeQuickTools) {
        with(density) { (if (uiState.settings.showHomeQuickTools) 210.dp else 132.dp).toPx() }
    }
    var collapsePx by remember { mutableFloatStateOf(0f) }
    val collapseFractionRaw by remember(maxCollapsePx) {
        derivedStateOf {
            if (maxCollapsePx <= 0f) 0f else (collapsePx / maxCollapsePx).coerceIn(0f, 1f)
        }
    }
    val lowEndCollapsed by remember {
        derivedStateOf { collapseFractionRaw >= 0.35f }
    }
    val lowEndFoldAnim by animateFloatAsState(
        targetValue = if (lowEndCollapsed) 1f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "home_hero_fold_low_end"
    )
    // On budget phones (Vivo Y19/Y20), collapse uses a clean GPU-friendly animated toggle instead of per-pixel layout churn
    val collapseFraction = if (isLowEndScroll) {
        lowEndFoldAnim
    } else {
        (kotlin.math.round(collapseFractionRaw * 40f) / 40f)
    }
    // Separate smooth stages: greeting tucks away gently first, then Hero Panel folds to ~half-height and stays pinned
    val greetingFold = (collapseFraction / 0.38f).coerceIn(0f, 1f)
    val heroFold = ((collapseFraction - 0.14f) / 0.86f).coerceIn(0f, 1f)

    val heroNestedScroll = remember(maxCollapsePx, isLowEndScroll) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                if (dy < 0f && collapsePx < maxCollapsePx) {
                    val prev = collapsePx
                    collapsePx = (prev - dy).coerceIn(0f, maxCollapsePx)
                    val consumed = prev - collapsePx // negative
                    return if (isLowEndScroll) Offset.Zero else Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val dy = available.y
                if (dy > 0f && collapsePx > 0f) {
                    val prev = collapsePx
                    collapsePx = (prev - dy).coerceIn(0f, maxCollapsePx)
                    val used = prev - collapsePx // positive
                    return if (isLowEndScroll) Offset.Zero else Offset(0f, used)
                }
                return Offset.Zero
            }
        }
    }

    val goldAccent = Color(0xFFF5C451)
    val heroSuccess = colors.doneAccent
    val heroWarning = Color(0xFFF5C451)
    val heroDanger = MaterialTheme.colorScheme.error
    val heroTextSoft = Color.White.copy(alpha = 0.92f)
    val paletteGlow = when (uiState.settings.accentPalette) {
        com.example.data.model.AppAccentPalette.EMERALD -> colors.doneAccent
        com.example.data.model.AppAccentPalette.TEAL -> colors.primaryAccent
        com.example.data.model.AppAccentPalette.GOLD -> heroWarning
        com.example.data.model.AppAccentPalette.ROSE -> colors.secondaryAccent
        com.example.data.model.AppAccentPalette.SAPPHIRE -> colors.primaryAccent
    }
    val heroGradientColors = remember(
        currentWaqt,
        uiState.settings.dynamicWaqtAtmosphere,
        uiState.settings.accentPalette,
        colors.isDark
    ) {
        if (!colors.isDark) {
            if (uiState.settings.dynamicWaqtAtmosphere && uiState.settings.accentPalette != com.example.data.model.AppAccentPalette.ROSE) {
                when (currentWaqt) {
                    "fajr" -> listOf(Color(0xFF0E7490), Color(0xFF0284C7), Color(0xFF38BDF8))
                    "asr" -> listOf(Color(0xFF1D4ED8), Color(0xFF0369A1), Color(0xFFD97706))
                    "maghrib" -> listOf(Color(0xFF7C2D12), Color(0xFF9D174D), Color(0xFF1D4ED8))
                    "isha" -> listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF0284C7))
                    else -> when (uiState.settings.accentPalette) {
                        com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF047857), Color(0xFF059669), Color(0xFF10B981))
                        com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF0F766E), Color(0xFF0D9488), Color(0xFF14B8A6))
                        com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF92400E), Color(0xFFB45309), Color(0xFFD97706))
                        com.example.data.model.AppAccentPalette.ROSE -> listOf(Color(0xFF7D3A4E), Color(0xFF984B62), Color(0xFFAE6077))
                        com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF0369A1), Color(0xFF0284C7), Color(0xFF2563EB))
                    }
                }
            } else {
                when (uiState.settings.accentPalette) {
                    com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF047857), Color(0xFF059669), Color(0xFF10B981))
                    com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF0F766E), Color(0xFF0D9488), Color(0xFF14B8A6))
                    com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF92400E), Color(0xFFB45309), Color(0xFFD97706))
                    com.example.data.model.AppAccentPalette.ROSE -> when (currentWaqt) {
                        "fajr" -> listOf(Color(0xFF5A2A39), Color(0xFF8C455B), Color(0xFFAE6077))
                        "asr" -> listOf(Color(0xFF6B3043), Color(0xFF8C455B), Color(0xFFA1596E))
                        "maghrib" -> listOf(Color(0xFF582638), Color(0xFF7D3A4E), Color(0xFF9A5A3A))
                        "isha" -> listOf(Color(0xFF3E1F2A), Color(0xFF6B3043), Color(0xFF984B62))
                        else -> listOf(Color(0xFF7D3A4E), Color(0xFF984B62), Color(0xFFAE6077))
                    }
                    com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF0369A1), Color(0xFF0284C7), Color(0xFF2563EB))
                }
            }
        } else if (uiState.settings.dynamicWaqtAtmosphere && uiState.settings.accentPalette != com.example.data.model.AppAccentPalette.ROSE) {
            when (currentWaqt) {
                "fajr" -> listOf(Color(0xFF0A2233), Color(0xFF114B5F), Color(0xFF1F7A8C))
                "asr" -> listOf(Color(0xFF1E293B), Color(0xFF3F3D56), Color(0xFF9A6A38))
                "maghrib" -> listOf(Color(0xFF1B1933), Color(0xFF4A2545), Color(0xFF8C4A32))
                "isha" -> listOf(Color(0xFF050D1A), Color(0xFF0A1D37), Color(0xFF143559))
                else -> when (uiState.settings.accentPalette) {
                    com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF04261E), Color(0xFF064E3B), Color(0xFF047857))
                    com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF042429), Color(0xFF0B4650), Color(0xFF0F766E))
                    com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF231A0A), Color(0xFF4A3612), Color(0xFF7C5914))
                    com.example.data.model.AppAccentPalette.ROSE -> listOf(Color(0xFF28161E), Color(0xFF4A2634), Color(0xFF7D3A4E))
                    com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF071B34), Color(0xFF0B3A5E), Color(0xFF0369A1))
                }
            }
        } else {
            when (uiState.settings.accentPalette) {
                com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF04261E), Color(0xFF064E3B), Color(0xFF047857))
                com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF042429), Color(0xFF0B4650), Color(0xFF0F766E))
                com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF231A0A), Color(0xFF4A3612), Color(0xFF7C5914))
                com.example.data.model.AppAccentPalette.ROSE -> listOf(Color(0xFF28161E), Color(0xFF4A2634), Color(0xFF7D3A4E))
                com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF071B34), Color(0xFF0B3A5E), Color(0xFF0369A1))
            }
        }
    }
    val cyanGleam = paletteGlow

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .nestedScroll(heroNestedScroll),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // SINGLE PINNED COLLAPSIBLE HEADER: Greeting gently tucks away, and the REAL Hero Panel folds to ~half-height
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = lerp(8.dp, 4.dp, heroFold), bottom = lerp(4.dp, 6.dp, heroFold))
            ) {
                // Minimal Identity Strip + Active Waqt Pill (smoothly collapses out as user scrolls)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clipToBounds()
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            val targetH = (placeable.height * (1f - greetingFold)).toInt().coerceAtLeast(0)
                            layout(placeable.width, targetH) {
                                placeable.placeRelative(0, -(placeable.height - targetH) / 2)
                            }
                        }
                        .graphicsLayer { alpha = (1f - greetingFold * 1.4f).coerceIn(0f, 1f) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 4.dp)
                            .testTag("home_minimal_brand_header"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenUserProfileSheet)
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 2.dp, horizontal = 2.dp)
                                    .testTag("home_profile_greeting_btn")
                            ) {
                                UserAvatarCircle(
                                    avatarPath = uiState.settings.userAvatarPath,
                                    displayName = uiState.settings.userDisplayName,
                                    size = 40.dp
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    val trimmedName = uiState.settings.userDisplayName.trim()
                                    Text(
                                        text = if (trimmedName.isNotBlank()) trimmedName else "IR Wazifa Library",
                                        fontFamily = fonts.english,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.titleText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { showFullYearUrsDialog = true }
                                            .padding(vertical = 2.dp, horizontal = 2.dp)
                                            .testTag("home_open_urs_calendar_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = when (language) {
                                                AppLanguage.BANGLA -> "১২ মাসের উরস ও বিলাদত ক্যালেন্ডার"
                                                AppLanguage.URDU -> "سالانہ عرس و ولادت کیلنڈر"
                                                AppLanguage.ENGLISH -> "Annual Urs & Wiladat Calendar"
                                            },
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = hijriText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (bdSyncBadge != null) {
                                            Surface(
                                                shape = CircleShape,
                                                color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)
                                            ) {
                                                Text(
                                                    text = bdSyncBadge,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                    color = colors.doneAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = secondaryDatesText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = colors.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .padding(start = 2.dp)
                                            .testTag("home_secondary_dates_line")
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = onOpenQiblaAndPrayer,
                                shape = CircleShape,
                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(colors.doneAccent)
                                    )
                                    Text(
                                        text = activeWaqtText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                onClick = onOpenSettings,
                                shape = CircleShape,
                                color = colors.glassSurfaceStrong.copy(alpha = if (colors.isDark) 0.85f else 0.92f),
                                border = BorderStroke(1.dp, colors.glassBorder.copy(alpha = 0.72f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_open_settings_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = strings.navSettings,
                                        tint = colors.titleText,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(lerp(6.dp, 0.dp, greetingFold)))

                // THE REAL SANCTUARY HERO PANEL: Significantly compact, organized & elegant
                val heroCorner = lerp(22.dp, 18.dp, heroFold)
                val heroShape = RoundedCornerShape(heroCorner)
                val heroPaddingH = lerp(14.dp, 12.dp, heroFold)
                val heroPaddingV = lerp(12.dp, 8.dp, heroFold)
                val ringSize = lerp(58.dp, 46.dp, heroFold)
                val progressText = "${formatDigits(todayCompleted, language)}/${formatDigits(todayTotal, language)}"
                val progressFontSize = if (progressText.length >= 6) {
                    lerp(9.5.sp, 8.5.sp, heroFold)
                } else {
                    lerp(11.sp, 9.sp, heroFold)
                }

                val isLowEndHero = com.example.ui.components.rememberIsLowEndDevice()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isLowEndHero) Modifier else Modifier.shadow(
                                elevation = if (colors.isDark) lerp(6.dp, 4.dp, heroFold) else lerp(4.dp, 2.dp, heroFold),
                                shape = heroShape,
                                ambientColor = colors.primaryAccent.copy(alpha = 0.20f),
                                spotColor = colors.primaryAccent.copy(alpha = 0.24f)
                            )
                        )
                        .clip(heroShape)
                        .border(
                            width = if (activeMakruh != null) 1.6.dp else 1.1.dp,
                            brush = if (activeMakruh != null) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFEF4444).copy(alpha = 0.92f),
                                        Color(0xFFF97316).copy(alpha = 0.80f),
                                        Color(0xFFEF4444).copy(alpha = 0.85f)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(
                                        cyanGleam.copy(alpha = 0.55f),
                                        goldAccent.copy(alpha = 0.35f),
                                        cyanGleam.copy(alpha = 0.25f)
                                    )
                                )
                            },
                            shape = heroShape
                        )
                        .testTag("home_today_focus_hub")
                ) {
                    val animateHeroGlow = uiState.settings.backgroundAnimation && !isLowEndHero
                    val skyShift = if (animateHeroGlow) {
                        val inf = androidx.compose.animation.core.rememberInfiniteTransition(label = "sky_glow")
                        inf.animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                                animation = androidx.compose.animation.core.tween(9000, easing = androidx.compose.animation.core.LinearEasing),
                                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                            ),
                            label = "sky_shift"
                        ).value
                    } else {
                        0.3f
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val baseBrush = Brush.linearGradient(
                                    colors = heroGradientColors,
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height)
                                )
                                val sunCenter = Offset(size.width * 0.82f, size.height * 0.18f)
                                val sunRadius = size.width * 0.50f
                                val sunBrush = Brush.radialGradient(
                                    colors = listOf(goldAccent.copy(alpha = 0.24f), Color.Transparent),
                                    center = sunCenter,
                                    radius = sunRadius
                                )
                                val glowCenter = Offset(size.width * 0.14f, size.height * 0.85f)
                                val glowRadius = size.width * 0.52f
                                val glowBrush = Brush.radialGradient(
                                    colors = listOf(paletteGlow.copy(alpha = 0.22f), Color.Transparent),
                                    center = glowCenter,
                                    radius = glowRadius
                                )
                                onDrawBehind {
                                    drawRect(brush = baseBrush)
                                    val shift = if (animateHeroGlow) skyShift - 0.3f else 0f
                                    translate(left = size.width * 0.10f * shift, top = size.height * 0.08f * shift) {
                                        drawCircle(brush = sunBrush, radius = sunRadius, center = sunCenter)
                                    }
                                    translate(left = size.width * 0.07f * shift, top = 0f) {
                                        drawCircle(brush = glowBrush, radius = glowRadius, center = glowCenter)
                                    }
                                }
                            }
                    )

                    IslamicPatternCanvas(
                        modifier = Modifier.matchParentSize(),
                        lineColor = Color.White.copy(alpha = 0.08f)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = heroPaddingH, vertical = heroPaddingV)
                    ) {
                        // Top Row: Date Pill + Location/Streak (compact single row)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clipToBounds()
                                .layout { measurable, constraints ->
                                    val placeable = measurable.measure(constraints)
                                    val targetH = (placeable.height * (1f - heroFold)).toInt().coerceAtLeast(0)
                                    layout(placeable.width, targetH) {
                                        placeable.placeRelative(0, 0)
                                    }
                                }
                                .graphicsLayer { alpha = (1f - heroFold * 1.45f).coerceIn(0f, 1f) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Date badge in Hero
                                Surface(
                                    onClick = { showFullYearUrsDialog = true },
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.14f),
                                    border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.40f)),
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .testTag("home_hero_date_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = null,
                                            tint = goldAccent,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "$hijriText • $secondaryDatesText",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        onClick = onOpenQiblaAndPrayer,
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.12f),
                                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.20f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocationOn,
                                                contentDescription = null,
                                                tint = goldAccent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = homeLocationLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = heroTextSoft,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (uiState.settings.safarModeEnabled) {
                                        Surface(
                                            onClick = onOpenQiblaAndPrayer,
                                            shape = CircleShape,
                                            color = heroSuccess.copy(alpha = 0.28f),
                                            border = BorderStroke(1.dp, heroSuccess.copy(alpha = 0.65f)),
                                            modifier = Modifier.testTag("home_musafir_pill")
                                        ) {
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.URDU -> "مسافر"
                                                    AppLanguage.ENGLISH -> "Musafir"
                                                    else -> "মুসাফির"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    if (uiState.settings.showHomeStreak) {
                                        Surface(
                                            onClick = onOpenStats,
                                            shape = CircleShape,
                                            color = heroWarning.copy(alpha = 0.22f),
                                            border = BorderStroke(1.dp, heroWarning.copy(alpha = 0.55f)),
                                            modifier = Modifier.testTag("home_streak_pill")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.LocalFireDepartment,
                                                    contentDescription = "Streak",
                                                    tint = heroWarning,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = when (language) {
                                                        AppLanguage.BANGLA -> "${formatDigits(streakSummary.currentStreak, language)} দিন"
                                                        AppLanguage.URDU -> "${formatDigits(streakSummary.currentStreak, language)} دن"
                                                        AppLanguage.ENGLISH -> "${streakSummary.currentStreak}d"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = heroTextSoft,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // CORE ROW (always visible — smoothly compacts from full to ~half height)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = lerp(6.dp, 0.dp, heroFold)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenQiblaAndPrayer() },
                                verticalArrangement = Arrangement.spacedBy(lerp(3.dp, 1.dp, heroFold))
                            ) {
                                // Active Running Waqt + Remaining Time
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(colors.doneAccent)
                                    )
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "চলমান: ${waqtDisplayName(activeWaqtRemaining.waqtId, language)} • বাকি ${PrayerTimeCalculator.formatCountdown(activeWaqtRemaining.remainingMinutes, language)}"
                                            AppLanguage.URDU -> "جاری وقت: ${waqtDisplayName(activeWaqtRemaining.waqtId, language)} • باقی ${PrayerTimeCalculator.formatCountdown(activeWaqtRemaining.remainingMinutes, language)}"
                                            AppLanguage.ENGLISH -> "Active: ${waqtDisplayName(activeWaqtRemaining.waqtId, language)} • ${PrayerTimeCalculator.formatCountdown(activeWaqtRemaining.remainingMinutes, language)} left"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = cyanGleam,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Next Waqt Start Time
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "পরবর্তী: ${waqtDisplayName(nextWaqt.waqtId, language)} শুরু ${PrayerTimeCalculator.formatMinutes12Hour(nextWaqt.targetMinutes, language)}"
                                        AppLanguage.URDU -> "اگلی نماز: ${waqtDisplayName(nextWaqt.waqtId, language)} شروع ${PrayerTimeCalculator.formatMinutes12Hour(nextWaqt.targetMinutes, language)}"
                                        AppLanguage.ENGLISH -> "Next: ${waqtDisplayName(nextWaqt.waqtId, language)} at ${PrayerTimeCalculator.formatMinutes12Hour(nextWaqt.targetMinutes, language)}"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = lerp(17.sp, 15.sp, heroFold),
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                if (uiState.settings.showHomeSehriIftar) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clipToBounds()
                                            .layout { measurable, constraints ->
                                                val placeable = measurable.measure(constraints)
                                                val targetH = (placeable.height * (1f - heroFold)).toInt().coerceAtLeast(0)
                                                layout(placeable.width, targetH) {
                                                    placeable.placeRelative(0, 0)
                                                }
                                            }
                                            .graphicsLayer { alpha = (1f - heroFold * 1.6f).coerceIn(0f, 1f) }
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.BANGLA -> "সেহরি ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, language)}"
                                                    AppLanguage.URDU -> "سحر ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, language)}"
                                                    AppLanguage.ENGLISH -> "Sehri ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, language)}"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = paletteGlow,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.BANGLA -> "ইফতার ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, language)}"
                                                    AppLanguage.URDU -> "افطار ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, language)}"
                                                    AppLanguage.ENGLISH -> "Iftar ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, language)}"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = heroWarning,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                if (activeMakruh != null) {
                                    val makruhTitle = when (activeMakruh.type) {
                                        ForbiddenTimeType.SUNRISE -> when (language) {
                                            AppLanguage.BANGLA -> "মাকরূহ সময়: সূর্যোদয়"
                                            AppLanguage.URDU -> "مکروہ وقت: طلوعِ آفتاب"
                                            AppLanguage.ENGLISH -> "Makruh Time: Sunrise"
                                        }
                                        ForbiddenTimeType.ZAWAL -> when (language) {
                                            AppLanguage.BANGLA -> "মাকরূহ সময়: দ্বিপ্রহর (যাওয়াল)"
                                            AppLanguage.URDU -> "مکروہ وقت: زوال"
                                            AppLanguage.ENGLISH -> "Makruh Time: Solar Noon"
                                        }
                                        ForbiddenTimeType.SUNSET -> when (language) {
                                            AppLanguage.BANGLA -> "মাকরূহ সময়: সূর্যাস্তের পূর্ব"
                                            AppLanguage.URDU -> "مکروہ وقت: غروب سے قبل"
                                            AppLanguage.ENGLISH -> "Makruh Time: Pre-Sunset"
                                        }
                                    }
                                    val remText = PrayerTimeCalculator.formatCountdown(activeMakruh.remainingMinutes, language)
                                    Surface(
                                        onClick = onOpenQiblaAndPrayer,
                                        shape = RoundedCornerShape(10.dp),
                                        color = heroDanger.copy(alpha = 0.28f),
                                        border = BorderStroke(1.dp, heroDanger.copy(alpha = 0.72f)),
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .testTag("home_makruh_warning_banner")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Warning,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "$makruhTitle • $remText",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier.clickable { onOpenStats() },
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressRing(
                                    progress = todayProgressRatio,
                                    modifier = Modifier.size(ringSize),
                                    strokeWidth = lerp(4.5.dp, 3.8.dp, heroFold),
                                    trackColor = Color.White.copy(alpha = 0.16f),
                                    progressColor = cyanGleam,
                                    secondaryColor = goldAccent
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    ) {
                                        Text(
                                            text = progressText,
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = progressFontSize),
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Clip
                                        )
                                        if (heroFold < 0.72f) {
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.BANGLA -> "আমল"
                                                    AppLanguage.URDU -> "عمل"
                                                    AppLanguage.ENGLISH -> "Done"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                color = paletteGlow.copy(alpha = (1f - heroFold * 1.4f).coerceIn(0f, 1f)),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Milestone Nudge + 1-tap "Next Amal" CTA — fades cleanly as Hero folds
                        if (dailyProfiles.isNotEmpty()) {
                            val remainingToday = (todayTotal - todayCompleted).coerceAtLeast(0)
                            val activeWaqtProfile = dailyProfiles.firstOrNull { it.id == currentWaqt }
                                ?: dailyProfiles.firstOrNull { p -> p.trackableAmals.any { uiState.progressMap[it.id]?.completed != true } }
                                ?: dailyProfiles.first()
                            val nextMilestoneDay = when {
                                streakSummary.currentStreak in 1..6 -> 7
                                streakSummary.currentStreak in 8..13 -> 14
                                streakSummary.currentStreak in 15..29 -> 30
                                else -> null
                            }
                            val nudgeText = when {
                                todayTotal > 0 && remainingToday == 0 -> when (language) {
                                    AppLanguage.URDU -> "ماشاءاللہ! آج کے تمام اعمال مکمل"
                                    AppLanguage.ENGLISH -> "MashaAllah! All daily amals done"
                                    AppLanguage.BANGLA -> "মাশাআল্লাহ! আজকের সব আমল সম্পন্ন"
                                }
                                remainingToday in 1..3 -> when (language) {
                                    AppLanguage.URDU -> "صرف ${formatDigits(remainingToday, language)} اعمال باقی ہیں — مکمل کریں!"
                                    AppLanguage.ENGLISH -> "Only $remainingToday amals left for 100%!"
                                    AppLanguage.BANGLA -> "আর ${formatDigits(remainingToday, language)}টি আমল করলেই আজ ১০০%!"
                                }
                                nextMilestoneDay != null && (nextMilestoneDay - streakSummary.currentStreak) <= 2 -> {
                                    val daysLeft = nextMilestoneDay - streakSummary.currentStreak
                                    when (language) {
                                        AppLanguage.URDU -> "${formatDigits(nextMilestoneDay, language)} دن کے اسٹریک میں ${formatDigits(daysLeft, language)} دن باقی"
                                        AppLanguage.ENGLISH -> "$daysLeft day(s) to $nextMilestoneDay-day streak!"
                                        AppLanguage.BANGLA -> "${formatDigits(nextMilestoneDay, language)} দিনের স্ট্রিকে আর ${formatDigits(daysLeft, language)} দিন বাকি"
                                    }
                                }
                                else -> when (language) {
                                    AppLanguage.URDU -> "${waqtDisplayName(activeWaqtProfile.id, language)} کے اعمال شروع کریں"
                                    AppLanguage.ENGLISH -> "Continue ${waqtDisplayName(activeWaqtProfile.id, language)} amals"
                                    AppLanguage.BANGLA -> "${waqtDisplayName(activeWaqtProfile.id, language)}-এর আমল চালিয়ে যান"
                                }
                            }
                            val secondaryFadeAlpha = (1f - heroFold * 2.4f).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clipToBounds()
                                    .layout { measurable, constraints ->
                                        val placeable = measurable.measure(constraints)
                                        val targetH = (placeable.height * (1f - heroFold)).toInt().coerceAtLeast(0)
                                        layout(placeable.width, targetH) {
                                            placeable.placeRelative(0, 0)
                                        }
                                    }
                                    .graphicsLayer { alpha = secondaryFadeAlpha }
                            ) {
                                Surface(
                                    onClick = { onOpenProfile(activeWaqtProfile.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (remainingToday == 0 && todayTotal > 0) {
                                        heroSuccess.copy(alpha = 0.22f)
                                    } else {
                                        Color.White.copy(alpha = 0.12f)
                                    },
                                    border = BorderStroke(
                                        0.9.dp,
                                        if (remainingToday == 0 && todayTotal > 0) heroSuccess.copy(alpha = 0.55f)
                                        else Color.White.copy(alpha = 0.22f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp)
                                        .heightIn(min = 48.dp)
                                        .testTag("home_hero_next_amal_btn")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = nudgeText,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = CircleShape,
                                            color = goldAccent
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = when (language) {
                                                        AppLanguage.URDU -> "اگلا عمل"
                                                        AppLanguage.ENGLISH -> "Next Amal"
                                                        AppLanguage.BANGLA -> "নেক্সট আমল"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = Color(0xFF1F1600),
                                                    maxLines = 1
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = Color(0xFF1F1600),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Quick Tools Row — folds away cleanly when Hero collapses to half-height
                        if (uiState.settings.showHomeQuickTools) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clipToBounds()
                                    .layout { measurable, constraints ->
                                        val placeable = measurable.measure(constraints)
                                        val targetH = (placeable.height * (1f - heroFold)).toInt().coerceAtLeast(0)
                                        layout(placeable.width, targetH) {
                                            placeable.placeRelative(0, 0)
                                        }
                                    }
                                    .graphicsLayer { alpha = (1f - heroFold * 1.6f).coerceIn(0f, 1f) }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        HeroQuickActionTile(
                                            icon = Icons.Filled.Explore,
                                            label = when (language) {
                                                AppLanguage.BANGLA -> "কিবলা ও সময়"
                                                AppLanguage.URDU -> "قبلہ و اوقات"
                                                AppLanguage.ENGLISH -> "Qibla"
                                            },
                                            iconTint = cyanGleam,
                                            onClick = onOpenQiblaAndPrayer,
                                            testTag = "home_quick_qibla_btn",
                                            modifier = Modifier.weight(1f)
                                        )
                                        HeroQuickActionTile(
                                            icon = Icons.Filled.AutoAwesome,
                                            label = when (language) {
                                                AppLanguage.BANGLA -> "এআই চ্যাট"
                                                AppLanguage.URDU -> "AI چیٹ"
                                                AppLanguage.ENGLISH -> "AI Chat"
                                            },
                                            iconTint = goldAccent,
                                            onClick = { onOpenRuhaniAiChat("") },
                                            testTag = "home_quick_ai_btn",
                                            modifier = Modifier.weight(1f)
                                        )
                                        HeroQuickActionTile(
                                            icon = Icons.Filled.TouchApp,
                                            label = when (language) {
                                                AppLanguage.BANGLA -> "তাসবীহ"
                                                AppLanguage.URDU -> "تسبیح"
                                                AppLanguage.ENGLISH -> "Tasbih"
                                            },
                                            iconTint = heroSuccess,
                                            onClick = onOpenFreeTasbih,
                                            testTag = "home_quick_tasbih_btn",
                                            modifier = Modifier.weight(1f)
                                        )
                                        HeroQuickActionTile(
                                            icon = Icons.Filled.BarChart,
                                            label = when (language) {
                                                AppLanguage.BANGLA -> "রিপোর্ট"
                                                AppLanguage.URDU -> "رپورٹ"
                                                AppLanguage.ENGLISH -> "Report"
                                            },
                                            iconTint = heroWarning,
                                            onClick = onOpenStats,
                                            testTag = "home_quick_stats_btn",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (specialDayNote != null) {
                item(key = "home_special_day_banner") {
                    Surface(
                        onClick = {
                            showHijriTomorrowTab = false
                            showHijriPopupDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                        border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.38f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("home_special_day_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = colors.secondaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = specialDayNote,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.secondaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 3-step Fajr Qaza lifecycle (Makruh caution -> Post-sunrise opportunity -> Zuhr logged with Sahih Muslim hadith)
            val fajrNowMinutes = calendarMinuteStamp
            val fajrQazaLifecycle = PrayerQazaMotivationHelper.evaluateFajrQazaLifecycle(
                nowMinutes = fajrNowMinutes,
                prayerTimes = prayerTimes,
                todayLogsByWaqt = todayLogsByWaqt,
                isFemalePaused = isFemalePausedHome
            )
            if (fajrQazaLifecycle != null) {
                item(key = "home_fajr_qaza_lifecycle_${fajrQazaLifecycle.stage.name}") {
                    com.example.ui.components.FajrQazaLifecycleCard(
                        info = fajrQazaLifecycle,
                        onMarkFajrQazaDone = { onMarkPreviousWaqtQazaDone("fajr") }
                    )
                }
            }

            // Previous missed Fard prayer alert with verified Ahl-e-Sunnat Hadith (skipped during Female pause)
            val homeMissedPrevious = PrayerQazaMotivationHelper.findMissedPreviousWaqt(
                currentWaqtId = activePrayerWaqtId,
                todayLogsByWaqt = todayLogsByWaqt,
                isFemalePaused = isFemalePausedHome
            )
            if (homeMissedPrevious != null && (homeMissedPrevious.missedWaqtId != "fajr" || fajrQazaLifecycle == null)) {
                item(key = "home_previous_waqt_qaza_alert") {
                    PreviousWaqtQazaAlertCard(
                        info = homeMissedPrevious,
                        onMarkQazaDone = { onMarkPreviousWaqtQazaDone(homeMissedPrevious.missedWaqtId) }
                    )
                }
            }

            // Female Mode: Calm Pause-Day Easy Amals Card (discreet, encouraging, zero sensitive words)
            if (isFemalePausedHome) {
                item(key = "home_sisters_easy_amal_card") {
                    val lang = uiState.settings.language
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_sisters_easy_amal_card"),
                        cornerRadius = 18.dp,
                        borderColor = colors.primaryAccent.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "আজ আপনার জন্য সহজ ও বৈধ আমল"
                                    AppLanguage.URDU -> "آج آپ کے لیے آسان اور جائز اعمال"
                                    AppLanguage.ENGLISH -> "Calm & Permissible Amals for Today"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "নীরব বিরতিতেও আপনার সওয়াবের ধারা চালু রাখুন — দরূদ শরীফ, ইস্তিগফার, তাসবীহে ফাতেমী, দোয়া ও ইসলামিক কিতাব পাঠ করুন।"
                                    AppLanguage.URDU -> "خاموش وقفے میں بھی درود شریف، استغفار، تسبیحِ فاطمی، دعائیں اور دینی کتب کا مطالعہ جاری رکھیں۔"
                                    AppLanguage.ENGLISH -> "Keep your daily reward flowing gently with Durood Sharif, Istighfar, Tasbih-e-Fatimi, duas, and Islamic reading."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                com.example.ui.components.GlassPillButton(
                                    onClick = onOpenFreeTasbih,
                                    modifier = Modifier.testTag("home_pause_open_tasbih_btn")
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "তাসবীহ ও দরূদ"
                                            AppLanguage.URDU -> "تسبیح و درود"
                                            AppLanguage.ENGLISH -> "Tasbih & Durood"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                com.example.ui.components.GlassPillButton(
                                    onClick = onOpenGenderLibrary,
                                    modifier = Modifier.testTag("home_pause_open_books_btn")
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "কিতাব পড়ুন"
                                            AppLanguage.URDU -> "کتب پڑھیں"
                                            AppLanguage.ENGLISH -> "Read Books"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Female Mode: 1-Tap Khawateen Magazine & Women's Books Shortcut Card
            if (uiState.settings.userGenderMode == UserGenderMode.FEMALE) {
                item(key = "home_sisters_khawateen_card") {
                    val lang = uiState.settings.language
                    Surface(
                        onClick = onOpenGenderLibrary,
                        shape = RoundedCornerShape(18.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("home_sisters_khawateen_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "মাসিক খাওয়াতীন ও মহিলা কিতাব"
                                        AppLanguage.URDU -> "ماہنامہ خواتین اور دینی کتب"
                                        AppLanguage.ENGLISH -> "Khawateen & Sisters' Books"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "মহিলাদের নামায, পর্দা, আদব ও সাম্প্রতিক খাওয়াতীন সংখ্যা পড়ুন"
                                        AppLanguage.URDU -> "خواتین کی نماز، پردہ، آداب اور تازہ شمارے پڑھیں"
                                        AppLanguage.ENGLISH -> "Sisters' Salah, modesty, adab & latest Khawateen issues"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item(key = "section_label") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(18.dp)
                                .clip(CircleShape)
                                .background(colors.primaryAccent)
                        )
                        Text(
                            text = strings.dailyRoutineHeading,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                        border = BorderStroke(0.8.dp, colors.doneAccent.copy(alpha = 0.30f))
                    ) {
                        Text(
                            text = "${formatDigits(todayCompleted, language)} / ${formatDigits(todayTotal, language)} ${strings.completedLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.doneAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Daily Waqt Profiles styled according to user's chosen HomeWaqtCardStyle
            when (uiState.settings.homeWaqtCardStyle) {
                com.example.data.model.HomeWaqtCardStyle.COMPACT_LIST -> {
                    items(dailyProfiles, key = { "waqt_row_${it.id}" }) { profile ->
                        val isCurrentWaqt = profile.id == currentWaqt
                        val total = profile.trackableAmals.size.coerceAtLeast(1)
                        val completed = profile.trackableAmals.count { uiState.progressMap[it.id]?.completed == true }
                        val ratio = (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                        val visual = remember(profile.id, colors.isDark) { profileVisualSpec(profile.id, colors.isDark) }
                        Surface(
                            onClick = { onOpenProfile(profile.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isCurrentWaqt) visual.tint.copy(alpha = if (colors.isDark) 0.16f else 0.08f) else colors.glassSurfaceStrong,
                            border = BorderStroke(
                                width = if (isCurrentWaqt) 1.4.dp else 1.dp,
                                color = if (isCurrentWaqt) visual.tint else colors.glassBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_card_${profile.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(visual.tint.copy(alpha = if (colors.isDark) 0.22f else 0.13f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = visual.icon,
                                        contentDescription = null,
                                        tint = visual.tint,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = profile.title.get(language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = if (isCurrentWaqt) FontWeight.Bold else FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            namazStatusByWaqt[profile.id]?.takeIf { it != com.example.data.model.PrayerFardStatus.PENDING }?.let { st ->
                                                com.example.ui.components.FardStatusBadge(status = st)
                                            }
                                            Text(
                                                text = "${formatDigits(completed, language)}/${formatDigits(total, language)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isCurrentWaqt) visual.tint else colors.mutedText,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(colors.glassBorder.copy(alpha = 0.5f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(ratio)
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(if (isCurrentWaqt) visual.tint else colors.primaryAccent)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                com.example.data.model.HomeWaqtCardStyle.MINIMAL -> {
                    items(dailyRows, key = { row -> "min_" + row.joinToString("_") { it.id } }) { rowProfiles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowProfiles.forEach { profile ->
                                val isCurrentWaqt = profile.id == currentWaqt
                                val total = profile.trackableAmals.size.coerceAtLeast(1)
                                val completed = profile.trackableAmals.count { uiState.progressMap[it.id]?.completed == true }
                                val visual = remember(profile.id, colors.isDark) { profileVisualSpec(profile.id, colors.isDark) }
                                Surface(
                                    onClick = { onOpenProfile(profile.id) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isCurrentWaqt) visual.tint.copy(alpha = if (colors.isDark) 0.20f else 0.10f) else colors.glassSurfaceStrong,
                                    border = BorderStroke(
                                        if (isCurrentWaqt) 1.4.dp else 1.dp,
                                        if (isCurrentWaqt) visual.tint else colors.glassBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .testTag("profile_card_${profile.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (isCurrentWaqt) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(visual.tint)
                                                )
                                            }
                                            Text(
                                                text = profile.title.get(language),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.titleText,
                                                fontWeight = if (isCurrentWaqt) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            namazStatusByWaqt[profile.id]?.takeIf { it != com.example.data.model.PrayerFardStatus.PENDING }?.let { st ->
                                                com.example.ui.components.FardStatusBadge(status = st)
                                            }
                                            Text(
                                                text = "${formatDigits(completed, language)}/${formatDigits(total, language)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isCurrentWaqt) visual.tint else colors.mutedText,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            if (rowProfiles.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                com.example.data.model.HomeWaqtCardStyle.GRID -> {
                    // 2-Column Editorial Tonal Grid for the 6 Daily Waqt Profiles
                    items(dailyRows, key = { row -> row.joinToString("_") { it.id } }) { rowProfiles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowProfiles.forEach { profile ->
                                val isCurrentWaqt = profile.id == currentWaqt
                                CompactWaqtGridCard(
                                    profile = profile,
                                    progressMap = uiState.progressMap,
                                    language = language,
                                    isActiveWaqt = isCurrentWaqt,
                                    fardStatus = namazStatusByWaqt[profile.id],
                                    onClick = { onOpenProfile(profile.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowProfiles.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (com.example.ui.components.isHaizModeActive(uiState.settings)) {
                item(key = "home_haiz_adab_banner") {
                    com.example.ui.components.HaizQuranAdabCard(
                        lang = language,
                        compact = true
                    )
                }
            }

            // Live Admin Notice / Jumuah Reminder Banner
            val visibleNotice = activeAdminNotice?.takeIf {
                it.id != uiState.settings.dismissedAdminNoticeId &&
                    it.matchesGenderMode(uiState.settings.userGenderMode)
            }
            if (visibleNotice != null) {
                item(key = "home_admin_notice_banner") {
                    val noticeAccent = colors.primaryAccent
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_admin_notice_banner"),
                        cornerRadius = 18.dp,
                        strongSurface = true,
                        borderColor = noticeAccent.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = noticeAccent,
                                modifier = Modifier.size(20.dp).padding(top = 2.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${visibleNotice.displayCategory} • ${visibleNotice.title}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = noticeAccent
                                )
                                Text(
                                    text = visibleNotice.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.bodyText
                                )
                            }
                            TextButton(
                                onClick = {
                                    onDismissAdminNotice(visibleNotice.id)
                                    activeAdminNotice = null
                                },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("home_admin_notice_dismiss")
                            ) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU -> "بند"
                                        AppLanguage.ENGLISH -> "Hide"
                                        else -> "বন্ধ"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.mutedText
                                )
                            }
                        }
                    }
                }
            }

            // Prominent 2-Column Paired Grid Row below the 6 daily Waqt cards:
            // Left = Nayk Aamal (63/72), Right = Women's Library (when Female) or Namaz & Masala Library (when Male)
            item(key = "home_nayk_aamal_card") {
                val isFemaleDeck = uiState.settings.userGenderMode == UserGenderMode.FEMALE
                val monthlyOpen = remember(nowCalendar) {
                    val day = nowCalendar.get(Calendar.DAY_OF_MONTH)
                    val maxDay = nowCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                    day >= 29 || day == maxDay
                }
                val totalForDeck = if (naykAamalDailyTotal > 0) naykAamalDailyTotal else if (isFemaleDeck) 47 else 56
                val libraryCardAccent = if (isFemaleDeck) {
                    colors.primaryAccent
                } else {
                    colors.secondaryAccent
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left: Nayk Aamal Card
                    LiquidGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 104.dp)
                            .testTag("home_nayk_aamal_card"),
                        cornerRadius = 20.dp,
                        borderColor = colors.primaryAccent.copy(alpha = 0.38f),
                        onClick = onOpenNaykAamal,
                        contentPadding = PaddingValues(13.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.13f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                if (fridayNow || monthlyOpen) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.secondaryAccent.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.URDU -> if (fridayNow) "ہفتہ وار" else "ماہانہ"
                                                AppLanguage.ENGLISH -> if (fridayNow) "Weekly" else "Monthly"
                                                AppLanguage.BANGLA -> if (fridayNow) "সাপ্তাহিক" else "মাসিক"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                            color = colors.secondaryAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU -> if (isFemaleDeck) "نیک اعمال • ۶۳" else "نیک اعمال • ۷۲"
                                        AppLanguage.ENGLISH -> if (isFemaleDeck) "Nayk Aamal • 63" else "Nayk Aamal • 72"
                                        AppLanguage.BANGLA -> if (isFemaleDeck) "নেক আমল • ৬৩" else "নেক আমল • ৭২"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU -> "${formatDigits(naykAamalDoneCount, language)} / ${formatDigits(totalForDeck, language)} مکمل"
                                        AppLanguage.ENGLISH -> "$naykAamalDoneCount / $totalForDeck done"
                                        AppLanguage.BANGLA -> "${formatDigits(naykAamalDoneCount, language)} / ${formatDigits(totalForDeck, language)} সম্পন্ন"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Right: Women's Library (Female) or Namaz & Masala Library (Male)
                    LiquidGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 104.dp)
                            .testTag("home_gender_library_card"),
                        cornerRadius = 20.dp,
                        borderColor = libraryCardAccent.copy(alpha = 0.44f),
                        onClick = onOpenGenderLibrary,
                        contentPadding = PaddingValues(13.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(libraryCardAccent.copy(alpha = if (colors.isDark) 0.25f else 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isFemaleDeck) Icons.Filled.MenuBook else Icons.Filled.Mosque,
                                        contentDescription = null,
                                        tint = libraryCardAccent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = libraryCardAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU -> if (isFemaleDeck) "خواتین لائبریری" else "نماز و مسائل"
                                        AppLanguage.ENGLISH -> if (isFemaleDeck) "Sisters Library" else "Namaz & Masail"
                                        AppLanguage.BANGLA -> if (isFemaleDeck) "মহিলা লাইব্রেরি" else "নামায ও মাসআলা"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU -> if (isFemaleDeck) "کتب، نماز و عذر" else "احکام و کتب"
                                        AppLanguage.ENGLISH -> if (isFemaleDeck) "Books, Namaz & Fiqh" else "Ahkam & Books"
                                        AppLanguage.BANGLA -> if (isFemaleDeck) "কিতাব, নামায ও ওজর" else "আহকাম ও কিতাব"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = libraryCardAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Daily Rotating Quiz Challenge Card
            item(key = "home_daily_quiz_card") {
                val todayDateKey = remember { com.example.util.DailyQuizEngine.todayDateKey() }
                val quizAccent = colors.secondaryAccent
                val bestScoreLabel = formatDigits(uiState.settings.quizBestScore, language)
                val quizTitle = when (language) {
                    AppLanguage.URDU -> "آج کا کوئز کھیلیں اور جیتیں"
                    AppLanguage.ENGLISH -> "Play Today's Quiz & Win"
                    AppLanguage.BANGLA -> "আজকের কুইজ খেলুন ও জিতুন"
                }
                val quizSubtitle = when (language) {
                    AppLanguage.URDU -> "روزانہ ۵ نئے سوالات ($todayDateKey) • بہترین اسکور: $bestScoreLabel"
                    AppLanguage.ENGLISH -> "5 new questions daily ($todayDateKey) • Best: $bestScoreLabel"
                    AppLanguage.BANGLA -> "প্রতিদিন নতুন ৫টি প্রশ্ন ($todayDateKey) • সর্বোচ্চ স্কোর: $bestScoreLabel"
                }
                val quizBadge = when (language) {
                    AppLanguage.URDU -> "روزانہ"
                    AppLanguage.ENGLISH -> "DAILY"
                    AppLanguage.BANGLA -> "নতুন"
                }
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenDailyQuiz)
                        .testTag("home_daily_quiz_card"),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    borderColor = quizAccent.copy(alpha = if (colors.isDark) 0.42f else 0.30f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = quizAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                            border = BorderStroke(1.dp, quizAccent.copy(alpha = 0.38f)),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = quizTitle,
                                    tint = quizAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = quizTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.titleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = quizAccent.copy(alpha = if (colors.isDark) 0.26f else 0.15f)
                                ) {
                                    Text(
                                        text = quizBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = quizAccent,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = quizSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = quizAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Dedicated Friday Deeds (Juma) Card
            if (jumaProfile != null) {
                item(key = "home_juma_card") {
                    CompactJumaWideCard(
                        profile = jumaProfile,
                        progressMap = uiState.progressMap,
                        language = language,
                        isActiveWaqt = fridayNow,
                        onClick = { onOpenProfile(jumaProfile.id) }
                    )
                }
            }


            // Removed home_current_waqt_focus_card, home_seasonal_month_banner, and home_hijri_book_amals_card per user preference for a cleaner Home Screen.



            // Live prayer-time-driven Right Now recommendation & 4-phase Jummah Special Dashboard
            val nowMinutesOfDay = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
            val dayOfWeekNow = nowCalendar.get(Calendar.DAY_OF_WEEK)
            val jummahPhase = TimeAwareAmalEngine.resolveJummahPhase(
                dayOfWeek = dayOfWeekNow,
                nowMinutes = nowMinutesOfDay,
                prayerTimes = prayerTimes
            )
            val jummahPhaseUi = TimeAwareAmalEngine.buildJummahPhaseUi(
                phase = jummahPhase,
                nowMinutes = nowMinutesOfDay,
                prayerTimes = prayerTimes,
                dayOfWeek = dayOfWeekNow,
                isFemale = isFemaleMode,
                isExcusedPause = isFemalePausedHome
            )
            val rightNowRec = TimeAwareAmalEngine.buildRightNowRecommendation(
                dayOfWeek = dayOfWeekNow,
                nowMinutes = nowMinutesOfDay,
                prayerTimes = prayerTimes,
                hijriDay = hijriDate.day,
                hijriMonth = hijriDate.month,
                specialDayHeadline = specialDayNote,
                isFemale = isFemaleMode,
                isExcusedPause = isFemalePausedHome
            )
            val activeFastingHint = if (isFemalePausedHome) {
                null
            } else {
                TimeAwareAmalEngine.detectFastingReminder(
                    dayOfWeek = dayOfWeekNow,
                    nowMinutes = nowMinutesOfDay,
                    prayerTimes = prayerTimes,
                    hijriDay = hijriDate.day
                )
            }

            // Show compact Right Now banner when it adds distinct value (Makruh, Nafl, Fasting, Occasion, or Adhkar)
            if (rightNowRec.kind != RightNowKind.JUMMAH) {
                item(key = "home_right_now_banner") {
                    val accent = when (rightNowRec.kind) {
                        RightNowKind.MAKRUH -> heroDanger
                        RightNowKind.NAFL -> colors.doneAccent
                        RightNowKind.FASTING -> heroWarning
                        RightNowKind.OCCASION -> colors.secondaryAccent
                        else -> colors.primaryAccent
                    }
                    val bannerIcon = when (rightNowRec.kind) {
                        RightNowKind.MAKRUH -> Icons.Filled.WarningAmber
                        RightNowKind.NAFL -> Icons.Filled.NightsStay
                        RightNowKind.FASTING -> Icons.Filled.CalendarMonth
                        RightNowKind.OCCASION -> Icons.Filled.AutoAwesome
                        else -> Icons.Filled.AccessTime
                    }
                    Surface(
                        onClick = {
                            when (rightNowRec.kind) {
                                RightNowKind.OCCASION -> {
                                    showHijriTomorrowTab = false
                                    showHijriPopupDialog = true
                                }
                                RightNowKind.ADHKAR -> onOpenFreeTasbih()
                                else -> onOpenQiblaAndPrayer()
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = accent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.36f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("home_right_now_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 13.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = bannerIcon,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = rightNowRec.title(language),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = rightNowRec.detail(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.titleText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (jummahPhaseUi != null) {
                item(key = "home_jummah_special_dashboard") {
                    val doneSet = uiState.settings.jummahChecklistDone
                    val phaseAccent = when (jummahPhaseUi.phase) {
                        JummahPhase.SHAB_E_JUMMAH -> colors.primaryAccent
                        JummahPhase.FRIDAY_MORNING -> colors.doneAccent
                        JummahPhase.JUMMAH_WINDOW -> colors.doneAccent
                        JummahPhase.SAAT_UL_IJABAH -> heroWarning
                        JummahPhase.NONE -> colors.doneAccent
                    }
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_jummah_special_card"),
                        cornerRadius = 22.dp,
                        strongSurface = true,
                        borderColor = phaseAccent.copy(alpha = 0.55f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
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
                                            color = phaseAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                                        ) {
                                            Text(
                                                text = jummahPhaseUi.badge(language),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = phaseAccent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        jummahPhaseUi.remainingMinutes?.let { remMins ->
                                            val remLabel = PrayerTimeCalculator.formatCountdown(remMins, language)
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.URDU -> "$remLabel باقی"
                                                    AppLanguage.ENGLISH -> "$remLabel left"
                                                    AppLanguage.BANGLA -> "$remLabel বাকি"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = if (jummahPhaseUi.phase == JummahPhase.SAAT_UL_IJABAH) heroWarning else colors.mutedText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    Text(
                                        text = jummahPhaseUi.title(language),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = jummahPhaseUi.subtitle(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (jummahPhaseUi.showSurahKahfPrimary) {
                                    Surface(
                                        onClick = onOpenSurahKahf,
                                        shape = CircleShape,
                                        color = phaseAccent,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("home_jummah_kahf_btn")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.URDU -> "سورۃ الکہف"
                                                    AppLanguage.ENGLISH -> "Surah Kahf"
                                                    AppLanguage.BANGLA -> "সূরা কাহাফ"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        onClick = onOpenFreeTasbih,
                                        shape = CircleShape,
                                        color = phaseAccent,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("home_jummah_durood_btn")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.URDU -> "درود شریف"
                                                    AppLanguage.ENGLISH -> "Durood"
                                                    AppLanguage.BANGLA -> "দুরূদ"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            if (activeFastingHint != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = heroWarning.copy(alpha = if (colors.isDark) 0.16f else 0.10f)
                                ) {
                                    Text(
                                        text = activeFastingHint.label(language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = heroWarning,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                jummahPhaseUi.checklist.forEach { entry ->
                                    val checked = entry.id in doneSet
                                    Surface(
                                        onClick = { onToggleJummahChecklistItem(entry.id) },
                                        shape = CircleShape,
                                        color = if (checked) phaseAccent.copy(alpha = 0.18f) else colors.glassSurface,
                                        border = BorderStroke(0.9.dp, if (checked) phaseAccent else colors.glassBorder),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (checked) phaseAccent else colors.mutedText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = entry.label(language),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (checked) phaseAccent else colors.titleText,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            if (jummahPhaseUi.fazilatHighlights.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.URDU -> "جمعہ کے مسنون فضائل و تعداد (ٹیپ کر کے شروع کریں)"
                                            AppLanguage.ENGLISH -> "Jummah Rewards & Counts (Tap to start)"
                                            AppLanguage.BANGLA -> "জুমআর ফযীলত ও সওয়াবের হিসাব (ট্যাপ করে শুরু করুন)"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = phaseAccent
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        jummahPhaseUi.fazilatHighlights.forEach { fazilat ->
                                            val tappable = fazilat.tasbihTarget != null || fazilat.openSurahKahf
                                            Surface(
                                                onClick = {
                                                    when {
                                                        fazilat.openSurahKahf && !isFemalePausedHome -> onOpenSurahKahf()
                                                        fazilat.tasbihTarget != null -> onOpenFreeTasbihPreset("preset_durood", fazilat.tasbihTarget)
                                                        else -> onOpenProfile("juma")
                                                    }
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                color = phaseAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                                                border = BorderStroke(0.9.dp, phaseAccent.copy(alpha = 0.35f)),
                                                modifier = Modifier
                                                    .widthIn(min = 210.dp, max = 250.dp)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("jummah_fazilat_${fazilat.id}")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = fazilat.badge(language),
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                            color = phaseAccent,
                                                            maxLines = 1
                                                        )
                                                        if (tappable) {
                                                            Icon(
                                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                                contentDescription = null,
                                                                tint = phaseAccent,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = fazilat.reward(language),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.titleText,
                                                        maxLines = 3,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = fazilat.source(language),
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
                    }
                }
            }

            // Shajra-e-Aaliya Card
            uiState.shajraDocument?.let { shajra ->
                item(key = "home_shajra_card") {
                    ShajraAaliyaHomeCard(
                        title = shajra.title.get(language),
                        subtitle = shajra.subtitle.get(language),
                        coupletCount = shajra.couplets.size,
                        language = language,
                        onClick = onOpenShajra
                    )
                }
            }

            // Full 6-Row Hanafi Prayer Timetable Card (Directly below Shajra)
            item(key = "home_prayer_timetable_card") {
                val rows = listOf(
                    Triple("fajr", prayerTimes.fajrMinutes, Icons.Filled.WbTwilight),
                    Triple("sunrise", prayerTimes.sunriseMinutes, Icons.Filled.WbSunny),
                    Triple("zuhr", prayerTimes.zuhrMinutes, Icons.Filled.WbSunny),
                    Triple("asr", prayerTimes.asrMinutes, Icons.Filled.AccessTime),
                    Triple("maghrib", prayerTimes.maghribMinutes, Icons.Filled.WbTwilight),
                    Triple("isha", prayerTimes.ishaMinutes, Icons.Filled.NightsStay)
                )
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_prayer_timetable_card"),
                    cornerRadius = 22.dp,
                    strongSurface = true,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "আজকের নামাযের সময়সূচি (হানাফী)"
                                    AppLanguage.URDU -> "آج کے اوقاتِ نماز (حنفی)"
                                    AppLanguage.ENGLISH -> "Today's Prayer Timetable (Hanafi)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = onOpenQiblaAndPrayer,
                                shape = CircleShape,
                                color = colors.primaryAccent.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = homeLocationLabel.substringBefore(","),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        rows.forEach { (id, mins, icon) ->
                            val isNow = id == activePrayerWaqtId
                            val isNext = id == nextWaqt.waqtId
                            val isSunriseMakruhRow = id == "sunrise" && activeMakruh?.type == ForbiddenTimeType.SUNRISE
                            val rowAccent = when {
                                isSunriseMakruhRow -> heroDanger
                                isNow -> colors.doneAccent
                                else -> colors.primaryAccent
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isSunriseMakruhRow -> heroDanger.copy(alpha = if (colors.isDark) 0.20f else 0.10f)
                                    isNow -> colors.doneAccent.copy(alpha = if (colors.isDark) 0.18f else 0.12f)
                                    isNext -> colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f)
                                    else -> colors.glassSurface.copy(alpha = 0.55f)
                                },
                                border = if (isNow || isNext || isSunriseMakruhRow) {
                                    BorderStroke(1.dp, rowAccent.copy(alpha = 0.38f))
                                } else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isNow || isSunriseMakruhRow) rowAccent else colors.primaryAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = waqtDisplayName(id, language),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.titleText,
                                            fontWeight = if (isNow || isNext || isSunriseMakruhRow) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = PrayerTimeCalculator.formatMinutes12Hour(mins, language),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isNow || isSunriseMakruhRow) rowAccent else colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Verified Daily Hadith Card with real Copy & Share intents
            item(key = "home_daily_hadith_card") {
                val context = LocalContext.current
                val dailyHadith = remember(hijriDate.month, nowCalendar.get(Calendar.DAY_OF_YEAR)) {
                    PrayerQazaMotivationHelper.dailyHadithForDate(
                        hijriMonth = hijriDate.month,
                        dayOfYear = nowCalendar.get(Calendar.DAY_OF_YEAR)
                    )
                }
                DailyHadithCard(
                    hadith = dailyHadith,
                    onCopy = { text ->
                        if (ClipboardHelper.copyText(context, text)) {
                            onShowMessage(
                                when (language) {
                                    AppLanguage.URDU -> "حدیث کاپی ہو گئی"
                                    AppLanguage.ENGLISH -> "Hadith copied"
                                    else -> "হাদিস কপি হয়েছে"
                                }
                            )
                        }
                    },
                    onShareCard = { h ->
                        moodSharePayload = ShareCardPayload(
                            title = when (language) {
                                AppLanguage.URDU -> "آج کی حدیث"
                                AppLanguage.ENGLISH -> "Hadith of the Day"
                                else -> "আজকের হাদিস"
                            },
                            arabic = h.arabicLine,
                            body = when (language) {
                                AppLanguage.URDU -> h.textUr
                                AppLanguage.ENGLISH -> h.textEn
                                else -> h.textBn
                            },
                            source = if (language == AppLanguage.URDU) h.sourceUr else h.sourceBn
                        )
                    },
                    onShare = { text ->
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, null))
                        }.onFailure { err ->
                            Log.w("HomeScreen", "Failed to share daily hadith", err)
                        }
                    }
                )
            }

            // Slim Quick Resume Quran bar when lastRead exists
            uiState.quran.lastRead?.let { lastRead ->
                item(key = "home_continue_quran_pill") {
                    val lastChapter = chapterMap[lastRead.surahNumber]
                    val title = if (lastChapter != null) {
                        formatSurahLabelWithoutTransliteration(
                            chapter = lastChapter,
                            lang = language,
                            formattedNumber = formatDigits(lastChapter.id, language)
                        )
                    } else {
                        "${strings.quranParaPrefix} ${formatDigits(lastRead.juzNumber, language)}"
                    }
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_continue_quran_card"),
                        cornerRadius = 18.dp,
                        strongSurface = true,
                        borderColor = colors.primaryAccent.copy(alpha = 0.34f),
                        onClick = { onResumeQuran(lastRead) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = strings.quranContinueReading,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.quranContinueReading,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val resumeSubtitle = if (lastRead.withTranslation && lastRead.pageNumber <= 0) {
                                    "$title (${strings.quranTranslationModeTag}, ${strings.ayahLabel} ${formatDigits(lastRead.ayahNumber, language)})"
                                } else {
                                    "$title (${strings.quranPagePrefix} ${formatDigits(lastRead.pageNumber, language)})"
                                }
                                IslamicRichText(
                                    text = resumeSubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.titleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

        }
        }

        // Floating Ruhani AI Orb Button (above bottom bar, easy thumb reach, never obscuring header date)
        Surface(
            onClick = { onOpenRuhaniAiChat("") },
            shape = CircleShape,
            color = colors.glassSurfaceStrong.copy(alpha = if (colors.isDark) 0.92f else 0.96f),
            border = BorderStroke(
                1.8.dp,
                Brush.sweepGradient(
                    listOf(
                        colors.primaryAccent,
                        colors.secondaryAccent,
                        colors.doneAccent,
                        colors.primaryAccent
                    )
                )
            ),
            shadowElevation = if (colors.isDark) 8.dp else 4.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 104.dp)
                .size(52.dp)
                .testTag("home_floating_ai_ring_btn")
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = when (language) {
                        AppLanguage.BANGLA -> "রুহানী এআই সহকারী"
                        AppLanguage.URDU -> "روحانی اے آئی معاون"
                        AppLanguage.ENGLISH -> "Ruhani AI Assistant"
                    },
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }

    if (showHijriPopupDialog) {
        val popupPlan = if (showHijriTomorrowTab) tomorrowHijriPlan else todayHijriPlan
        val dismissPopup = {
            hijriPopupDismissedLocally = true
            showHijriPopupDialog = false
            onMarkHijriPopupShown(todayHijriPlan.stamp)
        }
        HijriDateAmalPopupDialog(
            plan = popupPlan,
            showTomorrow = showHijriTomorrowTab,
            language = language,
            onSelectDay = { showHijriTomorrowTab = it },
            onOpenItem = { item ->
                dismissPopup()
                onOpenRuhaniBookAt(item.collectionId, item.serial)
            },
            onSharePlan = { plan ->
                val firstItem = plan.recommendedItems.firstOrNull()
                moodSharePayload = ShareCardPayload(
                    title = plan.headline,
                    arabic = firstItem?.arabic.orEmpty(),
                    body = buildString {
                        append(plan.summary)
                        val bullets = plan.recommendedItems.take(3).mapIndexed { i, item ->
                            "${formatDigits(i + 1, language)}. ${item.title}"
                        }
                        if (bullets.isNotEmpty()) append("\n\n").append(bullets.joinToString("\n"))
                    },
                    source = plan.sourceBooksLabel.ifBlank { firstItem?.source ?: "IR Wazifa Library" }
                )
                dismissPopup()
            },
            onOpenInBooks = {
                dismissPopup()
                val firstLinked = popupPlan.linkedBookIds.firstOrNull { id ->
                    uiState.ruhaniCatalog.collections.any { it.id == id }
                }
                if (firstLinked != null) {
                    onOpenRuhaniBookAt(firstLinked, null)
                } else {
                    val query = popupPlan.suggestedBookQuery.ifBlank { popupPlan.hijriDate.monthName(AppLanguage.BANGLA) }
                    onOpenRuhaniSearch(query)
                }
            },
            onOpenFullCalendar = {
                dismissPopup()
                showFullYearUrsDialog = true
            },
            onOpenFatihaGuide = {
                dismissPopup()
                showDualFatihaDialog = true
            },
            onDismiss = dismissPopup
        )
    }

    if (showFullYearUrsDialog) {
        AnnualUrsCalendarDialog(
            currentHijri = hijriDate,
            language = language,
            collections = uiState.ruhaniCatalog.collections,
            onOpenBookById = { colId ->
                showFullYearUrsDialog = false
                onOpenRuhaniBookAt(colId, null)
            },
            onAskOnline = { prompt ->
                showFullYearUrsDialog = false
                onOpenRuhaniAiChat(prompt)
            },
            onOpenBookQuery = { q ->
                showFullYearUrsDialog = false
                onOpenRuhaniSearch(q)
            },
            onOpenFatihaGuide = {
                showFullYearUrsDialog = false
                showDualFatihaDialog = true
            },
            onDismiss = { showFullYearUrsDialog = false }
        )
    }

    if (showDualFatihaDialog) {
        DualFatihaMethodDialog(
            language = language,
            onOpenAlaHazratChapter = {
                showDualFatihaDialog = false
                onOpenRuhaniBookAt("panj_surah", 171)
            },
            onOpenConventionalChapter = {
                showDualFatihaDialog = false
                onOpenRuhaniBookAt("namaz_ahkam", 88)
            },
            onDismiss = { showDualFatihaDialog = false }
        )
    }

    moodSharePayload?.let { payload ->
        IslamicShareCardDialog(
            payload = payload,
            onDismiss = { moodSharePayload = null },
            onShowMessage = onShowMessage,
            onSaveSocialHandle = onSaveSocialHandle
        )
    }
}

@Composable
private fun HijriDateBookAmalsCard(
    plan: HijriDateAmalPlan,
    showTomorrow: Boolean,
    language: AppLanguage,
    onSelectDay: (Boolean) -> Unit,
    onOpenPopup: () -> Unit,
    onOpenItem: (RuhaniIlajItem) -> Unit,
    onOpenShareCard: (HijriDateAmalPlan) -> Unit,
    onOpenInBooks: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hijri_book_amals_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = colors.secondaryAccent,
                        modifier = Modifier.size(19.dp)
                    )
                    Column {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "চাঁদের তারিখের আমল (${plan.formattedDate})"
                                AppLanguage.URDU -> "چاند کی تاریخ کے اعمال (${plan.formattedDate})"
                                AppLanguage.ENGLISH -> "Lunar Date Amals (${plan.formattedDate})"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (plan.sourceBooksLabel.isNotBlank()) {
                            Text(
                                text = plan.sourceBooksLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onOpenShareCard(plan) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hijri_card_share_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share Hijri Amal Card",
                        tint = colors.primaryAccent
                    )
                }
            }

            // Today / Tomorrow Selector Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { onSelectDay(false) },
                    shape = CircleShape,
                    color = if (!showTomorrow) colors.primaryAccent else colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, if (!showTomorrow) colors.primaryAccent else colors.glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "আজকের আমল"
                                AppLanguage.URDU -> "آج کے اعمال"
                                AppLanguage.ENGLISH -> "Today"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (!showTomorrow) Color.White else colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    onClick = { onSelectDay(true) },
                    shape = CircleShape,
                    color = if (showTomorrow) colors.secondaryAccent else colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, if (showTomorrow) colors.secondaryAccent else colors.glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "আগামীকালের প্রস্তুতি"
                                AppLanguage.URDU -> "کل کے اعمال"
                                AppLanguage.ENGLISH -> "Tomorrow"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showTomorrow) Color.White else colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (plan.headline.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (plan.isSpecialOccasion) {
                        colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                    } else {
                        colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.08f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (plan.isSpecialOccasion) colors.secondaryAccent.copy(alpha = 0.50f)
                        else colors.primaryAccent.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hijri_special_headline_banner")
                ) {
                    Text(
                        text = plan.headline,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (plan.isSpecialOccasion) colors.secondaryAccent else colors.primaryAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Text(
                text = plan.summary,
                style = MaterialTheme.typography.bodySmall,
                color = colors.bodyText
            )

            // Top 2 matched book amals — tapping opens the item in Books
            plan.recommendedItems.take(2).forEach { item ->
                Surface(
                    onClick = { onOpenItem(item) },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(0.9.dp, colors.glassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title.trimStart('•', '·', '-', '–', '—', ' '),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.source.ifBlank { plan.sourceBooksLabel },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open in Books",
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onOpenInBooks,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "বইয়ে আরও আমল দেখুন"
                            AppLanguage.URDU -> "کتابوں میں مزید اعمال دیکھیں"
                            AppLanguage.ENGLISH -> "Explore in Books"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(
                    onClick = onOpenPopup,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "পূর্ণ তালিকা"
                            AppLanguage.URDU -> "مکمل فہرست"
                            AppLanguage.ENGLISH -> "Full View"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroQuickActionTile(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.11f),
        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.18f)),
        modifier = modifier
            .heightIn(min = 58.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFF8FAFC),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CompactWaqtGridCard(
    profile: ProfileData,
    progressMap: Map<String, AmalProgress>,
    language: AppLanguage,
    isActiveWaqt: Boolean,
    fardStatus: com.example.data.model.PrayerFardStatus? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current

    val total = profile.trackableAmals.size.coerceAtLeast(1)
    val completed = profile.trackableAmals.count { progressMap[it.id]?.completed == true }
    val ratio = (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val isAllDone = completed >= total
    val visual = remember(profile.id, colors.isDark) { profileVisualSpec(profile.id, colors.isDark) }
    val shape = RoundedCornerShape(20.dp)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "waqt_card_press"
    )

    val borderCol = when {
        isActiveWaqt -> visual.tint
        isAllDone -> colors.doneAccent.copy(alpha = 0.50f)
        else -> colors.glassBorder
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = if (isActiveWaqt) 6.dp else 2.dp,
                shape = shape,
                ambientColor = visual.tint.copy(alpha = 0.22f),
                spotColor = visual.tint.copy(alpha = 0.26f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        visual.tint.copy(alpha = if (colors.isDark) (if (isActiveWaqt) 0.20f else 0.11f) else (if (isActiveWaqt) 0.13f else 0.06f)),
                        colors.glassSurfaceStrong
                    )
                )
            )
            .border(BorderStroke(if (isActiveWaqt) 1.6.dp else 1.dp, borderCol), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = visual.tint),
                onClick = onClick
            )
            .testTag("profile_card_${profile.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(visual.tint.copy(alpha = if (colors.isDark) 0.24f else 0.15f))
                        .border(0.8.dp, visual.tint.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.tint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (isActiveWaqt) {
                    Surface(
                        shape = CircleShape,
                        color = visual.tint.copy(alpha = if (colors.isDark) 0.26f else 0.15f),
                        border = BorderStroke(0.8.dp, visual.tint.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(visual.tint)
                            )
                            Text(
                                text = strings.currentWaqtBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = visual.tint,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    CircularProgressRing(
                        progress = ratio,
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 3.2.dp,
                        trackColor = visual.tint.copy(alpha = 0.16f),
                        progressColor = if (isAllDone) colors.doneAccent else visual.tint,
                        secondaryColor = if (isAllDone) colors.doneAccent else colors.secondaryAccent
                    ) {
                        Text(
                            text = formatDigits(completed, language),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isAllDone) colors.doneAccent else colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = profile.title.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${formatDigits(completed, language)} / ${formatDigits(total, language)} ${strings.completedLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAllDone) colors.doneAccent else colors.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    if (fardStatus != null && fardStatus != com.example.data.model.PrayerFardStatus.PENDING) {
                        com.example.ui.components.FardStatusBadge(status = fardStatus)
                    }
                }
            }

            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.5.dp)
                    .clip(CircleShape),
                color = if (isAllDone) colors.doneAccent else visual.tint,
                trackColor = colors.glassBorder.copy(alpha = 0.65f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun CompactJumaWideCard(
    profile: ProfileData,
    progressMap: Map<String, AmalProgress>,
    language: AppLanguage,
    isActiveWaqt: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val total = profile.trackableAmals.size.coerceAtLeast(1)
    val completed = profile.trackableAmals.count { progressMap[it.id]?.completed == true }
    val ratio = (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_card_${profile.id}"),
        cornerRadius = 20.dp,
        strongSurface = true,
        borderColor = if (isActiveWaqt) colors.secondaryAccent else colors.secondaryAccent.copy(alpha = 0.35f),
        borderWidth = if (isActiveWaqt) 1.6.dp else 1.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mosque,
                        contentDescription = null,
                        tint = colors.secondaryAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.title.get(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = profile.subtitle.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${formatDigits(completed, language)}/${formatDigits(total, language)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${formatDigits(profile.allAmals.size, language)} ${strings.amalsCountSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
            }
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.5.dp)
                    .clip(CircleShape),
                color = colors.secondaryAccent,
                trackColor = colors.glassBorder.copy(alpha = 0.65f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ShajraAaliyaHomeCard(
    title: String,
    subtitle: String,
    coupletCount: Int,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(120),
        label = "shajra_card_scale"
    )
    val shape = RoundedCornerShape(22.dp)

    val colors = LocalLiquidGlassColors.current
    val settings = com.example.ui.theme.LocalAppSettings.current
    val shajraGrad = when (settings.accentPalette) {
        com.example.data.model.AppAccentPalette.ROSE -> listOf(Color(0xFF4A1030), Color(0xFF831843), Color(0xFFBE185D))
        com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF04261E), Color(0xFF065F46), Color(0xFF059669))
        com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF042429), Color(0xFF115E59), Color(0xFF0D9488))
        com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF291B07), Color(0xFF78350F), Color(0xFFB45309))
        com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF0B1938), Color(0xFF075985), Color(0xFF0284C7))
    }
    val softTint = when (settings.accentPalette) {
        com.example.data.model.AppAccentPalette.ROSE -> Color(0xFFFCE7F3)
        com.example.data.model.AppAccentPalette.EMERALD -> Color(0xFFD1FAE5)
        com.example.data.model.AppAccentPalette.TEAL -> Color(0xFFCCFBF1)
        com.example.data.model.AppAccentPalette.GOLD -> Color(0xFFFEF3C7)
        com.example.data.model.AppAccentPalette.SAPPHIRE -> Color(0xFFE0F2FE)
    }
    val edgeGlow = when (settings.accentPalette) {
        com.example.data.model.AppAccentPalette.ROSE -> Color(0xFFF472B6)
        com.example.data.model.AppAccentPalette.EMERALD -> Color(0xFF34D399)
        com.example.data.model.AppAccentPalette.TEAL -> Color(0xFF2DD4BF)
        com.example.data.model.AppAccentPalette.GOLD -> Color(0xFFFBBF24)
        com.example.data.model.AppAccentPalette.SAPPHIRE -> Color(0xFF38BDF8)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 5.dp,
                shape = shape,
                ambientColor = colors.primaryAccent.copy(alpha = 0.25f),
                spotColor = colors.primaryAccent.copy(alpha = 0.30f)
            )
            .clip(shape)
            .border(BorderStroke(1.1.dp, edgeGlow.copy(alpha = 0.50f)), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick
            )
            .testTag("home_shajra_card")
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = shajraGrad,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
            val archW = size.width * 0.24f
            val baseX = size.width * 0.72f
            val arch = Path().apply {
                moveTo(baseX, size.height)
                lineTo(baseX, size.height * 0.44f)
                quadraticTo(baseX + archW / 2f, size.height * 0.12f, baseX + archW, size.height * 0.44f)
                lineTo(baseX + archW, size.height)
            }
            drawPath(
                path = arch,
                color = softTint.copy(alpha = 0.22f),
                style = Stroke(width = 2f)
            )
        }

        IslamicPatternCanvas(
            modifier = Modifier.matchParentSize(),
            lineColor = softTint.copy(alpha = 0.10f)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(softTint.copy(alpha = 0.18f))
                    .border(1.dp, edgeGlow.copy(alpha = 0.50f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = softTint,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = softTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = softTint.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, edgeGlow.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = softTint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${formatDigits(coupletCount, language)} ${strings.shajraReadBtn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private data class ProfileVisualSpec(
    val tint: Color,
    val icon: ImageVector
)

private fun profileVisualSpec(profileId: String, isDark: Boolean): ProfileVisualSpec = when (profileId) {
    "fajr" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
        icon = Icons.Filled.WbTwilight
    )
    "zuhr" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
        icon = Icons.Filled.WbSunny
    )
    "asr" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFFF59E0B) else Color(0xFFB45309),
        icon = Icons.Filled.WbTwilight
    )
    "maghrib" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
        icon = Icons.Filled.NightsStay
    )
    "isha" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
        icon = Icons.Filled.Bedtime
    )
    "anytime" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF22D3EE) else Color(0xFF0E7490),
        icon = Icons.Filled.AllInclusive
    )
    else -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
        icon = Icons.Filled.Mosque
    )
}
