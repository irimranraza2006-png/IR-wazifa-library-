package com.example.data.local

import android.content.Context
import android.util.Log
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.RuhaniTargetRef
import org.json.JSONArray

@Entity(tableName = "ruhani_meta")
data class RuhaniMetaEntity(
    @PrimaryKey val key: String = "catalog_meta",
    val version: Int,
    val updatedAt: String,
    val totalItems: Int,
    val isFromOnlineSync: Boolean
)

@Entity(tableName = "ruhani_collections")
data class RuhaniCollectionEntity(
    @PrimaryKey val id: String,
    val sortOrder: Int,
    val title: String,
    val subtitle: String,
    val count: Int,
    val intro: String,
    val hadithsJson: String,
    val language: String = "",
    val author: String = "",
    val category: String = ""
) {
    fun toDomain(): RuhaniCollectionMeta {
        val hadiths = buildList {
            if (hadithsJson.isNotBlank()) {
                runCatching {
                    val arr = JSONArray(hadithsJson)
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i).trim()
                        if (s.isNotBlank()) add(s)
                    }
                }.onFailure { err ->
                    Log.w("RuhaniLibraryDB", "Failed to parse hadithsJson for collection $id", err)
                }
            }
        }
        return RuhaniCollectionMeta(
            id = id,
            title = title,
            subtitle = subtitle,
            count = count,
            intro = intro,
            hadiths = hadiths,
            language = language,
            author = author,
            category = category
        )
    }
}

@Entity(
    tableName = "ruhani_items",
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["collectionId", "serial"])
    ]
)
data class RuhaniItemEntity(
    @PrimaryKey(autoGenerate = true) val rowid: Long = 0L,
    val id: String,
    val collectionId: String,
    val serial: Int,
    val title: String,
    val arabic: String,
    val body: String,
    val source: String,
    val categoryKey: String,
    val countTarget: Int,
    val suggestedTargetsJson: String,
    val keywordsText: String
) {
    fun toDomain(): RuhaniIlajItem {
        val targets = buildList {
            if (suggestedTargetsJson.isNotBlank()) {
                runCatching {
                    val arr = JSONArray(suggestedTargetsJson)
                    for (i in 0 until arr.length()) {
                        val pair = arr.optJSONArray(i) ?: continue
                        val first = pair.optString(0).trim()
                        val second = pair.optString(1).trim()
                        if (first.isNotBlank() && second.isNotBlank()) {
                            add(RuhaniTargetRef(first, second))
                        }
                    }
                }.onFailure { err ->
                    Log.w("RuhaniLibraryDB", "Failed to parse suggestedTargetsJson for item $id", err)
                }
            }
        }
        val kws = keywordsText.split('\u001F').map { it.trim() }.filter { it.isNotBlank() }
        return RuhaniIlajItem(
            id = id,
            collectionId = collectionId,
            serial = serial,
            title = title,
            arabic = arabic,
            body = body,
            source = source,
            category = RuhaniCategory.fromKey(categoryKey),
            countTarget = countTarget.coerceAtLeast(1),
            suggestedTargets = targets,
            keywords = kws
        )
    }
}

@Fts4(
    contentEntity = RuhaniItemEntity::class,
    tokenizer = FtsOptions.TOKENIZER_UNICODE61
)
@Entity(tableName = "ruhani_items_fts")
data class RuhaniItemFtsEntity(
    val title: String,
    val body: String,
    val arabic: String,
    val source: String,
    val keywordsText: String
)

@Dao
interface RuhaniLibraryDao {
    @Query("SELECT * FROM ruhani_meta WHERE `key` = 'catalog_meta' LIMIT 1")
    suspend fun getMeta(): RuhaniMetaEntity?

    @Query("SELECT * FROM ruhani_collections ORDER BY sortOrder ASC")
    suspend fun getAllCollections(): List<RuhaniCollectionEntity>

    @Query("SELECT * FROM ruhani_items WHERE collectionId = :collectionId ORDER BY serial ASC")
    suspend fun getItemsByCollection(collectionId: String): List<RuhaniItemEntity>

    @Query("SELECT * FROM ruhani_items WHERE id IN (:ids)")
    suspend fun getItemsByIds(ids: List<String>): List<RuhaniItemEntity>

    @Query(
        """
        SELECT ruhani_items.* FROM ruhani_items
        JOIN ruhani_items_fts ON ruhani_items.rowid = ruhani_items_fts.docid
        WHERE ruhani_items_fts MATCH :ftsQuery
        LIMIT :limit
        """
    )
    suspend fun searchFts(ftsQuery: String, limit: Int): List<RuhaniItemEntity>

    @Query(
        """
        SELECT * FROM ruhani_items
        WHERE title LIKE '%' || :token || '%'
           OR body LIKE '%' || :token || '%'
           OR source LIKE '%' || :token || '%'
           OR keywordsText LIKE '%' || :token || '%'
           OR arabic LIKE '%' || :token || '%'
        LIMIT :limit
        """
    )
    suspend fun searchLikeSingle(token: String, limit: Int): List<RuhaniItemEntity>

