package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AmalProgressEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CustomAmalEntity
import com.example.data.local.SHAJRAH_MIGRATION_1_2
import com.example.data.local.SHAJRAH_MIGRATION_2_3
import com.example.data.local.SettingsStore
import com.example.data.local.ShajrahDatabase
import com.example.data.model.HadithTranslationLanguage
import com.example.data.model.HanafiPrayerSpecs
import com.example.data.model.PrayerFardStatus
import com.example.data.model.QazaNamazCounts
import com.example.data.repository.HadithLibraryRepository
import com.example.data.repository.NamazTrackingRepository
import com.example.data.repository.ShajrahRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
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
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NamazTrackingAndHadithTest {

    private lateinit var context: Context
    private lateinit var db: ShajrahDatabase
    private lateinit var settingsStore: SettingsStore
    private lateinit var namazRepo: NamazTrackingRepository
    private lateinit var hadithRepo: HadithLibraryRepository
    private lateinit var shajrahRepo: ShajrahRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ShajrahDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        settingsStore = SettingsStore(context)
        namazRepo = NamazTrackingRepository(db.namazTrackingDao(), settingsStore)
        hadithRepo = HadithLibraryRepository(db.hadithLibraryDao())
        shajrahRepo = ShajrahRepository(
            context = context,
            dao = db.shajrahDao(),
            settingsStore = settingsStore,
            namazTrackingDao = db.namazTrackingDao(),
            hadithLibraryDao = db.hadithLibraryDao()
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `hanafi specs match daily fard sunnah and witr rakats`() {
        assertEquals(5, HanafiPrayerSpecs.dailyPlannedFardCount())
        assertEquals(17, HanafiPrayerSpecs.dailyPlannedFardRakats())
        assertEquals(12, HanafiPrayerSpecs.dailyPlannedSunnahMuakkadahRakats())
        assertEquals(8, HanafiPrayerSpecs.dailyPlannedSunnahGhairMuakkadahRakats())
        assertEquals(3, HanafiPrayerSpecs.dailyPlannedWitrRakats())
        assertTrue(HanafiPrayerSpecs.ISHA.hasWitrWajib)
        assertFalse(HanafiPrayerSpecs.FAJR.hasWitrWajib)
        assertEquals(2, HanafiPrayerSpecs.JUMA.fardRakats)
        assertEquals(8, HanafiPrayerSpecs.JUMA.sunnahMuakkadahRakats)
    }

    @Test
    fun `fard sunnah witr and nafl tracking stay independent and missing nafl is never missed`() = runTest {
        val dateKey = "2026-12-20"
        namazRepo.setFardStatus(dateKey, "fajr", PrayerFardStatus.PRAYED)
        namazRepo.toggleSunnahCategory(dateKey, "fajr", isMuakkadah = true, rakats = 2, done = true)
        namazRepo.toggleSunnahCategory(dateKey, "asr", isMuakkadah = false, rakats = 4, done = true)
        namazRepo.setWitrStatus(dateKey, PrayerFardStatus.PRAYED)

        // Nafl goal is 4, completed is 0 -> must NOT appear as missed fard
        val summary = namazRepo.observeDailySummary(dateKey, defaultNaflGoal = 4).first()
        assertEquals(1, summary.fardPrayedCount)
        assertEquals(2, summary.fardRakats)
        assertEquals(0, summary.fardMissedCount)
        assertEquals(2, summary.sunnahMuakkadahRakats)
        assertEquals(4, summary.sunnahGhairMuakkadahRakats)
        assertEquals(PrayerFardStatus.PRAYED, summary.witrStatus)
        assertEquals(3, summary.witrRakats)
        assertEquals(4, summary.naflGoalRakats)
        assertEquals(0, summary.naflCompletedRakats)
        assertEquals(11, summary.totalRakats) // 2 fard + 2 SM + 4 SGM + 3 Witr + 0 Nafl
        assertEquals(4, summary.totalPrayersCompleted) // 1 fard + 2 sunnah + 1 witr

        // Add Nafl rakats and ensure counts update cleanly
        namazRepo.adjustNaflForDate(dateKey, deltaRakats = 2, deltaPrayers = 1, defaultGoalRakats = 6)
        val afterNafl = namazRepo.observeDailySummary(dateKey, defaultNaflGoal = 6).first()
        assertEquals(6, afterNafl.naflGoalRakats)
        assertEquals(2, afterNafl.naflCompletedRakats)
        assertEquals(1, afterNafl.naflPrayerCount)
        assertEquals(13, afterNafl.totalRakats)
        assertEquals(5, afterNafl.totalPrayersCompleted)

        // Strictly separate from Amal progress table
        assertTrue(db.shajrahDao().getAllProgressOnce().isEmpty())
    }

    @Test
    fun `autoMarkEndedWaqtsAsMissed marks only pending ended waqts and never touches qaza balance`() = runTest {
        val dateKey = "2026-12-20"
        settingsStore.updateQazaCounts(QazaNamazCounts(fajr = 5, zuhr = 3, asr = 2, maghrib = 1, isha = 4, witr = 2))

        namazRepo.setFardStatus(dateKey, "fajr", PrayerFardStatus.PRAYED)
        namazRepo.setFardStatus(dateKey, "zuhr", PrayerFardStatus.QAZA_CONFIRMED)
        // asr, maghrib are PENDING and ended; isha is PENDING and NOT ended yet
        val endMinutes = mapOf(
            "fajr" to 380,
            "zuhr" to 920,
            "asr" to 1050,
            "maghrib" to 1140,
            "isha" to 1439
        )

        val marked = namazRepo.autoMarkEndedWaqtsAsMissed(
            dateKey = dateKey,
            currentMinuteOfDay = 1150,
            waqtEndMinutes = endMinutes
        )

        assertEquals(2, marked) // only asr and maghrib
        assertEquals(PrayerFardStatus.PRAYED.key, db.namazTrackingDao().getLog(dateKey, "fajr")?.fardStatus)
        assertEquals(PrayerFardStatus.QAZA_CONFIRMED.key, db.namazTrackingDao().getLog(dateKey, "zuhr")?.fardStatus)
        assertEquals(PrayerFardStatus.MISSED.key, db.namazTrackingDao().getLog(dateKey, "asr")?.fardStatus)
        assertEquals(PrayerFardStatus.MISSED.key, db.namazTrackingDao().getLog(dateKey, "maghrib")?.fardStatus)
        assertEquals(null, db.namazTrackingDao().getLog(dateKey, "isha"))

        // Qaza balance must remain completely untouched
        val qazaAfter = settingsStore.currentSettings().qazaCounts
        assertEquals(5, qazaAfter.fajr)
        assertEquals(3, qazaAfter.zuhr)
        assertEquals(2, qazaAfter.asr)
        assertEquals(1, qazaAfter.maghrib)
        assertEquals(4, qazaAfter.isha)
        assertEquals(2, qazaAfter.witr)
        assertTrue(db.namazTrackingDao().getAllQazaTransactionsOnce().isEmpty())
    }

    @Test
    fun `confirmQazaPrayed is idempotent clamps non negative and records audit log`() = runTest {
        settingsStore.updateQazaCounts(QazaNamazCounts(fajr = 1, zuhr = 0, witr = 2))
        val dateKey = "2026-12-19"
        namazRepo.setFardStatus(dateKey, "fajr", PrayerFardStatus.MISSED)

        val first = namazRepo.confirmQazaPrayed(
            waqtId = "fajr",
            txId = "tx_fajr_unique_001",
            dateKey = dateKey,
            markDailyLogConfirmed = true,
            logDateKey = dateKey
        )
        val duplicate = namazRepo.confirmQazaPrayed(
            waqtId = "fajr",
            txId = "tx_fajr_unique_001",
            dateKey = dateKey,
            markDailyLogConfirmed = true,
            logDateKey = dateKey
        )
        assertTrue(first)
        assertFalse(duplicate)
        assertEquals(0, settingsStore.currentSettings().qazaCounts.fajr)
        assertEquals(1, db.namazTrackingDao().getAllQazaTransactionsOnce().size)

        // Daily log updated to QAZA_CONFIRMED + audit log recorded once
        assertEquals(PrayerFardStatus.QAZA_CONFIRMED.key, db.namazTrackingDao().getLog(dateKey, "fajr")?.fardStatus)
        val audits = db.namazTrackingDao().getAllAuditLogsOnce()
        assertEquals(1, audits.size)
        assertEquals("fardStatus", audits.first().fieldChanged)
        assertEquals("missed", audits.first().oldValue)
        assertEquals("qaza_confirmed", audits.first().newValue)

        // Confirming zuhr when already 0 must clamp at 0
        assertTrue(namazRepo.confirmQazaPrayed(waqtId = "zuhr", txId = "tx_zuhr_clamp"))
        assertEquals(0, settingsStore.currentSettings().qazaCounts.zuhr)

        // Witr Qaza confirmation updates separate Witr balance & isha.witrStatus
        assertTrue(
            namazRepo.confirmQazaPrayed(
                waqtId = "witr",
                txId = "tx_witr_001",
                dateKey = dateKey,
                markDailyLogConfirmed = true,
                logDateKey = dateKey
            )
        )
        assertEquals(1, settingsStore.currentSettings().qazaCounts.witr)
        assertEquals(PrayerFardStatus.QAZA_CONFIRMED.key, db.namazTrackingDao().getLog(dateKey, "isha")?.witrStatus)

        // setInitialQazaBalance sanitizes negatives and writes diff transactions
        namazRepo.setInitialQazaBalance(QazaNamazCounts(fajr = -3, zuhr = 4, asr = 0, maghrib = 0, isha = 0, witr = 1))
        val afterInit = settingsStore.currentSettings().qazaCounts
        assertEquals(0, afterInit.fajr)
        assertEquals(4, afterInit.zuhr)
        assertEquals(1, afterInit.witr)
    }

    @Test
    fun `weekly saturday to friday and monthly reports compute dual counts accurately`() = runTest {
        val wednesday = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 16, 12, 0, 0)
        }
        val keys = HanafiPrayerSpecs.saturdayToFridayKeys(wednesday)
        assertEquals(7, keys.size)
        assertEquals("2026-12-12", keys.first()) // Saturday
        assertEquals("2026-12-18", keys.last())  // Friday

        namazRepo.setFardStatus("2026-12-12", "fajr", PrayerFardStatus.PRAYED)
        namazRepo.setFardStatus("2026-12-12", "zuhr", PrayerFardStatus.PRAYED)
        namazRepo.setFardStatus("2026-12-15", "maghrib", PrayerFardStatus.QAZA_CONFIRMED)
        namazRepo.setWitrStatus("2026-12-15", PrayerFardStatus.PRAYED)
        namazRepo.setNaflForDate("2026-12-18", completedRakats = 4, prayerCount = 2, targetRakats = 4)

        val weekly = namazRepo.observeWeeklyReport(defaultNaflGoal = 4, referenceCalendar = wednesday).first()
        assertEquals("2026-12-12", weekly.startDateKey)
        assertEquals("2026-12-18", weekly.endDateKey)
        assertEquals(3, weekly.trackedDays)
        assertEquals(3, weekly.totalFardPrayed)
        assertEquals(1, weekly.totalWitrPrayed)
        assertEquals(2, weekly.totalNaflPrayers)
        assertEquals(6, weekly.totalPrayersCompleted)
        assertEquals(16, weekly.totalRakats) // (2+4) + (3+3) + 4
        assertEquals(35, weekly.plannedFardTotal)

        val monthly = namazRepo.observeMonthlyReport(2026, Calendar.DECEMBER, defaultNaflGoal = 4).first()
        assertEquals(31, monthly.days.size)
        assertEquals(2, monthly.fardPrayedTotal)
        assertEquals(1, monthly.fardQazaConfirmedTotal)
        assertEquals(1, monthly.totalWitrPrayed)
        assertEquals(4, monthly.totalNaflRakats)
        assertEquals(16, monthly.totalRakats)
    }

    @Test
    fun `hadith library enforces bn or ur only has zero fake rows and persists bookmarks`() = runTest {
        assertEquals(11, hadithRepo.collections.size)
        assertEquals(
            listOf(
                "chahal_ahadees",
                "farameen_40",
                "anwaar_ul_hadees",
                "riaz_us_saliheen_notes",
                "sahih_bukhari",
                "sahih_muslim",
                "sunan_abu_dawud",
                "jami_tirmidhi",
                "sunan_nasai",
                "sunan_ibn_majah",
                "mishkat"
            ),
            hadithRepo.collections.map { it.collectionId }
        )
        assertTrue(hadithRepo.collections.all { it.chapters.isNotEmpty() && it.chapters.all { c -> c.babs.isNotEmpty() } })

        // Zero fake/sample Hadith rows across all canonical Sihah Sittah + Mishkat
        listOf(
            "sahih_bukhari", "sahih_muslim", "sunan_abu_dawud",
            "jami_tirmidhi", "sunan_nasai", "sunan_ibn_majah", "mishkat"
        ).forEach { colId ->
            assertEquals(0, db.hadithLibraryDao().countEntriesForCollection(colId))
        }
        assertTrue(hadithRepo.searchVerifiedEntries("নিয়ত").isEmpty())

        // Trilingual bn/ur/en accepted; unsupported codes safely fall back to bn
        assertEquals(HadithTranslationLanguage.ENGLISH, HadithTranslationLanguage.fromCode("en"))
        assertEquals(HadithTranslationLanguage.BANGLA, HadithTranslationLanguage.fromCode("bn"))
        assertEquals(HadithTranslationLanguage.URDU, HadithTranslationLanguage.fromCode("ur"))
        assertEquals(HadithTranslationLanguage.BANGLA, HadithTranslationLanguage.fromCode("fr"))

        settingsStore.setHadithTranslationLang("fr")
        assertEquals("bn", settingsStore.currentSettings().hadithTranslationLang)
        settingsStore.setHadithTranslationLang("en")
        assertEquals("en", settingsStore.currentSettings().hadithTranslationLang)
        settingsStore.setHadithTranslationLang("ur")
        assertEquals("ur", settingsStore.currentSettings().hadithTranslationLang)

        // Room bookmarks and last-read state work independently of content availability
        val added = hadithRepo.toggleBookmark("bukhari_1", "sahih_bukhari", "bukhari_wahy", "bukhari_wahy_b1", "নিয়তের বিবরণ")
        assertTrue(added)
        assertEquals(1, hadithRepo.observeBookmarks().first().size)
        hadithRepo.saveLastRead("sahih_bukhari", "bukhari_wahy", "bukhari_wahy_b1", "bukhari_1", scrollIndex = 3)
        val states = hadithRepo.observeReadingStates().first()
        assertEquals(1, states.size)
        assertEquals("bukhari_wahy_b1", states.first().lastBabId)

        val removed = hadithRepo.toggleBookmark("bukhari_1", "sahih_bukhari", "bukhari_wahy", "bukhari_wahy_b1", "নিয়তের বিবরণ")
        assertFalse(removed)
        assertTrue(hadithRepo.observeBookmarks().first().isEmpty())

        // Reset back to default
        settingsStore.setHadithTranslationLang("bn")
    }

    @Test
    fun `backup restore round trip is deduplicated and legacy backups preserve new settings and privacy flags`() = runTest {
        settingsStore.setAppLockEnabled(true)
        settingsStore.setAiCloudEnabled(false)
        settingsStore.setNamazSunnahTrackingEnabled(false)
        settingsStore.setNaflDailyGoalRakats(8)
        settingsStore.setNamazReportDefaultView("weekly")
        settingsStore.setHadithTranslationLang("ur")
        settingsStore.setHadithArabicFontSize(28f)
        settingsStore.setHadithTranslationFontSize(18f)
        settingsStore.setHadithShowBothTranslations(true)
        settingsStore.updateQazaCounts(QazaNamazCounts(fajr = 4, zuhr = 3, asr = 2, maghrib = 1, isha = 0, witr = 2))

        namazRepo.setFardStatus("2026-12-20", "fajr", PrayerFardStatus.PRAYED, recordAudit = true)
        namazRepo.setNaflForDate("2026-12-20", completedRakats = 6, prayerCount = 3, targetRakats = 8)
        namazRepo.confirmQazaPrayed("fajr", txId = "backup_tx_01", dateKey = "2026-12-20")
        hadithRepo.toggleBookmark("h_100", "sahih_muslim", "muslim_iman", "muslim_iman_b1", "ঈমানের বিবরণ")
        hadithRepo.saveLastRead("sahih_muslim", "muslim_iman", "muslim_iman_b1", "h_100")

        val exportedJson = shajrahRepo.exportBackupJson()

        // Restore twice onto the same DB -> zero duplicates
        assertTrue(shajrahRepo.importBackupJson(exportedJson).isSuccess)
        assertTrue(shajrahRepo.importBackupJson(exportedJson).isSuccess)

        assertEquals(1, db.namazTrackingDao().getAllLogsOnce().size)
        assertEquals(1, db.namazTrackingDao().getAllNaflOnce().size)
        assertEquals(1, db.namazTrackingDao().getAllQazaTransactionsOnce().size)
        assertEquals(1, db.namazTrackingDao().getAllAuditLogsOnce().size)
        assertEquals(1, db.hadithLibraryDao().getAllBookmarksOnce().size)
        assertEquals(1, db.hadithLibraryDao().getAllReadingStatesOnce().size)

        // Legacy backup without new keys preserves all 4 privacy flags & all 7 new settings
        val legacyJson = """{"version":2,"settings":{"themeMode":"dark","language":"bn"}}"""
        assertTrue(shajrahRepo.importBackupJson(legacyJson).isSuccess)
        val afterLegacy = settingsStore.currentSettings()
        assertTrue(afterLegacy.appLockEnabled)
        assertFalse(afterLegacy.aiCloudEnabled)
        assertFalse(afterLegacy.namazSunnahTrackingEnabled)
        assertEquals(8, afterLegacy.naflDailyGoalRakats)
        assertEquals("weekly", afterLegacy.namazReportDefaultView)
        assertEquals("ur", afterLegacy.hadithTranslationLang)
        assertEquals(28f, afterLegacy.hadithArabicFontSizeSp)
        assertEquals(18f, afterLegacy.hadithTranslationFontSizeSp)
        assertTrue(afterLegacy.hadithShowBothTranslations)

        // Restore defaults cleanly so sibling tests stay isolated
        settingsStore.setAppLockEnabled(false)
        settingsStore.setAiCloudEnabled(true)
        settingsStore.setNamazSunnahTrackingEnabled(true)
        settingsStore.setNaflDailyGoalRakats(4)
        settingsStore.setNamazReportDefaultView("daily")
        settingsStore.setHadithTranslationLang("bn")
        settingsStore.setHadithShowBothTranslations(false)
    }

    @Test
    fun `non destructive migration 1 to 2 preserves v1 rows and creates all 7 new tables`() = runTest {
        val dbFile = File(context.cacheDir, "migration_test_shajrah_v1_v2.db")
        if (dbFile.exists()) dbFile.delete()
        try {
            // Create genuine SQLite v1 schema with existing user rows
            val rawV1 = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            rawV1.execSQL(
                "CREATE TABLE `custom_amals` (`id` TEXT NOT NULL, `profileId` TEXT NOT NULL, `sectionId` TEXT NOT NULL, `title` TEXT NOT NULL, `arabic` TEXT NOT NULL, `translation` TEXT NOT NULL, `virtue` TEXT NOT NULL, `countTarget` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )
            rawV1.execSQL(
                "CREATE TABLE `amal_progress` (`amalId` TEXT NOT NULL, `completed` INTEGER NOT NULL, `currentCount` INTEGER NOT NULL, `targetCount` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`amalId`))"
            )
            rawV1.execSQL(
                "CREATE TABLE `bookmarks` (`amalId` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`amalId`))"
            )
            rawV1.execSQL(
                "INSERT INTO `custom_amals` VALUES ('c1', 'fajr', 'fajr_s2', 'দোয়া', 'سبحان الله', 'পবিত্র', 'ফজিলত', 33, 1000)"
            )
            rawV1.execSQL("INSERT INTO `amal_progress` VALUES ('fajr_a1', 1, 33, 33, 2000)")
            rawV1.execSQL("INSERT INTO `bookmarks` VALUES ('fajr_a1', 3000)")
            rawV1.version = 1
            rawV1.close()

            // Run Room with SHAJRAH_MIGRATION_1_2 + SHAJRAH_MIGRATION_2_3 (v1 -> v3 non-destructive)
            val migratedDb = Room.databaseBuilder(context, ShajrahDatabase::class.java, dbFile.absolutePath)
                .addMigrations(SHAJRAH_MIGRATION_1_2, SHAJRAH_MIGRATION_2_3)
                .allowMainThreadQueries()
                .build()
            try {
                val customs = migratedDb.shajrahDao().getAllCustomAmalsOnce()
                val progress = migratedDb.shajrahDao().getAllProgressOnce()
                val bookmarks = migratedDb.shajrahDao().getAllBookmarksOnce()
                assertEquals(1, customs.size)
                assertEquals("c1", customs.first().id)
                assertEquals(1, progress.size)
                assertEquals("fajr_a1", progress.first().amalId)
                assertEquals(1, bookmarks.size)
                assertEquals("fajr_a1", bookmarks.first().amalId)

                // Verify new v2 & v3 tables exist and work without error
                assertTrue(migratedDb.namazTrackingDao().getAllLogsOnce().isEmpty())
                assertTrue(migratedDb.namazTrackingDao().getAllNaflOnce().isEmpty())
                assertTrue(migratedDb.namazTrackingDao().getAllQazaTransactionsOnce().isEmpty())
                assertTrue(migratedDb.namazTrackingDao().getAllAuditLogsOnce().isEmpty())
                assertTrue(migratedDb.hadithLibraryDao().getAllBookmarksOnce().isEmpty())
                assertTrue(migratedDb.hadithLibraryDao().getAllReadingStatesOnce().isEmpty())
                assertEquals(0, migratedDb.hadithLibraryDao().countEntriesForBab("sahih_bukhari", "c", "b"))
                assertTrue(migratedDb.tasbihDao().getAllTasbihsOnce().isEmpty())
                assertTrue(migratedDb.tasbihDao().getAllDailyLogsOnce().isEmpty())
                assertTrue(migratedDb.tasbihDao().getAllHistoryOnce().isEmpty())
            } finally {
                migratedDb.close()
            }
        } finally {
            dbFile.delete()
            File(dbFile.absolutePath + "-wal").delete()
            File(dbFile.absolutePath + "-shm").delete()
        }
    }
}
