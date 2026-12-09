package com.example.data.repository

import android.content.Context
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.AppUpdateInfo
import com.example.data.model.LocalizedText
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranChapter
import com.example.data.model.QuranJuzMeta
import com.example.data.model.QuranLastRead
import com.example.data.model.QuranVerse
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

class QuranRepository(private val context: Context) {

    companion object {
        private const val RAW_BASE_URL =
            "https://raw.githubusercontent.com/irimranraza2006-png/IR-wazifa-library-/main/content"
        private const val VERSION_URL = "$RAW_BASE_URL/version.json"
        private const val TRANSLATIONS_MANIFEST_URL = "$RAW_BASE_URL/translations/manifest.json"
    }

    private val stateFile = File(context.filesDir, "quran_user_state.json")
    private val translationsDir = File(context.filesDir, "quran_translations").apply { mkdirs() }

    private val _chapters = MutableStateFlow<List<QuranChapter>>(emptyList())
    val chaptersFlow: StateFlow<List<QuranChapter>> = _chapters.asStateFlow()

    private val _juzMeta = MutableStateFlow<List<QuranJuzMeta>>(emptyList())
    val juzMetaFlow: StateFlow<List<QuranJuzMeta>> = _juzMeta.asStateFlow()

    private val _lastRead = MutableStateFlow<QuranLastRead?>(null)
    val lastReadFlow: StateFlow<QuranLastRead?> = _lastRead.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<QuranBookmark>>(emptyList())
    val bookmarksFlow: StateFlow<List<QuranBookmark>> = _bookmarks.asStateFlow()

    private val _syncedTranslationParas = MutableStateFlow<Set<Int>>(emptySet())
    val syncedTranslationParasFlow: StateFlow<Set<Int>> = _syncedTranslationParas.asStateFlow()

    private val juzCache = mutableMapOf<Int, List<QuranVerse>>()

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
        refreshCachedTranslationParas()
    }

    suspend fun loadJuzVerses(juzNumber: Int): List<QuranVerse> = withContext(Dispatchers.IO) {
        val safeJuz = juzNumber.coerceIn(1, 30)
        juzCache[safeJuz]?.let { return@withContext it }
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
        juzCache[safeJuz] = verses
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

    suspend fun loadLocalTranslationsForJuzs(juzNumbers: Collection<Int>, language: AppLanguage): Map<String, String> =
        withContext(Dispatchers.IO) {
            val map = mutableMapOf<String, String>()
            for (j in juzNumbers.distinct()) {
                val file = File(translationsDir, "para_%02d.json".format(j))
                if (!file.exists()) continue
                runCatching {
                    val obj = JSONObject(file.readText(Charsets.UTF_8))
                    val versesObj = obj.optJSONObject("verses") ?: obj
                    val keys = versesObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val entry = versesObj.opt(key)
                        when (entry) {
                            is JSONObject -> {
                                val text = entry.optString(language.code, "")
                                    .ifBlank { entry.optString("bn", "") }
                                    .ifBlank { entry.optString("en", "") }
                                if (text.isNotBlank()) map[key] = text
                            }
                            is String -> if (entry.isNotBlank()) map[key] = entry
                        }
                    }
                }
            }
            map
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

    /**
     * Checks GitHub content/version.json silently.
     * Returns AppUpdateInfo ONLY when remote latestVersionCode > BuildConfig.VERSION_CODE
     * so users who already updated NEVER see any popup or notification.
     */
    suspend fun checkForAppUpdate(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val raw = fetchUrlText(VERSION_URL) ?: return@runCatching null
            val obj = JSONObject(raw)
            val remoteCode = obj.optInt("latestVersionCode", 0)
            if (remoteCode <= BuildConfig.VERSION_CODE) {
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
                LocalizedText.Empty
            }
            AppUpdateInfo(
                latestVersionCode = remoteCode,
                latestVersionName = obj.optString("latestVersionName", "$remoteCode"),
                releaseNotes = notes,
                downloadUrl = obj.optString(
                    "downloadUrl",
                    "https://github.com/irimranraza2006-png/IR-wazifa-library-/releases/latest"
                )
            )
        }.getOrNull()
    }

    /**
     * Syncs any newly published daily Para translations from GitHub without needing an APK update.
     * Saves them permanently offline inside filesDir/quran_translations/.
     */
    suspend fun syncTranslationsFromGitHub(): Int = withContext(Dispatchers.IO) {
        runCatching {
            val raw = fetchUrlText(TRANSLATIONS_MANIFEST_URL) ?: return@runCatching 0
            val root = JSONObject(raw)
            val parasArr = root.optJSONArray("availableParas") ?: return@runCatching 0
            var newlySynced = 0
            for (i in 0 until parasArr.length()) {
                val paraNum = parasArr.optInt(i, -1)
                if (paraNum !in 1..30) continue
                val paraUrl = "$RAW_BASE_URL/translations/para_%02d.json".format(paraNum)
                val paraJson = fetchUrlText(paraUrl) ?: continue
                // Verify valid JSON before saving offline
                JSONObject(paraJson)
                val dest = File(translationsDir, "para_%02d.json".format(paraNum))
                dest.writeText(paraJson, Charsets.UTF_8)
                newlySynced++
            }
            refreshCachedTranslationParas()
            newlySynced
        }.getOrDefault(0)
    }

    private fun refreshCachedTranslationParas() {
        val files = translationsDir.listFiles().orEmpty()
        val found = files.mapNotNull { file ->
            Regex("""para_(\d{2})\.json""").matchEntire(file.name)?.groupValues?.get(1)?.toIntOrNull()
        }.toSet()
        _syncedTranslationParas.value = found
    }

    private fun fetchUrlText(urlString: String): String? {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 7_000
            readTimeout = 10_000
            requestMethod = "GET"
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "IRWazifaLibrary/${BuildConfig.VERSION_NAME}")
        }
        return try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun loadLocalUserState() {
        if (!stateFile.exists()) return
        runCatching {
            val root = JSONObject(stateFile.readText(Charsets.UTF_8))
            root.optJSONObject("lastRead")?.let { lr ->
                _lastRead.value = QuranLastRead(
                    mode = lr.optString("mode", "juz"),
                    targetId = lr.optInt("targetId", 1),
                    surahNumber = lr.optInt("surahNumber", 1),
                    ayahNumber = lr.optInt("ayahNumber", 1),
                    pageNumber = lr.optInt("pageNumber", 1),
                    juzNumber = lr.optInt("juzNumber", 1),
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
                                createdAt = b.optLong("createdAt", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
        }
    }

    private fun persistLocalUserState() {
        runCatching {
            val root = JSONObject()
            _lastRead.value?.let { lr ->
                root.put("lastRead", JSONObject().apply {
                    put("mode", lr.mode)
                    put("targetId", lr.targetId)
                    put("surahNumber", lr.surahNumber)
                    put("ayahNumber", lr.ayahNumber)
                    put("pageNumber", lr.pageNumber)
                    put("juzNumber", lr.juzNumber)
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
                        put("createdAt", b.createdAt)
                    })
                }
            })
            stateFile.writeText(root.toString(), Charsets.UTF_8)
        }
    }
}
