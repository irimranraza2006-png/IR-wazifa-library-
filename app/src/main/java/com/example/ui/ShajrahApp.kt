package com.example.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppUpdateInfo
import com.example.data.model.QuranReaderRequest
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.FloatingThumbTasbihCounter
import com.example.ui.components.FreeTasbihSheet
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.TasbihCounterSheet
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
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.ShajrahLiquidGlassTheme
import kotlinx.coroutines.delay

private sealed interface ScreenDestination {
    data object Loading : ScreenDestination
    data class QuranReader(val request: QuranReaderRequest) : ScreenDestination
    data object ShajraAaliya : ScreenDestination
    data object RuhaniIlaj : ScreenDestination
    data class ProfileDetail(val profileId: String) : ScreenDestination
    data class MainTabs(val tab: MainTab) : ScreenDestination
}

@Composable
fun ShajrahApp(
    viewModel: ShajrahViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ruhaniAiChatState by viewModel.ruhaniAiChatState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var splashHoldActive by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(320L)
        splashHoldActive = false
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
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
            uiState.selectedProfileId != null -> ScreenDestination.ProfileDetail(uiState.selectedProfileId!!)
            else -> ScreenDestination.MainTabs(uiState.activeTab)
        }

        LiquidGlassBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = destination,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "shajrah_screen_transition"
                ) { target ->
                    when (target) {
                        ScreenDestination.Loading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 32.dp)
                                    .testTag("splash_screen"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                BrandLogoSquircle(
                                    size = 116.dp,
                                    modifier = Modifier.testTag("splash_brand_logo")
                                )
                                Spacer(modifier = Modifier.height(22.dp))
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
                                Spacer(modifier = Modifier.height(28.dp))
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
                                    onStepArabicSize = viewModel::stepArabicFontSize,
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
                                    onStepArabicSize = viewModel::stepArabicFontSize,
                                    onSetReadingMode = viewModel::setQuranReadingMode,
                                    onJumpToPage = viewModel::openQuranPage,
                                    onClose = viewModel::closeQuranReader
                                )
                            }
                        }

                        ScreenDestination.ShajraAaliya -> {
                            ShajraAaliyaScreen(
                                document = uiState.shajraDocument,
                                onClose = viewModel::closeShajra
                            )
                        }

                        ScreenDestination.RuhaniIlaj -> {
                            RuhaniIlajScreen(
                                catalog = uiState.ruhaniCatalog,
                                profiles = uiState.profiles,
                                customAmals = uiState.customAmals,
                                isSyncingOnline = uiState.isSyncingRuhani,
                                initialQuery = uiState.ruhaniInitialQuery,
                                initialAiChatMode = uiState.ruhaniStartInAiChat,
                                aiChatState = ruhaniAiChatState,
                                onSendAiMessage = viewModel::sendRuhaniAiMessage,
                                onStopAiGeneration = viewModel::stopRuhaniAiGeneration,
                                onRetryAiMessage = viewModel::retryLastRuhaniAiMessage,
                                onClearAiChat = viewModel::clearRuhaniAiChat,
                                onSyncOnline = viewModel::syncRuhaniIlajOnline,
                                onSyncSingleItemToWaqts = viewModel::syncRuhaniItemToWaqts,
                                onAssignBatchToWaqts = viewModel::assignRuhaniBatchToWaqts,
                                onOpenQuickCounter = viewModel::openQuickRuhaniCounter,
                                onOpenQuranReference = { ref ->
                                    viewModel.openQuranSurahAyah(ref.surahId, ref.ayahStart)
                                },
                                onShowMessage = viewModel::showMessage,
                                onClose = viewModel::closeRuhaniIlaj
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
                                    onDeleteCustomAmal = viewModel::deleteCustomAmal
                                )
                            }
                        }

                        is ScreenDestination.MainTabs -> {
                            when (target.tab) {
                                MainTab.HOME -> {
                                    HomeScreen(
                                        uiState = uiState,
                                        onOpenProfile = { id -> viewModel.openProfile(id) },
                                        onOpenShajra = viewModel::openShajra,
                                        onOpenRuhaniIlaj = { viewModel.openRuhaniIlaj() },
                                        onOpenRuhaniAiChat = { viewModel.openRuhaniIlaj(startInAiChat = true) },
                                        onOpenFreeTasbih = viewModel::openFreeTasbih,
                                        onResumeQuran = viewModel::openQuranLastRead
                                    )
                                }

                                MainTab.QURAN -> {
                                    QuranHomeScreen(
                                        quran = uiState.quran,
                                        onOpenJuz = { juz, withTr -> viewModel.openQuranJuz(juz, withTr) },
                                        onOpenSurah = { surahId, withTr -> viewModel.openQuranSurah(surahId, withTr) },
                                        onOpenLastRead = viewModel::openQuranLastRead,
                                        onToggleKhatamPara = viewModel::toggleKhatamPara,
                                        onResetKhatam = viewModel::resetKhatamProgress,
                                        onSearchQuran = viewModel::searchQuran,
                                        onOpenSearchResult = viewModel::openQuranSearchResult
                                    )
                                }

                                MainTab.SEARCH_SAVED -> {
                                    SearchAndBookmarksScreen(
                                        profiles = uiState.profiles,
                                        ruhaniItems = uiState.ruhaniCatalog.items,
                                        wazifaBookmarkIds = uiState.bookmarkIds,
                                        quranBookmarks = uiState.quran.bookmarks,
                                        quranChapters = uiState.quran.chapters,
                                        onOpenAmal = { profileId, amalId ->
                                            viewModel.openProfile(profileId, highlightAmalId = amalId)
                                        },
                                        onOpenRuhaniSearch = { q -> viewModel.openRuhaniIlaj(q) },
                                        onOpenRuhaniAiChat = { q -> viewModel.openRuhaniIlaj(initialQuery = q, startInAiChat = true) },
                                        onToggleWazifaBookmark = viewModel::toggleBookmark,
                                        onOpenQuranBookmark = viewModel::openQuranBookmark,
                                        onRemoveQuranBookmark = viewModel::removeQuranBookmark
                                    )
                                }

                                MainTab.SETTINGS -> {
                                    SettingsScreen(
                                        settings = uiState.settings,
                                        profiles = uiState.profiles,
                                        customAmals = uiState.customAmals,
                                        onSetThemeMode = viewModel::setThemeMode,
                                        onSetEyeComfortMode = viewModel::setEyeComfortMode,
                                        onSetLanguage = viewModel::setLanguage,
                                        onSetShajraLanguage = viewModel::setShajraLanguage,
                                        onSetQuranLanguage = viewModel::setQuranLanguage,
                                        onSetTafsirLanguage = viewModel::setTafsirLanguage,
                                        onSetWazifaLanguage = viewModel::setWazifaLanguage,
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
                                        onSetBodySize = viewModel::setBodyFontSize,
                                        onSetArabicLineHeight = viewModel::setArabicLineHeight,
                                        onSetDefaultShowTranslation = viewModel::setDefaultShowTranslation,
                                        onSetDefaultShowVirtue = viewModel::setDefaultShowVirtue,
                                        onSetTapToTranslateQuran = viewModel::setTapToTranslateQuran,
                                        onResetLayoutSizes = viewModel::resetLayoutSizes,
                                        onSaveMultiCategoryCustomAmal = viewModel::saveMultiCategoryCustomAmal,
                                        onDeleteCustomAmal = viewModel::deleteCustomAmal,
                                        onSetHaptic = viewModel::setHapticEnabled,
                                        onSetKeepScreenAwake = viewModel::setKeepScreenAwake,
                                        onSetResetMode = viewModel::setDailyResetMode,
                                        onSetWaqtReminder = viewModel::setWaqtReminder,
                                        onResetTodayProgress = viewModel::resetTodayProgress,
                                        onExportBackup = viewModel::exportBackupToUri,
                                        onImportBackup = viewModel::importBackupFromUri,
                                        onCheckUpdates = viewModel::checkForUpdatesManually
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Liquid Glass Bottom Navigation Bar on top-level tabs
                if (destination is ScreenDestination.MainTabs) {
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
                    if (expandCounterSheet) {
                        TasbihCounterSheet(
                            amal = amal,
                            progress = uiState.progressMap[amal.id],
                            onUpdateCount = { count, target ->
                                viewModel.updateAmalCounter(amal.id, count, target)
                            },
                            onDismiss = { expandCounterSheet = false }
                        )
                    } else {
                        FloatingThumbTasbihCounter(
                            amal = amal,
                            progress = uiState.progressMap[amal.id],
                            onUpdateCount = { count, target ->
                                viewModel.updateAmalCounter(amal.id, count, target)
                            },
                            onExpandSheet = { expandCounterSheet = true },
                            onDismiss = viewModel::closeCounter,
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }
                }

                // Standalone Free Tasbih Counter Bottom Sheet
                if (uiState.showFreeTasbih) {
                    FreeTasbihSheet(
                        count = uiState.settings.freeTasbihCount,
                        target = uiState.settings.freeTasbihTarget,
                        dhikrIndex = uiState.settings.freeTasbihDhikrIndex,
                        onUpdateState = viewModel::updateFreeTasbih,
                        onDismiss = viewModel::closeFreeTasbih
                    )
                }

                // Non-Annoying Version-Aware Update Prompt (only shown when remoteVersionCode > installed versionCode)
                if (!splashHoldActive && !uiState.isLoading) {
                    uiState.visibleUpdatePrompt?.let { updateInfo ->
                        UpdateAvailableDialog(
                            updateInfo = updateInfo,
                            onDismissLater = viewModel::dismissUpdateForCurrentRemoteVersion
                        )
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (destination is ScreenDestination.MainTabs) 86.dp else 16.dp)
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
                        textAlign = TextAlign.Center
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
                            contentColor = Color.White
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
