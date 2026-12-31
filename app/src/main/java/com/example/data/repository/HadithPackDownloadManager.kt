package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.HadithEntryEntity
import com.example.data.local.HadithLibraryDao
import com.example.data.model.AppLanguage
import com.example.util.ArabicTextValidator
import com.example.util.CompressedStreamHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

/**
 * On-demand HTTPS pack downloader for Bab-by-Bab Hadith books (Sihah Sittah + Mishkat).
 *
 * Supports TWO real formats cleanly:
 * 1. Custom app JSON packs (`entries[]`) hosted on `raw.githubusercontent.com` / `firebasestorage.googleapis.com`.
 * 2. Open-source multi-language CDN packs from `cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/`
 *    providing canonical Arabic matn + Bangla (`ben`), Urdu (`urd`), and English (`eng`) translations
 *    (with English safely stored in the unused `sharh` column — ZERO Room schema migration!).
 *
 * Security & Honesty Rules:
 * - Strictly HTTPS allowlist (`raw.githubusercontent.com`, `firebasestorage.googleapis.com`, `cdn.jsdelivr.net`).
 * - Never fabricates sample hadiths.
 * - Clearly labels open-source translations as `fawazahmed0/hadith-api (ওপেন-সোর্স CDN — মাকতাবাতুল মদীনার অফিশিয়াল সংস্করণ নয়)`.
 */
