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
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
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
    private const val MODEL_PRIMARY = "gemini-4-hydrogen"
    private const val MODEL_FALLBACK = "gemini-3.5-flash-lite"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L
    private const val MAX_CHUNK_CHARS = 3600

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

    private val primaryModel by lazy {
        buildModel(MODEL_PRIMARY, ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildModel(MODEL_FALLBACK, ThinkingLevel.MINIMAL)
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

    private suspend fun runWithFallback(prompt: String): String {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                val buf = StringBuilder()
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { buf.append(it) }
                }
                buf.toString()
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary translation timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary translation hit transient failure; falling back", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) {
            val buf = StringBuilder()
            fallbackModel.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let { buf.append(it) }
            }
            buf.toString()
        }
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

        val targetName = when (targetLang) {
            AppLanguage.BANGLA -> "Bengali (বাংলা)"
            AppLanguage.URDU -> "Urdu (اردو)"
            AppLanguage.ENGLISH -> "English"
        }

        try {
            val chunks = splitIntoChunks(item.body)
            var translatedTitle = item.title
            val translatedBodyParts = mutableListOf<String>()

            for ((idx, chunkBody) in chunks.withIndex()) {
                val titleForChunk = if (idx == 0) item.title else ""
                val prompt = """
                    You are an authentic Sunni Hanafi (Ahl-e-Sunnat wal Jamaat) Islamic book translator.
                    Translate the following book chapter content faithfully into natural, clear $targetName.

                    MANDATORY ISLAMIC RULES:
                    1. Preserve ALL Quranic Arabic verses, Hadith Arabic texts, Duas, and honorific symbols/phrases VERBATIM in Arabic script without changing, abbreviating, or omitting any Arabic word. Always keep ﷺ (never write (সাঃ) or (pbuh)), عَلَيْهِ السَّلَام, رَضِيَ اللّٰهُ عَنْهُ, رَحْمَةُ اللّٰهِ عَلَيْهِ, etc. in Arabic.
                    2. Translate ONLY the explanatory prose, rulings, stories, headings, and source labels accurately into $targetName. Keep page references, book citations, and paragraph breaks intact.
                    3. Never use markdown syntax (no **, ##, or backticks).
                    4. Book context: "$bookTitle" (Part ${idx + 1}/${chunks.size}).

                    CHAPTER_TITLE:
                    $titleForChunk

                    CHAPTER_BODY:
                    $chunkBody
                """.trimIndent()

                val rawJson = runWithFallback(prompt)
                if (rawJson.isBlank()) {
                    return@withContext ChapterTranslationResult.Error(
                        localizedError(targetLang, isOffline = false, isTimeout = false)
                    )
                }
                val json = JSONObject(rawJson)
                if (idx == 0) {
                    translatedTitle = json.optString("title").trim().ifBlank { item.title }
                }
                val bodyPart = json.optString("body").trim()
                if (bodyPart.isNotBlank()) {
                    translatedBodyParts += bodyPart
                }
            }

            val finalBody = translatedBodyParts.joinToString("\n\n").ifBlank { item.body }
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
