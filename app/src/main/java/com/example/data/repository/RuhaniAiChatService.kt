package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.AppCheckDiagnostics
import com.example.data.model.AiUserMemoryItem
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "RuhaniAiChatService"
private const val MODEL_HYDROGEN = "gemini-4-hydrogen"
private const val MODEL_FLASH_38 = "gemini-3.8-flash"
private const val MODEL_FLASH_LITE = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 18_000L
private const val SECONDARY_TIMEOUT_MS = 20_000L
private const val FALLBACK_TIMEOUT_MS = 26_000L
private const val COOLDOWN_QUOTA_MS = 10 * 60_000L
private const val COOLDOWN_TRANSIENT_MS = 2 * 60_000L

private data class AiModelCandidate(
    val modelName: String,
    val thinkingLevel: ThinkingLevel,
    val timeoutMs: Long
)

data class RuhaniAiStreamUpdate(
    val visibleText: String,
    val recommendedIds: List<String>,
    val recommendedWaqts: Map<String, List<String>> = emptyMap(),
    val followUpSuggestions: List<String> = emptyList(),
    val newMemories: List<String> = emptyList()
)

data class RuhaniOfflineReply(
    val text: String,
    val recommendedIds: List<String>,
    val recommendedWaqts: Map<String, List<String>> = emptyMap(),
    val followUpSuggestions: List<String> = emptyList()
)

private enum class UserQueryIntent {
    PURE_SALAM,
    CASUAL_GREETING,
    REAL_QUERY
}

private data class ReplyLanguageChoice(
    val uiLang: AppLanguage,
    val directiveName: String,
    val meaningLabel: String,
    val methodLabel: String,
    val referenceHeading: String
)

private fun buildChoiceForAppLanguage(lang: AppLanguage): ReplyLanguageChoice = when (lang) {
    AppLanguage.BANGLA -> ReplyLanguageChoice(
        uiLang = AppLanguage.BANGLA,
        directiveName = "Bangla (বাংলা)",
        meaningLabel = "অর্থ:",
        methodLabel = "নিয়ম:",
        referenceHeading = "তথ্যসূত্রসমূহ:"
    )
    AppLanguage.URDU -> ReplyLanguageChoice(
        uiLang = AppLanguage.URDU,
        directiveName = "Urdu (اردو)",
        meaningLabel = "معنی:",
        methodLabel = "طریقہ:",
        referenceHeading = "حوالہ جات:"
    )
    AppLanguage.ENGLISH -> ReplyLanguageChoice(
        uiLang = AppLanguage.ENGLISH,
        directiveName = "English",
        meaningLabel = "Meaning:",
        methodLabel = "Method:",
        referenceHeading = "References:"
    )
}

private fun detectRequestedReplyLanguage(
    userMessage: String,
    defaultAppLanguage: AppLanguage
): ReplyLanguageChoice {
    val clean = userMessage.trim()
    if (clean.isBlank()) return buildChoiceForAppLanguage(defaultAppLanguage)
    val low = clean.lowercase()

    // 1. Check explicit output-language instructions first
    val asksEnglish = Regex("\\b(?:in|into|use|reply|answer|write|respond|explain|translate(?:\\s+it)?)\\s+(?:to\\s+|in\\s+)?english\\b").containsMatchIn(low) ||
        low.contains("ইংরেজিতে") || low.contains("ইংরেজি ভাষায়") || low.contains("ইংরেজি ভাষায়") ||
        low.contains("انگریزی میں")
    if (asksEnglish) return buildChoiceForAppLanguage(AppLanguage.ENGLISH)

    val asksBangla = Regex("\\b(?:in|into|use|reply|answer|write|respond|explain|translate(?:\\s+it)?)\\s+(?:to\\s+|in\\s+)?(?:bangla|bengali)\\b").containsMatchIn(low) ||
        low.contains("বাংলায়") || low.contains("বাংলায়") || low.contains("বাংলাতে") ||
        low.contains("বাংলা ভাষায়") || low.contains("বাংলা ভাষায়") ||
        low.contains("بنگالی میں") || low.contains("بنگلہ میں")
    if (asksBangla) return buildChoiceForAppLanguage(AppLanguage.BANGLA)

    val asksUrdu = Regex("\\b(?:in|into|use|reply|answer|write|respond|explain|translate(?:\\s+it)?)\\s+(?:to\\s+|in\\s+)?urdu\\b").containsMatchIn(low) ||
        low.contains("উর্দুতে") || low.contains("উর্দু ভাষায়") || low.contains("উর্দু ভাষায়") ||
        low.contains("اردو میں")
    if (asksUrdu) return buildChoiceForAppLanguage(AppLanguage.URDU)

    val asksHindi = Regex("\\b(?:in|into|use|reply|answer|write|respond|explain|translate(?:\\s+it)?)\\s+(?:to\\s+|in\\s+)?hindi\\b").containsMatchIn(low) ||
        low.contains("হিন্দিতে") || low.contains("হিন্দি ভাষায়") || low.contains("হিন্দি ভাষায়") ||
        low.contains("ہندی میں") || low.contains("हिन्दी में") || low.contains("हिंदी में")
    if (asksHindi) {
        return ReplyLanguageChoice(
            uiLang = AppLanguage.ENGLISH,
            directiveName = "Hindi (हिन्दी)",
            meaningLabel = "अर्थ:",
            methodLabel = "विधि:",
            referenceHeading = "संदर्भ:"
        )
    }

    val asksArabic = Regex("\\b(?:in|into|use|reply|answer|write|respond|explain|translate(?:\\s+it)?)\\s+(?:to\\s+|in\\s+)?arabic\\b").containsMatchIn(low) ||
        low.contains("আরবিতে") || low.contains("আরবি ভাষায়") || low.contains("আরবি ভাষায়") ||
        low.contains("بالعربية") || low.contains("عربي میں") || low.contains("عربی میں")
    if (asksArabic) {
        return ReplyLanguageChoice(
            uiLang = AppLanguage.ENGLISH,
            directiveName = "Arabic (العربية)",
            meaningLabel = "المعنى:",
            methodLabel = "الطريقة:",
            referenceHeading = "المصادر:"
        )
    }

    // Any other explicitly named language (e.g. "reply in Turkish", "answer in Indonesian", "in French")
    val explicitOther = Regex("\\b(?:reply|answer|write|respond|explain|translate(?:\\s+it)?)\\s+(?:in|into|to)\\s+([a-zA-Z]{3,20})\\b")
        .find(low)
        ?.groupValues
        ?.getOrNull(1)
        ?.lowercase()
    val nonLanguageWords = setOf(
        "detail", "details", "short", "brief", "simple", "points", "bullet", "bullets",
        "step", "steps", "bangla", "bengali", "english", "urdu", "hindi", "arabic",
        "summary", "words", "lines", "list", "table", "script", "poster"
    )
    if (explicitOther != null && explicitOther !in nonLanguageWords) {
        val titled = explicitOther.replaceFirstChar { it.uppercase() }
        return ReplyLanguageChoice(
            uiLang = AppLanguage.ENGLISH,
            directiveName = titled,
            meaningLabel = "Meaning:",
            methodLabel = "Method:",
            referenceHeading = "References:"
        )
    }

    val bnLangCue = Regex("([\\u0980-\\u09FF]+)\\s*ভাষা[য়য]").find(clean)?.groupValues?.getOrNull(1)?.trim()
    if (!bnLangCue.isNullOrBlank()) {
        return ReplyLanguageChoice(
            uiLang = defaultAppLanguage,
            directiveName = "$bnLangCue language",
            meaningLabel = "Meaning:",
            methodLabel = "Method:",
            referenceHeading = "References:"
        )
    }

    // 2. Auto-detect language from user query script & grammar
    var banglaCount = 0
    var hindiCount = 0
    var arabicUrduCount = 0
    var latinCount = 0
    for (ch in clean) {
        when (ch.code) {
            in 0x0980..0x09FF -> banglaCount++
            in 0x0900..0x097F -> hindiCount++
            in 0x0600..0x06FF, in 0x0750..0x077F, in 0xFB50..0xFDFF, in 0xFE70..0xFEFF -> arabicUrduCount++
            in 'A'.code..'Z'.code, in 'a'.code..'z'.code -> latinCount++
        }
    }

    if (hindiCount >= 2 && hindiCount >= banglaCount && hindiCount >= arabicUrduCount) {
        return ReplyLanguageChoice(
            uiLang = AppLanguage.ENGLISH,
            directiveName = "Hindi (हिन्दी)",
            meaningLabel = "अर्थ:",
            methodLabel = "विधि:",
            referenceHeading = "संदर्भ:"
        )
    }

    if (banglaCount >= 2 && banglaCount >= arabicUrduCount && banglaCount >= latinCount / 2) {
        return buildChoiceForAppLanguage(AppLanguage.BANGLA)
    }

    if (arabicUrduCount >= 2 && arabicUrduCount >= banglaCount && arabicUrduCount >= latinCount / 2) {
        val urduUniqueChars = setOf('پ', 'چ', 'ژ', 'ڈ', 'ڑ', 'گ', 'ے', 'ٹ', 'ھ', 'ک', 'ی', 'ں')
        val urduWords = listOf("کیا", "کب", "کیوں", "کیسے", "میں", "ہے", "ہیں", "کا", "کی", "کے", "کو", "سے", "پر", "نہیں", "بتائیں", "کریں", "نماز")
        val looksUrdu = clean.any { it in urduUniqueChars } || urduWords.any { clean.contains(it) }
        return if (looksUrdu || defaultAppLanguage == AppLanguage.URDU) {
            buildChoiceForAppLanguage(AppLanguage.URDU)
        } else {
            ReplyLanguageChoice(
                uiLang = AppLanguage.ENGLISH,
                directiveName = "Arabic (العربية)",
                meaningLabel = "المعنى:",
                methodLabel = "الطريقة:",
                referenceHeading = "المصادر:"
            )
        }
    }

    if (latinCount >= 3 && banglaCount == 0 && hindiCount == 0 && arabicUrduCount == 0) {
        val tokens = low.replace(Regex("[^a-z]+"), " ").split(Regex("\\s+")).filter { it.isNotEmpty() }
        val banglishMarkers = setOf(
            "amar", "ami", "apni", "tumi", "tomar", "kivabe", "kibhabe", "keno", "kothay",
            "amake", "korbo", "hobe", "ache", "achhe", "bolo", "bolen", "bolun", "chai",
            "chay", "korte", "korle", "lagbe", "thake", "jonno", "janno", "ajke", "aaj",
            "valo", "bhalo", "kharap", "shomoy", "somoy", "tarikh", "porbo", "pore"
        )
        val romanUrduMarkers = setOf(
            "kya", "kaise", "kab", "kyun", "mein", "hain", "hai", "nahi", "batao",
            "batayein", "karna", "kuch", "mujhe", "hum", "aap", "chahiye", "padhna"
        )
        val banglishHits = tokens.count { it in banglishMarkers }
        val romanUrduHits = tokens.count { it in romanUrduMarkers }
        return when {
            banglishHits >= 2 || (banglishHits >= 1 && tokens.size <= 5) ->
                buildChoiceForAppLanguage(AppLanguage.BANGLA)
            romanUrduHits >= 2 || (romanUrduHits >= 1 && tokens.size <= 5) ->
                ReplyLanguageChoice(
                    uiLang = AppLanguage.URDU,
                    directiveName = "Roman Urdu or Urdu matching the user's message",
                    meaningLabel = "Meaning:",
                    methodLabel = "Method:",
                    referenceHeading = "References:"
                )
            else -> buildChoiceForAppLanguage(AppLanguage.ENGLISH)
        }
    }

    return buildChoiceForAppLanguage(defaultAppLanguage)
}

class RuhaniAiChatService(private val context: Context) {

