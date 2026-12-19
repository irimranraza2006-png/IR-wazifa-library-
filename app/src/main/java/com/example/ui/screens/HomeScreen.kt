package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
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
import com.example.data.model.RuhaniIlajItem
import com.example.util.HijriDateAmalEngine
import com.example.util.HijriDateAmalPlan
import com.example.util.HijriDateHelper
import com.example.util.PrayerTimeCalculator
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
    onOpenQiblaAndPrayer: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenSurahKahf: () -> Unit = {},
    onToggleJummahChecklistItem: (String) -> Unit = {},
    onToggleAmalCompleted: (AmalItem) -> Unit = {},
    onResumeQuran: (QuranLastRead) -> Unit = {},
    onOpenRuhaniSearch: (String) -> Unit = {},
    onAddRuhaniItemToWaqt: (RuhaniIlajItem, String) -> Unit = { _, _ -> },
    onSaveSocialHandle: (String) -> Unit = {},
    onMarkHijriPopupShown: (String) -> Unit = {},
    onLoadHijriPlans: suspend (AppSettings, RuhaniIlajCatalog) -> Pair<HijriDateAmalPlan, HijriDateAmalPlan> = { s, c ->
        HijriDateAmalEngine.forTodayAndTomorrow(settings = s, catalog = c, candidateItems = emptyList())
    },
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val fonts = LocalAppFonts.current
    val language = uiState.settings.language

    var moodSharePayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var showHijriTomorrowTab by remember { mutableStateOf(false) }
    var showHijriPopupDialog by remember { mutableStateOf(false) }
    var hijriPopupDismissedLocally by remember { mutableStateOf(false) }

    var nowCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowCalendar = Calendar.getInstance()
            delay(30_000L)
        }
    }

    val currentWaqt = remember(nowCalendar) { detectCurrentWaqt(nowCalendar) }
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
    val bdSyncBadge = remember(uiState.settings, language, uiState.hijriSyncRevision) {
        HijriDateHelper.bangladeshSyncBadge(uiState.settings, language)
    }
    val specialDayNote = remember(hijriDate, language) {
        HijriDateHelper.specialIslamicDayNote(hijriDate, language)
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

    val selectedCity = remember(uiState.settings.prayerCityId) {
        PrayerTimeCalculator.cityById(uiState.settings.prayerCityId)
    }
    val lat = uiState.settings.gpsLatitude ?: selectedCity.latitude
    val lng = uiState.settings.gpsLongitude ?: selectedCity.longitude
    val prayerTimes = remember(lat, lng, nowCalendar) {
        PrayerTimeCalculator.calculate(lat, lng, nowCalendar)
    }
    val nextWaqt = remember(prayerTimes, nowCalendar) { prayerTimes.nextWaqtInfo(nowCalendar) }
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
    val streakSummary = remember(uiState.settings.dailyAmalHistory, todayKey, todayCompleted) {
        val merged = uiState.settings.dailyAmalHistory.toMutableMap().apply {
            val prev = this[todayKey] ?: 0
            if (todayCompleted > prev) this[todayKey] = todayCompleted
        }
        AmalStreakCalculator.compute(merged, todayKey)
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

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Minimal Identity Strip + Active Waqt Pill
            item(key = "minimal_brand_header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .testTag("home_minimal_brand_header"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                BrandLogoSquircle(
                                    size = 38.dp,
                                    modifier = Modifier.testTag("hero_brand_logo")
                                )
                                Column {
                                    Text(
                                        text = "IR Wazifa Library",
                                        fontFamily = fonts.english,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.titleText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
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
                                }
                            }
                        }

                        Surface(
                            onClick = onOpenQiblaAndPrayer,
                            shape = CircleShape,
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                            border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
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
                    }

                    if (specialDayNote != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                            border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.38f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // SANCTUARY HERO PANEL AT THE VERY TOP: Location + Next Waqt + Progress Ring + Streak + Quick Tools
            item(key = "home_today_focus_hub") {
                val heroShape = RoundedCornerShape(26.dp)
                val goldAccent = Color(0xFFF5C451)
                val paletteGlow = when (uiState.settings.accentPalette) {
                    com.example.data.model.AppAccentPalette.EMERALD -> Color(0xFF6EE7B7)
                    com.example.data.model.AppAccentPalette.TEAL -> Color(0xFF5EEAD4)
                    com.example.data.model.AppAccentPalette.GOLD -> Color(0xFFFDE68A)
                    com.example.data.model.AppAccentPalette.SAPPHIRE -> Color(0xFF7DD3FC)
                }
                val heroGradientColors = remember(
                    currentWaqt,
                    uiState.settings.dynamicWaqtAtmosphere,
                    uiState.settings.accentPalette,
                    colors.isDark
                ) {
                    if (!colors.isDark) {
                        if (uiState.settings.dynamicWaqtAtmosphere) {
                            when (currentWaqt) {
                                "fajr" -> listOf(Color(0xFF0E7490), Color(0xFF0284C7), Color(0xFF38BDF8))
                                "asr" -> listOf(Color(0xFF1D4ED8), Color(0xFF0369A1), Color(0xFFD97706))
                                "maghrib" -> listOf(Color(0xFF7C2D12), Color(0xFF9D174D), Color(0xFF1D4ED8))
                                "isha" -> listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF0284C7))
                                else -> when (uiState.settings.accentPalette) {
                                    com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF047857), Color(0xFF059669), Color(0xFF10B981))
                                    com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF0F766E), Color(0xFF0D9488), Color(0xFF14B8A6))
                                    com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF92400E), Color(0xFFB45309), Color(0xFFD97706))
                                    com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF0369A1), Color(0xFF0284C7), Color(0xFF2563EB))
                                }
                            }
                        } else {
                            when (uiState.settings.accentPalette) {
                                com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF047857), Color(0xFF059669), Color(0xFF10B981))
                                com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF0F766E), Color(0xFF0D9488), Color(0xFF14B8A6))
                                com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF92400E), Color(0xFFB45309), Color(0xFFD97706))
                                com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF0369A1), Color(0xFF0284C7), Color(0xFF2563EB))
                            }
                        }
                    } else if (uiState.settings.dynamicWaqtAtmosphere) {
                        when (currentWaqt) {
                            "fajr" -> listOf(Color(0xFF0A2233), Color(0xFF114B5F), Color(0xFF1F7A8C))
                            "asr" -> listOf(Color(0xFF1E293B), Color(0xFF3F3D56), Color(0xFF9A6A38))
                            "maghrib" -> listOf(Color(0xFF1B1933), Color(0xFF4A2545), Color(0xFF8C4A32))
                            "isha" -> listOf(Color(0xFF050D1A), Color(0xFF0A1D37), Color(0xFF143559))
                            else -> when (uiState.settings.accentPalette) {
                                com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF04261E), Color(0xFF064E3B), Color(0xFF047857))
                                com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF042429), Color(0xFF0B4650), Color(0xFF0F766E))
                                com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF231A0A), Color(0xFF4A3612), Color(0xFF7C5914))
                                com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF071B34), Color(0xFF0B3A5E), Color(0xFF0369A1))
                            }
                        }
                    } else {
                        when (uiState.settings.accentPalette) {
                            com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF04261E), Color(0xFF064E3B), Color(0xFF047857))
                            com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF042429), Color(0xFF0B4650), Color(0xFF0F766E))
                            com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF231A0A), Color(0xFF4A3612), Color(0xFF7C5914))
                            com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF071B34), Color(0xFF0B3A5E), Color(0xFF0369A1))
                        }
                    }
                }
                val cyanGleam = paletteGlow

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (colors.isDark) 10.dp else 6.dp,
                            shape = heroShape,
                            ambientColor = colors.primaryAccent.copy(alpha = 0.25f),
                            spotColor = colors.primaryAccent.copy(alpha = 0.30f)
                        )
                        .clip(heroShape)
                        .border(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    cyanGleam.copy(alpha = 0.55f),
                                    goldAccent.copy(alpha = 0.35f),
                                    cyanGleam.copy(alpha = 0.25f)
                                )
                            ),
                            shape = heroShape
                        )
                        .testTag("home_today_focus_hub")
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = heroGradientColors,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height)
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    goldAccent.copy(alpha = 0.20f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.88f, size.height * 0.16f),
                                radius = size.width * 0.48f
                            ),
                            radius = size.width * 0.48f,
                            center = Offset(size.width * 0.88f, size.height * 0.16f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF38BDF8).copy(alpha = 0.18f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.12f, size.height * 0.85f),
                                radius = size.width * 0.52f
                            ),
                            radius = size.width * 0.52f,
                            center = Offset(size.width * 0.12f, size.height * 0.85f)
                        )
                    }

                    IslamicPatternCanvas(
                        modifier = Modifier.matchParentSize(),
                        lineColor = Color(0xFFE0F2FE).copy(alpha = 0.08f)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                onClick = onOpenQiblaAndPrayer,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.13f),
                                border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = goldAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = homeLocationLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFF0F9FF),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (uiState.settings.showHomeStreak) {
                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    onClick = onOpenStats,
                                    shape = CircleShape,
                                    color = Color(0xFFE67E22).copy(alpha = 0.24f),
                                    border = BorderStroke(1.dp, Color(0xFFF5B041).copy(alpha = 0.55f)),
                                    modifier = Modifier.testTag("home_streak_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalFireDepartment,
                                            contentDescription = "Streak",
                                            tint = Color(0xFFFBBF24),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "${formatDigits(streakSummary.currentStreak, language)} দিন"
                                                AppLanguage.URDU -> "${formatDigits(streakSummary.currentStreak, language)} دن"
                                                AppLanguage.ENGLISH -> "${streakSummary.currentStreak}d streak"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFFEF3C7),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenQiblaAndPrayer() },
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "পরবর্তী ওয়াক্ত: বাকি ${PrayerTimeCalculator.formatCountdown(nextWaqt.remainingMinutes, language)}"
                                        AppLanguage.URDU -> "اگلی نماز: باقی ${PrayerTimeCalculator.formatCountdown(nextWaqt.remainingMinutes, language)}"
                                        AppLanguage.ENGLISH -> "NEXT PRAYER IN ${PrayerTimeCalculator.formatCountdown(nextWaqt.remainingMinutes, language)}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cyanGleam,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${waqtDisplayName(nextWaqt.waqtId, language)}  ${PrayerTimeCalculator.formatMinutes12Hour(nextWaqt.targetMinutes, language)}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (uiState.settings.showHomeSehriIftar) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "সেহরি ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, language)}"
                                                AppLanguage.URDU -> "سحر ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, language)}"
                                                AppLanguage.ENGLISH -> "Sehri ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, language)}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFBAE6FD),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "ইফতার ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, language)}"
                                                AppLanguage.URDU -> "افطار ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, language)}"
                                                AppLanguage.ENGLISH -> "Iftar ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, language)}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFFDE68A),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Box(
                                modifier = Modifier.clickable { onOpenStats() },
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressRing(
                                    progress = todayProgressRatio,
                                    modifier = Modifier.size(72.dp),
                                    strokeWidth = 6.5.dp,
                                    trackColor = Color.White.copy(alpha = 0.16f),
                                    progressColor = cyanGleam,
                                    secondaryColor = goldAccent
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${formatDigits(todayCompleted, language)}/${formatDigits(todayTotal, language)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "আমল"
                                                AppLanguage.URDU -> "عمل"
                                                AppLanguage.ENGLISH -> "Done"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                            color = Color(0xFFBAE6FD)
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState.settings.showHomeQuickTools) {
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
                                    iconTint = Color(0xFF6EE7B7),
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
                                    iconTint = Color(0xFFFBBF24),
                                    onClick = onOpenStats,
                                    testTag = "home_quick_stats_btn",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // DAILY AMALS GRID: Fajr -> Isha -> Anytime + Juma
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
                                        Text(
                                            text = "${formatDigits(completed, language)}/${formatDigits(total, language)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCurrentWaqt) visual.tint else colors.mutedText,
                                            fontWeight = FontWeight.Bold
                                        )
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
                                        Text(
                                            text = "${formatDigits(completed, language)}/${formatDigits(total, language)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCurrentWaqt) visual.tint else colors.mutedText,
                                            fontWeight = FontWeight.Bold
                                        )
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


            // Current Waqt Focus Card ("এই মুহূর্তের আমল") with 1-tap toggle for next remaining amals
            if (focusProfile != null) {
                item(key = "home_current_waqt_focus_card") {
                    val remainingAmals = remember(focusProfile, uiState.progressMap) {
                        focusProfile.trackableAmals
                            .filter { uiState.progressMap[it.id]?.completed != true }
                            .take(3)
                    }
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_current_waqt_focus_card"),
                        cornerRadius = 22.dp,
                        strongSurface = true,
                        borderColor = colors.primaryAccent.copy(alpha = 0.40f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "এই মুহূর্তের আমল: $activeWaqtText"
                                            AppLanguage.URDU -> "اس وقت کے اعمال: $activeWaqtText"
                                            AppLanguage.ENGLISH -> "Right Now: $activeWaqtText"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = focusProfile.title.get(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    onClick = { onOpenProfile(focusProfile.id) },
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.40f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_waqt_focus_open_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "সব দেখুন"
                                                AppLanguage.URDU -> "سب دیکھیں"
                                                AppLanguage.ENGLISH -> "View All"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            if (remainingAmals.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                                    border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = colors.doneAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "আলহামদুলিল্লাহ! এই ওয়াক্তের সব আমল সম্পন্ন হয়েছে"
                                                AppLanguage.URDU -> "الحمدللہ! اس وقت کے تمام اعمال مکمل ہو گئے"
                                                AppLanguage.ENGLISH -> "Alhamdulillah! All amals for this waqt are done"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.doneAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    remainingAmals.forEach { amal ->
                                        Surface(
                                            onClick = { onToggleAmalCompleted(amal) },
                                            shape = RoundedCornerShape(14.dp),
                                            color = colors.glassSurface,
                                            border = BorderStroke(1.dp, colors.glassBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("home_waqt_focus_toggle_${amal.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.RadioButtonUnchecked,
                                                    contentDescription = "Mark complete",
                                                    tint = colors.primaryAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = amal.title.get(language),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.titleText,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (amal.countTarget > 1) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.10f)
                                                    ) {
                                                        Text(
                                                            text = "${formatDigits(amal.countTarget, language)}×",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = colors.primaryAccent,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
            }

            // Seasonal Smart Banner for blessed Hijri months (Muharram, Rajab, Shaban, Ramadan, Shawwal, Zilhajj)
            if (seasonalMonthGuide != null) {
                item(key = "home_seasonal_month_banner") {
                    val monthGuide = seasonalMonthGuide
                    val monthTitle = when (language) {
                        AppLanguage.BANGLA -> monthGuide.titleBn
                        AppLanguage.URDU -> monthGuide.titleUr
                        AppLanguage.ENGLISH -> monthGuide.titleEn
                    }
                    val monthNote = when (language) {
                        AppLanguage.BANGLA -> monthGuide.noteBn
                        AppLanguage.URDU -> monthGuide.noteUr
                        AppLanguage.ENGLISH -> monthGuide.noteEn
                    }
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_seasonal_month_banner"),
                        cornerRadius = 22.dp,
                        strongSurface = true,
                        borderColor = colors.secondaryAccent.copy(alpha = 0.48f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = null,
                                            tint = colors.secondaryAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "মাসিক বিশেষ আমল: $monthTitle"
                                            AppLanguage.URDU -> "ماہانہ خصوصی اعمال: $monthTitle"
                                            AppLanguage.ENGLISH -> "Seasonal Worship: $monthTitle"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = monthNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (hijriDate.month == 9) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "সেহরি শেষ ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, language)}, ইফতার ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, language)}, তারাবীহ ও যাকাত"
                                            AppLanguage.URDU -> "سحری ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, language)}، افطار ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, language)}"
                                            AppLanguage.ENGLISH -> "Sehri ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, language)}, Iftar ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, language)}, Tarawih & Zakat"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { onOpenRuhaniSearch(monthGuide.titleBn) },
                                    shape = CircleShape,
                                    color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.13f),
                                    border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("home_seasonal_books_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = colors.secondaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "এই মাসের কিতাব"
                                                AppLanguage.URDU -> "اس ماہ کی کتب"
                                                AppLanguage.ENGLISH -> "Monthly Books"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.secondaryAccent,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        val prompt = when (language) {
                                            AppLanguage.BANGLA -> "${monthGuide.titleBn} মাসের পূর্ণাঙ্গ তারিখভিত্তিক আমল, দোয়া ও দৈনিক রুটিন সাজিয়ে দিন"
                                            AppLanguage.URDU -> "${monthGuide.titleUr} کے ماہانہ اعمال اور یومیہ معمول بتائیں"
                                            AppLanguage.ENGLISH -> "Give me a complete date-by-date amal guide and daily routine for ${monthGuide.titleEn}"
                                        }
                                        onOpenRuhaniAiChat(prompt)
                                    },
                                    shape = CircleShape,
                                    color = colors.primaryAccent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("home_seasonal_ai_routine_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "এআই মাসের রুটিন"
                                                AppLanguage.URDU -> "AI ماہانہ معمول"
                                                AppLanguage.ENGLISH -> "AI Month Routine"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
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

            // Today & Tomorrow Hijri Date Book Amals Card (opens cleanly in Books instead of 1-tap Waqt add)
            if (todayHijriPlan.recommendedItems.isNotEmpty()) {
                item(key = "home_hijri_book_amals_card") {
                    val activePlan = if (showHijriTomorrowTab) tomorrowHijriPlan else todayHijriPlan
                    HijriDateBookAmalsCard(
                        plan = activePlan,
                        showTomorrow = showHijriTomorrowTab,
                        language = language,
                        onSelectDay = { showHijriTomorrowTab = it },
                        onOpenPopup = { showHijriPopupDialog = true },
                        onOpenItem = { item ->
                            onOpenRuhaniSearch(item.title)
                        },
                        onOpenShareCard = { plan ->
                            val firstItem = plan.recommendedItems.firstOrNull()
                            moodSharePayload = ShareCardPayload(
                                title = plan.headline,
                                arabic = firstItem?.arabic.orEmpty(),
                                body = buildString {
                                    append(plan.summary)
                                    val bullets = plan.recommendedItems.take(3).mapIndexed { i, item ->
                                        "${formatDigits(i + 1, language)}. ${item.title}"
                                    }
                                    if (bullets.isNotEmpty()) {
                                        append("\n\n").append(bullets.joinToString("\n"))
                                    }
                                },
                                source = plan.sourceBooksLabel.ifBlank { firstItem?.source ?: "IR Wazifa Library" }
                            )
                        },
                        onOpenInBooks = {
                            onOpenRuhaniSearch(activePlan.hijriDate.monthName(AppLanguage.BANGLA))
                        }
                    )
                }
            }


            // Auto Friday / Jummah Special Dashboard (Thursday evening after 5 PM or all day Friday)
            val isJummahWindow = fridayNow ||
                (nowCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY && nowCalendar.get(Calendar.HOUR_OF_DAY) >= 17)
            if (isJummahWindow) {
                item(key = "home_jummah_special_dashboard") {
                    val doneSet = uiState.settings.jummahChecklistDone
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_jummah_special_card"),
                        cornerRadius = 22.dp,
                        strongSurface = true,
                        borderColor = colors.doneAccent.copy(alpha = 0.50f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == AppLanguage.ENGLISH) "Jummah Mubarak Special" else "জুমআ মোবারক স্পেশাল",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.doneAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (language == AppLanguage.ENGLISH) "Read Surah Al-Kahf & send abundant Durood" else "সূরা কাহাফ তিলাওয়াত ও বেশি বেশি দুরূদ শরীফ পাঠ করুন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                                Surface(
                                    onClick = onOpenSurahKahf,
                                    shape = CircleShape,
                                    color = colors.doneAccent,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_jummah_kahf_btn")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (language == AppLanguage.ENGLISH) "Surah Kahf" else "সূরা কাহাফ",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IslamicContentBank.JUMMAH_CHECKLIST.forEach { (id, label) ->
                                    val checked = id in doneSet
                                    Surface(
                                        onClick = { onToggleJummahChecklistItem(id) },
                                        shape = CircleShape,
                                        color = if (checked) colors.doneAccent.copy(alpha = 0.18f) else colors.glassSurface,
                                        border = BorderStroke(0.9.dp, if (checked) colors.doneAccent else colors.glassBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (checked) colors.doneAccent else colors.mutedText,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (checked) colors.doneAccent else colors.titleText,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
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

        // Light floating circular AI ring button near thumb reach (replaces long text bar)
        Surface(
            onClick = { onOpenRuhaniAiChat("") },
            shape = CircleShape,
            color = colors.glassSurfaceStrong.copy(alpha = if (colors.isDark) 0.90f else 0.94f),
            border = BorderStroke(
                2.5.dp,
                Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFF38BDF8),
                        Color(0xFF818CF8),
                        Color(0xFF22D3EE),
                        Color(0xFF38BDF8)
                    )
                )
            ),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 92.dp)
                .size(56.dp)
                .testTag("home_floating_ai_ring_btn")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = when (language) {
                        AppLanguage.BANGLA -> "রূহানী এআই খুলুন"
                        AppLanguage.URDU -> "روحانی AI کھولیں"
                        AppLanguage.ENGLISH -> "Open Ruhani AI"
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
                onOpenRuhaniSearch(item.title)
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
                onOpenRuhaniSearch(popupPlan.hijriDate.monthName(AppLanguage.BANGLA))
            },
            onDismiss = dismissPopup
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
private fun HijriDateAmalPopupDialog(
    plan: HijriDateAmalPlan,
    showTomorrow: Boolean,
    language: AppLanguage,
    onSelectDay: (Boolean) -> Unit,
    onOpenItem: (RuhaniIlajItem) -> Unit,
    onSharePlan: (HijriDateAmalPlan) -> Unit,
    onOpenInBooks: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        title = {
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
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = colors.secondaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = plan.headline,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { onSelectDay(false) },
                        shape = CircleShape,
                        color = if (!showTomorrow) colors.primaryAccent else colors.glassSurface,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (language == AppLanguage.ENGLISH) "Today" else "আজ",
                            color = if (!showTomorrow) Color.White else colors.titleText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    Surface(
                        onClick = { onSelectDay(true) },
                        shape = CircleShape,
                        color = if (showTomorrow) colors.secondaryAccent else colors.glassSurface,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (language == AppLanguage.ENGLISH) "Tomorrow" else "আগামীকাল",
                            color = if (showTomorrow) Color.White else colors.titleText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                Text(
                    text = plan.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.bodyText
                )

                plan.recommendedItems.take(3).forEach { item ->
                    Surface(
                        onClick = { onOpenItem(item) },
                        shape = RoundedCornerShape(12.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(0.9.dp, colors.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.title.trimStart('•', '·', '-', '–', '—', ' '),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            if (item.arabic.isNotBlank()) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = item.arabic.take(120),
                                        fontFamily = fonts.arabic,
                                        fontSize = 17.sp,
                                        lineHeight = 32.sp,
                                        color = colors.primaryAccent,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.source.ifBlank { plan.sourceBooksLabel },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (language == AppLanguage.ENGLISH) "Read" else "পড়ুন",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = { onSharePlan(plan) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (language == AppLanguage.ENGLISH) "Share Card" else "কার্ড শেয়ার")
                }
                TextButton(
                    onClick = onOpenInBooks,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.ENGLISH) "Read Books" else "বইয়ে দেখুন",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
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
                Text(
                    text = "${formatDigits(completed, language)} / ${formatDigits(total, language)} ${strings.completedLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAllDone) colors.doneAccent else colors.mutedText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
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
                ambientColor = Color(0xFF0284C7).copy(alpha = 0.25f),
                spotColor = Color(0xFF0284C7).copy(alpha = 0.30f)
            )
            .clip(shape)
            .border(BorderStroke(1.1.dp, Color(0xFF38BDF8).copy(alpha = 0.50f)), shape)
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
                    colors = listOf(
                        Color(0xFF0B1938),
                        Color(0xFF075985),
                        Color(0xFF0284C7)
                    ),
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
                color = Color(0xFFBAE6FD).copy(alpha = 0.22f),
                style = Stroke(width = 2f)
            )
        }

        IslamicPatternCanvas(
            modifier = Modifier.matchParentSize(),
            lineColor = Color(0xFFBAE6FD).copy(alpha = 0.10f)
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
                    .background(Color(0xFFBAE6FD).copy(alpha = 0.18f))
                    .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.50f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFE0F2FE),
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
                    color = Color(0xFFE0F2FE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = Color(0xFFBAE6FD).copy(alpha = 0.20f),
                border = BorderStroke(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = Color(0xFFE0F2FE),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${formatDigits(coupletCount, language)} ${strings.shajraReadBtn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF0F9FF),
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