    @Query(
        """
        SELECT COUNT(*) FROM ruhani_items
        WHERE title LIKE '%' || :token || '%'
           OR body LIKE '%' || :token || '%'
           OR source LIKE '%' || :token || '%'
           OR keywordsText LIKE '%' || :token || '%'
        """
    )
    suspend fun countLikeSingle(token: String): Int

    @Query(
        """
        SELECT * FROM ruhani_items
        WHERE collectionId LIKE :prefix1 || '%'
           OR collectionId LIKE :prefix2 || '%'
           OR collectionId LIKE :prefix3 || '%'
        ORDER BY serial ASC
        LIMIT :limit
        """
    )
    suspend fun getItemsForPrefixes(
        prefix1: String,
        prefix2: String,
        prefix3: String,
        limit: Int
    ): List<RuhaniItemEntity>

    @Query(
        """
        SELECT * FROM ruhani_items
        WHERE collectionId IN (:collectionIds)
        ORDER BY collectionId ASC, serial ASC
        LIMIT :limit
        """
    )
    suspend fun getItemsForCollections(collectionIds: List<String>, limit: Int): List<RuhaniItemEntity>

    @Query(
        """
        SELECT * FROM ruhani_items
        WHERE collectionId IN (:collectionIds)
          AND (title LIKE '%' || :token || '%'
            OR body LIKE '%' || :token || '%'
            OR source LIKE '%' || :token || '%'
            OR keywordsText LIKE '%' || :token || '%'
            OR arabic LIKE '%' || :token || '%')
        LIMIT :limit
        """
    )
    suspend fun searchLikeInCollections(collectionIds: List<String>, token: String, limit: Int): List<RuhaniItemEntity>

    @Query("SELECT * FROM ruhani_items WHERE rowid <= 60 ORDER BY rowid ASC")
    suspend fun getFallbackSampleItems(): List<RuhaniItemEntity>

    @Query(
        """
        SELECT * FROM ruhani_items
        ORDER BY serial ASC
        LIMIT :limit
        """
    )
    suspend fun getFuzzyScanItems(limit: Int = 900): List<RuhaniItemEntity>

    @Query(
        """
        SELECT * FROM ruhani_items
        WHERE title LIKE '%' || :prefix || '%'
           OR keywordsText LIKE '%' || :prefix || '%'
           OR source LIKE '%' || :prefix || '%'
           OR body LIKE '%' || :prefix || '%'
        LIMIT :limit
        """
    )
    suspend fun searchByPrefixLike(prefix: String, limit: Int = 180): List<RuhaniItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(meta: RuhaniMetaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollections(collections: List<RuhaniCollectionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<RuhaniItemEntity>)

    @Query("DELETE FROM ruhani_collections")
    suspend fun clearCollections()

    @Query("DELETE FROM ruhani_items")
    suspend fun clearItems()

    @Query("DELETE FROM ruhani_meta")
    suspend fun clearMeta()

    @Transaction
    suspend fun clearAll() {
        clearItems()
        clearCollections()
        clearMeta()
    }
}

@Database(
    entities = [
        RuhaniMetaEntity::class,
        RuhaniCollectionEntity::class,
        RuhaniItemEntity::class,
        RuhaniItemFtsEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class RuhaniLibraryDatabase : RoomDatabase() {
    abstract fun libraryDao(): RuhaniLibraryDao

    companion object {
        private const val DB_NAME = "ruhani_library_fts.db"

        @Volatile
        private var INSTANCE: RuhaniLibraryDatabase? = null

        @Volatile
        private var INSTANCE_CTX: Context? = null

        fun getInstance(context: Context): RuhaniLibraryDatabase {
            val appCtx = context.applicationContext ?: context
            val existing = INSTANCE
            if (existing != null && existing.isOpen && INSTANCE_CTX === appCtx) {
                return existing
            }
            return synchronized(this) {
                val cur = INSTANCE
                if (cur != null && cur.isOpen && INSTANCE_CTX === appCtx) {
                    cur
                } else {
                    Room.databaseBuilder(
                        appCtx,
                        RuhaniLibraryDatabase::class.java,
                        DB_NAME
                    )
                        .fallbackToDestructiveMigration(true)
                        .build()
                        .also {
                            INSTANCE = it
                            INSTANCE_CTX = appCtx
                        }
                }
            }
        }

        fun resetAndDeleteDatabase(context: Context): RuhaniLibraryDatabase {
            return synchronized(this) {
                runCatching { INSTANCE?.close() }
                    .onFailure { err -> Log.w("RuhaniLibraryDB", "Failed to close DB instance", err) }
                INSTANCE = null
                INSTANCE_CTX = null
                val appCtx = context.applicationContext ?: context
                runCatching { appCtx.deleteDatabase(DB_NAME) }
                    .onFailure { err -> Log.w("RuhaniLibraryDB", "Failed to delete DB file", err) }
                Room.databaseBuilder(
                    appCtx,
                    RuhaniLibraryDatabase::class.java,
                    DB_NAME
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also {
                        INSTANCE = it
                        INSTANCE_CTX = appCtx
                    }
            }
        }
    }
}
