package com.example.data.local

import android.content.Context
import com.example.data.model.NamazAhkamBook
import com.example.data.model.NamazAhkamCatalog
import com.example.data.model.NamazAhkamChapter
import com.example.data.model.NamazAhkamSearchHit
import com.example.data.model.NamazAhkamSection
import com.example.data.model.UserGenderMode
import org.json.JSONObject

class NamazAhkamStore(private val context: Context) {

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    @Volatile
    private var cachedCatalog: NamazAhkamCatalog? = null

    fun loadCatalog(): NamazAhkamCatalog {
        cachedCatalog?.let { return it }
        synchronized(this) {
            cachedCatalog?.let { return it }
            val raw = com.example.util.CompressedStreamHelper.openAssetText(context, ASSET_PATH)
                ?: throw java.io.FileNotFoundException("Asset not found: $ASSET_PATH(.xz|.gz)")
            val root = JSONObject(raw)
            val parsed = NamazAhkamCatalog(
                male = parseBook(root.getJSONObject("male"), UserGenderMode.MALE),
                female = parseBook(root.getJSONObject("female"), UserGenderMode.FEMALE)
            )
            cachedCatalog = parsed
            return parsed
        }
    }

    private fun parseBook(obj: JSONObject, gender: UserGenderMode): NamazAhkamBook {
        val chArr = obj.getJSONArray("chapters")
        val chapters = buildList {
            for (i in 0 until chArr.length()) {
                val c = chArr.getJSONObject(i)
                val sArr = c.getJSONArray("sections")
                val sections = buildList {
                    for (j in 0 until sArr.length()) {
                        val s = sArr.getJSONObject(j)
                        add(
                            NamazAhkamSection(
                                heading = s.optString("heading", "মূল আলোচনা"),
                                content = s.optString("content", ""),
                                headingUr = s.optString("headingUr", ""),
                                contentUr = s.optString("contentUr", ""),
                                headingEn = s.optString("headingEn", ""),
                                contentEn = s.optString("contentEn", "")
                            )
                        )
                    }
                }
                add(
                    NamazAhkamChapter(
                        id = c.getString("id"),
                        title = c.getString("title"),
                        sections = sections,
                        titleUr = c.optString("titleUr", ""),
                        titleEn = c.optString("titleEn", "")
                    )
                )
            }
        }
        return NamazAhkamBook(
            id = obj.getString("id"),
            title = obj.getString("title"),
            subtitle = obj.optString("subtitle"),
            author = obj.optString("author"),
            gender = gender,
            chapters = chapters,
            titleUr = obj.optString("titleUr", ""),
            titleEn = obj.optString("titleEn", ""),
            subtitleUr = obj.optString("subtitleUr", ""),
            subtitleEn = obj.optString("subtitleEn", ""),
            authorUr = obj.optString("authorUr", ""),
            authorEn = obj.optString("authorEn", "")
        )
    }

    fun getLastReadChapterId(gender: UserGenderMode): String? =
        prefs.getString("last_chapter_${gender.key}", null)

    fun saveLastReadChapterId(gender: UserGenderMode, chapterId: String) {
        prefs.edit().putString("last_chapter_${gender.key}", chapterId).apply()
    }

    fun getBookmarks(gender: UserGenderMode): Set<String> =
        prefs.getStringSet("bookmarks_${gender.key}", emptySet())?.toSet().orEmpty()

    fun toggleBookmark(gender: UserGenderMode, chapterId: String): Boolean {
        val set = getBookmarks(gender).toMutableSet()
        val added = if (chapterId in set) {
            set.remove(chapterId)
            false
        } else {
            set.add(chapterId)
            true
        }
        prefs.edit().putStringSet("bookmarks_${gender.key}", set).apply()
        return added
    }

