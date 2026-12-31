package com.example.data.repository

import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajItem

enum class SourceVerificationStatus {
    VERIFIED_EXACT,
    VERIFIED_SUMMARY,
    PARTIAL_SUPPORT,
    UNVERIFIED_CAUTION
}

data class VerifiedCitation(
    val itemId: String,
    val collectionId: String,
    val serial: Int,
    val bookTitle: String,
    val sectionTitle: String,
    val sourceLabel: String,
    val originalArabicOrUrduSnippet: String,
    val originalTextSnippet: String,
    val overlapScore: Int,
    val isTranslatedSummary: Boolean = false
)

data class SourceVerificationReport(
    val status: SourceVerificationStatus,
    val citations: List<VerifiedCitation>,
    val unverifiedNumericCitations: List<String> = emptyList()
) {
    fun badgeLabel(lang: AppLanguage): String = when (status) {
        SourceVerificationStatus.VERIFIED_EXACT -> when (lang) {
            AppLanguage.BANGLA -> "মূল কিতাবের উদ্ধৃতিতে যাচাইকৃত"
            AppLanguage.URDU -> "اصل کتاب سے تصدیق شدہ"
            AppLanguage.ENGLISH -> "Verified Direct Source Excerpt"
        }
        SourceVerificationStatus.VERIFIED_SUMMARY -> when (lang) {
            AppLanguage.BANGLA -> "উৎসভিত্তিক অনুবাদ ও সহজ সারাংশ"
            AppLanguage.URDU -> "ماخذ پر مبنی ترجمہ و خلاصہ"
            AppLanguage.ENGLISH -> "Source-Based Translation & Summary"
        }
        SourceVerificationStatus.PARTIAL_SUPPORT -> when (lang) {
            AppLanguage.BANGLA -> "আংশিক সূত্র মিল — মূল পাতায় যাচাই করুন"
            AppLanguage.URDU -> "جزوی حوالہ — اصل صفحہ دیکھیں"
            AppLanguage.ENGLISH -> "Partial Match — Verify Original Page"
        }
        SourceVerificationStatus.UNVERIFIED_CAUTION -> when (lang) {
            AppLanguage.BANGLA -> "কিতাবের সরাসরি সূত্র পাওয়া যায়নি"
            AppLanguage.URDU -> "براہِ راست حوالہ نہیں ملا"
            AppLanguage.ENGLISH -> "No Direct Book Citation"
        }
    }

    fun cautionNote(lang: AppLanguage): String = when (status) {
        SourceVerificationStatus.VERIFIED_EXACT -> when (lang) {
            AppLanguage.BANGLA -> "নিচে কিতাব থেকে প্রাপ্ত অংশ এবং এআই ব্যাখ্যা আলাদাভাবে দেখানো হয়েছে।"
            AppLanguage.URDU -> "نیچے اصل کتاب کا اقتباس اور اے آئی وضاحت الگ الگ دکھائی گئی ہے۔"
            AppLanguage.ENGLISH -> "Source book excerpts and AI explanation are separated below."
        }
        SourceVerificationStatus.VERIFIED_SUMMARY -> when (lang) {
            AppLanguage.BANGLA -> "এই অংশটি মূল কিতাবের ভিত্তিতে বাংলায় অনুবাদ, সংক্ষিপ্তকরণ ও সহজ ভাষায় ব্যাখ্যা করা হয়েছে; এটি মূল কিতাবের হুবহু অনুলিপি নয়।"
            AppLanguage.URDU -> "یہ حصہ اصل کتاب کی روشنی میں ترجمہ اور آسان خلاصہ ہے، حرف بہ حرف نقل نہیں۔"
            AppLanguage.ENGLISH -> "Translated, summarized, and explained from the original book for clarity; not a verbatim copy."
        }
        SourceVerificationStatus.PARTIAL_SUPPORT -> when (lang) {
            AppLanguage.BANGLA -> "সংশ্লিষ্ট অংশ নিচে যুক্ত আছে; চূড়ান্ত মাসআলার জন্য মূল কিতাব ও নির্ভরযোগ্য আলেমের সাথে মিলিয়ে নিন।"
            AppLanguage.URDU -> "متعلقہ حصہ نیچے موجود ہے؛ حتمی مسئلے کے لیے اصل صفحہ اور عالمِ دین سے رجوع کریں۔"
            AppLanguage.ENGLISH -> "Related excerpts are attached below; confirm critical rulings with the original book or a scholar."
        }
        SourceVerificationStatus.UNVERIFIED_CAUTION -> when (lang) {
            AppLanguage.BANGLA -> "এই উত্তরে স্থানীয় লাইব্রেরির সরাসরি উদ্ধৃতি মেলেনি। ফিকহি বা গুরুত্বপূর্ণ মাসআলায় মূল কিতাব ও আলেমের পরামর্শ নিন।"
            AppLanguage.URDU -> "اس جواب کے لیے لائبریری سے براہِ راست اقتباس نہیں ملا۔ اہم مسائل میں عالمِ دین سے رجوع کریں۔"
            AppLanguage.ENGLISH -> "No direct local-library excerpt matched this reply. Consult original books or a qualified scholar for critical rulings."
        }
    }
}

