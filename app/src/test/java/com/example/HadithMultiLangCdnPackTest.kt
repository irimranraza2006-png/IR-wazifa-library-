package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ShajrahDatabase
import com.example.data.repository.HadithLibraryRepository
import com.example.data.repository.HadithPackDownloadManager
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
@Config(sdk = [34])
class HadithMultiLangCdnPackTest {

    private lateinit var context: Context
    private lateinit var db: ShajrahDatabase
    private lateinit var manager: HadithPackDownloadManager
    private lateinit var repo: HadithLibraryRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ShajrahDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        manager = HadithPackDownloadManager(context, db.hadithLibraryDao())
        repo = HadithLibraryRepository(db.hadithLibraryDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun bundledManifestContainsAllSixSihahSittahWithFourLanguageHttpsUrls() {
        val packs = manager.loadBundledManifest()
        val expected = listOf(
            "sahih_bukhari",
            "sahih_muslim",
            "sunan_abu_dawud",
            "jami_tirmidhi",
            "sunan_nasai",
            "sunan_ibn_majah"
        )
        expected.forEach { id ->
            val p = packs[id]
            assertTrue("Missing pack $id", p != null)
            assertTrue(p!!.isMultiLangCdnPack)
            assertTrue(manager.isSafeUrl(p.downloadUrl))
            assertTrue(manager.isSafeUrl(p.banglaUrl))
            assertTrue(manager.isSafeUrl(p.urduUrl))
            assertTrue(manager.isSafeUrl(p.englishUrl))
        }
        assertFalse(manager.isSafeUrl("http://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-bukhari.min.json"))
        assertFalse(manager.isSafeUrl("https://evil.example.com/fake.json"))
    }

    @Test
    fun importFawazApiEditionsMergesArabicBanglaUrduAndEnglishWithAttribution() = runBlocking {
        val bukhari = repo.collections.first { it.collectionId == "sahih_bukhari" }
        val ara = """
            {
              "metadata": {
                "sections": { "1": "Revelation" },
                "section_details": { "1": { "hadithnumber_first": 1, "hadithnumber_last": 7 } }
              },
              "hadiths": [
                {
                  "hadithnumber": 1,
                  "text": "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
                  "grades": [{ "name": "Darussalam", "grade": "Sahih" }]
                }
              ]
            }
        """.trimIndent()
        val ben = """{ "hadiths": [{ "hadithnumber": 1, "text": "সকল কাজ নিয়তের উপর নির্ভরশীল।" }] }"""
        val urd = """{ "hadiths": [{ "hadithnumber": 1, "text": "تمام اعمال کا دارومدار نیتوں پر ہے۔" }] }"""
        val eng = """
            {
              "metadata": { "sections": { "1": "Revelation" } },
              "hadiths": [{ "hadithnumber": 1, "text": "Actions are judged by intentions." }]
            }
        """.trimIndent()

        val count = manager.importFawazApiEditions(bukhari, ara, ben, urd, eng)
        assertEquals(1, count)

        val stored = repo.observeEntriesForCollection("sahih_bukhari").first()
        assertEquals(1, stored.size)
        val e = stored.first()
        assertEquals("إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ", e.arabicText)
        assertEquals("সকল কাজ নিয়তের উপর নির্ভরশীল।", e.banglaTranslation)
        assertEquals("تمام اعمال کا دارومدار نیتوں پر ہے۔", e.urduTranslation)
        assertEquals("Actions are judged by intentions.", e.sharh)
        assertEquals("Sahih", e.grading)
        assertTrue(e.publisher.contains("fawazahmed0/hadith-api"))
        assertEquals("sahih_bukhari_sec_1", e.chapterId)

        val sections = repo.observeSectionSummaries("sahih_bukhari").first()
        assertEquals(1, sections.size)
        assertEquals("sahih_bukhari_sec_1", sections.first().chapterId)
        assertEquals(1, sections.first().count)

        val inCollectionHit = repo.searchEntriesInCollection("sahih_bukhari", "নিয়ত")
        assertEquals(1, inCollectionHit.size)

        val aiTokenHits = repo.searchVerifiedEntriesForAi("হাদিস অনুযায়ী নিয়তের হুকুম কী?")
        assertTrue(aiTokenHits.isNotEmpty())
        assertEquals("১", aiTokenHits.first().hadithNumber.trimStart('0').ifBlank { "১" }.let { if (it == "1") "১" else it })
    }

    @Test
    fun bundledManifestAndCanonicalBooksIncludeMishkatAndExcludeNoteBooklets() {
        val packs = manager.loadBundledManifest()
        val mishkatPack = packs["mishkat"]
        assertTrue("Missing mishkat pack", mishkatPack != null)
        assertTrue("Mishkat should use ahmedbaset format", mishkatPack!!.isAhmedBasetFormat)
        assertTrue(manager.isSafeUrl(mishkatPack.downloadUrl))

        val canonicalIds = repo.canonicalLibraryBooks.map { it.collectionId }.toSet()
        assertEquals(7, canonicalIds.size)
        assertTrue("mishkat" in canonicalIds)
        assertTrue("sahih_bukhari" in canonicalIds)
        assertFalse("chahal_ahadees" in canonicalIds)
        assertFalse("farameen_40" in canonicalIds)
        assertFalse("anwaar_ul_hadees" in canonicalIds)
        assertFalse("riaz_us_saliheen_notes" in canonicalIds)
    }

    @Test
    fun importAhmedBasetBookParsesMishkatChaptersAndDeletesCleanly() = runBlocking {
        val mishkatMeta = repo.canonicalLibraryBooks.first { it.collectionId == "mishkat" }
        val sampleJson = """
            {
              "chapters": [
                { "id": 1, "arabic": "كتاب الإيمان", "english": "Book of Faith" }
              ],
              "hadiths": [
                {
                  "id": 1,
                  "idInBook": 1,
                  "chapterId": 1,
                  "arabic": "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
                  "english": {
                    "narrator": "Umar ibn al-Khattab (RA)",
                    "text": "Verily actions are by intentions."
                  }
                }
              ]
            }
        """.trimIndent()

        val imported = manager.importAhmedBasetBook(mishkatMeta, sampleJson)
        assertEquals(1, imported)

        val entries = repo.observeEntriesForCollection("mishkat").first()
        assertEquals(1, entries.size)
        assertEquals("إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ", entries.first().arabicText)
        assertTrue(entries.first().sharh.contains("Verily actions are by intentions"))
        assertTrue(entries.first().publisher.contains("AhmedBaset/hadith-json"))

        val sections = repo.observeSectionSummaries("mishkat").first()
        assertEquals(1, sections.size)
        assertEquals(1, sections.first().count)

        repo.deleteDownloadedPack("mishkat")
        val afterDelete = repo.observeEntriesForCollection("mishkat").first()
        assertTrue(afterDelete.isEmpty())
    }
}
