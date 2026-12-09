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

data class QuranTranslationSurahMeta(
    val surahNumber: Int,
    val headerTitle: LocalizedText,
    val headerMeta: LocalizedText,
    val bismillahArabic: String,
    val bismillahTranslation: LocalizedText,
    val shanENuzul: LocalizedText
)

data class QuranTranslatedAyah(
    val key: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabic: String,
    val translation: LocalizedText,
    val shanENuzul: LocalizedText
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
    val isAvailable: Boolean
)

data class QuranLastRead(
    val mode: String, // "juz" or "surah"
    val targetId: Int, // juz 1..30 or surah 1..114
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val juzNumber: Int,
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
    val createdAt: Long = System.currentTimeMillis()
)

data class UploadedFont(
    val id: String,
    val name: String,
    val path: String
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
    val initialAyah: Int? = null
)
