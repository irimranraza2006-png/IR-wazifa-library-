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
    val hadiths: List<String> = emptyList(),
    val language: String = "",
    val author: String = "",
    val category: String = ""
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
    private val normalizedBody: String by lazy { stripArabicDiacritics(normalizeBanglaText(body)) }
    private val normalizedTitle: String by lazy { normalizeBanglaText(title) }
    private val normalizedSource: String by lazy { normalizeBanglaText(source) }
    private val normalizedKeywords: List<String> by lazy { keywords.map { normalizeBanglaText(it) } }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = normalizeBanglaText(rawQuery.trim())
        if (q.isEmpty()) return true
        val normQ = stripArabicDiacritics(q)
        val rawTokens = q.replace(PUNCT_REGEX, " ")
            .split(WHITESPACE_REGEX)
            .filter { it.length >= 2 }
        val substantive = rawTokens.filter { it.lowercase() !in QUERY_STOP_WORDS }
        val tokens = if (substantive.isNotEmpty()) substantive else rawTokens.ifEmpty { listOf(q) }

        fun matchesToken(tok: String): Boolean {
            val normTok = stripArabicDiacritics(tok)
            return normalizedTitle.contains(tok, ignoreCase = true) ||
                normalizedBody.contains(tok, ignoreCase = true) ||
                arabic.contains(tok, ignoreCase = true) ||
                (normTok.isNotBlank() && (normalizedArabic.contains(normTok, ignoreCase = true) ||
                    normalizedBody.contains(normTok, ignoreCase = true))) ||
                normalizedSource.contains(tok, ignoreCase = true) ||
                normalizedKeywords.any { it.contains(tok, ignoreCase = true) }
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
        private val PUNCT_REGEX = Regex("[\"'`*():;?!।,\\[\\]{}—–-]+")
        private val ARABIC_DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")
        private val QUERY_STOP_WORDS = setOf(
            "আমার", "আমি", "আমরা", "আপনি", "আপনার", "তুমি", "তোমার",
            "কি", "কী", "কীভাবে", "কিভাবে", "কেন", "কখন", "কোথায়", "কত", "কোনো", "কোন",
            "আছে", "হবে", "হয়", "হয়ে", "করব", "করতে", "করে", "করা", "করার",
            "পড়া", "পড়ার", "পড়ব", "পড়তে", "পড়ে", "পড়ুন", "হওয়ার",
            "বলুন", "বলো", "বলেন", "দিন", "দেন", "দাও", "জানান", "জানতে", "চাই",
            "আমল", "দোয়া", "ওযীফা", "অজিফা", "ওজিফা", "ওযিফা", "চিকিৎসা", "রূহানী", "রুহানী", "রোগ", "সমস্যা",
            "খুব", "অনেক", "থেকে", "জন্য", "লাগে", "নাই", "নেই", "বা", "এবং", "ও", "এর", "একটা", "একটি"
        )

        fun stripArabicDiacritics(input: String): String =
            ARABIC_DIACRITICS_REGEX.replace(input, "")

        fun normalizeBanglaText(input: String): String = input
            .replace("য়", "য়")
            .replace("ড়", "ড়")
            .replace("ঢ়", "ঢ়")
            .replace("নামাজ", "নামায")
            .replace("দোয়া", "দোয়া")
            .replace("দুআ", "দোয়া")
            .replace("দুয়া", "দোয়া")
            .replace("ওজু", "অযু")
            .replace("অজু", "অযু")
            .replace("ওযু", "অযু")
            .replace("জানাজা", "জানাযা")
            .replace("কাজা", "কাযা")
            .replace("জাদু", "যাদু")
            .replace("বদনজর", "বদনযর")
            .replace("রোজা", "রোযা")
            .replace("ওজিফা", "ওযীফা")
            .replace("অজিফা", "ওযীফা")
            .replace("ওযিফা", "ওযীফা")
            .replace("মি’রাজ", "মেরাজ")
            .replace("মি'রাজ", "মেরাজ")
            .replace("মিরাজ", "মেরাজ")
            .replace("কাদেরিয়া", "কাদেরীয়া")
            .replace("কাদেরিয়া", "কাদেরীয়া")
            .replace("কাদরিয়া", "কাদেরীয়া")
            .replace("কাদরীয়া", "কাদেরীয়া")
            .replace("ক্বাদেরীয়া", "কাদেরীয়া")
            .replace("পাঞ্জা সূরা", "পাঞ্জেসূরা")
            .replace("পাঞ্জে সূরা", "পাঞ্জেসূরা")
            .replace("পঞ্জসূরা", "পাঞ্জেসূরা")
            .replace("দরুদ", "দরূদ")
            .replace("ফজিলত", "ফযীলত")
            .replace("ফযিলত", "ফযীলত")
            .replace("তাবিজ", "তাবীয")
            .replace("তাবিয", "তাবীয")
            .replace("তাবীজ", "তাবীয")
            .replace("নকশা", "নকশ")
            .replace("জিলহজ", "যিলহজ")
            .replace("যিলহজ্জ", "যিলহজ")
            .replace("জিলহজ্জ", "যিলহজ")
            .replace("জিলকদ", "যিলকদ")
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
