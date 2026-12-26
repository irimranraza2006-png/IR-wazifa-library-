package com.example.data.model

/**
 * Represents a real, verified duplicate found inside a specific Waqt profile
 * (checking both built-in amals and user-added custom/Ruhani amals).
 */
data class WaqtDuplicateMatch(
    val profileId: String,
    val profileTitle: String,
    val matchedAmalTitle: String,
    val candidateTitle: String,
    val isExactRuhaniIdMatch: Boolean
)

/**
 * Pure, deterministic duplicate verifier for Waqt profiles.
 * Uses strict normalization (ID match, full Arabic consonant match >= 16 chars,
 * or exact normalized title match >= 5 chars) to prevent false-positive warnings.
 */
object WaqtDuplicateChecker {

    private val ARABIC_DIACRITICS_REGEX = Regex("[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
    private val NON_ARABIC_LETTERS_REGEX = Regex("[^\u0621-\u064A]")
    private val TRAILING_ARABIC_PAREN_REGEX = Regex("\\s*\\([^()]*[\u0600-\u06FF][^()]*\\)\\s*$")
    private val TITLE_PUNCT_REGEX = Regex("[\\p{Punct}।,:;—–\\-“”‘’\"'()\\[\\]]+")
    private val WHITESPACE_REGEX = Regex("\\s+")

    fun normalizeArabic(raw: String): String {
        if (raw.isBlank()) return ""
        val stripped = ARABIC_DIACRITICS_REGEX.replace(raw, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
        return NON_ARABIC_LETTERS_REGEX.replace(stripped, "")
    }

    fun normalizeTitle(raw: String): String {
        if (raw.isBlank()) return ""
        val withoutTrailingArabic = TRAILING_ARABIC_PAREN_REGEX.replace(raw.trim(), "")
        val cleaned = TITLE_PUNCT_REGEX.replace(withoutTrailingArabic.lowercase(), " ")
        return com.example.util.AmalLinkHelper.normalizeText(
            WHITESPACE_REGEX.replace(cleaned, " ").trim()
        )
    }

    private fun amalMatchesContent(
        existing: AmalItem,
        candidateNormTitle: String,
        candidateNormArabic: String,
        lang: AppLanguage
    ): Boolean {
        if (candidateNormArabic.length >= 16) {
            val existingArabic = normalizeArabic(existing.arabicBlocks.joinToString(" ") { it.arabic })
            if (existingArabic.length >= 16 && existingArabic == candidateNormArabic) {
                return true
            }
        }
        if (candidateNormTitle.length >= 5) {
            val existingTitles = setOf(
                normalizeTitle(existing.title.get(lang)),
                normalizeTitle(existing.title.bn),
                normalizeTitle(existing.title.en),
                normalizeTitle(existing.title.ur)
            ).filter { it.length >= 5 }
            if (candidateNormTitle in existingTitles) {
                return true
            }
        }
        return false
    }

    /**
     * Checks if a Ruhani/Library item already exists in a given Waqt [profile].
     * When [ignoreOwnRuhaniId] is true, ignores the item's own existing `ruhani_{item.id}_` record
     * (useful when checking if a newly toggled Waqt has a built-in/other duplicate).
     */
    fun findRuhaniDuplicateInProfile(
        item: RuhaniIlajItem,
        profile: ProfileData,
        lang: AppLanguage,
        ignoreOwnRuhaniId: Boolean = false
    ): WaqtDuplicateMatch? {
        val ownPrefix = "ruhani_${item.id}_"
        val candTitle = normalizeTitle(item.title)
        val candArabic = normalizeArabic(item.arabic)

        for (existing in profile.allAmals) {
            if (existing.isInfoOnly) continue
            val isOwnId = existing.id.startsWith(ownPrefix)
            if (isOwnId) {
                if (!ignoreOwnRuhaniId) {
                    return WaqtDuplicateMatch(
                        profileId = profile.id,
                        profileTitle = profile.title.get(lang),
                        matchedAmalTitle = existing.title.get(lang),
                        candidateTitle = item.title,
                        isExactRuhaniIdMatch = true
                    )
                }
                continue
            }
            if (amalMatchesContent(existing, candTitle, candArabic, lang)) {
                return WaqtDuplicateMatch(
                    profileId = profile.id,
                    profileTitle = profile.title.get(lang),
                    matchedAmalTitle = existing.title.get(lang),
                    candidateTitle = item.title,
                    isExactRuhaniIdMatch = false
                )
            }
        }
        return null
    }

    /**
     * Checks whether a user-authored Custom Amal (by title or Arabic text) already exists
     * in any of the selected [targetProfileIds] (excluding [excludeAmalId] during edits).
     */
    fun findCustomAmalDuplicates(
        title: String,
        arabic: String,
        targetProfileIds: Collection<String>,
        profiles: List<ProfileData>,
        lang: AppLanguage,
        excludeAmalId: String? = null
    ): List<WaqtDuplicateMatch> {
        val candTitle = normalizeTitle(title)
        val candArabic = normalizeArabic(arabic)
        if (candTitle.length < 5 && candArabic.length < 16) return emptyList()

        val targetSet = targetProfileIds.toSet()
        val matches = mutableListOf<WaqtDuplicateMatch>()
        for (profile in profiles) {
            if (profile.id !in targetSet) continue
            for (existing in profile.allAmals) {
                if (existing.isInfoOnly) continue
                if (excludeAmalId != null && existing.id == excludeAmalId) continue
                if (amalMatchesContent(existing, candTitle, candArabic, lang)) {
                    matches.add(
                        WaqtDuplicateMatch(
                            profileId = profile.id,
                            profileTitle = profile.title.get(lang),
                            matchedAmalTitle = existing.title.get(lang),
                            candidateTitle = title.trim(),
                            isExactRuhaniIdMatch = false
                        )
                    )
                    break
                }
            }
        }
        return matches
    }
}
