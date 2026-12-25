package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ShajrahDatabase
import com.example.data.repository.HadithLibraryRepository
import com.example.data.repository.HadithPackDownloadManager
import com.example.data.repository.RuhaniIlajRepository
import com.example.util.ArabicTextValidator
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HadithAndBaharV29VerificationTest {

    private lateinit var context: Context
    private lateinit var db: ShajrahDatabase
    private lateinit var hadithRepo: HadithLibraryRepository
    private lateinit var packManager: HadithPackDownloadManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ShajrahDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        hadithRepo = HadithLibraryRepository(db.hadithLibraryDao())
        packManager = HadithPackDownloadManager(context, db.hadithLibraryDao())
        context.getSharedPreferences("hadith_seed_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun hadithAssetV2_seedsFull40PairedBooksAndKeepsCanonicalBooksEmpty() = runBlocking {
        hadithRepo.ensureAssetSeeded(context)

        val counts = hadithRepo.getCollectionCounts()
        assertEquals(40, counts["chahal_ahadees"])
        assertEquals(40, counts["farameen_40"])
        assertEquals(5, counts["anwaar_ul_hadees"])
        assertEquals(76, counts["riaz_us_saliheen_notes"])

        // Zero fake/sample Hadiths in all 6 Sihah Sittah + Mishkat
        listOf(
            "sahih_bukhari", "sahih_muslim", "sunan_abu_dawud",
            "jami_tirmidhi", "sunan_nasai", "sunan_ibn_majah", "mishkat"
        ).forEach { colId ->
            assertEquals("Expected 0 fake rows in $colId", 0, counts[colId])
        }
    }

    @Test
    fun hadithPackDownloader_enforcesHttpsAllowlistAndNormalizesHonorifics() = runBlocking {
        assertTrue(packManager.isSafeUrl("https://raw.githubusercontent.com/irimranraza2006-png/IR-wazifa-library-/main/pack.json"))
        assertTrue(packManager.isSafeUrl("https://firebasestorage.googleapis.com/v0/b/test/o/pack.json"))
        assertFalse(packManager.isSafeUrl("http://raw.githubusercontent.com/test/pack.json"))
        assertFalse(packManager.isSafeUrl("https://evil.example.com/pack.json"))

        val bukhari = hadithRepo.collections.first { it.collectionId == "sahih_bukhari" }
        val mockPack = """
            {
              "publisher": "Test Verified Pack",
              "edition": "Unit Test",
              "entries": [
                {
                  "hadithId": "test_bukhari_1",
                  "chapterId": "bukhari_wahy",
                  "babId": "bukhari_wahy_b1",
                  "hadithNumber": "1",
                  "arabicText": "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ",
                  "banglaTranslation": "নবীজি ﷺ বলেছেন নিয়তই মূল।",
                  "urduTranslation": "اعمال کا دارومدار نیتوں پر ہے"
                }
              ]
            }
        """.trimIndent()
        val imported = packManager.importPackJson(bukhari, mockPack)
        assertEquals(1, imported)
        assertEquals(1, db.hadithLibraryDao().countEntriesForCollection("sahih_bukhari"))
        val rows = hadithRepo.searchVerifiedEntries("নিয়তই মূল")
        assertTrue(rows.isNotEmpty())
        assertTrue(rows.first().banglaTranslation.contains("ﷺ"))
        assertTrue(rows.first().banglaTranslation.contains(ArabicTextValidator.FULL_SAW))
    }

    @Test
    fun baharVolumesV29_haveNoBareTitlesUrlsOrAiDisclaimerDummyEntries() = runBlocking {
        val repo = RuhaniIlajRepository(context)
        repo.loadCatalog(forceReload = true)
        val baharIds = listOf(
            "bahar_e_shariat_bn_vol1", "bahar_e_shariat_ur_vol1",
            "bahar_e_shariat_bn_vol2", "bahar_e_shariat_ur_vol2",
            "bahar_e_shariat_bn_vol3", "bahar_e_shariat_ur_vol3"
        )
        val bareRx = Regex("^(খণ্ড|جلد)\\s*[0-9০-৯۰-۹]+$")
        val urlRx = Regex("https?://|www\\.|docs\\.google\\.com", RegexOption.IGNORE_CASE)
        for (cid in baharIds) {
            val items = repo.getItemsForBook(cid)
            assertTrue("Expected items in $cid", items.isNotEmpty())
            for (it in items) {
                assertFalse("Bare title in $cid: ${it.title}", bareRx.matches(it.title.trim()))
                assertFalse("URL leaked in $cid #${it.serial}", urlRx.containsMatchIn(it.title + " " + it.body))
                assertFalse("COMPLETE FINAL leaked in $cid #${it.serial}", it.title.contains("COMPLETE FINAL", ignoreCase = true))
                assertFalse("Abbreviation leaked in $cid #${it.serial}", (it.title + it.body).contains("(সাঃ)"))
            }
        }
    }
}
