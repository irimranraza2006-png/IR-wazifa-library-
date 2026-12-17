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
import com.example.data.model.QuranVerse
import com.example.data.model.RuhaniAiChatUiState
import com.example.data.model.RuhaniAiResponseStyle
import com.example.data.model.RuhaniChatMessage
import com.example.data.model.RuhaniChatRole
import com.example.data.model.RuhaniChatSourceMode
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.ShajraDocument
import com.example.data.repository.QuranRepository
import com.example.data.repository.RuhaniAiChatService
import com.example.data.repository.RuhaniIlajRepository
import com.example.data.repository.ShajrahRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.data.model.AmalStreakCalculator
import com.example.data.model.QazaNamazCounts
import com.example.util.DailyPrayerTimes
import com.example.util.PrayerTimeCalculator
import java.util.Calendar

enum class MainTab {
    HOME,
    LIBRARY,
    QURAN,
    TOOLS,
    SETTINGS
}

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
    val ruhaniInitialQuery: String = "",
    val ruhaniStartInAiChat: Boolean = false,
    val isSyncingRuhani: Boolean = false,
    val showFreeTasbih: Boolean = false,
    val activeCounterAmalId: String? = null,
    val quickCounterAmal: AmalItem? = null,
    val focusSurahAmalId: String? = null,
    val activeQuranRequest: QuranReaderRequest? = null,
    val availableUpdate: AppUpdateInfo? = null,
    val updateDismissedThisSession: Boolean = false,
    val hijriSyncRevision: Int = 0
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
        get() = availableUpdate?.takeIf { !updateDismissedThisSession }
}

private data class NavUiState(
    val activeTab: MainTab = MainTab.HOME,
    val selectedProfileId: String? = null,
    val highlightAmalId: String? = null,
    val showShajraScreen: Boolean = false,
    val showRuhaniIlaj: Boolean = false,
    val showQiblaScreen: Boolean = false,
    val showStatsScreen: Boolean = false,
    val showGlobalSearch: Boolean = false,
    val ruhaniInitialQuery: String = "",
    val ruhaniStartInAiChat: Boolean = false,
    val isSyncingRuhani: Boolean = false,
    val showFreeTasbih: Boolean = false,
    val activeCounterAmalId: String? = null,
    val quickCounterAmal: AmalItem? = null,
    val focusSurahAmalId: String? = null,
    val activeQuranRequest: QuranReaderRequest? = null,
    val availableUpdate: AppUpdateInfo? = null,
    val updateDismissedThisSession: Boolean = false,
    val hijriSyncRevision: Int = 0
)

class ShajrahViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ShajrahRepository(
        context = application,
        dao = ShajrahDatabase.getInstance(application).shajrahDao(),
        settingsStore = SettingsStore(application)
    )
    private val quranRepository = QuranRepository(application)
    private val ruhaniRepository = RuhaniIlajRepository(application)
    private val ruhaniAiChatService = RuhaniAiChatService(application)

    private val _ruhaniAiChat = MutableStateFlow(
        RuhaniAiChatUiState(isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady())
    )
    val ruhaniAiChatState: StateFlow<RuhaniAiChatUiState> = _ruhaniAiChat.asStateFlow()
    private var aiChatJob: Job? = null

    private val navState = MutableStateFlow(NavUiState())
    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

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
            ruhaniInitialQuery = nav.ruhaniInitialQuery,
            ruhaniStartInAiChat = nav.ruhaniStartInAiChat,
            isSyncingRuhani = nav.isSyncingRuhani,
            showFreeTasbih = nav.showFreeTasbih,
            activeCounterAmalId = nav.activeCounterAmalId,
            quickCounterAmal = nav.quickCounterAmal,
            focusSurahAmalId = nav.focusSurahAmalId,
            activeQuranRequest = nav.activeQuranRequest,
            availableUpdate = nav.availableUpdate,
            updateDismissedThisSession = nav.updateDismissedThisSession,
            hijriSyncRevision = nav.hijriSyncRevision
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
            repository.checkAndApplyDailyAutoReset()
            val initialSettings = repository.settingsFlow.first()
            WazifaReminderScheduler.syncAllReminders(getApplication(), initialSettings)
        }
        viewModelScope.launch {
            quranRepository.initialize()
        }
        viewModelScope.launch {
            ruhaniRepository.loadCatalog()
            // Silent background sync from GitHub so newly pushed books arrive automatically when online
            runCatching { ruhaniRepository.syncFromOnline() }
        }
        // Load persisted Ruhani AI chat history and pre-warm App Check token silently for instant first response
        viewModelScope.launch {
            val savedChat = loadPersistedAiChatHistory()
            if (savedChat.isNotEmpty() && _ruhaniAiChat.value.messages.isEmpty()) {
                _ruhaniAiChat.value = _ruhaniAiChat.value.copy(messages = savedChat)
            }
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
            }
        }
    }

    private fun currentStrings() = AppStrings.forLanguage(uiState.value.settings.language)

    // Navigation
    fun selectTab(tab: MainTab) {
        navState.value = navState.value.copy(
            activeTab = tab,
            selectedProfileId = null,
            highlightAmalId = null,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            showQiblaScreen = false,
            showStatsScreen = false,
            activeQuranRequest = null,
            activeCounterAmalId = null,
            quickCounterAmal = null
        )
    }

    fun openQiblaScreen() {
        navState.value = navState.value.copy(
            showQiblaScreen = true,
            showStatsScreen = false,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            selectedProfileId = null
        )
    }

    fun closeQiblaScreen() {
        navState.value = navState.value.copy(showQiblaScreen = false)
    }

    fun openStatsScreen() {
        navState.value = navState.value.copy(
            showStatsScreen = true,
            showQiblaScreen = false,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            selectedProfileId = null
        )
    }

    fun closeStatsScreen() {
        navState.value = navState.value.copy(showStatsScreen = false)
    }

    fun openProfile(profileId: String, highlightAmalId: String? = null) {
        navState.value = navState.value.copy(
            selectedProfileId = profileId,
            highlightAmalId = highlightAmalId,
            showShajraScreen = false,
            showRuhaniIlaj = false,
            activeCounterAmalId = null,
            quickCounterAmal = null
        )
    }

    fun closeProfile() {
        navState.value = navState.value.copy(
            selectedProfileId = null,
            highlightAmalId = null,
            activeCounterAmalId = null,
            quickCounterAmal = null
        )
    }

    fun openShajra() {
        navState.value = navState.value.copy(
            showShajraScreen = true,
            showRuhaniIlaj = false,
            selectedProfileId = null
        )
    }

    fun closeShajra() {
        navState.value = navState.value.copy(showShajraScreen = false)
    }

    fun openRuhaniIlaj(initialQuery: String = "", startInAiChat: Boolean = false) {
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
        )
        navState.value = navState.value.copy(
            showRuhaniIlaj = true,
            ruhaniInitialQuery = initialQuery,
            ruhaniStartInAiChat = startInAiChat,
            activeQuranRequest = null,
            showShajraScreen = false,
            selectedProfileId = null,
            activeCounterAmalId = null,
            quickCounterAmal = null
        )
        if (startInAiChat && initialQuery.isNotBlank()) {
            sendRuhaniAiMessage(initialQuery)
        }
    }

    fun closeRuhaniIlaj() {
        navState.value = navState.value.copy(
            showRuhaniIlaj = false,
            ruhaniInitialQuery = "",
            ruhaniStartInAiChat = false,
            activeCounterAmalId = null,
            quickCounterAmal = null
        )
    }

    fun setRuhaniAiResponseStyle(style: RuhaniAiResponseStyle) {
        if (_ruhaniAiChat.value.responseStyle == style) return
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(responseStyle = style)
    }

    fun sendRuhaniAiMessage(rawMessage: String) {
        val text = rawMessage.trim()
        if (text.isEmpty() || _ruhaniAiChat.value.isGenerating) return

        val catalog = uiState.value.ruhaniCatalog
        val lang = uiState.value.settings.language
        val priorHistory = _ruhaniAiChat.value.messages
        val currentStyle = _ruhaniAiChat.value.responseStyle
        val onlineNow = ruhaniAiChatService.isOnlineAiReady()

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

        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            messages = priorHistory + userMsg + assistantPlaceholder,
            isGenerating = true,
            isOnlineAvailable = onlineNow
        )

        aiChatJob?.cancel()
        aiChatJob = viewModelScope.launch {
            if (!onlineNow) {
                val offlineReply = withContext(Dispatchers.Default) {
                    ruhaniAiChatService.buildOfflineConversationalReply(text, catalog, lang)
                }
                updateAssistantMessage(assistantId) { msg ->
                    msg.copy(
                        text = offlineReply.text,
                        recommendedItemIds = offlineReply.recommendedIds,
                        followUpSuggestions = offlineReply.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.OFFLINE_LIBRARY,
                        errorDetail = null
                    )
                }
                _ruhaniAiChat.value = _ruhaniAiChat.value.copy(isGenerating = false)
                persistAiChatHistory(_ruhaniAiChat.value.messages)
                return@launch
            }

            try {
                val finalUpdate = ruhaniAiChatService.streamOnlineReply(
                    userMessage = text,
                    conversationHistory = priorHistory,
                    catalog = catalog,
                    appLanguage = lang,
                    responseStyle = currentStyle,
                    onPartialUpdate = { partial ->
                        updateAssistantMessage(assistantId) { msg ->
                            msg.copy(
                                text = partial.visibleText,
                                recommendedItemIds = partial.recommendedIds,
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
                        followUpSuggestions = finalUpdate.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.ONLINE_AI,
                        errorDetail = null
                    )
                }
            } catch (ce: CancellationException) {
                updateAssistantMessage(assistantId) { msg ->
                    msg.copy(isStreaming = false)
                }
                throw ce
            } catch (e: Exception) {
                val offlineBackup = withContext(Dispatchers.Default) {
                    ruhaniAiChatService.buildOfflineConversationalReply(text, catalog, lang)
                }
                val errMsg = e.localizedMessage?.take(440) ?: e.javaClass.simpleName
                updateAssistantMessage(assistantId) { msg ->
                    msg.copy(
                        text = if (msg.text.isNotBlank()) msg.text else offlineBackup.text,
                        recommendedItemIds = if (msg.recommendedItemIds.isNotEmpty()) msg.recommendedItemIds else offlineBackup.recommendedIds,
                        followUpSuggestions = if (msg.followUpSuggestions.isNotEmpty()) msg.followUpSuggestions else offlineBackup.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.ERROR_WITH_FALLBACK,
                        errorDetail = errMsg
                    )
                }
            } finally {
                _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
                    isGenerating = false,
                    isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
                )
                persistAiChatHistory(_ruhaniAiChat.value.messages)
            }
        }
    }

    fun sendRuhaniAiImageMessage(imageUri: Uri, userNote: String) {
        if (_ruhaniAiChat.value.isGenerating) return
        val catalog = uiState.value.ruhaniCatalog
        val lang = uiState.value.settings.language
        val userLabel = if (userNote.isNotBlank()) {
            "📷 [ছবি সংযুক্ত] $userNote"
        } else {
            when (lang) {
                AppLanguage.BANGLA -> "📷 [ছবি সংযুক্ত] এই ছবির আরবি দোয়া/পৃষ্ঠাটি পড়ে উচ্চারণ, অর্থ ও আমল বলে দিন।"
                AppLanguage.URDU -> "📷 [تصویر منسلک] اس تصویر کی عربی دعا/صفحہ پڑھ کر ترجمہ اور عمل بتائیں۔"
                AppLanguage.ENGLISH -> "📷 [Photo attached] Read this Arabic dua/page and explain its meaning & usage."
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
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            messages = _ruhaniAiChat.value.messages + userMsg + placeholder,
            isGenerating = true,
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
        )

        aiChatJob?.cancel()
        aiChatJob = viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeScaledBitmap(imageUri, maxDim = 1024)
                } ?: error("ছবিটি পড়া যায়নি — অনুগ্রহ করে অন্য একটি স্পষ্ট ছবি বাছাই করুন।")

                val result = ruhaniAiChatService.streamOnlineImageReply(
                    bitmap = bitmap,
                    userNote = userNote,
                    catalog = catalog,
                    appLanguage = lang,
                    responseStyle = _ruhaniAiChat.value.responseStyle,
                    onPartialUpdate = { partial ->
                        updateAssistantMessage(assistantId) { msg ->
                            msg.copy(
                                text = partial.visibleText,
                                recommendedItemIds = partial.recommendedIds,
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
                        followUpSuggestions = result.followUpSuggestions,
                        isStreaming = false,
                        sourceMode = RuhaniChatSourceMode.ONLINE_AI
                    )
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
                _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
                    isGenerating = false,
                    isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady()
                )
                persistAiChatHistory(_ruhaniAiChat.value.messages)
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
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(
            messages = updated,
            isGenerating = false
        )
        viewModelScope.launch { persistAiChatHistory(updated) }
    }

    fun clearRuhaniAiChat() {
        aiChatJob?.cancel()
        aiChatJob = null
        _ruhaniAiChat.value = RuhaniAiChatUiState(
            messages = emptyList(),
            isGenerating = false,
            isOnlineAvailable = ruhaniAiChatService.isOnlineAiReady(),
            responseStyle = _ruhaniAiChat.value.responseStyle
        )
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                java.io.File(getApplication<Application>().filesDir, "ruhani_ai_chat_history.json").delete()
            }
        }
    }

    private suspend fun loadPersistedAiChatHistory(): List<RuhaniChatMessage> = withContext(Dispatchers.IO) {
        runCatching {
            val file = java.io.File(getApplication<Application>().filesDir, "ruhani_ai_chat_history.json")
            if (!file.exists()) return@runCatching emptyList()
            val arr = org.json.JSONArray(file.readText(Charsets.UTF_8))
            buildList {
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
                    add(
                        RuhaniChatMessage(
                            id = o.optString("id", "m_$i"),
                            role = if (o.optString("role") == "USER") RuhaniChatRole.USER else RuhaniChatRole.ASSISTANT,
                            text = o.optString("text", ""),
                            recommendedItemIds = recs,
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
        }.getOrDefault(emptyList())
    }

    private suspend fun persistAiChatHistory(messages: List<RuhaniChatMessage>) = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = messages.filter { !it.isStreaming && it.text.isNotBlank() }.takeLast(40)
            val arr = org.json.JSONArray()
            trimmed.forEach { m ->
                arr.put(
                    org.json.JSONObject().apply {
                        put("id", m.id)
                        put("role", m.role.name)
                        put("text", m.text)
                        put("recIds", org.json.JSONArray(m.recommendedItemIds))
                        put("followUps", org.json.JSONArray(m.followUpSuggestions))
                        put("sourceMode", m.sourceMode.name)
                        if (!m.errorDetail.isNullOrBlank()) put("errorDetail", m.errorDetail)
                        put("ts", m.timestampMs)
                    }
                )
            }
            java.io.File(getApplication<Application>().filesDir, "ruhani_ai_chat_history.json")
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
        _ruhaniAiChat.value = _ruhaniAiChat.value.copy(messages = mutable)
    }

    fun syncRuhaniIlajOnline() {
        if (navState.value.isSyncingRuhani) return
        viewModelScope.launch {
            navState.value = navState.value.copy(isSyncingRuhani = true)
            val result = ruhaniRepository.syncFromOnline()
            navState.value = navState.value.copy(isSyncingRuhani = false)
            val s = currentStrings()
            val lang = uiState.value.settings.language
            val msg = result.fold(
                onSuccess = { added ->
                    if (added > 0) "${s.ruhaniSyncNewAddedPrefix} ${formatDigits(added, lang)}"
                    else s.ruhaniSyncUpToDateMsg
                },
                onFailure = { s.ruhaniSyncOfflineMsg }
            )
            _snackbarMessages.tryEmit(msg)
        }
    }

    fun syncRuhaniItemToWaqts(
        item: RuhaniIlajItem,
        targets: List<Pair<String, String>>,
        countTarget: Int
    ) {
        viewModelScope.launch {
            val count = repository.syncRuhaniItemToTargets(item, targets, countTarget)
            val s = currentStrings()
            val lang = uiState.value.settings.language
            if (count > 0) {
                _snackbarMessages.tryEmit("${s.ruhaniAssignedSuccessMsg} (${formatDigits(count, lang)})")
            } else {
                _snackbarMessages.tryEmit(s.ruhaniRemovedFromWaqtsMsg)
            }
        }
    }

    fun assignRuhaniBatchToWaqts(
        items: List<RuhaniIlajItem>,
        targets: List<Pair<String, String>>
    ) {
        viewModelScope.launch {
            val total = repository.assignRuhaniBatchToTargets(items, targets)
            if (total > 0) {
                val s = currentStrings()
                val lang = uiState.value.settings.language
                _snackbarMessages.tryEmit("${s.ruhaniAssignedSuccessMsg} (${formatDigits(items.size, lang)})")
            }
        }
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

    fun openFreeTasbih() {
        navState.value = navState.value.copy(showFreeTasbih = true)
    }

    fun closeFreeTasbih() {
        navState.value = navState.value.copy(showFreeTasbih = false)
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
            val target = nextAmal.counterPresets.firstOrNull()?.target
                ?: nextAmal.countTarget.coerceAtLeast(1)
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
        navState.value = navState.value.copy(activeQuranRequest = null)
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
        navState.value = navState.value.copy(updateDismissedThisSession = true)
    }

    fun checkForUpdatesManually() {
        viewModelScope.launch {
            val update = quranRepository.checkForAppUpdate()
            if (update != null) {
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
        viewModelScope.launch {
            repository.toggleCompleted(amal, current)
            syncTodayStreakAndWidget()
        }
    }

    fun updateAmalCounter(amalId: String, count: Int, target: Int, autoComplete: Boolean = true) {
        val prevCount = uiState.value.progressMap[amalId]?.currentCount ?: 0
        val settingsSnapshot = uiState.value.settings
        viewModelScope.launch {
            repository.updateCounter(amalId, count, target, autoComplete)
            syncTodayStreakAndWidget()
            if (autoComplete && settingsSnapshot.amalCompletionAlertEnabled && prevCount < target && count >= target) {
                val msg = when (settingsSnapshot.language) {
                    AppLanguage.BANGLA -> "মাশাআল্লাহ! আমলটি সম্পন্ন হয়েছে"
                    AppLanguage.URDU -> "ماشاء اللہ! عمل مکمل ہو گیا"
                    AppLanguage.ENGLISH -> "MashaAllah! Amal completed"
                }
                _snackbarMessages.tryEmit(msg)
            }
        }
    }

    private suspend fun syncTodayStreakAndWidget() {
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
            cityId = settings.prayerCityId
        )
    }

    fun selectPrayerCity(city: com.example.util.PrayerCity) {
        viewModelScope.launch {
            repository.settingsStore.updatePrayerCity(city.id)
            syncTodayStreakAndWidget()
        }
    }

    fun updateGpsLocation(lat: Double, lng: Double, label: String) {
        viewModelScope.launch {
            repository.settingsStore.updateGpsLocation(lat, lng, label)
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

    fun saveMultiCategoryCustomAmal(
        targets: List<Pair<String, String>>,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int
    ) {
        viewModelScope.launch {
            repository.saveCustomAmalToTargets(
                targets = targets,
                title = title,
                arabic = arabic,
                translation = translation,
                virtue = virtue,
                countTarget = countTarget
            )
            _snackbarMessages.tryEmit(currentStrings().customAmalSavedCountMsg)
        }
    }

    fun deleteCustomAmal(amalId: String) {
        viewModelScope.launch { repository.deleteCustomAmal(amalId) }
    }

    // Settings Actions
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.settingsStore.updateLanguage(language) }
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

    fun syncAllLanguages(language: AppLanguage) {
        viewModelScope.launch { repository.settingsStore.syncAllLanguages(language) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.settingsStore.updateThemeMode(mode) }
    }

    fun setEyeComfortMode(mode: com.example.data.model.EyeComfortMode) {
        viewModelScope.launch { repository.settingsStore.updateEyeComfortMode(mode) }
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

    fun selectFont(slot: FontSlot, key: String) {
        viewModelScope.launch { repository.settingsStore.selectFont(slot, key) }
    }

    fun resetFontToDefault(slot: FontSlot) {
        viewModelScope.launch { repository.settingsStore.resetFontToDefault(slot) }
    }

    fun importUploadedFontForSlot(slot: FontSlot, uri: Uri) {
        viewModelScope.launch {
            val result = repository.settingsStore.importUploadedFontForSlot(slot, uri)
            val s = currentStrings()
            _snackbarMessages.tryEmit(if (result.isSuccess) s.fontImportSuccess else s.fontImportError)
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
                _snackbarMessages.tryEmit("${s.reminderSectionTitle} • ${s.save}")
            }
        }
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
                    val quranState = quranRepository.exportUserStateJson()
                    val json = repository.exportBackupJson(quranState)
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
                    val restoredSettings = repository.importBackupJson(
                        rawJson = raw,
                        onRestoreQuranState = { quranObj ->
                            quranRepository.importUserStateJson(quranObj)
                        }
                    ).getOrThrow()
                    if (restoredSettings != null) {
                        WazifaReminderScheduler.syncAllReminders(getApplication(), restoredSettings)
                    }
                }
            }
            _snackbarMessages.tryEmit(if (result.isSuccess) s.backupImportSuccess else s.backupError)
        }
    }

    // --- v2.0 Power Features & Unified Tools Actions ---

    fun openGlobalSearch() {
        navState.value = navState.value.copy(showGlobalSearch = true)
    }

    fun closeGlobalSearch() {
        navState.value = navState.value.copy(showGlobalSearch = false)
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
                    if (lang == AppLanguage.ENGLISH) "Elder-Friendly Mode enabled (Large Text)" else "মুরব্বী মোড চালু হয়েছে — অক্ষর বড় ও স্পষ্ট করা হয়েছে"
                } else {
                    if (lang == AppLanguage.ENGLISH) "Standard text size restored" else "সাধারণ ফন্ট সাইজ ফিরে এসেছে"
                }
            )
        }
    }

    fun setVolumeButtonTasbih(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.setVolumeButtonTasbih(enabled)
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

    fun addPersonalDua(title: String, forWhom: String, note: String) {
        viewModelScope.launch {
            repository.settingsStore.addPersonalDua(title, forWhom, note)
            _snackbarMessages.tryEmit("ব্যক্তিগত দোয়া সংরক্ষিত হয়েছে")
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

    fun reopenOnboarding() {
        viewModelScope.launch {
            repository.settingsStore.resetOnboarding()
            selectTab(MainTab.HOME)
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