class HadithPackDownloadManager(
    private val context: Context,
    private val dao: HadithLibraryDao
) {
    companion object {
        private const val TAG = "HadithPackDownloader"
        const val CDN_BASE = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions"
        const val OPEN_SOURCE_PUBLISHER_BN =
            "fawazahmed0/hadith-api (ওপেন-সোর্স CDN — মাকতাবাতুল মদীনার অফিশিয়াল সংস্করণ নয়)"
        const val DEFAULT_MANIFEST_URL =
            "https://raw.githubusercontent.com/irimranraza2006-png/IR-wazifa-library-/main/app/src/main/assets/data/hadith_packs_manifest.json"
        private val ALLOWED_HOSTS = setOf(
            "raw.githubusercontent.com",
            "firebasestorage.googleapis.com",
            "cdn.jsdelivr.net",
            "fastly.jsdelivr.net",
            "gcore.jsdelivr.net"
        )
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 60_000

        /**
         * Built-in real Sihah Sittah catalog served from jsDelivr CDN (Arabic + Bangla + Urdu + English).
         * Used directly when offline-bundled `hadith_packs_manifest.json` is loaded or remote manifest is 404.
         */
        val BUILT_IN_CDN_PACKS: Map<String, RemoteHadithPack> = linkedMapOf(
            "sahih_bukhari" to cdnPack("sahih_bukhari", "bukhari", "সহীহ বুখারী", "صحیح بخاری", 7563, 9500),
            "sahih_muslim" to cdnPack("sahih_muslim", "muslim", "সহীহ মুসলিম", "صحیح مسلم", 7563, 9200),
            "sunan_abu_dawud" to cdnPack("sunan_abu_dawud", "abudawud", "সুনানে আবু দাউদ", "سنن ابو داؤد", 5274, 6200),
            "jami_tirmidhi" to cdnPack("jami_tirmidhi", "tirmidhi", "জামে তিরমিযী", "جامع ترمذی", 3956, 5100),
            "sunan_nasai" to cdnPack("sunan_nasai", "nasai", "সুনানে নাসাঈ", "سنن نسائی", 5758, 6300),
            "sunan_ibn_majah" to cdnPack("sunan_ibn_majah", "ibnmajah", "সুনানে ইবনে মাজাহ", "سنن ابن ماجہ", 4341, 4900),
            "mishkat" to RemoteHadithPack(
                collectionId = "mishkat",
                version = 1,
                titleBn = "মিশকাতুল মাসাবীহ",
                titleUr = "مشکوٰۃ المصابیح",
                downloadUrl = "https://raw.githubusercontent.com/AhmedBaset/hadith-json/main/db/by_book/other_books/mishkat_almasabih.json",
                bookFormat = "ahmedbaset",
                entryCount = 4428,
                approxSizeKb = 4100,
                publisherNoteBn = "মূল আরবি + ইংরেজি অনুবাদ (ওপেন-সোর্স AhmedBaset/hadith-json)"
            )
        )

        private fun cdnPack(
            collectionId: String,
            slug: String,
            titleBn: String,
            titleUr: String,
            count: Int,
            sizeKb: Int
        ) = RemoteHadithPack(
            collectionId = collectionId,
            version = 1,
            titleBn = titleBn,
            titleUr = titleUr,
            downloadUrl = "$CDN_BASE/ara-$slug.min.json",
            banglaUrl = "$CDN_BASE/ben-$slug.min.json",
            urduUrl = "$CDN_BASE/urd-$slug.min.json",
            englishUrl = "$CDN_BASE/eng-$slug.min.json",
            apiSlug = slug,
            entryCount = count,
            approxSizeKb = sizeKb,
            publisherNoteBn = "মূল আরবি + বাংলা, উর্দু ও ইংরেজি অনুবাদ (ওপেন-সোর্স CDN)"
        )
    }

    data class RemoteHadithPack(
        val collectionId: String,
        val version: Int,
        val titleBn: String,
        val titleUr: String,
        val downloadUrl: String,
        val banglaUrl: String = "",
        val urduUrl: String = "",
        val englishUrl: String = "",
        val apiSlug: String = "",
        val bookFormat: String = "",
        val entryCount: Int = 0,
        val approxSizeKb: Int = 0,
        val publisherNoteBn: String = ""
    ) {
        val isMultiLangCdnPack: Boolean
            get() = apiSlug.isNotBlank() ||
                banglaUrl.isNotBlank() ||
                urduUrl.isNotBlank() ||
                englishUrl.isNotBlank()

        val isAhmedBasetFormat: Boolean
            get() = bookFormat.equals("ahmedbaset", ignoreCase = true) ||
                downloadUrl.contains("AhmedBaset/hadith-json", ignoreCase = true)
    }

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

    data class HadithDownloadProgress(
        val collectionId: String,
        val downloadedPercent: Int,
        val remainingPercent: Int,
        val stageBn: String
    )

    data class HadithTranslationStatus(
        val totalCount: Int = 0,
        val bnCount: Int = 0,
        val urCount: Int = 0,
        val enCount: Int = 0
    ) {
        val hasBn: Boolean get() = bnCount > 0
        val hasUr: Boolean get() = urCount > 0
        val hasEn: Boolean get() = enCount > 0
    }

    fun hasBundledArabicCore(collectionId: String): Boolean = runCatching {
        context.assets.open("data/hadith_core/$collectionId.json.xz").use { true }
    }.getOrDefault(false)

    suspend fun getTranslationStatus(collectionId: String): HadithTranslationStatus =
        withContext(Dispatchers.IO) {
            val total = dao.countEntriesForCollection(collectionId)
            if (total == 0) return@withContext HadithTranslationStatus()
            HadithTranslationStatus(
                totalCount = total,
                bnCount = dao.countBanglaTranslations(collectionId),
                urCount = dao.countUrduTranslations(collectionId),
                enCount = dao.countEnglishTranslations(collectionId)
            )
        }

    /**
     * Imports the bundled canonical Arabic matn from `assets/data/hadith_core/<id>.json.xz`
     * offline with zero network calls.
     */
    suspend fun importBundledArabicCore(collectionMeta: HadithCollectionMeta): Int =
        withContext(Dispatchers.IO) {
            val raw = CompressedStreamHelper.openAssetText(
                context,
                "data/hadith_core/${collectionMeta.collectionId}.json"
            ) ?: return@withContext 0
            val root = runCatching { JSONObject(raw) }.getOrNull() ?: return@withContext 0
            val secObj = root.optJSONObject("sections")
            val secNames = HashMap<String, String>()
            if (secObj != null) {
                val keys = secObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    secNames[k] = secObj.optString(k, "").trim()
                }
            }
            val secRanges = parseSectionRanges(
                JSONObject().apply {
                    root.optJSONObject("details")?.let { put("section_details", it) }
                }
            )
            val arr = root.optJSONArray("h") ?: return@withContext 0
            val entities = ArrayList<HadithEntryEntity>(arr.length())
            val seenIds = HashSet<String>(arr.length())
            for (i in 0 until arr.length()) {
                val row = arr.optJSONArray(i) ?: continue
                if (row.length() < 3) continue
                val numKey = normalizeHadithNumber(row.optString(0, ""))
                val rawAr = row.optString(1, "").trim()
                if (numKey.isEmpty() || rawAr.isEmpty()) continue
                val hadithId = "${collectionMeta.collectionId}_$numKey"
                if (!seenIds.add(hadithId)) continue
                val refBook = row.optString(2, "").trim()
                val grade = if (row.length() > 3) row.optString(3, "").trim() else ""
                val gradeSrc = if (row.length() > 4) row.optString(4, "").trim() else ""
                val numericVal = numKey.toDoubleOrNull() ?: 1.0
                val sectionNum = secRanges.firstOrNull { numericVal >= it.first && numericVal <= it.last }?.sectionId
                    ?: refBook.ifBlank { "0" }
                val rawSecTitle = secNames[sectionNum].orEmpty()
                val sectionTitle = localizeSectionTitle(
                    sectionNum = sectionNum,
                    rawEn = rawSecTitle
                )
                entities.add(
                    HadithEntryEntity(
                        hadithId = hadithId,
                        collectionId = collectionMeta.collectionId,
                        collectionNameBn = collectionMeta.titleBn,
                        compiler = collectionMeta.compilerBn,
                        publisher = OPEN_SOURCE_PUBLISHER_BN,
                        edition = "মূল আরবি (অফলাইন)",
                        arabicText = ArabicTextValidator.normalizeHonorifics(rawAr),
                        banglaTranslation = "",
                        urduTranslation = "",
                        narrator = "",
                        chapterId = "${collectionMeta.collectionId}_sec_$sectionNum",
                        babId = "sec_$sectionNum",
                        hadithNumber = padHadithNumber(numKey),
                        volume = sectionTitle,
                        page = "",
                        grading = grade,
                        gradingSource = gradeSrc,
                        sharh = "",
                        reference = "${collectionMeta.titleBn} • $sectionTitle (#$numKey)",
                        verifiedLicense = true
                    )
                )
            }
            if (entities.isEmpty()) return@withContext 0
            dao.deleteEntriesForCollection(collectionMeta.collectionId)
            entities.chunked(300).forEach { batch -> dao.upsertEntries(batch) }
            entities.size
        }

    /**
     * Downloads and merges a SINGLE language translation (BN, UR, or EN) into existing
     * offline Arabic hadiths without overwriting Arabic text or other downloaded languages.
     */
    suspend fun downloadAndApplyTranslation(
        collectionMeta: HadithCollectionMeta,
        pack: RemoteHadithPack,
        targetLang: AppLanguage,
        uiLang: AppLanguage = AppLanguage.BANGLA,
        onProgress: (HadithDownloadProgress) -> Unit = {}
    ): PackDownloadResult = withContext(Dispatchers.IO) {
        val existingCount = dao.countEntriesForCollection(collectionMeta.collectionId)
        if (existingCount == 0 && hasBundledArabicCore(collectionMeta.collectionId)) {
            importBundledArabicCore(collectionMeta)
        }
        val langUrl = when (targetLang) {
            AppLanguage.BANGLA -> pack.banglaUrl
            AppLanguage.URDU -> pack.urduUrl
            AppLanguage.ENGLISH -> pack.englishUrl.ifBlank { if (pack.isAhmedBasetFormat) pack.downloadUrl else "" }
        }
        val langShort = when (targetLang) {
            AppLanguage.BANGLA -> "বাংলা"
            AppLanguage.URDU -> "اردو"
            AppLanguage.ENGLISH -> "English"
        }
        if (langUrl.isBlank() || !isSafeUrl(langUrl)) {
            return@withContext PackDownloadResult.NotAvailable(
                tr(
                    uiLang,
                    "${collectionMeta.titleBn}-এর $langShort অনুবাদ প্যাক এখনো প্রকাশিত হয়নি।",
                    "${localizedColTitle(collectionMeta, uiLang)} کا $langShort ترجمہ ابھی دستیاب نہیں۔",
                    "$langShort translation pack for ${localizedColTitle(collectionMeta, uiLang)} is not available yet."
                )
            )
        }
        val cacheDir = File(context.cacheDir, "hadith_packs").apply { mkdirs() }
        val tmpFile = File(cacheDir, "${collectionMeta.collectionId}_${targetLang.code}.tmp")
        try {
            val stageDownloading = tr(
                uiLang,
                "$langShort অনুবাদ ডাউনলোড হচ্ছে...",
                "$langShort ترجمہ ڈاؤن لوڈ ہو رہا ہے...",
                "Downloading $langShort translation..."
            )
            onProgress(HadithDownloadProgress(collectionMeta.collectionId, 5, 95, stageDownloading))
            val approxBytes = ((pack.approxSizeKb.coerceAtLeast(2500) / 4L) * 1024L).coerceAtLeast(450_000L)
            val rawJson = downloadStringSafe(langUrl, tmpFile, approxBytes) { frac ->
                val pct = (5 + (frac * 80f)).toInt().coerceIn(5, 85)
                onProgress(HadithDownloadProgress(collectionMeta.collectionId, pct, 100 - pct, stageDownloading))
            } ?: return@withContext PackDownloadResult.Failed(
                tr(
                    uiLang,
                    "$langShort অনুবাদ ডাউনলোড করা যায়নি। ইন্টারনেট যাচাই করুন।",
                    "$langShort ترجمہ ڈاؤن لوڈ نہیں ہو سکا۔ انٹرنیٹ چیک کریں۔",
                    "Could not download $langShort translation. Check your connection."
                )
            )

            onProgress(
                HadithDownloadProgress(
                    collectionMeta.collectionId,
                    90,
                    10,
                    tr(uiLang, "অফলাইনে যুক্ত হচ্ছে...", "آف لائن محفوظ ہو رہا ہے...", "Applying offline...")
                )
            )

            val parsedMap: Map<String, String> = if (pack.isAhmedBasetFormat && targetLang == AppLanguage.ENGLISH) {
                parseAhmedBasetEnglishMap(rawJson)
            } else {
                parseTextByHadithNumber(rawJson)
            }
            if (parsedMap.isEmpty()) {
                return@withContext PackDownloadResult.Failed(
                    tr(
                        uiLang,
                        "অনুবাদ ফাইলে বৈধ তথ্য পাওয়া যায়নি।",
                        "ترجمہ فائل میں درست ڈیٹا نہیں ملا۔",
                        "No valid translations found in pack."
                    )
                )
            }

            val updates = parsedMap.entries.map { (numKey, rawText) ->
                val cleaned = if (targetLang == AppLanguage.ENGLISH) {
                    rawText.trim()
                } else {
                    ArabicTextValidator.normalizeHonorifics(rawText.trim())
                }
                "${collectionMeta.collectionId}_$numKey" to cleaned
            }.filter { it.second.isNotEmpty() }

            updates.chunked(400).forEach { chunk ->
                when (targetLang) {
                    AppLanguage.BANGLA -> dao.applyBanglaBatch(chunk)
                    AppLanguage.URDU -> dao.applyUrduBatch(chunk)
                    AppLanguage.ENGLISH -> dao.applyEnglishBatch(chunk)
                }
            }

            onProgress(
                HadithDownloadProgress(
                    collectionMeta.collectionId,
                    100,
                    0,
                    tr(uiLang, "সম্পন্ন!", "مکمل!", "Done!")
                )
            )
            PackDownloadResult.Success(collectionMeta.collectionId, updates.size, pack.version)
        } catch (e: Exception) {
            Log.e(TAG, "Failed downloading $targetLang translation for ${collectionMeta.collectionId}", e)
            PackDownloadResult.Failed(
                tr(
                    uiLang,
                    "ডাউনলোড ব্যর্থ হয়েছে। পরে আবার চেষ্টা করুন।",
                    "ڈاؤن لوڈ ناکام ہو گیا۔ بعد میں دوبارہ کوشش کریں۔",
                    "Download failed. Please try again later."
                )
            )
        } finally {
            runCatching { if (tmpFile.exists()) tmpFile.delete() }
        }
    }

    private fun parseAhmedBasetEnglishMap(rawJson: String): Map<String, String> {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("hadiths") ?: return emptyMap()
        val map = LinkedHashMap<String, String>(arr.length())
        for (i in 0 until arr.length()) {
            val h = arr.optJSONObject(i) ?: continue
            val numKey = normalizeHadithNumber((h.opt("idInBook") ?: h.opt("id"))?.toString().orEmpty())
            val engObj = h.optJSONObject("english")
            val narrator = engObj?.optString("narrator", "").orEmpty().trim()
            val text = engObj?.optString("text", "").orEmpty().trim()
            val combined = if (narrator.isNotBlank() && text.isNotBlank()) "$narrator\n$text" else text.ifBlank { narrator }
            if (numKey.isNotEmpty() && combined.isNotEmpty()) {
                map[numKey] = combined
            }
        }
        return map
    }

    fun isSafeUrl(rawUrl: String): Boolean = runCatching {
        val parsed = URL(rawUrl.trim())
        parsed.protocol.equals("https", ignoreCase = true) &&
            parsed.host.lowercase() in ALLOWED_HOSTS
    }.getOrDefault(false)

    /**
     * Loads the bundled `assets/data/hadith_packs_manifest.json` instantaneously (no network required),
     * falling back to [BUILT_IN_CDN_PACKS].
     */
    fun loadBundledManifest(): Map<String, RemoteHadithPack> {
        val parsed = runCatching {
            val raw = context.assets.open("data/hadith_packs_manifest.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            parseManifestJson(raw)
        }.getOrDefault(emptyMap())
        return if (parsed.isNotEmpty()) parsed else BUILT_IN_CDN_PACKS
    }

    private fun buildMirrorUrls(rawUrl: String): List<String> {
        val clean = rawUrl.trim()
        val mirrors = linkedSetOf(clean)
        when {
            clean.startsWith("https://cdn.jsdelivr.net/gh/", ignoreCase = true) -> {
                val tail = clean.removePrefix("https://cdn.jsdelivr.net/gh/")
                mirrors += "https://fastly.jsdelivr.net/gh/$tail"
                mirrors += "https://gcore.jsdelivr.net/gh/$tail"
                val atIdx = tail.indexOf('@')
                val slashAfterAt = if (atIdx > 0) tail.indexOf('/', atIdx + 1) else -1
                if (atIdx > 0 && slashAfterAt > atIdx) {
                    val userRepo = tail.substring(0, atIdx)
                    val branch = tail.substring(atIdx + 1, slashAfterAt)
                    val path = tail.substring(slashAfterAt + 1)
                    mirrors += "https://raw.githubusercontent.com/$userRepo/$branch/$path"
                }
            }
            clean.startsWith("https://raw.githubusercontent.com/", ignoreCase = true) -> {
                val parts = clean.removePrefix("https://raw.githubusercontent.com/").split('/', limit = 4)
                if (parts.size == 4) {
                    val (user, repo, branch, path) = parts
                    mirrors += "https://cdn.jsdelivr.net/gh/$user/$repo@$branch/$path"
                    mirrors += "https://fastly.jsdelivr.net/gh/$user/$repo@$branch/$path"
                }
            }
        }
        return mirrors.filter { isSafeUrl(it) }
    }

    suspend fun fetchManifest(manifestUrl: String = DEFAULT_MANIFEST_URL): ManifestCheckResult =
        withContext(Dispatchers.IO) {
            if (!isSafeUrl(manifestUrl)) {
                return@withContext ManifestCheckResult.Available(loadBundledManifest())
            }
            for (mirrorUrl in buildMirrorUrls(manifestUrl)) {
                var conn: HttpURLConnection? = null
                try {
                    conn = (URL(mirrorUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = CONNECT_TIMEOUT_MS
                        readTimeout = 20_000
                        requestMethod = "GET"
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "IRWazifaLibrary-Android/1.0")
                        setRequestProperty("Accept", "application/json, */*")
                    }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                        val map = parseManifestJson(body)
                        if (map.isNotEmpty()) {
                            return@withContext ManifestCheckResult.Available(map)
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Manifest mirror failed: $mirrorUrl", e)
                } finally {
                    conn?.disconnect()
                }
            }
            // Fallback gracefully to bundled manifest pointing to live CDN mirrors
            ManifestCheckResult.Available(loadBundledManifest())
        }

    internal fun parseManifestJson(body: String): Map<String, RemoteHadithPack> {
        val root = JSONObject(body)
        val arr = root.optJSONArray("packs") ?: return emptyMap()
        val map = LinkedHashMap<String, RemoteHadithPack>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val colId = o.optString("collectionId", "").trim()
            val url = o.optString("downloadUrl", "").trim()
            if (colId.isEmpty() || !isSafeUrl(url)) continue
            map[colId] = RemoteHadithPack(
                collectionId = colId,
                version = o.optInt("version", 1),
                titleBn = o.optString("titleBn", colId),
                titleUr = o.optString("titleUr", colId),
                downloadUrl = url,
                banglaUrl = o.optString("banglaUrl", "").trim().takeIf { isSafeUrl(it) }.orEmpty(),
                urduUrl = o.optString("urduUrl", "").trim().takeIf { isSafeUrl(it) }.orEmpty(),
                englishUrl = o.optString("englishUrl", "").trim().takeIf { isSafeUrl(it) }.orEmpty(),
                apiSlug = o.optString("apiSlug", "").trim(),
                bookFormat = o.optString("bookFormat", "").trim(),
                entryCount = o.optInt("entryCount", 0),
                approxSizeKb = o.optInt("approxSizeKb", 0),
                publisherNoteBn = o.optString("publisherNoteBn", "")
            )
        }
        return map
    }

    suspend fun clearCollectionData(collectionId: String) = withContext(Dispatchers.IO) {
        dao.deleteEntriesForCollection(collectionId)
    }

    private fun tr(lang: AppLanguage, bn: String, ur: String, en: String): String = when (lang) {
        AppLanguage.BANGLA -> bn
        AppLanguage.URDU -> ur
        AppLanguage.ENGLISH -> en
    }

    private fun localizedColTitle(meta: HadithCollectionMeta, lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> meta.titleUr.ifBlank { meta.titleBn }
        AppLanguage.ENGLISH -> meta.collectionId.replace('_', ' ').replaceFirstChar { it.uppercase() }
        AppLanguage.BANGLA -> meta.titleBn
    }

    suspend fun downloadAndImportPack(
        collectionMeta: HadithCollectionMeta,
        pack: RemoteHadithPack,
        lang: AppLanguage = AppLanguage.BANGLA,
        onProgress: (HadithDownloadProgress) -> Unit = {}
    ): PackDownloadResult = withContext(Dispatchers.IO) {
        if (!isSafeUrl(pack.downloadUrl)) {
            return@withContext PackDownloadResult.Failed(
                tr(
                    lang,
                    "অসুরক্ষিত বা অননুমোদিত ডাউনলোড লিংক।",
                    "غیر محفوظ یا غیر مجاز ڈاؤن لوڈ لنک۔",
                    "Unsafe or unauthorized download link."
                )
            )
        }
        if (pack.isMultiLangCdnPack) {
            return@withContext downloadAndImportMultiLangCdnPack(collectionMeta, pack, lang, onProgress)
        }
        val cacheDir = File(context.cacheDir, "hadith_packs").apply { mkdirs() }
        val tmpFile = File(cacheDir, "${collectionMeta.collectionId}.download.tmp")
        try {
            onProgress(
                HadithDownloadProgress(
                    collectionMeta.collectionId,
                    2,
                    98,
                    tr(lang, "সংযোগ স্থাপন হচ্ছে...", "رابطہ قائم ہو رہا ہے...", "Connecting...")
                )
            )
            val expectedBytes = (pack.approxSizeKb.coerceAtLeast(1500) * 1024L)
            val jsonText = downloadStringSafe(pack.downloadUrl, tmpFile, expectedBytes) { frac ->
                val pct = (frac * 88f).toInt().coerceIn(2, 88)
                onProgress(
                    HadithDownloadProgress(
                        collectionId = collectionMeta.collectionId,
                        downloadedPercent = pct,
                        remainingPercent = 100 - pct,
                        stageBn = tr(
                            lang,
                            "মূল কিতাব ডাউনলোড হচ্ছে...",
                            "اصل کتاب ڈاؤن لوڈ ہو رہی ہے...",
                            "Downloading book..."
                        )
                    )
                )
            }
                ?: return@withContext PackDownloadResult.NotAvailable(
                    tr(
                        lang,
                        "${collectionMeta.titleBn}-এর অনলাইন প্যাক এখনো পাওয়া যায়নি।",
                        "${localizedColTitle(collectionMeta, lang)} کا آن لائن پیک فی الحال دستیاب نہیں۔",
                        "Online pack for ${localizedColTitle(collectionMeta, lang)} is not available yet."
                    )
                )
            onProgress(
                HadithDownloadProgress(
                    collectionMeta.collectionId,
                    92,
                    8,
                    tr(
                        lang,
                        "অফলাইন ডাটাবেসে সংরক্ষণ হচ্ছে...",
                        "آف لائن ڈیٹا بیس میں محفوظ ہو رہا ہے...",
                        "Saving to offline database..."
                    )
                )
            )
            val imported = if (pack.isAhmedBasetFormat) {
                importAhmedBasetBook(collectionMeta, jsonText)
            } else {
                importPackJson(collectionMeta, jsonText)
            }
            if (imported <= 0) {
                return@withContext PackDownloadResult.Failed(
                    tr(
                        lang,
                        "ডাউনলোড করা প্যাকে কোনো বৈধ হাদিস পাওয়া যায়নি।",
                        "ڈاؤن لوڈ کردہ پیک میں کوئی درست حدیث نہیں ملی۔",
                        "No valid hadith found in the downloaded pack."
                    )
                )
            }
            onProgress(
                HadithDownloadProgress(
                    collectionMeta.collectionId,
                    100,
                    0,
                    tr(lang, "সম্পন্ন!", "مکمل!", "Done!")
                )
            )
            PackDownloadResult.Success(collectionMeta.collectionId, imported, pack.version)
        } catch (e: Exception) {
            Log.e(TAG, "Failed downloading hadith pack ${collectionMeta.collectionId}", e)
            PackDownloadResult.Failed(
                tr(
                    lang,
                    "ইন্টারনেট সংযোগ বা ডাউনলোড সমস্যা। পরে আবার চেষ্টা করুন।",
                    "انٹرنیٹ کنکشن یا ڈاؤن لوڈ کا مسئلہ۔ بعد میں دوبارہ کوشش کریں۔",
                    "Network or download error. Please try again later."
                )
            )
        } finally {
            runCatching { if (tmpFile.exists()) tmpFile.delete() }
        }
    }

    private suspend fun downloadAndImportMultiLangCdnPack(
        collectionMeta: HadithCollectionMeta,
        pack: RemoteHadithPack,
        lang: AppLanguage = AppLanguage.BANGLA,
        onProgress: (HadithDownloadProgress) -> Unit = {}
    ): PackDownloadResult {
        val cacheDir = File(context.cacheDir, "hadith_packs").apply { mkdirs() }
        val tmpAr = File(cacheDir, "${collectionMeta.collectionId}_ara.tmp")
        val tmpBn = File(cacheDir, "${collectionMeta.collectionId}_ben.tmp")
        val tmpUr = File(cacheDir, "${collectionMeta.collectionId}_urd.tmp")
        val tmpEn = File(cacheDir, "${collectionMeta.collectionId}_eng.tmp")
        fun emitStage(base: Int, span: Int, frac: Float, stage: String) {
            val pct = (base + (span * frac)).toInt().coerceIn(1, 99)
            onProgress(
                HadithDownloadProgress(
                    collectionId = collectionMeta.collectionId,
                    downloadedPercent = pct,
                    remainingPercent = 100 - pct,
                    stageBn = stage
                )
            )
        }
        return try {
            val approxPerEdition = ((pack.approxSizeKb.coerceAtLeast(3000) / 4L) * 1024L).coerceAtLeast(500_000L)
            val arStage = tr(lang, "আরবি মূল কিতাব ডাউনলোড হচ্ছে...", "عربی اصل کتاب ڈاؤن لوڈ ہو رہی ہے...", "Downloading Arabic text...")
            emitStage(1, 29, 0f, arStage)
            val araRaw = downloadStringSafe(pack.downloadUrl, tmpAr, approxPerEdition) { f ->
                emitStage(1, 29, f, arStage)
            }
                ?: return PackDownloadResult.Failed(
                    tr(
                        lang,
                        "আরবি মূল কিতাব ডাউনলোড করা যায়নি। ইন্টারনেট সংযোগ যাচাই করুন।",
                        "عربی اصل کتاب ڈاؤن لوڈ نہیں ہو سکی۔ انٹرنیٹ کنکشن چیک کریں۔",
                        "Could not download Arabic text. Please check your connection."
                    )
                )

            // Translation editions are best-effort so partial availability never breaks canonical Arabic
            val bnStage = tr(lang, "বাংলা অনুবাদ ডাউনলোড হচ্ছে...", "بنگلہ ترجمہ ڈاؤن لوڈ ہو رہا ہے...", "Downloading Bangla translation...")
            val bnRaw = if (pack.banglaUrl.isNotBlank()) {
                runCatching {
                    downloadStringSafe(pack.banglaUrl, tmpBn, approxPerEdition) { f ->
                        emitStage(30, 26, f, bnStage)
                    }
                }.getOrNull()
            } else null

            val urStage = tr(lang, "উর্দু অনুবাদ ডাউনলোড হচ্ছে...", "اردو ترجمہ ڈاؤن لوڈ ہو رہا ہے...", "Downloading Urdu translation...")
            val urRaw = if (pack.urduUrl.isNotBlank()) {
                runCatching {
                    downloadStringSafe(pack.urduUrl, tmpUr, approxPerEdition) { f ->
                        emitStage(56, 20, f, urStage)
                    }
                }.getOrNull()
            } else null

            val enStage = tr(lang, "ইংরেজি অনুবাদ ডাউনলোড হচ্ছে...", "انگریزی ترجمہ ڈاؤن لوڈ ہو رہا ہے...", "Downloading English translation...")
            val enRaw = if (pack.englishUrl.isNotBlank()) {
                runCatching {
                    downloadStringSafe(pack.englishUrl, tmpEn, approxPerEdition) { f ->
                        emitStage(76, 16, f, enStage)
                    }
                }.getOrNull()
            } else null

            emitStage(
                92,
                6,
                0.3f,
                tr(lang, "হাদিসগুলো সাজিয়ে সংরক্ষণ হচ্ছে...", "احادیث ترتیب دے کر محفوظ کی جا رہی ہیں...", "Organizing and saving hadiths...")
            )
            val imported = importFawazApiEditions(
                collectionMeta = collectionMeta,
                araJson = araRaw,
                benJson = bnRaw,
                urdJson = urRaw,
                engJson = enRaw
            )
            if (imported <= 0) {
                PackDownloadResult.Failed(
                    tr(
                        lang,
                        "প্যাক থেকে কোনো বৈধ হাদিস পার্স করা যায়নি।",
                        "پیک سے کوئی درست حدیث حاصل نہیں ہو سکی۔",
                        "No valid hadith could be parsed from the pack."
                    )
                )
            } else {
                onProgress(
                    HadithDownloadProgress(
                        collectionMeta.collectionId,
                        100,
                        0,
                        tr(lang, "সম্পন্ন!", "مکمل!", "Done!")
                    )
                )
                PackDownloadResult.Success(collectionMeta.collectionId, imported, pack.version)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed downloading multi-lang CDN pack ${collectionMeta.collectionId}", e)
            PackDownloadResult.Failed(
                tr(
                    lang,
                    "ডাউনলোড ব্যর্থ হয়েছে। ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।",
                    "ڈاؤن لوڈ ناکام ہو گیا۔ انٹرنیٹ کنکشن چیک کر کے دوبارہ کوشش کریں۔",
                    "Download failed. Please check your connection and try again."
                )
            )
        } finally {
            listOf(tmpAr, tmpBn, tmpUr, tmpEn).forEach { f -> runCatching { if (f.exists()) f.delete() } }
        }
    }

    /**
     * Merges canonical Arabic edition with optional Bangla, Urdu, and English editions
     * from `fawazahmed0/hadith-api` JSON schema (`metadata.sections`, `metadata.section_details`, `hadiths[]`).
     * Takes the union of all `hadithnumber` keys across editions so entries missing/blank in one edition
     * (such as Sahih Muslim Muqaddamah #1-#55) still appear cleanly with available Arabic/translations.
     */
    internal suspend fun importFawazApiEditions(
        collectionMeta: HadithCollectionMeta,
        araJson: String,
        benJson: String?,
        urdJson: String?,
        engJson: String?
    ): Int = withContext(Dispatchers.IO) {
        val araRoot = JSONObject(araJson)
        val araHadiths = araRoot.optJSONArray("hadiths")

        val metaObj = araRoot.optJSONObject("metadata")
        val secNames = parseSectionMap(metaObj)
        val bnMeta = benJson?.let { runCatching { JSONObject(it).optJSONObject("metadata") }.getOrNull() }
        val urMeta = urdJson?.let { runCatching { JSONObject(it).optJSONObject("metadata") }.getOrNull() }
        val enMeta = engJson?.let { runCatching { JSONObject(it).optJSONObject("metadata") }.getOrNull() }

        val bnSecNames = parseSectionMap(bnMeta)
        val urSecNames = parseSectionMap(urMeta)
        val enSecNames = parseSectionMap(enMeta)

        val secRanges = parseSectionRanges(metaObj)
            .ifEmpty { parseSectionRanges(enMeta) }
            .ifEmpty { parseSectionRanges(bnMeta) }
            .ifEmpty { parseSectionRanges(urMeta) }

        val araMap = LinkedHashMap<String, String>()
        val araGrades = HashMap<String, Pair<String, String>>()
        val araSecByNum = HashMap<String, String>()
        if (araHadiths != null) {
            for (i in 0 until araHadiths.length()) {
                val h = araHadiths.optJSONObject(i) ?: continue
                val numKey = normalizeHadithNumber(h.opt("hadithnumber")?.toString().orEmpty())
                if (numKey.isEmpty()) continue
                val txt = h.optString("text", "").trim()
                if (txt.isNotEmpty() || !araMap.containsKey(numKey)) {
                    araMap[numKey] = txt
                }
                val refBook = h.optJSONObject("reference")?.opt("book")?.toString()?.trim().orEmpty()
                if (refBook.isNotEmpty()) araSecByNum[numKey] = refBook
                val gArr = h.optJSONArray("grades")
                if (gArr != null && gArr.length() > 0) {
                    val g0 = gArr.optJSONObject(0)
                    val gStr = g0?.optString("grade", "").orEmpty()
                    val gSrc = g0?.optString("name", "").orEmpty()
                    if (gStr.isNotBlank()) araGrades[numKey] = gStr to gSrc
                }
            }
        }

        val bnMap = benJson?.let { parseTextByHadithNumber(it) }.orEmpty()
        val urMap = urdJson?.let { parseTextByHadithNumber(it) }.orEmpty()
        val enMap = engJson?.let { parseTextByHadithNumber(it) }.orEmpty()
        val enSecByNum = engJson?.let { parseSectionIdByHadithNumber(it) }.orEmpty()

        val allNumKeys = LinkedHashSet<String>(maxOf(araMap.size, bnMap.size, urMap.size, enMap.size))
        allNumKeys.addAll(araMap.keys)
        allNumKeys.addAll(bnMap.keys)
        allNumKeys.addAll(urMap.keys)
        allNumKeys.addAll(enMap.keys)

        val sortedKeys = allNumKeys.sortedWith(compareBy<String> { it.toDoubleOrNull() ?: Double.MAX_VALUE }.thenBy { it })

        val entities = ArrayList<HadithEntryEntity>(sortedKeys.size)
        for (numKey in sortedKeys) {
            val arText = ArabicTextValidator.normalizeHonorifics(araMap[numKey].orEmpty())
            val bnText = ArabicTextValidator.normalizeHonorifics(bnMap[numKey].orEmpty())
            val urText = ArabicTextValidator.normalizeHonorifics(urMap[numKey].orEmpty())
            val enText = enMap[numKey].orEmpty().trim()
            if (arText.isBlank() && bnText.isBlank() && urText.isBlank() && enText.isBlank()) continue

            val numericVal = numKey.toDoubleOrNull() ?: 1.0
            val sectionNum = secRanges.firstOrNull { numericVal >= it.first && numericVal <= it.last }?.sectionId
                ?: araSecByNum[numKey]
                ?: enSecByNum[numKey]
                ?: "0"

            val rawEnTitle = enSecNames[sectionNum].orEmpty()
            val rawBnTitle = bnSecNames[sectionNum].orEmpty()
            val rawUrTitle = urSecNames[sectionNum].orEmpty()
            val rawArTitle = secNames[sectionNum].orEmpty()

            val sectionTitle = localizeSectionTitle(
                sectionNum = sectionNum,
                rawEn = rawEnTitle,
                rawBn = rawBnTitle,
                rawUr = rawUrTitle,
                rawAr = rawArTitle
            )

            val (gradeStr, gradeSrc) = araGrades[numKey] ?: ("" to "")

            entities.add(
                HadithEntryEntity(
                    hadithId = "${collectionMeta.collectionId}_$numKey",
                    collectionId = collectionMeta.collectionId,
                    collectionNameBn = collectionMeta.titleBn,
                    compiler = collectionMeta.compilerBn,
                    publisher = OPEN_SOURCE_PUBLISHER_BN,
                    edition = "আরবি + বাংলা/উর্দু/ইংরেজি",
                    arabicText = arText,
                    banglaTranslation = bnText,
                    urduTranslation = urText,
                    narrator = "",
                    chapterId = "${collectionMeta.collectionId}_sec_$sectionNum",
                    babId = "sec_$sectionNum",
                    hadithNumber = padHadithNumber(numKey),
                    volume = sectionTitle,
                    page = "",
                    grading = gradeStr,
                    gradingSource = gradeSrc,
                    sharh = enText,
                    reference = "${collectionMeta.titleBn} • $sectionTitle (#$numKey)",
                    verifiedLicense = true
                )
            )
        }
        if (entities.isEmpty()) return@withContext 0
        dao.deleteEntriesForCollection(collectionMeta.collectionId)
        entities.chunked(250).forEach { batch -> dao.upsertEntries(batch) }
        entities.size
    }

    private fun padHadithNumber(numKey: String): String {
        val dot = numKey.indexOf('.')
        return if (dot > 0) {
            numKey.substring(0, dot).padStart(4, '0') + numKey.substring(dot)
        } else {
            numKey.padStart(4, '0')
        }
    }

    internal fun localizeSectionTitle(
        sectionNum: String,
        rawEn: String,
        rawBn: String = "",
        rawUr: String = "",
        rawAr: String = ""
    ): String {
        val cleanedBn = rawBn.trim()
        if (cleanedBn.isNotBlank() && ArabicTextValidator.containsBanglaScript(cleanedBn)) {
            return cleanedBn
        }
        val key = rawEn.trim().lowercase()
        val normalizedKey = key
            .removePrefix("the book of ")
            .removePrefix("book of ")
            .removePrefix("kitab ")
            .trim()
        val mapped = SECTION_BN_MAP[key]
            ?: SECTION_BN_MAP[normalizedKey]
            ?: SECTION_BN_MAP.entries.firstOrNull { (k, _) ->
                key.isNotBlank() && (key == k || normalizedKey == k || key.startsWith(k) || k.startsWith(normalizedKey))
            }?.value
        if (!mapped.isNullOrBlank()) return mapped

        if (rawAr.isNotBlank() && rawEn.isBlank()) return rawAr.trim()
        if (rawUr.isNotBlank() && rawEn.isBlank()) return rawUr.trim()
        return if (sectionNum == "0") "মুকাদ্দিমা (ভূমিকা)" else "অধ্যায় $sectionNum${if (rawEn.isNotBlank()) " — ${rawEn.trim()}" else ""}"
    }

    private data class SectionRange(val sectionId: String, val first: Double, val last: Double)

    private fun parseSectionMap(metaObj: JSONObject?): Map<String, String> {
        if (metaObj == null) return emptyMap()
        val secObj = metaObj.optJSONObject("sections") ?: metaObj.optJSONObject("section") ?: return emptyMap()
        val map = LinkedHashMap<String, String>()
        val keys = secObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            map[k] = secObj.optString(k, "").trim()
        }
        return map
    }

    private fun parseSectionRanges(metaObj: JSONObject?): List<SectionRange> {
        if (metaObj == null) return emptyList()
        val detObj = metaObj.optJSONObject("section_details") ?: metaObj.optJSONObject("section_detail") ?: return emptyList()
        val list = ArrayList<SectionRange>()
        val keys = detObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val d = detObj.optJSONObject(k) ?: continue
            val first = d.optDouble("hadithnumber_first", -1.0)
            val last = d.optDouble("hadithnumber_last", -1.0)
            if (first >= 0.0 && last >= first) {
                list.add(SectionRange(k, first, last))
            }
        }
        return list.sortedBy { it.first }
    }

    private fun parseTextByHadithNumber(rawJson: String): Map<String, String> {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("hadiths") ?: return emptyMap()
        val map = LinkedHashMap<String, String>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val key = normalizeHadithNumber(o.opt("hadithnumber")?.toString().orEmpty())
            val txt = o.optString("text", "").trim()
            if (key.isNotEmpty() && txt.isNotEmpty()) {
                map[key] = txt
            }
        }
        return map
    }

    private fun parseSectionIdByHadithNumber(rawJson: String): Map<String, String> {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("hadiths") ?: return emptyMap()
        val map = HashMap<String, String>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val key = normalizeHadithNumber(o.opt("hadithnumber")?.toString().orEmpty())
            val refBook = o.optJSONObject("reference")?.opt("book")?.toString()?.trim().orEmpty()
            if (key.isNotEmpty() && refBook.isNotEmpty()) {
                map[key] = refBook
            }
        }
        return map
    }

    private fun normalizeHadithNumber(raw: String): String {
        val s = raw.trim()
        if (s.isEmpty()) return ""
        val asDouble = s.toDoubleOrNull() ?: return s
        return if (asDouble % 1.0 == 0.0) asDouble.toInt().toString() else s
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
            val en = o.optString("englishTranslation", "").trim()
            if (ar.isBlank() && bn.isBlank() && ur.isBlank() && en.isBlank()) continue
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
                    sharh = en,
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

    /**
     * Imports `AhmedBaset/hadith-json` schema (used for Mishkatul Masabih: `chapters[]` + `hadiths[]`
     * with canonical Arabic matn + English narrator/text stored in `narrator` and `sharh`).
     */
    internal suspend fun importAhmedBasetBook(
        collectionMeta: HadithCollectionMeta,
        rawJson: String
    ): Int = withContext(Dispatchers.IO) {
        val root = JSONObject(rawJson)
        val chArr = root.optJSONArray("chapters")
        val chapterTitles = HashMap<Int, String>()
        if (chArr != null) {
            for (i in 0 until chArr.length()) {
                val ch = chArr.optJSONObject(i) ?: continue
                val id = ch.optInt("id", -1)
                if (id < 0) continue
                val en = ch.optString("english", "").trim()
                val ar = ch.optString("arabic", "").trim()
                chapterTitles[id] = localizeSectionTitle(id.toString(), en, rawAr = ar)
            }
        }
        val hArr = root.optJSONArray("hadiths") ?: return@withContext 0
        val entities = ArrayList<HadithEntryEntity>(hArr.length())
        for (i in 0 until hArr.length()) {
            val o = hArr.optJSONObject(i) ?: continue
            val idInBook = o.optInt("idInBook", i + 1)
            val chId = o.optInt("chapterId", 1)
            val ar = ArabicTextValidator.normalizeHonorifics(o.optString("arabic", "").trim())
            val enObj = o.optJSONObject("english")
            val narrator = enObj?.optString("narrator", "")?.trim().orEmpty()
            val enBody = enObj?.optString("text", "")?.trim().orEmpty()
            val fullEnglish = buildString {
                if (narrator.isNotBlank()) append(narrator).append(' ')
                if (enBody.isNotBlank()) append(enBody)
            }.trim()
            if (ar.isBlank() && fullEnglish.isBlank()) continue
            val chTitle = chapterTitles[chId] ?: "অধ্যায় $chId"
            entities.add(
                HadithEntryEntity(
                    hadithId = "${collectionMeta.collectionId}_$idInBook",
                    collectionId = collectionMeta.collectionId,
                    collectionNameBn = collectionMeta.titleBn,
                    compiler = collectionMeta.compilerBn,
                    publisher = "AhmedBaset/hadith-json (ওপেন-সোর্স — মাকতাবাতুল মদীনার অফিশিয়াল সংস্করণ নয়)",
                    edition = "আরবি + ইংরেজি",
                    arabicText = ar,
                    banglaTranslation = "",
                    urduTranslation = "",
                    narrator = narrator,
                    chapterId = "${collectionMeta.collectionId}_ch_$chId",
                    babId = "ch_$chId",
                    hadithNumber = idInBook.toString().padStart(4, '0'),
                    volume = chTitle,
                    sharh = fullEnglish,
                    reference = "${collectionMeta.titleBn} • $chTitle (#$idInBook)",
                    verifiedLicense = true
                )
            )
        }
        if (entities.isEmpty()) return@withContext 0
        dao.deleteEntriesForCollection(collectionMeta.collectionId)
        entities.chunked(250).forEach { batch -> dao.upsertEntries(batch) }
        entities.size
    }

    private suspend fun downloadStringSafe(
        rawUrl: String,
        tmpFile: File,
        fallbackExpectedBytes: Long = 1_200_000L,
        onFraction: (Float) -> Unit = {}
    ): String? {
        val urls = buildMirrorUrls(rawUrl)
        if (urls.isEmpty()) return null
        for (mirrorUrl in urls) {
            for (attempt in 1..2) {
                var conn: HttpURLConnection? = null
                try {
                    if (tmpFile.exists()) tmpFile.delete()
                    conn = (URL(mirrorUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = CONNECT_TIMEOUT_MS
                        readTimeout = READ_TIMEOUT_MS
                        requestMethod = "GET"
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "IRWazifaLibrary-Android/1.0")
                        setRequestProperty("Accept", "application/json, */*")
                    }
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        Log.w(TAG, "HTTP $code for $mirrorUrl (attempt $attempt)")
                        if (code == 404 && attempt == 1) break
                        delay(400L * attempt)
                        continue
                    }
                    val totalLen = conn.contentLengthLong.takeIf { it > 0L }
                        ?: fallbackExpectedBytes.coerceAtLeast(100_000L)
                    var downloaded = 0L
                    var lastReportedPct = -1
                    conn.inputStream.use { input ->
                        tmpFile.outputStream().use { output ->
                            val buf = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buf)
                                if (read == -1) break
                                if (read > 0) {
                                    output.write(buf, 0, read)
                                    downloaded += read
                                    val frac = (downloaded.toFloat() / totalLen.toFloat()).coerceIn(0f, 0.98f)
                                    val pctBucket = (frac * 100f).toInt()
                                    if (pctBucket != lastReportedPct) {
                                        lastReportedPct = pctBucket
                                        onFraction(frac)
                                    }
                                }
                            }
                        }
                    }
                    if (downloaded <= 0L) {
                        Log.w(TAG, "Empty payload from $mirrorUrl (attempt $attempt)")
                        delay(400L * attempt)
                        continue
                    }
                    val text = openMaybeGzip(tmpFile).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val trimmed = text.trimStart()
                    if (trimmed.isEmpty() || (trimmed[0] != '{' && trimmed[0] != '[')) {
                        Log.w(TAG, "Invalid non-JSON payload from $mirrorUrl (attempt $attempt)")
                        delay(400L * attempt)
                        continue
                    }
                    onFraction(1f)
                    return text
                } catch (e: Exception) {
                    Log.w(TAG, "Download error from $mirrorUrl (attempt $attempt): ${e.message}")
                    if (attempt < 2) delay(450L * attempt)
                } finally {
                    conn?.disconnect()
                }
            }
        }
        return null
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