/**
 * Verifies an AI assistant response against actual local library items cited by the model.
 * Strictly deterministic and offline-capable:
 *  - Never awards VERIFIED_EXACT or VERIFIED_SUMMARY purely from attaching a card (requires real overlap >= 40).
 *  - Separates direct source excerpts (e.g. Urdu Bahar-e-Shariat, Arabic prayers) from translated/summarized
 *    Bangla editions (e.g. bahar_e_shariat_bn_vol1), so summaries are never misrepresented as verbatim text.
 *  - Returns UNVERIFIED_CAUTION whenever overlapScore < 15 or citations are empty.
 */
object AiSourceVerifier {

    internal fun isSummaryTranslationCollection(collectionId: String, sourceLabel: String): Boolean {
        if (collectionId.startsWith("bahar_e_shariat_bn_") || collectionId.startsWith("bahar_e_shariat_en_") || collectionId.endsWith("_en")) return true
        if (collectionId.startsWith("hadith_note_")) return true
        val lower = sourceLabel.lowercase()
        return lower.contains("অনুবাদ") || lower.contains("সংক্ষিপ্ত") || lower.contains("সারসংক্ষেপ") || lower.contains("translated")
    }

    private val CITATION_NUMBER_PATTERNS = listOf(
        Regex("(?:পৃষ্ঠা|পৃ\\.?|page|p\\.|صفحہ)\\s*[:\\-]?\\s*([0-9০-৯٠-٩]{1,5})", RegexOption.IGNORE_CASE),
        Regex("(?:হাদিস\\s*নং|হাদীস\\s*নং|হাদিস|হাদীস|hadith\\s*(?:no\\.?|#)?|حدیث\\s*(?:نمبر)?)\\s*[:\\-]?\\s*([0-9০-৯٠-٩]{1,6})", RegexOption.IGNORE_CASE)
    )