    fun search(
        query: String,
        preferredGender: UserGenderMode? = null,
        includeOtherBook: Boolean = false,
        limit: Int = 12
    ): List<NamazAhkamSearchHit> {
        val clean = normalizeForSearch(query)
        if (clean.length < 2) return emptyList()
        val tokens = clean
            .replace(Regex("[?,!।:;\"'()\\[\\]\\-]+"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in SEARCH_STOP_WORDS }
            .ifEmpty { listOf(clean) }

        val catalog = loadCatalog()
        val books = when {
            preferredGender == null -> listOf(catalog.male, catalog.female)
            includeOtherBook -> if (preferredGender == UserGenderMode.FEMALE) {
                listOf(catalog.female, catalog.male)
            } else {
                listOf(catalog.male, catalog.female)
            }
            else -> listOf(catalog.bookFor(preferredGender))
        }

        val hits = mutableListOf<NamazAhkamSearchHit>()
        books.forEachIndexed { bookIdx, book ->
            val preferredBonus = if (preferredGender != null && bookIdx == 0) 3 else 0
            for (chapter in book.chapters) {
                val chTitleNorm = normalizeForSearch(
                    "${chapter.title} ${chapter.titleUr} ${chapter.titleEn}"
                )
                chapter.sections.forEachIndexed { secIdx, sec ->
                    val headNorm = normalizeForSearch(
                        "${sec.heading} ${sec.headingUr} ${sec.headingEn}"
                    )
                    val bodyNorm = normalizeForSearch(
                        "${sec.content} ${sec.contentUr} ${sec.contentEn}"
                    )
                    var score = 0
                    var matchedCount = 0

                    if (clean.length >= 4 && (chTitleNorm.contains(clean) || headNorm.contains(clean))) {
                        score += 22
                    }
                    for (tok in tokens) {
                        var hit = false
                        if (chTitleNorm.contains(tok)) {
                            score += 9
                            hit = true
                        }
                        if (headNorm.contains(tok)) {
                            score += 8
                            hit = true
                        }
                        if (bodyNorm.contains(tok)) {
                            score += 3
                            hit = true
                        }
                        if (hit) matchedCount++
                    }
                    if (matchedCount >= 2) score += matchedCount * 5
                    if (score > 0) {
                        hits.add(
                            NamazAhkamSearchHit(
                                book = book,
                                chapter = chapter,
                                sectionIndex = secIdx,
                                section = sec,
                                score = score + preferredBonus
                            )
                        )
                    }
                }
            }
        }
        return hits
            .sortedByDescending { it.score }
            .distinctBy { "${it.chapter.id}_${it.sectionIndex}" }
            .take(limit)
    }

    private fun normalizeForSearch(raw: String): String = raw.lowercase()
        .replace("নামাজ", "নামায")
        .replace("নামাযে", "নামায")
        .replace("ওজু", "অযু")
        .replace("ওযু", "অযু")
        .replace("অজু", "অযু")
        .replace("গসল", "গোসল")
        .replace("আজান", "আযান")
        .replace("জানাযা", "জানাযা")
        .replace("জানাজা", "জানাযা")
        .replace("কাজা", "কাযা")
        .replace("হায়েজ", "হায়েয")
        .replace("হায়েয", "হায়েয")
        .replace("হায়েজ", "হায়েয")
        .replace("তায়াম্মুম", "তায়াম্মুম")
        .replace("তায়াম্মুম", "তায়াম্মুম")
        .replace("জুমা", "জুমুআ")
        .replace("জুম্মা", "জুমুআ")
        .replace("ফাতেহা", "ফাতিহা")
        .replace("রোজার", "রোযা")
        .replace("রোজা", "রোযা")
        .replace("য়ে", "য়ে")
        .replace("য়", "য়")

    companion object {
        private const val PREFS_NAME = "namaz_ahkam_reader_prefs"
        private const val ASSET_PATH = "data/namaz_ahkam.json"
        private val SEARCH_STOP_WORDS = setOf(
            "কি", "কী", "কীভাবে", "কিভাবে", "কেন", "কখন", "কত", "হয়", "হয়", "হবে",
            "করে", "করা", "বলুন", "জানান", "দাও", "দিন", "আছে", "নেই", "নাই", "আমার",
            "আমি", "আমরা", "এই", "ওই", "এবং", "ও", "বা", "the", "and", "for", "how", "what"
        )
    }
}
