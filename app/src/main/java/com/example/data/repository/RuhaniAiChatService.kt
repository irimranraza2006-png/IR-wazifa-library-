package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.AppCheckDiagnostics
import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniAiResponseStyle
import com.example.data.model.RuhaniChatMessage
import com.example.data.model.RuhaniChatRole
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.RuhaniIlajCatalog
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
    val recommendedIds: List<String>,
    val followUpSuggestions: List<String> = emptyList()
)

data class RuhaniOfflineReply(
    val text: String,
    val recommendedIds: List<String>,
    val followUpSuggestions: List<String> = emptyList()
)

private enum class UserQueryIntent {
    PURE_SALAM,
    CASUAL_GREETING,
    REAL_QUERY
}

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

    private fun classifyIntent(rawMessage: String): Pair<UserQueryIntent, Boolean> {
        val trimmed = rawMessage.trim()
        val normalized = normalizeSearchText(trimmed)
        val hasSalam = SALAM_OPENERS.any { opener ->
            normalized == opener ||
                normalized.startsWith("$opener ") ||
                normalized.startsWith("$opener,") ||
                normalized.startsWith("$opener।") ||
                normalized.startsWith("$opener!") ||
                normalized.contains("assalamu") ||
                normalized.contains("আসসালামু") ||
                normalized.contains("السلام")
        }

        // Strip known greeting/courtesy words and see if any real topic/question remains
        var remainder = normalized
            .replace(Regex("[?,!।:;'\"()\\[\\]\\-]+"), " ")
        for (phrase in GREETING_STRIP_PHRASES) {
            remainder = remainder.replace(phrase, " ")
        }
        val remainingTokens = remainder.split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in GREETING_FILLER_TOKENS }

        if (remainingTokens.isEmpty()) {
            return if (hasSalam) {
                UserQueryIntent.PURE_SALAM to true
            } else {
                UserQueryIntent.CASUAL_GREETING to false
            }
        }
        return UserQueryIntent.REAL_QUERY to hasSalam
    }

    private fun buildGreetingReply(
        intent: UserQueryIntent,
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage
    ): RuhaniAiStreamUpdate {
        val bookCount = catalog.collections.size.coerceAtLeast(1)
        val itemCount = catalog.items.size
        val text = when (intent) {
            UserQueryIntent.PURE_SALAM -> when (appLanguage) {
                AppLanguage.URDU -> "وعلیکم السلام ورحمۃ اللہ وبرکاتہ!\n\nمیں آپ کا روحانی AI مددگار ہوں۔ آپ دعا، وظیفہ، بیماری یا نماز و مسائل کے متعلق اپنا سوال پوچھ سکتے ہیں ($bookCount کتابوں کے $itemCount مستند اعمال میں سے مدد کروں گا)۔"
                AppLanguage.ENGLISH -> "Wa Alaikum Assalam Wa Rahmatullahi Wa Barakatuh!\n\nI am your Ruhani AI Helper. Ask me directly about any dua, wazifa, ailment remedy, or Hanafi prayer ruling across $bookCount books ($itemCount entries)."
                AppLanguage.BANGLA -> "ওয়ালাইকুমুস সালাম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু!\n\nআমি আপনার রূহানী এআই সহায়ক। যেকোনো দোয়া, ওযীফা, রোগমুক্তির আমল বা নামায-মাসআলা সরাসরি জিজ্ঞাসা করুন — অ্যাপের ${bookCount}টি কিতাবের ${itemCount}টি আমল ও তথ্য যাচাই করে সাহায্য করব।"
            }
            else -> when (appLanguage) {
                AppLanguage.URDU -> "السلام علیکم ورحمۃ اللہ! الحمدللہ، میں بالکل ٹھیک ہوں۔\n\nآپ اپنا سوال لکھیں — دعا، وظیفہ، جسمانی/روحانی علاج یا نماز و وضو کا مسئلہ پوچھ سکتے ہیں۔"
                AppLanguage.ENGLISH -> "Assalamu Alaikum! Alhamdulillah, I am ready to help.\n\nPlease write your specific question about any dua, wazifa, spiritual/physical remedy, or Hanafi ruling."
                AppLanguage.BANGLA -> "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ! আলহামদুলিল্লাহ, আমি ভালো আছি।\n\nআপনার নির্দিষ্ট প্রশ্নটি লিখুন — দোয়া, ওযীফা, রোগের রূহানী চিকিৎসা কিংবা অযু-নামায-মাসায়েল সম্পর্কে সরাসরি জিজ্ঞাসা করতে পারেন।"
            }
        }
        val suggestions = defaultTopicFollowUps(query = "", lang = appLanguage)
        return RuhaniAiStreamUpdate(
            visibleText = text,
            recommendedIds = emptyList(),
            followUpSuggestions = suggestions
        )
    }

    private fun buildSystemInstruction(
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage,
        responseStyle: RuhaniAiResponseStyle,
        userOpenedWithSalam: Boolean
    ): Content {
        val defaultLangName = when (appLanguage) {
            AppLanguage.BANGLA -> "সাবলীল, বিশুদ্ধ ও আদবসম্মত বাংলা"
            AppLanguage.URDU -> "شائستہ اور اسلامی آداب کے مطابق اردو"
            AppLanguage.ENGLISH -> "clear, polite, authentic English"
        }

        val greetingRule = if (userOpenedWithSalam) {
            "ব্যবহারকারী সালাম দিয়েছেন; কেবল প্রথম এক লাইনে 'ওয়ালাইকুমুস সালাম।' বলেই সরাসরি তাঁর মূল প্রশ্নের উত্তরে চলে যান।"
        } else {
            "কঠোর নিয়ম: ব্যবহারকারী সালাম দেননি। তাই উত্তরের শুরুতে বা মাঝে নিজে থেকে কোনো 'আসসালামু আলাইকুম' বা 'ওয়ালাইকুমুস সালাম' বলবেন না — সরাসরি মূল উত্তর দিয়ে শুরু করুন।"
        }

        val styleRule = when (responseStyle) {
            RuhaniAiResponseStyle.CONCISE -> """
                উত্তর দেওয়ার ধরন (সংক্ষিপ্ত মোড):
                - সর্বোচ্চ ৪-৬টি সংক্ষিপ্ত পয়েন্টে একদম কাজের উত্তর দিন।
                - আরবি দোয়া থাকলে সেটি আলাদা এক লাইনে রাখুন, তার নিচে 'উচ্চারণ:' ও 'অর্থ:' সংক্ষেপে দিন।
                - শেষে '📚 সূত্র:' দিন। অপ্রয়োজনীয় ভূমিকা একদমই লিখবেন না।
            """.trimIndent()
            RuhaniAiResponseStyle.DETAILED -> """
                উত্তর দেওয়ার ধরন (বিস্তারিত মাসআলা ও সূত্র মোড):
                - '🎯 মূল উত্তর:' দিয়ে সরাসরি প্রশ্নের উত্তর শুরু করুন।
                - '📖 আরবি দোয়া / আয়াত:' (প্রযোজ্য হলে) pure Arabic-এ আলাদা লাইনে লিখুন, এরপর আলাদা লাইনে 'উচ্চারণ:' ও 'অর্থ:' দিন।
                - '📿 বিস্তারিত নিয়ম ও মাসআলা:' অংশে ধাপে ধাপে হানাফী ফিকহের ফরয, ওয়াজিব, সুন্নাত, সংখ্যা ও সময় উল্লেখ করুন।
                - '📚 নির্ভরযোগ্য সূত্র:' অংশে কিতাব, সূরা-আয়াত বা হাদীস গ্রন্থের নাম উল্লেখ করুন।
            """.trimIndent()
            RuhaniAiResponseStyle.BALANCED -> """
                উত্তর দেওয়ার ধরন (রূহানী কার্ড স্টাইল — সহজ, সুন্দর ও ইউনিক):
                - '🎯 মূল উত্তর:' — প্রথম ১-২ বাক্যেই ব্যবহারকারীর আসল প্রশ্নের স্পষ্ট ও সরাসরি জবাব দিন।
                - প্রাসঙ্গিক আরবি দোয়া/আয়াত থাকলে সেটি আলাদা একটি স্বতন্ত্র লাইনে শুধু আরবি টেক্সট হিসেবে লিখুন (যাতে অ্যাপটি সুন্দর আরবি বক্সে দেখাতে পারে), এবং তার পরের লাইনগুলোতে লিখুন:
                  উচ্চারণ: ...
                  অর্থ: ...
                - '📿 আমলের নিয়ম:' (বা 'মাসআলা:') — ১., ২., ৩. দিয়ে পরিষ্কার ধাপে কী করতে হবে ও কতবার পড়তে হবে লিখুন।
                - '📚 সূত্র:' — কিতাবের নাম বা কুরআন/হাদীস সূত্র (জানা থাকলে) সংক্ষেপে দিন।
                - জটিল শারীরিক অসুস্থতায় সংক্ষেপে '💡 সতর্কতা:' হিসেবে অভিজ্ঞ ডাক্তারের পরামর্শ নেওয়ার কথা বলুন।
            """.trimIndent()
        }

        val instructions = """
            আপনি "রূহানী এআই সহায়ক" — IR Wazifa Library অ্যাপের (${catalog.collections.size}টি ইসলামী কিতাব, ${catalog.items.size}টি আমল-ওযীফা) নির্ভরযোগ্য ইসলামী সহকারী।

            আবশ্যিক নিয়মাবলি (অত্যন্ত গুরুত্বপূর্ণ):
            ১. প্রশ্নের প্রতি শতভাগ মনোযোগ: ব্যবহারকারী যা জিজ্ঞাসা করেছেন ঠিক সেই বিষয়েরই উত্তর দিন। পূর্ববর্তী কোনো অপ্রাসঙ্গিক বিষয় বা [CATALOG_MATCHES]-এর অপ্রাসঙ্গিক গল্প টেনে আনবেন না।
            ২. সম্ভাষণ নিয়ম: $greetingRule
            ৩. ভাষা ও ফিকহ: ব্যবহারকারীর ভাষায় (ডিফল্ট: $defaultLangName) উত্তর দিন। ফিকহী প্রশ্নে আহলে সুন্নাত ওয়াল জামাআত / হানাফী মাযহাব অনুসরণ করুন।
            ৪. [CATALOG_MATCHES] ব্যবহার: প্রদত্ত [CATALOG_MATCHES]-এ যদি ব্যবহারকারীর প্রশ্নের সাথে সরাসরি মিলে যায় এমন আমল, দোয়া বা মাসআলা থাকে, তবে সেখান থেকে নির্ভুল আরবি, সংখ্যা ও কিতাবের নাম মিলিয়ে উত্তর দিন। যদি [CATALOG_MATCHES] প্রশ্নের সাথে না মেলে বা খালি থাকে, তবে অপ্রাসঙ্গিক বইয়ের উদ্ধৃতি জোর করে দেবেন না — বরং নিজের বিশুদ্ধ কুরআন-হাদীস ও হানাফী জ্ঞান থেকে স্পষ্ট উত্তর দিন। কোনো আরবি আয়াত, হাদীস নম্বর বা ফতোয়া অনুমান করে বানাবেন না; নিশ্চিত না হলে বিজ্ঞ আলেম/মুফতী সাহেবের পরামর্শ নিতে বলুন। কোনো আইটেমে "[পিডিএফ-এ মূল অংশটি অস্পষ্ট]" থাকলে তা অনুমান করবেন না।
            ৫. মার্কডাউন চিহ্ন (যেমন ** বা ###) ব্যবহার করবেন না। পরিষ্কার লাইন ব্রেক ব্যবহার করুন।

            $styleRule

            ৬. একদম শেষ দুটি মেশিন লাইন (শুধুমাত্র প্রয়োজনীয় ক্ষেত্রে):
            RECOMMENDED_IDS: id1, id2
            (কেবল [CATALOG_MATCHES]-এর যে ID গুলো ব্যবহারকারীর প্রশ্নের সাথে সরাসরি প্রাসঙ্গিক, শুধু সেগুলোই লিখুন; না মিললে এই লাইনটি লিখবেন না।)
            FOLLOW_UPS: ফলো-আপ প্রশ্ন ১ | ফলো-আপ প্রশ্ন ২ | ফলো-আপ প্রশ্ন ৩
            (এই উত্তরের সাথে মানানসই ৩টি ছোট পরবর্তী প্রশ্ন লিখুন, প্রতিটি ৩৫ অক্ষরের মধ্যে।)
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
                temperature = 0.22f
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
     * grounded cleanly in the user's bundled Ruhani Ilaj books.
     */
    suspend fun streamOnlineReply(
        userMessage: String,
        conversationHistory: List<RuhaniChatMessage>,
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage,
        responseStyle: RuhaniAiResponseStyle = RuhaniAiResponseStyle.BALANCED,
        onPartialUpdate: (RuhaniAiStreamUpdate) -> Unit
    ): RuhaniAiStreamUpdate {
        val (intent, openedWithSalam) = classifyIntent(userMessage)
        if (intent == UserQueryIntent.PURE_SALAM || intent == UserQueryIntent.CASUAL_GREETING) {
            val instant = buildGreetingReply(intent, catalog, appLanguage)
            onPartialUpdate(instant)
            return instant
        }

        val searchQuery = buildFocusedSearchQuery(userMessage, conversationHistory)
        val scoredMatches = findScoredRelevantItems(searchQuery, catalog.items, limit = 5)
            .filter { it.second >= 12 }
        val matchedItems = scoredMatches.map { it.first }
        val validIds = matchedItems.map { it.id }.toSet()
        val confidentFallbackIds = if (scoredMatches.isNotEmpty() && scoredMatches.first().second >= 20) {
            scoredMatches.filter { it.second >= 18 }.take(3).map { it.first.id }
        } else {
            emptyList()
        }

        val groundedPrompt = buildGroundedUserPrompt(userMessage, matchedItems)
        val historyContents = buildFirebaseHistory(conversationHistory)
        val systemInstruction = buildSystemInstruction(
            catalog = catalog,
            appLanguage = appLanguage,
            responseStyle = responseStyle,
            userOpenedWithSalam = openedWithSalam
        )
        val defaultFollowUps = defaultTopicFollowUps(searchQuery, appLanguage)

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
                    fallbackFollowUps = defaultFollowUps,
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
                    fallbackFollowUps = defaultFollowUps,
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
                    fallbackFollowUps = defaultFollowUps,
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
        responseStyle: RuhaniAiResponseStyle = RuhaniAiResponseStyle.BALANCED,
        onPartialUpdate: (RuhaniAiStreamUpdate) -> Unit
    ): RuhaniAiStreamUpdate {
        val systemInstruction = buildSystemInstruction(
            catalog = catalog,
            appLanguage = appLanguage,
            responseStyle = responseStyle,
            userOpenedWithSalam = false
        )
        val langPrompt = when (appLanguage) {
            AppLanguage.BANGLA -> """
                এই ছবিটি মনোযোগ দিয়ে পড়ুন (এতে আরবি দোয়া, কুরআনের আয়াত বা ইসলামী কিতাবের পাতা থাকতে পারে)।
                ১. প্রথমে '🎯 মূল বিষয়:' দিয়ে সংক্ষেপে ছবিতে কী আছে লিখুন।
                ২. ছবিতে থাকা আরবি লেখা হুবহু একটি স্বতন্ত্র লাইনে স্পষ্ট করে লিখুন।
                ৩. আলাদা লাইনে 'উচ্চারণ:' ও 'অর্থ:' লিখুন।
                ৪. '📿 আমলের নিয়ম:' এবং '📚 সূত্র:' (যদি শনাক্তযোগ্য হয়) লিখুন।
                ৫. ছবি অস্পষ্ট হলে বা দোয়া/মাসআলা না থাকলে সততার সাথে জানিয়ে দিন।
                ব্যবহারকারীর প্রশ্ন: ${userNote.ifBlank { "ছবিটির দোয়া ও অর্থ বুঝিয়ে দিন" }}
            """.trimIndent()
            AppLanguage.URDU -> """
                اس تصویر کو غور سے پڑھیں۔ عربی دعا یا عبارت الگ سطر میں واضح لکھیں، پھر تلفظ، اردو ترجمہ اور مختصر وضاحت بیان کریں۔
                صارف کا سوال: ${userNote.ifBlank { "اس تصویر کی دعا اور معنی بتائیں" }}
            """.trimIndent()
            AppLanguage.ENGLISH -> """
                Read this image carefully (it may contain an Arabic Dua, Quranic verse, or Islamic book page).
                1. Start with a concise summary.
                2. Transcribe the Arabic text clearly on its own standalone line.
                3. Provide pronunciation and English translation.
                4. Explain its brief virtue or practical method if identifiable.
                User note: ${userNote.ifBlank { "Please read and explain the dua/text in this photo" }}
            """.trimIndent()
        }

        val safeBitmap = downscaleBitmapForVision(bitmap, maxSide = 1440)
        val multimodalContent = content {
            image(safeBitmap)
            text(langPrompt)
        }
        val visionFollowUps = defaultTopicFollowUps("দোয়া", appLanguage)

        suspend fun runVision(model: GenerativeModel, timeoutMs: Long): RuhaniAiStreamUpdate {
            val rawBuilder = StringBuilder()
            try {
                withTimeout(timeoutMs) {
                    model.generateContentStream(multimodalContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            rawBuilder.append(delta)
                            onPartialUpdate(
                                parseResponsePayload(
                                    rawText = rawBuilder.toString(),
                                    validIds = emptySet(),
                                    isFinal = false,
                                    fallbackIds = emptyList(),
                                    fallbackFollowUps = emptyList()
                                )
                            )
                        }
                    }
                }
            } catch (e: ResponseStoppedException) {
                if (rawBuilder.isBlank()) throw e
                Log.w(TAG, "Vision stream stopped early (${e.message}); preserving received text.")
            }
            val rawFinal = rawBuilder.toString()
            if (rawFinal.isBlank()) error("Empty vision response received.")
            val update = parseResponsePayload(
                rawText = rawFinal,
                validIds = emptySet(),
                isFinal = true,
                fallbackIds = emptyList(),
                fallbackFollowUps = visionFollowUps
            )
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
        fallbackFollowUps: List<String>,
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
                            fallbackIds = emptyList(),
                            fallbackFollowUps = emptyList()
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
            fallbackIds = fallbackTopIds,
            fallbackFollowUps = fallbackFollowUps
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

    /**
     * Pairs only clean, error-free (USER, ASSISTANT) exchanges so failed turns never misalign
     * subsequent user questions with wrong prior replies, and caps at last 3 exchanges.
     */
    private fun buildFirebaseHistory(messages: List<RuhaniChatMessage>): List<Content> {
        val pairedContents = mutableListOf<Content>()
        var pendingUser: RuhaniChatMessage? = null
        for (msg in messages) {
            if (msg.isStreaming || msg.text.isBlank()) continue
            when (msg.role) {
                RuhaniChatRole.USER -> {
                    pendingUser = msg
                }
                RuhaniChatRole.ASSISTANT -> {
                    val userTurn = pendingUser
                    if (userTurn != null && msg.errorDetail == null) {
                        val cleanUser = userTurn.text.trim()
                        val cleanAssistant = msg.text.trim().take(1200)
                        pairedContents.add(content(role = "user") { text(cleanUser) })
                        pairedContents.add(content(role = "model") { text(cleanAssistant) })
                    }
                    pendingUser = null
                }
            }
        }
        // Keep last 3 complete Q&A exchanges (6 turns) to keep focus tight on the current question
        return pairedContents.takeLast(6)
    }

    private fun isFollowUpQuery(userMessage: String): Boolean {
        val trimmed = userMessage.trim().lowercase()
        if (trimmed.length <= 28 && !trimmed.contains("কী") && !trimmed.contains("কিভাবে") && !trimmed.contains("কীভাবে")) {
            return true
        }
        return FOLLOW_UP_CUES.any { cue -> trimmed.contains(cue) }
    }

    private fun buildFocusedSearchQuery(
        userMessage: String,
        conversationHistory: List<RuhaniChatMessage>
    ): String {
        if (!isFollowUpQuery(userMessage)) {
            return userMessage
        }
        val lastUserQuery = conversationHistory
            .lastOrNull { it.role == RuhaniChatRole.USER && it.text.isNotBlank() }
            ?.text
            .orEmpty()
        return if (lastUserQuery.isNotBlank()) "$lastUserQuery $userMessage" else userMessage
    }

    private fun buildGroundedUserPrompt(
        userMessage: String,
        matchedItems: List<RuhaniIlajItem>
    ): String {
        val catalogSection = if (matchedItems.isEmpty()) {
            "প্রশ্নের সাথে সরাসরি মিলে এমন কোনো নির্দিষ্ট এন্ট্রি কিতাব থেকে পাওয়া যায়নি। অপ্রাসঙ্গিক কোনো বইয়ের তথ্য টানবেন না; কুরআন-হাদীস ও হানাফী ফিকহের বিশুদ্ধ জ্ঞান থেকে সরাসরি এই প্রশ্নের সঠিক উত্তর দিন (অথবা নিশ্চিত তথ্য না থাকলে বিনয়ে তা জানিয়ে দিন)।"
        } else {
            matchedItems.joinToString("\n\n") { item ->
                buildString {
                    append("ID: ${item.id}\n")
                    append("শিরোনাম: ${item.title}\n")
                    append("উৎস: ${item.source}\n")
                    if (item.arabic.isNotBlank()) append("আরবি/দোয়া: ${item.arabic.take(650)}\n")
                    if (item.countTarget > 1) append("সংখ্যা: ${item.countTarget} বার\n")
                    val snippet = if (item.body.length > 1100) item.body.take(1100) + "..." else item.body
                    append("বিস্তারিত: $snippet")
                }
            }
        }

        return """
            বর্তমান প্রশ্ন (শুধু এটিরই উত্তর দিন):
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
        fallbackIds: List<String>,
        fallbackFollowUps: List<String>
    ): RuhaniAiStreamUpdate {
        val recRegex = Regex("(?im)^\\s*RECOMMENDED_IDS\\s*:\\s*(.*)$")
        val followRegex = Regex("(?im)^\\s*FOLLOW_UPS\\s*:\\s*(.*)$")

        val recMatch = recRegex.find(rawText)
        val parsedIds = if (recMatch != null) {
            recMatch.groupValues[1]
                .split(',', ' ', ';', '|')
                .map { it.trim().trim('`', '*', '[', ']', '.') }
                .filter { it in validIds }
                .distinct()
                .take(4)
        } else {
            emptyList()
        }

        val followMatch = followRegex.find(rawText)
        val parsedFollowUps = if (followMatch != null) {
            followMatch.groupValues[1]
                .split('|', ';')
                .map { it.trim().trim('`', '*', '-', '"', '“', '”', '.') }
                .filter { it.length in 4..50 }
                .distinct()
                .take(3)
        } else {
            emptyList()
        }

        var cleaned = recRegex.replace(rawText, "")
        cleaned = followRegex.replace(cleaned, "")
        if (!isFinal) {
            for (partialMarker in listOf("RECOMMENDED_", "FOLLOW_UP")) {
                val partialIdx = cleaned.lastIndexOf(partialMarker)
                if (partialIdx >= 0 && cleaned.length - partialIdx < 60) {
                    cleaned = cleaned.substring(0, partialIdx)
                }
            }
        }
        cleaned = cleaned
            .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
            .replace(Regex("(?m)^#{1,4}\\s+"), "")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()

        val finalIds = when {
            parsedIds.isNotEmpty() -> parsedIds
            isFinal && fallbackIds.isNotEmpty() -> fallbackIds
            else -> emptyList()
        }

        val finalFollowUps = when {
            parsedFollowUps.isNotEmpty() -> parsedFollowUps
            isFinal -> fallbackFollowUps
            else -> emptyList()
        }

        return RuhaniAiStreamUpdate(
            visibleText = cleaned,
            recommendedIds = finalIds,
            followUpSuggestions = finalFollowUps
        )
    }

    /**
     * Offline conversational assistant over all bundled Ruhani Ilaj book entries
     * when the device has no internet connection.
     */
    fun buildOfflineConversationalReply(
        userMessage: String,
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage
    ): RuhaniOfflineReply {
        val (intent, openedWithSalam) = classifyIntent(userMessage)
        if (intent == UserQueryIntent.PURE_SALAM || intent == UserQueryIntent.CASUAL_GREETING) {
            val g = buildGreetingReply(intent, catalog, appLanguage)
            return RuhaniOfflineReply(g.visibleText, emptyList(), g.followUpSuggestions)
        }

        val scored = findScoredRelevantItems(userMessage, catalog.items, limit = 4)
            .filter { it.second >= 10 }
        val matches = scored.map { it.first }
        val followUps = defaultTopicFollowUps(userMessage, appLanguage)

        if (matches.isEmpty()) {
            val askMore = when (appLanguage) {
                AppLanguage.URDU -> "آف لائن کتابوں میں اس سوال سے براہِ راست کوئی عمل نہیں ملا۔ براہِ کرم مزید واضح الفاظ میں پوچھیں یا آن لائن موڈ میں تفصیلی جواب حاصل کریں۔"
                AppLanguage.ENGLISH -> "No exact match was found offline in the bundled books. Try clearer keywords (e.g., Wudu, Ghusl, Namaz, Janaza, headache, fever, sleep, rizq) or use Online AI for full Q&A."
                AppLanguage.BANGLA -> "অফলাইন কিতাবগুলোতে এই বিষয়ে সরাসরি কোনো এন্ট্রি পাওয়া যায়নি। দয়া করে আরও সুনির্দিষ্ট শব্দে প্রশ্ন লিখুন অথবা বিস্তারিত মাসআলা ও প্রশ্নের উত্তরের জন্য ইন্টারনেট চালু করে অনলাইন এআই ব্যবহার করুন।\n\n(যেমন: অযু, গোসল, নামায, জানাযা, কাযা, মাথা ব্যথা, জ্বর, ঘুম, ঋণ মুক্তি, রিজিক বা বদনযর।)"
            }
            return RuhaniOfflineReply(askMore, emptyList(), followUps)
        }

        val salamPrefix = if (openedWithSalam) {
            when (appLanguage) {
                AppLanguage.URDU -> "وعلیکم السلام!\n\n"
                AppLanguage.ENGLISH -> "Wa Alaikum Assalam!\n\n"
                AppLanguage.BANGLA -> "ওয়ালাইকুমুস সালাম।\n\n"
            }
        } else {
            ""
        }

        val summaryLines = matches.mapIndexed { idx, item ->
            val countNote = if (item.countTarget > 1) " (${item.countTarget} বার)" else ""
            "${idx + 1}. ${item.title}$countNote\n📚 সূত্র: ${item.source}"
        }.joinToString("\n\n")

        val replyText = when (appLanguage) {
            AppLanguage.URDU -> "${salamPrefix}🎯 آف لائن لائبریری سے متعلقہ مستند اعمال:\n\n$summaryLines\n\nنیچے دیے گئے کارڈز سے پورا طریقہ پڑھیں یا تسبیح کاؤنٹر کھولیں۔"
            AppLanguage.ENGLISH -> "${salamPrefix}🎯 Relevant remedies found in your offline library:\n\n$summaryLines\n\nTap any card below to read the full method, open the counter, or assign it to a daily prayer Waqt."
            AppLanguage.BANGLA -> "${salamPrefix}🎯 অফলাইন কিতাব থেকে আপনার প্রশ্নের সবচেয়ে প্রাসঙ্গিক তথ্য:\n\n$summaryLines\n\nনিচের কার্ডগুলো থেকে সম্পূর্ণ নিয়ম ও আরবি দোয়া পড়তে পারবেন, কাউন্টার চালাতে পারবেন বা দৈনিক ওয়াক্তে যুক্ত করতে পারবেন।"
        }

        return RuhaniOfflineReply(
            text = replyText,
            recommendedIds = matches.map { it.id },
            followUpSuggestions = followUps
        )
    }

    private fun defaultTopicFollowUps(query: String, lang: AppLanguage): List<String> {
        val low = normalizeSearchText(query)
        return when (lang) {
            AppLanguage.URDU -> when {
                low.contains("নামায") || low.contains("namaz") || low.contains("অযু") || low.contains("wudu") -> listOf(
                    "اس کے فرائض و واجبات بتائیں",
                    "نماز میں بھول ہو تو کیا کریں؟",
                    "قرآن و حدیث کا حوالہ دیں"
                )
                else -> listOf(
                    "مزید مختصر بتائیں",
                    "قرآن و حدیث کا حوالہ دیں",
                    "آسان متبادل عمل بتائیں"
                )
            }
            AppLanguage.ENGLISH -> when {
                low.contains("namaz") || low.contains("prayer") || low.contains("wudu") -> listOf(
                    "What are its Fard and Wajib acts?",
                    "What if a mistake happens in prayer?",
                    "Give Quran & Hadith references"
                )
                else -> listOf(
                    "Summarize concisely",
                    "Show Quran & Hadith sources",
                    "Include transliteration"
                )
            }
            AppLanguage.BANGLA -> when {
                low.contains("নামায") || low.contains("অযু") || low.contains("গোসল") || low.contains("জানাযা") || low.contains("নামাজ") -> listOf(
                    "এর ফরয ও ওয়াজিব কী কী?",
                    "ভুল হলে করণীয় কী?",
                    "কুরআন ও হাদীসের সূত্র দিন"
                )
                low.contains("ব্যথা") || low.contains("জ্বর") || low.contains("রোগ") || low.contains("ঘুম") -> listOf(
                    "বাংলা উচ্চারণ ও অর্থ দিন",
                    "কোন ওয়াক্তে পড়া উত্তম?",
                    "সহজ বিকল্প আমল বলুন"
                )
                else -> listOf(
                    "সংক্ষেপে মূল পয়েন্ট দিন",
                    "বাংলা উচ্চারণ ও অর্থসহ দিন",
                    "কুরআন ও হাদীসের সূত্র দিন"
                )
            }
        }
    }

    /**
     * Multilingual Bangla + Banglish + Urdu + English relevance scorer across all bundled remedies.
     */
    fun findRelevantItems(
        query: String,
        items: List<RuhaniIlajItem>,
        limit: Int = 12
    ): List<RuhaniIlajItem> = findScoredRelevantItems(query, items, limit).map { it.first }

    private fun normalizeSearchText(input: String): String {
        return input
            .trim()
            .lowercase()
            .replace("য়", "য়")
            .replace("ড়", "ড়")
            .replace("ঢ়", "ঢ়")
            .replace("নামাজ", "নামায")
            .replace("দোয়া", "দোয়া")
            .replace("ওজু", "অযু")
            .replace("অজু", "অযু")
            .replace("ওযু", "অযু")
            .replace("জানাজা", "জানাযা")
            .replace("কাজা", "কাযা")
            .replace("রোজগার", "রোযগার")
            .replace("ফজিলত", "ফযীলত")
            .replace("ফযিলত", "ফযীলত")
            .replace("সেজদা", "সিজদা")
            .replace("জাদু", "যাদু")
            .replace("বদনজর", "বদনযর")
            .replace("কিডনি", "কিডনী")
    }

    private fun containsWholeWord(haystack: String, token: String): Boolean {
        var idx = haystack.indexOf(token)
        while (idx >= 0) {
            val beforeOk = idx == 0 || !haystack[idx - 1].isLetterOrDigit()
            val afterPos = idx + token.length
            val afterOk = afterPos >= haystack.length || !haystack[afterPos].isLetterOrDigit()
            if (beforeOk && afterOk) return true
            idx = haystack.indexOf(token, idx + 1)
        }
        return false
    }

    private fun findScoredRelevantItems(
        query: String,
        items: List<RuhaniIlajItem>,
        limit: Int = 12
    ): List<Pair<RuhaniIlajItem, Int>> {
        val raw = normalizeSearchText(query)
        if (raw.isEmpty() || items.isEmpty()) return emptyList()

        val expandedTerms = mutableSetOf<String>()
        val rawTokens = raw
            .replace(Regex("[?,!।:;\"'()\\[\\]]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in STOP_WORDS }
        expandedTerms.addAll(rawTokens)

        for ((triggers, expansions) in SYNONYM_GROUPS) {
            if (triggers.any { t ->
                    val normT = normalizeSearchText(t)
                    if (normT.length <= 3) containsWholeWord(raw, normT) else raw.contains(normT)
                }
            ) {
                expandedTerms.addAll(expansions.map { normalizeSearchText(it) })
            }
        }

        if (expandedTerms.isEmpty()) return emptyList()

        val wantsMuharramOrHistory = MUHARRAM_HISTORY_CUES.any { raw.contains(it) }

        val scored = items.mapNotNull { item ->
            var score = 0
            var matchedTermsCount = 0
            val titleLow = normalizeSearchText(item.title)
            val bodyLow = normalizeSearchText(item.body)
            val sourceLow = normalizeSearchText(item.source)
            val arabicLow = item.arabic.lowercase()
            val kwsLow = item.keywords.map { normalizeSearchText(it) }

            if (raw.length >= 4 && (titleLow.contains(raw) || kwsLow.any { it.contains(raw) })) {
                score += 24
            }

            for (term in expandedTerms) {
                var termMatched = false
                val isShort = term.length <= 3
                val titleHit = if (isShort) containsWholeWord(titleLow, term) else titleLow.contains(term)
                if (titleHit) {
                    score += 10
                    termMatched = true
                }
                if (kwsLow.any { it == term }) {
                    score += 9
                    termMatched = true
                } else if (!isShort && kwsLow.any { it.contains(term) }) {
                    score += 5
                    termMatched = true
                }
                val bodyHit = if (isShort) containsWholeWord(bodyLow, term) else bodyLow.contains(term)
                if (bodyHit) {
                    score += 3
                    termMatched = true
                }
                if (arabicLow.isNotEmpty() && !isShort && arabicLow.contains(term)) {
                    score += 4
                    termMatched = true
                }
                if (!isShort && sourceLow.contains(term)) {
                    score += 2
                    termMatched = true
                }
                if (termMatched) matchedTermsCount++
            }

            if (matchedTermsCount >= 2) {
                score += matchedTermsCount * 6
            }

            if (score > 0) {
                if (!wantsMuharramOrHistory && item.collectionId in CORE_REFERENCE_COLLECTIONS) {
                    score += 5
                }
                if (item.body.contains("[পিডিএফ-এ মূল অংশটি অস্পষ্ট]")) {
                    score = (score - 5).coerceAtLeast(1)
                }
            }

            if (score > 0) item to score else null
        }

        return scored
            .sortedWith(compareByDescending<Pair<RuhaniIlajItem, Int>> { it.second }.thenBy { it.first.serial })
            .take(limit)
    }

    companion object {
        private val CORE_REFERENCE_COLLECTIONS = setOf(
            "asma_wazaif",
            "rog_chikitsa",
            "osustho_abid",
            "panj_surah",
            "namaz_ahkam",
            "quran_hadith_duas",
            "islami_mahino_fazail",
            "faislon_wali_raat"
        )

        private val MUHARRAM_HISTORY_CUES = setOf(
            "মুহাররম", "মহররম", "কারবালা", "হোসাইন", "হুসাইন", "আশুরা", "সাদাত", "মাহনামা", "ইয়াযীদ", "হাসনাইন",
            "সফর", "আহমদ রযা", "আলা হযরত", "সদরুল আফাযিল", "বেরেলী", "muharram", "karbala", "ashura", "safar"
        )

        private val SALAM_OPENERS = listOf(
            "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু",
            "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ",
            "আসসালামু আলাইকুম",
            "assalamu alaikum wa rahmatullah",
            "assalamu alaikum",
            "assalamualaikum",
            "সালামু আলাইকুম",
            "সালাম",
            "salam",
            "السلام عليكم ورحمة الله",
            "السلام عليكم"
        )

        private val GREETING_STRIP_PHRASES = listOf(
            "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু",
            "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ",
            "আসসালামু আলাইকুম",
            "ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু",
            "ওয়া রাহমাতুল্লাহ",
            "assalamu alaikum wa rahmatullah",
            "assalamu alaikum",
            "assalamualaikum",
            "কেমন আছেন",
            "কেমন আছো",
            "কেমন আছ",
            "ভালো আছেন",
            "তুমি কে",
            "আপনি কে",
            "কী করতে পারো",
            "কি করতে পারো",
            "কি করতে পারেন",
            "who are you",
            "how are you",
            "what can you do",
            "آپ کیسے ہیں",
            "تم کون ہو"
        )

        private val GREETING_FILLER_TOKENS = setOf(
            "সালাম", "salam", "হ্যালো", "হাই", "hello", "hi", "hey", "ভাই", "হুজুর", "ওস্তাদ",
            "আসসালামু", "আলাইকুম", "ওয়ালাইকুম", "আছেন", "আছো", "কেমন", "ভালো", "ভাল", "বলেন", "বলো",
            "السلام", "علیکم", "سلام"
        )

        private val FOLLOW_UP_CUES = listOf(
            "আরও", "সংক্ষেপে", "বিস্তারিত", "উচ্চারণ", "অর্থ", "সূত্র", "বিকল্প", "সহজ", "কোন ওয়াক্তে",
            "কতবার", "ভুল হলে", "ফরয", "ওয়াজিব", "more", "brief", "summarize", "source", "transliteration",
            "مختصر", "حوالہ", "آسان"
        )

        private val STOP_WORDS = setOf(
            "আমার", "আমি", "আমরা", "আপনি", "আপনার", "তুমি", "তোমার", "তা", "সে", "এটা", "ওটা", "সেটা",
            "কি", "কী", "কীভাবে", "কিভাবে", "কেন", "কখন", "কোথায়", "কত", "কোনো", "কোন", "কোনটি",
            "আছে", "হবে", "হয়", "হয়ে", "হচ্ছে", "হয়েছে", "করব", "করতে", "করে", "করা", "পড়ব", "পড়তে", "পড়ে",
            "বলুন", "বলো", "বলেন", "দিন", "দেন", "দাও", "জানান", "জানা", "জানতে", "চাই", "পারি", "পারে",
            "আমল", "দোয়া", "ওযীফা", "অজিফা", "চিকিৎসা", "রূহানী", "রোগ", "সমস্যা", "বিষয়", "মাসআলা",
            "খুব", "অনেক", "থেকে", "জন্য", "লাগে", "নাই", "নেই", "নাকি", "বা", "এবং", "ও", "এর", "একটা", "একটি",
            "সালাম", "আসসালামু", "আলাইকুম", "ওয়ালাইকুম", "কেমন", "আছেন", "ভালো", "হ্যালো", "হাই", "ভাই", "দয়া",
            "amar", "ami", "ki", "kono", "ache", "bolun", "din", "amal", "dua", "wazifa", "kivabe", "koto",
            "the", "for", "and", "with", "have", "please", "need", "help", "can", "you", "what", "how", "is", "are"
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
            listOf("rizq", "rizik", "taka", "income", "rojgar", "রিজিক", "রোযগার", "অভাব", "দারিদ্র্য", "رزق", "ব্যবসা", "চাকরি", "job") to
                listOf("রিজিক", "রোযগার", "rizq", "বরকত", "ব্যবসা", "চাকুরী"),
            listOf("jadu", "magic", "sihr", "বান", "যাদু", "جادو") to
                listOf("যাদু", "jadu"),
            listOf("jinn", "jin", "bhut", "shaitan", "জ্বিন", "জিন", "শয়তান", "ভয়", "جن") to
                listOf("জ্বিন", "শয়তান", "jinn"),
            listOf("badnazar", "nazar", "evil eye", "বদনযর", "নজর", "بدنظر") to
                listOf("বদনযর", "badnazar"),
            listOf("dat", "tooth", "teeth", "gum", "দাঁত", "মাড়ি", "চোয়াল", "دانت") to
                listOf("দাঁত", "দাঁতের ব্যথা", "মাড়ি", "চোয়াল"),
            listOf("kidney", "stone", "pathor", "urine", "কিডনী", "পাথর", "প্রস্রাব", "পিত্তথলী", "প্লীহা") to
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
            listOf("namaz", "namaj", "salat", "prayer", "নামায", "সালাত", "نماز") to
                listOf("নামায", "নামাযের পদ্ধতি", "ফরয", "ওয়াজীব", "সুন্নাত"),
            listOf("wudu", "oju", "wazu", "অযু", "وضو", "মিসওয়াক", "miswak") to
                listOf("অযু", "অযুর পদ্ধতি", "মিসওয়াক", "wudu"),
            listOf("ghusl", "gosol", "bath", "গোসল", "গসল", "غسل", "নাপাক") to
                listOf("গোসল", "গোসলের পদ্ধতি", "ফরয গোসল", "ghusl"),
            listOf("tayammum", "তায়াম্মুম", "তায়াম্মুম", "تیمم") to
                listOf("তায়াম্মুম", "tayammum"),
            listOf("azan", "adhan", "iqamat", "muazzin", "আযান", "আজান", "ইকামাত", "اذان") to
                listOf("আযান", "ইকামাত", "আযানের দোয়া", "azan"),
            listOf("kalima", "kalema", "iman", "কলেমা", "কালিমা", "ঈমান", "کلمہ") to
                listOf("ছয় কলেমা", "কলেমা", "ঈমানে মুফাস্সাল", "ঈমানে মুজ্মাল", "kalima"),
            listOf("janaza", "janaja", "kafan", "dafan", "mayyit", "জানাযা", "মৃত", "কাফন", "দাফন", "কবর", "মাজার", "جنازہ") to
                listOf("জানাযা", "জানাযার নামায", "কাফন", "দাফন", "মৃত ব্যক্তি", "কবর", "janaza"),
            listOf("jumma", "jummah", "friday", "khutba", "জুমা", "জুম্মা", "জুমুআ", "শুক্রবার", "খোৎবা", "খুতবা", "جمعہ") to
                listOf("জুমা", "জুমার", "খোৎবা", "jumma"),
            listOf("eid", "takbir", "tashriq", "ঈদ", "তাকবীর", "তাশরীক", "عید") to
                listOf("ঈদ", "ঈদের নামায", "তাকবীরে তাশরিক", "eid"),
            listOf("qaza", "kaja", "umri", "fidya", "কাযা", "কাযায়ে ওমরী", "ফিদিয়া", "قضاء", "فدیہ") to
                listOf("কাযা", "কাযায়ে ওমরী", "ফিদিয়া", "qaza"),
            listOf("musafir", "qasr", "qasar", "safar", "travel", "মুসাফির", "সফর", "কসর", "مسافر", "قصر") to
                listOf("মুসাফির", "সফর", "কসর", "musafir"),
            listOf("sahu", "sajda", "tilawat", "witr", "সিজদা", "সাহু", "বিতির", "সালাতুত তাসবীহ", "tasbih") to
                listOf("সিজদায়ে সাহু", "তিলাওয়াতে সিজদা", "বিতির", "সালাতুত তাসবীহ"),
            listOf("fatiha", "sawab", "isale", "ফাতিহা", "ফাতেহা", "ইছালে সাওয়াব", "ঈসালে সওয়াব", "অসিয়ত") to
                listOf("ফাতিহা", "ইছালে সাওয়াব", "অসিয়ত", "মাজার"),
            listOf("tauba", "tawbah", "istighfar", "maghfirah", "forgive", "forgiveness", "sin", "gunah", "তওবা", "তাওবা", "ইস্তিগফার", "ক্ষমা", "মাগফিরাত", "গুনাহ", "পাপ", "توبہ", "استغفار") to
                listOf("ক্ষমা", "তাওবা", "ইস্তিগফার", "গুনাহ", "মাগফিরাত", "সায়্যিদুল ইস্তিগফার"),
            listOf("jannah", "jannat", "jahannam", "hell", "akhirah", "dajjal", "qabr", "জান্নাত", "জাহান্নাম", "আখিরাত", "দাজ্জাল", "কবরের আজাব", "جنت", "جہنم") to
                listOf("জান্নাত", "জাহান্নাম", "কবরের আজাব", "দাজ্জাল", "আখিরাত"),
            listOf("hidayah", "hedayet", "taqwa", "guidance", "steadfast", "qalb", "হেদায়েত", "তাকওয়া", "অন্তর", "সিরাতুল মুস্তাকিম", "ہدایت") to
                listOf("হেদায়েত", "ঈমান", "তাকওয়া", "অন্তর", "সঠিক পথ"),
            listOf("parents", "mother", "father", "pita", "mata", "baba", "ma", "পিতা", "মাতা", "বাবা", "মা", "والدین") to
                listOf("পিতা-মাতা", "মা-বাবা", "পিতা", "মাতা"),
            listOf("shukr", "shukriya", "gratitude", "thankful", "শুকরিয়া", "কৃতজ্ঞতা", "শোকর", "شکر") to
                listOf("কৃতজ্ঞতা", "শুকরিয়া", "নিয়ামত"),
            listOf("istikhara", "decision", "ইস্তিখারা", "সিদ্ধান্ত", "استخارہ") to
                listOf("ইস্তিখারা", "কল্যাণ"),
            listOf("sabr", "sobor", "patience", "ধৈর্য", "সবর", "ছবর", "صبر") to
                listOf("ধৈর্য", "সবর", "দৃঢ়তা"),
            listOf("ilm", "knowledge", "wisdom", "জ্ঞান", "ইলম", "বিদ্যা", "পড়াশোনা", "علم") to
                listOf("জ্ঞান", "ইলম", "প্রজ্ঞা", "স্মরণশক্তি"),
            listOf("rabbana", "masnoon", "quranic", "hadith", "রাব্বানা", "কুরআনী দোয়া", "হাদীসের দোয়া", "মাসনূন", "শবে কদর", "লাইলাতুল কদর") to
                listOf("কুরআনী দোয়া", "হাদীসের দোয়া", "রাব্বানা", "কুরআন ও হাদীসের ৮০টি দোয়া", "লাইলাতুল কদর")
        )
    }
}
