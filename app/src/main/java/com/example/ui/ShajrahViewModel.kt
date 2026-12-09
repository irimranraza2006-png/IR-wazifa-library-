package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsStore
import com.example.data.local.ShajrahDatabase
import com.example.data.model.AmalItem
import com.example.data.model.AmalProgress
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.CardDensity
import com.example.data.model.DailyResetMode
import com.example.data.model.FontSlot
import com.example.data.model.ProfileData
import com.example.data.repository.ShajrahRepository
import com.example.i18n.AppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab {
    HOME,
    SEARCH_SAVED,
    SETTINGS
}

data class SearchHit(
    val profile: ProfileData,
    val amal: AmalItem
)

data class ShajrahUiState(
    val isLoading: Boolean = true,
    val profiles: List<ProfileData> = emptyList(),
    val progressMap: Map<String, AmalProgress> = emptyMap(),
    val bookmarkIds: Set<String> = emptySet(),
    val settings: AppSettings = AppSettings(),
    val activeTab: MainTab = MainTab.HOME,
    val selectedProfileId: String? = null,
    val highlightAmalId: String? = null,
    val activeCounterAmalId: String? = null,
    val focusSurahAmalId: String? = null,
    val showFontManager: Boolean = false,
    val searchQuery: String = "",
    val showBookmarksOnly: Boolean = false
) {
    val selectedProfile: ProfileData?
        get() = profiles.firstOrNull { it.id == selectedProfileId }

    val allAmalsWithProfile: List<SearchHit>
        get() = profiles.flatMap { p -> p.allAmals.map { a -> SearchHit(p, a) } }

    val activeCounterAmal: AmalItem?
        get() = activeCounterAmalId?.let { id ->
            profiles.asSequence().flatMap { it.allAmals.asSequence() }.firstOrNull { it.id == id }
        }

    val focusSurahAmal: AmalItem?
        get() = focusSurahAmalId?.let { id ->
            profiles.asSequence().flatMap { it.allAmals.asSequence() }.firstOrNull { it.id == id }
        }

    val totalTrackableCount: Int
        get() = profiles.sumOf { it.trackableAmals.size }

    val totalCompletedCount: Int
        get() = profiles.sumOf { p ->
            p.trackableAmals.count { progressMap[it.id]?.completed == true }
        }
}

private data class NavUiState(
    val activeTab: MainTab = MainTab.HOME,
    val selectedProfileId: String? = null,
    val highlightAmalId: String? = null,
    val activeCounterAmalId: String? = null,
    val focusSurahAmalId: String? = null,
    val showFontManager: Boolean = false,
    val searchQuery: String = "",
    val showBookmarksOnly: Boolean = false
)

class ShajrahViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ShajrahRepository(
        context = application,
        dao = ShajrahDatabase.getInstance(application).shajrahDao(),
        settingsStore = SettingsStore(application)
    )

    private val navState = MutableStateFlow(NavUiState())
    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    val uiState: StateFlow<ShajrahUiState> = combine(
        repository.profilesFlow,
        repository.progressMapFlow,
        repository.bookmarkIdsFlow,
        repository.settingsFlow,
        navState
    ) { profiles, progress, bookmarks, settings, nav ->
        ShajrahUiState(
            isLoading = profiles.isEmpty(),
            profiles = profiles,
            progressMap = progress,
            bookmarkIds = bookmarks,
            settings = settings,
            activeTab = nav.activeTab,
            selectedProfileId = nav.selectedProfileId,
            highlightAmalId = nav.highlightAmalId,
            activeCounterAmalId = nav.activeCounterAmalId,
            focusSurahAmalId = nav.focusSurahAmalId,
            showFontManager = nav.showFontManager,
            searchQuery = nav.searchQuery,
            showBookmarksOnly = nav.showBookmarksOnly
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShajrahUiState()
    )

    init {
        viewModelScope.launch {
            repository.loadBuiltInProfiles()
            repository.checkAndApplyDailyAutoReset()
        }
    }

    private fun currentStrings() = AppStrings.forLanguage(uiState.value.settings.language)

    // Navigation Actions
    fun selectTab(tab: MainTab) {
        navState.value = navState.value.copy(
            activeTab = tab,
            selectedProfileId = null,
            highlightAmalId = null,
            showFontManager = false
        )
    }

    fun openProfile(profileId: String, highlightAmalId: String? = null) {
        navState.value = navState.value.copy(
            selectedProfileId = profileId,
            highlightAmalId = highlightAmalId,
            showFontManager = false
        )
    }

    fun closeProfile() {
        navState.value = navState.value.copy(
            selectedProfileId = null,
            highlightAmalId = null
        )
    }

    fun openCounter(amalId: String) {
        navState.value = navState.value.copy(activeCounterAmalId = amalId)
    }

    fun closeCounter() {
        navState.value = navState.value.copy(activeCounterAmalId = null)
    }

    fun openFocusSurah(amalId: String) {
        navState.value = navState.value.copy(focusSurahAmalId = amalId)
    }

    fun closeFocusSurah() {
        navState.value = navState.value.copy(focusSurahAmalId = null)
    }

    fun openFontManager() {
        navState.value = navState.value.copy(showFontManager = true)
    }

    fun closeFontManager() {
        navState.value = navState.value.copy(showFontManager = false)
    }

    fun updateSearchQuery(query: String) {
        navState.value = navState.value.copy(searchQuery = query)
    }

    fun setShowBookmarksOnly(onlyBookmarks: Boolean) {
        navState.value = navState.value.copy(showBookmarksOnly = onlyBookmarks)
    }

    // Amal Progress & Bookmark Actions
    fun toggleAmalCompleted(amal: AmalItem) {
        val current = uiState.value.progressMap[amal.id]
        viewModelScope.launch {
            repository.toggleCompleted(amal, current)
        }
    }

    fun updateAmalCounter(amalId: String, count: Int, target: Int, autoComplete: Boolean = true) {
        viewModelScope.launch {
            repository.updateCounter(amalId, count, target, autoComplete)
        }
    }

    fun toggleBookmark(amalId: String) {
        val isSaved = amalId in uiState.value.bookmarkIds
        viewModelScope.launch {
            repository.toggleBookmark(amalId, isSaved)
        }
    }

    fun saveCustomAmal(
        existingId: String?,
        profileId: String,
        sectionId: String,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int
    ) {
        viewModelScope.launch {
            repository.saveCustomAmal(
                existingId = existingId,
                profileId = profileId,
                sectionId = sectionId,
                title = title,
                arabic = arabic,
                translation = translation,
                virtue = virtue,
                countTarget = countTarget
            )
        }
    }

    fun deleteCustomAmal(amalId: String) {
        viewModelScope.launch {
            repository.deleteCustomAmal(amalId)
        }
    }

    // Settings Actions
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.settingsStore.updateLanguage(language) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.settingsStore.updateThemeMode(mode) }
    }

    fun toggleQuickDarkLight(currentlyDark: Boolean) {
        val next = if (currentlyDark) AppThemeMode.LIGHT else AppThemeMode.DARK
        setThemeMode(next)
    }

    fun setLiquidGlassBlur(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateLiquidGlassBlur(enabled) }
    }

    fun setBackgroundAnimation(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateBackgroundAnimation(enabled) }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.settingsStore.updateArabicFontSize(sizeSp) }
    }

    fun stepArabicFontSize(delta: Float) {
        val next = (uiState.value.settings.arabicFontSizeSp + delta).coerceIn(18f, 44f)
        setArabicFontSize(next)
    }

    fun setBodyFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.settingsStore.updateBodyFontSize(sizeSp) }
    }

    fun setArabicLineHeight(multiplier: Float) {
        viewModelScope.launch { repository.settingsStore.updateArabicLineHeight(multiplier) }
    }

    fun setCardDensity(density: CardDensity) {
        viewModelScope.launch { repository.settingsStore.updateCardDensity(density) }
    }

    fun setDefaultShowTranslation(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateDefaultShowTranslation(enabled) }
    }

    fun setDefaultShowVirtue(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateDefaultShowVirtue(enabled) }
    }

    fun resetLayoutSizes() {
        viewModelScope.launch { repository.settingsStore.resetLayoutSizes() }
    }

    fun selectFont(slot: FontSlot, key: String) {
        viewModelScope.launch { repository.settingsStore.selectFont(slot, key) }
    }

    fun resetFontToDefault(slot: FontSlot) {
        viewModelScope.launch { repository.settingsStore.resetFontToDefault(slot) }
    }

    fun importCustomFont(slot: FontSlot, uri: Uri) {
        viewModelScope.launch {
            val result = repository.settingsStore.importCustomFont(slot, uri)
            val s = currentStrings()
            if (result.isSuccess) {
                _snackbarMessages.tryEmit(s.fontImportSuccess)
            } else {
                _snackbarMessages.tryEmit(s.fontImportError)
            }
        }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateHapticEnabled(enabled) }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateKeepScreenAwake(enabled) }
    }

    fun setDailyResetMode(mode: DailyResetMode) {
        viewModelScope.launch { repository.settingsStore.updateDailyResetMode(mode) }
    }

    fun resetTodayProgress() {
        viewModelScope.launch {
            repository.resetTodayProgress()
            _snackbarMessages.tryEmit(currentStrings().progressResetDone)
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            val s = currentStrings()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = repository.exportBackupJson()
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }
            }
            _snackbarMessages.tryEmit(if (result.isSuccess) s.backupExportSuccess else s.backupError)
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val s = currentStrings()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = getApplication<Application>().contentResolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                        ?: error("Cannot read backup file")
                    repository.importBackupJson(raw).getOrThrow()
                }
            }
            _snackbarMessages.tryEmit(if (result.isSuccess) s.backupImportSuccess else s.backupError)
        }
    }
}
