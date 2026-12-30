package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.AppUpdateInfo
import com.example.data.model.LocalizedText
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranJuzMeta
import com.example.data.model.QuranLastRead
import com.example.data.model.QuranParaTranslationBundle
import com.example.data.model.QuranSearchResult
import com.example.data.model.QuranSurahTafsirIntro
import com.example.data.model.QuranTafsirEntry
import com.example.data.model.QuranTapTranslationResult
import com.example.data.model.QuranTranslatedAyah
import com.example.data.model.QuranTranslationSurahMeta
import com.example.data.model.QuranVerse
import com.example.i18n.formatDigits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

class QuranRepository(private val context: Context) {

    companion object {
        private const val VERSION_JSON_URL =
            "https://raw.githubusercontent.com/irimranraza2006-png/IR-wazifa-library-/update-manifest/content/version.json"
        private const val GITHUB_LATEST_RELEASE_URL =
            "https://api.github.com/repos/irimranraza2006-png/IR-wazifa-library-/releases/latest"
        private const val FALLBACK_RELEASES_PAGE =
            "https://github.com/irimranraza2006-png/IR-wazifa-library-/releases/latest"
        private const val TAG = "QuranRepository"
        private val PARA_FILE_REGEX = Regex("""para_(\d{2})\.json(?:\.gz)?""")
        private val VERSION_CODE_REGEX = Regex("""versionCode\s*=\s*(\d+)""", RegexOption.IGNORE_CASE)
        private val BUILD_NUMBER_REGEX = Regex("""build\s*#(\d+)""", RegexOption.IGNORE_CASE)
        private val TAG_PATCH_REGEX = Regex("""v?1\.5\.(\d+)""", RegexOption.IGNORE_CASE)
        private val TAG_V28_PATCH_REGEX = Regex("""v?2\.8\.(\d+)""", RegexOption.IGNORE_CASE)
        private const val MAX_JUZ_CACHE = 6
        private const val MAX_TRANSLATION_CACHE = 6
        private const val MAX_TAFSIR_JILD_CACHE = 3
    }

    private data class TafsirJildData(
        val byKey: Map<String, QuranTafsirEntry>,
        val surahIntros: Map<Int, QuranSurahTafsirIntro>
    )

    private val stateFile = File(context.filesDir, "quran_user_state.json")

    private val _chapters = MutableStateFlow<List<QuranChapter>>(emptyList())
    val chaptersFlow: StateFlow<List<QuranChapter>> = _chapters.asStateFlow()

    private val _juzMeta = MutableStateFlow<List<QuranJuzMeta>>(emptyList())
    val juzMetaFlow: StateFlow<List<QuranJuzMeta>> = _juzMeta.asStateFlow()

    private val _lastRead = MutableStateFlow<QuranLastRead?>(null)
    val lastReadFlow: StateFlow<QuranLastRead?> = _lastRead.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<QuranBookmark>>(emptyList())
    val bookmarksFlow: StateFlow<List<QuranBookmark>> = _bookmarks.asStateFlow()

    private val _khatamParas = MutableStateFlow<Set<Int>>(emptySet())
    val khatamParasFlow: StateFlow<Set<Int>> = _khatamParas.asStateFlow()

    private val _syncedTranslationParas = MutableStateFlow<Set<Int>>(emptySet())
    val syncedTranslationParasFlow: StateFlow<Set<Int>> = _syncedTranslationParas.asStateFlow()

    private val _availableTranslationSurahs = MutableStateFlow<Map<Int, IntRange>>(emptyMap())
    val availableTranslationSurahsFlow: StateFlow<Map<Int, IntRange>> = _availableTranslationSurahs.asStateFlow()

