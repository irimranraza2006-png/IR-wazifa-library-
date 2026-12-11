package com.example.data.model

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    BANGLA("bn", "বাংলা", false),
    URDU("ur", "اردو", true),
    ENGLISH("en", "EN", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: BANGLA
    }
}

enum class AppThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class CardDensity(val key: String, val horizontalDp: Int, val verticalDp: Int, val spacingDp: Int) {
    COMPACT("compact", 12, 10, 8),
    STANDARD("standard", 16, 14, 12),
    COMFORTABLE("comfortable", 20, 18, 16);

    companion object {
        fun fromKey(key: String?): CardDensity =
            entries.firstOrNull { it.key == key } ?: STANDARD
    }
}

enum class DailyResetMode(val key: String) {
    MIDNIGHT("midnight"),
    FAJR("fajr"),
    MANUAL("manual");

    companion object {
        fun fromKey(key: String?): DailyResetMode =
            entries.firstOrNull { it.key == key } ?: MIDNIGHT
    }
}

enum class QuranReadingMode(val key: String) {
    PAGE_SLIDE("slide"),
    VERTICAL_SCROLL("scroll");

    companion object {
        fun fromKey(key: String?): QuranReadingMode =
            entries.firstOrNull { it.key == key } ?: PAGE_SLIDE
    }
}

enum class FontSlot(val key: String) {
    BANGLA("bangla"),
    ARABIC("arabic"),
    ENGLISH("english"),
    URDU("urdu");

    fun defaultPresetKey(): String = when (this) {
        ARABIC -> "amiri"
        BANGLA -> "hind_siliguri"
        ENGLISH -> "plus_jakarta_sans"
        URDU -> "noto_nastaliq_urdu"
    }

    companion object {
        fun fromKey(key: String?): FontSlot =
            entries.firstOrNull { it.key == key } ?: ARABIC
    }
}

data class LocalizedText(
    val bn: String,
    val ur: String,
    val en: String
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> bn
        AppLanguage.URDU -> ur
        AppLanguage.ENGLISH -> en
    }

    fun matchesQuery(query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return bn.contains(q, ignoreCase = true) ||
            ur.contains(q, ignoreCase = true) ||
            en.contains(q, ignoreCase = true)
    }

    companion object {
        val Empty = LocalizedText("", "", "")
        fun uniform(value: String) = LocalizedText(value, value, value)
    }
}

data class CounterPreset(
    val label: LocalizedText,
    val target: Int
)

data class ArabicBlock(
    val subTitle: LocalizedText? = null,
    val bismillah: String? = null,
    val arabic: String,
    val translation: LocalizedText = LocalizedText.Empty,
    val isPoetry: Boolean = false
)

data class SurahAyah(
    val number: Int,
    val arabic: String,
    val translation: LocalizedText
)

data class AmalItem(
    val id: String,
    val profileId: String,
    val sectionId: String,
    val serial: String,
    val title: LocalizedText,
    val countTarget: Int = 1,
    val countLabel: LocalizedText = LocalizedText.Empty,
    val counterPresets: List<CounterPreset> = emptyList(),
    val bismillah: String? = null,
    val arabicBlocks: List<ArabicBlock> = emptyList(),
    val isLongSurah: Boolean = false,
    val ayahs: List<SurahAyah> = emptyList(),
    val translation: LocalizedText = LocalizedText.Empty,
    val virtue: LocalizedText = LocalizedText.Empty,
    val isInfoOnly: Boolean = false,
    val isCustom: Boolean = false
) {
    val hasCounter: Boolean
        get() = countTarget > 1 || counterPresets.isNotEmpty()
}

data class AmalSection(
    val id: String,
    val serial: String,
    val title: LocalizedText,
    val note: LocalizedText = LocalizedText.Empty,
    val amals: List<AmalItem> = emptyList()
)

data class ProfileData(
    val id: String,
    val order: Int,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val guidelines: LocalizedText,
    val sections: List<AmalSection>
) {
    val allAmals: List<AmalItem>
        get() = sections.flatMap { it.amals }

    val trackableAmals: List<AmalItem>
        get() = allAmals.filter { !it.isInfoOnly || it.countTarget > 0 }
}

data class AmalProgress(
    val amalId: String,
    val completed: Boolean = false,
    val currentCount: Int = 0,
    val targetCount: Int = 1
)

