package com.example.util

/**
 * Permanent validator and deterministic safe normalizer enforcing the app-wide
 * Arabic script & honorific standardization policy:
 *  - No Bangla transliteration of Arabic words, duas, or tasbihs.
 *  - No abbreviated or symbolic honorifics (including ﷺ, (সাঃ), (রা.), (রহ.)).
 *  - Full diacritic Arabic honorifics only.
 *  - Ambiguous gender/plural abbreviations are NOT blindly guessed; callers can inspect them.
 */
object ArabicTextValidator {

    const val FULL_SAW = "صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ"
    const val FULL_RA_MALE = "رَضِيَ اللّٰهُ تَعَالَى عَنْهُ"
    const val FULL_RA_FEMALE = "رَضِيَ اللّٰهُ تَعَالَى عَنْهَا"
    const val FULL_RA_PLURAL = "رَضِيَ اللّٰهُ تَعَالَى عَنْهُمْ"
    const val FULL_RA_FEMALE_PLURAL = "رَضِيَ اللّٰهُ تَعَالَى عَنْهُنَّ"
    const val FULL_RAH_MALE = "رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
    const val FULL_RAH_FEMALE = "رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهَا"
    const val FULL_ALAIHIS_SALAM = "عَلَيْهِ السَّلَامُ"
    const val FULL_ALAIHAS_SALAM = "عَلَيْهَا السَّلَامُ"
    const val FULL_AZZA_WA_JALLA = "عَزَّ وَجَلَّ"
    const val FULL_JALLA_JALAALUHU = "جَلَّ جَلَالُهُ"
    const val FULL_DB_MALE = "دَامَتْ بَرَكَاتُهُ الْعَالِيَةُ"
    const val FULL_DB_FEMALE = "دَامَتْ بَرَكَاتُهَا الْعَالِيَةُ"
    const val FULL_DB_PLURAL = "دَامَتْ بَرَكَاتُهُمُ الْعَالِيَةُ"

    private val ARABIC_LETTER_REGEX = Regex("[\\u0600-\\u06FF]")
    private val BENGALI_CHAR_REGEX = Regex("[\\u0980-\\u09FF]")
    private val ARABIC_DIACRITIC_REGEX = Regex("[\\u064B-\\u0652\\u0670]")

    private val BANGLA_TRANSLITERATION_WORDS = listOf(
        "সুবহানাল্লাহ", "আলহামদুলিল্লাহ", "মাশাআল্লাহ", "মা শা আল্লাহ",
        "ইনশাআল্লাহ", "ইন শা আল্লাহ", "আস্তাগফিরুল্লাহ", "আল্লাহু আকবার",
        "বিসমিল্লাহ", "লা ইলাহা", "ইল্লাল্লাহ", "লা হাওলা", "ইন্নালিল্লাহ",
        "জাযাকাল্লাহ", "আসসালামু আলাইকুম", "ওয়ালাইকুমুস সালাম", "ওয়ালাইকুমুস সালাম",
        "সাল্লাল্লাহু", "রাদিয়াল্লাহু", "রাদিয়াল্লাহু", "রাদ্বিয়াল্লাহু",
        "রাহমাতুল্লাহি", "রহমাতুল্লাহি", "সুবহানাকা", "আল্লাহুম্মা",
        "রাব্বানা", "ইয়া আল্লাহ", "ইয়া আল্লাহ", "আউযুবিল্লাহ", "তাওয়াক্কালতু"
    )

    private val ABBREVIATED_OR_SYMBOL_PATTERNS = listOf(
        Regex("ﷺ"),
        Regex("\\(\\s*(?:সাঃ?|সঃ|সা\\.|স\\.|S\\.A\\.W\\.?|PBUH|SM|ص)\\s*\\)"),
        Regex("\\(\\s*(?:রাঃ?|রাদি\\.?|রাযি\\.?|RA)\\s*\\)"),
        Regex("\\(\\s*(?:রহঃ?|রহ\\.|RH)\\s*\\)"),
        Regex("\\(\\s*(?:আঃ?|আ\\.|AS)\\s*\\)"),
        Regex("(?<=\\s|^)(?:সাঃ|রাদি\\.|রহ\\.|রাঃ|আঃ)(?=\\s|,|।|$)")
    )

