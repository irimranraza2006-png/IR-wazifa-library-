package com.example.data.repository

import android.content.Context
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.RuhaniTargetRef
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class RuhaniIlajRepository(private val context: Context) {

    companion object {
        private const val ASSET_PATH = "data/ruhani_ilaj.json"
        private const val SYNCED_FILE_NAME = "ruhani_ilaj_synced.json"
        private const val REMOTE_RAW_URL =
            "https://raw.githubusercontent.com/irimranraza2006-png/IR-wazifa-library-/main/app/src/main/assets/data/ruhani_ilaj.json"
    }

    private val syncedFile = File(context.filesDir, SYNCED_FILE_NAME)
    private val _catalogFlow = MutableStateFlow(RuhaniIlajCatalog())
    val catalogFlow: StateFlow<RuhaniIlajCatalog> = _catalogFlow.asStateFlow()

    suspend fun loadCatalog() = withContext(Dispatchers.IO) {
        if (_catalogFlow.value.items.isNotEmpty()) return@withContext
        val bundled = runCatching {
            val raw = context.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseCatalog(JSONObject(raw), isFromOnline = false)
        }.getOrDefault(RuhaniIlajCatalog())

        val synced = if (syncedFile.exists()) {
            runCatching {
                val raw = syncedFile.readText(Charsets.UTF_8)
                parseCatalog(JSONObject(raw), isFromOnline = true)
            }.getOrNull()
        } else {
            null
        }

        // Prefer synced file only when it has a newer version or more items than the bundled APK asset
        val chosen = if (
            synced != null &&
            synced.items.isNotEmpty() &&
            (synced.version > bundled.version ||
                (synced.version == bundled.version && synced.items.size > bundled.items.size))
        ) {
            synced
        } else {
            bundled
        }
        _catalogFlow.value = chosen
    }

    suspend fun syncFromOnline(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val currentCatalog = _catalogFlow.value
            val currentCount = currentCatalog.items.size
            val conn = (URL(REMOTE_RAW_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "IR-Wazifa-Library-Android")
            }
            try {
                if (conn.responseCode !in 200..299) {
                    error("HTTP ${conn.responseCode}")
                }
                val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val parsed = parseCatalog(JSONObject(raw), isFromOnline = true)
                if (parsed.items.isEmpty()) error("Empty remote catalog")
                val isRemoteNewerOrLarger =
                    parsed.version > currentCatalog.version ||
                    (parsed.version == currentCatalog.version && parsed.items.size > currentCount)
                if (!isRemoteNewerOrLarger) {
                    return@runCatching 0
                }
                syncedFile.writeText(raw, Charsets.UTF_8)
                _catalogFlow.value = parsed
                (parsed.items.size - currentCount).coerceAtLeast(0)
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun parseCatalog(root: JSONObject, isFromOnline: Boolean): RuhaniIlajCatalog {
        val collectionsArr = root.optJSONArray("collections")
        val collections = buildList {
            if (collectionsArr != null) {
                for (i in 0 until collectionsArr.length()) {
                    val c = collectionsArr.getJSONObject(i)
                    val hadithsArr = c.optJSONArray("hadiths")
                    val hadiths = buildList {
                        if (hadithsArr != null) {
                            for (j in 0 until hadithsArr.length()) {
                                val h = hadithsArr.optString(j, "").trim()
                                if (h.isNotBlank()) add(h)
                            }
                        }
                    }
                    add(
                        RuhaniCollectionMeta(
                            id = c.optString("id", ""),
                            title = c.optString("title", ""),
                            subtitle = c.optString("subtitle", ""),
                            count = c.optInt("count", 0),
                            intro = c.optString("intro", ""),
                            hadiths = hadiths
                        )
                    )
                }
            }
        }

        val itemsArr = root.optJSONArray("items")
        val items = buildList {
            if (itemsArr != null) {
                for (i in 0 until itemsArr.length()) {
                    val o = itemsArr.getJSONObject(i)
                    val targetsArr = o.optJSONArray("suggestedTargets")
                    val targets = buildList {
                        if (targetsArr != null) {
                            for (j in 0 until targetsArr.length()) {
                                val pair = targetsArr.optJSONArray(j)
                                if (pair != null && pair.length() >= 2) {
                                    add(RuhaniTargetRef(pair.getString(0), pair.getString(1)))
                                }
                            }
                        }
                    }
                    val kwArr = o.optJSONArray("keywords")
                    val kws = buildList {
                        if (kwArr != null) {
                            for (j in 0 until kwArr.length()) {
                                val kw = kwArr.optString(j, "").trim()
                                if (kw.isNotBlank()) add(kw)
                            }
                        }
                    }
                    add(
                        RuhaniIlajItem(
                            id = o.getString("id"),
                            collectionId = o.optString("collectionId", "asma_wazaif"),
                            serial = o.optInt("serial", i + 1),
                            title = o.optString("title", ""),
                            arabic = o.optString("arabic", ""),
                            body = o.optString("body", ""),
                            source = o.optString("source", ""),
                            category = RuhaniCategory.fromKey(o.optString("category", "heart")),
                            countTarget = o.optInt("countTarget", 1).coerceAtLeast(1),
                            suggestedTargets = targets,
                            keywords = kws
                        )
                    )
                }
            }
        }

        return RuhaniIlajCatalog(
            version = root.optInt("version", 1),
            updatedAt = root.optString("updatedAt", ""),
            collections = collections,
            items = items,
            isFromOnlineSync = isFromOnline
        )
    }
}
