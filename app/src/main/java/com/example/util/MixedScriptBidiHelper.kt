package com.example.util

import com.example.data.model.AppLanguage

/**
 * Classifies text paragraphs and inline runs for accurate font assignment and BiDi isolation
 * across Bangla, Urdu, Arabic, and English content.
 *
 * Key invariants:
 * 1. Urdu prose (even when containing Arabic honorifics like تَعَالٰی or zer marks like درودِ)
 *    must NEVER be routed to Quranic Arabic fonts (which corrupt/drop Urdu glyphs such as پ، چ، گ، ڑ).
 * 2. Bangla/English paragraphs containing inline Arabic or Urdu phrases must remain LTR left-aligned
 *    with inline RTL spans wrapped in Unicode BiDi isolates (RLI..PDI).
 * 3. Urdu paragraphs containing inline numbers/punctuation (e.g. "حصہ 1:") must remain RTL with
 *    embedded LTR tokens wrapped in Unicode BiDi isolates (LRI..PDI).
 */
object MixedScriptBidiHelper {

    enum class ScriptKind {
        ARABIC_VERSE,
        URDU_PROSE,
        BANGLA_PROSE,
        ENGLISH_PROSE
    }

    const val LRI = '\u2066' // Left-to-Right Isolate
    const val RLI = '\u2067' // Right-to-Left Isolate
    const val PDI = '\u2069' // Pop Directional Isolate

    /** Characters unique to Urdu/Persian script (never appear even in Indo-Pak Arabic Hadith/Quran). */
    private val TRUE_URDU_EXCLUSIVE_LETTERS: Set<Char> = setOf(
        'پ', 'چ', 'ٹ', 'ڈ', 'ڑ', 'ژ', 'گ', 'ں', 'ے', 'ھ', '۔'
    )

    /** Characters used in both Urdu prose and Indo-Pak Arabic script (must NOT alone force Urdu font). */
    private val SHARED_INDOPAK_LETTERS: Set<Char> = setOf(
        'ہ', 'ک', 'ی', 'ۃ'
    )

    /** High-signal Urdu-only letters kept for external clarity. */
    val URDU_EXCLUSIVE_CHARS: Set<Char> = TRUE_URDU_EXCLUSIVE_LETTERS + SHARED_INDOPAK_LETTERS

    /** High-signal Arabic verse/hadith words (normalized with ك/ي/ه). */
    private val ARABIC_INDICATOR_WORDS: Set<String> = setOf(
        "عن", "قال", "سمعت", "رسول", "صلى", "صلي", "عليه", "وسلم", "الله", "اللهم",
        "الذي", "الذين", "على", "علي", "إلى", "الى", "في", "لا", "إن", "ان", "أن",
        "ما", "هو", "هي", "هم", "كان", "يكون", "يقول", "بن", "ابن", "أبي", "ابي",
        "رضي", "رحمه", "سبحان", "الحمد", "ربنا", "صلوا", "النبي", "آل", "أصحاب",
        "من", "إذا", "اذا", "كل", "قد", "لم", "لن", "حتى", "حتي", "إلا", "الا",
        "العمل", "الأعمال", "الاعمال", "حديث", "قوله", "تعالى", "تعالي", "وجهه", "الكريم"
    )

    /** Common Urdu prose words that distinguish Urdu sentences from pure Arabic verses. */
    private val URDU_COMMON_WORDS: Set<String> = setOf(
        "ہے", "ہیں", "اور", "کے", "کی", "کا", "کو", "میں", "سے", "پر", "نے",
        "تھا", "تھی", "تھے", "ہو", "ہوتا", "ہوتی", "ہوتے", "کر", "کرتا", "کرتے",
        "کریں", "کرنا", "لیے", "لئے", "نہیں", "کہ", "یہ", "وہ", "جو", "بھی",
        "تو", "ہی", "اس", "ان", "اپنے", "اپنی", "اپنا", "پڑھنا", "پڑھیں", "پڑھ",
        "درود", "درودِ", "پاک", "نہایت", "بابرکت", "عمل", "قرب", "ذریعہ", "سچی",
        "محبت", "علامت", "فضیلت", "اہمیت", "مکمل", "حوالہ", "طریقہ", "مسئلہ",
        "نماز", "روزہ", "سورت", "آیت", "ترجمہ", "معنی", "فایدہ", "فائدہ",
        "پہلے", "بعد", "زیادہ", "ضروری", "بہت", "اچھا", "سوال", "جواب", "کتاب",
        "والے", "والا", "والی", "ہونا", "جانا", "جاتا", "جائے", "دیا", "دے", "لیں"
    )

