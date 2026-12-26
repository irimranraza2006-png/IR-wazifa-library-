package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.IslamicContentBank
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val FEEDBACK_PREFS = "ir_wazifa_feedback_prefs"
private const val KEY_FEEDBACK_HISTORY = "feedback_history_json"
private const val KEY_USER_HAS_RATED = "user_has_rated"
private const val KEY_LAST_EXIT_PROMPT_MS = "last_exit_rating_prompt_ms"
private const val DEVELOPER_EMAIL = "irimranraza2006@gmail.com"
private const val GOOGLE_SHEET_WEB_APP_URL =
    "https://script.google.com/macros/s/AKfycbxMNzF09R98XpwExD6ICeh2Qu9iF40zGuTq8BvFgwMjM700S60day3KyPGqauuNKw4/exec"

object RatingPromptPolicy {
    private const val MIN_SESSION_MS = 45_000L
    private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L
    private const val FOUR_DAYS_MS = 4L * ONE_DAY_MS

    fun shouldShowOnExit(context: Context, sessionStartMs: Long): Boolean {
        val now = System.currentTimeMillis()
        if (now - sessionStartMs < MIN_SESSION_MS) return false
        val prefs = context.getSharedPreferences(FEEDBACK_PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_USER_HAS_RATED, false)) return false
        val lastShown = prefs.getLong(KEY_LAST_EXIT_PROMPT_MS, 0L)
        if (lastShown == 0L) return true
        val elapsed = now - lastShown
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val isEveningOrNight = hour >= 19 || hour <= 4
        return if (isEveningOrNight) elapsed >= ONE_DAY_MS else elapsed >= FOUR_DAYS_MS
    }

    fun hasUserRated(context: Context): Boolean =
        context.getSharedPreferences(FEEDBACK_PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_USER_HAS_RATED, false)

    fun markUserRated(context: Context) {
        context.getSharedPreferences(FEEDBACK_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_USER_HAS_RATED, true)
            .apply()
    }

    fun markExitPromptShown(context: Context) {
        context.getSharedPreferences(FEEDBACK_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_EXIT_PROMPT_MS, System.currentTimeMillis())
            .apply()
    }
}

