package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.HadithEntryEntity
import com.example.data.local.HadithLibraryDao
import com.example.util.ArabicTextValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

/**
 * On-demand HTTPS pack downloader for verified Bab-by-Bab Hadith books
 * (Sihah Sittah + Mishkatul Masabih).
 *
 * Security & Honesty Rules:
 * - Strictly HTTPS allowlist (raw.githubusercontent.com / firebasestorage.googleapis.com).
 * - Never fabricates sample hadiths if the remote manifest or pack is not yet published.
 * - Normalizes unambiguous honorifics via [ArabicTextValidator.normalizeHonorifics] before caching offline in Room.
 */
class HadithPackDownloadManager(
    private val context: Context,
    private val dao: HadithLibraryDao
) {
    companion object {
        private const val TAG = "HadithPackDownloader"
        const val DEFAULT_MANIFEST_URL =
            "https://raw.githubusercontent.com/irimranraza2006-png/IR-wazifa-library-/main/app/src/main/assets/data/hadith_packs_manifest.json"
        private val ALLOWED_HOSTS = setOf(
            "raw.githubusercontent.com",
            "firebasestorage.googleapis.com"
        )
        private const val CONNECT_TIMEOUT_MS = 12_000
        private const val READ_TIMEOUT_MS = 30_000
    }

    data class RemoteHadithPack(
        val collectionId: String,
        val version: Int,
        val titleBn: String,
        val titleUr: String,
        val downloadUrl: String,
        val entryCount: Int = 0,
        val approxSizeKb: Int = 0,
        val publisherNoteBn: String = ""
    )

    sealed class ManifestCheckResult {
        data class Available(val packs: Map<String, RemoteHadithPack>) : ManifestCheckResult()
        data class NotPublishedYet(val messageBn: String) : ManifestCheckResult()
        data class Failed(val reasonBn: String) : ManifestCheckResult()
    }

    sealed class PackDownloadResult {
        data class Success(val collectionId: String, val importedCount: Int, val version: Int) : PackDownloadResult()
        data class NotAvailable(val reasonBn: String) : PackDownloadResult()
        data class Failed(val reasonBn: String) : PackDownloadResult()
    }

    fun isSafeUrl(rawUrl: String): Boolean = runCatching {
        val parsed = URL(rawUrl.trim())
        parsed.protocol.equals("https", ignoreCase = true) &&
            parsed.host.lowercase() in ALLOWED_HOSTS
    }.getOrDefault(false)

    suspend fun fetchManifest(manifestUrl: String = DEFAULT_MANIFEST_URL): ManifestCheckResult =
        withContext(Dispatchers.IO) {
            if (!isSafeUrl(manifestUrl)) {
                return@withContext ManifestCheckResult.Failed("অনুমোদিত HTTPS সোর্স পাওয়া যায়নি।")
            }
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(manifestUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                val code = conn.responseCode
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    return@withContext ManifestCheckResult.NotPublishedYet(
                        "অনলাইন হাদিস প্যাক ম্যানিফেস্ট এখনো প্রকাশ করা হয়নি। GitHub রিপোজিটরিতে যাচাইকৃত বাবভিত্তিক JSON প্যাক আপলোড করলে এখান থেকেই ডাউনলোড করা যাবে।"
                    )
                }
                if (code !in 200..299) {
                    return@withContext ManifestCheckResult.Failed("সার্ভার ত্রুটি (HTTP $code)। পরে আবার চেষ্টা করুন।")
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = JSONObject(body)
                val arr = root.optJSONArray("packs")
                    ?: return@withContext ManifestCheckResult.NotPublishedYet("কোনো অনলাইন হাদিস প্যাক তালিকাভুক্ত নেই।")
                val map = LinkedHashMap<String, RemoteHadithPack>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val colId = o.optString("collectionId", "").trim()
                    val url = o.optString("downloadUrl", "").trim()
                    if (colId.isEmpty() || !isSafeUrl(url)) continue
                    map[colId] = RemoteHadithPack(
                        collectionId = colId,
                        version = o.optInt("version", 1),
                        titleBn = o.optString("titleBn", colId),
                        titleUr = o.optString("titleUr", colId),
                        downloadUrl = url,
                        entryCount = o.optInt("entryCount", 0),
                        approxSizeKb = o.optInt("approxSizeKb", 0),
                        publisherNoteBn = o.optString("publisherNoteBn", "")
                    )
                }
                if (map.isEmpty()) {
                    ManifestCheckResult.NotPublishedYet(
                        "কোনো যাচাইকৃত হাদিস প্যাক এখনো অনলাইনে যুক্ত হয়নি।"
                    )
                } else {
                    ManifestCheckResult.Available(map)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to fetch hadith pack manifest", e)
                ManifestCheckResult.Failed("ইন্টারনেট সংযোগ যাচাই করে পুনরায় চেষ্টা করুন।")
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun downloadAndImportPack(
        collectionMeta: HadithCollectionMeta,
        pack: RemoteHadithPack
    ): PackDownloadResult = withContext(Dispatchers.IO) {
        if (!isSafeUrl(pack.downloadUrl)) {
            return@withContext PackDownloadResult.Failed("অসুরক্ষিত বা অননুমোদিত ডাউনলোড লিংক।")
        }
        val cacheDir = File(context.cacheDir, "hadith_packs").apply { mkdirs() }
        val tmpFile = File(cacheDir, "${collectionMeta.collectionId}.download.tmp")
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(pack.downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext PackDownloadResult.NotAvailable(
                    "${collectionMeta.titleBn}-এর অনলাইন প্যাক এখনো আপলোড হয়নি।"
                )
            }
            if (code !in 200..299) {
                return@withContext PackDownloadResult.Failed("ডাউনলোড ব্যর্থ হয়েছে (HTTP $code)।")
            }
            conn.inputStream.use { input ->
                tmpFile.outputStream().use { output -> input.copyTo(output) }
            }
            val jsonText = openMaybeGzip(tmpFile).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val imported = importPackJson(collectionMeta, jsonText)
            if (imported <= 0) {
                return@withContext PackDownloadResult.Failed("ডাউনলোড করা প্যাকে কোনো বৈধ হাদিস পাওয়া যায়নি।")
            }
            PackDownloadResult.Success(
                collectionId = collectionMeta.collectionId,
                importedCount = imported,
                version = pack.version
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed downloading hadith pack ${collectionMeta.collectionId}", e)
            PackDownloadResult.Failed("ডাউনলোড বা প্রসেস করতে সমস্যা হয়েছে। পরে আবার চেষ্টা করুন।")
        } finally {
            conn?.disconnect()
            runCatching { if (tmpFile.exists()) tmpFile.delete() }
        }
    }

    internal suspend fun importPackJson(
        collectionMeta: HadithCollectionMeta,
        rawJson: String
    ): Int = withContext(Dispatchers.IO) {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("entries") ?: return@withContext 0
        val entities = ArrayList<HadithEntryEntity>(arr.length())
        val publisher = root.optString("publisher", "যাচাইকৃত অনলাইন হাদিস প্যাক")
        val edition = root.optString("edition", "অনলাইন ডাউনলোড")
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val hadithId = o.optString("hadithId", "").trim()
            if (hadithId.isEmpty()) continue
            val ar = ArabicTextValidator.normalizeHonorifics(o.optString("arabicText", ""))
            val bn = ArabicTextValidator.normalizeHonorifics(o.optString("banglaTranslation", ""))
            val ur = ArabicTextValidator.normalizeHonorifics(o.optString("urduTranslation", ""))
            if (ar.isBlank() && bn.isBlank() && ur.isBlank()) continue
            entities.add(
                HadithEntryEntity(
                    hadithId = hadithId,
                    collectionId = collectionMeta.collectionId,
                    collectionNameBn = collectionMeta.titleBn,
                    compiler = collectionMeta.compilerBn,
                    publisher = publisher,
                    edition = edition,
                    arabicText = ar,
                    banglaTranslation = bn,
                    urduTranslation = ur,
                    narrator = o.optString("narrator", ""),
                    chapterId = o.optString("chapterId", collectionMeta.chapters.firstOrNull()?.chapterId.orEmpty()),
                    babId = o.optString("babId", collectionMeta.chapters.firstOrNull()?.babs?.firstOrNull()?.babId.orEmpty()),
                    hadithNumber = o.optString("hadithNumber", "${i + 1}"),
                    reference = o.optString("sourceNote", o.optString("reference", "")),
                    grading = o.optString("grading", ""),
                    verifiedLicense = true
                )
            )
        }
        if (entities.isEmpty()) return@withContext 0
        dao.deleteEntriesForCollection(collectionMeta.collectionId)
        entities.chunked(200).forEach { batch -> dao.upsertEntries(batch) }
        entities.size
    }

    private fun openMaybeGzip(file: File): java.io.InputStream {
        val buffered = BufferedInputStream(file.inputStream(), 32 * 1024)
        buffered.mark(4)
        val b1 = buffered.read()
        val b2 = buffered.read()
        buffered.reset()
        return if (b1 == 0x1f && b2 == 0x8b) {
            BufferedInputStream(GZIPInputStream(buffered, 32 * 1024), 32 * 1024)
        } else {
            buffered
        }
    }
}
