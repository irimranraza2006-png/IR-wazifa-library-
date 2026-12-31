package com.example.data.model

data class NamazAhkamSection(
    val heading: String,
    val content: String,
    val headingUr: String = "",
    val contentUr: String = "",
    val headingEn: String = "",
    val contentEn: String = ""
) {
    fun localizedHeading(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> headingUr.ifBlank { heading }
        AppLanguage.ENGLISH -> headingEn.ifBlank { heading }
        AppLanguage.BANGLA -> heading
    }

    fun localizedContent(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> contentUr.ifBlank { content }
        AppLanguage.ENGLISH -> contentEn.ifBlank { content }
        AppLanguage.BANGLA -> content
    }

    fun hasBundledTranslation(lang: AppLanguage): Boolean = when (lang) {
        AppLanguage.URDU -> contentUr.isNotBlank()
        AppLanguage.ENGLISH -> contentEn.isNotBlank()
        AppLanguage.BANGLA -> true
    }
}

data class NamazAhkamChapter(
    val id: String,
    val title: String,
    val sections: List<NamazAhkamSection>,
    val titleUr: String = "",
    val titleEn: String = ""
) {
    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr.ifBlank { title }
        AppLanguage.ENGLISH -> titleEn.ifBlank { title }
        AppLanguage.BANGLA -> title
    }

    fun hasBundledTranslation(lang: AppLanguage): Boolean = when (lang) {
        AppLanguage.BANGLA -> true
        else -> sections.isNotEmpty() && sections.all { it.hasBundledTranslation(lang) }
    }
}

data class NamazAhkamBook(
    val id: String,
    val title: String,
    val subtitle: String,
    val author: String,
    val gender: UserGenderMode,
    val chapters: List<NamazAhkamChapter>,
    val titleUr: String = "",
    val titleEn: String = "",
    val subtitleUr: String = "",
    val subtitleEn: String = "",
    val authorUr: String = "",
    val authorEn: String = ""
) {
    val totalSections: Int
        get() = chapters.sumOf { it.sections.size }

    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr.ifBlank { title }
        AppLanguage.ENGLISH -> titleEn.ifBlank { title }
        AppLanguage.BANGLA -> title
    }

    fun localizedSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> subtitleUr.ifBlank { subtitle }
        AppLanguage.ENGLISH -> subtitleEn.ifBlank { subtitle }
        AppLanguage.BANGLA -> subtitle
    }

    fun localizedAuthor(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> authorUr.ifBlank { author }
        AppLanguage.ENGLISH -> authorEn.ifBlank { author }
        AppLanguage.BANGLA -> author
    }
}

data class NamazAhkamCatalog(
    val male: NamazAhkamBook,
    val female: NamazAhkamBook
) {
    fun bookFor(gender: UserGenderMode): NamazAhkamBook =
        if (gender == UserGenderMode.FEMALE) female else male
}

data class NamazAhkamSearchHit(
    val book: NamazAhkamBook,
    val chapter: NamazAhkamChapter,
    val sectionIndex: Int,
    val section: NamazAhkamSection,
    val score: Int
) {
    val snippet: String
        get() = section.content.replace(Regex("\\s+"), " ").trim().take(240)
}