enum class EyeComfortMode(val key: String) {
    OFF("off"),
    WARM_SEPIA("sepia"),
    OLED_GLASS("oled");

    companion object {
        fun fromKey(key: String?): EyeComfortMode =
            entries.firstOrNull { it.key == key } ?: OFF
    }
}

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val eyeComfortMode: EyeComfortMode = EyeComfortMode.OFF,
    val language: AppLanguage = AppLanguage.BANGLA,
    val shajraLanguage: AppLanguage = AppLanguage.BANGLA,
    val quranLanguage: AppLanguage = AppLanguage.BANGLA,
    val tafsirLanguage: AppLanguage = AppLanguage.BANGLA,
    val wazifaLanguage: AppLanguage = AppLanguage.BANGLA,
    val liquidGlassBlur: Boolean = true,
    val backgroundAnimation: Boolean = true,
    val arabicFontSizeSp: Float = 26f,
    val bodyFontSizeSp: Float = 15.5f,
    val arabicLineHeightMultiplier: Float = 1.75f,
    val cardDensity: CardDensity = CardDensity.STANDARD,
    val cardSizeScale: Float = 1.0f,
    val textBoxSizeScale: Float = 1.0f,
    val defaultShowTranslation: Boolean = false,
    val defaultShowVirtue: Boolean = false,
    val arabicFontKey: String = "amiri",
    val banglaFontKey: String = "hind_siliguri",
    val englishFontKey: String = "plus_jakarta_sans",
    val urduFontKey: String = "noto_nastaliq_urdu",
    val customArabicFontPath: String = "",
    val customArabicFontName: String = "",
    val customBanglaFontPath: String = "",
    val customBanglaFontName: String = "",
    val customEnglishFontPath: String = "",
    val customEnglishFontName: String = "",
    val customUrduFontPath: String = "",
    val customUrduFontName: String = "",
    val uploadedFonts: List<UploadedFont> = emptyList(),
    val activeCustomFontId: String = "",
    val dismissedUpdateVersionCode: Int = 0,
    val hapticEnabled: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val tapToTranslateQuran: Boolean = false,
    val quranReadingMode: QuranReadingMode = QuranReadingMode.PAGE_SLIDE,
    val dailyResetMode: DailyResetMode = DailyResetMode.MIDNIGHT,
    val lastResetStamp: String = "",
    val fajrReminderEnabled: Boolean = false,
    val fajrReminderHour: Int = 5,
    val fajrReminderMinute: Int = 30,
    val zuhrReminderEnabled: Boolean = false,
    val zuhrReminderHour: Int = 13,
    val zuhrReminderMinute: Int = 30,
    val asrReminderEnabled: Boolean = false,
    val asrReminderHour: Int = 17,
    val asrReminderMinute: Int = 0,
    val maghribReminderEnabled: Boolean = false,
    val maghribReminderHour: Int = 18,
    val maghribReminderMinute: Int = 15,
    val ishaReminderEnabled: Boolean = false,
    val ishaReminderHour: Int = 20,
    val ishaReminderMinute: Int = 30,
    val jumaReminderEnabled: Boolean = false,
    val jumaReminderHour: Int = 10,
    val jumaReminderMinute: Int = 0,
    val freeTasbihCount: Int = 0,
    val freeTasbihTarget: Int = 33,
    val freeTasbihDhikrIndex: Int = 0
) {
    fun uploadedFontsFor(slot: FontSlot): List<UploadedFont> =
        uploadedFonts.filter { it.slot == slot }

    fun customFontPath(slot: FontSlot): String = when (slot) {
        FontSlot.ARABIC -> customArabicFontPath
        FontSlot.BANGLA -> customBanglaFontPath
        FontSlot.ENGLISH -> customEnglishFontPath
        FontSlot.URDU -> customUrduFontPath
    }

    fun customFontName(slot: FontSlot): String = when (slot) {
        FontSlot.ARABIC -> customArabicFontName
        FontSlot.BANGLA -> customBanglaFontName
        FontSlot.ENGLISH -> customEnglishFontName
        FontSlot.URDU -> customUrduFontName
    }

    fun selectedFontKey(slot: FontSlot): String = when (slot) {
        FontSlot.ARABIC -> arabicFontKey
        FontSlot.BANGLA -> banglaFontKey
        FontSlot.ENGLISH -> englishFontKey
        FontSlot.URDU -> urduFontKey
    }
}
