package com.example.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppAccentPalette
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.AzanSoundMode
import com.example.data.model.CardDensity
import com.example.data.model.ChillaTrackerItem
import com.example.data.model.DailyResetMode
import com.example.data.model.EyeComfortMode
import com.example.data.model.FontSlot
import com.example.data.model.HomeWaqtCardStyle
import com.example.data.model.MissedAmalCheckIn
import com.example.data.model.MissedReasonType
import com.example.data.model.PersonalDuaItem
import com.example.data.model.QazaNamazCounts
import com.example.data.model.QuranReadingMode
import com.example.data.model.SistersPrivateLog
import com.example.data.model.UploadedFont
import com.example.data.model.UserGenderMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.UUID

private val Context.shajrahDataStore: DataStore<Preferences> by preferencesDataStore(name = "shajrah_settings")

class SettingsStore(private val context: Context) {

    companion object {
        const val UPLOADED_PREFIX = "uploaded:"

        internal fun parseChillaItemsJson(raw: String?): List<ChillaTrackerItem> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val datesArr = o.optJSONArray("dates")
                        val dates = buildSet {
                            if (datesArr != null) {
                                for (j in 0 until datesArr.length()) {
                                    val d = datesArr.optString(j, "")
                                    if (d.isNotBlank()) add(d)
                                }
                            }
                        }
                        val dayNotesObj = o.optJSONObject("dayNotes")
                        val dayNotes = buildMap {
                            if (dayNotesObj != null) {
                                dayNotesObj.keys().forEach { k ->
                                    val dayNum = k.toIntOrNull()
                                    val text = dayNotesObj.optString(k, "").trim()
                                    if (dayNum != null && dayNum > 0 && text.isNotEmpty()) {
                                        put(dayNum, text)
                                    }
                                }
                            }
                        }
                        add(
                            ChillaTrackerItem(
                                id = o.optString("id", "chilla_$i"),
                                title = o.optString("title", ""),
                                totalDays = o.optInt("days", 40),
                                completedDates = dates,
                                targetCountPerDay = o.optInt("count", 1),
                                note = o.optString("note", ""),
                                dayNotes = dayNotes
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        internal fun serializeChillaItemsJson(list: List<ChillaTrackerItem>): String =
            JSONArray().apply {
                list.forEach { item ->
                    put(JSONObject().apply {
                        put("id", item.id)
                        put("title", item.title)
                        put("days", item.totalDays)
                        put("count", item.targetCountPerDay)
                        put("note", item.note)
                        put("dates", JSONArray().apply { item.completedDates.forEach { put(it) } })
                        if (item.dayNotes.isNotEmpty()) {
                            put("dayNotes", JSONObject().apply {
                                item.dayNotes.entries.sortedBy { it.key }.forEach { (dayNum, txt) ->
                                    if (txt.isNotBlank()) put(dayNum.toString(), txt.trim())
                                }
                            })
                        }
                    })
                }
            }.toString()
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val EYE_COMFORT_MODE = stringPreferencesKey("eye_comfort_mode")
        val AUTO_NIGHT_THEME_ENABLED = booleanPreferencesKey("auto_night_theme_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val SHAJRA_LANGUAGE = stringPreferencesKey("shajra_language")
        val QURAN_LANGUAGE = stringPreferencesKey("quran_language")
        val TAFSIR_LANGUAGE = stringPreferencesKey("tafsir_language")
        val WAZIFA_LANGUAGE = stringPreferencesKey("wazifa_language")
        val LIBRARY_LANGUAGE = stringPreferencesKey("library_language")
        val AUTO_TRANSLATE_BOOKS_TO_APP_LANG = booleanPreferencesKey("auto_translate_books_to_app_lang")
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
        val LAST_ISHA_RESET_STAMP = stringPreferencesKey("last_isha_reset_stamp")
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
        val PRAYER_CITY_ID = stringPreferencesKey("prayer_city_id")
        val GPS_LAT_STR = stringPreferencesKey("gps_lat_str")
        val GPS_LNG_STR = stringPreferencesKey("gps_lng_str")
        val GPS_LOCATION_LABEL = stringPreferencesKey("gps_location_label")
        val DAILY_AMAL_HISTORY_JSON = stringPreferencesKey("daily_amal_history_json")
        val RUHANI_BOOKMARKS_JSON = stringPreferencesKey("ruhani_bookmarks_json")
        val RUHANI_NOTES_JSON = stringPreferencesKey("ruhani_notes_json")
        val STUDY_NOTES_JSON = stringPreferencesKey("study_notes_json")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LAST_ONBOARDING_VERSION = intPreferencesKey("last_onboarding_version")
        val LAST_COACH_TOUR_VERSION = intPreferencesKey("last_coach_tour_version")
        val LAST_SEEN_WHATS_NEW_VERSION_CODE = intPreferencesKey("last_seen_whats_new_version_code")
        val ELDER_FRIENDLY_MODE = booleanPreferencesKey("elder_friendly_mode")
        val VOLUME_BUTTON_TASBIH = booleanPreferencesKey("volume_button_tasbih")
        val SAFAR_MODE_ENABLED = booleanPreferencesKey("safar_mode_enabled")
        val CHILLA_ITEMS_JSON = stringPreferencesKey("chilla_items_json")
        val PERSONAL_DUAS_JSON = stringPreferencesKey("personal_duas_json")
        val QAZA_COUNTS_JSON = stringPreferencesKey("qaza_counts_json")
        val KHATAM_GOAL_DAYS = intPreferencesKey("khatam_goal_days")
        val SELECTED_QARI_ID = stringPreferencesKey("selected_qari_id")
        val QUIZ_BEST_SCORE = intPreferencesKey("quiz_best_score")
        val JUMMAH_CHECKLIST_JSON = stringPreferencesKey("jummah_checklist_json")
        val HIJRI_DAY_OFFSET = intPreferencesKey("hijri_day_offset")
        val HIJRI_NEW_DAY_AT_MAGHRIB = booleanPreferencesKey("hijri_new_day_at_maghrib")
        val AUTO_BD_MOON_SYNC = booleanPreferencesKey("auto_bd_moon_sync")
        val AMAL_SWIPE_AUTO_RESET = booleanPreferencesKey("amal_swipe_auto_reset")
        val AMAL_COMPLETION_ALERT = booleanPreferencesKey("amal_completion_alert")
        val SOCIAL_MEDIA_HANDLE = stringPreferencesKey("social_media_handle")
        val HIJRI_AMAL_REMINDER_ENABLED = booleanPreferencesKey("hijri_amal_reminder_enabled")
        val LAST_SHOWN_HIJRI_POPUP_STAMP = stringPreferencesKey("last_shown_hijri_popup_stamp")
        val RUHANI_BOOK_LAST_READ_JSON = stringPreferencesKey("ruhani_book_last_read_json")
        val LAST_CLOUD_SYNC_MS = longPreferencesKey("last_cloud_sync_ms")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val HOME_WAQT_CARD_STYLE = stringPreferencesKey("home_waqt_card_style")
        val SHOW_HOME_STREAK = booleanPreferencesKey("show_home_streak")
        val SHOW_HOME_SEHRI_IFTAR = booleanPreferencesKey("show_home_sehri_iftar")
        val SHOW_HOME_QUICK_TOOLS = booleanPreferencesKey("show_home_quick_tools")
        val DYNAMIC_WAQT_ATMOSPHERE = booleanPreferencesKey("dynamic_waqt_atmosphere")
        val PINNED_AMAL_IDS_JSON = stringPreferencesKey("pinned_amal_ids_json")
        val HIDDEN_AMAL_IDS_JSON = stringPreferencesKey("hidden_amal_ids_json")
        val USER_DISPLAY_NAME = stringPreferencesKey("user_display_name")
        val USER_AVATAR_PATH = stringPreferencesKey("user_avatar_path")
        val USER_GENDER_MODE = stringPreferencesKey("user_gender_mode")
        val USER_PHONE_NUMBER = stringPreferencesKey("user_phone_number")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_BIRTH_DATE = stringPreferencesKey("user_birth_date")
        val USER_CITY = stringPreferencesKey("user_city")
        val USER_PROFESSION = stringPreferencesKey("user_profession")
        val USER_BIO = stringPreferencesKey("user_bio")
        val POST_PRAYER_ZIKR_REMINDER_ENABLED = booleanPreferencesKey("post_prayer_zikr_reminder_enabled")
        val TAHAJJUD_REMINDER_ENABLED = booleanPreferencesKey("tahajjud_reminder_enabled")
        val MAKRUH_ALERT_ENABLED = booleanPreferencesKey("makruh_alert_enabled")
        val NIGHT_SURAHS_REMINDER_ENABLED = booleanPreferencesKey("night_surahs_reminder_enabled")
        val EARLY_SLEEP_REMINDER_ENABLED = booleanPreferencesKey("early_sleep_reminder_enabled")
        val NAYK_AAMAL_REMINDER_ENABLED = booleanPreferencesKey("nayk_aamal_reminder_enabled")
        val NAYK_AAMAL_REMINDER_HOUR = intPreferencesKey("nayk_aamal_reminder_hour")
        val NAYK_AAMAL_REMINDER_MIN = intPreferencesKey("nayk_aamal_reminder_min")
        val NAYK_AAMAL_USE_ISHA_OFFSET = booleanPreferencesKey("nayk_aamal_use_isha_offset")
        val LAST_CHECK_IN_PROMPT_DATE = stringPreferencesKey("last_check_in_prompt_date")
        val MISSED_REASON_HISTORY_JSON = stringPreferencesKey("missed_reason_history_json")
        val SISTERS_PRIVATE_LOG_JSON = stringPreferencesKey("sisters_private_log_json")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val AI_CLOUD_ENABLED = booleanPreferencesKey("ai_cloud_enabled")
        val AI_INCLUDE_PROFILE_MEMORY = booleanPreferencesKey("ai_include_profile_memory")
        val AI_ALLOW_HISTORY_CONTEXT = booleanPreferencesKey("ai_allow_history_context")
        val AI_STRICT_SOURCE_LOCK = booleanPreferencesKey("ai_strict_source_lock")
        val LAST_CONTENT_UPDATE_CHECK_MS = longPreferencesKey("last_content_update_check_ms")
        val NAMAZ_SUNNAH_TRACKING_ENABLED = booleanPreferencesKey("namaz_sunnah_tracking_enabled")
        val NAFL_DAILY_GOAL_RAKATS = intPreferencesKey("nafl_daily_goal_rakats")
        val NAMAZ_REPORT_DEFAULT_VIEW = stringPreferencesKey("namaz_report_default_view")
        val HADITH_TRANSLATION_LANG = stringPreferencesKey("hadith_translation_lang")
        val HADITH_ARABIC_FONT_SIZE = floatPreferencesKey("hadith_arabic_font_size")
        val QURAN_ARABIC_FONT_SIZE = floatPreferencesKey("quran_arabic_font_size")
        val QURAN_PINCH_ZOOM_ENABLED = booleanPreferencesKey("quran_pinch_zoom_enabled")
        val HADITH_TRANSLATION_FONT_SIZE = floatPreferencesKey("hadith_translation_font_size")
        val HADITH_SHOW_BOTH_TRANSLATIONS = booleanPreferencesKey("hadith_show_both_translations")
        val TERMS_CONSENT_ACCEPTED = booleanPreferencesKey("terms_consent_accepted")
        val QUIZ_TOTAL_ANSWERED = intPreferencesKey("quiz_total_answered")
        val QUIZ_TOTAL_CORRECT = intPreferencesKey("quiz_total_correct")
        val QUIZ_COMPLETED_DATE = stringPreferencesKey("quiz_completed_date")
        val QUIZ_COMPLETED_SCORE = intPreferencesKey("quiz_completed_score")
        val QUIZ_COMPLETED_TOTAL = intPreferencesKey("quiz_completed_total")
        val AZAN_SOUND_MODE = stringPreferencesKey("azan_sound_mode")
        val WAQT_END_WARNING_ENABLED = booleanPreferencesKey("waqt_end_warning_enabled")
        val PRE_SUNRISE_ALERT_ENABLED = booleanPreferencesKey("pre_sunrise_alert_enabled")
        val ISHRAQ_ALERT_ENABLED = booleanPreferencesKey("ishraq_alert_enabled")
        val RAMADAN_FASTS_DONE = stringSetPreferencesKey("ramadan_fasts_done")
        val RAMADAN_TARAWEEH_COUNT = intPreferencesKey("ramadan_taraweeh_count")
        val RAMADAN_QURAN_JUZ_DONE = stringSetPreferencesKey("ramadan_quran_juz_done")
        val DISMISSED_ADMIN_NOTICE_ID = stringPreferencesKey("dismissed_admin_notice_id")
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
        val uiLang = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
        val shajraLang = (prefs[Keys.SHAJRA_LANGUAGE] ?: prefs[Keys.WAZIFA_LANGUAGE])
            ?.let { AppLanguage.fromCode(it) } ?: uiLang
        val quranLang = prefs[Keys.QURAN_LANGUAGE]?.let { AppLanguage.fromCode(it) } ?: uiLang
        val tafsirLang = prefs[Keys.TAFSIR_LANGUAGE]?.let { AppLanguage.fromCode(it) } ?: uiLang
        val wazifaLang = prefs[Keys.WAZIFA_LANGUAGE]?.let { AppLanguage.fromCode(it) } ?: uiLang
        val libraryLang = prefs[Keys.LIBRARY_LANGUAGE]?.let { AppLanguage.fromCode(it) } ?: uiLang
        val autoTranslateBooks = prefs[Keys.AUTO_TRANSLATE_BOOKS_TO_APP_LANG] ?: true

        AppSettings(
            themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            eyeComfortMode = EyeComfortMode.fromKey(prefs[Keys.EYE_COMFORT_MODE]),
            autoNightThemeEnabled = prefs[Keys.AUTO_NIGHT_THEME_ENABLED] ?: false,
            accentPalette = AppAccentPalette.fromKey(prefs[Keys.ACCENT_PALETTE]),
            homeWaqtCardStyle = HomeWaqtCardStyle.fromKey(prefs[Keys.HOME_WAQT_CARD_STYLE]),
            showHomeStreak = prefs[Keys.SHOW_HOME_STREAK] ?: true,
            showHomeSehriIftar = prefs[Keys.SHOW_HOME_SEHRI_IFTAR] ?: true,
            showHomeQuickTools = prefs[Keys.SHOW_HOME_QUICK_TOOLS] ?: true,
            dynamicWaqtAtmosphere = prefs[Keys.DYNAMIC_WAQT_ATMOSPHERE] ?: true,
            pinnedAmalIds = parseStringSet(prefs[Keys.PINNED_AMAL_IDS_JSON]),
            hiddenAmalIds = parseStringSet(prefs[Keys.HIDDEN_AMAL_IDS_JSON]),
            language = uiLang,
            shajraLanguage = shajraLang,
            quranLanguage = quranLang,
            tafsirLanguage = tafsirLang,
            wazifaLanguage = wazifaLang,
            libraryLanguage = libraryLang,
            autoTranslateBooksToAppLang = autoTranslateBooks,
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
            lastIshaResetStamp = prefs[Keys.LAST_ISHA_RESET_STAMP] ?: "",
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
            freeTasbihDhikrIndex = (prefs[Keys.FREE_TASBIH_DHIKR_INDEX] ?: 0).coerceAtLeast(0),
            prayerCityId = prefs[Keys.PRAYER_CITY_ID] ?: "dhaka",
            gpsLatitude = prefs[Keys.GPS_LAT_STR]?.toDoubleOrNull(),
            gpsLongitude = prefs[Keys.GPS_LNG_STR]?.toDoubleOrNull(),
            gpsLocationLabel = prefs[Keys.GPS_LOCATION_LABEL] ?: "",
            dailyAmalHistory = parseStringIntMap(prefs[Keys.DAILY_AMAL_HISTORY_JSON]),
            ruhaniBookmarks = parseStringSet(prefs[Keys.RUHANI_BOOKMARKS_JSON]),
            ruhaniNotes = parseStringStringMap(prefs[Keys.RUHANI_NOTES_JSON]),
            studyNotes = parseStringStringMap(prefs[Keys.STUDY_NOTES_JSON]),
            ruhaniBookLastRead = parseStringStringMap(prefs[Keys.RUHANI_BOOK_LAST_READ_JSON]),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            lastOnboardingVersion = prefs[Keys.LAST_ONBOARDING_VERSION] ?: 0,
            lastCoachTourVersion = prefs[Keys.LAST_COACH_TOUR_VERSION] ?: 0,
            lastSeenWhatsNewVersionCode = prefs[Keys.LAST_SEEN_WHATS_NEW_VERSION_CODE] ?: 0,
            elderFriendlyMode = prefs[Keys.ELDER_FRIENDLY_MODE] ?: false,
            volumeButtonTasbih = false,
            safarModeEnabled = prefs[Keys.SAFAR_MODE_ENABLED] ?: false,
            chillaItems = parseChillaItems(prefs[Keys.CHILLA_ITEMS_JSON]),
            personalDuas = parsePersonalDuas(prefs[Keys.PERSONAL_DUAS_JSON]),
            qazaCounts = parseQazaCounts(prefs[Keys.QAZA_COUNTS_JSON]),
            khatamGoalDays = (prefs[Keys.KHATAM_GOAL_DAYS] ?: 30).coerceIn(7, 365),
            selectedQariId = prefs[Keys.SELECTED_QARI_ID] ?: "ar.alafasy",
            quizBestScore = prefs[Keys.QUIZ_BEST_SCORE] ?: 0,
            quizTotalAnswered = prefs[Keys.QUIZ_TOTAL_ANSWERED] ?: 0,
            quizTotalCorrect = prefs[Keys.QUIZ_TOTAL_CORRECT] ?: 0,
            quizCompletedDate = prefs[Keys.QUIZ_COMPLETED_DATE] ?: "",
            quizCompletedScore = prefs[Keys.QUIZ_COMPLETED_SCORE] ?: 0,
            quizCompletedTotal = prefs[Keys.QUIZ_COMPLETED_TOTAL] ?: 0,
            termsConsentAccepted = prefs[Keys.TERMS_CONSENT_ACCEPTED] ?: false,
            jummahChecklistDone = parseStringSet(prefs[Keys.JUMMAH_CHECKLIST_JSON]),
            hijriDayOffset = (prefs[Keys.HIJRI_DAY_OFFSET] ?: 0).coerceIn(-2, 2),
            hijriNewDayAtMaghrib = prefs[Keys.HIJRI_NEW_DAY_AT_MAGHRIB] ?: true,
            autoBangladeshMoonSync = prefs[Keys.AUTO_BD_MOON_SYNC] ?: true,
            amalSwipeAutoReset = prefs[Keys.AMAL_SWIPE_AUTO_RESET] ?: true,
            amalCompletionAlertEnabled = prefs[Keys.AMAL_COMPLETION_ALERT] ?: true,
            socialMediaHandle = prefs[Keys.SOCIAL_MEDIA_HANDLE] ?: "",
            hijriAmalReminderEnabled = prefs[Keys.HIJRI_AMAL_REMINDER_ENABLED] ?: true,
            lastShownHijriPopupStamp = prefs[Keys.LAST_SHOWN_HIJRI_POPUP_STAMP] ?: "",
            lastCloudSyncAtMs = (prefs[Keys.LAST_CLOUD_SYNC_MS] ?: 0L).coerceAtLeast(0L),
            userDisplayName = prefs[Keys.USER_DISPLAY_NAME] ?: "",
            userAvatarPath = prefs[Keys.USER_AVATAR_PATH] ?: "",
            userGenderMode = UserGenderMode.fromKey(prefs[Keys.USER_GENDER_MODE]),
            userPhoneNumber = prefs[Keys.USER_PHONE_NUMBER] ?: "",
            userEmail = prefs[Keys.USER_EMAIL] ?: "",
            userBirthDate = prefs[Keys.USER_BIRTH_DATE] ?: "",
            userCity = prefs[Keys.USER_CITY] ?: "",
            userProfession = prefs[Keys.USER_PROFESSION] ?: "",
            userBio = prefs[Keys.USER_BIO] ?: "",
            postPrayerZikrReminderEnabled = prefs[Keys.POST_PRAYER_ZIKR_REMINDER_ENABLED] ?: true,
            tahajjudReminderEnabled = prefs[Keys.TAHAJJUD_REMINDER_ENABLED] ?: false,
            makruhAlertEnabled = prefs[Keys.MAKRUH_ALERT_ENABLED] ?: false,
            nightSurahsReminderEnabled = prefs[Keys.NIGHT_SURAHS_REMINDER_ENABLED] ?: true,
            earlySleepReminderEnabled = prefs[Keys.EARLY_SLEEP_REMINDER_ENABLED] ?: false,
            naykAamalReminderEnabled = prefs[Keys.NAYK_AAMAL_REMINDER_ENABLED] ?: true,
            naykAamalReminderHour = (prefs[Keys.NAYK_AAMAL_REMINDER_HOUR] ?: 21).coerceIn(0, 23),
            naykAamalReminderMinute = (prefs[Keys.NAYK_AAMAL_REMINDER_MIN] ?: 0).coerceIn(0, 59),
            naykAamalUseIshaOffset = prefs[Keys.NAYK_AAMAL_USE_ISHA_OFFSET] ?: true,
            lastCheckInPromptDate = prefs[Keys.LAST_CHECK_IN_PROMPT_DATE] ?: "",
            missedReasonHistoryJson = prefs[Keys.MISSED_REASON_HISTORY_JSON] ?: "[]",
            sistersPrivateLogJson = prefs[Keys.SISTERS_PRIVATE_LOG_JSON] ?: "{}",
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            aiCloudEnabled = prefs[Keys.AI_CLOUD_ENABLED] ?: true,
            aiIncludeProfileMemory = prefs[Keys.AI_INCLUDE_PROFILE_MEMORY] ?: true,
            aiAllowHistoryContext = prefs[Keys.AI_ALLOW_HISTORY_CONTEXT] ?: true,
            aiStrictSourceLock = prefs[Keys.AI_STRICT_SOURCE_LOCK] ?: false,
            lastContentUpdateCheckMs = (prefs[Keys.LAST_CONTENT_UPDATE_CHECK_MS] ?: 0L).coerceAtLeast(0L),
            namazSunnahTrackingEnabled = prefs[Keys.NAMAZ_SUNNAH_TRACKING_ENABLED] ?: true,
            naflDailyGoalRakats = (prefs[Keys.NAFL_DAILY_GOAL_RAKATS] ?: 4).coerceIn(0, 40),
            namazReportDefaultView = prefs[Keys.NAMAZ_REPORT_DEFAULT_VIEW]?.takeIf { it in setOf("daily", "weekly", "monthly") } ?: "daily",
            hadithTranslationLang = prefs[Keys.HADITH_TRANSLATION_LANG]?.takeIf { it in setOf("bn", "ur", "en") } ?: "bn",
            hadithArabicFontSizeSp = (prefs[Keys.HADITH_ARABIC_FONT_SIZE] ?: 24f).coerceIn(18f, 40f),
            quranArabicFontSizeSp = (prefs[Keys.QURAN_ARABIC_FONT_SIZE] ?: 20f).coerceIn(16f, 34f),
            quranPinchZoomEnabled = prefs[Keys.QURAN_PINCH_ZOOM_ENABLED] ?: false,
            hadithTranslationFontSizeSp = (prefs[Keys.HADITH_TRANSLATION_FONT_SIZE] ?: 15f).coerceIn(12f, 24f),
            hadithShowBothTranslations = prefs[Keys.HADITH_SHOW_BOTH_TRANSLATIONS] ?: false,
            azanSoundMode = AzanSoundMode.fromKey(prefs[Keys.AZAN_SOUND_MODE]),
            waqtEndWarningEnabled = prefs[Keys.WAQT_END_WARNING_ENABLED] ?: true,
            preSunriseAlertEnabled = prefs[Keys.PRE_SUNRISE_ALERT_ENABLED] ?: true,
            ishraqAlertEnabled = prefs[Keys.ISHRAQ_ALERT_ENABLED] ?: true,
            ramadanFastsDone = prefs[Keys.RAMADAN_FASTS_DONE]
                ?.mapNotNull { it.toIntOrNull() }
                ?.filter { it in 1..30 }
                ?.toSet()
                ?: emptySet(),
            ramadanTaraweehCount = (prefs[Keys.RAMADAN_TARAWEEH_COUNT] ?: 0).coerceIn(0, 30),
            ramadanQuranJuzDone = prefs[Keys.RAMADAN_QURAN_JUZ_DONE]
                ?.mapNotNull { it.toIntOrNull() }
                ?.filter { it in 1..30 }
                ?.toSet()
                ?: emptySet(),
            dismissedAdminNoticeId = prefs[Keys.DISMISSED_ADMIN_NOTICE_ID] ?: ""
        )
    }

    suspend fun currentSettings(): AppSettings = settingsFlow.first()

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.key
            if (mode == AppThemeMode.LIGHT && prefs[Keys.EYE_COMFORT_MODE] == EyeComfortMode.OLED_GLASS.key) {
                prefs[Keys.EYE_COMFORT_MODE] = EyeComfortMode.OFF.key
            }
        }
    }

    suspend fun updateEyeComfortMode(mode: EyeComfortMode) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.EYE_COMFORT_MODE] = mode.key
            if (mode == EyeComfortMode.OLED_GLASS) {
                prefs[Keys.THEME_MODE] = AppThemeMode.DARK.key
            }
        }
    }

    suspend fun updateThemeAndEyeComfort(themeMode: AppThemeMode, eyeComfortMode: EyeComfortMode) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.key
            prefs[Keys.EYE_COMFORT_MODE] = eyeComfortMode.key
        }
    }

    suspend fun updateAutoNightThemeEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.AUTO_NIGHT_THEME_ENABLED] = enabled }
    }

    suspend fun updateAccentPalette(palette: AppAccentPalette) {
        context.shajrahDataStore.edit { it[Keys.ACCENT_PALETTE] = palette.key }
    }

    suspend fun updateHomeWaqtCardStyle(style: HomeWaqtCardStyle) {
        context.shajrahDataStore.edit { it[Keys.HOME_WAQT_CARD_STYLE] = style.key }
    }

    suspend fun updateShowHomeStreak(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.SHOW_HOME_STREAK] = enabled }
    }

    suspend fun updateShowHomeSehriIftar(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.SHOW_HOME_SEHRI_IFTAR] = enabled }
    }

    suspend fun updateShowHomeQuickTools(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.SHOW_HOME_QUICK_TOOLS] = enabled }
    }

    suspend fun updateDynamicWaqtAtmosphere(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.DYNAMIC_WAQT_ATMOSPHERE] = enabled }
    }

    suspend fun togglePinnedAmal(amalId: String) {
        context.shajrahDataStore.edit { prefs ->
            val set = parseStringSet(prefs[Keys.PINNED_AMAL_IDS_JSON]).toMutableSet()
            if (amalId in set) set.remove(amalId) else set.add(amalId)
            prefs[Keys.PINNED_AMAL_IDS_JSON] = serializeStringSet(set)
        }
    }

    suspend fun hideAmal(amalId: String) {
        context.shajrahDataStore.edit { prefs ->
            val hidden = parseStringSet(prefs[Keys.HIDDEN_AMAL_IDS_JSON]).toMutableSet()
            hidden.add(amalId)
            prefs[Keys.HIDDEN_AMAL_IDS_JSON] = serializeStringSet(hidden)

            // Also remove from pinned so it doesn't linger at the top
            val pinned = parseStringSet(prefs[Keys.PINNED_AMAL_IDS_JSON]).toMutableSet()
            if (pinned.remove(amalId)) {
                prefs[Keys.PINNED_AMAL_IDS_JSON] = serializeStringSet(pinned)
            }
        }
    }

    suspend fun restoreHiddenAmals(amalIds: Set<String>) {
        if (amalIds.isEmpty()) return
        context.shajrahDataStore.edit { prefs ->
            val hidden = parseStringSet(prefs[Keys.HIDDEN_AMAL_IDS_JSON]).toMutableSet()
            hidden.removeAll(amalIds)
            prefs[Keys.HIDDEN_AMAL_IDS_JSON] = serializeStringSet(hidden)
        }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        // Keep Quran, Tafsir, Wazifa, and Shajrah languages independent of UI language
        context.shajrahDataStore.edit {
            it[Keys.LANGUAGE] = language.code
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

    suspend fun updateLibraryLanguage(language: AppLanguage) {
        context.shajrahDataStore.edit { it[Keys.LIBRARY_LANGUAGE] = language.code }
    }

    suspend fun updateAutoTranslateBooksToAppLang(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.AUTO_TRANSLATE_BOOKS_TO_APP_LANG] = enabled }
    }

    suspend fun syncAllLanguages(language: AppLanguage) {
        context.shajrahDataStore.edit {
            it[Keys.LANGUAGE] = language.code
            it[Keys.SHAJRA_LANGUAGE] = language.code
            it[Keys.QURAN_LANGUAGE] = language.code
            it[Keys.TAFSIR_LANGUAGE] = language.code
            it[Keys.WAZIFA_LANGUAGE] = language.code
            it[Keys.LIBRARY_LANGUAGE] = language.code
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
            it[Keys.QURAN_ARABIC_FONT_SIZE] = 20f
            it[Keys.QURAN_PINCH_ZOOM_ENABLED] = false
            it[Keys.BODY_FONT_SIZE] = 15.5f
            it[Keys.ARABIC_LINE_HEIGHT] = 1.75f
            it[Keys.CARD_DENSITY] = CardDensity.STANDARD.key
            it[Keys.CARD_SIZE_SCALE] = 1.0f
            it[Keys.TEXT_BOX_SIZE_SCALE] = 1.0f
            it[Keys.HADITH_ARABIC_FONT_SIZE] = 24f
            it[Keys.HADITH_TRANSLATION_FONT_SIZE] = 14f
        }
    }

    suspend fun resetAppearanceDefaults() {
        context.shajrahDataStore.edit { prefs ->
            val gender = UserGenderMode.fromKey(prefs[Keys.USER_GENDER_MODE])
            prefs[Keys.THEME_MODE] = AppThemeMode.LIGHT.key
            prefs[Keys.EYE_COMFORT_MODE] = EyeComfortMode.OFF.key
            prefs[Keys.ACCENT_PALETTE] = if (gender == UserGenderMode.FEMALE) {
                AppAccentPalette.ROSE.key
            } else {
                AppAccentPalette.SAPPHIRE.key
            }
            prefs[Keys.HOME_WAQT_CARD_STYLE] = HomeWaqtCardStyle.GRID.key
            prefs[Keys.DYNAMIC_WAQT_ATMOSPHERE] = true
            prefs[Keys.SHOW_HOME_STREAK] = true
            prefs[Keys.SHOW_HOME_SEHRI_IFTAR] = true
            prefs[Keys.SHOW_HOME_QUICK_TOOLS] = true
            prefs[Keys.LIQUID_GLASS_BLUR] = true
            prefs[Keys.BACKGROUND_ANIMATION] = true
            prefs[Keys.CARD_DENSITY] = CardDensity.STANDARD.key
        }
    }

    suspend fun resetReminderDefaults() {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.HAPTIC_ENABLED] = true
            prefs[Keys.AMAL_COMPLETION_ALERT] = true
            prefs[Keys.AMAL_SWIPE_AUTO_RESET] = false
            prefs[Keys.DAILY_RESET_MODE] = DailyResetMode.MIDNIGHT.key
            prefs[Keys.AZAN_SOUND_MODE] = AzanSoundMode.FULL_AZAN.key
            prefs[Keys.POST_PRAYER_ZIKR_REMINDER_ENABLED] = false
            prefs[Keys.TAHAJJUD_REMINDER_ENABLED] = false
            prefs[Keys.MAKRUH_ALERT_ENABLED] = false
            prefs[Keys.NIGHT_SURAHS_REMINDER_ENABLED] = false
            prefs[Keys.EARLY_SLEEP_REMINDER_ENABLED] = false
            prefs[Keys.HIJRI_AMAL_REMINDER_ENABLED] = true
            prefs[Keys.WAQT_END_WARNING_ENABLED] = false
            prefs[Keys.PRE_SUNRISE_ALERT_ENABLED] = false
            prefs[Keys.ISHRAQ_ALERT_ENABLED] = false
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

    data class FontImportResult(
        val font: UploadedFont,
        val alreadyExisted: Boolean
    )

    private fun computeSha256Hex(file: File): String? = runCatching {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(8192)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }.getOrNull()

    suspend fun importUploadedFontForSlot(slot: FontSlot, uri: Uri): Result<UploadedFont> =
        importUploadedFontForSlotWithStatus(slot, uri).map { it.font }

    suspend fun importUploadedFontForSlotWithStatus(slot: FontSlot, uri: Uri): Result<FontImportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = resolveFileName(uri) ?: "${slot.key}_font_${System.currentTimeMillis()}.ttf"
            val ext = displayName.substringAfterLast('.', "ttf").lowercase().takeIf { it in setOf("ttf", "otf") } ?: "ttf"
            val dir = File(context.filesDir, "custom_fonts").apply { mkdirs() }
            val tempFile = File(dir, "tmp_${UUID.randomUUID().toString().take(8)}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Unable to read selected font")

            val tf = android.graphics.Typeface.createFromFile(tempFile)
            if (tf == null) {
                tempFile.delete()
                error("Unsupported font format")
            }

            val cleanName = displayName.substringBeforeLast('.').trim().ifBlank { "Custom Font" }
            val newHash = computeSha256Hex(tempFile)
            val newSize = tempFile.length()

            val existingList = currentSettings().uploadedFonts
            val duplicate = existingList.firstOrNull { existing ->
                if (existing.slot != slot) return@firstOrNull false
                val existingFile = File(existing.path)
                val sameName = existing.name.trim().equals(cleanName, ignoreCase = true)
                val sameHash = newHash != null && existingFile.exists() &&
                    existingFile.length() == newSize && computeSha256Hex(existingFile) == newHash
                sameHash || (sameName && existingFile.exists())
            }

            if (duplicate != null) {
                tempFile.delete()
                selectFont(slot, "$UPLOADED_PREFIX${duplicate.id}")
                return@runCatching FontImportResult(font = duplicate, alreadyExisted = true)
            }

            val fontId = "f_${slot.key}_${UUID.randomUUID().toString().take(8)}"
            val destFile = File(dir, "$fontId.$ext")
            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }

            val entry = UploadedFont(
                id = fontId,
                name = cleanName,
                path = destFile.absolutePath,
                slot = slot
            )
            val updated = existingList + entry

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
            FontImportResult(font = entry, alreadyExisted = false)
        }
    }

    suspend fun deleteUploadedFont(fontId: String) = withContext(Dispatchers.IO) {
        val current = currentSettings()
        val target = current.uploadedFonts.firstOrNull { it.id == fontId }
        if (target != null) {
            runCatching { File(target.path).delete() }
                .onFailure { err -> Log.w("SettingsStore", "Failed to delete uploaded font ${target.path}", err) }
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

    suspend fun updateLastIshaResetStamp(stamp: String) {
        context.shajrahDataStore.edit { it[Keys.LAST_ISHA_RESET_STAMP] = stamp }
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
            it[Keys.QURAN_LANGUAGE] = settings.quranLanguage.code
            it[Keys.TAFSIR_LANGUAGE] = settings.tafsirLanguage.code
            it[Keys.WAZIFA_LANGUAGE] = settings.wazifaLanguage.code
            it[Keys.LIBRARY_LANGUAGE] = settings.libraryLanguage.code
            it[Keys.AUTO_TRANSLATE_BOOKS_TO_APP_LANG] = settings.autoTranslateBooksToAppLang
            it[Keys.ACCENT_PALETTE] = settings.accentPalette.key
            it[Keys.HOME_WAQT_CARD_STYLE] = settings.homeWaqtCardStyle.key
            it[Keys.SHOW_HOME_STREAK] = settings.showHomeStreak
            it[Keys.SHOW_HOME_SEHRI_IFTAR] = settings.showHomeSehriIftar
            it[Keys.SHOW_HOME_QUICK_TOOLS] = settings.showHomeQuickTools
            it[Keys.DYNAMIC_WAQT_ATMOSPHERE] = settings.dynamicWaqtAtmosphere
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
            it[Keys.SOCIAL_MEDIA_HANDLE] = settings.socialMediaHandle.trim().take(48)
            it[Keys.HIJRI_AMAL_REMINDER_ENABLED] = settings.hijriAmalReminderEnabled
            it[Keys.POST_PRAYER_ZIKR_REMINDER_ENABLED] = settings.postPrayerZikrReminderEnabled
            it[Keys.TAHAJJUD_REMINDER_ENABLED] = settings.tahajjudReminderEnabled
            it[Keys.MAKRUH_ALERT_ENABLED] = settings.makruhAlertEnabled
            it[Keys.NIGHT_SURAHS_REMINDER_ENABLED] = settings.nightSurahsReminderEnabled
            it[Keys.EARLY_SLEEP_REMINDER_ENABLED] = settings.earlySleepReminderEnabled
            it[Keys.APP_LOCK_ENABLED] = settings.appLockEnabled
            it[Keys.AI_CLOUD_ENABLED] = settings.aiCloudEnabled
            it[Keys.AI_INCLUDE_PROFILE_MEMORY] = settings.aiIncludeProfileMemory
            it[Keys.AI_ALLOW_HISTORY_CONTEXT] = settings.aiAllowHistoryContext
            it[Keys.AI_STRICT_SOURCE_LOCK] = settings.aiStrictSourceLock
            it[Keys.NAMAZ_SUNNAH_TRACKING_ENABLED] = settings.namazSunnahTrackingEnabled
            it[Keys.NAFL_DAILY_GOAL_RAKATS] = settings.naflDailyGoalRakats.coerceIn(0, 40)
            it[Keys.NAMAZ_REPORT_DEFAULT_VIEW] = settings.namazReportDefaultView.takeIf { v -> v in setOf("daily", "weekly", "monthly") } ?: "daily"
            it[Keys.HADITH_TRANSLATION_LANG] = settings.hadithTranslationLang.takeIf { l -> l in setOf("bn", "ur", "en") } ?: "bn"
            it[Keys.HADITH_ARABIC_FONT_SIZE] = settings.hadithArabicFontSizeSp.coerceIn(18f, 40f)
            it[Keys.QURAN_ARABIC_FONT_SIZE] = settings.quranArabicFontSizeSp.coerceIn(16f, 34f)
            it[Keys.QURAN_PINCH_ZOOM_ENABLED] = settings.quranPinchZoomEnabled
            it[Keys.HADITH_TRANSLATION_FONT_SIZE] = settings.hadithTranslationFontSizeSp.coerceIn(12f, 24f)
            it[Keys.HADITH_SHOW_BOTH_TRANSLATIONS] = settings.hadithShowBothTranslations
            it[Keys.AZAN_SOUND_MODE] = settings.azanSoundMode.key
            it[Keys.WAQT_END_WARNING_ENABLED] = settings.waqtEndWarningEnabled
            it[Keys.PRE_SUNRISE_ALERT_ENABLED] = settings.preSunriseAlertEnabled
            it[Keys.ISHRAQ_ALERT_ENABLED] = settings.ishraqAlertEnabled
            it[Keys.RAMADAN_FASTS_DONE] = settings.ramadanFastsDone.filter { d -> d in 1..30 }.map { d -> d.toString() }.toSet()
            it[Keys.RAMADAN_TARAWEEH_COUNT] = settings.ramadanTaraweehCount.coerceIn(0, 30)
            it[Keys.RAMADAN_QURAN_JUZ_DONE] = settings.ramadanQuranJuzDone.filter { j -> j in 1..30 }.map { j -> j.toString() }.toSet()
            it[Keys.DISMISSED_ADMIN_NOTICE_ID] = settings.dismissedAdminNoticeId
            if (settings.lastShownHijriPopupStamp.isNotBlank()) {
                it[Keys.LAST_SHOWN_HIJRI_POPUP_STAMP] = settings.lastShownHijriPopupStamp
            }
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

    suspend fun updatePrayerCity(cityId: String) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.PRAYER_CITY_ID] = cityId
            prefs.remove(Keys.GPS_LAT_STR)
            prefs.remove(Keys.GPS_LNG_STR)
            prefs[Keys.GPS_LOCATION_LABEL] = ""
        }
    }

    suspend fun updateGpsLocation(lat: Double, lng: Double, label: String) {
        val resolved = com.example.util.LocationHierarchy
            .findNearestHierarchy(lat, lng, label.ifBlank { null })
        val resolvedLabel = label.trim().ifBlank {
            "${resolved.district.label(AppLanguage.BANGLA)} - ${resolved.thana.label(AppLanguage.BANGLA)} (GPS)"
        }
        updateResolvedLocation(resolved.district.id, lat, lng, resolvedLabel)
    }

    suspend fun updateResolvedLocation(cityId: String, lat: Double, lng: Double, label: String) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.PRAYER_CITY_ID] = cityId
            prefs[Keys.GPS_LAT_STR] = lat.toString()
            prefs[Keys.GPS_LNG_STR] = lng.toString()
            prefs[Keys.GPS_LOCATION_LABEL] = label
        }
    }

    suspend fun recordDailyAmalCompleted(dateKey: String, completedCount: Int) {
        context.shajrahDataStore.edit { prefs ->
            val current = parseStringIntMap(prefs[Keys.DAILY_AMAL_HISTORY_JSON]).toMutableMap()
            current[dateKey] = completedCount.coerceAtLeast(0)
            // Keep latest 90 days only to keep preferences tiny
            val trimmed = current.entries
                .sortedByDescending { it.key }
                .take(90)
                .associate { it.key to it.value }
            prefs[Keys.DAILY_AMAL_HISTORY_JSON] = serializeStringIntMap(trimmed)
        }
    }

    suspend fun toggleRuhaniBookmark(itemId: String): Boolean {
        var added = false
        context.shajrahDataStore.edit { prefs ->
            val set = parseStringSet(prefs[Keys.RUHANI_BOOKMARKS_JSON]).toMutableSet()
            added = if (itemId in set) {
                set.remove(itemId)
                false
            } else {
                set.add(itemId)
                true
            }
            prefs[Keys.RUHANI_BOOKMARKS_JSON] = serializeStringSet(set)
        }
        return added
    }

    suspend fun saveRuhaniNote(itemId: String, note: String) {
        context.shajrahDataStore.edit { prefs ->
            val map = parseStringStringMap(prefs[Keys.RUHANI_NOTES_JSON]).toMutableMap()
            val cleaned = note.trim()
            if (cleaned.isEmpty()) map.remove(itemId) else map[itemId] = cleaned
            prefs[Keys.RUHANI_NOTES_JSON] = serializeStringStringMap(map)
        }
    }

    suspend fun saveStudyNote(noteKey: String, note: String) {
        if (noteKey.isBlank()) return
        context.shajrahDataStore.edit { prefs ->
            val map = parseStringStringMap(prefs[Keys.STUDY_NOTES_JSON]).toMutableMap()
            val cleaned = note.trim()
            if (cleaned.isEmpty()) map.remove(noteKey) else map[noteKey] = cleaned
            prefs[Keys.STUDY_NOTES_JSON] = serializeStringStringMap(map)
        }
    }

    suspend fun updateRuhaniBookLastRead(collectionId: String, itemId: String) {
        if (collectionId.isBlank() || itemId.isBlank()) return
        context.shajrahDataStore.edit { prefs ->
            val map = parseStringStringMap(prefs[Keys.RUHANI_BOOK_LAST_READ_JSON]).toMutableMap()
            map[collectionId] = itemId
            prefs[Keys.RUHANI_BOOK_LAST_READ_JSON] = serializeStringStringMap(map)
        }
    }

    suspend fun updateLastCloudSyncMs(timestampMs: Long) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.LAST_CLOUD_SYNC_MS] = timestampMs.coerceAtLeast(0L)
        }
    }

    suspend fun applyRestoredExtendedState(
        ruhaniBookmarks: Set<String>?,
        ruhaniNotes: Map<String, String>?,
        studyNotes: Map<String, String>? = null,
        ruhaniBookLastRead: Map<String, String>?,
        dailyAmalHistory: Map<String, Int>?,
        jummahChecklistDone: Set<String>?,
        qazaCounts: QazaNamazCounts?,
        chillaItems: List<ChillaTrackerItem>?,
        personalDuas: List<PersonalDuaItem>?
    ) {
        context.shajrahDataStore.edit { prefs ->
            ruhaniBookmarks?.let { prefs[Keys.RUHANI_BOOKMARKS_JSON] = serializeStringSet(it) }
            ruhaniNotes?.let { prefs[Keys.RUHANI_NOTES_JSON] = serializeStringStringMap(it) }
            studyNotes?.let { prefs[Keys.STUDY_NOTES_JSON] = serializeStringStringMap(it) }
            ruhaniBookLastRead?.let { prefs[Keys.RUHANI_BOOK_LAST_READ_JSON] = serializeStringStringMap(it) }
            dailyAmalHistory?.let { prefs[Keys.DAILY_AMAL_HISTORY_JSON] = serializeStringIntMap(it) }
            jummahChecklistDone?.let { prefs[Keys.JUMMAH_CHECKLIST_JSON] = serializeStringSet(it) }
            qazaCounts?.let { counts ->
                prefs[Keys.QAZA_COUNTS_JSON] = JSONObject().apply {
                    put("fajr", counts.fajr.coerceAtLeast(0))
                    put("zuhr", counts.zuhr.coerceAtLeast(0))
                    put("asr", counts.asr.coerceAtLeast(0))
                    put("maghrib", counts.maghrib.coerceAtLeast(0))
                    put("isha", counts.isha.coerceAtLeast(0))
                    put("witr", counts.witr.coerceAtLeast(0))
                }.toString()
            }
            chillaItems?.let { prefs[Keys.CHILLA_ITEMS_JSON] = serializeChillaItems(it) }
            personalDuas?.let { prefs[Keys.PERSONAL_DUAS_JSON] = serializePersonalDuas(it) }
        }
    }

    suspend fun applyReadingPreset(presetKey: String) {
        context.shajrahDataStore.edit {
            when (presetKey) {
                "compact" -> {
                    it[Keys.ARABIC_FONT_SIZE] = 22f
                    it[Keys.BODY_FONT_SIZE] = 14f
                    it[Keys.ARABIC_LINE_HEIGHT] = 1.6f
                    it[Keys.CARD_DENSITY] = CardDensity.COMPACT.key
                    it[Keys.CARD_SIZE_SCALE] = 0.94f
                    it[Keys.TEXT_BOX_SIZE_SCALE] = 0.94f
                }
                "comfortable" -> {
                    it[Keys.ARABIC_FONT_SIZE] = 32f
                    it[Keys.BODY_FONT_SIZE] = 18f
                    it[Keys.ARABIC_LINE_HEIGHT] = 1.95f
                    it[Keys.CARD_DENSITY] = CardDensity.COMFORTABLE.key
                    it[Keys.CARD_SIZE_SCALE] = 1.06f
                    it[Keys.TEXT_BOX_SIZE_SCALE] = 1.08f
                }
                "night_calm" -> {
                    it[Keys.THEME_MODE] = AppThemeMode.DARK.key
                    it[Keys.EYE_COMFORT_MODE] = EyeComfortMode.WARM_SEPIA.key
                    it[Keys.ARABIC_FONT_SIZE] = 28f
                    it[Keys.BODY_FONT_SIZE] = 16.5f
                    it[Keys.ARABIC_LINE_HEIGHT] = 1.90f
                    it[Keys.CARD_DENSITY] = CardDensity.COMFORTABLE.key
                    it[Keys.BACKGROUND_ANIMATION] = false
                }
                else -> {
                    it[Keys.ARABIC_FONT_SIZE] = 26f
                    it[Keys.BODY_FONT_SIZE] = 15.5f
                    it[Keys.ARABIC_LINE_HEIGHT] = 1.75f
                    it[Keys.CARD_DENSITY] = CardDensity.STANDARD.key
                    it[Keys.CARD_SIZE_SCALE] = 1.0f
                    it[Keys.TEXT_BOX_SIZE_SCALE] = 1.0f
                    it[Keys.EYE_COMFORT_MODE] = EyeComfortMode.OFF.key
                }
            }
        }
    }

    suspend fun completeOnboarding() {
        context.shajrahDataStore.edit {
            it[Keys.ONBOARDING_COMPLETED] = true
            it[Keys.LAST_ONBOARDING_VERSION] = com.example.data.model.AppSettings.CURRENT_ONBOARDING_VERSION
            it[Keys.LAST_SEEN_WHATS_NEW_VERSION_CODE] = com.example.BuildConfig.VERSION_CODE
        }
    }

    suspend fun acceptTermsConsent() {
        context.shajrahDataStore.edit {
            it[Keys.TERMS_CONSENT_ACCEPTED] = true
        }
    }

    suspend fun completeCoachTour() {
        context.shajrahDataStore.edit {
            it[Keys.LAST_COACH_TOUR_VERSION] = com.example.data.model.AppSettings.CURRENT_COACH_TOUR_VERSION
        }
    }

    suspend fun markWhatsNewSeen(versionCode: Int) {
        context.shajrahDataStore.edit {
            it[Keys.LAST_SEEN_WHATS_NEW_VERSION_CODE] = versionCode
        }
    }

    suspend fun updateUserProfile(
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
        context.shajrahDataStore.edit { prefs ->
            displayName?.let { prefs[Keys.USER_DISPLAY_NAME] = it.trim().take(48) }
            avatarPath?.let { prefs[Keys.USER_AVATAR_PATH] = it.trim() }
            genderMode?.let { nextMode ->
                val previous = UserGenderMode.fromKey(prefs[Keys.USER_GENDER_MODE])
                val currentPalette = AppAccentPalette.fromKey(prefs[Keys.ACCENT_PALETTE])
                prefs[Keys.USER_GENDER_MODE] = nextMode.key
                if (nextMode == UserGenderMode.FEMALE && previous != UserGenderMode.FEMALE) {
                    prefs[Keys.ACCENT_PALETTE] = AppAccentPalette.ROSE.key
                } else if (nextMode == UserGenderMode.MALE && (previous != UserGenderMode.MALE || currentPalette == AppAccentPalette.ROSE)) {
                    prefs[Keys.ACCENT_PALETTE] = AppAccentPalette.SAPPHIRE.key
                }
            }
            phoneNumber?.let { prefs[Keys.USER_PHONE_NUMBER] = it.trim().take(24) }
            email?.let { prefs[Keys.USER_EMAIL] = it.trim().take(80) }
            birthDate?.let { prefs[Keys.USER_BIRTH_DATE] = it.trim().take(20) }
            city?.let { prefs[Keys.USER_CITY] = it.trim().take(64) }
            profession?.let { prefs[Keys.USER_PROFESSION] = it.trim().take(48) }
            bio?.let { prefs[Keys.USER_BIO] = it.trim().take(160) }
        }
    }

    suspend fun setPostPrayerZikrReminderEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.POST_PRAYER_ZIKR_REMINDER_ENABLED] = enabled }
    }

    suspend fun setTahajjudReminderEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.TAHAJJUD_REMINDER_ENABLED] = enabled }
    }

    suspend fun setMakruhAlertEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.MAKRUH_ALERT_ENABLED] = enabled }
    }

    suspend fun setNightSurahsReminderEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.NIGHT_SURAHS_REMINDER_ENABLED] = enabled }
    }

    suspend fun setEarlySleepReminderEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.EARLY_SLEEP_REMINDER_ENABLED] = enabled }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.APP_LOCK_ENABLED] = enabled }
    }

    suspend fun setAiCloudEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.AI_CLOUD_ENABLED] = enabled }
    }

    suspend fun setAiIncludeProfileMemory(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.AI_INCLUDE_PROFILE_MEMORY] = enabled }
    }

    suspend fun setAiAllowHistoryContext(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.AI_ALLOW_HISTORY_CONTEXT] = enabled }
    }

    suspend fun setAiStrictSourceLock(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.AI_STRICT_SOURCE_LOCK] = enabled }
    }

    suspend fun setLastContentUpdateCheckMs(timestampMs: Long) {
        context.shajrahDataStore.edit { it[Keys.LAST_CONTENT_UPDATE_CHECK_MS] = timestampMs.coerceAtLeast(0L) }
    }

    suspend fun setNamazSunnahTrackingEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.NAMAZ_SUNNAH_TRACKING_ENABLED] = enabled }
    }

    suspend fun setNaflDailyGoalRakats(rakats: Int) {
        context.shajrahDataStore.edit { it[Keys.NAFL_DAILY_GOAL_RAKATS] = rakats.coerceIn(0, 40) }
    }

    suspend fun setNamazReportDefaultView(viewKey: String) {
        val safe = viewKey.takeIf { it in setOf("daily", "weekly", "monthly") } ?: "daily"
        context.shajrahDataStore.edit { it[Keys.NAMAZ_REPORT_DEFAULT_VIEW] = safe }
    }

    suspend fun setHadithTranslationLang(langCode: String) {
        val safe = langCode.takeIf { it in setOf("bn", "ur", "en") } ?: "bn"
        context.shajrahDataStore.edit { it[Keys.HADITH_TRANSLATION_LANG] = safe }
    }

    suspend fun setHadithArabicFontSize(sizeSp: Float) {
        context.shajrahDataStore.edit { it[Keys.HADITH_ARABIC_FONT_SIZE] = sizeSp.coerceIn(18f, 40f) }
    }

    suspend fun updateQuranArabicFontSize(sizeSp: Float) {
        context.shajrahDataStore.edit { it[Keys.QURAN_ARABIC_FONT_SIZE] = sizeSp.coerceIn(16f, 34f) }
    }

    suspend fun updateQuranPinchZoomEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.QURAN_PINCH_ZOOM_ENABLED] = enabled }
    }

    suspend fun setHadithTranslationFontSize(sizeSp: Float) {
        context.shajrahDataStore.edit { it[Keys.HADITH_TRANSLATION_FONT_SIZE] = sizeSp.coerceIn(12f, 24f) }
    }

    suspend fun setHadithShowBothTranslations(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.HADITH_SHOW_BOTH_TRANSLATIONS] = enabled }
    }

    suspend fun setAzanSoundMode(mode: AzanSoundMode) {
        context.shajrahDataStore.edit { it[Keys.AZAN_SOUND_MODE] = mode.key }
    }

    suspend fun setWaqtEndWarningEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.WAQT_END_WARNING_ENABLED] = enabled }
    }

    suspend fun setPreSunriseAlertEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.PRE_SUNRISE_ALERT_ENABLED] = enabled }
    }

    suspend fun setIshraqAlertEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.ISHRAQ_ALERT_ENABLED] = enabled }
    }

    suspend fun toggleRamadanFastDay(day: Int) {
        if (day !in 1..30) return
        context.shajrahDataStore.edit { prefs ->
            val current = prefs[Keys.RAMADAN_FASTS_DONE]?.toMutableSet() ?: mutableSetOf()
            val key = day.toString()
            if (!current.add(key)) current.remove(key)
            prefs[Keys.RAMADAN_FASTS_DONE] = current
        }
    }

    suspend fun setRamadanTaraweehCount(count: Int) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.RAMADAN_TARAWEEH_COUNT] = count.coerceIn(0, 30)
        }
    }

    suspend fun toggleRamadanQuranJuz(juz: Int) {
        if (juz !in 1..30) return
        context.shajrahDataStore.edit { prefs ->
            val current = prefs[Keys.RAMADAN_QURAN_JUZ_DONE]?.toMutableSet() ?: mutableSetOf()
            val key = juz.toString()
            if (!current.add(key)) current.remove(key)
            prefs[Keys.RAMADAN_QURAN_JUZ_DONE] = current
        }
    }

    suspend fun resetRamadanTracker() {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.RAMADAN_FASTS_DONE] = emptySet()
            prefs[Keys.RAMADAN_TARAWEEH_COUNT] = 0
            prefs[Keys.RAMADAN_QURAN_JUZ_DONE] = emptySet()
        }
    }

    suspend fun dismissAdminNotice(noticeId: String) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_ADMIN_NOTICE_ID] = noticeId.trim().take(80)
        }
    }

    suspend fun updateNaykAamalReminder(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        useIshaOffset: Boolean
    ) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.NAYK_AAMAL_REMINDER_ENABLED] = enabled
            prefs[Keys.NAYK_AAMAL_REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.NAYK_AAMAL_REMINDER_MIN] = minute.coerceIn(0, 59)
            prefs[Keys.NAYK_AAMAL_USE_ISHA_OFFSET] = useIshaOffset
        }
    }

    suspend fun markCheckInPromptDate(dateKey: String) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.LAST_CHECK_IN_PROMPT_DATE] = dateKey
        }
    }

    suspend fun recordMissedCheckIn(dateKey: String, reason: MissedReasonType, note: String) {
        context.shajrahDataStore.edit { prefs ->
            val current = MissedAmalCheckIn.parseList(prefs[Keys.MISSED_REASON_HISTORY_JSON] ?: "[]")
                .filterNot { it.dateKey == dateKey }
                .toMutableList()
            current.add(
                MissedAmalCheckIn(
                    dateKey = dateKey,
                    reason = reason,
                    note = note.trim().take(120)
                )
            )
            prefs[Keys.MISSED_REASON_HISTORY_JSON] = MissedAmalCheckIn.serializeList(current)
            prefs[Keys.LAST_CHECK_IN_PROMPT_DATE] = dateKey
            if (reason == MissedReasonType.EXCUSE) {
                val log = SistersPrivateLog.fromJson(prefs[Keys.SISTERS_PRIVATE_LOG_JSON] ?: "{}")
                val updated = log.copy(
                    pauseActive = true,
                    pauseStartDate = log.pauseStartDate.ifBlank { dateKey },
                    pausedDates = log.pausedDates + dateKey
                )
                prefs[Keys.SISTERS_PRIVATE_LOG_JSON] = updated.toJson()
            }
        }
    }

    suspend fun updateSistersPrivateLog(transform: (SistersPrivateLog) -> SistersPrivateLog) {
        context.shajrahDataStore.edit { prefs ->
            val current = SistersPrivateLog.fromJson(prefs[Keys.SISTERS_PRIVATE_LOG_JSON] ?: "{}")
            prefs[Keys.SISTERS_PRIVATE_LOG_JSON] = transform(current).toJson()
        }
    }

    suspend fun restorePrivateHistoryAndLog(missedJson: String?, sistersJson: String?) {
        context.shajrahDataStore.edit { prefs ->
            if (!missedJson.isNullOrBlank()) {
                prefs[Keys.MISSED_REASON_HISTORY_JSON] = missedJson
            }
            if (!sistersJson.isNullOrBlank()) {
                prefs[Keys.SISTERS_PRIVATE_LOG_JSON] = sistersJson
            }
        }
    }

    suspend fun setElderFriendlyMode(enabled: Boolean) {
        context.shajrahDataStore.edit {
            it[Keys.ELDER_FRIENDLY_MODE] = enabled
            if (enabled) {
                it[Keys.ARABIC_FONT_SIZE] = 34f
                it[Keys.BODY_FONT_SIZE] = 19.5f
                it[Keys.ARABIC_LINE_HEIGHT] = 2.0f
                it[Keys.CARD_DENSITY] = CardDensity.COMFORTABLE.key
                it[Keys.CARD_SIZE_SCALE] = 1.08f
                it[Keys.TEXT_BOX_SIZE_SCALE] = 1.12f
                it[Keys.BACKGROUND_ANIMATION] = false
                it[Keys.HAPTIC_ENABLED] = true
            } else {
                it[Keys.ARABIC_FONT_SIZE] = 26f
                it[Keys.BODY_FONT_SIZE] = 15.5f
                it[Keys.ARABIC_LINE_HEIGHT] = 1.75f
                it[Keys.CARD_DENSITY] = CardDensity.STANDARD.key
                it[Keys.CARD_SIZE_SCALE] = 1.0f
                it[Keys.TEXT_BOX_SIZE_SCALE] = 1.0f
            }
        }
    }

    suspend fun setVolumeButtonTasbih(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.VOLUME_BUTTON_TASBIH] = enabled }
    }

    suspend fun setSafarMode(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.SAFAR_MODE_ENABLED] = enabled }
    }

    suspend fun addChillaItem(title: String, totalDays: Int, targetCountPerDay: Int, note: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        context.shajrahDataStore.edit { prefs ->
            val list = parseChillaItems(prefs[Keys.CHILLA_ITEMS_JSON]).toMutableList()
            list.add(
                0,
                ChillaTrackerItem(
                    id = "chilla_${UUID.randomUUID().toString().take(8)}",
                    title = cleanTitle,
                    totalDays = totalDays.coerceIn(3, 120),
                    completedDates = emptySet(),
                    targetCountPerDay = targetCountPerDay.coerceAtLeast(1),
                    note = note.trim()
                )
            )
            prefs[Keys.CHILLA_ITEMS_JSON] = serializeChillaItems(list)
        }
    }

    suspend fun toggleChillaToday(chillaId: String, todayKey: String) {
        context.shajrahDataStore.edit { prefs ->
            val list = parseChillaItems(prefs[Keys.CHILLA_ITEMS_JSON]).map { item ->
                if (item.id == chillaId) {
                    val updated = item.completedDates.toMutableSet()
                    if (todayKey in updated) updated.remove(todayKey) else updated.add(todayKey)
                    item.copy(completedDates = updated)
                } else {
                    item
                }
            }
            prefs[Keys.CHILLA_ITEMS_JSON] = serializeChillaItems(list)
        }
    }

    suspend fun deleteChillaItem(chillaId: String) {
        context.shajrahDataStore.edit { prefs ->
            val list = parseChillaItems(prefs[Keys.CHILLA_ITEMS_JSON]).filterNot { it.id == chillaId }
            prefs[Keys.CHILLA_ITEMS_JSON] = serializeChillaItems(list)
        }
    }

    suspend fun updateChillaDayNote(chillaId: String, dayNumber: Int, note: String) {
        if (dayNumber <= 0) return
        val cleaned = note.trim().take(240)
        context.shajrahDataStore.edit { prefs ->
            val list = parseChillaItems(prefs[Keys.CHILLA_ITEMS_JSON]).map { item ->
                if (item.id == chillaId) {
                    val nextMap = item.dayNotes.toMutableMap()
                    if (cleaned.isEmpty()) nextMap.remove(dayNumber) else nextMap[dayNumber] = cleaned
                    item.copy(dayNotes = nextMap)
                } else {
                    item
                }
            }
            prefs[Keys.CHILLA_ITEMS_JSON] = serializeChillaItems(list)
        }
    }

    suspend fun addPersonalDua(title: String, forWhom: String, note: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        context.shajrahDataStore.edit { prefs ->
            val list = parsePersonalDuas(prefs[Keys.PERSONAL_DUAS_JSON]).toMutableList()
            list.add(
                0,
                PersonalDuaItem(
                    id = "dua_${UUID.randomUUID().toString().take(8)}",
                    title = clean,
                    forWhom = forWhom.trim(),
                    note = note.trim(),
                    prayedToday = false
                )
            )
            prefs[Keys.PERSONAL_DUAS_JSON] = serializePersonalDuas(list)
        }
    }

    suspend fun togglePersonalDuaPrayed(duaId: String) {
        context.shajrahDataStore.edit { prefs ->
            val list = parsePersonalDuas(prefs[Keys.PERSONAL_DUAS_JSON]).map {
                if (it.id == duaId) it.copy(prayedToday = !it.prayedToday) else it
            }
            prefs[Keys.PERSONAL_DUAS_JSON] = serializePersonalDuas(list)
        }
    }

    suspend fun deletePersonalDua(duaId: String) {
        context.shajrahDataStore.edit { prefs ->
            val list = parsePersonalDuas(prefs[Keys.PERSONAL_DUAS_JSON]).filterNot { it.id == duaId }
            prefs[Keys.PERSONAL_DUAS_JSON] = serializePersonalDuas(list)
        }
    }

    suspend fun updateQazaCounts(counts: QazaNamazCounts) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.QAZA_COUNTS_JSON] = JSONObject().apply {
                put("fajr", counts.fajr.coerceAtLeast(0))
                put("zuhr", counts.zuhr.coerceAtLeast(0))
                put("asr", counts.asr.coerceAtLeast(0))
                put("maghrib", counts.maghrib.coerceAtLeast(0))
                put("isha", counts.isha.coerceAtLeast(0))
                put("witr", counts.witr.coerceAtLeast(0))
            }.toString()
        }
    }

    suspend fun setKhatamGoalDays(days: Int) {
        context.shajrahDataStore.edit { it[Keys.KHATAM_GOAL_DAYS] = days.coerceIn(7, 365) }
    }

    suspend fun setSelectedQariId(qariId: String) {
        context.shajrahDataStore.edit { it[Keys.SELECTED_QARI_ID] = qariId }
    }

    suspend fun updateQuizBestScore(score: Int) {
        context.shajrahDataStore.edit { prefs ->
            val prev = prefs[Keys.QUIZ_BEST_SCORE] ?: 0
            if (score > prev) prefs[Keys.QUIZ_BEST_SCORE] = score
        }
    }

    suspend fun recordQuizAttempt(answeredDelta: Int, correctDelta: Int, roundScore: Int) {
        context.shajrahDataStore.edit { prefs ->
            val prevBest = prefs[Keys.QUIZ_BEST_SCORE] ?: 0
            if (roundScore > prevBest) prefs[Keys.QUIZ_BEST_SCORE] = roundScore
            val prevAnswered = prefs[Keys.QUIZ_TOTAL_ANSWERED] ?: 0
            val prevCorrect = prefs[Keys.QUIZ_TOTAL_CORRECT] ?: 0
            prefs[Keys.QUIZ_TOTAL_ANSWERED] = (prevAnswered + answeredDelta.coerceAtLeast(0))
            prefs[Keys.QUIZ_TOTAL_CORRECT] = (prevCorrect + correctDelta.coerceAtLeast(0))
        }
    }

    suspend fun markDailyQuizCompleted(dateKey: String, score: Int, total: Int) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.QUIZ_COMPLETED_DATE] = dateKey
            prefs[Keys.QUIZ_COMPLETED_SCORE] = score.coerceAtLeast(0)
            prefs[Keys.QUIZ_COMPLETED_TOTAL] = total.coerceAtLeast(1)
        }
    }

    suspend fun toggleJummahChecklistItem(itemId: String) {
        context.shajrahDataStore.edit { prefs ->
            val set = parseStringSet(prefs[Keys.JUMMAH_CHECKLIST_JSON]).toMutableSet()
            if (itemId in set) set.remove(itemId) else set.add(itemId)
            prefs[Keys.JUMMAH_CHECKLIST_JSON] = serializeStringSet(set)
        }
    }

    suspend fun setHijriDayOffset(offset: Int) {
        context.shajrahDataStore.edit { it[Keys.HIJRI_DAY_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setHijriNewDayAtMaghrib(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.HIJRI_NEW_DAY_AT_MAGHRIB] = enabled }
    }

    suspend fun setAutoBangladeshMoonSync(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.AUTO_BD_MOON_SYNC] = enabled }
    }

    suspend fun setAmalSwipeAutoReset(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.AMAL_SWIPE_AUTO_RESET] = enabled }
    }

    suspend fun setAmalCompletionAlertEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.AMAL_COMPLETION_ALERT] = enabled }
    }

    suspend fun updateSocialMediaHandle(handle: String) {
        val cleaned = handle.trim().take(48)
        context.shajrahDataStore.edit { it[Keys.SOCIAL_MEDIA_HANDLE] = cleaned }
    }

    suspend fun setHijriAmalReminderEnabled(enabled: Boolean) {
        context.shajrahDataStore.edit { it[Keys.HIJRI_AMAL_REMINDER_ENABLED] = enabled }
    }

    suspend fun markHijriPopupShown(stamp: String) {
        context.shajrahDataStore.edit { it[Keys.LAST_SHOWN_HIJRI_POPUP_STAMP] = stamp }
    }

    suspend fun resetOnboarding() {
        context.shajrahDataStore.edit {
            it[Keys.ONBOARDING_COMPLETED] = false
            it[Keys.LAST_ONBOARDING_VERSION] = 0
            it[Keys.LAST_COACH_TOUR_VERSION] = 0
        }
    }

    suspend fun syncAllWaqtRemindersFromMinutes(
        fajrMin: Int,
        zuhrMin: Int,
        asrMin: Int,
        maghribMin: Int,
        ishaMin: Int,
        enableAll: Boolean = true
    ) {
        context.shajrahDataStore.edit { prefs ->
            prefs[Keys.FAJR_REMINDER_ENABLED] = enableAll
            prefs[Keys.FAJR_REMINDER_HOUR] = (fajrMin / 60).coerceIn(0, 23)
            prefs[Keys.FAJR_REMINDER_MIN] = (fajrMin % 60).coerceIn(0, 59)

            prefs[Keys.ZUHR_REMINDER_ENABLED] = enableAll
            prefs[Keys.ZUHR_REMINDER_HOUR] = (zuhrMin / 60).coerceIn(0, 23)
            prefs[Keys.ZUHR_REMINDER_MIN] = (zuhrMin % 60).coerceIn(0, 59)

            prefs[Keys.ASR_REMINDER_ENABLED] = enableAll
            prefs[Keys.ASR_REMINDER_HOUR] = (asrMin / 60).coerceIn(0, 23)
            prefs[Keys.ASR_REMINDER_MIN] = (asrMin % 60).coerceIn(0, 59)

            prefs[Keys.MAGHRIB_REMINDER_ENABLED] = enableAll
            prefs[Keys.MAGHRIB_REMINDER_HOUR] = (maghribMin / 60).coerceIn(0, 23)
            prefs[Keys.MAGHRIB_REMINDER_MIN] = (maghribMin % 60).coerceIn(0, 59)

            prefs[Keys.ISHA_REMINDER_ENABLED] = enableAll
            prefs[Keys.ISHA_REMINDER_HOUR] = (ishaMin / 60).coerceIn(0, 23)
            prefs[Keys.ISHA_REMINDER_MIN] = (ishaMin % 60).coerceIn(0, 59)

            prefs[Keys.JUMA_REMINDER_ENABLED] = enableAll
            prefs[Keys.JUMA_REMINDER_HOUR] = 10
            prefs[Keys.JUMA_REMINDER_MIN] = 0
        }
    }

    private fun parseChillaItems(raw: String?): List<ChillaTrackerItem> =
        parseChillaItemsJson(raw)

    private fun serializeChillaItems(list: List<ChillaTrackerItem>): String =
        serializeChillaItemsJson(list)

    private fun parsePersonalDuas(raw: String?): List<PersonalDuaItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        PersonalDuaItem(
                            id = o.optString("id", "dua_$i"),
                            title = o.optString("title", ""),
                            forWhom = o.optString("forWhom", ""),
                            note = o.optString("note", ""),
                            prayedToday = o.optBoolean("prayed", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializePersonalDuas(list: List<PersonalDuaItem>): String =
        JSONArray().apply {
            list.forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id)
                    put("title", d.title)
                    put("forWhom", d.forWhom)
                    put("note", d.note)
                    put("prayed", d.prayedToday)
                })
            }
        }.toString()

    private fun parseQazaCounts(raw: String?): QazaNamazCounts {
        if (raw.isNullOrBlank()) return QazaNamazCounts()
        return runCatching {
            val o = JSONObject(raw)
            QazaNamazCounts(
                fajr = o.optInt("fajr", 0),
                zuhr = o.optInt("zuhr", 0),
                asr = o.optInt("asr", 0),
                maghrib = o.optInt("maghrib", 0),
                isha = o.optInt("isha", 0),
                witr = o.optInt("witr", 0)
            )
        }.onFailure { err ->
            Log.w("SettingsStore", "Failed to parse qaza counts", err)
        }.getOrDefault(QazaNamazCounts())
    }

    private fun parseStringIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k -> put(k, obj.optInt(k, 0)) }
            }
        }.onFailure { err ->
            Log.w("SettingsStore", "Failed to parse string->int map", err)
        }.getOrDefault(emptyMap())
    }

    private fun serializeStringIntMap(map: Map<String, Int>): String =
        JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

    private fun parseStringSet(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i, "")
                    if (v.isNotBlank()) add(v)
                }
            }
        }.onFailure { err ->
            Log.w("SettingsStore", "Failed to parse string set", err)
        }.getOrDefault(emptySet())
    }

    private fun serializeStringSet(set: Set<String>): String =
        JSONArray().apply { set.forEach { put(it) } }.toString()

    private fun parseStringStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k ->
                    val v = obj.optString(k, "")
                    if (v.isNotBlank()) put(k, v)
                }
            }
        }.onFailure { err ->
            Log.w("SettingsStore", "Failed to parse string->string map", err)
        }.getOrDefault(emptyMap())
    }

    private fun serializeStringStringMap(map: Map<String, String>): String =
        JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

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
