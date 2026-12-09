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
import com.example.data.model.FontSlot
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

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val LIQUID_GLASS_BLUR = booleanPreferencesKey("liquid_glass_blur")
        val BACKGROUND_ANIMATION = booleanPreferencesKey("background_animation")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val BODY_FONT_SIZE = floatPreferencesKey("body_font_size")
        val ARABIC_LINE_HEIGHT = floatPreferencesKey("arabic_line_height")
        val CARD_DENSITY = stringPreferencesKey("card_density")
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
        val DAILY_RESET_MODE = stringPreferencesKey("daily_reset_mode")
        val LAST_RESET_STAMP = stringPreferencesKey("last_reset_stamp")
    }

    val settingsFlow: Flow<AppSettings> = context.shajrahDataStore.data.map { prefs ->
        AppSettings(
            themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            liquidGlassBlur = prefs[Keys.LIQUID_GLASS_BLUR] ?: true,
            backgroundAnimation = prefs[Keys.BACKGROUND_ANIMATION] ?: true,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
            bodyFontSizeSp = prefs[Keys.BODY_FONT_SIZE] ?: 15.5f,
            arabicLineHeightMultiplier = prefs[Keys.ARABIC_LINE_HEIGHT] ?: 1.75f,
            cardDensity = CardDensity.fromKey(prefs[Keys.CARD_DENSITY]),
            defaultShowTranslation = prefs[Keys.DEFAULT_SHOW_TRANSLATION] ?: false,
            defaultShowVirtue = prefs[Keys.DEFAULT_SHOW_VIRTUE] ?: false,
            arabicFontKey = prefs[Keys.ARABIC_FONT_KEY] ?: "amiri",
            banglaFontKey = prefs[Keys.BANGLA_FONT_KEY] ?: "hind_siliguri",
            englishFontKey = prefs[Keys.ENGLISH_FONT_KEY] ?: "plus_jakarta_sans",
            urduFontKey = prefs[Keys.URDU_FONT_KEY] ?: "noto_nastaliq_urdu",
            customArabicFontPath = prefs[Keys.CUSTOM_ARABIC_PATH] ?: "",
            customArabicFontName = prefs[Keys.CUSTOM_ARABIC_NAME] ?: "",
            customBanglaFontPath = prefs[Keys.CUSTOM_BANGLA_PATH] ?: "",
            customBanglaFontName = prefs[Keys.CUSTOM_BANGLA_NAME] ?: "",
            customEnglishFontPath = prefs[Keys.CUSTOM_ENGLISH_PATH] ?: "",
            customEnglishFontName = prefs[Keys.CUSTOM_ENGLISH_NAME] ?: "",
            customUrduFontPath = prefs[Keys.CUSTOM_URDU_PATH] ?: "",
            customUrduFontName = prefs[Keys.CUSTOM_URDU_NAME] ?: "",
            uploadedFonts = parseUploadedFonts(prefs[Keys.UPLOADED_FONTS_JSON]),
            activeCustomFontId = prefs[Keys.ACTIVE_CUSTOM_FONT_ID] ?: "",
            dismissedUpdateVersionCode = prefs[Keys.DISMISSED_UPDATE_CODE] ?: 0,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
            tapToTranslateQuran = prefs[Keys.TAP_TO_TRANSLATE_QURAN] ?: false,
            dailyResetMode = DailyResetMode.fromKey(prefs[Keys.DAILY_RESET_MODE]),
            lastResetStamp = prefs[Keys.LAST_RESET_STAMP] ?: ""
        )
    }

    suspend fun currentSettings(): AppSettings = settingsFlow.first()

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.shajrahDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        context.shajrahDataStore.edit { it[Keys.LANGUAGE] = language.code }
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
        }
    }

    suspend fun selectFont(slot: FontSlot, key: String) {
        context.shajrahDataStore.edit {
            when (slot) {
                FontSlot.ARABIC -> it[Keys.ARABIC_FONT_KEY] = key
                FontSlot.BANGLA -> it[Keys.BANGLA_FONT_KEY] = key
                FontSlot.ENGLISH -> it[Keys.ENGLISH_FONT_KEY] = key
                FontSlot.URDU -> it[Keys.URDU_FONT_KEY] = key
            }
        }
    }

    suspend fun resetFontToDefault(slot: FontSlot) {
        val defaultKey = when (slot) {
            FontSlot.ARABIC -> "amiri"
            FontSlot.BANGLA -> "hind_siliguri"
            FontSlot.ENGLISH -> "plus_jakarta_sans"
            FontSlot.URDU -> "noto_nastaliq_urdu"
        }
        selectFont(slot, defaultKey)
    }

    suspend fun importCustomFont(slot: FontSlot, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = resolveFileName(uri) ?: "${slot.key}_custom.ttf"
            val ext = displayName.substringAfterLast('.', "ttf").lowercase()
            val dir = File(context.filesDir, "custom_fonts").apply { mkdirs() }
            val destFile = File(dir, "font_${slot.key}_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Unable to open selected font file")

            // Verify native Android Typeface can decode the file before committing
            val tf = android.graphics.Typeface.createFromFile(destFile)
            if (tf == null) {
                destFile.delete()
                error("Unsupported font format")
            }

            // Clean old custom font for this slot
            val prevPath = currentSettings().customFontPath(slot)
            if (prevPath.isNotBlank() && prevPath != destFile.absolutePath) {
                runCatching { File(prevPath).delete() }
            }

            context.shajrahDataStore.edit { prefs ->
                when (slot) {
                    FontSlot.ARABIC -> {
                        prefs[Keys.CUSTOM_ARABIC_PATH] = destFile.absolutePath
                        prefs[Keys.CUSTOM_ARABIC_NAME] = displayName
                        prefs[Keys.ARABIC_FONT_KEY] = "custom"
                    }
                    FontSlot.BANGLA -> {
                        prefs[Keys.CUSTOM_BANGLA_PATH] = destFile.absolutePath
                        prefs[Keys.CUSTOM_BANGLA_NAME] = displayName
                        prefs[Keys.BANGLA_FONT_KEY] = "custom"
                    }
                    FontSlot.ENGLISH -> {
                        prefs[Keys.CUSTOM_ENGLISH_PATH] = destFile.absolutePath
                        prefs[Keys.CUSTOM_ENGLISH_NAME] = displayName
                        prefs[Keys.ENGLISH_FONT_KEY] = "custom"
                    }
                    FontSlot.URDU -> {
                        prefs[Keys.CUSTOM_URDU_PATH] = destFile.absolutePath
                        prefs[Keys.CUSTOM_URDU_NAME] = displayName
                        prefs[Keys.URDU_FONT_KEY] = "custom"
                    }
                }
            }
            displayName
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

    suspend fun updateDailyResetMode(mode: DailyResetMode) {
        context.shajrahDataStore.edit { it[Keys.DAILY_RESET_MODE] = mode.key }
    }

    suspend fun updateLastResetStamp(stamp: String) {
        context.shajrahDataStore.edit { it[Keys.LAST_RESET_STAMP] = stamp }
    }

    suspend fun applyRestoredSettings(settings: AppSettings) {
        context.shajrahDataStore.edit {
            it[Keys.THEME_MODE] = settings.themeMode.key
            it[Keys.LANGUAGE] = settings.language.code
            it[Keys.LIQUID_GLASS_BLUR] = settings.liquidGlassBlur
            it[Keys.BACKGROUND_ANIMATION] = settings.backgroundAnimation
            it[Keys.ARABIC_FONT_SIZE] = settings.arabicFontSizeSp
            it[Keys.BODY_FONT_SIZE] = settings.bodyFontSizeSp
            it[Keys.ARABIC_LINE_HEIGHT] = settings.arabicLineHeightMultiplier
            it[Keys.CARD_DENSITY] = settings.cardDensity.key
            it[Keys.DEFAULT_SHOW_TRANSLATION] = settings.defaultShowTranslation
            it[Keys.DEFAULT_SHOW_VIRTUE] = settings.defaultShowVirtue
            it[Keys.HAPTIC_ENABLED] = settings.hapticEnabled
            it[Keys.KEEP_SCREEN_AWAKE] = settings.keepScreenAwake
            it[Keys.TAP_TO_TRANSLATE_QURAN] = settings.tapToTranslateQuran
            it[Keys.DAILY_RESET_MODE] = settings.dailyResetMode.key
            if (settings.arabicFontKey != "custom") it[Keys.ARABIC_FONT_KEY] = settings.arabicFontKey
            if (settings.banglaFontKey != "custom") it[Keys.BANGLA_FONT_KEY] = settings.banglaFontKey
            if (settings.englishFontKey != "custom") it[Keys.ENGLISH_FONT_KEY] = settings.englishFontKey
            if (settings.urduFontKey != "custom") it[Keys.URDU_FONT_KEY] = settings.urduFontKey
        }
    }

    suspend fun importUploadedFont(uri: Uri): Result<UploadedFont> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = resolveFileName(uri) ?: "CustomFont_${System.currentTimeMillis()}.ttf"
            val ext = displayName.substringAfterLast('.', "ttf").lowercase()
            val dir = File(context.filesDir, "custom_fonts").apply { mkdirs() }
            val fontId = "f_${UUID.randomUUID().toString().take(8)}"
            val destFile = File(dir, "$fontId.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Unable to read selected font")

            val tf = android.graphics.Typeface.createFromFile(destFile)
            if (tf == null) {
                destFile.delete()
                error("Unsupported font format")
            }

            val cleanName = displayName.substringBeforeLast('.')
            val entry = UploadedFont(id = fontId, name = cleanName, path = destFile.absolutePath)
            val existing = currentSettings().uploadedFonts
            val updated = existing + entry

            context.shajrahDataStore.edit { prefs ->
                prefs[Keys.UPLOADED_FONTS_JSON] = serializeUploadedFonts(updated)
                prefs[Keys.ACTIVE_CUSTOM_FONT_ID] = entry.id
            }
            entry
        }
    }

    suspend fun selectUploadedFont(fontId: String) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_CUSTOM_FONT_ID] = fontId
        }
    }

    suspend fun deleteUploadedFont(fontId: String) = withContext(Dispatchers.IO) {
        val current = currentSettings()
        val target = current.uploadedFonts.firstOrNull { it.id == fontId }
        if (target != null) {
            runCatching { File(target.path).delete() }
        }
        val remaining = current.uploadedFonts.filterNot { it.id == fontId }
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.UPLOADED_FONTS_JSON] = serializeUploadedFonts(remaining)
            if (current.activeCustomFontId == fontId) {
                prefs[Keys.ACTIVE_CUSTOM_FONT_ID] = ""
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
                                path = path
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
