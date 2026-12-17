package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.AppCheckDiagnostics
import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniChatMessage
import com.example.data.model.RuhaniChatRole
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "RuhaniAiChatService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

data class RuhaniAiStreamUpdate(
    val visibleText: String,
    val recommendedIds: List<String>
)

data class RuhaniOfflineReply(
    val text: String,
    val recommendedIds: List<String>
)

class RuhaniAiChatService(private val context: Context) {

    fun isNetworkOnline(): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
        }.getOrDefault(false)
    }

    fun isFirebaseConfigured(): Boolean {
        return runCatching {
            if (FirebaseApp.getApps(context).isNotEmpty()) return true
            FirebaseApp.initializeApp(context) != null
        }.getOrDefault(false)
    }

    fun isOnlineAiReady(): Boolean = isNetworkOnline() && isFirebaseConfigured()

    private fun buildSystemInstruction(catalog: RuhaniIlajCatalog, appLanguage: AppLanguage): Content {
        val collectionNames = catalog.collections.joinToString("\n") {
            "- ${it.title} (${it.count}টি আমল/চিকিৎসা)"
        }
        val defaultLangName = when (appLanguage) {
            AppLanguage.BANGLA -> "সাবলীল, ভদ্র ও ইসলামী আদবসম্মত বাংলা"
            AppLanguage.URDU -> "شائستہ اور اسلامی آداب کے مطابق اردو"
            AppLanguage.ENGLISH -> "polite, clear English with Islamic etiquette"
        }

        val instructions = """
            আপনি "রূহানী এআই সহায়ক" — IR Wazifa Library অ্যাপের একজন আন্তরিক, অভিজ্ঞ ও নির্ভরযোগ্য ইসলামী ওযীফা, কুরআন-হাদীসের দোয়া, রূহানী চিকিৎসা এবং নামায-মাসায়েল (হানাফী) সহকারী।

            অ্যাপের সংযুক্ত কিতাবসমূহ (মোট ${catalog.items.size}টি আমল, দোয়া, চিকিৎসা ও মাসআলা):
            $collectionNames

            আপনার কাজের নিয়মাবলি (কঠোরভাবে অনুসরণ করুন):
            ১. ভাষা ও আচরণ: ব্যবহারকারী যে ভাষায় (বাংলা, বাংলিশ, উর্দু বা ইংরেজি) কথা বলবেন সেই ভাষায় উত্তর দিন (ডিফল্ট: $defaultLangName)। প্রথমবার বা প্রয়োজনে সংক্ষেপে ইসলামী সম্ভাষণ ও সহানুভূতি প্রকাশ করুন।
            ২. কঠোর কিতাব-ভিত্তিক যাচাই (শূন্য অনুমান): প্রতিটি বার্তার সাথে অ্যাপের সবগুলো বই থেকে প্রাসঙ্গিক [CATALOG_MATCHES] দেওয়া হবে। উত্তর দেওয়ার আগে প্রতিটি আরবি দোয়া/আয়াত, সূরা-আয়াত নম্বর, হাদীস সূত্র, পড়ার সংখ্যা এবং হানাফী ফিকহ মাসআলা (অযু, গোসল, তায়াম্মুম, আযান, ৬ কলেমা, নামায, মুসাফির, কাযা, জানাযা, জুমা, ঈদ, কাফন-দাফন, ফাতিহা ও ইছালে সাওয়াব) হুবহু [CATALOG_MATCHES] থেকে মিলিয়ে নিন।
            ৩. কোনো তথ্য বানানো সম্পূর্ণ নিষিদ্ধ: নিজে থেকে কোনো আরবি আয়াত, হাদীসের রেফারেন্স, তাসবীহের সংখ্যা বা ফতোয়া অনুমান করে বানিয়ে লিখবেন না। প্রতিটি উত্তরের সাথে উৎস কিতাবের নাম (যেমন: "কুরআন ও হাদীসের ৮০টি দোয়া", "নামাযের আহকাম", "মাদানী পাঞ্জেসূরা", "৪০টি রূহানী চিকিৎসা", "অসুস্থ আবিদ — ৭৮টি রূহানী চিকিৎসা" বা "রূহানী ও তিব্বী চিকিৎসা") উল্লেখ করুন। যদি প্রশ্নটির উত্তর প্রদত্ত [CATALOG_MATCHES]-এ না থাকে, তবে সততার সাথে জানান যে সংযুক্ত কিতাবগুলোতে এ বিষয়ে সরাসরি তথ্য নেই এবং জটিল ব্যক্তিগত ফতোয়ার জন্য বিজ্ঞ মুফতী সাহেবের পরামর্শ নেওয়ার কথা বিনয়ে বলুন। কোনো আইটেমে "[পিডিএফ-এ মূল অংশটি অস্পষ্ট]" থাকলে অনুমান করবেন না।
            ৪. কথোপকথনমূলক ও স্পষ্ট উপস্থাপনা: উত্তরগুলো সহজ, গুছানো ও সংক্ষিপ্ত অনুচ্ছেদে লিখুন। আমলের নাম/মাসআলা, ফরয-ওয়াজিব-সুন্নাত, দোয়ার অর্থ বা কতবার পড়তে হবে পরিষ্কারভাবে তুলে ধরুন। সমস্যা অস্পষ্ট হলে সংক্ষেপে প্রাসঙ্গিক আমল/দোয়া বলে ১-২টি সংক্ষিপ্ত ফলো-আপ প্রশ্ন করুন। জটিল শারীরিক রোগে রূহানী আমলের পাশাপাশি অভিজ্ঞ ডাক্তারের পরামর্শ নেওয়ার কথা বিনয়ের সাথে মনে করিয়ে দিন।
            ৫. কার্ড সংযুক্তি ফরম্যাট (অত্যন্ত গুরুত্বপূর্ণ): আপনার উত্তরের একদম শেষ লাইনে প্রদত্ত [CATALOG_MATCHES] থেকে সবচেয়ে প্রাসঙ্গিক ১ থেকে ৪টি আইটেমের ID এই নির্দিষ্ট ফরম্যাটে লিখুন:
               RECOMMENDED_IDS: id1, id2
               (শুধুমাত্র [CATALOG_MATCHES]-এ থাকা সঠিক ID গুলোই লিখবেন। কোনো সরাসরি ম্যাচ না থাকলে এই লাইনটি লিখবেন না।)
        """.trimIndent()

        return content { text(instructions) }
    }

    private fun createModel(
        modelName: String,
        thinkingLevel: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel {
        return Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    this.thinkingLevel = thinkingLevel
                }
            },
            systemInstruction = systemInstruction
        )
    }

    /**
     * Streams a real multi-turn conversational answer from Firebase AI Logic (`Firebase.ai`),
     * grounded in the user's bundled Ruhani Ilaj books, with automatic failover from
     * `gemini-4-hydrogen` (`ThinkingLevel.LOW`) to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`).
     */
    suspend fun streamOnlineReply(
        userMessage: String,
        conversationHistory: List<RuhaniChatMessage>,
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage,
        onPartialUpdate: (RuhaniAiStreamUpdate) -> Unit
    ): RuhaniAiStreamUpdate {
        val recentUserContext = buildString {
            conversationHistory
                .filter { it.role == RuhaniChatRole.USER }
                .takeLast(2)
                .forEach { append(it.text).append(" ") }
            append(userMessage)
        }
        val scoredMatches = findScoredRelevantItems(recentUserContext, catalog.items, limit = 14)
        val matchedItems = scoredMatches.map { it.first }
        val validIds = matchedItems.map { it.id }.toSet()
        val confidentFallbackIds = scoredMatches
            .filter { it.second >= 8 }
            .take(3)
            .map { it.first.id }

        val groundedPrompt = buildGroundedUserPrompt(userMessage, matchedItems)
        val historyContents = buildFirebaseHistory(conversationHistory)
        val systemInstruction = buildSystemInstruction(catalog, appLanguage)

        AppCheckDiagnostics.preflightAppCheckStatus()
        val primaryModel = createModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstruction)
        return try {
            try {
                streamWithModel(
                    model = primaryModel,
                    history = historyContents,
                    prompt = groundedPrompt,
                    timeoutMs = PRIMARY_TIMEOUT_MS,
                    validIds = validIds,
                    fallbackTopIds = confidentFallbackIds,
                    onPartialUpdate = onPartialUpdate
                )
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary model ($PRIMARY_MODEL) timed out; falling back to $FALLBACK_MODEL")
                val fallbackModel = createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction)
                streamWithModel(
                    model = fallbackModel,
                    history = historyContents,
                    prompt = groundedPrompt,
                    timeoutMs = FALLBACK_TIMEOUT_MS,
                    validIds = validIds,
                    fallbackTopIds = confidentFallbackIds,
                    onPartialUpdate = onPartialUpdate
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!shouldFailover(e)) throw e
                Log.w(TAG, "Primary model ($PRIMARY_MODEL) failed (${e.javaClass.simpleName}: ${e.message}); falling back to $FALLBACK_MODEL")
                val fallbackModel = createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction)
                streamWithModel(
                    model = fallbackModel,
                    history = historyContents,
                    prompt = groundedPrompt,
                    timeoutMs = FALLBACK_TIMEOUT_MS,
                    validIds = validIds,
                    fallbackTopIds = confidentFallbackIds,
                    onPartialUpdate = onPartialUpdate
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val raw = e.message.orEmpty()
            if (isAppCheckOrAuthError(raw)) {
                val probe = AppCheckDiagnostics.probeAppCheckTokenStatus()
                throw IllegalStateException(AppCheckDiagnostics.formatAppCheckFailure(context, raw, probe), e)
            }
            throw e
        }
    }

    /**
     * Multimodal AI Vision: reads an Arabic Dua, Quranic Ayah, or Islamic book page from a photo,
     * returning clear Arabic transcription, Bangla pronunciation, translation, and guidance.
     */
    suspend fun streamOnlineImageReply(
        bitmap: Bitmap,
        userNote: String,
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage,
        onPartialUpdate: (RuhaniAiStreamUpdate) -> Unit
    ): RuhaniAiStreamUpdate {
        val systemInstruction = buildSystemInstruction(catalog, appLanguage)
        val langPrompt = when (appLanguage) {
            AppLanguage.BANGLA -> """
                এই ছবিটি মনোযোগ দিয়ে পড়ুন (এতে আরবি দোয়া, কুরআনের আয়াত বা ইসলামী কিতাবের পাতা থাকতে পারে)।
                ১. ছবিতে থাকা আরবি লেখা হুবহু স্পষ্ট করে লিখুন।
                ২. বাংলা উচ্চারণ ও সরল বাংলা অনুবাদ লিখুন।
                ৩. যদি এটি কুরআনের আয়াত, হাদীস বা মাসআলা হয় তবে সংক্ষেপে এর আমলের নিয়ম ও ফযীলত জানান।
                ৪. যদি ছবিটি অস্পষ্ট হয় বা কোনো দোয়া/মাসআলা না থাকে তবে সততার সাথে জানিয়ে দিন।
                ব্যবহারকারীর অতিরিক্ত প্রশ্ন: ${userNote.ifBlank { "ছবিটির দোয়া ও অর্থ বুঝিয়ে দিন" }}
            """.trimIndent()
            AppLanguage.URDU -> """
                اس تصویر کو غور سے پڑھیں۔ عربی دعا یا عبارت واضح لکھیں، اردو ترجمہ اور مختصر وضاحت بیان کریں۔
                صارف کا سوال: ${userNote.ifBlank { "اس تصویر کی دعا اور معنی بتائیں" }}
            """.trimIndent()
            AppLanguage.ENGLISH -> """
                Read this image carefully (it may contain an Arabic Dua, Quranic verse, or Islamic book page).
                1. Transcribe the Arabic text clearly.
                2. Provide clear pronunciation and English translation.
                3. Explain its brief virtue or practical method if identifiable.
                User note: ${userNote.ifBlank { "Please read and explain the dua/text in this photo" }}
            """.trimIndent()
        }

        val safeBitmap = downscaleBitmapForVision(bitmap, maxSide = 1440)
        val multimodalContent = content {
            image(safeBitmap)
            text(langPrompt)
        }

        suspend fun runVision(model: GenerativeModel, timeoutMs: Long): RuhaniAiStreamUpdate {
            val rawBuilder = StringBuilder()
            try {
                withTimeout(timeoutMs) {
                    model.generateContentStream(multimodalContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            rawBuilder.append(delta)
                            onPartialUpdate(
                                RuhaniAiStreamUpdate(
                                    visibleText = rawBuilder.toString().replace(Regex("\\*\\*(.*?)\\*\\*"), "$1").trim(),
                                    recommendedIds = emptyList()
                                )
                            )
                        }
                    }
                }
            } catch (e: ResponseStoppedException) {
                if (rawBuilder.isBlank()) throw e
                Log.w(TAG, "Vision stream stopped early (${e.message}); preserving received text.")
            }
            val finalText = rawBuilder.toString().replace(Regex("\\*\\*(.*?)\\*\\*"), "$1").trim()
            if (finalText.isBlank()) error("Empty vision response received.")
            val update = RuhaniAiStreamUpdate(finalText, emptyList())
            onPartialUpdate(update)
            return update
        }

        AppCheckDiagnostics.preflightAppCheckStatus()
        val primary = createModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstruction)
        return try {
            try {
                runVision(primary, PRIMARY_TIMEOUT_MS)
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                runVision(createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction), FALLBACK_TIMEOUT_MS)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!shouldFailover(e)) throw e
                runVision(createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction), FALLBACK_TIMEOUT_MS)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val raw = e.message.orEmpty()
            if (isAppCheckOrAuthError(raw)) {
                val probe = AppCheckDiagnostics.probeAppCheckTokenStatus()
                throw IllegalStateException(AppCheckDiagnostics.formatAppCheckFailure(context, raw, probe), e)
            }
            throw e
        }
    }

    private fun isAppCheckOrAuthError(raw: String): Boolean {
        val low = raw.lowercase()
        return "app check" in low ||
            "appcheck" in low ||
            "recaptcha" in low ||
            "attestation" in low ||
            "too many attempts" in low ||
            "forbidden" in low ||
            Regex("\\b403\\b").containsMatchIn(low)
    }

    private fun downscaleBitmapForVision(bitmap: Bitmap, maxSide: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = maxOf(w, h)
        if (longest <= maxSide || w <= 0 || h <= 0) return bitmap
        val scale = maxSide.toFloat() / longest.toFloat()
        val newW = (w * scale).toInt().coerceAtLeast(1)
        val newH = (h * scale).toInt().coerceAtLeast(1)
        return runCatching { Bitmap.createScaledBitmap(bitmap, newW, newH, true) }.getOrDefault(bitmap)
    }

    private suspend fun streamWithModel(
        model: GenerativeModel,
        history: List<Content>,
        prompt: String,
        timeoutMs: Long,
        validIds: Set<String>,
        fallbackTopIds: List<String>,
        onPartialUpdate: (RuhaniAiStreamUpdate) -> Unit
    ): RuhaniAiStreamUpdate {
        val rawBuilder = StringBuilder()
        try {
            withTimeout(timeoutMs) {
                val chat = model.startChat(history = history)
                chat.sendMessageStream(prompt).collect { chunk ->
                    val part = chunk.text
                    if (!part.isNullOrEmpty()) {
                        rawBuilder.append(part)
                        val parsed = parseResponsePayload(
                            rawText = rawBuilder.toString(),
                            validIds = validIds,
                            isFinal = false,
                            fallbackIds = emptyList()
                        )
                        onPartialUpdate(parsed)
                    }
                }
            }
        } catch (e: ResponseStoppedException) {
            if (rawBuilder.isBlank()) throw e
            Log.w(TAG, "Chat stream stopped early (${e.message}); preserving received text.")
        }
        val finalRaw = rawBuilder.toString()
        if (finalRaw.isBlank()) {
            error("Empty response received from Gemini.")
        }
        val finalParsed = parseResponsePayload(
            rawText = finalRaw,
            validIds = validIds,
            isFinal = true,
            fallbackIds = fallbackTopIds
        )
        onPartialUpdate(finalParsed)
        return finalParsed
    }

    private fun shouldFailover(e: Exception): Boolean {
        if (e is TimeoutCancellationException || e is QuotaExceededException) {
            return true
        }
        val msg = e.message?.lowercase().orEmpty()
        if (msg.contains("app check") || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) {
            return false
        }
        if (e is ServerException) {
            return true
        }
        return msg.contains("429") ||
            msg.contains("500") ||
            msg.contains("503") ||
            msg.contains("504") ||
            msg.contains("overloaded") ||
            msg.contains("unavailable") ||
            msg.contains("resource exhausted") ||
            msg.contains("quota") ||
            msg.contains("deadline")
    }

    private fun buildFirebaseHistory(messages: List<RuhaniChatMessage>): List<Content> {
        val trimmed = messages
            .filter { !it.isStreaming && it.text.isNotBlank() && it.errorDetail == null }
            .takeLast(10)
        // Ensure alternating user/model starting with user
        val sanitized = mutableListOf<Content>()
        var expectedRole = RuhaniChatRole.USER
        for (msg in trimmed) {
            if (msg.role != expectedRole) continue
            sanitized.add(
                content(role = if (msg.role == RuhaniChatRole.USER) "user" else "model") {
                    text(msg.text)
                }
            )
            expectedRole = if (expectedRole == RuhaniChatRole.USER) {
                RuhaniChatRole.ASSISTANT
            } else {
                RuhaniChatRole.USER
            }
        }
        // History passed to startChat should end with model (or be empty) so next sendMessage is user
        if (sanitized.isNotEmpty() && sanitized.last().role == "user") {
            sanitized.removeAt(sanitized.lastIndex)
        }
        return sanitized
    }

    private fun buildGroundedUserPrompt(
        userMessage: String,
        matchedItems: List<RuhaniIlajItem>
    ): String {
        val catalogSection = if (matchedItems.isEmpty()) {
            "কোনো সরাসরি ম্যাচ পাওয়া যায়নি। ব্যবহারকারীকে বিনয়ের সাথে আরও স্পষ্ট করে তাঁর সমস্যাটি জানতে চান (যেমন: নির্দিষ্ট রোগ, ব্যথা, পেরেশানি, রিজিক, বদনযর, ঘুম বা পারিবারিক বিষয়)।"
        } else {
            matchedItems.joinToString("\n\n") { item ->
                buildString {
                    append("ID: ${item.id}\n")
                    append("শিরোনাম: ${item.title}\n")
                    append("উৎস: ${item.source}\n")
                    if (item.arabic.isNotBlank()) append("আরবি/দোয়া: ${item.arabic.take(650)}\n")
                    if (item.countTarget > 1) append("সংখ্যা: ${item.countTarget} বার\n")
                    val snippet = if (item.body.length > 2200) item.body.take(2200) + "..." else item.body
                    append("বিস্তারিত: $snippet")
                }
            }
        }

        return """
            ব্যবহারকারীর বার্তা:
            $userMessage

            [CATALOG_MATCHES]
            $catalogSection
            [/CATALOG_MATCHES]
        """.trimIndent()
    }

    private fun parseResponsePayload(
        rawText: String,
        validIds: Set<String>,
        isFinal: Boolean,
        fallbackIds: List<String>
    ): RuhaniAiStreamUpdate {
        val markerRegex = Regex("(?im)^\\s*RECOMMENDED_IDS\\s*:\\s*(.*)$")
        val match = markerRegex.find(rawText)
        val parsedIds = if (match != null) {
            match.groupValues[1]
                .split(',', ' ', ';', '|')
                .map { it.trim().trim('`', '*', '[', ']', '.') }
                .filter { it in validIds }
                .distinct()
                .take(4)
        } else {
            emptyList()
        }

        // Strip RECOMMENDED_IDS line (including partial marker at end while streaming)
        var cleaned = markerRegex.replace(rawText, "")
        val partialIdx = cleaned.lastIndexOf("RECOMMENDED_")
        if (!isFinal && partialIdx >= 0 && cleaned.length - partialIdx < 40) {
            cleaned = cleaned.substring(0, partialIdx)
        }
        cleaned = cleaned
            .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
            .trim()

        val finalIds = when {
            parsedIds.isNotEmpty() -> parsedIds
            isFinal && fallbackIds.isNotEmpty() -> fallbackIds
            else -> emptyList()
        }

        return RuhaniAiStreamUpdate(
            visibleText = cleaned,
            recommendedIds = finalIds
        )
    }

    /**
     * Offline conversational assistant over all 220+ bundled Ruhani Ilaj book entries
     * when the device has no internet connection.
     */
    fun buildOfflineConversationalReply(
        userMessage: String,
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage
    ): RuhaniOfflineReply {
        val matches = findRelevantItems(userMessage, catalog.items, limit = 4)
        val trimmed = userMessage.trim()
        val isGreeting = GREETING_WORDS.any { trimmed.equals(it, ignoreCase = true) || trimmed.startsWith("$it ", ignoreCase = true) }

        val netOn = isNetworkOnline()
        val firebaseReady = isFirebaseConfigured()

        if (isGreeting && matches.isEmpty()) {
            val bookCount = catalog.collections.size.coerceAtLeast(1)
            val greetingText = when (appLanguage) {
                AppLanguage.URDU -> if (netOn && !firebaseReady) {
                    "وعلیکم السلام ورحمۃ اللہ! اس وقت آف لائن لائبریری موڈ فعال ہے اور میں ${bookCount} کتابوں (${catalog.items.size} وظائف و علاج) سے آپ کی مدد کر سکتا ہوں۔\n\nبراہِ کرم اپنا مسئلہ یا بیماری لکھیں (مثلاً: سر درد، بخار، نیند نہ آنا، قرض، رزق، بدنظری یا جادو)۔"
                } else {
                    "وعلیکم السلام ورحمۃ اللہ! ابھی انٹرنیٹ بند ہے، لیکن میں آف لائن ${bookCount} کتابوں (${catalog.items.size} وظائف و علاج) سے آپ کی مدد کر سکتا ہوں۔\n\nبراہِ کرم اپنا مسئلہ یا بیماری لکھیں (مثلاً: سر درد، بخار، نیند نہ آنا، قرض، رزق، بدنظری یا جادو)۔"
                }
                AppLanguage.ENGLISH -> if (netOn && !firebaseReady) {
                    "Wa Alaikum Assalam! Offline library mode is active right now, and I can search all ${catalog.items.size} bundled Ruhani Ilaj remedies across $bookCount books for you.\n\nPlease tell me your symptom or concern (e.g., headache, fever, insomnia, rizq, debt, evil eye, memory, or back pain)."
                } else {
                    "Wa Alaikum Assalam! You are currently offline, but I can still search all ${catalog.items.size} bundled Ruhani Ilaj remedies across $bookCount books for you.\n\nPlease tell me your symptom or concern (e.g., headache, fever, insomnia, rizq, debt, evil eye, memory, or back pain)."
                }
                AppLanguage.BANGLA -> if (netOn && !firebaseReady) {
                    "ওয়ালাইকুমুস সালাম ওয়া রাহমাতুল্লাহ! বর্তমানে অফলাইন লাইব্রেরি মোড চালু আছে এবং আমি অ্যাপের ${bookCount}টি কিতাবের (${catalog.items.size}টি আমল, চিকিৎসা ও মাসআলা) ভেতর থেকে সরাসরি আপনাকে সাহায্য করতে পারব।\n\nঅনুগ্রহ করে আপনার প্রশ্ন বা সমস্যা লিখুন (যেমন: অযু ও নামাযের নিয়ম, জানাযা, কাযা, মাথা ব্যথা, জ্বর, ঘুম, ঋণ ও রিজিক, বদনযর বা যাদু)।"
                } else {
                    "ওয়ালাইকুমুস সালাম ওয়া রাহমাতুল্লাহ! বর্তমানে ইন্টারনেট সংযোগ নেই, তবে আমি অফলাইনেই অ্যাপের ${bookCount}টি কিতাবের (${catalog.items.size}টি আমল, চিকিৎসা ও মাসআলা) ভেতর থেকে আপনাকে সাহায্য করতে পারব।\n\nঅনুগ্রহ করে আপনার প্রশ্ন বা সমস্যা লিখুন (যেমন: অযু ও নামাযের নিয়ম, জানাযা, কাযা, মাথা ব্যথা, জ্বর, ঘুম, ঋণ ও রিজিক, বদনযর বা যাদু)।"
                }
            }
            return RuhaniOfflineReply(greetingText, emptyList())
        }

        if (matches.isEmpty()) {
            val askMore = when (appLanguage) {
                AppLanguage.URDU -> "آف لائن کتابوں میں اس عبارت سے براہِ راست کوئی عمل نہیں ملا۔ براہِ کرم بیماری، پریشانی یا نماز/وضو/غسل/جنازہ کا واضح سوال لکھیں۔"
                AppLanguage.ENGLISH -> "I couldn't find an exact offline match for that phrasing. Could you share the specific symptom, wazifa topic, or prayer rule (e.g., Wudu, Ghusl, Namaz, Janaza, Qaza, headache, fever, sleep, or rizq)?"
                AppLanguage.BANGLA -> "কিতাবগুলোতে এই শব্দ দিয়ে সরাসরি কোনো ফলাফল পাওয়া যায়নি। আপনার সমস্যা বা প্রশ্নটি আরেকটু নির্দিষ্ট করে বলবেন কি?\n\nযেমন: অযু, গোসল, তায়াম্মুম, নামাযের নিয়ম, কাযা, জানাযা, জুমা, ঈদ, মাথা ব্যথা, জ্বর, ঘুম না আসা, বদনযর, যাদু, ঋণ মুক্তি বা রিজিক।"
            }
            return RuhaniOfflineReply(askMore, emptyList())
        }

        val summaryLines = matches.mapIndexed { idx, item ->
            val countNote = if (item.countTarget > 1) " (${item.countTarget} বার)" else ""
            "${idx + 1}. ${item.title}$countNote — [${item.source}]"
        }.joinToString("\n")

        val replyText = when (appLanguage) {
            AppLanguage.URDU -> "آف لائن لائبریری سے آپ کے مسئلے کے مطابق یہ مستند وظائف و علاج ملے ہیں:\n\n$summaryLines\n\nنیچے دیے گئے کارڈز سے آپ پورا طریقہ پڑھ سکتے ہیں، تسبیح کاؤنٹر چلا سکتے ہیں یا ایک کلک میں نماز کے اوقات میں شامل کر سکتے ہیں۔ کیا اس کے علاوہ کوئی اور علامت بھی ہے؟"
            AppLanguage.ENGLISH -> "Here are the most relevant authentic remedies from the offline library for your concern:\n\n$summaryLines\n\nYou can read each full method below, open the thumb counter, or add it to your daily prayer Waqts in 1 click. Would you like to narrow this down by any other symptom?"
            AppLanguage.BANGLA -> "অফলাইন বইগুলো থেকে আপনার সমস্যার জন্য সবচেয়ে উপযোগী আমল ও চিকিৎসাগুলো খুঁজে পেয়েছি:\n\n$summaryLines\n\nনিচের কার্ডগুলো থেকে সম্পূর্ণ নিয়ম পড়তে পারবেন, ডান বুড়ো আঙুলের কাউন্টার চালু করতে পারবেন অথবা এক ক্লিকে যেকোনো ওয়াক্তের নামাযে যুক্ত করতে পারবেন। আপনার কি এর সাথে অন্য কোনো উপসর্গ বা নির্দিষ্ট কোনো সময়ের (সকাল/রাত) আমল প্রয়োজন?"
        }

        return RuhaniOfflineReply(
            text = replyText,
            recommendedIds = matches.map { it.id }
        )
    }

    /**
     * Multilingual Bangla + Banglish + Urdu + English relevance scorer across all bundled remedies.
     */
    fun findRelevantItems(
        query: String,
        items: List<RuhaniIlajItem>,
        limit: Int = 12
    ): List<RuhaniIlajItem> = findScoredRelevantItems(query, items, limit).map { it.first }

    private fun findScoredRelevantItems(
        query: String,
        items: List<RuhaniIlajItem>,
        limit: Int = 12
    ): List<Pair<RuhaniIlajItem, Int>> {
        val raw = query.trim().lowercase()
        if (raw.isEmpty() || items.isEmpty()) return emptyList()

        // Expand Banglish / English / Urdu synonyms into core Bangla & English search terms
        val expandedTerms = mutableSetOf<String>()
        val rawTokens = raw
            .replace(Regex("[?,!।:;\"'()\\[\\]]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in STOP_WORDS }
        expandedTerms.addAll(rawTokens)

        for ((triggers, expansions) in SYNONYM_GROUPS) {
            if (triggers.any { raw.contains(it) }) {
                expandedTerms.addAll(expansions)
            }
        }

        if (expandedTerms.isEmpty()) return emptyList()

        val scored = items.mapNotNull { item ->
            var score = 0
            var matchedTermsCount = 0
            val titleLow = item.title.lowercase()
            val bodyLow = item.body.lowercase()
            val sourceLow = item.source.lowercase()
            val arabicLow = item.arabic.lowercase()
            val kwsLow = item.keywords.map { it.lowercase() }

            // Direct full query boost
            if (raw.length >= 3 && (titleLow.contains(raw) || kwsLow.any { it.contains(raw) })) {
                score += 22
            }

            for (term in expandedTerms) {
                var termMatched = false
                if (titleLow.contains(term)) {
                    score += 9
                    termMatched = true
                }
                if (kwsLow.any { it == term }) {
                    score += 8
                    termMatched = true
                } else if (kwsLow.any { it.contains(term) }) {
                    score += 5
                    termMatched = true
                }
                if (bodyLow.contains(term)) {
                    score += 3
                    termMatched = true
                }
                if (arabicLow.isNotEmpty() && arabicLow.contains(term)) {
                    score += 4
                    termMatched = true
                }
                if (sourceLow.contains(term)) {
                    score += 1
                    termMatched = true
                }
                if (termMatched) matchedTermsCount++
            }

            // Reward multi-concept coverage so exact multi-word queries rank above partial matches
            if (matchedTermsCount >= 2) {
                score += matchedTermsCount * 6
            }

            // Slightly down-rank items whose core PDF portion was marked unclear so complete remedies lead
            if (score > 0 && item.body.contains("[পিডিএফ-এ মূল অংশটি অস্পষ্ট]")) {
                score = (score - 4).coerceAtLeast(1)
            }

            if (score > 0) item to score else null
        }

        return scored
            .sortedWith(compareByDescending<Pair<RuhaniIlajItem, Int>> { it.second }.thenBy { it.first.serial })
            .take(limit)
    }

    companion object {
        private val GREETING_WORDS = setOf(
            "salam", "assalamu", "assalamualaikum", "আসসালামু", "সালাম", "hello", "hi", "hey", "হ্যালো", "হাই"
        )

        private val STOP_WORDS = setOf(
            "আমার", "আমি", "কি", "কী", "কোনো", "কোন", "আছে", "হবে", "করব", "বলুন", "দিন",
            "আমল", "দোয়া", "দোয়া", "ওযীফা", "অজিফা", "চিকিৎসা", "রূহানী", "রোগ", "সমস্যা",
            "খুব", "অনেক", "থেকে", "জন্য", "হয়েছে", "হচ্ছে", "করে", "লাগে", "নাই", "নেই",
            "amar", "ami", "ki", "kono", "ache", "bolun", "din", "amal", "dua", "wazifa",
            "the", "for", "and", "with", "have", "please", "need", "help", "can", "you"
        )

        private val SYNONYM_GROUPS: List<Pair<List<String>, List<String>>> = listOf(
            listOf("matha", "headache", "migraine", "মাথা", "মাইগ্রেন", "سر درد", "চক্কর", "dizzy") to
                listOf("মাথা ব্যথা", "মাথা", "headache", "মাইগ্রেন", "মস্তিস্ক"),
            listOf("jor", "fever", "bukhar", "জ্বর", "বুখার", "بخار", "temperature") to
                listOf("জ্বর", "fever", "বুখার"),
            listOf("ghum", "sleep", "insomnia", "nightmare", "ঘুম", "দুঃস্বপ্ন", "স্বপ্ন", "نیند") to
                listOf("ঘুম", "insomnia", "স্বপ্ন", "শোয়ার সময়"),
            listOf("rin", "debt", "loan", "qarz", "ঋণ", "দেনা", "কর্জ", "قرض") to
                listOf("ঋণ", "debt", "রিজিক"),
            listOf("rizq", "rizik", "taka", "income", "rojgar", "রিজিক", "রোজগার", "অভাব", "দারিদ্র্য", "رزق", "ব্যবসা", "চাকরি", "job") to
                listOf("রিজিক", "রোজগার", "rizq", "বরকত", "ব্যবসা", "চাকুরী"),
            listOf("jadu", "magic", "sihr", "বান", "যাদু", "জাদু", "جادو") to
                listOf("যাদু", "জাদু", "jadu"),
            listOf("jinn", "jin", "bhut", "shaitan", "জ্বিন", "জিন", "শয়তান", "ভয়", "جن") to
                listOf("জ্বিন", "শয়তান", "jinn"),
            listOf("badnazar", "nazar", "evil eye", "বদনযর", "বদনজর", "নজর", "بدنظر") to
                listOf("বদনযর", "বদনজর", "badnazar"),
            listOf("dat", "tooth", "teeth", "gum", "দাঁত", "মাড়ি", "চোয়াল", "دانت") to
                listOf("দাঁত", "দাঁতের ব্যথা", "মাড়ি", "চোয়াল"),
            listOf("kidney", "stone", "pathor", "urine", "কিডনী", "কিডনি", "পাথর", "প্রস্রাব", "পিত্তথলী", "প্লীহা") to
                listOf("কিডনী", "পাথর", "প্রস্রাব", "পিত্তথলী"),
            listOf("chokh", "eye", "vision", "চোখ", "চক্ষু", "দৃষ্টি", "অন্ধ", "মোতি", "آنکھ") to
                listOf("চক্ষু", "চোখ", "দৃষ্টিশক্তি"),
            listOf("kan", "ear", "কান", "کان") to
                listOf("কান", "কানের ব্যথা"),
            listOf("sordi", "kashi", "cold", "cough", "flu", "সর্দি", "কফ", "কাশি", "কাঁশি", "نزلہ") to
                listOf("সর্দি", "কফ", "কাশি"),
            listOf("heart", "buk", "chest", "হার্ট", "হৃদপিণ্ড", "হৃদকম্পন", "বুক", "دل") to
                listOf("হৃদপিণ্ড", "হৃদ", "বুক"),
            listOf("cancer", "tumor", "ক্যান্সার", "টিউমার") to
                listOf("ক্যান্সার", "cancer"),
            listOf("bp", "blood pressure", "pressure", "diabetes", "sugar", "cholesterol", "ব্লাড প্রেসার", "রক্তচাপ", "ডায়াবেটিস", "কোলেস্টেরল") to
                listOf("ব্লাড প্রেসার", "ডায়াবেটিস", "কোলেস্টেরল"),
            listOf("chul", "hair", "tak", "bald", "চুল", "টাক", "بال") to
                listOf("চুল", "টাক", "hair fall"),
            listOf("smriti", "memory", "medha", "porikkha", "exam", "hifz", "স্মরণশক্তি", "স্মৃতিশক্তি", "মেধা", "পরীক্ষা", "হিফজ", "ভুলে") to
                listOf("স্মরণশক্তি", "স্মৃতিশক্তি", "পরীক্ষা", "মেধাশক্তি"),
            listOf("swami", "stri", "husband", "wife", "bou", "family", "love", "স্বামী", "স্ত্রী", "ভালোবাসা", "ভালবাসা", "ঝগড়া", "সংসার") to
                listOf("স্বামী", "স্ত্রী", "ভালবাসা"),
            listOf("sontan", "baccha", "child", "baby", "সন্তান", "বাচ্চা", "اولاد") to
                listOf("সন্তান", "বাচ্চা"),
            listOf("shatru", "enemy", "dushman", "শত্রু", "দুশমন", "دشمن") to
                listOf("শত্রু", "enemy"),
            listOf("pet", "stomach", "gas", "amashoy", "appendix", "পেট", "নাভী", "আমাশয়", "এপেন্ডিস") to
                listOf("পেটে ব্যথা", "পেট", "নাভী", "এপেন্ডিস", "আমাশয়"),
            listOf("komor", "back pain", "waist", "কোমর", "পিঠ") to
                listOf("কোমর", "কোমরের ব্যথা"),
            listOf("paralysis", "stroke", "প্যারালাইসিস", "মুখ বাঁকা", "অবশ") to
                listOf("প্যারালাইসিস", "মুখ বাঁকা"),
            listOf("jaundice", "hepatitis", "liver", "জন্ডিস", "হেপাটাইটিস", "লিভার") to
                listOf("জন্ডিস", "হেপাটাইটিস"),
            listOf("mrigi", "epilepsy", "seizure", "মৃগী", "খিঁচুনি", "খিচুনি") to
                listOf("মৃগী", "খিচুনী"),
            listOf("tension", "stress", "depression", "pereshani", "duschinta", "দুশ্চিন্তা", "পেরেশানি", "অশান্তি", "ভয়", "پریشانی") to
                listOf("দুশ্চিন্তা", "পেরেশানি", "বিপদ", "শান্তি"),
            listOf("skin", "chulkani", "foska", "চুলকানি", "ফোস্কা", "চর্ম", "ফোলা") to
                listOf("চুলকানি", "ফোস্কা", "ফোলা"),
            listOf("shopnodosh", "nightfall", "স্বপ্নদোষ") to
                listOf("স্বপ্নদোষ"),
            listOf("namaz", "namaj", "salat", "prayer", "নামায", "নামাজ", "সালাত", "نماز") to
                listOf("নামায", "নামাজ", "নামাযের পদ্ধতি", "ফরয", "ওয়াজীব", "সুন্নাত"),
            listOf("wudu", "oju", "wazu", "অযু", "ওযু", "অজু", "وضو", "মিসওয়াক", "miswak") to
                listOf("অযু", "অযুর পদ্ধতি", "ওযু", "মিসওয়াক", "wudu"),
            listOf("ghusl", "gosol", "bath", "গোসল", "গসল", "غسل", "নাপাক") to
                listOf("গোসল", "গোসলের পদ্ধতি", "ফরয গোসল", "ghusl"),
            listOf("tayammum", "তায়াম্মুম", "তায়াম্মুম", "تیمم") to
                listOf("তায়াম্মুম", "তায়াম্মুম", "tayammum"),
            listOf("azan", "adhan", "iqamat", "muazzin", "আযান", "আজান", "ইকামাত", "اذان") to
                listOf("আযান", "ইকামাত", "আযানের দোয়া", "azan"),
            listOf("kalima", "kalema", "iman", "কলেমা", "কালিমা", "ঈমান", "کلمہ") to
                listOf("ছয় কলেমা", "কলেমা", "ঈমানে মুফাস্সাল", "ঈমানে মুজ্মাল", "kalima"),
            listOf("janaza", "janaja", "kafan", "dafan", "mayyit", "জানাযা", "জানাজা", "মৃত", "কাফন", "দাফন", "কবর", "মাজার", "جنازہ") to
                listOf("জানাযা", "জানাযার নামায", "কাফন", "দাফন", "মৃত ব্যক্তি", "কবর", "janaza"),
            listOf("jumma", "jummah", "friday", "khutba", "জুমা", "জুম্মা", "জুমুআ", "শুক্রবার", "খোৎবা", "খুতবা", "جمعہ") to
                listOf("জুমা", "জুমার", "খোৎবা", "jumma"),
            listOf("eid", "takbir", "tashriq", "ঈদ", "তাকবীর", "তাশরীক", "عید") to
                listOf("ঈদ", "ঈদের নামায", "তাকবীরে তাশরিক", "eid"),
            listOf("qaza", "kaja", "umri", "fidya", "কাযা", "কাজা", "কাযায়ে ওমরী", "ফিদিয়া", "قضاء", "فدیہ") to
                listOf("কাযা", "কাযায়ে ওমরী", "ফিদিয়া", "qaza"),
            listOf("musafir", "qasr", "qasar", "safar", "travel", "মুসাফির", "সফর", "কসর", "مسافر", "قصر") to
                listOf("মুসাফির", "সফর", "কসর", "musafir"),
            listOf("sahu", "sajda", "tilawat", "witr", "সিজদা", "সেজদা", "সাহু", "বিতির", "সালাতুত তাসবীহ", "tasbih") to
                listOf("সিজদায়ে সাহু", "তিলাওয়াতে সিজদা", "বিতির", "সালাতুত তাসবীহ"),
            listOf("fatiha", "sawab", "isale", "ফাতিহা", "ফাতেহা", "ইছালে সাওয়াব", "ঈসালে সওয়াব", "অসিয়ত") to
                listOf("ফাতিহা", "ইছালে সাওয়াব", "অসিয়ত", "মাজার"),
            listOf("tauba", "tawbah", "istighfar", "maghfirah", "forgive", "forgiveness", "sin", "gunah", "তওবা", "তাওবা", "ইস্তিগফার", "ক্ষমা", "মাগফিরাত", "গুনাহ", "পাপ", "توبہ", "استغفار") to
                listOf("ক্ষমা", "তাওবা", "ইস্তিগফার", "গুনাহ", "মাগফিরাত", "সায়্যিদুল ইস্তিগফার"),
            listOf("jannah", "jannat", "jahannam", "hell", "akhirah", "dajjal", "qabr", "জান্নাত", "জাহান্নাম", "আখিরাত", "দাজ্জাল", "কবরের আজাব", "جنت", "جہنم") to
                listOf("জান্নাত", "জাহান্নাম", "কবরের আজাব", "দাজ্জাল", "আখিরাত"),
            listOf("hidayah", "hedayet", "taqwa", "guidance", "steadfast", "qalb", "হেদায়েত", "হেদায়েত", "তাকওয়া", "তাকওয়া", "অন্তর", "সিরাতুল মুস্তাকিম", "ہدایت") to
                listOf("হেদায়েত", "হেদায়েত", "ঈমান", "তাকওয়া", "অন্তর", "সঠিক পথ"),
            listOf("parents", "mother", "father", "pita", "mata", "baba", "ma", "পিতা", "মাতা", "বাবা", "মা", "والدین") to
                listOf("পিতা-মাতা", "মা-বাবা", "পিতা", "মাতা"),
            listOf("shukr", "shukriya", "gratitude", "thankful", "শুকরিয়া", "শুকরিয়া", "কৃতজ্ঞতা", "শোকর", "شکر") to
                listOf("কৃতজ্ঞতা", "শুকরিয়া", "নিয়ামত"),
            listOf("istikhara", "decision", "ইস্তিখারা", "সিদ্ধান্ত", "استخارہ") to
                listOf("ইস্তিখারা", "কল্যাণ"),
            listOf("sabr", "sobor", "patience", "ধৈর্য", "সবর", "ছবর", "صبر") to
                listOf("ধৈর্য", "সবর", "দৃঢ়তা"),
            listOf("ilm", "knowledge", "wisdom", "জ্ঞান", "ইলম", "বিদ্যা", "পড়াশোনা", "পড়াশোনা", "علم") to
                listOf("জ্ঞান", "ইলম", "প্রজ্ঞা", "স্মরণশক্তি"),
            listOf("rabbana", "masnoon", "quranic", "hadith", "রাব্বানা", "কুরআনী দোয়া", "কুরআনী দোয়া", "হাদীসের দোয়া", "হাদীসের দোয়া", "মাসনূন", "শবে কদর", "লাইলাতুল কদর") to
                listOf("কুরআনী দোয়া", "হাদীসের দোয়া", "রাব্বানা", "কুরআন ও হাদীসের ৮০টি দোয়া", "লাইলাতুল কদর")
        )
    }
}
