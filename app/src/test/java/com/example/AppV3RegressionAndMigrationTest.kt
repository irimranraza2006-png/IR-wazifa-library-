package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.RuhaniCollectionEntity
import com.example.data.local.RuhaniItemEntity
import com.example.data.local.RuhaniLibraryDatabase
import com.example.data.local.RuhaniMetaEntity
import com.example.data.local.SettingsStore
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.test.runTest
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
class AppV3RegressionAndMigrationTest {

    private lateinit var context: Context
    private lateinit var inMemoryDb: RuhaniLibraryDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        inMemoryDb = Room.inMemoryDatabaseBuilder(context, RuhaniLibraryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        inMemoryDb.close()
    }

    @Test
    fun `settings store preserves privacy defaults and persists toggles`() = runTest {
        val freshDefaults = com.example.data.model.AppSettings()
        assertFalse(freshDefaults.appLockEnabled)
        assertTrue(freshDefaults.aiCloudEnabled)
        assertTrue(freshDefaults.aiIncludeProfileMemory)
        assertTrue(freshDefaults.aiAllowHistoryContext)

        val store = SettingsStore(context)
        store.setAppLockEnabled(true)
        store.setAiCloudEnabled(false)
        store.setAiIncludeProfileMemory(false)
        store.setAiAllowHistoryContext(false)
        store.setLastContentUpdateCheckMs(1_700_000_000_000L)

        val updated = store.currentSettings()
        assertTrue(updated.appLockEnabled)
        assertFalse(updated.aiCloudEnabled)
        assertFalse(updated.aiIncludeProfileMemory)
        assertFalse(updated.aiAllowHistoryContext)
        assertEquals(1_700_000_000_000L, updated.lastContentUpdateCheckMs)

        // Restore defaults cleanly so sibling tests stay isolated
        store.setAppLockEnabled(false)
        store.setAiCloudEnabled(true)
        store.setAiIncludeProfileMemory(true)
        store.setAiAllowHistoryContext(true)
    }

    @Test
    fun `offline room database supports metadata collections fts4 and prefix search`() = runTest {
        val dao = inMemoryDb.libraryDao()
        dao.upsertMeta(
            RuhaniMetaEntity(
                version = 26,
                updatedAt = "2026-12-20",
                totalItems = 1,
                isFromOnlineSync = false
            )
        )
        dao.insertCollections(
            listOf(
                RuhaniCollectionEntity(
                    id = "bahar_e_shariat_bn_vol1",
                    sortOrder = 0,
                    title = "বাহারে শরীয়ত — খণ্ড ১",
                    subtitle = "পৃষ্ঠা ১–১২৩৫",
                    count = 1,
                    intro = "",
                    hadithsJson = "[]"
                )
            )
        )
        dao.insertItems(
            listOf(
                RuhaniItemEntity(
                    id = "bahar_bn_v1_001",
                    collectionId = "bahar_e_shariat_bn_vol1",
                    serial = 1,
                    title = "ইসলামের বুনিয়াদি আকীদা",
                    arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ",
                    body = "ঈমান ও আকীদা সংক্রান্ত বিশুদ্ধ বর্ণনা ও দলিল।",
                    source = "বাহারে শরীয়ত খণ্ড ১",
                    categoryKey = "GENERAL",
                    countTarget = 1,
                    suggestedTargetsJson = "[]",
                    keywordsText = "আকীদা\u001Fঈমান\u001Fবাহারে শরীয়ত"
                )
            )
        )

        val meta = dao.getMeta()
        assertEquals(26, meta?.version)
        assertEquals(1, dao.getAllCollections().size)

        val prefixHits = dao.searchByPrefixLike("আকী", 20)
        assertEquals(1, prefixHits.size)
        assertEquals("bahar_bn_v1_001", prefixHits.first().id)

        val ftsHits = dao.searchFts("আকীদা*", 20)
        assertEquals(1, ftsHits.size)
    }

