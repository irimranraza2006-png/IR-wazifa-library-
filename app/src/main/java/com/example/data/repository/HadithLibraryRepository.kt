package com.example.data.repository

import com.example.data.local.HadithBookmarkEntity
import com.example.data.local.HadithEntryEntity
import com.example.data.local.HadithLibraryDao
import com.example.data.local.HadithReadingStateEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class HadithBabMeta(
    val babId: String,
    val titleBn: String,
    val titleUr: String,
    val comingSoon: Boolean = true
)

data class HadithChapterMeta(
    val chapterId: String,
    val titleBn: String,
    val titleUr: String,
    val babs: List<HadithBabMeta>,
    val comingSoon: Boolean = true
)

data class HadithCollectionMeta(
    val collectionId: String,
    val titleBn: String,
    val titleUr: String,
    val arabicTitle: String,
    val compilerBn: String,
    val publisherNoteBn: String,
    val chapters: List<HadithChapterMeta>,
    val comingSoon: Boolean = true
)

/**
 * Schema-ready Hadith Library repository.
 * Hierarchy: Collection (মূল কিতাব) -> Chapter (বিষয়/অধ্যায়) -> Bab (বাব) -> Hadith.
 * Strictly supports Arabic original (RTL), Bangla translation, and Urdu translation ONLY.
 * NO English Hadith text, NO transliteration, and ZERO fake/sample Hadith rows.
 */
