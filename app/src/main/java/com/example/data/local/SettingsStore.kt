package com.example.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.CardDensity
import com.example.data.model.DailyResetMode
import com.example.data.model.EyeComfortMode
import com.example.data.model.FontSlot
import com.example.data.model.QuranReadingMode
import com.example.data.model.UploadedFont
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

private val Context.shajrahDataStore: DataStore<Preferences> by preferencesDataStore(name = "shajrah_settings")

class SettingsStore(private val context: Context) {

    companion object {
        const val UPLOADED_PREFIX = "uploaded:"
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val EYE_COMFORT_MODE = stringPreferencesKey("eye_comfort_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val SHAJRA_LANGUAGE = stringPreferencesKey("shajra_language")
        val QURAN_LANGUAGE = stringPreferencesKey("quran_language")
        val TAFSIR_LANGUAGE = stringPreferencesKey("tafsir_language")
        val WAZIFA_LANGUAGE = stringPreferencesKey("wazifa_language")
        val LIQUID_GLASS_BLUR = booleanPreferencesKey("liquid_glass_blur")
        val BACKGROUND_ANIMATION = booleanPreferencesKey("background_animation")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val BODY_FONT_SIZE = floatPreferencesKey("body_font_size")
        val ARABIC_LINE_HEIGHT = floatPreferencesKey("arabic_line_height")
        val CARD_DENSITY = stringPreferencesKey("card_density")
        val CARD_SIZE_SCALE = floatPreferencesKey("card_size_scale")
        val TEXT_BOX_SIZE_SCALE = floatPreferencesKey("text_box_size_scale")
        val DEFAULT_SHOW_TRANSLATION = booleanPreferencesKey("default_show_translation")
        val DEFAULT_SHOW_VIRTUE = booleanPreferencesKey("default_show_virtue")
        val ARABIC_FONT_KEY = stringPreferencesKey("arabic_font_key")
        val BANGLA_FONT_KEY = stringPreferencesKey("bangla_font_key")
        val ENGLISH_FONT_KEY = stringPreferencesKey("english_font_key")
        val URDU_FONT_KEY = stringPreferencesKey("urdu_font_key")
        val CUSTOM_ARABIC_PATH = stringPreferencesKey("custom_arabic_path")
        val CUSTOM_ARABIC_NAME = stringPreferencesKey("custom_arabic_name")
        val CUSTOM_BANGLA_PATH = stringPreferencesKey("custom_bangla_path")
        val CUSTOM_BANGLA_NAME = stringPreferencesKey("custom_bangla_name")
        val CUSTOM_ENGLISH_PATH = stringPreferencesKey("custom_english_path")
        val CUSTOM_ENGLISH_NAME = stringPreferencesKey("custom_english_name")
        val CUSTOM_URDU_PATH = stringPreferencesKey("custom_urdu_path")
        val CUSTOM_URDU_NAME = stringPreferencesKey("custom_urdu_name")
        val UPLOADED_FONTS_JSON = stringPreferencesKey("uploaded_fonts_json")
        val ACTIVE_CUSTOM_FONT_ID = stringPreferencesKey("active_custom_font_id")
        val DISMISSED_UPDATE_CODE = intPreferencesKey("dismissed_update_code")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val TAP_TO_TRANSLATE_QURAN = booleanPreferencesKey("tap_to_translate_quran")
        val QURAN_READING_MODE = stringPreferencesKey("quran_reading_mode")
        val DAILY_RESET_MODE = stringPreferencesKey("daily_reset_mode")
        val LAST_RESET_STAMP = stringPreferencesKey("last_reset_stamp")
        val FAJR_REMINDER_ENABLED = booleanPreferencesKey("fajr_reminder_enabled")
        val FAJR_REMINDER_HOUR = intPreferencesKey("fajr_reminder_hour")
        val FAJR_REMINDER_MIN = intPreferencesKey("fajr_reminder_min")
        val ZUHR_REMINDER_ENABLED = booleanPreferencesKey("zuhr_reminder_enabled")
        val ZUHR_REMINDER_HOUR = intPreferencesKey("zuhr_reminder_hour")
        val ZUHR_REMINDER_MIN = intPreferencesKey("zuhr_reminder_min")
        val ASR_REMINDER_ENABLED = booleanPreferencesKey("asr_reminder_enabled")
        val ASR_REMINDER_HOUR = intPreferencesKey("asr_reminder_hour")
        val ASR_REMINDER_MIN = intPreferencesKey("asr_reminder_min")
        val MAGHRIB_REMINDER_ENABLED = booleanPreferencesKey("maghrib_reminder_enabled")
        val MAGHRIB_REMINDER_HOUR = intPreferencesKey("maghrib_reminder_hour")
        val MAGHRIB_REMINDER_MIN = intPreferencesKey("maghrib_reminder_min")
        val ISHA_REMINDER_ENABLED = booleanPreferencesKey("isha_reminder_enabled")
        val ISHA_REMINDER_HOUR = intPreferencesKey("isha_reminder_hour")
        val ISHA_REMINDER_MIN = intPreferencesKey("isha_reminder_min")
        val JUMA_REMINDER_ENABLED = booleanPreferencesKey("juma_reminder_enabled")
        val JUMA_REMINDER_HOUR = intPreferencesKey("juma_reminder_hour")
        val JUMA_REMINDER_MIN = intPreferencesKey("juma_reminder_min")
        val FREE_TASBIH_COUNT = intPreferencesKey("free_tasbih_count")
        val FREE_TASBIH_TARGET = intPreferencesKey("free_tasbih_target")
        val FREE_TASBIH_DHIKR_INDEX = intPreferencesKey("free_tasbih_dhikr_index")
    }

    val settingsFlow: Flow<AppSettings> = context.shajrahDataStore.data.map { prefs ->
        val uploaded = parseUploadedFonts(prefs[Keys.UPLOADED_FONTS_JSON])
        val legacyActiveId = prefs[Keys.ACTIVE_CUSTOM_FONT_ID] ?: ""
        val rawArabicKey = prefs[Keys.ARABIC_FONT_KEY] ?: FontSlot.ARABIC.defaultPresetKey()
        // Gracefully migrate any previously selected global custom font to the Arabic slot only
        val migratedArabicKey = if (
            rawArabicKey == FontSlot.ARABIC.defaultPresetKey() &&
            legacyActiveId.isNotBlank() &&
            uploaded.any { it.id == legacyActiveId && it.slot == FontSlot.ARABIC }
        ) {
            "$UPLOADED_PREFIX$legacyActiveId"
        } else {
            rawArabicKey
        }
        // Main interface language controls the entire app (UI, Quran translation, Shan-e-Nuzul, Tafsir, Wazifa)
        val uiLang = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
        // Only Shajrah-e-Aaliya has its own independent language option
        val shajraLang = (prefs[Keys.SHAJRA_LANGUAGE] ?: prefs[Keys.WAZIFA_LANGUAGE])
            ?.let { AppLanguage.fromCode(it) } ?: uiLang

        AppSettings(
            themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            eyeComfortMode = EyeComfortMode.fromKey(prefs[Keys.EYE_COMFORT_MODE]),
            language = uiLang,
            shajraLanguage = shajraLang,
            quranLanguage = uiLang,
            tafsirLanguage = uiLang,
            wazifaLanguage = uiLang,
            liquidGlassBlur = prefs[Keys.LIQUID_GLASS_BLUR] ?: true,
            backgroundAnimation = prefs[Keys.BACKGROUND_ANIMATION] ?: true,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
            bodyFontSizeSp = prefs[Keys.BODY_FONT_SIZE] ?: 15.5f,
            arabicLineHeightMultiplier = prefs[Keys.ARABIC_LINE_HEIGHT] ?: 1.75f,
            cardDensity = CardDensity.fromKey(prefs[Keys.CARD_DENSITY]),
            cardSizeScale = (prefs[Keys.CARD_SIZE_SCALE] ?: 1.0f).coerceIn(0.80f, 1.30f),
            textBoxSizeScale = (prefs[Keys.TEXT_BOX_SIZE_SCALE] ?: 1.0f).coerceIn(0.80f, 1.35f),
            defaultShowTranslation = prefs[Keys.DEFAULT_SHOW_TRANSLATION] ?: false,
            defaultShowVirtue = prefs[Keys.DEFAULT_SHOW_VIRTUE] ?: false,
            arabicFontKey = migratedArabicKey,
            banglaFontKey = prefs[Keys.BANGLA_FONT_KEY] ?: FontSlot.BANGLA.defaultPresetKey(),
            englishFontKey = prefs[Keys.ENGLISH_FONT_KEY] ?: FontSlot.ENGLISH.defaultPresetKey(),
            urduFontKey = prefs[Keys.URDU_FONT_KEY] ?: FontSlot.URDU.defaultPresetKey(),
            customArabicFontPath = prefs[Keys.CUSTOM_ARABIC_PATH] ?: "",
            customArabicFontName = prefs[Keys.CUSTOM_ARABIC_NAME] ?: "",
            customBanglaFontPath = prefs[Keys.CUSTOM_BANGLA_PATH] ?: "",
            customBanglaFontName = prefs[Keys.CUSTOM_BANGLA_NAME] ?: "",
            customEnglishFontPath = prefs[Keys.CUSTOM_ENGLISH_PATH] ?: "",
            customEnglishFontName = prefs[Keys.CUSTOM_ENGLISH_NAME] ?: "",
            customUrduFontPath = prefs[Keys.CUSTOM_URDU_PATH] ?: "",
            customUrduFontName = prefs[Keys.CUSTOM_URDU_NAME] ?: "",
            uploadedFonts = uploaded,
            activeCustomFontId = legacyActiveId,
            dismissedUpdateVersionCode = prefs[Keys.DISMISSED_UPDATE_CODE] ?: 0,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
            tapToTranslateQuran = prefs[Keys.TAP_TO_TRANSLATE_QURAN] ?: false,
            quranReadingMode = QuranReadingMode.fromKey(prefs[Keys.QURAN_READING_MODE]),
            dailyResetMode = DailyResetMode.fromKey(prefs[Keys.DAILY_RESET_MODE]),
            lastResetStamp = prefs[Keys.LAST_RESET_STAMP] ?: "",
            fajrReminderEnabled = prefs[Keys.FAJR_REMINDER_ENABLED] ?: false,
            fajrReminderHour = prefs[Keys.FAJR_REMINDER_HOUR] ?: 5,
            fajrReminderMinute = prefs[Keys.FAJR_REMINDER_MIN] ?: 30,
            zuhrReminderEnabled = prefs[Keys.ZUHR_REMINDER_ENABLED] ?: false,
            zuhrReminderHour = prefs[Keys.ZUHR_REMINDER_HOUR] ?: 13,
            zuhrReminderMinute = prefs[Keys.ZUHR_REMINDER_MIN] ?: 30,
            asrReminderEnabled = prefs[Keys.ASR_REMINDER_ENABLED] ?: false,
            asrReminderHour = prefs[Keys.ASR_REMINDER_HOUR] ?: 17,
            asrReminderMinute = prefs[Keys.ASR_REMINDER_MIN] ?: 0,
            maghribReminderEnabled = prefs[Keys.MAGHRIB_REMINDER_ENABLED] ?: false,
            maghribReminderHour = prefs[Keys.MAGHRIB_REMINDER_HOUR] ?: 18,
            maghribReminderMinute = prefs[Keys.MAGHRIB_REMINDER_MIN] ?: 15,
            ishaReminderEnabled = prefs[Keys.ISHA_REMINDER_ENABLED] ?: false,
            ishaReminderHour = prefs[Keys.ISHA_REMINDER_HOUR] ?: 20,
            ishaReminderMinute = prefs[Keys.ISHA_REMINDER_MIN] ?: 30,
            jumaReminderEnabled = prefs[Keys.JUMA_REMINDER_ENABLED] ?: false,
            jumaReminderHour = prefs[Keys.JUMA_REMINDER_HOUR] ?: 10,
            jumaReminderMinute = prefs[Keys.JUMA_REMINDER_MIN] ?: 0,
            freeTasbihCount = (prefs[Keys.FREE_TASBIH_COUNT] ?: 0).coerceAtLeast(0),
            freeTasbihTarget = (prefs[Keys.FREE_TASBIH_TARGET] ?: 33).coerceAtLeast(0),
            freeTasbihDhikrIndex = (prefs[Keys.FREE_TASBIH_DHIKR_INDEX] ?: 0).coerceAtLeast(0)
        )
    }

    suspend fun currentSettings(): AppSettings = settingsFlow.first()

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.shajrahDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun updateEyeComfortMode(mode: EyeComfortMode) {
        context.shajrahDataStore.edit { it[Keys.EYE_COMFORT_MODE] = mode.key }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        context.shajrahDataStore.edit {
            it[Keys.LANGUAGE] = language.code
            it[Keys.QURAN_LANGUAGE] = language.code
            it[Keys.TAFSIR_LANGUAGE] = language.code
            it[Keys.WAZIFA_LANGUAGE] = language.code
        }
    }

    suspend fun updateShajraLanguage(language: AppLanguage) {
        context.shajrahDataStore.edit { it[Keys.SHAJRA_LANGUAGE] = language.code }
    }

    suspend fun updateQuranLanguage(language: AppLanguage) {
        context.shajrahDataStore.edit { it[Keys.QURAN_LANGUAGE] = language.code }
    }

    suspend fun updateTafsirLanguage(language: AppLanguage) {
        context.shajrahDataStore.edit { it[Keys.TAFSIR_LANGUAGE] = language.code }
    }

    suspend fun updateWazifaLanguage(language: AppLanguage) {
        context.shajrahDataStore.edit { it[Keys.WAZIFA_LANGUAGE] = language.code }
    }

    suspend fun syncAllLanguages(language: AppLanguage) {
        context.shajrahDataStore.edit {
            it[Keys.LANGUAGE] = language.code
            it[Keys.SHAJRA_LANGUAGE] = language.code
            it[Keys.QURAN_LANGUAGE] = language.code
            it[Keys.TAFSIR_LANGUAGE] = language.code
            it[Keys.WAZIFA_LANGUAGE] = language.code
        }
    }

    suspend fun updateLiquidGlassBlur(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.LIQUID_GLASS_BLUR] = enabled }
    }

    suspend fun updateBackgroundAnimation(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.BACKGROUND_ANIMATION] = enabled }
    }

    suspend fun updateArabicFontSize(sizeSp: Float) {
        context.shajrahDataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(18f, 44f) }
    }

    suspend fun updateBodyFontSize(sizeSp: Float) {
        context.shajrahDataStore.edit { it[Keys.BODY_FONT_SIZE] = sizeSp.coerceIn(13f, 24f) }
    }

    suspend fun updateArabicLineHeight(mult: Float) {
        context.shajrahDataStore.edit { it[Keys.ARABIC_LINE_HEIGHT] = mult.coerceIn(1.3f, 2.5f) }
    }

    suspend fun updateCardDensity(density: CardDensity) {
        context.shajrahDataStore.edit { it[Keys.CARD_DENSITY] = density.key }
    }

    suspend fun updateCardSizeScale(scale: Float) {
        context.shajrahDataStore.edit { it[Keys.CARD_SIZE_SCALE] = scale.coerceIn(0.80f, 1.30f) }
    }

    suspend fun updateTextBoxSizeScale(scale: Float) {
        context.shajrahDataStore.edit { it[Keys.TEXT_BOX_SIZE_SCALE] = scale.coerceIn(0.80f, 1.35f) }
    }

    suspend fun updateDefaultShowTranslation(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.DEFAULT_SHOW_TRANSLATION] = enabled }
    }

    suspend fun updateDefaultShowVirtue(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.DEFAULT_SHOW_VIRTUE] = enabled }
    }

    suspend fun resetLayoutSizes() {
        context.shajrahDataStore.edit {
            it[Keys.ARABIC_FONT_SIZE] = 26f
            it[Keys.BODY_FONT_SIZE] = 15.5f
            it[Keys.ARABIC_LINE_HEIGHT] = 1.75f
            it[Keys.CARD_DENSITY] = CardDensity.STANDARD.key
            it[Keys.CARD_SIZE_SCALE] = 1.0f
            it[Keys.TEXT_BOX_SIZE_SCALE] = 1.0f
        }
    }

    suspend fun selectFont(slot: FontSlot, key: String) {
        context.shajrahDataStore.edit {
            when (slot) {
                FontSlot.ARABIC -> {
                    it[Keys.ARABIC_FONT_KEY] = key
                    it[Keys.ACTIVE_CUSTOM_FONT_ID] = ""
                }
                FontSlot.BANGLA -> it[Keys.BANGLA_FONT_KEY] = key
                FontSlot.ENGLISH -> it[Keys.ENGLISH_FONT_KEY] = key
                FontSlot.URDU -> it[Keys.URDU_FONT_KEY] = key
            }
        }
    }

    suspend fun resetFontToDefault(slot: FontSlot) {
        selectFont(slot, slot.defaultPresetKey())
    }

    suspend fun importUploadedFontForSlot(slot: FontSlot, uri: Uri): Result<UploadedFont> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = resolveFileName(uri) ?: "${slot.key}_font_${System.currentTimeMillis()}.ttf"
            val ext = displayName.substringAfterLast('.', "ttf").lowercase().takeIf { it in setOf("ttf", "otf") } ?: "ttf"
            val dir = File(context.filesDir, "custom_fonts").apply { mkdirs() }
            val fontId = "f_${slot.key}_${UUID.randomUUID().toString().take(8)}"
            val destFile = File(dir, "$fontId.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Unable to read selected font")

            val tf = android.graphics.Typeface.createFromFile(destFile)
            if (tf == null) {
                destFile.delete()
                error("Unsupported font format")
            }

            val cleanName = displayName.substringBeforeLast('.').trim().ifBlank { "Custom Font" }
            val entry = UploadedFont(
                id = fontId,
                name = cleanName,
                path = destFile.absolutePath,
                slot = slot
            )
            val updated = currentSettings().uploadedFonts + entry

            context.shajrahDataStore.edit { prefs ->
                prefs[Keys.UPLOADED_FONTS_JSON] = serializeUploadedFonts(updated)
                val fontKey = "$UPLOADED_PREFIX${entry.id}"
                when (slot) {
                    FontSlot.ARABIC -> {
                        prefs[Keys.ARABIC_FONT_KEY] = fontKey
                        prefs[Keys.ACTIVE_CUSTOM_FONT_ID] = ""
                    }
                    FontSlot.BANGLA -> prefs[Keys.BANGLA_FONT_KEY] = fontKey
                    FontSlot.ENGLISH -> prefs[Keys.ENGLISH_FONT_KEY] = fontKey
                    FontSlot.URDU -> prefs[Keys.URDU_FONT_KEY] = fontKey
                }
            }
            entry
        }
    }

    suspend fun deleteUploadedFont(fontId: String) = withContext(Dispatchers.IO) {
        val current = currentSettings()
        val target = current.uploadedFonts.firstOrNull { it.id == fontId }
        if (target != null) {
            runCatching { File(target.path).delete() }
        }
        val remaining = current.uploadedFonts.filterNot { it.id == fontId }
        val uploadedKey = "$UPLOADED_PREFIX$fontId"
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.UPLOADED_FONTS_JSON] = serializeUploadedFonts(remaining)
            if (current.activeCustomFontId == fontId) {
                prefs[Keys.ACTIVE_CUSTOM_FONT_ID] = ""
            }
            if (current.arabicFontKey == uploadedKey) prefs[Keys.ARABIC_FONT_KEY] = FontSlot.ARABIC.defaultPresetKey()
            if (current.banglaFontKey == uploadedKey) prefs[Keys.BANGLA_FONT_KEY] = FontSlot.BANGLA.defaultPresetKey()
            if (current.englishFontKey == uploadedKey) prefs[Keys.ENGLISH_FONT_KEY] = FontSlot.ENGLISH.defaultPresetKey()
            if (current.urduFontKey == uploadedKey) prefs[Keys.URDU_FONT_KEY] = FontSlot.URDU.defaultPresetKey()
        }
    }

    suspend fun updateHapticEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun updateKeepScreenAwake(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = enabled }
    }

    suspend fun updateTapToTranslateQuran(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.TAP_TO_TRANSLATE_QURAN] = enabled }
    }

    suspend fun updateQuranReadingMode(mode: QuranReadingMode) {
        context.shajrahDataStore.edit { it[Keys.QURAN_READING_MODE] = mode.key }
    }

    suspend fun updateDailyResetMode(mode: DailyResetMode) {
        context.shajrahDataStore.edit { it[Keys.DAILY_RESET_MODE] = mode.key }
    }

    suspend fun updateLastResetStamp(stamp: String) {
        context.shajrahDataStore.edit { it[Keys.LAST_RESET_STAMP] = stamp }
    }

    suspend fun updateWaqtReminder(
        waqtId: String,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMin = minute.coerceIn(0, 59)
        context.shajrahDataStore.edit { prefs ->
            when (waqtId) {
                "fajr" -> {
                    prefs[Keys.FAJR_REMINDER_ENABLED] = enabled
                    prefs[Keys.FAJR_REMINDER_HOUR] = safeHour
                    prefs[Keys.FAJR_REMINDER_MIN] = safeMin
                }
                "zuhr" -> {
                    prefs[Keys.ZUHR_REMINDER_ENABLED] = enabled
                    prefs[Keys.ZUHR_REMINDER_HOUR] = safeHour
                    prefs[Keys.ZUHR_REMINDER_MIN] = safeMin
                }
                "asr" -> {
                    prefs[Keys.ASR_REMINDER_ENABLED] = enabled
                    prefs[Keys.ASR_REMINDER_HOUR] = safeHour
                    prefs[Keys.ASR_REMINDER_MIN] = safeMin
                }
                "maghrib" -> {
                    prefs[Keys.MAGHRIB_REMINDER_ENABLED] = enabled
                    prefs[Keys.MAGHRIB_REMINDER_HOUR] = safeHour
                    prefs[Keys.MAGHRIB_REMINDER_MIN] = safeMin
                }
                "isha" -> {
                    prefs[Keys.ISHA_REMINDER_ENABLED] = enabled
                    prefs[Keys.ISHA_REMINDER_HOUR] = safeHour
                    prefs[Keys.ISHA_REMINDER_MIN] = safeMin
                }
                "juma" -> {
                    prefs[Keys.JUMA_REMINDER_ENABLED] = enabled
                    prefs[Keys.JUMA_REMINDER_HOUR] = safeHour
                    prefs[Keys.JUMA_REMINDER_MIN] = safeMin
                }
            }
        }
    }

    suspend fun updateFreeTasbih(count: Int, target: Int, dhikrIndex: Int) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.FREE_TASBIH_COUNT] = count.coerceAtLeast(0)
            prefs[Keys.FREE_TASBIH_TARGET] = target.coerceAtLeast(0)
            prefs[Keys.FREE_TASBIH_DHIKR_INDEX] = dhikrIndex.coerceAtLeast(0)
        }
    }

    suspend fun applyRestoredSettings(settings: AppSettings) {
        context.shajrahDataStore.edit {
            it[Keys.THEME_MODE] = settings.themeMode.key
            it[Keys.EYE_COMFORT_MODE] = settings.eyeComfortMode.key
            it[Keys.LANGUAGE] = settings.language.code
            it[Keys.SHAJRA_LANGUAGE] = settings.shajraLanguage.code
            it[Keys.QURAN_LANGUAGE] = settings.language.code
            it[Keys.TAFSIR_LANGUAGE] = settings.language.code
            it[Keys.WAZIFA_LANGUAGE] = settings.language.code
            it[Keys.LIQUID_GLASS_BLUR] = settings.liquidGlassBlur
            it[Keys.BACKGROUND_ANIMATION] = settings.backgroundAnimation
            it[Keys.ARABIC_FONT_SIZE] = settings.arabicFontSizeSp
            it[Keys.BODY_FONT_SIZE] = settings.bodyFontSizeSp
            it[Keys.ARABIC_LINE_HEIGHT] = settings.arabicLineHeightMultiplier
            it[Keys.CARD_DENSITY] = settings.cardDensity.key
            it[Keys.CARD_SIZE_SCALE] = settings.cardSizeScale
            it[Keys.TEXT_BOX_SIZE_SCALE] = settings.textBoxSizeScale
            it[Keys.DEFAULT_SHOW_TRANSLATION] = settings.defaultShowTranslation
            it[Keys.DEFAULT_SHOW_VIRTUE] = settings.defaultShowVirtue
            it[Keys.HAPTIC_ENABLED] = settings.hapticEnabled
            it[Keys.KEEP_SCREEN_AWAKE] = settings.keepScreenAwake
            it[Keys.TAP_TO_TRANSLATE_QURAN] = settings.tapToTranslateQuran
            it[Keys.QURAN_READING_MODE] = settings.quranReadingMode.key
            it[Keys.DAILY_RESET_MODE] = settings.dailyResetMode.key
            it[Keys.FAJR_REMINDER_ENABLED] = settings.fajrReminderEnabled
            it[Keys.FAJR_REMINDER_HOUR] = settings.fajrReminderHour.coerceIn(0, 23)
            it[Keys.FAJR_REMINDER_MIN] = settings.fajrReminderMinute.coerceIn(0, 59)
            it[Keys.ZUHR_REMINDER_ENABLED] = settings.zuhrReminderEnabled
            it[Keys.ZUHR_REMINDER_HOUR] = settings.zuhrReminderHour.coerceIn(0, 23)
            it[Keys.ZUHR_REMINDER_MIN] = settings.zuhrReminderMinute.coerceIn(0, 59)
            it[Keys.ASR_REMINDER_ENABLED] = settings.asrReminderEnabled
            it[Keys.ASR_REMINDER_HOUR] = settings.asrReminderHour.coerceIn(0, 23)
            it[Keys.ASR_REMINDER_MIN] = settings.asrReminderMinute.coerceIn(0, 59)
            it[Keys.MAGHRIB_REMINDER_ENABLED] = settings.maghribReminderEnabled
            it[Keys.MAGHRIB_REMINDER_HOUR] = settings.maghribReminderHour.coerceIn(0, 23)
            it[Keys.MAGHRIB_REMINDER_MIN] = settings.maghribReminderMinute.coerceIn(0, 59)
            it[Keys.ISHA_REMINDER_ENABLED] = settings.ishaReminderEnabled
            it[Keys.ISHA_REMINDER_HOUR] = settings.ishaReminderHour.coerceIn(0, 23)
            it[Keys.ISHA_REMINDER_MIN] = settings.ishaReminderMinute.coerceIn(0, 59)
            it[Keys.JUMA_REMINDER_ENABLED] = settings.jumaReminderEnabled
            it[Keys.JUMA_REMINDER_HOUR] = settings.jumaReminderHour.coerceIn(0, 23)
            it[Keys.JUMA_REMINDER_MIN] = settings.jumaReminderMinute.coerceIn(0, 59)
            it[Keys.FREE_TASBIH_COUNT] = settings.freeTasbihCount.coerceAtLeast(0)
            it[Keys.FREE_TASBIH_TARGET] = settings.freeTasbihTarget.coerceAtLeast(0)
            it[Keys.FREE_TASBIH_DHIKR_INDEX] = settings.freeTasbihDhikrIndex.coerceAtLeast(0)
            if (!settings.arabicFontKey.startsWith(UPLOADED_PREFIX) && settings.arabicFontKey != "custom") {
                it[Keys.ARABIC_FONT_KEY] = settings.arabicFontKey
            }
            if (!settings.banglaFontKey.startsWith(UPLOADED_PREFIX) && settings.banglaFontKey != "custom") {
                it[Keys.BANGLA_FONT_KEY] = settings.banglaFontKey
            }
            if (!settings.englishFontKey.startsWith(UPLOADED_PREFIX) && settings.englishFontKey != "custom") {
                it[Keys.ENGLISH_FONT_KEY] = settings.englishFontKey
            }
            if (!settings.urduFontKey.startsWith(UPLOADED_PREFIX) && settings.urduFontKey != "custom") {
                it[Keys.URDU_FONT_KEY] = settings.urduFontKey
            }
        }
    }

    suspend fun dismissUpdateVersion(versionCode: Int) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_UPDATE_CODE] = versionCode
        }
    }

    private fun parseUploadedFonts(raw: String?): List<UploadedFont> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val path = o.optString("path", "")
                    if (path.isNotBlank() && File(path).exists()) {
                        add(
                            UploadedFont(
                                id = o.getString("id"),
                                name = o.getString("name"),
                                path = path,
                                slot = FontSlot.fromKey(o.optString("slot", FontSlot.ARABIC.key))
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeUploadedFonts(list: List<UploadedFont>): String {
        return JSONArray().apply {
            list.forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id)
                    put("name", f.name)
                    put("path", f.path)
                    put("slot", f.slot.key)
                })
            }
        }.toString()
    }

    private fun resolveFileName(uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }
}
