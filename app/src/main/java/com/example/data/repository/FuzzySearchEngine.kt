package com.example.data.repository

import kotlin.math.abs
import kotlin.math.min

/**
 * Pure Kotlin multilingual fuzzy search & phonetic normalization engine supporting
 * Bangla, Urdu, Arabic, and English/Banglish queries with bounded edit-distance typo tolerance.
 */
object FuzzySearchEngine {

    private val ARABIC_URDU_DIACRITICS = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val TOKEN_SPLIT_REGEX = Regex("[\\s\"'`*():;?!।,\\[\\]{}—–\\-/]+")

    private val BANGLA_TERM_CANON = listOf(
        "নামায" to "নামাজ",
        "নামাজ" to "নামাজ",
        "অযু" to "ওজু",
        "ওযু" to "ওজু",
        "অজু" to "ওজু",
        "ওযূ" to "ওজু",
        "দোয়া" to "দোয়া",
        "দোয়া" to "দোয়া",
        "দুআ" to "দোয়া",
        "দুয়া" to "দোয়া",
        "ওযীফা" to "ওজিফা",
        "অজিফা" to "ওজিফা",
        "ওজিফা" to "ওজিফা",
        "ওযিফা" to "ওজিফা",
        "ওয়াজিফা" to "ওজিফা",
        "ওয়াজিফা" to "ওজিফা",
        "জানাযা" to "জানাজা",
        "কাযা" to "কাজা",
        "যাদু" to "জাদু",
        "রূযী" to "রুজি",
        "রিজিক" to "রিজিক",
        "রিযিক" to "রিজিক",
        "রিযক" to "রিজিক",
        "রমযান" to "রমজান",
        "কোরবানি" to "কুরবানি",
        "কুরবানী" to "কুরবানি",
        "কোরবানী" to "কুরবানি",
        "শরীয়ত" to "শরিয়ত",
        "শরীয়ত" to "শরিয়ত",
        "শরিআত" to "শরিয়ত",
        "তাহারাত" to "তাহারত",
        "তাসবীহ" to "তাসবিহ",
        "ইস্তিগফার" to "ইস্তেগফার",
        "ইস্তিগ্ফার" to "ইস্তেগফার",
        "হজ্জ" to "হজ",
        "রোজার" to "রোজা",
        "রোযার" to "রোজা",
        "রোযা" to "রোজা",
        "শবে বরাত" to "শবেবরাত",
        "সবে বরাত" to "শবেবরাত",
        "যাকাত" to "জাকাত",
        "সাদকা" to "সদকা",
        "মাসআলা" to "মাসালা",
        "মাসয়ালা" to "মাসালা",
        "মাসয়ালা" to "মাসালা",
        "বদনযর" to "বদনজর",
        "জ্বীন" to "জিন",
        "জ্বিন" to "জিন",
        "শিফা" to "শিফা",
        "শেফা" to "শিফা",
        // Meraj / Miraj / Rajab
        "মি’রাজ" to "মেরাজ",
        "মি'রাজ" to "মেরাজ",
        "মে’রাজ" to "মেরাজ",
        "মে'রাজ" to "মেরাজ",
        "মিরাজ" to "মেরাজ",
        "মেরাজ" to "মেরাজ",
        "মুরাজ্জব" to "মুরাজ্জাব",
        "রাগায়েব" to "রাগাইব",
        "কন্ডা" to "কুন্ডা",
        "কোন্ডা" to "কুন্ডা",
        // Qadiriyyah / Khatm / Panj Surah / Durood / Tariqah
        "ক্বাদেরীয়া" to "কাদেরীয়া",
        "ক্বাদেরিয়া" to "কাদেরীয়া",
        "কাদেরিয়া" to "কাদেরীয়া",
        "কাদেরিয়া" to "কাদেরীয়া",
        "কাদরীয়া" to "কাদেরীয়া",
        "কাদরিয়া" to "কাদেরীয়া",
        "কাদরিয়া" to "কাদেরীয়া",
        "কাদেরীয়া" to "কাদেরীয়া",
        "কাদেরি" to "কাদেরী",
        "কাদরী" to "কাদেরী",
        "কাদরি" to "কাদেরী",
        "খাতমে" to "খতমে",
        "খাজেগন" to "খাজেগান",
        "গাউছিয়া" to "গাউছিয়া",
        "গাউসিয়া" to "গাউছিয়া",
        "গাউসিয়া" to "গাউছিয়া",
        "গাওছিয়া" to "গাউছিয়া",
        "গাওসিয়া" to "গাউছিয়া",
        "ক্বসীদা" to "ক্বসিদা",
        "কসীদা" to "ক্বসিদা",
        "কাসিদা" to "ক্বসিদা",
        "কসিদা" to "ক্বসিদা",
        "পাঞ্জা সূরা" to "পাঞ্জেসূরা",
        "পাঞ্জে সূরা" to "পাঞ্জেসূরা",
        "পাঞ্জেসুরা" to "পাঞ্জেসূরা",
        "পঞ্জসূরা" to "পাঞ্জেসূরা",
        "পঞ্জ সূরা" to "পাঞ্জেসূরা",
        "ইসালে" to "ইছালে",
        "ঈসালে" to "ইছালে",
        "সওয়াব" to "সাওয়াব",
        "সওয়াব" to "সাওয়াব",
        "দরুদ" to "দরূদ",
        "দরুদে" to "দরূদে",
        "ফজিলত" to "ফযীলত",
        "ফযিলত" to "ফযীলত",
        "ফাযায়েল" to "ফযীলত",
        "ফাজায়েল" to "ফযীলত",
        // Prayers / Nafil / Fasting
        "রাকাআত" to "রাকাত",
        "রাকআত" to "রাকাত",
        "রাকাতের" to "রাকাত",
        "তাহাজ্জুত" to "তাহাজ্জুদ",
        "আওয়াবীন" to "আওয়াবীন",
        "আওয়াবিন" to "আওয়াবীন",
        "ইস্তেখারা" to "ইস্তিখারা",
        "হাজাত" to "হাজত",
        "তাওবা" to "তওবা",
        "তাবিজ" to "তাবীয",
        "তাবিয" to "তাবীয",
        "তাবীজ" to "তাবীয",
        "নকশা" to "নকশ",
        "সেজদা" to "সিজদা",
        "ইয়াসিন" to "ইয়াসীন",
        "ইয়াসিন" to "ইয়াসীন",
        "ইয়াসীন" to "ইয়াসীন",
        // Hijri months & special nights
        "মহরম" to "মুহাররম",
        "মহররম" to "মুহাররম",
        "শা’বান" to "শাবান",
        "শা'বান" to "শাবান",
        "শাওয়াল" to "শাওয়াল",
        "জিলহজ্জ" to "যিলহজ",
        "যিলহজ্জ" to "যিলহজ",
        "জিলহজ" to "যিলহজ",
        "জিলকদ" to "যিলকদ",
        "যিলক্বদ" to "যিলকদ",
        "জিলক্বদ" to "যিলকদ",
        "আরাফাহ" to "আরাফা",
        "আরাফাত" to "আরাফা"
    )

