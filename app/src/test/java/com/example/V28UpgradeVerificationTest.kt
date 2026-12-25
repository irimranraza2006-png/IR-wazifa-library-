package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ShajrahDatabase
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.UserGenderMode
import com.example.data.repository.HadithLibraryRepository
import com.example.data.repository.TasbihRepository
import com.example.ui.screens.isBookAllowedForGender
import com.example.util.ArabicTextValidator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.GZIPInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class V28UpgradeVerificationTest {

    private lateinit var context: Context
    private lateinit var db: ShajrahDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ShajrahDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun arabicValidator_rejectsTransliterationAndSymbols_acceptsFullArabic() {
        val badBangla = ArabicTextValidator.validateCustomTasbihArabic("সুবহানাল্লাহি ওয়া বিহামদিহি")
        assertFalse(badBangla.isValid)
        assertNotNull(badBangla.errorMessageBn)

        val badAbbr = ArabicTextValidator.validateCustomTasbihArabic("اللّٰهُمَّ صَلِّ (সাঃ)")
        assertFalse(badAbbr.isValid)

        val goodArabic = ArabicTextValidator.validateCustomTasbihArabic("سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ")
        assertTrue(goodArabic.isValid)

        val goodDurood = ArabicTextValidator.validateCustomTasbihArabic("اللّٰهُمَّ صَلِّ ﷺ")
        assertTrue(goodDurood.isValid)

        val normalized = ArabicTextValidator.normalizeHonorifics(
            "নবী (সাঃ), হযরত আয়েশা রাদিয়াল্লাহু আনহা, ইমাম সাহেব রহমাতুল্লাহি আলাইহি, ইনশাআল্লাহ, সুবহানাল্লাহ"
        )
        assertTrue(normalized.contains("ﷺ"))
        assertTrue(normalized.contains(ArabicTextValidator.FULL_SAW))
        assertTrue(normalized.contains(ArabicTextValidator.FULL_RA_FEMALE))
        assertTrue(normalized.contains(ArabicTextValidator.FULL_RAH_MALE))
        assertTrue(normalized.contains("إِنْ شَاءَ اللّٰهُ"))
        assertTrue(normalized.contains("سُبْحَانَ اللّٰهِ"))
    }

    @Test
    fun tasbihRepository_crudCountersReportsAndBackupRoundTrip() = runBlocking {
        val repo = TasbihRepository(db.tasbihDao())
        repo.ensureBuiltInsSeeded()

        val initial = repo.observeAllTasbihs().first()
        assertTrue(initial.size >= 7)
        initial.forEach { preset ->
            assertTrue("Preset ${preset.id} must be valid Arabic", ArabicTextValidator.validateCustomTasbihArabic(preset.arabicText).isValid)
            assertFalse("Preset ${preset.id} must not use (সাঃ)", preset.arabicText.contains("(সাঃ)"))
        }

        // Reject Bangla transliteration in custom Tasbih
        val invalidRes = repo.createCustomTasbih("ভুল তাসবীহ", "আলহামদুলিল্লাহ", "প্রশংসা", "custom", 33)
        assertTrue(invalidRes.isFailure)

        // Create valid custom Tasbih
        val created = repo.createCustomTasbih("দরূদ", ArabicTextValidator.FULL_SAW, "রহমত ও শান্তি", "durood", 3).getOrThrow()
        assertTrue(repo.incrementCount(created.id, 1, "2026-12-21") == false)
        assertTrue(repo.incrementCount(created.id, 2, "2026-12-21") == true) // Reaches target 3

        val afterInc = db.tasbihDao().getTasbihById(created.id)!!
        assertEquals(3, afterInc.currentCount)
        assertEquals(3L, afterInc.totalLifetimeCount)

        // Built-in preset counter stays independent
        assertEquals(0, db.tasbihDao().getTasbihById("preset_subhanallah")!!.currentCount)

        // Reset clears currentCount but preserves lifetime total and records history
        repo.resetCurrentCount(created.id, "2026-12-21")
        val afterReset = db.tasbihDao().getTasbihById(created.id)!!
        assertEquals(0, afterReset.currentCount)
        assertEquals(3L, afterReset.totalLifetimeCount)

        val report = repo.computePeriodReport(repo.observeAllTasbihs().first(), repo.observeAllDailyLogs().first(), "2026-12-21")
        assertEquals(3, report.todayCount)
        assertEquals(3L, report.lifetimeCount)
        assertEquals(1, report.completedSessionsToday)

        // Backup & restore round-trip into a fresh DB
        val backup = repo.exportBackupJsonObject()
        val db2 = Room.inMemoryDatabaseBuilder(context, ShajrahDatabase::class.java).allowMainThreadQueries().build()
        try {
            val repo2 = TasbihRepository(db2.tasbihDao())
            repo2.importBackupJsonObject(backup)
            val restored = db2.tasbihDao().getTasbihById(created.id)
            assertNotNull(restored)
            assertEquals(3L, restored!!.totalLifetimeCount)
            assertTrue(db2.tasbihDao().getAllHistoryOnce().size >= 2)
        } finally {
            db2.close()
        }
    }

    @Test
    fun hadithLibrary_seedsRealDriveNotesOnly_noFakeCanonHadiths() = runBlocking {
        val repo = HadithLibraryRepository(db.hadithLibraryDao())
        repo.ensureAssetSeeded(context)

        val chahalHits = repo.searchVerifiedEntries("চেহেল")
        assertTrue("Expected real Drive study notes seeded", chahalHits.isNotEmpty())
        assertTrue(db.hadithLibraryDao().observeEntriesForBab("sahih_bukhari", "bukhari_wahy", "bukhari_wahy_b1").first().isEmpty())
        assertTrue(db.hadithLibraryDao().observeEntriesForBab("sahih_muslim", "muslim_iman", "muslim_iman_b1").first().isEmpty())
        assertTrue(db.hadithLibraryDao().observeEntriesForBab("mishkat", "mishkat_ilm", "mishkat_ilm_b1").first().isEmpty())

        repo.collections.forEach { col ->
            assertFalse("Compiler metadata must not use (রহ.)", col.compilerBn.contains("(রহ.)"))
            assertFalse("Title must not use (সাঃ)", col.titleBn.contains("(সাঃ)"))
        }
    }

    @Test
    fun bundledCatalogV28_hasBaharVol1To3SeparatedAndZeroSawSymbols() {
        val file = listOf(
            File("src/main/assets/data/ruhani_ilaj.json.gz"),
            File("app/src/main/assets/data/ruhani_ilaj.json.gz")
        ).firstOrNull { it.exists() } ?: error("ruhani_ilaj.json.gz not found")
        val jsonText = file.inputStream().use { raw ->
            GZIPInputStream(raw).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
        val root = JSONObject(jsonText)
        assertEquals(41, root.getInt("version"))
        val collections = root.getJSONArray("collections")
        val ids = (0 until collections.length()).map { collections.getJSONObject(it).getString("id") }.toSet()
        listOf(
            "bahar_e_shariat_bn_vol1", "bahar_e_shariat_ur_vol1",
            "bahar_e_shariat_bn_vol2", "bahar_e_shariat_ur_vol2",
            "bahar_e_shariat_bn_vol3", "bahar_e_shariat_ur_vol3"
        ).forEach { expected ->
            assertTrue("Missing $expected in catalog v41", expected in ids)
        }
        assertTrue("Bundled catalog v41 must use canonical ﷺ symbol", jsonText.contains("ﷺ"))
    }

    @Test
    fun genderSeparation_hidesWomenBooksFromMaleMode() {
        val womenBook = RuhaniCollectionMeta(id = "khawateen_porda", title = "মহিলাদের পর্দা", subtitle = "", count = 1, intro = "")
        val generalBook = RuhaniCollectionMeta(id = "bahar_e_shariat_bn_vol2", title = "বাহারে শরীয়ত খণ্ড ২", subtitle = "", count = 47, intro = "")
        assertFalse(isBookAllowedForGender(womenBook, UserGenderMode.MALE))
        assertTrue(isBookAllowedForGender(womenBook, UserGenderMode.FEMALE))
        assertTrue(isBookAllowedForGender(generalBook, UserGenderMode.MALE))
        assertTrue(isBookAllowedForGender(generalBook, UserGenderMode.FEMALE))
    }

    @Test
    fun bundledCatalog_loadsThroughAndroidAssetManagerWithoutFileNotFound() = runBlocking {
        val repo = com.example.data.repository.RuhaniIlajRepository(context)
        repo.loadCatalog(forceReload = true)
        val loaded = repo.catalogFlow.value
        assertEquals(41, loaded.version)
        assertEquals(324, loaded.collections.size)
        assertEquals(5661, loaded.totalItemCount)
        assertEquals(null, loaded.errorMessage)
    }
}
