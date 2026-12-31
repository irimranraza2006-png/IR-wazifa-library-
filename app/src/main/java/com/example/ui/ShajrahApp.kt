package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppUpdateInfo
import com.example.data.model.PrayerFardStatus
import com.example.data.model.QuranReaderRequest
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.FloatingGlassNavRail
import com.example.ui.components.FloatingThumbTasbihCounter
import com.example.ui.components.FreeTasbihSheet
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.TasbihCounterSheet
import com.example.ui.screens.HadithLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileDetailScreen
import com.example.ui.screens.QuranHomeScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.QuranTranslationReaderScreen
import com.example.ui.screens.RuhaniIlajScreen
import com.example.ui.screens.SearchAndBookmarksScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShajraAaliyaScreen
import com.example.ui.screens.SurahFocusOverlay
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.ShajrahLiquidGlassTheme
import com.example.ui.theme.contrastOnAccent
import kotlinx.coroutines.delay

import androidx.activity.compose.BackHandler
import com.example.data.model.AmalStreakCalculator
import com.example.data.model.UserGenderMode
import com.example.BuildConfig
import com.example.ui.components.MissedAmalCheckInDialog
import com.example.ui.components.OnboardingOverlay
import com.example.ui.components.RatingFeedbackDialog
import com.example.ui.components.RatingPromptPolicy
import com.example.ui.screens.AmalStatsScreen
import com.example.ui.screens.IslamicToolsScreen
import com.example.ui.screens.NamazAhkamScreen
import com.example.ui.screens.NaykAamalScreen
import com.example.ui.screens.QiblaAndPrayerScreen
import com.example.ui.screens.UserProfileScreen
import com.example.util.PrayerTimeCalculator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

private sealed interface ScreenDestination {
    data object Loading : ScreenDestination
    data class QuranReader(val request: QuranReaderRequest) : ScreenDestination
    data object ShajraAaliya : ScreenDestination
    data object RuhaniIlaj : ScreenDestination
    data object QiblaAndPrayer : ScreenDestination
    data object AmalStats : ScreenDestination
    data object NaykAamal : ScreenDestination
    data object NamazAhkam : ScreenDestination
    data object HadithLibrary : ScreenDestination
    data object UserProfile : ScreenDestination
    data object GlobalSearch : ScreenDestination
    data class ProfileDetail(val profileId: String) : ScreenDestination
    data class MainTabs(val tab: MainTab) : ScreenDestination
}