    private val BANGLA_SUFFIXES = listOf(
        "সম্পর্কে", "বিষয়ে", "বিষয়ে", "গুলোতে", "গুলোর", "গুলো", "সমূহের", "সমূহ",
        "তারিখে", "তারিখ", "মাসের", "মাসে", "দিনের", "দিনে", "রাতের", "রাতে",
        "থেকে", "দ্বারা", "দিয়ে", "দিয়ে", "জন্যে", "জন্য",
        "দের", "য়ে", "য়ে", "এর", "তে", "কে", "শে", "তম"
    )

    fun stripBanglaSuffix(token: String): String {
        val t = token.trim()
        if (t.length < 4) return t
        for (suf in BANGLA_SUFFIXES) {
            if (t.endsWith(suf) && t.length - suf.length >= 2) {
                return t.removeSuffix(suf)
            }
        }
        if (t.length >= 5 && (t.endsWith("র") || t.endsWith("ে"))) {
            return t.dropLast(1)
        }
        return t
    }

    private val TRANSLITERATION_ALIASES: Map<String, List<String>> = mapOf(
        "namaz" to listOf("নামাজ", "নামায", "نماز"),
        "namaj" to listOf("নামাজ", "নামায", "نماز"),
        "salah" to listOf("নামাজ", "নামায", "نماز"),
        "salat" to listOf("নামাজ", "নামায", "সালাত", "نماز"),
        "wudu" to listOf("ওজু", "অযু", "وضو"),
        "wuzu" to listOf("ওজু", "অযু", "وضو"),
        "ozu" to listOf("ওজু", "অযু", "وضو"),
        "ghusl" to listOf("গোসল", "غسل"),
        "gosol" to listOf("গোসল", "غسل"),
        "dua" to listOf("দোয়া", "دعا"),
        "duaa" to listOf("দোয়া", "دعا"),
        "wazifa" to listOf("ওজিফা", "ওযীফা", "وظیفہ"),
        "ojifa" to listOf("ওজিফা", "ওযীফা", "وظیفہ"),
        "rizq" to listOf("রিজিক", "রিযিক", "رزق"),
        "risq" to listOf("রিজিক", "রিযিক", "رزق"),
        "roza" to listOf("রোজা", "রোযা", "روزہ"),
        "ramadan" to listOf("রমজান", "রমযান", "رمضان"),
        "ramzan" to listOf("রমজান", "রমযান", "رمضان"),
        "qaza" to listOf("কাজা", "কাযা", "قضا"),
        "kaza" to listOf("কাজা", "কাযা", "قضا"),
        "hajj" to listOf("হজ", "হজ্জ", "حج"),
        "zakat" to listOf("জাকাত", "যাকাত", "زکوۃ"),
        "bahar" to listOf("বাহারে", "بہار"),
        "shariat" to listOf("শরিয়ত", "শরীয়ত", "شریعت"),
        "taharah" to listOf("তাহারত", "তাহারাত", "طہارت"),
        "taharat" to listOf("তাহারত", "তাহারাত", "طہارت"),
        "napak" to listOf("নাপাক", "ناپاک"),
        "kapray" to listOf("কাপড়", "کپڑے"),
        "shifa" to listOf("শিফা", "শফা", "شفا"),
        "jadu" to listOf("জাদু", "যাদু", "جادو"),
        "nazar" to listOf("নজর", "বদনজর", "نظر"),
        "meraj" to listOf("মেরাজ", "মিরাজ", "রজব", "معراج"),
        "miraj" to listOf("মেরাজ", "মিরাজ", "রজব", "معراج"),
        "rajab" to listOf("রজব", "মেরাজ", "رجب"),
        "shaban" to listOf("শাবান", "শবে বরাত", "شعبان"),
        "barat" to listOf("শবে বরাত", "শাবান", "برات"),
        "shawwal" to listOf("শাওয়াল", "ছয় রোযা", "شوال"),
        "ashura" to listOf("আশুরা", "মুহাররম", "عاشورہ"),
        "muharram" to listOf("মুহাররম", "আশুরা", "محرم"),
        "safar" to listOf("সফর", "صفر"),
        "zilhajj" to listOf("যিলহজ", "কুরবানী", "আরাফা", "ذو الحجہ"),
        "arafah" to listOf("আরাফা", "যিলহজ", "عرفہ"),
        "qurbani" to listOf("কুরবানী", "কোরবানী", "قربانی"),
        "khatm" to listOf("খতমে", "খতম", "ختم"),
        "khatme" to listOf("খতমে", "খতম", "ختم"),
        "qadir" to listOf("কাদেরীয়া", "কাদেরী", "গাউছিয়া", "قادریہ"),
        "qadiriyyah" to listOf("খতমে কাদেরীয়া", "কাদেরীয়া", "গাউছিয়া", "ختم قادریہ"),
        "qadiri" to listOf("কাদেরীয়া", "কাদেরী", "قادری"),
        "ghaus" to listOf("গাউছিয়া", "গাউসুল আযম", "غوث"),
        "ghausiyyah" to listOf("গাউছিয়া", "ক্বসিদায়ে গাউছিয়া", "غوثیہ"),
        "khajegan" to listOf("খতমে খাজেগান", "খাজেগান", "خواجگان"),
        "panj" to listOf("পাঞ্জেসূরা", "মাদানী পাঞ্জেসূরা", "پنج سورہ"),
        "panjesura" to listOf("পাঞ্জেসূরা", "মাদানী পাঞ্জেসূরা", "پنج سورہ"),
        "qasida" to listOf("ক্বসিদা", "ক্বসিদায়ে গাউছিয়া", "قصیدہ"),
        "durood" to listOf("দরূদ", "দরূদে", "درود"),
        "tahajjud" to listOf("তাহাজ্জুদ", "تہجد"),
        "ishraq" to listOf("ইশরাক", "اشراق"),
        "chasht" to listOf("চাশত", "چاشت"),
        "awwabin" to listOf("আওয়াবীন", "اوابین"),
        "hajat" to listOf("হাজত", "সালাতুল হাজত", "حاجت"),
        "tasbih" to listOf("তাসবীহ", "সালাতুত তাসবীহ", "تسبیح"),
        "istikhara" to listOf("ইস্তিখারা", "استخارہ"),
        "nafil" to listOf("নফল", "نفل"),
        "rakaat" to listOf("রাকাত", "رکعت"),
        "janaza" to listOf("জানাযা", "জানাজা", "جنازہ"),
        "tabiz" to listOf("তাবীয", "নকশ", "تعویذ"),
        "taweez" to listOf("তাবীয", "নকশ", "تعویذ"),
        "naqsh" to listOf("নকশ", "তাবীয", "نقش"),
        "fever" to listOf("জ্বর", "বুখার", "بخار"),
        "headache" to listOf("মাথা ব্যথা", "মাথা", "سر درد"),
        "sleep" to listOf("ঘুম", "স্বপ্ন", "نیند"),
        "debt" to listOf("ঋণ", "দেনা", "قرض"),
        "yasin" to listOf("ইয়াসীন", "يس"),
        "yaseen" to listOf("ইয়াসীন", "يس")
    )


