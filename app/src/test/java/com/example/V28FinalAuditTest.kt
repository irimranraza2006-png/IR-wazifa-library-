package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SHAJRAH_MIGRATION_1_2
import com.example.data.local.SHAJRAH_MIGRATION_2_3
import com.example.data.local.SettingsStore
import com.example.data.local.ShajrahDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerFardStatus
import com.example.data.model.QazaNamazCounts
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.UserGenderMode
import com.example.data.repository.AiSourceVerifier
import com.example.data.repository.FuzzySearchEngine
import com.example.data.repository.HadithLibraryRepository
import com.example.data.local.NamazAhkamStore
import com.example.data.repository.NamazTrackingRepository
import com.example.data.repository.RuhaniAiChatService
import com.example.data.repository.ShajrahRepository
import com.example.data.repository.TasbihRepository
import com.example.ui.screens.isBookAllowedForGender
import com.example.ui.screens.orderedLibrarySectors
import com.example.util.ArabicTextValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.GZIPInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class V28FinalAuditTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun loadRealCatalog(): RuhaniIlajCatalog {
        val file = listOf(
            File("src/main/assets/data/ruhani_ilaj.json.gz"),
            File("app/src/main/assets/data/ruhani_ilaj.json.gz")
        ).firstOrNull { it.exists() } ?: error("ruhani_ilaj.json.gz not found")
        val text = GZIPInputStream(file.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(text)
        val version = root.getInt("version")
        val colsArr = root.getJSONArray("collections")
        val cols = (0 until colsArr.length()).map { i ->
            val c = colsArr.getJSONObject(i)
            RuhaniCollectionMeta(
                id = c.getString("id"),
                title = c.optString("title", ""),
                subtitle = c.optString("subtitle", ""),
                count = c.optInt("count", 0),
                intro = c.optString("intro", "")
            )
        }
        val itemsArr = root.getJSONArray("items")
        val items = (0 until itemsArr.length()).map { i ->
            val o = itemsArr.getJSONObject(i)
            val kwArr = o.optJSONArray("keywords")
            val kws = if (kwArr != null) {
                (0 until kwArr.length()).mapNotNull { kwArr.optString(it).takeIf(String::isNotBlank) }
            } else emptyList()
            RuhaniIlajItem(
                id = o.getString("id"),
                collectionId = o.getString("collectionId"),
                serial = o.optInt("serial", i + 1),
                title = o.optString("title", ""),
                arabic = o.optString("arabic", ""),
                body = o.optString("body", ""),
                source = o.optString("source", ""),
                category = RuhaniCategory.HEART,
                countTarget = o.optInt("countTarget", 1),
                suggestedTargets = emptyList(),
                keywords = kws
            )
        }
        return RuhaniIlajCatalog(version = version, collections = cols, items = items, totalItemCount = items.size)
    }

    @Test
    fun audit_v2ToV3MigrationPreservesNamazQazaHadithAndAmalRows() = runBlocking {
        val dbFile = File(context.cacheDir, "audit_v2_to_v3.db")
        if (dbFile.exists()) dbFile.delete()
        try {
            // 1. Seed genuine v1 database
            val raw = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            raw.execSQL("CREATE TABLE `custom_amals` (`id` TEXT NOT NULL, `profileId` TEXT NOT NULL, `sectionId` TEXT NOT NULL, `title` TEXT NOT NULL, `arabic` TEXT NOT NULL, `translation` TEXT NOT NULL, `virtue` TEXT NOT NULL, `countTarget` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
            raw.execSQL("CREATE TABLE `amal_progress` (`amalId` TEXT NOT NULL, `completed` INTEGER NOT NULL, `currentCount` INTEGER NOT NULL, `targetCount` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`amalId`))")
            raw.execSQL("CREATE TABLE `bookmarks` (`amalId` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`amalId`))")
            raw.execSQL("INSERT INTO `custom_amals` VALUES ('am_1','fajr','fajr_s1','দরূদ','${ArabicTextValidator.FULL_SAW}','দরূদ শরীফ','ফজিলত',100,1000)")
            raw.execSQL("INSERT INTO `amal_progress` VALUES ('fajr_a1',1,33,33,2000)")
            raw.execSQL("INSERT INTO `bookmarks` VALUES ('fajr_a1',3000)")
            raw.version = 1
            raw.close()
            // Apply real v1 -> v2 SQL migration manually via helper
            val helper = androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory().create(
                androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(dbFile.absolutePath)
                    .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(2) {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {}
                        override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {
                            SHAJRAH_MIGRATION_1_2.migrate(db)
                        }
                    }).build()
            )
            val v2Db = helper.writableDatabase
            v2Db.execSQL("INSERT INTO `namaz_daily_logs` (`dateKey`,`waqtId`,`fardStatus`,`qazaConfirmedAt`,`qazaTxId`,`sunnahMuakkadahRakats`,`sunnahMuakkadahDone`,`sunnahGhairMuakkadahRakats`,`sunnahGhairMuakkadahDone`,`witrStatus`,`witrQazaTxId`,`note`,`updatedAt`) VALUES ('2026-12-20','fajr','prayed',0,'',2,1,0,0,'pending','','',1000)")
            v2Db.execSQL("INSERT INTO `nafl_daily_logs` (`dateKey`,`targetRakats`,`completedRakats`,`prayerCount`,`updatedAt`) VALUES ('2026-12-20',4,4,2,1000)")
            v2Db.execSQL("INSERT INTO `qaza_transactions` (`txId`,`waqtId`,`delta`,`dateKey`,`source`,`note`,`createdAt`) VALUES ('tx_1','fajr',-1,'2026-12-20','manual','নমুনা কাজা',1000)")
            v2Db.execSQL("INSERT INTO `namaz_audit_logs` (`id`,`dateKey`,`waqtId`,`fieldChanged`,`oldValue`,`newValue`,`changedAt`) VALUES (1,'2026-12-20','fajr','fardStatus','pending','prayed',1000)")
            v2Db.execSQL("INSERT INTO `hadith_bookmarks` (`hadithId`,`collectionId`,`chapterId`,`babId`,`titleBn`,`createdAt`) VALUES ('h_1','chahal_ahadees','c1','b1','নিয়ত',1000)")
            v2Db.execSQL("INSERT INTO `hadith_reading_state` (`collectionId`,`lastChapterId`,`lastBabId`,`lastHadithId`,`scrollIndex`,`updatedAt`) VALUES ('chahal_ahadees','c1','b1','h_1',2,1000)")
            v2Db.close()
            helper.close()

            // 2. Open with Room v3 using SHAJRAH_MIGRATION_2_3
            val roomV3 = Room.databaseBuilder(context, ShajrahDatabase::class.java, dbFile.absolutePath)
                .addMigrations(SHAJRAH_MIGRATION_1_2, SHAJRAH_MIGRATION_2_3)
                .allowMainThreadQueries()
                .build()
            try {
                assertEquals(1, roomV3.shajrahDao().getAllCustomAmalsOnce().size)
                assertEquals(1, roomV3.shajrahDao().getAllProgressOnce().size)
                assertEquals(1, roomV3.shajrahDao().getAllBookmarksOnce().size)
                assertEquals("prayed", roomV3.namazTrackingDao().getLog("2026-12-20", "fajr")?.fardStatus)
                assertEquals(4, roomV3.namazTrackingDao().getAllNaflOnce().first().completedRakats)
                assertEquals("tx_1", roomV3.namazTrackingDao().getAllQazaTransactionsOnce().first().txId)
                assertEquals(1L, roomV3.namazTrackingDao().getAllAuditLogsOnce().first().id)
                assertEquals("h_1", roomV3.hadithLibraryDao().getAllBookmarksOnce().first().hadithId)
                assertEquals(2, roomV3.hadithLibraryDao().getAllReadingStatesOnce().first().scrollIndex)

                // 3. Seed & verify new v3 Tasbih tables work alongside preserved v1/v2 data
                val tasbihRepo = TasbihRepository(roomV3.tasbihDao())
                tasbihRepo.ensureBuiltInsSeeded()
                assertTrue(tasbihRepo.observeAllTasbihs().first().size >= 7)
                println("MIGRATION v1->v2->v3 AUDIT: PASS (all v1+v2 rows preserved, 7 built-in Tasbihs seeded)")
            } finally {
                roomV3.close()
            }
        } finally {
            dbFile.delete()
            File(dbFile.absolutePath + "-wal").delete()
            File(dbFile.absolutePath + "-shm").delete()
        }
    }

    @Test
    fun audit_tasbihRapidMultiTapCrudResetReportsHistoryAndBackupRestore() = runBlocking {
        val db1 = Room.inMemoryDatabaseBuilder(context, ShajrahDatabase::class.java).allowMainThreadQueries().build()
        val db2 = Room.inMemoryDatabaseBuilder(context, ShajrahDatabase::class.java).allowMainThreadQueries().build()
        try {
            val settings = SettingsStore(context)
            settings.updateQazaCounts(QazaNamazCounts(fajr = 2, zuhr = 1))
            val namazRepo = NamazTrackingRepository(db1.namazTrackingDao(), settings)
            namazRepo.setFardStatus("2026-12-21", "fajr", PrayerFardStatus.PRAYED)
            val hadithRepo = HadithLibraryRepository(db1.hadithLibraryDao())
            hadithRepo.toggleBookmark("hk_1", "chahal_ahadees", "c1", "b1", "নিয়ত")

            val tasbihRepo = TasbihRepository(db1.tasbihDao())
            tasbihRepo.ensureBuiltInsSeeded()

            // Create custom Tasbih
            val created = tasbihRepo.createCustomTasbih("সুবহানাল্লাহ ওয়াবিহামদিহি", "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ", "পবিত্র ও প্রশংসাময়", "zikr", 50).getOrThrow()
            // Edit custom Tasbih
            val edited = tasbihRepo.updateCustomTasbih(created.id, "দৈনিক তাসবীহ", "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ", "আল্লাহর পবিত্রতা ও প্রশংসা", "zikr", 50).getOrThrow()
            assertEquals("দৈনিক তাসবীহ", edited.title)

            // Reject invalid Bangla transliteration on edit
            assertTrue(tasbihRepo.updateCustomTasbih(created.id, "ভুল", "সুবহানাল্লাহ", "পবিত্র", "zikr", 50).isFailure)

            // Rapid concurrent 50 taps across Dispatchers.IO
            val results = coroutineScope {
                (1..50).map {
                    async(Dispatchers.IO) {
                        tasbihRepo.incrementCountWithResult(created.id, 1, "2026-12-21")
                    }
                }.awaitAll()
            }
            val after50 = db1.tasbihDao().getTasbihById(created.id)!!
            assertEquals("Zero lost taps expected under 50 concurrent rapid taps", 50, after50.currentCount)
            assertEquals(50L, after50.totalLifetimeCount)
            assertEquals("Exactly 1 tap should trigger targetReached", 1, results.count { it.reachedTarget })

            // Decrement by 1
            tasbihRepo.decrementCount(created.id, "2026-12-21")
            assertEquals(49, db1.tasbihDao().getTasbihById(created.id)!!.currentCount)

            // Reset clears currentCount but keeps lifetime total & writes RESET history
            tasbihRepo.resetCurrentCount(created.id, "2026-12-21")
            assertEquals(0, db1.tasbihDao().getTasbihById(created.id)!!.currentCount)
            assertEquals(49L, db1.tasbihDao().getTasbihById(created.id)!!.totalLifetimeCount)
            val hist = tasbihRepo.observeHistory().first()
            assertEquals(2, hist.size) // COMPLETED + RESET

            // Edit & delete history entry
            val resetEntry = hist.first { it.action == "RESET" }
            tasbihRepo.updateHistoryEntry(resetEntry.id, 45, "সংশোধিত নোট")
            assertEquals(45, tasbihRepo.observeHistory().first().first { it.id == resetEntry.id }.countDelta)
            tasbihRepo.deleteHistoryEntry(resetEntry.id)
            assertEquals(1, tasbihRepo.observeHistory().first().size)

            // Report check
            val report = tasbihRepo.computePeriodReport(tasbihRepo.observeAllTasbihs().first(), tasbihRepo.observeAllDailyLogs().first(), "2026-12-21")
            assertEquals(49, report.todayCount)
            assertEquals(49, report.weekCount)
            assertEquals(49, report.monthCount)
            assertEquals(49L, report.lifetimeCount)
            assertEquals(1, report.completedSessionsToday)
            assertEquals(1, report.activeDaysThisMonth)

            // Full ShajrahRepository Backup -> Restore (twice!) -> Duplicate Check on fresh DB
            val shajrah1 = ShajrahRepository(context, db1.shajrahDao(), settings, db1.namazTrackingDao(), db1.hadithLibraryDao(), db1.tasbihDao())
            val backupJson = shajrah1.exportBackupJson()
            val shajrah2 = ShajrahRepository(context, db2.shajrahDao(), settings, db2.namazTrackingDao(), db2.hadithLibraryDao(), db2.tasbihDao())
            assertTrue(shajrah2.importBackupJson(backupJson).isSuccess)
            assertTrue(shajrah2.importBackupJson(backupJson).isSuccess)
            assertEquals(1, db2.namazTrackingDao().getAllLogsOnce().size)
            assertEquals(1, db2.hadithLibraryDao().getAllBookmarksOnce().size)
            assertEquals(8, db2.tasbihDao().getAllTasbihsOnce().size) // 7 presets + 1 custom
            assertEquals(1, db2.tasbihDao().getAllHistoryOnce().size)
            assertEquals(49L, db2.tasbihDao().getTasbihById(created.id)!!.totalLifetimeCount)

            // Delete custom Tasbih
            tasbihRepo.deleteCustomTasbih(created.id)
            assertEquals(null, db1.tasbihDao().getTasbihById(created.id))
            println("TASBIH 50-TAP CONCURRENCY + CRUD + REPORT + BACKUP/DEDUP AUDIT: PASS")
        } finally {
            db1.close()
            db2.close()
        }
    }

    @Test
    fun audit_genderSeparationIncludingAiFallbackLeakCheck() = runBlocking {
        val catalog = loadRealCatalog()
        // Filter catalog the exact same way ShajrahViewModel now does in Male mode
        val maleAllowedCols = catalog.collections.filter { isBookAllowedForGender(it, UserGenderMode.MALE) }
        val maleAllowedIds = maleAllowedCols.map { it.id }.toSet()
        val maleCatalog = catalog.copy(
            collections = maleAllowedCols,
            items = catalog.items.filter { it.collectionId in maleAllowedIds },
            totalItemCount = catalog.items.count { it.collectionId in maleAllowedIds }
        )

        val blockedCount = catalog.collections.size - maleAllowedCols.size
        assertTrue("Expected women-only collections blocked in Male mode", blockedCount > 0)
        assertFalse(orderedLibrarySectors(UserGenderMode.MALE).contains(com.example.ui.screens.LibrarySector.WOMEN))
        assertTrue(orderedLibrarySectors(UserGenderMode.FEMALE).contains(com.example.ui.screens.LibrarySector.WOMEN))

        // Namaz Ahkam separation
        val namazStore = NamazAhkamStore(context)
        assertTrue(namazStore.search("হায়েয", preferredGender = UserGenderMode.MALE, limit = 10).all { it.book.gender == UserGenderMode.MALE })
        assertTrue(namazStore.search("হায়েয", preferredGender = UserGenderMode.FEMALE, limit = 10).all { it.book.gender == UserGenderMode.FEMALE })

        // AI retrieval with maleCatalog must NEVER recommend any blocked women-only item
        val ai = RuhaniAiChatService(context)
        val reply = ai.buildOfflineConversationalReply(
            userMessage = "মহিলাদের পর্দা ও হায়েযের মাসআলা",
            catalog = maleCatalog,
            appLanguage = AppLanguage.BANGLA
        )
        val itemMap = catalog.items.associateBy { it.id }
        val leakedIds = reply.recommendedIds.filter { id ->
            val it = itemMap[id]
            it != null && it.collectionId !in maleAllowedIds
        }
        assertTrue("Male AI mode leaked women-only items: $leakedIds", leakedIds.isEmpty())
        println("GENDER SEPARATION AUDIT: PASS (blocked=$blockedCount women collections, 0 AI leaks, 0 NamazAhkam leaks)")
    }

    @Test
    fun audit_twelveRealAiBookRetrievalAndReferenceChecks() = runBlocking {
        val catalog = loadRealCatalog()
        val ai = RuhaniAiChatService(context)
        val colMap = catalog.collections.associateBy { it.id }
        val itemMap = catalog.items.associateBy { it.id }

        val queries = listOf(
            "বাহারে শরীয়ত ঈমান ও আকীদা" to true,
            "বাহারে শরীয়ত খণ্ড ২ যাকাত ও হজ্জ" to true,
            "বাহারে শরীয়ত খণ্ড ৩ বিবাহ ও তালাক" to true,
            "بہار شریعت نماز وضو" to true,
            "নামাযের ফরয কয়টি?" to true,
            "অযুর ফরয ও গোসলের নিয়ম" to true,
            "রিয়াদুস সালেহীন নিয়ত ও ইখলাস" to true,
            "চেহেল আহাদিস" to true,
            "রমযান ও ইতিকাফের ফযীলত" to true,
            "শবে বরাত ও শাবান মাসের আমল" to true,
            "আজকের ফুটবল বিশ্বকাপ স্কোর ২০২৯" to false,
            "quantum blackhole formula xyz999" to false
        )

        val tokenizedSearcher: suspend (String, List<String>) -> List<RuhaniIlajItem> = { q, extras ->
            val terms = (q.split(Regex("\\s+")) + extras)
                .map { it.trim().lowercase() }
                .filter { it.length >= 2 }
                .distinct()
            catalog.items.mapNotNull { item ->
                val hay = "${item.title} ${item.source} ${item.body.take(500)} ${item.keywords.joinToString(" ")}".lowercase()
                val hits = terms.count { hay.contains(it) }
                if (hits > 0) item to hits else null
            }.sortedByDescending { it.second }.take(80).map { it.first }
        }

        // Male-only catalog for realistic gender-safe retrieval
        val maleAllowedCols = catalog.collections.filter { isBookAllowedForGender(it, UserGenderMode.MALE) }
        val maleAllowedIds = maleAllowedCols.map { it.id }.toSet()
        val maleCatalog = catalog.copy(
            collections = maleAllowedCols,
            items = catalog.items.filter { it.collectionId in maleAllowedIds },
            totalItemCount = catalog.items.count { it.collectionId in maleAllowedIds }
        )

        println("=== 12 REAL AI RETRIEVAL & REFERENCE AUDIT ===")
        for ((idx, pair) in queries.withIndex()) {
            val (q, expectSource) = pair
            val reply = if (expectSource) {
                ai.buildOfflineConversationalReply(
                    userMessage = q,
                    catalog = maleCatalog,
                    appLanguage = AppLanguage.BANGLA,
                    candidateSearcher = { query, extras ->
                        tokenizedSearcher(query, extras).filter { it.collectionId in maleAllowedIds }
                    }
                )
            } else {
                ai.buildOfflineConversationalReply(
                    userMessage = q,
                    catalog = maleCatalog,
                    appLanguage = AppLanguage.BANGLA
                )
            }
            val sourceLines = reply.text.lines()
                .filter { it.contains("সূত্র:") || Regex("^\\d+\\.").containsMatchIn(it.trim()) }
                .take(2)
                .joinToString(" || ") { it.trim().take(90) }
            val hasCitation = reply.text.contains("সূত্র:")
            val hasSawSymbol = reply.text.contains("ﷺ")
            assertFalse("AI reply for '$q' must NOT contain ﷺ symbol", hasSawSymbol)
            if (expectSource) {
                assertTrue("Query #${idx+1} ('$q') expected real book source citation, got: ${reply.text.take(200)}", hasCitation)
            } else {
                assertFalse("Out-of-scope query #${idx+1} ('$q') must NOT attach fake source", hasCitation)
            }
            println("#${idx+1} [${if (expectSource) "IN-SCOPE" else "OUT-OF-SCOPE"}] Q='$q' | citation=$hasCitation | top=[$sourceLines]")
        }
    }
}
