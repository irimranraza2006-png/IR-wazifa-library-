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
        "শেফা" to "শিফা"
    )

    private val TRANSLITERATION_ALIASES: Map<String, List<String>> = mapOf(
        "namaz" to listOf("নামাজ", "নামায", "نماز"),
        "salah" to listOf("নামাজ", "নামায", "نماز"),
        "salat" to listOf("নামাজ", "নামায", "نماز"),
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
        "nazar" to listOf("নজর", "বদনজর", "نظر")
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
     * Expands a raw user query into normalized tokens plus English/Banglish Islamic aliases.
     */
    fun expandQueryTokens(rawQuery: String): List<String> {
        val base = tokenize(rawQuery)
        val out = LinkedHashSet<String>()
        for (tok in base) {
            out.add(tok)
            TRANSLITERATION_ALIASES[tok]?.forEach { alias ->
                out.add(normalizeForFuzzy(alias))
            }
            val skel = phoneticSkeleton(tok)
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
     * Scores how well a query matches a candidate item text (title, body, arabic, source, keywords).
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
        val normBodyHead = normalizeForFuzzy(body.take(1200))

        var score = 0
        if (normTitle.contains(normQuery)) score += 90
        if (normKeywords.contains(normQuery)) score += 60
        if (normSource.contains(normQuery)) score += 45
        if (normArabic.contains(normQuery)) score += 50
        if (normBodyHead.contains(normQuery)) score += 35

        val queryTokens = tokenize(rawQuery)
        val aliasExtras = queryTokens.flatMap { tok ->
            TRANSLITERATION_ALIASES[tok].orEmpty().map { normalizeForFuzzy(it) }
        }
        val effectiveTokens = (queryTokens + aliasExtras).distinct()
        if (effectiveTokens.isEmpty()) return score

        val docCombined = "$normTitle $normKeywords $normSource $normArabic $normBodyHead"
        val docPhonetic = phoneticSkeleton(docCombined)
        val docWords by lazy {
            docCombined.split(TOKEN_SPLIT_REGEX).filter { it.length >= 3 }.take(180).distinct()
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
                normBodyHead.contains(tok) -> {
                    score += 18
                    matchedTokens++
                }
                else -> {
                    val tokSkel = phoneticSkeleton(tok)
                    if (tokSkel.length >= 3 && docPhonetic.contains(tokSkel)) {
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
        if (matchedTokens == queryTokens.size) score += 20
        return score
    }
}