    private val cacheLock = Any()
    private val juzCache = object : LinkedHashMap<Int, List<QuranVerse>>(MAX_JUZ_CACHE + 1, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, List<QuranVerse>>?): Boolean =
            size > MAX_JUZ_CACHE
    }
    private val translationBundleCache =
        object : LinkedHashMap<Int, QuranParaTranslationBundle>(MAX_TRANSLATION_CACHE + 1, 0.75f, true) {
            override fun removeEldestEntry(
                eldest: MutableMap.MutableEntry<Int, QuranParaTranslationBundle>?
            ): Boolean = size > MAX_TRANSLATION_CACHE
        }
    private val tafsirJildCache =
        object : LinkedHashMap<Int, TafsirJildData>(MAX_TAFSIR_JILD_CACHE + 1, 0.75f, true) {
            override fun removeEldestEntry(
                eldest: MutableMap.MutableEntry<Int, TafsirJildData>?
            ): Boolean = size > MAX_TAFSIR_JILD_CACHE
        }

    suspend fun initialize() = withContext(Dispatchers.IO) {
        if (_chapters.value.isEmpty()) {
            val raw = context.assets.open("quran/meta.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(raw)

            val chArr = root.getJSONArray("chapters")
            val chList = buildList {
                for (i in 0 until chArr.length()) {
                    val o = chArr.getJSONObject(i)
                    val juzArr = o.getJSONArray("juzs")
                    val juzNums = buildList {
                        for (j in 0 until juzArr.length()) add(juzArr.getInt(j))
                    }
                    add(
                        QuranChapter(
                            id = o.getInt("id"),
                            arabicName = o.getString("ar"),
                            englishName = o.getString("en"),
                            banglaName = o.getString("bn"),
                            urduName = o.getString("ur"),
                            meaningEn = o.optString("meaningEn", ""),
                            meaningBn = o.optString("meaningBn", ""),
                            meaningUr = o.optString("meaningUr", ""),
                            ayahCount = o.getInt("ayahs"),
                            isMakki = o.optBoolean("makki", true),
                            hasBismillahPre = o.optBoolean("bismillah", true),
                            startJuz = o.getInt("startJuz"),
                            startPage = o.getInt("startPage"),
                            juzNumbers = juzNums
                        )
                    )
                }
            }
            _chapters.value = chList

            val juzArr = root.getJSONArray("juzs")
            val jList = buildList {
                for (i in 0 until juzArr.length()) {
                    val o = juzArr.getJSONObject(i)
                    add(
                        QuranJuzMeta(
                            juz = o.getInt("juz"),
                            arabicName = o.getString("ar"),
                            banglaName = o.getString("bn"),
                            urduName = o.getString("ur"),
                            englishName = o.getString("en"),
                            startPage = o.getInt("startPage"),
                            endPage = o.getInt("endPage"),
                            startKey = o.getString("startKey"),
                            endKey = o.getString("endKey"),
                            ayahCount = o.getInt("ayahCount")
                        )
                    )
                }
            }
            _juzMeta.value = jList
        }
        loadLocalUserState()
        refreshAvailableTranslationsFast()
    }

    suspend fun loadJuzVerses(juzNumber: Int): List<QuranVerse> = withContext(Dispatchers.IO) {
        val safeJuz = juzNumber.coerceIn(1, 30)
        synchronized(cacheLock) { juzCache[safeJuz] }?.let { return@withContext it }
        val fileName = "quran/juz_%02d.json".format(safeJuz)
        val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        val arr = root.getJSONArray("verses")
        val verses = buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    QuranVerse(
                        verseKey = o.getString("k"),
                        surahNumber = o.getInt("s"),
                        ayahNumber = o.getInt("a"),
                        pageNumber = o.getInt("p"),
                        juzNumber = safeJuz,
                        textIndoPak = o.getString("t")
                    )
                )
            }
        }
        synchronized(cacheLock) { juzCache[safeJuz] = verses }
        verses
    }

    suspend fun loadSurahVerses(surahNumber: Int): List<QuranVerse> = withContext(Dispatchers.IO) {
        val chapter = _chapters.value.firstOrNull { it.id == surahNumber } ?: return@withContext emptyList()
        buildList {
            for (j in chapter.juzNumbers) {
                val juzVerses = loadJuzVerses(j)
                addAll(juzVerses.filter { it.surahNumber == surahNumber })
            }
        }
    }

    /**
     * Loads complete physical 15-line Mushaf pages for a Juz (1..30), including verses
     * on Juz-boundary shared pages from adjacent Juz files so no page is half-empty.
     */
    suspend fun loadMushafVersesForJuz(juzNumber: Int): List<QuranVerse> = withContext(Dispatchers.IO) {
        if (_juzMeta.value.isEmpty()) initialize()
        val safeJuz = juzNumber.coerceIn(1, 30)
        val meta = _juzMeta.value.firstOrNull { it.juz == safeJuz } ?: return@withContext loadJuzVerses(safeJuz)
        val pageRange = meta.startPage..meta.endPage
        val juzScanRange = (safeJuz - 1).coerceAtLeast(1)..(safeJuz + 1).coerceAtMost(30)
        val seenKeys = HashSet<String>()
        buildList {
            for (j in juzScanRange) {
                for (v in loadJuzVerses(j)) {
                    if (v.pageNumber in pageRange && seenKeys.add(v.verseKey)) {
                        add(v)
                    }
                }
            }
        }.sortedWith(compareBy<QuranVerse>({ it.pageNumber }, { it.surahNumber }, { it.ayahNumber }))
    }

    /**
     * Loads complete physical 15-line Mushaf pages covering a Surah, including co-located
     * Surahs sharing the same physical Mushaf pages (e.g., pages 602-604 in Para 30).
     */
    suspend fun loadMushafVersesForSurah(surahNumber: Int): List<QuranVerse> = withContext(Dispatchers.IO) {
        if (_chapters.value.isEmpty()) initialize()
        val chapter = _chapters.value.firstOrNull { it.id == surahNumber } ?: return@withContext emptyList()
        val surahVerses = loadSurahVerses(surahNumber)
        if (surahVerses.isEmpty()) return@withContext emptyList()
        val minPage = surahVerses.minOf { it.pageNumber }
        val maxPage = surahVerses.maxOf { it.pageNumber }
        val minJuz = (chapter.juzNumbers.minOrNull() ?: 1) - 1
        val maxJuz = (chapter.juzNumbers.maxOrNull() ?: 30) + 1
        val juzScanRange = minJuz.coerceAtLeast(1)..maxJuz.coerceAtMost(30)
        val seenKeys = HashSet<String>()
        buildList {
            for (j in juzScanRange) {
                for (v in loadJuzVerses(j)) {
                    if (v.pageNumber in minPage..maxPage && seenKeys.add(v.verseKey)) {
                        add(v)
                    }
                }
            }
        }.sortedWith(compareBy<QuranVerse>({ it.pageNumber }, { it.surahNumber }, { it.ayahNumber }))
    }

    /**
     * Loads a bundled Kanz-ul-Iman translation + Sirat-ul-Jinan Tafsir bundle lazily for a single Para (1..30).
     * Only the single 3-Para Tafsir Jild containing [para] is read on demand.
     */
    suspend fun loadTranslationBundleForPara(para: Int): QuranParaTranslationBundle? = withContext(Dispatchers.IO) {
        if (para !in 1..30) return@withContext null
        synchronized(cacheLock) { translationBundleCache[para] }?.let { return@withContext it }
        val raw = readTranslationParaJson(para) ?: return@withContext null
        val tafsirJild = loadTafsirJild(jildForPara(para))
        val parsed = runCatching { parseTranslationBundle(para, JSONObject(raw), tafsirJild) }.getOrNull()
        if (parsed != null) {
            synchronized(cacheLock) { translationBundleCache[para] = parsed }
        }
        parsed
    }

    /**
     * Combines all bundled Kanz-ul-Iman Para bundles that contain [surahId], loading only relevant Jilds lazily.
     */
    suspend fun loadTranslationBundleForSurah(surahId: Int): QuranParaTranslationBundle? = withContext(Dispatchers.IO) {
        if (_chapters.value.isEmpty()) initialize()
        val chapter = _chapters.value.firstOrNull { it.id == surahId } ?: return@withContext null
        val matchingBundles = chapter.juzNumbers.mapNotNull { juz ->
            loadTranslationBundleForPara(juz)
        }
        if (matchingBundles.isEmpty()) return@withContext null

        val surahMetas = matchingBundles.flatMap { it.surahs }.filter { it.surahNumber == surahId }
        val ayahs = matchingBundles.flatMap { it.ayahs }.filter { it.surahNumber == surahId }
        if (ayahs.isEmpty()) return@withContext null

        val firstMeta = surahMetas.firstOrNull()
        val sortedAyahs = ayahs.sortedBy { it.ayahNumber }
        val minAyah = sortedAyahs.first().ayahNumber
        val maxAyah = sortedAyahs.last().ayahNumber
        val isComplete = sortedAyahs.size >= chapter.ayahCount && minAyah == 1 && maxAyah == chapter.ayahCount
        val dynamicMeta = LocalizedText(
            bn = buildString {
                append(if (chapter.isMakki) "মক্কী" else "মাদানী")
                append(" | আয়াত: ")
                if (isComplete) {
                    append(formatDigits(chapter.ayahCount, AppLanguage.BANGLA))
                } else {
                    append("${formatDigits(minAyah, AppLanguage.BANGLA)}–${formatDigits(maxAyah, AppLanguage.BANGLA)} / ${formatDigits(chapter.ayahCount, AppLanguage.BANGLA)}")
                }
            },
            ur = buildString {
                append(if (chapter.isMakki) "مکی" else "مدنی")
                append(" | آیات: ")
                if (isComplete) {
                    append(formatDigits(chapter.ayahCount, AppLanguage.URDU))
                } else {
                    append("${formatDigits(minAyah, AppLanguage.URDU)}–${formatDigits(maxAyah, AppLanguage.URDU)} / ${formatDigits(chapter.ayahCount, AppLanguage.URDU)}")
                }
            },
            en = buildString {
                append(if (chapter.isMakki) "Makki" else "Madani")
                append(" | Verses: ")
                if (isComplete) {
                    append(chapter.ayahCount)
                } else {
                    append("$minAyah–$maxAyah / ${chapter.ayahCount}")
                }
            }
        )
        val startJildTafsir = loadTafsirJild(jildForPara(chapter.startJuz))
        val mergedMeta = (firstMeta ?: QuranTranslationSurahMeta(
            surahNumber = surahId,
            headerTitle = LocalizedText(
                bn = chapter.banglaName,
                ur = chapter.urduName,
                en = chapter.englishName
            ),
            headerMeta = dynamicMeta,
            bismillahArabic = "",
            bismillahTranslation = LocalizedText.Empty,
            shanENuzul = LocalizedText.Empty,
            tafsirIntro = startJildTafsir.surahIntros[surahId]
        )).copy(
            headerMeta = dynamicMeta,
            tafsirIntro = firstMeta?.tafsirIntro ?: startJildTafsir.surahIntros[surahId]
        )

        QuranParaTranslationBundle(
            para = chapter.startJuz,
            source = matchingBundles.first().source,
            surahs = listOf(mergedMeta),
            ayahs = sortedAyahs
        )
    }

    /**
     * Looks up Kanz-ul-Iman translation + Shan-e-Nuzul + Tafsir for a tapped Ayah in the 15-line Quran Sharif.
     * Cleanly handles Surah Al-Fatihah's Hanafi/Indo-Pak verse numbering vs standard 7-ayah Mushaf numbering.
     */
    suspend fun lookupTapTranslation(verse: QuranVerse, language: AppLanguage): QuranTapTranslationResult =
        withContext(Dispatchers.IO) {
            val bundle = loadTranslationBundleForPara(verse.juzNumber)
                ?: return@withContext QuranTapTranslationResult(
                    surahNumber = verse.surahNumber,
                    ayahNumber = verse.ayahNumber,
                    juzNumber = verse.juzNumber,
                    arabicText = verse.textIndoPak,
                    translationText = null,
                    shanENuzulText = null,
                    sourceLabel = "",
                    isAvailable = false
                )

            val jildTafsir = loadTafsirJild(jildForPara(verse.juzNumber))
            val sourceLabel = bundle.source.get(language)
            if (verse.surahNumber == 1) {
                val fatihahMeta = bundle.surahs.firstOrNull { it.surahNumber == 1 }
                val ayahsByNum = bundle.ayahs.filter { it.surahNumber == 1 }.associateBy { it.ayahNumber }
                return@withContext when (verse.ayahNumber) {
                    1 -> QuranTapTranslationResult(
                        surahNumber = 1,
                        ayahNumber = 1,
                        juzNumber = 1,
                        arabicText = fatihahMeta?.bismillahArabic?.ifBlank { verse.textIndoPak } ?: verse.textIndoPak,
                        translationText = fatihahMeta?.bismillahTranslation?.get(language)?.takeIf { it.isNotBlank() },
                        shanENuzulText = fatihahMeta?.shanENuzul?.get(language)?.takeIf { it.isNotBlank() },
                        sourceLabel = sourceLabel,
                        isAvailable = true,
                        tafsir = jildTafsir.surahIntros[1]?.let { intro ->
                            QuranTafsirEntry(
                                surahNumber = 1,
                                fromAyah = 0,
                                toAyah = 0,
                                text = intro.text,
                                source = intro.source
                            )
                        }
                    )
                    in 2..6 -> {
                        val ki = ayahsByNum[verse.ayahNumber - 1]
                        QuranTapTranslationResult(
                            surahNumber = 1,
                            ayahNumber = verse.ayahNumber,
                            juzNumber = 1,
                            arabicText = ki?.arabic?.ifBlank { verse.textIndoPak } ?: verse.textIndoPak,
                            translationText = ki?.translation?.get(language)?.takeIf { it.isNotBlank() },
                            shanENuzulText = ki?.shanENuzul?.get(language)?.takeIf { it.isNotBlank() },
                            sourceLabel = sourceLabel,
                            isAvailable = ki != null,
                            tafsir = ki?.tafsir ?: jildTafsir.byKey["1:${verse.ayahNumber - 1}"]
                        )
                    }
                    else -> {
                        val a6 = ayahsByNum[6]
                        val a7 = ayahsByNum[7]
                        val combinedTr = listOfNotNull(
                            a6?.translation?.get(language)?.takeIf { it.isNotBlank() },
                            a7?.translation?.get(language)?.takeIf { it.isNotBlank() }
                        ).joinToString(" ")
                        val shan = listOfNotNull(
                            a6?.shanENuzul?.get(language)?.takeIf { it.isNotBlank() },
                            a7?.shanENuzul?.get(language)?.takeIf { it.isNotBlank() }
                        ).joinToString("\n")
                        val t6 = a6?.tafsir ?: jildTafsir.byKey["1:6"]
                        val t7 = a7?.tafsir ?: jildTafsir.byKey["1:7"]
                        val combinedTafsir = when {
                            t6 != null && t7 != null -> QuranTafsirEntry(
                                surahNumber = 1,
                                fromAyah = 6,
                                toAyah = 7,
                                text = LocalizedText(
                                    bn = listOf(t6.text.bn, t7.text.bn).filter { it.isNotBlank() }.joinToString("\n\n"),
                                    ur = listOf(t6.text.ur, t7.text.ur).filter { it.isNotBlank() }.joinToString("\n\n"),
                                    en = listOf(t6.text.en, t7.text.en).filter { it.isNotBlank() }.joinToString("\n\n")
                                ),
                                source = t7.source
                            )
                            else -> t7 ?: t6
                        }
                        QuranTapTranslationResult(
                            surahNumber = 1,
                            ayahNumber = verse.ayahNumber,
                            juzNumber = 1,
                            arabicText = verse.textIndoPak,
                            translationText = combinedTr.takeIf { it.isNotBlank() },
                            shanENuzulText = shan.takeIf { it.isNotBlank() },
                            sourceLabel = sourceLabel,
                            isAvailable = combinedTr.isNotBlank(),
                            tafsir = combinedTafsir
                        )
                    }
                }
            }

            var matchedBundle = bundle
            var match = bundle.ayahs.firstOrNull {
                it.surahNumber == verse.surahNumber && it.ayahNumber == verse.ayahNumber
            }
            if (match == null) {
                for (adjPara in listOf(verse.juzNumber + 1, verse.juzNumber - 1)) {
                    val adjBundle = loadTranslationBundleForPara(adjPara) ?: continue
                    val adjMatch = adjBundle.ayahs.firstOrNull {
                        it.surahNumber == verse.surahNumber && it.ayahNumber == verse.ayahNumber
                    }
                    if (adjMatch != null) {
                        matchedBundle = adjBundle
                        match = adjMatch
                        break
                    }
                }
            }
            if (match == null) {
                return@withContext QuranTapTranslationResult(
                    surahNumber = verse.surahNumber,
                    ayahNumber = verse.ayahNumber,
                    juzNumber = verse.juzNumber,
                    arabicText = verse.textIndoPak,
                    translationText = null,
                    shanENuzulText = null,
                    sourceLabel = sourceLabel,
                    isAvailable = false
                )
            }
            val matchedJild = if (matchedBundle.para == verse.juzNumber) {
                jildTafsir
            } else {
                loadTafsirJild(jildForPara(matchedBundle.para))
            }
            QuranTapTranslationResult(
                surahNumber = verse.surahNumber,
                ayahNumber = verse.ayahNumber,
                juzNumber = matchedBundle.para,
                arabicText = match.arabic.ifBlank { verse.textIndoPak },
                translationText = match.translation.get(language).takeIf { it.isNotBlank() },
                shanENuzulText = match.shanENuzul.get(language).takeIf { it.isNotBlank() },
                sourceLabel = matchedBundle.source.get(language).ifBlank { sourceLabel },
                isAvailable = true,
                tafsir = match.tafsir ?: matchedJild.byKey["${verse.surahNumber}:${verse.ayahNumber}"]
            )
        }

    suspend fun saveLastRead(lastRead: QuranLastRead) = withContext(Dispatchers.IO) {
        _lastRead.value = lastRead
        persistLocalUserState()
    }

    suspend fun toggleQuranBookmark(bookmark: QuranBookmark): Boolean = withContext(Dispatchers.IO) {
        val current = _bookmarks.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == bookmark.id }
        val added = if (existingIdx >= 0) {
            current.removeAt(existingIdx)
            false
        } else {
            current.add(0, bookmark)
            true
        }
        _bookmarks.value = current
        persistLocalUserState()
        added
    }

    suspend fun removeQuranBookmark(bookmarkId: String) = withContext(Dispatchers.IO) {
        _bookmarks.value = _bookmarks.value.filterNot { it.id == bookmarkId }
        persistLocalUserState()
    }

    suspend fun toggleKhatamPara(para: Int) = withContext(Dispatchers.IO) {
        if (para !in 1..30) return@withContext
        val next = _khatamParas.value.toMutableSet()
        if (!next.add(para)) {
            next.remove(para)
        }
        _khatamParas.value = next.toSortedSet()
        persistLocalUserState()
    }

    suspend fun resetKhatamProgress() = withContext(Dispatchers.IO) {
        _khatamParas.value = emptySet()
        persistLocalUserState()
    }

    fun exportUserStateJson(): JSONObject = buildUserStateJson()

    suspend fun importUserStateJson(root: JSONObject) = withContext(Dispatchers.IO) {
        applyUserStateJson(root)
        persistLocalUserState()
    }

    /**
     * Memory-safe global search across all 30 Paras for Bengali, Arabic, Urdu, or English keywords
     * in Quran Arabic verses, Kanz-ul-Iman translations, and Tafsir Sirat-ul-Jinan.
     * Streams one Jild (3 Paras) at a time so RAM stays strictly bounded.
     */
    suspend fun searchQuranAndTafsir(
        query: String,
        quranLang: AppLanguage,
        tafsirLang: AppLanguage,
        maxResults: Int = 80
    ): List<QuranSearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        val normArQuery = normalizeArabicForSearch(trimmed)
        val isArabicQuery = normArQuery.length >= 2 && trimmed.any { it.code in 0x0600..0x06FF }
        val results = ArrayList<QuranSearchResult>(maxResults)

        for (jild in 1..10) {
            val jildTafsir = loadTafsirJild(jild)
            val startPara = (jild - 1) * 3 + 1
            val endPara = jild * 3
            for (para in startPara..endPara) {
                val raw = readTranslationParaJson(para) ?: continue
                val root = runCatching { JSONObject(raw) }.getOrNull() ?: continue
                val ayahArr = root.optJSONArray("ayahs") ?: continue
                for (i in 0 until ayahArr.length()) {
                    val o = ayahArr.getJSONObject(i)
                    val surahNum = o.optInt("s", 0)
                    val ayahNum = o.optInt("a", 0)
                    if (surahNum <= 0 || ayahNum <= 0) continue
                    val arabic = o.optString("ar", "")
                    val trObj = o.optJSONObject("tr")
                    val trBn = trObj?.optString("bn", "").orEmpty()
                    val trUr = trObj?.optString("ur", "").orEmpty()
                    val trEn = trObj?.optString("en", "").orEmpty()
                    val tafsirEntry = jildTafsir.byKey["$surahNum:$ayahNum"]
                    val tafsirBn = tafsirEntry?.text?.bn.orEmpty()
                    val tafsirUr = tafsirEntry?.text?.ur.orEmpty()
                    val tafsirEn = tafsirEntry?.text?.en.orEmpty()

                    val matchesTranslationOrTafsir =
                        trBn.contains(trimmed, ignoreCase = true) ||
                            trUr.contains(trimmed, ignoreCase = true) ||
                            trEn.contains(trimmed, ignoreCase = true) ||
                            arabic.contains(trimmed, ignoreCase = true) ||
                            tafsirBn.contains(trimmed, ignoreCase = true) ||
                            tafsirUr.contains(trimmed, ignoreCase = true) ||
                            tafsirEn.contains(trimmed, ignoreCase = true)

                    val matchesNormalizedArabic = isArabicQuery &&
                        normalizeArabicForSearch(arabic).contains(normArQuery)

                    if (matchesTranslationOrTafsir || matchesNormalizedArabic) {
                        val activeTr = when (quranLang) {
                            AppLanguage.BANGLA -> trBn
                            AppLanguage.URDU -> trUr
                            AppLanguage.ENGLISH -> trEn
                        }.ifBlank { trEn.ifBlank { trBn.ifBlank { trUr } } }
                        val rawTafsirForSnippet = tafsirEntry?.resolveForDisplay(tafsirLang)?.first.orEmpty()
                        val snippet = extractSearchSnippet(rawTafsirForSnippet, trimmed)
                        results.add(
                            QuranSearchResult(
                                key = o.optString("k", "$surahNum:$ayahNum"),
                                surahNumber = surahNum,
                                ayahNumber = ayahNum,
                                paraNumber = para,
                                arabicText = arabic,
                                translationText = activeTr,
                                tafsirSnippet = snippet,
                                tafsirEntry = tafsirEntry
                            )
                        )
                        if (results.size >= maxResults) return@withContext results
                    }
                }
            }
        }
        results
    }

    private fun normalizeArabicForSearch(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when {
                ch.code in 0x0610..0x061A ||
                    ch.code in 0x064B..0x065F ||
                    ch.code == 0x0670 ||
                    ch.code in 0x06D6..0x06ED ||
                    ch.code == 0x0640 -> continue
                ch == 'أ' || ch == 'إ' || ch == 'آ' || ch == 'ٱ' || ch == 'ٲ' -> sb.append('ا')
                ch == 'ی' || ch == 'ى' || ch == 'ئ' || ch == 'ے' -> sb.append('ي')
                ch == 'ک' -> sb.append('ك')
                ch == 'ۃ' || ch == 'ة' || ch == 'ہ' || ch == 'ھ' -> sb.append('ه')
                ch == 'ؤ' -> sb.append('و')
                ch.code in 0x0621..0x064A || ch.isWhitespace() -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun extractSearchSnippet(rawText: String, query: String): String? {
        if (rawText.isBlank()) return null
        val clean = rawText.replace(Regex("""\s+"""), " ").trim()
        val idx = clean.indexOf(query, ignoreCase = true)
        if (idx < 0) return clean.take(140) + if (clean.length > 140) "…" else ""
        val start = (idx - 45).coerceAtLeast(0)
        val end = (idx + query.length + 85).coerceAtMost(clean.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < clean.length) "…" else ""
        return "$prefix${clean.substring(start, end).trim()}$suffix"
    }

    /**
     * Checks for a newer APK release using:
     * 1. Rate-limit-free `content/version.json` on GitHub raw CDN (also compatible with legacy v1.2/v1.4 apps),
     * 2. Fallback to GitHub Releases API (`releases/latest`) if needed.
     * Strictly returns null whenever the installed APK is already at or above the remote release so
     * fresh downloads NEVER see a false update popup.
     */
    suspend fun checkForAppUpdate(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        val fromManifest = checkFromVersionManifest()
        if (fromManifest != null) return@withContext fromManifest
        checkFromGitHubLatestRelease()
    }

    private fun isRemoteStrictlyNewer(remoteCode: Int, remoteVersionName: String): Boolean {
        val cleanRemote = remoteVersionName.removePrefix("v").trim()
        val cleanLocal = BuildConfig.VERSION_NAME.removePrefix("v").trim()
        if (remoteCode <= BuildConfig.VERSION_CODE) return false
        if (cleanRemote.isNotBlank() && cleanRemote.equals(cleanLocal, ignoreCase = true)) {
            return false
        }
        return true
    }

    private fun checkFromVersionManifest(): AppUpdateInfo? = runCatching {
        val bustUrl = "$VERSION_JSON_URL?t=${System.currentTimeMillis() / 60_000L}"
        val raw = fetchUrlText(bustUrl) ?: return@runCatching null
        val obj = JSONObject(raw)
        val remoteCode = obj.optInt("latestVersionCode", 0)
        val cleanVersionName = obj.optString("latestVersionName", "$remoteCode").removePrefix("v").trim()
        if (!isRemoteStrictlyNewer(remoteCode, cleanVersionName)) {
            return@runCatching null
        }
        val notesObj = obj.optJSONObject("releaseNotes")
        val notes = if (notesObj != null) {
            LocalizedText(
                bn = notesObj.optString("bn", ""),
                ur = notesObj.optString("ur", ""),
                en = notesObj.optString("en", "")
            )
        } else {
            LocalizedText(
                bn = "IR Wazifa Library-এর নতুন ভার্সন v$cleanVersionName প্রকাশিত হয়েছে। এখনই আপডেট করুন।",
                ur = "IR Wazifa Library کا نیا ورژن v$cleanVersionName دستیاب ہے۔ ابھی اپ ڈیٹ کریں۔",
                en = "A new version (v$cleanVersionName) of IR Wazifa Library is available."
            )
        }
        val downloadUrl = obj.optString("downloadUrl", FALLBACK_RELEASES_PAGE).ifBlank { FALLBACK_RELEASES_PAGE }
        AppUpdateInfo(
            latestVersionCode = remoteCode,
            latestVersionName = cleanVersionName,
            releaseNotes = notes,
            downloadUrl = downloadUrl
        )
    }.getOrNull()

    private fun checkFromGitHubLatestRelease(): AppUpdateInfo? = runCatching {
        val raw = fetchUrlText(GITHUB_LATEST_RELEASE_URL, acceptHeader = "application/vnd.github+json")
            ?: return@runCatching null
        val obj = JSONObject(raw)
        if (obj.optBoolean("draft", false)) return@runCatching null

        val tagName = obj.optString("tag_name", "").trim()
        val body = obj.optString("body", "").trim()
        val htmlUrl = obj.optString("html_url", FALLBACK_RELEASES_PAGE).ifBlank { FALLBACK_RELEASES_PAGE }

        val remoteCode = parseRemoteVersionCode(tagName, body)
        val cleanVersionName = tagName.removePrefix("v").ifBlank { "$remoteCode" }
        if (!isRemoteStrictlyNewer(remoteCode, cleanVersionName)) {
            return@runCatching null
        }

        var apkDownloadUrl: String? = null
        val assetsArr = obj.optJSONArray("assets")
        if (assetsArr != null) {
            for (i in 0 until assetsArr.length()) {
                val asset = assetsArr.getJSONObject(i)
                val assetName = asset.optString("name", "")
                val url = asset.optString("browser_download_url", "")
                if (assetName.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
                    apkDownloadUrl = url
                    break
                }
            }
        }

        val humanChangelog = body
            .lineSequence()
            .map { it.trim() }
            .filter { line ->
                line.isNotBlank() &&
                    !line.startsWith("**") &&
                    !line.startsWith("Latest Android APK build", ignoreCase = true) &&
                    !line.contains("Keystore SHA-256", ignoreCase = true) &&
                    !line.contains("versionCode=", ignoreCase = true)
            }
            .take(4)
            .joinToString("\n")

        val bnNotes = buildString {
            append("IR Wazifa Library-এর নতুন ভার্সন v$cleanVersionName প্রকাশিত হয়েছে। নতুন সুবিধা ও উন্নতি পেতে এখনই আপডেট করুন।")
            if (humanChangelog.isNotBlank()) {
                append("\n\n")
                append(humanChangelog)
            }
        }
        val urNotes = buildString {
            append("IR Wazifa Library کا نیا ورژن v$cleanVersionName دستیاب ہے۔ نئی خصوصیات اور بہتری کے لیے ابھی اپ ڈیٹ کریں۔")
            if (humanChangelog.isNotBlank()) {
                append("\n\n")
                append(humanChangelog)
            }
        }
        val enNotes = buildString {
            append("A new version (v$cleanVersionName) of IR Wazifa Library is available. Update now for the latest improvements and fixes.")
            if (humanChangelog.isNotBlank()) {
                append("\n\n")
                append(humanChangelog)
            }
        }

        AppUpdateInfo(
            latestVersionCode = remoteCode,
            latestVersionName = cleanVersionName,
            releaseNotes = LocalizedText(
                bn = bnNotes,
                ur = urNotes,
                en = enNotes
            ),
            downloadUrl = apkDownloadUrl ?: htmlUrl
        )
    }.getOrNull()

    private fun parseRemoteVersionCode(tagName: String, body: String): Int {
        // Explicit machine-readable versionCode marker written by GitHub Actions
        VERSION_CODE_REGEX.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { code ->
            return code
        }
        // GitHub workflow writes: "build #<AUTO_VERSION_CODE>" where AUTO_VERSION_CODE is ALREADY (10 + run_number)
        BUILD_NUMBER_REGEX.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { code ->
            return code
        }
        // Tag pattern from workflow: v2.8.<run_number> where versionCode = 200 + run_number
        TAG_V28_PATCH_REGEX.find(tagName)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { patch ->
            return 200 + patch
        }
        // Legacy tag pattern: v1.5.<run_number> where versionCode = 10 + run_number
        TAG_PATCH_REGEX.find(tagName)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { patch ->
            return 10 + patch
        }
        // Fallback: compare semver parts against current BuildConfig.VERSION_NAME
        if (tagName.isNotBlank() && isNewerSemver(tagName.removePrefix("v"), BuildConfig.VERSION_NAME)) {
            return BuildConfig.VERSION_CODE + 1
        }
        return 0
    }

    private fun isNewerSemver(remote: String, local: String): Boolean {
        val rParts = remote.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val lParts = local.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r != l) return r > l
        }
        return false
    }

    private fun jildForPara(para: Int): Int = ((para.coerceIn(1, 30) - 1) / 3) + 1

    private fun loadTafsirJild(jild: Int): TafsirJildData {
        val safeJild = jild.coerceIn(1, 10)
        synchronized(cacheLock) { tafsirJildCache[safeJild] }?.let { return it }

        val byKey = HashMap<String, QuranTafsirEntry>()
        val surahIntros = HashMap<Int, QuranSurahTafsirIntro>()
        val p1 = (safeJild - 1) * 3 + 1
        val p2 = safeJild * 3
        val candidateFiles = listOf(
            "jild_%02d_para_%02d_%02d.json".format(safeJild, p1, p2),
            "bn_jild_%02d_para_%02d_%02d.json".format(safeJild, p1, p2),
            "en_jild_%02d_para_%02d_%02d.json".format(safeJild, p1, p2)
        )
        for (fileName in candidateFiles) {
            val raw = openAssetText("quran/tafsir/$fileName") ?: continue
            runCatching {
                mergeTafsirJson(JSONObject(raw), byKey, surahIntros)
            }.onFailure { err ->
                Log.w(TAG, "Failed to parse tafsir asset $fileName", err)
            }
        }
        val result = TafsirJildData(byKey = byKey, surahIntros = surahIntros)
        synchronized(cacheLock) { tafsirJildCache[safeJild] = result }
        return result
    }

    private fun mergeTafsirJson(
        root: JSONObject,
        tafsirByKey: MutableMap<String, QuranTafsirEntry>,
        surahTafsirIntroMap: MutableMap<Int, QuranSurahTafsirIntro>
    ) {
        val incomingSource = parseLocalized(root.optJSONObject("source"))

        val introArr = root.optJSONArray("surahIntros")
        if (introArr != null) {
            for (i in 0 until introArr.length()) {
                val o = introArr.getJSONObject(i)
                val s = o.optInt("s", -1)
                if (s !in 1..114) continue
                val incomingText = LocalizedText(
                    bn = o.optString("bn", ""),
                    ur = o.optString("ur", ""),
                    en = o.optString("en", "")
                )
                if (incomingText.bn.isBlank() && incomingText.ur.isBlank() && incomingText.en.isBlank()) continue
                val existing = surahTafsirIntroMap[s]
                val mergedText = if (existing != null) {
                    LocalizedText(
                        bn = incomingText.bn.ifBlank { existing.text.bn },
                        ur = incomingText.ur.ifBlank { existing.text.ur },
                        en = incomingText.en.ifBlank { existing.text.en }
                    )
                } else {
                    incomingText
                }
                val mergedSource = if (existing != null) {
                    LocalizedText(
                        bn = incomingSource.bn.ifBlank { existing.source.bn },
                        ur = incomingSource.ur.ifBlank { existing.source.ur },
                        en = incomingSource.en.ifBlank { existing.source.en }
                    )
                } else {
                    incomingSource
                }
                surahTafsirIntroMap[s] = QuranSurahTafsirIntro(
                    surahNumber = s,
                    text = mergedText,
                    source = mergedSource
                )
            }
        }

        val entriesArr = root.optJSONArray("entries")
        if (entriesArr != null) {
            for (i in 0 until entriesArr.length()) {
                val o = entriesArr.getJSONObject(i)
                val s = o.optInt("s", -1)
                val aFrom = o.optInt("a", -1)
                if (s !in 1..114 || aFrom <= 0) continue
                val aTo = o.optInt("to", aFrom).coerceAtLeast(aFrom)
                val incomingText = LocalizedText(
                    bn = o.optString("bn", ""),
                    ur = o.optString("ur", ""),
                    en = o.optString("en", "")
                )
                val hasBn = incomingText.bn.isNotBlank()
                val hasUr = incomingText.ur.isNotBlank()
                val hasEn = incomingText.en.isNotBlank()
                if (!hasBn && !hasUr && !hasEn) continue

                for (ayahNum in aFrom..aTo) {
                    val key = "$s:$ayahNum"
                    val existing = tafsirByKey[key]
                    val mergedText = if (existing != null) {
                        LocalizedText(
                            bn = incomingText.bn.ifBlank { existing.text.bn },
                            ur = incomingText.ur.ifBlank { existing.text.ur },
                            en = incomingText.en.ifBlank { existing.text.en }
                        )
                    } else {
                        incomingText
                    }
                    val mergedSource = if (existing != null) {
                        LocalizedText(
                            bn = if (hasBn && incomingSource.bn.isNotBlank()) incomingSource.bn else existing.source.bn.ifBlank { incomingSource.bn },
                            ur = if (hasUr && incomingSource.ur.isNotBlank()) incomingSource.ur else existing.source.ur.ifBlank { incomingSource.ur },
                            en = if (hasEn && incomingSource.en.isNotBlank()) incomingSource.en else existing.source.en.ifBlank { incomingSource.en }
                        )
                    } else {
                        incomingSource
                    }
                    val bnFrom = if (hasBn) aFrom else (existing?.bnFromAyah ?: aFrom)
                    val bnTo = if (hasBn) aTo else (existing?.bnToAyah ?: aTo)
                    val urFrom = if (hasUr) aFrom else (existing?.urFromAyah ?: aFrom)
                    val urTo = if (hasUr) aTo else (existing?.urToAyah ?: aTo)
                    val enFrom = if (hasEn) aFrom else (existing?.enFromAyah ?: aFrom)
                    val enTo = if (hasEn) aTo else (existing?.enToAyah ?: aTo)

                    tafsirByKey[key] = QuranTafsirEntry(
                        surahNumber = s,
                        fromAyah = existing?.fromAyah ?: aFrom,
                        toAyah = existing?.toAyah ?: aTo,
                        text = mergedText,
                        source = mergedSource,
                        bnFromAyah = bnFrom,
                        bnToAyah = bnTo,
                        urFromAyah = urFrom,
                        urToAyah = urTo,
                        enFromAyah = enFrom,
                        enToAyah = enTo
                    )
                }
            }
        }
    }

    private fun openAssetText(assetPath: String): String? {
        runCatching {
            context.assets.open("$assetPath.gz").use { raw ->
                GZIPInputStream(raw).bufferedReader(Charsets.UTF_8).use { return it.readText() }
            }
        }
        return runCatching {
            context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.onFailure { err ->
            Log.w(TAG, "Failed to read asset $assetPath(.gz)", err)
        }.getOrNull()
    }

    private fun readTranslationParaJson(para: Int): String? {
        val fileName = "para_%02d.json".format(para)
        return openAssetText("quran/translations/$fileName")
    }

    private fun parseTranslationBundle(
        para: Int,
        root: JSONObject,
        tafsirJild: TafsirJildData
    ): QuranParaTranslationBundle {
        val sourceObj = root.optJSONObject("source")
        val source = parseLocalized(sourceObj)

        val surahArr = root.optJSONArray("surahs")
        val surahs = buildList {
            if (surahArr != null) {
                for (i in 0 until surahArr.length()) {
                    val o = surahArr.getJSONObject(i)
                    val surahNum = o.getInt("surah")
                    add(
                        QuranTranslationSurahMeta(
                            surahNumber = surahNum,
                            headerTitle = parseLocalized(o.optJSONObject("headerTitle")),
                            headerMeta = parseLocalized(o.optJSONObject("headerMeta")),
                            bismillahArabic = o.optString("bismillahArabic", ""),
                            bismillahTranslation = parseLocalized(o.optJSONObject("bismillahTranslation")),
                            shanENuzul = parseLocalized(o.optJSONObject("shanENuzul")),
                            tafsirIntro = tafsirJild.surahIntros[surahNum]
                        )
                    )
                }
            }
        }

        val ayahArr = root.optJSONArray("ayahs")
        val ayahs = buildList {
            if (ayahArr != null) {
                for (i in 0 until ayahArr.length()) {
                    val o = ayahArr.getJSONObject(i)
                    val surahNum = o.getInt("s")
                    val ayahNum = o.getInt("a")
                    add(
                        QuranTranslatedAyah(
                            key = o.getString("k"),
                            surahNumber = surahNum,
                            ayahNumber = ayahNum,
                            arabic = o.optString("ar", ""),
                            translation = parseLocalized(o.optJSONObject("tr")),
                            shanENuzul = parseLocalized(o.optJSONObject("sn")),
                            tafsir = tafsirJild.byKey["$surahNum:$ayahNum"]
                        )
                    )
                }
            }
        }

        return QuranParaTranslationBundle(
            para = root.optInt("para", para),
            source = source,
            surahs = surahs,
            ayahs = ayahs
        )
    }

    private fun parseLocalized(obj: JSONObject?): LocalizedText {
        if (obj == null) return LocalizedText.Empty
        return LocalizedText(
            bn = obj.optString("bn", ""),
            ur = obj.optString("ur", ""),
            en = obj.optString("en", "")
        )
    }

    /**
     * Zero-I/O startup index: all 30 Paras and 114 Surahs are bundled offline in assets,
     * so we resolve availability directly from asset filenames + meta.json without reading Para JSONs.
     */
    private fun refreshAvailableTranslationsFast() {
        val bundledParas = runCatching {
            context.assets.list("quran/translations").orEmpty()
                .mapNotNull { PARA_FILE_REGEX.matchEntire(it)?.groupValues?.get(1)?.toIntOrNull() }
                .toSortedSet()
        }.getOrDefault((1..30).toSortedSet())
        _syncedTranslationParas.value = bundledParas
        _availableTranslationSurahs.value = _chapters.value
            .filter { ch -> ch.juzNumbers.any { it in bundledParas } }
            .associate { ch -> ch.id to (1..ch.ayahCount) }
    }

    private fun fetchUrlText(urlString: String, acceptHeader: String? = null): String? {
        for (attempt in 1..2) {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 18_000
                requestMethod = "GET"
                instanceFollowRedirects = true
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
                setRequestProperty("Pragma", "no-cache")
                setRequestProperty("User-Agent", "IRWazifaLibrary/${BuildConfig.VERSION_NAME}")
                if (acceptHeader != null) {
                    setRequestProperty("Accept", acceptHeader)
                }
            }
            try {
                if (conn.responseCode in 200..299) {
                    return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                }
            } catch (_: Exception) {
                if (attempt < 2) Thread.sleep(350L)
            } finally {
                conn.disconnect()
            }
        }
        return null
    }

    private fun loadLocalUserState() {
        if (!stateFile.exists()) return
        runCatching {
            val root = JSONObject(stateFile.readText(Charsets.UTF_8))
            applyUserStateJson(root)
        }
    }

    private fun applyUserStateJson(root: JSONObject) {
        root.optJSONObject("lastRead")?.let { lr ->
            _lastRead.value = QuranLastRead(
                mode = lr.optString("mode", "juz"),
                targetId = lr.optInt("targetId", 1),
                surahNumber = lr.optInt("surahNumber", 1),
                ayahNumber = lr.optInt("ayahNumber", 1),
                pageNumber = lr.optInt("pageNumber", 1),
                juzNumber = lr.optInt("juzNumber", 1),
                withTranslation = lr.optBoolean("withTranslation", false),
                updatedAt = lr.optLong("updatedAt", System.currentTimeMillis())
            )
        }
        val arr = root.optJSONArray("bookmarks")
        if (arr != null) {
            _bookmarks.value = buildList {
                for (i in 0 until arr.length()) {
                    val b = arr.getJSONObject(i)
                    add(
                        QuranBookmark(
                            id = b.getString("id"),
                            mode = b.optString("mode", "juz"),
                            targetId = b.optInt("targetId", 1),
                            surahNumber = b.optInt("surahNumber", 1),
                            ayahNumber = b.optInt("ayahNumber", 1),
                            pageNumber = b.optInt("pageNumber", 1),
                            juzNumber = b.optInt("juzNumber", 1),
                            withTranslation = b.optBoolean("withTranslation", false),
                            createdAt = b.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }
        val khatamArr = root.optJSONArray("khatamParas")
        if (khatamArr != null) {
            _khatamParas.value = buildSet {
                for (i in 0 until khatamArr.length()) {
                    val p = khatamArr.optInt(i, -1)
                    if (p in 1..30) add(p)
                }
            }.toSortedSet()
        }
    }

    private fun buildUserStateJson(): JSONObject {
        val root = JSONObject()
        _lastRead.value?.let { lr ->
            root.put("lastRead", JSONObject().apply {
                put("mode", lr.mode)
                put("targetId", lr.targetId)
                put("surahNumber", lr.surahNumber)
                put("ayahNumber", lr.ayahNumber)
                put("pageNumber", lr.pageNumber)
                put("juzNumber", lr.juzNumber)
                put("withTranslation", lr.withTranslation)
                put("updatedAt", lr.updatedAt)
            })
        }
        root.put("bookmarks", JSONArray().apply {
            _bookmarks.value.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("mode", b.mode)
                    put("targetId", b.targetId)
                    put("surahNumber", b.surahNumber)
                    put("ayahNumber", b.ayahNumber)
                    put("pageNumber", b.pageNumber)
                    put("juzNumber", b.juzNumber)
                    put("withTranslation", b.withTranslation)
                    put("createdAt", b.createdAt)
                })
            }
        })
        root.put("khatamParas", JSONArray().apply {
            _khatamParas.value.sorted().forEach { put(it) }
        })
        return root
    }

    private fun persistLocalUserState() {
        runCatching {
            stateFile.writeText(buildUserStateJson().toString(), Charsets.UTF_8)
        }
    }
}
