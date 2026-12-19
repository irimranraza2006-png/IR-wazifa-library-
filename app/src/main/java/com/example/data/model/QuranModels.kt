package com.example.data.model

data class QuranChapter(
    val id: Int,
    val arabicName: String,
    val englishName: String,
    val banglaName: String,
    val urduName: String,
    val meaningEn: String,
    val meaningBn: String,
    val meaningUr: String,
    val ayahCount: Int,
    val isMakki: Boolean,
    val hasBismillahPre: Boolean,
    val startJuz: Int,
    val startPage: Int,
    val juzNumbers: List<Int>
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> banglaName
        AppLanguage.URDU -> urduName
        AppLanguage.ENGLISH -> englishName
    }

    fun localizedMeaning(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> meaningBn
        AppLanguage.URDU -> meaningUr
        AppLanguage.ENGLISH -> meaningEn
    }
}

data class QuranJuzMeta(
    val juz: Int,
    val arabicName: String,
    val banglaName: String,
    val urduName: String,
    val englishName: String,
    val startPage: Int,
    val endPage: Int,
    val startKey: String,
    val endKey: String,
    val ayahCount: Int
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> banglaName
        AppLanguage.URDU -> urduName
        AppLanguage.ENGLISH -> englishName
    }
}

data class QuranVerse(
    val verseKey: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val juzNumber: Int,
    val textIndoPak: String
)

data class QuranTafsirEntry(
    val surahNumber: Int,
    val fromAyah: Int,
    val toAyah: Int,
    val text: LocalizedText,
    val source: LocalizedText,
    val bnFromAyah: Int = fromAyah,
    val bnToAyah: Int = toAyah,
    val urFromAyah: Int = fromAyah,
    val urToAyah: Int = toAyah,
    val enFromAyah: Int = fromAyah,
    val enToAyah: Int = toAyah
) {
    fun rangeFor(lang: AppLanguage): IntRange = when (lang) {
        AppLanguage.BANGLA -> bnFromAyah..bnToAyah
        AppLanguage.URDU -> urFromAyah..urToAyah
        AppLanguage.ENGLISH -> enFromAyah..enToAyah
    }

    fun isGroupedFor(lang: AppLanguage): Boolean {
        val r = rangeFor(lang)
        return r.last > r.first
    }

    val isGrouped: Boolean
        get() = toAyah > fromAyah

    /**
     * Strict language-matched Tafsir resolution (never falls back across languages):
     * - Bangla -> ONLY Bangla Tafsir
     * - Urdu -> ONLY Urdu Tafsir
     * - English -> ONLY English Tafsir (null when not yet added for an Ayah)
     */
    fun resolveForDisplay(preferredLang: AppLanguage): Pair<String, AppLanguage>? {
        return when (preferredLang) {
            AppLanguage.BANGLA -> text.bn.trim().takeIf { it.isNotBlank() }?.let { it to AppLanguage.BANGLA }
            AppLanguage.URDU -> text.ur.trim().takeIf { it.isNotBlank() }?.let { it to AppLanguage.URDU }
            AppLanguage.ENGLISH -> text.en.trim().takeIf { it.isNotBlank() }?.let { it to AppLanguage.ENGLISH }
        }
    }
}

data class QuranSurahTafsirIntro(
    val surahNumber: Int,
    val text: LocalizedText,
    val source: LocalizedText
) {
    /**
     * Strict language-matched Surah Intro Tafsir resolution (no cross-language fallback).
     */
    fun resolveForDisplay(preferredLang: AppLanguage): Pair<String, AppLanguage>? {
        return when (preferredLang) {
            AppLanguage.BANGLA -> text.bn.trim().takeIf { it.isNotBlank() }?.let { it to AppLanguage.BANGLA }
            AppLanguage.URDU -> text.ur.trim().takeIf { it.isNotBlank() }?.let { it to AppLanguage.URDU }
            AppLanguage.ENGLISH -> text.en.trim().takeIf { it.isNotBlank() }?.let { it to AppLanguage.ENGLISH }
        }
    }
}

data class QuranTranslationSurahMeta(
    val surahNumber: Int,
    val headerTitle: LocalizedText,
    val headerMeta: LocalizedText,
    val bismillahArabic: String,
    val bismillahTranslation: LocalizedText,
    val shanENuzul: LocalizedText,
    val tafsirIntro: QuranSurahTafsirIntro? = null
)

data class QuranTranslatedAyah(
    val key: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabic: String,
    val translation: LocalizedText,
    val shanENuzul: LocalizedText,
    val tafsir: QuranTafsirEntry? = null
)

data class QuranParaTranslationBundle(
    val para: Int,
    val source: LocalizedText,
    val surahs: List<QuranTranslationSurahMeta>,
    val ayahs: List<QuranTranslatedAyah>
)

data class QuranTapTranslationResult(
    val surahNumber: Int,
    val ayahNumber: Int,
    val juzNumber: Int,
    val arabicText: String,
    val translationText: String?,
    val shanENuzulText: String?,
    val sourceLabel: String,
    val isAvailable: Boolean,
    val tafsir: QuranTafsirEntry? = null
)

data class QuranLastRead(
    val mode: String, // "juz" or "surah"
    val targetId: Int, // juz 1..30 or surah 1..114
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val juzNumber: Int,
    val withTranslation: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

data class QuranBookmark(
    val id: String,
    val mode: String, // "juz" or "surah"
    val targetId: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val juzNumber: Int,
    val withTranslation: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class UploadedFont(
    val id: String,
    val name: String,
    val path: String,
    val slot: FontSlot = FontSlot.ARABIC
)

data class AppUpdateInfo(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val releaseNotes: LocalizedText,
    val downloadUrl: String
)

data class QuranReaderRequest(
    val mode: String, // "juz" or "surah"
    val targetId: Int,
    val withTranslation: Boolean = false,
    val initialPage: Int? = null,
    val initialSurah: Int? = null,
    val initialAyah: Int? = null,
    val surahQueue: List<Int> = emptyList(),
    val surahQueueIndex: Int = 0
)

data class QuranSearchResult(
    val key: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val paraNumber: Int,
    val arabicText: String,
    val translationText: String,
    val tafsirSnippet: String? = null,
    val tafsirEntry: QuranTafsirEntry? = null
)

data class ShajraCouplet(
    val number: Int,
    val ur: String,
    val bn: String,
    val en: String
) {
    fun textFor(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> bn
        AppLanguage.URDU -> ur
        AppLanguage.ENGLISH -> en
    }
}

data class ShajraDocument(
    val id: String,
    val title: LocalizedText,
    val fullTitle: LocalizedText,
    val subtitle: LocalizedText,
    val bismillah: String,
    val couplets: List<ShajraCouplet>,
    val notes: List<String>
)