    private val STRAY_BIDI_CONTROLS_REGEX = Regex("""[\u200B\u200E\u200F\u202A-\u202E\u2066-\u2069\uFEFF]""")

    private val INLINE_RTL_RUN_REGEX = Regex(
        """[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\uFB50-\uFDFF\uFE70-\uFEFF]+(?:[\s\u0640]+[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\uFB50-\uFDFF\uFE70-\uFEFF]+)*"""
    )

    private val INLINE_LTR_TOKEN_REGEX = Regex(
        """(?:[A-Za-z][A-Za-z0-9_.\-/:+]*|[0-9]+(?:[./\-:][0-9]+)*|[০-৯]+(?:[./\-:][০-৯]+)*)"""
    )

    private fun isArabicOrUrduCodePoint(ch: Char): Boolean =
        ch in '\u0600'..'\u06FF' ||
            ch in '\u0750'..'\u077F' ||
            ch in '\u08A0'..'\u08FF' ||
            ch in '\uFB50'..'\uFDFF' ||
            ch in '\uFE70'..'\uFEFF' ||
            ch == 'ﷺ' ||
            ch == 'ﷻ' ||
            ch == 'ؓ' ||
            ch == 'ؒ'

    private fun isHarakatMark(ch: Char): Boolean =
        ch in '\u064B'..'\u0652' || ch == '\u0670' || ch in '\u0610'..'\u061A'

    private fun isBanglaChar(ch: Char): Boolean = ch in '\u0980'..'\u09FF'

    private fun isLatinLetter(ch: Char): Boolean = ch in 'A'..'Z' || ch in 'a'..'z'

    private fun stripMarks(word: String): String =
        buildString(word.length) {
            for (ch in word) {
                if (!isHarakatMark(ch) && ch != '\u0640') append(ch)
            }
        }

    private fun normalizeIndoPakArabic(word: String): String =
        buildString(word.length) {
            for (ch in word) {
                if (isHarakatMark(ch) || ch == '\u0640') continue
                append(
                    when (ch) {
                        'ک' -> 'ك'
                        'ی', 'ے' -> 'ي'
                        'ہ', 'ۃ' -> 'ه'
                        else -> ch
                    }
                )
            }
        }

    fun stripStrayBidiControls(text: String): String =
        if (text.isEmpty()) "" else STRAY_BIDI_CONTROLS_REGEX.replace(text, "")

