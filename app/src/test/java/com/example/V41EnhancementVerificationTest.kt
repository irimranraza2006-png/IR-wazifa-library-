package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SettingsStore
import com.example.data.local.ShajrahDatabase
import com.example.data.model.ChillaTrackerItem
import com.example.data.model.UserGenderMode
import com.example.data.repository.AdminNoticeItem
import com.example.data.repository.HadithLibraryRepository
import com.example.data.repository.NoticeAudience
import com.example.data.repository.RuhaniIlajRepository
import com.example.data.repository.parseNoticeAudienceAndCategory
import com.example.ui.components.AdminBulkQuizParser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class V41EnhancementVerificationTest {

    private lateinit var context: Context
    private lateinit var db: ShajrahDatabase
    private lateinit var hadithRepo: HadithLibraryRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ShajrahDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        hadithRepo = HadithLibraryRepository(db.hadithLibraryDao())
        context.getSharedPreferences("hadith_seed_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun hadithAssetV3_hasFullArabicInChahalAndNoTransliteration() = runBlocking<Unit> {
        hadithRepo.ensureAssetSeeded(context)
        val chahalEntries = db.hadithLibraryDao().observeEntriesForCollection("chahal_ahadees").first()
        assertEquals(40, chahalEntries.size)
        chahalEntries.forEach { row ->
            assertTrue(
                "Missing Arabic matn in ${row.hadithId}",
                row.arabicText.isNotBlank()
            )
            assertFalse(
                "Unexpected transliteration marker in ${row.hadithId}",
                row.banglaTranslation.contains("বাংলা উচ্চারণ") ||
                    row.banglaTranslation.contains("উচ্চারণ:")
            )
        }
    }

    @Test
    fun ruhaniCatalogV41_hasNoEmptyItemsOrDuplicateTitlesWithinBook() = runBlocking<Unit> {
        val repo = RuhaniIlajRepository(context)
        repo.loadCatalog(forceReload = true)
        val catalog = repo.catalogFlow.value
        assertTrue(catalog.version >= 41)
        assertTrue(catalog.collections.isNotEmpty())
        catalog.collections.forEach { col ->
            val items = repo.getItemsForBook(col.id)
            assertTrue("Book ${col.id} has no items", items.isNotEmpty())
            val seenTitles = HashSet<String>(items.size)
            items.forEach { item ->
                assertTrue(
                    "Empty item content in ${col.id} #${item.serial}",
                    item.arabic.isNotBlank() || item.body.isNotBlank()
                )
                val normalized = item.title.trim().lowercase()
                assertTrue(
                    "Duplicate normalized title '$normalized' in ${col.id}",
                    seenTitles.add(normalized)
                )
            }
        }
    }

    @Test
    fun hadithMetadataExtractors_extractNarratorAndGradingCleanly() {
        val narrator = HadithLibraryRepository.extractNarratorFromHadith(
            arabicText = "عَنْ أَبِي هُرَيْرَةَ قَالَ رَسُولُ اللَّهِ",
            banglaText = "হযরত আবু হুরায়রা (রাযিয়াল্লাহু আনহু) থেকে বর্ণিত, রাসূলুল্লাহ ইরশাদ করেন।",
            urduText = ""
        )
        assertTrue("Expected narrator extracted, got '$narrator'", narrator.contains("আবু হুরায়রা"))

        val gradingSahih = HadithLibraryRepository.extractGradingFromHadith(
            banglaText = "এই হাদীসটি সহীহ বুখারীতে বর্ণিত।",
            urduText = "",
            sourceNote = "সহীহ বুখারী"
        )
        assertTrue(gradingSahih.contains("সহীহ", ignoreCase = true) || gradingSahih.contains("Sahih", ignoreCase = true))

        val gradingFallback = HadithLibraryRepository.extractGradingFromHadith(
            banglaText = "একটি আমলের বর্ণনা",
            urduText = "",
            sourceNote = "মাকতাবাতুল মদীনা"
        )
        assertEquals("যাচাইকৃত উৎস", gradingFallback)
    }

    @Test
    fun adminBulkQuizParser_parsesMultiBlockBanglaAndSpreadsDates() {
        val raw = """
            Q: ফজরের ফরয নামায কত রাকাত?
            A. ২ রাকাত
            B. ৪ রাকাত
            C. ৩ রাকাত
            D. ১ রাকাত
            Ans: A
            Exp: ফজরের ফরয ২ রাকাত।
            ---
            প্রশ্ন: মাগরিবের ফরয নামায কত রাকাত?
            ১. ২ রাকাত
            ২. ৪ রাকাত
            ৩. ৩ রাকাত
            ৪. ১ রাকাত
            উত্তর: C
            ব্যাখ্যা: মাগরিবের ফরয ৩ রাকাত।
        """.trimIndent()

        val items = AdminBulkQuizParser.parse(
            raw = raw,
            topic = "namaz",
            startDateKey = "2026-04-01",
            spreadDaily = true,
            createdBy = "admin"
        )
        assertEquals(2, items.size)
        assertEquals("2026-04-01", items[0].dateKey)
        assertEquals(0, items[0].correctIndex)
        assertEquals("ফজরের ফরয ২ রাকাত।", items[0].explanation)

        assertEquals("2026-04-02", items[1].dateKey)
        assertEquals(2, items[1].correctIndex)
        assertEquals(4, items[1].options.size)
    }

    @Test
    fun adminNoticeAudience_parsesPrefixAndFiltersByGenderMode() {
        val (audFemale, cleanCat) = parseNoticeAudienceAndCategory("[মহিলা] পর্দা ও ফিকহ", "")
        assertEquals(NoticeAudience.FEMALE, audFemale)
        assertEquals("পর্দা ও ফিকহ", cleanCat)

        val femaleNotice = AdminNoticeItem(
            id = "n1",
            title = "মহিলাদের বিশেষ মাসআলা",
            body = "বিস্তারিত",
            category = cleanCat,
            targetAudience = audFemale.key
        )
        assertTrue(femaleNotice.matchesGenderMode(UserGenderMode.FEMALE))
        assertFalse(femaleNotice.matchesGenderMode(UserGenderMode.MALE))

        val allNotice = AdminNoticeItem(
            id = "n2",
            title = "জুমার আমল",
            body = "সবার জন্য",
            category = "সাধারণ নোটিশ",
            targetAudience = "all"
        )
        assertTrue(allNotice.matchesGenderMode(UserGenderMode.MALE))
        assertTrue(allNotice.matchesGenderMode(UserGenderMode.FEMALE))
    }

    @Test
    fun chillaDayNotes_roundTripsThroughSettingsStoreJson() {
        val original = listOf(
            ChillaTrackerItem(
                id = "c1",
                title = "দুরূদ শরীফ",
                totalDays = 40,
                completedDates = setOf("2026-04-01", "2026-04-02"),
                targetCountPerDay = 100,
                note = "ফজরের পর",
                dayNotes = mapOf(1 to "খুশূ-খুযূর সাথে আদায়", 2 to "মা-বাবার জন্য দোয়া")
            )
        )
        val encoded = SettingsStore.serializeChillaItemsJson(original)
        val decoded = SettingsStore.parseChillaItemsJson(encoded)
        assertEquals(1, decoded.size)
        assertEquals(original[0].dayNotes, decoded[0].dayNotes)
        assertEquals(original[0].completedDates, decoded[0].completedDates)
    }
}
