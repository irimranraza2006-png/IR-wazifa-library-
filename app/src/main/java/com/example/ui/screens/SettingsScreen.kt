package com.example.ui.screens

import android.media.MediaPlayer
import android.util.Log
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import com.example.data.model.AzanSoundMode
import com.example.data.model.UserGenderMode
import com.example.data.repository.HadithCollectionMeta
import com.example.ui.OfflineStorageStats
import androidx.compose.runtime.DisposableEffect

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.material.icons.filled.SystemUpdate
import com.example.util.ClipboardHelper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.local.SettingsStore
import com.example.data.local.CustomAmalEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.DailyResetMode
import com.example.data.model.FontSlot
import com.example.data.model.ProfileData
import com.example.data.model.QuranReadingMode
import com.example.i18n.formatDigits
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MultiCategoryCustomAmalDialog
import com.example.ui.components.RatingFeedbackDialog
import com.example.ui.theme.FontCatalog
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.contrastOnAccent
import kotlin.math.roundToInt

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import com.example.R
import com.example.data.model.CardDensity
import com.example.data.model.EyeComfortMode
import com.example.data.model.IslamicContentBank
import com.example.notifications.WazifaReminderScheduler
import com.example.ui.CloudSyncUiState
import com.example.ui.components.CascadingLocationPicker
import com.example.ui.components.PrivacyDashboardCard
import com.example.util.CrashLogStore
import com.example.util.HijriDateHelper
import com.example.util.PrayerCity
import com.example.util.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: AppSettings,
    profiles: List<ProfileData>,
    customAmals: List<CustomAmalEntity>,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetEyeComfortMode: (EyeComfortMode) -> Unit = {},
    onSetAutoNightThemeEnabled: (Boolean) -> Unit = {},
    onSetThemeAndEyeComfort: (AppThemeMode, EyeComfortMode) -> Unit = { t, e ->
        onSetThemeMode(t)
        onSetEyeComfortMode(e)
    },
    onSetAccentPalette: (com.example.data.model.AppAccentPalette) -> Unit = {},
    onSetHomeWaqtCardStyle: (com.example.data.model.HomeWaqtCardStyle) -> Unit = {},
    onSetShowHomeStreak: (Boolean) -> Unit = {},
    onSetShowHomeSehriIftar: (Boolean) -> Unit = {},
    onSetShowHomeQuickTools: (Boolean) -> Unit = {},
    onSetDynamicWaqtAtmosphere: (Boolean) -> Unit = {},
    onSetLanguage: (AppLanguage) -> Unit,
    onSetShajraLanguage: (AppLanguage) -> Unit = onSetLanguage,
    onSetQuranLanguage: (AppLanguage) -> Unit = onSetLanguage,
    onSetTafsirLanguage: (AppLanguage) -> Unit = onSetLanguage,
    onSetWazifaLanguage: (AppLanguage) -> Unit = onSetLanguage,
    onSetLibraryLanguage: (AppLanguage) -> Unit = onSetLanguage,
    onSetAutoTranslateBooksToAppLang: (Boolean) -> Unit = {},
    onSyncAllLanguages: (AppLanguage) -> Unit = onSetLanguage,
    onSetLiquidGlassBlur: (Boolean) -> Unit = {},
    onSetBackgroundAnimation: (Boolean) -> Unit = {},
    onSetCardDensity: (CardDensity) -> Unit = {},
    onSetCardSizeScale: (Float) -> Unit = {},
    onSetTextBoxSizeScale: (Float) -> Unit = {},
    onSelectFont: (FontSlot, String) -> Unit,
    onResetFontToDefault: (FontSlot) -> Unit,
    onImportUploadedFontForSlot: (FontSlot, Uri) -> Unit,
    onDeleteUploadedFont: (String) -> Unit,
    onSetQuranReadingMode: (QuranReadingMode) -> Unit,
    onSetArabicSize: (Float) -> Unit,
    onSetQuranArabicSize: (Float) -> Unit = {},
    onSetQuranPinchZoomEnabled: (Boolean) -> Unit = {},
    onSetBodySize: (Float) -> Unit,
    onSetArabicLineHeight: (Float) -> Unit,
    onSetDefaultShowTranslation: (Boolean) -> Unit,
    onSetDefaultShowVirtue: (Boolean) -> Unit,
    onSetTapToTranslateQuran: (Boolean) -> Unit,
    onSetSelectedQariId: (String) -> Unit = {},
    onApplyReadingPreset: (String) -> Unit = {},
    onResetLayoutSizes: () -> Unit,
    onResetAppearanceDefaults: () -> Unit = {},
    onResetReminderDefaults: () -> Unit = {},
    onSaveMultiCategoryCustomAmal: (
        targets: List<Pair<String, String>>,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int,
        allowDuplicates: Boolean
    ) -> Unit,
    onDeleteCustomAmal: (String) -> Unit,
    onSetHaptic: (Boolean) -> Unit,
    onSetKeepScreenAwake: (Boolean) -> Unit,
    onSetElderFriendlyMode: (Boolean) -> Unit = {},
    onSetResetMode: (DailyResetMode) -> Unit,
    onSetWaqtReminder: (waqtId: String, enabled: Boolean, hour: Int, minute: Int) -> Unit = { _, _, _, _ -> },
    onResetTodayProgress: () -> Unit,
    cloudSyncState: CloudSyncUiState = CloudSyncUiState(),
    onSignInGoogleCloud: (android.content.Context) -> Unit = {},
    onSignOutGoogleCloud: () -> Unit = {},
    onDeleteGoogleCloudAccount: () -> Unit = {},
    onSyncNowToCloud: () -> Unit = {},
    onRestoreFromCloud: () -> Unit = {},
    onCheckUpdates: () -> Unit,
    onSelectPrayerCity: (PrayerCity) -> Unit = {},
    onUpdateGpsLocation: (Double, Double, String) -> Unit = { _, _, _ -> },
    onSetHijriDayOffset: (Int) -> Unit = {},
    onSetHijriNewDayAtMaghrib: (Boolean) -> Unit = {},
    onSetAutoBangladeshMoonSync: (Boolean) -> Unit = {},
    onRefreshBangladeshMoonSync: () -> Unit = {},
    onSetAmalSwipeAutoReset: (Boolean) -> Unit = {},
    onSetAmalCompletionAlertEnabled: (Boolean) -> Unit = {},
    onSetHijriAmalReminderEnabled: (Boolean) -> Unit = {},
    onSetPostPrayerZikrReminderEnabled: (Boolean) -> Unit = {},
    onSetTahajjudReminderEnabled: (Boolean) -> Unit = {},
    onSetMakruhAlertEnabled: (Boolean) -> Unit = {},
    onSetNightSurahsReminderEnabled: (Boolean) -> Unit = {},
    onSetEarlySleepReminderEnabled: (Boolean) -> Unit = {},
    onSetAzanSoundMode: (AzanSoundMode) -> Unit = {},
    onSetWaqtEndWarningEnabled: (Boolean) -> Unit = {},
    onSetPreSunriseAlertEnabled: (Boolean) -> Unit = {},
    onSetIshraqAlertEnabled: (Boolean) -> Unit = {},
    storageStats: OfflineStorageStats = OfflineStorageStats(),
    hadithCollections: List<HadithCollectionMeta> = emptyList(),
    hadithCollectionCounts: Map<String, Int> = emptyMap(),
    onDeleteHadithPack: (HadithCollectionMeta) -> Unit = {},
    onClearOfflineCache: () -> Unit = {},
    onOpenHadithTab: () -> Unit = {},
    onReopenOnboarding: () -> Unit = {},
    catalogVersion: Int = 26,
    catalogBookCount: Int = 312,
    catalogItemCount: Int = 5299,
    isFromOnlineCatalog: Boolean = false,
    isCheckingContentUpdate: Boolean = false,
    contentUpdateStatusText: String? = null,
    onSetAppLockEnabled: (Boolean) -> Unit = {},
    onSetAiCloudEnabled: (Boolean) -> Unit = {},
    onSetAiIncludeProfileMemory: (Boolean) -> Unit = {},
    onSetAiAllowHistoryContext: (Boolean) -> Unit = {},
    onClearAiData: () -> Unit = {},
    onCheckContentUpdates: () -> Unit = {},
    onSetNamazSunnahTrackingEnabled: (Boolean) -> Unit = {},
    onSetNaflDailyGoalRakats: (Int) -> Unit = {},
    onSetNamazReportDefaultView: (String) -> Unit = {},
    onSetHadithTranslationLang: (String) -> Unit = {},
    onSetHadithArabicFontSize: (Float) -> Unit = {},
    onSetHadithTranslationFontSize: (Float) -> Unit = {},
    onSetHadithShowBothTranslations: (Boolean) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val context = LocalContext.current
    val lang = settings.language

    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingSoundMode by remember { mutableStateOf<AzanSoundMode?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            previewPlayer?.runCatching {
                if (isPlaying) stop()
                release()
            }?.onFailure { err ->
                Log.w("SettingsScreen", "Failed to release preview player on dispose", err)
            }
            previewPlayer = null
        }
    }

    fun playPreviewSound(mode: AzanSoundMode) {
        previewPlayer?.runCatching {
            if (isPlaying) stop()
            release()
        }?.onFailure { err ->
            Log.w("SettingsScreen", "Failed to reset preview player before playback", err)
        }
        previewPlayer = null
        playingSoundMode = null

        val soundResId = when (mode) {
            AzanSoundMode.FULL_AZAN -> R.raw.azan_full_call
            AzanSoundMode.HAYYA_ALAL_FALAH -> R.raw.azan_hayya_falah
            AzanSoundMode.TONE_ONLY -> R.raw.wazifa_soft_tone
            AzanSoundMode.SILENT -> null
        } ?: return

        val player = MediaPlayer.create(context, soundResId) ?: return
        player.setOnCompletionListener {
            it.release()
            previewPlayer = null
            playingSoundMode = null
        }
        previewPlayer = player
        playingSoundMode = mode
        player.start()
    }

    fun stopPreviewSound() {
        previewPlayer?.runCatching {
            if (isPlaying) stop()
            release()
        }?.onFailure { err ->
            Log.w("SettingsScreen", "Failed to stop preview player", err)
        }
        previewPlayer = null
        playingSoundMode = null
    }

    var showMultiAmalDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showCloudRestoreConfirm by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showReleaseNotesDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }
    var showContactDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showDebugLogDialog by remember { mutableStateOf(false) }
    var expandedSection by remember { mutableStateOf<String?>(null) }
    var activeSettingsPage by remember { mutableStateOf<String?>(null) }
    var settingsSearchQuery by remember { mutableStateOf("") }
    val settingsListState = rememberLazyListState()
    val settingsScope = rememberCoroutineScope()
    val isDeveloperAdmin = cloudSyncState.user?.email?.equals(IslamicContentBank.DEVELOPER_EMAIL, ignoreCase = true) == true
    var showAdvancedDisplay by remember { mutableStateOf(false) }
    var showAdvancedReading by remember { mutableStateOf(false) }
    var showFontSectionInsideAppearance by remember { mutableStateOf(false) }
    var showPerSectionLanguages by remember { mutableStateOf(false) }

    BackHandler(enabled = activeSettingsPage != null) {
        activeSettingsPage = null
        settingsSearchQuery = ""
    }

    LaunchedEffect(activeSettingsPage) {
        settingsListState.scrollToItem(0)
        if (activeSettingsPage == "appearance") {
            showFontSectionInsideAppearance = true
        }
    }
    var activeFontSlot by remember(lang) {
        mutableStateOf(
            when (lang) {
                AppLanguage.BANGLA -> FontSlot.BANGLA
                AppLanguage.URDU -> FontSlot.URDU
                AppLanguage.ENGLISH -> FontSlot.ENGLISH
            }
        )
    }
    var pendingReminderAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingReminderAction?.invoke()
        }
        pendingReminderAction = null
    }

    fun requestNotificationPermissionAndRun(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                onGranted()
            } else {
                pendingReminderAction = onGranted
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onGranted()
        }
    }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportUploadedFontForSlot(activeFontSlot, uri)
    }

    val profileNameMap = remember(profiles, lang) {
        profiles.associate { it.id to it.title.get(lang) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = settingsListState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val q = settingsSearchQuery.trim().lowercase()
            val matchesAppearance = q.isBlank() || listOf(
                "theme", "color", "palette", "dark", "light", "sepia", "amoled", "font", "language", "lang", "urdu", "bangla", "english",
                "থিম", "রঙ", "ভাষা", "ফন্ট", "ডার্ক", "লাইট", "تھیم", "رنگ", "زبان", "فونٹ"
            ).any { it.contains(q) || q.contains(it) }
            val matchesReading = q.isBlank() || listOf(
                "quran", "tafsir", "reading", "font", "size", "elder", "arabic", "translation", "density", "book",
                "কুরআন", "তাফসীর", "পড়া", "ফন্ট", "মুরব্বী", "আরবি", "قرآن", "تفسیر", "مطالعہ", "فونٹ"
            ).any { it.contains(q) || q.contains(it) }
            val matchesPrayer = q.isBlank() || listOf(
                "prayer", "namaz", "salah", "hijri", "location", "gps", "azan", "adhan", "sehri", "iftar", "moon", "qibla", "offset",
                "নামায", "হিজরি", "লোকেশন", "আযান", "সেহরি", "ইফতার", "কিবলা", "نماز", "ہجری", "لوکیشن", "اذان", "سحر", "افطار"
            ).any { it.contains(q) || q.contains(it) }
            val matchesReminders = q.isBlank() || listOf(
                "reminder", "notification", "alarm", "tasbih", "amal", "nayk", "urs", "wiladat", "reset", "vibrate", "sound", "waqt",
                "রিমাইন্ডার", "নোটিফিকেশন", "তাসবীহ", "আমল", "নেক", "ওরস", "উরস", "মিলাদ", "ریمائنڈر", "نوٹیفکیشن", "تسبیح", "عمل"
            ).any { it.contains(q) || q.contains(it) }
            val matchesData = q.isBlank() || listOf(
                "backup", "sync", "cloud", "restore", "export", "import", "update", "google", "drive", "account", "reset", "data",
                "ব্যাকআপ", "সিঙ্ক", "রিস্টোর", "আপডেট", "অ্যাকাউন্ট", "بیک اپ", "سنک", "اپڈیٹ", "اکاؤنٹ"
            ).any { it.contains(q) || q.contains(it) }
            val matchesStorage = q.isBlank() || listOf(
                "storage", "cache", "offline", "download", "space", "clear", "hadith", "book",
                "স্টোরেজ", "ক্যাশ", "অফলাইন", "ডাউনলোড", "اسٹوریج", "کیش", "ڈاؤنلوڈ"
            ).any { it.contains(q) || q.contains(it) }
            val matchesSupport = q.isBlank() || listOf(
                "support", "help", "contact", "developer", "about", "privacy", "policy", "terms", "version",
                "সাপোর্ট", "যোগাযোগ", "প্রাইভেসি", "ডেভেলপার", "مدد", "رابطہ", "پرائیویسی"
            ).any { it.contains(q) || q.contains(it) }
            val matchesRating = q.isBlank() || listOf(
                "rate", "rating", "review", "feedback", "star", "bug", "suggest",
                "রেটিং", "রিভিউ", "ফিডব্যাক", "মতামত", "ریٹنگ", "رائے"
            ).any { it.contains(q) || q.contains(it) }

            val isSearching = q.isNotBlank()
            val isSubPage = activeSettingsPage != null
            val showHub = !isSubPage && !isSearching
            val showAppearance = (isSearching && matchesAppearance) || activeSettingsPage == "appearance"
            val showReading = (isSearching && matchesReading) || activeSettingsPage == "reading"
            val showPrayer = (isSearching && matchesPrayer) || activeSettingsPage == "prayer_hijri"
            val showReminders = (isSearching && matchesReminders) || activeSettingsPage == "amal_reminders"
            val showData = (isSearching && matchesData) || activeSettingsPage == "data"
            val showStorage = (isSearching && matchesStorage) || activeSettingsPage == "storage"
            val showAdmin = isDeveloperAdmin && (isSearching || activeSettingsPage == "admin")
            val showSupport = (isSearching && matchesSupport) || activeSettingsPage == "support"

            val activePageTitle = when (activeSettingsPage) {
                "appearance" -> when (lang) {
                    AppLanguage.BANGLA -> "থিম, ভাষা ও ফন্ট"
                    AppLanguage.URDU -> "تھیم، زبان اور فونٹس"
                    AppLanguage.ENGLISH -> "Theme, Language & Fonts"
                }
                "reading" -> strings.settingsReadingQuranTitle
                "prayer_hijri" -> when (lang) {
                    AppLanguage.BANGLA -> "নামায ও হিজরি"
                    AppLanguage.URDU -> "نماز اور ہجری"
                    AppLanguage.ENGLISH -> "Prayer & Hijri"
                }
                "amal_reminders" -> when (lang) {
                    AppLanguage.BANGLA -> "আমল ও রিমাইন্ডার"
                    AppLanguage.URDU -> "اعمال اور ریمائنڈرز"
                    AppLanguage.ENGLISH -> "Amal & Reminders"
                }
                "data" -> when (lang) {
                    AppLanguage.BANGLA -> "ক্লাউড সিঙ্ক ও ব্যাকআপ"
                    AppLanguage.URDU -> "کلاؤڈ سنک اور بیک اپ"
                    AppLanguage.ENGLISH -> "Cloud Sync & Backup"
                }
                "storage" -> when (lang) {
                    AppLanguage.BANGLA -> "স্টোরেজ ও অফলাইন ফাইল"
                    AppLanguage.URDU -> "اسٹوریج اور آف لائن فائلیں"
                    AppLanguage.ENGLISH -> "Storage & Offline Files"
                }
                "admin" -> when (lang) {
                    AppLanguage.BANGLA -> "অ্যাডমিন প্যানেল"
                    AppLanguage.URDU -> "ایڈمن پینل"
                    AppLanguage.ENGLISH -> "Admin Panel"
                }
                "support" -> when (lang) {
                    AppLanguage.BANGLA -> "সাপোর্ট, প্রাইভেসি ও লগ"
                    AppLanguage.URDU -> "سپورٹ، پرائیویسی اور لاگ"
                    AppLanguage.ENGLISH -> "Support, Privacy & Logs"
                }
                else -> strings.settingsTitle
            }
            val activePageIcon = when (activeSettingsPage) {
                "appearance" -> Icons.Filled.Palette
                "reading" -> Icons.AutoMirrored.Filled.MenuBook
                "prayer_hijri" -> Icons.Filled.CalendarMonth
                "amal_reminders" -> Icons.Filled.NotificationsActive
                "data" -> Icons.Filled.CloudSync
                "storage" -> Icons.Filled.Folder
                "admin" -> Icons.Filled.AdminPanelSettings
                "support" -> Icons.Filled.SupportAgent
                else -> Icons.Filled.Tune
            }

            // Top Settings Header (adapts cleanly for Hub vs Dedicated Sub-page)
            item(key = "settings_title") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_hero_header"),
                    cornerRadius = 22.dp,
                    strongSurface = true,
                    borderColor = colors.primaryAccent.copy(alpha = 0.36f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isSubPage || onBack != null) {
                            IconButton(
                                onClick = {
                                    if (isSubPage) {
                                        activeSettingsPage = null
                                        settingsSearchQuery = ""
                                    } else {
                                        onBack?.invoke()
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("settings_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = when (lang) {
                                        AppLanguage.BANGLA -> "পিছনে যান"
                                        AppLanguage.URDU -> "واپس جائیں"
                                        AppLanguage.ENGLISH -> "Go back"
                                    },
                                    tint = colors.titleText
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryAccent.copy(alpha = 0.16f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = activePageIcon,
                                    contentDescription = activePageTitle,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = activePageTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isSubPage) {
                                    strings.settingsTitle
                                } else {
                                    "${settings.language.nativeLabel} • v${BuildConfig.VERSION_NAME}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isSubPage) {
                            Surface(
                                onClick = {
                                    val nextTheme = if (colors.isDark) AppThemeMode.LIGHT else AppThemeMode.DARK
                                    onSetThemeAndEyeComfort(nextTheme, EyeComfortMode.OFF)
                                },
                                shape = CircleShape,
                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("settings_quick_theme_toggle")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (colors.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = if (colors.isDark) strings.lightModeDesc else strings.darkModeDesc,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Always-OPEN Developer Identity & App Update Card at the very TOP of Settings Hub
            if (showHub) {
                item(key = "settings_top_developer_card") {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_top_developer_card"),
                        cornerRadius = 20.dp,
                        strongSurface = true,
                        borderColor = colors.secondaryAccent.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.developer_avatar),
                                    contentDescription = IslamicContentBank.DEVELOPER_NAME,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, colors.secondaryAccent, CircleShape)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = IslamicContentBank.DEVELOPER_NAME,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Verified Developer",
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "প্রতিষ্ঠাতা ও ডেভেলপার • IR Wazifa Library"
                                            AppLanguage.URDU -> "بانی و ڈیولپر • IR Wazifa Library"
                                            AppLanguage.ENGLISH -> "Founder & Developer • IR Wazifa Library"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "v${BuildConfig.VERSION_NAME} • Catalog v$catalogVersion",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText,
                                        maxLines = 1
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = onCheckUpdates,
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.13f),
                                    border = BorderStroke(0.9.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("check_updates_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.SystemUpdate,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "আপডেট"
                                                AppLanguage.URDU -> "اپڈیٹ"
                                                AppLanguage.ENGLISH -> "Updates"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { showReleaseNotesDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(0.9.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_release_notes_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = colors.secondaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "তথ্য"
                                                AppLanguage.URDU -> "تفصیل"
                                                AppLanguage.ENGLISH -> "What's New"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { showContactDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(0.9.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_top_contact_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.SupportAgent,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "যোগাযোগ"
                                                AppLanguage.URDU -> "رابطہ"
                                                AppLanguage.ENGLISH -> "Contact"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.titleText,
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

            // Top Quick Toggles Strip (Hub only — single source of truth for Keep Awake, Haptics, Sepia, Auto Night)
            if (showHub) {
            item(key = "settings_quick_toggles") {
                val sepiaOn = settings.eyeComfortMode == EyeComfortMode.WARM_SEPIA
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_quick_toggles_strip"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = listOf(
                        Triple(
                            "settings_quick_haptic_toggle",
                            settings.hapticEnabled,
                            when (lang) {
                                AppLanguage.BANGLA -> "ভাইব্রেশন"
                                AppLanguage.URDU -> "وائبریشن"
                                AppLanguage.ENGLISH -> "Haptics"
                            }
                        ) to { onSetHaptic(!settings.hapticEnabled) },
                        Triple(
                            "settings_quick_awake_toggle",
                            settings.keepScreenAwake,
                            when (lang) {
                                AppLanguage.BANGLA -> "স্ক্রিন জাগ্রত"
                                AppLanguage.URDU -> "اسکرین آن"
                                AppLanguage.ENGLISH -> "Keep Awake"
                            }
                        ) to { onSetKeepScreenAwake(!settings.keepScreenAwake) },
                        Triple(
                            "settings_quick_sepia_toggle",
                            sepiaOn,
                            when (lang) {
                                AppLanguage.BANGLA -> "পেপার মুড"
                                AppLanguage.URDU -> "پیپر موڈ"
                                AppLanguage.ENGLISH -> "Sepia Paper"
                            }
                        ) to {
                            onSetEyeComfortMode(if (sepiaOn) EyeComfortMode.OFF else EyeComfortMode.WARM_SEPIA)
                        },
                        Triple(
                            "settings_quick_auto_night_toggle",
                            settings.autoNightThemeEnabled,
                            when (lang) {
                                AppLanguage.BANGLA -> "রাতের অটো থিম"
                                AppLanguage.URDU -> "آٹو نائٹ تھیم"
                                AppLanguage.ENGLISH -> "Auto Night"
                            }
                        ) to {
                            onSetAutoNightThemeEnabled(!settings.autoNightThemeEnabled)
                        }
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        chips.chunked(2).forEach { rowChips ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowChips.forEach { (meta, toggle) ->
                                    val (tag, active, label) = meta
                                    Surface(
                                        onClick = toggle,
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (active) colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f) else colors.glassSurfaceStrong,
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) colors.primaryAccent.copy(alpha = 0.50f) else colors.glassBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag(tag)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) colors.primaryAccent else colors.bodyText,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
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

            // Quick Search & Category Full-Page Navigation Hub (Hub only — tapping a tile opens a clean full sub-page)
            if (!isSubPage) {
            item(key = "settings_quick_hub") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = settingsSearchQuery,
                        onValueChange = { settingsSearchQuery = it },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        placeholder = {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "সেটিংস খুঁজুন (থিম, ভাষা, নামায, ব্যাকআপ...)"
                                    AppLanguage.URDU -> "سیٹنگز تلاش کریں (تھیم، زبان، نماز، بیک اپ...)"
                                    AppLanguage.ENGLISH -> "Search settings (theme, language, prayer...)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (settingsSearchQuery.isNotBlank()) {
                                IconButton(onClick = { settingsSearchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                        tint = colors.mutedText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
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
                            .testTag("settings_search_input")
                    )

                    if (showHub) {
                    val bentoTiles = listOf(
                        Triple(
                            "appearance",
                            Icons.Filled.Palette,
                            when (lang) {
                                AppLanguage.BANGLA -> "থিম ও ফন্ট"
                                AppLanguage.URDU -> "تھیم اور فونٹ"
                                AppLanguage.ENGLISH -> "Theme & Fonts"
                            }
                        ),
                        Triple(
                            "reading",
                            Icons.AutoMirrored.Filled.MenuBook,
                            when (lang) {
                                AppLanguage.BANGLA -> "কুরআন ও পড়া"
                                AppLanguage.URDU -> "قرآن اور مطالعہ"
                                AppLanguage.ENGLISH -> "Reading"
                            }
                        ),
                        Triple(
                            "prayer_hijri",
                            Icons.Filled.CalendarMonth,
                            when (lang) {
                                AppLanguage.BANGLA -> "নামায ও হিজরি"
                                AppLanguage.URDU -> "نماز اور ہجری"
                                AppLanguage.ENGLISH -> "Prayer"
                            }
                        ),
                        Triple(
                            "amal_reminders",
                            Icons.Filled.NotificationsActive,
                            when (lang) {
                                AppLanguage.BANGLA -> "রিমাইন্ডার"
                                AppLanguage.URDU -> "ریمائنڈرز"
                                AppLanguage.ENGLISH -> "Reminders"
                            }
                        ),
                        Triple(
                            "data",
                            Icons.Filled.CloudSync,
                            when (lang) {
                                AppLanguage.BANGLA -> "সিঙ্ক ও ব্যাকআপ"
                                AppLanguage.URDU -> "سنک اور بیک اپ"
                                AppLanguage.ENGLISH -> "Backup"
                            }
                        ),
                        Triple(
                            "storage",
                            Icons.Filled.Folder,
                            when (lang) {
                                AppLanguage.BANGLA -> "স্টোরেজ"
                                AppLanguage.URDU -> "اسٹوریج"
                                AppLanguage.ENGLISH -> "Storage"
                            }
                        )
                    )

                    val rows = bentoTiles.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { (key, icon, label) ->
                                    Surface(
                                        onClick = {
                                            activeSettingsPage = key
                                            expandedSection = key
                                            settingsSearchQuery = ""
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = colors.glassSurfaceStrong,
                                        border = BorderStroke(0.9.dp, colors.glassBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 68.dp)
                                            .testTag("settings_bento_$key")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 11.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = label,
                                                tint = colors.primaryAccent,
                                                modifier = Modifier.size(21.dp)
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Clean Support & Admin shortcut rows on the Hub
                    Surface(
                        onClick = { activeSettingsPage = "support" },
                        shape = RoundedCornerShape(16.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(0.9.dp, colors.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("settings_hub_support_row")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SupportAgent,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "সাপোর্ট, প্রাইভেসি ও ডিবাগ লগ"
                                    AppLanguage.URDU -> "سپورٹ، پرائیویسی اور ڈیبگ لاگ"
                                    AppLanguage.ENGLISH -> "Support, Privacy & Debug Log"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.mutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (isDeveloperAdmin) {
                        Surface(
                            onClick = { activeSettingsPage = "admin" },
                            shape = RoundedCornerShape(16.dp),
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                            border = BorderStroke(0.9.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("settings_hub_admin_row")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "অ্যাডমিন / ডেভেলপার প্যানেল"
                                        AppLanguage.URDU -> "ایڈمن / ڈیولپر پینل"
                                        AppLanguage.ENGLISH -> "Admin / Developer Panel"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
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
                }
            }
            }

            // Category 1: ব্যক্তিগতকরণ, ভাষা ও ফন্ট (Appearance, Language & Fonts + Reopen Welcome)
            if (showAppearance) {
            item(key = "section_appearance_language") {
                val themeSubtitle = when (settings.themeMode) {
                    AppThemeMode.LIGHT -> strings.themeLight
                    AppThemeMode.DARK -> strings.themeDark
                    AppThemeMode.SYSTEM -> strings.themeSystem
                }
                val activeFontName = activeFontDisplayName(activeFontSlot, settings)
                CompactAccordionCard(
                    title = when (lang) {
                        AppLanguage.BANGLA -> "ব্যক্তিগতকরণ, ভাষা ও ফন্ট"
                        AppLanguage.URDU -> "ذاتی نوعیت، زبان اور فونٹس"
                        AppLanguage.ENGLISH -> "Appearance, Language & Fonts"
                    },
                    subtitle = "$themeSubtitle, ${settings.language.nativeLabel}, $activeFontName",
                    icon = Icons.Filled.Palette,
                    expanded = isSearching || activeSettingsPage == "appearance" || expandedSection == "appearance",
                    onToggle = {
                        expandedSection = if (expandedSection == "appearance") null else "appearance"
                    },
                    testTag = "settings_appearance_accordion"
                ) {
                    // Inline Live Appearance & Reading Preview Card
                    val previewFonts = com.example.ui.theme.LocalAppFonts.current
                    val sampleMeaning = when (settings.wazifaLanguage) {
                        AppLanguage.BANGLA -> "পরম করুণাময় ও অসীম দয়ালু আল্লাহর নামে"
                        AppLanguage.URDU -> "اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے"
                        AppLanguage.ENGLISH -> "In the name of Allah, the Most Gracious, the Most Merciful"
                    }
                    val activePaletteLabel = when (settings.accentPalette) {
                        com.example.data.model.AppAccentPalette.SAPPHIRE -> when (lang) {
                            AppLanguage.ENGLISH -> "Sapphire"
                            AppLanguage.URDU -> "نیلم"
                            AppLanguage.BANGLA -> "নীল"
                        }
                        com.example.data.model.AppAccentPalette.EMERALD -> when (lang) {
                            AppLanguage.ENGLISH -> "Emerald"
                            AppLanguage.URDU -> "زمرد"
                            AppLanguage.BANGLA -> "সবুজ"
                        }
                        com.example.data.model.AppAccentPalette.TEAL -> when (lang) {
                            AppLanguage.ENGLISH -> "Teal"
                            AppLanguage.URDU -> "ٹیل"
                            AppLanguage.BANGLA -> "টিল"
                        }
                        com.example.data.model.AppAccentPalette.GOLD -> when (lang) {
                            AppLanguage.ENGLISH -> "Gold"
                            AppLanguage.URDU -> "سنہرا"
                            AppLanguage.BANGLA -> "সোনালি"
                        }
                        com.example.data.model.AppAccentPalette.ROSE -> when (lang) {
                            AppLanguage.ENGLISH -> "Rose"
                            AppLanguage.URDU -> "گلابی"
                            AppLanguage.BANGLA -> "গোলাপি"
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_live_preview_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "লাইভ প্রিভিউ"
                                        AppLanguage.URDU -> "لائیو پری ویو"
                                        AppLanguage.ENGLISH -> "Live Preview"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$activePaletteLabel • ${settings.arabicFontSizeSp.toInt()}sp",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText
                                )
                            }
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = previewFonts.arabic,
                                fontSize = settings.arabicFontSizeSp.coerceIn(18f, 32f).sp,
                                lineHeight = (settings.arabicFontSizeSp.coerceIn(18f, 32f) * 1.5f).sp,
                                color = colors.titleText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = sampleMeaning,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = settings.bodyFontSizeSp.coerceIn(12f, 18f).sp
                                ),
                                color = colors.bodyText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Polished Theme Mode Cards: Light, Dark, Sepia, AMOLED
                    Text(
                        text = strings.themeModeLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isLight = settings.themeMode == AppThemeMode.LIGHT && settings.eyeComfortMode == EyeComfortMode.OFF
                        val isDark = settings.themeMode == AppThemeMode.DARK && settings.eyeComfortMode == EyeComfortMode.OFF
                        val isSepia = settings.eyeComfortMode == EyeComfortMode.WARM_SEPIA
                        val isAmoled = settings.eyeComfortMode == EyeComfortMode.OLED_GLASS
                        data class ThemeChipSpec(val label: String, val icon: ImageVector, val selected: Boolean, val onClick: () -> Unit)
                        listOf(
                            ThemeChipSpec(
                                when (lang) {
                                    AppLanguage.ENGLISH -> "Light"
                                    AppLanguage.URDU -> "لائٹ"
                                    AppLanguage.BANGLA -> "লাইট"
                                },
                                Icons.Filled.LightMode,
                                isLight
                            ) { onSetThemeAndEyeComfort(AppThemeMode.LIGHT, EyeComfortMode.OFF) },
                            ThemeChipSpec(
                                when (lang) {
                                    AppLanguage.ENGLISH -> "Dark"
                                    AppLanguage.URDU -> "ڈارک"
                                    AppLanguage.BANGLA -> "ডার্ক"
                                },
                                Icons.Filled.DarkMode,
                                isDark
                            ) { onSetThemeAndEyeComfort(AppThemeMode.DARK, EyeComfortMode.OFF) },
                            ThemeChipSpec(
                                when (lang) {
                                    AppLanguage.ENGLISH -> "Sepia"
                                    AppLanguage.URDU -> "سیپیا"
                                    AppLanguage.BANGLA -> "সেপিয়া"
                                },
                                Icons.AutoMirrored.Filled.MenuBook,
                                isSepia
                            ) { onSetThemeAndEyeComfort(AppThemeMode.LIGHT, EyeComfortMode.WARM_SEPIA) },
                            ThemeChipSpec(
                                "AMOLED",
                                Icons.Filled.Visibility,
                                isAmoled
                            ) { onSetThemeAndEyeComfort(AppThemeMode.DARK, EyeComfortMode.OLED_GLASS) }
                        ).forEachIndexed { idx, spec ->
                            Surface(
                                onClick = spec.onClick,
                                shape = RoundedCornerShape(14.dp),
                                color = if (spec.selected) colors.primaryAccent else colors.glassSurface,
                                border = BorderStroke(
                                    if (spec.selected) 1.5.dp else 1.dp,
                                    if (spec.selected) colors.primaryAccent else colors.glassBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 60.dp)
                                    .testTag("theme_quick_chip_$idx")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = spec.icon,
                                        contentDescription = spec.label,
                                        tint = if (spec.selected) colors.primaryAccent.contrastOnAccent() else colors.primaryAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = spec.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (spec.selected) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                        fontWeight = if (spec.selected) FontWeight.Bold else FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.50f))

                    // Curated Accent Theme Palette Swatches (cleanly tailored for Brothers & Sisters)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "অ্যাকসেন্ট রঙের প্যালেট"
                                AppLanguage.URDU -> "رنگوں کا پیلیٹ"
                                AppLanguage.ENGLISH -> "Accent Color Palette"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (settings.userGenderMode == UserGenderMode.FEMALE) {
                                when (lang) {
                                    AppLanguage.BANGLA -> "বোনদের জন্য বাছাইকৃত মার্জিত থিম"
                                    AppLanguage.URDU -> "خواتین کے لیے منتخب رنگ"
                                    AppLanguage.ENGLISH -> "Curated calm themes for Sisters"
                                }
                            } else {
                                when (lang) {
                                    AppLanguage.BANGLA -> "ভাইদের জন্য বাছাইকৃত ক্লাসিক থিম"
                                    AppLanguage.URDU -> "مردوں کے لیے منتخب کلاسک رنگ"
                                    AppLanguage.ENGLISH -> "Curated classic themes for Brothers"
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val curatedPalettes = if (settings.userGenderMode == UserGenderMode.FEMALE) {
                            listOf(
                                Triple(com.example.data.model.AppAccentPalette.ROSE, Color(0xFF984B62), if (lang == AppLanguage.ENGLISH) "Rosewood" else if (lang == AppLanguage.URDU) "روز وڈ" else "রোজউড"),
                                Triple(com.example.data.model.AppAccentPalette.TEAL, Color(0xFF0F766E), if (lang == AppLanguage.ENGLISH) "Teal" else if (lang == AppLanguage.URDU) "ٹیل" else "টিল"),
                                Triple(com.example.data.model.AppAccentPalette.EMERALD, Color(0xFF047857), if (lang == AppLanguage.ENGLISH) "Emerald" else if (lang == AppLanguage.URDU) "زمرد" else "সবুজ")
                            )
                        } else {
                            listOf(
                                Triple(com.example.data.model.AppAccentPalette.EMERALD, Color(0xFF047857), if (lang == AppLanguage.ENGLISH) "Emerald" else if (lang == AppLanguage.URDU) "زمرد" else "সবুজ"),
                                Triple(com.example.data.model.AppAccentPalette.SAPPHIRE, Color(0xFF0284C7), if (lang == AppLanguage.ENGLISH) "Sapphire" else if (lang == AppLanguage.URDU) "نیلم" else "নীল"),
                                Triple(com.example.data.model.AppAccentPalette.GOLD, Color(0xFFA16207), if (lang == AppLanguage.ENGLISH) "Gold" else if (lang == AppLanguage.URDU) "سنہرا" else "সোনালি")
                            )
                        }
                        curatedPalettes.forEach { (palette, swatchColor, label) ->
                            val selected = settings.accentPalette == palette
                            Surface(
                                onClick = { onSetAccentPalette(palette) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) swatchColor.copy(alpha = if (colors.isDark) 0.28f else 0.14f) else colors.glassSurface,
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) swatchColor else colors.glassBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("palette_chip_${palette.key}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) Color.White.copy(alpha = 0.9f) else colors.glassBorder,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) swatchColor else colors.bodyText,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.50f))

                    // Home Customization Controls
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "হোম স্ক্রিন লেআউট"
                            AppLanguage.URDU -> "ہوم اسکرین لے آؤٹ"
                            AppLanguage.ENGLISH -> "Home Screen Layout"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            com.example.data.model.HomeWaqtCardStyle.GRID to (if (lang == AppLanguage.ENGLISH) "Grid" else if (lang == AppLanguage.URDU) "گرڈ" else "গ্রিড"),
                            com.example.data.model.HomeWaqtCardStyle.COMPACT_LIST to (if (lang == AppLanguage.ENGLISH) "List" else if (lang == AppLanguage.URDU) "لسٹ" else "লিস্ট"),
                            com.example.data.model.HomeWaqtCardStyle.MINIMAL to (if (lang == AppLanguage.ENGLISH) "Minimal" else if (lang == AppLanguage.URDU) "منیمل" else "মিনিমাল")
                        ).forEach { (style, label) ->
                            CompactSegmentChip(
                                label = label,
                                selected = settings.homeWaqtCardStyle == style,
                                onClick = { onSetHomeWaqtCardStyle(style) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_style_chip_${style.key}")
                            )
                        }
                    }
                    CompactSwitchRow(
                        title = if (lang == AppLanguage.ENGLISH) "Dynamic Waqt Atmosphere" else if (lang == AppLanguage.URDU) "وقت کے مطابق ہوم رنگ" else "সময় অনুযায়ী হিরো রঙ পরিবর্তন",
                        checked = settings.dynamicWaqtAtmosphere,
                        onCheckedChange = onSetDynamicWaqtAtmosphere,
                        switchTag = "toggle_dynamic_waqt_atmosphere"
                    )
                    CompactSwitchRow(
                        title = if (lang == AppLanguage.ENGLISH) "Show Streak Badge on Home" else if (lang == AppLanguage.URDU) "ہوم پر اسٹریک دکھائیں" else "হোমে স্ট্রিক ব্যাজ দেখান",
                        checked = settings.showHomeStreak,
                        onCheckedChange = onSetShowHomeStreak,
                        switchTag = "toggle_home_streak"
                    )
                    CompactSwitchRow(
                        title = if (lang == AppLanguage.ENGLISH) "Show Sehri & Iftar Times" else if (lang == AppLanguage.URDU) "سحر و افطار کے اوقات دکھائیں" else "হোমে সেহরি ও ইফতার দেখান",
                        checked = settings.showHomeSehriIftar,
                        onCheckedChange = onSetShowHomeSehriIftar,
                        switchTag = "toggle_home_sehri_iftar"
                    )
                    CompactSwitchRow(
                        title = if (lang == AppLanguage.ENGLISH) "Show Quick Tool Tiles" else if (lang == AppLanguage.URDU) "فوری ٹول بٹن دکھائیں" else "হোমে কুইক টুলস দেখান",
                        checked = settings.showHomeQuickTools,
                        onCheckedChange = onSetShowHomeQuickTools,
                        switchTag = "toggle_home_quick_tools"
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.50f))

                    // Unified Language Hub (Single clean 1-tap selector, plus optional per-section customization)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val allSyncedLang: AppLanguage? = if (
                            settings.language == settings.wazifaLanguage &&
                            settings.language == settings.quranLanguage &&
                            settings.language == settings.tafsirLanguage &&
                            settings.language == settings.shajraLanguage &&
                            settings.language == settings.libraryLanguage
                        ) settings.language else null

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "ভাষা নির্বাচন"
                                    AppLanguage.URDU -> "زبان کا انتخاب"
                                    AppLanguage.ENGLISH -> "App Language"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> if (allSyncedLang != null) "পুরো অ্যাপ এক ভাষায়" else "কাস্টম বিন্যাস"
                                    AppLanguage.URDU -> if (allSyncedLang != null) "پوری ایپ ایک زبان میں" else "مختلف زبانیں"
                                    AppLanguage.ENGLISH -> if (allSyncedLang != null) "All synced" else "Custom mix"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { option ->
                                val isSel = (allSyncedLang ?: settings.language) == option
                                val shortSubtitle = when (option) {
                                    AppLanguage.BANGLA -> "Bangla"
                                    AppLanguage.URDU -> "Urdu"
                                    AppLanguage.ENGLISH -> "English"
                                }
                                Surface(
                                    onClick = {
                                        onSyncAllLanguages(option)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) colors.primaryAccent else colors.glassSurface,
                                    border = BorderStroke(
                                        if (isSel) 1.5.dp else 1.dp,
                                        if (isSel) colors.primaryAccent else colors.glassBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 58.dp)
                                        .testTag("sync_all_lang_${option.code}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = option.nativeLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isSel) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = shortSubtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSel) colors.primaryAccent.contrastOnAccent().copy(alpha = 0.85f) else colors.mutedText,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        CompactSwitchRow(
                            title = when (lang) {
                                AppLanguage.BANGLA -> "অ্যাপের ভাষায় সব কিতাব পড়ুন"
                                AppLanguage.URDU -> "تمام کتب ایپ کی زبان میں پڑھیں"
                                AppLanguage.ENGLISH -> "Read all books in app language"
                            },
                            subtitle = when (lang) {
                                AppLanguage.BANGLA -> "অফলাইন সংস্করণ থাকলে সরাসরি খুলবে; না থাকলে স্বয়ংক্রিয় অনুবাদ ও অফলাইন ক্যাশ হবে"
                                AppLanguage.URDU -> "آف لائن نسخہ دستیاب ہو تو فوراً کھلے گا، ورنہ خودکار ترجمہ و آف لائن محفوظ ہوگا"
                                AppLanguage.ENGLISH -> "Opens offline edition when available; auto-translates & caches locally otherwise"
                            },
                            checked = settings.autoTranslateBooksToAppLang,
                            onCheckedChange = onSetAutoTranslateBooksToAppLang,
                            switchTag = "toggle_auto_translate_books"
                        )

                        TextButton(
                            onClick = { showPerSectionLanguages = !showPerSectionLanguages },
                            modifier = Modifier.testTag("settings_advanced_lang_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> if (allSyncedLang != null) "অ্যাডভান্সড: আলাদা সেকশনের ভাষা" else "অ্যাডভান্সড: আলাদা সেকশনের ভাষা (ভিন্ন আছে)"
                                    AppLanguage.URDU -> if (allSyncedLang != null) "ایڈوانسڈ: الگ حصوں کی زبان" else "ایڈوانسڈ: الگ حصوں کی زبان (مختلف)"
                                    AppLanguage.ENGLISH -> if (allSyncedLang != null) "Advanced: Per-Section Languages" else "Advanced: Per-Section Languages (Custom)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = if (showPerSectionLanguages) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        AnimatedVisibility(visible = showPerSectionLanguages) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "আমলের অনুবাদ ও ফযীলতের ভাষা"
                                        AppLanguage.URDU -> "وظائف ترجمہ و فضیلت کی زبان"
                                        AppLanguage.ENGLISH -> "Amal Translation & Virtue Language"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppLanguage.entries.forEach { option ->
                                        CompactSegmentChip(
                                            label = option.nativeLabel,
                                            selected = settings.wazifaLanguage == option,
                                            onClick = { onSetWazifaLanguage(option) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("wazifa_lang_chip_${option.code}")
                                        )
                                    }
                                }

                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "কুরআনের অনুবাদের ভাষা"
                                        AppLanguage.URDU -> "قرآن ترجمہ کی زبان"
                                        AppLanguage.ENGLISH -> "Quran Translation Language"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppLanguage.entries.forEach { option ->
                                        CompactSegmentChip(
                                            label = option.nativeLabel,
                                            selected = settings.quranLanguage == option,
                                            onClick = { onSetQuranLanguage(option) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("quran_lang_chip_${option.code}")
                                        )
                                    }
                                }

                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "তাফসীরের ভাষা"
                                        AppLanguage.URDU -> "تفسیر کی زبان"
                                        AppLanguage.ENGLISH -> "Tafsir Language"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppLanguage.entries.forEach { option ->
                                        CompactSegmentChip(
                                            label = option.nativeLabel,
                                            selected = settings.tafsirLanguage == option,
                                            onClick = { onSetTafsirLanguage(option) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("tafsir_settings_lang_chip_${option.code}")
                                        )
                                    }
                                }

                                Text(
                                    text = strings.shajraLangSelectorLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppLanguage.entries.forEach { option ->
                                        CompactSegmentChip(
                                            label = option.nativeLabel,
                                            selected = settings.shajraLanguage == option,
                                            onClick = { onSetShajraLanguage(option) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("shajra_lang_chip_${option.code}")
                                        )
                                    }
                                }

                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "কিতাব ও লাইব্রেরির ভাষা"
                                        AppLanguage.URDU -> "کتب اور لائبریری کی زبان"
                                        AppLanguage.ENGLISH -> "Books & Library Language"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppLanguage.entries.forEach { option ->
                                        CompactSegmentChip(
                                            label = option.nativeLabel,
                                            selected = settings.libraryLanguage == option,
                                            onClick = { onSetLibraryLanguage(option) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("library_lang_chip_${option.code}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.50f))

                    // 1-Tap Reading Size Presets
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "পড়ার সাইজ প্রিসেট"
                            AppLanguage.URDU -> "مطالعہ سائز پری سیٹ"
                            AppLanguage.ENGLISH -> "Reading Size Preset"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSegmentChip(
                            label = strings.densityCompact,
                            selected = settings.cardDensity == CardDensity.COMPACT,
                            onClick = { onApplyReadingPreset("compact") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("density_compact_chip")
                        )
                        CompactSegmentChip(
                            label = strings.densityStandard,
                            selected = settings.cardDensity == CardDensity.STANDARD,
                            onClick = { onApplyReadingPreset("standard") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("density_standard_chip")
                        )
                        CompactSegmentChip(
                            label = strings.densityComfortable,
                            selected = settings.cardDensity == CardDensity.COMFORTABLE && settings.eyeComfortMode != EyeComfortMode.WARM_SEPIA,
                            onClick = { onApplyReadingPreset("comfortable") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("density_comfortable_chip")
                        )
                        CompactSegmentChip(
                            label = if (lang == AppLanguage.ENGLISH) "Night Calm" else if (lang == AppLanguage.URDU) "رات موڈ" else "রাতের শান্ত",
                            selected = settings.themeMode == AppThemeMode.DARK && settings.eyeComfortMode == EyeComfortMode.WARM_SEPIA,
                            onClick = { onApplyReadingPreset("night_calm") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("preset_night_calm_chip")
                        )
                    }

                    // Expandable 4-Script Font Manager inside Category 1
                    TextButton(
                        onClick = { showFontSectionInsideAppearance = !showFontSectionInsideAppearance },
                        modifier = Modifier.testTag("settings_font_accordion")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FontDownload,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${strings.sectionFontManager} ($activeFontName)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (showFontSectionInsideAppearance) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(visible = showFontSectionInsideAppearance) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    FontSlot.BANGLA to "বাংলা",
                                    FontSlot.ARABIC to "العربية",
                                    FontSlot.ENGLISH to "English",
                                    FontSlot.URDU to "اردو"
                                ).forEach { (slot, tabLabel) ->
                                    CompactSegmentChip(
                                        label = tabLabel,
                                        selected = activeFontSlot == slot,
                                        onClick = { activeFontSlot = slot },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("font_slot_tab_${slot.key}")
                                    )
                                }
                            }

                            val previewFamily = remember(
                                activeFontSlot,
                                settings.selectedFontKey(activeFontSlot),
                                settings.uploadedFonts
                            ) {
                                FontCatalog.resolveSlotFont(activeFontSlot, settings)
                            }
                            val isRtlSlot = activeFontSlot == FontSlot.ARABIC || activeFontSlot == FontSlot.URDU
                            val sampleText = remember(activeFontSlot) {
                                FontCatalog.presetsFor(activeFontSlot).first().sampleText
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = colors.glassSurface,
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.30f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${strings.livePreviewLabel}: ${slotLabel(activeFontSlot, strings)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    CompositionLocalProvider(
                                        LocalLayoutDirection provides if (isRtlSlot) LayoutDirection.Rtl else LayoutDirection.Ltr
                                    ) {
                                        Text(
                                            text = sampleText,
                                            fontFamily = previewFamily,
                                            fontSize = when (activeFontSlot) {
                                                FontSlot.ARABIC -> 23.sp
                                                FontSlot.URDU -> 20.sp
                                                else -> 16.sp
                                            },
                                            lineHeight = when (activeFontSlot) {
                                                FontSlot.ARABIC, FontSlot.URDU -> 38.sp
                                                else -> 24.sp
                                            },
                                            color = colors.titleText,
                                            textAlign = if (isRtlSlot) TextAlign.End else TextAlign.Start,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            val selectedKey = settings.selectedFontKey(activeFontSlot)
                            FontCatalog.presetsFor(activeFontSlot).forEach { preset ->
                                val presetFont = remember(preset.resId, preset.boldResId) {
                                    FontCatalog.resolvePresetFamily(activeFontSlot, preset.key)
                                }
                                FontOptionRow(
                                    name = preset.displayName,
                                    sampleText = preset.sampleText,
                                    isRtlSample = isRtlSlot,
                                    previewFamily = presetFont,
                                    selected = selectedKey == preset.key,
                                    canDelete = false,
                                    onSelect = { onSelectFont(activeFontSlot, preset.key) },
                                    onDelete = {},
                                    testTag = "font_preset_${activeFontSlot.key}_${preset.key}"
                                )
                            }

                            val slotUploaded = settings.uploadedFontsFor(activeFontSlot)
                            if (slotUploaded.isNotEmpty()) {
                                slotUploaded.forEach { uploaded ->
                                    val uploadedKey = "${SettingsStore.UPLOADED_PREFIX}${uploaded.id}"
                                    val uploadedFamily = remember(uploaded.path) {
                                        FontCatalog.loadCustomFontFile(uploaded.path)
                                    }
                                    FontOptionRow(
                                        name = uploaded.name,
                                        sampleText = sampleText,
                                        isRtlSample = isRtlSlot,
                                        previewFamily = uploadedFamily,
                                        selected = selectedKey == uploadedKey,
                                        canDelete = true,
                                        onSelect = { onSelectFont(activeFontSlot, uploadedKey) },
                                        onDelete = { onDeleteUploadedFont(uploaded.id) },
                                        testTag = "font_uploaded_${uploaded.id}"
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlassPillButton(
                                    onClick = { fontPickerLauncher.launch(arrayOf("*/*")) },
                                    selected = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("upload_custom_font_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FileUpload,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.fontUploadForSlotBtn,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                TextButton(
                                    onClick = { onResetFontToDefault(activeFontSlot) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("reset_slot_font_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.RestartAlt,
                                        contentDescription = null,
                                        tint = colors.mutedText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = strings.reset,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.mutedText
                                    )
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = { showAdvancedDisplay = !showAdvancedDisplay },
                        modifier = Modifier.testTag("settings_advanced_display_toggle")
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> if (showAdvancedDisplay) "উন্নত ভিজ্যুয়াল অপশন লুকান" else "উন্নত ভিজ্যুয়াল ও স্বাগতম গাইড"
                                AppLanguage.URDU -> if (showAdvancedDisplay) "ایڈوانسڈ آپشن چھپائیں" else "ایڈوانسڈ آپشن اور ویلکم گائیڈ"
                                AppLanguage.ENGLISH -> if (showAdvancedDisplay) "Hide Advanced Effects" else "Advanced Effects & Welcome Guide"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent
                        )
                        Icon(
                            imageVector = if (showAdvancedDisplay) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedDisplay) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactSwitchRow(
                                title = strings.glassBlurToggle,
                                subtitle = strings.glassBlurHint,
                                checked = settings.liquidGlassBlur,
                                onCheckedChange = onSetLiquidGlassBlur,
                                switchTag = "liquid_glass_blur_switch"
                            )
                            CompactSwitchRow(
                                title = strings.bgAnimToggle,
                                subtitle = strings.bgAnimHint,
                                checked = settings.backgroundAnimation,
                                onCheckedChange = onSetBackgroundAnimation,
                                switchTag = "background_animation_switch"
                            )
                            GlassPillButton(
                                onClick = onReopenOnboarding,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_reopen_onboarding_btn"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "স্বাগতম ও সেটআপ গাইড পুনরায় দেখুন"
                                            AppLanguage.URDU -> "ویلکم گائیڈ دوبارہ دیکھیں"
                                            AppLanguage.ENGLISH -> "Reopen Welcome Setup Guide"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            TextButton(
                                onClick = onResetAppearanceDefaults,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_reset_appearance_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = null,
                                    tint = colors.mutedText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "অ্যাপিয়ারেন্স ডিফল্ট রিসেট করুন"
                                        AppLanguage.URDU -> "ظاہری شکل ڈیفالٹ پر بحال کریں"
                                        AppLanguage.ENGLISH -> "Reset Appearance to Defaults"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.mutedText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
            }

            // Category 2: কুরআন ও পড়া সেটিংস (Quran & Reading Settings)
            if (showReading) {
            item(key = "section_reading_quran") {
                val quranModeSummary = when (settings.quranReadingMode) {
                    QuranReadingMode.PAGE_SLIDE -> strings.quranReadingModeSlide
                    QuranReadingMode.VERTICAL_SCROLL -> strings.quranReadingModeScroll
                    QuranReadingMode.SURAH_CONTINUOUS -> strings.quranReadingModeContinuous
                }
                CompactAccordionCard(
                    title = strings.settingsReadingQuranTitle,
                    subtitle = "${formatDigits(settings.arabicFontSizeSp.roundToInt(), lang)}sp, $quranModeSummary",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    expanded = isSearching || activeSettingsPage == "reading" || expandedSection == "reading",
                    onToggle = {
                        expandedSection = if (expandedSection == "reading") null else "reading"
                    },
                    testTag = "settings_reading_accordion"
                ) {
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.URDU -> "بزرگ دوستانہ موڈ (بڑا متن)"
                            AppLanguage.ENGLISH -> "Elder-Friendly Mode (Large Text)"
                            AppLanguage.BANGLA -> "মুরব্বী মোড (বড় ও স্পষ্ট লেখা)"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "آسانی سے پڑھنے کے لیے عربی اور اردو فونٹ بڑا کرتا ہے"
                            AppLanguage.ENGLISH -> "Increases Arabic & translation text size for easy reading"
                            AppLanguage.BANGLA -> "এক ক্লিকে আরবি ও বাংলা ফন্ট বড় এবং চোখের আরামদায়ক করে"
                        },
                        checked = settings.elderFriendlyMode,
                        onCheckedChange = onSetElderFriendlyMode,
                        switchTag = "settings_elder_mode_switch"
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    // Live Reading Preview consolidated in Appearance & Fonts to avoid duplicate previews.

                    Text(
                        text = strings.quranReadingModeTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CompactSegmentChip(
                            label = strings.quranReadingModeSlide,
                            selected = settings.quranReadingMode == QuranReadingMode.PAGE_SLIDE,
                            onClick = { onSetQuranReadingMode(QuranReadingMode.PAGE_SLIDE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quran_mode_slide_chip")
                        )
                        CompactSegmentChip(
                            label = strings.quranReadingModeScroll,
                            selected = settings.quranReadingMode == QuranReadingMode.VERTICAL_SCROLL,
                            onClick = { onSetQuranReadingMode(QuranReadingMode.VERTICAL_SCROLL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quran_mode_scroll_chip")
                        )
                        CompactSegmentChip(
                            label = strings.quranReadingModeContinuous,
                            selected = settings.quranReadingMode == QuranReadingMode.SURAH_CONTINUOUS,
                            onClick = { onSetQuranReadingMode(QuranReadingMode.SURAH_CONTINUOUS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quran_mode_continuous_chip")
                        )
                    }

                    CompactSwitchRow(
                        title = strings.tapToTranslateToggle,
                        subtitle = strings.tapToTranslateHint,
                        checked = settings.tapToTranslateQuran,
                        onCheckedChange = onSetTapToTranslateQuran,
                        switchTag = "tap_to_translate_switch"
                    )

                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "তিলাওয়াতের ক্বারী"
                            AppLanguage.URDU -> "تلاوت کے قاری"
                            AppLanguage.ENGLISH -> "Quran Reciter (Qari)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IslamicContentBank.QARI_OPTIONS.forEach { qari ->
                            val shortName = when (qari.id) {
                                "ar.alafasy" -> when (lang) {
                                    AppLanguage.BANGLA -> "আফাসী"
                                    AppLanguage.URDU -> "عفاسی"
                                    AppLanguage.ENGLISH -> "Alafasy"
                                }
                                "ar.husary" -> when (lang) {
                                    AppLanguage.BANGLA -> "হুসারী"
                                    AppLanguage.URDU -> "حصری"
                                    AppLanguage.ENGLISH -> "Husary"
                                }
                                else -> when (lang) {
                                    AppLanguage.BANGLA -> "সুদাইস"
                                    AppLanguage.URDU -> "سدیس"
                                    AppLanguage.ENGLISH -> "Sudais"
                                }
                            }
                            CompactSegmentChip(
                                label = shortName,
                                selected = settings.selectedQariId == qari.id,
                                onClick = { onSetSelectedQariId(qari.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_qari_${qari.id}")
                            )
                        }
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    // Keep Screen Awake toggle lives in the top Hub quick-toggle strip (no duplicate here).
                    CompactSwitchRow(
                        title = strings.defaultTranslationToggle,
                        checked = settings.defaultShowTranslation,
                        onCheckedChange = onSetDefaultShowTranslation
                    )
                    CompactSwitchRow(
                        title = strings.defaultVirtueToggle,
                        checked = settings.defaultShowVirtue,
                        onCheckedChange = onSetDefaultShowVirtue
                    )

                    TextButton(
                        onClick = { showAdvancedReading = !showAdvancedReading },
                        modifier = Modifier.testTag("settings_advanced_reading_toggle")
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> if (showAdvancedReading) "ফন্ট স্লাইডার লুকান" else "উন্নত ফন্ট সাইজ কাস্টমাইজেশন"
                                AppLanguage.URDU -> if (showAdvancedReading) "فونٹ سلائیڈر چھپائیں" else "ایڈوانسڈ فونٹ سائز"
                                AppLanguage.ENGLISH -> if (showAdvancedReading) "Hide Font Sliders" else "Advanced Font Sliders"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent
                        )
                        Icon(
                            imageVector = if (showAdvancedReading) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedReading) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactSliderRow(
                                label = strings.arabicSizeLabel,
                                valueText = "${formatDigits(settings.arabicFontSizeSp.roundToInt(), lang)}sp",
                                value = settings.arabicFontSizeSp,
                                valueRange = 18f..42f,
                                onValueChange = onSetArabicSize
                            )
                            CompactSliderRow(
                                label = when (lang) {
                                    AppLanguage.URDU -> "قرآن مجید کا عربی خط سائز"
                                    AppLanguage.ENGLISH -> "Quran Mushaf Arabic Size"
                                    AppLanguage.BANGLA -> "কুরআন মুসহাফ আরবি ফন্ট সাইজ"
                                },
                                valueText = "${formatDigits(settings.quranArabicFontSizeSp.roundToInt(), lang)}sp",
                                value = settings.quranArabicFontSizeSp,
                                valueRange = 16f..34f,
                                onValueChange = onSetQuranArabicSize
                            )
                            CompactSwitchRow(
                                title = when (lang) {
                                    AppLanguage.URDU -> "قرآن پنچ زوم (دو انگلیوں سے)"
                                    AppLanguage.ENGLISH -> "Quran Pinch-to-Zoom"
                                    AppLanguage.BANGLA -> "কুরআন পিঞ্চ জুম (২ আঙুলে)"
                                },
                                subtitle = when (lang) {
                                    AppLanguage.URDU -> "بند رکھنے سے معمولی چھونے سے خط بڑا چھوٹا نہیں ہوگا"
                                    AppLanguage.ENGLISH -> "Off by default to avoid accidental touch resizing"
                                    AppLanguage.BANGLA -> "বন্ধ থাকলে হাত লাগলে আয়াতের মাপ বদলাবে না"
                                },
                                checked = settings.quranPinchZoomEnabled,
                                onCheckedChange = onSetQuranPinchZoomEnabled,
                                switchTag = "settings_quran_pinch_zoom_switch"
                            )
                            CompactSliderRow(
                                label = strings.bodySizeLabel,
                                valueText = "${formatDigits(settings.bodyFontSizeSp.roundToInt(), lang)}sp",
                                value = settings.bodyFontSizeSp,
                                valueRange = 13f..22f,
                                onValueChange = onSetBodySize
                            )
                            CompactSliderRow(
                                label = strings.arabicLineHeightLabel,
                                valueText = String.format("%.1fx", settings.arabicLineHeightMultiplier),
                                value = settings.arabicLineHeightMultiplier,
                                valueRange = 1.4f..2.5f,
                                onValueChange = onSetArabicLineHeight
                            )
                            TextButton(
                                onClick = onResetLayoutSizes,
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .testTag("reset_sizes_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.resetSizesBtn, color = colors.primaryAccent)
                            }
                        }
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "حدیث لائبریری ترتیبات (عربی + اردو/بنگلہ/انگریزی)"
                            AppLanguage.ENGLISH -> "Hadith Library Settings (Arabic + Bangla/Urdu/English)"
                            AppLanguage.BANGLA -> "হাদিস লাইব্রেরি সেটিংস (আরবি + বাংলা/উর্দু/ইংরেজি)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "آن لائن پیک میں دستیاب ترجمہ منتخب کریں (کوئی تلفظ/رومن نہیں)۔"
                            AppLanguage.ENGLISH -> "Choose translation language available in packs."
                            AppLanguage.BANGLA -> "অনলাইন প্যাক অনুযায়ী হাদিসের অনুবাদের ভাষা বেছে নিন।"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSegmentChip(
                            label = "বাংলা",
                            selected = settings.hadithTranslationLang == "bn" || (settings.hadithTranslationLang != "ur" && settings.hadithTranslationLang != "en"),
                            onClick = { onSetHadithTranslationLang("bn") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_hadith_lang_bn")
                        )
                        CompactSegmentChip(
                            label = "اردو",
                            selected = settings.hadithTranslationLang == "ur",
                            onClick = { onSetHadithTranslationLang("ur") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_hadith_lang_ur")
                        )
                        CompactSegmentChip(
                            label = "English",
                            selected = settings.hadithTranslationLang == "en",
                            onClick = { onSetHadithTranslationLang("en") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_hadith_lang_en")
                        )
                    }
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.URDU -> "اردو اور بنگلہ دونوں ترجمے ساتھ دکھائیں"
                            AppLanguage.ENGLISH -> "Show both Bangla & Urdu translations"
                            AppLanguage.BANGLA -> "বাংলা ও উর্দু উভয় অনুবাদ একসাথে দেখান"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "اصل عربی متن ہمیشہ RTL میں رہے گا"
                            AppLanguage.ENGLISH -> "Original Arabic text is always displayed RTL"
                            AppLanguage.BANGLA -> "আরবি মূল সবসময় RTL-এ প্রদর্শিত থাকবে"
                        },
                        checked = settings.hadithShowBothTranslations,
                        onCheckedChange = onSetHadithShowBothTranslations,
                        switchTag = "settings_hadith_both_switch"
                    )
                    CompactSliderRow(
                        label = when (lang) {
                            AppLanguage.URDU -> "حدیث عربی فونٹ سائز"
                            AppLanguage.ENGLISH -> "Hadith Arabic Font Size"
                            AppLanguage.BANGLA -> "হাদিস আরবি ফন্ট সাইজ"
                        },
                        valueText = "${formatDigits(settings.hadithArabicFontSizeSp.roundToInt(), lang)}sp",
                        value = settings.hadithArabicFontSizeSp,
                        valueRange = 18f..36f,
                        onValueChange = onSetHadithArabicFontSize
                    )
                    CompactSliderRow(
                        label = when (lang) {
                            AppLanguage.URDU -> "حدیث ترجمہ فونٹ سائز"
                            AppLanguage.ENGLISH -> "Hadith Translation Font Size"
                            AppLanguage.BANGLA -> "হাদিস অনুবাদ ফন্ট সাইজ"
                        },
                        valueText = "${formatDigits(settings.hadithTranslationFontSizeSp.roundToInt(), lang)}sp",
                        value = settings.hadithTranslationFontSizeSp,
                        valueRange = 12f..22f,
                        onValueChange = onSetHadithTranslationFontSize
                    )
                }
            }
            }

            // Category 3: নামায ও হিজরি ক্যালেন্ডার (Prayer Location & Hijri Bangladesh Moon Sync)
            if (showPrayer) {
            item(key = "section_prayer_hijri") {
                val activeCity = remember(settings.prayerCityId) {
                    PrayerTimeCalculator.cityById(settings.prayerCityId)
                }
                val currentLocationText = if (
                    settings.gpsLatitude != null &&
                    settings.gpsLongitude != null &&
                    settings.gpsLocationLabel.isNotBlank()
                ) {
                    settings.gpsLocationLabel
                } else {
                    activeCity.displayName(lang)
                }
                val liveHijri = remember(
                    settings.prayerCityId,
                    settings.gpsLatitude,
                    settings.gpsLongitude,
                    settings.hijriDayOffset,
                    settings.hijriNewDayAtMaghrib,
                    settings.autoBangladeshMoonSync
                ) {
                    HijriDateHelper.ensureLoaded(context)
                    HijriDateHelper.fromSettings(settings)
                }
                val bdBadge = remember(
                    settings.prayerCityId,
                    settings.gpsLatitude,
                    settings.gpsLongitude,
                    settings.autoBangladeshMoonSync,
                    lang
                ) {
                    HijriDateHelper.bangladeshSyncBadge(settings, lang)
                }

                CompactAccordionCard(
                    title = when (lang) {
                        AppLanguage.BANGLA -> "নামায ও হিজরি ক্যালেন্ডার"
                        AppLanguage.URDU -> "نماز اور ہجری کیلنڈر"
                        AppLanguage.ENGLISH -> "Prayer Location & Hijri Calendar"
                    },
                    subtitle = "$currentLocationText, ${liveHijri.formatted(lang)}",
                    icon = Icons.Filled.CalendarMonth,
                    expanded = isSearching || activeSettingsPage == "prayer_hijri" || expandedSection == "prayer_hijri",
                    onToggle = {
                        expandedSection = if (expandedSection == "prayer_hijri") null else "prayer_hijri"
                    },
                    testTag = "settings_hijri_accordion"
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "نماز ٹریکنگ کی ترتیبات"
                            AppLanguage.ENGLISH -> "Namaz Tracking Settings"
                            AppLanguage.BANGLA -> "নামাজ ট্র্যাকিং সেটিংস"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.URDU -> "سنت (مؤکدہ و غیر مؤکدہ) ٹریکنگ"
                            AppLanguage.ENGLISH -> "Sunnah (Mu'akkadah & Ghair) Tracking"
                            AppLanguage.BANGLA -> "সুন্নত (মুয়াক্কাদা ও গায়রে মুয়াক্কাদা) ট্র্যাকিং"
                        },
                        subtitle = when (lang) {
                            AppLanguage.URDU -> "فرض اور وتر کے ساتھ الگ رکعت وار حساب رکھیں"
                            AppLanguage.ENGLISH -> "Track Sunnah rakats separately alongside Fard & Witr"
                            AppLanguage.BANGLA -> "ফরজ ও বিতরের সাথে আলাদা রাকাতভিত্তিক হিসাব রাখুন"
                        },
                        checked = settings.namazSunnahTrackingEnabled,
                        onCheckedChange = onSetNamazSunnahTrackingEnabled,
                        switchTag = "settings_namaz_sunnah_switch"
                    )
                    CompactSliderRow(
                        label = when (lang) {
                            AppLanguage.URDU -> "روزانہ نفل ہدف (اختیاری)"
                            AppLanguage.ENGLISH -> "Daily Nafl Goal (Optional)"
                            AppLanguage.BANGLA -> "দৈনিক নফল লক্ষ্য (ঐচ্ছিক)"
                        },
                        valueText = when (lang) {
                            AppLanguage.URDU -> "${formatDigits(settings.naflDailyGoalRakats, lang)} رکعت"
                            AppLanguage.ENGLISH -> "${settings.naflDailyGoalRakats} rakats"
                            AppLanguage.BANGLA -> "${formatDigits(settings.naflDailyGoalRakats, lang)} রাকাত"
                        },
                        value = settings.naflDailyGoalRakats.toFloat(),
                        valueRange = 0f..20f,
                        onValueChange = { onSetNaflDailyGoalRakats(it.roundToInt()) }
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "رپورٹ کا ڈیفالٹ منظر"
                            AppLanguage.ENGLISH -> "Default Report View"
                            AppLanguage.BANGLA -> "রিপোর্টের ডিফল্ট ভিউ"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val reportLabels = when (lang) {
                            AppLanguage.URDU -> listOf("daily" to "روزانہ", "weekly" to "ہفتہ وار", "monthly" to "ماہانہ")
                            AppLanguage.ENGLISH -> listOf("daily" to "Daily", "weekly" to "Weekly", "monthly" to "Monthly")
                            AppLanguage.BANGLA -> listOf("daily" to "দৈনিক", "weekly" to "সাপ্তাহিক", "monthly" to "মাসিক")
                        }
                        reportLabels.forEach { (key, lbl) ->
                            CompactSegmentChip(
                                label = lbl,
                                selected = settings.namazReportDefaultView == key,
                                onClick = { onSetNamazReportDefaultView(key) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_namaz_view_$key")
                            )
                        }
                    }
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    // Location Card Row + Change Button
                    Surface(
                        onClick = { showLocationDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_location_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "আপনার লোকেশন ও নামাযের এলাকা"
                                        AppLanguage.URDU -> "آپ کی لوکیشن اور نماز کا علاقہ"
                                        AppLanguage.ENGLISH -> "Your Location & Prayer Area"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentLocationText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = { showLocationDialog = true },
                                shape = CircleShape,
                                color = colors.primaryAccent,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_change_location_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "পরিবর্তন"
                                            AppLanguage.URDU -> "تبدیل"
                                            AppLanguage.ENGLISH -> "Change"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primaryAccent.contrastOnAccent(),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Live Hijri Preview Pill + Bangladesh Moon Sighting Sync
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.08f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = liveHijri.formatted(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (bdBadge != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.doneAccent.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = bdBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.doneAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            val syncInfo = remember { HijriDateHelper.ensureLoaded(context) }
                            if (syncInfo.noteBn.isNotBlank()) {
                                Text(
                                    text = syncInfo.noteBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }

                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "বাংলাদেশ জাতীয় চাঁদ দেখা কমিটি অটো-সিঙ্ক"
                            AppLanguage.URDU -> "بنگلہ دیش ہجری چاند دیکھنے کی کمیٹی آٹو سنک"
                            AppLanguage.ENGLISH -> "Auto Bangladesh Moon Sighting Sync"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "২৯ তারিখে চাঁদ দেখার ঘোষণার সাথে স্বয়ংক্রিয়ভাবে তারিখ সমন্বয় করবে"
                            AppLanguage.URDU -> "29 تاریخ کو چاند نظر آنے کے اعلان کے مطابق خودکار تاریخ"
                            AppLanguage.ENGLISH -> "Automatically aligns Hijri dates when Bangladesh announces sighting"
                        },
                        checked = settings.autoBangladeshMoonSync,
                        onCheckedChange = onSetAutoBangladeshMoonSync,
                        switchTag = "settings_bd_moon_sync_switch"
                    )

                    GlassPillButton(
                        onClick = onRefreshBangladeshMoonSync,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_bd_moon_sync_refresh_btn"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sync,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "চাঁদের তারিখ এখনই সিঙ্ক করুন"
                                    AppLanguage.URDU -> "ہجری تاریخ ابھی سنک کریں"
                                    AppLanguage.ENGLISH -> "Sync Hijri Moon Calendar Now"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "মাগরিবের পর হিজরি দিন পরিবর্তন"
                            AppLanguage.URDU -> "مغرب کے بعد نیا ہجری دن شروع"
                            AppLanguage.ENGLISH -> "Advance Hijri Day at Maghrib"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "ইসলামী নিয়ম অনুযায়ী সূর্যাস্তের পর পরবর্তী হিজরি তারিখ দেখাবে"
                            AppLanguage.URDU -> "اسلامی اصول کے مطابق غروب آفتاب کے بعد اگلا دن دکھائے گا"
                            AppLanguage.ENGLISH -> "Advances the Islamic date after sunset following lunar rules"
                        },
                        checked = settings.hijriNewDayAtMaghrib,
                        onCheckedChange = onSetHijriNewDayAtMaghrib,
                        switchTag = "settings_hijri_maghrib_switch"
                    )

                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "ম্যানুয়াল হিজরি তারিখ সমন্বয় (দিন)"
                            AppLanguage.URDU -> "دستی ہجری تاریخ ایڈجسٹمنٹ"
                            AppLanguage.ENGLISH -> "Manual Hijri Date Adjustment (Days)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(-2, -1, 0, 1, 2).forEach { offset ->
                            val lbl = if (offset > 0) "+${formatDigits(offset, lang)}" else formatDigits(offset, lang)
                            CompactSegmentChip(
                                label = lbl,
                                selected = settings.hijriDayOffset == offset,
                                onClick = { onSetHijriDayOffset(offset) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hijri_offset_chip_$offset")
                            )
                        }
                    }
                }

                if (showLocationDialog) {
                    AlertDialog(
                        onDismissRequest = { showLocationDialog = false },
                        title = {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "লোকেশন নির্বাচন করুন"
                                    AppLanguage.URDU -> "لوکیشن منتخب کریں"
                                    AppLanguage.ENGLISH -> "Select Location"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 460.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CascadingLocationPicker(
                                    language = lang,
                                    currentCityId = settings.prayerCityId,
                                    customLat = settings.gpsLatitude,
                                    customLng = settings.gpsLongitude,
                                    customLocationName = settings.gpsLocationLabel,
                                    startEmptyForWizard = false,
                                    onLocationSelected = { lat, lng, label, _ ->
                                        onUpdateGpsLocation(lat, lng, label)
                                    }
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = { showLocationDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                modifier = Modifier.testTag("settings_location_save_btn")
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "সংরক্ষণ করুন"
                                        AppLanguage.URDU -> "محفوظ کریں"
                                        AppLanguage.ENGLISH -> "Save"
                                    },
                                    color = colors.primaryAccent.contrastOnAccent(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    )
                }
            }
            }

            // Category 4: আমল, তাসবীহ, রিমাইন্ডার ও কাস্টম ওযীফা
            if (showReminders) {
            item(key = "section_amal_tasbih_reminders") {
                data class ReminderConfig(
                    val waqtId: String,
                    val title: String,
                    val subtitle: String,
                    val enabled: Boolean,
                    val hour: Int,
                    val minute: Int
                )
                val reminders = listOf(
                    ReminderConfig("fajr", strings.reminderFajrTitle, strings.reminderFajrNotifBody, settings.fajrReminderEnabled, settings.fajrReminderHour, settings.fajrReminderMinute),
                    ReminderConfig("zuhr", strings.reminderZuhrTitle, strings.reminderZuhrNotifBody, settings.zuhrReminderEnabled, settings.zuhrReminderHour, settings.zuhrReminderMinute),
                    ReminderConfig("asr", strings.reminderAsrTitle, strings.reminderAsrNotifBody, settings.asrReminderEnabled, settings.asrReminderHour, settings.asrReminderMinute),
                    ReminderConfig("maghrib", strings.reminderMaghribTitle, strings.reminderMaghribNotifBody, settings.maghribReminderEnabled, settings.maghribReminderHour, settings.maghribReminderMinute),
                    ReminderConfig("isha", strings.reminderIshaTitle, strings.reminderIshaNotifBody, settings.ishaReminderEnabled, settings.ishaReminderHour, settings.ishaReminderMinute),
                    ReminderConfig("juma", strings.reminderJumaTitle, strings.reminderJumaNotifBody, settings.jumaReminderEnabled, settings.jumaReminderHour, settings.jumaReminderMinute)
                )
                val activeCount = reminders.count { it.enabled }

                CompactAccordionCard(
                    title = when (lang) {
                        AppLanguage.BANGLA -> "আমল, তাসবীহ ও ওয়াক্ত রিমাইন্ডার"
                        AppLanguage.URDU -> "اعمال، تسبیح اور اوقات کی یاددہانی"
                        AppLanguage.ENGLISH -> "Amal, Tasbih & Waqt Reminders"
                    },
                    subtitle = "${formatDigits(activeCount, lang)} ${strings.reminderSectionSub}, ${formatDigits(customAmals.size, lang)} ${strings.amalsCountSuffix}",
                    icon = Icons.Filled.NotificationsActive,
                    expanded = isSearching || activeSettingsPage == "amal_reminders" || expandedSection == "amal_reminders",
                    onToggle = {
                        expandedSection = if (expandedSection == "amal_reminders") null else "amal_reminders"
                    },
                    testTag = "settings_reminders_accordion"
                ) {
                    CompactSwitchRow(
                        title = strings.hapticToggle,
                        checked = settings.hapticEnabled,
                        onCheckedChange = onSetHaptic
                    )
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "আমল সম্পন্ন হলে শুভেচ্ছা বার্তা"
                            AppLanguage.URDU -> "عمل مکمل ہونے پر مبارکباد نوٹیفکیشن"
                            AppLanguage.ENGLISH -> "Completion Alert on Target Reached"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "তাসবীহের নির্দিষ্ট সংখ্যা পূর্ণ হলে স্ক্রিনে আলতো বার্তা দেখাবে"
                            AppLanguage.URDU -> "مقررہ تعداد مکمل ہونے پر اسکرین پر اطلاع دکھائے گا"
                            AppLanguage.ENGLISH -> "Shows an uplifting snackbar once your Dhikr target is reached"
                        },
                        checked = settings.amalCompletionAlertEnabled,
                        onCheckedChange = onSetAmalCompletionAlertEnabled,
                        switchTag = "settings_amal_completion_alert_switch"
                    )
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "সোয়াইপে পরবর্তী আমল ০ থেকে শুরু"
                            AppLanguage.URDU -> "سوائپ کرنے پر اگلا عمل صفر سے شروع"
                            AppLanguage.ENGLISH -> "Reset Next Amal to Zero on Swipe"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "তাসবীহ শীট সোয়াইপ করে পরের আমলে গেলে কাউন্টার ০ থেকে নতুন করে শুরু হবে"
                            AppLanguage.URDU -> "سوائپ کر کے اگلے عمل پر جانے پر گنتی صفر سے شروع ہوگی"
                            AppLanguage.ENGLISH -> "Starts the next counter from 0 whenever you swipe between amals"
                        },
                        checked = settings.amalSwipeAutoReset,
                        onCheckedChange = onSetAmalSwipeAutoReset,
                        switchTag = "settings_amal_swipe_reset_switch"
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    Text(
                        text = strings.autoResetModeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSegmentChip(
                            label = strings.resetMidnight,
                            selected = settings.dailyResetMode == DailyResetMode.MIDNIGHT,
                            onClick = { onSetResetMode(DailyResetMode.MIDNIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactSegmentChip(
                            label = strings.resetFajr,
                            selected = settings.dailyResetMode == DailyResetMode.FAJR,
                            onClick = { onSetResetMode(DailyResetMode.FAJR) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactSegmentChip(
                            label = strings.resetManual,
                            selected = settings.dailyResetMode == DailyResetMode.MANUAL,
                            onClick = { onSetResetMode(DailyResetMode.MANUAL) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "বিঃদ্রঃ: রাত ১২টায় রিসেট চালু থাকলেও এশার ওজিফা ও আমলগুলো ফজরের ওয়াক্ত শুরু হওয়ার পর রিসেট হয়।"
                            AppLanguage.URDU -> "نوٹ: رات ۱۲ بجے ری سیٹ منتخب ہونے پر بھی عشاء کے وظائف فجر شروع ہونے پر ری سیٹ ہوتے ہیں۔"
                            AppLanguage.ENGLISH -> "Note: Even with Midnight reset enabled, Isha wazaif remain active until Fajr begins."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )

                    GlassPillButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_today_progress_btn"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = strings.resetTodayBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    // Custom Multi-Category Amals Manager
                    GlassPillButton(
                        onClick = { showMultiAmalDialog = true },
                        selected = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_add_custom_amal_btn")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.addMultiCategoryAmalBtn,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    // 5-Waqt + Jummah Reminder Controls
                    Text(
                        text = strings.reminderSectionTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "চাঁদের তারিখের আমল নোটিফিকেশন"
                            AppLanguage.URDU -> "چاند کی تاریخ کے اعمال نوٹیفکیشن"
                            AppLanguage.ENGLISH -> "Hijri Date Book Amals Alert"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "আজকের চাঁদের তারিখ অনুযায়ী বইয়ের বিশেষ আমল ও পদ্ধতির দৈনিক সতর্কবার্তা"
                            AppLanguage.URDU -> "آج کی ہجری تاریخ کے کتابی اعمال اور طریقۂ عمل کی یاددہانی"
                            AppLanguage.ENGLISH -> "Daily reminder for today's Hijri date amals and how to observe them"
                        },
                        checked = settings.hijriAmalReminderEnabled,
                        onCheckedChange = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun {
                                    onSetHijriAmalReminderEnabled(true)
                                }
                            } else {
                                onSetHijriAmalReminderEnabled(false)
                            }
                        },
                        switchTag = "settings_hijri_amal_reminder_switch"
                    )
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "নামাযের ৩৫ মিনিট পর যিকির ও ওযিফা"
                            AppLanguage.URDU -> "نماز کے ۳۵ منٹ بعد ذکر و وظائف"
                            AppLanguage.ENGLISH -> "Post-Prayer Zikr & Wazifa (35m)"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "প্রতি ওয়াক্তের নামাযের পর তাসবীহ, দরূদ ও ওযিফার স্মরণ"
                            AppLanguage.URDU -> "ہر نماز کے بعد تسبیحات اور روزانہ وظیفے کی یاددہانی"
                            AppLanguage.ENGLISH -> "Gentle follow-up 35 min after each waqt for Tasbih and Wazifa"
                        },
                        checked = settings.postPrayerZikrReminderEnabled,
                        onCheckedChange = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun { onSetPostPrayerZikrReminderEnabled(true) }
                            } else {
                                onSetPostPrayerZikrReminderEnabled(false)
                            }
                        },
                        switchTag = "settings_post_prayer_zikr_switch"
                    )
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "তাহাজ্জুদ ও শেষ রাতের রিমাইন্ডার"
                            AppLanguage.URDU -> "تہجد اور سحر کا الارم"
                            AppLanguage.ENGLISH -> "Tahajjud & Pre-Dawn Alert"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "রাতের শেষ তৃতীয়াংশ শুরু হলে তাহাজ্জুদ ও দোয়ার অ্যালার্ট"
                            AppLanguage.URDU -> "رات کے آخری حصے کے آغاز پر تہجد اور دعا کی اطلاع"
                            AppLanguage.ENGLISH -> "Alert at start of last third of night for Tahajjud and Dua"
                        },
                        checked = settings.tahajjudReminderEnabled,
                        onCheckedChange = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun { onSetTahajjudReminderEnabled(true) }
                            } else {
                                onSetTahajjudReminderEnabled(false)
                            }
                        },
                        switchTag = "settings_tahajjud_reminder_switch"
                    )
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "৩টি মাকরূহ ও নিষিদ্ধ ওয়াক্ত সতর্কতা"
                            AppLanguage.URDU -> "۳ مکروہ اوقات کی تنبیہ"
                            AppLanguage.ENGLISH -> "3 Forbidden / Makruh Time Alerts"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "সূর্যোদয়, দ্বিপ্রহর (যাওয়াল) ও সূর্যাস্তের পূর্ব সময়ে অ্যালার্ট"
                            AppLanguage.URDU -> "طلوعِ آفتاب، زوال اور غروب سے قبل مکروہ وقت کی اطلاع"
                            AppLanguage.ENGLISH -> "Alerts at Sunrise, Solar Noon (Zawal), and Pre-Sunset"
                        },
                        checked = settings.makruhAlertEnabled,
                        onCheckedChange = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun { onSetMakruhAlertEnabled(true) }
                            } else {
                                onSetMakruhAlertEnabled(false)
                            }
                        },
                        switchTag = "settings_makruh_alert_switch"
                    )
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "রাতের মাসনূন সূরা (এশার ২৫ মিনিট পর)"
                            AppLanguage.URDU -> "رات کی مسنون سورتیں (عشاء کے ۲۵ منٹ بعد)"
                            AppLanguage.ENGLISH -> "Night Sunnah Surahs Alert"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "ঘুমানোর আগে সূরা মুলক, ওয়াক্বিয়াহ ও বাকারার শেষ ২ আয়াতের রিমাইন্ডার"
                            AppLanguage.URDU -> "سورہ ملک، واقعہ اور سورہ بقرہ کی آخری دو آیات کی یاددہانی"
                            AppLanguage.ENGLISH -> "Reminder for Surah Mulk, Waqiah, and last 2 ayahs of Baqarah"
                        },
                        checked = settings.nightSurahsReminderEnabled,
                        onCheckedChange = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun { onSetNightSurahsReminderEnabled(true) }
                            } else {
                                onSetNightSurahsReminderEnabled(false)
                            }
                        },
                        switchTag = "settings_night_surahs_switch"
                    )
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "সুন্নাত তাড়াতাড়ি ঘুম (এশার ২ ঘণ্টা পর)"
                            AppLanguage.URDU -> "جلدی سونے کی سنت (عشاء کے ۲ گھنٹے بعد)"
                            AppLanguage.ENGLISH -> "Early Sunnah Sleep Reminder"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "ফজর ও তাহাজ্জুদে সতেজ ওঠার জন্য তাড়াতাড়ি ঘুমানোর স্মরণ"
                            AppLanguage.URDU -> "فجر و تہجد میں آسانی کے لیے جلدی آرام کی یاددہانی"
                            AppLanguage.ENGLISH -> "Bedtime reminder 2h after Isha to wake easily for Fajr"
                        },
                        checked = settings.earlySleepReminderEnabled,
                        onCheckedChange = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun { onSetEarlySleepReminderEnabled(true) }
                            } else {
                                onSetEarlySleepReminderEnabled(false)
                            }
                        },
                        switchTag = "settings_early_sleep_switch"
                    )
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))

                    // 15 min Waqt End Warning Switch
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "ওয়াক্ত শেষ হওয়ার ১৫ মিনিট পূর্বে সতর্কবার্তা"
                            AppLanguage.URDU -> "وقت ختم ہونے سے ۱۵ منٹ قبل الرٹ"
                            AppLanguage.ENGLISH -> "15 min Waqt End Warning"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "ওয়াক্ত পার হওয়ার আগেই নামায আদায়ে স্মরণ করিয়ে দেবে"
                            AppLanguage.URDU -> "وقت گزرنے سے قبل نماز ادا کرنے کی یاددہانی"
                            AppLanguage.ENGLISH -> "Alerts you 15 minutes before the waqt expires"
                        },
                        checked = settings.waqtEndWarningEnabled,
                        onCheckedChange = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun { onSetWaqtEndWarningEnabled(true) }
                            } else {
                                onSetWaqtEndWarningEnabled(false)
                            }
                        },
                        switchTag = "settings_waqt_end_warning_switch"
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))

                    // Pre-Sunrise Fajr Ending Alert Switch
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "সূর্যোদয় আসন্ন সতর্কবার্তা (ফজর সমাপ্তি)"
                            AppLanguage.URDU -> "طلوعِ آفتاب قریب الرٹ (اختتامِ فجر)"
                            AppLanguage.ENGLISH -> "Pre-Sunrise Fajr Ending Alert"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "সূর্যোদয়ের ১৫ মিনিট আগে ফজরের ওয়াক্ত শেষ হওয়ার শেষ সতর্কবার্তা"
                            AppLanguage.URDU -> "طلوع سے ۱۵ منٹ قبل فجر کی آخری یاددہانی"
                            AppLanguage.ENGLISH -> "Alerts 15 min before sunrise so you do not miss Fajr"
                        },
                        checked = settings.preSunriseAlertEnabled,
                        onCheckedChange = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun { onSetPreSunriseAlertEnabled(true) }
                            } else {
                                onSetPreSunriseAlertEnabled(false)
                            }
                        },
                        switchTag = "settings_pre_sunrise_alert_switch"
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))

                    // Ishraq Prayer Time Alert Switch
                    CompactSwitchRow(
                        title = when (lang) {
                            AppLanguage.BANGLA -> "ইশরাক নামাযের ওয়াক্ত শুরু অ্যালার্ট"
                            AppLanguage.URDU -> "نمازِ اشراق وقت شروع الرٹ"
                            AppLanguage.ENGLISH -> "Ishraq Prayer Time Alert"
                        },
                        subtitle = when (lang) {
                            AppLanguage.BANGLA -> "সূর্যোদয়ের ২০ মিনিট পর মাকরূহ সময় শেষ হলে ইশরাকের নফল নামাযের স্মরণ"
                            AppLanguage.URDU -> "طلوع کے ۲۰ منٹ بعد مکروہ وقت ختم ہونے پر اشراق کی یاددہانی"
                            AppLanguage.ENGLISH -> "Alerts 20 min after sunrise when forbidden window ends"
                        },
                        checked = settings.ishraqAlertEnabled,
                        onCheckedChange = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun { onSetIshraqAlertEnabled(true) }
                            } else {
                                onSetIshraqAlertEnabled(false)
                            }
                        },
                        switchTag = "settings_ishraq_alert_switch"
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))

                    // Azan Sound Mode Selector & Preview
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("settings_azan_sound_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "আযান ও রিমাইন্ডার সাউন্ড"
                                            AppLanguage.URDU -> "اذان و یاددہانی کی آواز"
                                            AppLanguage.ENGLISH -> "Azan & Reminder Sound"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (playingSoundMode != null) {
                                    GlassPillButton(
                                        onClick = { stopPreviewSound() },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("btn_stop_sound_preview")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Stop,
                                                contentDescription = "Stop",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.BANGLA -> "বন্ধ করুন"
                                                    AppLanguage.URDU -> "بند کریں"
                                                    AppLanguage.ENGLISH -> "Stop"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "নামাযের ওয়াক্ত শুরু হলে কোন ধরনের আযান বা সুর শুনতে চান নির্বাচন করুন:"
                                    AppLanguage.URDU -> "نماز کا وقت شروع ہونے پر کس قسم کی آواز سننا چاہتے ہیں منتخب کریں:"
                                    AppLanguage.ENGLISH -> "Select the audio alert style played at the start of prayer times:"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )

                            val soundOptions = when (lang) {
                                AppLanguage.URDU -> listOf(
                                    Triple(AzanSoundMode.FULL_AZAN, "مسجد الحرام (مکہ) مکمل اذان", "اصل خوش الحان انسانی آواز میں مکمل اذان (3:22)"),
                                    Triple(AzanSoundMode.HAYYA_ALAL_FALAH, "حی علی الفلاح (اصل اذان)", "مکہ مکرمہ کی اصل اذان کا مختصر 11 سیکنڈ کلپ"),
                                    Triple(AzanSoundMode.TONE_ONLY, "نرم دھن (ٹون)", "پرسکون اور ہلکی اطلاع کی آواز"),
                                    Triple(AzanSoundMode.SILENT, "خاموش (صرف نوٹیفکیشن)", "بغیر آواز کے پیغام")
                                )
                                AppLanguage.ENGLISH -> listOf(
                                    Triple(AzanSoundMode.FULL_AZAN, "Masjid al-Haram (Makkah) Full Azan", "Authentic full human-voice Azan (3:22)"),
                                    Triple(AzanSoundMode.HAYYA_ALAL_FALAH, "Hayya 'alal Falah (Real Azan)", "Short 11-second clip from the Makkah Azan"),
                                    Triple(AzanSoundMode.TONE_ONLY, "Soft Alert Tone", "Calm and subtle chime"),
                                    Triple(AzanSoundMode.SILENT, "Silent (Notification Only)", "Visual notification with no sound")
                                )
                                AppLanguage.BANGLA -> listOf(
                                    Triple(AzanSoundMode.FULL_AZAN, "মসজিদুল হারাম (মক্কা) পূর্ণ আযান", "আসল সুমধুর মানব কণ্ঠের পূর্ণ আযান (৩:২২)"),
                                    Triple(AzanSoundMode.HAYYA_ALAL_FALAH, "হাইয়া আলাল ফালাহ (আসল আযান)", "মক্কার আসল আযান থেকে সংক্ষিপ্ত ১১ সেকেন্ড"),
                                    Triple(AzanSoundMode.TONE_ONLY, "কোমল সুর (টোন)", "শান্ত ও পরিমিত সংকেত সুর"),
                                    Triple(AzanSoundMode.SILENT, "নীরব (শুধু নোটিফিকেশন)", "শব্দহীন ও নীরব বার্তা")
                                )
                            }

                            soundOptions.forEach { (mode, labelBn, subBn) ->
                                val selected = settings.azanSoundMode == mode
                                val isCurrentlyPlaying = playingSoundMode == mode
                                Surface(
                                    onClick = { onSetAzanSoundMode(mode) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f) else colors.glassSurface,
                                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("sound_mode_${mode.name}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (selected) colors.primaryAccent else colors.mutedText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.BANGLA -> labelBn
                                                        AppLanguage.URDU -> when (mode) {
                                                            AzanSoundMode.FULL_AZAN -> "مکمل اذان"
                                                            AzanSoundMode.HAYYA_ALAL_FALAH -> "حی علی الفلاح"
                                                            AzanSoundMode.TONE_ONLY -> "ہلکی ٹون"
                                                            AzanSoundMode.SILENT -> "خاموش (صرف اطلاع)"
                                                        }
                                                        AppLanguage.ENGLISH -> when (mode) {
                                                            AzanSoundMode.FULL_AZAN -> "Full Azan Call"
                                                            AzanSoundMode.HAYYA_ALAL_FALAH -> "Hayya 'alal-Falah Only"
                                                            AzanSoundMode.TONE_ONLY -> "Soft Tone"
                                                            AzanSoundMode.SILENT -> "Silent (Notification Only)"
                                                        }
                                                    },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (selected) colors.titleText else colors.bodyText,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.BANGLA -> subBn
                                                        AppLanguage.URDU -> when (mode) {
                                                            AzanSoundMode.FULL_AZAN -> "مکمل خوبصورت اذان"
                                                            AzanSoundMode.HAYYA_ALAL_FALAH -> "مختصر اذان کا حصہ"
                                                            AzanSoundMode.TONE_ONLY -> "پرسکون الرٹ ٹون"
                                                            AzanSoundMode.SILENT -> "بغیر آواز اطلاع"
                                                        }
                                                        AppLanguage.ENGLISH -> when (mode) {
                                                            AzanSoundMode.FULL_AZAN -> "Melodious complete adhan"
                                                            AzanSoundMode.HAYYA_ALAL_FALAH -> "Short call to success"
                                                            AzanSoundMode.TONE_ONLY -> "Peaceful alert chime"
                                                            AzanSoundMode.SILENT -> "Visual alert without audio"
                                                        }
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.mutedText
                                                )
                                            }
                                        }

                                        if (mode != AzanSoundMode.SILENT) {
                                            IconButton(
                                                onClick = {
                                                    if (isCurrentlyPlaying) stopPreviewSound()
                                                    else playPreviewSound(mode)
                                                },
                                                modifier = Modifier.testTag("preview_sound_${mode.name}")
                                            ) {
                                                Icon(
                                                    imageVector = if (isCurrentlyPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                    contentDescription = "Preview Sound",
                                                    tint = if (isCurrentlyPlaying) MaterialTheme.colorScheme.error else colors.primaryAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                    reminders.forEachIndexed { idx, item ->
                        if (idx > 0) {
                            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                        }
                        WaqtReminderRow(
                            waqtId = item.waqtId,
                            title = item.title,
                            subtitle = item.subtitle,
                            enabled = item.enabled,
                            hour = item.hour,
                            minute = item.minute,
                            lang = lang,
                            changeTimeLabel = strings.reminderChangeTimeBtn,
                            onToggleEnabled = { nextEnabled ->
                                if (nextEnabled) {
                                    requestNotificationPermissionAndRun {
                                        onSetWaqtReminder(item.waqtId, true, item.hour, item.minute)
                                    }
                                } else {
                                    onSetWaqtReminder(item.waqtId, false, item.hour, item.minute)
                                }
                            },
                            onPickTime = {
                                TimePickerDialog(
                                    context,
                                    { _, pickedHour, pickedMinute ->
                                        requestNotificationPermissionAndRun {
                                            onSetWaqtReminder(item.waqtId, true, pickedHour, pickedMinute)
                                        }
                                    },
                                    item.hour,
                                    item.minute,
                                    false
                                ).show()
                            }
                        )
                    }
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                    val notifsEnabled = remember(context) {
                        NotificationManagerCompat.from(context).areNotificationsEnabled()
                    }
                    val ignoringBattery = remember(context) {
                        val pm = context.getSystemService(PowerManager::class.java)
                        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(
                            1.dp,
                            if (notifsEnabled && ignoringBattery) colors.doneAccent.copy(alpha = 0.4f)
                            else colors.secondaryAccent.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .testTag("settings_notif_battery_check_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "নোটিফিকেশন ও ব্যাটারি চেক"
                                    AppLanguage.URDU -> "اطلاعات اور بیٹری چیک"
                                    AppLanguage.ENGLISH -> "Notification & Battery Check"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> buildString {
                                        append(if (notifsEnabled) "নোটিফিকেশন: চালু" else "নোটিফিকেশন: বন্ধ (অনুমতি প্রয়োজন)")
                                        append(" • ")
                                        append(if (ignoringBattery) "ব্যাকগ্রাউন্ড অ্যালার্ম: সুরক্ষিত" else "ব্যাটারি সেভার সীমাবদ্ধ করতে পারে")
                                    }
                                    AppLanguage.URDU -> "${if (notifsEnabled) "اطلاعات: آن" else "اطلاعات: آف"} • ${if (ignoringBattery) "بیٹری: محفوظ" else "بیٹری آپٹیمائزیشن چیک کریں"}"
                                    AppLanguage.ENGLISH -> "${if (notifsEnabled) "Notifications: ON" else "Notifications: OFF"} • ${if (ignoringBattery) "Battery: Unrestricted" else "Battery optimization active"}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            context.startActivity(intent)
                                        }.onFailure { err ->
                                            Log.w("SettingsScreen", "Failed to open notification settings", err)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_open_notif_settings_btn")
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "নোটিফিকেশন"
                                            AppLanguage.URDU -> "اطلاعات"
                                            AppLanguage.ENGLISH -> "Notifications"
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = colors.primaryAccent
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            context.startActivity(intent)
                                        }.onFailure { err ->
                                            Log.w("SettingsScreen", "Failed to open battery optimization settings", err)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_open_battery_settings_btn")
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "ব্যাটারি সেটিংস"
                                            AppLanguage.URDU -> "بیٹری سیٹنگز"
                                            AppLanguage.ENGLISH -> "Battery"
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = colors.secondaryAccent
                                    )
                                }
                            }
                            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.4f))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "প্রতিটি চ্যানেলের সাউন্ড ও গুরুত্ব আলাদা সাজান:"
                                        AppLanguage.URDU -> "ہر چینل کی آواز اور اہمیت الگ ترتیب دیں:"
                                        AppLanguage.ENGLISH -> "Customize each notification channel:"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText
                                )
                            }
                            fun openChannelSettings(channelId: String) {
                                WazifaReminderScheduler.ensureAllChannels(context, lang)
                                runCatching {
                                    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                            putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    } else {
                                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    }
                                    context.startActivity(intent)
                                }.onFailure { err ->
                                    Log.w("SettingsScreen", "Failed to open notification channel settings: $channelId", err)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    Triple(
                                        WazifaReminderScheduler.CHANNEL_ID,
                                        when (lang) {
                                            AppLanguage.URDU -> "نماز اوقات"
                                            AppLanguage.ENGLISH -> "Prayer"
                                            else -> "নামাজের ওয়াক্ত"
                                        },
                                        "channel_chip_namaz"
                                    ),
                                    Triple(
                                        WazifaReminderScheduler.CHANNEL_WAZIFA_QUIET_ID,
                                        when (lang) {
                                            AppLanguage.URDU -> "پرسکون وظائف"
                                            AppLanguage.ENGLISH -> "Quiet Wazifa"
                                            else -> "শান্ত ওযীফা"
                                        },
                                        "channel_chip_wazifa"
                                    ),
                                    Triple(
                                        WazifaReminderScheduler.CHANNEL_QAZA_GENTLE_ID,
                                        when (lang) {
                                            AppLanguage.URDU -> "نرم قضا"
                                            AppLanguage.ENGLISH -> "Gentle Qaza"
                                            else -> "নম্র কাজা"
                                        },
                                        "channel_chip_qaza"
                                    )
                                ).forEach { (chId, label, tag) ->
                                    Surface(
                                        onClick = { openChannelSettings(chId) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.glassSurfaceStrong,
                                        border = BorderStroke(1.dp, colors.glassBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag(tag)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        TextButton(
                            onClick = onResetReminderDefaults,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_reset_reminders_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestartAlt,
                                contentDescription = null,
                                tint = colors.mutedText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "রিমাইন্ডার ডিফল্ট রিসেট করুন"
                                    AppLanguage.URDU -> "یاددہانیاں ڈیفالٹ پر بحال کریں"
                                    AppLanguage.ENGLISH -> "Reset Reminders to Defaults"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.mutedText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            }

            // Privacy Dashboard & manual book update button intentionally removed per UX cleanup.

            // Category 5: ক্লাউড সিঙ্ক (ঐচ্ছিক), PDF রুটিন ও অ্যাপ আপডেট
            if (showData) {
            item(key = "section_data_sync_updates") {
                val signedInUser = cloudSyncState.user
                CompactAccordionCard(
                    title = when (lang) {
                        AppLanguage.BANGLA -> "Google ক্লাউড সিঙ্ক, PDF ও আপডেট"
                        AppLanguage.URDU -> "Google کلاؤڈ سنک، PDF اور اپ ڈیٹس"
                        AppLanguage.ENGLISH -> "Google Cloud Sync, PDF & Updates"
                    },
                    subtitle = if (signedInUser != null) {
                        signedInUser.email.ifBlank { signedInUser.displayName }
                    } else {
                        when (lang) {
                            AppLanguage.BANGLA -> "ঐচ্ছিক, অফলাইনেও সম্পূর্ণ কার্যকর"
                            AppLanguage.URDU -> "اختیاری، آف لائن بھی مکمل فعال"
                            AppLanguage.ENGLISH -> "Optional, works 100% offline too"
                        }
                    },
                    icon = Icons.Filled.SettingsBackupRestore,
                    expanded = isSearching || activeSettingsPage == "data" || expandedSection == "data",
                    onToggle = {
                        expandedSection = if (expandedSection == "data") null else "data"
                    },
                    testTag = "settings_data_accordion"
                ) {
                    // Optional Google Sign-In & Cloud Backup Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(
                            1.dp,
                            if (signedInUser != null) colors.doneAccent.copy(alpha = 0.45f)
                            else colors.primaryAccent.copy(alpha = 0.30f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_cloud_sync_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = (if (signedInUser != null) colors.doneAccent else colors.primaryAccent)
                                        .copy(alpha = if (colors.isDark) 0.22f else 0.13f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (signedInUser != null) Icons.Filled.CloudDone else Icons.Filled.CloudSync,
                                            contentDescription = null,
                                            tint = if (signedInUser != null) colors.doneAccent else colors.primaryAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "Google অ্যাকাউন্ট ক্লাউড সিঙ্ক (ঐচ্ছিক)"
                                            AppLanguage.URDU -> "Google اکاؤنٹ کلاؤڈ سنک (اختیاری)"
                                            AppLanguage.ENGLISH -> "Google Account Cloud Sync (Optional)"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when {
                                            signedInUser != null -> signedInUser.email.ifBlank { signedInUser.displayName }
                                            lang == AppLanguage.BANGLA -> "লগইন ছাড়াই অ্যাপ চলবে; চাইলে সাইন-ইন করে আমল, বুকমার্ক, নোট ও চিল্লা সংরক্ষণ করুন।"
                                            lang == AppLanguage.URDU -> "لاگ ان کے بغیر بھی ایپ چلے گی؛ چاہیں تو سائن ان کر کے اعمال اور بُک مارکس محفوظ کریں۔"
                                            else -> "No login required; sign in only if you want bookmarks, notes, chillas & progress synced."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText
                                    )
                                }
                                if (cloudSyncState.isBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.primaryAccent
                                    )
                                }
                            }

                            if (signedInUser == null) {
                                Button(
                                    onClick = { onSignInGoogleCloud(context) },
                                    enabled = !cloudSyncState.isBusy,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_google_signin_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = colors.primaryAccent.contrastOnAccent(),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "Google দিয়ে সাইন-ইন করুন"
                                            AppLanguage.URDU -> "Google کے ساتھ سائن ان کریں"
                                            AppLanguage.ENGLISH -> "Sign in with Google"
                                        },
                                        color = colors.primaryAccent.contrastOnAccent(),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                val remoteMeta = cloudSyncState.remoteMeta
                                val syncTimestamp = remember(remoteMeta?.updatedAtMs, settings.lastCloudSyncAtMs) {
                                    val ts = maxOf(remoteMeta?.updatedAtMs ?: 0L, settings.lastCloudSyncAtMs)
                                    if (ts > 0L) {
                                        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(ts))
                                    } else {
                                        null
                                    }
                                }
                                if (syncTimestamp != null || remoteMeta != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.12f else 0.08f)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            if (syncTimestamp != null) {
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.BANGLA -> "সর্বশেষ ক্লাউড সিঙ্ক: $syncTimestamp"
                                                        AppLanguage.URDU -> "آخری کلاؤڈ سنک: $syncTimestamp"
                                                        AppLanguage.ENGLISH -> "Last synced: $syncTimestamp"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.primaryAccent,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            if (remoteMeta != null) {
                                                val totalSaved = remoteMeta.bookmarkCount + remoteMeta.noteCount + remoteMeta.chillaCount + remoteMeta.duaCount + remoteMeta.customAmalCount
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.BANGLA -> "ক্লাউডে স্বয়ংক্রিয়ভাবে সংরক্ষিত: ${formatDigits(totalSaved, lang)}টি আইটেম"
                                                        AppLanguage.URDU -> "کلاؤڈ پر خودکار محفوظ: ${formatDigits(totalSaved, lang)} آئٹمز"
                                                        AppLanguage.ENGLISH -> "Auto-synced items: $totalSaved"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.doneAccent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "আপনার সকল আমল, বুকমার্ক ও নোট সবসময় স্বয়ংক্রিয়ভাবে ক্লাউডে সিঙ্ক থাকে — আলাদা করে সেভ বা রিস্টোর করার প্রয়োজন নেই।"
                                        AppLanguage.URDU -> "آپ کے تمام اعمال اور بُک مارکس خودکار کلاؤڈ پر محفوظ رہتے ہیں۔"
                                        AppLanguage.ENGLISH -> "All amals, bookmarks, and notes stay automatically synced with the cloud."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }

                    // Check Updates & Release Notes consolidated in the always-open Developer card at the top.
                }
            }
            }

            // Offline Storage & File Manager Accordion
            if (showStorage) {
            item(key = "section_storage_manager") {
                val downloadedPacks = hadithCollections.filter { (hadithCollectionCounts[it.collectionId] ?: 0) > 0 }
                val cacheMb = String.format(Locale.US, "%.1f MB", storageStats.cacheSizeBytes / (1024.0 * 1024.0))

                CompactAccordionCard(
                    title = when (lang) {
                        AppLanguage.BANGLA -> "অফলাইন স্টোরেজ ও ফাইল ব্যবস্থাপনা"
                        AppLanguage.URDU -> "آف لائن اسٹوریج و فائل منیجر"
                        AppLanguage.ENGLISH -> "Offline Storage & Cache Manager"
                    },
                    subtitle = when (lang) {
                        AppLanguage.BANGLA -> "ক্যাশ: $cacheMb, অফলাইন হাদিস প্যাক: ${formatDigits(downloadedPacks.size, lang)}টি"
                        AppLanguage.URDU -> "کیش: $cacheMb، آف لائن حدیث پیک: ${formatDigits(downloadedPacks.size, lang)}"
                        AppLanguage.ENGLISH -> "Cache: $cacheMb, Offline Hadith: ${downloadedPacks.size} packs"
                    },
                    icon = Icons.Filled.Folder,
                    expanded = isSearching || activeSettingsPage == "storage" || expandedSection == "storage_manager",
                    onToggle = {
                        expandedSection = if (expandedSection == "storage_manager") null else "storage_manager"
                    },
                    testTag = "settings_storage_accordion"
                ) {
                    // 1. Hadith Offline Packs
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "হাদিস অফলাইন সংগ্রহ"
                                        AppLanguage.URDU -> "حدیث آف لائن ذخیرہ"
                                        AppLanguage.ENGLISH -> "Hadith Offline Packs"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                GlassPillButton(
                                    onClick = onOpenHadithTab,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("btn_open_hadith_tab")
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "হাদিস লাইব্রেরি"
                                            AppLanguage.URDU -> "حدیث لائبریری"
                                            AppLanguage.ENGLISH -> "Hadith Library"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            if (downloadedPacks.isEmpty()) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "কোনো অতিরিক্ত হাদিস প্যাক ডাউনলোড করা নেই (সহীহ বুখারী ও মুসলিমের মৌলিক অংশ প্রি-ইন্সটল্ড রয়েছে)।"
                                        AppLanguage.URDU -> "کوئی اضافی پیک ڈاؤن لوڈ نہیں ہے۔"
                                        AppLanguage.ENGLISH -> "No additional offline packs downloaded (core Bukhari & Muslim are pre-installed)."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            } else {
                                downloadedPacks.forEach { pack ->
                                    val count = hadithCollectionCounts[pack.collectionId] ?: 0
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pack.localizedTitle(lang),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.bodyText,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${formatDigits(count, lang)} ${when (lang) {
                                                    AppLanguage.BANGLA -> "টি সংরক্ষিত হাদিস"
                                                    AppLanguage.URDU -> "احادیث محفوظ"
                                                    AppLanguage.ENGLISH -> "cached hadiths"
                                                }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mutedText
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteHadithPack(pack) },
                                            modifier = Modifier.testTag("delete_hadith_pack_${pack.collectionId}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete Pack",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Quran 30 Para Bundle
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.doneAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "কুরআন ৩০ পারা অফলাইন ট্রান্সলেশন"
                                        AppLanguage.URDU -> "قرآن ۳۰ پارے آف لائن ترجمہ"
                                        AppLanguage.ENGLISH -> "Quran 30 Para Offline Bundle"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "সম্পূর্ণ ৩০ পারা প্রি-বান্ডল্ড (বাংলা, উর্দু ও ইংরেজি অনুবাদসহ অফলাইনে ১০০% সচল)"
                                        AppLanguage.URDU -> "مکمل ۳۰ پارے پری بنڈلڈ، بغیر انٹرنیٹ ۱۰۰٪ فعال"
                                        AppLanguage.ENGLISH -> "Full 30 Paras pre-bundled (100% offline with BN, UR & EN translations)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }

                    // 2b. Offline Library Catalog v44 & Storage Breakdown
                    fun formatBytesReadable(bytes: Long): String {
                        val mb = bytes / (1024.0 * 1024.0)
                        return if (mb >= 0.1) {
                            String.format(Locale.US, "%.1f MB", mb)
                        } else {
                            val kb = (bytes / 1024L).coerceAtLeast(0L)
                            "$kb KB"
                        }
                    }
                    val catalogMb = formatBytesReadable(storageStats.syncedCatalogSizeBytes)
                    val dbSizeStr = formatBytesReadable(storageStats.databasesSizeBytes)
                    val fontsSizeStr = formatBytesReadable(storageStats.customFontsSizeBytes)
                    val aiSizeStr = formatBytesReadable(storageStats.aiAndChatSizeBytes)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("storage_catalog_v41_row")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "কিতাব ও ওজিফা লাইব্রেরি (v44)"
                                            AppLanguage.URDU -> "کتب و وظائف لائبریری (v44)"
                                            AppLanguage.ENGLISH -> "Books & Wazifa Library (v44)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> if (storageStats.syncedCatalogSizeBytes > 0L) "সিংককৃত ক্যাটালগ: $catalogMb (সম্পূর্ণ অফলাইন)" else "প্রি-বান্ডল্ড ক্যাটালগ (সম্পূর্ণ অফলাইনে সচল)"
                                            AppLanguage.URDU -> if (storageStats.syncedCatalogSizeBytes > 0L) "سنک شدہ کیٹلاگ: $catalogMb (مکمل آف لائن)" else "پری بنڈلڈ کیٹلاگ (آف لائن فعال)"
                                            AppLanguage.ENGLISH -> if (storageStats.syncedCatalogSizeBytes > 0L) "Synced catalog: $catalogMb (100% offline)" else "Pre-bundled catalog (100% offline)"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                            }
                            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                            listOf(
                                Triple(
                                    when (lang) {
                                        AppLanguage.BANGLA -> "কুরআন, হাদীস ও আমল ডাটাবেস"
                                        AppLanguage.URDU -> "قرآن، حدیث و اعمال ڈیٹا بیس"
                                        AppLanguage.ENGLISH -> "Quran, Hadith & Amal Database"
                                    },
                                    dbSizeStr,
                                    "storage_breakdown_db"
                                ),
                                Triple(
                                    when (lang) {
                                        AppLanguage.BANGLA -> "কাস্টম ও আরবি ফন্ট ফাইল"
                                        AppLanguage.URDU -> "کسٹم اور عربی فونٹ فائلیں"
                                        AppLanguage.ENGLISH -> "Custom & Arabic Font Files"
                                    },
                                    fontsSizeStr,
                                    "storage_breakdown_fonts"
                                ),
                                Triple(
                                    when (lang) {
                                        AppLanguage.BANGLA -> "AI চ্যাট ও মেমোরি হিস্ট্রি"
                                        AppLanguage.URDU -> "AI چیٹ اور میموری ہسٹری"
                                        AppLanguage.ENGLISH -> "AI Chat & Memory History"
                                    },
                                    aiSizeStr,
                                    "storage_breakdown_ai"
                                )
                            ).forEach { (label, value, tag) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag(tag),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // 3. App Temporary Cache & Clear
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "সাময়িক ক্যাশ ফাইল ($cacheMb)"
                                        AppLanguage.URDU -> "عارضی کیش فائلیں ($cacheMb)"
                                        AppLanguage.ENGLISH -> "Temporary App Cache ($cacheMb)"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "অস্থায়ী চিত্র ও নেটওয়ার্ক ক্যাশ মুক্ত করতে পরিষ্কার করুন"
                                        AppLanguage.URDU -> "عارضی ڈیٹا صاف کرنے کے لیے ٹیپ کریں"
                                        AppLanguage.ENGLISH -> "Free up storage by clearing image and network caches"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText
                                )
                            }
                            Button(
                                onClick = onClearOfflineCache,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.secondaryAccent),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("btn_clear_cache")
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "ক্যাশ পরিষ্কার"
                                        AppLanguage.URDU -> "صاف کریں"
                                        AppLanguage.ENGLISH -> "Clear Cache"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            }

            // Developer Admin Control Card (visible ONLY when signed in with irimranraza2006@gmail.com)
            if (showAdmin) {
                item(key = "section_admin_controls") {
                    CompactAccordionCard(
                        title = when (lang) {
                            AppLanguage.URDU -> "ایڈمن / ڈیولپر پینل"
                            AppLanguage.ENGLISH -> "Admin / Developer Panel"
                            AppLanguage.BANGLA -> "অ্যাডমিন / ডেভেলপার প্যানেল"
                        },
                        subtitle = "v${BuildConfig.VERSION_NAME} • Catalog v$catalogVersion ($catalogBookCount)",
                        icon = Icons.Filled.AdminPanelSettings,
                        expanded = isSearching || activeSettingsPage == "admin" || expandedSection == "admin",
                        onToggle = {
                            expandedSection = if (expandedSection == "admin") null else "admin"
                        },
                        testTag = "settings_admin_card"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "ایڈمن: ${IslamicContentBank.DEVELOPER_EMAIL}\nکیٹلاگ: v$catalogVersion ($catalogBookCount کتب، $catalogItemCount موضوعات) • ایپ: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                                    AppLanguage.ENGLISH -> "Admin: ${IslamicContentBank.DEVELOPER_EMAIL}\nCatalog: v$catalogVersion ($catalogBookCount books, $catalogItemCount items) • App: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                                    AppLanguage.BANGLA -> "অ্যাডমিন: ${IslamicContentBank.DEVELOPER_EMAIL}\nক্যাটালগ: v$catalogVersion ($catalogBookCount টি কিতাব, $catalogItemCount টি বিষয়) • অ্যাপ: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onCheckContentUpdates,
                                    enabled = !isCheckingContentUpdate,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> if (isCheckingContentUpdate) "چیک ہو رہا ہے..." else "مواد سنک"
                                            AppLanguage.ENGLISH -> if (isCheckingContentUpdate) "Checking..." else "Content Sync"
                                            AppLanguage.BANGLA -> if (isCheckingContentUpdate) "চেক হচ্ছে..." else "কনটেন্ট সিঙ্ক"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = onSyncNowToCloud,
                                    enabled = !cloudSyncState.isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "کلاؤڈ فورس سنک"
                                            AppLanguage.ENGLISH -> "Cloud Force Sync"
                                            AppLanguage.BANGLA -> "ক্লাউড ফোর্স সিঙ্ক"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            var showAdminQuizManager by remember { mutableStateOf(false) }
                            Button(
                                onClick = { showAdminQuizManager = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_open_admin_quiz_btn")
                            ) {
                                Text(
                                    when (lang) {
                                        AppLanguage.URDU -> "کوئز شائع کریں اور جوابات/رینک دیکھیں"
                                        AppLanguage.ENGLISH -> "Publish Quiz & View Answers/Ranks"
                                        AppLanguage.BANGLA -> "কুইজ প্রকাশ ও সবার উত্তর/র‍্যাংক দেখুন"
                                    },
                                    color = colors.primaryAccent.contrastOnAccent(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (showAdminQuizManager) {
                                val analyticsRepo = remember(context) {
                                    com.example.data.repository.SheetAnalyticsRepository(context)
                                }
                                com.example.ui.components.AdminQuizManagerDialog(
                                    adminEmail = IslamicContentBank.DEVELOPER_EMAIL,
                                    analyticsRepository = analyticsRepo,
                                    onShowMessage = onShowMessage,
                                    onDismiss = { showAdminQuizManager = false }
                                )
                            }
                            var showAdminNoticeManager by remember { mutableStateOf(false) }
                            OutlinedButton(
                                onClick = { showAdminNoticeManager = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_open_admin_notice_btn")
                            ) {
                                Text(
                                    when (lang) {
                                        AppLanguage.URDU -> "لائیو نوٹس / جمعہ کی یاد دہانی بھیجیں"
                                        AppLanguage.ENGLISH -> "Send Live Notice / Jumu'ah Reminder"
                                        AppLanguage.BANGLA -> "লাইভ নোটিশ / জুমা'র রিমাইন্ডার পাঠান"
                                    },
                                    color = colors.primaryAccent,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (showAdminNoticeManager) {
                                val analyticsRepo = remember(context) {
                                    com.example.data.repository.SheetAnalyticsRepository(context)
                                }
                                com.example.ui.components.AdminNoticeManagerDialog(
                                    adminEmail = IslamicContentBank.DEVELOPER_EMAIL,
                                    analyticsRepository = analyticsRepo,
                                    onShowMessage = onShowMessage,
                                    onDismiss = { showAdminNoticeManager = false }
                                )
                            }
                            var showAdminFeedbackInbox by remember { mutableStateOf(false) }
                            OutlinedButton(
                                onClick = { showAdminFeedbackInbox = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_open_admin_inbox_btn")
                            ) {
                                Text(
                                    when (lang) {
                                        AppLanguage.URDU -> "صارفین کی رائے اور غلطی رپورٹس انباکس"
                                        AppLanguage.ENGLISH -> "Feedback & Book Error Reports Inbox"
                                        AppLanguage.BANGLA -> "ব্যবহারকারীর মতামত ও ভুল রিপোর্ট ইনবক্স"
                                    },
                                    color = colors.secondaryAccent,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (showAdminFeedbackInbox) {
                                val analyticsRepo = remember(context) {
                                    com.example.data.repository.SheetAnalyticsRepository(context)
                                }
                                com.example.ui.components.AdminFeedbackInboxDialog(
                                    adminEmail = IslamicContentBank.DEVELOPER_EMAIL,
                                    analyticsRepository = analyticsRepo,
                                    onShowMessage = onShowMessage,
                                    onDismiss = { showAdminFeedbackInbox = false }
                                )
                            }
                        }
                    }
                }
            }

            // 5.5 Developer Profile, Contact & Support Card (Imran Raza)
            if (showSupport) {
            item(key = "section_developer_support") {
                fun openWhatsApp(prefillMessage: String) {
                    val encoded = Uri.encode(prefillMessage)
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/${IslamicContentBank.DEVELOPER_WHATSAPP_DIGITS}?text=$encoded")
                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    runCatching { context.startActivity(intent) }
                        .onFailure { err -> Log.w("SettingsScreen", "Failed to open WhatsApp", err) }
                }

                CompactAccordionCard(
                    title = when (lang) {
                        AppLanguage.BANGLA -> "সাপোর্ট, প্রাইভেসি ও ডিবাগ লগ"
                        AppLanguage.URDU -> "سپورٹ، پرائیویسی اور ڈیبگ لاگ"
                        AppLanguage.ENGLISH -> "Support, Privacy & Debug Log"
                    },
                    subtitle = "WhatsApp: ${IslamicContentBank.DEVELOPER_WHATSAPP_RAW}",
                    icon = Icons.Filled.SupportAgent,
                    expanded = isSearching || activeSettingsPage == "support" || expandedSection == "support",
                    onToggle = {
                        expandedSection = if (expandedSection == "support") null else "support"
                    },
                    testTag = "settings_developer_card"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "কোনো দোয়া, আয়াত বা মাসআলায় বানান ভুল চোখে পড়লে অথবা নতুন কিতাব/ফিচার যুক্ত করতে চাইলে সরাসরি হোয়াটসঅ্যাপে জানান।"
                                AppLanguage.URDU -> "کسی دعا یا مسئلے میں غلطی کی نشاندہی یا نئی کتاب شامل کروانے کے لیے براہِ راست واٹس ایپ پر رابطہ کریں۔"
                                AppLanguage.ENGLISH -> "Spotted a typo in any dua/ayah or want to request a new book or feature? Reach out directly on WhatsApp."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.bodyText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { showContactDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.13f),
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_contact_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "رابطہ کریں"
                                            AppLanguage.ENGLISH -> "Contact Us"
                                            else -> "যোগাযোগ করুন"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                onClick = { showSupportDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF984B62).copy(alpha = if (colors.isDark) 0.26f else 0.13f),
                                border = BorderStroke(1.dp, Color(0xFF984B62).copy(alpha = 0.48f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_support_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFF984B62), modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "سپورٹ کریں"
                                            AppLanguage.ENGLISH -> "Support Us"
                                            else -> "সাপোর্ট করুন"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF984B62),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        val hasCrash = remember(showDebugLogDialog) { CrashLogStore.hasCrashReport(context) }
                        Surface(
                            onClick = { showDebugLogDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (hasCrash) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                            } else {
                                colors.glassSurface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (hasCrash) MaterialTheme.colorScheme.error.copy(alpha = 0.55f) else colors.glassBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_debug_log_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.BugReport,
                                        contentDescription = null,
                                        tint = if (hasCrash) MaterialTheme.colorScheme.error else colors.mutedText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> if (hasCrash) "ক্র্যাশ রিপোর্ট পাওয়া গেছে (দেখুন)" else "ডিবাগ ও ক্র্যাশ লগ"
                                            AppLanguage.URDU -> if (hasCrash) "کریش رپورٹ دستیاب ہے (دیکھیں)" else "ڈیبگ اور کریش لاگ"
                                            AppLanguage.ENGLISH -> if (hasCrash) "Crash Report Recorded (View)" else "Debug & Crash Log"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (hasCrash) MaterialTheme.colorScheme.error else colors.titleText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.mutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
            }

            // 5.8 In-App Rating & Feedback Card
            if ((showHub || isSearching) && matchesRating) {
            item(key = "section_rating_feedback") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_rating_card"),
                    cornerRadius = 20.dp,
                    borderColor = colors.primaryAccent.copy(alpha = 0.36f),
                    onClick = { showRatingDialog = true },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF59E0B).copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                val starTint = if (colors.isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = starTint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "রেটিং ও মতামত দিন"
                                    AppLanguage.URDU -> "ریٹنگ اور رائے دیں"
                                    AppLanguage.ENGLISH -> "Rate & Send Feedback"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "অ্যাপটি কেমন লাগল জানান — সরাসরি মতামত ও পরামর্শ পাঠান"
                                    AppLanguage.URDU -> "ایپ کے بارے میں اپنی رائے براہِ راست ارسال کریں"
                                    AppLanguage.ENGLISH -> "Share your rating or suggestions directly"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            }

            // Bottom Logout & Delete Account Buttons (cleanly placed at bottom of Settings)
            if (showHub && cloudSyncState.user != null) {
                item(key = "section_bottom_logout") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onSignOutGoogleCloud,
                            enabled = !cloudSyncState.isBusy,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_google_signout_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "লগ আউট করুন"
                                    AppLanguage.URDU -> "سائن آؤٹ کریں"
                                    AppLanguage.ENGLISH -> "Log Out"
                                },
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = { showDeleteAccountConfirm = true },
                            enabled = !cloudSyncState.isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_delete_account_btn")
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "অ্যাকাউন্ট ও ক্লাউড ডেটা স্থায়ীভাবে মুছুন"
                                    AppLanguage.URDU -> "اکاؤنٹ اور کلاؤڈ ڈیٹا مستقل حذف کریں"
                                    AppLanguage.ENGLISH -> "Delete Account & Cloud Data"
                                },
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }

    if (showContactDialog) {
        fun sendWhatsApp(msg: String) {
            val encoded = Uri.encode(msg)
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/${IslamicContentBank.DEVELOPER_WHATSAPP_DIGITS}?text=$encoded")
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            runCatching { context.startActivity(intent) }
                .onFailure { err -> Log.w("SettingsScreen", "Failed to open WhatsApp from contact dialog", err) }
        }
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "رابطہ کریں"
                        AppLanguage.ENGLISH -> "Contact Us"
                        AppLanguage.BANGLA -> "যোগাযোগ করুন"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "املا/معلومات کی اصلاح، نئی کتاب کی درخواست یا کسی بھی مشورے کے لیے واٹس ایپ پر رابطہ کریں:"
                            AppLanguage.ENGLISH -> "Reach out on WhatsApp for corrections, new book requests, or any feedback:"
                            AppLanguage.BANGLA -> "বানান/তথ্য সংশোধন, নতুন কিতাবের অনুরোধ বা যেকোনো পরামর্শের জন্য সরাসরি হোয়াটসঅ্যাপে যোগাযোগ করুন:"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = {
                            sendWhatsApp(
                                when (lang) {
                                    AppLanguage.URDU -> "السَّلَامُ عَلَيْكُمْ عمران بھائی، IR Wazifa Library v${BuildConfig.VERSION_NAME} میں ایک غلطی/اصلاح کی اطلاع دینا چاہتا ہوں: "
                                    AppLanguage.ENGLISH -> "Assalamu Alaikum Imran bhai, I would like to report a correction in IR Wazifa Library v${BuildConfig.VERSION_NAME}: "
                                    AppLanguage.BANGLA -> "السَّلَامُ عَلَيْكُمْ ইমরান ভাই, IR Wazifa Library v${BuildConfig.VERSION_NAME}-এ একটি ভুল/সংশোধন জানাতে চাচ্ছি: "
                                }
                            )
                            showContactDialog = false
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "غلطی / اصلاح بتائیں"
                                AppLanguage.ENGLISH -> "Report Error / Correction"
                                AppLanguage.BANGLA -> "ভুল / সংশোধন জানান"
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            sendWhatsApp(
                                when (lang) {
                                    AppLanguage.URDU -> "السَّلَامُ عَلَيْكُمْ عمران بھائی، IR Wazifa Library میں ایک نئی اسلامی کتاب / وظیفہ شامل کرنے کی درخواست کرتا ہوں: "
                                    AppLanguage.ENGLISH -> "Assalamu Alaikum Imran bhai, I would like to request a new Islamic book / wazifa in IR Wazifa Library: "
                                    AppLanguage.BANGLA -> "السَّلَامُ عَلَيْكُمْ ইমরান ভাই, IR Wazifa Library-তে নতুন একটি ইসলামিক বই / ওযীফা যুক্ত করার অনুরোধ করছি: "
                                }
                            )
                            showContactDialog = false
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "نئی کتاب کی درخواست کریں"
                                AppLanguage.ENGLISH -> "Request a New Book"
                                AppLanguage.BANGLA -> "নতুন বইয়ের অনুরোধ করুন"
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showContactDialog = false }) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "بند کریں"
                            AppLanguage.ENGLISH -> "Close"
                            AppLanguage.BANGLA -> "বন্ধ করুন"
                        }
                    )
                }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFFBE185D))
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "ایپ کی معاونت کریں"
                            AppLanguage.ENGLISH -> "Support the App"
                            AppLanguage.BANGLA -> "অ্যাপটি সাপোর্ট করুন"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "IR Wazifa Library سب کے لیے مکمل مفت اور اشتہارات سے پاک ہے۔ کتابوں کی ڈیجیٹائزیشن اور سرور کے اخراجات کے لیے رضاکارانہ ہدیہ بھیج سکتے ہیں (Personal — Send Money)۔ یہ مکمل اختیاری ہے اور اس سے کوئی اضافی فیچر ان لاک نہیں ہوتا۔"
                            AppLanguage.ENGLISH -> "IR Wazifa Library is completely free and ad-free. You may optionally contribute toward book digitization and hosting (Personal — Send Money). Support is purely voluntary and does not unlock any features or digital goods."
                            AppLanguage.BANGLA -> "IR Wazifa Library সবার জন্য সম্পূর্ণ ফ্রি ও বিজ্ঞাপনমুক্ত। ইসলামিক কিতাব ডিজিটাইজেশন ও সার্ভার খরচ চালাতে স্বেচ্ছায় হাদিয়া/সাপোর্ট পাঠাতে পারেন (Personal — Send Money)। এটি সম্পূর্ণ ঐচ্ছিক এবং এতে কোনো অতিরিক্ত ফিচার আনলক হয় না।"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            (if (lang == AppLanguage.BANGLA) "বিকাশ" else "bKash") to Color(0xFFE2136E),
                            (if (lang == AppLanguage.BANGLA) "নগদ" else "Nagad") to Color(0xFFF7941D),
                            (if (lang == AppLanguage.BANGLA) "রকেট" else "Rocket") to Color(0xFF8C3494),
                            (if (lang == AppLanguage.BANGLA) "উপায়" else "Upay") to Color(0xFF0077B6)
                        ).forEach { (method, badgeColor) ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = badgeColor.copy(alpha = if (colors.isDark) 0.24f else 0.12f),
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 5.dp)
                                ) {
                                    Text(
                                        text = method,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (colors.isDark) Color.White else badgeColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.primaryAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("bKash • Nagad • Rocket • Upay", style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
                                Text(IslamicContentBank.DEVELOPER_SUPPORT_NUMBER, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = colors.titleText)
                            }
                            IconButton(
                                onClick = {
                                    if (ClipboardHelper.copyText(context, IslamicContentBank.DEVELOPER_SUPPORT_NUMBER)) {
                                        onShowMessage(
                                            when (lang) {
                                                AppLanguage.URDU -> "نمبر کاپی ہو گیا: ${IslamicContentBank.DEVELOPER_SUPPORT_NUMBER}"
                                                AppLanguage.ENGLISH -> "Number copied: ${IslamicContentBank.DEVELOPER_SUPPORT_NUMBER}"
                                                AppLanguage.BANGLA -> "নম্বরটি কপি হয়েছে: ${IslamicContentBank.DEVELOPER_SUPPORT_NUMBER}"
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy number", tint = colors.primaryAccent)
                            }
                        }
                    }
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "معاونین کا تہ دل سے شکریہ اور ہر ماہ خصوصی دعا کی فہرست میں نام رکھا جاتا ہے۔"
                            AppLanguage.ENGLISH -> "Heartfelt thanks to supporters — included in our monthly special dua list."
                            AppLanguage.BANGLA -> "সাপোর্টারদের জন্য আন্তরিক কৃতজ্ঞতা ও প্রতি মাসে বিশেষ দোয়ার তালিকায় নাম রাখা হয়।"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                    OutlinedButton(
                        onClick = {
                            val msg = Uri.encode(
                                when (lang) {
                                    AppLanguage.URDU -> "السَّلَامُ عَلَيْكُمْ عمران بھائی، میں نے IR Wazifa Library کی معاونت کی ہے۔ TrxID / نام: "
                                    AppLanguage.ENGLISH -> "Assalamu Alaikum Imran bhai, I supported IR Wazifa Library. TrxID / Name: "
                                    AppLanguage.BANGLA -> "السَّلَامُ عَلَيْكُمْ ইমরান ভাই, আমি IR Wazifa Library সাপোর্ট করেছি। TrxID / নাম: "
                                }
                            )
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${IslamicContentBank.DEVELOPER_WHATSAPP_DIGITS}?text=$msg"))
                                        .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                )
                            }.onFailure { err ->
                                Log.w("SettingsScreen", "Failed to open WhatsApp from support dialog", err)
                            }
                            showSupportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "واٹس ایپ پر TrxID بھیجیں"
                                AppLanguage.ENGLISH -> "Send TrxID on WhatsApp"
                                AppLanguage.BANGLA -> "হোয়াটসঅ্যাপে TrxID জানান"
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "بند کریں"
                            AppLanguage.ENGLISH -> "Close"
                            AppLanguage.BANGLA -> "বন্ধ করুন"
                        }
                    )
                }
            }
        )
    }

    if (showRatingDialog) {
        val activeCityName = remember(settings.prayerCityId, settings.gpsLocationLabel, lang) {
            settings.gpsLocationLabel.ifBlank { PrayerTimeCalculator.cityById(settings.prayerCityId).displayName(lang) }
        }
        RatingFeedbackDialog(
            language = lang,
            userName = settings.userDisplayName,
            cityLabel = activeCityName,
            isSignedIn = cloudSyncState.user != null,
            onShowMessage = onShowMessage,
            onDismiss = { showRatingDialog = false }
        )
    }

    if (showMultiAmalDialog) {
        MultiCategoryCustomAmalDialog(
            profiles = profiles,
            onDismiss = { showMultiAmalDialog = false },
            onSave = { targets, title, arabic, translation, virtue, count, allowDuplicates ->
                onSaveMultiCategoryCustomAmal(targets, title, arabic, translation, virtue, count, allowDuplicates)
                showMultiAmalDialog = false
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(strings.confirmResetTodayTitle) },
            text = { Text(strings.confirmResetTodayBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetTodayProgress()
                    }
                ) {
                    Text(strings.reset, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showReleaseNotesDialog) {
        AlertDialog(
            onDismissRequest = { showReleaseNotesDialog = false },
            containerColor = colors.glassSurfaceStrong,
            titleContentColor = colors.titleText,
            textContentColor = colors.bodyText,
            title = {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "নতুন সংস্করণ v${BuildConfig.VERSION_NAME}-এ যা যুক্ত হয়েছে"
                        AppLanguage.URDU -> "نئے ورژن v${BuildConfig.VERSION_NAME} کی جھلکیاں"
                        AppLanguage.ENGLISH -> "What's New in v${BuildConfig.VERSION_NAME}"
                    },
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val notes = when (lang) {
                        AppLanguage.BANGLA -> listOf(
                            "• দৈনিক নামাজ ও আমল রিসেট বাগ ফিক্স: না পড়েই পুরোনো 'আদায়/মিসড' বা প্রগ্রেস দেখানোর সমস্যা ঠিক হয়েছে এবং নোটিফিকেশনের 'পড়েছি' বাটন নির্দিষ্ট তারিখের সাথে বাঁধা হয়েছে।",
                            "• হিরো প্যানেল থেকে ডুপ্লিকেট তারিখ বাদ দেওয়া হয়েছে।",
                            "• কুইজ, হিজরি/উরস পপআপ বা সার্চ থেকে বইয়ে ঢুকে ব্যাক করলে এখন ঠিক আগের জায়গাতেই ফিরে আসবেন।",
                            "• হোমে 'পড়া চালিয়ে যান' কার্ড, অটো নাইট থিম (মাগরিব–ফজর), সার্চ হিস্ট্রি ও কুইজ ভুল রিভিশন মোড যুক্ত হয়েছে।",
                            "• আমল পরিসংখ্যানে শেয়ার কার্ড, সফর স্ট্রিক সুরক্ষা, আপগ্রেডেড হোম উইজেট কাউন্টডাউন ও নেক আমল স্নুজ অ্যাকশন।"
                        )
                        AppLanguage.URDU -> listOf(
                            "• روزانہ نماز اور عمل ری سیٹ بگ فکس: بغیر پڑھے پرانے 'ادا/مسڈ' بیج یا پیش رفت دکھانے کا مسئلہ حل کیا گیا اور نوٹیفکیشن 'پڑھ لیا' بٹن اپنی تاریخ سے منسلک ہے۔",
                            "• ہیرو پینل سے دہری تاریخ ہٹا دی گئی۔",
                            "• کوئز، ہجری/عرس پاپ اپ یا سرچ سے کتاب کھول کر بیک کرنے پر اب ٹھیک وہیں واپسی ہوگی۔",
                            "• ہوم پر 'مطالعہ جاری رکھیں' کارڈ، آٹو نائٹ تھیم (مغرب تا فجر)، سرچ ہسٹری اور کوئز غلطیوں کی دہرائی کا موڈ شامل۔",
                            "• اعمال شیئر کارڈ، سفر اسٹریک تحفظ، بہتر ہوم ویجیٹ کاؤنٹ ڈاؤن اور نیک اعمال سنوز بٹن۔"
                        )
                        AppLanguage.ENGLISH -> listOf(
                            "• Fixed daily reset and stale prayer badges so future waqts never show prayed/missed before time, and notification 'Prayed' binds to its exact date.",
                            "• Removed the duplicate date pill inside the Home Hero panel.",
                            "• Fixed return-to-origin back navigation from books opened via Quiz, Hijri/Urs popups, or Search.",
                            "• Added Home Continue Reading card, Auto Night Theme (Maghrib–Fajr), Search history, and Quiz Mistake Review mode.",
                            "• Added Amal Stats Share Card, Safar streak shield, upgraded Home Widget countdown, and Nayk Aamal snooze actions."
                        )
                    }
                    notes.forEach { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.bodyText
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showReleaseNotesDialog = false },
                    modifier = Modifier.testTag("release_notes_close_btn")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "ঠিক আছে"
                            AppLanguage.URDU -> "ٹھیک ہے"
                            AppLanguage.ENGLISH -> "Done"
                        },
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    if (showDebugLogDialog) {
        SettingsDebugLogDialog(
            context = context,
            lang = lang,
            onDismiss = { showDebugLogDialog = false }
        )
    }

    if (showPrivacyPolicyDialog) {
        val policySections = remember(lang) {
            when (lang) {
                AppLanguage.BANGLA -> listOf(
                    "১. ডিভাইস-লোকাল ও অফলাইন সংরক্ষণ" to "আপনার দৈনিক ওযীফা, নামাজের হিসাব, কাজা লেজার, বুকমার্ক, তাসবীহ এবং ব্যক্তিগত নোট আপনার ডিভাইসের অভ্যন্তরীণ Room ও DataStore-এ নিরাপদে সংরক্ষিত থাকে। কোনো বিজ্ঞাপন বা তৃতীয়-পক্ষের ট্র্যাকিং SDK এতে নেই।",
                    "২. ঐচ্ছিক Google সাইন-ইন ও ক্লাউড ব্যাকআপ" to "লগইন ছাড়াই অ্যাপের সব অফলাইন সুবিধা কাজ করে। আপনি স্বেচ্ছায় Google দিয়ে সাইন-ইন করলে কেবল আপনার ব্যক্তিগত আমল ও বুকমার্ক Firebase-এ নিরাপদে ব্যাকআপ/সিঙ্ক করা হয়।",
                    "৩. ঐচ্ছিক AI সহকারী ও মিডিয়া" to "রূহানী AI সহকারী সেটিংস থেকে যেকোনো সময় বন্ধ করা বা চ্যাট হিস্ট্রি মুছে ফেলা যায়। ছবি বা ফন্ট বেছে নেওয়ার ক্ষেত্রে কেবল আপনার নির্বাচিত ফাইল পড়ার জন্য Android Photo Picker / Document Picker ব্যবহৃত হয় — ব্রড স্টোরেজ পারমিশন নেওয়া হয় না।",
                    "৪. প্রয়োজনীয় অনুমতি (Permissions)" to "• আনুমানিক অবস্থান (Coarse Location): কেবল আপনার শহরের সূর্যোদয়, সূর্যাস্ত, নামাজের ওয়াক্ত ও কিবলার দিক নির্ণয়ের জন্য।\n• নোটিফিকেশন (Notifications): কেবল নামাজের ওয়াক্ত, কাজা সতর্কতা ও ওযীফার রিমাইন্ডার পাঠানোর জন্য।",
                    "৫. কিতাব ও ওপেন-সোর্স তথ্যসূত্র (Attributions)" to "• ওযীফা, শাজরাহ, নামাযের আহকাম ও মাসায়েল: আহলে সুন্নাত ওয়াল জামাআত (হানাফী) ও মাকতাবাতুল মদীনা / দাওয়াতে ইসলামীর প্রকাশিত কিতাবসমূহ থেকে সংকলিত।\n• সিহাহ সিত্তাহ ও মিশকাতুল মাসাবীহ হাদিস প্যাক: fawazahmed0/hadith-api ও AhmedBaset/hadith-json ওপেন-সোর্স CDN।",
                    "৬. অ্যাকাউন্ট ও ক্লাউড ডেটা মুছে ফেলা" to "Google সাইন-ইন করা ব্যবহারকারীরা যেকোনো সময় সেটিংস → \"অ্যাকাউন্ট ও ক্লাউড ডেটা স্থায়ীভাবে মুছুন\" বাটন থেকে নিজের Firebase অ্যাকাউন্ট ও ক্লাউড ব্যাকআপ স্থায়ীভাবে মুছে ফেলতে পারবেন।"
                )
                AppLanguage.URDU -> listOf(
                    "۱۔ آف لائن اور مقامی ڈیٹا اسٹوریج" to "آپ کے روزانہ وظائف، نماز ٹریکنگ، قضا لیجر، تسبیح، بُک مارکس اور ذاتی نوٹس آپ کی ڈیوائس میں محفوظ رہتے ہیں۔ اس ایپ میں کوئی اشتہار یا تھرڈ پارٹی ٹریکر شامل نہیں۔",
                    "۲۔ اختیاری Google کلاؤڈ بیک اپ" to "بغیر لاگ ان کے بھی تمام آف لائن سہولیات مکمل کام کرتی ہیں۔ اگر آپ چاہیں تو Google سائن ان کے ذریعے اپنا ڈیٹا محفوظ بیک اپ کر سکتے ہیں۔",
                    "۳۔ اختیاری AI اور فوٹو پکر" to "AI فیچر کسی بھی وقت سیٹنگز سے بند کیا یا صاف کیا جا سکتا ہے۔ تصاویر منتخب کرنے کے لیے صرف محفوظ Android Photo Picker استعمال ہوتا ہے۔",
                    "۴۔ اجازتیں (Permissions)" to "• مقامی مقام (Coarse Location): صرف نماز کے اوقات اور قبلہ کی سمت معلوم کرنے کے لیے۔\n• اطلاعات (Notifications): صرف نماز، قضا اور وظائف کی یاددہانی کے لیے۔",
                    "۵۔ مستند حوالہ جات (Attributions)" to "• وظائف، شجرہ اور فقہی مسائل: اہلِ سنت والجماعت (حنفی) اور مکتبۃ المدینہ / دعوتِ اسلامی کی مستند کتب سے ماخوذ۔\n• آن لائن صحاح ستہ و مشکوٰۃ پیک: fawazahmed0/hadith-api اور AhmedBaset/hadith-json اوپن سورس CDN۔",
                    "۶۔ اکاؤنٹ اور کلاؤڈ ڈیٹا حذف کرنا" to "سائن ان صارفین کسی بھی وقت سیٹنگز → \"اکاؤنٹ اور کلاؤڈ ڈیٹا مستقل حذف کریں\" کے ذریعے اپنا Firebase اکاؤنٹ اور کلاؤڈ بیک اپ مستقل حذف کر سکتے ہیں۔"
                )
                AppLanguage.ENGLISH -> listOf(
                    "1. On-Device Offline Storage" to "Your daily wazifa progress, prayer tracker, Qaza ledger, Tasbih counts, bookmarks, and notes are stored locally on your device using Android Room & DataStore. The app contains zero ads and zero ad-tracking SDKs.",
                    "2. Optional Google Sign-In & Cloud Backup" to "All core features work offline without an account. Signing in with Google is completely optional and is used solely to back up and restore your own progress via Firebase Auth & Firestore.",
                    "3. Optional AI Assistant & Media Picker" to "You can disable cloud AI or clear chat memory/history anytime from Privacy Dashboard. Image attachments and font imports use Android's zero-permission Photo Picker & Document Picker — no broad media storage permissions are requested.",
                    "4. Minimal App Permissions" to "• Coarse Location: Used only when you enable GPS to calculate local Hanafi prayer times and Qibla direction.\n• Notifications: Used solely for your configured Salah, Qaza, and Wazifa alerts.",
                    "5. Scholarly & Open-Source Attributions" to "• Hanafi Fiqh, Shajrah & Wazifa catalog curated from classical Ahl-e-Sunnat wal Jamaat texts & Maktaba-tul-Madina / Dawat-e-Islami literature.\n• Downloadable Sihah Sittah & Mishkatul Masabih packs powered by open-source fawazahmed0/hadith-api & AhmedBaset/hadith-json.",
                    "6. Account & Cloud Data Deletion" to "Signed-in users can permanently delete their Firebase Auth account and Firestore cloud backup anytime from Settings → \"Delete Account & Cloud Data\"."
                )
            }
        }
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyDialog = false },
            containerColor = colors.glassSurfaceStrong,
            titleContentColor = colors.titleText,
            textContentColor = colors.bodyText,
            title = {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "গোপনীয়তা নীতি ও তথ্যসূত্র"
                        AppLanguage.URDU -> "پرائیویسی پالیسی اور حوالہ جات"
                        AppLanguage.ENGLISH -> "Privacy Policy & Attributions"
                    },
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    policySections.forEach { (heading, body) ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.bodyText
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyPolicyDialog = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("privacy_policy_close_btn")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "বুঝেছি"
                            AppLanguage.URDU -> "سمجھ گیا"
                            AppLanguage.ENGLISH -> "Close"
                        },
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            modifier = Modifier.testTag("privacy_policy_dialog")
        )
    }

    if (showDeleteAccountConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountConfirm = false },
            containerColor = colors.glassSurfaceStrong,
            titleContentColor = colors.titleText,
            textContentColor = colors.bodyText,
            title = {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "অ্যাকাউন্ট ও ক্লাউড ডেটা মুছবেন?"
                        AppLanguage.URDU -> "اکاؤنٹ اور کلاؤڈ ڈیٹا حذف کریں؟"
                        AppLanguage.ENGLISH -> "Delete Account & Cloud Data?"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "এতে আপনার Google ক্লাউড অ্যাকাউন্ট ও Firestore ব্যাকআপ স্থায়ীভাবে মুছে যাবে। এটি আর ফিরিয়ে আনা যাবে না, তবে আপনার ডিভাইসের অফলাইন আমল ও বুকমার্ক নিরাপদ থাকবে।"
                        AppLanguage.URDU -> "اس سے آپ کا Google کلاؤڈ اکاؤنٹ اور Firestore بیک اپ مستقل حذف ہو جائے گا۔ یہ عمل واپس نہیں ہو سکتا، البتہ ڈیوائس کا آف لائن ڈیٹا محفوظ رہے گا۔"
                        AppLanguage.ENGLISH -> "This permanently deletes your cloud account and Firestore backups. This action cannot be undone, though your local offline data on this device will stay safe."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAccountConfirm = false
                        onDeleteGoogleCloudAccount()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("settings_delete_account_confirm_btn")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "স্থায়ীভাবে মুছুন"
                            AppLanguage.URDU -> "مستقل حذف کریں"
                            AppLanguage.ENGLISH -> "Delete Permanently"
                        },
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteAccountConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "বাতিল"
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                        }
                    )
                }
            },
            modifier = Modifier.testTag("settings_delete_account_dialog")
        )
    }

    if (showCloudRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showCloudRestoreConfirm = false },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.BANGLA -> "ক্লাউড থেকে তথ্য পুনরুদ্ধার করবেন?"
                        AppLanguage.URDU -> "کلاؤڈ سے ڈیٹا بحال کریں؟"
                        AppLanguage.ENGLISH -> "Restore from Google Cloud?"
                    }
                )
            },
            text = {
                Text(
                    when (lang) {
                        AppLanguage.BANGLA -> "আপনার Google অ্যাকাউন্টে সংরক্ষিত বুকমার্ক, নোট, চিল্লা, ব্যক্তিগত দোয়া, কাস্টম আমল ও কুরআনের অগ্রগতি এই ডিভাইসে প্রয়োগ করা হবে।"
                        AppLanguage.URDU -> "آپ کے Google اکاؤنٹ میں محفوظ بُک مارکس، نوٹس، چلہ اور ذاتی دعائیں اس ڈیوائس پر بحال ہو جائیں گی۔"
                        AppLanguage.ENGLISH -> "Saved bookmarks, notes, chillas, personal duas, custom amals, and Quran progress from your Google backup will be applied to this device."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCloudRestoreConfirm = false
                        onRestoreFromCloud()
                    },
                    modifier = Modifier.testTag("settings_cloud_restore_confirm_btn")
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.BANGLA -> "পুনরুদ্ধার করুন"
                            AppLanguage.URDU -> "بحال کریں"
                            AppLanguage.ENGLISH -> "Restore"
                        },
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCloudRestoreConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

