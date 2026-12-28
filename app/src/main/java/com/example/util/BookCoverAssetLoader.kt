package com.example.util

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object BookCoverAssetLoader {
    private const val TAG = "BookCoverAssetLoader"
    private const val COVER_DIR = "covers"
    private const val MAP_ASSET = "covers/cover_map.json"

    private val LANG_SUFFIX_REGEX = Regex("_(bn|ur|en)(_vol(\\d+))?$", RegexOption.IGNORE_CASE)

    @Volatile
    private var coverMap: Map<String, String>? = null
    private val mapLock = Any()

    // Bounded bitmap cache (~64 small ~12KB thumbnails -> < 8 MB heap even at full capacity)
    private val bitmapCache = LruCache<String, ImageBitmap>(64)

    private fun canonicalBaseKey(collectionId: String): String {
        val trimmed = collectionId.trim().lowercase()
        val m = LANG_SUFFIX_REGEX.find(trimmed) ?: return trimmed
        val volNum = m.groupValues.getOrNull(3).orEmpty()
        return if (volNum.isNotEmpty()) {
            trimmed.substring(0, m.range.first) + "_vol$volNum"
        } else {
            trimmed.substring(0, m.range.first)
        }
    }

    private fun ensureMapLoaded(context: Context): Map<String, String> {
        coverMap?.let { return it }
        return synchronized(mapLock) {
            coverMap?.let { return@synchronized it }
            val loaded = runCatching {
                context.applicationContext.assets.open(MAP_ASSET).bufferedReader().use { reader ->
                    val obj = JSONObject(reader.readText())
                    buildMap(obj.length()) {
                        val keys = obj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = obj.optString(k)
                            if (k.isNotBlank() && v.isNotBlank()) put(k, v)
                        }
                    }
                }
            }.onFailure { err ->
                Log.w(TAG, "Unable to read $MAP_ASSET", err)
            }.getOrDefault(emptyMap())
            coverMap = loaded
            loaded
        }
    }

    private fun resolveAssetFileName(context: Context, collectionId: String): String? {
        val map = ensureMapLoaded(context)
        if (map.isEmpty()) return null
        val exact = map[collectionId] ?: map[collectionId.lowercase()]
        if (exact != null) return exact
        return map[canonicalBaseKey(collectionId)]
    }

    fun getCachedBitmap(collectionId: String): ImageBitmap? {
        val map = coverMap ?: return null
        val fileName = map[collectionId] ?: map[collectionId.lowercase()] ?: map[canonicalBaseKey(collectionId)] ?: return null
        return bitmapCache.get(fileName)
    }

    suspend fun loadCoverBitmap(context: Context, collectionId: String): ImageBitmap? {
        if (collectionId.isBlank()) return null
        getCachedBitmap(collectionId)?.let { return it }
        return withContext(Dispatchers.IO) {
            val fileName = resolveAssetFileName(context, collectionId) ?: return@withContext null
            bitmapCache.get(fileName)?.let { return@withContext it }
            runCatching {
                context.applicationContext.assets.open("$COVER_DIR/$fileName").use { stream ->
                    val decoded = BitmapFactory.decodeStream(stream) ?: return@use null
                    val img = decoded.asImageBitmap()
                    bitmapCache.put(fileName, img)
                    img
                }
            }.onFailure { err ->
                Log.w(TAG, "Failed decoding cover $fileName", err)
            }.getOrNull()
        }
    }
}

@Composable
fun rememberBookCoverBitmap(collectionId: String): ImageBitmap? {
    val context = LocalContext.current
    val cover by produceState<ImageBitmap?>(
        initialValue = BookCoverAssetLoader.getCachedBitmap(collectionId),
        key1 = collectionId
    ) {
        if (value == null) {
            value = BookCoverAssetLoader.loadCoverBitmap(context, collectionId)
        }
    }
    return cover
}