    private fun normalizeDigitsToAscii(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            when (ch) {
                in '০'..'৯' -> append(('0' + (ch - '০')))
                in '٠'..'٩' -> append(('0' + (ch - '٠')))
                else -> append(ch)
            }
        }
    }

    internal fun findUnverifiedNumericCitations(
        replyText: String,
        sourceCorpus: String
    ): List<String> {
        if (replyText.isBlank()) return emptyList()
        val corpusAsciiDigits = normalizeDigitsToAscii(sourceCorpus)
        val unverified = linkedSetOf<String>()
        for (pattern in CITATION_NUMBER_PATTERNS) {
            for (match in pattern.findAll(replyText)) {
                val rawNum = match.groupValues.getOrNull(1).orEmpty().trim()
                if (rawNum.isEmpty()) continue
                val asciiNum = normalizeDigitsToAscii(rawNum)
                val regex = Regex("(?<!\\d)${Regex.escape(asciiNum)}(?!\\d)")
                if (!regex.containsMatchIn(corpusAsciiDigits)) {
                    unverified.add(match.value.trim())
                }
            }
        }
        return unverified.toList()
    }

    fun verifyReply(
        replyText: String,
        recommendedItems: List<RuhaniIlajItem>,
        collections: List<RuhaniCollectionMeta>
    ): SourceVerificationReport {
        val unverifiedFromEmpty = if (recommendedItems.isEmpty()) {
            findUnverifiedNumericCitations(replyText, "")
        } else emptyList()
        if (recommendedItems.isEmpty()) {
            return SourceVerificationReport(
                status = SourceVerificationStatus.UNVERIFIED_CAUTION,
                citations = emptyList(),
                unverifiedNumericCitations = unverifiedFromEmpty
            )
        }

        val collectionMap = collections.associateBy { it.id }
        val normalizedReply = FuzzySearchEngine.normalizeForFuzzy(replyText)
        val replyTokens = FuzzySearchEngine.tokenize(replyText).filter { it.length >= 2 }.toSet()

        val citations = recommendedItems.map { item ->
            val col = collectionMap[item.collectionId]
            val bookTitle = col?.title?.takeIf { it.isNotBlank() } ?: item.source.ifBlank { item.collectionId }
            val sourceLabel = item.source.ifBlank { bookTitle }
            val isSummary = isSummaryTranslationCollection(item.collectionId, sourceLabel)
            val arabicSnippet = item.arabic.trim().take(280)
            val bodySnippet = item.body.trim().replace(Regex("\\s+"), " ").take(320)

            var score = 0
            val itemTokens = (FuzzySearchEngine.tokenize(item.title) +
                FuzzySearchEngine.tokenize(bodySnippet.take(260)) +
                item.keywords.flatMap { FuzzySearchEngine.tokenize(it) })
                .filter { it.length >= 2 }
                .distinct()

            val overlapCount = itemTokens.count { it in replyTokens }
            if (overlapCount > 0) {
                score += (overlapCount * 10).coerceAtMost(70)
            }
            val titleNorm = FuzzySearchEngine.normalizeForFuzzy(item.title)
            if (titleNorm.length >= 3 && normalizedReply.contains(titleNorm)) {
                score += 25
            }
            val colTitleNorm = FuzzySearchEngine.normalizeForFuzzy(bookTitle)
            if (colTitleNorm.length >= 4 && normalizedReply.contains(colTitleNorm)) {
                score += 20
            }
            if (item.arabic.isNotBlank()) {
                val arNorm = FuzzySearchEngine.normalizeForFuzzy(item.arabic.take(24))
                if (arNorm.length >= 6 && normalizedReply.contains(arNorm)) {
                    score += 35
                }
            }

            VerifiedCitation(
                itemId = item.id,
                collectionId = item.collectionId,
                serial = item.serial,
                bookTitle = bookTitle,
                sectionTitle = item.title,
                sourceLabel = sourceLabel,
                originalArabicOrUrduSnippet = arabicSnippet,
                originalTextSnippet = bodySnippet,
                overlapScore = score.coerceIn(0, 100),
                isTranslatedSummary = isSummary
            )
        }.sortedByDescending { it.overlapScore }

        val topCitation = citations.firstOrNull()
        val topScore = topCitation?.overlapScore ?: 0
        val topHasQuoteText = topCitation != null &&
            (topCitation.originalArabicOrUrduSnippet.isNotBlank() || topCitation.originalTextSnippet.isNotBlank())
        val sourceCorpus = recommendedItems.joinToString("\n") {
            "${it.title} ${it.source} ${it.serial} ${it.body} ${it.arabic}"
        }
        val unverifiedNumeric = findUnverifiedNumericCitations(replyText, sourceCorpus)
        val rawStatus = when {
            topScore >= 40 && topHasQuoteText && !topCitation!!.isTranslatedSummary -> SourceVerificationStatus.VERIFIED_EXACT
            topScore >= 40 && topHasQuoteText && topCitation!!.isTranslatedSummary -> SourceVerificationStatus.VERIFIED_SUMMARY
            topScore >= 15 && topHasQuoteText -> SourceVerificationStatus.PARTIAL_SUPPORT
            else -> SourceVerificationStatus.UNVERIFIED_CAUTION
        }
        val status = if (unverifiedNumeric.isNotEmpty() && rawStatus == SourceVerificationStatus.VERIFIED_EXACT) {
            SourceVerificationStatus.PARTIAL_SUPPORT
        } else {
            rawStatus
        }

        val relevantCitations = if (status == SourceVerificationStatus.UNVERIFIED_CAUTION) {
            citations.filter { it.overlapScore >= 15 }.take(2)
        } else {
            citations.filter { it.overlapScore >= 15 || it.itemId == topCitation?.itemId }.take(4)
        }

        return SourceVerificationReport(
            status = status,
            citations = relevantCitations,
            unverifiedNumericCitations = unverifiedNumeric
        )
    }
}