@Composable
fun ShajrahApp(
    openTasbihOnStart: Boolean = false,
    openNaykAamalOnStart: Boolean = false,
    initialNaykAamalDateKey: String? = null,
    initialNaykAamalWaqtKey: String? = null,
    initialWaqtProfileId: String? = null,
    openHijriPopupOnStart: Boolean = false,
    openHijriTomorrowOnStart: Boolean = false,
    openNewMoonDuaOnStart: Boolean = false,
    notificationLaunchToken: Int = 0,
    viewModel: ShajrahViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val duplicateAmalAlert by viewModel.duplicateAmalAlert.collectAsStateWithLifecycle()
    val ruhaniAiChatState by viewModel.ruhaniAiChatState.collectAsStateWithLifecycle()
    val scopedAiChatState by viewModel.scopedAiChatState.collectAsStateWithLifecycle()
    val cloudSyncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
    val batchOfflineState by viewModel.batchOfflineStateFlow.collectAsStateWithLifecycle()
    val isCheckingContentUpdate by viewModel.isCheckingContentUpdate.collectAsStateWithLifecycle()
    val contentUpdateStatus by viewModel.contentUpdateStatus.collectAsStateWithLifecycle()
    val todayNamazLogs by viewModel.todayNamazLogsFlow.collectAsStateWithLifecycle()
    val todayNaflLog by viewModel.todayNaflLogFlow.collectAsStateWithLifecycle()
    val qazaTransactions by viewModel.qazaTransactionsFlow.collectAsStateWithLifecycle()
    val hadithBookmarks by viewModel.hadithBookmarksFlow.collectAsStateWithLifecycle()
    val hadithReadingStates by viewModel.hadithReadingStatesFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var splashHoldActive by remember { mutableStateOf(true) }
    var appUnlockedThisSession by remember { mutableStateOf(false) }
    var isLibraryBookReaderOpen by remember { mutableStateOf(false) }
    var isLibraryAtRoot by remember { mutableStateOf(true) }
    var showExitRatingDialog by remember { mutableStateOf(false) }
    var promptedExitRatingThisSession by remember { mutableStateOf(false) }
    var showMissedCheckInDialog by remember { mutableStateOf(false) }
    var missedCheckInEvaluatedThisSession by remember { mutableStateOf(false) }
    var pendingToolsSubView by remember { mutableStateOf(com.example.ui.screens.IslamicToolSubView.NONE) }
    var pendingToolsSubViewToken by remember { mutableIntStateOf(0) }
    val sessionStartMs = remember { System.currentTimeMillis() }

    LaunchedEffect(Unit) {
        delay(320L)
        splashHoldActive = false
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDayRolloverIfNeeded()
                viewModel.checkForUpdatesIfDue()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(openTasbihOnStart, notificationLaunchToken) {
        if (openTasbihOnStart) {
            viewModel.openFreeTasbih()
        }
    }

    LaunchedEffect(initialWaqtProfileId, notificationLaunchToken) {
        if (!initialWaqtProfileId.isNullOrBlank()) {
            viewModel.openProfile(initialWaqtProfileId)
        }
    }

    LaunchedEffect(openNaykAamalOnStart, initialNaykAamalDateKey, initialNaykAamalWaqtKey, notificationLaunchToken) {
        if (openNaykAamalOnStart && initialWaqtProfileId.isNullOrBlank()) {
            viewModel.openNaykAamal(
                initialDateKey = initialNaykAamalDateKey,
                initialWaqtKey = initialNaykAamalWaqtKey
            )
        }
    }

    val isAuthenticated = cloudSyncState.user != null
    val onboardingAndTourDone = isAuthenticated &&
        uiState.settings.onboardingCompleted &&
        uiState.settings.lastOnboardingVersion >= com.example.data.model.AppSettings.CURRENT_ONBOARDING_VERSION
    LaunchedEffect(splashHoldActive, uiState.isLoading, onboardingAndTourDone) {
        if (!splashHoldActive && !uiState.isLoading && onboardingAndTourDone && !missedCheckInEvaluatedThisSession) {
            missedCheckInEvaluatedThisSession = true
            if (viewModel.shouldShowTwoDayCheckIn(uiState.settings)) {
                delay(1200L)
                showMissedCheckInDialog = true
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val appContext = LocalContext.current
    var showNotifPermissionDialog by remember { mutableStateOf(false) }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.showMessage(
                when (uiState.settings.language) {
                    com.example.data.model.AppLanguage.BANGLA -> "ওয়াক্ত ও বিশেষ দিনের নোটিফিকেশন চালু হয়েছে"
                    com.example.data.model.AppLanguage.URDU -> "اوقاتِ نماز اور خاص دنوں کی اطلاعات آن ہو گئیں"
                    com.example.data.model.AppLanguage.ENGLISH -> "Prayer & special day notifications enabled"
                }
            )
        }
    }
    LaunchedEffect(splashHoldActive, uiState.isLoading, onboardingAndTourDone) {
        if (!splashHoldActive && !uiState.isLoading && onboardingAndTourDone &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            val prefs = appContext.getSharedPreferences("shajrah_runtime_flags", Context.MODE_PRIVATE)
            val alreadyShown = prefs.getBoolean("notif_prompt_v22_shown", false)
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!alreadyShown && !granted) {
                delay(700L)
                showNotifPermissionDialog = true
            }
        }
    }

    // Keep Screen Awake while reading Quran, Long Surahs, or using Tasbih Counter
    val view = LocalView.current
    val shouldKeepAwake = uiState.settings.keepScreenAwake ||
        uiState.focusSurahAmalId != null ||
        uiState.activeCounterAmalId != null ||
        uiState.showFreeTasbih ||
        uiState.activeQuranRequest != null ||
        uiState.showShajraScreen
    DisposableEffect(view, shouldKeepAwake) {
        val window = (view.context as? Activity)?.window
        if (shouldKeepAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    ShajrahLiquidGlassTheme(settings = uiState.settings) {
        val colors = LocalLiquidGlassColors.current
        val strings = LocalStrings.current
        val destination: ScreenDestination = when {
            uiState.isLoading || splashHoldActive -> ScreenDestination.Loading
            uiState.activeQuranRequest != null -> ScreenDestination.QuranReader(uiState.activeQuranRequest!!)
            uiState.showShajraScreen -> ScreenDestination.ShajraAaliya
            uiState.showRuhaniIlaj -> ScreenDestination.RuhaniIlaj
            uiState.showQiblaScreen -> ScreenDestination.QiblaAndPrayer
            uiState.showStatsScreen -> ScreenDestination.AmalStats
            uiState.showNaykAamalScreen -> ScreenDestination.NaykAamal
            uiState.showNamazAhkamScreen -> ScreenDestination.NamazAhkam
            uiState.showHadithLibraryScreen -> ScreenDestination.HadithLibrary
            uiState.showUserProfileScreen -> ScreenDestination.UserProfile
            uiState.showGlobalSearch -> ScreenDestination.GlobalSearch
            uiState.selectedProfileId != null -> ScreenDestination.ProfileDetail(uiState.selectedProfileId!!)
            else -> ScreenDestination.MainTabs(uiState.activeTab)
        }

        LiquidGlassBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp
                val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                val hideNavForBookReader = uiState.activeTab == MainTab.LIBRARY && isLibraryBookReaderOpen
                val showNavRail = destination is ScreenDestination.MainTabs && !isImeVisible && !hideNavForBookReader
                val showMainNav = showNavRail && uiState.activeTab != MainTab.SETTINGS
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen && showNavRail) {
                        FloatingGlassNavRail(
                            activeTab = uiState.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                AnimatedContent(
                    targetState = destination,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "shajrah_screen_transition"
                ) { target ->
                    when (target) {
                        ScreenDestination.Loading -> {
                            val fonts = LocalAppFonts.current
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 28.dp)
                                    .testTag("splash_screen"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                BrandLogoSquircle(
                                    size = 112.dp,
                                    modifier = Modifier.testTag("splash_brand_logo")
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.appSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.mutedText,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(22.dp))
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = "صَلُّوا عَلَى الْحَبِيبِ",
                                                fontFamily = fonts.arabic,
                                                fontSize = 22.sp,
                                                lineHeight = 36.sp,
                                                color = colors.primaryAccent,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Text(
                                                text = "صَلَّى اللّٰهُ عَلَيْهِ وَآلِهٖ وَسَلَّمَ",
                                                fontFamily = fonts.arabic,
                                                fontSize = 19.sp,
                                                lineHeight = 32.sp,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(22.dp))
                                CircularProgressIndicator(
                                    color = colors.primaryAccent,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        is ScreenDestination.QuranReader -> {
                            if (target.request.withTranslation) {
                                QuranTranslationReaderScreen(
                                    request = target.request,
                                    chapters = uiState.quran.chapters,
                                    juzList = uiState.quran.juzList,
                                    bookmarks = uiState.quran.bookmarks,
                                    onLoadBundle = viewModel::loadQuranTranslationBundle,
                                    onSaveLastRead = viewModel::saveQuranLastRead,
                                    onToggleBookmark = viewModel::toggleQuranBookmark,
                                    onNavigateTarget = { navMode, navTargetId ->
                                        if (navMode == "surah") {
                                            viewModel.openQuranSurah(navTargetId, withTranslation = true)
                                        } else {
                                            viewModel.openQuranJuz(navTargetId, withTranslation = true)
                                        }
                                    },
                                    onStepArabicSize = viewModel::stepQuranArabicFontSize,
                                    onSetQuranLanguage = viewModel::setQuranLanguage,
                                    onSetTafsirLanguage = viewModel::setTafsirLanguage,
                                    onSetSelectedQariId = viewModel::setSelectedQariId,
                                    onAskAiAboutAyah = { q ->
                                        viewModel.openRuhaniIlaj(initialQuery = q, startInAiChat = true)
                                    },
                                    onSaveSocialHandle = viewModel::setSocialMediaHandle,
                                    onJumpQueueIndex = viewModel::jumpQuranSurahQueue,
                                    onClose = viewModel::closeQuranReader
                                )
                            } else {
                                QuranReaderScreen(
                                    request = target.request,
                                    chapters = uiState.quran.chapters,
                                    juzList = uiState.quran.juzList,
                                    bookmarks = uiState.quran.bookmarks,
                                    onLoadVerses = viewModel::loadQuranVerses,
                                    onLookupTapTranslation = viewModel::lookupTapTranslation,
                                    onOpenTranslationMode = {
                                        if (target.request.mode == "surah") {
                                            viewModel.openQuranSurahAyah(
                                                surahId = target.request.targetId,
                                                ayahNumber = target.request.initialAyah,
                                                withTranslation = true
                                            )
                                        } else {
                                            viewModel.openQuranJuz(target.request.targetId, withTranslation = true)
                                        }
                                    },
                                    onSaveLastRead = viewModel::saveQuranLastRead,
                                    onToggleBookmark = viewModel::toggleQuranBookmark,
                                    onStepArabicSize = viewModel::stepQuranArabicFontSize,
                                    onSetArabicSize = viewModel::setQuranArabicFontSize,
                                    onTogglePinchZoom = viewModel::setQuranPinchZoomEnabled,
                                    onSetReadingMode = viewModel::setQuranReadingMode,
                                    onToggleTapToTranslate = viewModel::setTapToTranslateQuran,
                                    onSetQuranLanguage = viewModel::setQuranLanguage,
                                    onSetTafsirLanguage = viewModel::setTafsirLanguage,
                                    onSetEyeComfortMode = viewModel::setEyeComfortMode,
                                    onSetSelectedQariId = viewModel::setSelectedQariId,
                                    onJumpToPage = viewModel::openQuranPage,
                                    onAskAiAboutAyah = { q ->
                                        viewModel.openRuhaniIlaj(initialQuery = q, startInAiChat = true)
                                    },
                                    onJumpQueueIndex = viewModel::jumpQuranSurahQueue,
                                    onClose = viewModel::closeQuranReader
                                )
                            }
                        }

                        ScreenDestination.ShajraAaliya -> {
                            ShajraAaliyaScreen(
                                document = uiState.shajraDocument,
                                onClose = viewModel::closeShajra,
                                onOpenBookById = { colId -> viewModel.openRuhaniBookAt(colId, null) }
                            )
                        }

                        ScreenDestination.RuhaniIlaj -> {
                            RuhaniIlajScreen(
                                catalog = uiState.ruhaniCatalog,
                                profiles = uiState.profiles,
                                customAmals = uiState.customAmals,
                                ruhaniBookmarks = uiState.settings.ruhaniBookmarks,
                                ruhaniNotes = uiState.settings.ruhaniNotes,
                                bookLastReadMap = uiState.settings.ruhaniBookLastRead,
                                isSyncingOnline = uiState.isSyncingRuhani,
                                initialQuery = uiState.ruhaniInitialQuery,
                                initialAiChatMode = uiState.ruhaniStartInAiChat,
                                aiChatState = ruhaniAiChatState,
                                onSendAiMessage = viewModel::sendRuhaniAiMessage,
                                onSendAiImageMessage = viewModel::sendRuhaniAiImageMessage,
                                onStopAiGeneration = viewModel::stopRuhaniAiGeneration,
                                onRetryAiMessage = viewModel::retryLastRuhaniAiMessage,
                                onClearAiChat = viewModel::startNewAiChatSession,
                                onSelectAiResponseStyle = viewModel::setRuhaniAiResponseStyle,
                                onSwitchAiSession = viewModel::switchAiChatSession,
                                onRenameAiSession = viewModel::renameAiChatSession,
                                onDeleteAiSession = viewModel::deleteAiChatSession,
                                onAddAiMemory = viewModel::addAiUserMemory,
                                onDeleteAiMemory = viewModel::deleteAiUserMemory,
                                onClearAiMemories = viewModel::clearAiUserMemories,
                                onQuickAddAiItemToWaqt = viewModel::assignSingleRuhaniItemToWaqt,
                                onApplyAiBatchRoutine = viewModel::applyAiRoutineToWaqts,
                                scopedAiChatState = scopedAiChatState,
                                onOpenScopedAi = viewModel::openScopedAiChat,
                                onSendScopedAiMessage = viewModel::sendScopedAiMessage,
                                onStopScopedAiGeneration = viewModel::stopScopedAiGeneration,
                                onRetryScopedAiMessage = viewModel::retryLastScopedAiMessage,
                                onClearScopedAiChat = viewModel::clearScopedAiChat,
                                onSelectScopedAiResponseStyle = viewModel::setScopedAiResponseStyle,
                                onToggleStrictSourceLock = viewModel::setAiStrictSourceLock,
                                onLoadBookItems = viewModel::loadRuhaniBookItems,
                                onSearchItems = viewModel::searchRuhaniItems,
                                onLoadItemsByIds = viewModel::loadRuhaniItemsByIds,
                                onTranslateBookChapter = viewModel::translateBookChapter,
                                onSyncOnline = viewModel::syncRuhaniIlajOnline,
                                onSyncSingleItemToWaqts = viewModel::syncRuhaniItemToWaqts,
                                onAssignBatchToWaqts = viewModel::assignRuhaniBatchToWaqts,
                                onToggleRuhaniBookmark = viewModel::toggleRuhaniBookmark,
                                onSaveRuhaniNote = viewModel::saveRuhaniNote,
                                onSaveBookLastRead = viewModel::saveRuhaniBookLastRead,
                                onStepArabicSize = viewModel::stepArabicFontSize,
                                onSetBodySize = viewModel::setBodyFontSize,
                                onStartChillaFromItem = viewModel::startChillaFromRuhaniItem,
                                onAddToPersonalDua = viewModel::addRuhaniItemToPersonalDua,
                                onOpenQuickCounter = viewModel::openQuickRuhaniCounter,
                                onOpenQuranReference = { ref ->
                                    viewModel.openQuranSurahAyah(ref.surahId, ref.ayahStart, withTranslation = true)
                                },
                                onSaveSocialHandle = viewModel::setSocialMediaHandle,
                                onShowMessage = viewModel::showMessage,
                                initialSectorKey = uiState.ruhaniInitialSectorKey,
                                onInitialSectorConsumed = viewModel::consumeInitialLibrarySector,
                                initialBookId = uiState.ruhaniInitialBookId,
                                initialTargetSerial = uiState.ruhaniInitialSerial,
                                onInitialBookTargetConsumed = viewModel::consumeInitialRuhaniBookTarget,
                                onOpenNamazAhkam = viewModel::openNamazAhkam,
                                onOpenUserProfile = viewModel::openUserProfile,
                                batchDownloadState = batchOfflineState,
                                onStartBatchDownload = viewModel::startBatchOfflineDownload,
                                onEnqueueBatchDownload = viewModel::enqueueBatchOfflineLanguages,
                                onPauseBatchDownload = viewModel::pauseBatchOfflineDownload,
                                onResumeBatchDownload = viewModel::resumeBatchOfflineDownload,
                                onCancelBatchDownload = viewModel::cancelBatchOfflineDownload,
                                onToggleBatchWifiOnly = viewModel::setBatchOfflineWifiOnly,
                                onClose = viewModel::closeRuhaniIlaj
                            )
                        }

                        ScreenDestination.QiblaAndPrayer -> {
                            QiblaAndPrayerScreen(
                                cityId = uiState.settings.prayerCityId,
                                customLat = uiState.settings.gpsLatitude,
                                customLng = uiState.settings.gpsLongitude,
                                customLocationName = uiState.settings.gpsLocationLabel,
                                safarModeEnabled = uiState.settings.safarModeEnabled,
                                onToggleSafarMode = viewModel::setSafarMode,
                                onSyncAutoReminders = viewModel::syncAutoHanafiReminders,
                                onSelectCity = viewModel::selectPrayerCity,
                                onUpdateGpsLocation = viewModel::updateGpsLocation,
                                onShowMessage = viewModel::showMessage,
                                onClose = viewModel::closeQiblaScreen
                            )
                        }

                        ScreenDestination.AmalStats -> {
                            AmalStatsRoute(viewModel = viewModel, uiState = uiState)
                        }

                        ScreenDestination.NaykAamal -> {
                            val catalog = remember { viewModel.naykAamalCatalog() }
                            NaykAamalScreen(
                                settings = uiState.settings,
                                catalog = catalog,
                                store = viewModel.naykAamalStoreRef(),
                                onUpdateReminder = viewModel::updateNaykAamalReminder,
                                onShowMessage = viewModel::showMessage,
                                onBack = viewModel::closeNaykAamal,
                                initialDateKey = uiState.naykAamalInitialDateKey,
                                initialWaqtFilterKey = uiState.naykAamalInitialWaqtKey
                            )
                        }

                        ScreenDestination.NamazAhkam -> {
                            val catalog = remember { viewModel.namazAhkamCatalog() }
                            NamazAhkamScreen(
                                settings = uiState.settings,
                                catalog = catalog,
                                store = viewModel.namazAhkamStoreRef(),
                                onShowMessage = viewModel::showMessage,
                                onBack = viewModel::closeNamazAhkam
                            )
                        }

                        ScreenDestination.HadithLibrary -> {
                            HadithLibraryRoute(viewModel = viewModel)
                        }

                        ScreenDestination.UserProfile -> {
                            val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
                            val trackableProfiles = remember(uiState.profiles) {
                                uiState.profiles.filter { it.id != "juma" }
                            }
                            val todayAmalTotal = remember(trackableProfiles) {
                                trackableProfiles.sumOf { it.trackableAmals.size }
                            }
                            val todayAmalDone = remember(trackableProfiles, uiState.progressMap) {
                                trackableProfiles.sumOf { p ->
                                    p.trackableAmals.count { uiState.progressMap[it.id]?.completed == true }
                                }
                            }
                            UserProfileScreen(
                                settings = uiState.settings,
                                cloudSyncState = cloudSyncState,
                                leaderboardState = leaderboardState,
                                todayAmalDone = todayAmalDone,
                                todayAmalTotal = todayAmalTotal,
                                onRefreshLeaderboard = viewModel::refreshLeaderboard,
                                onSaveProfile = { name, avatar, gender, phone, email, birthDate, city, profession, bio ->
                                    viewModel.updateUserProfile(
                                        displayName = name,
                                        avatarPath = avatar,
                                        genderMode = gender,
                                        phoneNumber = phone,
                                        email = email,
                                        birthDate = birthDate,
                                        city = city,
                                        profession = profession,
                                        bio = bio
                                    )
                                },
                                onUpdateSistersPrivateLog = viewModel::updateSistersPrivateLog,
                                onOpenLocationSettings = {
                                    viewModel.closeUserProfile()
                                    viewModel.openQiblaScreen()
                                },
                                onOpenNaykAamal = {
                                    viewModel.openNaykAamal()
                                },
                                onOpenWomenLibrary = {
                                    viewModel.openLibrarySector("women")
                                },
                                onOpenNamazAhkam = {
                                    viewModel.openNamazAhkam()
                                },
                                onOpenWomenQuiz = {
                                    viewModel.closeUserProfile()
                                    pendingToolsSubView = com.example.ui.screens.IslamicToolSubView.QUIZ
                                    pendingToolsSubViewToken++
                                    viewModel.selectTab(MainTab.TOOLS)
                                },
                                onSignInGoogleCloud = { ctx: android.content.Context -> viewModel.signInWithGoogleCloud(ctx) },
                                onSignOutGoogleCloud = viewModel::signOutGoogleCloud,
                                onSyncNowToCloud = viewModel::syncNowToCloud,
                                onEnableSheetSync = viewModel::acceptConsentAndSyncSheet,
                                onShowMessage = viewModel::showMessage,
                                onBack = viewModel::closeUserProfile
                            )
                        }

                        ScreenDestination.GlobalSearch -> {
                            BackHandler(onBack = viewModel::closeGlobalSearch)
                            val hadithBookmarks by viewModel.hadithBookmarksFlow.collectAsStateWithLifecycle()
                            val hadithReadingStates by viewModel.hadithReadingStatesFlow.collectAsStateWithLifecycle()
                            SearchAndBookmarksScreen(
                                profiles = uiState.profiles,
                                onSearchRuhaniItems = { q -> viewModel.searchRuhaniItems(q, limit = 12) },
                                wazifaBookmarkIds = uiState.bookmarkIds,
                                quranBookmarks = uiState.quran.bookmarks,
                                quranChapters = uiState.quran.chapters,
                                onOpenAmal = { profileId, amalId ->
                                    viewModel.openProfile(profileId, highlightAmalId = amalId)
                                },
                                onOpenRuhaniSearch = { q ->
                                    viewModel.openRuhaniIlaj(q)
                                },
                                onOpenRuhaniItem = { rItem ->
                                    viewModel.openRuhaniBookAt(rItem.collectionId, rItem.serial)
                                },
                                onOpenRuhaniAiChat = { q ->
                                    viewModel.openRuhaniIlaj(initialQuery = q, startInAiChat = true)
                                },
                                onToggleWazifaBookmark = viewModel::toggleBookmark,
                                onOpenQuranBookmark = { bm ->
                                    viewModel.openQuranBookmark(bm)
                                },
                                onRemoveQuranBookmark = viewModel::removeQuranBookmark,
                                hadithBookmarks = hadithBookmarks,
                                hadithCollections = viewModel.hadithCollections,
                                studyNotes = uiState.settings.studyNotes,
                                quranLastRead = uiState.quran.lastRead,
                                quranKhatamCount = uiState.quran.khatamParas.size,
                                hadithLastReadCount = hadithReadingStates.size,
                                onOpenHadithBookmark = { bm ->
                                    viewModel.closeGlobalSearch()
                                    viewModel.openHadithBookmark(bm)
                                },
                                onRemoveHadithBookmark = { bm ->
                                    viewModel.toggleHadithBookmark(bm.hadithId, bm.collectionId, bm.chapterId, bm.babId, bm.titleBn)
                                },
                                onSaveStudyNote = viewModel::saveStudyNote,
                                onResumeQuran = {
                                    viewModel.closeGlobalSearch()
                                    viewModel.selectTab(MainTab.QURAN)
                                },
                                onOpenHadithTab = {
                                    viewModel.closeGlobalSearch()
                                    viewModel.selectTab(MainTab.HADITH)
                                }
                            )
                        }

                        is ScreenDestination.ProfileDetail -> {
                            val profile = uiState.selectedProfile
                            if (profile != null) {
                                ProfileDetailScreen(
                                    profile = profile,
                                    progressMap = uiState.progressMap,
                                    bookmarkIds = uiState.bookmarkIds,
                                    highlightAmalId = uiState.highlightAmalId,
                                    onBack = viewModel::closeProfile,
                                    onStepArabicSize = viewModel::stepArabicFontSize,
                                    onToggleComplete = viewModel::toggleAmalCompleted,
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onOpenCounter = viewModel::openCounter,
                                    onQuickIncrementCounter = viewModel::updateAmalCounter,
                                    onOpenFocusSurah = viewModel::openFocusSurah,
                                    onSaveCustomAmal = viewModel::saveCustomAmal,
                                    onDeleteCustomAmal = viewModel::deleteCustomAmal,
                                    onOpenShajra = viewModel::openShajra,
                                    onSetWazifaLanguage = viewModel::setWazifaLanguage,
                                    onTogglePinAmal = viewModel::togglePinnedAmal,
                                    onHideAmal = viewModel::hideAmal,
                                    onRestoreHiddenAmals = viewModel::restoreHiddenAmals,
                                    onOpenSurahQueue = { surahIds, startIndex, initialAyah ->
                                        viewModel.openQuranSurahQueue(
                                            surahIds = surahIds,
                                            startIndex = startIndex,
                                            withTranslation = true,
                                            initialAyah = initialAyah
                                        )
                                    },
                                    namazLog = todayNamazLogs.firstOrNull { it.waqtId == profile.id },
                                    naflLog = todayNaflLog,
                                    onSetFardStatus = { status -> viewModel.setFardStatus(profile.id, status) },
                                    onToggleSunnahCategory = { isMuakkadah, rakats, done ->
                                        viewModel.toggleSunnahCategory(profile.id, isMuakkadah, rakats, done)
                                    },
                                    onSetWitrStatus = { status -> viewModel.setWitrStatus(status) },
                                    onAdjustNafl = { dRakats, dPrayers -> viewModel.adjustTodayNafl(dRakats, dPrayers) },
                                    todayNamazLogsByWaqt = todayNamazLogs.associateBy { it.waqtId },
                                    onMarkPreviousWaqtQazaDone = { prevId ->
                                        viewModel.setFardStatus(prevId, PrayerFardStatus.QAZA_CONFIRMED)
                                    }
                                )
                            }
                        }

                        is ScreenDestination.MainTabs -> {
                            val handleLibraryBack = target.tab == MainTab.LIBRARY && (isLibraryBookReaderOpen || !isLibraryAtRoot)
                            val anyOverlayOpen = showExitRatingDialog || showMissedCheckInDialog || showNotifPermissionDialog ||
                                uiState.showFreeTasbih || uiState.activeCounterAmalId != null || uiState.focusSurahAmalId != null ||
                                duplicateAmalAlert != null
                            BackHandler(enabled = target.tab != MainTab.HOME && !handleLibraryBack) {
                                if (!viewModel.navigateBackFromTab()) {
                                    viewModel.selectTab(MainTab.HOME)
                                }
                            }
                            BackHandler(enabled = target.tab == MainTab.HOME && onboardingAndTourDone && !anyOverlayOpen) {
                                if (!RatingPromptPolicy.hasUserRated(appContext) && !promptedExitRatingThisSession) {
                                    promptedExitRatingThisSession = true
                                    showExitRatingDialog = true
                                } else {
                                    (appContext as? Activity)?.finish()
                                }
                            }
                            when (target.tab) {
                                MainTab.HOME -> {
                                    HomeScreen(
                                        uiState = uiState,
                                        onOpenProfile = { id -> viewModel.openProfile(id) },
                                        onOpenAmal = { pid, aid -> viewModel.openProfile(pid, highlightAmalId = aid) },
                                        onOpenShajra = viewModel::openShajra,
                                        onOpenRuhaniIlaj = { viewModel.selectTab(MainTab.LIBRARY) },
                                        onOpenRuhaniAiChat = { q ->
                                            viewModel.openRuhaniIlaj(initialQuery = q, startInAiChat = true)
                                        },
                                        onOpenFreeTasbih = { viewModel.openFreeTasbih() },
                                        onOpenFreeTasbihPreset = { tasbihId, target ->
                                            viewModel.openFreeTasbih(initialTasbihId = tasbihId, initialTarget = target)
                                        },
                                        openHijriPopupOnStart = openHijriPopupOnStart,
                                        openHijriTomorrowOnStart = openHijriTomorrowOnStart,
                                        openNewMoonDuaOnStart = openNewMoonDuaOnStart,
                                        hijriLaunchToken = notificationLaunchToken,
                                        onOpenQiblaAndPrayer = viewModel::openQiblaScreen,
                                        onOpenStats = viewModel::openStatsScreen,
                                        onOpenSurahKahf = viewModel::openSurahKahf,
                                        onOpenNaykAamal = { viewModel.openNaykAamal() },
                                        onOpenDailyQuiz = {
                                            pendingToolsSubView = com.example.ui.screens.IslamicToolSubView.QUIZ
                                            pendingToolsSubViewToken++
                                            viewModel.selectTab(MainTab.TOOLS)
                                        },
                                        onOpenGenderLibrary = {
                                            val key = if (uiState.settings.userGenderMode == UserGenderMode.FEMALE) "women" else "namaz_masala"
                                            viewModel.openLibrarySector(key)
                                        },
                                        onOpenUserProfileSheet = viewModel::openUserProfile,
                                        onOpenSettings = { viewModel.selectTab(MainTab.SETTINGS) },
                                        naykAamalDoneCount = remember(uiState.settings.userGenderMode, uiState.showNaykAamalScreen) {
                                            viewModel.naykAamalTodayProgress(uiState.settings.userGenderMode).first
                                        },
                                        naykAamalDailyTotal = remember(uiState.settings.userGenderMode, uiState.showNaykAamalScreen) {
                                            viewModel.naykAamalTodayProgress(uiState.settings.userGenderMode).second
                                        },
                                        onToggleJummahChecklistItem = viewModel::toggleJummahChecklistItem,
                                        onToggleAmalCompleted = viewModel::toggleAmalCompleted,
                                        onResumeQuran = viewModel::openQuranLastRead,
                                        onOpenRuhaniSearch = { q -> viewModel.openRuhaniIlaj(q) },
                                        onOpenRuhaniBookAt = { colId, serial -> viewModel.openRuhaniBookAt(colId, serial) },
                                        onOpenRuhaniBookFromDialog = { colId, serial, dialog ->
                                            viewModel.openRuhaniBookAt(colId, serial, fromHomeDialog = dialog)
                                        },
                                        onOpenRuhaniSearchFromDialog = { q, dialog ->
                                            viewModel.openRuhaniIlaj(initialQuery = q, fromHomeDialog = dialog)
                                        },
                                        onOpenRuhaniAiFromDialog = { q, dialog ->
                                            viewModel.openRuhaniIlaj(initialQuery = q, startInAiChat = true, fromHomeDialog = dialog)
                                        },
                                        reopenHomeDialog = uiState.reopenHomeDialog,
                                        onConsumeReopenHomeDialog = viewModel::consumeReopenHomeDialog,
                                        onAddRuhaniItemToWaqt = viewModel::assignSingleRuhaniItemToWaqt,
                                        onSaveSocialHandle = viewModel::setSocialMediaHandle,
                                        onMarkHijriPopupShown = viewModel::markHijriPopupShown,
                                        onLoadHijriPlans = viewModel::loadHijriDateAmalPlans,
                                        todayNamazLogs = todayNamazLogs,
                                        onMarkPreviousWaqtQazaDone = { prevId ->
                                            viewModel.setFardStatus(prevId, PrayerFardStatus.QAZA_CONFIRMED)
                                        },
                                        onAutoCheckMissedWaqts = viewModel::autoCheckMissedWaqts,
                                        onRefreshDayRollover = viewModel::refreshDayRolloverIfNeeded,
                                        onFetchActiveNotice = viewModel::fetchActiveAdminNotice,
                                        onDismissAdminNotice = viewModel::dismissAdminNotice,
                                        onShowMessage = viewModel::showMessage
                                    )
                                }

                                MainTab.LIBRARY -> {
                                    LibraryTabRoute(
                                        viewModel = viewModel,
                                        uiState = uiState,
                                        onFullScreenReaderChanged = { isLibraryBookReaderOpen = it },
                                        onEmbeddedRootChanged = { isLibraryAtRoot = it }
                                    )
                                }

                                MainTab.QURAN -> {
                                    QuranHomeScreen(
                                        quran = uiState.quran,
                                        onOpenJuz = { juz, withTr -> viewModel.openQuranJuz(juz, withTr) },
                                        onOpenSurah = { surahId, withTr -> viewModel.openQuranSurah(surahId, withTr) },
                                        onOpenLastRead = viewModel::openQuranLastRead,
                                        onSearchQuran = viewModel::searchQuran,
                                        onOpenSearchResult = viewModel::openQuranSearchResult,
                                        onOpenRuhaniAiChat = { q ->
                                            viewModel.openRuhaniIlaj(initialQuery = q, startInAiChat = true)
                                        },
                                        onSetEyeComfortMode = viewModel::setEyeComfortMode
                                    )
                                }

                                MainTab.HADITH -> {
                                    HadithLibraryRoute(
                                        viewModel = viewModel,
                                        isEmbeddedTab = true
                                    )
                                }

                                MainTab.TOOLS -> {
                                    ToolsTabRoute(
                                        viewModel = viewModel,
                                        uiState = uiState,
                                        initialSubView = pendingToolsSubView,
                                        initialSubViewToken = pendingToolsSubViewToken,
                                        onConsumeInitialSubView = {
                                            pendingToolsSubView = com.example.ui.screens.IslamicToolSubView.NONE
                                        }
                                    )
                                }

                                MainTab.SETTINGS -> {
                                    SettingsTabRoute(viewModel = viewModel, uiState = uiState)
                                }
                            }
                        }
                    }
                }
                    }
                }

                // Floating Liquid Glass Bottom Navigation Bar on compact top-level tabs (auto-hides when keyboard opens)
                if (!isWideScreen && showMainNav) {
                    FloatingGlassNavBar(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::selectTab,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                // Distraction-Free Long Surah Focus Mode Overlay
                uiState.focusSurahAmal?.let { surah ->
                    SurahFocusOverlay(
                        amal = surah,
                        isCompleted = uiState.progressMap[surah.id]?.completed == true,
                        onToggleComplete = { viewModel.toggleAmalCompleted(surah) },
                        onStepArabicSize = viewModel::stepArabicFontSize,
                        onClose = viewModel::closeFocusSurah
                    )
                }

                // Right-Thumb Floating Tasbih Counter (non-blocking — dua stays 100% visible & scrollable)
                // with optional Expand button to open the full sheet (which also shows the Arabic dua).
                uiState.activeCounterAmal?.let { amal ->
                    var expandCounterSheet by remember(amal.id) { mutableStateOf(false) }
                    val siblingCounterAmals = remember(uiState.selectedProfile, amal.id) {
                        uiState.selectedProfile?.trackableAmals?.filter { it.hasCounter }.orEmpty()
                    }
                    if (expandCounterSheet) {
                        TasbihCounterSheet(
                            amal = amal,
                            progress = uiState.progressMap[amal.id],
                            onUpdateCount = { count, target ->
                                viewModel.updateAmalCounter(amal.id, count, target)
                            },
                            onDismiss = { expandCounterSheet = false },
                            siblingAmals = siblingCounterAmals,
                            onSwitchAmal = viewModel::switchCounterAmal
                        )
                    } else {
                        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            FloatingThumbTasbihCounter(
                                amal = amal,
                                progress = uiState.progressMap[amal.id],
                                onUpdateCount = { count, target ->
                                    viewModel.updateAmalCounter(amal.id, count, target)
                                },
                                onExpandSheet = { expandCounterSheet = true },
                                onDismiss = viewModel::closeCounter,
                                modifier = Modifier.align(Alignment.BottomEnd),
                                siblingAmals = siblingCounterAmals,
                                progressMap = uiState.progressMap,
                                onSwitchAmal = viewModel::switchCounterAmal,
                                containerWidth = maxWidth,
                                containerHeight = maxHeight
                            )
                        }
                    }
                }

                // Standalone Free Tasbih Counter Bottom Sheet
                if (uiState.showFreeTasbih) {
                    FreeTasbihSheet(
                        count = uiState.settings.freeTasbihCount,
                        target = uiState.settings.freeTasbihTarget,
                        dhikrIndex = uiState.settings.freeTasbihDhikrIndex,
                        initialTasbihId = uiState.freeTasbihInitialId,
                        initialTargetOverride = uiState.freeTasbihInitialTarget,
                        onUpdateState = viewModel::updateFreeTasbih,
                        onDismiss = viewModel::closeFreeTasbih
                    )
                }

                // First-Launch, Update-Aware & Mandatory Sign-In Gate (Logout always returns cleanly here)
                val needsOnboarding = !onboardingAndTourDone
                if (!splashHoldActive && !uiState.isLoading && needsOnboarding) {
                    OnboardingOverlay(
                        currentLanguage = uiState.settings.language,
                        currentCityId = uiState.settings.prayerCityId,
                        customLat = uiState.settings.gpsLatitude,
                        customLng = uiState.settings.gpsLongitude,
                        customLocationName = uiState.settings.gpsLocationLabel,
                        elderFriendlyMode = uiState.settings.elderFriendlyMode,
                        initialDisplayName = uiState.settings.userDisplayName,
                        initialAvatarPath = uiState.settings.userAvatarPath,
                        initialPhoneNumber = uiState.settings.userPhoneNumber,
                        initialEmail = uiState.settings.userEmail,
                        initialGenderMode = uiState.settings.userGenderMode,
                        initialNaykAamalReminder = uiState.settings.naykAamalReminderEnabled,
                        initialTermsConsentAccepted = uiState.settings.termsConsentAccepted,
                        cloudSyncState = cloudSyncState,
                        onSignInGoogleCloud = { ctx: android.content.Context -> viewModel.signInWithGoogleCloud(ctx) },
                        onSelectLanguage = viewModel::syncAllLanguages,
                        onToggleElderMode = viewModel::setElderFriendlyMode,
                        onSelectCity = viewModel::selectPrayerCity,
                        onUpdateGpsLocation = viewModel::updateGpsLocation,
                        onGenderModePreview = viewModel::previewGenderTheme,
                        onFinish = viewModel::completeOnboarding,
                        onFinishWithProfile = viewModel::completeOnboardingWithProfile
                    )
                }

                // One-time lightweight 3-line "What's New" summary per app version
                val shouldShowWhatsNew = !splashHoldActive &&
                    !uiState.isLoading &&
                    onboardingAndTourDone &&
                    uiState.visibleUpdatePrompt == null &&
                    !showMissedCheckInDialog &&
                    !showNotifPermissionDialog &&
                    uiState.settings.lastSeenWhatsNewVersionCode < BuildConfig.VERSION_CODE
                if (shouldShowWhatsNew) {
                    val wLang = uiState.settings.language
                    Dialog(onDismissRequest = { viewModel.markWhatsNewSeen(BuildConfig.VERSION_CODE) }) {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("whats_new_dialog"),
                            cornerRadius = 24.dp,
                            strongSurface = true,
                            borderColor = colors.primaryAccent.copy(alpha = 0.35f),
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = when (wLang) {
                                        com.example.data.model.AppLanguage.BANGLA -> "নতুন আপডেটে যা থাকছে"
                                        com.example.data.model.AppLanguage.URDU -> "اس اپڈیٹ میں نیا کیا ہے"
                                        com.example.data.model.AppLanguage.ENGLISH -> "What's New in This Update"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                val lines = when (wLang) {
                                    com.example.data.model.AppLanguage.BANGLA -> listOf(
                                        "• দৈনিক নামাজ ও আমল রিসেট বাগ ফিক্স: না পড়েই পুরোনো 'আদায়/মিসড' বা প্রগ্রেস দেখানোর সমস্যা ঠিক হয়েছে।",
                                        "• হিরো প্যানেল থেকে ডুপ্লিকেট তারিখ বাদ দেওয়া হয়েছে এবং কুইজ, পপআপ বা সার্চ থেকে ব্যাক করলে আগের জায়গাতেই ফিরবেন।",
                                        "• হোমে 'পড়া চালিয়ে যান' কার্ড, অটো নাইট থিম, সার্চ হিস্ট্রি, কুইজ ভুল রিভিশন, শেয়ার কার্ড ও সফর স্ট্রিক সুরক্ষা যুক্ত হয়েছে।"
                                    )
                                    com.example.data.model.AppLanguage.URDU -> listOf(
                                        "• روزانہ نماز اور عمل ری سیٹ بگ فکس: بغیر پڑھے پرانے 'ادا/مسڈ' بیج یا پیش رفت دکھانے کا مسئلہ حل کیا گیا۔",
                                        "• ہیرو پینل سے دہری تاریخ ہٹا دی گئی اور کوئز، پاپ اپ یا سرچ سے بیک کرنے پر وہیں واپسی ہوگی۔",
                                        "• ہوم 'مطالعہ جاری رکھیں' کارڈ، آٹو نائٹ تھیم، سرچ ہسٹری، کوئز غلطیوں کی دہرائی، شیئر کارڈ اور سفر اسٹریک تحفظ شامل۔"
                                    )
                                    com.example.data.model.AppLanguage.ENGLISH -> listOf(
                                        "• Fixed daily reset and stale prayer badges so future waqts never show prayed/missed before time.",
                                        "• Removed the duplicate hero date pill and fixed return-to-origin back navigation from Quiz, popups, and Search.",
                                        "• Added Continue Reading card, Auto Night Theme, Search history, Quiz Mistake Review, Share Card & Safar streak shield."
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    lines.forEach { line ->
                                        Text(
                                            text = line,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.bodyText,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Surface(
                                        onClick = { viewModel.markWhatsNewSeen(BuildConfig.VERSION_CODE) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.primaryAccent,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("whats_new_got_it_btn")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 20.dp)
                                        ) {
                                            Text(
                                                text = when (wLang) {
                                                    com.example.data.model.AppLanguage.BANGLA -> "বুঝেছি"
                                                    com.example.data.model.AppLanguage.URDU -> "سمجھ گیا"
                                                    com.example.data.model.AppLanguage.ENGLISH -> "Got it"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.primaryAccent.contrastOnAccent(),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Occasional Smart Exit Rating Prompt (never spams; live wired to Google Sheet)
                if (showExitRatingDialog) {
                    val cityLabel = remember(uiState.settings.prayerCityId, uiState.settings.gpsLocationLabel, uiState.settings.language) {
                        if (uiState.settings.gpsLatitude != null && uiState.settings.gpsLongitude != null && uiState.settings.gpsLocationLabel.isNotBlank()) {
                            uiState.settings.gpsLocationLabel
                        } else {
                            PrayerTimeCalculator.cityById(uiState.settings.prayerCityId).displayName(uiState.settings.language)
                        }
                    }
                    RatingFeedbackDialog(
                        language = uiState.settings.language,
                        userName = uiState.settings.userDisplayName,
                        cityLabel = cityLabel,
                        isSignedIn = cloudSyncState.user != null || runCatching {
                            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null
                        }.getOrDefault(false),
                        onShowMessage = viewModel::showMessage,
                        onDismiss = { showExitRatingDialog = false },
                        isExitPrompt = true,
                        onExitApp = {
                            showExitRatingDialog = false
                            (appContext as? Activity)?.finish()
                        }
                    )
                }

                // Gentle 2-Day Missed Amal Check-In Dialog (frequency-capped, non-judgmental)
                if (showMissedCheckInDialog) {
                    val todayKey = remember { AmalStreakCalculator.todayDateKey() }
                    MissedAmalCheckInDialog(
                        displayName = uiState.settings.userDisplayName,
                        language = uiState.settings.language,
                        genderMode = uiState.settings.userGenderMode,
                        safarModeAlreadyOn = uiState.settings.safarModeEnabled,
                        onSubmitReason = { reason, note ->
                            viewModel.recordMissedCheckIn(todayKey, reason, note)
                        },
                        onEnableSafarMode = { viewModel.setSafarMode(true) },
                        onOpenQuickDhikr = { viewModel.openFreeTasbih() },
                        onDismiss = {
                            viewModel.markCheckInPromptDismissed(todayKey)
                            showMissedCheckInDialog = false
                        }
                    )
                }

                // Non-Annoying Version-Aware Update Prompt (only shown when remoteVersionCode > installed versionCode)
                if (!splashHoldActive && !uiState.isLoading && onboardingAndTourDone) {
                    uiState.visibleUpdatePrompt?.let { updateInfo ->
                        UpdateAvailableDialog(
                            updateInfo = updateInfo,
                            onDismissLater = viewModel::dismissUpdateForCurrentRemoteVersion
                        )
                    }
                }

                // Biometric / Device-Credential App Lock Overlay (when enabled in Privacy Dashboard)
                if (!splashHoldActive && !uiState.isLoading && uiState.settings.appLockEnabled && !appUnlockedThisSession) {
                    com.example.ui.components.AppLockOverlay(
                        language = uiState.settings.language,
                        onUnlocked = { appUnlockedThisSession = true }
                    )
                }

                // First-Open Android 13+ Notification Permission Dialog
                if (showNotifPermissionDialog && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val dismissAndMark = {
                        appContext.getSharedPreferences("shajrah_runtime_flags", Context.MODE_PRIVATE)
                            .edit()
                            .putBoolean("notif_prompt_v22_shown", true)
                            .apply()
                        showNotifPermissionDialog = false
                    }
                    val lang = uiState.settings.language
                    Dialog(onDismissRequest = dismissAndMark) {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("first_open_notif_dialog"),
                            cornerRadius = 24.dp,
                            strongSurface = true,
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = when (lang) {
                                        com.example.data.model.AppLanguage.BANGLA -> "ওয়াক্ত ও বিশেষ দিনের রিমাইন্ডার চালু করুন"
                                        com.example.data.model.AppLanguage.URDU -> "اوقاتِ نماز اور خاص دنوں کی یاد دہانی آن کریں"
                                        com.example.data.model.AppLanguage.ENGLISH -> "Enable Prayer & Special Day Reminders"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = when (lang) {
                                        com.example.data.model.AppLanguage.BANGLA -> "পাঁচ ওয়াক্তের ওযীফা, জুমুআ এবং গুরুত্বপূর্ণ হিজরি উরস ও ফাতিহার দিনের সঠিক সময়ে নোটিফিকেশন পেতে অনুমতি দিন।"
                                        com.example.data.model.AppLanguage.URDU -> "پانچ وقت کے وظائف، جمعہ اور اہم ہجری دنوں کی بروقت اطلاع کے لیے اجازت دیں۔"
                                        com.example.data.model.AppLanguage.ENGLISH -> "Allow notifications for timely daily wazifa reminders, Jumu'ah, and important Hijri occasions."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.bodyText,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = dismissAndMark,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("notif_prompt_later_btn")
                                    ) {
                                        Text(
                                            text = when (lang) {
                                                com.example.data.model.AppLanguage.BANGLA -> "পরে"
                                                com.example.data.model.AppLanguage.URDU -> "بعد میں"
                                                com.example.data.model.AppLanguage.ENGLISH -> "Later"
                                            },
                                            color = colors.mutedText
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            dismissAndMark()
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .heightIn(min = 48.dp)
                                            .testTag("notif_prompt_allow_btn")
                                    ) {
                                        Text(
                                            text = when (lang) {
                                                com.example.data.model.AppLanguage.BANGLA -> "অনুমতি দিন"
                                                com.example.data.model.AppLanguage.URDU -> "اجازت دیں"
                                                com.example.data.model.AppLanguage.ENGLISH -> "Allow"
                                            },
                                            color = colors.primaryAccent.contrastOnAccent(),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Duplicate Amal Alert Dialog (blocks adding duplicates already in daily/waqt profiles)
                duplicateAmalAlert?.let { dup ->
                    val lang = uiState.settings.language
                    AlertDialog(
                        onDismissRequest = viewModel::dismissDuplicateAmalAlert,
                        modifier = Modifier.testTag("duplicate_amal_alert_dialog"),
                        title = {
                            Text(
                                text = when (lang) {
                                    com.example.data.model.AppLanguage.BANGLA -> "এই আমলটি আগে থেকেই যুক্ত আছে"
                                    com.example.data.model.AppLanguage.URDU -> "یہ عمل پہلے سے شامل ہے"
                                    com.example.data.model.AppLanguage.ENGLISH -> "Amal Already Added"
                                },
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = when (lang) {
                                    com.example.data.model.AppLanguage.BANGLA -> if (dup.sameTargetWaqt) {
                                        "«${dup.incomingTitle}» ইতিমধ্যেই ${dup.existingProfileTitle}-এর তালিকায় যুক্ত করা রয়েছে («${dup.existingTitle}»)। তাই এটি পুনরায় যুক্ত করা হলো না।"
                                    } else {
                                        "«${dup.incomingTitle}» ইতিমধ্যেই আপনার ${dup.existingProfileTitle}-এর তালিকায় যুক্ত করা রয়েছে («${dup.existingTitle}»)। তাই ডুপ্লিকেট এড়াতে এটি পুনরায় যুক্ত করা হলো না।"
                                    }
                                    com.example.data.model.AppLanguage.URDU -> "«${dup.incomingTitle}» پہلے ہی ${dup.existingProfileTitle} میں شامل ہے («${dup.existingTitle}»)، اس لیے دوبارہ شامل نہیں کیا گیا۔"
                                    com.example.data.model.AppLanguage.ENGLISH -> "«${dup.incomingTitle}» is already added in ${dup.existingProfileTitle} («${dup.existingTitle}»), so it was not added again."
                                },
                                color = colors.bodyText
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = viewModel::dismissDuplicateAmalAlert,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("duplicate_amal_ok_btn")
                            ) {
                                Text(
                                    text = when (lang) {
                                        com.example.data.model.AppLanguage.BANGLA -> "বুঝেছি"
                                        com.example.data.model.AppLanguage.URDU -> "ٹھیک ہے"
                                        com.example.data.model.AppLanguage.ENGLISH -> "Got it"
                                    },
                                    color = colors.primaryAccent.contrastOnAccent(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    val profileId = dup.existingProfileId
                                    val amalId = dup.existingAmalId
                                    viewModel.dismissDuplicateAmalAlert()
                                    viewModel.openProfile(profileId, highlightAmalId = amalId)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("duplicate_amal_view_btn")
                            ) {
                                Text(
                                    text = when (lang) {
                                        com.example.data.model.AppLanguage.BANGLA -> "সেটি দেখুন"
                                        com.example.data.model.AppLanguage.URDU -> "موجودہ دیکھیں"
                                        com.example.data.model.AppLanguage.ENGLISH -> "View Existing"
                                    },
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        },
                        containerColor = if (colors.isDark) colors.glassSurfaceStrong else Color.White
                    )
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (showMainNav && !isWideScreen) 86.dp else 16.dp)
                )
            }
        }
    }
}

@Composable
private fun UpdateAvailableDialog(
    updateInfo: AppUpdateInfo,
    onDismissLater: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismissLater) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("update_available_dialog"),
            cornerRadius = 26.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.55f),
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = strings.updateAvailableTitle,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Text(
                    text = strings.updateAvailableTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${strings.updateVersionBadgePrefix} ${updateInfo.latestVersionName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                val notes = updateInfo.releaseNotes.get(lang)
                if (notes.isNotBlank()) {
                    Text(
                        text = notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.bodyText,
                        textAlign = if (notes.contains('\n')) TextAlign.Start else TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismissLater,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("update_later_btn")
                    ) {
                        Text(strings.updateLaterBtn, color = colors.bodyText)
                    }
                    Button(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(updateInfo.downloadUrl))
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }
                            onDismissLater()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = colors.primaryAccent.contrastOnAccent()
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("update_download_btn")
                    ) {
                        Text(strings.updateDownloadBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AmalStatsRoute(
    viewModel: ShajrahViewModel,
    uiState: ShajrahUiState
) {
    AmalStatsScreen(
        profiles = uiState.profiles,
        progressMap = uiState.progressMap,
        dailyHistory = uiState.settings.dailyAmalHistory,
        onClose = viewModel::closeStatsScreen,
        observeDailySummary = viewModel::observeDailyNamazSummary,
        observeWeeklyReport = viewModel::observeWeeklyNamazReport,
        observeMonthlyReport = viewModel::observeMonthlyNamazReport,
        observeLogsForDate = viewModel::observeNamazLogsForDate,
        observeNaflForDate = viewModel::observeNaflForDate,
        observeAuditLogsForDate = viewModel::observeAuditLogsForDate,
        onSetFardStatus = viewModel::setFardStatus,
        onSetWitrStatus = viewModel::setWitrStatus,
        onSetNaflForDate = viewModel::setNaflForDate
    )
}

@Composable
private fun HadithLibraryRoute(
    viewModel: ShajrahViewModel,
    isEmbeddedTab: Boolean = false
) {
    val hadithBookmarks by viewModel.hadithBookmarksFlow.collectAsStateWithLifecycle()
    val hadithReadingStates by viewModel.hadithReadingStatesFlow.collectAsStateWithLifecycle()
    val collectionCounts by viewModel.hadithCollectionCountsFlow.collectAsStateWithLifecycle()
    val translationStatuses by viewModel.hadithTranslationStatusesFlow.collectAsStateWithLifecycle()
    val remotePacks by viewModel.remoteHadithPacksFlow.collectAsStateWithLifecycle()
    val isCheckingPacks by viewModel.isCheckingHadithPacksFlow.collectAsStateWithLifecycle()
    val downloadingPackId by viewModel.downloadingHadithPackIdFlow.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.hadithDownloadProgressFlow.collectAsStateWithLifecycle()
    val packStatusMessage by viewModel.hadithPacksStatusMessageFlow.collectAsStateWithLifecycle()
    val pendingBookmarkTarget by viewModel.pendingHadithBookmarkTarget.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HadithLibraryScreen(
        collections = viewModel.hadithCollections,
        bookmarks = hadithBookmarks,
        readingStates = hadithReadingStates,
        collectionCounts = collectionCounts,
        translationStatuses = translationStatuses,
        remotePacks = remotePacks,
        isCheckingPacks = isCheckingPacks,
        downloadingPackId = downloadingPackId,
        downloadProgress = downloadProgress,
        packStatusMessage = packStatusMessage,
        onCheckOnlinePacks = viewModel::checkOnlineHadithPacks,
        onDownloadPack = viewModel::downloadHadithPack,
        onDownloadTranslation = viewModel::downloadHadithTranslation,
        onEnsureArabicCore = viewModel::ensureHadithArabicCoreLoaded,
        onDeletePack = viewModel::deleteHadithPack,
        observeEntriesForBab = viewModel::observeHadithEntriesForBab,
        observeEntriesForCollection = viewModel::observeEntriesForCollection,
        observeEntriesForCollectionPaged = viewModel::observeEntriesForCollection,
        observeSectionSummaries = viewModel::observeHadithSectionSummaries,
        onSearchEntries = viewModel::searchHadithEntries,
        onSearchCollectionEntries = viewModel::searchHadithEntriesInCollection,
        onToggleBookmark = viewModel::toggleHadithBookmark,
        onSaveLastRead = viewModel::saveHadithLastRead,
        onSelectTranslationLang = viewModel::setHadithTranslationLang,
        onTranslateEntry = viewModel::translateHadithEntry,
        studyNotes = uiState.settings.studyNotes,
        onSaveStudyNote = viewModel::saveStudyNote,
        pendingBookmarkTarget = pendingBookmarkTarget,
        onPendingBookmarkConsumed = viewModel::consumePendingHadithBookmark,
        onShowMessage = viewModel::showMessage,
        isEmbeddedTab = isEmbeddedTab,
        onClose = {
            if (isEmbeddedTab) viewModel.selectTab(MainTab.HOME) else viewModel.closeHadithLibrary()
        }
    )
}

@Composable
private fun LibraryTabRoute(
    viewModel: ShajrahViewModel,
    uiState: ShajrahUiState,
    onFullScreenReaderChanged: (Boolean) -> Unit,
    onEmbeddedRootChanged: (Boolean) -> Unit
) {
    val ruhaniAiChatState by viewModel.ruhaniAiChatState.collectAsStateWithLifecycle()
    val scopedAiChatState by viewModel.scopedAiChatState.collectAsStateWithLifecycle()
    val batchOfflineState by viewModel.batchOfflineStateFlow.collectAsStateWithLifecycle()
    RuhaniIlajScreen(
        catalog = uiState.ruhaniCatalog,
        profiles = uiState.profiles,
        customAmals = uiState.customAmals,
        ruhaniBookmarks = uiState.settings.ruhaniBookmarks,
        ruhaniNotes = uiState.settings.ruhaniNotes,
        bookLastReadMap = uiState.settings.ruhaniBookLastRead,
        isSyncingOnline = uiState.isSyncingRuhani,
        initialQuery = "",
        initialAiChatMode = false,
        isEmbeddedTab = true,
        aiChatState = ruhaniAiChatState,
        onSendAiMessage = viewModel::sendRuhaniAiMessage,
        onSendAiImageMessage = viewModel::sendRuhaniAiImageMessage,
        onStopAiGeneration = viewModel::stopRuhaniAiGeneration,
        onRetryAiMessage = viewModel::retryLastRuhaniAiMessage,
        onClearAiChat = viewModel::startNewAiChatSession,
        onSelectAiResponseStyle = viewModel::setRuhaniAiResponseStyle,
        onSwitchAiSession = viewModel::switchAiChatSession,
        onRenameAiSession = viewModel::renameAiChatSession,
        onDeleteAiSession = viewModel::deleteAiChatSession,
        onAddAiMemory = viewModel::addAiUserMemory,
        onDeleteAiMemory = viewModel::deleteAiUserMemory,
        onClearAiMemories = viewModel::clearAiUserMemories,
        onQuickAddAiItemToWaqt = viewModel::assignSingleRuhaniItemToWaqt,
        onApplyAiBatchRoutine = viewModel::applyAiRoutineToWaqts,
        scopedAiChatState = scopedAiChatState,
        onOpenScopedAi = viewModel::openScopedAiChat,
        onSendScopedAiMessage = viewModel::sendScopedAiMessage,
        onStopScopedAiGeneration = viewModel::stopScopedAiGeneration,
        onRetryScopedAiMessage = viewModel::retryLastScopedAiMessage,
        onClearScopedAiChat = viewModel::clearScopedAiChat,
        onSelectScopedAiResponseStyle = viewModel::setScopedAiResponseStyle,
        onToggleStrictSourceLock = viewModel::setAiStrictSourceLock,
        onLoadBookItems = viewModel::loadRuhaniBookItems,
        onSearchItems = viewModel::searchRuhaniItems,
        onLoadItemsByIds = viewModel::loadRuhaniItemsByIds,
        onTranslateBookChapter = viewModel::translateBookChapter,
        onSyncOnline = viewModel::syncRuhaniIlajOnline,
        onSyncSingleItemToWaqts = viewModel::syncRuhaniItemToWaqts,
        onAssignBatchToWaqts = viewModel::assignRuhaniBatchToWaqts,
        onToggleRuhaniBookmark = viewModel::toggleRuhaniBookmark,
        onSaveRuhaniNote = viewModel::saveRuhaniNote,
        onSaveBookLastRead = viewModel::saveRuhaniBookLastRead,
        onStepArabicSize = viewModel::stepArabicFontSize,
        onSetBodySize = viewModel::setBodyFontSize,
        onStartChillaFromItem = viewModel::startChillaFromRuhaniItem,
        onAddToPersonalDua = viewModel::addRuhaniItemToPersonalDua,
        onOpenQuickCounter = viewModel::openQuickRuhaniCounter,
        onOpenQuranReference = { ref ->
            viewModel.openQuranSurahAyah(ref.surahId, ref.ayahStart, withTranslation = true)
        },
        onSaveSocialHandle = viewModel::setSocialMediaHandle,
        onShowMessage = viewModel::showMessage,
        onFullScreenReaderChanged = onFullScreenReaderChanged,
        onEmbeddedRootChanged = onEmbeddedRootChanged,
        initialSectorKey = uiState.ruhaniInitialSectorKey,
        onInitialSectorConsumed = viewModel::consumeInitialLibrarySector,
        initialBookId = uiState.ruhaniInitialBookId,
        initialTargetSerial = uiState.ruhaniInitialSerial,
        onInitialBookTargetConsumed = viewModel::consumeInitialRuhaniBookTarget,
        onOpenNamazAhkam = viewModel::openNamazAhkam,
        onOpenUserProfile = viewModel::openUserProfile,
        batchDownloadState = batchOfflineState,
        onStartBatchDownload = viewModel::startBatchOfflineDownload,
        onEnqueueBatchDownload = viewModel::enqueueBatchOfflineLanguages,
        onPauseBatchDownload = viewModel::pauseBatchOfflineDownload,
        onResumeBatchDownload = viewModel::resumeBatchOfflineDownload,
        onCancelBatchDownload = viewModel::cancelBatchOfflineDownload,
        onToggleBatchWifiOnly = viewModel::setBatchOfflineWifiOnly,
        onClose = {
            if (!viewModel.navigateBackFromTab()) {
                viewModel.selectTab(MainTab.HOME)
            }
        }
    )
}

@Composable
private fun ToolsTabRoute(
    viewModel: ShajrahViewModel,
    uiState: ShajrahUiState,
    initialSubView: com.example.ui.screens.IslamicToolSubView = com.example.ui.screens.IslamicToolSubView.NONE,
    initialSubViewToken: Int = 0,
    onConsumeInitialSubView: () -> Unit = {}
) {
    val qazaTransactions by viewModel.qazaTransactionsFlow.collectAsStateWithLifecycle()
    IslamicToolsScreen(
        profiles = uiState.profiles,
        dailyBookmarkIds = uiState.bookmarkIds,
        quranBookmarks = uiState.quran.bookmarks,
        quranChapters = uiState.quran.chapters,
        onLoadRuhaniItemsByIds = viewModel::loadRuhaniItemsByIds,
        ruhaniBookmarks = uiState.settings.ruhaniBookmarks,
        ruhaniNotes = uiState.settings.ruhaniNotes,
        chillaItems = uiState.settings.chillaItems,
        personalDuas = uiState.settings.personalDuas,
        qazaCounts = uiState.settings.qazaCounts,
        quizBestScore = uiState.settings.quizBestScore,
        onOpenQiblaAndPrayer = viewModel::openQiblaScreen,
        onOpenAmalStats = viewModel::openStatsScreen,
        onOpenGlobalSearch = viewModel::openGlobalSearch,
        onOpenQuranBookmark = viewModel::openQuranBookmark,
        onOpenDailyProfile = { id -> viewModel.openProfile(id) },
        onOpenRuhaniSearch = { q -> viewModel.openRuhaniIlaj(q) },
        onAddChilla = viewModel::addChillaItem,
        onToggleChillaToday = viewModel::toggleChillaToday,
        onDeleteChilla = viewModel::deleteChillaItem,
        onUpdateChillaDayNote = viewModel::updateChillaDayNote,
        onAddPersonalDua = viewModel::addPersonalDua,
        onTogglePersonalDuaToday = viewModel::togglePersonalDuaPrayed,
        onDeletePersonalDua = viewModel::deletePersonalDua,
        onUpdateQazaCounts = viewModel::updateQazaCounts,
        onUpdateQuizBestScore = viewModel::updateQuizBestScore,
        onRecordQuizRound = viewModel::recordQuizRoundResult,
        onOpenNaykAamal = { viewModel.openNaykAamal() },
        onOpenNamazAhkam = viewModel::openNamazAhkam,
        onOpenHadithLibrary = viewModel::openHadithLibrary,
        qazaTransactions = qazaTransactions,
        onConfirmQazaPrayed = viewModel::confirmQazaPrayedFromManager,
        onSetInitialQazaBalance = viewModel::setInitialQazaBalance,
        onAddQazaBalance = viewModel::addQazaBalance,
        onUpdateSistersPrivateLog = viewModel::updateSistersPrivateLog,
        onShowMessage = viewModel::showMessage,
        initialSubView = initialSubView,
        initialSubViewToken = initialSubViewToken,
        onConsumeInitialSubView = onConsumeInitialSubView,
        persistedActiveSubView = uiState.activeToolsSubView,
        onActiveSubViewChange = viewModel::setToolsActiveSubView,
        onFetchAdminQuizzes = viewModel::fetchLiveAdminQuizzes,
        onSubmitDailyQuiz = viewModel::submitDailyQuizAttempt,
        onMarkDailyQuizCompleted = viewModel::markDailyQuizCompleted,
        onToggleRamadanFastDay = viewModel::toggleRamadanFastDay,
        onSetRamadanTaraweehCount = viewModel::setRamadanTaraweehCount,
        onToggleRamadanQuranJuz = viewModel::toggleRamadanQuranJuz,
        onResetRamadanTracker = viewModel::resetRamadanTracker
    )
}

@Composable
private fun SettingsTabRoute(
    viewModel: ShajrahViewModel,
    uiState: ShajrahUiState
) {
    val cloudSyncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
    val isCheckingContentUpdate by viewModel.isCheckingContentUpdate.collectAsStateWithLifecycle()
    val contentUpdateStatus by viewModel.contentUpdateStatus.collectAsStateWithLifecycle()
    val storageStats by viewModel.storageStatsFlow.collectAsStateWithLifecycle()
    val hadithCollectionCounts by viewModel.hadithCollectionCountsFlow.collectAsStateWithLifecycle()
    SettingsScreen(
        settings = uiState.settings,
        profiles = uiState.profiles,
        customAmals = uiState.customAmals,
        onSetThemeMode = viewModel::setThemeMode,
        onSetEyeComfortMode = viewModel::setEyeComfortMode,
        onSetAutoNightThemeEnabled = viewModel::setAutoNightThemeEnabled,
        onSetThemeAndEyeComfort = viewModel::setThemeAndEyeComfort,
        onSetAccentPalette = viewModel::setAccentPalette,
        onSetHomeWaqtCardStyle = viewModel::setHomeWaqtCardStyle,
        onSetShowHomeStreak = viewModel::setShowHomeStreak,
        onSetShowHomeSehriIftar = viewModel::setShowHomeSehriIftar,
        onSetShowHomeQuickTools = viewModel::setShowHomeQuickTools,
        onSetDynamicWaqtAtmosphere = viewModel::setDynamicWaqtAtmosphere,
        onSetLanguage = viewModel::setLanguage,
        onSetShajraLanguage = viewModel::setShajraLanguage,
        onSetQuranLanguage = viewModel::setQuranLanguage,
        onSetTafsirLanguage = viewModel::setTafsirLanguage,
        onSetWazifaLanguage = viewModel::setWazifaLanguage,
        onSetLibraryLanguage = viewModel::setLibraryLanguage,
        onSetAutoTranslateBooksToAppLang = viewModel::setAutoTranslateBooksToAppLang,
        onSyncAllLanguages = viewModel::syncAllLanguages,
        onSetLiquidGlassBlur = viewModel::setLiquidGlassBlur,
        onSetBackgroundAnimation = viewModel::setBackgroundAnimation,
        onSetCardDensity = viewModel::setCardDensity,
        onSetCardSizeScale = viewModel::setCardSizeScale,
        onSetTextBoxSizeScale = viewModel::setTextBoxSizeScale,
        onSelectFont = viewModel::selectFont,
        onResetFontToDefault = viewModel::resetFontToDefault,
        onImportUploadedFontForSlot = viewModel::importUploadedFontForSlot,
        onDeleteUploadedFont = viewModel::deleteUploadedFont,
        onSetQuranReadingMode = viewModel::setQuranReadingMode,
        onSetArabicSize = viewModel::setArabicFontSize,
        onSetQuranArabicSize = viewModel::setQuranArabicFontSize,
        onSetQuranPinchZoomEnabled = viewModel::setQuranPinchZoomEnabled,
        onSetBodySize = viewModel::setBodyFontSize,
        onSetArabicLineHeight = viewModel::setArabicLineHeight,
        onSetDefaultShowTranslation = viewModel::setDefaultShowTranslation,
        onSetDefaultShowVirtue = viewModel::setDefaultShowVirtue,
        onSetTapToTranslateQuran = viewModel::setTapToTranslateQuran,
        onSetSelectedQariId = viewModel::setSelectedQariId,
        onApplyReadingPreset = viewModel::applyReadingPreset,
        onResetLayoutSizes = viewModel::resetLayoutSizes,
        onResetAppearanceDefaults = viewModel::resetAppearanceDefaults,
        onResetReminderDefaults = viewModel::resetReminderDefaults,
        onSaveMultiCategoryCustomAmal = viewModel::saveMultiCategoryCustomAmal,
        onDeleteCustomAmal = viewModel::deleteCustomAmal,
        onSetHaptic = viewModel::setHapticEnabled,
        onSetKeepScreenAwake = viewModel::setKeepScreenAwake,
        onSetElderFriendlyMode = viewModel::setElderFriendlyMode,
        onSetResetMode = viewModel::setDailyResetMode,
        onSetWaqtReminder = viewModel::setWaqtReminder,
        onResetTodayProgress = viewModel::resetTodayProgress,
        cloudSyncState = cloudSyncState,
        onSignInGoogleCloud = { ctx: android.content.Context -> viewModel.signInWithGoogleCloud(ctx) },
        onSignOutGoogleCloud = viewModel::signOutGoogleCloud,
        onDeleteGoogleCloudAccount = viewModel::deleteGoogleCloudAccount,
        onSyncNowToCloud = viewModel::syncNowToCloud,
        onRestoreFromCloud = viewModel::restoreFromCloud,
        onCheckUpdates = viewModel::checkForUpdatesManually,
        onSelectPrayerCity = viewModel::selectPrayerCity,
        onUpdateGpsLocation = viewModel::updateGpsLocation,
        onSetHijriDayOffset = viewModel::setHijriDayOffset,
        onSetHijriNewDayAtMaghrib = viewModel::setHijriNewDayAtMaghrib,
        onSetAutoBangladeshMoonSync = viewModel::setAutoBangladeshMoonSync,
        onRefreshBangladeshMoonSync = viewModel::refreshBangladeshMoonSync,
        onSetAmalSwipeAutoReset = viewModel::setAmalSwipeAutoReset,
        onSetAmalCompletionAlertEnabled = viewModel::setAmalCompletionAlertEnabled,
        onSetHijriAmalReminderEnabled = viewModel::setHijriAmalReminderEnabled,
        onSetPostPrayerZikrReminderEnabled = viewModel::setPostPrayerZikrReminderEnabled,
        onSetTahajjudReminderEnabled = viewModel::setTahajjudReminderEnabled,
        onSetMakruhAlertEnabled = viewModel::setMakruhAlertEnabled,
        onSetNightSurahsReminderEnabled = viewModel::setNightSurahsReminderEnabled,
        onSetEarlySleepReminderEnabled = viewModel::setEarlySleepReminderEnabled,
        onSetAzanSoundMode = viewModel::setAzanSoundMode,
        onSetWaqtEndWarningEnabled = viewModel::setWaqtEndWarningEnabled,
        onSetPreSunriseAlertEnabled = viewModel::setPreSunriseAlertEnabled,
        onSetIshraqAlertEnabled = viewModel::setIshraqAlertEnabled,
        storageStats = storageStats,
        hadithCollections = viewModel.hadithCollections,
        hadithCollectionCounts = hadithCollectionCounts,
        onDeleteHadithPack = viewModel::deleteHadithPack,
        onClearOfflineCache = viewModel::clearOfflineCache,
        onOpenHadithTab = { viewModel.selectTab(MainTab.HADITH) },
        onReopenOnboarding = viewModel::reopenOnboarding,
        catalogVersion = uiState.ruhaniCatalog.version,
        catalogBookCount = uiState.ruhaniCatalog.collections.size,
        catalogItemCount = uiState.ruhaniCatalog.totalItemCount,
        isFromOnlineCatalog = uiState.ruhaniCatalog.isFromOnlineSync,
        isCheckingContentUpdate = isCheckingContentUpdate,
        contentUpdateStatusText = contentUpdateStatus,
        onSetAppLockEnabled = viewModel::setAppLockEnabled,
        onSetAiCloudEnabled = viewModel::setAiCloudEnabled,
        onSetAiIncludeProfileMemory = viewModel::setAiIncludeProfileMemory,
        onSetAiAllowHistoryContext = viewModel::setAiAllowHistoryContext,
        onClearAiData = viewModel::clearAllAiDataFromPrivacyDashboard,
        onCheckContentUpdates = viewModel::checkContentUpdatesFromManifest,
        onSetNamazSunnahTrackingEnabled = viewModel::setNamazSunnahTrackingEnabled,
        onSetNaflDailyGoalRakats = viewModel::setNaflDailyGoalRakats,
        onSetNamazReportDefaultView = viewModel::setNamazReportDefaultView,
        onSetHadithTranslationLang = viewModel::setHadithTranslationLang,
        onSetHadithArabicFontSize = viewModel::setHadithArabicFontSize,
        onSetHadithTranslationFontSize = viewModel::setHadithTranslationFontSize,
        onSetHadithShowBothTranslations = viewModel::setHadithShowBothTranslations,
        onShowMessage = viewModel::showMessage,
        onBack = {
            if (!viewModel.navigateBackFromTab()) {
                viewModel.selectTab(MainTab.HOME)
            }
        }
    )
}