    @Test
    fun `prayer times remain strictly ordered and finite for default city`() {
        val prevTz = java.util.TimeZone.getDefault()
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Asia/Dhaka"))
        try {
            val city = PrayerTimeCalculator.cityById("dhaka")
            val times = PrayerTimeCalculator.calculate(city.latitude, city.longitude)
            assertTrue(times.fajrMinutes < times.sunriseMinutes)
            assertTrue(times.sunriseMinutes < times.zuhrMinutes)
            assertTrue(times.zuhrMinutes < times.asrMinutes)
            assertTrue(times.asrMinutes < times.maghribMinutes)
            assertTrue(times.maghribMinutes < times.ishaMinutes)
            assertTrue(times.qiblaDegrees.isFinite())
        } finally {
            java.util.TimeZone.setDefault(prevTz)
        }
    }

    @Test
    fun `truncated or corrupted remote catalog file is rejected before touching database`() {
        val repo = com.example.data.repository.RuhaniIlajRepository(context)
        val truncatedFile = java.io.File(context.cacheDir, "qa_truncated_catalog.json")
        try {
            // Valid header but truncated mid-items array (simulates dropped network download)
            truncatedFile.writeText(
                """{"version":99,"updatedAt":"2026-12-20","collections":[{"id":"c1","title":"Book"}],"items":[{"id":"i1","title":"Partial"""
            )
            val result = repo.validateCatalogFileFully(truncatedFile, minCollections = 1)
            assertEquals(null, result)

            // Corrupted binary garbage
            truncatedFile.writeBytes(byteArrayOf(0x1f, 0x8b.toByte(), 0x00, 0x01, 0x02, 0x03))
            assertEquals(null, repo.validateCatalogFileFully(truncatedFile, minCollections = 1))
        } finally {
            truncatedFile.delete()
        }
    }

    @Test
    fun `valid remote catalog file passes full EOF validation`() {
        val repo = com.example.data.repository.RuhaniIlajRepository(context)
        val validFile = java.io.File(context.cacheDir, "qa_valid_catalog.json")
        try {
            validFile.writeText(
                """{"version":27,"updatedAt":"2026-12-21","collections":[{"id":"c1","title":"Book 1"}],"items":[{"id":"i1","collectionId":"c1","title":"Ch 1","body":"Text"}]}"""
            )
            val header = repo.validateCatalogFileFully(validFile, minCollections = 1)
            assertTrue(header != null)
            assertEquals(27, header?.version)
            assertEquals(1, header?.collectionCount)
            assertEquals(1, header?.itemCount)

            // Reject downgrade/shrunk collection count
            assertEquals(null, repo.validateCatalogFileFully(validFile, minCollections = 2))
        } finally {
            validFile.delete()
        }
    }

    @Test
    fun `bookmarks and personal notes stay intact across privacy and language updates`() = runTest {
        val store = SettingsStore(context)
        store.toggleRuhaniBookmark("bahar_bn_v1_010")
        store.saveRuhaniNote("bahar_bn_v1_010", "গুরুত্বপূর্ণ অযুর মাসআলা")

        // Simulate user changing privacy controls and switching languages
        store.setAppLockEnabled(true)
        store.setAiCloudEnabled(false)
        store.updateLanguage(com.example.data.model.AppLanguage.URDU)
        store.updateLanguage(com.example.data.model.AppLanguage.BANGLA)

        val settings = store.currentSettings()
        assertTrue(settings.ruhaniBookmarks.contains("bahar_bn_v1_010"))
        assertEquals("গুরুত্বপূর্ণ অযুর মাসআলা", settings.ruhaniNotes["bahar_bn_v1_010"])

        // Restore defaults cleanly so sibling tests stay isolated
        store.setAppLockEnabled(false)
        store.setAiCloudEnabled(true)
    }

    @Test
    fun `notification routing separates 5-waqt wazifa extras from nightly nayk aamal reminder`() {
        val defaults = com.example.data.model.AppSettings()
        assertTrue(defaults.naykAamalReminderEnabled)
        assertTrue(defaults.naykAamalReminderHour >= 21)
        assertTrue(
            com.example.notifications.WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE !=
                com.example.notifications.WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL
        )
        assertEquals("extra_open_waqt_profile", com.example.notifications.WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE)
        assertEquals("extra_open_nayk_aamal", com.example.notifications.WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL)
    }
}