    fun normalizeForFuzzy(raw: String): String {
        if (raw.isBlank()) return ""
        var s = raw.lowercase()
            .replace(ARABIC_URDU_DIACRITICS, "")
            // Bangla composed/decomposed unification
            .replace("য়", "য়")
            .replace("ড়", "ড়")
            .replace("ঢ়", "ঢ়")
            .replace("ড়", "ড়")
            // Arabic & Urdu script unification
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ہ', 'ه')
            .replace('ھ', 'ه')
            .replace('ى', 'ي')
            .replace('ی', 'ي')
            .replace('ک', 'ك')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')

        for ((variant, canonical) in BANGLA_TERM_CANON) {
            if (s.contains(variant)) s = s.replace(variant, canonical)
        }
        return s.trim()
    }

    /**
     * Produces a phonetic skeleton for Bangla so common spelling confusions
     * (like শ/ষ/স, য/জ/ঝ, ণ/ন, ী/ি, ূ/ু) match reliably.
     */
    fun phoneticSkeleton(raw: String): String {
        val norm = normalizeForFuzzy(raw)
        if (norm.isEmpty()) return ""
        val sb = StringBuilder(norm.length)
        var prev = '\u0000'
        for (ch in norm) {
            val mapped = when (ch) {
                'য', 'ঝ' -> 'জ'
                'শ', 'ষ' -> 'স'
                'ণ' -> 'ন'
                'ী' -> 'ি'
                'ূ' -> 'ু'
                'ড়', 'ঢ়' -> 'র'
                'য়' -> 'য'
                'ঁ', '্' -> continue
                else -> ch
            }
            if (mapped != prev) {
                sb.append(mapped)
                prev = mapped
            }
        }
        return sb.toString()
    }