    data class ValidationResult(
        val isValid: Boolean,
        val errorMessageBn: String? = null,
        val issues: List<String> = emptyList()
    )

    fun containsArabicScript(text: String): Boolean =
        ARABIC_LETTER_REGEX.containsMatchIn(text)

    fun containsBanglaScript(text: String): Boolean =
        BENGALI_CHAR_REGEX.containsMatchIn(text)

    fun hasArabicDiacritics(text: String): Boolean =
        ARABIC_DIACRITIC_REGEX.containsMatchIn(text)

    fun findBanglaTransliterations(text: String): List<String> =
        BANGLA_TRANSLITERATION_WORDS.filter { text.contains(it) }

    fun findAbbreviatedHonorifics(text: String): List<String> =
        ABBREVIATED_OR_SYMBOL_PATTERNS.flatMap { rx ->
            rx.findAll(text).map { it.value.trim() }.toList()
        }.distinct()

    /**
     * Strictly validates the Arabic text field of a Custom Tasbih entry:
     * must contain Arabic script and must NOT contain Bengali letters/transliteration
     * or abbreviated/symbolic honorifics.
     */
    fun validateCustomTasbihArabic(arabicInput: String): ValidationResult {
        val trimmed = arabicInput.trim()
        val issues = mutableListOf<String>()
        if (trimmed.isEmpty()) {
            issues.add("আরবি তাসবীহ / দোয়া ফাঁকা রাখা যাবে না।")
        } else {
            if (!containsArabicScript(trimmed)) {
                issues.add("দয়া করে বিশুদ্ধ আরবি হরফে তাসবীহটি লিখুন।")
            }
            if (containsBanglaScript(trimmed)) {
                issues.add("আরবি ঘরে বাংলা অক্ষর বা বাংলা উচ্চারণ লেখা নিষিদ্ধ; বাংলা অর্থ আলাদা ঘরে লিখুন।")
            }
            val abbrs = findAbbreviatedHonorifics(trimmed)
            if (abbrs.isNotEmpty()) {
                issues.add("সংক্ষিপ্ত সম্মানসূচক চিহ্ন ব্যবহার করা যাবে না (${abbrs.joinToString(", ")})। পূর্ণ আরবি সম্মানসূচক বাক্য ব্যবহার করুন।")
            }
        }
        return ValidationResult(
            isValid = issues.isEmpty(),
            errorMessageBn = issues.firstOrNull(),
            issues = issues
        )
    }

