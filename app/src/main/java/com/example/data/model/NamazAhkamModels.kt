package com.example.data.model

data class NamazAhkamSection(
    val heading: String,
    val content: String
)

data class NamazAhkamChapter(
    val id: String,
    val title: String,
    val sections: List<NamazAhkamSection>
)

data class NamazAhkamBook(
    val id: String,
    val title: String,
    val subtitle: String,
    val author: String,
    val gender: UserGenderMode,
    val chapters: List<NamazAhkamChapter>
) {
    val totalSections: Int
        get() = chapters.sumOf { it.sections.size }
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