    fun tokenize(raw: String): List<String> =
        normalizeForFuzzy(raw)
            .split(TOKEN_SPLIT_REGEX)
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinct()

    /**
     * Expands a raw user query into normalized tokens, Bangla stems, plus English/Banglish Islamic aliases.
     */
    fun expandQueryTokens(rawQuery: String): List<String> {
        val base = tokenize(rawQuery)
        val out = LinkedHashSet<String>()
        for (tok in base) {
            out.add(tok)
            val stem = stripBanglaSuffix(tok)
            if (stem.length >= 2) out.add(stem)
            TRANSLITERATION_ALIASES[tok]?.forEach { alias ->
                out.add(normalizeForFuzzy(alias))
            }
            TRANSLITERATION_ALIASES[stem]?.forEach { alias ->
                out.add(normalizeForFuzzy(alias))
            }
            val skel = phoneticSkeleton(stem)
            if (skel.length >= 3) out.add(skel)
        }
        return out.toList()
    }

    /**
     * Returns bounded Damerau-Levenshtein edit distance (capped at maxDist + 1 for speed).
     */
    fun boundedEditDistance(a: String, b: String, maxDist: Int = 2): Int {
        if (a == b) return 0
        val n = a.length
        val m = b.length
        if (abs(n - m) > maxDist) return maxDist + 1
        if (n == 0) return m
        if (m == 0) return n

        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in 0..n) dp[i][0] = i
        for (j in 0..m) dp[0][j] = j

