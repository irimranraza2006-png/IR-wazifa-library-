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
            "cdn.jsdelivr.net"
        )
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 45_000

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

    suspend fun fetchManifest(manifestUrl: String = DEFAULT_MANIFEST_URL): ManifestCheckResult =
        withContext(Dispatchers.IO) {
            if (!isSafeUrl(manifestUrl)) {
                return@withContext ManifestCheckResult.Available(loadBundledManifest())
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
                if (code in 200..299) {
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val map = parseManifestJson(body)
                    if (map.isNotEmpty()) {
                        return@withContext ManifestCheckResult.Available(map)
                    }
                }
                // Fallback gracefully to bundled manifest pointing to live jsDelivr CDN packs
                ManifestCheckResult.Available(loadBundledManifest())
            } catch (e: Exception) {
                Log.w(TAG, "Remote manifest unreachable, using bundled CDN manifest", e)
                ManifestCheckResult.Available(loadBundledManifest())
            } finally {
                conn?.disconnect()
            }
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

    suspend fun downloadAndImportPack(
        collectionMeta: HadithCollectionMeta,
        pack: RemoteHadithPack
    ): PackDownloadResult = withContext(Dispatchers.IO) {
        if (!isSafeUrl(pack.downloadUrl)) {
            return@withContext PackDownloadResult.Failed("অসুরক্ষিত বা অননুমোদিত ডাউনলোড লিংক।")
        }
        if (pack.isMultiLangCdnPack) {
            return@withContext downloadAndImportMultiLangCdnPack(collectionMeta, pack)
        }
        val cacheDir = File(context.cacheDir, "hadith_packs").apply { mkdirs() }
        val tmpFile = File(cacheDir, "${collectionMeta.collectionId}.download.tmp")
        try {
            val jsonText = downloadStringSafe(pack.downloadUrl, tmpFile)
                ?: return@withContext PackDownloadResult.NotAvailable(
                    "${collectionMeta.titleBn}-এর অনলাইন প্যাক এখনো পাওয়া যায়নি।"
                )
            val imported = if (pack.isAhmedBasetFormat) {
                importAhmedBasetBook(collectionMeta, jsonText)
            } else {
                importPackJson(collectionMeta, jsonText)
            }
            if (imported <= 0) {
                return@withContext PackDownloadResult.Failed("ডাউনলোড করা প্যাকে কোনো বৈধ হাদিস পাওয়া যায়নি।")
            }
            PackDownloadResult.Success(collectionMeta.collectionId, imported, pack.version)
        } catch (e: Exception) {
            Log.e(TAG, "Failed downloading hadith pack ${collectionMeta.collectionId}", e)
            PackDownloadResult.Failed("ইন্টারনেট সংযোগ বা ডাউনলোড সমস্যা। পরে আবার চেষ্টা করুন।")
        } finally {
            runCatching { if (tmpFile.exists()) tmpFile.delete() }
        }
    }

    private suspend fun downloadAndImportMultiLangCdnPack(
        collectionMeta: HadithCollectionMeta,
        pack: RemoteHadithPack
    ): PackDownloadResult {
        val cacheDir = File(context.cacheDir, "hadith_packs").apply { mkdirs() }
        val tmpAr = File(cacheDir, "${collectionMeta.collectionId}_ara.tmp")
        val tmpBn = File(cacheDir, "${collectionMeta.collectionId}_ben.tmp")
        val tmpUr = File(cacheDir, "${collectionMeta.collectionId}_urd.tmp")
        val tmpEn = File(cacheDir, "${collectionMeta.collectionId}_eng.tmp")
        return try {
            val araRaw = downloadStringSafe(pack.downloadUrl, tmpAr)
                ?: return PackDownloadResult.Failed("আরবি মূল কিতাব ডাউনলোড করা যায়নি। ইন্টারনেট সংযোগ যাচাই করুন।")
            // Translation editions are best-effort so partial availability never breaks canonical Arabic
            val bnRaw = if (pack.banglaUrl.isNotBlank()) runCatching { downloadStringSafe(pack.banglaUrl, tmpBn) }.getOrNull() else null
            val urRaw = if (pack.urduUrl.isNotBlank()) runCatching { downloadStringSafe(pack.urduUrl, tmpUr) }.getOrNull() else null
            val enRaw = if (pack.englishUrl.isNotBlank()) runCatching { downloadStringSafe(pack.englishUrl, tmpEn) }.getOrNull() else null

            val imported = importFawazApiEditions(
                collectionMeta = collectionMeta,
                araJson = araRaw,
                benJson = bnRaw,
                urdJson = urRaw,
                engJson = enRaw
            )
            if (imported <= 0) {
                PackDownloadResult.Failed("প্যাক থেকে কোনো বৈধ হাদিস পার্স করা যায়নি।")
            } else {
                PackDownloadResult.Success(collectionMeta.collectionId, imported, pack.version)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed downloading multi-lang CDN pack ${collectionMeta.collectionId}", e)
            PackDownloadResult.Failed("ডাউনলোড ব্যর্থ হয়েছে। ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।")
        } finally {
            listOf(tmpAr, tmpBn, tmpUr, tmpEn).forEach { f -> runCatching { if (f.exists()) f.delete() } }
        }
    }

    /**
     * Merges canonical Arabic edition with optional Bangla, Urdu, and English editions
     * from `fawazahmed0/hadith-api` JSON schema (`metadata.sections`, `metadata.section_details`, `hadiths[]`).
     * English text is persisted inside `sharh` to avoid any destructive Room schema migration.
     */
    internal suspend fun importFawazApiEditions(
        collectionMeta: HadithCollectionMeta,
        araJson: String,
        benJson: String?,
        urdJson: String?,
        engJson: String?
    ): Int = withContext(Dispatchers.IO) {
        val araRoot = JSONObject(araJson)
        val araHadiths = araRoot.optJSONArray("hadiths") ?: return@withContext 0

        val metaObj = araRoot.optJSONObject("metadata")
        val secNames = parseSectionMap(metaObj)
        val secRanges = parseSectionRanges(metaObj)

        val bnMap = benJson?.let { parseTextByHadithNumber(it) }.orEmpty()
        val urMap = urdJson?.let { parseTextByHadithNumber(it) }.orEmpty()
        val enMap = engJson?.let { parseTextByHadithNumber(it) }.orEmpty()
        val enSecNames = engJson?.let { runCatching { parseSectionMap(JSONObject(it).optJSONObject("metadata")) }.getOrDefault(emptyMap()) }.orEmpty()

        val entities = ArrayList<HadithEntryEntity>(araHadiths.length())
        for (i in 0 until araHadiths.length()) {
            val h = araHadiths.optJSONObject(i) ?: continue
            val numKey = normalizeHadithNumber(h.opt("hadithnumber")?.toString().orEmpty())
            if (numKey.isEmpty()) continue
            val numericVal = numKey.toDoubleOrNull() ?: (i + 1).toDouble()

            val arText = ArabicTextValidator.normalizeHonorifics(h.optString("text", "").trim())
            val bnText = ArabicTextValidator.normalizeHonorifics(bnMap[numKey].orEmpty())
            val urText = ArabicTextValidator.normalizeHonorifics(urMap[numKey].orEmpty())
            val enText = enMap[numKey].orEmpty().trim()
            if (arText.isBlank() && bnText.isBlank() && urText.isBlank() && enText.isBlank()) continue

            val sectionNum = secRanges.firstOrNull { numericVal >= it.first && numericVal <= it.last }?.sectionId ?: "1"
            val sectionTitle = enSecNames[sectionNum]?.takeIf { it.isNotBlank() }
                ?: secNames[sectionNum]?.takeIf { it.isNotBlank() }
                ?: "Chapter $sectionNum"

            val gradeStr = h.optJSONArray("grades")?.let { gArr ->
                if (gArr.length() > 0) gArr.optJSONObject(0)?.optString("grade", "").orEmpty() else ""
            }.orEmpty()
            val gradeSrc = h.optJSONArray("grades")?.let { gArr ->
                if (gArr.length() > 0) gArr.optJSONObject(0)?.optString("name", "").orEmpty() else ""
            }.orEmpty()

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
                    hadithNumber = numKey.padStart(4, '0'),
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
        val map = HashMap<String, String>(arr.length())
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
                chapterTitles[id] = en.ifBlank { ar }.ifBlank { "Chapter $id" }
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
            val chTitle = chapterTitles[chId] ?: "Chapter $chId"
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

    private fun downloadStringSafe(rawUrl: String, tmpFile: File): String? {
        if (!isSafeUrl(rawUrl)) return null
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                Log.w(TAG, "HTTP $code for $rawUrl")
                return null
            }
            conn.inputStream.use { input ->
                tmpFile.outputStream().use { output -> input.copyTo(output) }
            }
            openMaybeGzip(tmpFile).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn?.disconnect()
        }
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
