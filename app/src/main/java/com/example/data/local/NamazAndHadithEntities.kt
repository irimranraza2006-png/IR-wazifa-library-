package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "namaz_daily_logs",
    primaryKeys = ["dateKey", "waqtId"],
    indices = [Index(value = ["dateKey"])]
)
data class NamazDailyLogEntity(
    val dateKey: String,
    val waqtId: String,
    val fardStatus: String = "pending",
    val qazaConfirmedAt: Long = 0L,
    val qazaTxId: String = "",
    val sunnahMuakkadahRakats: Int = 0,
    val sunnahMuakkadahDone: Boolean = false,
    val sunnahGhairMuakkadahRakats: Int = 0,
    val sunnahGhairMuakkadahDone: Boolean = false,
    val witrStatus: String = "pending",
    val witrQazaTxId: String = "",
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "nafl_daily_logs")
data class NaflDailyLogEntity(
    @PrimaryKey val dateKey: String,
    val targetRakats: Int = 4,
    val completedRakats: Int = 0,
    val prayerCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "qaza_transactions",
    indices = [Index(value = ["waqtId"]), Index(value = ["dateKey"])]
)
data class QazaTransactionEntity(
    @PrimaryKey val txId: String,
    val waqtId: String,
    val delta: Int,
    val dateKey: String,
    val source: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "namaz_audit_logs",
    indices = [Index(value = ["dateKey"])]
)
data class NamazAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val waqtId: String,
    val fieldChanged: String,
    val oldValue: String,
    val newValue: String,
    val changedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hadith_bookmarks")
