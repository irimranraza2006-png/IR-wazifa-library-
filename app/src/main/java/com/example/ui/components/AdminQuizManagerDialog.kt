package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.repository.SheetAnalyticsRepository
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import com.example.util.AdminQuizItem
import com.example.util.DailyQuizEngine
import com.example.util.QuizSubmissionItem
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

internal object AdminBulkQuizParser {
    private val DATE_FMT = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun offsetDateKey(baseDateKey: String, offsetDays: Int): String {
        val cal = Calendar.getInstance()
        runCatching {
            val parsed = DATE_FMT.parse(baseDateKey.trim())
            if (parsed != null) cal.time = parsed
        }
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return DATE_FMT.format(cal.time)
    }

    fun parse(
        raw: String,
        topic: String,
        startDateKey: String,
        spreadDaily: Boolean,
        createdBy: String
    ): List<AdminQuizItem> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()

        // Split by separator lines (---) or double blank lines or explicit Q:/প্রশ্ন: starts
        val roughBlocks = if (trimmed.contains("\n---")) {
            trimmed.split(Regex("""\n\s*-{3,}\s*\n"""))
        } else {
            val byBlank = trimmed.split(Regex("""\r?\n\s*\r?\n+"""))
            if (byBlank.size > 1) byBlank else listOf(trimmed)
        }

        val parsed = mutableListOf<AdminQuizItem>()
        val optionPrefix = Regex("""^(?:[A-Da-d]|[1-4]|[১-৪]|[a-dA-D])[.):ঃ]\s*""")
        val qPrefix = Regex("""^(?:Q\d*|Question|প্রশ্ন|سوال)\s*[:ঃ.-]?\s*""", RegexOption.IGNORE_CASE)
        val ansPrefix = Regex("""^(?:Ans(?:wer)?|Correct|উত্তর|সঠিক(?:\s*উত্তর)?|جواب|درست(?:\s*جواب)?)\s*[:ঃ.-]?\s*""", RegexOption.IGNORE_CASE)
        val expPrefix = Regex("""^(?:Exp(?:lanation)?|Source|ব্যাখ্যা|দলীল|সূত্র|وضاحت)\s*[:ঃ.-]?\s*""", RegexOption.IGNORE_CASE)

        roughBlocks.forEach { block ->
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.size < 3) return@forEach

            var qText = ""
            val opts = mutableListOf<String>()
            var correctIdx = 0
            var expl = ""

            lines.forEach { line ->
                when {
                    ansPrefix.containsMatchIn(line) -> {
                        val ansVal = ansPrefix.replace(line, "").trim()
                        val upper = ansVal.uppercase(Locale.US)
                        correctIdx = when {
                            upper.startsWith("A") || ansVal.startsWith("1") || ansVal.startsWith("১") -> 0
                            upper.startsWith("B") || ansVal.startsWith("2") || ansVal.startsWith("২") -> 1
                            upper.startsWith("C") || ansVal.startsWith("3") || ansVal.startsWith("৩") -> 2
                            upper.startsWith("D") || ansVal.startsWith("4") || ansVal.startsWith("৪") -> 3
                            else -> {
                                val matchedIdx = opts.indexOfFirst { it.contains(ansVal, ignoreCase = true) }
                                if (matchedIdx >= 0) matchedIdx else 0
                            }
                        }
                    }
                    expPrefix.containsMatchIn(line) -> {
                        expl = expPrefix.replace(line, "").trim()
                    }
                    optionPrefix.containsMatchIn(line) -> {
                        opts += optionPrefix.replace(line, "").trim()
                    }
                    qText.isBlank() -> {
                        qText = qPrefix.replace(line, "").trim()
                    }
                    opts.isEmpty() -> {
                        qText = "$qText ${qPrefix.replace(line, "").trim()}".trim()
                    }
                    else -> {
                        opts += line
                    }
                }
            }