@Composable
fun RatingFeedbackDialog(
    language: AppLanguage,
    userName: String,
    cityLabel: String,
    isSignedIn: Boolean,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
    isExitPrompt: Boolean = false,
    onExitApp: (() -> Unit)? = null
) {
    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences(FEEDBACK_PREFS, Context.MODE_PRIVATE) }

    val categories = remember(language) {
        when (language) {
            AppLanguage.BANGLA -> listOf("মতামত", "ফিচার প্রস্তাব", "ভুল/বানান", "নতুন বই")
            AppLanguage.URDU -> listOf("رائے", "نیا فیچر", "غلطی/املاء", "نئی کتاب")
            AppLanguage.ENGLISH -> listOf("Feedback", "Feature Idea", "Bug/Typo", "Book Request")
        }
    }

    var rating by remember { mutableIntStateOf(5) }
    var selectedCategory by remember(categories) { mutableStateOf(categories.first()) }
    var nameInput by remember { mutableStateOf(userName) }
    var comment by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    fun buildPayloadSummary(): String {
        val status = if (isSignedIn) "Signed-In" else "Guest"
        val area = cityLabel.ifBlank { "Unspecified" }
        val sender = nameInput.trim().ifBlank { "Anonymous" }
        val note = comment.trim().ifBlank { "(কোনো মন্তব্য লেখা হয়নি)" }
        return buildString {
            appendLine("IR Wazifa Library — রেটিং ও মতামত")
            appendLine("রেটিং: ${"★".repeat(rating)}${"☆".repeat(5 - rating)} ($rating/5)")
            appendLine("বিষয়: $selectedCategory")
            appendLine("নাম: $sender")
            appendLine("এলাকা: $area")
            appendLine("অ্যাকাউন্ট: $status")
            appendLine("ভার্সন: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("মতামত:")
            append(note)
        }
    }

    fun saveLocally() {
        val existingRaw = prefs.getString(KEY_FEEDBACK_HISTORY, "[]").orEmpty()
        val arr = runCatching { JSONArray(existingRaw) }.getOrDefault(JSONArray())
        val entry = JSONObject().apply {
            put("timestamp", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date()))
            put("rating", rating)
            put("category", selectedCategory)
            put("name", nameInput.trim().ifBlank { "Anonymous" })
            put("comment", comment.trim())
            put("city", cityLabel)
            put("signedIn", isSignedIn)
            put("version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        }
        arr.put(entry)
        prefs.edit()
            .putString(KEY_FEEDBACK_HISTORY, arr.toString())
            .putBoolean(KEY_USER_HAS_RATED, true)
            .apply()
    }

    suspend fun postToSheet(): Boolean {
        return withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    put("timestamp", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
                    put("rating", rating)
                    put("category", selectedCategory)
                    put("name", nameInput.trim().ifBlank { "Anonymous" })
                    put("comment", comment.trim())
                    put("city", cityLabel.ifBlank { "Unspecified" })
                    put("accountStatus", if (isSignedIn) "Signed-In" else "Guest")
                    put("appVersion", BuildConfig.VERSION_NAME)
                    put("versionCode", BuildConfig.VERSION_CODE)
                }.toString()
                val conn = (URL(GOOGLE_SHEET_WEB_APP_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 10000
                    readTimeout = 10000
                    doInput = true
                    doOutput = true
                    instanceFollowRedirects = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(payload)
                    writer.flush()
                }
                val code = conn.responseCode
                runCatching { conn.inputStream?.bufferedReader()?.use { it.readText() } }
                conn.disconnect()
                code in 200..399
            }.getOrDefault(false)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.glassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rating_feedback_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isExitPrompt) {
                            when (language) {
                                AppLanguage.BANGLA -> "অ্যাপটি কেমন লাগল?"
                                AppLanguage.URDU -> "ایپ کیسی لگی؟"
                                AppLanguage.ENGLISH -> "How did you like the app?"
                            }
                        } else {
                            when (language) {
                                AppLanguage.BANGLA -> "রেটিং ও মতামত"
                                AppLanguage.URDU -> "ریٹنگ اور رائے"
                                AppLanguage.ENGLISH -> "Rate & Feedback"
                            }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("rating_close_btn")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                    }
                }

                // 1-5 Star Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { rating = star },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("rating_star_$star")
                        ) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star star",
                                tint = if (star <= rating) (if (colors.isDark) Color(0xFFFBBF24) else Color(0xFFB45309)) else colors.mutedText,
                                modifier = Modifier.size(if (isExitPrompt) 34.dp else 30.dp)
                            )
                        }
                    }
                }

                if (!isExitPrompt) {
                    // Category Chips (manual Settings feedback only)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            val sel = selectedCategory == cat
                            Surface(
                                onClick = { selectedCategory = cat },
                                shape = CircleShape,
                                color = if (sel) colors.primaryAccent else colors.glassSurface,
                                border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (sel) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = {
                            Text(
                                when (language) {
                                    AppLanguage.BANGLA -> "আপনার নাম (ঐচ্ছিক)"
                                    AppLanguage.URDU -> "آپ کا نام (اختیاری)"
                                    AppLanguage.ENGLISH -> "Your Name (Optional)"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rating_name_input")
                    )
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = {
                        Text(
                            if (isExitPrompt) {
                                when (language) {
                                    AppLanguage.BANGLA -> "মতামত লিখুন (ঐচ্ছিক)"
                                    AppLanguage.URDU -> "رائے لکھیں (اختیاری)"
                                    AppLanguage.ENGLISH -> "Write a comment (optional)"
                                }
                            } else {
                                when (language) {
                                    AppLanguage.BANGLA -> "আপনার মতামত বা পরামর্শ লিখুন"
                                    AppLanguage.URDU -> "اپنی رائے یا تجویز لکھیں"
                                    AppLanguage.ENGLISH -> "Share your thoughts or suggestions"
                                }
                            }
                        )
                    },
                    minLines = if (isExitPrompt) 2 else 3,
                    maxLines = if (isExitPrompt) 3 else 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rating_comment_input")
                )

                if (!isExitPrompt) {
                    // Transparent privacy & shared metadata notice (Settings feedback only)
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "পাঠানোর সময় শুধুমাত্র রেটিং, মন্তব্য, অ্যাপ ভার্সন (v${BuildConfig.VERSION_NAME}), নির্বাচিত এলাকা (${cityLabel.ifBlank { "অনির্দিষ্ট" }}) ও লগইন অবস্থা (${if (isSignedIn) "লগইনকৃত" else "গেস্ট"}) যুক্ত হবে।"
                            AppLanguage.URDU -> "بھیجتے وقت صرف ریٹنگ، رائے، ایپ ورژن، منتخب شہر اور لاگ ان کی حالت شامل ہوگی۔"
                            AppLanguage.ENGLISH -> "Sending includes your rating, comment, app version (v${BuildConfig.VERSION_NAME}), selected area, and sign-in status only."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }

                // Primary: Direct Google Sheet submission (no mailto/WhatsApp interruption on exit)
                Button(
                    onClick = {
                        if (isSending) return@Button
                        isSending = true
                        saveLocally()
                        scope.launch {
                            val posted = postToSheet()
                            isSending = false
                            if (posted || isExitPrompt) {
                                onShowMessage(
                                    when (language) {
                                        AppLanguage.BANGLA -> if (posted) {
                                            "জাযাকাল্লাহু খাইরান! আপনার মতামত সফলভাবে পাঠানো হয়েছে।"
                                        } else {
                                            "ধন্যবাদ! আপনার মতামত সংরক্ষিত হয়েছে।"
                                        }
                                        AppLanguage.URDU -> "جزاک اللہ خیراً! آپ کی رائے محفوظ ہوگئی۔"
                                        AppLanguage.ENGLISH -> "Thank you! Your rating has been recorded."
                                    }
                                )
                                if (isExitPrompt && onExitApp != null) onExitApp() else onDismiss()
                            } else {
                                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:$DEVELOPER_EMAIL")
                                    putExtra(Intent.EXTRA_SUBJECT, "IR Wazifa Library Feedback ($rating/5 - $selectedCategory)")
                                    putExtra(Intent.EXTRA_TEXT, buildPayloadSummary())
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(mailIntent) }
                                onShowMessage(
                                    when (language) {
                                        AppLanguage.BANGLA -> "অফলাইনে সংরক্ষিত হয়েছে — ইমেইলে পাঠাতে সম্পন্ন করুন।"
                                        AppLanguage.URDU -> "رائے محفوظ ہوگئی — ای میل سے بھیج دیں۔"
                                        AppLanguage.ENGLISH -> "Saved offline — send via email app to finish."
                                    }
                                )
                                onDismiss()
                            }
                        }
                    },
                    enabled = !isSending,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.primaryAccent.contrastOnAccent()
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("rating_submit_btn")
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            color = colors.primaryAccent.contrastOnAccent(),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSending) {
                            when (language) {
                                AppLanguage.BANGLA -> "পাঠানো হচ্ছে..."
                                AppLanguage.URDU -> "بھیجا جا رہا ہے..."
                                AppLanguage.ENGLISH -> "Sending..."
                            }
                        } else {
                            when (language) {
                                AppLanguage.BANGLA -> if (isExitPrompt) "সাবমিট করুন" else "রেটিং ও মতামত পাঠান"
                                AppLanguage.URDU -> if (isExitPrompt) "جمع کریں" else "ریٹنگ اور رائے ارسال کریں"
                                AppLanguage.ENGLISH -> if (isExitPrompt) "Submit" else "Submit Feedback"
                            }
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isExitPrompt && onExitApp != null) {
                    androidx.compose.material3.TextButton(
                        onClick = onExitApp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("rating_exit_later_btn")
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "পরে / বের হন"
                                AppLanguage.URDU -> "بعد میں / باہر نکلیں"
                                AppLanguage.ENGLISH -> "Later / Exit"
                            },
                            color = colors.mutedText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookErrorReportDialog(
    language: AppLanguage,
    bookTitle: String,
    entryTitle: String,
    entryId: String,
    snippet: String,
    settings: com.example.data.model.AppSettings,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val issueTypes = remember(language) {
        when (language) {
            AppLanguage.URDU -> listOf("عربی/املاء کی غلطی", "ترجمہ کی اصلاح", "حوالہ/سند کی درستگی", "دیگر")
            AppLanguage.ENGLISH -> listOf("Arabic/Spelling Typo", "Translation Fix", "Reference/Source", "Other")
            AppLanguage.BANGLA -> listOf("আরবি/বানান ভুল", "অনুবাদ সংশোধন", "হাদিস/কিতাব সূত্র", "অন্যান্য")
        }
    }
    var selectedType by remember(issueTypes) { mutableStateOf(issueTypes.first()) }
    var issueNote by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.glassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("book_error_report_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "غلطی / تصحیح کی رپورٹ"
                            AppLanguage.ENGLISH -> "Report Book / Hadith Issue"
                            AppLanguage.BANGLA -> "ভুল সংশোধন রিপোর্ট"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.primaryAccent.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = listOf(bookTitle, entryTitle).filter { it.isNotBlank() }.joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                        if (snippet.isNotBlank()) {
                            Text(
                                text = snippet.take(140),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 2
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    issueTypes.forEach { kind ->
                        val sel = selectedType == kind
                        Surface(
                            onClick = { selectedType = kind },
                            shape = CircleShape,
                            color = if (sel) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = kind,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (sel) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = issueNote,
                    onValueChange = { issueNote = it.take(450) },
                    label = {
                        Text(
                            when (language) {
                                AppLanguage.URDU -> "کہاں اور کیا تصحیح درکار ہے؟"
                                AppLanguage.ENGLISH -> "Describe the correction needed"
                                AppLanguage.BANGLA -> "কোথায় কী ভুল বা সংশোধন প্রয়োজন?"
                            }
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("book_error_note_input")
                )

                Button(
                    onClick = {
                        if (isSending || issueNote.isBlank()) return@Button
                        isSending = true
                        scope.launch {
                            val repo = com.example.data.repository.SheetAnalyticsRepository(context)
                            val posted = repo.submitBookErrorReport(
                                settings = settings,
                                bookTitle = bookTitle,
                                entryTitle = entryTitle,
                                entryId = entryId,
                                issueCategory = selectedType,
                                issueNote = issueNote
                            )
                            isSending = false
                            onShowMessage(
                                if (posted) {
                                    when (language) {
                                        AppLanguage.URDU -> "جزاک اللہ! آپ کی رپورٹ ایڈمن کو موصول ہو گئی۔"
                                        AppLanguage.ENGLISH -> "Thank you! Report sent to Admin."
                                        AppLanguage.BANGLA -> "জাযাকাল্লাহ! ভুল সংশোধনের রিপোর্ট পাঠানো হয়েছে।"
                                    }
                                } else {
                                    when (language) {
                                        AppLanguage.URDU -> "رپورٹ محفوظ ہو گئی — انٹرنیٹ ملنے پر چیک کی جائے گی۔"
                                        AppLanguage.ENGLISH -> "Report saved locally for review."
                                        AppLanguage.BANGLA -> "রিপোর্ট সংরক্ষিত হয়েছে — অ্যাডমিন ইনবক্সে জমা রয়েছে।"
                                    }
                                }
                            )
                            onDismiss()
                        }
                    },
                    enabled = !isSending && issueNote.isNotBlank(),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.primaryAccent.contrastOnAccent()
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("book_error_submit_btn")
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            color = colors.primaryAccent.contrastOnAccent(),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "رپورٹ بھیجیں"
                            AppLanguage.ENGLISH -> "Send Report"
                            AppLanguage.BANGLA -> "রিপোর্ট পাঠান"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