class HadithLibraryRepository(
    private val dao: HadithLibraryDao
) {
    val collections: List<HadithCollectionMeta> = listOf(
        HadithCollectionMeta(
            collectionId = "sahih_bukhari",
            titleBn = "সহীহ বুখারী",
            titleUr = "صحیح بخاری",
            arabicTitle = "الجامع الصحيح للبخاري",
            compilerBn = "ইমাম মুহাম্মদ ইবনে ইসমাইল আল-বুখারী (রহ.)",
            publisherNoteBn = "মাকতাবাতুল মদীনার যাচাইকৃত সংস্করণ ও কপিরাইট অনুমতি সাপেক্ষে যুক্ত হবে।",
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "bukhari_wahy",
                    titleBn = "ওহীর সূচনা",
                    titleUr = "بدء الوحی",
                    babs = listOf(
                        HadithBabMeta("bukhari_wahy_b1", "ওহী নাযিলের বিবরণ", "وحی کی ابتدا کا بیان"),
                        HadithBabMeta("bukhari_wahy_b2", "নিয়তের গুরুত্ব", "نیت کا بیان")
                    )
                ),
                HadithChapterMeta(
                    chapterId = "bukhari_iman",
                    titleBn = "ঈমান অধ্যায়",
                    titleUr = "کتاب الایمان",
                    babs = listOf(
                        HadithBabMeta("bukhari_iman_b1", "ইসলামের ভিত্তি", "اسلام کی بنیاد"),
                        HadithBabMeta("bukhari_iman_b2", "ঈমানের শাখা-প্রশাখা", "ایمان کے شعبے")
                    )
                ),
                HadithChapterMeta(
                    chapterId = "bukhari_salah",
                    titleBn = "সালাত অধ্যায়",
                    titleUr = "کتاب الصلاۃ",
                    babs = listOf(
                        HadithBabMeta("bukhari_salah_b1", "নামাজের ওয়াক্তসমূহ", "اوقات نماز کا بیان"),
                        HadithBabMeta("bukhari_salah_b2", "জামাতে নামাজের ফযীলত", "جماعت سے نماز کی فضیلت")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "sahih_muslim",
            titleBn = "সহীহ মুসলিম",
            titleUr = "صحیح مسلم",
            arabicTitle = "صحيح مسلم",
            compilerBn = "ইমাম মুসলিম ইবনে হাজ্জাজ (রহ.)",
            publisherNoteBn = "মাকতাবাতুল মদীনার যাচাইকৃত সংস্করণ ও কপিরাইট অনুমতি সাপেক্ষে যুক্ত হবে।",
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "muslim_iman",
                    titleBn = "ঈমান অধ্যায়",
                    titleUr = "کتاب الایمان",
                    babs = listOf(
                        HadithBabMeta("muslim_iman_b1", "ঈমান, ইসলাম ও ইহসান", "ایمان، اسلام اور احسان")
                    )
                ),
                HadithChapterMeta(
                    chapterId = "muslim_taharah",
                    titleBn = "পবিত্রতা অধ্যায়",
                    titleUr = "کتاب الطہارۃ",
                    babs = listOf(
                        HadithBabMeta("muslim_taharah_b1", "পবিত্রতার ফযীলত", "طہارت کی فضیلت")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "mishkat",
            titleBn = "মিশকাতুল মাসাবীহ",
            titleUr = "مشکوٰۃ المصابیح",
            arabicTitle = "مشكاة المصابيح",
            compilerBn = "ইমাম খতীব তাবরীযী (রহ.)",
            publisherNoteBn = "মাকতাবাতুল মদীনার যাচাইকৃত সংস্করণ ও কপিরাইট অনুমতি সাপেক্ষে যুক্ত হবে।",
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "mishkat_ilm",
                    titleBn = "ইলম অধ্যায়",
                    titleUr = "کتاب العلم",
                    babs = listOf(
                        HadithBabMeta("mishkat_ilm_b1", "ইলম অর্জনের মর্যাদা", "علم حاصل کرنے کی فضیلت")
                    )
                ),
                HadithChapterMeta(
                    chapterId = "mishkat_salah",
                    titleBn = "সালাত অধ্যায়",
                    titleUr = "کتاب الصلاۃ",
                    babs = listOf(
                        HadithBabMeta("mishkat_salah_b1", "নামাজের আহকাম ও ফযীলত", "نماز کے احکام و فضائل")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "riyadus_salihin",
            titleBn = "রিয়াদুস সালেহীন",
            titleUr = "ریاض الصالحین",
            arabicTitle = "رياض الصالحين",
            compilerBn = "ইমাম ইয়াহইয়া ইবনে শরফ আন-নববী (রহ.)",
            publisherNoteBn = "যাচাইকৃত আরবি, বাংলা ও উর্দু উৎস নিশ্চিত হলে যুক্ত করা হবে।",
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "riyad_ikhlas",
                    titleBn = "ইখলাস ও নিয়ত",
                    titleUr = "اخلاص اور نیت",
                    babs = listOf(
                        HadithBabMeta("riyad_ikhlas_b1", "আমলে ইখলাসের আবশ্যকতা", "اعمال میں اخلاص کی ضرورت")
                    )
                ),
                HadithChapterMeta(
                    chapterId = "riyad_sabr",
                    titleBn = "সবর ও কৃতজ্ঞতা",
                    titleUr = "صبر اور شکر",
                    babs = listOf(
                        HadithBabMeta("riyad_sabr_b1", "ধৈর্য ও আল্লাহর ওপর তাওয়াক্কুল", "صبر اور توکل کا بیان")
                    )
                )
            )
        )
    )

    fun observeBookmarks(): Flow<List<HadithBookmarkEntity>> = dao.observeBookmarks()

    fun observeReadingStates(): Flow<List<HadithReadingStateEntity>> = dao.observeReadingStates()

    fun observeEntriesForBab(
        collectionId: String,
        chapterId: String,
        babId: String
    ): Flow<List<HadithEntryEntity>> = dao.observeEntriesForBab(collectionId, chapterId, babId)

    suspend fun toggleBookmark(
        hadithId: String,
        collectionId: String,
        chapterId: String,
        babId: String,
        titleBn: String
    ): Boolean = withContext(Dispatchers.IO) {
        val exists = dao.getAllBookmarksOnce().any { it.hadithId == hadithId }
        if (exists) {
            dao.deleteBookmark(hadithId)
            false
        } else {
            dao.upsertBookmark(
                HadithBookmarkEntity(
                    hadithId = hadithId,
                    collectionId = collectionId,
                    chapterId = chapterId,
                    babId = babId,
                    titleBn = titleBn
                )
            )
            true
        }
    }

    suspend fun saveLastRead(
        collectionId: String,
        chapterId: String,
        babId: String,
        hadithId: String = "",
        scrollIndex: Int = 0
    ) = withContext(Dispatchers.IO) {
        dao.upsertReadingState(
            HadithReadingStateEntity(
                collectionId = collectionId,
                lastChapterId = chapterId,
                lastBabId = babId,
                lastHadithId = hadithId,
                scrollIndex = scrollIndex.coerceAtLeast(0),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun searchVerifiedEntries(query: String): List<HadithEntryEntity> =
        withContext(Dispatchers.IO) {
            val cleaned = query.trim()
            if (cleaned.isEmpty()) return@withContext emptyList()
            dao.searchEntries(cleaned, limit = 40)
        }

    suspend fun exportBackupJsonObject(): JSONObject = withContext(Dispatchers.IO) {
        val bookmarks = dao.getAllBookmarksOnce()
        val states = dao.getAllReadingStatesOnce()
        JSONObject().apply {
            put("hadithBookmarks", JSONArray().apply {
                bookmarks.forEach { b ->
                    put(JSONObject().apply {
                        put("hadithId", b.hadithId)
                        put("collectionId", b.collectionId)
                        put("chapterId", b.chapterId)
                        put("babId", b.babId)
                        put("titleBn", b.titleBn)
                        put("createdAt", b.createdAt)
                    })
                }
            })
            put("hadithReadingState", JSONArray().apply {
                states.forEach { s ->
                    put(JSONObject().apply {
                        put("collectionId", s.collectionId)
                        put("lastChapterId", s.lastChapterId)
                        put("lastBabId", s.lastBabId)
                        put("lastHadithId", s.lastHadithId)
                        put("scrollIndex", s.scrollIndex)
                        put("updatedAt", s.updatedAt)
                    })
                }
            })
        }
    }

    /** Deduplicating restore using Room PrimaryKey REPLACE on hadithId / collectionId. */
    suspend fun importBackupJsonObject(obj: JSONObject) = withContext(Dispatchers.IO) {
        obj.optJSONArray("hadithBookmarks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val hadithId = o.optString("hadithId", "")
                if (hadithId.isBlank()) continue
                dao.upsertBookmark(
                    HadithBookmarkEntity(
                        hadithId = hadithId,
                        collectionId = o.optString("collectionId", ""),
                        chapterId = o.optString("chapterId", ""),
                        babId = o.optString("babId", ""),
                        titleBn = o.optString("titleBn", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }
        obj.optJSONArray("hadithReadingState")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val collectionId = o.optString("collectionId", "")
                if (collectionId.isBlank()) continue
                dao.upsertReadingState(
                    HadithReadingStateEntity(
                        collectionId = collectionId,
                        lastChapterId = o.optString("lastChapterId", ""),
                        lastBabId = o.optString("lastBabId", ""),
                        lastHadithId = o.optString("lastHadithId", ""),
                        scrollIndex = o.optInt("scrollIndex", 0).coerceAtLeast(0),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }
    }
}