            if (qText.isNotBlank() && opts.size >= 2) {
                val itemIdx = parsed.size
                val targetDate = if (spreadDaily) offsetDateKey(startDateKey, itemIdx) else startDateKey
                parsed += AdminQuizItem(
                    id = "adm_${UUID.randomUUID().toString().take(8)}",
                    dateKey = targetDate,
                    topic = topic.ifBlank { "দৈনিক কুইজ" },
                    question = qText.take(260),
                    options = opts.take(4),
                    correctIndex = correctIdx.coerceIn(0, opts.take(4).lastIndex),
                    explanation = expl.ifBlank { "মাশাআল্লাহ! সঠিক উত্তর যাচাই করে শিখে নিন।" }.take(400),
                    createdBy = createdBy
                )
            }
        }
        return parsed
    }
}

/**
 * Developer/Admin-only Quiz Publisher & User Submissions Manager.
 * Strictly gated behind DEVELOPER_EMAIL (irimranraza2006@gmail.com).
 */
@Composable
fun AdminQuizManagerDialog(
    adminEmail: String,
    analyticsRepository: SheetAnalyticsRepository,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Publish Quiz, 1 = User Submissions & Ranks
    var publishedQuizzes by remember { mutableStateOf<List<AdminQuizItem>>(emptyList()) }
    var submissions by remember { mutableStateOf<List<QuizSubmissionItem>>(emptyList()) }
    var isLoadingList by remember { mutableStateOf(false) }
    var isPublishing by remember { mutableStateOf(false) }

    // Form fields
    var questionText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIndex by remember { mutableIntStateOf(0) }
    var explanationText by remember { mutableStateOf("") }
    val defaultTopic = when (lang) {
        AppLanguage.URDU -> "روزانہ کوئز"
        AppLanguage.ENGLISH -> "Daily Quiz"
        AppLanguage.BANGLA -> "দৈনিক কুইজ"
    }
    var topicText by remember(lang) { mutableStateOf(defaultTopic) }
    var dateKey by remember { mutableStateOf(DailyQuizEngine.todayDateKey()) }
    var isBulkMode by remember { mutableStateOf(false) }
    var bulkRawText by remember { mutableStateOf("") }
    var bulkSpreadDaily by remember { mutableStateOf(true) }
    val parsedBulkItems = remember(bulkRawText, topicText, dateKey, bulkSpreadDaily, adminEmail) {
        AdminBulkQuizParser.parse(
            raw = bulkRawText,
            topic = topicText.trim().ifBlank { defaultTopic },
            startDateKey = dateKey.trim().ifBlank { DailyQuizEngine.todayDateKey() },
            spreadDaily = bulkSpreadDaily,
            createdBy = adminEmail
        )
    }

    fun reloadAll() {
        scope.launch {
            isLoadingList = true
            publishedQuizzes = analyticsRepository.fetchAdminQuizzes()
            submissions = analyticsRepository.fetchQuizSubmissions(adminEmail)
            isLoadingList = false
        }
    }

    LaunchedEffect(Unit) { reloadAll() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)

        Surface(
            color = colors.bgBottom,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .testTag("admin_quiz_manager_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Surface(
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("admin_quiz_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = colors.titleText)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "ایڈمن کوئز مینیجر"
                                        AppLanguage.ENGLISH -> "Admin Quiz Manager"
                                        AppLanguage.BANGLA -> "অ্যাডমিন কুইজ ম্যানেজার"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.titleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = adminEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { reloadAll() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("admin_quiz_refresh_btn")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = colors.primaryAccent)
                        }
                    }
                }

                // 2 Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(
                            0,
                            when (lang) {
                                AppLanguage.URDU -> "کوئز شائع کریں"
                                AppLanguage.ENGLISH -> "Publish & List"
                                AppLanguage.BANGLA -> "কুইজ দিন ও তালিকা"
                            },
                            Icons.Filled.Quiz
                        ),
                        Triple(
                            1,
                            when (lang) {
                                AppLanguage.URDU -> "جوابات و رینک (${formatDigits(submissions.size, lang)})"
                                AppLanguage.ENGLISH -> "Answers & Ranks (${submissions.size})"
                                AppLanguage.BANGLA -> "উত্তর ও র‍্যাংক (${formatDigits(submissions.size, lang)})"
                            },
                            Icons.Filled.Leaderboard
                        )
                    ).forEach { (idx, label, icon) ->
                        val active = activeTab == idx
                        Surface(
                            onClick = { activeTab = idx },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) colors.primaryAccent else colors.glassSurfaceStrong,
                            border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_quiz_tab_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = null,
                                    tint = if (active) colors.primaryAccent.contrastOnAccent() else colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    color = if (active) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (activeTab == 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 18.dp,
                            strongSurface = true,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "نیا روزانہ کوئز شائع کریں"
                                        AppLanguage.ENGLISH -> "Publish New Daily Quiz"
                                        AppLanguage.BANGLA -> "নতুন দৈনিক কুইজ প্রকাশ করুন"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.primaryAccent
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = dateKey,
                                        onValueChange = { dateKey = it.take(10) },
                                        label = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.URDU -> "تاریخ (yyyy-MM-dd)"
                                                    AppLanguage.ENGLISH -> "Date (yyyy-MM-dd)"
                                                    AppLanguage.BANGLA -> "তারিখ (yyyy-MM-dd)"
                                                }
                                            )
                                        },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = topicText,
                                        onValueChange = { topicText = it.take(28) },
                                        label = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.URDU -> "موضوع"
                                                    AppLanguage.ENGLISH -> "Topic"
                                                    AppLanguage.BANGLA -> "বিষয়"
                                                }
                                            )
                                        },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                // Quick Date Presets
                                val datePresets = remember(lang) {
                                    listOf(
                                        0 to when (lang) {
                                            AppLanguage.URDU -> "آج"
                                            AppLanguage.ENGLISH -> "Today"
                                            AppLanguage.BANGLA -> "আজ"
                                        },
                                        1 to when (lang) {
                                            AppLanguage.URDU -> "کل"
                                            AppLanguage.ENGLISH -> "Tomorrow"
                                            AppLanguage.BANGLA -> "আগামীকাল"
                                        },
                                        2 to when (lang) {
                                            AppLanguage.URDU -> "+2 دن"
                                            AppLanguage.ENGLISH -> "+2d"
                                            AppLanguage.BANGLA -> "+২ দিন"
                                        },
                                        3 to when (lang) {
                                            AppLanguage.URDU -> "+3 دن"
                                            AppLanguage.ENGLISH -> "+3d"
                                            AppLanguage.BANGLA -> "+৩ দিন"
                                        },
                                        7 to when (lang) {
                                            AppLanguage.URDU -> "+7 دن"
                                            AppLanguage.ENGLISH -> "+7d"
                                            AppLanguage.BANGLA -> "+৭ দিন"
                                        }
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    datePresets.forEach { (offset, label) ->
                                        val targetKey = AdminBulkQuizParser.offsetDateKey(DailyQuizEngine.todayDateKey(), offset)
                                        val selected = dateKey == targetKey
                                        Surface(
                                            onClick = { dateKey = targetKey },
                                            shape = CircleShape,
                                            color = if (selected) colors.primaryAccent else colors.glassSurface,
                                            border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_quiz_date_preset_$offset")
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                Text(
                                                    text = label,
                                                    color = if (selected) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Single vs Bulk Import Mode Toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        false to when (lang) {
                                            AppLanguage.URDU -> "واحد سوال"
                                            AppLanguage.ENGLISH -> "Single Question"
                                            AppLanguage.BANGLA -> "একক প্রশ্ন"
                                        },
                                        true to when (lang) {
                                            AppLanguage.URDU -> "بلک امپورٹ"
                                            AppLanguage.ENGLISH -> "Bulk Paste Import"
                                            AppLanguage.BANGLA -> "বাল্ক পেস্ট ইম্পোর্ট"
                                        }
                                    ).forEach { (bulk, label) ->
                                        val active = isBulkMode == bulk
                                        Surface(
                                            onClick = { isBulkMode = bulk },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (active) colors.secondaryAccent else colors.glassSurface,
                                            border = BorderStroke(1.dp, if (active) colors.secondaryAccent else colors.glassBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag(if (bulk) "admin_quiz_mode_bulk" else "admin_quiz_mode_single")
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                                Text(
                                                    text = label,
                                                    color = if (active) colors.secondaryAccent.contrastOnAccent() else colors.titleText,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                if (isBulkMode) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "فارمیٹ: خالی سطر سے ہر سوال الگ کریں:\nسوال...\nA) ...\nB) ...\nC) ...\nD) ...\nجواب: A\nوضاحت: ..."
                                            AppLanguage.ENGLISH -> "Format (separate questions with blank line):\nQuestion?\nA) Option 1\nB) Option 2\nC) Option 3\nD) Option 4\nAns: A\nExp: Source/explanation"
                                            AppLanguage.BANGLA -> "ফরম্যাট (প্রতিটি প্রশ্নের মাঝে এক লাইন ফাঁকা রাখুন):\nপ্রশ্ন...\nA) অপশন ১\nB) অপশন ২\nC) অপশন ৩\nD) অপশন ৪\nউত্তর: A\nব্যাখ্যা: দলীল বা সূত্র"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText
                                    )
                                    OutlinedTextField(
                                        value = bulkRawText,
                                        onValueChange = { bulkRawText = it },
                                        label = {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.URDU -> "یہاں متعدد سوالات پیسٹ کریں"
                                                    AppLanguage.ENGLISH -> "Paste multiple quiz questions here"
                                                    AppLanguage.BANGLA -> "এখানে একসাথে একাধিক কুইজ প্রশ্ন পেস্ট করুন"
                                                }
                                            )
                                        },
                                        minLines = 5,
                                        maxLines = 10,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_quiz_bulk_input")
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf(
                                            true to when (lang) {
                                                AppLanguage.URDU -> "روزانہ 1 سوال شیڈول"
                                                AppLanguage.ENGLISH -> "Schedule 1 per day"
                                                AppLanguage.BANGLA -> "প্রতিদিন ১টি করে সূচি"
                                            },
                                            false to when (lang) {
                                                AppLanguage.URDU -> "سب ایک ہی تاریخ میں"
                                                AppLanguage.ENGLISH -> "All on same date"
                                                AppLanguage.BANGLA -> "সবগুলো একই তারিখে"
                                            }
                                        ).forEach { (spread, label) ->
                                            val sel = bulkSpreadDaily == spread
                                            Surface(
                                                onClick = { bulkSpreadDaily = spread },
                                                shape = CircleShape,
                                                color = if (sel) colors.primaryAccent else colors.glassSurface,
                                                border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                    Text(
                                                        text = label,
                                                        color = if (sel) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (parsedBulkItems.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.doneAccent.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "شناخت شدہ سوالات: ${formatDigits(parsedBulkItems.size, lang)} (${parsedBulkItems.first().dateKey} سے)"
                                                    AppLanguage.ENGLISH -> "Ready to publish: ${parsedBulkItems.size} questions (starting ${parsedBulkItems.first().dateKey})"
                                                    AppLanguage.BANGLA -> "প্রস্তুত প্রশ্ন পাওয়া গেছে: ${formatDigits(parsedBulkItems.size, lang)}টি (${parsedBulkItems.first().dateKey} থেকে)"
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = colors.doneAccent,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            if (parsedBulkItems.isEmpty()) return@Button
                                            isPublishing = true
                                            scope.launch {
                                                var successCount = 0
                                                for (item in parsedBulkItems) {
                                                    if (analyticsRepository.publishAdminQuiz(adminEmail, item)) {
                                                        successCount++
                                                    }
                                                }
                                                isPublishing = false
                                                if (successCount > 0) {
                                                    bulkRawText = ""
                                                    onShowMessage(
                                                        when (lang) {
                                                            AppLanguage.URDU -> "${formatDigits(successCount, lang)} کوئز کامیابی سے شائع ہو گئے!"
                                                            AppLanguage.ENGLISH -> "Published $successCount/${parsedBulkItems.size} quizzes!"
                                                            AppLanguage.BANGLA -> "মোট ${formatDigits(successCount, lang)}টি কুইজ সফলভাবে প্রকাশিত হয়েছে!"
                                                        }
                                                    )
                                                    reloadAll()
                                                } else {
                                                    onShowMessage(
                                                        when (lang) {
                                                            AppLanguage.URDU -> "شائع کرنا ناکام رہا — Apps Script چیک کریں۔"
                                                            AppLanguage.ENGLISH -> "Bulk publish failed — check Apps Script."
                                                            AppLanguage.BANGLA -> "বাল্ক প্রকাশ ব্যর্থ হয়েছে — Apps Script চেক করুন।"
                                                        }
                                                    )
                                                }
                                            }
                                        },
                                        enabled = !isPublishing && parsedBulkItems.isNotEmpty(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .testTag("admin_quiz_bulk_publish_btn")
                                    ) {
                                        if (isPublishing) {
                                            CircularProgressIndicator(color = colors.primaryAccent.contrastOnAccent(), strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                        } else {
                                            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = colors.primaryAccent.contrastOnAccent(), modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                when (lang) {
                                                    AppLanguage.URDU -> "سب شائع کریں (${formatDigits(parsedBulkItems.size, lang)})"
                                                    AppLanguage.ENGLISH -> "Publish All (${parsedBulkItems.size})"
                                                    AppLanguage.BANGLA -> "সবগুলো প্রকাশ করুন (${formatDigits(parsedBulkItems.size, lang)}টি)"
                                                },
                                                color = colors.primaryAccent.contrastOnAccent(),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                } else {
                                OutlinedTextField(
                                    value = questionText,
                                    onValueChange = { questionText = it.take(260) },
                                    label = {
                                        Text(
                                            when (lang) {
                                                AppLanguage.URDU -> "سوال لکھیں"
                                                AppLanguage.ENGLISH -> "Enter question"
                                                AppLanguage.BANGLA -> "প্রশ্ন লিখুন"
                                            }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_quiz_question_input")
                                )
                                val optionLabels = when (lang) {
                                    AppLanguage.URDU -> listOf("آپشن 1", "آپشن 2", "آپشن 3 (اختیاری)", "آپشن 4 (اختیاری)")
                                    AppLanguage.ENGLISH -> listOf("Option 1", "Option 2", "Option 3 (Optional)", "Option 4 (Optional)")
                                    AppLanguage.BANGLA -> listOf("অপশন ১", "অপশন ২", "অপশন ৩ (ঐচ্ছিক)", "অপশন ৪ (ঐচ্ছিক)")
                                }
                                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text(optionLabels[0]) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text(optionLabels[1]) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text(optionLabels[2]) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text(optionLabels[3]) }, singleLine = true, modifier = Modifier.fillMaxWidth())

                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "درست جواب منتخب کریں:"
                                        AppLanguage.ENGLISH -> "Select the correct answer:"
                                        AppLanguage.BANGLA -> "সঠিক উত্তর নির্বাচন করুন:"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.titleText
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val choiceChips = when (lang) {
                                        AppLanguage.URDU -> listOf("آپشن 1", "آپشن 2", "آپشن 3", "آپشن 4")
                                        AppLanguage.ENGLISH -> listOf("Option 1", "Option 2", "Option 3", "Option 4")
                                        AppLanguage.BANGLA -> listOf("অপশন ১", "অপশন ২", "অপশন ৩", "অপশন ৪")
                                    }
                                    choiceChips.forEachIndexed { idx, lbl ->
                                        val selected = correctIndex == idx
                                        Surface(
                                            onClick = { correctIndex = idx },
                                            shape = CircleShape,
                                            color = if (selected) colors.doneAccent else colors.glassSurface,
                                            border = BorderStroke(1.dp, if (selected) colors.doneAccent else colors.glassBorder),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                Text(
                                                    text = lbl,
                                                    color = if (selected) colors.doneAccent.contrastOnAccent() else colors.titleText,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = explanationText,
                                    onValueChange = { explanationText = it.take(400) },
                                    label = {
                                        Text(
                                            when (lang) {
                                                AppLanguage.URDU -> "وضاحت اور دلیل (جواب کے بعد نظر آئے گی)"
                                                AppLanguage.ENGLISH -> "Explanation & source (shown after answering)"
                                                AppLanguage.BANGLA -> "ব্যাখ্যা ও দলীল (উত্তরের পর দেখাবে)"
                                            }
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        val options = listOf(optA, optB, optC, optD)
                                            .map { it.trim() }
                                            .filter { it.isNotEmpty() }
                                        if (questionText.isBlank() || options.size < 2) {
                                            onShowMessage(
                                                when (lang) {
                                                    AppLanguage.URDU -> "کم از کم سوال اور 2 آپشن درج کریں"
                                                    AppLanguage.ENGLISH -> "Enter a question and at least 2 options"
                                                    AppLanguage.BANGLA -> "অন্তত প্রশ্ন ও ২টি অপশন দিন"
                                                }
                                            )
                                            return@Button
                                        }
                                        isPublishing = true
                                        val newItem = AdminQuizItem(
                                            id = "adm_${UUID.randomUUID().toString().take(8)}",
                                            dateKey = dateKey.trim().ifBlank { DailyQuizEngine.todayDateKey() },
                                            topic = topicText.trim().ifBlank { defaultTopic },
                                            question = questionText.trim(),
                                            options = options,
                                            correctIndex = correctIndex.coerceIn(0, options.lastIndex),
                                            explanation = explanationText.trim().ifBlank {
                                                when (lang) {
                                                    AppLanguage.URDU -> "مَا شَاءَ اللّٰهُ! درست جواب کی تصدیق کر کے سیکھیں۔"
                                                    AppLanguage.ENGLISH -> "Ma Sha Allah! Review the verified answer to learn."
                                                    AppLanguage.BANGLA -> "মাশাআল্লাহ! সঠিক উত্তর যাচাই করে শিখে নিন।"
                                                }
                                            },
                                            createdBy = adminEmail
                                        )
                                        scope.launch {
                                            val ok = analyticsRepository.publishAdminQuiz(adminEmail, newItem)
                                            isPublishing = false
                                            if (ok) {
                                                questionText = ""
                                                optA = ""
                                                optB = ""
                                                optC = ""
                                                optD = ""
                                                explanationText = ""
                                                correctIndex = 0
                                                onShowMessage(
                                                    when (lang) {
                                                        AppLanguage.URDU -> "کوئز کامیابی سے شائع ہو گیا! سب صارفین دیکھ سکتے ہیں۔"
                                                        AppLanguage.ENGLISH -> "Quiz published! All users can see it now."
                                                        AppLanguage.BANGLA -> "কুইজ সফলভাবে প্রকাশিত হয়েছে! সব ইউজার এখন দেখতে পারবেন।"
                                                    }
                                                )
                                                reloadAll()
                                            } else {
                                                onShowMessage(
                                                    when (lang) {
                                                        AppLanguage.URDU -> "کوئز شائع نہ ہو سکا — Apps Script اپڈیٹ کر کے Deploy کریں۔"
                                                        AppLanguage.ENGLISH -> "Could not publish quiz — update and redeploy Apps Script."
                                                        AppLanguage.BANGLA -> "কুইজ প্রকাশ করা যায়নি — docs/google_apps_script_upgrade.gs আপডেট করে Deploy করুন।"
                                                    }
                                                )
                                            }
                                        }
                                    },
                                    enabled = !isPublishing,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("admin_quiz_publish_btn")
                                ) {
                                    if (isPublishing) {
                                        CircularProgressIndicator(color = colors.primaryAccent.contrastOnAccent(), strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                    } else {
                                        Icon(Icons.Filled.AddCircle, contentDescription = null, tint = colors.primaryAccent.contrastOnAccent(), modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            when (lang) {
                                                AppLanguage.URDU -> "لائیو کوئز شائع کریں"
                                                AppLanguage.ENGLISH -> "Publish Live Quiz"
                                                AppLanguage.BANGLA -> "লাইভ কুইজ প্রকাশ করুন"
                                            },
                                            color = colors.primaryAccent.contrastOnAccent(),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                }
                            }
                        }

                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "شائع شدہ کوئزز (${formatDigits(publishedQuizzes.size, lang)})"
                                AppLanguage.ENGLISH -> "Published Quizzes (${publishedQuizzes.size})"
                                AppLanguage.BANGLA -> "প্রকাশিত কুইজসমূহ (${formatDigits(publishedQuizzes.size, lang)})"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText
                        )

                        if (isLoadingList && publishedQuizzes.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = colors.primaryAccent)
                            }
                        } else if (publishedQuizzes.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.glassSurfaceStrong,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "ابھی کوئی کسٹم کوئز شائع نہیں ہوا۔ اوپر والے فارم سے آج کا کوئز شائع کریں۔"
                                        AppLanguage.ENGLISH -> "No custom quiz published yet. Publish today's quiz using the form above."
                                        AppLanguage.BANGLA -> "এখনো কোনো কাস্টম কুইজ প্রকাশিত হয়নি। উপরের ফর্ম থেকে আজকের কুইজ প্রকাশ করুন।"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            publishedQuizzes.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = "${item.dateKey} • ${item.topic}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.secondaryAccent
                                            )
                                            Text(
                                                text = item.question,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = colors.titleText
                                            )
                                            val ans = item.options.getOrNull(item.correctIndex).orEmpty()
                                            if (ans.isNotBlank()) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.doneAccent, modifier = Modifier.size(14.dp))
                                                    Text(
                                                        when (lang) {
                                                            AppLanguage.URDU -> "درست: $ans"
                                                            AppLanguage.ENGLISH -> "Correct: $ans"
                                                            AppLanguage.BANGLA -> "সঠিক: $ans"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.doneAccent
                                                    )
                                                }
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    val deleted = analyticsRepository.deleteAdminQuiz(adminEmail, item.id)
                                                    if (deleted) {
                                                        onShowMessage(
                                                            when (lang) {
                                                                AppLanguage.URDU -> "کوئز حذف کر دیا گیا"
                                                                AppLanguage.ENGLISH -> "Quiz deleted"
                                                                AppLanguage.BANGLA -> "কুইজ মুছে ফেলা হয়েছে"
                                                            }
                                                        )
                                                        reloadAll()
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFB91C1C))
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                } else {
                    // Submissions & Ranks Tab
                    if (isLoadingList && submissions.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = colors.primaryAccent)
                        }
                    } else if (submissions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "ابھی کسی صارف نے کوئز جمع نہیں کرایا۔"
                                        AppLanguage.ENGLISH -> "No user has submitted a quiz yet."
                                        AppLanguage.BANGLA -> "এখনো কোনো ইউজার কুইজ জমা দেননি।"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.mutedText
                                )
                                OutlinedButton(onClick = { reloadAll() }, modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "ریفریش کریں"
                                            AppLanguage.ENGLISH -> "Refresh"
                                            AppLanguage.BANGLA -> "রিফ্রেশ করুন"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(submissions, key = { "${it.timestamp}_${it.email}_${it.quizDate}" }) { row ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = row.name,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = colors.titleText,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = colors.doneAccent.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = "${formatDigits(row.score, lang)} / ${formatDigits(row.totalQuestions, lang)}",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.doneAccent,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = buildString {
                                                val dateLbl = when (lang) {
                                                    AppLanguage.URDU -> "تاریخ"
                                                    AppLanguage.ENGLISH -> "Date"
                                                    AppLanguage.BANGLA -> "তারিখ"
                                                }
                                                if (row.quizDate.isNotBlank()) append("$dateLbl: ${row.quizDate}")
                                                if (row.districtThana.isNotBlank()) append(" • ${row.districtThana}")
                                                if (row.email.isNotBlank()) append("\n${row.email}")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
                                        if (row.answersSummary.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = colors.primaryAccent.copy(alpha = 0.08f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.URDU -> "جوابات: ${row.answersSummary}"
                                                        AppLanguage.ENGLISH -> "Answers: ${row.answersSummary}"
                                                        AppLanguage.BANGLA -> "উত্তর: ${row.answersSummary}"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.bodyText,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
