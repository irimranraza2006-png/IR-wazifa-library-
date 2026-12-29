package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "custom_amals")
data class CustomAmalEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val sectionId: String,
    val title: String,
    val arabic: String,
    val translation: String,
    val virtue: String,
    val countTarget: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "amal_progress")
data class AmalProgressEntity(
    @PrimaryKey val amalId: String,
    val completed: Boolean,
    val currentCount: Int,
    val targetCount: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val amalId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface ShajrahDao {
    @Query("SELECT * FROM custom_amals ORDER BY createdAt ASC")
    fun observeCustomAmals(): Flow<List<CustomAmalEntity>>

    @Query("SELECT * FROM custom_amals ORDER BY createdAt ASC")
    suspend fun getAllCustomAmalsOnce(): List<CustomAmalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomAmal(entity: CustomAmalEntity)

    @Query("DELETE FROM custom_amals WHERE id = :id")
    suspend fun deleteCustomAmal(id: String)

    @Query("DELETE FROM custom_amals")
    suspend fun clearCustomAmals()

    @Query("SELECT * FROM amal_progress")
    fun observeProgress(): Flow<List<AmalProgressEntity>>

    @Query("SELECT * FROM amal_progress")
    suspend fun getAllProgressOnce(): List<AmalProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: AmalProgressEntity)

    @Query("DELETE FROM amal_progress")
    suspend fun clearAllProgress()

    @Query("DELETE FROM amal_progress WHERE amalId NOT LIKE 'isha_%'")
    suspend fun clearNonIshaProgress()

    @Query("DELETE FROM amal_progress WHERE amalId LIKE 'isha_%'")
    suspend fun clearIshaProgress()

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks")
    suspend fun getAllBookmarksOnce(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE amalId = :amalId")
    suspend fun deleteBookmark(amalId: String)

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()
}

@Database(
    entities = [
        CustomAmalEntity::class,
        AmalProgressEntity::class,
        BookmarkEntity::class,
        NamazDailyLogEntity::class,
        NaflDailyLogEntity::class,
        QazaTransactionEntity::class,
        NamazAuditLogEntity::class,
        HadithBookmarkEntity::class,
        HadithReadingStateEntity::class,
        HadithEntryEntity::class,
        CustomTasbihEntity::class,
        TasbihDailyLogEntity::class,
        TasbihHistoryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class ShajrahDatabase : RoomDatabase() {
    abstract fun shajrahDao(): ShajrahDao
    abstract fun namazTrackingDao(): NamazTrackingDao
    abstract fun hadithLibraryDao(): HadithLibraryDao
    abstract fun tasbihDao(): TasbihDao

    companion object {
        @Volatile
        private var INSTANCE: ShajrahDatabase? = null

        fun getInstance(context: Context): ShajrahDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShajrahDatabase::class.java,
                    "shajrah_aliyah_offline.db"
                )
                    .addMigrations(SHAJRAH_MIGRATION_1_2, SHAJRAH_MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