    /**
     * Classifies a full line or paragraph into its true primary script.
     */
    fun detectScriptKind(
        text: String,
        activeLanguage: AppLanguage = AppLanguage.BANGLA
    ): ScriptKind {
        val cleaned = stripStrayBidiControls(text).trim()
        if (cleaned.isEmpty()) {
            return when (activeLanguage) {
                AppLanguage.URDU -> ScriptKind.URDU_PROSE
                AppLanguage.ENGLISH -> ScriptKind.ENGLISH_PROSE
                AppLanguage.BANGLA -> ScriptKind.BANGLA_PROSE
            }
        }

        var banglaCount = 0
        var latinCount = 0
        var rtlLetterCount = 0
        var harakatCount = 0
        var trueUrduExclusiveCount = 0
        var sharedIndoPakCount = 0

        for (ch in cleaned) {
            when {
                isBanglaChar(ch) -> banglaCount++
                isLatinLetter(ch) -> latinCount++
                isHarakatMark(ch) -> harakatCount++
                isArabicOrUrduCodePoint(ch) -> {
                    rtlLetterCount++
                    if (ch in TRUE_URDU_EXCLUSIVE_LETTERS) trueUrduExclusiveCount++
                    else if (ch in SHARED_INDOPAK_LETTERS) sharedIndoPakCount++
                }
            }
        }

        // 1. Any meaningful Bangla prose stays Bangla (LTR), even if it quotes Arabic/Urdu.
        if (banglaCount >= 3 || (banglaCount > 0 && activeLanguage == AppLanguage.BANGLA && banglaCount * 2 >= rtlLetterCount)) {
            return ScriptKind.BANGLA_PROSE
        }
        if (banglaCount > 0 && banglaCount >= rtlLetterCount) {
            return ScriptKind.BANGLA_PROSE
        }

        // 2. Meaningful English prose stays English (LTR), even with inline Arabic/Urdu terms.
        if (latinCount >= 4 && latinCount * 2 >= rtlLetterCount) {
            return ScriptKind.ENGLISH_PROSE
        }
        if (latinCount > 0 && rtlLetterCount < 4) {
            return ScriptKind.ENGLISH_PROSE
        }

        // 3. No RTL script at all -> fall back to active UI language.
        if (rtlLetterCount == 0) {
            return when (activeLanguage) {
                AppLanguage.URDU -> ScriptKind.URDU_PROSE
                AppLanguage.ENGLISH -> ScriptKind.ENGLISH_PROSE
                AppLanguage.BANGLA -> ScriptKind.BANGLA_PROSE
            }
        }

        // 4. True Urdu-exclusive letters (پ چ ٹ ڈ ڑ ژ گ ں ے ھ ۔) -> ALWAYS Urdu prose!
        if (trueUrduExclusiveCount >= 1) {
            return ScriptKind.URDU_PROSE
        }

        // 5. Compare Urdu prose words vs Arabic hadith/verse indicator words (normalized across Indo-Pak script).
        val tokens = cleaned.split(Regex("""[\s،۔,:;()\[\]{}"'«»!?؟\-–—]+"""))
            .filter { it.isNotEmpty() }
        val urduWordHits = tokens.count { stripMarks(it) in URDU_COMMON_WORDS }
        val arabicWordHits = tokens.count { normalizeIndoPakArabic(it) in ARABIC_INDICATOR_WORDS }

        val hasQuranMarkers = cleaned.contains('\u06DD') || cleaned.contains('﴿') || cleaned.contains('﴾')
        val harakatRatio = harakatCount.toFloat() / rtlLetterCount.coerceAtLeast(1).toFloat()

        // Strong Urdu prose signal (even without پ/چ/گ/ے)
        if (urduWordHits >= 2 && urduWordHits >= arabicWordHits) {
            return ScriptKind.URDU_PROSE
        }
        if (activeLanguage == AppLanguage.URDU && urduWordHits >= 1 && arabicWordHits < 2 && harakatRatio < 0.35f) {
            return ScriptKind.URDU_PROSE
        }

        // Vocalized Indo-Pak Arabic Hadith/Dua/Quran (even if encoded with ہ، ک، ی!) -> ALWAYS Arabic!
        if (hasQuranMarkers || harakatRatio >= 0.25f || arabicWordHits >= 2) {
            return ScriptKind.ARABIC_VERSE
        }

        // Unvocalized Indo-Pak sentence with shared Urdu letters & Urdu stopword
        if (sharedIndoPakCount >= 1 && urduWordHits >= 1) {
            return ScriptKind.URDU_PROSE
        }

        // 6. Active Urdu UI: treat unvocalized Arabic-script prose without Arabic indicators as Urdu prose.
        if (activeLanguage == AppLanguage.URDU && !hasQuranMarkers && harakatRatio < 0.35f) {
            return ScriptKind.URDU_PROSE
        }

        // 7. Pure Arabic verse / Dua / honorific line.
        return ScriptKind.ARABIC_VERSE
    }

