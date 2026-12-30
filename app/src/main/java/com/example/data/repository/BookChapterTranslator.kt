package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniIlajItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File

data class TranslatedBookChapter(
    val itemId: String,
    val title: String,
    val body: String,
    val targetLanguage: AppLanguage,
    val fromCache: Boolean
)

sealed interface ChapterTranslationResult {
    data class Success(val chapter: TranslatedBookChapter) : ChapterTranslationResult
    data class Error(val message: String) : ChapterTranslationResult
}

object BookChapterTranslator {
    private const val TAG = "BookChapterTranslator"
    private const val CACHE_DIR = "book_translations_v1"
    private const val MODEL_FAST_PRIMARY = "gemini-3.5-flash-lite"
    private const val MODEL_FALLBACK_MID = "gemini-3.8-flash"
    private const val MODEL_FALLBACK_DEEP = "gemini-4-hydrogen"
    private const val PRIMARY_TIMEOUT_MS = 18_000L
    private const val MID_TIMEOUT_MS = 22_000L
    private const val FALLBACK_TIMEOUT_MS = 28_000L
    private const val MAX_CHUNK_CHARS = 5400

    private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Translated chapter title preserving any Arabic words"),
            "body" to Schema.string(description = "Translated chapter prose preserving paragraphs and exact Arabic quotes")
        )
    )

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.15f
                responseMimeType = "application/json"
                responseSchema = translationSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val fastPrimaryModel by lazy {
        buildModel(MODEL_FAST_PRIMARY, ThinkingLevel.MINIMAL)
    }

    private val midFallbackModel by lazy {
        buildModel(MODEL_FALLBACK_MID, ThinkingLevel.LOW)
    }

    private val deepFallbackModel by lazy {
        buildModel(MODEL_FALLBACK_DEEP, ThinkingLevel.LOW)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun streamOnce(model: GenerativeModel, timeoutMs: Long, prompt: String): String =
        withTimeout(timeoutMs) {
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let { buf.append(it) }
            }
            buf.toString()
        }

    private suspend fun runWithFallback(prompt: String): String {
        val candidates = listOf(
            Triple(fastPrimaryModel, PRIMARY_TIMEOUT_MS, "fast_primary"),
            Triple(midFallbackModel, MID_TIMEOUT_MS, "mid_fallback"),
            Triple(deepFallbackModel, FALLBACK_TIMEOUT_MS, "deep_fallback")
        )
        var lastError: Exception? = null
        for ((idx, entry) in candidates.withIndex()) {
            val (model, timeoutMs, label) = entry
            val maxTries = if (idx == 0) 2 else 1
            for (attempt in 1..maxTries) {
                try {
                    val out = streamOnce(model, timeoutMs, prompt)
                    if (out.isNotBlank()) return out
                } catch (e: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    lastError = e
                    Log.w(TAG, "$label attempt $attempt timed out", e)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    if (!isTransientFailure(e)) throw e
                    Log.w(TAG, "$label attempt $attempt hit transient error", e)
                }
                if (attempt < maxTries) {
                    kotlinx.coroutines.delay(350L)
                }
            }
        }
        if (lastError != null) throw lastError
        return ""
    }

    private fun safeFilePart(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9._-]"), "_")

    private fun cacheFile(context: Context, item: RuhaniIlajItem, targetLang: AppLanguage): File {
        val dir = File(context.applicationContext.filesDir, CACHE_DIR)
        if (!dir.exists()) dir.mkdirs()
        val key = "${safeFilePart(item.collectionId)}__${safeFilePart(item.id)}__${targetLang.name.lowercase()}.json"
        return File(dir, key)
    }

    private fun sourceSignature(item: RuhaniIlajItem): String =
        "${item.title.hashCode()}_${item.body.hashCode()}"

    fun getCachedTranslation(
        context: Context,
        item: RuhaniIlajItem,
        targetLang: AppLanguage
    ): TranslatedBookChapter? {
        val file = cacheFile(context, item, targetLang)
        if (!file.exists()) return null
        return runCatching {
            val obj = JSONObject(file.readText())
            if (obj.optString("hash") != sourceSignature(item)) return@runCatching null
            val t = obj.optString("title")
            val b = obj.optString("body")
            if (b.isBlank() && t.isBlank()) return@runCatching null
            TranslatedBookChapter(
                itemId = item.id,
                title = t.ifBlank { item.title },
                body = b.ifBlank { item.body },
                targetLanguage = targetLang,
                fromCache = true
            )
        }.getOrNull()
    }

    private fun saveCache(
        context: Context,
        item: RuhaniIlajItem,
        translated: TranslatedBookChapter
    ) {
        runCatching {
            val obj = JSONObject().apply {
                put("hash", sourceSignature(item))
                put("title", translated.title)
                put("body", translated.body)
            }
            cacheFile(context, item, translated.targetLanguage).writeText(obj.toString())
        }.onFailure { err ->
            Log.w(TAG, "Failed writing translation cache", err)
        }
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        return runCatching {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return@runCatching true
            val network = cm.activeNetwork ?: return@runCatching false
            val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }.getOrDefault(true)
    }

    private fun splitOversizedParagraph(paragraph: String): List<String> {
        if (paragraph.length <= MAX_CHUNK_CHARS) return listOf(paragraph)
        val result = mutableListOf<String>()
        val lines = paragraph.split("\n")
        val buf = StringBuilder()
        fun flush() {
            if (buf.isNotEmpty()) {
                result += buf.toString().trim()
                buf.clear()
            }
        }
        for (line in lines) {
            if (line.length > MAX_CHUNK_CHARS) {
                flush()
                var start = 0
                while (start < line.length) {
                    val hardEnd = (start + MAX_CHUNK_CHARS).coerceAtMost(line.length)
                    val splitAt = if (hardEnd < line.length) {
                        val boundary = line.lastIndexOfAny(charArrayOf('।', '.', '؟', '!', ' ', '\t'), startIndex = hardEnd)
                        if (boundary > start + MAX_CHUNK_CHARS / 2) boundary + 1 else hardEnd
                    } else {
                        hardEnd
                    }
                    result += line.substring(start, splitAt).trim()
                    start = splitAt
                }
            } else {
                if (buf.isNotEmpty() && buf.length + line.length + 1 > MAX_CHUNK_CHARS) {
                    flush()
                }
                if (buf.isNotEmpty()) buf.append('\n')
                buf.append(line)
            }
        }
        flush()
        return result.filter { it.isNotEmpty() }
    }

    private fun splitIntoChunks(text: String): List<String> {
        val cleaned = text.trim()
        if (cleaned.length <= MAX_CHUNK_CHARS) return listOf(cleaned)
        val paras = cleaned.split(Regex("\\n{2,}")).flatMap(::splitOversizedParagraph)
        val chunks = mutableListOf<String>()
        val current = StringBuilder()
        for (p in paras) {
            if (current.isNotEmpty() && current.length + p.length + 2 > MAX_CHUNK_CHARS) {
                chunks += current.toString().trim()
                current.clear()
            }
            if (current.isNotEmpty()) current.append("\n\n")
            current.append(p)
        }
        if (current.isNotEmpty()) chunks += current.toString().trim()
        return chunks.ifEmpty { listOf(cleaned) }
    }

    private fun buildChunkPrompt(
        bookTitle: String,
        targetName: String,
        partIndex: Int,
        totalParts: Int,
        titleForChunk: String,
        chunkBody: String
    ): String = """
        Translate this Sunni Hanafi Islamic chapter cleanly into $targetName.
        Rules:
        - Keep ALL Quran verses, Hadith Arabic, Duas, and honorifics (ﷺ, عَلَيْهِ السَّلَام, رَضِيَ اللّٰهُ عَنْهُ, رَحْمَةُ اللّٰهِ عَلَيْهِ) VERBATIM in Arabic script. Never use (সাঃ)/(pbuh).
        - Translate prose, rulings, headings, and source labels accurately. Keep citations & paragraphs intact. No markdown (no **, ##, backticks).
        Book: "$bookTitle" ($partIndex/$totalParts)
        TITLE: $titleForChunk
        BODY:
        $chunkBody
    """.trimIndent()

    suspend fun translateChapter(
        context: Context,
        bookTitle: String,
        item: RuhaniIlajItem,
        targetLang: AppLanguage
    ): ChapterTranslationResult = withContext(Dispatchers.IO) {
        getCachedTranslation(context, item, targetLang)?.let { cached ->
            return@withContext ChapterTranslationResult.Success(cached)
        }

        if (!isNetworkAvailable(context)) {
            return@withContext ChapterTranslationResult.Error(
                localizedError(targetLang, isOffline = true, isTimeout = false)
            )
        }

        if (item.body.isBlank() && item.title.isBlank()) {
            return@withContext ChapterTranslationResult.Success(
                TranslatedBookChapter(
                    itemId = item.id,
                    title = item.title,
                    body = item.body,
                    targetLanguage = targetLang,
                    fromCache = false
                )
            )
        }

        val targetName = when (targetLang) {
            AppLanguage.BANGLA -> "Bengali (বাংলা)"
            AppLanguage.URDU -> "Urdu (اردو)"
            AppLanguage.ENGLISH -> "English"
        }

        try {
            val chunks = splitIntoChunks(item.body)
            val chunkSemaphore = Semaphore(3)
            val chunkResults: List<Pair<String, String>> = if (chunks.size == 1) {
                val chunkBody = chunks.first()
                val prompt = buildChunkPrompt(bookTitle, targetName, 1, 1, item.title, chunkBody)
                val rawJson = runWithFallback(prompt)
                if (rawJson.isBlank()) {
                    return@withContext ChapterTranslationResult.Error(
                        localizedError(targetLang, isOffline = false, isTimeout = false)
                    )
                }
                val json = JSONObject(rawJson)
                listOf(
                    json.optString("title").trim().ifBlank { item.title } to
                        json.optString("body").trim()
                )
            } else {
                coroutineScope {
                    chunks.mapIndexed { idx, chunkBody ->
                        async {
                            chunkSemaphore.withPermit {
                                val titleForChunk = if (idx == 0) item.title else ""
                                val prompt = buildChunkPrompt(
                                    bookTitle = bookTitle,
                                    targetName = targetName,
                                    partIndex = idx + 1,
                                    totalParts = chunks.size,
                                    titleForChunk = titleForChunk,
                                    chunkBody = chunkBody
                                )
                                val rawJson = runWithFallback(prompt)
                                if (rawJson.isBlank()) {
                                    throw IllegalStateException("Empty translation chunk $idx")
                                }
                                val json = JSONObject(rawJson)
                                json.optString("title").trim() to json.optString("body").trim()
                            }
                        }
                    }.awaitAll()
                }
            }

            val translatedTitle = chunkResults.firstOrNull()?.first?.ifBlank { item.title } ?: item.title
            val finalBody = chunkResults.map { it.second }.filter { it.isNotBlank() }.joinToString("\n\n").ifBlank { item.body }
            val result = TranslatedBookChapter(
                itemId = item.id,
                title = translatedTitle,
                body = finalBody,
                targetLanguage = targetLang,
                fromCache = false
            )
            saveCache(context, item, result)
            ChapterTranslationResult.Success(result)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Chapter translation timed out", e)
            ChapterTranslationResult.Error(
                localizedError(targetLang, isOffline = !isNetworkAvailable(context), isTimeout = true)
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Chapter translation failed", e)
            val offlineNow = !isNetworkAvailable(context) ||
                e is java.net.UnknownHostException ||
                e is java.net.ConnectException
            ChapterTranslationResult.Error(
                localizedError(targetLang, isOffline = offlineNow, isTimeout = false)
            )
        }
    }

    private fun localizedError(lang: AppLanguage, isOffline: Boolean, isTimeout: Boolean): String {
        return when (lang) {
            AppLanguage.BANGLA -> when {
                isOffline -> "অফলাইন অনুবাদ সংরক্ষিত নেই। নতুন অনুবাদের জন্য ইন্টারনেট চালু করুন।"
                isTimeout -> "অনুবাদ করতে সময় বেশি লাগছে। ইন্টারনেট যাচাই করে আবার চেষ্টা করুন।"
                else -> "এই মুহূর্তে অনুবাদ করা যায়নি। মূল পাঠ দেখুন অথবা পরে আবার চেষ্টা করুন।"
            }
            AppLanguage.URDU -> when {
                isOffline -> "آف لائن ترجمہ محفوظ نہیں ہے۔ نئے ترجمے کے لیے انٹرنیٹ آن کریں۔"
                isTimeout -> "ترجمہ میں زیادہ وقت لگ رہا ہے۔ انٹرنیٹ چیک کر کے دوبارہ کوشش کریں۔"
                else -> "اس وقت ترجمہ مکمل نہیں ہو سکا۔ اصل متن دیکھیں یا بعد میں دوبارہ کوشش کریں۔"
            }
            AppLanguage.ENGLISH -> when {
                isOffline -> "No offline translation saved yet. Connect to the internet to translate."
                isTimeout -> "Translation timed out. Please check your connection and try again."
                else -> "Unable to translate right now. View the original text or try again shortly."
            }
        }
    }
}