private val SECTION_BN_MAP: Map<String, String> = mapOf(
    "introduction" to "মুকাদ্দিমা (ভূমিকা)",
    "revelation" to "ওহীর সূচনা (বদউল ওহী)",
    "belief" to "কিতাবুল ঈমান (ঈমান অধ্যায়)",
    "the book of faith" to "কিতাবুল ঈমান (ঈমান অধ্যায়)",
    "faith" to "কিতাবুল ঈমান (ঈমান অধ্যায়)",
    "book of faith" to "কিতাবুল ঈমান (ঈমান অধ্যায়)",
    "knowledge" to "কিতাবুল ইলম (জ্ঞান অধ্যায়)",
    "ablutions (wudu')" to "কিতাবুল ওযু ও পবিত্রতা",
    "purification (kitab al-taharah)" to "কিতাবুত তাহারাত (পবিত্রতা)",
    "purification" to "কিতাবুত তাহারাত (পবিত্রতা)",
    "the book of purification" to "কিতাবুত তাহারাত (পবিত্রতা)",
    "bathing (ghusl)" to "কিতাবুল গোসল",
    "menstrual periods" to "হায়েয ও পবিত্রতার বিধান",
    "the book of menstruation" to "হায়েয অধ্যায়",
    "rubbing hands and feet with dust (tayammum)" to "তায়াম্মুম অধ্যায়",
    "prayers (salat)" to "কিতাবুস সালাত (নামায)",
    "prayer (kitab al-salat)" to "কিতাবুস সালাত (নামায)",
    "the book of prayers" to "কিতাবুস সালাত (নামায)",
    "times of the prayers" to "নামাযের ওয়াক্তসমূহ",
    "the times of prayer" to "নামাযের ওয়াক্তসমূহ",
    "call to prayers (adhaan)" to "আযান ও ইকামাত",
    "friday prayer" to "জুমআর নামায",
    "fear prayer" to "সালাতুল খাওফ",
    "the two festivals (eids)" to "ঈদাইনের নামায",
    "witr prayer" to "বিতর নামায",
    "invoking allah for rain (istisqaa)" to "সালাতুল ইস্তিসকা",
    "eclipses" to "সূর্য ও চন্দ্রগ্রহণের নামায",
    "prostration during recital of qur'an" to "তিলাওয়াতে সিজদা",
    "shortening the prayers (at-taqseer)" to "কসর ও মুসাফিরের নামায",
    "prayer at night (tahajjud)" to "তাহাজ্জুদ ও রাতের নামায",
    "virtues of prayer at makkah and madinah" to "মক্কা ও মদীনার নামাযের ফযীলত",
    "actions while praying" to "নামাযের আদব ও আমল",
    "forgetfulness in prayer" to "সিজদায়ে সাহু",
    "funerals (al-janaa'iz)" to "কিতাবুল জানায়িয (কাফন-দাফন)",
    "the book of prayer - funerals" to "কিতাবুল জানায়িয (কাফন-দাফন)",
    "obligatory charity tax (zakat)" to "কিতাবুয যাকাত",
    "the book of zakat" to "কিতাবুয যাকাত",
    "hajj (pilgrimage)" to "কিতাবুল হজ্জ",
    "the book of pilgrimage" to "কিতাবুল হজ্জ",
    "fasting" to "কিতাবুস সাওম (রোযা)",
    "the book of fasting" to "কিতাবুস সাওম (রোযা)",
    "praying at night in ramadaan (taraweeh)" to "তারাবীহ নামায",
    "virtues of the night of qadr" to "শবে কদরের ফযীলত",
    "retiring to a mosque for remembrance of allah (i'tikaf)" to "ইতিকাফ অধ্যায়",
    "sales and trade" to "ক্রয়-বিক্রয় ও ব্যবসা",
    "the book of transactions" to "লেনদেন ও ব্যবসা",
    "sacrifices" to "কিতাবুল কুরবানী",
    "wedlock, marriage (nikah)" to "কিতাবুন নিকাহ (বিবাহ)",
    "the book of marriage" to "কিতাবুন নিকাহ (বিবাহ)",
    "divorce" to "কিতাবুত তালাক",
    "supporting the family" to "পরিবারের ভরণপোষণ",
    "food, meals" to "খাদ্য ও পানীয়ের আদব",
    "sacrifice on occasion of birth (`aqiqa)" to "আকীকা অধ্যায়",
    "hunting, slaughtering" to "শিকার ও যবেহ",
    "al-adha festival sacrifice (adaahi)" to "কুরবানী অধ্যায়",
    "drinks" to "পানীয়ের বিধান",
    "patients" to "রোগী ও শুশ্রূষা",
    "medicine" to "চিকিৎসা ও দোয়া",
    "dress" to "পোশাক ও শালীনতা",
    "good manners and form (al-adab)" to "কিতাবুল আদব (শিষ্টাচার)",
    "asking permission" to "অনুমতি প্রার্থনা ও সালাম",
    "invocations" to "কিতাবুদ দোয়া ও যিকির",
    "the book of supplications" to "কিতাবুদ দোয়া ও যিকির",
    "to make the heart tender (ar-riqaq)" to "কিতাবুর রিকাক (নরম হৃদয়)",
    "divine will (al-qadar)" to "তাকদীর অধ্যায়",
    "oaths and vows" to "কসম ও মান্নত",
    "expiation for unfulfilled oaths" to "কসমের কাফফারা",
    "laws of inheritance (al-faraa'id)" to "ফারায়েয (উত্তরাধিকার)",
    "limits and punishments set by allah (hudood)" to "হুদূদ ও দণ্ডবিধি",
    "dreams" to "স্বপ্নের ব্যাখ্যা",
    "afflictions and the end of the world" to "ফিতনা ও কিয়ামতের আলামত",
    "judgments (ahkaam)" to "বিচার ও ফয়সালা",
    "wishes" to "আকাঙ্ক্ষা ও নিয়ত",
    "accepting information given by a truthful person" to "খবরে ওয়াহিদ ও বর্ণনা",
    "holding fast to the qur'an and sunnah" to "কুরআন ও সুন্নাহ আঁকড়ে ধরা",
    "oneness, uniqueness of allah (tawheed)" to "কিতাবুত তাওহীদ",
    "the book of repentance" to "কিতাবুত তাওবা",
    "virtues of the qur'an" to "কুরআনের ফযীলত",
    "virtues and merits of the prophet (pbuh) and his companions" to "সীরাত ও সাহাবায়ে কিরামের মর্যাদা",
    "companions of the prophet" to "সাহাবায়ে কিরামের ফযীলত",
    "virtues of the companions" to "সাহাবায়ে কিরামের মর্যাদা",
    "jihad (fighting for allah's cause)" to "জিহাদ ও আত্মরক্ষার বিধান",
    "the book of jihad and expeditions" to "জিহাদ ও মাগাযী",
    "wills and testaments (wasaayaa)" to "ওসিয়ত অধ্যায়",
    "distribution of water" to "পানি বণ্টন ও সেচ",
    "agriculture" to "কৃষিকাজ ও চাষাবাদ",
    "loans, payment of loans, freezing of property, bankruptcy" to "ঋণ ও পরিশোধের বিধান",
    "renting" to "ইজারা ও ভাড়া",
    "representation, authorization, business by proxy" to "ওকালত ও প্রতিনিধিত্ব",
    "lost things picked up by someone (luqatah)" to "কুড়িয়ে পাওয়া বস্তুর বিধান",
    "oppressions" to "জুলুম ও অধিকার রক্ষা",
    "partnership" to "অংশীদারি ব্যবসা",
    "mortgaging" to "বন্ধক (রাহন)",
    "manumission of slaves" to "দাসমুক্তি",
    "gifts" to "হাদিয়া ও উপহার",
    "witnesses" to "সাক্ষ্য ও প্রমাণ",
    "peacemaking" to "আপস ও মীমাংসা",
    "conditions" to "শর্তাবলি",
    "the sunnah" to "সুন্নাতের অনুসরণ",
    "faith (kitab al-iman)" to "কিতাবুল ঈমান (ঈমান)",
    "knowledge (kitab al-'ilm)" to "কিতাবুল ইলম (জ্ঞান)",
    "salat" to "কিতাবুস সালাত (নামায)",
    "prayer" to "কিতাবুস সালাত (নামায)",
    "prayers" to "কিতাবুস সালাত (নামায)",
    "zakat" to "কিতাবুয যাকাত",
    "pilgrimage" to "কিতাবুল হজ্জ",
    "hajj" to "কিতাবুল হজ্জ",
    "funeral" to "কিতাবুল জানায়িয",
    "funerals" to "কিতাবুল জানায়িয",
    "marriage" to "কিতাবুন নিকাহ (বিবাহ)",
    "nikah" to "কিতাবুন নিকাহ (বিবাহ)",
    "talaq" to "কিতাবুত তালাক",
    "business" to "ক্রয়-বিক্রয় ও ব্যবসা",
    "transactions" to "লেনদেন ও ব্যবসা",
    "expiation" to "কাফফারা অধ্যায়",
    "supplications" to "কিতাবুদ দোয়া ও যিকির",
    "dhikr" to "যিকির ও তাসবীহাত",
    "remembrance of allah" to "যিকির ও তাসবীহাত",
    "repentance" to "কিতাবুত তাওবা",
    "manners" to "কিতাবুল আদব (শিষ্টাচার)",
    "ethics" to "আখলাক ও শিষ্টাচার",
    "good manners" to "কিতাবুল আদব (শিষ্টাচার)",
    "righteousness" to "সদাচরণ ও আত্মীয়তা",
    "charity" to "দান-সদকা অধ্যায়",
    "clothing" to "পোশাক ও শালীনতা",
    "foods" to "খাদ্য ও পানীয়",
    "food" to "খাদ্য ও পানীয়",
    "jihad" to "জিহাদ ও আত্মরক্ষার বিধান",
    "destiny" to "তাকদীর অধ্যায়",
    "tribulations" to "ফিতনা ও কিয়ামতের আলামত",
    "heart-melting" to "কিতাবুর রিকাক (নরম হৃদয়)",
    "general behavior" to "সাধারণ আদব ও শিষ্টাচার",
    "virtues" to "ফযীলত ও মর্যাদা",
    "prophets" to "আম্বিয়ায়ে কিরামের জীবনী",
    "exegesis" to "তাফসীরে কুরআন",
    "commentary" to "তাফসীরে কুরআন",
    "tafseer" to "তাফসীরে কুরআন",
    "tafsir" to "তাফসীরে কুরআন",
    "paradise" to "জান্নাত ও নিয়ামতসমূহ",
    "hell" to "জাহান্নাম ও সতর্কীকরণ",
    "resurrection" to "কিয়ামত ও হাশর",
    "signs of the hour" to "কিয়ামতের আলামতসমূহ",
    "miscellaneous" to "বিবিধ মাসায়েল ও আদব"
)
