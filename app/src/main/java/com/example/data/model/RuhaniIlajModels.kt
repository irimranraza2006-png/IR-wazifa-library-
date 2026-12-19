package com.example.data.model

enum class RuhaniCategory(val key: String) {
    ALL("all"),
    HEALTH("health"),
    PROTECTION("protection"),
    RIZQ("rizq"),
    FAMILY("family"),
    HEART("heart"),
    HERBAL("herbal");

    companion object {
        fun fromKey(key: String?): RuhaniCategory =
            entries.firstOrNull { it.key == key } ?: HEART
    }
}

data class RuhaniTargetRef(
    val profileId: String,
    val sectionId: String
)

data class RuhaniCollectionMeta(
    val id: String,
    val title: String,
    val subtitle: String,
    val count: Int,
    val intro: String = "",
    val hadiths: List<String> = emptyList()
)

data class RuhaniIlajItem(
    val id: String,
    val collectionId: String,
    val serial: Int,
    val title: String,
    val arabic: String,
    val body: String,
    val source: String,
    val category: RuhaniCategory,
    val countTarget: Int,
    val suggestedTargets: List<RuhaniTargetRef>,
    val keywords: List<String>
) {
    val isActionableAmal: Boolean
        get() = arabic.isNotBlank() || countTarget > 1

    private val normalizedArabic: String by lazy { stripArabicDiacritics(arabic) }
    private val normalizedBody: String by lazy { stripArabicDiacritics(body) }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return true
        val normQ = stripArabicDiacritics(q)
        val tokens = q.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return true

        // Match full phrase OR all space-separated tokens across title/arabic/body/source/keywords
        fun matchesToken(tok: String): Boolean {
            val normTok = stripArabicDiacritics(tok)
            return title.contains(tok, ignoreCase = true) ||
                body.contains(tok, ignoreCase = true) ||
                arabic.contains(tok, ignoreCase = true) ||
                (normTok.isNotBlank() && (normalizedArabic.contains(normTok, ignoreCase = true) ||
                    normalizedBody.contains(normTok, ignoreCase = true))) ||
                source.contains(tok, ignoreCase = true) ||
                keywords.any { it.contains(tok, ignoreCase = true) }
        }

        if (matchesToken(q) || (normQ.isNotBlank() && normalizedArabic.contains(normQ, ignoreCase = true))) {
            return true
        }
        return tokens.all { matchesToken(it) }
    }

    fun toTemporaryCounterAmal(): AmalItem {
        val cleanTitle = if (arabic.isNotBlank() && !title.contains(arabic)) {
            "$title ($arabic)"
        } else {
            title
        }
        return AmalItem(
            id = "ruhani_preview_$id",
            profileId = "ruhani_ilaj",
            sectionId = collectionId,
            serial = serial.toString(),
            title = LocalizedText.uniform(cleanTitle),
            countTarget = countTarget.coerceAtLeast(1),
            countLabel = LocalizedText(
                bn = "$countTarget বার",
                ur = "$countTarget بار",
                en = "$countTarget times"
            ),
            arabicBlocks = if (arabic.isNotBlank()) {
                listOf(ArabicBlock(arabic = arabic))
            } else {
                emptyList()
            },
            virtue = LocalizedText.uniform(body),
            isInfoOnly = false,
            isCustom = false
        )
    }

    companion object {
        private val WHITESPACE_REGEX = Regex("\\s+")
        private val ARABIC_DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

        fun stripArabicDiacritics(input: String): String =
            ARABIC_DIACRITICS_REGEX.replace(input, "")
    }
}

data class RuhaniIlajCatalog(
    val version: Int = 1,
    val updatedAt: String = "",
    val collections: List<RuhaniCollectionMeta> = emptyList(),
    val items: List<RuhaniIlajItem> = emptyList(),
    val totalItemCount: Int = items.size,
    val isFromOnlineSync: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
