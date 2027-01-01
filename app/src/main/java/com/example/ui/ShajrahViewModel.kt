package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CustomAmalEntity
import com.example.data.local.SettingsStore
import com.example.data.local.ShajrahDatabase
import com.example.data.model.AmalItem
import com.example.data.model.AmalProgress
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AzanSoundMode
import com.example.data.model.AppThemeMode
import com.example.data.model.AppUpdateInfo
import com.example.data.model.CardDensity
import com.example.data.model.DailyResetMode
import com.example.data.model.FontSlot
import com.example.data.model.ProfileData
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranJuzMeta
import com.example.data.model.QuranLastRead
import com.example.data.model.QuranParaTranslationBundle
import com.example.data.model.QuranReaderRequest
import com.example.data.model.QuranReadingMode
import com.example.data.model.QuranSearchResult
import com.example.data.model.QuranTapTranslationResult
import com.example.data.model.AiUserMemoryItem
import com.example.data.model.QuranVerse
import com.example.data.model.RuhaniAiChatUiState
import com.example.data.model.RuhaniAiResponseStyle
import com.example.data.model.RuhaniAiScope
import com.example.data.model.RuhaniChatMessage
import com.example.data.model.RuhaniChatRole
import com.example.data.model.RuhaniChatSessionSummary
import com.example.data.model.RuhaniChatSourceMode
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.ShajraDocument
import com.example.data.local.HadithBookmarkEntity
import com.example.data.local.HadithEntryEntity
import com.example.data.local.HadithReadingStateEntity
import com.example.data.local.NamazAuditLogEntity
import com.example.data.local.NamazDailyLogEntity
import com.example.data.local.NaflDailyLogEntity
import com.example.data.local.QazaTransactionEntity
import com.example.data.model.DailyNamazSummary
import com.example.data.model.HanafiPrayerSpecs
import com.example.data.model.MonthlyNamazReport
import com.example.data.model.PrayerFardStatus
import com.example.data.model.WeeklyNamazReport
import com.example.data.repository.BookChapterTranslator
import com.example.data.repository.ChapterTranslationResult
import com.example.data.repository.HadithCollectionMeta
import com.example.data.repository.HadithLibraryRepository
import com.example.data.repository.HadithPackDownloadManager
import com.example.data.repository.LeaderboardResult
import com.example.data.repository.NamazTrackingRepository
import com.example.data.repository.QuranRepository
import com.example.data.repository.RuhaniAiChatService
import com.example.data.repository.RuhaniIlajRepository
import com.example.data.repository.ShajrahRepository
import com.example.data.repository.SheetAnalyticsRepository
import com.example.ui.components.BatchOfflineDownloadState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import com.example.i18n.AppStrings
import com.example.i18n.formatDigits
import com.example.notifications.WazifaReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.model.AmalStreakCalculator
import com.example.data.model.QazaNamazCounts
import com.example.data.repository.CloudBackupCounts
import com.example.data.repository.CloudBackupMeta
import com.example.data.repository.CloudSyncRepository
import com.example.data.repository.CloudUserSummary
import com.example.data.local.NamazAhkamStore
import com.example.data.local.NaykAamalStore
import com.example.data.model.MissedReasonType
import com.example.data.model.NamazAhkamCatalog
import com.example.data.model.NaykAamalAnswer
import com.example.data.model.NaykAamalCatalog
import com.example.data.model.NaykAamalFrequency
import com.example.data.model.SistersPrivateLog
import com.example.data.model.UserGenderMode
import com.example.ui.screens.isBookAllowedForGender
import com.example.util.AmalLinkHelper
import com.example.util.DuplicateAmalMatch
import com.example.util.DailyPrayerTimes
import com.example.util.PrayerTimeCalculator
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class MainTab {
    HOME,
    LIBRARY,
    QURAN,
    HADITH,
    TOOLS,
    SETTINGS
}

enum class HomeDialogType {
    NONE,
    HIJRI_POPUP,
    URS_CALENDAR,
    FATIHA_GUIDE
}

data class CloudSyncUiState(
    val user: CloudUserSummary? = null,
    val isBusy: Boolean = false,
    val remoteMeta: CloudBackupMeta? = null
)

data class LeaderboardUiState(
    val isLoading: Boolean = false,
    val result: LeaderboardResult? = null
)

data class QuranUiState(
    val chapters: List<QuranChapter> = emptyList(),
    val juzList: List<QuranJuzMeta> = emptyList(),
    val lastRead: QuranLastRead? = null,
    val bookmarks: List<QuranBookmark> = emptyList(),
    val khatamParas: Set<Int> = emptySet(),
    val syncedTranslationParas: Set<Int> = emptySet(),
    val availableTranslationSurahs: Map<Int, IntRange> = emptyMap()
)

data class ShajrahUiState(
    val isLoading: Boolean = true,
    val profiles: List<ProfileData> = emptyList(),
    val shajraDocument: ShajraDocument? = null,
    val customAmals: List<CustomAmalEntity> = emptyList(),
    val progressMap: Map<String, AmalProgress> = emptyMap(),
    val bookmarkIds: Set<String> = emptySet(),
    val settings: AppSettings = AppSettings(),
    val quran: QuranUiState = QuranUiState(),
    val ruhaniCatalog: RuhaniIlajCatalog = RuhaniIlajCatalog(),
    val activeTab: MainTab = MainTab.HOME,
    val selectedProfileId: String? = null,
    val highlightAmalId: String? = null,
    val showShajraScreen: Boolean = false,
    val showRuhaniIlaj: Boolean = false,
    val showQiblaScreen: Boolean = false,
    val showStatsScreen: Boolean = false,
    val showGlobalSearch: Boolean = false,
    val showNaykAamalScreen: Boolean = false,
    val showNamazAhkamScreen: Boolean = false,
    val showHadithLibraryScreen: Boolean = false,
    val showUserProfileScreen: Boolean = false,
    val naykAamalInitialDateKey: String? = null,
    val naykAamalInitialWaqtKey: String? = null,
    val ruhaniInitialQuery: String = "",
    val ruhaniStartInAiChat: Boolean = false,
    val ruhaniInitialSectorKey: String? = null,
    val ruhaniInitialBookId: String? = null,
    val ruhaniInitialSerial: Int? = null,
    val isSyncingRuhani: Boolean = false,
    val showFreeTasbih: Boolean = false,
    val freeTasbihInitialId: String? = null,
    val freeTasbihInitialTarget: Int? = null,
    val activeCounterAmalId: String? = null,
    val quickCounterAmal: AmalItem? = null,
    val focusSurahAmalId: String? = null,
    val activeQuranRequest: QuranReaderRequest? = null,
    val availableUpdate: AppUpdateInfo? = null,
    val updateDismissedThisSession: Boolean = false,
    val hijriSyncRevision: Int = 0,
    val activeToolsSubView: com.example.ui.screens.IslamicToolSubView = com.example.ui.screens.IslamicToolSubView.NONE,
    val reopenHomeDialog: HomeDialogType = HomeDialogType.NONE
) {
    val selectedProfile: ProfileData?
        get() = profiles.firstOrNull { it.id == selectedProfileId }

    val activeCounterAmal: AmalItem?
        get() = activeCounterAmalId?.let { id ->
            profiles.asSequence().flatMap { it.allAmals.asSequence() }.firstOrNull { it.id == id }
                ?: quickCounterAmal?.takeIf { it.id == id }
        }

    val focusSurahAmal: AmalItem?
        get() = focusSurahAmalId?.let { id ->
            profiles.asSequence().flatMap { it.allAmals.asSequence() }.firstOrNull { it.id == id }
        }

    val visibleUpdatePrompt: AppUpdateInfo?
        get() = availableUpdate?.takeIf {
            !updateDismissedThisSession && it.latestVersionCode > settings.dismissedUpdateVersionCode
        }
}

data class OfflineStorageStats(
    val cacheSizeBytes: Long = 0L,
    val syncedCatalogSizeBytes: Long = 0L,
    val databasesSizeBytes: Long = 0L,
    val customFontsSizeBytes: Long = 0L,
    val aiAndChatSizeBytes: Long = 0L
)

private data class NavUiState(
    val activeTab: MainTab = MainTab.HOME,
    val selectedProfileId: String? = null,
    val highlightAmalId: String? = null,
    val showShajraScreen: Boolean = false,
    val showRuhaniIlaj: Boolean = false,
    val showQiblaScreen: Boolean = false,
    val showStatsScreen: Boolean = false,
    val showGlobalSearch: Boolean = false,
    val showNaykAamalScreen: Boolean = false,
    val showNamazAhkamScreen: Boolean = false,
    val showHadithLibraryScreen: Boolean = false,
    val showUserProfileScreen: Boolean = false,
    val naykAamalInitialDateKey: String? = null,
    val naykAamalInitialWaqtKey: String? = null,
    val ruhaniInitialQuery: String = "",
    val ruhaniStartInAiChat: Boolean = false,
    val ruhaniInitialSectorKey: String? = null,
    val ruhaniInitialBookId: String? = null,
    val ruhaniInitialSerial: Int? = null,
    val isSyncingRuhani: Boolean = false,
    val showFreeTasbih: Boolean = false,
    val freeTasbihInitialId: String? = null,
    val freeTasbihInitialTarget: Int? = null,
    val activeCounterAmalId: String? = null,
    val quickCounterAmal: AmalItem? = null,
    val focusSurahAmalId: String? = null,
    val activeQuranRequest: QuranReaderRequest? = null,
    val availableUpdate: AppUpdateInfo? = null,
    val updateDismissedThisSession: Boolean = false,
    val hijriSyncRevision: Int = 0,
    val activeToolsSubView: com.example.ui.screens.IslamicToolSubView = com.example.ui.screens.IslamicToolSubView.NONE,
    val reopenHomeDialog: HomeDialogType = HomeDialogType.NONE
)

class ShajrahViewModel(application: Application) : AndroidViewModel(application) {
    private val database = ShajrahDatabase.getInstance(application)
    private val settingsStore = SettingsStore(application)
    private val repository = ShajrahRepository(
        context = application,
        dao = database.shajrahDao(),
        settingsStore = settingsStore,
        namazTrackingDao = database.namazTrackingDao(),
        hadithLibraryDao = database.hadithLibraryDao(),
        tasbihDao = database.tasbihDao()
    )
    private val namazTrackingRepository = NamazTrackingRepository(
        dao = database.namazTrackingDao(),
        settingsStore = settingsStore
    )
    private val hadithLibraryRepository = HadithLibraryRepository(
        dao = database.hadithLibraryDao()
    )
    private val hadithPackDownloadManager = HadithPackDownloadManager(
        context = application,
        dao = database.hadithLibraryDao()
    )
    private val quranRepository = QuranRepository(application)
    private val ruhaniRepository = RuhaniIlajRepository(application)
    private val ruhaniAiChatService = RuhaniAiChatService(application)
    private val cloudSyncRepository = CloudSyncRepository(application)
    private val sheetAnalyticsRepository = SheetAnalyticsRepository(application)
    private val naykAamalStore by lazy { NaykAamalStore(application) }
    private val namazAhkamStore by lazy { NamazAhkamStore(application) }
    private val _leaderboardState = MutableStateFlow(LeaderboardUiState())
    val leaderboardState: StateFlow<LeaderboardUiState> = _leaderboardState.asStateFlow()
    private val _duplicateAmalAlert = MutableStateFlow<DuplicateAmalMatch?>(null)
    val duplicateAmalAlert: StateFlow<DuplicateAmalMatch?> = _duplicateAmalAlert.asStateFlow()

    private val _ruhaniAiChat = MutableStateFlow(
        RuhaniAiChatUiState(isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady())
    )
    val ruhaniAiChatState: StateFlow<RuhaniAiChatUiState> = _ruhaniAiChat.asStateFlow()
    private val scopedMessagesByKey = mutableMapOf<String, List<RuhaniChatMessage>>()
    private val _scopedAiChat = MutableStateFlow(
        RuhaniAiChatUiState(
            activeSessionId = "scoped",
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
        )
    )
    val scopedAiChatState: StateFlow<RuhaniAiChatUiState> = _scopedAiChat.asStateFlow()
    private val _cloudSyncState = MutableStateFlow(CloudSyncUiState())
    val cloudSyncState: StateFlow<CloudSyncUiState> = _cloudSyncState.asStateFlow()
    private val _batchOfflineState = MutableStateFlow(BatchOfflineDownloadState())
    val batchOfflineStateFlow: StateFlow<BatchOfflineDownloadState> = _batchOfflineState.asStateFlow()
    private var batchOfflineJob: Job? = null
    private var aiChatJob: Job? = null
    private var scopedAiChatJob: Job? = null
    private var networkCallbackRegistered = false
    private var hasSyncedLibraryOnConnect = false
    private var hasSyncedProfileOnConnect = false

    private val connectivityManager by lazy {
        getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }

    private val liveNetworkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshOnlineStatus(triggerSyncIfNeeded = true)
        }

        override fun onLost(network: Network) {
            refreshOnlineStatus(triggerSyncIfNeeded = false)
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            refreshOnlineStatus(triggerSyncIfNeeded = true)
        }
    }

    private fun refreshOnlineStatus(triggerSyncIfNeeded: Boolean) {
        val ready = ruhaniAiChatService.isOnlineAiReady()
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(isOnlineAvailable = ready)
        _scopedAiChat.value = _scopedAiChat.value.copy(isOnlineAvailable = ready)
        val batchCur = _batchOfflineState.value
        if (batchCur.isRunning && batchCur.waitingForWifi && isWifiConnected()) {
            _batchOfflineState.value = batchCur.copy(waitingForWifi = false, statusMessage = null)
        }
        if (triggerSyncIfNeeded && ready && !hasSyncedLibraryOnConnect) {
            hasSyncedLibraryOnConnect = true
            viewModelScope.launch {
                runCatching { ruhaniRepository.syncFromOnline() }
            }
        }
        if (triggerSyncIfNeeded && ready && !hasSyncedProfileOnConnect) {
            hasSyncedProfileOnConnect = true
            viewModelScope.launch {
                runCatching {
                    val current = repository.settingsFlow.first()
                    sheetAnalyticsRepository.syncReturningUserIfNeeded(current)
                }
            }
        }
    }

    private val _storageStats = MutableStateFlow(OfflineStorageStats())
    val storageStatsFlow: StateFlow<OfflineStorageStats> = _storageStats.asStateFlow()

    fun refreshStorageStats() {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val cacheSize = computeDirectorySize(context.cacheDir)
            val catalogFile = java.io.File(context.filesDir, "ruhani_ilaj_synced_v75.json.gz")
            val catalogSize = if (catalogFile.exists()) catalogFile.length() else 0L
            val dbDir = context.getDatabasePath("shajrah_db").parentFile
            val dbSize = computeDirectorySize(dbDir)
            val fontsDir = java.io.File(context.filesDir, "custom_fonts")
            val fontsSize = computeDirectorySize(fontsDir)
            val aiChatSize = listOf(
                java.io.File(context.filesDir, "ruhani_scoped_ai_chats_v1.json"),
                java.io.File(context.filesDir, "ruhani_ai_chats_v2.json"),
                java.io.File(context.filesDir, "ruhani_ai_memories_v1.json")
            ).sumOf { if (it.exists()) it.length() else 0L }
            _storageStats.value = OfflineStorageStats(
                cacheSizeBytes = cacheSize,
                syncedCatalogSizeBytes = catalogSize,
                databasesSizeBytes = dbSize,
                customFontsSizeBytes = fontsSize,
                aiAndChatSizeBytes = aiChatSize
            )
        }
    }

    private fun computeDirectorySize(dir: java.io.File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        dir.listFiles()?.forEach { file ->
            total += if (file.isDirectory) computeDirectorySize(file) else file.length()
        }
        return total
    }

    fun clearOfflineCache() {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            runCatching {
                context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            }
            refreshStorageStats()
            _snackbarMessages.tryEmit("ক্যাশ ডেটা সফলভাবে পরিষ্কার করা হয়েছে")
        }
    }

    private val navState = MutableStateFlow(NavUiState())
    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    fun dismissDuplicateAmalAlert() {
        _duplicateAmalAlert.value = null
    }

    private val _isCheckingContentUpdate = MutableStateFlow(false)
    val isCheckingContentUpdate: StateFlow<Boolean> = _isCheckingContentUpdate.asStateFlow()

    private val _contentUpdateStatus = MutableStateFlow<String?>(null)
    val contentUpdateStatus: StateFlow<String?> = _contentUpdateStatus.asStateFlow()

    private val quranMetaAndStateFlow = combine(
        quranRepository.chaptersFlow,
        quranRepository.juzMetaFlow,
        quranRepository.lastReadFlow,
        quranRepository.bookmarksFlow,
        quranRepository.khatamParasFlow
    ) { chapters, juzs, lastRead, bookmarks, khatamParas ->
        QuranUiState(
            chapters = chapters,
            juzList = juzs,
            lastRead = lastRead,
            bookmarks = bookmarks,
            khatamParas = khatamParas
        )
    }

    private val quranStateFlow = combine(
        quranMetaAndStateFlow,
        quranRepository.syncedTranslationParasFlow,
        quranRepository.availableTranslationSurahsFlow
    ) { base, syncedParas, availableSurahs ->
        base.copy(
            syncedTranslationParas = syncedParas,
            availableTranslationSurahs = availableSurahs
        )
    }

    private val coreDataFlow = combine(
        repository.profilesFlow,
        repository.customAmalsFlow,
        repository.progressMapFlow,
        repository.bookmarkIdsFlow,
        repository.settingsFlow
    ) { profiles, customs, progress, bookmarks, settings ->
        CoreBundle(profiles, customs, progress, bookmarks, settings)
    }

    val uiState: StateFlow<ShajrahUiState> = combine(
        coreDataFlow,
        quranStateFlow,
        repository.shajraFlow,
        ruhaniRepository.catalogFlow,
        navState
    ) { core, quran, shajraDoc, ruhaniCatalog, nav ->
        ShajrahUiState(
            isLoading = core.profiles.isEmpty(),
            profiles = core.profiles,
            shajraDocument = shajraDoc,
            customAmals = core.customAmals,
            progressMap = core.progressMap,
            bookmarkIds = core.bookmarkIds,
            settings = core.settings,
            quran = quran,
            ruhaniCatalog = ruhaniCatalog,
            activeTab = nav.activeTab,
            selectedProfileId = nav.selectedProfileId,
            highlightAmalId = nav.highlightAmalId,
            showShajraScreen = nav.showShajraScreen,
            showRuhaniIlaj = nav.showRuhaniIlaj,
            showQiblaScreen = nav.showQiblaScreen,
            showStatsScreen = nav.showStatsScreen,
            showGlobalSearch = nav.showGlobalSearch,
            showNaykAamalScreen = nav.showNaykAamalScreen,
            showNamazAhkamScreen = nav.showNamazAhkamScreen,
            showHadithLibraryScreen = nav.showHadithLibraryScreen,
            showUserProfileScreen = nav.showUserProfileScreen,
            naykAamalInitialDateKey = nav.naykAamalInitialDateKey,
            naykAamalInitialWaqtKey = nav.naykAamalInitialWaqtKey,
            ruhaniInitialQuery = nav.ruhaniInitialQuery,
            ruhaniStartInAiChat = nav.ruhaniStartInAiChat,
            ruhaniInitialSectorKey = nav.ruhaniInitialSectorKey,
            ruhaniInitialBookId = nav.ruhaniInitialBookId,
            ruhaniInitialSerial = nav.ruhaniInitialSerial,
            isSyncingRuhani = nav.isSyncingRuhani,
            showFreeTasbih = nav.showFreeTasbih,
            freeTasbihInitialId = nav.freeTasbihInitialId,
            freeTasbihInitialTarget = nav.freeTasbihInitialTarget,
            activeCounterAmalId = nav.activeCounterAmalId,
            quickCounterAmal = nav.quickCounterAmal,
            focusSurahAmalId = nav.focusSurahAmalId,
            activeQuranRequest = nav.activeQuranRequest,
            availableUpdate = nav.availableUpdate,
            updateDismissedThisSession = nav.updateDismissedThisSession,
            hijriSyncRevision = nav.hijriSyncRevision,
            activeToolsSubView = nav.activeToolsSubView,
            reopenHomeDialog = nav.reopenHomeDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShajrahUiState()
    )

    init {
        viewModelScope.launch {
            com.example.util.HijriDateHelper.ensureLoaded(getApplication())
            repository.loadBuiltInProfiles()
            val initialSettings = repository.settingsFlow.first()
            repository.checkAndApplyDailyAutoReset(computeCurrentFajrMinutes(initialSettings))
            WazifaReminderScheduler.syncAllReminders(getApplication(), initialSettings)
            launch {
                runCatching { sheetAnalyticsRepository.syncReturningUserIfNeeded(initialSettings) }
            }
        }
        viewModelScope.launch {
            quranRepository.initialize()
        }
        viewModelScope.launch {
            ruhaniRepository.loadCatalog()
            runCatching { hadithLibraryRepository.ensureAssetSeeded(getApplication()) }
            refreshHadithCounts()
            // Silent background sync from GitHub so newly pushed books arrive automatically when online
            runCatching { ruhaniRepository.syncFromOnline() }
        }
        // Load persisted multi-session AI chat store + user memories and pre-warm App Check token
        viewModelScope.launch {
            initializeAiChatAndMemories()
            runCatching { com.example.AppCheckDiagnostics.preflightAppCheckStatus() }
        }
        // Silent background sync of Bangladesh National Moon Sighting Committee Hijri offset
        viewModelScope.launch {
            val synced = com.example.util.HijriDateHelper.syncBangladeshMoonCalendar(getApplication())
            if (synced != null) {
                navState.value = navState.value.copy(hijriSyncRevision = navState.value.hijriSyncRevision + 1)
            }
        }
        // Silent background check for app update via GitHub Releases API (zero login, offline-safe)
        viewModelScope.launch {
            val update = quranRepository.checkForAppUpdate()
            if (update != null) {
                navState.value = navState.value.copy(availableUpdate = update)
                val lang = runCatching { repository.settingsFlow.first().language }.getOrDefault(AppLanguage.BANGLA)
                WazifaReminderScheduler.showUpdateAvailableNotification(getApplication(), update, lang)
            }
        }
        // Observe optional Firebase Google account state; zero network calls when signed out
        viewModelScope.launch {
            cloudSyncRepository.observeCurrentUser().collect { user ->
                _cloudSyncState.value = _cloudSyncState.value.copy(
                    user = user,
                    remoteMeta = if (user == null) null else _cloudSyncState.value.remoteMeta
                )
                if (user != null) {
                    cloudSyncRepository.fetchCloudBackupMeta().onSuccess { meta ->
                        _cloudSyncState.value = _cloudSyncState.value.copy(remoteMeta = meta)
                    }
                }
            }
        }
        runCatching {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager?.registerNetworkCallback(req, liveNetworkCallback)
            networkCallbackRegistered = true
        }
        refreshOnlineStatus(triggerSyncIfNeeded = false)
    }

    override fun onCleared() {
        super.onCleared()
        if (networkCallbackRegistered) {
            runCatching { connectivityManager?.unregisterNetworkCallback(liveNetworkCallback) }
            networkCallbackRegistered = false
        }
    }

    private fun currentStrings() = AppStrings.forLanguage(uiState.value.settings.language)

    private val tabBackStack = ArrayDeque<MainTab>()
    private val screenBackStack = ArrayDeque<NavUiState>()

    private fun pushBackSnapshot(reopenDialogOverride: HomeDialogType = HomeDialogType.NONE) {
        val snap = navState.value.copy(
            reopenHomeDialog = if (reopenDialogOverride != HomeDialogType.NONE) reopenDialogOverride else navState.value.reopenHomeDialog,
            activeCounterAmalId = null,
            quickCounterAmal = null,
            focusSurahAmalId = null
        )
        screenBackStack.addLast(snap)
        if (screenBackStack.size > 16) screenBackStack.removeFirst()
    }

    private fun popBackSnapshotOrNull(): NavUiState? = screenBackStack.removeLastOrNull()

    fun setToolsActiveSubView(subView: com.example.ui.screens.IslamicToolSubView) {
        if (navState.value.activeToolsSubView != subView) {
            navState.value = navState.value.copy(activeToolsSubView = subView)
        }
    }

    fun consumeReopenHomeDialog() {
        if (navState.value.reopenHomeDialog != HomeDialogType.NONE) {
            navState.value = navState.value.copy(reopenHomeDialog = HomeDialogType.NONE)
        }
    }

    // Navigation
    fun selectTab(tab: MainTab) {
        val currentTab = navState.value.activeTab
        if (tab != currentTab) {
            tabBackStack.remove(tab)
            tabBackStack.addLast(currentTab)
            if (tabBackStack.size > 10) tabBackStack.removeFirst()
        }
        screenBackStack.clear()
        navState.value = navState.value.copy(
            activeTab = tab,
            selectedProfileId = null,
            highlightAmalId = null,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            showQiblaScreen = false,
            showStatsScreen = false,
            showHadithLibraryScreen = false,
            showGlobalSearch = false,
            showNaykAamalScreen = false,
            showNamazAhkamScreen = false,
            showUserProfileScreen = false,
            activeQuranRequest = null,
            activeCounterAmalId = null,
            quickCounterAmal = null,
            reopenHomeDialog = HomeDialogType.NONE
        )
    }

    fun navigateBackFromTab(): Boolean {
        val prev = tabBackStack.removeLastOrNull() ?: return false
        navState.value = navState.value.copy(
            activeTab = prev,
            selectedProfileId = null,
            highlightAmalId = null,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            showQiblaScreen = false,
            showStatsScreen = false,
            showHadithLibraryScreen = false,
            activeQuranRequest = null,
            activeCounterAmalId = null,
            quickCounterAmal = null
        )
        return true
    }

    fun openQiblaScreen() {
        pushBackSnapshot()
        navState.value = navState.value.copy(
            showQiblaScreen = true,
            showStatsScreen = false,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            showHadithLibraryScreen = false,
            selectedProfileId = null
        )
    }

    fun closeQiblaScreen() {
        val prev = popBackSnapshotOrNull()
        navState.value = prev ?: navState.value.copy(showQiblaScreen = false)
    }

    fun openStatsScreen() {
        pushBackSnapshot()
        navState.value = navState.value.copy(
            showStatsScreen = true,
            showQiblaScreen = false,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            showHadithLibraryScreen = false,
            selectedProfileId = null
        )
    }

    fun closeStatsScreen() {
        val prev = popBackSnapshotOrNull()
        navState.value = prev ?: navState.value.copy(showStatsScreen = false)
    }

    fun openProfile(profileId: String, highlightAmalId: String? = null) {
        if (navState.value.showGlobalSearch || navState.value.showRuhaniIlaj) {
            pushBackSnapshot()
        }
        navState.value = navState.value.copy(
            activeTab = MainTab.HOME,
            selectedProfileId = profileId,
            highlightAmalId = highlightAmalId,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            showQiblaScreen = false,
            showStatsScreen = false,
            showGlobalSearch = false,
            showNaykAamalScreen = false,
            showNamazAhkamScreen = false,
            showHadithLibraryScreen = false,
            showUserProfileScreen = false,
            naykAamalInitialDateKey = null,
            naykAamalInitialWaqtKey = null,
            showFreeTasbih = false,
            activeQuranRequest = null,
            activeCounterAmalId = null,
            quickCounterAmal = null,
            focusSurahAmalId = null
        )
    }

    fun closeProfile() {
        val prev = popBackSnapshotOrNull()
        navState.value = prev ?: navState.value.copy(
            selectedProfileId = null,
            highlightAmalId = null,
            activeCounterAmalId = null,
            quickCounterAmal = null
        )
    }

    fun openShajra() {
        pushBackSnapshot()
        navState.value = navState.value.copy(
            showShajraScreen = true,
            showRuhaniIlaj = false,
            showHadithLibraryScreen = false,
            selectedProfileId = null
        )
    }

    fun closeShajra() {
        val prev = popBackSnapshotOrNull()
        navState.value = prev ?: navState.value.copy(showShajraScreen = false)
    }

    fun openRuhaniIlaj(
        initialQuery: String = "",
        startInAiChat: Boolean = false,
        fromHomeDialog: HomeDialogType = HomeDialogType.NONE
    ) {
        pushBackSnapshot(reopenDialogOverride = fromHomeDialog)
        if (startInAiChat) {
            startNewAiChatSession()
        }
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
        )
        navState.value = navState.value.copy(
            showRuhaniIlaj = true,
            ruhaniInitialQuery = initialQuery,
            ruhaniStartInAiChat = startInAiChat,
            ruhaniInitialBookId = null,
            ruhaniInitialSerial = null,
            activeQuranRequest = null,
            showShajraScreen = false,
            showHadithLibraryScreen = false,
            showGlobalSearch = false,
            selectedProfileId = null,
            activeCounterAmalId = null,
            quickCounterAmal = null,
            reopenHomeDialog = HomeDialogType.NONE
        )
        if (startInAiChat && initialQuery.isNotBlank()) {
            sendRuhaniAiMessage(initialQuery)
        }
    }

    fun closeRuhaniIlaj() {
        val prev = popBackSnapshotOrNull()
        if (prev != null) {
            navState.value = prev.copy(
                activeCounterAmalId = null,
                quickCounterAmal = null
            )
        } else {
            navState.value = navState.value.copy(
                showRuhaniIlaj = false,
                ruhaniInitialQuery = "",
                ruhaniStartInAiChat = false,
                ruhaniInitialBookId = null,
                ruhaniInitialSerial = null,
                activeCounterAmalId = null,
                quickCounterAmal = null
            )
        }
    }

    fun openRuhaniBookAt(
        collectionId: String,
        serial: Int? = null,
        fromHomeDialog: HomeDialogType = HomeDialogType.NONE
    ) {
        pushBackSnapshot(reopenDialogOverride = fromHomeDialog)
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
        )
        navState.value = navState.value.copy(
            showRuhaniIlaj = true,
            showGlobalSearch = false,
            showUserProfileScreen = false,
            showNaykAamalScreen = false,
            showNamazAhkamScreen = false,
            showHadithLibraryScreen = false,
            showQiblaScreen = false,
            showStatsScreen = false,
            showShajraScreen = false,
            selectedProfileId = null,
            activeQuranRequest = null,
            ruhaniInitialQuery = "",
            ruhaniStartInAiChat = false,
            ruhaniInitialSectorKey = null,
            ruhaniInitialBookId = collectionId,
            ruhaniInitialSerial = serial,
            reopenHomeDialog = HomeDialogType.NONE
        )
    }

    fun consumeInitialRuhaniBookTarget() {
        navState.value = navState.value.copy(
            ruhaniInitialBookId = null,
            ruhaniInitialSerial = null
        )
    }

    fun setRuhaniAiResponseStyle(style: RuhaniAiResponseStyle) {
        if (_ruhaniAiChat.value.responseStyle == style) return
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(responseStyle = style)
    }

    private data class StoredChatSession(
        val id: String,
        val title: String,
        val updatedAtMs: Long,
        val messages: List<RuhaniChatMessage>
    )

    private val aiSessionsById = linkedMapOf<String, StoredChatSession>()
    private val aiSessionTitles = mutableMapOf<String, String>()

    private fun buildAiSessionSummaries(): List<RuhaniChatSessionSummary> {
        return aiSessionsById.values
            .filter { it.messages.isNotEmpty() || it.id == _ruhaniAiChat.value.activeSessionId }
            .sortedByDescending { it.updatedAtMs }
            .map { session ->
                val firstUser = session.messages.firstOrNull { it.role == RuhaniChatRole.USER }?.text?.trim().orEmpty()
                val lastMsg = session.messages.lastOrNull { it.text.isNotBlank() }?.text?.trim().orEmpty()
                val displayTitle = session.title.ifBlank {
                    firstUser.lineSequence().firstOrNull()?.take(36)?.ifBlank { "নতুন কথোপকথন" } ?: "নতুন কথোপকথন"
                }
                RuhaniChatSessionSummary(
                    id = session.id,
                    title = displayTitle,
                    preview = lastMsg.replace('\n', ' ').take(72),
                    messageCount = session.messages.size,
                    updatedAtMs = session.updatedAtMs
                )
            }
    }

    private fun buildHijriAndRoutineContext(): Pair<String, String> {
        val currentSettings = uiState.value.settings
        val lang = currentSettings.language
        val todayCal = Calendar.getInstance()
        val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val todayHijri = com.example.util.HijriDateHelper.fromSettings(currentSettings, todayCal)
        val tomorrowHijri = com.example.util.HijriDateHelper.fromSettings(currentSettings, tomorrowCal)
        val todayNote = com.example.util.HijriDateHelper.specialIslamicDayNote(todayHijri, lang).orEmpty()
        val tomorrowNote = com.example.util.HijriDateHelper.specialIslamicDayNote(tomorrowHijri, lang).orEmpty()
        val hijriSummary = buildString {
            append("আজ: ${todayHijri.formatted(lang)}")
            if (todayNote.isNotBlank()) append(" ($todayNote)")
            append("; আগামীকাল: ${tomorrowHijri.formatted(lang)}")
            if (tomorrowNote.isNotBlank()) append(" ($tomorrowNote)")
        }

        val routineSummary = uiState.value.profiles
            .filter { it.id in listOf("fajr", "zuhr", "asr", "maghrib", "isha", "juma", "anytime") }
            .joinToString("; ") { p ->
                val doneCount = p.allAmals.count { uiState.value.progressMap[it.id]?.completed == true }
                "${p.id}=${p.allAmals.size}টি (আজ সম্পন্ন: $doneCount)"
            }
        return hijriSummary to routineSummary
    }

    fun sendRuhaniAiMessage(rawMessage: String) {
        val text = rawMessage.trim()
        if (text.isEmpty() || _ruhaniAiChat.value.isGenerating) return

        val catalog = uiState.value.ruhaniCatalog
        val currentSettings = uiState.value.settings
        val lang = currentSettings.language
        val priorHistory = _ruhaniAiChat.value.messages
        val historyForAi = if (currentSettings.aiAllowHistoryContext) priorHistory else emptyList()
        val currentStyle = _ruhaniAiChat.value.responseStyle
        val currentMemories = if (currentSettings.aiIncludeProfileMemory) _ruhaniAiChat.value.userMemories else emptyList()
        val onlineNow = currentSettings.aiCloudEnabled && ruhaniAiChatService.isOnlineAiReady()
        val activeSid = _ruhaniAiChat.value.activeSessionId
        val (hijriSummary, routineSummary) = if (currentSettings.aiIncludeProfileMemory) {
            buildHijriAndRoutineContext()
        } else {
            "" to ""
        }

        val userMsg = RuhaniChatMessage(
            id = "u_${UUID.randomUUID()}",
            role = RuhaniChatRole.USER,
            text = text
        )
        val assistantId = "a_${UUID.randomUUID()}"
        val assistantPlaceholder = RuhaniChatMessage(
            id = assistantId,
            role = RuhaniChatRole.ASSISTANT,
            text = "",
            isStreaming = true,
            sourceMode = if (onlineNow) RuhaniChatSourceMode.ONLINE_AI else RuhaniChatSourceMode.OFFLINE_LIBRARY
        )

        val updatedMessages = priorHistory + userMsg + assistantPlaceholder
        syncActiveSessionInMemory(activeSid, updatedMessages)
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            messages = updatedMessages,
            sessions = buildAiSessionSummaries(),
            isGenerating = true,
            isOnlineAvailable = onlineNow
        )

        val currentGender = uiState.value.settings.userGenderMode
        val genderCatalog = if (currentGender == UserGenderMode.FEMALE) {
            catalog
        } else {
            val allowedCols = catalog.collections.filter { isBookAllowedForGender(it, currentGender) }
            val allowedIds = allowedCols.map { it.id }.toSet()
            val allowedItems = catalog.items.filter { it.collectionId in allowedIds }
            val estimatedTotal = if (catalog.totalItemCount > 0) {
                catalog.totalItemCount
            } else {
                allowedCols.sumOf { it.count }.coerceAtLeast(allowedItems.size)
            }
            catalog.copy(collections = allowedCols, items = allowedItems, totalItemCount = estimatedTotal)
        }
        val localExtractedMemories = if (currentSettings.aiIncludeProfileMemory) {
            RuhaniAiChatService.extractLocalMemories(text, lang)
        } else {
            emptyList()
        }
        if (localExtractedMemories.isNotEmpty()) {
            mergeDiscoveredMemories(localExtractedMemories)
        }

        aiChatJob?.cancel()
        aiChatJob = viewModelScope.launch {
            if (!onlineNow) {
                val crossBookRef = withContext(Dispatchers.IO) {
                    buildCrossBookReferenceBlock(text, currentGender)
                }
                val offlineReply = withContext(Dispatchers.IO) {
                    ruhaniAiChatService.buildOfflineConversationalReply(
                        userMessage = text,
                        catalog = genderCatalog,
                        appLanguage = lang,
                        extraOfflineSnippet = crossBookRef,
                        strictSourceLock = currentSettings.aiStrictSourceLock,
                        candidateSearcher = { q, extras ->
                            filterAiCandidatesForGender(ruhaniRepository.searchItemsForAi(q, extras), catalog, currentGender)
                        }
                    )
                }
                updateAssistantMessage(assistantId) { msg ->
                    msg.copy(
                        text = offlineReply.text,
                        recommendedItemIds = offlineReply.recommendedIds,
                        recommendedWaqts = offlineReply.recommendedWaqts,
                        followUpSuggestions = offlineReply.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.OFFLINE_LIBRARY,
                        errorDetail = null
                    )
                }
                _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
                    isGenerating = false,
                    sessions = buildAiSessionSummaries()
                )
                persistAiChatSessions()
                return@launch
            }

            val crossBookRefDeferred = async(Dispatchers.IO) {
                buildCrossBookReferenceBlock(text, currentGender)
            }

            try {
                val genderHint = when (currentGender) {
                    UserGenderMode.FEMALE -> "ইসলামী বোন (মহিলা)"
                    UserGenderMode.MALE -> "ইসলামী ভাই (পুরুষ)"
                }
                val finalUpdate = ruhaniAiChatService.streamOnlineReply(
                    userMessage = text,
                    conversationHistory = historyForAi,
                    catalog = genderCatalog,
                    appLanguage = lang,
                    responseStyle = currentStyle,
                    userMemories = currentMemories,
                    hijriContextSummary = hijriSummary,
                    routineSummary = routineSummary,
                    userGenderHint = genderHint,
                    extraReferenceLoader = { crossBookRefDeferred.await() },
                    strictSourceLock = currentSettings.aiStrictSourceLock,
                    candidateSearcher = { q, extras ->
                        filterAiCandidatesForGender(ruhaniRepository.searchItemsForAi(q, extras), catalog, currentGender)
                    },
                    onPartialUpdate = { partial ->
                        updateAssistantMessage(assistantId) { msg ->
                            msg.copy(
                                text = partial.visibleText,
                                recommendedItemIds = partial.recommendedIds,
                                recommendedWaqts = partial.recommendedWaqts,
                                followUpSuggestions = partial.followUpSuggestions,
                                isStreaming = true,
                                sourceMode = RuhaniChatSourceMode.ONLINE_AI
                            )
                        }
                    }
                )
                updateAssistantMessage(assistantId) { msg ->
                    msg.copy(
                        text = finalUpdate.visibleText,
                        recommendedItemIds = finalUpdate.recommendedIds,
                        recommendedWaqts = finalUpdate.recommendedWaqts,
                        followUpSuggestions = finalUpdate.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.ONLINE_AI,
                        errorDetail = null
                    )
                }
                if (finalUpdate.newMemories.isNotEmpty()) {
                    mergeDiscoveredMemories(finalUpdate.newMemories)
                }
            } catch (ce: CancellationException) {
                updateAssistantMessage(assistantId) { msg ->
                    msg.copy(isStreaming = false)
                }
                throw ce
            } catch (e: Exception) {
                val crossBookRef = runCatching { crossBookRefDeferred.await() }.getOrDefault("")
                val offlineBackup = withContext(Dispatchers.IO) {
                    ruhaniAiChatService.buildOfflineConversationalReply(
                        userMessage = text,
                        catalog = genderCatalog,
                        appLanguage = lang,
                        extraOfflineSnippet = crossBookRef,
                        strictSourceLock = currentSettings.aiStrictSourceLock,
                        candidateSearcher = { q, extras ->
                            filterAiCandidatesForGender(ruhaniRepository.searchItemsForAi(q, extras), catalog, currentGender)
                        }
                    )
                }
                val errMsg = e.localizedMessage?.take(440) ?: e.javaClass.simpleName
                updateAssistantMessage(assistantId) { msg ->
                    msg.copy(
                        text = if (msg.text.isNotBlank()) msg.text else offlineBackup.text,
                        recommendedItemIds = if (msg.recommendedItemIds.isNotEmpty()) msg.recommendedItemIds else offlineBackup.recommendedIds,
                        recommendedWaqts = if (msg.recommendedWaqts.isNotEmpty()) msg.recommendedWaqts else offlineBackup.recommendedWaqts,
                        followUpSuggestions = if (msg.followUpSuggestions.isNotEmpty()) msg.followUpSuggestions else offlineBackup.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.ERROR_WITH_FALLBACK,
                        errorDetail = errMsg
                    )
                }
            } finally {
                syncActiveSessionInMemory(activeSid, _ruhaniAiChat.value.messages)
                _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
                    isGenerating = false,
                    sessions = buildAiSessionSummaries(),
                    isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
                )
                persistAiChatSessions()
            }
        }
    }

    fun sendRuhaniAiImageMessage(imageUri: Uri, userNote: String) {
        if (_ruhaniAiChat.value.isGenerating) return
        val catalog = uiState.value.ruhaniCatalog
        val currentSettings = uiState.value.settings
        val lang = currentSettings.language
        if (!currentSettings.aiCloudEnabled) {
            _snackbarMessages.tryEmit(
                when (lang) {
                    AppLanguage.BANGLA -> "প্রাইভেসি ড্যাশবোর্ডে অনলাইন ক্লাউড এআই বন্ধ আছে — ছবি বিশ্লেষণের জন্য এটি চালু করুন।"
                    AppLanguage.URDU -> "پرائیویسی ڈیش بورڈ میں آن لائن کلاؤڈ اے آئی بند ہے — تصویر کے لیے اسے فعال کریں۔"
                    AppLanguage.ENGLISH -> "Cloud AI is turned off in Privacy Dashboard. Enable it to analyze photos."
                }
            )
            return
        }
        val currentMemories = if (currentSettings.aiIncludeProfileMemory) _ruhaniAiChat.value.userMemories else emptyList()
        val activeSid = _ruhaniAiChat.value.activeSessionId
        val userLabel = if (userNote.isNotBlank()) {
            "[ছবি সংযুক্ত] $userNote"
        } else {
            when (lang) {
                AppLanguage.BANGLA -> "[ছবি সংযুক্ত] এই ছবির আরবি দোয়া/পৃষ্ঠাটি পড়ে বিশুদ্ধ আরবি লেখা, অর্থ ও আমল বলে দিন।"
                AppLanguage.URDU -> "[تصویر منسلک] اس تصویر کی عربی دعا/صفحہ پڑھ کر ترجمہ اور عمل بتائیں۔"
                AppLanguage.ENGLISH -> "[Photo attached] Read this Arabic dua/page and explain its meaning & usage."
            }
        }
        val userMsg = RuhaniChatMessage(
            id = "u_${UUID.randomUUID().toString().take(8)}",
            role = RuhaniChatRole.USER,
            text = userLabel
        )
        val assistantId = "a_${UUID.randomUUID().toString().take(8)}"
        val placeholder = RuhaniChatMessage(
            id = assistantId,
            role = RuhaniChatRole.ASSISTANT,
            text = "",
            isStreaming = true,
            sourceMode = RuhaniChatSourceMode.ONLINE_AI
        )
        val updatedMessages = _ruhaniAiChat.value.messages + userMsg + placeholder
        syncActiveSessionInMemory(activeSid, updatedMessages)
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            messages = updatedMessages,
            sessions = buildAiSessionSummaries(),
            isGenerating = true,
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
        )

        aiChatJob?.cancel()
        aiChatJob = viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeScaledBitmap(imageUri, maxDim = 1024)
                } ?: error("ছবিটি পড়া যায়নি, অনুগ্রহ করে অন্য একটি স্পষ্ট ছবি বাছাই করুন।")

                val result = ruhaniAiChatService.streamOnlineImageReply(
                    bitmap = bitmap,
                    userNote = userNote,
                    catalog = catalog,
                    appLanguage = lang,
                    responseStyle = _ruhaniAiChat.value.responseStyle,
                    userMemories = currentMemories,
                    onPartialUpdate = { partial ->
                        updateAssistantMessage(assistantId) { msg ->
                            msg.copy(
                                text = partial.visibleText,
                                recommendedItemIds = partial.recommendedIds,
                                recommendedWaqts = partial.recommendedWaqts,
                                followUpSuggestions = partial.followUpSuggestions,
                                isStreaming = true
                            )
                        }
                    }
                )
                updateAssistantMessage(assistantId) { msg ->
                    msg.copy(
                        text = result.visibleText,
                        recommendedItemIds = result.recommendedIds,
                        recommendedWaqts = result.recommendedWaqts,
                        followUpSuggestions = result.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.ONLINE_AI
                    )
                }
                if (result.newMemories.isNotEmpty()) {
                    mergeDiscoveredMemories(result.newMemories)
                }
            } catch (ce: CancellationException) {
                updateAssistantMessage(assistantId) { msg -> msg.copy(isStreaming = false) }
                throw ce
            } catch (e: Exception) {
                val errMsg = e.localizedMessage?.take(440) ?: e.javaClass.simpleName
                updateAssistantMessage(assistantId) { msg ->
                    msg.copy(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "ছবি বিশ্লেষণের জন্য অনলাইন এআই সংযোগ প্রয়োজন। ইন্টারনেট চালু করে পুনরায় চেষ্টা করুন।"
                            AppLanguage.URDU -> "تصویر پڑھنے کے لیے انٹرنیٹ اور آن لائن AI درکار ہے۔"
                            AppLanguage.ENGLISH -> "Online AI connection is required to analyze images. Please check internet and retry."
                        },
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.ERROR_WITH_FALLBACK,
                        errorDetail = errMsg
                    )
                }
            } finally {
                syncActiveSessionInMemory(activeSid, _ruhaniAiChat.value.messages)
                _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
                    isGenerating = false,
                    sessions = buildAiSessionSummaries(),
                    isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
                )
                persistAiChatSessions()
            }
        }
    }

    private fun decodeScaledBitmap(uri: Uri, maxDim: Int): Bitmap? {
        val resolver = getApplication<Application>().contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val w = bounds.outWidth
        val h = bounds.outHeight
        if (w <= 0 || h <= 0) return null
        var sample = 1
        while (w / sample > maxDim * 2 || h / sample > maxDim * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
        val maxSide = maxOf(raw.width, raw.height)
        return if (maxSide > maxDim) {
            val scale = maxDim.toFloat() / maxSide.toFloat()
            Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt().coerceAtLeast(1), (raw.height * scale).toInt().coerceAtLeast(1), true)
        } else {
            raw
        }
    }

    fun stopRuhaniAiGeneration() {
        aiChatJob?.cancel()
        aiChatJob = null
        val updated = _ruhaniAiChat.value.messages.map {
            if (it.isStreaming) it.copy(isStreaming = false) else it
        }
        syncActiveSessionInMemory(_ruhaniAiChat.value.activeSessionId, updated)
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            messages = updated,
            sessions = buildAiSessionSummaries(),
            isGenerating = false
        )
        viewModelScope.launch { persistAiChatSessions() }
    }

    fun openScopedAiChat(scope: RuhaniAiScope) {
        scopedAiChatJob?.cancel()
        scopedAiChatJob = null
        val saved = scopedMessagesByKey[scope.key].orEmpty().map {
            if (it.isStreaming) it.copy(isStreaming = false) else it
        }
        scopedMessagesByKey[scope.key] = saved
        _scopedAiChat.value = RuhaniAiChatUiState(
            activeSessionId = scope.key,
            messages = saved,
            userMemories = _ruhaniAiChat.value.userMemories,
            isGenerating = false,
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady(),
            responseStyle = _ruhaniAiChat.value.responseStyle
        )
    }

    fun setScopedAiResponseStyle(style: RuhaniAiResponseStyle) {
        _scopedAiChat.value = _scopedAiChat.value.copy(responseStyle = style)
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(responseStyle = style)
    }

    private fun updateScopedAssistantMessage(
        scopeKey: String,
        messageId: String,
        transform: (RuhaniChatMessage) -> RuhaniChatMessage
    ) {
        val current = scopedMessagesByKey[scopeKey].orEmpty()
        val updated = current.map { msg -> if (msg.id == messageId) transform(msg) else msg }
        scopedMessagesByKey[scopeKey] = updated
        if (_scopedAiChat.value.activeSessionId == scopeKey) {
            _scopedAiChat.value = _scopedAiChat.value.copy(messages = updated)
        }
    }

    private suspend fun searchScopedItems(
        scope: RuhaniAiScope,
        query: String,
        extraTerms: List<String>
    ): List<RuhaniIlajItem> {
        val currentGender = uiState.value.settings.userGenderMode
        val catalog = uiState.value.ruhaniCatalog
        val allowed = scope.allowedCollectionIds
        if (allowed.isEmpty()) {
            return filterAiCandidatesForGender(ruhaniRepository.searchItemsForAi(query, extraTerms), catalog, currentGender)
        }
        val pool = LinkedHashMap<String, RuhaniIlajItem>()
        val activeId = scope.activeItemId?.takeIf { it.isNotBlank() }

        if (allowed.size == 1) {
            val onlyBookId = allowed.first()
            val allBookItems = ruhaniRepository.getItemsForBook(onlyBookId)
            // Always prioritize the chapter currently open in the reader so in-chapter questions see its full content
            if (activeId != null) {
                allBookItems.firstOrNull { it.id == activeId }?.let { pool[it.id] = it }
            }
            val normTerms = (listOf(query) + extraTerms)
                .flatMap { com.example.data.repository.FuzzySearchEngine.expandQueryTokens(it) }
                .filter { it.length >= 2 }
                .distinct()
            val scoredBookItems = if (normTerms.isEmpty()) {
                allBookItems.map { it to 1 }
            } else {
                allBookItems.mapNotNull { item ->
                    val fuzzy = com.example.data.repository.FuzzySearchEngine.scoreCandidate(
                        rawQuery = query,
                        title = item.title,
                        body = item.body,
                        arabic = item.arabic,
                        source = item.source,
                        keywords = item.keywords
                    )
                    val normHay = com.example.data.repository.FuzzySearchEngine.normalizeForFuzzy(
                        "${item.title} ${item.keywords.joinToString(" ")} ${item.body.take(12_000)}"
                    )
                    val extraHits = normTerms.count { normHay.contains(it) }
                    val total = fuzzy + extraHits * 4
                    if (total > 0) item to total else null
                }.sortedByDescending { it.second }
            }
            scoredBookItems.forEach { (item, _) ->
                if (pool.size < 65) pool.putIfAbsent(item.id, item)
            }
            // If this single book still has few direct hits, include table-of-contents / early chapters
            if (pool.size < 16) {
                allBookItems.take(20).forEach { pool.putIfAbsent(it.id, it) }
            }
            // Also supplement with top direct library matches only when the active book has weak coverage (e.g., asking 27th Rajab prayer rules inside Faizan-e-Meraj)
            val bestScore = scoredBookItems.firstOrNull()?.second ?: 0
            val needsCrossBook = bestScore < 42 || scoredBookItems.size < 2
            if (needsCrossBook) {
                val crossHits = runCatching {
                    filterAiCandidatesForGender(
                        ruhaniRepository.searchItemsForAi(query, extraTerms, limit = 12),
                        catalog,
                        currentGender
                    )
                }.getOrDefault(emptyList())
                crossHits.take(10).forEach { hit ->
                    if (pool.size < 80) pool.putIfAbsent(hit.id, hit)
                }
            }
            return pool.values.take(80)
        }

        // Multi-book scope (e.g., a specific Hijri month): search directly inside all allowed books with variant expansion
        if (activeId != null) {
            runCatching { ruhaniRepository.getItemsByIds(listOf(activeId)) }
                .getOrDefault(emptyList())
                .forEach { pool[it.id] = it }
        }
        ruhaniRepository.searchItemsInCollections(
            collectionIds = allowed,
            rawQuery = query,
            extraTerms = extraTerms,
            limit = 90
        ).forEach { pool.putIfAbsent(it.id, it) }
        return pool.values.take(90)
    }

    fun sendScopedAiMessage(rawMessage: String, scope: RuhaniAiScope) {
        val text = rawMessage.trim()
        if (text.isEmpty() || _scopedAiChat.value.isGenerating) return

        val catalog = uiState.value.ruhaniCatalog
        val currentSettings = uiState.value.settings
        val lang = currentSettings.language
        val priorHistory = scopedMessagesByKey[scope.key].orEmpty()
        val currentStyle = _scopedAiChat.value.responseStyle
        val onlineNow = currentSettings.aiCloudEnabled && ruhaniAiChatService.isOnlineAiReady()

        val userMsg = RuhaniChatMessage(
            id = "su_${UUID.randomUUID()}",
            role = RuhaniChatRole.USER,
            text = text
        )
        val assistantId = "sa_${UUID.randomUUID()}"
        val placeholder = RuhaniChatMessage(
            id = assistantId,
            role = RuhaniChatRole.ASSISTANT,
            text = "",
            isStreaming = true,
            sourceMode = if (onlineNow) RuhaniChatSourceMode.ONLINE_AI else RuhaniChatSourceMode.OFFLINE_LIBRARY
        )
        val updatedMessages = priorHistory + userMsg + placeholder
        scopedMessagesByKey[scope.key] = updatedMessages
        _scopedAiChat.value = _scopedAiChat.value.copy(
            activeSessionId = scope.key,
            messages = updatedMessages,
            isGenerating = true,
            isOnlineAvailable = onlineNow
        )

        scopedAiChatJob?.cancel()
        scopedAiChatJob = viewModelScope.launch {
            if (!onlineNow) {
                val supportingScriptureRef = withContext(Dispatchers.IO) {
                    buildSupportingQuranHadithBlock(text)
                }
                val offlineReply = withContext(Dispatchers.IO) {
                    ruhaniAiChatService.buildOfflineConversationalReply(
                        userMessage = text,
                        catalog = catalog,
                        appLanguage = lang,
                        scopeTitle = scope.title,
                        isStrictlyScoped = true,
                        extraOfflineSnippet = supportingScriptureRef,
                        strictSourceLock = currentSettings.aiStrictSourceLock,
                        candidateSearcher = { q, extras -> searchScopedItems(scope, q, extras) }
                    )
                }
                updateScopedAssistantMessage(scope.key, assistantId) { msg ->
                    msg.copy(
                        text = offlineReply.text,
                        recommendedItemIds = offlineReply.recommendedIds,
                        recommendedWaqts = offlineReply.recommendedWaqts,
                        followUpSuggestions = offlineReply.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.OFFLINE_LIBRARY,
                        errorDetail = null
                    )
                }
                if (_scopedAiChat.value.activeSessionId == scope.key) {
                    _scopedAiChat.value = _scopedAiChat.value.copy(isGenerating = false)
                }
                persistScopedAiChats()
                return@launch
            }

            val supportingRefDeferred = async(Dispatchers.IO) {
                buildSupportingQuranHadithBlock(text)
            }
            try {
                val finalUpdate = ruhaniAiChatService.streamOnlineReply(
                    userMessage = text,
                    conversationHistory = priorHistory,
                    catalog = catalog,
                    appLanguage = lang,
                    responseStyle = currentStyle,
                    userMemories = emptyList(),
                    scopeTitle = scope.title,
                    scopeBookCount = scope.allowedCollectionIds.size.coerceAtLeast(1),
                    scopeContextHint = scope.contextHint,
                    isStrictlyScoped = true,
                    extraReferenceLoader = { supportingRefDeferred.await() },
                    strictSourceLock = currentSettings.aiStrictSourceLock,
                    candidateSearcher = { q, extras -> searchScopedItems(scope, q, extras) },
                    onPartialUpdate = { partial ->
                        updateScopedAssistantMessage(scope.key, assistantId) { msg ->
                            msg.copy(
                                text = partial.visibleText,
                                recommendedItemIds = partial.recommendedIds,
                                recommendedWaqts = partial.recommendedWaqts,
                                followUpSuggestions = partial.followUpSuggestions,
                                isStreaming = true,
                                sourceMode = RuhaniChatSourceMode.ONLINE_AI
                            )
                        }
                    }
                )
                updateScopedAssistantMessage(scope.key, assistantId) { msg ->
                    msg.copy(
                        text = finalUpdate.visibleText,
                        recommendedItemIds = finalUpdate.recommendedIds,
                        recommendedWaqts = finalUpdate.recommendedWaqts,
                        followUpSuggestions = finalUpdate.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.ONLINE_AI,
                        errorDetail = null
                    )
                }
            } catch (ce: CancellationException) {
                updateScopedAssistantMessage(scope.key, assistantId) { it.copy(isStreaming = false) }
                throw ce
            } catch (e: Exception) {
                val supportingScriptureRef = runCatching { supportingRefDeferred.await() }.getOrDefault("")
                val offlineBackup = withContext(Dispatchers.IO) {
                    ruhaniAiChatService.buildOfflineConversationalReply(
                        userMessage = text,
                        catalog = catalog,
                        appLanguage = lang,
                        scopeTitle = scope.title,
                        isStrictlyScoped = true,
                        extraOfflineSnippet = supportingScriptureRef,
                        strictSourceLock = currentSettings.aiStrictSourceLock,
                        candidateSearcher = { q, extras -> searchScopedItems(scope, q, extras) }
                    )
                }
                val errMsg = e.localizedMessage?.take(440) ?: e.javaClass.simpleName
                updateScopedAssistantMessage(scope.key, assistantId) { msg ->
                    msg.copy(
                        text = if (msg.text.isNotBlank()) msg.text else offlineBackup.text,
                        recommendedItemIds = if (msg.recommendedItemIds.isNotEmpty()) msg.recommendedItemIds else offlineBackup.recommendedIds,
                        recommendedWaqts = if (msg.recommendedWaqts.isNotEmpty()) msg.recommendedWaqts else offlineBackup.recommendedWaqts,
                        followUpSuggestions = if (msg.followUpSuggestions.isNotEmpty()) msg.followUpSuggestions else offlineBackup.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.ERROR_WITH_FALLBACK,
                        errorDetail = errMsg
                    )
                }
            } finally {
                if (_scopedAiChat.value.activeSessionId == scope.key) {
                    _scopedAiChat.value = _scopedAiChat.value.copy(
                        isGenerating = false,
                        isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
                    )
                }
                persistScopedAiChats()
            }
        }
    }

    fun stopScopedAiGeneration(scopeKey: String) {
        scopedAiChatJob?.cancel()
        scopedAiChatJob = null
        val updated = scopedMessagesByKey[scopeKey].orEmpty().map {
            if (it.isStreaming) it.copy(isStreaming = false) else it
        }
        scopedMessagesByKey[scopeKey] = updated
        if (_scopedAiChat.value.activeSessionId == scopeKey) {
            _scopedAiChat.value = _scopedAiChat.value.copy(messages = updated, isGenerating = false)
        }
        viewModelScope.launch { persistScopedAiChats() }
    }

    fun retryLastScopedAiMessage(scope: RuhaniAiScope) {
        val lastUser = scopedMessagesByKey[scope.key].orEmpty().lastOrNull { it.role == RuhaniChatRole.USER }?.text ?: return
        val current = scopedMessagesByKey[scope.key].orEmpty().toMutableList()
        while (current.isNotEmpty() && current.last().role == RuhaniChatRole.ASSISTANT) {
            current.removeAt(current.lastIndex)
        }
        if (current.isNotEmpty() && current.last().role == RuhaniChatRole.USER) {
            current.removeAt(current.lastIndex)
        }
        scopedMessagesByKey[scope.key] = current
        _scopedAiChat.value = _scopedAiChat.value.copy(messages = current, isGenerating = false)
        sendScopedAiMessage(lastUser, scope)
    }

    fun clearScopedAiChat(scopeKey: String) {
        scopedAiChatJob?.cancel()
        scopedAiChatJob = null
        scopedMessagesByKey.remove(scopeKey)
        if (_scopedAiChat.value.activeSessionId == scopeKey) {
            _scopedAiChat.value = _scopedAiChat.value.copy(messages = emptyList(), isGenerating = false)
        }
        viewModelScope.launch { persistScopedAiChats() }
    }

    fun clearRuhaniAiChat() {
        startNewAiChatSession()
    }

    fun startNewAiChatSession() {
        aiChatJob?.cancel()
        aiChatJob = null
        val currentSid = _ruhaniAiChat.value.activeSessionId
        syncActiveSessionInMemory(currentSid, _ruhaniAiChat.value.messages)

        // Reuse an empty active session if already empty
        if (_ruhaniAiChat.value.messages.isEmpty()) return

        // Remove any other stale 0-message sessions so history stays clean
        val emptyKeys = aiSessionsById.filterValues { it.messages.isEmpty() }.keys.toList()
        emptyKeys.forEach { k ->
            aiSessionsById.remove(k)
            aiSessionTitles.remove(k)
        }

        val newId = "chat_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
        val emptySession = StoredChatSession(
            id = newId,
            title = "",
            updatedAtMs = System.currentTimeMillis(),
            messages = emptyList()
        )
        aiSessionsById[newId] = emptySession
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            activeSessionId = newId,
            messages = emptyList(),
            sessions = buildAiSessionSummaries(),
            isGenerating = false,
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
        )
        viewModelScope.launch { persistAiChatSessions() }
    }

    fun switchAiChatSession(sessionId: String) {
        if (sessionId == _ruhaniAiChat.value.activeSessionId) return
        aiChatJob?.cancel()
        aiChatJob = null
        syncActiveSessionInMemory(_ruhaniAiChat.value.activeSessionId, _ruhaniAiChat.value.messages)
        val target = aiSessionsById[sessionId] ?: return
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            activeSessionId = target.id,
            messages = target.messages,
            sessions = buildAiSessionSummaries(),
            isGenerating = false,
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
        )
        viewModelScope.launch { persistAiChatSessions() }
    }

    fun renameAiChatSession(sessionId: String, newTitle: String) {
        val clean = newTitle.trim().take(48)
        if (clean.isEmpty()) return
        val existing = aiSessionsById[sessionId] ?: return
        aiSessionTitles[sessionId] = clean
        aiSessionsById[sessionId] = existing.copy(title = clean)
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(sessions = buildAiSessionSummaries())
        viewModelScope.launch { persistAiChatSessions() }
    }

    fun deleteAiChatSession(sessionId: String) {
        if (sessionId == _ruhaniAiChat.value.activeSessionId) {
            aiChatJob?.cancel()
            aiChatJob = null
        }
        aiSessionsById.remove(sessionId)
        aiSessionTitles.remove(sessionId)
        if (aiSessionsById.isEmpty()) {
            val freshId = "chat_${System.currentTimeMillis()}"
            aiSessionsById[freshId] = StoredChatSession(freshId, "", System.currentTimeMillis(), emptyList())
        }
        val nextActive = if (sessionId == _ruhaniAiChat.value.activeSessionId) {
            aiSessionsById.values.sortedByDescending { it.updatedAtMs }.first()
        } else {
            aiSessionsById[_ruhaniAiChat.value.activeSessionId] ?: aiSessionsById.values.first()
        }
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            activeSessionId = nextActive.id,
            messages = nextActive.messages,
            sessions = buildAiSessionSummaries(),
            isGenerating = false
        )
        viewModelScope.launch { persistAiChatSessions() }
    }

    fun addAiUserMemory(rawFact: String) {
        val fact = rawFact.trim().take(120)
        if (fact.length < 3) return
        val existing = _ruhaniAiChat.value.userMemories
        if (existing.any { it.fact.equals(fact, ignoreCase = true) }) return
        val updated = (listOf(AiUserMemoryItem(id = "mem_${UUID.randomUUID().toString().take(8)}", fact = fact)) + existing).take(30)
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(userMemories = updated)
        viewModelScope.launch { persistAiMemories(updated) }
        _snackbarMessages.tryEmit("মেমোরিতে সংরক্ষিত হয়েছে")
    }

    fun deleteAiUserMemory(memoryId: String) {
        val updated = _ruhaniAiChat.value.userMemories.filterNot { it.id == memoryId }
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(userMemories = updated)
        viewModelScope.launch { persistAiMemories(updated) }
    }

    fun clearAiUserMemories() {
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(userMemories = emptyList())
        viewModelScope.launch { persistAiMemories(emptyList()) }
    }

    private fun mergeDiscoveredMemories(facts: List<String>) {
        var current = _ruhaniAiChat.value.userMemories
        var changed = false
        facts.forEach { raw ->
            val clean = raw.trim().take(110)
            if (clean.length >= 4 && current.none { it.fact.equals(clean, ignoreCase = true) }) {
                current = (listOf(AiUserMemoryItem(id = "mem_${UUID.randomUUID().toString().take(8)}", fact = clean)) + current).take(30)
                changed = true
            }
        }
        if (changed) {
            _ruhaniAiChat.value = _ruhaniAiChat.value.copy(userMemories = current)
            viewModelScope.launch { persistAiMemories(current) }
        }
    }

    private fun syncActiveSessionInMemory(sessionId: String, messages: List<RuhaniChatMessage>) {
        val existing = aiSessionsById[sessionId]
        val customTitle = aiSessionTitles[sessionId] ?: existing?.title.orEmpty()
        val lastTs = messages.lastOrNull()?.timestampMs ?: existing?.updatedAtMs ?: System.currentTimeMillis()
        aiSessionsById[sessionId] = StoredChatSession(
            id = sessionId,
            title = customTitle,
            updatedAtMs = lastTs,
            messages = messages
        )
    }

    private suspend fun initializeAiChatAndMemories() {
        val (loadedSessions, _) = loadPersistedAiSessions()
        val loadedMemories = loadPersistedAiMemories()
        val loadedScoped = loadPersistedScopedAiChats()
        scopedMessagesByKey.clear()
        scopedMessagesByKey.putAll(loadedScoped)
        aiSessionsById.clear()
        loadedSessions.filter { it.messages.isNotEmpty() }.forEach { s ->
            aiSessionsById[s.id] = s
            if (s.title.isNotBlank()) aiSessionTitles[s.id] = s.title
        }
        // Always boot with a fresh blank session active while keeping all prior non-empty chats in History
        val freshId = "chat_${System.currentTimeMillis()}"
        aiSessionsById[freshId] = StoredChatSession(freshId, "", System.currentTimeMillis(), emptyList())
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            activeSessionId = freshId,
            messages = if (_ruhaniAiChat.value.messages.isEmpty()) emptyList() else _ruhaniAiChat.value.messages,
            sessions = buildAiSessionSummaries(),
            userMemories = loadedMemories
        )
    }

    private suspend fun loadPersistedAiSessions(): Pair<List<StoredChatSession>, String> = withContext(Dispatchers.IO) {
        runCatching {
            val filesDir = getApplication<Application>().filesDir
            val v2File = java.io.File(filesDir, "ruhani_ai_sessions_v2.json")
            if (v2File.exists()) {
                val root = org.json.JSONObject(v2File.readText(Charsets.UTF_8))
                val activeId = root.optString("activeSessionId", "")
                val arr = root.optJSONArray("sessions") ?: org.json.JSONArray()
                val sessions = buildList {
                    for (i in 0 until arr.length()) {
                        val sObj = arr.getJSONObject(i)
                        val msgs = decodeMessagesJson(sObj.optJSONArray("messages") ?: org.json.JSONArray())
                        add(
                            StoredChatSession(
                                id = sObj.optString("id", "chat_$i"),
                                title = sObj.optString("title", ""),
                                updatedAtMs = sObj.optLong("updatedAtMs", System.currentTimeMillis()),
                                messages = msgs
                            )
                        )
                    }
                }
                return@runCatching sessions to activeId
            }

            // Migrate legacy flat chat history once
            val legacyFile = java.io.File(filesDir, "ruhani_ai_chat_history.json")
            if (legacyFile.exists()) {
                val arr = org.json.JSONArray(legacyFile.readText(Charsets.UTF_8))
                val msgs = decodeMessagesJson(arr)
                val migratedId = "chat_migrated"
                val session = StoredChatSession(
                    id = migratedId,
                    title = "",
                    updatedAtMs = msgs.lastOrNull()?.timestampMs ?: System.currentTimeMillis(),
                    messages = msgs
                )
                return@runCatching listOf(session) to migratedId
            }
            emptyList<StoredChatSession>() to ""
        }.getOrDefault(emptyList<StoredChatSession>() to "")
    }

    private fun decodeMessagesJson(arr: org.json.JSONArray): List<RuhaniChatMessage> = buildList {
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val recArr = o.optJSONArray("recIds")
            val recs = buildList {
                if (recArr != null) {
                    for (j in 0 until recArr.length()) {
                        val r = recArr.optString(j, "")
                        if (r.isNotBlank()) add(r)
                    }
                }
            }
            val fupArr = o.optJSONArray("followUps")
            val fups = buildList {
                if (fupArr != null) {
                    for (j in 0 until fupArr.length()) {
                        val r = fupArr.optString(j, "")
                        if (r.isNotBlank()) add(r)
                    }
                }
            }
            val waqtsObj = o.optJSONObject("recWaqts")
            val waqtsMap = buildMap<String, List<String>> {
                if (waqtsObj != null) {
                    val keys = waqtsObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val wArr = waqtsObj.optJSONArray(k) ?: continue
                        val list = buildList {
                            for (wj in 0 until wArr.length()) {
                                val w = wArr.optString(wj, "")
                                if (w.isNotBlank()) add(w)
                            }
                        }
                        if (list.isNotEmpty()) put(k, list)
                    }
                }
            }
            add(
                RuhaniChatMessage(
                    id = o.optString("id", "m_$i"),
                    role = if (o.optString("role") == "USER") RuhaniChatRole.USER else RuhaniChatRole.ASSISTANT,
                    text = o.optString("text", ""),
                    recommendedItemIds = recs,
                    recommendedWaqts = waqtsMap,
                    followUpSuggestions = fups,
                    isStreaming = false,
                    sourceMode = runCatching {
                        RuhaniChatSourceMode.valueOf(o.optString("sourceMode", "ONLINE_AI"))
                    }.getOrDefault(RuhaniChatSourceMode.ONLINE_AI),
                    errorDetail = o.optString("errorDetail", "").takeIf { it.isNotBlank() },
                    timestampMs = o.optLong("ts", System.currentTimeMillis())
                )
            )
        }
    }

    private suspend fun persistAiChatSessions() = withContext(Dispatchers.IO) {
        runCatching {
            val activeId = _ruhaniAiChat.value.activeSessionId
            val sessionsToSave = aiSessionsById.values
                .filter { it.messages.isNotEmpty() || it.id == activeId }
                .sortedByDescending { it.updatedAtMs }
                .take(25)
            val root = org.json.JSONObject().apply {
                put("activeSessionId", activeId)
                put(
                    "sessions",
                    org.json.JSONArray().apply {
                        sessionsToSave.forEach { session ->
                            val trimmedMsgs = session.messages.filter { !it.isStreaming && it.text.isNotBlank() }.takeLast(40)
                            put(
                                org.json.JSONObject().apply {
                                    put("id", session.id)
                                    put("title", session.title)
                                    put("updatedAtMs", session.updatedAtMs)
                                    put(
                                        "messages",
                                        org.json.JSONArray().apply {
                                            trimmedMsgs.forEach { m ->
                                                put(
                                                    org.json.JSONObject().apply {
                                                        put("id", m.id)
                                                        put("role", m.role.name)
                                                        put("text", m.text)
                                                        put("recIds", org.json.JSONArray(m.recommendedItemIds))
                                                        if (m.recommendedWaqts.isNotEmpty()) {
                                                            put(
                                                                "recWaqts",
                                                                org.json.JSONObject().apply {
                                                                    m.recommendedWaqts.forEach { (k, v) ->
                                                                        put(k, org.json.JSONArray(v))
                                                                    }
                                                                }
                                                            )
                                                        }
                                                        put("followUps", org.json.JSONArray(m.followUpSuggestions))
                                                        put("sourceMode", m.sourceMode.name)
                                                        if (!m.errorDetail.isNullOrBlank()) put("errorDetail", m.errorDetail)
                                                        put("ts", m.timestampMs)
                                                    }
                                                )
                                            }
                                        }
                                    )
                                }
                            )
                        }
                    }
                )
            }
            java.io.File(getApplication<Application>().filesDir, "ruhani_ai_sessions_v2.json")
                .writeText(root.toString(), Charsets.UTF_8)
        }
    }

    private suspend fun loadPersistedScopedAiChats(): Map<String, List<RuhaniChatMessage>> = withContext(Dispatchers.IO) {
        runCatching {
            val file = java.io.File(getApplication<Application>().filesDir, "ruhani_scoped_ai_chats_v1.json")
            if (!file.exists()) return@runCatching emptyMap()
            val root = org.json.JSONObject(file.readText(Charsets.UTF_8))
            buildMap {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val scopeKey = keys.next()
                    val arr = root.optJSONArray(scopeKey) ?: continue
                    val msgs = decodeMessagesJson(arr).filter { it.text.isNotBlank() }
                    if (msgs.isNotEmpty()) {
                        put(scopeKey, msgs.takeLast(30))
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private suspend fun persistScopedAiChats() = withContext(Dispatchers.IO) {
        runCatching {
            val file = java.io.File(getApplication<Application>().filesDir, "ruhani_scoped_ai_chats_v1.json")
            val root = org.json.JSONObject()
            scopedMessagesByKey.entries
                .filter { it.value.any { m -> !m.isStreaming && m.text.isNotBlank() } }
                .take(20)
                .forEach { (scopeKey, msgs) ->
                    val trimmed = msgs.filter { !it.isStreaming && it.text.isNotBlank() }.takeLast(30)
                    if (trimmed.isNotEmpty()) {
                        root.put(
                            scopeKey,
                            org.json.JSONArray().apply {
                                trimmed.forEach { m ->
                                    put(
                                        org.json.JSONObject().apply {
                                            put("id", m.id)
                                            put("role", m.role.name)
                                            put("text", m.text)
                                            put("recIds", org.json.JSONArray(m.recommendedItemIds))
                                            if (m.recommendedWaqts.isNotEmpty()) {
                                                put(
                                                    "recWaqts",
                                                    org.json.JSONObject().apply {
                                                        m.recommendedWaqts.forEach { (k, v) ->
                                                            put(k, org.json.JSONArray(v))
                                                        }
                                                    }
                                                )
                                            }
                                            put("followUps", org.json.JSONArray(m.followUpSuggestions))
                                            put("sourceMode", m.sourceMode.name)
                                            if (!m.errorDetail.isNullOrBlank()) put("errorDetail", m.errorDetail)
                                            put("ts", m.timestampMs)
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
            file.writeText(root.toString(), Charsets.UTF_8)
        }
    }

    private suspend fun loadPersistedAiMemories(): List<AiUserMemoryItem> = withContext(Dispatchers.IO) {
        runCatching {
            val file = java.io.File(getApplication<Application>().filesDir, "ruhani_ai_memories.json")
            if (!file.exists()) return@runCatching emptyList()
            val arr = org.json.JSONArray(file.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val fact = o.optString("fact", "").trim()
                    if (fact.isNotBlank()) {
                        add(
                            AiUserMemoryItem(
                                id = o.optString("id", "mem_$i"),
                                fact = fact,
                                updatedAtMs = o.optLong("ts", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private suspend fun persistAiMemories(memories: List<AiUserMemoryItem>) = withContext(Dispatchers.IO) {
        runCatching {
            val arr = org.json.JSONArray().apply {
                memories.forEach { m ->
                    put(
                        org.json.JSONObject().apply {
                            put("id", m.id)
                            put("fact", m.fact)
                            put("ts", m.updatedAtMs)
                        }
                    )
                }
            }
            java.io.File(getApplication<Application>().filesDir, "ruhani_ai_memories.json")
                .writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    fun retryLastRuhaniAiMessage() {
        if (_ruhaniAiChat.value.isGenerating) return
        val msgs = _ruhaniAiChat.value.messages
        val lastUserIdx = msgs.indexOfLast { it.role == RuhaniChatRole.USER }
        if (lastUserIdx < 0) return
        val lastUserText = msgs[lastUserIdx].text
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            messages = msgs.subList(0, lastUserIdx)
        )
        sendRuhaniAiMessage(lastUserText)
    }

    private fun updateAssistantMessage(
        id: String,
        transform: (RuhaniChatMessage) -> RuhaniChatMessage
    ) {
        val current = _ruhaniAiChat.value.messages
        val idx = current.indexOfFirst { it.id == id }
        if (idx < 0) return
        val mutable = current.toMutableList()
        mutable[idx] = transform(mutable[idx])
        syncActiveSessionInMemory(_ruhaniAiChat.value.activeSessionId, mutable)
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(messages = mutable)
    }

    fun assignSingleRuhaniItemToWaqt(item: RuhaniIlajItem, waqtId: String) {
        viewModelScope.launch {
            val profiles = uiState.value.profiles
            val lang = uiState.value.settings.language
            val profile = profiles.firstOrNull { it.id == waqtId } ?: return@launch
            val defaultSections = mapOf(
                "fajr" to "fajr_s2",
                "zuhr" to "zuhr_s1",
                "asr" to "asr_s1",
                "maghrib" to "maghrib_s2",
                "isha" to "isha_s1"
            )
            val suggestedSec = item.suggestedTargets.firstOrNull { it.profileId == waqtId }?.sectionId
            val targetSec = profile.sections.firstOrNull { it.id == suggestedSec }?.id
                ?: profile.sections.firstOrNull { it.id == defaultSections[waqtId] }?.id
                ?: profile.sections.firstOrNull()?.id
                ?: return@launch

            val prefix = "ruhani_${item.id}_"
            val duplicate = AmalLinkHelper.findDuplicateAmal(
                profiles = profiles,
                incomingTitle = item.title,
                incomingArabic = item.arabic,
                targetProfileIds = setOf(waqtId),
                lang = lang
            )
            if (duplicate != null) {
                _duplicateAmalAlert.value = duplicate
                return@launch
            }

            val existingTargets = uiState.value.customAmals
                .filter { it.id.startsWith(prefix) }
                .map { it.profileId to it.sectionId }
            val mergedTargets = (existingTargets + (waqtId to targetSec)).distinct()
            repository.syncRuhaniItemToTargets(item, mergedTargets, item.countTarget)

            val waqtTitle = profile.title.get(lang)
            val msg = when (lang) {
                AppLanguage.BANGLA -> "$waqtTitle-এ আমলটি যুক্ত হয়েছে"
                AppLanguage.URDU -> "$waqtTitle میں شامل کر دیا گیا"
                AppLanguage.ENGLISH -> "Added to $waqtTitle"
            }
            _snackbarMessages.tryEmit(msg)
        }
    }

    fun syncRuhaniIlajOnline() {
        if (navState.value.isSyncingRuhani) return
        viewModelScope.launch {
            navState.value = navState.value.copy(isSyncingRuhani = true)
            if (ruhaniRepository.catalogFlow.value.collections.isEmpty() ||
                ruhaniRepository.catalogFlow.value.totalItemCount == 0
            ) {
                ruhaniRepository.loadCatalog(forceReload = true)
            }
            val result = ruhaniRepository.syncFromOnline()
            navState.value = navState.value.copy(isSyncingRuhani = false)
            val s = currentStrings()
            val lang = uiState.value.settings.language
            val localLoaded = ruhaniRepository.catalogFlow.value.collections.size
            val msg = result.fold(
                onSuccess = { added ->
                    if (added > 0) "${s.ruhaniSyncNewAddedPrefix} ${formatDigits(added, lang)}"
                    else if (localLoaded > 0) s.ruhaniSyncUpToDateMsg
                    else s.ruhaniSyncOfflineMsg
                },
                onFailure = {
                    if (localLoaded > 0) s.ruhaniSyncUpToDateMsg else s.ruhaniSyncOfflineMsg
                }
            )
            _snackbarMessages.tryEmit(msg)
        }
    }

    fun syncRuhaniItemToWaqts(
        item: RuhaniIlajItem,
        targets: List<Pair<String, String>>,
        countTarget: Int,
        allowDuplicates: Boolean = false
    ) {
        viewModelScope.launch {
            val profiles = uiState.value.profiles
            val lang = uiState.value.settings.language
            val prefix = "ruhani_${item.id}_"
            val existingProfileIds = uiState.value.customAmals
                .filter { it.id.startsWith(prefix) }
                .map { it.profileId }
                .toSet()

            val effectiveTargets: List<Pair<String, String>>
            var firstDup: DuplicateAmalMatch? = null
            var skippedNewCount = 0

            if (allowDuplicates) {
                effectiveTargets = targets.distinctBy { it.first }
            } else {
                val filtered = mutableListOf<Pair<String, String>>()
                targets.distinctBy { it.first }.forEach { target ->
                    val (pid, _) = target
                    if (pid in existingProfileIds) {
                        filtered.add(target)
                    } else {
                        val dup = AmalLinkHelper.findDuplicateAmal(
                            profiles = profiles,
                            incomingTitle = item.title,
                            incomingArabic = item.arabic,
                            targetProfileIds = setOf(pid),
                            lang = lang,
                            ignoreIdPrefix = prefix
                        )
                        if (dup != null) {
                            if (firstDup == null) firstDup = dup
                            skippedNewCount++
                        } else {
                            filtered.add(target)
                        }
                    }
                }
                effectiveTargets = filtered
            }

            if (!allowDuplicates && skippedNewCount > 0 && effectiveTargets.size <= existingProfileIds.size && firstDup != null) {
                _duplicateAmalAlert.value = firstDup
                return@launch
            }

            val count = repository.syncRuhaniItemToTargets(item, effectiveTargets, countTarget)
            val s = currentStrings()
            if (count > 0) {
                val skipSuffix = if (skippedNewCount > 0) {
                    when (lang) {
                        AppLanguage.BANGLA -> " (${formatDigits(skippedNewCount, lang)}টি ডুপ্লিকেট বাদ দেওয়া হয়েছে)"
                        AppLanguage.URDU -> " ($skippedNewCount ڈپلیکیٹ چھوڑ دیے گئے)"
                        AppLanguage.ENGLISH -> " ($skippedNewCount duplicate skipped)"
                    }
                } else ""
                _snackbarMessages.tryEmit("${s.ruhaniAssignedSuccessMsg} (${formatDigits(count, lang)})$skipSuffix")
            } else {
                _snackbarMessages.tryEmit(s.ruhaniRemovedFromWaqtsMsg)
            }
        }
    }

    fun assignRuhaniBatchToWaqts(
        items: List<RuhaniIlajItem>,
        targets: List<Pair<String, String>>,
        allowDuplicates: Boolean = false
    ) {
        viewModelScope.launch {
            val profiles = uiState.value.profiles
            val lang = uiState.value.settings.language
            val uniqueTargets = targets.distinct()
            val cleanPairs = mutableListOf<Pair<RuhaniIlajItem, Pair<String, String>>>()
            var firstDup: DuplicateAmalMatch? = null
            var skippedCount = 0

            items.forEach { item ->
                uniqueTargets.forEach { target ->
                    if (allowDuplicates) {
                        cleanPairs.add(item to target)
                    } else {
                        val dup = AmalLinkHelper.findDuplicateAmal(
                            profiles = profiles,
                            incomingTitle = item.title,
                            incomingArabic = item.arabic,
                            targetProfileIds = setOf(target.first),
                            lang = lang
                        )
                        if (dup != null && dup.sameTargetWaqt) {
                            if (firstDup == null) firstDup = dup
                            skippedCount++
                        } else {
                            cleanPairs.add(item to target)
                        }
                    }
                }
            }

            if (cleanPairs.isEmpty()) {
                firstDup?.let { _duplicateAmalAlert.value = it }
                return@launch
            }

            val total = repository.assignRuhaniBatchPairs(cleanPairs)
            if (total > 0) {
                val addedItemCount = cleanPairs.map { it.first.id }.distinct().size
                val s = currentStrings()
                val suffix = if (skippedCount > 0) {
                    when (lang) {
                        AppLanguage.BANGLA -> " (${formatDigits(skippedCount, lang)}টি ডুপ্লিকেট বাদ দেওয়া হয়েছে)"
                        AppLanguage.URDU -> " ($skippedCount ڈپلیکیٹ چھوڑ دیے گئے)"
                        AppLanguage.ENGLISH -> " ($skippedCount duplicate skipped)"
                    }
                } else ""
                _snackbarMessages.tryEmit("${s.ruhaniAssignedSuccessMsg} (${formatDigits(addedItemCount, lang)})$suffix")
            }
        }
    }

    fun applyAiRoutineToWaqts(
        items: List<RuhaniIlajItem>,
        recommendedWaqts: Map<String, List<String>>
    ) {
        viewModelScope.launch {
            val profiles = uiState.value.profiles
            val lang = uiState.value.settings.language
            val defaultSections = mapOf(
                "fajr" to "fajr_s2",
                "zuhr" to "zuhr_s1",
                "asr" to "asr_s1",
                "maghrib" to "maghrib_s2",
                "isha" to "isha_s1"
            )
            val cleanPairs = mutableListOf<Pair<RuhaniIlajItem, Pair<String, String>>>()
            var skippedCount = 0
            var firstDup: DuplicateAmalMatch? = null

            items.forEach { item ->
                val waqts = recommendedWaqts[item.id].orEmpty()
                    .ifEmpty { item.suggestedTargets.map { it.profileId }.distinct() }
                    .ifEmpty { listOf("anytime") }
                val targets = waqts.mapNotNull { waqtId ->
                    val profile = profiles.firstOrNull { it.id == waqtId } ?: return@mapNotNull null
                    val suggestedSec = item.suggestedTargets.firstOrNull { it.profileId == waqtId }?.sectionId
                    val secId = profile.sections.firstOrNull { it.id == suggestedSec }?.id
                        ?: profile.sections.firstOrNull { it.id == defaultSections[waqtId] }?.id
                        ?: profile.sections.firstOrNull()?.id
                        ?: return@mapNotNull null
                    waqtId to secId
                }
                targets.forEach { target ->
                    val dup = AmalLinkHelper.findDuplicateAmal(
                        profiles = profiles,
                        incomingTitle = item.title,
                        incomingArabic = item.arabic,
                        targetProfileIds = setOf(target.first),
                        lang = lang
                    )
                    if (dup != null && dup.sameTargetWaqt) {
                        if (firstDup == null) firstDup = dup
                        skippedCount++
                    } else {
                        cleanPairs.add(item to target)
                    }
                }
            }
            if (cleanPairs.isEmpty()) {
                firstDup?.let { _duplicateAmalAlert.value = it }
                return@launch
            }
            repository.assignRuhaniBatchPairs(cleanPairs)
            val addedCount = cleanPairs.map { it.first.id }.distinct().size
            val msg = when (lang) {
                AppLanguage.BANGLA -> {
                    val skipTxt = if (skippedCount > 0) " (${formatDigits(skippedCount, lang)}টি ডুপ্লিকেট বাদ দেওয়া হয়েছে)" else ""
                    "${formatDigits(addedCount, lang)}টি আমল আপনার রুটিন অনুযায়ী ওয়াক্তে যুক্ত হয়েছে$skipTxt"
                }
                AppLanguage.URDU -> "$addedCount اعمال آپ کے یومیہ اوقات میں شامل کر دیے گئے"
                AppLanguage.ENGLISH -> "Added $addedCount amals to your daily Waqt routine"
            }
            _snackbarMessages.tryEmit(msg)
        }
    }

    suspend fun loadRuhaniBookItems(collectionId: String): List<RuhaniIlajItem> =
        ruhaniRepository.getItemsForBook(collectionId)

    suspend fun searchRuhaniItems(query: String, limit: Int = 80): List<RuhaniIlajItem> =
        ruhaniRepository.searchItems(query, limit)

    suspend fun loadRuhaniItemsByIds(ids: List<String>): List<RuhaniIlajItem> =
        ruhaniRepository.getItemsByIds(ids)

    suspend fun countRuhaniMatches(query: String): Int =
        ruhaniRepository.countMatches(query)

    suspend fun loadHijriDateAmalPlans(
        settings: AppSettings,
        catalog: RuhaniIlajCatalog
    ): Pair<com.example.util.HijriDateAmalPlan, com.example.util.HijriDateAmalPlan> =
        withContext(Dispatchers.IO) {
            val todayCal = Calendar.getInstance()
            val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val todayHijri = com.example.util.HijriDateHelper.fromSettings(settings, todayCal)
            val tomorrowHijri = com.example.util.HijriDateHelper.fromSettings(settings, tomorrowCal)
            val (tPrefixes, tKeywords) = com.example.util.HijriDateAmalEngine.queryHintsForMonth(todayHijri.month)
            val (nPrefixes, nKeywords) = com.example.util.HijriDateAmalEngine.queryHintsForMonth(tomorrowHijri.month)
            val mergedPrefixes = (tPrefixes + nPrefixes).distinct()
            val mergedKeywords = (tKeywords + nKeywords).distinct()
            val candidates = ruhaniRepository.getItemsForHijriMonth(mergedPrefixes, mergedKeywords, limit = 65)
            com.example.util.HijriDateAmalEngine.forTodayAndTomorrow(
                settings = settings,
                catalog = catalog,
                candidateItems = candidates
            )
        }

    fun openQuickRuhaniCounter(item: RuhaniIlajItem) {
        val tempAmal = item.toTemporaryCounterAmal()
        navState.value = navState.value.copy(
            quickCounterAmal = tempAmal,
            activeCounterAmalId = tempAmal.id
        )
    }

    fun showMessage(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    fun openFreeTasbih(initialTasbihId: String? = null, initialTarget: Int? = null) {
        navState.value = navState.value.copy(
            showFreeTasbih = true,
            freeTasbihInitialId = initialTasbihId,
            freeTasbihInitialTarget = initialTarget
        )
    }

    fun closeFreeTasbih() {
        navState.value = navState.value.copy(
            showFreeTasbih = false,
            freeTasbihInitialId = null,
            freeTasbihInitialTarget = null
        )
    }

    fun updateFreeTasbih(count: Int, target: Int, dhikrIndex: Int) {
        viewModelScope.launch {
            repository.settingsStore.updateFreeTasbih(count, target, dhikrIndex)
        }
    }

    fun openCounter(amalId: String) {
        navState.value = navState.value.copy(activeCounterAmalId = amalId)
    }

    fun switchCounterAmal(nextAmal: AmalItem) {
        val currentSettings = uiState.value.settings
        navState.value = navState.value.copy(
            activeCounterAmalId = nextAmal.id,
            highlightAmalId = nextAmal.id
        )
        if (currentSettings.amalSwipeAutoReset) {
            val target = com.example.util.AmalStepHelper.effectiveTotalTarget(nextAmal, currentSettings.language)
            viewModelScope.launch {
                repository.updateCounter(nextAmal.id, 0, target, autoComplete = false)
            }
        }
    }

    fun closeCounter() {
        navState.value = navState.value.copy(
            activeCounterAmalId = null,
            quickCounterAmal = null
        )
    }

    fun openFocusSurah(amalId: String) {
        navState.value = navState.value.copy(focusSurahAmalId = amalId)
    }

    fun closeFocusSurah() {
        navState.value = navState.value.copy(focusSurahAmalId = null)
    }

    // Quran Reader Actions
    fun openQuranJuz(juz: Int, withTranslation: Boolean = false, initialPage: Int? = null) {
        navState.value = navState.value.copy(
            activeQuranRequest = QuranReaderRequest(
                mode = "juz",
                targetId = juz,
                withTranslation = withTranslation,
                initialPage = initialPage
            )
        )
    }

    fun openQuranSurah(surahId: Int, withTranslation: Boolean = false, initialPage: Int? = null) {
        navState.value = navState.value.copy(
            activeQuranRequest = QuranReaderRequest(
                mode = "surah",
                targetId = surahId.coerceIn(1, 114),
                withTranslation = withTranslation,
                initialPage = initialPage
            )
        )
    }

    fun openQuranSurahAyah(surahId: Int, ayahNumber: Int? = null, withTranslation: Boolean = false) {
        pushBackSnapshot()
        val safeSurah = surahId.coerceIn(1, 114)
        navState.value = navState.value.copy(
            activeQuranRequest = QuranReaderRequest(
                mode = "surah",
                targetId = safeSurah,
                withTranslation = withTranslation,
                initialSurah = safeSurah,
                initialAyah = ayahNumber?.takeIf { it > 0 }
            )
        )
    }

    fun openQuranSurahQueue(
        surahIds: List<Int>,
        startIndex: Int = 0,
        withTranslation: Boolean = true,
        initialAyah: Int? = null
    ) {
        val cleanQueue = surahIds.map { it.coerceIn(1, 114) }.distinct()
        if (cleanQueue.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, cleanQueue.lastIndex)
        val targetSurah = cleanQueue[safeIndex]
        navState.value = navState.value.copy(
            activeQuranRequest = QuranReaderRequest(
                mode = "surah",
                targetId = targetSurah,
                withTranslation = withTranslation,
                initialSurah = targetSurah,
                initialAyah = initialAyah?.takeIf { it > 0 },
                surahQueue = cleanQueue,
                surahQueueIndex = safeIndex
            )
        )
    }

    fun jumpQuranSurahQueue(index: Int) {
        val current = navState.value.activeQuranRequest ?: return
        if (current.surahQueue.isEmpty()) return
        val safeIndex = index.coerceIn(0, current.surahQueue.lastIndex)
        val targetSurah = current.surahQueue[safeIndex]
        navState.value = navState.value.copy(
            activeQuranRequest = QuranReaderRequest(
                mode = "surah",
                targetId = targetSurah,
                withTranslation = current.withTranslation,
                initialSurah = targetSurah,
                surahQueue = current.surahQueue,
                surahQueueIndex = safeIndex
            )
        )
    }

    fun openQuranLastRead(lastRead: QuranLastRead) {
        navState.value = navState.value.copy(
            activeQuranRequest = QuranReaderRequest(
                mode = lastRead.mode,
                targetId = lastRead.targetId,
                withTranslation = lastRead.withTranslation,
                initialPage = lastRead.pageNumber.takeIf { it > 0 },
                initialSurah = lastRead.surahNumber,
                initialAyah = lastRead.ayahNumber
            )
        )
    }

    fun openQuranBookmark(bookmark: QuranBookmark) {
        pushBackSnapshot()
        navState.value = navState.value.copy(
            activeQuranRequest = QuranReaderRequest(
                mode = bookmark.mode,
                targetId = bookmark.targetId,
                withTranslation = bookmark.withTranslation,
                initialPage = bookmark.pageNumber.takeIf { it > 0 },
                initialSurah = bookmark.surahNumber,
                initialAyah = bookmark.ayahNumber
            )
        )
    }

    fun openQuranPage(pageNumber: Int) {
        val clampedPage = pageNumber.coerceIn(1, 604)
        val targetJuz = uiState.value.quran.juzList.firstOrNull {
            clampedPage in it.startPage..it.endPage
        }?.juz ?: (((clampedPage - 1) / 20) + 1).coerceIn(1, 30)
        navState.value = navState.value.copy(
            activeQuranRequest = QuranReaderRequest(
                mode = "juz",
                targetId = targetJuz,
                withTranslation = false,
                initialPage = clampedPage
            )
        )
    }

    fun closeQuranReader() {
        val prev = popBackSnapshotOrNull()
        navState.value = prev ?: navState.value.copy(activeQuranRequest = null)
    }

    suspend fun loadQuranVerses(request: QuranReaderRequest): List<QuranVerse> {
        return if (request.mode == "surah") {
            quranRepository.loadMushafVersesForSurah(request.targetId)
        } else {
            quranRepository.loadMushafVersesForJuz(request.targetId)
        }
    }

    suspend fun loadQuranTranslationBundle(request: QuranReaderRequest): QuranParaTranslationBundle? {
        return if (request.mode == "surah") {
            quranRepository.loadTranslationBundleForSurah(request.targetId)
        } else {
            quranRepository.loadTranslationBundleForPara(request.targetId)
        }
    }

    suspend fun lookupTapTranslation(verse: QuranVerse, language: AppLanguage): QuranTapTranslationResult {
        return quranRepository.lookupTapTranslation(verse, language)
    }

    suspend fun searchQuran(query: String): List<QuranSearchResult> {
        val settings = uiState.value.settings
        return quranRepository.searchQuranAndTafsir(
            query = query,
            quranLang = settings.quranLanguage,
            tafsirLang = settings.tafsirLanguage
        )
    }

    fun openQuranSearchResult(result: QuranSearchResult) {
        navState.value = navState.value.copy(
            activeQuranRequest = QuranReaderRequest(
                mode = "surah",
                targetId = result.surahNumber,
                withTranslation = true,
                initialSurah = result.surahNumber,
                initialAyah = result.ayahNumber
            )
        )
    }

    fun saveQuranLastRead(lastRead: QuranLastRead) {
        viewModelScope.launch { quranRepository.saveLastRead(lastRead) }
    }

    fun toggleQuranBookmark(bookmark: QuranBookmark) {
        viewModelScope.launch {
            val added = quranRepository.toggleQuranBookmark(bookmark)
            val s = currentStrings()
            _snackbarMessages.tryEmit(if (added) s.quranBookmarkSavedMsg else s.quranBookmarkRemovedMsg)
        }
    }

    fun removeQuranBookmark(bookmarkId: String) {
        viewModelScope.launch { quranRepository.removeQuranBookmark(bookmarkId) }
    }

    fun toggleKhatamPara(para: Int) {
        viewModelScope.launch { quranRepository.toggleKhatamPara(para) }
    }

    fun resetKhatamProgress() {
        viewModelScope.launch { quranRepository.resetKhatamProgress() }
    }

    // Update Checker Actions
    fun dismissUpdateForCurrentRemoteVersion() {
        val code = navState.value.availableUpdate?.latestVersionCode
        navState.value = navState.value.copy(updateDismissedThisSession = true)
        if (code != null && code > 0) {
            viewModelScope.launch { repository.settingsStore.dismissUpdateVersion(code) }
        }
    }

    private var lastUpdateCheckAtMs: Long = 0L

    fun checkForUpdatesIfDue(minIntervalMs: Long = 6L * 60L * 60L * 1000L) {
        val now = System.currentTimeMillis()
        if (now - lastUpdateCheckAtMs < minIntervalMs) return
        lastUpdateCheckAtMs = now
        viewModelScope.launch {
            val update = quranRepository.checkForAppUpdate()
            if (update != null) {
                navState.value = navState.value.copy(availableUpdate = update)
                val lang = runCatching { repository.settingsFlow.first().language }.getOrDefault(AppLanguage.BANGLA)
                WazifaReminderScheduler.showUpdateAvailableNotification(getApplication(), update, lang)
            }
        }
    }

    fun checkForUpdatesManually() {
        lastUpdateCheckAtMs = System.currentTimeMillis()
        viewModelScope.launch {
            val update = quranRepository.checkForAppUpdate()
            if (update != null) {
                if (update.latestVersionCode <= repository.settingsStore.currentSettings().dismissedUpdateVersionCode) {
                    repository.settingsStore.dismissUpdateVersion(0)
                }
                navState.value = navState.value.copy(
                    availableUpdate = update,
                    updateDismissedThisSession = false
                )
            } else {
                _snackbarMessages.tryEmit(currentStrings().alreadyUpToDateMsg)
            }
        }
    }

    // Amal Progress & Custom Amals
    fun toggleAmalCompleted(amal: AmalItem) {
        val current = uiState.value.progressMap[amal.id]
        val effectiveTarget = com.example.util.AmalStepHelper.effectiveTotalTarget(
            amal,
            uiState.value.settings.wazifaLanguage
        )
        val isMultiStep = com.example.util.AmalStepHelper.resolveSteps(
            amal,
            uiState.value.settings.wazifaLanguage
        ).size > 1
        val currentlyDone = if (isMultiStep) {
            current?.completed == true && current.currentCount >= effectiveTarget
        } else {
            current?.completed ?: false
        }
        val willBeCompleted = !currentlyDone
        viewModelScope.launch {
            repository.toggleCompleted(amal, current, targetOverride = effectiveTarget)
            syncTodayStreakAndWidget(pushToSheet = true)
            if (willBeCompleted) {
                autoTickNaykAamalFor(amal, completedCount = effectiveTarget)
            }
        }
    }

    fun updateAmalCounter(amalId: String, count: Int, target: Int, autoComplete: Boolean = true) {
        val prevCount = uiState.value.progressMap[amalId]?.currentCount ?: 0
        val settingsSnapshot = uiState.value.settings
        val matchedAmal = uiState.value.profiles
            .asSequence()
            .flatMap { it.allAmals.asSequence() }
            .firstOrNull { it.id == amalId }
            ?: uiState.value.quickCounterAmal?.takeIf { it.id == amalId }
        viewModelScope.launch {
            repository.updateCounter(amalId, count, target, autoComplete)
            val crossedTarget = autoComplete && prevCount < target && count >= target
            syncTodayStreakAndWidget(pushToSheet = crossedTarget)
            if (crossedTarget) {
                val tickedNums = if (matchedAmal != null) {
                    autoTickNaykAamalFor(matchedAmal, completedCount = count, silent = true)
                } else emptyList()
                if (settingsSnapshot.amalCompletionAlertEnabled) {
                    val naykSuffix = if (tickedNums.isNotEmpty()) {
                        " • নেক আমল #${tickedNums.joinToString(", #") { formatDigits(it, AppLanguage.BANGLA) }} টিক হয়েছে"
                    } else ""
                    val msg = when (settingsSnapshot.language) {
                        AppLanguage.BANGLA -> "مَا شَاءَ اللّٰهُ — আমলটি সম্পন্ন হয়েছে$naykSuffix"
                        AppLanguage.URDU -> "ماشاء اللہ! عمل مکمل ہو گیا"
                        AppLanguage.ENGLISH -> "مَا شَاءَ اللّٰهُ — Amal completed"
                    }
                    _snackbarMessages.tryEmit(msg)
                }
            }
        }
    }

    private suspend fun autoTickNaykAamalFor(
        amal: AmalItem,
        completedCount: Int,
        silent: Boolean = false
    ): List<Int> {
        val settings = repository.settingsStore.currentSettings()
        val gender = settings.userGenderMode
        val candidateNums = AmalLinkHelper.matchedNaykAamalNumbers(gender, amal, completedCount)
        if (candidateNums.isEmpty()) return emptyList()

        val newlyTicked = mutableListOf<Int>()
        withContext(Dispatchers.IO) {
            val todayKey = naykAamalStore.periodKeyFor(NaykAamalFrequency.DAILY)
            val existingAnswers = naykAamalStore.getAnswers(gender, NaykAamalFrequency.DAILY, todayKey)
            candidateNums.forEach { num ->
                if (existingAnswers[num] == null) {
                    naykAamalStore.setAnswer(
                        gender = gender,
                        frequency = NaykAamalFrequency.DAILY,
                        itemNumber = num,
                        answer = NaykAamalAnswer.DONE,
                        periodKey = todayKey
                    )
                    newlyTicked.add(num)
                }
            }
        }
        if (!silent && newlyTicked.isNotEmpty()) {
            val numsBn = newlyTicked.joinToString(", #") { formatDigits(it, AppLanguage.BANGLA) }
            val msg = when (settings.language) {
                AppLanguage.BANGLA -> "নেক আমল #$numsBn স্বয়ংক্রিয়ভাবে সম্পন্ন চিহ্নিত হয়েছে"
                AppLanguage.URDU -> "نیک عمل #$numsBn خودکار طور پر مکمل نشان زد ہو گیا"
                AppLanguage.ENGLISH -> "Nayk Aamal #$numsBn automatically checked off"
            }
            _snackbarMessages.tryEmit(msg)
        }
        return newlyTicked
    }

    private suspend fun syncTodayStreakAndWidget(pushToSheet: Boolean = false) {
        val profiles = repository.profilesFlow.first().filter { it.id != "juma" }
        val progress = repository.progressMapFlow.first()
        val total = profiles.sumOf { it.trackableAmals.size }
        val completed = profiles.sumOf { p ->
            p.trackableAmals.count { progress[it.id]?.completed == true }
        }
        val todayKey = com.example.data.model.AmalStreakCalculator.todayDateKey()
        repository.settingsStore.recordDailyAmalCompleted(todayKey, completed)
        val settings = repository.settingsStore.currentSettings()
        val streak = com.example.data.model.AmalStreakCalculator.compute(
            settings.dailyAmalHistory,
            todayKey
        ).currentStreak
        com.example.widget.WazifaHomeWidgetProvider.saveSnapshotAndRefresh(
            context = getApplication(),
            todayCompleted = completed,
            todayTotal = total,
            streak = streak,
            cityId = settings.prayerCityId,
            language = settings.language
        )
        if (pushToSheet && settings.termsConsentAccepted) {
            val periodStats = com.example.util.DailyQuizEngine.computePeriodAmalScores(settings.dailyAmalHistory, todayKey)
            viewModelScope.launch {
                sheetAnalyticsRepository.syncAmalProgress(
                    settings = settings,
                    totalAmalScore = periodStats.allTime,
                    streakDays = streak,
                    todayScore = periodStats.today,
                    weeklyScore = periodStats.weekly,
                    monthlyScore = periodStats.monthly
                )
            }
        }
    }

    fun selectPrayerCity(city: com.example.util.PrayerCity) {
        viewModelScope.launch {
            repository.settingsStore.updatePrayerCity(city.id)
            syncTodayStreakAndWidget()
            val updated = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
            if (updated.termsConsentAccepted) {
                runCatching { sheetAnalyticsRepository.syncReturningUserIfNeeded(updated) }
            }
        }
    }

    fun updateGpsLocation(lat: Double, lng: Double, label: String) {
        viewModelScope.launch {
            repository.settingsStore.updateGpsLocation(lat, lng, label)
            syncTodayStreakAndWidget()
            val updated = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
            if (updated.termsConsentAccepted) {
                runCatching { sheetAnalyticsRepository.syncReturningUserIfNeeded(updated) }
            }
        }
    }

    fun saveRuhaniBookLastRead(collectionId: String, itemId: String) {
        if (collectionId.isBlank() || itemId.isBlank()) return
        viewModelScope.launch {
            repository.settingsStore.updateRuhaniBookLastRead(collectionId, itemId)
        }
    }

    fun toggleRuhaniBookmark(itemId: String) {
        viewModelScope.launch {
            val added = repository.settingsStore.toggleRuhaniBookmark(itemId)
            val lang = uiState.value.settings.language
            val msg = when (lang) {
                AppLanguage.BANGLA -> if (added) "প্রিয় তালিকায় বুকমার্ক করা হয়েছে" else "বুকমার্ক সরানো হয়েছে"
                AppLanguage.URDU -> if (added) "پسندیدہ میں بُک مارک کر دیا گیا" else "بُک مارک ہٹا دیا گیا"
                AppLanguage.ENGLISH -> if (added) "Saved to Library Bookmarks" else "Removed from Bookmarks"
            }
            _snackbarMessages.tryEmit(msg)
        }
    }

    fun saveRuhaniNote(itemId: String, note: String) {
        viewModelScope.launch {
            repository.settingsStore.saveRuhaniNote(itemId, note)
            val lang = uiState.value.settings.language
            val msg = when (lang) {
                AppLanguage.BANGLA -> if (note.isBlank()) "নোট মুছে ফেলা হয়েছে" else "ব্যক্তিগত নোট সংরক্ষিত হয়েছে"
                AppLanguage.URDU -> if (note.isBlank()) "نوٹ حذف کر دیا گیا" else "ذاتی نوٹ محفوظ ہو گیا"
                AppLanguage.ENGLISH -> if (note.isBlank()) "Note deleted" else "Personal note saved"
            }
            _snackbarMessages.tryEmit(msg)
        }
    }

    private val _pendingHadithBookmarkTarget = MutableStateFlow<com.example.data.local.HadithBookmarkEntity?>(null)
    val pendingHadithBookmarkTarget: StateFlow<com.example.data.local.HadithBookmarkEntity?> = _pendingHadithBookmarkTarget.asStateFlow()

    fun openHadithBookmark(bookmark: com.example.data.local.HadithBookmarkEntity) {
        _pendingHadithBookmarkTarget.value = bookmark
        selectTab(MainTab.HADITH)
    }

    fun consumePendingHadithBookmark() {
        _pendingHadithBookmarkTarget.value = null
    }

    fun saveStudyNote(noteKey: String, note: String) {
        viewModelScope.launch {
            repository.settingsStore.saveStudyNote(noteKey, note)
            val lang = uiState.value.settings.language
            val msg = when (lang) {
                AppLanguage.BANGLA -> if (note.isBlank()) "নোট মুছে ফেলা হয়েছে" else "ব্যক্তিগত নোট সংরক্ষিত হয়েছে"
                AppLanguage.URDU -> if (note.isBlank()) "نوٹ حذف کر دیا گیا" else "ذاتی نوٹ محفوظ ہو گیا"
                AppLanguage.ENGLISH -> if (note.isBlank()) "Note deleted" else "Personal note saved"
            }
            _snackbarMessages.tryEmit(msg)
        }
    }

    fun applyReadingPreset(presetKey: String) {
        viewModelScope.launch {
            repository.settingsStore.applyReadingPreset(presetKey)
        }
    }

    fun toggleBookmark(amalId: String) {
        val isSaved = amalId in uiState.value.bookmarkIds
        viewModelScope.launch { repository.toggleBookmark(amalId, isSaved) }
    }

    fun saveCustomAmal(
        existingId: String?,
        profileId: String,
        sectionId: String,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int,
        allowDuplicates: Boolean = false
    ) {
        viewModelScope.launch {
            if (!allowDuplicates) {
                val lang = uiState.value.settings.language
                val duplicate = AmalLinkHelper.findDuplicateAmal(
                    profiles = uiState.value.profiles,
                    incomingTitle = title,
                    incomingArabic = arabic,
                    targetProfileIds = setOf(profileId),
                    lang = lang,
                    ignoreAmalId = existingId
                )
                if (duplicate != null) {
                    _duplicateAmalAlert.value = duplicate
                    return@launch
                }
            }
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

    fun saveMultiCategoryCustomAmal(
        targets: List<Pair<String, String>>,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int,
        allowDuplicates: Boolean = false
    ) {
        viewModelScope.launch {
            val lang = uiState.value.settings.language
            val cleanTargets = mutableListOf<Pair<String, String>>()
            var firstDup: DuplicateAmalMatch? = null
            var skippedCount = 0

            targets.distinct().forEach { target ->
                if (allowDuplicates) {
                    cleanTargets.add(target)
                } else {
                    val dup = AmalLinkHelper.findDuplicateAmal(
                        profiles = uiState.value.profiles,
                        incomingTitle = title,
                        incomingArabic = arabic,
                        targetProfileIds = setOf(target.first),
                        lang = lang
                    )
                    if (dup != null && dup.sameTargetWaqt) {
                        if (firstDup == null) firstDup = dup
                        skippedCount++
                    } else {
                        cleanTargets.add(target)
                    }
                }
            }

            if (cleanTargets.isEmpty()) {
                firstDup?.let { _duplicateAmalAlert.value = it }
                return@launch
            }

            repository.saveCustomAmalToTargets(
                targets = cleanTargets,
                title = title,
                arabic = arabic,
                translation = translation,
                virtue = virtue,
                countTarget = countTarget
            )
            val skipSuffix = if (skippedCount > 0) {
                when (lang) {
                    AppLanguage.BANGLA -> " (${formatDigits(skippedCount, lang)}টি ডুপ্লিকেট বাদ দেওয়া হয়েছে)"
                    AppLanguage.URDU -> " ($skippedCount ڈپلیکیٹ چھوڑ دیے گئے)"
                    AppLanguage.ENGLISH -> " ($skippedCount duplicate skipped)"
                }
            } else ""
            _snackbarMessages.tryEmit("${currentStrings().customAmalSavedCountMsg}$skipSuffix")
        }
    }

    fun deleteCustomAmal(amalId: String) {
        viewModelScope.launch { repository.deleteCustomAmal(amalId) }
    }

    // Settings Actions
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.settingsStore.updateLanguage(language)
            syncTodayStreakAndWidget()
        }
    }

    fun setShajraLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.settingsStore.updateShajraLanguage(language) }
    }

    fun setQuranLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.settingsStore.updateQuranLanguage(language) }
    }

    fun setTafsirLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.settingsStore.updateTafsirLanguage(language) }
    }

    fun setWazifaLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.settingsStore.updateWazifaLanguage(language) }
    }

    fun setLibraryLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.settingsStore.updateLibraryLanguage(language) }
    }

    fun setAutoTranslateBooksToAppLang(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateAutoTranslateBooksToAppLang(enabled) }
    }

    fun syncAllLanguages(language: AppLanguage) {
        viewModelScope.launch {
            repository.settingsStore.syncAllLanguages(language)
            syncTodayStreakAndWidget()
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.settingsStore.updateThemeMode(mode) }
    }

    fun setEyeComfortMode(mode: com.example.data.model.EyeComfortMode) {
        viewModelScope.launch { repository.settingsStore.updateEyeComfortMode(mode) }
    }

    fun setThemeAndEyeComfort(themeMode: AppThemeMode, eyeComfortMode: com.example.data.model.EyeComfortMode) {
        viewModelScope.launch { repository.settingsStore.updateThemeAndEyeComfort(themeMode, eyeComfortMode) }
    }

    fun setAutoNightThemeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateAutoNightThemeEnabled(enabled) }
    }

    fun setAccentPalette(palette: com.example.data.model.AppAccentPalette) {
        viewModelScope.launch { repository.settingsStore.updateAccentPalette(palette) }
    }

    fun setHomeWaqtCardStyle(style: com.example.data.model.HomeWaqtCardStyle) {
        viewModelScope.launch { repository.settingsStore.updateHomeWaqtCardStyle(style) }
    }

    fun setShowHomeStreak(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateShowHomeStreak(enabled) }
    }

    fun setShowHomeSehriIftar(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateShowHomeSehriIftar(enabled) }
    }

    fun setShowHomeQuickTools(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateShowHomeQuickTools(enabled) }
    }

    fun setDynamicWaqtAtmosphere(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateDynamicWaqtAtmosphere(enabled) }
    }

    fun togglePinnedAmal(amalId: String) {
        viewModelScope.launch { repository.settingsStore.togglePinnedAmal(amalId) }
    }

    fun hideAmal(amalId: String) {
        viewModelScope.launch { repository.settingsStore.hideAmal(amalId) }
    }

    fun restoreHiddenAmals(amalIds: Set<String>) {
        viewModelScope.launch { repository.settingsStore.restoreHiddenAmals(amalIds) }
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
        val next = (uiState.value.settings.arabicFontSizeSp + delta).coerceIn(16f, 44f)
        setArabicFontSize(next)
    }

    fun setQuranArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.settingsStore.updateQuranArabicFontSize(sizeSp.coerceIn(16f, 34f)) }
    }

    fun stepQuranArabicFontSize(delta: Float) {
        val next = (uiState.value.settings.quranArabicFontSizeSp + delta).coerceIn(16f, 34f)
        setQuranArabicFontSize(next)
    }

    fun setQuranPinchZoomEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateQuranPinchZoomEnabled(enabled) }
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

    fun setCardSizeScale(scale: Float) {
        viewModelScope.launch { repository.settingsStore.updateCardSizeScale(scale) }
    }

    fun setTextBoxSizeScale(scale: Float) {
        viewModelScope.launch { repository.settingsStore.updateTextBoxSizeScale(scale) }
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

    fun resetAppearanceDefaults() {
        viewModelScope.launch {
            repository.settingsStore.resetAppearanceDefaults()
            val lang = uiState.value.settings.language
            _snackbarMessages.tryEmit(
                when (lang) {
                    AppLanguage.URDU -> "ظاہری شکل اور تھیم ڈیفالٹ پر بحال"
                    AppLanguage.ENGLISH -> "Appearance & theme restored to defaults"
                    else -> "অ্যাপিয়ারেন্স ও থিম ডিফল্টে রিসেট হয়েছে"
                }
            )
        }
    }

    fun resetReminderDefaults() {
        viewModelScope.launch {
            repository.settingsStore.resetReminderDefaults()
            val lang = uiState.value.settings.language
            _snackbarMessages.tryEmit(
                when (lang) {
                    AppLanguage.URDU -> "ریمائنڈر کی ترتیبات ڈیفالٹ پر بحال"
                    AppLanguage.ENGLISH -> "Reminder settings restored to defaults"
                    else -> "রিমাইন্ডার সেটিংস ডিফল্টে রিসেট হয়েছে"
                }
            )
        }
    }

    fun selectFont(slot: FontSlot, key: String) {
        viewModelScope.launch { repository.settingsStore.selectFont(slot, key) }
    }

    fun resetFontToDefault(slot: FontSlot) {
        viewModelScope.launch { repository.settingsStore.resetFontToDefault(slot) }
    }

    fun importUploadedFontForSlot(slot: FontSlot, uri: Uri) {
        viewModelScope.launch {
            val result = repository.settingsStore.importUploadedFontForSlotWithStatus(slot, uri)
            val s = currentStrings()
            val lang = uiState.value.settings.language
            val message = result.fold(
                onSuccess = { outcome ->
                    if (outcome.alreadyExisted) {
                        when (lang) {
                            AppLanguage.BANGLA -> "এই ফন্টটি (${outcome.font.name}) ইতিমধ্যে যুক্ত আছে — সেটিই চালু করা হয়েছে।"
                            AppLanguage.URDU -> "یہ فونٹ (${outcome.font.name}) پہلے سے شامل ہے — وہی فعال کر دیا گیا ہے۔"
                            AppLanguage.ENGLISH -> "Font '${outcome.font.name}' is already added — activated it for you."
                        }
                    } else {
                        s.fontImportSuccess
                    }
                },
                onFailure = { s.fontImportError }
            )
            _snackbarMessages.tryEmit(message)
        }
    }

    fun deleteUploadedFont(fontId: String) {
        viewModelScope.launch { repository.settingsStore.deleteUploadedFont(fontId) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateHapticEnabled(enabled) }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateKeepScreenAwake(enabled) }
    }

    fun setTapToTranslateQuran(enabled: Boolean) {
        viewModelScope.launch { repository.settingsStore.updateTapToTranslateQuran(enabled) }
    }

    fun setQuranReadingMode(mode: QuranReadingMode) {
        viewModelScope.launch { repository.settingsStore.updateQuranReadingMode(mode) }
    }

    fun setDailyResetMode(mode: DailyResetMode) {
        viewModelScope.launch { repository.settingsStore.updateDailyResetMode(mode) }
    }

    fun setWaqtReminder(waqtId: String, enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.settingsStore.updateWaqtReminder(waqtId, enabled, hour, minute)
            val updated = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
            if (enabled) {
                val s = currentStrings()
                _snackbarMessages.tryEmit("${s.reminderSectionTitle}: ${s.save}")
            }
        }
    }

    fun resetTodayProgress() {
        viewModelScope.launch {
            repository.resetTodayProgress()
            _snackbarMessages.tryEmit(currentStrings().progressResetDone)
        }
    }

    fun signInWithGoogleCloud(uiContext: Context) {
        if (_cloudSyncState.value.isBusy) return
        viewModelScope.launch {
            _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = true)
            val result = cloudSyncRepository.signInWithGoogle(uiContext)
            val lang = uiState.value.settings.language
            result.fold(
                onSuccess = { user ->
                    val meta = cloudSyncRepository.fetchCloudBackupMeta().getOrNull()
                    val currentSettings = uiState.value.settings
                    val autoName = if (currentSettings.userDisplayName.isBlank() && user.displayName.isNotBlank()) user.displayName else null
                    val autoEmail = if (currentSettings.userEmail.isBlank() && user.email.isNotBlank()) user.email else null
                    val autoAvatar = if (currentSettings.userAvatarPath.isBlank() && user.photoUrl.isNotBlank()) {
                        withContext(Dispatchers.IO) {
                            com.example.util.AvatarStorageHelper.saveAvatarFromUrl(getApplication(), user.photoUrl)
                        }
                    } else {
                        null
                    }
                    if (autoName != null || autoEmail != null || !autoAvatar.isNullOrBlank()) {
                        repository.settingsStore.updateUserProfile(
                            displayName = autoName,
                            avatarPath = autoAvatar,
                            email = autoEmail
                        )
                    }

                    // Instant automatic sync on login — zero buttons required!
                    var syncSummary = ""
                    if (meta != null && (currentSettings.lastCloudSyncAtMs == 0L || meta.updatedAtMs >= currentSettings.lastCloudSyncAtMs)) {
                        val restoredOk = withContext(Dispatchers.IO) {
                            runCatching {
                                val backupJson = cloudSyncRepository.downloadCloudBackup().getOrNull()
                                    ?: return@runCatching false
                                val restoredSettings = repository.importBackupJson(
                                    rawJson = backupJson.toString(),
                                    onRestoreQuranState = { quranObj ->
                                        quranRepository.importUserStateJson(quranObj)
                                    },
                                    onRestoreNaykAamalState = { naykObj ->
                                        naykAamalStore.importAllJson(naykObj)
                                    }
                                ).getOrNull()
                                if (restoredSettings != null) {
                                    WazifaReminderScheduler.syncAllReminders(getApplication(), restoredSettings)
                                }
                                // Keep Google email/name populated if backup had them blank
                                val latest = repository.settingsStore.currentSettings()
                                val fixName = if (latest.userDisplayName.isBlank() && user.displayName.isNotBlank()) user.displayName else null
                                val fixEmail = if (latest.userEmail.isBlank() && user.email.isNotBlank()) user.email else null
                                if (fixName != null || fixEmail != null) {
                                    repository.settingsStore.updateUserProfile(displayName = fixName, email = fixEmail)
                                }
                                syncTodayStreakAndWidget()
                                repository.settingsStore.updateLastCloudSyncMs(System.currentTimeMillis())
                                true
                            }.getOrDefault(false)
                        }
                        if (restoredOk) {
                            syncSummary = when (lang) {
                                AppLanguage.BANGLA -> " • পূর্বের সব তথ্য অটো-সিঙ্ক হয়েছে"
                                AppLanguage.URDU -> " • پرانا ڈیٹا خودکار بحال ہو گیا"
                                AppLanguage.ENGLISH -> " • Previous data auto-synced"
                            }
                        }
                    } else {
                        // Brand new user or local is newer -> auto-upload immediately
                        val uploadedMs = withContext(Dispatchers.IO) {
                            runCatching {
                                val quranState = quranRepository.exportUserStateJson()
                                val naykState = naykAamalStore.exportAllJson()
                                val jsonStr = repository.exportBackupJson(
                                    quranState = quranState,
                                    naykAamalState = naykState
                                )
                                val rootJson = JSONObject(jsonStr)
                                val settingsSnap = repository.settingsStore.currentSettings()
                                val customCount = repository.customAmalsFlow.first().size
                                val counts = CloudBackupCounts(
                                    bookmarkCount = settingsSnap.ruhaniBookmarks.size + uiState.value.bookmarkIds.size + uiState.value.quran.bookmarks.size,
                                    noteCount = settingsSnap.ruhaniNotes.size,
                                    chillaCount = settingsSnap.chillaItems.size,
                                    duaCount = settingsSnap.personalDuas.size,
                                    customAmalCount = customCount
                                )
                                cloudSyncRepository.uploadCloudBackup(rootJson, counts).getOrNull()
                            }.getOrNull()
                        }
                        if (uploadedMs != null) {
                            repository.settingsStore.updateLastCloudSyncMs(uploadedMs)
                        }
                    }

                    // Keep Sheet analytics row up-to-date (deduplicated by email/deviceId)
                    runCatching {
                        val latestSettings = repository.settingsStore.currentSettings()
                        sheetAnalyticsRepository.syncReturningUserIfNeeded(latestSettings)
                    }

                    val freshMeta = cloudSyncRepository.fetchCloudBackupMeta().getOrNull() ?: meta
                    _cloudSyncState.value = _cloudSyncState.value.copy(
                        user = user,
                        isBusy = false,
                        remoteMeta = freshMeta
                    )
                    _snackbarMessages.tryEmit(
                        when (lang) {
                            AppLanguage.BANGLA -> "স্বাগতম, ${user.displayName.ifBlank { user.email }}$syncSummary"
                            AppLanguage.URDU -> "خوش آمدید، ${user.displayName.ifBlank { user.email }}$syncSummary"
                            AppLanguage.ENGLISH -> "Welcome, ${user.displayName.ifBlank { user.email }}$syncSummary"
                        }
                    )
                },
                onFailure = { err ->
                    _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = false)
                    val cancelled = err is androidx.credentials.exceptions.GetCredentialCancellationException
                    if (!cancelled) {
                        _snackbarMessages.tryEmit(
                            when (lang) {
                                AppLanguage.BANGLA -> "Google সাইন-ইন সম্পন্ন হয়নি (${err.localizedMessage ?: "পুনরায় চেষ্টা করুন"})"
                                AppLanguage.URDU -> "Google سائن ان مکمل نہیں ہو سکا"
                                AppLanguage.ENGLISH -> "Google Sign-In failed: ${err.localizedMessage ?: "Please try again"}"
                            }
                        )
                    }
                }
            )
        }
    }

    fun signOutGoogleCloud() {
        viewModelScope.launch {
            _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = true)
            cloudSyncRepository.signOut()
            _cloudSyncState.value = CloudSyncUiState()
            val lang = uiState.value.settings.language
            _snackbarMessages.tryEmit(
                when (lang) {
                    AppLanguage.BANGLA -> "Google অ্যাকাউন্ট থেকে সাইন আউট সম্পন্ন হয়েছে"
                    AppLanguage.URDU -> "Google اکاؤنٹ سے سائن آؤٹ ہو گیا"
                    AppLanguage.ENGLISH -> "Signed out of Google Cloud Sync"
                }
            )
        }
    }

    fun deleteGoogleCloudAccount() {
        if (_cloudSyncState.value.isBusy) return
        viewModelScope.launch {
            val lang = uiState.value.settings.language
            _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = true)
            val result = cloudSyncRepository.deleteAccountAndCloudData()
            result.fold(
                onSuccess = {
                    repository.settingsStore.updateLastCloudSyncMs(0L)
                    _cloudSyncState.value = CloudSyncUiState()
                    _snackbarMessages.tryEmit(
                        when (lang) {
                            AppLanguage.BANGLA -> "আপনার Google অ্যাকাউন্ট ও ক্লাউড ব্যাকআপ স্থায়ীভাবে মুছে ফেলা হয়েছে। ডিভাইসের অফলাইন আমল নিরাপদ আছে।"
                            AppLanguage.URDU -> "آپ کا Google اکاؤنٹ اور کلاؤڈ بیک اپ مستقل طور پر حذف ہو گیا ہے۔ ڈیوائس کا آف لائن ڈیٹا محفوظ ہے۔"
                            AppLanguage.ENGLISH -> "Cloud account and backup permanently deleted. Your offline data remains safe on this device."
                        }
                    )
                },
                onFailure = { err ->
                    _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = false)
                    val needsReauth = err is com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
                    _snackbarMessages.tryEmit(
                        when {
                            needsReauth && lang == AppLanguage.BANGLA -> "নিরাপত্তার জন্য প্রথমে সাইন আউট করে পুনরায় Google সাইন-ইন করুন, তারপর আবার মুছে ফেলুন।"
                            needsReauth && lang == AppLanguage.URDU -> "حفاظتی وجہ سے پہلے سائن آؤٹ کر کے دوبارہ Google سائن ان کریں، پھر اکاؤنٹ حذف کریں۔"
                            needsReauth -> "For security, please sign out, sign in with Google again, and retry deleting your account."
                            lang == AppLanguage.BANGLA -> "অ্যাকাউন্ট মুছে ফেলা যায়নি। ইন্টারনেট যাচাই করে আবার চেষ্টা করুন।"
                            lang == AppLanguage.URDU -> "اکاؤنٹ حذف نہیں ہو سکا۔ انٹرنیٹ چیک کر کے دوبارہ کوشش کریں۔"
                            else -> "Could not delete cloud account. Please check your connection and try again."
                        }
                    )
                }
            )
        }
    }

    fun syncNowToCloud() {
        if (_cloudSyncState.value.isBusy) return
        viewModelScope.launch {
            val lang = uiState.value.settings.language
            _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = true)
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val quranState = quranRepository.exportUserStateJson()
                    val naykState = naykAamalStore.exportAllJson()
                    val jsonStr = repository.exportBackupJson(
                        quranState = quranState,
                        naykAamalState = naykState
                    )
                    val rootJson = JSONObject(jsonStr)
                    val settings = repository.settingsStore.currentSettings()
                    val customCount = repository.customAmalsFlow.first().size
                    val counts = CloudBackupCounts(
                        bookmarkCount = settings.ruhaniBookmarks.size + uiState.value.bookmarkIds.size + uiState.value.quran.bookmarks.size,
                        noteCount = settings.ruhaniNotes.size,
                        chillaCount = settings.chillaItems.size,
                        duaCount = settings.personalDuas.size,
                        customAmalCount = customCount
                    )
                    cloudSyncRepository.uploadCloudBackup(rootJson, counts).getOrThrow()
                }
            }
            result.fold(
                onSuccess = { syncedAtMs ->
                    repository.settingsStore.updateLastCloudSyncMs(syncedAtMs)
                    val meta = cloudSyncRepository.fetchCloudBackupMeta().getOrNull()
                    _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = false, remoteMeta = meta)
                    _snackbarMessages.tryEmit(
                        when (lang) {
                            AppLanguage.BANGLA -> "সব আমল, বুকমার্ক ও নোট ক্লাউডে সেভ হয়েছে"
                            AppLanguage.URDU -> "تمام اعمال، بُک مارکس اور نوٹس کلاؤڈ پر محفوظ ہو گئے"
                            AppLanguage.ENGLISH -> "Cloud backup saved successfully"
                        }
                    )
                },
                onFailure = {
                    _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = false)
                    _snackbarMessages.tryEmit(
                        when (lang) {
                            AppLanguage.BANGLA -> "ক্লাউডে সেভ করা যায়নি, ইন্টারনেট যাচাই করুন"
                            AppLanguage.URDU -> "کلاؤڈ بیک اپ ناکام رہا"
                            AppLanguage.ENGLISH -> "Could not upload cloud backup"
                        }
                    )
                }
            )
        }
    }

    fun restoreFromCloud() {
        if (_cloudSyncState.value.isBusy) return
        viewModelScope.launch {
            val lang = uiState.value.settings.language
            _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = true)
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val backupJson = cloudSyncRepository.downloadCloudBackup().getOrThrow()
                        ?: error("No cloud backup found")
                    val restoredSettings = repository.importBackupJson(
                        rawJson = backupJson.toString(),
                        onRestoreQuranState = { quranObj ->
                            quranRepository.importUserStateJson(quranObj)
                        },
                        onRestoreNaykAamalState = { naykObj ->
                            naykAamalStore.importAllJson(naykObj)
                        }
                    ).getOrThrow()
                    if (restoredSettings != null) {
                        WazifaReminderScheduler.syncAllReminders(getApplication(), restoredSettings)
                    }
                    syncTodayStreakAndWidget()
                    repository.settingsStore.updateLastCloudSyncMs(System.currentTimeMillis())
                }
            }
            _cloudSyncState.value = _cloudSyncState.value.copy(isBusy = false)
            _snackbarMessages.tryEmit(
                if (result.isSuccess) {
                    when (lang) {
                        AppLanguage.BANGLA -> "Google ক্লাউড থেকে সব আমল ও বুকমার্ক পুনরুদ্ধার হয়েছে"
                        AppLanguage.URDU -> "کلاؤڈ سے تمام اعمال بحال ہو گئے"
                        AppLanguage.ENGLISH -> "Restored amals & bookmarks from Google Cloud"
                    }
                } else {
                    when (lang) {
                        AppLanguage.BANGLA -> "ক্লাউড রিস্টোর ব্যর্থ হয়েছে বা কোনো ব্যাকআপ পাওয়া যায়নি"
                        AppLanguage.URDU -> "کلاؤڈ سے بحالی ناکام رہی"
                        AppLanguage.ENGLISH -> "Cloud restore failed or no backup found"
                    }
                }
            )
        }
    }

    // --- v2.0 Power Features & Unified Tools Actions ---

    fun openGlobalSearch() {
        pushBackSnapshot()
        navState.value = navState.value.copy(showGlobalSearch = true)
    }

    fun closeGlobalSearch() {
        val prev = popBackSnapshotOrNull()
        navState.value = prev ?: navState.value.copy(showGlobalSearch = false)
    }

    fun openSurahKahf() {
        openQuranSurah(18, withTranslation = true)
    }

    fun completeOnboarding(enableAutoReminders: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.completeOnboarding()
            if (enableAutoReminders) {
                val s = repository.settingsFlow.first()
                val city = PrayerTimeCalculator.cityById(s.prayerCityId)
                val lat = s.gpsLatitude ?: city.latitude
                val lng = s.gpsLongitude ?: city.longitude
                val times = PrayerTimeCalculator.calculate(lat, lng, Calendar.getInstance())
                syncAutoHanafiReminders(times)
            }
        }
    }

    fun completeCoachTour() {
        viewModelScope.launch {
            repository.settingsStore.completeCoachTour()
        }
    }

    fun completeOnboardingWithProfile(
        displayName: String,
        avatarPath: String,
        phoneNumber: String,
        email: String,
        genderMode: UserGenderMode,
        enableAutoReminders: Boolean,
        enableNaykAamalReminder: Boolean,
        termsConsentAccepted: Boolean
    ) {
        viewModelScope.launch {
            repository.settingsStore.updateUserProfile(
                displayName = displayName,
                avatarPath = avatarPath,
                genderMode = genderMode,
                phoneNumber = phoneNumber,
                email = email.takeIf { it.isNotBlank() }
            )
            if (termsConsentAccepted) {
                repository.settingsStore.acceptTermsConsent()
            }
            val currentPalette = repository.settingsFlow.first().accentPalette
            if (genderMode == UserGenderMode.FEMALE) {
                repository.settingsStore.updateAccentPalette(com.example.data.model.AppAccentPalette.ROSE)
            } else if (genderMode == UserGenderMode.MALE && currentPalette == com.example.data.model.AppAccentPalette.ROSE) {
                repository.settingsStore.updateAccentPalette(com.example.data.model.AppAccentPalette.SAPPHIRE)
            }
            val current = repository.settingsFlow.first()
            repository.settingsStore.updateNaykAamalReminder(
                enabled = enableNaykAamalReminder,
                hour = current.naykAamalReminderHour,
                minute = current.naykAamalReminderMinute,
                useIshaOffset = current.naykAamalUseIshaOffset
            )
            repository.settingsStore.completeOnboarding()
            if (enableAutoReminders) {
                val s = repository.settingsFlow.first()
                val city = PrayerTimeCalculator.cityById(s.prayerCityId)
                val lat = s.gpsLatitude ?: city.latitude
                val lng = s.gpsLongitude ?: city.longitude
                val times = PrayerTimeCalculator.calculate(lat, lng, Calendar.getInstance())
                syncAutoHanafiReminders(times)
            } else {
                val updated = repository.settingsFlow.first()
                WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
            }
            val finalSettings = repository.settingsFlow.first()
            if (finalSettings.termsConsentAccepted) {
                sheetAnalyticsRepository.registerOrUpdateUser(finalSettings, true)
            }
        }
    }

    fun openNaykAamal(
        initialDateKey: String? = null,
        initialWaqtKey: String? = null
    ) {
        navState.value = navState.value.copy(
            selectedProfileId = null,
            highlightAmalId = null,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            showQiblaScreen = false,
            showStatsScreen = false,
            showGlobalSearch = false,
            showNaykAamalScreen = true,
            showNamazAhkamScreen = false,
            showHadithLibraryScreen = false,
            showUserProfileScreen = false,
            showFreeTasbih = false,
            activeQuranRequest = null,
            activeCounterAmalId = null,
            quickCounterAmal = null,
            focusSurahAmalId = null,
            naykAamalInitialDateKey = initialDateKey,
            naykAamalInitialWaqtKey = initialWaqtKey
        )
    }

    fun closeNaykAamal() {
        navState.value = navState.value.copy(
            showNaykAamalScreen = false,
            naykAamalInitialDateKey = null,
            naykAamalInitialWaqtKey = null
        )
    }

    fun openNamazAhkam() {
        navState.value = navState.value.copy(
            showNamazAhkamScreen = true,
            showHadithLibraryScreen = false,
            showNaykAamalScreen = false,
            showRuhaniIlaj = false,
            showQiblaScreen = false,
            showStatsScreen = false,
            showShajraScreen = false,
            selectedProfileId = null
        )
    }

    fun closeNamazAhkam() {
        val prev = popBackSnapshotOrNull()
        navState.value = prev ?: navState.value.copy(showNamazAhkamScreen = false)
    }

    fun openHadithLibrary() {
        pushBackSnapshot()
        navState.value = navState.value.copy(
            showHadithLibraryScreen = true,
            showNamazAhkamScreen = false,
            showNaykAamalScreen = false,
            showRuhaniIlaj = false,
            showQiblaScreen = false,
            showStatsScreen = false,
            showShajraScreen = false,
            showUserProfileScreen = false,
            selectedProfileId = null
        )
    }

    fun closeHadithLibrary() {
        val prev = popBackSnapshotOrNull()
        navState.value = prev ?: navState.value.copy(showHadithLibraryScreen = false)
    }

    fun openUserProfile() {
        pushBackSnapshot()
        navState.value = navState.value.copy(
            showUserProfileScreen = true,
            showNaykAamalScreen = false,
            showNamazAhkamScreen = false
        )
    }

    fun closeUserProfile() {
        val prev = popBackSnapshotOrNull()
        navState.value = prev ?: navState.value.copy(showUserProfileScreen = false)
    }

    fun openLibrarySector(sectorKey: String) {
        val effectiveSectorKey = if (
            sectorKey == "women" && uiState.value.settings.userGenderMode == UserGenderMode.MALE
        ) {
            "namaz_masala"
        } else {
            sectorKey
        }
        navState.value = navState.value.copy(
            activeTab = MainTab.LIBRARY,
            showUserProfileScreen = false,
            showRuhaniIlaj = false,
            showNaykAamalScreen = false,
            showNamazAhkamScreen = false,
            showHadithLibraryScreen = false,
            showQiblaScreen = false,
            showStatsScreen = false,
            showShajraScreen = false,
            selectedProfileId = null,
            ruhaniInitialSectorKey = effectiveSectorKey
        )
    }

    fun consumeInitialLibrarySector() {
        navState.value = navState.value.copy(ruhaniInitialSectorKey = null)
    }

    fun markWhatsNewSeen(versionCode: Int) {
        viewModelScope.launch {
            repository.settingsStore.markWhatsNewSeen(versionCode)
        }
    }

    fun namazAhkamStoreRef(): NamazAhkamStore = namazAhkamStore

    fun namazAhkamCatalog(): NamazAhkamCatalog = namazAhkamStore.loadCatalog()

    fun naykAamalStoreRef(): NaykAamalStore = naykAamalStore

    fun naykAamalCatalog(): NaykAamalCatalog = naykAamalStore.loadCatalog()

    private fun filterAiCandidatesForGender(
        items: List<RuhaniIlajItem>,
        catalog: RuhaniIlajCatalog,
        gender: UserGenderMode
    ): List<RuhaniIlajItem> {
        if (gender == UserGenderMode.FEMALE) return items
        val collectionMap = catalog.collections.associateBy { it.id }
        return items.filter { item ->
            val col = collectionMap[item.collectionId]
            if (col != null) {
                isBookAllowedForGender(col, gender)
            } else if (gender == UserGenderMode.FEMALE) {
                true
            } else {
                val idLow = "${item.collectionId} ${item.source}".lowercase()
                listOf("khawateen", "aurat", "mahila", "islami_bheno", "jannati_auratein", "gharelo_jhagron", "naam_rakhnay")
                    .none { idLow.contains(it) }
            }
        }
    }

    private suspend fun buildCrossBookReferenceBlock(query: String, gender: UserGenderMode): String {
        val clean = query.trim()
        if (clean.length < 2) return ""
        val normClean = clean.lowercase()
            .replace("য়", "য়")
            .replace("ড়", "ড়")
            .replace("ঢ়", "ঢ়")
        return runCatching {
            val namazHits = namazAhkamStore.search(
                query = clean,
                preferredGender = gender,
                includeOtherBook = false,
                limit = 4
            )
            val hadithHits = runCatching {
                hadithLibraryRepository.searchVerifiedEntriesForAi(clean, limit = 6)
            }.getOrDefault(emptyList())
            val asksAboutHadith = listOf("হাদিস", "হাদীস", "hadith", "হাদিস শরীফ", "বুখারী", "মুসলিম", "তিরমিযী", "আবু দাউদ", "মিশকাত", "সুনান")
                .any { normClean.contains(it) }
            val tokens = normClean
                .replace(Regex("[?,!।:;\"'()\\[\\]\\-]+"), " ")
                .split(Regex("\\s+"))
                .filter { it.length >= 2 }
            val deck = naykAamalStore.loadCatalog().deckFor(gender)
            val naykHits = if (tokens.isEmpty()) emptyList() else {
                deck.items.mapNotNull { item ->
                    val hay = item.text.lowercase()
                        .replace("য়", "য়")
                        .replace("ড়", "ড়")
                        .replace("ঢ়", "ঢ়")
                    val score = tokens.count { hay.contains(it) }
                    if (score > 0) item to score else null
                }
                    .sortedByDescending { it.second }
                    .take(4)
                    .map { it.first }
            }

            // Shajra-e-Aliya Razawiyyah Qadiriyyah context when requested
            val wantsShajra = listOf("শাজারা", "সজরা", "শাজরা", "shajra", "কাদেরীয়া", "কাদেরিয়া", "মাশায়েখ")
                .any { normClean.contains(it) }
            val shajraDoc = uiState.value.shajraDocument

            // Hijri month / special-date amals from HijriDateAmalEngine
            val monthPairs = listOf(
                1 to listOf("মুহাররম", "মহরম", "আশুরা", "muharram", "ashura"),
                2 to listOf("সফর", "safar"),
                3 to listOf("রবিউল আউয়াল", "মিলাদ", "rabiul awwal"),
                4 to listOf("রবিউস সানি", "রবিউল আখির", "গিয়ারভী", "rabiul akhir"),
                5 to listOf("জমাদিউল আউয়াল", "জুমাদাল উলা", "jamadi"),
                6 to listOf("জমাদিউস সানি", "জমাদিউল উখরা"),
                7 to listOf("রজব", "মিরাজ", "মেরাজ", "rajab"),
                8 to listOf("শাবান", "শবে বরাত", "shaban"),
                9 to listOf("রমযান", "রমজান", "শবে কদর", "তারাবীহ", "ramadan"),
                10 to listOf("শাওয়াল", "ঈদুল ফিতর", "shawwal"),
                11 to listOf("যিলকদ", "জিলকদ", "zilqad"),
                12 to listOf("যিলহজ", "জিলহজ", "কুরবানী", "কোরবানী", "আরাফা", "হজ্জ", "zilhajj")
            )
            val matchedMonths = monthPairs.mapNotNull { (m, cues) ->
                if (cues.any { normClean.contains(it) }) m else null
            }.distinct().take(2)

            val taharahHits = if (tokens.isEmpty()) emptyList() else {
                com.example.data.model.TaharahKitabBank.RULES.mapNotNull { rule ->
                    val hay = "${rule.titleBn} ${rule.summaryBn} ${rule.stepsBn.joinToString(" ")} ${rule.sourceBn}"
                        .lowercase()
                        .replace("য়", "য়")
                        .replace("ড়", "ড়")
                        .replace("ঢ়", "ঢ়")
                    val score = tokens.count { hay.contains(it) }
                    if (score > 0) rule to score else null
                }
                    .sortedByDescending { it.second }
                    .take(3)
                    .map { it.first }
            }

            val quranQueryTokens = extractQuranSearchKeywords(normClean, tokens)
            val currentSettings = uiState.value.settings
            val quranHits = if (quranQueryTokens.isNotEmpty()) {
                val collected = mutableListOf<QuranSearchResult>()
                val seenKeys = mutableSetOf<String>()
                for (qToken in quranQueryTokens) {
                    val hits = runCatching {
                        quranRepository.searchQuranAndTafsir(
                            query = qToken,
                            quranLang = currentSettings.language,
                            tafsirLang = currentSettings.tafsirLanguage,
                            maxResults = 3
                        )
                    }.getOrDefault(emptyList())
                    for (hit in hits) {
                        val key = "${hit.surahNumber}:${hit.ayahNumber}"
                        if (seenKeys.add(key)) {
                            collected.add(hit)
                            if (collected.size >= 4) break
                        }
                    }
                    if (collected.size >= 4) break
                }
                collected
            } else emptyList()

            val combinedHadithHits = if (hadithHits.size >= 4 || quranQueryTokens.isEmpty()) {
                hadithHits
            } else {
                val seen = hadithHits.map { it.hadithId }.toMutableSet()
                val merged = hadithHits.toMutableList()
                for (tok in quranQueryTokens) {
                    val more = runCatching {
                        hadithLibraryRepository.searchVerifiedEntriesForAi(tok, limit = 4)
                    }.getOrDefault(emptyList())
                    for (m in more) {
                        if (seen.add(m.hadithId)) {
                            merged.add(m)
                            if (merged.size >= 6) break
                        }
                    }
                    if (merged.size >= 6) break
                }
                merged
            }

            if (namazHits.isEmpty() && naykHits.isEmpty() && taharahHits.isEmpty() && combinedHadithHits.isEmpty() && quranHits.isEmpty() && !asksAboutHadith && !wantsShajra && matchedMonths.isEmpty()) {
                return@runCatching ""
            }
            buildString {
                if (quranHits.isNotEmpty()) {
                    append("কুরআনুল কারীম ও তাফসীর সিরাতুল জিনান (যাচাইকৃত):\n")
                    quranHits.forEach { qHit ->
                        val sName = com.example.data.model.QuranReferenceExtractor.surahNameBn(qHit.surahNumber)
                            ?: "সূরা #${qHit.surahNumber}"
                        append("• [সূরা $sName (${qHit.surahNumber}:${qHit.ayahNumber})]\n")
                        if (qHit.arabicText.isNotBlank()) append("  মূল আয়াত: ${qHit.arabicText.take(360)}\n")
                        if (qHit.translationText.isNotBlank()) append("  কানযুল ঈমান: ${qHit.translationText.take(320)}\n")
                        qHit.tafsirSnippet?.takeIf { it.isNotBlank() }?.let { tafsir ->
                            append("  তাফসীর: ${tafsir.take(320)}\n")
                        }
                    }
                }
                if (combinedHadithHits.isNotEmpty()) {
                    if (isNotEmpty()) append("\n")
                    append("যাচাইকৃত হাদিস লাইব্রেরি এন্ট্রি (সরাসরি ইম্পোর্টকৃত):\n")
                    combinedHadithHits.forEach { h ->
                        val volPage = listOfNotNull(
                            h.volume.takeIf { it.isNotBlank() }?.let { "খণ্ড $it" },
                            h.page.takeIf { it.isNotBlank() }?.let { "পৃষ্ঠা $it" }
                        ).joinToString(", ")
                        val meta = buildString {
                            append(h.collectionNameBn.ifBlank { h.collectionId })
                            if (h.hadithNumber.isNotBlank()) append(", হাদিস নং ${h.hadithNumber}")
                            if (volPage.isNotBlank()) append(", $volPage")
                            if (h.narrator.isNotBlank()) append(", রাবী: ${h.narrator}")
                            if (h.chapterId.isNotBlank()) append(", অধ্যায়: ${h.chapterId}")
                            if (h.babId.isNotBlank()) append(", বাব: ${h.babId}")
                            if (h.grading.isNotBlank()) append(", তাহকীক: ${h.grading}${h.gradingSource.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""}")
                        }
                        append("• [$meta]\n")
                        if (h.arabicText.isNotBlank()) append("  মূল আরবি: ${h.arabicText.take(400)}\n")
                        val tr = h.banglaTranslation.ifBlank { h.urduTranslation }.ifBlank { h.sharh }
                        if (tr.isNotBlank()) append("  অনুবাদ: ${tr.take(420)}\n")
                        if (h.sharh.isNotBlank() && h.sharh != tr) {
                            append("  ইংরেজি অনুবাদ: ${h.sharh.take(320)}\n")
                        }
                    }
                } else if (asksAboutHadith) {
                    if (isNotEmpty()) append("\n")
                    append("হাদিস লাইব্রেরি স্ট্যাটাস: এই ডিভাইসে এখনো কোনো যাচাইকৃত মূল হাদিস গ্রন্থ ইম্পোর্ট করা হয়নি। তাই নিশ্চিত না হয়ে কোনো হাদিস নম্বর, সনদ বা তাহকীক/গ্রেডিং বানিয়ে লিখবেন না; প্রয়োজন হলে বিনীতভাবে তা জানিয়ে দিন।\n")
                }
                if (taharahHits.isNotEmpty()) {
                    if (isNotEmpty()) append("\n")
                    append("কাপড় পাক ও তাহারাত কিতাব (পৃথক রিসালা):\n")
                    taharahHits.forEach { rule ->
                        append("• [${rule.titleBn}]: ${rule.summaryBn} (${rule.stepsBn.joinToString(" | ").take(380)}) [সূত্র: ${rule.sourceBn}]\n")
                    }
                }
                if (namazHits.isNotEmpty()) {
                    if (isNotEmpty()) append("\n")
                    append("নামাযের আহকাম ও মাসায়েল (হানাফী) কিতাব:\n")
                    namazHits.forEach { hit ->
                        append("• [${hit.book.title} — ${hit.chapter.title} / ${hit.section.heading}]: ${hit.snippet.take(420)}\n")
                    }
                }
                if (naykHits.isNotEmpty()) {
                    if (isNotEmpty()) append("\n")
                    append("নেক আমল পুস্তিকা (${deck.title}):\n")
                    naykHits.forEach { item ->
                        append("• #${item.number} (${item.stage}): ${item.text.take(300)}\n")
                    }
                }
                if (wantsShajra && shajraDoc != null) {
                    if (isNotEmpty()) append("\n")
                    append("শাজারা-এ-আলিয়া কাদেরীয়া রযভীয়া (${shajraDoc.couplets.size}টি বয়েত):\n")
                    shajraDoc.couplets.take(8).forEach { c ->
                        val preview = c.bn.ifBlank { c.ur }.take(180)
                        append("• বয়েত ${c.number}: $preview\n")
                    }
                }
                matchedMonths.forEach { m ->
                    val guide = com.example.util.HijriDateAmalEngine.guideForMonth(m)
                    if (isNotEmpty()) append("\n")
                    append("ইসলামী মাস গাইড (${guide.titleBn} — ${guide.titleUr}):\n")
                    append("• মূল আমল: ${guide.noteBn}\n")
                    guide.specialDaysBn.forEach { (day, label) ->
                        append("• তারিখ $day: $label\n")
                    }
                }
            }.trim()
        }.getOrDefault("")
    }

    private fun extractQuranSearchKeywords(normClean: String, tokens: List<String>): List<String> {
        val stopWords = setOf(
            "কুরআন", "কোরআন", "কুরআনে", "আয়াত", "আয়াত", "সূরা", "সুরা", "তাফসীর", "তাফসির",
            "হাদিস", "হাদীস", "সম্পর্কে", "বলুন", "বলেন", "কী", "কি", "কিভাবে", "কীভাবে", "হয়", "হবে",
            "কেন", "কোন", "কত", "নম্বর", "থেকে", "এবং", "জানতে", "চাই", "আমল", "দোয়া", "দোয়া",
            "বই", "কিতাব", "জন্য", "নিয়ম", "নিয়ম", "পদ্ধতি", "ফজিলত", "ফযীলত", "করে", "করব",
            "উত্তর", "বাংলায়", "ইংরেজিতে", "উর্দুতে", "রেফারেন্স", "সূত্র",
            "quran", "ayah", "surah", "tafsir", "hadith", "about", "what", "does", "say", "the",
            "and", "for", "with", "from", "this", "that", "please", "give", "explain", "tell",
            "english", "bangla", "urdu", "hindi", "arabic", "reference", "references", "reply", "answer"
        )
        val crossLingualMap = mapOf(
            "prayer" to "নামায", "salat" to "নামায", "namaz" to "নামায", "نماز" to "নামায",
            "fasting" to "রোযা", "roza" to "রোযা", "ramadan" to "রমযান", "روزہ" to "রোযা",
            "patience" to "ধৈর্য", "sabr" to "ধৈর্য", "صبر" to "ধৈর্য",
            "parents" to "পিতা-মাতা", "mother" to "মাতা", "father" to "পিতা", "والدین" to "পিতা-মাতা",
            "zakat" to "যাকাত", "charity" to "দান", "sadaqah" to "সদকা",
            "rizq" to "রিযিক", "sustenance" to "রিযিক", "رزق" to "রিযিক",
            "mercy" to "রহমত", "forgive" to "ক্ষমা", "forgiveness" to "ক্ষমা", "tawbah" to "তাওবা",
            "travel" to "সফর", "safar" to "সফর", "sleep" to "ঘুম", "fear" to "ভয়",
            "knowledge" to "জ্ঞান", "ilm" to "ইলম", "marriage" to "বিবাহ", "nikah" to "নিকাহ",
            "dua" to "দোয়া", "supplication" to "দোয়া", "wudu" to "অযু", "ghusl" to "গোসল",
            "funeral" to "জানাযা", "janaza" to "জানাযা", "death" to "মৃত্যু", "grave" to "কবর",
            "debt" to "ঋণ", "headache" to "মাথা", "fever" to "জ্বর", "paradise" to "জান্নাত"
        )
        val result = linkedSetOf<String>()
        for ((key, mapped) in crossLingualMap) {
            if (normClean.contains(key)) {
                result.add(mapped)
            }
        }
        tokens
            .filter { it.length >= 3 && it !in stopWords }
            .sortedByDescending { it.length }
            .forEach { result.add(it) }
        return result.take(3)
    }

    private suspend fun buildSupportingQuranHadithBlock(query: String): String {
        val clean = query.trim()
        if (clean.length < 3) return ""
        val normClean = clean.lowercase()
            .replace("য়", "য়")
            .replace("ড়", "ড়")
            .replace("ঢ়", "ঢ়")
        val tokens = normClean
            .replace(Regex("[?,!।:;\"'()\\[\\]\\-]+"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 }
        return runCatching {
            val quranTokens = extractQuranSearchKeywords(normClean, tokens)
            val initialHadithHits = runCatching {
                hadithLibraryRepository.searchVerifiedEntriesForAi(clean, limit = 3)
            }.getOrDefault(emptyList())
            val hadithHits = if (initialHadithHits.isNotEmpty() || quranTokens.isEmpty()) {
                initialHadithHits
            } else {
                quranTokens.firstNotNullOfOrNull { tok ->
                    runCatching {
                        hadithLibraryRepository.searchVerifiedEntriesForAi(tok, limit = 3)
                    }.getOrNull()?.takeIf { it.isNotEmpty() }
                }.orEmpty()
            }
            val quranHits = if (quranTokens.isNotEmpty()) {
                val collected = mutableListOf<QuranSearchResult>()
                val seen = mutableSetOf<String>()
                for (qTok in quranTokens) {
                    val hits = runCatching {
                        quranRepository.searchQuranAndTafsir(
                            query = qTok,
                            quranLang = uiState.value.settings.language,
                            tafsirLang = uiState.value.settings.tafsirLanguage,
                            maxResults = 2
                        )
                    }.getOrDefault(emptyList())
                    for (h in hits) {
                        if (seen.add("${h.surahNumber}:${h.ayahNumber}")) {
                            collected.add(h)
                            if (collected.size >= 3) break
                        }
                    }
                    if (collected.size >= 3) break
                }
                collected
            } else emptyList()
            if (hadithHits.isEmpty() && quranHits.isEmpty()) return@runCatching ""
            buildString {
                if (quranHits.isNotEmpty()) {
                    append("সহায়ক কুরআন ও তাফসীর সিরাতুল জিনান সূত্র:\n")
                    quranHits.forEach { qHit ->
                        val sName = com.example.data.model.QuranReferenceExtractor.surahNameBn(qHit.surahNumber)
                            ?: "সূরা #${qHit.surahNumber}"
                        append("• [সূরা $sName (${qHit.surahNumber}:${qHit.ayahNumber})]: ${qHit.arabicText.take(260)} | ${qHit.translationText.take(240)}\n")
                    }
                }
                if (hadithHits.isNotEmpty()) {
                    if (isNotEmpty()) append("\n")
                    append("সহায়ক হাদিস লাইব্রেরি সূত্র:\n")
                    hadithHits.forEach { h ->
                        val tr = h.banglaTranslation.ifBlank { h.urduTranslation }.ifBlank { h.sharh }
                        append("• [${h.collectionNameBn} #${h.hadithNumber}]: ${h.arabicText.take(240)} | ${tr.take(260)}\n")
                    }
                }
            }.trim()
        }.getOrDefault("")
    }

    fun naykAamalTodayProgress(gender: UserGenderMode): Pair<Int, Int> {
        val deck = naykAamalStore.loadCatalog().deckFor(gender)
        val daily = deck.itemsByFrequency(NaykAamalFrequency.DAILY)
        val answers = naykAamalStore.getAnswers(gender, NaykAamalFrequency.DAILY)
        val done = daily.count { answers[it.number] == NaykAamalAnswer.DONE }
        return done to daily.size
    }

    fun previewGenderTheme(mode: UserGenderMode) {
        viewModelScope.launch {
            repository.settingsStore.updateUserProfile(genderMode = mode)
        }
    }

    fun updateUserProfile(
        displayName: String? = null,
        avatarPath: String? = null,
        genderMode: UserGenderMode? = null,
        phoneNumber: String? = null,
        email: String? = null,
        birthDate: String? = null,
        city: String? = null,
        profession: String? = null,
        bio: String? = null
    ) {
        viewModelScope.launch {
            repository.settingsStore.updateUserProfile(
                displayName = displayName,
                avatarPath = avatarPath,
                genderMode = genderMode,
                phoneNumber = phoneNumber,
                email = email,
                birthDate = birthDate,
                city = city,
                profession = profession,
                bio = bio
            )
            val updated = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
            if (updated.termsConsentAccepted) {
                sheetAnalyticsRepository.registerOrUpdateUser(updated, true)
            }
            _snackbarMessages.tryEmit("প্রোফাইল সংরক্ষিত হয়েছে")
        }
    }

    fun acceptConsentAndSyncSheet() {
        viewModelScope.launch {
            repository.settingsStore.acceptTermsConsent()
            val updated = repository.settingsFlow.first()
            val synced = runCatching {
                sheetAnalyticsRepository.registerOrUpdateUser(updated, consentAccepted = true)
            }.getOrDefault(false)
            val msg = when (updated.language) {
                AppLanguage.URDU -> if (synced) "پروفائل گوگل شیٹ سے سنک ہو گیا" else "رضامندی محفوظ ہو گئی — آن لائن ہونے پر سنک ہو جائے گا"
                AppLanguage.ENGLISH -> if (synced) "Consent saved and profile synced to Sheet" else "Consent saved — will sync once online"
                else -> if (synced) "সম্মতি সংরক্ষিত ও গুগল শিটে প্রোফাইল যুক্ত হয়েছে" else "সম্মতি সংরক্ষিত হয়েছে — অনলাইন হলে স্বয়ংক্রিয়ভাবে যুক্ত হবে"
            }
            _snackbarMessages.tryEmit(msg)
        }
    }

    fun setPostPrayerZikrReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setPostPrayerZikrReminderEnabled(enabled)
            WazifaReminderScheduler.syncAllReminders(getApplication(), repository.settingsFlow.first())
        }
    }

    fun setTahajjudReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setTahajjudReminderEnabled(enabled)
            WazifaReminderScheduler.syncAllReminders(getApplication(), repository.settingsFlow.first())
        }
    }

    fun setMakruhAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setMakruhAlertEnabled(enabled)
            WazifaReminderScheduler.syncAllReminders(getApplication(), repository.settingsFlow.first())
        }
    }

    fun setNightSurahsReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setNightSurahsReminderEnabled(enabled)
            WazifaReminderScheduler.syncAllReminders(getApplication(), repository.settingsFlow.first())
        }
    }

    fun setEarlySleepReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setEarlySleepReminderEnabled(enabled)
            WazifaReminderScheduler.syncAllReminders(getApplication(), repository.settingsFlow.first())
        }
    }

    fun setAzanSoundMode(mode: AzanSoundMode) {
        viewModelScope.launch {
            repository.settingsStore.setAzanSoundMode(mode)
            WazifaReminderScheduler.syncAllReminders(getApplication(), repository.settingsFlow.first())
        }
    }

    fun setWaqtEndWarningEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setWaqtEndWarningEnabled(enabled)
            WazifaReminderScheduler.syncAllReminders(getApplication(), repository.settingsFlow.first())
        }
    }

    fun setPreSunriseAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setPreSunriseAlertEnabled(enabled)
            WazifaReminderScheduler.syncAllReminders(getApplication(), repository.settingsFlow.first())
        }
    }

    fun setIshraqAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setIshraqAlertEnabled(enabled)
            WazifaReminderScheduler.syncAllReminders(getApplication(), repository.settingsFlow.first())
        }
    }


    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setAppLockEnabled(enabled)
        }
    }

    fun setAiCloudEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setAiCloudEnabled(enabled)
            _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
                isOnlineAvailable = enabled && ruhaniAiChatService.isOnlineAiReady()
            )
        }
    }

    fun setAiIncludeProfileMemory(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setAiIncludeProfileMemory(enabled)
        }
    }

    fun setAiAllowHistoryContext(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setAiAllowHistoryContext(enabled)
        }
    }

    fun setAiStrictSourceLock(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setAiStrictSourceLock(enabled)
        }
    }

    fun clearAllAiDataFromPrivacyDashboard() {
        aiChatJob?.cancel()
        aiChatJob = null
        scopedAiChatJob?.cancel()
        scopedAiChatJob = null
        scopedMessagesByKey.clear()
        aiSessionsById.clear()
        aiSessionTitles.clear()
        val freshId = "chat_${System.currentTimeMillis()}"
        aiSessionsById[freshId] = StoredChatSession(freshId, "", System.currentTimeMillis(), emptyList())
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            activeSessionId = freshId,
            messages = emptyList(),
            sessions = buildAiSessionSummaries(),
            userMemories = emptyList(),
            isGenerating = false
        )
        _scopedAiChat.value = _scopedAiChat.value.copy(
            messages = emptyList(),
            isGenerating = false
        )
        viewModelScope.launch {
            persistAiChatSessions()
            persistAiMemories(emptyList())
            persistScopedAiChats()
            runCatching {
                val legacyFile = java.io.File(getApplication<Application>().filesDir, "ruhani_ai_chat_history.json")
                if (legacyFile.exists()) legacyFile.delete()
                val scopedFile = java.io.File(getApplication<Application>().filesDir, "ruhani_scoped_ai_chats_v1.json")
                if (scopedFile.exists()) scopedFile.delete()
            }
        }
        val lang = uiState.value.settings.language
        _snackbarMessages.tryEmit(
            when (lang) {
                AppLanguage.BANGLA -> "সব এআই চ্যাট হিস্ট্রি ও মেমোরি মুছে ফেলা হয়েছে"
                AppLanguage.URDU -> "تمام اے آئی ہسٹری اور میموری صاف کر دی گئی"
                AppLanguage.ENGLISH -> "All AI chat history and memories cleared"
            }
        )
    }

    fun checkContentUpdatesFromManifest() {
        if (_isCheckingContentUpdate.value) return
        val lang = uiState.value.settings.language
        _isCheckingContentUpdate.value = true
        _contentUpdateStatus.value = null
        viewModelScope.launch {
            val result = ruhaniRepository.checkAndApplyContentUpdate()
            repository.settingsStore.setLastContentUpdateCheckMs(System.currentTimeMillis())
            _contentUpdateStatus.value = when (result) {
                is com.example.data.repository.RuhaniIlajRepository.ContentUpdateResult.Updated -> when (lang) {
                    AppLanguage.BANGLA -> "নতুন কন্টেন্ট যুক্ত হয়েছে (v${result.newVersion}, +${result.addedItems} অংশ)" +
                        (if (result.notesBn.isNotBlank()) " — ${result.notesBn}" else "")
                    AppLanguage.URDU -> "نیا مواد شامل ہو گیا (v${result.newVersion}, +${result.addedItems} حصے)"
                    AppLanguage.ENGLISH -> "Updated to v${result.newVersion} (+${result.addedItems} new entries)"
                }
                is com.example.data.repository.RuhaniIlajRepository.ContentUpdateResult.UpToDate -> when (lang) {
                    AppLanguage.BANGLA -> "আপনার লাইব্রেরি সর্বশেষ সংস্করণে (v${result.currentVersion}) আছে"
                    AppLanguage.URDU -> "لائبریری تازہ ترین ورژن (v${result.currentVersion}) پر ہے"
                    AppLanguage.ENGLISH -> "Your library is already up to date (v${result.currentVersion})"
                }
                is com.example.data.repository.RuhaniIlajRepository.ContentUpdateResult.Failed -> when (lang) {
                    AppLanguage.BANGLA -> "আপাতত অফলাইনে বা সার্ভার পাওয়া যায়নি; স্থানীয় কিতাব স্বাভাবিকভাবে চলবে।"
                    AppLanguage.URDU -> "آف لائن ہے یا سرور دستیاب نہیں؛ مقامی کتب دستیاب ہیں۔"
                    AppLanguage.ENGLISH -> "Offline or server unavailable; local catalog remains fully active."
                }
            }
            _isCheckingContentUpdate.value = false
        }
    }

    fun updateNaykAamalReminder(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        useIshaOffset: Boolean
    ) {
        viewModelScope.launch {
            repository.settingsStore.updateNaykAamalReminder(
                enabled = enabled,
                hour = hour,
                minute = minute,
                useIshaOffset = useIshaOffset
            )
            val updated = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
        }
    }

    fun recordMissedCheckIn(dateKey: String, reason: MissedReasonType, note: String) {
        viewModelScope.launch {
            repository.settingsStore.recordMissedCheckIn(dateKey, reason, note)
            val updated = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
        }
    }

    fun markCheckInPromptDismissed(dateKey: String) {
        viewModelScope.launch {
            repository.settingsStore.markCheckInPromptDate(dateKey)
        }
    }

    fun updateSistersPrivateLog(transform: (SistersPrivateLog) -> SistersPrivateLog) {
        viewModelScope.launch {
            repository.settingsStore.updateSistersPrivateLog(transform)
            val updated = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
        }
    }

    fun shouldShowTwoDayCheckIn(settings: AppSettings): Boolean {
        if (settings.userGenderMode == UserGenderMode.FEMALE && settings.sistersPrivateLog.pauseActive) {
            return false
        }
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val todayKey = fmt.format(cal.time)
        // Frequency cap: never prompt more than once every 3 days
        val lastPrompt = settings.lastCheckInPromptDate
        if (lastPrompt.isNotBlank()) {
            val lastDate = runCatching { fmt.parse(lastPrompt) }.getOrNull()
            if (lastDate != null) {
                val diffDays = ((cal.timeInMillis - lastDate.time) / (24L * 60L * 60L * 1000L))
                if (diffDays < 3L) return false
            }
        }
        // Only prompt when BOTH yesterday AND day-before-yesterday had zero activity
        val history = settings.dailyAmalHistory
        if (history.isEmpty()) return false // brand-new user with no history yet
        val yCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val y2Cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -2) }
        val yKey = fmt.format(yCal.time)
        val y2Key = fmt.format(y2Cal.time)
        if ((history[todayKey] ?: 0) > 0) return false
        val excused = settings.excusedDatesForStreak
        val yMissed = (history[yKey] ?: 0) == 0 && yKey !in excused
        val y2Missed = (history[y2Key] ?: 0) == 0 && y2Key !in excused
        return yMissed && y2Missed
    }

    fun syncAutoHanafiReminders(prayerTimes: DailyPrayerTimes) {
        viewModelScope.launch {
            repository.settingsStore.syncAllWaqtRemindersFromMinutes(
                fajrMin = prayerTimes.fajrMinutes,
                zuhrMin = prayerTimes.zuhrMinutes,
                asrMin = prayerTimes.asrMinutes,
                maghribMin = prayerTimes.maghribMinutes,
                ishaMin = prayerTimes.ishaMinutes,
                enableAll = true
            )
            val updated = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
            val lang = updated.language
            _snackbarMessages.tryEmit(
                when (lang) {
                    AppLanguage.BANGLA -> "৫ ওয়াক্ত ও জুমআর রিমাইন্ডার আপনার শহরের হানাফী সময় অনুযায়ী সেট হয়েছে"
                    AppLanguage.URDU -> "پانچوں نمازوں اور جمعہ کی یاددہانی حنفی اوقات کے مطابق سیٹ ہو گئی"
                    AppLanguage.ENGLISH -> "All 5 Waqt & Jummah reminders synced to Hanafi prayer times"
                }
            )
        }
    }

    fun setElderFriendlyMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setElderFriendlyMode(enabled)
            val lang = uiState.value.settings.language
            _snackbarMessages.tryEmit(
                if (enabled) {
                    if (lang == AppLanguage.ENGLISH) "Elder-Friendly Mode enabled (Large Text)" else "মুরব্বী মোড চালু হয়েছে, অক্ষর বড় ও স্পষ্ট করা হয়েছে"
                } else {
                    if (lang == AppLanguage.ENGLISH) "Standard text size restored" else "সাধারণ ফন্ট সাইজ ফিরে এসেছে"
                }
            )
        }
    }

    fun setSafarMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setSafarMode(enabled)
        }
    }

    fun addChillaItem(title: String, totalDays: Int, targetCountPerDay: Int, note: String) {
        viewModelScope.launch {
            repository.settingsStore.addChillaItem(title, totalDays, targetCountPerDay, note)
            _snackbarMessages.tryEmit("চিল্লা ট্র্যাকার শুরু হয়েছে: $title")
        }
    }

    fun startChillaFromRuhaniItem(item: RuhaniIlajItem) {
        addChillaItem(
            title = item.title,
            totalDays = 40,
            targetCountPerDay = item.countTarget.coerceAtLeast(1),
            note = item.source
        )
    }

    fun toggleChillaToday(chillaId: String) {
        viewModelScope.launch {
            repository.settingsStore.toggleChillaToday(chillaId, AmalStreakCalculator.todayDateKey())
        }
    }

    fun deleteChillaItem(chillaId: String) {
        viewModelScope.launch {
            repository.settingsStore.deleteChillaItem(chillaId)
        }
    }

    fun updateChillaDayNote(chillaId: String, dayNumber: Int, note: String) {
        viewModelScope.launch {
            repository.settingsStore.updateChillaDayNote(chillaId, dayNumber, note)
            val lang = uiState.value.settings.language
            _snackbarMessages.tryEmit(
                when (lang) {
                    AppLanguage.URDU -> "چلہ دن ${formatDigits(dayNumber, lang)} کا نوٹ محفوظ ہو گیا"
                    AppLanguage.ENGLISH -> "Day $dayNumber reflection note saved"
                    else -> "চিল্লার ${formatDigits(dayNumber, lang)}তম দিনের নোট সংরক্ষিত হয়েছে"
                }
            )
        }
    }

    fun addPersonalDua(title: String, forWhom: String, note: String) {
        viewModelScope.launch {
            repository.settingsStore.addPersonalDua(title, forWhom, note)
            _snackbarMessages.tryEmit("ব্যক্তিগত দোয়া সংরক্ষিত হয়েছে")
        }
    }

    fun addRuhaniItemToPersonalDua(item: RuhaniIlajItem) {
        viewModelScope.launch {
            val lang = uiState.value.settings.language
            val incomingNorm = AmalLinkHelper.normalizeText(item.title)
            val alreadyExists = uiState.value.settings.personalDuas.any {
                AmalLinkHelper.normalizeText(it.title) == incomingNorm && incomingNorm.isNotEmpty()
            }
            if (alreadyExists) {
                _snackbarMessages.tryEmit(
                    when (lang) {
                        AppLanguage.URDU -> "یہ دعا پہلے ہی ذاتی دعا بورڈ میں موجود ہے: ${item.title}"
                        AppLanguage.ENGLISH -> "Already in Personal Dua Board: ${item.title}"
                        else -> "এই দোয়াটি আগে থেকেই ব্যক্তিগত দোয়া বোর্ডে রয়েছে: ${item.title}"
                    }
                )
                return@launch
            }
            val noteText = buildString {
                if (item.arabic.isNotBlank()) append(item.arabic.take(220))
                if (item.body.isNotBlank()) {
                    if (isNotEmpty()) append("\n")
                    append(item.body.take(180))
                }
            }
            repository.settingsStore.addPersonalDua(
                title = item.title,
                forWhom = item.source.ifBlank { item.collectionId },
                note = noteText
            )
            _snackbarMessages.tryEmit(
                when (lang) {
                    AppLanguage.URDU -> "ذاتی دعا بورڈ میں شامل ہو گیا: ${item.title}"
                    AppLanguage.ENGLISH -> "Added to Personal Dua Board: ${item.title}"
                    else -> "ব্যক্তিগত দোয়া বোর্ডে যোগ হয়েছে: ${item.title}"
                }
            )
        }
    }

    fun togglePersonalDuaPrayed(duaId: String) {
        viewModelScope.launch {
            repository.settingsStore.togglePersonalDuaPrayed(duaId)
        }
    }

    fun deletePersonalDua(duaId: String) {
        viewModelScope.launch {
            repository.settingsStore.deletePersonalDua(duaId)
        }
    }

    fun updateQazaCounts(counts: QazaNamazCounts) {
        viewModelScope.launch {
            repository.settingsStore.updateQazaCounts(counts)
        }
    }

    fun setKhatamGoalDays(days: Int) {
        viewModelScope.launch {
            repository.settingsStore.setKhatamGoalDays(days)
        }
    }

    fun setSelectedQariId(qariId: String) {
        viewModelScope.launch {
            repository.settingsStore.setSelectedQariId(qariId)
            _snackbarMessages.tryEmit("ক্বারী নির্বাচিত হয়েছে")
        }
    }

    fun updateQuizBestScore(score: Int) {
        viewModelScope.launch {
            repository.settingsStore.updateQuizBestScore(score)
        }
    }

    fun recordQuizRoundResult(answeredDelta: Int, correctDelta: Int, roundScore: Int) {
        viewModelScope.launch {
            repository.settingsStore.recordQuizAttempt(answeredDelta, correctDelta, roundScore)
            val updated = repository.settingsFlow.first()
            if (updated.termsConsentAccepted) {
                sheetAnalyticsRepository.syncQuizProgress(
                    settings = updated,
                    bestScore = updated.quizBestScore,
                    totalAnswered = updated.quizTotalAnswered,
                    totalCorrect = updated.quizTotalCorrect
                )
            }
        }
    }

    fun markDailyQuizCompleted(dateKey: String, score: Int, total: Int) {
        viewModelScope.launch {
            repository.settingsStore.markDailyQuizCompleted(dateKey, score, total)
        }
    }

    fun refreshLeaderboard() {
        viewModelScope.launch {
            _leaderboardState.value = _leaderboardState.value.copy(isLoading = true)
            val result = sheetAnalyticsRepository.fetchLeaderboard()
            _leaderboardState.value = LeaderboardUiState(isLoading = false, result = result)
        }
    }

    val analyticsRepository: com.example.data.repository.SheetAnalyticsRepository
        get() = sheetAnalyticsRepository

    fun submitDailyQuizAttempt(
        dateKey: String,
        score: Int,
        totalQuestions: Int,
        answersSummary: String
    ) {
        viewModelScope.launch {
            val updated = repository.settingsFlow.first()
            if (updated.termsConsentAccepted) {
                sheetAnalyticsRepository.submitDailyQuizAttempt(
                    settings = updated,
                    dateKey = dateKey,
                    score = score,
                    totalQuestions = totalQuestions,
                    answersSummary = answersSummary
                )
            }
        }
    }

    suspend fun fetchLiveAdminQuizzes(): List<com.example.util.AdminQuizItem> =
        sheetAnalyticsRepository.fetchAdminQuizzes()

    suspend fun fetchActiveAdminNotice(): com.example.data.repository.AdminNoticeItem? =
        sheetAnalyticsRepository.fetchActiveNotice()

    fun dismissAdminNotice(noticeId: String) {
        viewModelScope.launch {
            repository.settingsStore.dismissAdminNotice(noticeId)
        }
    }

    fun toggleRamadanFastDay(day: Int) {
        viewModelScope.launch {
            repository.settingsStore.toggleRamadanFastDay(day)
        }
    }

    fun setRamadanTaraweehCount(count: Int) {
        viewModelScope.launch {
            repository.settingsStore.setRamadanTaraweehCount(count)
        }
    }

    fun toggleRamadanQuranJuz(juz: Int) {
        viewModelScope.launch {
            repository.settingsStore.toggleRamadanQuranJuz(juz)
        }
    }

    fun resetRamadanTracker() {
        viewModelScope.launch {
            repository.settingsStore.resetRamadanTracker()
        }
    }

    fun toggleJummahChecklistItem(itemId: String) {
        viewModelScope.launch {
            repository.settingsStore.toggleJummahChecklistItem(itemId)
        }
    }

    fun setHijriDayOffset(offset: Int) {
        viewModelScope.launch {
            repository.settingsStore.setHijriDayOffset(offset)
            navState.value = navState.value.copy(hijriSyncRevision = navState.value.hijriSyncRevision + 1)
        }
    }

    fun setHijriNewDayAtMaghrib(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setHijriNewDayAtMaghrib(enabled)
            navState.value = navState.value.copy(hijriSyncRevision = navState.value.hijriSyncRevision + 1)
        }
    }

    fun setAutoBangladeshMoonSync(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setAutoBangladeshMoonSync(enabled)
            if (enabled) {
                com.example.util.HijriDateHelper.syncBangladeshMoonCalendar(getApplication())
            }
            navState.value = navState.value.copy(hijriSyncRevision = navState.value.hijriSyncRevision + 1)
        }
    }

    fun refreshBangladeshMoonSync() {
        viewModelScope.launch {
            val status = com.example.util.HijriDateHelper.syncBangladeshMoonCalendar(getApplication())
            navState.value = navState.value.copy(hijriSyncRevision = navState.value.hijriSyncRevision + 1)
            val lang = uiState.value.settings.language
            val msg = if (status != null) {
                when (lang) {
                    AppLanguage.BANGLA -> "বাংলাদেশ চাঁদ দেখা কমিটির হিজরি ক্যালেন্ডার আপডেট হয়েছে"
                    AppLanguage.URDU -> "بنگلہ دیش چاند دیکھنے کی کمیٹی کا ہجری کیلنڈر اپ ڈیٹ ہو گیا"
                    AppLanguage.ENGLISH -> "Bangladesh Hijri moon calendar synced"
                }
            } else {
                currentStrings().ruhaniSyncOfflineMsg
            }
            _snackbarMessages.tryEmit(msg)
        }
    }

    fun setAmalSwipeAutoReset(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setAmalSwipeAutoReset(enabled)
        }
    }

    fun setAmalCompletionAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setAmalCompletionAlertEnabled(enabled)
        }
    }

    fun setSocialMediaHandle(handle: String) {
        viewModelScope.launch {
            repository.settingsStore.updateSocialMediaHandle(handle)
        }
    }

    fun setHijriAmalReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setHijriAmalReminderEnabled(enabled)
            val updated = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), updated)
        }
    }

    fun markHijriPopupShown(stamp: String) {
        viewModelScope.launch {
            repository.settingsStore.markHijriPopupShown(stamp)
        }
    }

    fun reopenOnboarding() {
        viewModelScope.launch {
            repository.settingsStore.resetOnboarding()
            selectTab(MainTab.HOME)
        }
    }

    // --- Namaz Tracking, Qaza Ledger, Reports & Hadith Library (v2.6.0) ---

    private val _activeDateKeyFlow = MutableStateFlow(HanafiPrayerSpecs.todayKey())

    val todayDateKey: String
        get() = HanafiPrayerSpecs.todayKey()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val todayNamazLogsFlow: StateFlow<List<NamazDailyLogEntity>> =
        _activeDateKeyFlow
            .flatMapLatest { dateKey -> namazTrackingRepository.observeLogsForDate(dateKey) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val todayNaflLogFlow: StateFlow<NaflDailyLogEntity?> =
        _activeDateKeyFlow
            .flatMapLatest { dateKey -> namazTrackingRepository.observeNaflForDate(dateKey) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun refreshDayRolloverIfNeeded() {
        val currentKey = HanafiPrayerSpecs.todayKey()
        if (_activeDateKeyFlow.value != currentKey) {
            _activeDateKeyFlow.value = currentKey
        }
        viewModelScope.launch {
            val s = repository.settingsFlow.first()
            repository.checkAndApplyDailyAutoReset(computeCurrentFajrMinutes(s))
        }
    }

    private fun computeCurrentFajrMinutes(settings: AppSettings): Int {
        val city = PrayerTimeCalculator.cityById(settings.prayerCityId)
        val lat = settings.gpsLatitude ?: city.latitude
        val lng = settings.gpsLongitude ?: city.longitude
        return PrayerTimeCalculator.calculate(lat, lng, Calendar.getInstance()).fajrMinutes
    }

    val qazaTransactionsFlow: StateFlow<List<QazaTransactionEntity>> =
        namazTrackingRepository.observeQazaTransactions()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val hadithCollections: List<HadithCollectionMeta>
        get() = hadithLibraryRepository.canonicalLibraryBooks

    val hadithBookmarksFlow: StateFlow<List<HadithBookmarkEntity>> =
        hadithLibraryRepository.observeBookmarks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val hadithReadingStatesFlow: StateFlow<List<HadithReadingStateEntity>> =
        hadithLibraryRepository.observeReadingStates()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _hadithCollectionCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val hadithCollectionCountsFlow: StateFlow<Map<String, Int>> = _hadithCollectionCounts.asStateFlow()

    private val _hadithTranslationStatuses =
        MutableStateFlow<Map<String, HadithPackDownloadManager.HadithTranslationStatus>>(emptyMap())
    val hadithTranslationStatusesFlow: StateFlow<Map<String, HadithPackDownloadManager.HadithTranslationStatus>> =
        _hadithTranslationStatuses.asStateFlow()

    private val _remoteHadithPacks = MutableStateFlow<Map<String, HadithPackDownloadManager.RemoteHadithPack>>(emptyMap())
    val remoteHadithPacksFlow: StateFlow<Map<String, HadithPackDownloadManager.RemoteHadithPack>> = _remoteHadithPacks.asStateFlow()

    private val _isCheckingHadithPacks = MutableStateFlow(false)
    val isCheckingHadithPacksFlow: StateFlow<Boolean> = _isCheckingHadithPacks.asStateFlow()

    private val _downloadingHadithPackId = MutableStateFlow<String?>(null)
    val downloadingHadithPackIdFlow: StateFlow<String?> = _downloadingHadithPackId.asStateFlow()

    private val _hadithDownloadProgress = MutableStateFlow<HadithPackDownloadManager.HadithDownloadProgress?>(null)
    val hadithDownloadProgressFlow: StateFlow<HadithPackDownloadManager.HadithDownloadProgress?> = _hadithDownloadProgress.asStateFlow()

    private val _hadithPacksStatusMessage = MutableStateFlow<String?>(null)
    val hadithPacksStatusMessageFlow: StateFlow<String?> = _hadithPacksStatusMessage.asStateFlow()

    fun observeEntriesForCollection(collectionId: String, limit: Int = 500) =
        hadithLibraryRepository.observeEntriesForCollection(collectionId, limit)

    fun observeHadithSectionSummaries(collectionId: String) =
        hadithLibraryRepository.observeSectionSummaries(collectionId)

    suspend fun searchHadithEntriesInCollection(collectionId: String, query: String) =
        hadithLibraryRepository.searchEntriesInCollection(collectionId, query)

    fun refreshHadithCounts() {
        if (_remoteHadithPacks.value.isEmpty()) {
            _remoteHadithPacks.value = hadithPackDownloadManager.loadBundledManifest()
        }
        viewModelScope.launch {
            runCatching { hadithLibraryRepository.getCollectionCounts() }
                .onSuccess { _hadithCollectionCounts.value = it }
            runCatching { hadithLibraryRepository.getTranslationStatuses(getApplication()) }
                .onSuccess { _hadithTranslationStatuses.value = it }
        }
    }

    fun ensureHadithArabicCoreLoaded(collectionMeta: HadithCollectionMeta) {
        if (!collectionMeta.isDownloadable) return
        if ((_hadithCollectionCounts.value[collectionMeta.collectionId] ?: 0) > 0) return
        viewModelScope.launch {
            runCatching {
                hadithLibraryRepository.seedBundledArabicCoreIfNeeded(getApplication(), collectionMeta)
            }.onSuccess { seeded ->
                if (seeded > 0) {
                    refreshHadithCounts()
                }
            }
        }
    }

    fun downloadHadithTranslation(collectionMeta: HadithCollectionMeta, targetLang: AppLanguage) {
        val pack = _remoteHadithPacks.value[collectionMeta.collectionId] ?: run {
            _remoteHadithPacks.value = hadithPackDownloadManager.loadBundledManifest()
            _remoteHadithPacks.value[collectionMeta.collectionId]
        } ?: return
        if (_downloadingHadithPackId.value != null) return
        val uiLang = uiState.value.settings.language
        val shortName = when (targetLang) {
            AppLanguage.BANGLA -> "বাংলা"
            AppLanguage.URDU -> "اردو"
            AppLanguage.ENGLISH -> "English"
        }
        viewModelScope.launch {
            _downloadingHadithPackId.value = collectionMeta.collectionId
            _hadithDownloadProgress.value = HadithPackDownloadManager.HadithDownloadProgress(
                collectionId = collectionMeta.collectionId,
                downloadedPercent = 0,
                remainingPercent = 100,
                stageBn = when (uiLang) {
                    AppLanguage.URDU -> "$shortName ترجمہ ڈاؤن لوڈ شروع ہو رہا ہے..."
                    AppLanguage.ENGLISH -> "Downloading $shortName translation..."
                    AppLanguage.BANGLA -> "$shortName অনুবাদ ডাউনলোড শুরু হচ্ছে..."
                }
            )
            when (
                val res = hadithPackDownloadManager.downloadAndApplyTranslation(
                    collectionMeta = collectionMeta,
                    pack = pack,
                    targetLang = targetLang,
                    uiLang = uiLang
                ) { prog ->
                    _hadithDownloadProgress.value = prog
                }
            ) {
                is HadithPackDownloadManager.PackDownloadResult.Success -> {
                    refreshHadithCounts()
                    _hadithPacksStatusMessage.value = when (uiLang) {
                        AppLanguage.URDU -> "$shortName ترجمہ (${res.importedCount} احادیث) محفوظ ہو گیا۔"
                        AppLanguage.ENGLISH -> "$shortName translation (${res.importedCount} hadiths) saved offline."
                        AppLanguage.BANGLA -> "$shortName অনুবাদ (${res.importedCount}টি হাদিস) অফলাইনে যুক্ত হয়েছে।"
                    }
                }
                is HadithPackDownloadManager.PackDownloadResult.NotAvailable -> {
                    _hadithPacksStatusMessage.value = res.reasonBn
                }
                is HadithPackDownloadManager.PackDownloadResult.Failed -> {
                    _hadithPacksStatusMessage.value = res.reasonBn
                }
            }
            _downloadingHadithPackId.value = null
            _hadithDownloadProgress.value = null
        }
    }

    fun checkOnlineHadithPacks() {
        if (_isCheckingHadithPacks.value) return
        val lang = uiState.value.settings.language
        viewModelScope.launch {
            _isCheckingHadithPacks.value = true
            _hadithPacksStatusMessage.value = null
            when (val res = hadithPackDownloadManager.fetchManifest()) {
                is HadithPackDownloadManager.ManifestCheckResult.Available -> {
                    _remoteHadithPacks.value = res.packs
                    _hadithPacksStatusMessage.value = when (lang) {
                        AppLanguage.URDU -> "${res.packs.size} آن لائن حدیث پیکس ڈاؤن لوڈ کے لیے تیار ہیں۔"
                        AppLanguage.ENGLISH -> "${res.packs.size} online hadith packs ready to download."
                        AppLanguage.BANGLA -> "${res.packs.size}টি অনলাইন হাদিস প্যাক ডাউনলোডের জন্য প্রস্তুত।"
                    }
                }
                is HadithPackDownloadManager.ManifestCheckResult.NotPublishedYet -> {
                    _hadithPacksStatusMessage.value = res.messageBn
                }
                is HadithPackDownloadManager.ManifestCheckResult.Failed -> {
                    _hadithPacksStatusMessage.value = res.reasonBn
                }
            }
            _isCheckingHadithPacks.value = false
        }
    }

    fun downloadHadithPack(collectionMeta: HadithCollectionMeta) {
        val pack = _remoteHadithPacks.value[collectionMeta.collectionId] ?: run {
            checkOnlineHadithPacks()
            return
        }
        if (_downloadingHadithPackId.value != null) return
        val lang = uiState.value.settings.language
        val colLabel = when (lang) {
            AppLanguage.URDU -> collectionMeta.titleUr.ifBlank { collectionMeta.titleBn }
            AppLanguage.ENGLISH -> collectionMeta.collectionId.replace('_', ' ').replaceFirstChar { it.uppercase() }
            AppLanguage.BANGLA -> collectionMeta.titleBn
        }
        viewModelScope.launch {
            _downloadingHadithPackId.value = collectionMeta.collectionId
            _hadithDownloadProgress.value = HadithPackDownloadManager.HadithDownloadProgress(
                collectionId = collectionMeta.collectionId,
                downloadedPercent = 0,
                remainingPercent = 100,
                stageBn = when (lang) {
                    AppLanguage.URDU -> "ڈاؤن لوڈ شروع ہو رہا ہے..."
                    AppLanguage.ENGLISH -> "Starting download..."
                    AppLanguage.BANGLA -> "ডাউনলোড শুরু হচ্ছে..."
                }
            )
            when (
                val res = hadithPackDownloadManager.downloadAndImportPack(collectionMeta, pack, lang) { prog ->
                    _hadithDownloadProgress.value = prog
                }
            ) {
                is HadithPackDownloadManager.PackDownloadResult.Success -> {
                    refreshHadithCounts()
                    _hadithPacksStatusMessage.value = when (lang) {
                        AppLanguage.URDU -> "$colLabel: ${res.importedCount} احادیث آف لائن محفوظ ہو گئیں۔"
                        AppLanguage.ENGLISH -> "$colLabel: ${res.importedCount} hadiths added offline."
                        AppLanguage.BANGLA -> "$colLabel: ${res.importedCount}টি হাদিস অফলাইনে যুক্ত হয়েছে।"
                    }
                }
                is HadithPackDownloadManager.PackDownloadResult.NotAvailable -> {
                    _hadithPacksStatusMessage.value = res.reasonBn
                }
                is HadithPackDownloadManager.PackDownloadResult.Failed -> {
                    _hadithPacksStatusMessage.value = res.reasonBn
                }
            }
            _downloadingHadithPackId.value = null
            _hadithDownloadProgress.value = null
        }
    }

    fun deleteHadithPack(collectionMeta: HadithCollectionMeta) {
        viewModelScope.launch {
            runCatching {
                hadithLibraryRepository.deleteDownloadedPack(collectionMeta.collectionId)
            }.onSuccess {
                refreshHadithCounts()
                _hadithPacksStatusMessage.value = "${collectionMeta.titleBn}: অফলাইন ডেটা মুছে ফেলা হয়েছে।"
            }
        }
    }

    suspend fun translateHadithEntry(
        entry: HadithEntryEntity,
        targetLang: AppLanguage
    ): String? {
        val existing = when (targetLang) {
            AppLanguage.BANGLA -> entry.banglaTranslation
            AppLanguage.URDU -> entry.urduTranslation
            AppLanguage.ENGLISH -> entry.sharh
        }
        if (existing.isNotBlank()) return existing
        val translated = RuhaniAiChatService.translateHadithText(
            arabicText = entry.arabicText,
            existingBn = entry.banglaTranslation,
            existingUr = entry.urduTranslation,
            existingEn = entry.sharh,
            targetLanguage = targetLang
        ) ?: return null
        val newBn = if (targetLang == AppLanguage.BANGLA) translated else entry.banglaTranslation
        val newUr = if (targetLang == AppLanguage.URDU) translated else entry.urduTranslation
        val newEn = if (targetLang == AppLanguage.ENGLISH) translated else entry.sharh
        hadithLibraryRepository.updateTranslations(entry.hadithId, newBn, newUr, newEn)
        return translated
    }

    suspend fun translateBookChapter(
        bookTitle: String,
        item: RuhaniIlajItem,
        targetLang: AppLanguage
    ): ChapterTranslationResult {
        return BookChapterTranslator.translateChapter(
            context = getApplication(),
            bookTitle = bookTitle,
            item = item,
            targetLang = targetLang
        )
    }

    private fun isWifiConnected(): Boolean = runCatching {
        val cm = connectivityManager ?: return@runCatching false
        val network = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }.getOrDefault(false)

    private fun isBookAlreadyInTargetLanguage(
        col: com.example.data.model.RuhaniCollectionMeta,
        items: List<RuhaniIlajItem>,
        targetLanguage: AppLanguage
    ): Boolean {
        val declared = col.language.lowercase().trim()
        when (targetLanguage) {
            AppLanguage.BANGLA -> if (declared == "bn" || declared == "bangla" || declared == "bn_ur") return true
            AppLanguage.URDU -> if (declared == "ur" || declared == "urdu") return true
            AppLanguage.ENGLISH -> if (declared == "en" || declared == "english") return true
        }
        val sample = items.take(3).joinToString(" ") { "${it.title} ${it.body.take(180)}" }
        if (sample.isBlank()) return false
        return when (targetLanguage) {
            AppLanguage.BANGLA -> sample.any { it in '\u0980'..'\u09FF' }
            AppLanguage.URDU -> sample.count { it in '\u0600'..'\u06FF' } > 25 && sample.none { it in '\u0980'..'\u09FF' }
            AppLanguage.ENGLISH -> sample.count { it in 'a'..'z' || it in 'A'..'Z' } > 40 && sample.none { it in '\u0980'..'\u09FF' }
        }
    }

    private val batchQueueLock = Any()
    private val batchLanguageQueue = ArrayDeque<AppLanguage>()
    private val batchRequestedLanguages = linkedSetOf<AppLanguage>()
    @Volatile
    private var batchUnitsPerLanguage: Int = 0

    fun setBatchOfflineWifiOnly(wifiOnly: Boolean) {
        val cur = _batchOfflineState.value
        val needWifi = cur.isRunning && !cur.isPaused && wifiOnly && !isWifiConnected()
        _batchOfflineState.value = cur.copy(
            wifiOnly = wifiOnly,
            waitingForWifi = needWifi,
            statusMessage = if (needWifi) {
                when (uiState.value.settings.language) {
                    AppLanguage.BANGLA -> "ওয়াইফাই সংযোগ না থাকায় অপেক্ষা করছে..."
                    AppLanguage.URDU -> "وائی فائی کنکشن کا انتظار کر رہا ہے..."
                    AppLanguage.ENGLISH -> "Waiting for Wi-Fi connection..."
                }
            } else null
        )
    }

    fun pauseBatchOfflineDownload() {
        val cur = _batchOfflineState.value
        if (!cur.isRunning || cur.isPaused) return
        _batchOfflineState.value = cur.copy(isPaused = true, waitingForWifi = false)
    }

    fun resumeBatchOfflineDownload() {
        val cur = _batchOfflineState.value
        if (!cur.isRunning) return
        val needWifi = cur.wifiOnly && !isWifiConnected()
        _batchOfflineState.value = cur.copy(
            isPaused = false,
            waitingForWifi = needWifi,
            statusMessage = null
        )
    }

    fun cancelBatchOfflineDownload() {
        batchOfflineJob?.cancel()
        batchOfflineJob = null
        synchronized(batchQueueLock) {
            batchLanguageQueue.clear()
            batchRequestedLanguages.clear()
            batchUnitsPerLanguage = 0
        }
        _batchOfflineState.value = BatchOfflineDownloadState(
            wifiOnly = _batchOfflineState.value.wifiOnly,
            targetLanguage = _batchOfflineState.value.targetLanguage
        )
    }

    fun enqueueBatchOfflineLanguages(extraLanguages: Set<AppLanguage>) {
        if (extraLanguages.isEmpty()) return
        val cur = _batchOfflineState.value
        if (!cur.isRunning) {
            startBatchOfflineDownload(extraLanguages, cur.wifiOnly)
            return
        }
        val uiLang = uiState.value.settings.language
        val added = synchronized(batchQueueLock) {
            val newlyAdded = AppLanguage.entries.filter {
                it in extraLanguages && it !in batchRequestedLanguages
            }
            if (newlyAdded.isNotEmpty()) {
                batchLanguageQueue.addAll(newlyAdded)
                batchRequestedLanguages.addAll(newlyAdded)
                val unitsDelta = newlyAdded.size * batchUnitsPerLanguage
                val updated = _batchOfflineState.value
                _batchOfflineState.value = updated.copy(
                    selectedLanguages = batchRequestedLanguages.toSet(),
                    queuedLanguages = batchLanguageQueue.toList(),
                    totalCount = (updated.totalCount + unitsDelta).coerceAtLeast(1)
                )
            }
            newlyAdded
        }
        if (added.isNotEmpty()) {
            val names = added.joinToString(", ") { it.nativeLabel }
            _snackbarMessages.tryEmit(
                when (uiLang) {
                    AppLanguage.BANGLA -> "কিউতে যোগ হয়েছে: $names"
                    AppLanguage.URDU -> "قطار میں شامل ہو گیا: $names"
                    AppLanguage.ENGLISH -> "Added to queue: $names"
                }
            )
        }
    }

    private suspend fun awaitBatchReady() {
        while (true) {
            val cur = _batchOfflineState.value
            val needWifi = cur.wifiOnly && !isWifiConnected()
            if (cur.isPaused || needWifi) {
                if (cur.waitingForWifi != needWifi) {
                    _batchOfflineState.value = cur.copy(
                        waitingForWifi = needWifi,
                        statusMessage = if (needWifi) {
                            when (uiState.value.settings.language) {
                                AppLanguage.BANGLA -> "ওয়াইফাই সংযোগ না থাকায় অপেক্ষা করছে..."
                                AppLanguage.URDU -> "وائی فائی کنکشن کا انتظار کر رہا ہے..."
                                AppLanguage.ENGLISH -> "Waiting for Wi-Fi connection..."
                            }
                        } else null
                    )
                }
                delay(1200L)
            } else {
                if (cur.waitingForWifi || cur.statusMessage != null) {
                    _batchOfflineState.value = cur.copy(waitingForWifi = false, statusMessage = null)
                }
                return
            }
        }
    }

    fun startBatchOfflineDownload(targetLanguage: AppLanguage, wifiOnly: Boolean) {
        startBatchOfflineDownload(setOf(targetLanguage), wifiOnly)
    }

    fun startBatchOfflineDownload(targetLanguages: Set<AppLanguage>, wifiOnly: Boolean) {
        if (_batchOfflineState.value.isRunning) {
            enqueueBatchOfflineLanguages(targetLanguages)
            return
        }
        val appCtx = getApplication<Application>()
        val uiLang = uiState.value.settings.language
        val orderedLangs = AppLanguage.entries.filter { it in targetLanguages }
            .ifEmpty { listOf(uiLang) }
        val firstLang = orderedLangs.first()

        synchronized(batchQueueLock) {
            batchLanguageQueue.clear()
            batchRequestedLanguages.clear()
            batchRequestedLanguages.addAll(orderedLangs)
            if (orderedLangs.size > 1) {
                batchLanguageQueue.addAll(orderedLangs.drop(1))
            }
        }

        batchOfflineJob?.cancel()
        batchOfflineJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                val downloadableHadiths = hadithCollections.filter { it.isDownloadable }
                val ruhaniBooks = uiState.value.ruhaniCatalog.collections
                val existingCounts = runCatching { hadithLibraryRepository.getCollectionCounts() }.getOrDefault(emptyMap())

                val itemsByBookId = linkedMapOf<com.example.data.model.RuhaniCollectionMeta, List<RuhaniIlajItem>>()
                var bookItemsPerLanguage = 0
                for (col in ruhaniBooks) {
                    val items = runCatching { ruhaniRepository.getItemsForBook(col.id) }.getOrDefault(emptyList())
                    if (items.isEmpty()) continue
                    itemsByBookId[col] = items
                    bookItemsPerLanguage += items.size
                }
                val initialQueueCount = synchronized(batchQueueLock) {
                    batchUnitsPerLanguage = bookItemsPerLanguage
                    1 + batchLanguageQueue.size
                }
                val initialTotalUnits = downloadableHadiths.size + (bookItemsPerLanguage * initialQueueCount)

                _batchOfflineState.value = BatchOfflineDownloadState(
                    isRunning = true,
                    isPaused = false,
                    isCompleted = false,
                    wifiOnly = wifiOnly,
                    waitingForWifi = wifiOnly && !isWifiConnected(),
                    targetLanguage = firstLang,
                    selectedLanguages = synchronized(batchQueueLock) { batchRequestedLanguages.toSet() },
                    queuedLanguages = synchronized(batchQueueLock) { batchLanguageQueue.toList() },
                    completedLanguages = emptySet(),
                    phaseLabel = when (uiLang) {
                        AppLanguage.BANGLA -> "হাদিস ও কিতাব প্রস্তুত হচ্ছে"
                        AppLanguage.URDU -> "کتب و احادیث تیار ہو رہی ہیں"
                        AppLanguage.ENGLISH -> "Preparing hadiths & books"
                    },
                    totalCount = initialTotalUnits.coerceAtLeast(1)
                )

                var lastFailureReason: String? = null
                val completedCounter = AtomicInteger(0)
                val skippedCounter = AtomicInteger(0)
                val failedCounter = AtomicInteger(0)

                // Phase 1: Hadith Packs (shared across all languages, with automatic 1x retry on failure)
                if (_remoteHadithPacks.value.isEmpty()) {
                    when (val mRes = hadithPackDownloadManager.fetchManifest()) {
                        is HadithPackDownloadManager.ManifestCheckResult.Available -> {
                            _remoteHadithPacks.value = mRes.packs
                        }
                        else -> {
                            _remoteHadithPacks.value = hadithPackDownloadManager.loadBundledManifest()
                        }
                    }
                }

                for (colMeta in downloadableHadiths) {
                    awaitBatchReady()
                    val title = colMeta.localizedTitle(uiLang)
                    _batchOfflineState.value = _batchOfflineState.value.copy(
                        phaseLabel = when (uiLang) {
                            AppLanguage.BANGLA -> "হাদিস প্যাক ডাউনলোড"
                            AppLanguage.URDU -> "حدیث پیکس ڈاؤن لوڈ"
                            AppLanguage.ENGLISH -> "Downloading Hadith Packs"
                        },
                        currentTitle = title
                    )
                    if ((existingCounts[colMeta.collectionId] ?: 0) > 0) {
                        _batchOfflineState.value = _batchOfflineState.value.copy(
                            skippedCount = skippedCounter.incrementAndGet()
                        )
                        continue
                    }
                    val pack = _remoteHadithPacks.value[colMeta.collectionId]
                        ?: HadithPackDownloadManager.BUILT_IN_CDN_PACKS[colMeta.collectionId]
                    if (pack == null) {
                        _batchOfflineState.value = _batchOfflineState.value.copy(
                            failedCount = failedCounter.incrementAndGet()
                        )
                        continue
                    }
                    var res = hadithPackDownloadManager.downloadAndImportPack(colMeta, pack, uiLang) { prog ->
                        _batchOfflineState.value = _batchOfflineState.value.copy(
                            currentTitle = "$title (${prog.downloadedPercent}%)"
                        )
                    }
                    if (res !is HadithPackDownloadManager.PackDownloadResult.Success) {
                        delay(700L)
                        res = hadithPackDownloadManager.downloadAndImportPack(colMeta, pack, uiLang) { prog ->
                            _batchOfflineState.value = _batchOfflineState.value.copy(
                                currentTitle = "$title (${prog.downloadedPercent}%)"
                            )
                        }
                    }
                    when (res) {
                        is HadithPackDownloadManager.PackDownloadResult.Success -> {
                            _batchOfflineState.value = _batchOfflineState.value.copy(
                                completedCount = completedCounter.incrementAndGet()
                            )
                        }
                        is HadithPackDownloadManager.PackDownloadResult.Failed -> {
                            lastFailureReason = res.reasonBn
                            _batchOfflineState.value = _batchOfflineState.value.copy(
                                failedCount = failedCounter.incrementAndGet(),
                                statusMessage = res.reasonBn
                            )
                        }
                        is HadithPackDownloadManager.PackDownloadResult.NotAvailable -> {
                            lastFailureReason = res.reasonBn
                            _batchOfflineState.value = _batchOfflineState.value.copy(
                                failedCount = failedCounter.incrementAndGet(),
                                statusMessage = res.reasonBn
                            )
                        }
                    }
                }
                refreshHadithCounts()

                // Phase 2: Loop through initial and live-queued languages with bounded concurrency (4x speed)
                val translateSemaphore = Semaphore(4)
                var activeLang: AppLanguage? = firstLang
                while (activeLang != null) {
                    val currentLang = activeLang
                    val queueSnapshot = synchronized(batchQueueLock) { batchLanguageQueue.toList() }
                    _batchOfflineState.value = _batchOfflineState.value.copy(
                        targetLanguage = currentLang,
                        queuedLanguages = queueSnapshot
                    )

                    for ((col, items) in itemsByBookId) {
                        awaitBatchReady()
                        if (isBookAlreadyInTargetLanguage(col, items, currentLang)) {
                            _batchOfflineState.value = _batchOfflineState.value.copy(
                                phaseLabel = when (uiLang) {
                                    AppLanguage.BANGLA -> "কিতাব সংরক্ষণ (${currentLang.nativeLabel})"
                                    AppLanguage.URDU -> "کتب محفوظ ہو رہی ہیں (${currentLang.nativeLabel})"
                                    AppLanguage.ENGLISH -> "Saving Books (${currentLang.nativeLabel})"
                                },
                                currentTitle = col.title,
                                skippedCount = skippedCounter.addAndGet(items.size)
                            )
                            continue
                        }

                        val cachedNow = mutableListOf<RuhaniIlajItem>()
                        val toTranslate = mutableListOf<RuhaniIlajItem>()
                        for (item in items) {
                            if (BookChapterTranslator.getCachedTranslation(appCtx, item, currentLang) != null) {
                                cachedNow.add(item)
                            } else {
                                toTranslate.add(item)
                            }
                        }
                        if (cachedNow.isNotEmpty()) {
                            _batchOfflineState.value = _batchOfflineState.value.copy(
                                skippedCount = skippedCounter.addAndGet(cachedNow.size)
                            )
                        }

                        if (toTranslate.isNotEmpty()) {
                            _batchOfflineState.value = _batchOfflineState.value.copy(
                                phaseLabel = when (uiLang) {
                                    AppLanguage.BANGLA -> "কিতাব অনুবাদ ও ক্যাশ (${currentLang.nativeLabel})"
                                    AppLanguage.URDU -> "کتب ترجمہ و کیش (${currentLang.nativeLabel})"
                                    AppLanguage.ENGLISH -> "Caching Books (${currentLang.nativeLabel})"
                                },
                                currentTitle = col.title
                            )
                            // Process in small batches so pause/Wi-Fi gates are honored between batches
                            for (batch in toTranslate.chunked(8)) {
                                awaitBatchReady()
                                coroutineScope {
                                    batch.map { item ->
                                        async {
                                            translateSemaphore.withPermit {
                                                var tRes = BookChapterTranslator.translateChapter(appCtx, col.title, item, currentLang)
                                                if (tRes is ChapterTranslationResult.Error && ruhaniAiChatService.isNetworkOnline()) {
                                                    delay(400L)
                                                    tRes = BookChapterTranslator.translateChapter(appCtx, col.title, item, currentLang)
                                                }
                                                when (tRes) {
                                                    is ChapterTranslationResult.Success -> {
                                                        _batchOfflineState.value = _batchOfflineState.value.copy(
                                                            currentTitle = "${col.title} • ${item.title}",
                                                            completedCount = completedCounter.incrementAndGet()
                                                        )
                                                    }
                                                    is ChapterTranslationResult.Error -> {
                                                        lastFailureReason = tRes.message
                                                        _batchOfflineState.value = _batchOfflineState.value.copy(
                                                            currentTitle = "${col.title} • ${item.title}",
                                                            failedCount = failedCounter.incrementAndGet(),
                                                            statusMessage = tRes.message
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }.awaitAll()
                                }
                            }
                        }
                    }

                    activeLang = synchronized(batchQueueLock) {
                        val updatedDone = _batchOfflineState.value.completedLanguages + currentLang
                        val nextFromQueue = batchLanguageQueue.removeFirstOrNull()
                        _batchOfflineState.value = _batchOfflineState.value.copy(
                            completedLanguages = updatedDone,
                            queuedLanguages = batchLanguageQueue.toList()
                        )
                        nextFromQueue
                    }
                }

                synchronized(batchQueueLock) {
                    batchLanguageQueue.clear()
                    batchRequestedLanguages.clear()
                    batchUnitsPerLanguage = 0
                }
                val finalFailed = failedCounter.get()
                val finalStatusMsg = if (finalFailed > 0) {
                    lastFailureReason ?: when (uiLang) {
                        AppLanguage.BANGLA -> "$finalFailed টি অংশ ডাউনলোড/অনুবাদ ব্যর্থ হয়েছে। আবার চেষ্টা করুন।"
                        AppLanguage.URDU -> "$finalFailed حصے ڈاؤن لوڈ/ترجمہ نہیں ہو سکے۔ دوبارہ کوشش کریں۔"
                        AppLanguage.ENGLISH -> "$finalFailed items failed. Please retry on stable internet."
                    }
                } else {
                    null
                }
                _batchOfflineState.value = _batchOfflineState.value.copy(
                    isRunning = false,
                    isPaused = false,
                    isCompleted = true,
                    waitingForWifi = false,
                    queuedLanguages = emptyList(),
                    phaseLabel = when (uiLang) {
                        AppLanguage.BANGLA -> if (finalFailed > 0) "আংশিক সংরক্ষণ সম্পন্ন" else "অফলাইন সংরক্ষণ সম্পন্ন"
                        AppLanguage.URDU -> if (finalFailed > 0) "جزوی ڈاؤن لوڈ مکمل" else "آف لائن ڈاؤن لوڈ مکمل"
                        AppLanguage.ENGLISH -> if (finalFailed > 0) "Partially Downloaded" else "Offline Download Complete"
                    },
                    currentTitle = "",
                    statusMessage = finalStatusMsg
                )
                refreshStorageStats()
                _snackbarMessages.tryEmit(
                    if (finalFailed > 0) {
                        finalStatusMsg ?: ""
                    } else {
                        when (uiLang) {
                            AppLanguage.BANGLA -> "সব হাদিস ও নির্বাচিত ভাষাসমূহের কিতাব অফলাইনে প্রস্তুত!"
                            AppLanguage.URDU -> "تمام احادیث اور منتخب زبانوں کی کتب آف لائن محفوظ ہو گئیں!"
                            AppLanguage.ENGLISH -> "All hadith packs & selected books saved offline!"
                        }
                    }
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                synchronized(batchQueueLock) {
                    batchLanguageQueue.clear()
                    batchRequestedLanguages.clear()
                    batchUnitsPerLanguage = 0
                }
                _batchOfflineState.value = _batchOfflineState.value.copy(
                    isRunning = false,
                    isPaused = false,
                    waitingForWifi = false,
                    queuedLanguages = emptyList(),
                    statusMessage = e.localizedMessage
                )
            }
        }
    }

    fun observeNamazLogsForDate(dateKey: String) =
        namazTrackingRepository.observeLogsForDate(dateKey)

    fun observeNaflForDate(dateKey: String) =
        namazTrackingRepository.observeNaflForDate(dateKey)

    fun observeAuditLogsForDate(dateKey: String) =
        namazTrackingRepository.observeAuditLogsForDate(dateKey)

    fun observeDailyNamazSummary(dateKey: String, defaultNaflGoal: Int) =
        namazTrackingRepository.observeDailySummary(dateKey, defaultNaflGoal)

    fun observeWeeklyNamazReport(defaultNaflGoal: Int) =
        namazTrackingRepository.observeWeeklyReport(defaultNaflGoal)

    fun observeMonthlyNamazReport(year: Int, monthZeroBased: Int, defaultNaflGoal: Int) =
        namazTrackingRepository.observeMonthlyReport(year, monthZeroBased, defaultNaflGoal)

    fun observeHadithEntriesForBab(collectionId: String, chapterId: String, babId: String) =
        hadithLibraryRepository.observeEntriesForBab(collectionId, chapterId, babId)

    fun autoCheckMissedWaqts(prayerTimes: DailyPrayerTimes) {
        refreshDayRolloverIfNeeded()
        val currentSettings = uiState.value.settings
        if (shouldSkipAutoMissedDuringFemalePause(
                genderMode = currentSettings.userGenderMode,
                pauseActive = currentSettings.sistersPrivateLog.pauseActive
            )
        ) {
            return
        }
        viewModelScope.launch {
            val now = Calendar.getInstance()
            val curMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            val endMap = mapOf(
                "fajr" to prayerTimes.sunriseMinutes,
                "zuhr" to prayerTimes.asrMinutes,
                "asr" to prayerTimes.maghribMinutes,
                "maghrib" to prayerTimes.ishaMinutes,
                "isha" to 23 * 60 + 59
            )
            namazTrackingRepository.autoMarkEndedWaqtsAsMissed(
                dateKey = HanafiPrayerSpecs.todayKey(now),
                currentMinuteOfDay = curMin,
                waqtEndMinutes = endMap
            )
        }
    }

    companion object {
        internal fun shouldSkipAutoMissedDuringFemalePause(
            genderMode: UserGenderMode,
            pauseActive: Boolean
        ): Boolean = genderMode == UserGenderMode.FEMALE && pauseActive
    }

    fun setFardStatus(
        waqtId: String,
        status: PrayerFardStatus,
        dateKey: String = HanafiPrayerSpecs.todayKey(),
        recordAudit: Boolean = false
    ) {
        viewModelScope.launch {
            if (status == PrayerFardStatus.QAZA_CONFIRMED) {
                val txId = "qaza_${dateKey}_${waqtId}"
                val applied = namazTrackingRepository.confirmQazaPrayed(
                    waqtId = waqtId,
                    txId = txId,
                    dateKey = HanafiPrayerSpecs.todayKey(),
                    source = "waqt_card",
                    note = "$dateKey তারিখের কাজা আদায় নিশ্চিত",
                    markDailyLogConfirmed = true,
                    logDateKey = dateKey
                )
                if (applied) {
                    _snackbarMessages.tryEmit("কাজা আদায় নিশ্চিত হয়েছে এবং ব্যালেন্স হালনাগাদ হয়েছে")
                }
            } else {
                namazTrackingRepository.setFardStatus(dateKey, waqtId, status, recordAudit = recordAudit)
            }
        }
    }

    fun toggleSunnahCategory(
        waqtId: String,
        isMuakkadah: Boolean,
        rakats: Int,
        done: Boolean,
        dateKey: String = HanafiPrayerSpecs.todayKey(),
        recordAudit: Boolean = false
    ) {
        viewModelScope.launch {
            namazTrackingRepository.toggleSunnahCategory(
                dateKey = dateKey,
                waqtId = waqtId,
                isMuakkadah = isMuakkadah,
                rakats = rakats,
                done = done,
                recordAudit = recordAudit
            )
        }
    }

    fun setWitrStatus(
        status: PrayerFardStatus,
        dateKey: String = HanafiPrayerSpecs.todayKey(),
        recordAudit: Boolean = false
    ) {
        viewModelScope.launch {
            if (status == PrayerFardStatus.QAZA_CONFIRMED) {
                val txId = "qaza_${dateKey}_witr"
                val applied = namazTrackingRepository.confirmQazaPrayed(
                    waqtId = "witr",
                    txId = txId,
                    dateKey = HanafiPrayerSpecs.todayKey(),
                    source = "witr_card",
                    note = "$dateKey তারিখের বিতর কাজা আদায় নিশ্চিত",
                    markDailyLogConfirmed = true,
                    logDateKey = dateKey
                )
                if (applied) {
                    _snackbarMessages.tryEmit("বিতর কাজা আদায় নিশ্চিত হয়েছে")
                }
            } else {
                namazTrackingRepository.setWitrStatus(dateKey, status, recordAudit = recordAudit)
            }
        }
    }

    fun adjustTodayNafl(deltaRakats: Int, deltaPrayers: Int) {
        viewModelScope.launch {
            val goal = repository.settingsFlow.first().naflDailyGoalRakats
            namazTrackingRepository.adjustNaflForDate(
                dateKey = HanafiPrayerSpecs.todayKey(),
                deltaRakats = deltaRakats,
                deltaPrayers = deltaPrayers,
                defaultGoalRakats = goal
            )
        }
    }

    fun setNaflForDate(dateKey: String, completedRakats: Int, prayerCount: Int, recordAudit: Boolean = true) {
        viewModelScope.launch {
            val goal = repository.settingsFlow.first().naflDailyGoalRakats
            namazTrackingRepository.setNaflForDate(dateKey, completedRakats, prayerCount, goal, recordAudit = recordAudit)
        }
    }

    fun confirmQazaPrayedFromManager(waqtId: String, note: String = "") {
        viewModelScope.launch {
            val ok = namazTrackingRepository.confirmQazaPrayed(
                waqtId = waqtId,
                dateKey = HanafiPrayerSpecs.todayKey(),
                source = "qaza_manager",
                note = note.ifBlank { "কাজা ম্যানেজার থেকে আদায় নিশ্চিত" }
            )
            if (ok) {
                _snackbarMessages.tryEmit("কাজা আদায় নিশ্চিত হয়েছে")
            }
        }
    }

    fun setInitialQazaBalance(counts: QazaNamazCounts) {
        viewModelScope.launch {
            namazTrackingRepository.setInitialQazaBalance(counts)
            _snackbarMessages.tryEmit("কাজা ব্যালেন্স সংরক্ষিত হয়েছে")
        }
    }

    fun addQazaBalance(waqtId: String, delta: Int, note: String = "হাতে যোগ করা হয়েছে") {
        viewModelScope.launch {
            namazTrackingRepository.addQazaBalance(waqtId, delta, note = note)
        }
    }

    fun toggleHadithBookmark(hadithId: String, collectionId: String, chapterId: String, babId: String, titleBn: String) {
        viewModelScope.launch {
            val added = hadithLibraryRepository.toggleBookmark(hadithId, collectionId, chapterId, babId, titleBn)
            _snackbarMessages.tryEmit(if (added) "হাদিস বুকমার্কে যুক্ত হয়েছে" else "বুকমার্ক থেকে সরানো হয়েছে")
        }
    }

    fun saveHadithLastRead(collectionId: String, chapterId: String, babId: String, hadithId: String = "") {
        viewModelScope.launch {
            hadithLibraryRepository.saveLastRead(collectionId, chapterId, babId, hadithId)
        }
    }

    suspend fun searchHadithEntries(query: String): List<HadithEntryEntity> =
        hadithLibraryRepository.searchVerifiedEntries(query)

    fun setNamazSunnahTrackingEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setNamazSunnahTrackingEnabled(enabled)
        }
    }

    fun setNaflDailyGoalRakats(rakats: Int) {
        viewModelScope.launch {
            settingsStore.setNaflDailyGoalRakats(rakats)
        }
    }

    fun setNamazReportDefaultView(viewKey: String) {
        viewModelScope.launch {
            settingsStore.setNamazReportDefaultView(viewKey)
        }
    }

    fun setHadithTranslationLang(langCode: String) {
        viewModelScope.launch {
            settingsStore.setHadithTranslationLang(langCode)
        }
    }

    fun setHadithArabicFontSize(sizeSp: Float) {
        viewModelScope.launch {
            settingsStore.setHadithArabicFontSize(sizeSp)
        }
    }

    fun setHadithTranslationFontSize(sizeSp: Float) {
        viewModelScope.launch {
            settingsStore.setHadithTranslationFontSize(sizeSp)
        }
    }

    fun setHadithShowBothTranslations(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setHadithShowBothTranslations(enabled)
        }
    }
}

private data class CoreBundle(
    val profiles: List<ProfileData>,
    val customAmals: List<CustomAmalEntity>,
    val progressMap: Map<String, AmalProgress>,
    val bookmarkIds: Set<String>,
    val settings: AppSettings
)