    /**
     * Returns true ONLY for genuinely standalone Arabic Quran/Dua/Hadith lines.
     * Urdu prose (even containing inline Arabic honorifics or zer marks like درودِ) returns FALSE.
     */
    fun isPureStandaloneArabicBlock(
        line: String,
        activeLanguage: AppLanguage = AppLanguage.BANGLA
    ): Boolean {
        val trimmed = stripStrayBidiControls(line).trim()
        if (trimmed.length < 6) return false
        var arabicLetters = 0
        var banglaOrLatin = 0
        for (ch in trimmed) {
            when {
                isArabicOrUrduCodePoint(ch) && !isHarakatMark(ch) -> arabicLetters++
                isBanglaChar(ch) || isLatinLetter(ch) -> banglaOrLatin++
            }
        }
        if (arabicLetters < 4 || banglaOrLatin > 2) return false
        return detectScriptKind(trimmed, activeLanguage) == ScriptKind.ARABIC_VERSE
    }

    /**
     * Returns true if the paragraph is predominantly Urdu prose (NOT Bangla, NOT English, NOT pure Arabic).
     */
    fun isUrduParagraph(
        text: String,
        activeLanguage: AppLanguage = AppLanguage.BANGLA
    ): Boolean = detectScriptKind(text, activeLanguage) == ScriptKind.URDU_PROSE

    /**
     * Determines whether an inline Arabic-script span inside a mixed paragraph should be rendered
     * with the Urdu font (supporting پ، چ، گ، ڑ، ے etc.) instead of the Quranic Arabic font.
     */
    fun isUrduRunInMixedText(
        span: String,
        preferUrduForArabicScript: Boolean,
        wholeTextIsUrdu: Boolean = false
    ): Boolean {
        if (span.isEmpty()) return preferUrduForArabicScript
        if (span.any { it in TRUE_URDU_EXCLUSIVE_LETTERS }) return true

        val plainTokens = span.split(Regex("""[\s،۔,:;()]+""")).filter { it.isNotEmpty() }
        val urduHits = plainTokens.count { stripMarks(it) in URDU_COMMON_WORDS }
        val arabicHits = plainTokens.count { normalizeIndoPakArabic(it) in ARABIC_INDICATOR_WORDS }

        var letters = 0
        var harakat = 0
        for (ch in span) {
            if (isHarakatMark(ch)) harakat++
            else if (isArabicOrUrduCodePoint(ch)) letters++
        }
        val harakatRatio = harakat.toFloat() / letters.coerceAtLeast(1).toFloat()

        // Vocalized Indo-Pak Arabic run (e.g. hadith/dua inside Bangla or Urdu text) -> Arabic font!
        if (harakatRatio >= 0.35f && urduHits == 0) return false
        if (arabicHits >= 2 && urduHits == 0) return false

        if (urduHits >= 1 && (urduHits >= arabicHits || harakatRatio < 0.35f)) return true

        if (wholeTextIsUrdu) {
            // Only switch to Arabic font for dedicated vocalized Quranic/Hadith excerpts
            return !(letters >= 8 && (harakatRatio >= 0.35f || arabicHits >= 2))
        }

        if (preferUrduForArabicScript) {
            return !(letters >= 6 && harakatRatio >= 0.30f)
        }

        return false
    }

    /**
     * Wraps embedded opposite-direction spans in Unicode BiDi Isolates (RLI..PDI or LRI..PDI)
     * so mixed Bangla/Arabic/Urdu/English lines NEVER flip alignment or scramble word order.
     */
    fun isolateMixedScriptForBidi(
        text: String,
        primaryIsRtl: Boolean
    ): String {
        if (text.isEmpty()) return ""
        val clean = stripStrayBidiControls(text)
        return if (!primaryIsRtl) {
            // Inside LTR (Bangla / English): isolate every inline Arabic/Urdu run as RTL.
            if (!INLINE_RTL_RUN_REGEX.containsMatchIn(clean)) return clean
            INLINE_RTL_RUN_REGEX.replace(clean) { m ->
                "$RLI${m.value}$PDI"
            }
        } else {
            // Inside RTL (Urdu / Arabic): isolate embedded Latin tokens and numbers as LTR.
            if (!INLINE_LTR_TOKEN_REGEX.containsMatchIn(clean)) return clean
            INLINE_LTR_TOKEN_REGEX.replace(clean) { m ->
                "$LRI${m.value}$PDI"
            }
        }
    }
}
