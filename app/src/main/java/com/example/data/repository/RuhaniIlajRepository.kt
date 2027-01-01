package com.example.data.repository

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import android.util.Log
import androidx.room.withTransaction
import com.example.data.local.RuhaniCollectionEntity
import com.example.data.local.RuhaniItemEntity
import com.example.data.local.RuhaniLibraryDatabase
import com.example.data.local.RuhaniMetaEntity
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.RuhaniTargetRef
import com.example.util.CompressedStreamHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class RuhaniIlajRepository(private val context: Context) {

    companion object {
        private const val TAG = "RuhaniIlajRepo"
        private const val ASSET_PATH = "data/ruhani_ilaj.json.xz"
        private const val ASSET_PATH_PLAIN = "data/ruhani_ilaj.json"
        private const val BUNDLED_CATALOG_VERSION = 90
        private const val BUNDLED_COLLECTION_COUNT = 352
        private const val LEGACY_SYNCED_FILE_NAME = "ruhani_ilaj_synced.json"
        private const val SYNCED_FILE_NAME = "ruhani_ilaj_synced_v90.json.gz"
        private const val REMOTE_RAW_URL =
            "https://raw.githubusercontent.com/irimranraza2006-png/IR-wazifa-library-/main/app/src/main/assets/data/ruhani_ilaj.json.xz"
        private const val REMOTE_MANIFEST_URL =
            "https://raw.githubusercontent.com/irimranraza2006-png/IR-wazifa-library-/main/app/src/main/assets/data/catalog_manifest.json"
        private val ALLOWED_CONTENT_HOSTS = setOf(
            "raw.githubusercontent.com",
            "firebasestorage.googleapis.com"
        )
        private const val DB_BATCH_SIZE = 100
        private const val DB_TXN_BATCHES = 4
        // Shared across ViewModel & background reminder scheduler to prevent concurrent DB wipes/locks
        private val indexMutex = Mutex()

        private data class ExternalBookPack(
            val meta: RuhaniCollectionMeta,
            val assetPath: String
        )

        private val EXTERNAL_BOOK_PACKS: Map<String, ExternalBookPack> = linkedMapOf(
            "bahar_e_shariat_en_vol1" to ExternalBookPack(
                meta = RuhaniCollectionMeta(
                    id = "bahar_e_shariat_en_vol1",
                    title = "Bahar-e-Shariat — Volume 1",
                    subtitle = "Aqeedah, Taharah, Salah, Zakah, Sawm & Hajj (English Study Notes)",
                    count = 198,
                    language = "en",
                    author = "Sadr-ush-Shari'ah Mufti Amjad Ali A'zami رَحْمَةُ اللّٰهِ تَعَالٰى عَلَيْهِ",
                    category = "fiqh"
                ),
                assetPath = "data/bahar_e_shariat_en_vol1.json.xz"
            ),
            "bahar_e_shariat_en_vol2" to ExternalBookPack(
                meta = RuhaniCollectionMeta(
                    id = "bahar_e_shariat_en_vol2",
                    title = "Bahar-e-Shariat — Volume 2",
                    subtitle = "Nikah, Mahr & Family Fiqh (English Study Notes)",
                    count = 40,
                    language = "en",
                    author = "Sadr-ush-Shari'ah Mufti Amjad Ali A'zami رَحْمَةُ اللّٰهِ تَعَالٰى عَلَيْهِ",
                    category = "fiqh"
                ),
                assetPath = "data/bahar_e_shariat_en_vol2.json.xz"
            ),
            "bahar_e_shariat_en_vol3" to ExternalBookPack(
                meta = RuhaniCollectionMeta(
                    id = "bahar_e_shariat_en_vol3",
                    title = "Bahar-e-Shariat — Volume 3",
                    subtitle = "Transactions, Hiba & Muamalat (English Study Notes)",
                    count = 22,
                    language = "en",
                    author = "Sadr-ush-Shari'ah Mufti Amjad Ali A'zami رَحْمَةُ اللّٰهِ تَعَالٰى عَلَيْهِ",
                    category = "fiqh"
                ),
                assetPath = "data/bahar_e_shariat_en_vol3.json.xz"
            )
        )
    }

    private val externalPackCache = ConcurrentHashMap<String, List<RuhaniIlajItem>>()

    private fun mergeExternalPackCollections(base: List<RuhaniCollectionMeta>): List<RuhaniCollectionMeta> {
        if (base.isEmpty()) return base
        val existingIds = base.mapTo(HashSet(base.size)) { it.id }
        val extras = EXTERNAL_BOOK_PACKS.values.mapNotNull { pack ->
            pack.meta.takeIf { it.id !in existingIds }
        }
        return if (extras.isEmpty()) base else base + extras
    }

    private fun loadExternalPackItems(collectionId: String): List<RuhaniIlajItem> {
        val pack = EXTERNAL_BOOK_PACKS[collectionId] ?: return emptyList()
        externalPackCache[collectionId]?.let { return it }
        return runCatching {
            val raw = CompressedStreamHelper.openAssetText(context, pack.assetPath)
                ?: return@runCatching emptyList()
            val root = JSONObject(raw)
            val arr = root.optJSONArray("items") ?: return@runCatching emptyList()
            val parsed = ArrayList<RuhaniIlajItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                if (id.isEmpty()) continue
                val kwArr = obj.optJSONArray("keywords")
                val keywords = if (kwArr != null) {
                    List(kwArr.length()) { idx -> kwArr.optString(idx) }.filter { it.isNotBlank() }
                } else {
                    emptyList()
                }
                val countTarget = obj.optInt("countTarget", 1).coerceAtLeast(1)
                parsed.add(
                    RuhaniIlajItem(
                        id = id,
                        collectionId = obj.optString("collectionId", collectionId).ifBlank { collectionId },
                        serial = obj.optInt("serial", i + 1),
                        title = obj.optString("title"),
                        arabic = obj.optString("arabic"),
                        body = obj.optString("body"),
                        source = obj.optString("source"),
                        category = RuhaniCategory.fromKey(obj.optString("category")),
                        countTarget = countTarget,
                        suggestedTargets = emptyList(),
                        keywords = keywords
                    )
                )
            }
            if (parsed.isNotEmpty()) externalPackCache[collectionId] = parsed
            parsed
        }.onFailure { err ->
            Log.e(TAG, "Failed to load external book pack $collectionId from ${pack.assetPath}", err)
        }.getOrDefault(emptyList())
    }

    data class RemoteContentManifest(
        val version: Int,
        val updatedAt: String,
        val catalogUrl: String,
        val collectionCount: Int = 0,
        val releaseNotesBn: String = ""
    )

    sealed class ContentUpdateResult {
        data class Updated(
            val newVersion: Int,
            val addedItems: Int,
            val notesBn: String
        ) : ContentUpdateResult()

        data class UpToDate(val currentVersion: Int) : ContentUpdateResult()
        data class Failed(val reason: String) : ContentUpdateResult()
    }

    private fun isSafeContentUrl(rawUrl: String): Boolean {
        return runCatching {
            val parsed = URL(rawUrl.trim())
            parsed.protocol.equals("https", ignoreCase = true) &&
                parsed.host.lowercase() in ALLOWED_CONTENT_HOSTS
        }.getOrDefault(false)
    }

    private fun openMaybeGzip(rawStream: InputStream): InputStream =
        CompressedStreamHelper.openDecompressedStream(rawStream)

    private fun openBundledCatalogStream(): InputStream =
        CompressedStreamHelper.openAssetStream(context, ASSET_PATH_PLAIN)

    private val syncedFile = File(context.filesDir, SYNCED_FILE_NAME)

    @Volatile
    private var db: RuhaniLibraryDatabase = RuhaniLibraryDatabase.getInstance(context)
    private val dao get() = db.libraryDao()

    private val _catalogFlow = MutableStateFlow(RuhaniIlajCatalog(isLoading = true))
    val catalogFlow: StateFlow<RuhaniIlajCatalog> = _catalogFlow.asStateFlow()

    private fun rebuildDatabase() {
        db = RuhaniLibraryDatabase.resetAndDeleteDatabase(context)
    }

    suspend fun loadCatalog(forceReload: Boolean = false) = withContext(Dispatchers.IO) {
        indexMutex.withLock {
            if (!forceReload &&
                _catalogFlow.value.collections.size >= BUNDLED_COLLECTION_COUNT &&
                _catalogFlow.value.totalItemCount > 0 &&
                !_catalogFlow.value.isLoading
            ) {
                return@withLock
            }

            _catalogFlow.value = _catalogFlow.value.copy(isLoading = true, errorMessage = null)

            // Remove legacy synced cache so older downloads never shadow the full bundled catalog
            runCatching {
                listOf(
                    LEGACY_SYNCED_FILE_NAME,
                    "ruhani_ilaj_synced_v22.json",
                    "ruhani_ilaj_synced_v22.json.gz",
                    "ruhani_ilaj_synced_v23.json.gz",
                    "ruhani_ilaj_synced_v24.json.gz",
                    "ruhani_ilaj_synced_v25.json.gz",
                    "ruhani_ilaj_synced_v26.json.gz",
                    "ruhani_ilaj_synced_v27.json.gz",
                    "ruhani_ilaj_synced_v28.json.gz",
                    "ruhani_ilaj_synced_v29.json.gz",
                    "ruhani_ilaj_synced_v30.json.gz",
                    "ruhani_ilaj_synced_v31.json.gz",
                    "ruhani_ilaj_synced_v32.json.gz",
                    "ruhani_ilaj_synced_v33.json.gz",
                    "ruhani_ilaj_synced_v34.json.gz",
                    "ruhani_ilaj_synced_v35.json.gz",
                    "ruhani_ilaj_synced_v36.json.gz",
                    "ruhani_ilaj_synced_v37.json.gz",
                    "ruhani_ilaj_synced_v38.json.gz",
                    "ruhani_ilaj_synced_v39.json.gz",
                    "ruhani_ilaj_synced_v40.json.gz",
                    "ruhani_ilaj_synced_v41.json.gz",
                    "ruhani_ilaj_synced_v42.json.gz",
                    "ruhani_ilaj_synced_v43.json.gz",
                    "ruhani_ilaj_synced_v44.json.gz",
                    "ruhani_ilaj_synced_v45.json.gz",
                    "ruhani_ilaj_synced_v46.json.gz",
                    "ruhani_ilaj_synced_v47.json.gz",
                    "ruhani_ilaj_synced_v48.json.gz",
                    "ruhani_ilaj_synced_v49.json.gz",
                    "ruhani_ilaj_synced_v50.json.gz",
                    "ruhani_ilaj_synced_v51.json.gz",
                    "ruhani_ilaj_synced_v52.json.gz",
                    "ruhani_ilaj_synced_v53.json.gz",
                    "ruhani_ilaj_synced_v54.json.gz",
                    "ruhani_ilaj_synced_v55.json.gz",
                    "ruhani_ilaj_synced_v56.json.gz",
                    "ruhani_ilaj_synced_v57.json.gz",
                    "ruhani_ilaj_synced_v58.json.gz",
                    "ruhani_ilaj_synced_v59.json.gz",
                    "ruhani_ilaj_synced_v60.json.gz",
                    "ruhani_ilaj_synced_v61.json.gz",
                    "ruhani_ilaj_synced_v62.json.gz",
                    "ruhani_ilaj_synced_v63.json.gz",
                    "ruhani_ilaj_synced_v75.json.gz",
                    "ruhani_ilaj_synced_v76.json.gz",
                    "ruhani_ilaj_synced_v77.json.gz",
                    "ruhani_ilaj_synced_v78.json.gz",
                    "ruhani_ilaj_synced_v79.json.gz",
                    "ruhani_ilaj_synced_v80.json.gz",
                    "ruhani_ilaj_synced_v81.json.gz",
                    "ruhani_ilaj_synced_v82.json.gz",
                    "ruhani_ilaj_synced_v83.json.gz",
                    "ruhani_ilaj_synced_v84.json.gz",
                    "ruhani_ilaj_synced_v85.json.gz",
                    "ruhani_ilaj_synced_v86.json.gz",
                    "ruhani_ilaj_synced_v87.json.gz",
                    "ruhani_ilaj_synced_v88.json.gz"
                ).forEach { name ->
                    val legacy = File(context.filesDir, name)
                    if (legacy.exists()) legacy.delete()
                }
            }.onFailure { err ->
                Log.w(TAG, "Failed to remove legacy synced catalog cache", err)
            }

            val bundledHeader = runCatching {
                openBundledCatalogStream().use { peekCatalogHeader(it) }
            }.onFailure { err ->
                Log.e(TAG, "Failed to peek bundled catalog header from $ASSET_PATH / $ASSET_PATH_PLAIN", err)
            }.getOrDefault(
                CatalogHeader(
                    version = BUNDLED_CATALOG_VERSION,
                    collectionCount = BUNDLED_COLLECTION_COUNT
                )
            ).let { hdr ->
                if (hdr.collectionCount <= 0) {
                    CatalogHeader(
                        version = maxOf(hdr.version, BUNDLED_CATALOG_VERSION),
                        updatedAt = hdr.updatedAt,
                        collectionCount = BUNDLED_COLLECTION_COUNT
                    )
                } else {
                    hdr
                }
            }

            val syncedHeader = if (syncedFile.exists()) {
                runCatching {
                    openMaybeGzip(syncedFile.inputStream()).use { peekCatalogHeader(it) }
                }.onFailure { err ->
                    Log.w(TAG, "Ignoring unreadable synced catalog cache", err)
                    runCatching { syncedFile.delete() }
                        .onFailure { delErr -> Log.w(TAG, "Failed to delete corrupted synced cache", delErr) }
                }.getOrNull()
            } else {
                null
            }

            val useSyncedSource = syncedHeader != null &&
                syncedHeader.collectionCount >= bundledHeader.collectionCount &&
                (syncedHeader.version > bundledHeader.version ||
                    (syncedHeader.version == bundledHeader.version && syncedHeader.collectionCount > bundledHeader.collectionCount))

            val targetVersion = if (useSyncedSource) syncedHeader.version else bundledHeader.version
            val targetCollectionCount = if (useSyncedSource) syncedHeader.collectionCount else bundledHeader.collectionCount

            val existingMeta = runCatching { dao.getMeta() }
                .onFailure { err -> Log.w(TAG, "Failed reading cached catalog meta", err) }
                .getOrNull()
            val existingCols = runCatching { dao.getAllCollections() }
                .onFailure { err -> Log.w(TAG, "Failed reading cached collections", err) }
                .getOrDefault(emptyList())

            // Immediately show cached collections while verifying/re-indexing items so UI never flashes 0 books
            if (existingCols.isNotEmpty() && _catalogFlow.value.collections.isEmpty()) {
                _catalogFlow.value = RuhaniIlajCatalog(
                    version = existingMeta?.version ?: targetVersion,
                    updatedAt = existingMeta?.updatedAt.orEmpty(),
                    collections = mergeExternalPackCollections(existingCols.map { it.toDomain() }),
                    items = emptyList(),
                    totalItemCount = existingMeta?.totalItems ?: 0,
                    isFromOnlineSync = existingMeta?.isFromOnlineSync ?: false,
                    isLoading = existingMeta == null || existingMeta.totalItems <= 0
                )
            }

            val alreadyIndexedUpToDate = !forceReload &&
                existingMeta != null &&
                existingMeta.totalItems > 0 &&
                existingCols.size >= targetCollectionCount &&
                existingMeta.version >= targetVersion

            if (alreadyIndexedUpToDate && existingMeta != null) {
                Log.i(TAG, "Loaded up-to-date catalog from Room: v${existingMeta.version}, ${existingCols.size} books, ${existingMeta.totalItems} items")
                _catalogFlow.value = RuhaniIlajCatalog(
                    version = existingMeta.version,
                    updatedAt = existingMeta.updatedAt,
                    collections = mergeExternalPackCollections(existingCols.map { it.toDomain() }),
                    items = emptyList(),
                    totalItemCount = existingMeta.totalItems,
                    isFromOnlineSync = existingMeta.isFromOnlineSync,
                    isLoading = false,
                    errorMessage = null
                )
                return@withLock
            }

            Log.i(TAG, "Indexing catalog (target v$targetVersion, $targetCollectionCount books; existing v${existingMeta?.version ?: 0}, ${existingCols.size} books)")

            var lastError: String? = null
            var indexedMeta: RuhaniMetaEntity? = null

            if (useSyncedSource) {
                indexedMeta = runCatching {
                    openMaybeGzip(syncedFile.inputStream()).use { indexStreamIntoDb(it, isFromOnline = true) }
                }.onFailure { err ->
                    Log.e(TAG, "Failed to index synced catalog; falling back to bundled asset", err)
                    lastError = err.message
                }.getOrNull()
            }

            if (indexedMeta == null) {
                indexedMeta = runCatching {
                    openBundledCatalogStream().use { indexStreamIntoDb(it, isFromOnline = false) }
                }.onFailure { err ->
                    Log.e(TAG, "Attempt 1 failed to index bundled catalog; rebuilding DB", err)
                    lastError = err.message
                }.getOrNull()
            }

            // Self-heal: if SQLite/FTS4 failed due to corruption/upgrade conflict, recreate DB cleanly and retry once
            if (indexedMeta == null) {
                rebuildDatabase()
                indexedMeta = runCatching {
                    openBundledCatalogStream().use { indexStreamIntoDb(it, isFromOnline = false) }
                }.onFailure { err ->
                    Log.e(TAG, "Attempt 2 after DB rebuild failed to index bundled catalog", err)
                    lastError = err.message ?: err.javaClass.simpleName
                }.getOrNull()
            }

            val freshCols = runCatching { dao.getAllCollections() }.getOrDefault(emptyList())
            if (indexedMeta != null && freshCols.isNotEmpty()) {
                Log.i(TAG, "Indexed catalog successfully: v${indexedMeta.version}, ${freshCols.size} books, ${indexedMeta.totalItems} items")
                _catalogFlow.value = RuhaniIlajCatalog(
                    version = indexedMeta.version,
                    updatedAt = indexedMeta.updatedAt,
                    collections = mergeExternalPackCollections(freshCols.map { it.toDomain() }),
                    items = emptyList(),
                    totalItemCount = indexedMeta.totalItems,
                    isFromOnlineSync = indexedMeta.isFromOnlineSync,
                    isLoading = false,
                    errorMessage = null
                )
            } else {
                Log.e(TAG, "Catalog indexing yielded empty result! meta=$indexedMeta, cols=${freshCols.size}, err=$lastError")
                val fallbackCols = if (freshCols.isNotEmpty()) {
                    freshCols.map { it.toDomain() }
                } else {
                    // Last-resort fast read of just the 114 KB collections array so books still appear
                    runCatching {
                        openBundledCatalogStream().use { readCollectionsOnly(it) }
                    }.getOrDefault(emptyList())
                }
                _catalogFlow.value = RuhaniIlajCatalog(
                    version = bundledHeader.version,
                    updatedAt = bundledHeader.updatedAt,
                    collections = mergeExternalPackCollections(fallbackCols),
                    items = emptyList(),
                    totalItemCount = indexedMeta?.totalItems ?: 0,
                    isFromOnlineSync = false,
                    isLoading = false,
                    errorMessage = if (fallbackCols.isEmpty()) (lastError ?: "Catalog failed to load") else null
                )
            }
        }
    }

    suspend fun syncFromOnline(): Result<Int> =
        downloadAndApplyCatalogUrl(REMOTE_RAW_URL)

    internal fun validateCatalogFileFully(file: File, minCollections: Int): CatalogHeader? {
        if (!file.exists() || file.length() <= 32L) return null
        return runCatching {
            var version = 0
            var updatedAt = ""
            var colCount = 0
            var itemCount = 0
            openMaybeGzip(file.inputStream()).use { stream ->
                JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    reader.beginObject()
                    while (reader.hasNext()) {
                        when (reader.nextName()) {
                            "version" -> version = reader.nextIntSafely(0)
                            "updatedAt" -> updatedAt = reader.nextStringSafely()
                            "collections" -> {
                                reader.beginArray()
                                while (reader.hasNext()) {
                                    reader.skipValue()
                                    colCount++
                                }
                                reader.endArray()
                            }
                            "items" -> {
                                reader.beginArray()
                                while (reader.hasNext()) {
                                    reader.skipValue()
                                    itemCount++
                                }
                                reader.endArray()
                            }
                            else -> reader.skipValue()
                        }
                    }
                    reader.endObject()
                }
            }
            if (version <= 0 || colCount < minCollections.coerceAtLeast(1) || itemCount <= 0) {
                null
            } else {
                CatalogHeader(
                    version = version,
                    updatedAt = updatedAt,
                    collectionCount = colCount,
                    itemCount = itemCount
                )
            }
        }.getOrNull()
    }

    /**
     * Checks a lightweight remote JSON manifest first (allowing new volumes/books like
     * Bahar-e-Shariat Vol 2 & 3 to ship without an APK update) and safely falls back to
     * the existing REMOTE_RAW_URL catalog check. Strictly enforces HTTPS and allowlisted hosts.
     */
    suspend fun checkAndApplyContentUpdate(): ContentUpdateResult = withContext(Dispatchers.IO) {
        val currentVersion = _catalogFlow.value.version
        val manifest = runCatching { fetchRemoteManifest() }.getOrNull()
        if (manifest != null) {
            if (manifest.version <= currentVersion &&
                (manifest.collectionCount <= 0 || manifest.collectionCount <= _catalogFlow.value.collections.size)
            ) {
                return@withContext ContentUpdateResult.UpToDate(currentVersion)
            }
            if (!isSafeContentUrl(manifest.catalogUrl)) {
                return@withContext ContentUpdateResult.Failed("Untrusted content update source")
            }
            val result = downloadAndApplyCatalogUrl(manifest.catalogUrl)
            return@withContext result.fold(
                onSuccess = { added ->
                    if (added > 0 || _catalogFlow.value.version > currentVersion) {
                        ContentUpdateResult.Updated(
                            newVersion = _catalogFlow.value.version,
                            addedItems = added,
                            notesBn = manifest.releaseNotesBn
                        )
                    } else {
                        ContentUpdateResult.UpToDate(_catalogFlow.value.version)
                    }
                },
                onFailure = { err ->
                    ContentUpdateResult.Failed(err.localizedMessage ?: "Download failed")
                }
            )
        }

        // Fallback to direct catalog check when manifest is unavailable
        return@withContext syncFromOnline().fold(
            onSuccess = { added ->
                if (added > 0 || _catalogFlow.value.version > currentVersion) {
                    ContentUpdateResult.Updated(
                        newVersion = _catalogFlow.value.version,
                        addedItems = added,
                        notesBn = ""
                    )
                } else {
                    ContentUpdateResult.UpToDate(_catalogFlow.value.version)
                }
            },
            onFailure = { err ->
                ContentUpdateResult.Failed(err.localizedMessage ?: "Offline or unreachable")
            }
        )
    }

    private fun fetchRemoteManifest(): RemoteContentManifest? {
        if (!isSafeContentUrl(REMOTE_MANIFEST_URL)) return null
        for (attempt in 1..2) {
            val conn = (URL(REMOTE_MANIFEST_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "IR-Wazifa-Library-Android")
            }
            try {
                if (conn.responseCode !in 200..299) continue
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                if (body.length > 64_000) return null
                val json = org.json.JSONObject(body)
                val url = json.optString("catalogUrl", REMOTE_RAW_URL).trim()
                if (!isSafeContentUrl(url)) return null
                return RemoteContentManifest(
                    version = json.optInt("version", 0),
                    updatedAt = json.optString("updatedAt", ""),
                    catalogUrl = url,
                    collectionCount = json.optInt("collectionCount", 0),
                    releaseNotesBn = json.optString("releaseNotesBn", "")
                )
            } catch (_: Exception) {
                if (attempt < 2) Thread.sleep(400L)
            } finally {
                conn.disconnect()
            }
        }
        return null
    }

    private suspend fun downloadAndApplyCatalogUrl(urlString: String): Result<Int> =
        withContext(Dispatchers.IO) {
            indexMutex.withLock {
                runCatching {
                    if (!isSafeContentUrl(urlString)) error("Untrusted update host")
                    val currentCatalog = _catalogFlow.value
                    val currentCount = currentCatalog.totalItemCount
                    val minColsRequired = maxOf(currentCatalog.collections.size, 1)
                    val tmpFile = File(context.cacheDir, "${SYNCED_FILE_NAME}.manifest.tmp")
                    val bakFile = File(context.filesDir, "${SYNCED_FILE_NAME}.bak")
                    var downloadedOk = false
                    var lastErr: Exception? = null
                    for (attempt in 1..2) {
                        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                            requestMethod = "GET"
                            connectTimeout = 12_000
                            readTimeout = 35_000
                            instanceFollowRedirects = true
                            setRequestProperty("Accept", "application/octet-stream, application/json")
                            setRequestProperty("User-Agent", "IR-Wazifa-Library-Android")
                        }
                        try {
                            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
                            if (tmpFile.exists()) tmpFile.delete()
                            conn.inputStream.use { input ->
                                tmpFile.outputStream().use { output ->
                                    input.copyTo(output, bufferSize = 32 * 1024)
                                }
                            }
                            downloadedOk = true
                            break
                        } catch (e: Exception) {
                            lastErr = e
                            if (attempt < 2) kotlinx.coroutines.delay(500L)
                        } finally {
                            conn.disconnect()
                        }
                    }
                    if (!downloadedOk) throw (lastErr ?: IllegalStateException("Download failed"))
                    try {
                        // Full EOF structural validation BEFORE touching syncedFile or Room DB
                        val validated = validateCatalogFileFully(tmpFile, minCollections = minColsRequired)
                            ?: error("Incomplete or invalid catalog file")
                        val isNewer = validated.version > currentCatalog.version ||
                            (validated.version == currentCatalog.version && validated.collectionCount > currentCatalog.collections.size) ||
                            (validated.version == currentCatalog.version && validated.itemCount > currentCount)
                        if (!isNewer) {
                            tmpFile.delete()
                            return@runCatching 0
                        }

                        // Preserve previous valid synced catalog for automatic rollback if indexing fails
                        val hadPreviousSynced = syncedFile.exists()
                        if (hadPreviousSynced) {
                            if (bakFile.exists()) bakFile.delete()
                            syncedFile.copyTo(bakFile, overwrite = true)
                        }

                        val meta = try {
                            val indexed = openMaybeGzip(tmpFile.inputStream()).use {
                                indexStreamIntoDb(it, isFromOnline = true)
                            }
                            if (syncedFile.exists()) syncedFile.delete()
                            if (!tmpFile.renameTo(syncedFile)) {
                                tmpFile.copyTo(syncedFile, overwrite = true)
                                tmpFile.delete()
                            }
                            bakFile.delete()
                            indexed
                        } catch (indexErr: Throwable) {
                            // Automatic rollback: keep previous library intact
                            if (hadPreviousSynced && bakFile.exists()) {
                                bakFile.copyTo(syncedFile, overwrite = true)
                                bakFile.delete()
                                runCatching {
                                    openMaybeGzip(syncedFile.inputStream()).use {
                                        indexStreamIntoDb(it, isFromOnline = true)
                                    }
                                }
                            } else {
                                runCatching {
                                    openBundledCatalogStream().use {
                                        indexStreamIntoDb(it, isFromOnline = false)
                                    }
                                }
                            }
                            throw indexErr
                        }

                        val freshCols = dao.getAllCollections()
                        _catalogFlow.value = RuhaniIlajCatalog(
                            version = meta.version,
                            updatedAt = meta.updatedAt,
                            collections = mergeExternalPackCollections(freshCols.map { it.toDomain() }),
                            items = emptyList(),
                            totalItemCount = meta.totalItems,
                            isFromOnlineSync = true,
                            isLoading = false,
                            errorMessage = null
                        )
                        (meta.totalItems - currentCount).coerceAtLeast(0)
                    } finally {
                        tmpFile.delete()
                    }
                }
            }
        }

    suspend fun getItemsForBook(collectionId: String): List<RuhaniIlajItem> = withContext(Dispatchers.IO) {
        if (collectionId.isBlank()) return@withContext emptyList()
        if (collectionId in EXTERNAL_BOOK_PACKS) {
            return@withContext loadExternalPackItems(collectionId)
        }
        dao.getItemsByCollection(collectionId).map { it.toDomain() }
    }

    suspend fun getItemsByIds(ids: List<String>): List<RuhaniIlajItem> = withContext(Dispatchers.IO) {
        val unique = ids.filter { it.isNotBlank() }.distinct()
        if (unique.isEmpty()) return@withContext emptyList()
        val out = mutableListOf<RuhaniIlajItem>()
        val dbIds = mutableListOf<String>()
        val externalGroups = linkedMapOf<String, MutableSet<String>>()
        for (id in unique) {
            val matchedPackId = EXTERNAL_BOOK_PACKS.keys.firstOrNull { id.startsWith("${it}_") }
            if (matchedPackId != null) {
                externalGroups.getOrPut(matchedPackId) { linkedSetOf() }.add(id)
            } else {
                dbIds.add(id)
            }
        }
        dbIds.chunked(400).forEach { chunk ->
            out.addAll(dao.getItemsByIds(chunk).map { it.toDomain() })
        }
        externalGroups.forEach { (packId, wanted) ->
            loadExternalPackItems(packId).forEach { item ->
                if (item.id in wanted) out.add(item)
            }
        }
        val orderMap = unique.withIndex().associate { it.value to it.index }
        out.sortedBy { orderMap[it.id] ?: Int.MAX_VALUE }
    }

    suspend fun searchItems(rawQuery: String, limit: Int = 80): List<RuhaniIlajItem> = withContext(Dispatchers.IO) {
        val q = rawQuery.trim()
        if (q.isBlank()) return@withContext emptyList()
        val tokens = tokenizeSearch(q)
        val collected = LinkedHashMap<String, RuhaniIlajItem>()

        // 1. Fast FTS4 Unicode61 search: exact token matches first, then prefix matches
        if (tokens.isNotEmpty()) {
            val ftsExactAndQuery = tokens.joinToString(" ") { escapeFtsToken(it) }
            runCatching { dao.searchFts(ftsExactAndQuery, limit) }.getOrDefault(emptyList())
                .forEach { entity -> collected[entity.id] = entity.toDomain() }

            if (collected.size < limit) {
                val ftsAndQuery = tokens.joinToString(" ") { "${escapeFtsToken(it)}*" }
                runCatching { dao.searchFts(ftsAndQuery, limit) }.getOrDefault(emptyList())
                    .forEach { entity ->
                        if (collected.size < limit) collected.putIfAbsent(entity.id, entity.toDomain())
                    }
            }

            if (collected.size < limit && tokens.size > 1) {
                val ftsOrQuery = tokens.joinToString(" OR ") { "${escapeFtsToken(it)}*" }
                runCatching { dao.searchFts(ftsOrQuery, limit) }.getOrDefault(emptyList())
                    .forEach { entity ->
                        if (collected.size < limit) collected.putIfAbsent(entity.id, entity.toDomain())
                    }
            }
        }

        // 2. Substring LIKE search across core tokens + Bangla spelling/suffix variants so compound words & exact matches always appear
        val likeCandidates = tokens.flatMap { tok ->
            expandBanglaQueryVariants(tok)
        }.distinct()
        for (tok in likeCandidates.take(10)) {
            if (collected.size >= limit) break
            runCatching { dao.searchLikeSingle(tok, limit) }.getOrDefault(emptyList())
                .forEach { entity ->
                    if (collected.size < limit) {
                        val domain = entity.toDomain()
                        if (tokens.size <= 2 || domain.matchesQuery(q) || collected.size < limit / 2) {
                            collected.putIfAbsent(domain.id, domain)
                        }
                    }
                }
        }

        // 3. Advanced Fuzzy Search fallback (typo tolerance, phonetic Bangla/Urdu/Arabic normalization, English aliases)
        if (collected.size < (limit / 2).coerceAtLeast(14)) {
            val expanded = FuzzySearchEngine.expandQueryTokens(q)
            val fuzzyCandidates = LinkedHashMap<String, RuhaniItemEntity>()
            for (alias in expanded.take(8)) {
                val probe = if (alias.length >= 4) alias.take(3) else alias
                if (probe.length < 2) continue
                runCatching { dao.searchByPrefixLike(probe, 140) }.getOrDefault(emptyList())
                    .forEach { entity ->
                        if (entity.id !in collected) fuzzyCandidates.putIfAbsent(entity.id, entity)
                    }
                if (fuzzyCandidates.size >= 420) break
            }
            if (fuzzyCandidates.isEmpty()) {
                runCatching { dao.getFuzzyScanItems(700) }.getOrDefault(emptyList())
                    .forEach { entity ->
                        if (entity.id !in collected) fuzzyCandidates.putIfAbsent(entity.id, entity)
                    }
            }
            val scored = fuzzyCandidates.values.mapNotNull { entity ->
                val domain = entity.toDomain()
                val score = FuzzySearchEngine.scoreCandidate(
                    rawQuery = q,
                    title = domain.title,
                    body = domain.body,
                    arabic = domain.arabic,
                    source = domain.source,
                    keywords = domain.keywords
                )
                if (score >= 12) domain to score else null
            }.sortedByDescending { it.second }
            for ((item, _) in scored) {
                if (collected.size >= limit) break
                collected.putIfAbsent(item.id, item)
            }
        }

        collected.values.take(limit)
    }

    suspend fun countMatches(rawQuery: String): Int = withContext(Dispatchers.IO) {
        val q = rawQuery.trim()
        if (q.length < 2) return@withContext 0
        val longestToken = tokenizeSearch(q).maxByOrNull { it.length } ?: q
        runCatching { dao.countLikeSingle(longestToken) }.getOrDefault(0)
    }

    suspend fun getItemsForHijriMonth(
        prefixes: List<String>,
        keywords: List<String>,
        limit: Int = 60
    ): List<RuhaniIlajItem> = withContext(Dispatchers.IO) {
        val p1 = prefixes.getOrNull(0) ?: "__none__"
        val p2 = prefixes.getOrNull(1) ?: p1
        val p3 = prefixes.getOrNull(2) ?: p1
        val byPrefix = runCatching { dao.getItemsForPrefixes(p1, p2, p3, limit) }.getOrDefault(emptyList())
        val map = LinkedHashMap<String, RuhaniIlajItem>()
        byPrefix.forEach { map[it.id] = it.toDomain() }

        for (kw in keywords.take(4)) {
            if (map.size >= limit + 25) break
            val hits = runCatching { dao.searchLikeSingle(kw, 15) }.getOrDefault(emptyList())
            hits.forEach { map.putIfAbsent(it.id, it.toDomain()) }
        }
        if (map.isEmpty()) {
            runCatching { dao.getFallbackSampleItems() }.getOrDefault(emptyList())
                .forEach { map.putIfAbsent(it.id, it.toDomain()) }
        }
        map.values.toList()
    }

    private fun detectHijriMonthPrefixes(rawText: String): List<String> {
        val t = FuzzySearchEngine.normalizeForFuzzy(rawText)
        val prefixes = mutableListOf<String>()
        if (t.contains("মুহাররম") || t.contains("আশুরা") || t.contains("কারবালা") || t.contains("muharram") || t.contains("محرم")) prefixes.add("muharram_")
        if (t.contains("সফর") || t.contains("আলা হযরত") || t.contains("আ'লা হযরত") || t.contains("আহমদ রযা") || t.contains("বদশুগুনি") || t.contains("কুলক্ষণ") || t.contains("safar") || t.contains("صفر")) prefixes.add("safar_")
        if (t.contains("রবিউল আউয়াল") || t.contains("রবিউল আউয়াল") || t.contains("মিলাদ") || t.contains("মীলাদ") || t.contains("ঈদে মিলাদুন্নবী") || t.contains("১২ রবিউল") || t.contains("rabiul awwal") || t.contains("ربیع الاول")) prefixes.add("rabiul_awwal_")
        if (t.contains("রবিউস সানি") || t.contains("রবিউল আখির") || t.contains("গিয়ারভী") || t.contains("গিয়ারভী") || t.contains("গাউসুল আযম") || t.contains("বড়পীর") || t.contains("১১ রবিউস") || t.contains("rabiul akhir") || t.contains("ربیع الآخر")) prefixes.add("rabiul_akhir_")
        if (t.contains("জমাদিউল আউয়াল") || t.contains("জমাদিউল আউয়াল") || t.contains("জমাদি") || t.contains("jamadi awwal") || t.contains("جمادی الاول")) prefixes.add("jamadi_awwal_")
        if (t.contains("জমাদিউস সানি") || t.contains("জমাদিউল উখরা") || t.contains("জমাদি") || t.contains("jamadi ukhra") || t.contains("جمادی الآخر")) prefixes.add("jamadi_ukhra_")
        if (t.contains("রজব") || t.contains("মেরাজ") || t.contains("মিরাজ") || t.contains("রাগাইব") || t.contains("কুন্ডা") || t.contains("খাজা") || t.contains("গরীব নওয়ায") || t.contains("মওলা আলী") || t.contains("১৩ রজব") || t.contains("২৭ রজব") || t.contains("rajab") || t.contains("رجب")) prefixes.add("rajab_")
        if (t.contains("শাবান") || t.contains("শবেবরাত") || t.contains("বারাআত") || t.contains("নিসফে শাবান") || t.contains("১৫ শাবান") || t.contains("shaban") || t.contains("شعبان")) prefixes.add("shaban_")
        if (t.contains("রমজান") || t.contains("রমযান") || t.contains("তারাবীহ") || t.contains("শবে কদর") || t.contains("লাইলাতুল কদর") || t.contains("ইতেকাফ") || t.contains("সেহরি") || t.contains("ইফতার") || t.contains("রোজা") || t.contains("যাকাত") || t.contains("জাকাত") || t.contains("ramadan") || t.contains("رمضان")) prefixes.add("ramadan_")
        if (t.contains("শাওয়াল") || t.contains("ঈদুল ফিতর") || t.contains("ছয় রোজা") || t.contains("৬ রোজা") || t.contains("shawwal") || t.contains("شوال")) prefixes.add("shawwal_")
        if (t.contains("যিলকদ") || t.contains("জিলকদ") || t.contains("zilqad") || t.contains("ذی القعدہ")) prefixes.add("zilqad_")
        if (t.contains("যিলহজ") || t.contains("জিলহজ") || t.contains("কুরবানি") || t.contains("ঈদুল আযহা") || t.contains("হজ") || t.contains("আরাফা") || t.contains("তাকবীরে তাশরিক") || t.contains("zilhajj") || t.contains("ذی الحجہ")) prefixes.add("zilhajj_")
        return prefixes.distinct()
    }

    private fun detectCoreTargetedCollections(rawText: String): List<String> {
        val t = FuzzySearchEngine.normalizeForFuzzy(rawText)
        val targets = linkedSetOf<String>()
        if (t.contains("পাঞ্জেসূরা") || t.contains("খতমে") || t.contains("কাদেরী") || t.contains("গাউছিয়া") ||
            t.contains("খাজেগান") || t.contains("ক্বসিদা") || t.contains("তাজ") || t.contains("পঞ্জসূরা") ||
            t.contains("panj") || t.contains("qadir") || t.contains("khatm") || t.contains("ghaus")
        ) {
            targets.add("panj_surah")
            targets.add("durood_fazail")
        }
        if (t.contains("মেরাজ") || t.contains("২৭") || t.contains("27") || t.contains("রজব") || t.contains("rajab")) {
            targets.add("rajab_faizan_e_rajab")
            targets.add("islami_mahino_fazail")
            targets.add("panj_surah")
            targets.add("rajab_faizan_e_meraj")
        }
        if (t.contains("শাবান") || t.contains("শবেবরাত") || t.contains("বরাত") || t.contains("১৫ শাবান") || t.contains("shaban")) {
            targets.add("faislon_wali_raat")
            targets.add("islami_mahino_fazail")
            targets.add("panj_surah")
        }
        if (t.contains("মুহাররম") || t.contains("আশুরা") || t.contains("সফর") || t.contains("রমজান") ||
            t.contains("শাওয়াল") || t.contains("যিলহজ") || t.contains("যিলকদ") || t.contains("রবিউল") ||
            t.contains("রবিউস") || t.contains("জমাদি") || t.contains("মাস") || t.contains("তারিখ") || t.contains("চাঁদ")
        ) {
            targets.add("islami_mahino_fazail")
            targets.add("panj_surah")
        }
        if (t.contains("রোজা") || t.contains("সেহরি") || t.contains("ইফতার") || t.contains("roza") || t.contains("fast")) {
            targets.add("nafil_roza")
            targets.add("panj_surah")
            targets.add("islami_mahino_fazail")
            targets.add("bahar_e_shariat_bn_vol1")
        }
        if (t.contains("নামাজ") || t.contains("সালাত") || t.contains("নফল") || t.contains("রাকাত") ||
            t.contains("তাহাজ্জুদ") || t.contains("ইশরাক") || t.contains("চাশত") || t.contains("আওয়াবীন") ||
            t.contains("হাজত") || t.contains("তাসবিহ") || t.contains("ইস্তিখারা") || t.contains("জানাজা") ||
            t.contains("কাজা") || t.contains("কসর") || t.contains("ঈদ") || t.contains("বিতির") || t.contains("সিজদা")
        ) {
            targets.add("namaz_ahkam")
            targets.add("panj_surah")
            targets.add("bahar_e_shariat_bn_vol1")
        }
        if (t.contains("রোগ") || t.contains("ব্যথা") || t.contains("জ্বর") || t.contains("কাশি") ||
            t.contains("সর্দি") || t.contains("মাথা") || t.contains("পেট") || t.contains("চুল") ||
            t.contains("কিডনী") || t.contains("দাঁত") || t.contains("চোখ") || t.contains("কান") ||
            t.contains("ঘরোয়া") || t.contains("চিকিৎসা") || t.contains("শিফা") || t.contains("অসুস্থ") ||
            t.contains("বদনজর") || t.contains("জাদু") || t.contains("জিন") || t.contains("তাবীয") ||
            t.contains("নকশ") || t.contains("fever") || t.contains("pain") || t.contains("disease")
        ) {
            targets.add("rog_chikitsa")
            targets.add("osustho_abid")
            targets.add("gharelu_ilaj")
            targets.add("asma_wazaif")
            targets.add("panj_surah")
        }
        return targets.toList()
    }

    suspend fun searchItemsForAi(
        rawQuery: String,
        extraTerms: List<String> = emptyList(),
        limit: Int = 18
    ): List<RuhaniIlajItem> = withContext(Dispatchers.IO) {
        val candidatePool = LinkedHashMap<String, RuhaniIlajItem>()
        val combinedText = buildString {
            append(rawQuery)
            if (extraTerms.isNotEmpty()) {
                append(' ')
                append(extraTerms.joinToString(" "))
            }
        }
        val monthPrefixes = detectHijriMonthPrefixes(combinedText)
        val targetedCollections = detectCoreTargetedCollections(combinedText)
        val queryTokenVariants = (tokenizeSearch(rawQuery) + extraTerms.flatMap { tokenizeSearch(it) })
            .flatMap { expandBanglaQueryVariants(it) }
            .distinct()
            .take(18)

        // 1. Highest priority: exact/variant SQLite searches INSIDE targeted core books (Panj Surah, Namaz Ahkam, Nafil Roza, Rog Chikitsa, Faizan-e-Rajab, etc.)
        val initialHits = coroutineScope {
            val rawDeferred = async { searchItems(rawQuery, limit = 60) }
            val targetedDeferred = async {
                if (targetedCollections.isNotEmpty() && queryTokenVariants.isNotEmpty()) {
                    val out = LinkedHashMap<String, RuhaniIlajItem>()
                    for (tok in queryTokenVariants.take(10)) {
                        if (out.size >= 80) break
                        runCatching { dao.searchLikeInCollections(targetedCollections, tok, 20) }
                            .getOrDefault(emptyList())
                            .forEach { out.putIfAbsent(it.id, it.toDomain()) }
                    }
                    // Also include small high-value collections like rajab_faizan_e_rajab & nafil_roza in full
                    for (smallCol in listOf("rajab_faizan_e_rajab", "nafil_roza")) {
                        if (smallCol in targetedCollections) {
                            runCatching { dao.getItemsByCollection(smallCol) }
                                .getOrDefault(emptyList())
                                .forEach { out.putIfAbsent(it.id, it.toDomain()) }
                        }
                    }
                    out.values.toList()
                } else {
                    emptyList()
                }
            }
            targetedDeferred.await() + rawDeferred.await()
        }
        initialHits.forEach { candidatePool.putIfAbsent(it.id, it) }

        // 2. Broad variant + synonym expansion searches across the entire 352-book library
        val distinctExtraTerms = (extraTerms + queryTokenVariants)
            .filter { it.length >= 2 }
            .distinct()
            .take(20)
        for (termBatch in distinctExtraTerms.chunked(4)) {
            if (candidatePool.size >= 200) break
            val batchHits = coroutineScope {
                termBatch.map { term -> async { searchItems(term, limit = 28) } }.awaitAll()
            }
            batchHits.forEach { hits ->
                hits.forEach { candidatePool.putIfAbsent(it.id, it) }
            }
        }

        // 3. Month-prefix supplement LAST so serial=1..N unrelated chapters never crowd out direct keyword hits
        if (monthPrefixes.isNotEmpty() && candidatePool.size < 220) {
            val p1 = monthPrefixes[0]
            val p2 = monthPrefixes.getOrNull(1) ?: p1
            val p3 = monthPrefixes.getOrNull(2) ?: p1
            runCatching { dao.getItemsForPrefixes(p1, p2, p3, 30) }
                .getOrDefault(emptyList())
                .forEach { entity ->
                    if (candidatePool.size < 220) {
                        candidatePool.putIfAbsent(entity.id, entity.toDomain())
                    }
                }
        }

        if (candidatePool.size < limit) {
            dao.getFallbackSampleItems().forEach { candidatePool.putIfAbsent(it.id, it.toDomain()) }
        }
        candidatePool.values.take(220)
    }

    suspend fun searchItemsInCollections(
        collectionIds: Set<String>,
        rawQuery: String,
        extraTerms: List<String> = emptyList(),
        limit: Int = 90
    ): List<RuhaniIlajItem> = withContext(Dispatchers.IO) {
        if (collectionIds.isEmpty()) return@withContext searchItemsForAi(rawQuery, extraTerms, limit)
        val idList = collectionIds.toList()
        val pool = LinkedHashMap<String, RuhaniIlajItem>()

        val queryTokens = (tokenizeSearch(rawQuery) + extraTerms.flatMap { tokenizeSearch(it) })
            .flatMap { expandBanglaQueryVariants(it) }
            .distinct()
            .sortedByDescending { it.length }
            .take(16)

        // Direct SQLite search strictly within the requested books/month across all spelling/suffix variants
        for (token in queryTokens) {
            if (pool.size >= limit) break
            idList.chunked(200).forEach { chunk ->
                if (pool.size >= limit) return@forEach
                runCatching { dao.searchLikeInCollections(chunk, token, 24) }
                    .getOrDefault(emptyList())
                    .forEach { entity -> pool.putIfAbsent(entity.id, entity.toDomain()) }
            }
        }

        // Round-robin sample across ALL books in the month/scope so every book is represented
        if (pool.size < 28) {
            val perBookLimit = if (idList.size <= 4) 10 else if (idList.size <= 16) 5 else 3
            for (colId in idList.take(24)) {
                if (pool.size >= limit) break
                runCatching { dao.getItemsByCollection(colId) }
                    .getOrDefault(emptyList())
                    .take(perBookLimit)
                    .forEach { entity -> pool.putIfAbsent(entity.id, entity.toDomain()) }
            }
        }

        if (pool.isEmpty()) {
            idList.chunked(200).forEach { chunk ->
                runCatching { dao.getItemsForCollections(chunk, limit) }
                    .getOrDefault(emptyList())
                    .forEach { entity -> pool.putIfAbsent(entity.id, entity.toDomain()) }
            }
        }

        pool.values.take(limit)
    }

    private fun expandBanglaQueryVariants(rawToken: String): List<String> {
        val base = rawToken.trim()
        if (base.length < 2) return emptyList()
        val out = linkedSetOf<String>()
        val stemmed = FuzzySearchEngine.stripBanglaSuffix(base)
        for (cand in listOf(base, normalizeBanglaQuery(base), toBanglaDecomposedVariants(base), stemmed, normalizeBanglaQuery(stemmed))) {
            if (cand.length >= 2) out.add(cand)
        }
        val low = normalizeBanglaQuery(stemmed).lowercase()
        val variantGroups = listOf(
            listOf("মেরাজ", "মিরাজ", "মি’রাজ", "মি'রাজ"),
            listOf("কাদেরীয়া", "কাদেরিয়া", "কাদেরিয়া", "কাদেরী", "কাদেরি", "কাদরী"),
            listOf("গাউছিয়া", "গাউছিয়া", "গাউসিয়া", "গাউসিয়া"),
            listOf("খতমে", "খাতমে", "খতম"),
            listOf("পাঞ্জেসূরা", "পাঞ্জা সূরা", "পঞ্জসূরা", "পাঞ্জেসুরা"),
            listOf("ক্বসিদা", "কসীদা", "কাসিদা", "কসিদা"),
            listOf("রোযা", "রোজা"),
            listOf("নামায", "নামাজ", "সালাত"),
            listOf("দোয়া", "দোয়া", "দুআ"),
            listOf("ওযীফা", "ওজিফা", "অজিফা", "ওযিফা"),
            listOf("দরূদ", "দরুদ"),
            listOf("ফযীলত", "ফজিলত", "ফযিলত"),
            listOf("তাবীয", "তাবিজ", "তাবীজ", "তাবিয"),
            listOf("নকশ", "নকশা"),
            listOf("মুহাররম", "মহররম", "মহরম"),
            listOf("রমযান", "রমজান"),
            listOf("যিলহজ", "জিলহজ", "যিলহজ্জ"),
            listOf("যিলকদ", "জিলকদ"),
            listOf("হাজত", "হাজাত"),
            listOf("তাহাজ্জুদ", "তাহাজ্জুত"),
            listOf("ইস্তিখারা", "ইস্তেখারা"),
            listOf("ইছালে", "ঈসালে", "ইসালে"),
            listOf("রাকাত", "রাকাআত", "রাকআত"),
            listOf("বদনযর", "বদনজর"),
            listOf("যাদু", "জাদু"),
            listOf("হেফাযত", "হেফাজত", "হিফাযত", "হিফাজত"),
            listOf("অযু", "ওজু", "ওযু", "অজু"),
            listOf("জানাযা", "জানাজা"),
            listOf("কাযা", "কাজা")
        )
        for (group in variantGroups) {
            if (group.any { low.contains(it) || it.contains(low) && low.length >= 3 }) {
                out.addAll(group)
            }
        }
        return out.toList()
    }

    private fun normalizeBanglaQuery(raw: String): String =
        com.example.data.model.RuhaniIlajItem.normalizeBanglaText(raw)

    private fun toBanglaDecomposedVariants(raw: String): String = raw
        .replace("য়", "য়")
        .replace("ড়", "ড়")
        .replace("ঢ়", "ঢ়")

    private fun tokenizeSearch(raw: String): List<String> {
        val allTokens = normalizeBanglaQuery(raw)
            .replace(Regex("[\"'’`*():;?!।,\\[\\]{}—–-]+"), " ")
            .split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinct()
        val substantive = allTokens.filter { it.lowercase() !in SEARCH_STOP_WORDS }
        return if (substantive.isNotEmpty()) substantive else allTokens
    }

    private fun escapeFtsToken(token: String): String =
        token.replace("\"", "")

    private val SEARCH_STOP_WORDS = setOf(
        "আমার", "আমি", "আমরা", "আপনি", "আপনার", "তুমি", "তোমার", "তা", "সে", "এটা", "ওটা", "সেটা",
        "কি", "কী", "কীভাবে", "কিভাবে", "কেন", "কখন", "কোথায়", "কোথায়", "কত", "কোনো", "কোন", "কোনটি",
        "আছে", "হবে", "হয়", "হয়", "হয়ে", "হয়ে", "হচ্ছে", "হয়েছে", "হয়েছে",
        "করব", "করতে", "করে", "করা", "করার", "পড়ব", "পড়ব", "পড়তে", "পড়তে", "পড়ে", "পড়ে",
        "পড়া", "পড়া", "পড়ার", "পড়ার", "পড়ুন", "পড়ুন", "হওয়ার", "হওয়ার",
        "বলুন", "বলো", "বলেন", "দিন", "দেন", "দাও", "জানান", "জানা", "জানতে", "চাই", "পারি", "পারে",
        "আমল", "দোয়া", "দোয়া", "ওযীফা", "অজিফা", "ওজিফা", "ওযিফা", "চিকিৎসা", "রূহানী", "রুহানী", "রোগ", "সমস্যা", "বিষয়", "বিষয়",
        "খুব", "অনেক", "থেকে", "জন্য", "লাগে", "নাই", "নেই", "নাকি", "বা", "এবং", "ও", "এর", "একটা", "একটি",
        "amar", "ami", "ki", "kono", "ache", "bolun", "din", "amal", "dua", "wazifa", "kivabe",
        "the", "for", "and", "with", "have", "please", "need", "help", "can", "you", "what", "how", "is", "are"
    )

    internal data class CatalogHeader(
        val version: Int = 1,
        val updatedAt: String = "",
        val collectionCount: Int = 0,
        val itemCount: Int = 0
    )

    private fun peekCatalogHeader(inputStream: InputStream): CatalogHeader {
        var version = 1
        var updatedAt = ""
        var colCount = 0
        var sawVersion = false
        var sawCols = false
        JsonReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
            reader.beginObject()
            while (reader.hasNext()) {
                if (sawVersion && sawCols) {
                    // Stop early so we never scan/skip 60 MB of item bodies just to read the header
                    break
                }
                when (reader.nextName()) {
                    "version" -> {
                        version = reader.nextIntSafely(1)
                        sawVersion = true
                    }
                    "updatedAt" -> updatedAt = reader.nextStringSafely()
                    "collections" -> {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            reader.skipValue()
                            colCount++
                        }
                        reader.endArray()
                        sawCols = true
                    }
                    else -> reader.skipValue()
                }
            }
        }
        return CatalogHeader(version = version, updatedAt = updatedAt, collectionCount = colCount)
    }

    private fun readCollectionsOnly(inputStream: InputStream): List<RuhaniCollectionMeta> {
        val out = ArrayList<RuhaniCollectionMeta>(340)
        var colOrder = 0
        JsonReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "collections" -> {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            out.add(readCollectionEntity(reader, colOrder++).toDomain())
                        }
                        reader.endArray()
                        break
                    }
                    else -> reader.skipValue()
                }
            }
        }
        return out
    }

    private suspend fun indexStreamIntoDb(inputStream: InputStream, isFromOnline: Boolean): RuhaniMetaEntity {
        var version = 1
        var updatedAt = ""
        val collectionEntities = ArrayList<RuhaniCollectionEntity>(340)
        var totalItems = 0

        // Clear existing data in a quick standalone transaction
        db.withTransaction {
            dao.clearAll()
        }

        JsonReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
            reader.beginObject()
            val pendingChunk = ArrayList<RuhaniItemEntity>(DB_BATCH_SIZE * DB_TXN_BATCHES)
            var colOrder = 0
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "version" -> version = reader.nextIntSafely(1)
                    "updatedAt" -> updatedAt = reader.nextStringSafely()
                    "collections" -> {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            collectionEntities.add(readCollectionEntity(reader, colOrder++))
                        }
                        reader.endArray()
                        if (collectionEntities.isNotEmpty()) {
                            db.withTransaction {
                                dao.insertCollections(collectionEntities)
                            }
                            // Immediately publish ALL book covers to UI (< 50ms) while items index in background
                            _catalogFlow.value = RuhaniIlajCatalog(
                                version = version,
                                updatedAt = updatedAt,
                                collections = mergeExternalPackCollections(collectionEntities.map { it.toDomain() }),
                                items = emptyList(),
                                totalItemCount = 0,
                                isFromOnlineSync = isFromOnline,
                                isLoading = true,
                                errorMessage = null
                            )
                        }
                    }
                    "items" -> {
                        reader.beginArray()
                        var fallbackSerial = 1
                        while (reader.hasNext()) {
                            val entity = readItemEntity(reader, fallbackSerial)
                            fallbackSerial++
                            if (entity != null) {
                                pendingChunk.add(entity)
                                totalItems++
                                if (pendingChunk.size >= DB_BATCH_SIZE * DB_TXN_BATCHES) {
                                    val snapshot = pendingChunk.toList()
                                    pendingChunk.clear()
                                    db.withTransaction {
                                        snapshot.chunked(DB_BATCH_SIZE).forEach { sub ->
                                            dao.insertItems(sub)
                                        }
                                    }
                                }
                            }
                        }
                        if (pendingChunk.isNotEmpty()) {
                            val snapshot = pendingChunk.toList()
                            pendingChunk.clear()
                            db.withTransaction {
                                snapshot.chunked(DB_BATCH_SIZE).forEach { sub ->
                                    dao.insertItems(sub)
                                }
                            }
                        }
                        reader.endArray()
                    }
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
        }

        val meta = RuhaniMetaEntity(
            key = "catalog_meta",
            version = version,
            updatedAt = updatedAt,
            totalItems = totalItems,
            isFromOnlineSync = isFromOnline
        )
        db.withTransaction {
            dao.upsertMeta(meta)
        }
        return meta
    }

    private fun readCollectionEntity(reader: JsonReader, sortOrder: Int): RuhaniCollectionEntity {
        var id = ""
        var title = ""
        var subtitle = ""
        var count = 0
        var intro = ""
        var language = ""
        var author = ""
        var category = ""
        val hadithsArr = JSONArray()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = reader.nextStringSafely()
                "title" -> title = reader.nextStringSafely()
                "subtitle" -> subtitle = reader.nextStringSafely()
                "count" -> count = reader.nextIntSafely(0)
                "intro" -> intro = reader.nextStringSafely()
                "language" -> language = reader.nextStringSafely()
                "author" -> author = reader.nextStringSafely()
                "category" -> category = reader.nextStringSafely()
                "hadiths" -> {
                    if (reader.peek() == JsonToken.BEGIN_ARRAY) {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            val h = reader.nextStringSafely().trim()
                            if (h.isNotBlank()) hadithsArr.put(h)
                        }
                        reader.endArray()
                    } else {
                        reader.skipValue()
                    }
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return RuhaniCollectionEntity(
            id = id,
            sortOrder = sortOrder,
            title = title,
            subtitle = subtitle,
            count = count,
            intro = intro,
            hadithsJson = if (hadithsArr.length() > 0) hadithsArr.toString() else "",
            language = language,
            author = author,
            category = category
        )
    }

    private fun readItemEntity(reader: JsonReader, fallbackSerial: Int): RuhaniItemEntity? {
        var id = ""
        var collectionId = "asma_wazaif"
        var serial = fallbackSerial
        var title = ""
        var arabic = ""
        var body = ""
        var source = ""
        var categoryKey = "heart"
        var countTarget = 1
        val targetsArr = JSONArray()
        val keywordsList = mutableListOf<String>()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = reader.nextStringSafely()
                "collectionId" -> collectionId = reader.nextStringSafely().ifBlank { "asma_wazaif" }
                "serial" -> serial = reader.nextIntSafely(fallbackSerial)
                "title" -> title = reader.nextStringSafely()
                "arabic" -> arabic = reader.nextStringSafely()
                "body" -> body = reader.nextStringSafely()
                "source" -> source = reader.nextStringSafely()
                "category" -> categoryKey = reader.nextStringSafely().ifBlank { "heart" }
                "countTarget" -> countTarget = reader.nextIntSafely(1).coerceAtLeast(1)
                "suggestedTargets" -> {
                    if (reader.peek() == JsonToken.BEGIN_ARRAY) {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            if (reader.peek() == JsonToken.BEGIN_ARRAY) {
                                reader.beginArray()
                                val first = if (reader.hasNext()) reader.nextStringSafely() else ""
                                val second = if (reader.hasNext()) reader.nextStringSafely() else ""
                                while (reader.hasNext()) reader.skipValue()
                                reader.endArray()
                                if (first.isNotBlank() && second.isNotBlank()) {
                                    targetsArr.put(JSONArray().put(first).put(second))
                                }
                            } else {
                                reader.skipValue()
                            }
                        }
                        reader.endArray()
                    } else {
                        reader.skipValue()
                    }
                }
                "keywords" -> {
                    if (reader.peek() == JsonToken.BEGIN_ARRAY) {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            val kw = reader.nextStringSafely().trim()
                            if (kw.isNotBlank()) keywordsList.add(kw)
                        }
                        reader.endArray()
                    } else {
                        reader.skipValue()
                    }
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        if (id.isBlank()) return null

        return RuhaniItemEntity(
            id = id,
            collectionId = collectionId,
            serial = serial,
            title = title,
            arabic = arabic,
            body = body,
            source = source,
            categoryKey = categoryKey,
            countTarget = countTarget,
            suggestedTargetsJson = if (targetsArr.length() > 0) targetsArr.toString() else "",
            keywordsText = keywordsList.joinToString("\u001F")
        )
    }

    private fun JsonReader.nextStringSafely(): String {
        return when (peek()) {
            JsonToken.NULL -> {
                nextNull()
                ""
            }
            JsonToken.STRING -> nextString()
            JsonToken.NUMBER -> nextString()
            JsonToken.BOOLEAN -> nextBoolean().toString()
            else -> {
                skipValue()
                ""
            }
        }
    }

    private fun JsonReader.nextIntSafely(defaultValue: Int): Int {
        return when (peek()) {
            JsonToken.NULL -> {
                nextNull()
                defaultValue
            }
            JsonToken.NUMBER -> runCatching { nextInt() }.getOrElse { defaultValue }
            JsonToken.STRING -> nextString().toIntOrNull() ?: defaultValue
            else -> {
                skipValue()
                defaultValue
            }
        }
    }
}