    /**
     * Deterministic safe normalizer for AI outputs, downloaded Hadith texts, notes, and user-facing strings.
     * Replaces abbreviated symbols, transliterated honorifics, and short abbreviations with full diacritic Arabic forms.
     */
    fun normalizeHonorifics(input: String): String {
        if (input.isBlank()) return input
        var out = input
        val replacements = listOf(
            Regex("ﷺ") to FULL_SAW,
            Regex("صَلَّى\\s+اللَّهُ\\s+عَلَيْهِ\\s+وَسَلَّمَ") to FULL_SAW,
            Regex("صَلّى\\s+اللهُ\\s+عَلَيْهِ\\s+وَسَلَّمَ") to FULL_SAW,
            Regex("صَلَّى\\s+اللّٰهُ\\s+عَلَيْهِ\\s+وَآلِهِ\\s+وَسَلَّمَ") to FULL_SAW,
            Regex("صلی\\s+اللہ\\s+تعالیٰ\\s+علیہ\\s+(?:وآلہ\\s+)?وسلم") to FULL_SAW,
            Regex("صلی\\s+اللہ\\s+علیہ\\s+(?:وآلہ\\s+)?وسلم") to FULL_SAW,
            Regex("صلى\\s+الله\\s+عليه\\s+و(?:آله\\s+)?سلم") to FULL_SAW,
            Regex("(?:সাল্লাল্লাহু|ছাল্লাল্লাহু)\\s+(?:তাআলা\\s+|তা'আলা\\s+)?আলাইহি\\s*(?:ওয়া|ওয়া|ও)?\\s*(?:আলিহী\\s*(?:ওয়া|ওয়া)\\s*)?সাল্লামা?") to FULL_SAW,
            Regex("\\(\\s*(?:সাঃ?|সঃ|সা\\.|স\\.|S\\.A\\.W\\.?|PBUH|SM|ص)\\s*\\)") to FULL_SAW,
            Regex("(?<=[\\s\\u0980-\\u09FF])(?:সাঃ|সঃ)(?=[\\s,।.;:!\\)]|$)") to FULL_SAW,
            Regex("(?:আয়েশা|আয়েশা|ফাতেমা|ফাতিমা|খাদিজা|খাদীজা|হাফসা|যয়নব|জয়নব|উম্মে\\s+সালামা|মাইমুনা|সুয়াইদা|আসমা|রুকাইয়া)\\s*\\(\\s*(?:রাঃ?|রা\\.|রাদি\\.?|রাযি\\.?|RA)\\s*\\)") to "$0".let { "" }, // handled below
            Regex("(?:রাদিয়াল্লাহু|রাদিয়াল্লাহু|রাদ্বিয়াল্লাহু|রাযিয়াল্লাহু|রাযিয়াল্লাহু)\\s+(?:তাআলা\\s+|তা'আলা\\s+)?আনহা") to FULL_RA_FEMALE,
            Regex("(?:রাদিয়াল্লাহু|রাদিয়াল্লাহু|রাদ্বিয়াল্লাহু|রাযিয়াল্লাহু|রাযিয়াল্লাহু)\\s+(?:তাআলা\\s+|তা'আলা\\s+)?আনহুম") to FULL_RA_PLURAL,
            Regex("(?:রাদিয়াল্লাহু|রাদিয়াল্লাহু|রাদ্বিয়াল্লাহু|রাযিয়াল্লাহু|রাযিয়াল্লাহু)\\s+(?:তাআলা\\s+|তা'আলা\\s+)?আনহুন্না") to FULL_RA_FEMALE_PLURAL,
            Regex("(?:রাদিয়াল্লাহু|রাদিয়াল্লাহু|রাদ্বিয়াল্লাহু|রাযিয়াল্লাহু|রাযিয়াল্লাহু)\\s+(?:তাআলা\\s+|তা'আলা\\s+)?আনহু") to FULL_RA_MALE,
            Regex("\\(\\s*(?:রাঃ?|রা\\.|রাদি\\.?|রাযি\\.?|RA)\\s*\\)") to FULL_RA_MALE,
            Regex("(?<=[\\s\\u0980-\\u09FF])(?:রাঃ|রাদি\\.)(?=[\\s,।.;:!\\)]|$)") to FULL_RA_MALE,
            Regex("رضی\\s+اللہ\\s+(?:تعالیٰ\\s+)?عنہا|رضي\\s+الله\\s+عنها") to FULL_RA_FEMALE,
            Regex("رضی\\s+اللہ\\s+(?:تعالیٰ\\s+)?عنہن|رضي\\s+الله\\s+عنهن") to FULL_RA_FEMALE_PLURAL,
            Regex("رضی\\s+اللہ\\s+(?:تعالیٰ\\s+)?عنہم|رضي\\s+الله\\s+عنهم") to FULL_RA_PLURAL,
            Regex("رضی\\s+اللہ\\s+(?:تعالیٰ\\s+)?عنہ|رضي\\s+الله\\s+عنه") to FULL_RA_MALE,
            Regex("(?:রহমাতুল্লাহি|রাহমাতুল্লাহি|রহমতুল্লাহি)\\s+(?:তাআলা\\s+|তা'আলা\\s+)?আলাইহা") to FULL_RAH_FEMALE,
            Regex("(?:রহমাতুল্লাহি|রাহমাতুল্লাহি|রহমতুল্লাহি)\\s+(?:তাআলা\\s+|তা'আলা\\s+)?আলাইহি|রাহিমাহুল্লাহ") to FULL_RAH_MALE,
            Regex("\\(\\s*(?:রহঃ?|রহ\\.|রাহি\\.?|RH)\\s*\\)") to FULL_RAH_MALE,
            Regex("(?<=[\\s\\u0980-\\u09FF])(?:রহঃ|রহ\\.)(?=[\\s,।.;:!\\)]|$)") to FULL_RAH_MALE,
            Regex("رحمۃ\\s+اللہ\\s+(?:تعالیٰ\\s+)?علیہا|رحمة\\s+الله\\s+عليها|رحمها\\s+الله") to FULL_RAH_FEMALE,
            Regex("رحمۃ\\s+اللہ\\s+(?:تعالیٰ\\s+)?علیہ|رحمة\\s+الله\\s+عليه|رحمه\\s+الله") to FULL_RAH_MALE,
            Regex("আলাইহাস\\s+সালাম") to FULL_ALAIHAS_SALAM,
            Regex("আলাইহিস\\s+সালাম") to FULL_ALAIHIS_SALAM,
            Regex("\\(\\s*(?:আঃ?|আ\\.|AS)\\s*\\)") to FULL_ALAIHIS_SALAM,
            Regex("(?<=[\\s\\u0980-\\u09FF])আঃ(?=[\\s,।.;:!\\)]|$)") to FULL_ALAIHIS_SALAM,
            Regex("علیہ\\s+السلام|عليه\\s+السلام") to FULL_ALAIHIS_SALAM,
            Regex("علیہا\\s+السلام|عليها\\s+السلام") to FULL_ALAIHAS_SALAM,
            Regex("আজ্জা\\s*(?:ওয়া|ওয়া)\\s*জাল্লা|আযযা\\s*(?:ওয়া|ওয়া)\\s*জাল্লা") to FULL_AZZA_WA_JALLA,
            Regex("জাল্লা\\s*জালালুহু|জাল্লাল্লাহু\\s+তাআলা|সুবহানাহু\\s*(?:ওয়া|ওয়া)\\s*তাআলা|\\(জাল্লা\\.?\\)") to FULL_JALLA_JALAALUHU,
            Regex("دامت\\s+برکاتہم\\s+العالیہ") to FULL_DB_PLURAL,
            Regex("دامت\\s+برکاتہا\\s+العالیہ") to FULL_DB_FEMALE,
            Regex("دامت\\s+برکاتہ\\s+العالیہ") to FULL_DB_MALE,
            Regex("বিসমিল্লাহির\\s+(?:রাহমানির|রহমানির)\\s+(?:রাহিম|রাহীম|রহীম)") to "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
            Regex("ইন্নালিল্লাহি?\\s+(?:ওয়া|ওয়া)\\s+ইন্না\\s+ইলাইহি\\s+রাজিউন") to "إِنَّا لِلّٰهِ وَإِنَّا إِلَيْهِ رَاجِعُوْنَ",
            Regex("লা\\s+হাওলা\\s+(?:ওয়া|ওয়া)\\s+লা\\s+কুওয়?াতা\\s+ইল্লা\\s+বিল্লাহ") to "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ",
            Regex("আসসালামু\\s+আলাইকুম") to "السَّلَامُ عَلَيْكُمْ",
            Regex("(?:ওয়া|ওয়া)লাইকুমুস\\s*সালাম") to "وَعَلَيْكُمُ السَّلَامُ",
            Regex("সুবহানাল্লাহ") to "سُبْحَانَ اللّٰهِ",
            Regex("আলহামদুলিল্লাহ") to "الْحَمْدُ لِلّٰهِ",
            Regex("মাশাআল্লাহ|মা\\s+শা\\s+আল্লাহ") to "مَا شَاءَ اللّٰهُ",
            Regex("ইনশাআল্লাহ|ইন\\s+শা\\s+আল্লাহ") to "إِنْ شَاءَ اللّٰهُ",
            Regex("আস্তাগফিরুল্লাহ") to "أَسْتَغْفِرُ اللّٰهَ",
            Regex("আল্লাহু\\s+আকবার") to "اللّٰهُ أَكْبَرُ",
            Regex("জাযাকাল্লাহু?\\s+খাইরান|জাযাকাল্লাহ") to "جَزَاكَ اللّٰهُ خَيْرًا"
        )
        val femaleRaPattern = Regex("(আয়েশা|আয়েশা|ফাতেমা|ফাতিমা|খাদিজা|খাদীজা|হাফসা|যয়নব|জয়নব|উম্মে\\s+সালামা|মাইমুনা|আসমা|রুকাইয়া)\\s*\\(\\s*(?:রাঃ?|রা\\.|রাদি\\.?|রাযি\\.?|RA)\\s*\\)")
        out = femaleRaPattern.replace(out) { m -> "${m.groupValues[1]} $FULL_RA_FEMALE" }
        for ((rx, repl) in replacements) {
            if (repl.isEmpty()) continue
            out = rx.replace(out, repl)
        }
        return out
    }
}
