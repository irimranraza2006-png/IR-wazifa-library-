package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Custom & built-in Tasbih item with independent persistent counter and metadata.
 */
@Entity(tableName = "custom_tasbihs")
data class CustomTasbihEntity(
    @PrimaryKey val id: String,
    val title: String,
    val arabicText: String,
    val meaningBn: String = "",
    val category: String = "zikr", // zikr, durood, istighfar, dua, custom
    val targetCount: Int = 33,
    val currentCount: Int = 0,
    val totalLifetimeCount: Long = 0L,
    val isFavorite: Boolean = false,
    val isBuiltIn: Boolean = false,
    val sortOrder: Int = 100,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Daily Tasbih log per tasbihId + ISO dateKey (yyyy-MM-dd) for Daily/Weekly/Monthly reports.
 */
@Entity(
    tableName = "tasbih_daily_logs",
    primaryKeys = ["tasbihId", "dateKey"]
)
data class TasbihDailyLogEntity(
    val tasbihId: String,
    val dateKey: String,
    val count: Int = 0,
    val completedSessions: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Immutable/editable session & audit history entry for Tasbih completions, resets, and manual edits.
 */
@Entity(tableName = "tasbih_history")
data class TasbihHistoryEntity(
    @PrimaryKey val id: String,
    val tasbihId: String,
    val tasbihTitle: String,
    val dateKey: String,
    val countDelta: Int,
    val action: String, // COMPLETED, RESET, MANUAL_EDIT, INCREMENT_BATCH
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface TasbihDao {
    @Query("SELECT * FROM custom_tasbihs ORDER BY isFavorite DESC, sortOrder ASC, updatedAt DESC")
    fun observeAllTasbihs(): Flow<List<CustomTasbihEntity>>

    @Query("SELECT * FROM custom_tasbihs ORDER BY isFavorite DESC, sortOrder ASC, updatedAt DESC")
    suspend fun getAllTasbihsOnce(): List<CustomTasbihEntity>

    @Query("SELECT * FROM custom_tasbihs WHERE id = :id LIMIT 1")
    suspend fun getTasbihById(id: String): CustomTasbihEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasbih(entity: CustomTasbihEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTasbihIfAbsent(entity: CustomTasbihEntity)

    @Query("DELETE FROM custom_tasbihs WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomTasbih(id: String)

    @Query("UPDATE custom_tasbihs SET currentCount = :count, totalLifetimeCount = :total, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateCounters(id: String, count: Int, total: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE custom_tasbihs SET isFavorite = :favorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateFavorite(id: String, favorite: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM tasbih_daily_logs ORDER BY dateKey DESC")
    fun observeAllDailyLogs(): Flow<List<TasbihDailyLogEntity>>

    @Query("SELECT * FROM tasbih_daily_logs WHERE dateKey = :dateKey AND tasbihId = :tasbihId LIMIT 1")
    suspend fun getDailyLog(tasbihId: String, dateKey: String): TasbihDailyLogEntity?

    @Query("SELECT * FROM tasbih_daily_logs WHERE dateKey >= :fromDateKey ORDER BY dateKey DESC")
    suspend fun getDailyLogsSince(fromDateKey: String): List<TasbihDailyLogEntity>

    @Query("SELECT * FROM tasbih_daily_logs")
    suspend fun getAllDailyLogsOnce(): List<TasbihDailyLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(entity: TasbihDailyLogEntity)

    @Query("DELETE FROM tasbih_daily_logs WHERE tasbihId = :tasbihId")
    suspend fun deleteLogsForTasbih(tasbihId: String)

    @Query("SELECT * FROM tasbih_history ORDER BY timestamp DESC LIMIT 120")
    fun observeHistory(): Flow<List<TasbihHistoryEntity>>

    @Query("SELECT * FROM tasbih_history ORDER BY timestamp DESC")
    suspend fun getAllHistoryOnce(): List<TasbihHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entity: TasbihHistoryEntity)

    @Query("UPDATE tasbih_history SET countDelta = :newCount, note = :note, timestamp = :timestamp WHERE id = :id")
    suspend fun updateHistoryEntry(id: String, newCount: Int, note: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM tasbih_history WHERE id = :id")
    suspend fun deleteHistoryEntry(id: String)

    @Query("DELETE FROM tasbih_history WHERE tasbihId = :tasbihId")
    suspend fun deleteHistoryForTasbih(tasbihId: String)
}

/**
 * Non-destructive Room migration v2 -> v3 adding persistent Custom Tasbih, Daily Logs, and History tables.
 * Preserves all existing user data (custom_amals, amal_progress, bookmarks, namaz_daily_logs, qaza, hadith).
 */
val SHAJRAH_MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `custom_tasbihs` (
                `id` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `arabicText` TEXT NOT NULL,
                `meaningBn` TEXT NOT NULL,
                `category` TEXT NOT NULL,
                `targetCount` INTEGER NOT NULL,
                `currentCount` INTEGER NOT NULL,
                `totalLifetimeCount` INTEGER NOT NULL,
                `isFavorite` INTEGER NOT NULL,
                `isBuiltIn` INTEGER NOT NULL,
                `sortOrder` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tasbih_daily_logs` (
                `tasbihId` TEXT NOT NULL,
                `dateKey` TEXT NOT NULL,
                `count` INTEGER NOT NULL,
                `completedSessions` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                PRIMARY KEY(`tasbihId`, `dateKey`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tasbih_history` (
                `id` TEXT NOT NULL,
                `tasbihId` TEXT NOT NULL,
                `tasbihTitle` TEXT NOT NULL,
                `dateKey` TEXT NOT NULL,
                `countDelta` INTEGER NOT NULL,
                `action` TEXT NOT NULL,
                `note` TEXT NOT NULL,
                `timestamp` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
    }
}