        for (i in 1..n) {
            var rowMin = Int.MAX_VALUE
            for (j in 1..m) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var value = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    value = min(value, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = value
                if (value < rowMin) rowMin = value
            }
            if (rowMin > maxDist) return maxDist + 1
        }
        return dp[n][m]
    }

    /**
     * Scores how well a query matches a candidate item text (title, full body, arabic, source, keywords).
     * Returns 0 if no meaningful match is found.
     */
    fun scoreCandidate(
        rawQuery: String,
        title: String,
        body: String,
        arabic: String = "",
        source: String = "",
        keywords: List<String> = emptyList()
    ): Int {
        val normQuery = normalizeForFuzzy(rawQuery)
        if (normQuery.length < 2) return 0

        val normTitle = normalizeForFuzzy(title)
        val normSource = normalizeForFuzzy(source)
        val normKeywords = normalizeForFuzzy(keywords.joinToString(" "))
        val normArabic = normalizeForFuzzy(arabic)
        val normBody = normalizeForFuzzy(if (body.length > 16_000) body.take(16_000) else body)

        var score = 0
        if (normTitle.contains(normQuery)) score += 90
        if (normKeywords.contains(normQuery)) score += 60
        if (normSource.contains(normQuery)) score += 45
        if (normArabic.contains(normQuery)) score += 50
        if (normBody.contains(normQuery)) score += 35

        val queryTokens = tokenize(rawQuery)
        val stemmedTokens = queryTokens.map { stripBanglaSuffix(it) }.filter { it.length >= 2 }
        val aliasExtras = (queryTokens + stemmedTokens).flatMap { tok ->
            TRANSLITERATION_ALIASES[tok].orEmpty().map { normalizeForFuzzy(it) }
        }
        val effectiveTokens = (queryTokens + stemmedTokens + aliasExtras).distinct()
        if (effectiveTokens.isEmpty()) return score

        val metaCombined = "$normTitle $normKeywords $normSource $normArabic"
        val docHeadCombined = "$metaCombined ${normBody.take(2400)}"
        val docPhonetic = phoneticSkeleton(docHeadCombined)
        val bodyPhonetic by lazy { if (normBody.length > 2400) phoneticSkeleton(normBody.take(10_000)) else "" }
        val docWords by lazy {
            docHeadCombined.split(TOKEN_SPLIT_REGEX).filter { it.length >= 3 }.take(220).distinct()
        }

        var matchedTokens = 0
        for (tok in effectiveTokens) {
            when {
                normTitle.contains(tok) -> {
                    score += 38
                    matchedTokens++
                }
                normKeywords.contains(tok) -> {
                    score += 28
                    matchedTokens++
                }
                normArabic.contains(tok) || normSource.contains(tok) -> {
                    score += 24
                    matchedTokens++
                }
                normBody.contains(tok) -> {
                    score += 18
                    matchedTokens++
                }
                else -> {
                    val tokSkel = phoneticSkeleton(tok)
                    if (tokSkel.length >= 3 && (docPhonetic.contains(tokSkel) || (bodyPhonetic.isNotEmpty() && bodyPhonetic.contains(tokSkel)))) {
                        score += 16
                        matchedTokens++
                    } else if (tok.length >= 4) {
                        val maxDist = if (tok.length >= 7) 2 else 1
                        val hit = docWords.firstOrNull { w ->
                            abs(w.length - tok.length) <= maxDist &&
                                boundedEditDistance(tok, w, maxDist) <= maxDist
                        }
                        if (hit != null) {
                            score += if (boundedEditDistance(tok, hit, maxDist) == 1) 14 else 10
                            matchedTokens++
                        }
                    }
                }
            }
        }

        if (matchedTokens == 0) return 0
        if (matchedTokens >= queryTokens.size) score += 20
        return score
    }
}
