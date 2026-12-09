package com.example.ui

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.TasbihCounterSheet
import com.example.ui.screens.FontManagerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileDetailScreen
import com.example.ui.screens.SearchBookmarksScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahFocusOverlay
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.ShajrahLiquidGlassTheme
import kotlinx.coroutines.delay

private sealed interface ScreenDestination {
    data object Loading : ScreenDestination
    data object FontManager : ScreenDestination
    data class ProfileDetail(val profileId: String) : ScreenDestination
    data class MainTabs(val tab: MainTab) : ScreenDestination
}

@Composable
fun ShajrahApp(
    viewModel: ShajrahViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var splashHoldActive by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(850L)
        splashHoldActive = false
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Keep Screen Awake while reading or using Tasbih Counter when enabled
    val view = LocalView.current
    val shouldKeepAwake = uiState.settings.keepScreenAwake ||
        uiState.focusSurahAmalId != null ||
        uiState.activeCounterAmalId != null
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
            uiState.showFontManager -> ScreenDestination.FontManager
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

                        ScreenDestination.FontManager -> {
                            FontManagerScreen(
                                settings = uiState.settings,
                                onSelectFont = viewModel::selectFont,
                                onImportCustomFont = viewModel::importCustomFont,
                                onResetFont = viewModel::resetFontToDefault,
                                onBack = viewModel::closeFontManager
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
                                        onOpenProfile = { id -> viewModel.openProfile(id) }
                                    )
                                }

                                MainTab.SEARCH_SAVED -> {
                                    SearchBookmarksScreen(
                                        uiState = uiState,
                                        onQueryChange = viewModel::updateSearchQuery,
                                        onToggleBookmarksOnly = viewModel::setShowBookmarksOnly,
                                        onToggleBookmark = viewModel::toggleBookmark,
                                        onOpenAmal = { pId, aId -> viewModel.openProfile(pId, aId) },
                                        onOpenCounter = viewModel::openCounter,
                                        onOpenFocusSurah = viewModel::openFocusSurah
                                    )
                                }

                                MainTab.SETTINGS -> {
                                    SettingsScreen(
                                        settings = uiState.settings,
                                        onSetThemeMode = viewModel::setThemeMode,
                                        onSetGlassBlur = viewModel::setLiquidGlassBlur,
                                        onSetBgAnim = viewModel::setBackgroundAnimation,
                                        onSetLanguage = viewModel::setLanguage,
                                        onSetArabicSize = viewModel::setArabicFontSize,
                                        onSetBodySize = viewModel::setBodyFontSize,
                                        onSetArabicLineHeight = viewModel::setArabicLineHeight,
                                        onSetCardDensity = viewModel::setCardDensity,
                                        onSetDefaultShowTranslation = viewModel::setDefaultShowTranslation,
                                        onSetDefaultShowVirtue = viewModel::setDefaultShowVirtue,
                                        onResetLayoutSizes = viewModel::resetLayoutSizes,
                                        onOpenFontManager = viewModel::openFontManager,
                                        onSetHaptic = viewModel::setHapticEnabled,
                                        onSetKeepScreenAwake = viewModel::setKeepScreenAwake,
                                        onSetResetMode = viewModel::setDailyResetMode,
                                        onResetTodayProgress = viewModel::resetTodayProgress,
                                        onExportBackup = viewModel::exportBackupToUri,
                                        onImportBackup = viewModel::importBackupFromUri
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

                // Smart Tasbih Counter Bottom Sheet
                uiState.activeCounterAmal?.let { amal ->
                    TasbihCounterSheet(
                        amal = amal,
                        progress = uiState.progressMap[amal.id],
                        onUpdateCount = { count, target ->
                            viewModel.updateAmalCounter(amal.id, count, target)
                        },
                        onDismiss = viewModel::closeCounter
                    )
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