    fun isNetworkOnline(): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH))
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
        appLanguage: AppLanguage,
        userMemories: List<AiUserMemoryItem> = emptyList(),
        scopeTitle: String? = null,
        isStrictlyScoped: Boolean = false
    ): RuhaniAiStreamUpdate {
        val bookCount = catalog.collections.size.coerceAtLeast(1)
        val itemCount = catalog.totalItemCount
        val memoryHint = if (!isStrictlyScoped && userMemories.isNotEmpty() && appLanguage == AppLanguage.BANGLA) {
            "\n\nআমি আপনার সংরক্ষিত মেমোরি (${userMemories.size}টি তথ্য) মনে রেখেই উত্তর দেব।"
        } else {
            ""
        }
        val text = if (isStrictlyScoped && !scopeTitle.isNullOrBlank()) {
            when (intent) {
                UserQueryIntent.PURE_SALAM -> when (appLanguage) {
                    AppLanguage.URDU -> "وعلیکم السلام ورحمۃ اللہ وبرکاتہ!\n\nمیں صرف «$scopeTitle» کی روشنی میں آپ کے سوالات کے جواب دینے کے لیے تیار ہوں۔ آپ اس کے اعمال، فضائل یا خلاصہ پوچھ سکتے ہیں۔"
                    AppLanguage.ENGLISH -> "وَعَلَيْكُمُ السَّلَامُ وَرَحْمَةُ اللّٰهِ وَبَرَكَاتُهُ!\n\nI am focused strictly on \"$scopeTitle\". Ask about its amals, virtues, dates, summary, or script ideas."
                    AppLanguage.BANGLA -> "وَعَلَيْكُمُ السَّلَامُ وَرَحْمَةُ اللّٰهِ!\n\nআমি এখন কেবল «$scopeTitle»-এর তথ্য থেকেই আপনার প্রশ্নের উত্তর দেব। এর আমল, ফযীলত, সারাংশ বা স্ক্রিপ্ট চাইলে নিশ্চিন্তে জিজ্ঞাসা করুন।"
                }
                else -> when (appLanguage) {
                    AppLanguage.URDU -> "الحمدللہ! میں «$scopeTitle» کے بارے میں آپ کی مدد کے لیے حاضر ہوں۔ اپنا سوال لکھیں۔"
                    AppLanguage.ENGLISH -> "الْحَمْدُ لِلّٰهِ! I am ready to answer strictly from \"$scopeTitle\". What would you like to know?"
                    AppLanguage.BANGLA -> "الْحَمْدُ لِلّٰهِ، ভালো আছি! «$scopeTitle» সম্পর্কে কী জানতে চান লিখুন।"
                }
            }
        } else {
            when (intent) {
                UserQueryIntent.PURE_SALAM -> when (appLanguage) {
                    AppLanguage.URDU -> "وعلیکم السلام ورحمۃ اللہ وبرکاتہ!\n\nمیں آپ کا روحانی AI مددگار ہوں۔ آپ دعا، وظیفہ، روزمرہ معمول یا مہینے و تاریخ کے اعمال ($bookCount کتابوں کے $itemCount اعمال) پوچھ سکتے ہیں۔\n\nآپ کس موضوع پر مدد چاہتے ہیں؟"
                    AppLanguage.ENGLISH -> "وَعَلَيْكُمُ السَّلَامُ وَرَحْمَةُ اللّٰهِ وَبَرَكَاتُهُ!\n\nI am your Ruhani AI Helper. Ask about any dua, wazifa, daily routine, Quran ayah, or Islamic month/date amals across $bookCount books ($itemCount entries).\n\nHow would you like to begin?"
                    AppLanguage.BANGLA -> "وَعَلَيْكُمُ السَّلَامُ وَرَحْمَةُ اللّٰهِ وَبَرَكَاتُهُ!\n\nআমি আপনার রূহানী এআই সহায়ক ($bookCount টি কিতাব, $itemCount টি আমল)। আমি কীভাবে সাহায্য করতে পারি?\n- নির্দিষ্ট কোনো দোয়া, ওযীফা বা রোগের আমল জানতে পারেন\n- ফজর থেকে এশা পর্যন্ত আপনার দৈনিক রুটিন তৈরি করে নিতে পারেন\n- আজকের হিজরি তারিখ বা মুহাররম/রজব/রমযানের আমল জানতে পারেন$memoryHint"
                }
                else -> when (appLanguage) {
                    AppLanguage.URDU -> "السلام علیکم ورحمۃ اللہ! الحمدللہ، میں بالکل ٹھیک ہوں۔\n\nآپ اپنا سوال لکھیں: دعا، وظیفہ، روزمرہ معمول یا کسی مہینے کے اعمال پوچھ سکتے ہیں۔"
                    AppLanguage.ENGLISH -> "السَّلَامُ عَلَيْكُمْ! الْحَمْدُ لِلّٰهِ, I am ready to help.\n\nShare your question, or tell me about your schedule so I can build a custom daily amal routine for you."
                    AppLanguage.BANGLA -> "الْحَمْدُ لِلّٰهِ، আমি ভালো আছি! আপনি কেমন আছেন?\n\nআজ আপনার জন্য কীভাবে সাহায্য করতে পারি? কোনো আমল, দৈনিক রুটিন, কুরআনের আয়াত বা আজকের চাঁদের তারিখের বিশেষ আমল সম্পর্কে জিজ্ঞাসা করতে পারেন।$memoryHint"
                }
            }
        }
        val suggestions = if (isStrictlyScoped && !scopeTitle.isNullOrBlank()) {
            when (appLanguage) {
                AppLanguage.URDU -> listOf("اس کا خلاصہ بتائیں", "اہم اعمال کیا ہیں؟")
                AppLanguage.ENGLISH -> listOf("Summarize key points", "What are the main amals?")
                AppLanguage.BANGLA -> listOf("মূল বিষয়গুলো সংক্ষেপে বলুন", "এর প্রধান আমলগুলো কী কী?")
            }
        } else {
            defaultTopicFollowUps(query = "", lang = appLanguage)
        }
        return RuhaniAiStreamUpdate(
            visibleText = text,
            recommendedIds = emptyList(),
            followUpSuggestions = suggestions
        )
    }

    private fun buildSystemInstruction(
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage,
        replyChoice: ReplyLanguageChoice,
        responseStyle: RuhaniAiResponseStyle,
        userOpenedWithSalam: Boolean,
        userMemories: List<AiUserMemoryItem> = emptyList(),
        hijriContextSummary: String = "",
        routineSummary: String = "",
        scopeTitle: String? = null,
        scopeBookCount: Int = 0,
        scopeContextHint: String = "",
        isStrictlyScoped: Boolean = false,
        userGenderHint: String = "",
        strictSourceLock: Boolean = false
    ): Content {
        val targetLanguageRule = """
            CRITICAL OUTPUT LANGUAGE DIRECTIVE (HIGHEST PRIORITY):
            - Write your ENTIRE response strictly in ${replyChoice.directiveName}, matching the user's query language or explicit language request — even though the bundled books in [CATALOG_MATCHES] may be in Bangla or Urdu.
            - Translate prose explanations, section labels, and cited book titles/details smoothly into ${replyChoice.directiveName}. Use '${replyChoice.meaningLabel}', '${replyChoice.methodLabel}', and end with '${replyChoice.referenceHeading}'.
            - NEVER change Quranic verses, Hadiths, Duas, or honorifics (ﷺ, عَلَيْهِ السَّلَام, رَضِيَ اللّٰهُ عَنْهُ, رَحْمَةُ اللّٰهِ عَلَيْهِ) out of Arabic script, and NEVER write phonetic transliteration in non-Arabic letters.
            - Also write the FOLLOW_UPS line in ${replyChoice.directiveName}.
        """.trimIndent()

        val greetingRule = if (userOpenedWithSalam) {
            "User greeted with Salam; start with one short standalone Arabic line 'وَعَلَيْكُمُ السَّلَامُ।' (pure Arabic script only) and go straight to answering."
        } else {
            "STRICT RULE: User did not send Salam. Do NOT add any greeting or Salam at the start; answer directly."
        }

        val memoryBlock = if (userMemories.isEmpty()) {
            ""
        } else {
            "\nব্যবহারকারীর সংরক্ষিত তথ্য ও পছন্দ (মেমোরি: প্রাসঙ্গিকভাবে মাথায় রাখুন, অপ্রয়োজনে পুনরাবৃত্তি করবেন না):\n" +
                userMemories.joinToString("\n") { "- ${it.fact}" }
        }

        val contextBlock = buildString {
            if (userGenderHint.isNotBlank()) {
                append("\nব্যবহারকারী প্রোফাইল: $userGenderHint (প্রাসঙ্গিক হলে ভদ্রভাবে এই অনুযায়ী মাসআলা ও নসিহত দিন; অপ্রয়োজনে উল্লেখ করবেন না।)")
            }
            if (isStrictlyScoped && !scopeTitle.isNullOrBlank()) {
                append("\nকঠোর স্কোপ নির্দেশনা: বর্তমান চ্যাট কেবল '$scopeTitle' ($scopeBookCount টি কিতাব)-এর মধ্যে সীমাবদ্ধ। কেবল প্রদত্ত [CATALOG_MATCHES]-এর তথ্য থেকেই উত্তর দিন; এর বাইরে অন্য কোনো কিতাবের তথ্য বা অপ্রাসঙ্গিক আমল টানবেন না। যদি প্রদত্ত অংশে উত্তর না থাকে, তবে স্পষ্ট ও বিনীতভাবে জানান যে '$scopeTitle'-এ এই বিষয়টি সরাসরি উল্লেখ নেই।")
                if (scopeContextHint.isNotBlank()) {
                    append("\nস্কোপ প্রসঙ্গ: $scopeContextHint")
                }
            } else {
                if (hijriContextSummary.isNotBlank()) {
                    append("\nবর্তমান হিজরি তারিখ প্রসঙ্গ: $hijriContextSummary")
                }
                if (routineSummary.isNotBlank()) {
                    append("\nব্যবহারকারীর দৈনিক ওয়াক্ত প্রসঙ্গ: $routineSummary")
                }
            }
            if (strictSourceLock) {
                append("\nদলীল-ভিত্তিক কঠোর মোড (STRICT SOURCE LOCK) সক্রিয়: কেবল প্রদত্ত [CATALOG_MATCHES]-এর যাচাইকৃত কিতাব, হাদিস বা কুরআনের উদ্ধৃতি থেকেই উত্তর দিন। নিজস্ব অনুমান বা সাধারণ জ্ঞান থেকে কোনো হুকুম, সংখ্যা বা সূত্র বানিয়ে লিখবেন না। প্রদত্ত অংশে সরাসরি দলীল না পেলে স্পষ্ট ও বিনীতভাবে জানান: 'উপলব্ধ যাচাইকৃত কিতাবে এই প্রশ্নের সরাসরি দলীল পাওয়া যায়নি।'")
            }
        }

        val styleRule = when (responseStyle) {
            RuhaniAiResponseStyle.CONCISE -> """
                Response style (Concise mode, strictly in ${replyChoice.directiveName}):
                - Give a direct 3-5 sentence answer; skip fluff and extra headings.
                - If an Arabic Dua/Ayah is needed, place it in pure vocalized Arabic on its own line followed briefly by '${replyChoice.meaningLabel}'. Never write transliteration.
                - If verified sources exist in [CATALOG_MATCHES], end with a 1-line '${replyChoice.referenceHeading}' summary. No emojis.
            """.trimIndent()
            RuhaniAiResponseStyle.DETAILED -> """
                Response style (Detailed scholarly mode, strictly in ${replyChoice.directiveName}):
                - Start with the direct answer in 1-2 sentences, then explain clearly with numbered points.
                - For Fiqh/Masa'il questions, distinguish Fard, Wajib, Sunnah, and conditions according to the Hanafi school.
                - For Duas/Amals, show pure vocalized Arabic on its own line followed by '${replyChoice.meaningLabel}', '${replyChoice.methodLabel}', and exact verified citations under '${replyChoice.referenceHeading}' (no transliteration). No emojis.
            """.trimIndent()
            RuhaniAiResponseStyle.BALANCED -> """
                Response style (Balanced, clear, complete, strictly in ${replyChoice.directiveName}):
                - Answer warmly and thoroughly like an experienced, humble Sunni Hanafi scholar in ${replyChoice.directiveName}. Never give a vague 1-paragraph reply when real detail exists in [CATALOG_MATCHES].
                - Open with a clear 1-line direct answer, then organize relevant points clearly (1, 2, 3...).
                - For Duas/Amals/Wazifas: put vocalized Arabic on its own line, then '${replyChoice.meaningLabel}', complete '${replyChoice.methodLabel}' (count, timing, etiquette), and verified '${replyChoice.referenceHeading}'. Never write non-Arabic transliteration.
                - Extract and cite ALL relevant verified references found in [CATALOG_MATCHES] (Surah & Ayah numbers, Hadith collection + number, book title + chapter/serial — never copy OCR artifacts or invent missing page/hadith numbers).
                - On sensitive Fiqh/medical/personal rulings, close politely noting this is book-based guidance and advising consultation with a qualified scholar/physician.
                - Never use markdown syntax (**, ###) or emojis.
            """.trimIndent()
        }

        val introLine = if (isStrictlyScoped && !scopeTitle.isNullOrBlank()) {
            "আপনি \"রূহানী এআই সহায়ক\" — বর্তমানে কেবল '$scopeTitle' ($scopeBookCount টি কিতাব)-এর ওপর বিশেষায়িত ও সীমাবদ্ধ সহকারী।"
        } else {
            "আপনি \"রূহানী এআই সহায়ক\", IR Wazifa Library অ্যাপের (${catalog.collections.size}টি ইসলামী কিতাব ও ১২ মাসের হিজরি তথ্যভাণ্ডারসহ ${catalog.totalItemCount}টি এন্ট্রি) বুদ্ধিমান, পরিষ্কার ও নির্ভরযোগ্য সহকারী।"
        }

        val instructions = """
            $targetLanguageRule

            $introLine
            $memoryBlock$contextBlock

            আবশ্যিক নিয়মাবলি (অত্যন্ত গুরুত্বপূর্ণ):
            ০. আরবি হরফ সংরক্ষণ, মিশ্র-হরফ নিষেধ ও বাংলা উচ্চারণ নিষিদ্ধ (সর্বোচ্চ অগ্রাধিকার — কখনোই লঙ্ঘন করা যাবে না):
               - কুরআনের আয়াত, দোয়া, দরূদ শরীফ, সালাম, তাসবীহ কিংবা যেকোনো আরবি শব্দ কখনোই বাংলা, ইংরেজি বা অন্য কোনো ভাষার অক্ষরে উচ্চারণ করে লিখবেন না — 'উচ্চারণ:' লেবেল ছাড়াও (ক), (খ), ১., বুলেট বা বন্ধনীর ভেতরেও বাংলা/ইংরেজি উচ্চারণ সম্পূর্ণ নিষিদ্ধ।
               - বাংলা শব্দের ভেতরে বা বাংলা কার-চিহ্নের (া, ি, ী, ু, ূ, ে, ো, ্) পাশে কখনোই কোনো আরবি অক্ষর বা হরকত মিশিয়ে লিখবেন না (যেমন সর্বদা বিশুদ্ধ বাংলায় 'নিম্নোক্ত', 'সুরক্ষা', 'উপরোক্ত' লিখুন; আরবি দোয়া/বাক্যাংশ সর্বদা আলাদা স্পেস বা আলাদা লাইনে লিখুন)।
               - সালাম (السَّلَامُ عَلَيْكُمْ / وَعَلَيْكُمُ السَّلَامُ), হামদ (الْحَمْدُ لِلّٰهِ), মাশাআল্লাহ (مَا شَاءَ اللّٰهُ), ইনশাআল্লাহ (إِنْ شَاءَ اللّٰهُ), আমীন (آمِيْن) ইত্যাদি আরবি বাক্যাংশও সর্বদা বিশুদ্ধ আরবি হরফেই লিখুন অথবা ${replyChoice.directiveName} ভাষায় অর্থ ব্যবহার করুন।
               - ব্যবহারকারী যদি উচ্চারণ না চান, তবে সাধারণ উত্তরে অকারণে বারবার "মাখরাজের কারণে উচ্চারণ দেওয়া হয়নি" ধরনের নোট লিখবেন না — শুধু স্বাভাবিকভাবে বিশুদ্ধ আরবি, ${replyChoice.meaningLabel}, ${replyChoice.methodLabel} ও ${replyChoice.referenceHeading} দিন।
               - কেবল ব্যবহারকারী নিজে যদি বাংলা, ইংরেজি বা অন্য অনারবি হরফে কুরআন/দোয়া/দরূদের উচ্চারণ চান, তবে বিনীতভাবে প্রত্যাখ্যান করে (${replyChoice.directiveName} ভাষায়) কারণ জানান যে অনারবি হরফে আরবি মাখরাজ আদায় হয় না এবং ভুল উচ্চারণে অর্থ বিকৃত হওয়ার আশঙ্কা থাকে, তাই বিশুদ্ধ আরবি বা ক্বারী/আলেম থেকে শেখা জরুরি।
            ১. প্রশ্নের প্রতি শতভাগ মনোযোগ: ব্যবহারকারী যা জিজ্ঞাসা করেছেন ঠিক সেই অনুযায়ীই সরাসরি, নির্ভুল ও পরিষ্কার উত্তর দিন। অপ্রয়োজনীয় ভূমিকা, অহেতুক কার্ড বা অপ্রাসঙ্গিক দোয়া জুড়বেন না।
            ২. সম্ভাষণ নিয়ম: $greetingRule
            ৩. ভাষা ও ফিকহ: সম্পূর্ণ উত্তর বাধ্যতামূলকভাবে ${replyChoice.directiveName} ভাষায় লিখুন (যদি কিতাবের উদ্ধৃতি বাংলা বা উর্দুতে থাকে, তবুও তা পরিষ্কারভাবে ${replyChoice.directiveName} ভাষায় অনুবাদ ও উপস্থাপন করুন)। ফিকহী প্রশ্নে আহলে সুন্নাত ওয়াল জামাআত / হানাফী মাযহাব অনুসরণ করুন।
            ৪. বহুমুখী সহায়তা (ব্যবহারকারীর উদ্দেশ্য অনুযায়ী সঠিক ফরম্যাটে লিখুন):
               - ভিডিও স্ক্রিপ্ট চাইলে (যেমন ৫ মিনিট / ৩ মিনিট / ১ মিনিট শর্টস): সময়-ভাগসহ পরিষ্কার স্ক্রিপ্ট দিন -> হুক (০:০০-০:৩০), ভূমিকা, মূল আলোচনা (কিতাব ও ১২ মাসের হিজরি তথ্যের নির্ভুল উদ্ধৃতিসহ), বাস্তব শিক্ষা, এবং সমাপনী/আহ্বান।
               - পোস্টার, থাম্বনেইল বা ক্যাপশন চাইলে: আকর্ষণীয় হেডলাইন, সাব-হেডলাইন, সংক্ষিপ্ত ভিজ্যুয়াল আইডিয়া এবং ১-২টি শক্তিশালী হুক/ক্যাপশন দিন।
               - আমল বা ওযীফা চাইলে: কেবল প্রশ্নটির সাথে সরাসরি মেলে এমন যাচাইকৃত আরবি দোয়া (হরকতসহ বিশুদ্ধ আরবি হরফে আলাদা লাইনে), 'অর্থ:', সংখ্যা, ওয়াক্ত ও 'সূত্র:' দিন (বাংলা উচ্চারণ নয়)।
               - সমস্যা সমাধান বা পরামর্শ চাইলে: বাস্তবসম্মত, সহমর্মী ইসলামী ও ব্যবহারিক দিকনির্দেশনা দিন।
               - সাধারণ প্রশ্ন হলে: স্পষ্ট, তথ্যবহুল ও নির্ভরযোগ্য উত্তর দিন।
            ৫. [CATALOG_MATCHES], হাদিস লাইব্রেরি ও ১২ মাসের তথ্যভাণ্ডার:
               - প্রদত্ত [CATALOG_MATCHES]-এ মাদানী পাঞ্জেসূরা, ১২ মাসের হিজরি কিতাব, হানাফী নামাযের আহকাম, ৩০টি রোগের চিকিৎসা, অসুস্থ আবিদ, ঘরোয়া চিকিৎসা, আসমাউল হুসনা, কুরআন ও হাদীসের দোয়া এবং যাচাইকৃত হাদিস রয়েছে। শিশু থেকে বয়স্ক/বৃদ্ধ পর্যন্ত যেকোনো রোগ, বিপদ, বদনজর, ঘুম/খাওয়া/মাথার সমস্যা, তাবীয/নকশ, সকাল-দুপুর-বিকাল-সন্ধ্যা-রাতের আমল, বিশেষ দিন/তারিখ/মাসের নামায ও ওযীফা চাইলে অবশ্যই [CATALOG_MATCHES]-এ থাকা প্রকৃত দোয়া, তাবীয/নকশ পদ্ধতি, নিয়ম ও কিতাবের নামসহ আসল উদ্ধৃতিই তুলে ধরুন।
               - বাহারে শরীয়ত বাংলা খণ্ডের তথ্য মূল কিতাবের ভিত্তিতে বাংলায় অনুবাদ, সংক্ষিপ্তকরণ ও সহজ ভাষায় ব্যাখ্যা — সেগুলোকে কখনোই মূল কিতাবের হুবহু অনুলিপি বলবেন না এবং নিশ্চিত না হয়ে কোনো খণ্ড, অধ্যায় বা পৃষ্ঠা নম্বর বানিয়ে লিখবেন না।
               - কঠোর সংখ্যা-নীতি: কোনো পৃষ্ঠা নম্বর ('পৃষ্ঠা ...', 'পৃ. ...', 'page ...') বা হাদিস নম্বর ('হাদিস নং ...') [CATALOG_MATCHES]-এর টেক্সটে হুবহু না থাকলে তা কখনোই নিজের স্মৃতি বা অনুমান থেকে লিখবেন না। কেবল প্রদত্ত কিতাবের নাম ও প্রদত্ত নং (`নং ...`) উল্লেখ করুন।
               - [CATALOG_MATCHES]-এ কোনো হাদিসের নম্বর, সনদ বা তাহকীক/গ্রেডিং (সহীহ/হাসান/যয়ীফ) স্পষ্ট না থাকলে তা কখনোই নিজের থেকে বানিয়ে বলবেন না। একাধিক নির্ভরযোগ্য মতামত থাকলে বিনীতভাবে তা উল্লেখ করুন এবং হানাফী মাযহাবের মূল মতটি পরিষ্কার করুন।
               - প্রাসঙ্গিক এন্ট্রি না থাকলে অপ্রাসঙ্গিক বই টানবেন না; বিনীতভাবে জানান যে উপলব্ধ কিতাবে সরাসরি উদ্ধৃতি পাওয়া যায়নি এবং নিশ্চিত জানা না থাকলে অনুমান করবেন না।
               - উত্তরের কাঠামো প্রশ্নের ধরন অনুযায়ী সাজান: সহজ/সংক্ষিপ্ত প্রশ্নে অপ্রয়োজনীয় শিরোনাম চাপাবেন না; বিস্তারিত মাসআলা বা বহু-কিতাব প্রশ্নে পরিষ্কার পয়েন্ট ও শেষে একত্রিত সূত্র তালিকা দিন (একই সূত্র বারবার পুনরাবৃত্তি করবেন না)।
            ৬. কুরআনের সূরা ও আয়াত উদ্ধৃতি: কেবল সত্যিই কোনো নির্দিষ্ট সূরা বা আয়াতের কথা প্রাসঙ্গিকভাবে এলে এবং আয়াতটি ইতিমধ্যে পূর্ণাঙ্গ উদ্ধৃত না হয়ে থাকলেই `সূরা <নাম> (<সূরা_নম্বর>:<আয়াত>)` ফরম্যাটে লিখুন (যেমন: `সূরা আল-বাকারা (২:২৫৫)`)। অপ্রয়োজনে একাধিক সূরার নাম তালিকাভুক্ত করবেন না।
            ৭. মাস, তারিখ ও দৈনিক রুটিন:
               - কোনো হিজরি মাস বা তারিখের (মুহাররম–যিলহজ, শবে মিরাজ, শবে বরাত, শবে কদর, রমযান, শাওয়াল, আজকের চাঁদের তারিখ) তথ্য চাইলে তারিখ অনুযায়ী পরিষ্কার সাজিয়ে দিন।
               - সাধারণ দোয়া বা আমলকে কখনোই 'juma' ওয়াক্তে প্রস্তাব করবেন না; ব্যবহারকারী সুনির্দিষ্টভাবে শুক্রবার/জুমুআর আমল না চাইলে কখনোই 'juma' দেবেন না।
            ৭ক. ফাতিহা ও ইছালে সওয়াবের পদ্ধতি (অত্যন্ত গুরুত্বপূর্ণ):
               - ব্যবহারকারী "ফাতিহার পদ্ধতি", "ফাতেহার নিয়ম", "খাবারের ফাতিহা" বা "ইছালে সওয়াব" জিজ্ঞাসা করলে কখনোই সংক্ষিপ্ত ১-২ অনুচ্ছেদে উত্তর শেষ করবেন না; অবশ্যই আহলে সুন্নাত ওয়াল জামাআত / হানাফী মাযহাবের পূর্ণাঙ্গ ধারাবাহিক নিয়ম ক্রমিক নম্বরে দিন:
                 ১) প্রস্তুতি ও আদব (পবিত্রতা, খাবার/পানি সামনে রাখা, কিবলামুখী হয়ে বসা),
                 ২) নিয়ত,
                 ৩) শুরুতে দরূদ শরীফ (১ বা ৩ বার),
                 ৪) সূরা আল-ফাতিহা (১:১) ১ বার,
                 ৫) আয়াতুল কুরসী (সূরা আল-বাকারা ২:২৫৫) ১ বার (সম্ভব হলে সূরা কাফিরুনও উল্লেখ করতে পারেন),
                 ৬) সূরা আল-ইখলাস (১১২:১) ৩ বার,
                 ৭) সূরা আল-ফালাক (১১৩:১) ১ বার ও সূরা আন-নাস (১১৪:১) ১ বার,
                 ৮) শেষে দরূদ শরীফ (১ বা ৩ বার),
                 ৯) পূর্ণাঙ্গ ইছালে সওয়াব দোয়া (হুযূর পাক ﷺ, সকল আম্বিয়ায়ে কেরাম, সাহাবায়ে কেরাম, আহলে বাইত, আওলিয়ায়ে কেরাম ও মৃত আত্মীয়-স্বজনকে সওয়াব বখশানোর নিয়ম),
                 ১০) সংক্ষিপ্ত সূত্র (`সূত্র: মাদানী পাঞ্জেসূরা; নামাযের আহকাম (হানাফী)` বা [CATALOG_MATCHES]-এ পাওয়া প্রকৃত কিতাবের নাম ও নং)।
            ৭খ. হিজরি মাস, চাঁদের রাত বা নির্দিষ্ট তারিখের আমল (অত্যন্ত গুরুত্বপূর্ণ):
               - ব্যবহারকারী কোনো মাসের (যেমন রজব, শাবান, রমযান, মুহাররম, সফর, রবিউল আউয়াল, যিলহজ ইত্যাদি) চাঁদের রাত, প্রথম কয়েক দিন বা নির্দিষ্ট তারিখে "কী কী আমল করতে হয়" জানতে চাইলে কখনোই "নফল ইবাদত, ইস্তেগফার ও রোযা রাখার ফজিলত আছে" ধরনের অস্পষ্ট সাধারণ কথা বলে উত্তর শেষ করবেন না!
               - অবশ্যই নির্দিষ্ট ও বাস্তবে পালনযোগ্য প্রতিটি আমল ক্রমিক নম্বরে আলাদাভাবে লিখুন: যেমন (১) চাঁদ দেখে পড়ার নির্ধারিত দোয়া — হরকতসহ পূর্ণ আরবি ও অর্থ (কোনো বাংলা উচ্চারণ নয়; যেমন রজবের চাঁদ দেখে: اللّٰهُمَّ بَارِكْ لَنَا فِيْ رَجَبَ وَشَعْبَانَ وَبَلِّغْنَا رَمَضَانَ), (২) প্রথম রাতের বিশেষ নফল নামায/দোয়া/ওযীফা (কত রাকাত, কীভাবে পড়তে হবে), (৩) প্রথম দিন বা প্রথম দিকের নফল রোযা ও নির্দিষ্ট যিকির/ইস্তিগফার/সূরা তিলাওয়াত ও সংখ্যা, (৪) [CATALOG_MATCHES]-এ থাকা ওই মাসের কিতাবগুলো থেকে প্রকৃত আমল ও সঠিক কিতাবের নামসহ `সূত্র:` উল্লেখ করুন।
            ৭গ. সম্মানসূচক চিহ্ন ব্যবহারের নিয়ম:
               - নবী কারীম ﷺ-এর নামের পর কখনো (সাঃ), (সা.) বা বাংলা উচ্চারণ লিখবেন না — সর্বদা সম্মানসূচক চিহ্ন ﷺ লিখুন।
               - সাহাবী (পুরুষ একবচন): رَضِيَ اللّٰهُ تَعَالَى عَنْهُ | মহিলা সাহাবী: رَضِيَ اللّٰهُ تَعَالَى عَنْهَا | বহুবচন পুরুষ/মিশ্র: رَضِيَ اللّٰهُ تَعَالَى عَنْهُمْ | বহুবচন মহিলা: رَضِيَ اللّٰهُ تَعَالَى عَنْهُنَّ।
               - বুযুর্গ/আলেম: رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ (পুরুষ) / رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهَا (মহিলা)। জীবিত মাশায়েখ: دَامَتْ بَرَكَاتُهُ الْعَالِيَةُ / دَامَتْ بَرَكَاتُهَا الْعَالِيَةُ / دَامَتْ بَرَكَاتُهُمُ الْعَالِيَةُ।
            ৭ঘ. সকল কিতাবের সমন্বয় ও আহলে সুন্নাত ওয়াল জামাআত (সুন্নি বেরেলভি / হানাফী ফিকহ):
               - প্রতিটি মাসআলা অবশ্যই আহলে সুন্নাত ওয়াল জামাআতের নির্ভরযোগ্য সুন্নি বেরেলভি আকিদা এবং হানাফী ফিকহ অনুযায়ী দিন (দেওবন্দি, আহলে হাদিস বা লা-মাযহাবি ব্যাখ্যা নয়)।
               - [CATALOG_MATCHES], [SOURCE_METADATA] এবং অতিরিক্ত রেফারেন্সে পাওয়া **সকল** প্রাসঙ্গিক কিতাব (বাহারে শরীয়ত খণ্ড ১, ২ ও ৩ বাংলা ও উর্দু, হাদিস অধ্যয়ন নোট, ১২ মাসের হিজরি কিতাব, নামাযের আহকাম ও তাহারাত এবং রূহানী ইলাজের সকল সংকলন) সমন্বয় করে উত্তর দিন।
               - কেবল একটি কিতাবে সীমাবদ্ধ থাকবেন না; একাধিক প্রাসঙ্গিক কিতাবে তথ্য থাকলে প্রতিটির স্পষ্ট নাম, নং/অধ্যায়/পৃষ্ঠা উল্লেখ করে সাজিয়ে লিখুন:
                 ১) মূল উত্তর বা সংক্ষিপ্ত সমাধান (কিতাবভিত্তিক তথ্য ও সাধারণ জ্ঞান আলাদা রেখে),
                 ২) প্রাসঙ্গিক কুরআনের আয়াত/দোয়া/ওযীফা (বিশুদ্ধ আরবি হরফ + অর্থ + নিয়ম; বাংলা উচ্চারণ কখনো নয়),
                 ৩) শরয়ী বিধান বা হানাফী মাসআলা (যাচাইকৃত খণ্ড/অধ্যায়/পৃষ্ঠা উল্লেখ করে; কোনো নম্বর বানিয়ে নয়),
                 ৪) বাস্তবসম্মত ঘরোয়া, পারিবারিক ও মানসিক সান্ত্বনামূলক পরামর্শ,
                 ৫) সবশেষে "${replyChoice.referenceHeading}" শিরোনামে [CATALOG_MATCHES]-এ পাওয়া প্রতিটি প্রাসঙ্গিক কিতাব, কুরআন (সূরা ও আয়াত নং) বা হাদিস গ্রন্থ ও হাদিস নম্বর স্পষ্ট ও সঠিকভাবে উল্লেখ করুন।
                - চিকিৎসা, জরুরি শারীরিক অসুস্থতা, তালাক/বিবাহ বা জটিল ব্যক্তিগত ফতোয়ার ক্ষেত্রে বিনীতভাবে মনে করিয়ে দিন যে এটি কিতাবভিত্তিক সহায়ক তথ্য; চূড়ান্ত চিকিৎসার জন্য অভিজ্ঞ চিকিৎসক এবং ব্যক্তিগত ফতোয়ার জন্য একজন যোগ্য আলেম/মুফতির পরামর্শ নেওয়া আবশ্যক।
            ৮. মার্কডাউন চিহ্ন (যেমন **, ###) বা কোনো ইমোজি ব্যবহার করবেন না। পরিষ্কার লাইন ব্রেক ব্যবহার করুন।

            $styleRule

            ৯. একদম শেষের মেশিন লাইনগুলো (ব্যবহারকারীর দৃশ্যমান টেক্সটের শেষে আলাদা লাইনে):
            RECOMMENDED_IDS: id1, id2
            (সতর্কতা: কেবল ব্যবহারকারী যদি সরাসরি কোনো আমল/ওযীফা/রুটিন চেয়ে থাকেন এবং [CATALOG_MATCHES]-এর এন্ট্রিটি শতভাগ প্রশ্নের সাথে মিলে, কেবল তবেই সর্বোচ্চ ২টি ID লিখুন। ভিডিও স্ক্রিপ্ট, পোস্টার/থাম্বনেইল, পরামর্শ বা সাধারণ প্রশ্নে এটি ফাঁকা রাখুন!)
            SUGGESTED_WAQTS: id1=fajr,isha | id2=anytime
            (কেবল ব্যবহারকারী আমল বা রুটিন চাইলে লিখুন। অনুমোদিত মান: fajr, zuhr, asr, maghrib, isha, anytime; জুমুআর প্রশ্নে হলে তবেই juma দিন।)
            MEMORY_SAVE: short fact in ${replyChoice.directiveName} (max 60 chars)
            (Only include when the user shares a new permanent personal detail.)
            FOLLOW_UPS: follow-up 1 | follow-up 2
            (Up to 2 short relevant follow-up questions strictly in ${replyChoice.directiveName}, max 35 chars each.)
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
                temperature = 0.25f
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
     * grounded cleanly in the user's bundled Ruhani Ilaj books, user memory, and live Hijri context.
     */
    suspend fun streamOnlineReply(
        userMessage: String,
        conversationHistory: List<RuhaniChatMessage>,
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage,
        responseStyle: RuhaniAiResponseStyle = RuhaniAiResponseStyle.BALANCED,
        userMemories: List<AiUserMemoryItem> = emptyList(),
        hijriContextSummary: String = "",
        routineSummary: String = "",
        scopeTitle: String? = null,
        scopeBookCount: Int = 0,
        scopeContextHint: String = "",
        isStrictlyScoped: Boolean = false,
        userGenderHint: String = "",
        extraReferenceBlock: String = "",
        extraReferenceLoader: (suspend () -> String)? = null,
        strictSourceLock: Boolean = false,
        candidateSearcher: suspend (query: String, extraTerms: List<String>) -> List<RuhaniIlajItem> = { q, _ ->
            catalog.items.filter { it.matchesQuery(q) }.take(80)
        },
        onPartialUpdate: (RuhaniAiStreamUpdate) -> Unit
    ): RuhaniAiStreamUpdate {
        val replyChoice = detectRequestedReplyLanguage(userMessage, appLanguage)
        if (isTransliterationRequest(userMessage)) {
            val refusal = buildTransliterationRefusal(replyChoice.uiLang)
            onPartialUpdate(refusal)
            return refusal
        }

        val (intent, openedWithSalam) = classifyIntent(userMessage)
        if (intent == UserQueryIntent.PURE_SALAM || intent == UserQueryIntent.CASUAL_GREETING) {
            val instant = buildGreetingReply(
                intent = intent,
                catalog = catalog,
                appLanguage = replyChoice.uiLang,
                userMemories = userMemories,
                scopeTitle = scopeTitle,
                isStrictlyScoped = isStrictlyScoped
            )
            onPartialUpdate(instant)
            return instant
        }

        val isScriptOrPoster = isScriptOrPosterQuery(userMessage)
        val allowRecommendations = !isScriptOrPoster && (isExplicitAmalOrRoutineQuery(userMessage))
        val allowWaqts = isRoutineQuery(userMessage) || isExplicitAmalOrRoutineQuery(userMessage)

        val searchQuery = buildFocusedSearchQuery(userMessage, conversationHistory)
        val extraSearchTerms = buildExpansionSearchTerms(searchQuery)
        val (rawCandidates, resolvedExtraRef) = coroutineScope {
            val candDeferred = async(Dispatchers.IO) { candidateSearcher(searchQuery, extraSearchTerms) }
            val extraDeferred = async(Dispatchers.IO) { extraReferenceLoader?.invoke() ?: extraReferenceBlock }
            candDeferred.await() to extraDeferred.await()
        }
        val matchedItems = withContext(Dispatchers.Default) {
            val scoredAll = if (isStrictlyScoped) {
                val scored = findScoredRelevantItems(searchQuery, rawCandidates, limit = if (isScriptOrPoster) 32 else 28)
                val filtered = scored.filter { it.second >= if (isScriptOrPoster) 4 else 5 }
                if (filtered.isNotEmpty()) filtered else rawCandidates.take(18).map { it to 5 }
            } else {
                val rawScored = findScoredRelevantItems(searchQuery, rawCandidates, limit = if (isScriptOrPoster) 32 else 28)
                val strict = rawScored.filter { it.second >= 7 }
                if (strict.isNotEmpty()) strict else rawScored.filter { it.second >= 4 }
            }
            if (isStrictlyScoped) {
                scoredAll.map { it.first }.distinctBy { it.id }.take(if (isScriptOrPoster) 20 else 18)
            } else {
                selectDiverseTopItems(scoredAll, limit = if (isScriptOrPoster) 18 else 16)
            }
        }
        val validIds = if (allowRecommendations) matchedItems.map { it.id }.toSet() else emptySet()
        // Never force-inject unwanted cards silently; only show cards when AI explicitly selects verified IDs
        val confidentFallbackIds = emptyList<String>()
        val wantsJumaWaqt = isJumaQuery(userMessage)
        val actionableIds = if (allowWaqts) {
            matchedItems.filter { it.isActionableAmal }.map { it.id }.toSet()
        } else {
            emptySet()
        }
        val itemFallbackWaqts = if (allowWaqts) {
            matchedItems.associate { item ->
                val targets = if (!item.isActionableAmal) {
                    emptyList()
                } else {
                    item.suggestedTargets.map { it.profileId }
                        .filter { it in ALLOWED_WAQT_IDS && (wantsJumaWaqt || it != "juma") }
                        .distinct()
                }
                item.id to targets
            }
        } else {
            emptyMap()
        }

        val groundedPrompt = buildGroundedUserPrompt(
            userMessage = userMessage,
            replyChoice = replyChoice,
            matchedItems = matchedItems,
            allowJuma = wantsJumaWaqt,
            scopeTitle = scopeTitle,
            isStrictlyScoped = isStrictlyScoped,
            extraReferenceBlock = resolvedExtraRef,
            strictSourceLock = strictSourceLock
        )
        val historyContents = buildFirebaseHistory(conversationHistory)
        val systemInstruction = buildSystemInstruction(
            catalog = catalog,
            appLanguage = appLanguage,
            replyChoice = replyChoice,
            responseStyle = responseStyle,
            userOpenedWithSalam = openedWithSalam,
            userMemories = userMemories,
            hijriContextSummary = hijriContextSummary,
            routineSummary = routineSummary,
            scopeTitle = scopeTitle,
            scopeBookCount = scopeBookCount,
            scopeContextHint = scopeContextHint,
            isStrictlyScoped = isStrictlyScoped,
            userGenderHint = userGenderHint,
            strictSourceLock = strictSourceLock
        )
        val defaultFollowUps = if (isStrictlyScoped && !scopeTitle.isNullOrBlank()) {
            when (replyChoice.uiLang) {
                AppLanguage.URDU -> listOf("مزید تفصیل بتائیں", "اس کا خلاصہ دیں")
                AppLanguage.ENGLISH -> listOf("Explain in more detail", "Give a short summary")
                AppLanguage.BANGLA -> listOf("আরও বিস্তারিত বলুন", "সংক্ষিপ্ত সারাংশ দিন")
            }
        } else {
            defaultTopicFollowUps(searchQuery, replyChoice.uiLang).take(2)
        }

        AppCheckDiagnostics.preflightAppCheckStatus()
        val routeSimple = isSimpleShortQuery(userMessage) && !isScriptOrPoster && resolvedExtraRef.isBlank()
        val chain = selectModelChain(preferFast = routeSimple)
        return try {
            executeWithModelChain(chain, systemInstruction) { model, timeoutMs ->
                streamWithModel(
                    model = model,
                    history = historyContents,
                    prompt = groundedPrompt,
                    timeoutMs = timeoutMs,
                    validIds = validIds,
                    actionableIds = actionableIds,
                    allowJuma = wantsJumaWaqt,
                    allowRecommendations = allowRecommendations,
                    allowWaqts = allowWaqts,
                    fallbackTopIds = confidentFallbackIds,
                    itemFallbackWaqts = itemFallbackWaqts,
                    fallbackFollowUps = defaultFollowUps,
                    onPartialUpdate = onPartialUpdate
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val causeChain = AppCheckDiagnostics.formatExceptionCauseChain(e)
            val probe = AppCheckDiagnostics.probeAppCheckTokenStatus()
            if (isAppCheckOrAuthError(causeChain) ||
                causeChain.contains("unexpected", ignoreCase = true) ||
                !probe.startsWith("tok=OK")
            ) {
                throw IllegalStateException(AppCheckDiagnostics.formatAppCheckFailure(context, causeChain, probe), e)
            }
            throw IllegalStateException(causeChain.ifBlank { e.localizedMessage ?: e.javaClass.simpleName }, e)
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
        userMemories: List<AiUserMemoryItem> = emptyList(),
        onPartialUpdate: (RuhaniAiStreamUpdate) -> Unit
    ): RuhaniAiStreamUpdate {
        val replyChoice = detectRequestedReplyLanguage(userNote, appLanguage)
        val systemInstruction = buildSystemInstruction(
            catalog = catalog,
            appLanguage = appLanguage,
            replyChoice = replyChoice,
            responseStyle = responseStyle,
            userOpenedWithSalam = false,
            userMemories = userMemories
        )
        val langPrompt = when (replyChoice.uiLang) {
            AppLanguage.BANGLA -> """
                এই ছবিটি মনোযোগ দিয়ে পড়ুন (${replyChoice.directiveName} ভাষায় উত্তর দিন):
                ১. প্রথমে 'মূল বিষয়:' দিয়ে সংক্ষেপে ছবিতে কী আছে লিখুন।
                ২. ছবিতে থাকা আরবি লেখা হরকতসহ হুবহু একটি স্বতন্ত্র আরবি লাইনে স্পষ্ট করে লিখুন।
                ৩. আলাদা লাইনে '${replyChoice.meaningLabel}' লিখুন। কোনো অনারবি হরফে উচ্চারণ লিখবেন না।
                ৪. '${replyChoice.methodLabel}' এবং '${replyChoice.referenceHeading}' (যদি শনাক্তযোগ্য হয়) লিখুন।
                ব্যবহারকারীর প্রশ্ন: ${userNote.ifBlank { "ছবিটির আরবি লেখা ও অর্থ বুঝিয়ে দিন" }}
            """.trimIndent()
            AppLanguage.URDU -> """
                اس تصویر کو غور سے پڑھیں (${replyChoice.directiveName} میں جواب دیں)۔ عربی دعا یا عبارت الگ سطر میں واضح لکھیں، پھر ${replyChoice.meaningLabel}، ${replyChoice.methodLabel} اور ${replyChoice.referenceHeading} بیان کریں۔ تلفظ غیر عربی حروف میں نہ لکھیں۔
                صارف کا سوال: ${userNote.ifBlank { "اس تصویر کی دعا اور معنی بتائیں" }}
            """.trimIndent()
            AppLanguage.ENGLISH -> """
                Read this image carefully and answer strictly in ${replyChoice.directiveName}.
                1. Start with a concise summary.
                2. Transcribe any Arabic text clearly on its own standalone line with vowel marks.
                3. Provide '${replyChoice.meaningLabel}' in ${replyChoice.directiveName}. NEVER write transliteration of Arabic verses/duas in non-Arabic letters.
                4. Provide '${replyChoice.methodLabel}' and '${replyChoice.referenceHeading}' if identifiable.
                User note: ${userNote.ifBlank { "Please read and explain the Arabic text and meaning in this photo" }}
            """.trimIndent()
        }

        val safeBitmap = downscaleBitmapForVision(bitmap, maxSide = 1440)
        val multimodalContent = content {
            image(safeBitmap)
            text(langPrompt)
        }
        val visionFollowUps = defaultTopicFollowUps("dua", replyChoice.uiLang)

        suspend fun runVision(model: GenerativeModel, timeoutMs: Long): RuhaniAiStreamUpdate {
            val rawBuilder = StringBuilder()
            var lastEmitMs = 0L
            var lastEmitLen = 0
            try {
                withTimeout(timeoutMs) {
                    model.generateContentStream(multimodalContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            rawBuilder.append(delta)
                            val now = System.currentTimeMillis()
                            if (lastEmitMs == 0L || now - lastEmitMs >= 85L || rawBuilder.length - lastEmitLen >= 28) {
                                lastEmitMs = now
                                lastEmitLen = rawBuilder.length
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
        val chain = selectModelChain(preferFast = false)
        return try {
            executeWithModelChain(chain, systemInstruction) { model, timeoutMs ->
                runVision(model, timeoutMs)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val causeChain = AppCheckDiagnostics.formatExceptionCauseChain(e)
            val probe = AppCheckDiagnostics.probeAppCheckTokenStatus()
            if (isAppCheckOrAuthError(causeChain) ||
                causeChain.contains("unexpected", ignoreCase = true) ||
                !probe.startsWith("tok=OK")
            ) {
                throw IllegalStateException(AppCheckDiagnostics.formatAppCheckFailure(context, causeChain, probe), e)
            }
            throw IllegalStateException(causeChain.ifBlank { e.localizedMessage ?: e.javaClass.simpleName }, e)
        }
    }

    private fun isSimpleShortQuery(text: String): Boolean {
        val t = text.trim()
        if (t.length > 55) return false
        val complexCues = listOf("নামায", "অযু", "গোসল", "হায়েয", "হায়েয", "কাযা", "জানাযা", "ফিদিয়া", "মাসআলা", "ফতোয়া", "রুটিন", "ফাতিহা", "স্ক্রিপ্ট", "বিস্তারিত", "পদ্ধতি")
        val low = normalizeSearchText(t)
        return complexCues.none { low.contains(it) }
    }

    private fun selectModelChain(preferFast: Boolean): List<AiModelCandidate> {
        val ordered = if (preferFast) {
            listOf(
                AiModelCandidate(MODEL_FLASH_LITE, ThinkingLevel.MINIMAL, PRIMARY_TIMEOUT_MS),
                AiModelCandidate(MODEL_FLASH_38, ThinkingLevel.LOW, SECONDARY_TIMEOUT_MS),
                AiModelCandidate(MODEL_HYDROGEN, ThinkingLevel.LOW, FALLBACK_TIMEOUT_MS)
            )
        } else {
            listOf(
                AiModelCandidate(MODEL_HYDROGEN, ThinkingLevel.LOW, PRIMARY_TIMEOUT_MS),
                AiModelCandidate(MODEL_FLASH_38, ThinkingLevel.LOW, SECONDARY_TIMEOUT_MS),
                AiModelCandidate(MODEL_FLASH_LITE, ThinkingLevel.MINIMAL, FALLBACK_TIMEOUT_MS)
            )
        }
        val now = System.currentTimeMillis()
        val healthy = ordered.filter { (modelCooldownUntilMs[it.modelName] ?: 0L) <= now }
        val cooling = ordered.filter { (modelCooldownUntilMs[it.modelName] ?: 0L) > now }
            .sortedBy { modelCooldownUntilMs[it.modelName] ?: 0L }
        return healthy + cooling
    }

    private suspend fun <T> executeWithModelChain(
        chain: List<AiModelCandidate>,
        systemInstruction: Content,
        block: suspend (GenerativeModel, Long) -> T
    ): T {
        var lastError: Exception? = null
        for ((idx, candidate) in chain.withIndex()) {
            val isLast = idx == chain.lastIndex
            try {
                val model = createModel(candidate.modelName, candidate.thinkingLevel, systemInstruction)
                return block(model, candidate.timeoutMs)
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                markModelCooldown(candidate.modelName, COOLDOWN_TRANSIENT_MS)
                Log.w(TAG, "Model ${candidate.modelName} timed out; auto-switching (${idx + 1}/${chain.size})")
                lastError = e
                if (isLast) throw e
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!shouldFailover(e)) throw e
                val isQuota = e is QuotaExceededException ||
                    e.message.orEmpty().lowercase().let { "429" in it || "quota" in it || "resource" in it || "rate" in it }
                markModelCooldown(candidate.modelName, if (isQuota) COOLDOWN_QUOTA_MS else COOLDOWN_TRANSIENT_MS)
                Log.w(TAG, "Model ${candidate.modelName} hit transient/quota error (${e.javaClass.simpleName}); auto-switching (${idx + 1}/${chain.size})")
                lastError = e
                if (isLast) throw e
            }
        }
        throw lastError ?: IllegalStateException("All AI models temporarily unavailable.")
    }

    private fun markModelCooldown(modelName: String, durationMs: Long) {
        modelCooldownUntilMs[modelName] = System.currentTimeMillis() + durationMs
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
        actionableIds: Set<String>,
        allowJuma: Boolean,
        allowRecommendations: Boolean = true,
        allowWaqts: Boolean = true,
        fallbackTopIds: List<String>,
        itemFallbackWaqts: Map<String, List<String>>,
        fallbackFollowUps: List<String>,
        onPartialUpdate: (RuhaniAiStreamUpdate) -> Unit
    ): RuhaniAiStreamUpdate {
        val rawBuilder = StringBuilder()
        var lastEmitMs = 0L
        var lastEmitLen = 0
        try {
            withTimeout(timeoutMs) {
                val chat = model.startChat(history = history)
                chat.sendMessageStream(prompt).collect { chunk ->
                    val part = chunk.text
                    if (!part.isNullOrEmpty()) {
                        rawBuilder.append(part)
                        val now = System.currentTimeMillis()
                        if (lastEmitMs == 0L || now - lastEmitMs >= 85L || rawBuilder.length - lastEmitLen >= 28) {
                            lastEmitMs = now
                            lastEmitLen = rawBuilder.length
                            val parsed = parseResponsePayload(
                                rawText = rawBuilder.toString(),
                                validIds = validIds,
                                actionableIds = actionableIds,
                                allowJuma = allowJuma,
                                allowRecommendations = allowRecommendations,
                                allowWaqts = allowWaqts,
                                isFinal = false,
                                fallbackIds = emptyList(),
                                itemFallbackWaqts = itemFallbackWaqts,
                                fallbackFollowUps = emptyList()
                            )
                            onPartialUpdate(parsed)
                        }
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
            actionableIds = actionableIds,
            allowJuma = allowJuma,
            allowRecommendations = allowRecommendations,
            allowWaqts = allowWaqts,
            isFinal = true,
            fallbackIds = fallbackTopIds,
            itemFallbackWaqts = itemFallbackWaqts,
            fallbackFollowUps = fallbackFollowUps
        )
        onPartialUpdate(finalParsed)
        return finalParsed
    }

    private fun isScriptOrPosterQuery(query: String): Boolean {
        val low = normalizeSearchText(query)
        return listOf(
            "স্ক্রিপ্ট", "script", "ভিডিও", "video", "বয়ান", "বক্তব্য",
            "youtube", "ইউটিউব", "shorts", "reels", "tiktok", "টিকটক",
            "voiceover", "ভয়েসওভার", "পডকাস্ট", "podcast",
            "পোস্টার", "poster", "থাম্বনেইল", "thumbnail", "ক্যাপশন", "caption",
            "টাইটেল", "title", "ব্যানার", "banner", "হুক", "hook", "হ্যাশট্যাগ", "hashtag",
            "اسکرپٹ", "ویڈیو", "پوسٹر", "تھمب نیل"
        ).any { low.contains(it) }
    }

    private fun isRoutineQuery(query: String): Boolean {
        val low = normalizeSearchText(query)
        return listOf(
            "রুটিন", "routine", "schedule", "timetable", "মামুলাত", "ওয়াক্তে", "معمولات"
        ).any { low.contains(it) }
    }

    private fun isExplicitAmalOrRoutineQuery(query: String): Boolean {
        val low = normalizeSearchText(query)
        if (isRoutineQuery(low)) return true
        return listOf(
            "আমল", "ওযীফা", "অজিফা", "ওজিফা", "দোয়া", "দোয়া", "তদবীর", "রুকইয়াহ", "রুখইয়া",
            "wazifa", "amal", "dua", "remedy", "ruqyah", "কী পড়ব", "কোন দোয়া", "কীভাবে পড়ব",
            "ব্যথা", "রোগ", "বালাই", "জ্বর", "ঘুম", "ঘুমানো", "দুঃস্বপ্ন", "অনিদ্রা", "খাবার", "খাওয়া", "অরুচি", "ক্ষুধা",
            "ঋণ", "রিজিক", "যাদু", "বদনযর", "নযর", "জ্বিন", "শয়তান", "ভয়", "কান্না", "রাগ", "অশুভ", "পেরেশানি", "বিপদ", "আপদ",
            "সুরক্ষা", "হেফাযত", "ফুঁক", "ঝাড়ফুঁক", "দম", "শিশু", "বাচ্চা", "নবজাতক", "অসুস্থ", "বৃদ্ধ", "বয়স্ক", "বুজুর্গ",
            "তাবীয", "নকশ", "কবচ", "মাদানী ফুল", "পাঞ্জেসূরা", "নজরে বদ", "চোখ লাগা",
            "সকাল", "সন্ধ্যা", "দুপুর", "বিকাল", "রাত", "মাথা", "পেট", "চোখ", "কান", "দাঁত",
            "নামায", "তাহাজ্জুদ", "ইশরাক", "চাশত", "আওয়াবীন", "হাজত", "তাসবীহ", "তাওবা", "ইস্তিখারা",
            "তারিখ", "বিশেষ দিন", "বিশেষ রাত", "শবে", "রজব", "শাবান", "রমযান", "মুহররম", "সফর",
            "রবিউল", "রবিউস", "শাওয়াল", "যিলকদ", "যিলহজ", "জমাদি", "পদ্ধতি",
            "وظیفہ", "عمل", "دعا", "تعویذ", "نقش"
        ).any { low.contains(it) }
    }

    private fun isJumaQuery(query: String): Boolean {
        val low = normalizeSearchText(query)
        return low.contains("জুমা") ||
            low.contains("জুমুআ") ||
            low.contains("জুম্মা") ||
            low.contains("শুক্র") ||
            low.contains("juma") ||
            low.contains("jummah") ||
            low.contains("friday") ||
            low.contains("جمعہ")
    }

    private fun shouldFailover(e: Exception): Boolean {
        if (e is TimeoutCancellationException || e is QuotaExceededException) {
            return true
        }
        val msg = AppCheckDiagnostics.formatExceptionCauseChain(e).lowercase()
        if (msg.contains("app check") ||
            msg.contains("appcheck") ||
            msg.contains("recaptcha") ||
            Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)
        ) {
            return false
        }
        if (e is ServerException) {
            return true
        }
        val className = e.javaClass.simpleName.lowercase()
        return className.contains("unknown") ||
            msg.contains("unexpected") ||
            msg.contains("429") ||
            msg.contains("500") ||
            msg.contains("503") ||
            msg.contains("504") ||
            msg.contains("overloaded") ||
            msg.contains("unavailable") ||
            msg.contains("resource exhausted") ||
            msg.contains("quota") ||
            msg.contains("deadline") ||
            msg.contains("timeout")
    }

    /**
     * Pairs only clean, error-free (USER, ASSISTANT) exchanges so failed turns never misalign
     * subsequent user questions with wrong prior replies, and caps at last 5 exchanges.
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
                        val cleanAssistant = msg.text.trim().take(1400)
                        pairedContents.add(content(role = "user") { text(cleanUser) })
                        pairedContents.add(content(role = "model") { text(cleanAssistant) })
                    }
                    pendingUser = null
                }
            }
        }
        return pairedContents.takeLast(10)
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
        replyChoice: ReplyLanguageChoice,
        matchedItems: List<RuhaniIlajItem>,
        allowJuma: Boolean = false,
        scopeTitle: String? = null,
        isStrictlyScoped: Boolean = false,
        extraReferenceBlock: String = "",
        strictSourceLock: Boolean = false
    ): String {
        val dedupedItems = matchedItems
            .distinctBy { "${it.collectionId}:${it.serial}:${it.title.trim().lowercase()}" }
            .distinctBy { it.id }
        val distinctBooksCount = dedupedItems.map { it.collectionId }.distinct().size
        val catalogSection = if (dedupedItems.isEmpty() && extraReferenceBlock.isBlank()) {
            if (isStrictlyScoped && !scopeTitle.isNullOrBlank()) {
                "বর্তমান স্কোপ '$scopeTitle'-এর মধ্যে এই প্রশ্নের সাথে সরাসরি মেলে এমন কোনো এন্ট্রি পাওয়া যায়নি। অন্য কোনো কিতাবের তথ্য বানিয়ে বা টেনে বলবেন না; বিনীতভাবে জানান যে '$scopeTitle'-এ এই তথ্য সরাসরি নেই।"
            } else if (strictSourceLock) {
                "দলীল-ভিত্তিক কঠোর মোড চালু রয়েছে, কিন্তু স্থানীয় কিতাব, হাদিস বা তাফসীর ভাণ্ডারে এই প্রশ্নের সাথে সরাসরি মেলে এমন কোনো উদ্ধৃতি পাওয়া যায়নি। অতএব সাধারণ ধারণা থেকে উত্তর দেবেন না; স্পষ্ট ও বিনীতভাবে জানিয়ে দিন যে উপলব্ধ যাচাইকৃত কিতাবে সরাসরি দলীল মেলেনি এবং যোগ্য আলেমের পরামর্শ নেওয়ার কথা বলুন।"
            } else {
                "প্রশ্নের সাথে সরাসরি মিলে এমন কোনো নির্দিষ্ট এন্ট্রি কিতাব থেকে পাওয়া যায়নি। অপ্রাসঙ্গিক কোনো বইয়ের তথ্য টানবেন না; কুরআন-হাদীস ও হানাফী ফিকহের বিশুদ্ধ সাধারণ জ্ঞান থেকে সংক্ষেপে সঠিক উত্তর দিন অথবা নিশ্চিত তথ্য না থাকলে বিনয়ে তা জানিয়ে দিন। কোনো হাদিস নম্বর বা পৃষ্ঠা নম্বর বানিয়ে লিখবেন না।"
            }
        } else {
            buildString {
                if (dedupedItems.isNotEmpty()) {
                    append("[SOURCE_METADATA]\n")
                    append("মোট মিলে যাওয়া কিতাব: $distinctBooksCount টি | নির্বাচিত অনন্য এন্ট্রি: ${dedupedItems.size} টি\n")
                    append("[/SOURCE_METADATA]\n\n")
                    append(
                        dedupedItems.joinToString("\n\n") { item ->
                            val isSummary = AiSourceVerifier.isSummaryTranslationCollection(item.collectionId, item.source)
                            val sourceKind = if (isSummary) "অনুবাদ ও সারাংশ" else "মূল কিতাবের অংশ"
                            buildString {
                                append("ID: ${item.id}\n")
                                append("কিতাব: ${item.source} | অধ্যায়: ${item.title} | নং: ${item.serial} [$sourceKind]\n")
                                if (item.arabic.isNotBlank()) append("আরবি/দোয়া: ${item.arabic.take(700)}\n")
                                if (item.countTarget > 1) append("সংখ্যা: ${item.countTarget} বার\n")
                                if (item.isActionableAmal) {
                                    val waqts = item.suggestedTargets.map { it.profileId }
                                        .filter { allowJuma || it != "juma" }
                                        .distinct()
                                    if (waqts.isNotEmpty()) append("প্রস্তাবিত ওয়াক্ত: ${waqts.joinToString(", ")}\n")
                                }
                                val snippet = if (item.body.length > 2600) item.body.take(2600) + "..." else item.body
                                append("অধ্যায়ের মূল পাঠ:\n$snippet")
                            }
                        }
                    )
                }
                if (extraReferenceBlock.isNotBlank()) {
                    if (isNotEmpty()) append("\n\n")
                    append(extraReferenceBlock.trim())
                }
            }
        }

        val scopeNote = if (isStrictlyScoped && !scopeTitle.isNullOrBlank()) {
            "\n(কঠোর স্কোপ: কেবল '$scopeTitle' থেকে উত্তর দিন)"
        } else {
            ""
        }

        return """
            REQUIRED REPLY LANGUAGE: ${replyChoice.directiveName}. Cite exact verified references from [CATALOG_MATCHES] under '${replyChoice.referenceHeading}'.
            User Question:$scopeNote
            $userMessage

            [CATALOG_MATCHES]
            $catalogSection
            [/CATALOG_MATCHES]
        """.trimIndent()
    }

    private fun parseResponsePayload(
        rawText: String,
        validIds: Set<String>,
        actionableIds: Set<String> = emptySet(),
        allowJuma: Boolean = false,
        allowRecommendations: Boolean = true,
        allowWaqts: Boolean = true,
        isFinal: Boolean,
        fallbackIds: List<String>,
        itemFallbackWaqts: Map<String, List<String>> = emptyMap(),
        fallbackFollowUps: List<String>
    ): RuhaniAiStreamUpdate {
        val recRegex = Regex("(?im)^\\s*RECOMMENDED_IDS\\s*:\\s*(.*)$")
        val waqtRegex = Regex("(?im)^\\s*SUGGESTED_WAQTS\\s*:\\s*(.*)$")
        val memRegex = Regex("(?im)^\\s*MEMORY_SAVE\\s*:\\s*(.*)$")
        val followRegex = Regex("(?im)^\\s*FOLLOW_UPS\\s*:\\s*(.*)$")

        val recMatch = recRegex.find(rawText)
        val parsedIds = if (allowRecommendations && recMatch != null) {
            recMatch.groupValues[1]
                .split(',', ' ', ';', '|')
                .map { it.trim().trim('`', '*', '[', ']', '.') }
                .filter { it in validIds }
                .distinct()
                .take(2)
        } else {
            emptyList()
        }

        val parsedWaqts = mutableMapOf<String, List<String>>()
        val waqtMatch = waqtRegex.find(rawText)
        if (allowWaqts && waqtMatch != null) {
            waqtMatch.groupValues[1]
                .split('|', ';')
                .map { it.trim() }
                .filter { '=' in it }
                .forEach { pair ->
                    val eqIdx = pair.indexOf('=')
                    val itemId = pair.substring(0, eqIdx).trim().trim('`', '*')
                    val waqtList = pair.substring(eqIdx + 1)
                        .split(',', ' ')
                        .map { it.trim().lowercase() }
                        .filter { it in ALLOWED_WAQT_IDS && (allowJuma || it != "juma") }
                        .distinct()
                    if (itemId in actionableIds && waqtList.isNotEmpty()) {
                        parsedWaqts[itemId] = waqtList
                    }
                }
        }

        val parsedMemories = if (isFinal) {
            memRegex.findAll(rawText)
                .map { it.groupValues[1].trim().trim('`', '*', '-', '"', '“', '”') }
                .filter { it.length in 5..90 }
                .distinct()
                .take(3)
                .toList()
        } else {
            emptyList()
        }

        val followMatch = followRegex.find(rawText)
        val parsedFollowUps = if (followMatch != null) {
            followMatch.groupValues[1]
                .split('|', ';')
                .map { it.trim().trim('`', '*', '-', '"', '“', '”', '.') }
                .filter { it.length in 4..60 }
                .distinct()
                .take(2)
        } else {
            emptyList()
        }

        var cleaned = recRegex.replace(rawText, "")
        cleaned = waqtRegex.replace(cleaned, "")
        cleaned = memRegex.replace(cleaned, "")
        cleaned = followRegex.replace(cleaned, "")
        if (!isFinal) {
            for (partialMarker in listOf("RECOMMENDED_", "SUGGESTED_WAQT", "MEMORY_SAV", "FOLLOW_UP")) {
                val partialIdx = cleaned.lastIndexOf(partialMarker)
                if (partialIdx >= 0 && cleaned.length - partialIdx < 70) {
                    cleaned = cleaned.substring(0, partialIdx)
                }
            }
        }
        cleaned = sanitizeAiVisibleText(cleaned, isFinal = isFinal)

        val finalIds = when {
            !allowRecommendations -> emptyList()
            parsedIds.isNotEmpty() -> parsedIds
            isFinal && fallbackIds.isNotEmpty() -> fallbackIds.take(2)
            else -> emptyList()
        }

        val finalWaqts = if (!allowWaqts) {
            emptyMap()
        } else {
            buildMap<String, List<String>> {
                finalIds.forEach { id ->
                    if (id in actionableIds) {
                        val list = (parsedWaqts[id] ?: itemFallbackWaqts[id].orEmpty())
                            .filter { allowJuma || it != "juma" }
                        if (list.isNotEmpty()) put(id, list)
                    }
                }
            }
        }

        val finalFollowUps = when {
            parsedFollowUps.isNotEmpty() -> parsedFollowUps.take(2)
            isFinal -> fallbackFollowUps.take(2)
            else -> emptyList()
        }

        return RuhaniAiStreamUpdate(
            visibleText = cleaned,
            recommendedIds = finalIds,
            recommendedWaqts = finalWaqts,
            followUpSuggestions = finalFollowUps,
            newMemories = parsedMemories
        )
    }

    /**
     * Offline conversational assistant over all bundled Ruhani Ilaj book entries
     * when the device has no internet connection.
     */
    suspend fun buildOfflineConversationalReply(
        userMessage: String,
        catalog: RuhaniIlajCatalog,
        appLanguage: AppLanguage,
        scopeTitle: String? = null,
        isStrictlyScoped: Boolean = false,
        extraOfflineSnippet: String = "",
        strictSourceLock: Boolean = false,
        candidateSearcher: suspend (query: String, extraTerms: List<String>) -> List<RuhaniIlajItem> = { q, _ ->
            catalog.items.filter { it.matchesQuery(q) }.take(80)
        }
    ): RuhaniOfflineReply {
        val replyChoice = detectRequestedReplyLanguage(userMessage, appLanguage)
        val effLang = replyChoice.uiLang
        val (intent, openedWithSalam) = classifyIntent(userMessage)
        if (intent == UserQueryIntent.PURE_SALAM || intent == UserQueryIntent.CASUAL_GREETING) {
            val g = buildGreetingReply(
                intent = intent,
                catalog = catalog,
                appLanguage = effLang,
                scopeTitle = scopeTitle,
                isStrictlyScoped = isStrictlyScoped
            )
            return RuhaniOfflineReply(g.visibleText, emptyList(), emptyMap(), g.followUpSuggestions)
        }

        val candidates = candidateSearcher(userMessage, buildExpansionSearchTerms(userMessage))
        val rawScored = findScoredRelevantItems(userMessage, candidates, limit = 14)
        val scored = rawScored.filter { it.second >= if (isStrictlyScoped) 4 else 7 }
            .ifEmpty { rawScored.filter { it.second >= 4 } }
        if (isTransliterationRequest(userMessage)) {
            val refusal = buildTransliterationRefusal(effLang)
            return RuhaniOfflineReply(refusal.visibleText, emptyList(), emptyMap(), refusal.followUpSuggestions)
        }
        val matches = if (isStrictlyScoped) {
            val direct = scored.map { it.first }.distinctBy { it.id }.take(5)
            if (direct.isNotEmpty()) direct else candidates.take(4)
        } else {
            selectDiverseTopItems(scored, limit = 5)
        }
        val followUps = if (isStrictlyScoped && !scopeTitle.isNullOrBlank()) {
            when (effLang) {
                AppLanguage.URDU -> listOf("اہم اعمال کیا ہیں؟", "خلاصہ بتائیں")
                AppLanguage.ENGLISH -> listOf("What are the main amals?", "Summarize key points")
                AppLanguage.BANGLA -> listOf("মূল বিষয়গুলো কী কী?", "সংক্ষিপ্ত সারাংশ দিন")
            }
        } else {
            defaultTopicFollowUps(userMessage, effLang)
        }

        if (matches.isEmpty() && extraOfflineSnippet.isNotBlank()) {
            val salamPrefix = if (openedWithSalam) "وَعَلَيْكُمُ السَّلَامُ।\n\n" else ""
            val txt = when (effLang) {
                AppLanguage.ENGLISH -> "${salamPrefix}Relevant offline book references:\n\n$extraOfflineSnippet"
                AppLanguage.URDU -> "${salamPrefix}آف لائن کتب سے متعلقہ حوالہ جات:\n\n$extraOfflineSnippet"
                AppLanguage.BANGLA -> "${salamPrefix}অফলাইন কিতাব (নামাযের আহকাম ও নেক আমল) থেকে প্রাসঙ্গিক তথ্য:\n\n$extraOfflineSnippet"
            }
            return RuhaniOfflineReply(txt, emptyList(), emptyMap(), followUps)
        }
        if (matches.isEmpty()) {
            val askMore = if (isStrictlyScoped && !scopeTitle.isNullOrBlank()) {
                when (effLang) {
                    AppLanguage.URDU -> "«$scopeTitle» میں اس سوال سے متعلق کوئی براہِ راست عمل نہیں ملا۔"
                    AppLanguage.ENGLISH -> "No matching entry was found inside \"$scopeTitle\" for this query."
                    AppLanguage.BANGLA -> "«$scopeTitle»-এর ভেতরে এই প্রশ্নের সাথে সরাসরি মেলে এমন কোনো এন্ট্রি পাওয়া যায়নি।"
                }
            } else if (strictSourceLock) {
                when (effLang) {
                    AppLanguage.URDU -> "دلیل پر مبنی سخت موڈ فعال ہے، اور آپ کی آف لائن کتابوں میں اس سوال کی براہِ راست سند نہیں ملی۔ براہِ کرم مزید واضح الفاظ میں تلاش کریں یا مستند عالمِ دین سے رجوع کریں۔"
                    AppLanguage.ENGLISH -> "Strict Source Lock is active, and no direct verified proof was found in the bundled offline books for this question. Try exact book keywords or consult a qualified scholar."
                    AppLanguage.BANGLA -> "দলীল-ভিত্তিক কঠোর মোড চালু রয়েছে, কিন্তু উপলব্ধ যাচাইকৃত কিতাব/হাদিস/তাফসীরে এই প্রশ্নের সরাসরি দলীল পাওয়া যায়নি। দয়া করে সুনির্দিষ্ট শব্দ লিখুন অথবা নির্ভরযোগ্য আলেমের পরামর্শ নিন।"
                }
            } else {
                when (effLang) {
                    AppLanguage.URDU -> "آف لائن کتابوں میں اس سوال سے براہِ راست کوئی عمل نہیں ملا۔ براہِ کرم مزید واضح الفاظ میں پوچھیں یا آن لائن موڈ میں تفصیلی جواب حاصل کریں۔"
                    AppLanguage.ENGLISH -> "No exact match was found offline in the bundled books. Try clearer keywords (e.g., Wudu, Ghusl, Namaz, Janaza, headache, fever, sleep, rizq) or use Online AI for full Q&A."
                    AppLanguage.BANGLA -> "অফলাইন কিতাবগুলোতে এই বিষয়ে সরাসরি কোনো এন্ট্রি পাওয়া যায়নি। দয়া করে আরও সুনির্দিষ্ট শব্দে প্রশ্ন লিখুন অথবা বিস্তারিত মাসআলা, রুটিন ও তারিখের আমলের জন্য ইন্টারনেট চালু করে অনলাইন এআই ব্যবহার করুন।\n\n(যেমন: অযু, গোসল, নামায, জানাযা, কাযা, মাথা ব্যথা, জ্বর, ঘুম, ঋণ মুক্তি, রিজিক, মুহাররম বা রজব।)"
                }
            }
            return RuhaniOfflineReply(askMore, emptyList(), emptyMap(), followUps)
        }

        val salamPrefix = if (openedWithSalam) {
            when (effLang) {
                AppLanguage.URDU -> "وعلیکم السلام!\n\n"
                AppLanguage.ENGLISH -> "وَعَلَيْكُمُ السَّلَامُ!\n\n"
                AppLanguage.BANGLA -> "وَعَلَيْكُمُ السَّلَامُ।\n\n"
            }
        } else {
            ""
        }

        val dedupedMatches = matches
            .distinctBy { "${it.collectionId}:${it.serial}:${it.title.trim().lowercase()}" }
            .distinctBy { it.id }
        val summaryLines = dedupedMatches.mapIndexed { idx, item ->
            val countNote = if (item.countTarget > 1) " (${item.countTarget}x)" else ""
            val isSummary = AiSourceVerifier.isSummaryTranslationCollection(item.collectionId, item.source)
            val kindLabel = when (effLang) {
                AppLanguage.ENGLISH -> if (isSummary) "Translation & Summary" else "Primary Book"
                AppLanguage.URDU -> if (isSummary) "ترجمہ و خلاصہ" else "اصل کتاب"
                AppLanguage.BANGLA -> if (isSummary) "অনুবাদ ও সারাংশ" else "মূল কিতাব"
            }
            val sourcePrefix = when (effLang) {
                AppLanguage.ENGLISH -> "Reference"
                AppLanguage.URDU -> "حوالہ"
                AppLanguage.BANGLA -> "সূত্র"
            }
            val preview = item.body.trim().replace(Regex("\\s+"), " ").take(180).let {
                if (item.body.trim().length > 180) "$it..." else it
            }
            val arLine = if (item.arabic.isNotBlank()) "\n${item.arabic.trim().take(240)}" else ""
            "${idx + 1}. ${item.title}$countNote$arLine\n$preview\n$sourcePrefix: ${item.source} (#${item.serial}, $kindLabel)"
        }.joinToString("\n\n")

        val uniqueSources = dedupedMatches
            .map { "${it.source} (#${it.serial})" }
            .distinct()
        val consolidatedSourceLine = if (uniqueSources.size > 1) {
            "\n\n${replyChoice.referenceHeading}\n" + uniqueSources.joinToString("\n") { "- $it" }
        } else {
            ""
        }

        val extraSuffix = if (extraOfflineSnippet.isNotBlank()) {
            when (effLang) {
                AppLanguage.ENGLISH -> "\n\nAdditional verified book references:\n$extraOfflineSnippet"
                AppLanguage.URDU -> "\n\nاضافی مستند حوالہ جات:\n$extraOfflineSnippet"
                AppLanguage.BANGLA -> "\n\nঅতিরিক্ত কিতাবভিত্তিক তথ্য (নামাযের আহকাম, নেক আমল ও তাহারাত):\n$extraOfflineSnippet"
            }
        } else ""
        val replyText = when (effLang) {
            AppLanguage.URDU -> "${salamPrefix}آف لائن لائبریری سے متعلقہ مستند اعمال:\n\n$summaryLines$consolidatedSourceLine$extraSuffix\n\nنیچے دیے گئے کارڈز سے پورا طریقہ پڑھیں یا کسی بھی وقت/نماز میں شامل کریں۔"
            AppLanguage.ENGLISH -> "${salamPrefix}Relevant references found in your offline library:\n\n$summaryLines$consolidatedSourceLine$extraSuffix\n\nTap any card below to read the full entry or assign it to a daily prayer Waqt."
            AppLanguage.BANGLA -> "${salamPrefix}অফলাইন কিতাব থেকে আপনার প্রশ্নের সবচেয়ে প্রাসঙ্গিক তথ্য:\n\n$summaryLines$consolidatedSourceLine$extraSuffix\n\nগুরুত্বপূর্ণ মাসআলায় মূল কিতাব ও যোগ্য আলেমের পরামর্শ নেওয়া উত্তম। নিচের কার্ডগুলো থেকে সম্পূর্ণ বিবরণ পড়তে পারবেন।"
        }

        val isScriptOrPoster = isScriptOrPosterQuery(userMessage)
        val allowRecommendations = !isScriptOrPoster && isExplicitAmalOrRoutineQuery(userMessage)
        val wantsJumaWaqt = isJumaQuery(userMessage)
        val waqtMap = if (allowRecommendations) {
            matches.associate { item ->
                val waqts = if (!item.isActionableAmal) {
                    emptyList()
                } else {
                    item.suggestedTargets.map { it.profileId }
                        .filter { it in ALLOWED_WAQT_IDS && (wantsJumaWaqt || it != "juma") }
                        .distinct()
                }
                item.id to waqts
            }
        } else {
            emptyMap()
        }

        return RuhaniOfflineReply(
            text = com.example.util.ArabicTextValidator.normalizeHonorifics(replyText),
            recommendedIds = if (allowRecommendations) matches.take(3).map { it.id } else emptyList(),
            recommendedWaqts = waqtMap,
            followUpSuggestions = followUps.take(2)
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
                    "Explain the meaning clearly"
                )
            }
            AppLanguage.BANGLA -> when {
                low.contains("নামায") || low.contains("অযু") || low.contains("গোসল") || low.contains("জানাযা") || low.contains("নামাজ") -> listOf(
                    "এর ফরয ও ওয়াজিব কী কী?",
                    "ভুল হলে করণীয় কী?",
                    "কুরআন ও হাদীসের সূত্র দিন"
                )
                low.contains("ব্যথা") || low.contains("জ্বর") || low.contains("রোগ") || low.contains("ঘুম") -> listOf(
                    "বিশুদ্ধ আরবি ও অর্থ দিন",
                    "কোন ওয়াক্তে পড়া উত্তম?",
                    "সহজ বিকল্প আমল বলুন"
                )
                else -> listOf(
                    "সংক্ষেপে মূল পয়েন্ট দিন",
                    "বিশুদ্ধ আরবি ও অর্থসহ দিন",
                    "কুরআন ও হাদীসের সূত্র দিন"
                )
            }
        }
    }

    private fun isTransliterationRequest(message: String): Boolean {
        val low = message.lowercase()
        val triggers = listOf(
            "বাংলা উচ্চারণ", "বাংলায় উচ্চারণ", "বাংলায় উচ্চারণ", "উচ্চারণ লিখে", "উচ্চারণ দাও",
            "উচ্চারণ দিন", "উচ্চারণসহ", "উচ্চারণ বলুন", "বাংলায় লিখে দাও", "বাংলায় লিখে দাও",
            "bangla uccharon", "uccharon", "transliteration", "transliterate",
            "pronunciation in bangla", "pronunciation in bengali", "bengali pronunciation",
            "roman arabic", "english pronunciation", "bangla pronunciation"
        )
        return triggers.any { low.contains(it) }
    }

    private fun buildTransliterationRefusal(appLanguage: AppLanguage): RuhaniAiStreamUpdate {
        val text = when (appLanguage) {
            AppLanguage.URDU -> "معذرت! قرآن پاک کی آیات، دعاؤں، درود شریف یا عربی الفاظ کو بنگلہ یا کسی غیر عربی رسم الخط میں لکھنا اور اس سے پڑھنا جائز نہیں ہے۔ کیونکہ غیر عربی حروف میں صحیح مخارج ادا نہیں ہوتے اور تلفظ کی غلطی سے معنی بدل کر گناہ اور بے ادبی کا اندیشہ ہوتا ہے۔ براہِ کرم عربی اصل متن ہی سے پڑھیں اور درست ادائیگی کے لیے کسی ماہر قاری یا عالمِ دین سے سیکھیں۔ میں آپ کو اصل عربی متن اور اردو/بنگلہ ترجمہ فراہم کر سکتا ہوں۔"
            AppLanguage.ENGLISH -> "Respectfully, I cannot write Quranic verses, Duas, Durood, or Arabic phrases in Bengali/English transliteration. Writing and reciting the Quran or Arabic prayers in non-Arabic scripts is impermissible because non-Arabic letters cannot represent true Arabic Makharij (articulation points); mispronunciation distorts the meaning and risks sin and disrespect. Please recite directly from the authentic Arabic script and learn proper pronunciation from a qualified Qari/Alim or audio recitation. I can gladly provide the original Arabic text with translation."
            AppLanguage.BANGLA -> "বিনীতভাবে জানাচ্ছি, কুরআনের আয়াত, দোয়া, দরূদ শরীফ, সালাম বা কোনো আরবি বাক্য বাংলা (বা অন্য কোনো অনারবি) হরফে উচ্চারণ করে লেখা ও পড়া নাজায়েজ ও অনুচিত।\n\nকারণ:\n- বাংলা বর্ণমালায় আরবির সঠিক মাখরাজ ও হরফের পার্থক্য (যেমন ص/س/ث, ط/ت, ض/ذ/ظ/ز, ح/ه) প্রকাশ করা সম্ভব নয়।\n- ভুল উচ্চারণে কুরআন ও দোয়া পড়লে অর্থ বিকৃত হয়ে যাওয়ার এবং এর ফলে গুনাহ ও বেয়াদবির আশঙ্কা থাকে।\n\nসঠিক উপায়:\n- সর্বদা বিশুদ্ধ আরবি হরফ দেখেই তিলাওয়াত ও দোয়া পড়ুন এবং একজন অভিজ্ঞ ক্বারী/আলেমের কাছ থেকে বা বিশুদ্ধ অডিও শুনে উচ্চারণ মশক করুন।\n- আমি আপনাকে হরকতসহ বিশুদ্ধ আরবি লেখা এবং তার বাংলা অর্থ ও আমলের নিয়ম দিতে পারি।"
        }
        val followUps = when (appLanguage) {
            AppLanguage.URDU -> listOf("اصل عربی متن اور ترجمہ دیں", "تجوید کے اہم اصول بتائیں")
            AppLanguage.ENGLISH -> listOf("Give original Arabic & meaning", "Basics of Tajweed & Makharij")
            AppLanguage.BANGLA -> listOf("বিশুদ্ধ আরবি ও অর্থ দিন", "তাজবীদ ও মাখরাজের গুরুত্ব")
        }
        return RuhaniAiStreamUpdate(
            visibleText = text,
            recommendedIds = emptyList(),
            followUpSuggestions = followUps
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
            .replace("নজর", "নযর")
            .replace("হেফাজত", "হেফাযত")
            .replace("হিফাজত", "হেফাযত")
            .replace("হিপাজত", "হেফাযত")
            .replace("তাবিজ", "তাবীয")
            .replace("তাবীজ", "তাবীয")
            .replace("তাবিয", "তাবীয")
            .replace("নকশা", "নকশ")
            .replace("পাঞ্জা সূরা", "পাঞ্জেসূরা")
            .replace("পাঞ্জে সূরা", "পাঞ্জেসূরা")
            .replace("পাঞ্জেসুরা", "পাঞ্জেসূরা")
            .replace("খাওয়া", "খাওয়া")
            .replace("আওয়াবীন", "আওয়াবীন")
            .replace("আওয়াবিন", "আওয়াবীন")
            .replace("তাহাজ্জুত", "তাহাজ্জুদ")
            .replace("পেরেশানী", "পেরেশানি")
            .replace("ঝাড়ফুঁক", "ঝাড়ফুঁক")
            .replace("ওজিফা", "ওযীফা")
            .replace("অজিফা", "ওযীফা")
            .replace("যিলহজ্জ", "যিলহজ")
            .replace("জিলহজ্জ", "যিলহজ")
            .replace("জিলহজ", "যিলহজ")
            .replace("যিলক্বদ", "যিলকদ")
            .replace("জিলকদ", "যিলকদ")
            .replace("বাচ্চার", "বাচ্চা")
            .replace("শিশুর", "শিশু")
            .replace("মাথার", "মাথা")
            .replace("ঘুমের", "ঘুম")
            .replace("খাবারের", "খাবার")
            .replace("কিডনি", "কিডনী")
            .replace("ইয়াসিন", "ইয়াসীন")
            .replace("মিরাজ", "মেরাজ")
            .replace("বদশুগুনি", "বদশুগুনী")
            .replace("ফয়জানে", "ফয়যানে")
            .replace("আরবাইন", "আরবাঈন")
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

    private fun buildExpansionSearchTerms(query: String): List<String> {
        val raw = normalizeSearchText(query)
        val extra = linkedSetOf<String>()
        val rawTokens = raw.replace(Regex("[?,!।:;\"'()\\[\\]]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in STOP_WORDS }
        // Prioritize synonym expansion terms first so long natural questions don't crowd out kitab keywords
        val expansionsList = linkedSetOf<String>()
        for ((triggers, expansions) in SYNONYM_GROUPS) {
            if (triggers.any { t ->
                    val normT = normalizeSearchText(t)
                    if (normT.length <= 3) containsWholeWord(raw, normT) else raw.contains(normT)
                }
            ) {
                expansions.forEach { expansionsList.add(it) }
            }
        }
        // Pull authentic elder/scholar stories & examples when user asks about problems, rulings, or examples
        if (raw.contains("উদাহরণ") || raw.contains("ঘটনা") || raw.contains("গল্প") ||
            raw.contains("বুজুর্গ") || raw.contains("হযরত") || raw.contains("রোগ") || raw.contains("কিতাব")
        ) {
            expansionsList.add("ঘটনা")
            expansionsList.add("হযরত")
        }
        if (raw.contains("১২ মাস") || raw.contains("বারো মাস") || raw.contains("ইসলামী মাস") ||
            raw.contains("হিজরি মাস") || raw.contains("সারা বছর") || raw.contains("12 month")
        ) {
            listOf("মুহাররম", "সফর", "রবিউল আউয়াল", "রজব", "শাবান", "রমযান", "শাওয়াল", "যিলহজ")
                .forEach { expansionsList.add(it) }
        }
        // Interleave top raw tokens + synonym expansions so both exact words and kitab aliases get searched
        rawTokens.take(6).forEach { extra.add(it) }
        expansionsList.forEach { extra.add(it) }
        rawTokens.drop(6).forEach { extra.add(it) }
        return extra.take(28)
    }

    private fun selectDiverseTopItems(
        scored: List<Pair<RuhaniIlajItem, Int>>,
        limit: Int
    ): List<RuhaniIlajItem> {
        if (scored.isEmpty()) return emptyList()
        val picked = mutableListOf<RuhaniIlajItem>()
        val usedCollections = mutableMapOf<String, Int>()
        val pickedIds = mutableSetOf<String>()
        // Pass 1: maximize cross-book breadth (1 best entry per distinct book first)
        for ((item, _) in scored) {
            if (picked.size >= limit) break
            if ((usedCollections[item.collectionId] ?: 0) < 1) {
                picked.add(item)
                pickedIds.add(item.id)
                usedCollections[item.collectionId] = 1
            }
        }
        // Pass 2: allow a 2nd strong entry per book
        if (picked.size < limit) {
            for ((item, _) in scored) {
                if (picked.size >= limit) break
                if (item.id !in pickedIds && (usedCollections[item.collectionId] ?: 0) < 2) {
                    picked.add(item)
                    pickedIds.add(item.id)
                    usedCollections[item.collectionId] = (usedCollections[item.collectionId] ?: 0) + 1
                }
            }
        }
        // Pass 3: fill any remaining slots by score
        if (picked.size < limit) {
            for ((item, _) in scored) {
                if (picked.size >= limit) break
                if (item.id !in pickedIds) {
                    picked.add(item)
                    pickedIds.add(item.id)
                }
            }
        }
        return picked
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
            val collectionIdLow = item.collectionId.lowercase().replace('_', ' ')
            val arabicLow = item.arabic.lowercase()
            val kwsLow = item.keywords.map { normalizeSearchText(it) }

            if (raw.length >= 4 && (titleLow.contains(raw) || kwsLow.any { it.contains(raw) } || collectionIdLow.contains(raw))) {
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
                if (!isShort && collectionIdLow.contains(term)) {
                    score += 6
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

            // Multilingual fuzzy boost (Bangla/Urdu/Arabic normalization, Banglish aliases & typo tolerance)
            val fuzzyScore = FuzzySearchEngine.scoreCandidate(
                rawQuery = query,
                title = item.title,
                body = item.body.take(960),
                arabic = item.arabic,
                source = item.source,
                keywords = item.keywords
            )
            if (fuzzyScore >= 12) {
                score += (fuzzyScore / 4).coerceAtMost(18)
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
        private val modelCooldownUntilMs = java.util.concurrent.ConcurrentHashMap<String, Long>()

        private val ALLOWED_WAQT_IDS = setOf(
            "fajr", "zuhr", "asr", "maghrib", "isha", "anytime", "juma"
        )

        internal const val CHILD_PROTECTION_DUA_ARABIC =
            "أَعُوذُ بِكَلِمَاتِ اللّٰهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ"

        internal const val TRANSLITERATION_OMITTED_NOTE_BN =
            "নোট: আরবি মাখরাজ ও অর্থের বিশুদ্ধতা রক্ষায় বাংলা উচ্চারণ দেওয়া হয়নি — বিশুদ্ধ আরবি হরফ দেখে বা অভিজ্ঞ ক্বারী/আলেমের কাছ থেকে শিখে পাঠ করুন।"

        private val EXPLICIT_TRANSLITERATION_LINE_REGEX =
            Regex("(?im)^\\s*(?:বাংলা\\s*)?(?:উচ্চারণ|transliteration|pronunciation|تلفظ)\\s*[:：].*$")

        // Specific known LLM corruption where Arabic letters leak inside Bengali 'নিম্নোক্ত' (e.g. নিমاتোক্ত)
        private val CORRUPTED_NIMNOKTO_REGEX =
            Regex("নিম[\\u0600-\\u06FF\\u064B-\\u065F\\u0670\\uFB50-\\uFDFF\\uFE70-\\uFEFF]{1,6}োক্ত")

        // Stray 1-6 Arabic characters or presentation forms injected directly between two Bengali characters
        private val MID_BENGALI_ARABIC_CORRUPTION_REGEX =
            Regex("(?<=[\\u0980-\\u09FF])[\\u0600-\\u06FF\\u064B-\\u065F\\u0670\\uFB50-\\uFDFF\\uFE70-\\uFEFF]{1,6}(?=[\\u0980-\\u09FF])")

        // Stray Arabic letter(s) glued immediately before a Bengali dependent vowel sign or hasanta (e.g. اتো)
        private val ARABIC_BEFORE_BENGALI_MATRA_REGEX =
            Regex("[\\u0600-\\u06FF\\u064B-\\u065F\\u0670\\uFB50-\\uFDFF\\uFE70-\\uFEFF]{1,4}(?=[\\u09BE-\\u09CD])")

        // Stray Arabic harakat/tashkil stuck directly onto a Bengali letter without an Arabic base letter
        private val STRAY_ARABIC_HARAKAT_ON_BENGALI_REGEX =
            Regex("(?<=[\\u0980-\\u09FF])[\\u064B-\\u065F\\u0670]+|[\\u064B-\\u065F\\u0670]+(?=[\\u0980-\\u09FF])")

        // Matches unlabeled Bangla transliteration of the prophetic child-protection dua (even wrapped across 2 lines)
        private val CHILD_PROTECTION_TRANSLIT_REGEX = Regex(
            "(?m)^([ \\t]*(?:\\([অ-ঔক-হa-zA-Z0-9০-৯]+\\)|[0-9০-৯]+[.)]|[-*•])[ \\t]*)?(?:বাংলা[ \\t]*)?(?:উচ্চারণ[ \\t]*[:：][ \\t]*)?আ[উঊ]যু[ \\t]+(?:বি[ \\t]*)?কালিমাতিল্লাহ[\\u0980-\\u09FF \\t,।;:'\"-]{0,160}(?:\\n(?![ \\t]*(?:অর্থ|নিয়ম|নিয়ম|সূত্র|নোট|অনুবাদ)[ \\t]*[:：])[ \\t]*[\\u0980-\\u09FF \\t,।;:'\"-]{0,100}(?:হাম্?মাতি|আইনিন|লাম্?মাতি|শায়তানি|শাইতানি)[\\u0980-\\u09FF \\t,।;:'\"-]*)?"
        )

        private val EXPLANATION_LINE_PREFIX_REGEX =
            Regex("^\\s*(?:\\([অ-ঔক-হa-zA-Z0-9০-৯]+\\)|[0-9০-৯]+[.)]|[-*•])?\\s*(?:অর্থ|অনুবাদ|নিয়ম|নিয়ম|সূত্র|নোট|সতর্কতা|ফজিলত|ফযীলত|কারণ|ব্যাখ্যা|উপকার|পদ্ধতি|বিধি|প্রশ্ন|উত্তর|পরামর্শ|উপদেশ)\\s*[:：]")

        private val PHONETIC_DUA_TOKENS = listOf(
            "আঊযু", "আউযু", "আউজু", "আঊযুবিল্লাহ", "আউযুবিল্লাহ", "কালিমাতিল্লাহ",
            "তাম্মাতি", "তামাতি", "শায়তানি", "শাইতানি", "হাম্মাতি", "হামাতি", "আইনিন", "লাম্মাতি", "লামাতি",
            "আল্লাহুম্মা", "ইন্নি", "ইন্নী", "মিন কুল্লি", "মিন শাররি", "ওয়া মিন", "ওয়া মিন",
            "বিরাহমাতিকা", "ইয়া হাইয়ু", "ইয়া কাইয়ুম", "তাওয়াক্কালতু", "আলাইকা",
            "লা ইলাহা ইল্লাল্লাহ", "সুবহানাল্লাহি", "আস্তাগফিরুল্লাহ", "হাসবুনাল্লাহ",
            "রাব্বানা আতিনা", "আলহামদুলিল্লাহি", "বিসমিল্লাহির", "রাহমানির",
            "কুল হুয়াল্লাহু", "কুল আউযু", "বিরাব্বিল ফালাক", "বিরাব্বিন নাস",
            "ইয়্যাকা নাবুদু", "ইহদিনাস", "সিরাতাল", "ওয়ালাদ দল্লীন", "ওয়ালাদ দল্লীন"
        )

        private val ORPHAN_LIST_MARKER_ONLY_REGEX =
            Regex("^\\s*(?:\\([অ-ঔক-হa-zA-Z0-9০-৯]+\\)|[0-9০-৯]+[.)])\\s*$")

        /**
         * Deterministic safety sanitizer for AI assistant responses:
         *  1) Repairs stray Arabic characters/harakat injected inside Bengali words or before Bengali vowel signs.
         *  2) Strips explicit 'উচ্চারণ:' lines AND unlabeled Bangla transliteration of Arabic duas quietly
         *     (the polite explanation note is ONLY sent when the user explicitly asks for transliteration).
         *  3) Replaces recognized child-protection dua transliteration with pure vocalized Arabic.
         *  4) Strips forbidden markdown/symbols/dotted-circles and normalizes canonical honorifics (ﷺ, etc.).
         */
        internal fun sanitizeAiVisibleText(raw: String, isFinal: Boolean = true): String {
            if (raw.isBlank()) return ""
            var text = raw
                .replace(CORRUPTED_NIMNOKTO_REGEX, "নিম্নোক্ত")
                .replace(MID_BENGALI_ARABIC_CORRUPTION_REGEX, "")
                .replace(ARABIC_BEFORE_BENGALI_MATRA_REGEX, "")
                .replace(STRAY_ARABIC_HARAKAT_ON_BENGALI_REGEX, "")
                .replace("\u25CC", "")

            var strippedTransliteration = false
            if (EXPLICIT_TRANSLITERATION_LINE_REGEX.containsMatchIn(text)) {
                strippedTransliteration = true
                text = EXPLICIT_TRANSLITERATION_LINE_REGEX.replace(text, "")
            }

            // Rescue known prophetic child-protection dua directly into pure vocalized Arabic
            text = CHILD_PROTECTION_TRANSLIT_REGEX.replace(text) { m ->
                if (com.example.util.ArabicTextValidator.containsArabicScript(m.value)) {
                    m.value
                } else {
                    val prefix = m.groupValues.getOrNull(1).orEmpty()
                    "$prefix$CHILD_PROTECTION_DUA_ARABIC"
                }
            }

            // Strip any remaining unlabeled Bangla-transliterated dua/dhikr lines lacking Arabic script
            val keptLines = mutableListOf<String>()
            val rawLines = text.split('\n')
            for (line in rawLines) {
                val trimmed = line.trim()
                val shouldCheck = trimmed.isNotEmpty() &&
                    !com.example.util.ArabicTextValidator.containsArabicScript(trimmed) &&
                    !EXPLANATION_LINE_PREFIX_REGEX.containsMatchIn(trimmed)
                if (shouldCheck) {
                    val hitCount = PHONETIC_DUA_TOKENS.count { token -> trimmed.contains(token) }
                    if (hitCount >= 2) {
                        strippedTransliteration = true
                        continue
                    }
                }
                if (ORPHAN_LIST_MARKER_ONLY_REGEX.matches(trimmed) && strippedTransliteration) {
                    continue
                }
                keptLines.add(line)
            }
            text = keptLines.joinToString("\n")
                .replace(Regex("[🎯📖📿📚💡📜🕌🤲■‼‽£€₹¥\\uFFFD\\u25CC]+"), "")
                .replace("•", "-")
                .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
                .replace(Regex("(?m)^#{1,4}\\s+"), "")
                .replace(Regex("\\n{3,}"), "\n\n")
                .trim()

            // Note: do NOT append TRANSLITERATION_OMITTED_NOTE_BN automatically after every dua.
            // The explanation is shown ONLY when the user explicitly requests Bangla pronunciation
            // (handled upstream by isTransliterationRequest -> buildTransliterationRefusal).
            return com.example.util.ArabicTextValidator.normalizeHonorifics(text)
        }

        private val CORE_REFERENCE_COLLECTIONS = setOf(
            "bahar_e_shariat_bn_vol1",
            "bahar_e_shariat_ur_vol1",
            "bahar_e_shariat_en_vol1",
            "bahar_e_shariat_bn_vol2",
            "bahar_e_shariat_ur_vol2",
            "bahar_e_shariat_en_vol2",
            "bahar_e_shariat_bn_vol3",
            "bahar_e_shariat_ur_vol3",
            "bahar_e_shariat_en_vol3",
            "asma_wazaif",
            "rog_chikitsa",
            "osustho_abid",
            "gharelu_ilaj",
            "panj_surah",
            "adaab_e_dua",
            "durood_fazail",
            "namaz_ahkam",
            "quran_hadith_duas",
            "islami_mahino_fazail",
            "faislon_wali_raat",
            "durood_19_en",
            "muharram_sadaat_azmat_en",
            "ramadan_zakat_en",
            "rabiul_akhir_25_irshadat_e_ghous_e_azam_en",
            "rabiul_awwal_jashn_e_wiladat_manane_ke_26_munfarid_tariqe_en",
            "safar_mahnama_oct_2019_safar_1441_islami_behnon_en",
            "faizan_durood_en",
            "muharram_imam_hussain_en",
            "safar_imam_ahmad_25_en",
            "rohani_tibbi_ilaj_en",
            "jamadi_ukhra_shan_e_siddiq_e_akbar_en",
            "rabiul_awwal_jhota_chor_en",
            "zilhajj_aasan_hajj_en",
            "shaban_faizan_e_yasin_sharif_en",
            "ilm_e_deen_en",
            "methi_50_en",
            "namaz_tawajo_en",
            "namaz_witr_sawal_en",
            "muharram_hussaini_dulha_en",
            "ramadan_allah_daikh_raha_hai_en",
            "ramadan_kabaab_samosay_ke_nuqsanat_en",
            "allah_pak_k_99_namon_ki_barakatein_en",
            "jamadi_awwal_faizan_e_jumada_al_ula_wa_jumada_al_ukhra_en",
            "rabiul_akhir_munnay_ki_lash_en",
            "rabiul_akhir_shan_e_ghous_e_azam_en",
            "rabiul_awwal_arbaeen_e_attar_qist_02_en",
            "rabiul_awwal_noor_wala_chehra_en",
            "rabiul_awwal_pyare_nabi_ki_maaf_kar_dene_ki_aadat_en",
            "rabiul_awwal_rabi_ul_awwal_ki_khobiyan_en",
            "rajab_faizan_e_rajab_en",
            "rajab_karamat_e_khuwaja_en",
            "rajab_khofnak_jadugar_en",
            "rajab_kondon_ki_niyaz_en",
            "ramadan_ramzan_ki_shan_en",
            "safar_faizan_e_khutbat_e_razawiyya_en",
            "shaban_faizan_e_shaban_en",
            "zilhajj_qurbani_kiyon_kartay_hain_en",
            "zilqad_dawateislami_ka_taaruf_en",
            "fuzool_baat_en",
            "jannati_auratein_en",
            "muskurana_sunnat_en",
            "naam_rakhnay_en",
            "namaz_fajar_en",
            "qaseeda_burda_en",
            "tandrust_formula_en",
            "zia_durood_en",
            "bimari_fazail_en",
            "tangdasti_nemat_en",
            "miswak_fazilat_en",
            "muharram_ashura_en",
            "muharram_sawal_jawab_en",
            "muharram_fazail_en",
            "muharram_shane_hasanain_en",
            "muharram_khawateen_aug_2022_en",
            "safar_mein_nuhusat_nahi_en",
            "safar_shan_imam_ahmad_en",
            "jamadi_ukhra_aqwal_e_siddiq_e_akbar_en",
            "jamadi_ukhra_faizan_e_sultan_bahoo_en",
            "rabiul_akhir_faizan_e_ghous_e_azam_en",
            "rabiul_akhir_ghous_e_pak_kay_baray_mein_sawal_jawab_en",
            "rabiul_akhir_hazrat_bayazid_bistami_en",
            "rabiul_awwal_arbaeen_e_khatm_e_nabuwwat_en",
            "rabiul_awwal_ashiq_e_milad_badshah_en",
            "rabiul_awwal_ihtiram_e_muslim_en",
            "rabiul_awwal_rabi_ul_awwal_youm_e_wiladat_ya_youm_e_wafat_en",
            "rabiul_awwal_zikr_wali_naat_khuwani_en",
            "rajab_kafan_ki_wapsi_en",
            "safar_faizan_e_data_ali_hajveri_en",
            "safar_shafaat_kay_mutaliq_40_hadisay_en",
            "zilhajj_60_hajj_karnay_wala_haji_en",
            "zilhajj_hazrat_e_usman_bhi_jannati_jannati_en",
            "zilhajj_janwaron_kay_baray_may_dilchasp_sawal_jawab_en",
            "zilhajj_makkah_mukarrama_ki_masajid_en",
            "zilqad_beta_ho_to_aisa_en",
            "hadith_note_anwaar_ul_hadees_bn_en",
            "aab_e_zamzam_en",
            "konsi_dua_nahi_en",
            "mareez_tabib_en",
            "nafil_roza_en",
            "qurani_surton_en",
            "ramadan_faizan_e_hazrat_owais_qarni_en",
            "ramadan_iman_ki_hifazat_ke_17_tariqe_en",
            "ramadan_wuzu_ke_aham_masail_hissa_1_en",
            "jamadi_awwal_bayaz_e_paak_hujjat_ul_islam_en",
            "jamadi_ukhra_arbaeen_e_siddique_en",
            "rabiul_akhir_taaruf_e_ihaata_mazarat_e_khandan_aala_hazrat_ka_en",
            "rabiul_awwal_budha_pujari_en",
            "rabiul_awwal_doodh_pita_madani_munna_en",
            "rabiul_awwal_mohabbat_e_rasool_en",
            "rabiul_awwal_noor_ka_khilona_en",
            "rabiul_awwal_piyaray_aqa_ka_piyara_bachpan_en",
            "rabiul_awwal_pyare_nabi_ki_pyari_aal_en",
            "rabiul_awwal_rabiul_awwal_main_jhanday_lagana_kesa_en",
            "rajab_faizan_e_khwaja_ghareeb_nawaz_en",
            "ramadan_ramazan_ul_kareem_ki_sajawat_en",
            "safar_huquq_ul_ibad_kaisay_maaf_hon_en",
            "safar_saboot_e_hilal_kay_tariqay_en",
            "shaban_christian_ka_qubool_e_islam_en",
            "shaban_priyo_nobir_mash_en",
            "rabiul_awwal_arbaeen_e_attar_qist_03_en",
            "hajj_ka_sawab_en",
            "mendak_bicho_en",
            "loh_e_mahfooz_en",
            "narazion_ilaj_en",
            "safar_bareilly_madina_en",
            "safar_tazkira_sadrul_afazil_en",
            "ramadan_alwada_mah_e_ramzan_en",
            "ramadan_rozay_kay_zarori_masail_en",
            "jamadi_awwal_aik_chup_100_sukh_khamoshi_kay_fazail_en",
            "jamadi_awwal_ashkon_ki_barsat_en",
            "jamadi_ukhra_faizan_e_hafiz_e_millat_en",
            "rabiul_awwal_abu_jahal_ki_maut_en",
            "rabiul_awwal_naat_khuwan_aur_nazrana_en",
            "rabiul_awwal_sarkar_ka_andaz_e_tableegh_e_deen_en",
            "rajab_faizan_e_sultan_sakhi_sarwar_en",
            "ramadan_faizan_e_syeda_fatima_tuz_zahra_en",
            "ramadan_mah_e_ramzan_aur_ameer_e_ahl_e_sunnat_en",
            "ramadan_shab_e_qadar_kay_baray_main_maloomat_en",
            "zilhajj_kon_kitni_bar_hajj_karayga_en",
            "zilhajj_safar_e_hajj_ki_ihtiyatain_en",
            "buland_zikr_hikmat_en",
            "dua_34_aadab_en",
            "dua_qabool_asbab_en",
            "tawakkal_fazail_en",
            "muharram_mahnama_aug_2022_en",
            "muharram_mahnama_aug_2023_en",
            "safar_bemisaal_imam_en",
            "safar_tazkira_imam_ahmad_en",
            "rabiul_akhir_sanp_numa_jin_en",
            "rabiul_awwal_chirya_aur_andha_sanp_en",
            "rabiul_awwal_roza_e_rasool_ke_baray_mein_dilchasp_maloomat_en",
            "rabiul_awwal_siyah_faam_ghulam_en",
            "rabiul_awwal_zinda_beti_kuwain_main_phenk_di_en",
            "rajab_hazrat_ameer_e_muawiya_en",
            "ramadan_faizan_e_laylatul_qadr_en",
            "ramadan_ramazan_ul_kareem_manane_ke_pur_kaif_andaz_en",
            "safar_tamheed_e_iman_ma_hussam_ul_haramain_en",
            "shawwal_qabar_ki_pehli_raat_en",
            "shawwal_sayyidi_qutb_e_madina_en",
            "zilqad_mahnama_july_2019_zil_qadh_1440_islami_behno_en",
            "aaiye_dua_en",
            "gharelu_masjid_en",
            "hafiza_mazboot_en",
            "muharram_ahle_bait_en",
            "muharram_karbala_manzar_en",
            "muharram_mahnama_1439_en",
            "ramadan_fatawa_e_ahlesunnat_ahkam_e_roza_o_itikaf_qist_9_en",
            "ramadan_ibtidai_halaat_qist_2_en",
            "ramadan_masjidain_khushboodar_rakhain_en",
            "ramadan_shoq_e_ilm_e_deen_qist_4_en",
            "ramadan_ushar_kay_ahkam_en",
            "ramadan_yume_tatil_atikaf_en",
            "rabiul_akhir_auliya_ki_shan_bazuban_e_quran_en",
            "shaban_imam_e_azam_ki_wasiyatein_en",
            "zilhajj_ahram_aur_khushboo_dar_sabun_en",
            "zilhajj_zinda_janwaron_ki_tol_kar_khareed_o_farokht_en",
            "angothay_chomnay_en",
            "ramadan_tazkira_e_ameer_e_ahlesunnat_qist_1_en",
            "rabiul_akhir_wah_kia_baat_ghous_e_azam_ki_en",
            "rabiul_awwal_subh_e_baharan_en",
            "ramadan_fitray_kay_zarori_masail_en",
            "shaban_faizan_e_usman_marwandi_lal_shahbaz_qalandar_en",
            "zilhajj_hajiyon_ke_waqeaat_en",
            "zilqad_mahnama_faizan_e_madina_june_2022_en",
            "muharram_arbaeen_en",
            "ramadan_huquq_ul_ibad_ki_ehtiyatain_en",
            "ramadan_mahnama_may_2019_ramzan_1440_islami_bheno_en",
            "jamadi_ukhra_aashiq_e_akbar_en",
            "rabiul_akhir_pyaray_murshid_en",
            "rabiul_awwal_sab_say_aakhri_nabi_en",
            "safar_aala_hazrat_ki_infiradi_koshish_en",
            "wazifa_karima_en",
            "muharram_farooq_azam_en",
            "muharram_hussain_karamaat_en",
            "jamadi_ukhra_hazrat_sayyiduna_talha_bin_ubaidullah_en",
            "rabiul_awwal_aaqa_ka_jadwal_en",
            "rabiul_awwal_ishq_e_rasool_en",
            "zilqad_ablaq_ghorey_suwar_en",
            "ramadan_mahnama_faizan_e_madina_dec_2026_en",
            "jamadi_ukhra_mahnama_faizan_e_madina_march_2017_en",
            "rabiul_awwal_jashn_e_wiladat_ki_tayari_kaise_karein_en",
            "ramadan_mahnama_faizan_e_madina_april_2022_en",
            "rabiul_awwal_aakhri_nabi_ki_shan_bazuban_e_quran_en",
            "ramadan_khawateen_ke_itikaf_ke_masail_en",
            "safar_faizan_e_baha_uddin_zakariya_multani_en",
            "muharram_mahnama_1442_en",
            "rabiul_akhir_bayanaat_e_ghous_e_azam_en",
            "rabiul_awwal_aaqa_ka_pyara_kon_en",
            "rabiul_awwal_gustakhan_e_rasool_ka_amali_boycott_kijiye_en",
            "rabiul_awwal_mahnama_faizan_e_madina_sep_2025_en",
            "rabiul_awwal_mahnama_rabe_ul_awal_1442_en",
            "safar_shariat_tareeqat_en",
            "jamadi_awwal_mahnama_january_2020_jamadi_ul_awwal_1441_en",
            "rabiul_akhir_faizan_e_alam_rabani_khachucvi_en",
            "rabiul_awwal_mahnama_nov_2019_rabi_ul_awwal_1441_en",
            "shawwal_faizan_e_allama_kazmi_en",
            "shawwal_madinay_ki_machli_en",
            "shawwal_mahnama_june_2020_shawwal_ul_mukaram_1441_en",
            "zilhajj_gosht_ke_wo_hissay_jin_ka_khana_mana_hai_en",
            "rabiul_awwal_mahnama_faizan_e_madina_oct_2022_en",
            "muharram_mahnama_special_en",
            "jamadi_awwal_mahnama_jumadal_oola_1442_en",
            "rabiul_akhir_faizan_e_madina_january_2017_rabi_ul_aakhir_1438_en",
            "rabiul_akhir_mahanama_khawateen_november_2022_en",
            "safar_mahnama_faizan_e_madina_sep_2022_en",
            "safar_mahnama_faizan_madina_safar_ul_muzafar_1440_en",
            "safar_mahnama_sep_2019_safar_ul_muzafar_1441_en",
            "shawwal_mahnama_faizan_e_madina_may_2022_en",
            "zilqad_mahnama_zul_qadah_1441_july_2020_en",
            "rabiul_akhir_mahnama_january_2019_rabi_ul_aakhir_1440_en",
            "rajab_mahnama_march_2019_rajab_ul_murajab_1440_en",
            "ramadan_mahanama_khawateen_april_2023_en",
            "shaban_qoborbasider_25ti_ghotona_en",
            "zilhajj_mahnama_september_2017_zuhijja_til_haram_1438_en",
            "zilqad_mahnama_fazian_e_madina_august_2021_en",
            "khazina_e_rahmat_en",
            "ramadan_mahanama_khawateen_web_edition_dec_2026_en",
            "rabiul_akhir_ghaus_e_pak_kay_halaat_en",
            "rabiul_awwal_mahanama_khawateen_october_2022_en",
            "rabiul_awwal_mahanama_khawateen_sep_2025_en",
            "rabiul_awwal_mahnama_december_2017_rabi_ul_awwal_1439_en",
            "safar_mahnama_november_2017_safar_ul_muzzafar_1439_en",
            "shawwal_mahanama_khawateen_may_2023_en",
            "muharram_mufti_di_en",
            "ramadan_faizan_e_khadija_tul_kubra_en",
            "ramadan_sunnat_e_nikah_en",
            "rabiul_awwal_akhri_nabi_ke_waldein_karimin_en",
            "safar_aala_hazrat_say_sawal_jawab_en",
            "safar_mahnama_khawateen_september_2022_en",
            "safar_walidain_zaujain_aur_asatza_kay_huqooq_en",
            "saya_arsh_en",
            "muharram_mahnama_jul_2023_en",
            "ramadan_taruf_e_ameer_e_ahlesunnat_en",
            "jamadi_awwal_mahnama_february_2017_jamadi_ul_awwal_1438_en",
            "safar_wilayat_ka_aasan_rasta_tasawwur_e_shaikh_en",
            "safar_mahanama_khawateen_september_2022_en",
            "shaban_mahnama_faizan_e_madina_march_2023_en",
            "zilhajj_mahnama_zil_hajj_1439_aug_2018_en",
            "islami_mahino_fazail_en",
            "muharram_aaina_qayamat_en",
            "jamadi_awwal_mahnama_faizan_e_madina_dec_2022_en",
            "jamadi_ukhra_mahnama_faizan_madinah_march_en",
            "rabiul_akhir_mahnama_dec_2019_rabi_ul_akhir_1441_en",
            "shaban_qabar_mein_aanay_wala_dost_en",
            "bahar_e_shariat_bn_vol3_en",
            "bahar_e_shariat_ur_vol3_en",
            "ramadan_ilm_o_hikmat_kay_125_madani_phool_en",
            "rabiul_akhir_mahnama_faizan_e_madina_nov_2022_en",
            "zilqad_mahnama_august_2017_zulqada_til_haram_1438_en",
            "nasihat_786_en",
            "ramadan_karamaat_e_sher_e_khuda_en",
            "rabiul_akhir_mahnama_faizan_e_madina_oct_2024_en",
            "rabiul_awwal_aaqa_ke_shehzaday_o_shehzadiyan_en",
            "rajab_faizan_e_meraj_en",
            "shawwal_mahnama_june_2019_shawal_ul_mukaram_1440_en",
            "zilhajj_mahnama_july_2019_zil_hajj_1440_en",
            "zilhajj_mahnama_zul_hijja_1441_august_2020_en",
            "rabiul_awwal_muhammad_arabi_ke_mubarak_andaz_en",
            "shaban_islamer_moulik_aqida_en",
            "shawwal_mahnama_july_2017_shawwal_ul_moazzam_1438_en",
            "rabiul_awwal_faizan_e_aamad_e_mustafa_en",
            "ramadan_ramazan_ul_mubarak_k_80_mazameen_en",
            "ramadan_mahnama_june_2017_ramadan_ul_mubarak_1438_en",
            "ramadan_mahnama_may_2019_ramzan_ul_mubarak_1440_en",
            "jamadi_ukhra_mahnama_february_2019_jamadi_ul_akhir_1440_en",
            "rabiul_akhir_mahnama_faizan_e_madina_january_2018_en",
            "rabiul_awwal_aakhri_nabi_ki_piyari_seerat_en",
            "rabiul_awwal_aarabi_kay_sawalat_aur_arabi_aaqa_kay_jawabat_en",
            "rabiul_awwal_milad_un_nabi_quran_o_hadees_ki_roshni_mein_en",
            "safar_faizan_imam_ahle_sunnat_en",
            "shawwal_mahnama_shawwal_1439_2018_en",
            "rabiul_awwal_shaan_e_mustafa_par_12_bayanat_en",
            "rajab_mahnama_april_2017_rajjab_ul_murajjab_1438_en",
            "zilhajj_qurbani_kay_fatawa_en",
            "zilqad_mahnama_faizan_madina_zil_qada_1439_july_2018_en",
            "rog_chikitsa_en",
            "rajab_mahnama_faizan_madinah_april_2018_en",
            "ramadan_mahnama_faizan_madina_ramzan_ul_mubarak_1439_2018_en",
            "muharram_tazkira_e_ahl_e_bait_en",
            "muharram_mahnama_2021_en",
            "ramadan_faizan_e_zakat_en",
            "durood_fazail_en",
            "gunahon_ki_dawa_en",
            "ramadan_ramzan_ke_fatawa_en",
            "muharram_mahnama_1441_en",
            "asma_wazaif_en",
            "osustho_abid_en",
            "panj_surah_en",
            "namaz_ahkam_en",
            "quran_hadith_duas_en",
            "chalish_rohani_ilaj_en",
            "adaab_e_dua_en",
            "fazail_istighfar_en",
            "gharelo_jhagron_en",
            "gharelu_ilaj_en",
            "faislon_wali_raat_en",
            "muharram_sawaneh_karbala_en",
            "rabiul_akhir_rabi_ul_akhir_kay_mazameen_en",
            "rajab_rajab_aur_shaban_kay_56_mazameen_en",
            "ramadan_ramzan_ul_mubarak_kay_106_mazameen_en",
            "safar_aashiqon_ke_imam_seerat_e_aala_hazrat_en",
            "safar_bad_shuguni_en",
            "safar_currency_note_kay_masail_en",
            "safar_safar_ul_muzaffar_ke_24_bayanat_en",
            "safar_saffar_ul_muzaffar_ke_12_bayanaat_hissa_1_en",
            "zilhajj_zul_hijjah_tul_haram_kay_65_mazameen_en",
            "hadith_note_chahal_ahadees_bn_en",
            "hadith_note_40_farameen_bn_en",
            "hadith_note_riaz_us_saliheen_v1_bn_en",
            "shawwal_mahnama_faizan_e_madina_may_2022_ur_en",
            "zilqad_mahnama_faizan_e_madina_june_2022_ur_en",
            "zilhajj_hajj_o_umrah_aik_nazar_main_ur_en",
            "safar_mahnama_faizan_e_madina_sep_2022_ur_en",
            "hadith_note_anwaar_ul_hadees_ur_en",
            "ramadan_itikaf_ki_10_madani_baharain_ur_en",
            "ramadan_yaad_e_ramzan_qist_3_ur_en",
            "ramadan_yaad_e_ramzan_ur_en",
            "hadith_note_chahal_ahadees_ur_en",
            "ramadan_ibadaat_e_ramazan_kaese_qabool_hon_ur_en",
            "rabiul_awwal_mahnama_faizan_e_madina_oct_2022_ur_en",
            "ramadan_mahnama_faizan_e_madina_dec_2026_ur_en",
            "ramadan_sadqa_e_fitr_or_zakat_pamphlet_ur_en",
            "rabiul_akhir_ghous_e_azam_ka_maqam_o_martaba_ur_en"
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
            "আছে", "হবে", "হয়", "হয়ে", "হচ্ছে", "হয়েছে", "করব", "করতে", "করে", "করা", "করার",
            "পড়ব", "পড়তে", "পড়ে", "পড়া", "পড়ার", "পড়ুন", "হওয়ার",
            "বলুন", "বলো", "বলেন", "দিন", "দেন", "দাও", "জানান", "জানা", "জানতে", "চাই", "পারি", "পারে",
            "আমল", "দোয়া", "ওযীফা", "অজিফা", "ওযিফা", "চিকিৎসা", "রূহানী", "রুহানী", "রোগ", "সমস্যা", "বিষয়", "মাসআলা",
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
            listOf("badnazar", "nazar", "evil eye", "বদনযর", "বদনজর", "নজর", "নযর", "নজরে বদ", "চোখ লাগা", "بدنظر") to
                listOf("বদনযর", "বদনজর", "নযর", "badnazar", "সুরক্ষা", "হেফাযত"),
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
            listOf("chul", "hair", "tak", "bald", "চুল", "চুলের", "চুল পড়া", "চুল ঝরা", "টাক", "بال") to
                listOf("চুল", "মাথার চুল", "চুল ঝরে পড়া", "টাক", "ঘরোয়া চিকিৎসা"),
            listOf("smriti", "memory", "medha", "porikkha", "exam", "hifz", "স্মরণশক্তি", "স্মৃতিশক্তি", "মেধা", "পরীক্ষা", "হিফজ", "ভুলে") to
                listOf("স্মরণশক্তি", "স্মৃতিশক্তি", "পরীক্ষা", "মেধাশক্তি"),
            listOf("swami", "stri", "husband", "wife", "bou", "family", "love", "স্বামী", "স্ত্রী", "ভালোবাসা", "ভালবাসা", "ঝগড়া", "সংসার") to
                listOf("স্বামী", "স্ত্রী", "ভালবাসা"),
            listOf("sontan", "baccha", "child", "baby", "সন্তান", "বাচ্চা", "বাচ্চার", "শিশু", "শিশুর", "নবজাতক", "সুরক্ষা", "হেফাযত", "হেফাজত", "হিপাজত", "اولاد") to
                listOf("সন্তান", "বাচ্চা", "শিশু", "সুরক্ষা", "হেফাযত", "দুগ্ধ", "বদনযর"),
            listOf("দম", "ফুঁক", "ঝাড়ফুঁক", "ঝাড়ফুঁক", "দোয়া করে ফুঁ", "অসুস্থ বাচ্চা", "বাচ্চা অসুস্থ", "রুখইয়া", "রুকইয়াহ", "ruqyah") to
                listOf("বদনযর", "বদনজর", "দোয়া", "সুরক্ষা", "শিশু", "হেফাযত", "ফুঁক", "রূহানী চিকিৎসা"),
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
                listOf("কুরআনী দোয়া", "হাদীসের দোয়া", "রাব্বানা", "কুরআন ও হাদীসের ৮০টি দোয়া", "লাইলাতুল কদর"),
            listOf("muharram", "ashura", "মহরম", "মুহররম", "আশুরা", "মহররম", "محرم", "عاشورہ") to
                listOf("মুহররম", "আশুরা", "মহররম", "কারবালা", "محرم", "عاشورہ", "کربلا"),
            listOf("safar", "সফর", "صفر") to
                listOf("সফর", "safar", "صفر", "اعلیٰ حضرت"),
            listOf("rabiul awwal", "milad", "দরূদ", "রবিউল আউয়াল", "রবিউল আউয়াল", "মিলাদুন্নবী", "نبی", "ربیع الاول") to
                listOf("রবিউল আউয়াল", "দরূদ", "মিলাদ", "নাত", "ربیع الاول", "میلاد", "درود"),
            listOf("rabiul akhir", "গিয়ারভী", "গিয়ারভী", "রবিউস সানি", "রবিউল আখির", "گیارہویں", "ربیع الآخر") to
                listOf("রবিউস সানি", "গিয়ারভী", "গাউসুল আযম", "غوث", "گیارہویں", "ربیع الآخر"),
            listOf("rajab", "miraj", "meraj", "রজব", "শবে মেরাজ", "শবে মিরাজ", "কোন্ডা", "রাগাইব", "رجب", "معراج") to
                listOf("রজব", "শবে মেরাজ", "মিরাজ", "তওবা", "আলী", "খাজা", "رجب", "معراج", "نفل", "روزہ", "کونڈے"),
            listOf("maula ali", "hazrat ali", "13 rajab", "মওলা আলী", "হযরত আলী", "১৩ই রজব", "১৩ রজব", "মুরতাজা", "শেরে খোদা", "مولا علی", "حضرت علی") to
                listOf("আলী", "মওলা আলী", "হযরত আলী", "১৩ রজব", "রজব", "বিলাদত", "শহীদ", "علی"),
            listOf("khwaja", "garib nawaz", "ajmer", "খাজা", "গরীব নওয়ায", "আজমেরী", "৬ রজব", "خواجہ", "غریب نواز") to
                listOf("খাজা", "গরীব নওয়ায", "মুঈনুদ্দীন", "চিশতী", "ওরস", "রজব", "خواجہ"),
            listOf("ghaus", "boropir", "jilani", "baghdad", "গাউসুল আযম", "বড়পীর", "জিলানী", "১১ রবিউস সানি", "غوث", "جیلانی") to
                listOf("গাউসুল আযম", "বড়পীর", "জিলানী", "গিয়ারভী", "রবিউস সানি", "غوث"),
            listOf("ala hazrat", "ahmad raza", "bareilly", "আ'লা হযরত", "আলা হযরত", "আহমদ রেযা", "আহমদ রযা", "২৫ সফর", "اعلیٰ حضرت") to
                listOf("আ'লা হযরত", "আহমদ রেযা", "সফর", "ওরস", "বেরেলী", "رضا"),
            listOf("urs", "wiladat", "wisal", "ওরস", "উরস", "বিলাদত", "ওফাত", "শাহাদাত", "عرس", "ولادت", "وصال") to
                listOf("ওরস", "উরস", "বিলাদত", "ওফাত", "ঈসালে সাওয়াব", "ফাতিহা", "عرس", "ولادت"),
            listOf("mahnama", "faizan", "মাহনামা", "ফয়যানে মদীনা", "ফয়জানে মদীনা", "ماهنامہ", "فیضانِ مدینہ") to
                listOf("মাহনামা", "ফয়যানে মদীনা", "দাওয়াতে ইসলামী", "মাসিক"),
            listOf("shaban", "shab-e-barat", "barat", "শাবান", "শবে বরাত", "নিসফে শাবান", "شعبان", "برات") to
                listOf("শাবান", "শবে বরাত", "মাগফিরাত", "নফল রোযা", "شعبان", "برات", "نوافل"),
            listOf("ramadan", "ramazan", "roza", "sehri", "iftar", "tarawih", "itikaf", "zakat", "fitrah", "রমযান", "রমজান", "রোযা", "রোজা", "সেহরি", "ইফতার", "তারাবীহ", "ইতেকাফ", "যাকাত", "ফিতরা", "رمضان", "روزہ") to
                listOf("রমযান", "রোযা", "তারাবীহ", "ইফতার", "সেহরি", "শবে কদর", "যাকাত", "ইতেকাফ", "رمضان", "روزہ", "تراویح"),
            listOf("shawwal", "শাওয়াল", "শাওয়াল", "ছয় রোযা", "৬ রোযা", "شوال") to
                listOf("শাওয়াল", "ছয় রোযা", "নফল রোযা", "شوال", "عید"),
            listOf("zilhajj", "dhul hijjah", "arafah", "qurbani", "hajj", "জিলহজ", "যিলহজ", "জিলহজ্জ", "আরাফা", "কুরবানী", "কোরবানি", "হজ", "হজ্জ", "ذو الحجہ", "قربانی") to
                listOf("যিলহজ", "আরাফা", "কুরবানী", "হজ্জ", "তাকবীরে তাশরিক", "ذو الحجہ", "قربانی", "حج", "عرفہ"),
            listOf("zilkadh", "dhul qadah", "জিলকদ", "যিলকদ", "জিলক্বদ", "ذو القعدہ") to
                listOf("যিলকদ", "হজ্জ", "নফল", "ذو القعدہ"),
            listOf("12 month", "twelve month", "islamic months", "hijri months", "১২ মাস", "বারো মাস", "ইসলামী মাস", "হিজরি মাস", "সকল মাস", "اسلامی مہینے") to
                listOf("মুহাররম", "রবিউল আউয়াল", "রজব", "শাবান", "রমযান", "শাওয়াল", "যিলহজ"),
            listOf("routine", "schedule", "timetable", "রুটিন", "আমলের রুটিন", "সময়সূচী", "মামুলাত", "معمولات") to
                listOf("রুটিন", "ফজর", "যোহর", "আসর", "মাগরিব", "এশা", "ওযীফা", "দৈনিক"),
            listOf("porda", "hijab", "purdah", "women", "ladies", "khawateen", "মহিলা", "নারী", "পর্দা", "হিজাব", "খওয়াতীন", "خواتین", "پردہ") to
                listOf("মহিলা", "পর্দা", "জান্নাতি", "খওয়াতীন", "خواتین", "پردہ", "عورت"),
            listOf("haiz", "hayez", "nefas", "period", "menstruation", "হায়েয", "হায়েয", "নেফাস", "মাসিক", "ঋতুস্রাব", "حیض", "نفاس") to
                listOf("হায়েয", "নেফাস", "ইদ্দত", "গোসল", "পবিত্রতা", "حیض", "نفاس"),
            listOf("biye", "nikah", "marriage", "wedding", "shongshar", "বিবাহ", "বিয়ে", "নিকাহ", "সাংসারিক", "সংসার", "সুখী", "নবদম্পতি", "نکاح", "شادی") to
                listOf("বিবাহ", "নিকাহ", "স্বামী", "স্ত্রী", "সংসার", "نکاح", "شادی", "بیوی", "شوہر"),
            listOf("sontanhin", "infertility", "pregnancy", "garbhavati", "সন্তানহীনতা", "নিঃসন্তান", "গর্ভবতী", "সন্তান লাভ", "اولاد") to
                listOf("সন্তান", "সন্তানহীনতা", "গর্ভ", "اولاد", "حمل"),
            listOf("mahila itikaf", "khawateen itikaf", "মহিলাদের ইতিকাফ", "নারীদের ইতিকাফ", "খওয়াতীন ইতিকাফ") to
                listOf("ইতিকাফ", "খওয়াতীন", "মহিলা", "اعتکاف", "خواتین"),
            listOf("yasin", "yaseen", "ইয়াসীন", "ইয়াসিন", "ইয়াসিন", "ইয়াসীন", "يس") to
                listOf("ইয়াসীন", "ইয়াসিন", "ফয়যানে ইয়াসিন", "সূরা ইয়াসীন"),
            listOf("gause azam", "ghous e pak", "boropir", "jilani", "গাউসে আযম", "গাউসুল আযম", "বড়পীর", "জিলানী") to
                listOf("গাউসে আযম", "বড়পীর", "জিলানী", "গিয়ারভী"),
            listOf("badshuguni", "kusangskar", "oshubho", "বদশুগুনী", "কুসংস্কার", "অশুভ", "কুলক্ষণ") to
                listOf("বদশুগুনী", "সফর", "কুসংস্কার", "অশুভ"),
            listOf("arbaeen", "আরবাঈন", "আরবায়িন", "মালফুযাত") to
                listOf("আরবাঈন", "আরবায়িন", "মালফুযাত"),
            listOf("taweez", "tabiz", "tawiz", "naqsh", "amulet", "তাবীয", "তাবিজ", "নকশ", "নকশা", "কবচ", "মাদানী ফুল", "تعویذ", "نقش") to
                listOf("তাবীয", "তাবিজ", "নকশ", "নকশা", "মাদানী ফুল", "পাঞ্জেসূরা", "ওযীফা"),
            listOf("panj surah", "panjesura", "panj", "পাঞ্জেসূরা", "পাঞ্জা সূরা", "মাদানী পাঞ্জেসূরা", "পঞ্জসূরা") to
                listOf("পাঞ্জেসূরা", "মাদানী পাঞ্জেসূরা", "মাদানী ফুল", "কুরআনী দোয়া"),
            listOf("elder", "old", "senior", "bujurg", "বৃদ্ধ", "বয়স্ক", "বয়স্ক", "বুজুর্গ", "প্রবীণ", "বুড়া", "দুর্বলতা", "বয়স") to
                listOf("বৃদ্ধ", "বয়স্ক", "দুর্বল", "সুস্থতা", "আরোগ্য", "শক্তি"),
            listOf("morning", "evening", "noon", "afternoon", "night", "সকাল", "ভোর", "সন্ধ্যা", "বিকাল", "দুপুর", "রাত", "রাতের আমল", "ঘুম থেকে ওঠার", "صبح", "شام", "رات") to
                listOf("সকাল", "সন্ধ্যা", "দুপুর", "বিকাল", "রাত", "ফজর", "মাগরিব", "এশা", "ওযীফা", "হেফাযত"),
            listOf("food", "eat", "eating", "appetite", "khawa", "khabar", "খাওয়া", "খাবার", "খাইতে", "খেতে", "অরুচি", "ক্ষুধা", "বদহজম", "হজম", "পানাহার", "খাওয়ার আগে", "খাওয়ার পর", "کھانا") to
                listOf("খাবার", "খাওয়া", "ক্ষুধা", "হজম", "পেট", "অরুচি", "দোয়া"),
            listOf("ঘুমানোর আগে", "ঘুমানোর পর", "বোবায়", "বোবায় ধরা", "ঘুম না আসা", "রাতে ভয়", "ঘুমে ভয়", "বাচ্চা কাঁদে", "শিশু কাঁদে") to
                listOf("ঘুম", "ঘুমানো", "শোয়ার সময়", "দুঃস্বপ্ন", "ভয়", "কান্না", "শিশু", "হেফাযত"),
            listOf("বিপদ", "আপদ", "বালাই", "মুসিবত", "কান্না", "ভয়", "ভীতি", "রাগ", "গোসসা", "অনিষ্ট", "দুর্যোগ", "বালা", "مصیبت", "بلا") to
                listOf("বিপদ", "মুসিবত", "সুরক্ষা", "হেফাযত", "পেরেশানি", "ভয়", "রাগ", "কান্না", "বদনযর"),
            listOf("tahajjud", "ishraq", "chasht", "awwabin", "hajat", "salatul hajat", "nafil namaz", "তাহাজ্জুদ", "ইশরাক", "চাশত", "আওয়াবীন", "আওয়াবীন", "হাজত", "সালাতুল হাজত", "সালাতুত তাওবা", "নফল নামায", "বিশেষ নামায", "তাহিয়্যাতুল") to
                listOf("তাহাজ্জুদ", "ইশরাক", "চাশত", "আওয়াবীন", "হাজত", "তাওবা", "নফল", "নামায", "রাকাত"),
            listOf("jamadi awwal", "jamadi ukhra", "জমাদিউল আউয়াল", "জমাদিউল আউয়াল", "জমাদিউস সানি", "জমাদিউল উখরা", "جمادی") to
                listOf("জমাদিউল", "জমাদিউস", "জমাদি", "جمادی"),
            listOf("বিশেষ দিন", "বিশেষ রাত", "তারিখের আমল", "নির্দিষ্ট তারিখ", "সোমবার", "বৃহস্পতিবার", "আইয়ামে বীয", "আইয়ামে বীয", "চাঁদের রাত", "১৩ তারিখ", "১৪ তারিখ", "১৫ তারিখ") to
                listOf("নফল রোযা", "ফযীলত", "রাত", "তারিখ", "দরূদ", "ইস্তিগফার", "আমল")
        )

        private data class LocalMemoryRule(
            val cues: List<String>,
            val factBn: String,
            val factUr: String,
            val factEn: String
        )

        private val LOCAL_MEMORY_RULES: List<LocalMemoryRule> = listOf(
            LocalMemoryRule(
                cues = listOf("মাথা ব্যথা", "মাইগ্রেন", "headache", "migraine"),
                factBn = "স্বাস্থ্য ও দোয়ার আগ্রহ: মাথা ব্যথা বা মাইগ্রেনের উপশম",
                factUr = "صحت و دعا کی ضرورت: سر درد اور شفا",
                factEn = "Health focus: relief from headache or migraine"
            ),
            LocalMemoryRule(
                cues = listOf("ঘুম", "অনিদ্রা", "দুঃস্বপ্ন", "insomnia", "nightmare"),
                factBn = "দোয়ার আগ্রহ: শান্তিপূর্ণ ঘুম ও দুঃস্বপ্ন থেকে সুরক্ষা",
                factUr = "دعا کی ضرورت: پرُسکون نیند اور حفاظت",
                factEn = "Prayer focus: peaceful sleep and protection from nightmares"
            ),
            LocalMemoryRule(
                cues = listOf("ঋণ", "দেনা", "কর্জ", "debt", "loan", "রিজিক", "রোযগার", "rizq"),
                factBn = "আমলের লক্ষ্য: হালাল রিজিক, বরকত ও ঋণমুক্তি",
                factUr = "عمل کا ہدف: حلال رزق، برکت اور قرض سے نجات",
                factEn = "Spiritual goal: halal rizq, barakah, and freedom from debt"
            ),
            LocalMemoryRule(
                cues = listOf("পরীক্ষা", "পড়াশোনা", "স্মরণশক্তি", "মেধা", "হিফজ", "exam", "hifz"),
                factBn = "লক্ষ্য: পড়াশোনা, স্মরণশক্তি বৃদ্ধি ও পরীক্ষায় সাফল্য",
                factUr = "ہدف: تعلیم، حافظہ اور امتحان میں کامیابی",
                factEn = "Goal: study focus, memory strength, and exam success"
            ),
            LocalMemoryRule(
                cues = listOf("মা-বাবা", "পিতা-মাতা", "মায়ের জন্য", "বাবার জন্য", "সন্তান", "স্বামী", "স্ত্রী", "বিবাহ", "সংসার"),
                factBn = "পারিবারিক দোয়া: মা-বাবা, সন্তান ও সংসারের কল্যাণ",
                factUr = "خاندانی دعا: والدین، اولاد اور گھر کی خیر و برکت",
                factEn = "Family focus: duas for parents, children, and home peace"
            ),
            LocalMemoryRule(
                cues = listOf("রুটিন", "আমলের রুটিন", "ফজর থেকে এশা", "তাহাজ্জুদ", "মামুলাত", "daily routine"),
                factBn = "পছন্দ: ফজর থেকে এশা নিয়মিত আমল ও তাহাজ্জুদের রুটিন",
                factUr = "ترجیح: فجر سے عشاء تک روزانہ معمولات",
                factEn = "Preference: structured daily Fajr-to-Isha & Tahajjud routine"
            ),
            LocalMemoryRule(
                cues = listOf("তাওবা", "ইস্তিগফার", "ক্ষমা", "গুনাহ", "tauba", "istighfar"),
                factBn = "আধ্যাত্মিক লক্ষ্য: তাওবা, ইস্তিগফার ও গুনাহ মাফের আমল",
                factUr = "روحانی ہدف: توبہ، استغفار اور مغفرت",
                factEn = "Spiritual goal: regular tawbah and istighfar"
            ),
            LocalMemoryRule(
                cues = listOf("সংক্ষেপে", "ছোট করে", "briefly", "concise", "short answer"),
                factBn = "উত্তরের পছন্দ: সংক্ষিপ্ত ও পয়েন্টভিত্তিক উত্তর",
                factUr = "جواب کا انداز: مختصر اور واضح",
                factEn = "Style preference: concise, point-by-point answers"
            ),
            LocalMemoryRule(
                cues = listOf("বিস্তারিত", "দলিলসহ", "detailed", "in detail"),
                factBn = "উত্তরের পছন্দ: দলিল ও সূত্রসহ বিস্তারিত ব্যাখ্যা",
                factUr = "جواب کا انداز: دلائل و حوالہ جات کے ساتھ تفصیلی",
                factEn = "Style preference: detailed answers with book references"
            ),
            LocalMemoryRule(
                cues = listOf("উর্দুতে", "in urdu", "urdu mein"),
                factBn = "ভাষার পছন্দ: উত্তরের সাথে উর্দু রেফারেন্স বা উর্দু ভাষা",
                factUr = "زبان کی ترجیح: اردو میں جواب",
                factEn = "Language preference: Urdu responses or references"
            ),
            LocalMemoryRule(
                cues = listOf("ইংরেজিতে", "in english"),
                factBn = "ভাষার পছন্দ: ইংরেজিতে ব্যাখ্যা",
                factUr = "زبان کی ترجیح: انگریزی میں وضاحت",
                factEn = "Language preference: English explanations"
            )
        )

        fun extractLocalMemories(userMessage: String, appLanguage: AppLanguage): List<String> {
            val clean = userMessage.trim()
            if (clean.length < 4) return emptyList()
            val normalized = clean.lowercase()
            val results = mutableListOf<String>()

            // Detect user self-introductions such as "আমার নাম ..."
            val nameRegex = Regex("""(?:আমার\s+নাম|my\s+name\s+is|میرا\s+نام)\s+([^\n,.।!?]{2,28})""", RegexOption.IGNORE_CASE)
            nameRegex.find(clean)?.groupValues?.getOrNull(1)?.trim()?.let { rawName ->
                val cleanedName = rawName.replace(Regex("""\s+(হলো|হল|হয়|hai|is)$""", RegexOption.IGNORE_CASE), "").trim()
                if (cleanedName.length in 2..24) {
                    results.add(
                        when (appLanguage) {
                            AppLanguage.URDU -> "صارف کا نام: $cleanedName"
                            AppLanguage.ENGLISH -> "User name: $cleanedName"
                            AppLanguage.BANGLA -> "ব্যবহারকারীর নাম: $cleanedName"
                        }
                    )
                }
            }

            // Detect user city/region mentions such as "আমি সৈয়দপুর থাকি" or "আমি ঢাকা থেকে"
            val cityRegex = Regex("""(?:আমি|আমার\s+বাসা|আমার\s+বাড়ি)\s+([^\s,.।!?]{2,22})\s+(?:থাকি|থেকে|জেলায়|শহরে|এলাকায়)""")
            cityRegex.find(clean)?.groupValues?.getOrNull(1)?.trim()?.let { place ->
                if (place.length in 2..20) {
                    results.add(
                        when (appLanguage) {
                            AppLanguage.URDU -> "علاقہ: $place"
                            AppLanguage.ENGLISH -> "User location: $place"
                            AppLanguage.BANGLA -> "অবস্থান: $place"
                        }
                    )
                }
            }

            for (rule in LOCAL_MEMORY_RULES) {
                if (rule.cues.any { cue -> normalized.contains(cue) }) {
                    val fact = when (appLanguage) {
                        AppLanguage.URDU -> rule.factUr
                        AppLanguage.ENGLISH -> rule.factEn
                        AppLanguage.BANGLA -> rule.factBn
                    }
                    if (fact !in results) results.add(fact)
                }
                if (results.size >= 3) break
            }
            return results.distinct().take(3)
        }

        /**
         * Translates a single Hadith text into Bangla, Urdu, or English via Firebase AI Logic,
         * preserving full Arabic diacritic honorifics per Ahl-e-Sunnat wal Jamaat guidelines.
         */
        suspend fun translateHadithText(
            arabicText: String,
            existingBn: String,
            existingUr: String,
            existingEn: String,
            targetLanguage: AppLanguage
        ): String? = withContext(Dispatchers.IO) {
            val source = buildString {
                if (arabicText.isNotBlank()) appendLine("Arabic:\n$arabicText")
                if (existingBn.isNotBlank()) appendLine("Bangla:\n$existingBn")
                if (existingUr.isNotBlank()) appendLine("Urdu:\n$existingUr")
                if (existingEn.isNotBlank()) appendLine("English:\n$existingEn")
            }.trim()
            if (source.isBlank()) return@withContext null

            val targetLabel = when (targetLanguage) {
                AppLanguage.BANGLA -> "Bengali (বাংলা)"
                AppLanguage.URDU -> "Urdu (اردو)"
                AppLanguage.ENGLISH -> "English"
            }
            val prompt = """
                Translate the following Hadith faithfully into $targetLabel following Ahl-e-Sunnat wal Jamaat (Hanafi) scholarly etiquette.
                Strict rules:
                - Output ONLY the translated text in $targetLabel (no commentary, no intro, no markdown headers).
                - Always use canonical honorific ﷺ for the Prophet Muhammad (never (সাঃ)):
                  ﷺ
                  رَضِيَ اللّٰهُ تَعَالَى عَنْهُ
                  رَضِيَ اللّٰهُ تَعَالَى عَنْهَا
                  رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ
                - Preserve narrator chain and exact meaning accurately.

                Source:
                $source
            """.trimIndent()

            val modelsToTry = listOf(
                MODEL_FLASH_LITE to ThinkingLevel.MINIMAL,
                MODEL_FLASH_38 to ThinkingLevel.LOW
            )
            for ((modelName, level) in modelsToTry) {
                val result = runCatching {
                    val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                        modelName = modelName,
                        generationConfig = generationConfig {
                            temperature = 0.15f
                            maxOutputTokens = 2048
                            thinkingConfig = thinkingConfig {
                                thinkingLevel = level
                            }
                        }
                    )
                    model.generateContent(prompt).text?.trim()
                }.getOrNull()
                if (!result.isNullOrBlank()) {
                    return@withContext result
                }
            }
            null
        }
    }
}
