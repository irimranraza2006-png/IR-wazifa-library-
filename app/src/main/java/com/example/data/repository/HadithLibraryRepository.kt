package com.example.data.repository

import android.content.Context
import com.example.data.local.HadithBookmarkEntity
import com.example.data.local.HadithEntryEntity
import com.example.data.local.HadithLibraryDao
import com.example.data.local.HadithReadingStateEntity
import com.example.util.ArabicTextValidator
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
    val comingSoon: Boolean = true,
    val isStudyNote: Boolean = false
)

/**
 * Single unified Hadith Library repository.
 * Hierarchy: Collection -> Chapter -> Bab -> Entries (Arabic RTL + Bangla/Urdu ONLY).
 *  - Real user-supplied Google Drive study notes (4 books, 141 BN/UR paired entries) are seeded idempotently
 *    from assets/data/hadith_library.json and clearly labeled as study notes (NOT verbatim canon text).
 *  - Sahih Bukhari, Sahih Muslim, and Mishkatul Masabih remain truthfully empty until canonical source files
 *    are provided by the user. ZERO fake/sample Hadith rows.
 */
class HadithLibraryRepository(
    private val dao: HadithLibraryDao
) {
    private val rah = ArabicTextValidator.FULL_RAH_MALE
    private val saw = ArabicTextValidator.FULL_SAW

    val collections: List<HadithCollectionMeta> = listOf(
        HadithCollectionMeta(
            collectionId = "chahal_ahadees",
            titleBn = "ফয়যানে চেহেল আহাদিস (অধ্যয়ন নোট)",
            titleUr = "فیضانِ چہل احادیث (مطالعاتی نوٹس)",
            arabicTitle = "فيضان چهل أحاديث",
            compilerBn = "মাজলিসুল মদীনাতুল ইলমিয়্যাহ (দাওয়াতে ইসলামী) ভিত্তিক সারসংক্ষেপ",
            publisherNoteBn = "প্রদত্ত Google Drive ফাইল থেকে সংগৃহীত অধ্যয়ন নোট (মূল বইয়ের হুবহু অনুলিপি নয়)।",
            comingSoon = false,
            isStudyNote = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "chahal_ahadees_notes",
                    titleBn = "পর্ব ১–২ (পূর্ণাঙ্গ অধ্যয়ন নোট)",
                    titleUr = "حصہ ۱–۲ (مکمل مطالعاتی نوٹس)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta(
                            babId = "chahal_ahadees_notes_b1",
                            titleBn = "সকল নোট ও সারসংক্ষেপ",
                            titleUr = "تمام نوٹس و خلاصہ",
                            comingSoon = false
                        )
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "farameen_40",
            titleBn = "৪০ ফরমানে মুস্তফা $saw (সারসংক্ষেপ)",
            titleUr = "۴۰ فرامینِ مصطفیٰ $saw (خلاصہ)",
            arabicTitle = "أربعون حديثًا من فرامين المصطفى",
            compilerBn = "মাকতাবাতুল মদীনা / দাওয়াতে ইসলামী ভিত্তিক সারসংক্ষেপ",
            publisherNoteBn = "প্রদত্ত Google Drive ফাইল থেকে সংগৃহীত সংক্ষিপ্ত সারসংক্ষেপ।",
            comingSoon = false,
            isStudyNote = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "farameen_40_notes",
                    titleBn = "সম্পূর্ণ সারসংক্ষেপ",
                    titleUr = "مکمل خلاصہ",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta(
                            babId = "farameen_40_notes_b1",
                            titleBn = "ফরমানে মুস্তফা $saw নোটস",
                            titleUr = "فرامینِ مصطفیٰ $saw نوٹس",
                            comingSoon = false
                        )
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "anwaar_ul_hadees",
            titleBn = "আনওয়ারুল হাদিস (অধ্যয়ন নোট)",
            titleUr = "انوارُ الحدیث (مطالعاتی نوٹس)",
            arabicTitle = "أنوار الحديث",
            compilerBn = "মুফতী জালালুদ্দীন আহমদ আমজাদী $rah-এর কিতাব ভিত্তিক সারসংক্ষেপ",
            publisherNoteBn = "প্রদত্ত Google Drive ফাইল থেকে সংগৃহীত পর্ব ১–৫ (পৃষ্ঠা ১–৪৬৮)-এর অধ্যয়ন নোট।",
            comingSoon = false,
            isStudyNote = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "anwaar_ul_hadees_notes",
                    titleBn = "পর্ব ১–৫ (পৃষ্ঠা ১–৪৬৮ নোট)",
                    titleUr = "حصہ ۱–۵ (صفحات ۱–۴۶۸ نوٹس)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta(
                            babId = "anwaar_ul_hadees_notes_b1",
                            titleBn = "সকল নোট ও ব্যাখ্যা",
                            titleUr = "تمام نوٹس و تشریح",
                            comingSoon = false
                        )
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "riaz_us_saliheen_notes",
            titleBn = "ফয়যানে রিয়াদুস সালেহীন — খণ্ড ১ (নোট)",
            titleUr = "فیضانِ ریاضُ الصالحین — جلد ۱ (نوٹس)",
            arabicTitle = "فيضان رياض الصالحين",
            compilerBn = "ইমাম ইয়াহইয়া ইবনে শরফ আন-নববী $rah-এর মূল কিতাব অবলম্বনে অধ্যয়ন নোট",
            publisherNoteBn = "প্রদত্ত Google Drive ফাইল থেকে সংগৃহীত পর্ব ১–৭ (পৃষ্ঠা ১–৬৬৯)-এর অধ্যয়ন নোট।",
            comingSoon = false,
            isStudyNote = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "riaz_us_saliheen_notes_notes",
                    titleBn = "পর্ব ১–৭ (পৃষ্ঠা ১–৬৬৯ নোট)",
                    titleUr = "حصہ ۱–۷ (صفحات ۱–۶۶۹ نوٹس)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta(
                            babId = "riaz_us_saliheen_notes_notes_b1",
                            titleBn = "সকল নোট ও সারসংক্ষেপ",
                            titleUr = "تمام نوٹس و خلاصہ",
                            comingSoon = false
                        )
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "sahih_bukhari",
            titleBn = "সহীহ বুখারী",
            titleUr = "صحیح بخاری",
            arabicTitle = "الجامع الصحيح للبخاري",
            compilerBn = "ইমাম মুহাম্মদ ইবনে ইসমাইল আল-বুখারী $rah",
            publisherNoteBn = "মূল ফাইল যুক্ত হলে এখানে প্রদর্শিত হবে। (কোনো নমুনা বা কাল্পনিক হাদিস যুক্ত করা হয়নি।)",
            comingSoon = true,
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
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "sahih_muslim",
            titleBn = "সহীহ মুসলিম",
            titleUr = "صحیح مسلم",
            arabicTitle = "صحيح مسلم",
            compilerBn = "ইমাম মুসলিম ইবনে হাজ্জাজ $rah",
            publisherNoteBn = "মূল ফাইল যুক্ত হলে এখানে প্রদর্শিত হবে। (কোনো নমুনা বা কাল্পনিক হাদিস যুক্ত করা হয়নি।)",
            comingSoon = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "muslim_iman",
                    titleBn = "ঈমান অধ্যায়",
                    titleUr = "کتاب الایمان",
                    babs = listOf(
                        HadithBabMeta("muslim_iman_b1", "ঈমান, ইসলাম ও ইহসান", "ایمان، اسلام اور احسان")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "mishkat",
            titleBn = "মিশকাতুল মাসাবীহ",
            titleUr = "مشکوٰۃ المصابیح",
            arabicTitle = "مشكاة المصابيح",
            compilerBn = "ইমাম খতীব তাবরীযী $rah",
            publisherNoteBn = "মূল ফাইল যুক্ত হলে এখানে প্রদর্শিত হবে। (কোনো নমুনা বা কাল্পনিক হাদিস যুক্ত করা হয়নি।)",
            comingSoon = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "mishkat_ilm",
                    titleBn = "ইলম অধ্যায়",
                    titleUr = "کتاب العلم",
                    babs = listOf(
                        HadithBabMeta("mishkat_ilm_b1", "ইলম অর্জনের মর্যাদা", "علم حاصل کرنے کی فضیلت")
                    )
                )
            )
        )
    )

    suspend fun ensureAssetSeeded(context: Context) = withContext(Dispatchers.IO) {
        val raw = runCatching {
            context.assets.open("data/hadith_library.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull() ?: return@withContext

        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return@withContext
        val arr = root.optJSONArray("entries") ?: return@withContext
        val metaMap = collections.associateBy { it.collectionId }
        val entities = ArrayList<HadithEntryEntity>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val id = o.optString("hadithId", "").trim()
            if (id.isEmpty()) continue
            val colId = o.optString("collectionId", "")
            val colMeta = metaMap[colId]
            val srcNote = o.optString("sourceNote", "")
            entities.add(
                HadithEntryEntity(
                    hadithId = id,
                    collectionId = colId,
                    collectionNameBn = colMeta?.titleBn ?: colId,
                    compiler = colMeta?.compilerBn.orEmpty(),
                    publisher = "মাকতাবাতুল মদীনা / দাওয়াতে ইসলামী ভিত্তিক নোট",
                    edition = "অধ্যয়ন নোট (প্রদত্ত Google Drive ফাইল)",
                    arabicText = o.optString("arabicText", ""),
                    banglaTranslation = o.optString("banglaTranslation", ""),
                    urduTranslation = o.optString("urduTranslation", ""),
                    narrator = "",
                    chapterId = o.optString("chapterId", ""),
                    babId = o.optString("babId", ""),
                    hadithNumber = o.optString("hadithNumber", "${i + 1}"),
                    reference = srcNote,
                    verifiedLicense = true
                )
            )
        }
        if (entities.isNotEmpty()) {
            dao.upsertEntries(entities)
        }
    }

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