data class HadithBookmarkEntity(
    @PrimaryKey val hadithId: String,
    val collectionId: String,
    val chapterId: String,
    val babId: String,
    val titleBn: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hadith_reading_state")
data class HadithReadingStateEntity(
    @PrimaryKey val collectionId: String,
    val lastChapterId: String,
    val lastBabId: String,
    val lastHadithId: String = "",
    val scrollIndex: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Schema-ready Hadith content table for future verified imports (e.g., Maktabat-ul-Madina).
 * Intentionally populated with ZERO fake or sample rows.
 */
@Entity(
    tableName = "hadith_entries",
    indices = [Index(value = ["collectionId", "chapterId", "babId"])]
)
data class HadithEntryEntity(
    @PrimaryKey val hadithId: String,
    val collectionId: String,
    val collectionNameBn: String,
    val compiler: String,
    val publisher: String,
    val edition: String,
    val arabicText: String,
    val banglaTranslation: String,
    val urduTranslation: String,
    val narrator: String,
    val chapterId: String,
    val babId: String,
    val hadithNumber: String,
    val volume: String = "",
    val page: String = "",
    val grading: String = "",
    val gradingSource: String = "",
    val sharh: String = "",
    val aiExplanation: String = "",
    val reference: String = "",
    val verifiedLicense: Boolean = false
)

@Dao
interface NamazTrackingDao {
    @Query("SELECT * FROM namaz_daily_logs WHERE dateKey = :dateKey")
    fun observeLogsForDate(dateKey: String): Flow<List<NamazDailyLogEntity>>

    @Query("SELECT * FROM namaz_daily_logs WHERE dateKey BETWEEN :startDate AND :endDate")
    fun observeLogsBetween(startDate: String, endDate: String): Flow<List<NamazDailyLogEntity>>

    @Query("SELECT * FROM namaz_daily_logs WHERE dateKey = :dateKey AND waqtId = :waqtId LIMIT 1")
    suspend fun getLog(dateKey: String, waqtId: String): NamazDailyLogEntity?

    @Query("SELECT * FROM namaz_daily_logs ORDER BY dateKey DESC, waqtId ASC")
    suspend fun getAllLogsOnce(): List<NamazDailyLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(entity: NamazDailyLogEntity)

    @Query("SELECT * FROM nafl_daily_logs WHERE dateKey = :dateKey LIMIT 1")
    fun observeNaflForDate(dateKey: String): Flow<NaflDailyLogEntity?>

    @Query("SELECT * FROM nafl_daily_logs WHERE dateKey BETWEEN :startDate AND :endDate")
    fun observeNaflBetween(startDate: String, endDate: String): Flow<List<NaflDailyLogEntity>>

    @Query("SELECT * FROM nafl_daily_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getNafl(dateKey: String): NaflDailyLogEntity?

    @Query("SELECT * FROM nafl_daily_logs ORDER BY dateKey DESC")
    suspend fun getAllNaflOnce(): List<NaflDailyLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNafl(entity: NaflDailyLogEntity)

    @Query("SELECT * FROM qaza_transactions ORDER BY createdAt DESC LIMIT 200")
    fun observeQazaTransactions(): Flow<List<QazaTransactionEntity>>

    @Query("SELECT * FROM qaza_transactions ORDER BY createdAt DESC")
    suspend fun getAllQazaTransactionsOnce(): List<QazaTransactionEntity>

    @Query("SELECT * FROM qaza_transactions WHERE txId = :txId LIMIT 1")
    suspend fun findQazaTransactionById(txId: String): QazaTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQazaTransactionIfAbsent(entity: QazaTransactionEntity): Long

    @Query("SELECT * FROM namaz_audit_logs WHERE dateKey = :dateKey ORDER BY changedAt DESC")
    fun observeAuditLogsForDate(dateKey: String): Flow<List<NamazAuditLogEntity>>

    @Query("SELECT * FROM namaz_audit_logs ORDER BY changedAt DESC LIMIT 500")
    suspend fun getAllAuditLogsOnce(): List<NamazAuditLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(entity: NamazAuditLogEntity)
}

data class HadithSectionSummary(
    val chapterId: String,
    val babId: String,
    val volume: String,
    val count: Int
)

@Dao
interface HadithLibraryDao {
    @Query("SELECT * FROM hadith_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<HadithBookmarkEntity>>

    @Query("SELECT * FROM hadith_bookmarks ORDER BY createdAt DESC")
    suspend fun getAllBookmarksOnce(): List<HadithBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(entity: HadithBookmarkEntity)

    @Query("DELETE FROM hadith_bookmarks WHERE hadithId = :hadithId")
    suspend fun deleteBookmark(hadithId: String)

    @Query("SELECT * FROM hadith_reading_state ORDER BY updatedAt DESC")
    fun observeReadingStates(): Flow<List<HadithReadingStateEntity>>

    @Query("SELECT * FROM hadith_reading_state ORDER BY updatedAt DESC")
    suspend fun getAllReadingStatesOnce(): List<HadithReadingStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingState(entity: HadithReadingStateEntity)

    @Query("SELECT * FROM hadith_entries WHERE collectionId = :collectionId AND chapterId = :chapterId AND babId = :babId ORDER BY CAST(hadithNumber AS INTEGER) ASC, hadithNumber ASC")
    fun observeEntriesForBab(collectionId: String, chapterId: String, babId: String): Flow<List<HadithEntryEntity>>

    @Query("SELECT * FROM hadith_entries WHERE collectionId = :collectionId ORDER BY CAST(hadithNumber AS INTEGER) ASC, hadithNumber ASC LIMIT :limit")
    fun observeEntriesForCollection(collectionId: String, limit: Int = 500): Flow<List<HadithEntryEntity>>

    @Query("SELECT chapterId, babId, volume, COUNT(*) AS count FROM hadith_entries WHERE collectionId = :collectionId GROUP BY chapterId, babId, volume ORDER BY MIN(CAST(hadithNumber AS INTEGER)), hadithNumber ASC")
    fun observeSectionSummaries(collectionId: String): Flow<List<HadithSectionSummary>>

    @Query("SELECT COUNT(*) FROM hadith_entries WHERE collectionId = :collectionId AND chapterId = :chapterId AND babId = :babId")
    suspend fun countEntriesForBab(collectionId: String, chapterId: String, babId: String): Int

    @Query("SELECT COUNT(*) FROM hadith_entries WHERE collectionId = :collectionId")
    suspend fun countEntriesForCollection(collectionId: String): Int

    @Query("SELECT * FROM hadith_entries WHERE collectionId = :collectionId AND (arabicText LIKE '%' || :query || '%' OR banglaTranslation LIKE '%' || :query || '%' OR urduTranslation LIKE '%' || :query || '%' OR sharh LIKE '%' || :query || '%' OR volume LIKE '%' || :query || '%' OR hadithNumber LIKE '%' || :query || '%') ORDER BY CAST(hadithNumber AS INTEGER) ASC, hadithNumber ASC LIMIT :limit")
    suspend fun searchEntriesInCollection(collectionId: String, query: String, limit: Int = 120): List<HadithEntryEntity>

    @Query("SELECT * FROM hadith_entries WHERE arabicText LIKE '%' || :query || '%' OR banglaTranslation LIKE '%' || :query || '%' OR urduTranslation LIKE '%' || :query || '%' OR sharh LIKE '%' || :query || '%' OR volume LIKE '%' || :query || '%' OR hadithNumber LIKE '%' || :query || '%' LIMIT :limit")
    suspend fun searchEntries(query: String, limit: Int = 60): List<HadithEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntries(entries: List<HadithEntryEntity>)

    @Query("DELETE FROM hadith_entries WHERE collectionId = :collectionId")
    suspend fun deleteEntriesForCollection(collectionId: String)

    @Query("UPDATE hadith_entries SET banglaTranslation = :bn, urduTranslation = :ur, sharh = :en WHERE hadithId = :hadithId")
    suspend fun updateTranslations(hadithId: String, bn: String, ur: String, en: String)

    @Query("UPDATE hadith_entries SET banglaTranslation = :bn WHERE hadithId = :hadithId")
    suspend fun updateBanglaTranslation(hadithId: String, bn: String)

    @Query("UPDATE hadith_entries SET urduTranslation = :ur WHERE hadithId = :hadithId")
    suspend fun updateUrduTranslation(hadithId: String, ur: String)

    @Query("UPDATE hadith_entries SET sharh = :en WHERE hadithId = :hadithId")
    suspend fun updateEnglishTranslation(hadithId: String, en: String)

    @Query("SELECT COUNT(*) FROM hadith_entries WHERE collectionId = :collectionId AND LENGTH(TRIM(banglaTranslation)) > 0")
    suspend fun countBanglaTranslations(collectionId: String): Int

    @Query("SELECT COUNT(*) FROM hadith_entries WHERE collectionId = :collectionId AND LENGTH(TRIM(urduTranslation)) > 0")
    suspend fun countUrduTranslations(collectionId: String): Int

    @Query("SELECT COUNT(*) FROM hadith_entries WHERE collectionId = :collectionId AND LENGTH(TRIM(sharh)) > 0")
    suspend fun countEnglishTranslations(collectionId: String): Int

    @androidx.room.Transaction
    suspend fun applyBanglaBatch(updates: List<Pair<String, String>>) {
        for ((hadithId, text) in updates) {
            updateBanglaTranslation(hadithId, text)
        }
    }

    @androidx.room.Transaction
    suspend fun applyUrduBatch(updates: List<Pair<String, String>>) {
        for ((hadithId, text) in updates) {
            updateUrduTranslation(hadithId, text)
        }
    }

    @androidx.room.Transaction
    suspend fun applyEnglishBatch(updates: List<Pair<String, String>>) {
        for ((hadithId, text) in updates) {
            updateEnglishTranslation(hadithId, text)
        }
    }
}

/**
 * Non-destructive migration from ShajrahDatabase v1 -> v2.
 * Preserves all existing custom_amals, amal_progress, and bookmarks tables untouched.
 */
val SHAJRAH_MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `namaz_daily_logs` (
                `dateKey` TEXT NOT NULL,
                `waqtId` TEXT NOT NULL,
                `fardStatus` TEXT NOT NULL,
                `qazaConfirmedAt` INTEGER NOT NULL,
                `qazaTxId` TEXT NOT NULL,
                `sunnahMuakkadahRakats` INTEGER NOT NULL,
                `sunnahMuakkadahDone` INTEGER NOT NULL,
                `sunnahGhairMuakkadahRakats` INTEGER NOT NULL,
                `sunnahGhairMuakkadahDone` INTEGER NOT NULL,
                `witrStatus` TEXT NOT NULL,
                `witrQazaTxId` TEXT NOT NULL,
                `note` TEXT NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                PRIMARY KEY(`dateKey`, `waqtId`)
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_namaz_daily_logs_dateKey` ON `namaz_daily_logs` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `nafl_daily_logs` (
                `dateKey` TEXT NOT NULL,
                `targetRakats` INTEGER NOT NULL,
                `completedRakats` INTEGER NOT NULL,
                `prayerCount` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                PRIMARY KEY(`dateKey`)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `qaza_transactions` (
                `txId` TEXT NOT NULL,
                `waqtId` TEXT NOT NULL,
                `delta` INTEGER NOT NULL,
                `dateKey` TEXT NOT NULL,
                `source` TEXT NOT NULL,
                `note` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                PRIMARY KEY(`txId`)
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_qaza_transactions_waqtId` ON `qaza_transactions` (`waqtId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_qaza_transactions_dateKey` ON `qaza_transactions` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `namaz_audit_logs` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `dateKey` TEXT NOT NULL,
                `waqtId` TEXT NOT NULL,
                `fieldChanged` TEXT NOT NULL,
                `oldValue` TEXT NOT NULL,
                `newValue` TEXT NOT NULL,
                `changedAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_namaz_audit_logs_dateKey` ON `namaz_audit_logs` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `hadith_bookmarks` (
                `hadithId` TEXT NOT NULL,
                `collectionId` TEXT NOT NULL,
                `chapterId` TEXT NOT NULL,
                `babId` TEXT NOT NULL,
                `titleBn` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                PRIMARY KEY(`hadithId`)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `hadith_reading_state` (
                `collectionId` TEXT NOT NULL,
                `lastChapterId` TEXT NOT NULL,
                `lastBabId` TEXT NOT NULL,
                `lastHadithId` TEXT NOT NULL,
                `scrollIndex` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                PRIMARY KEY(`collectionId`)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `hadith_entries` (
                `hadithId` TEXT NOT NULL,
                `collectionId` TEXT NOT NULL,
                `collectionNameBn` TEXT NOT NULL,
                `compiler` TEXT NOT NULL,
                `publisher` TEXT NOT NULL,
                `edition` TEXT NOT NULL,
                `arabicText` TEXT NOT NULL,
                `banglaTranslation` TEXT NOT NULL,
                `urduTranslation` TEXT NOT NULL,
                `narrator` TEXT NOT NULL,
                `chapterId` TEXT NOT NULL,
                `babId` TEXT NOT NULL,
                `hadithNumber` TEXT NOT NULL,
                `volume` TEXT NOT NULL,
                `page` TEXT NOT NULL,
                `grading` TEXT NOT NULL,
                `gradingSource` TEXT NOT NULL,
                `sharh` TEXT NOT NULL,
                `aiExplanation` TEXT NOT NULL,
                `reference` TEXT NOT NULL,
                `verifiedLicense` INTEGER NOT NULL,
                PRIMARY KEY(`hadithId`)
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_hadith_entries_collectionId_chapterId_babId` ON `hadith_entries` (`collectionId`, `chapterId`, `babId`)")
    }
}
