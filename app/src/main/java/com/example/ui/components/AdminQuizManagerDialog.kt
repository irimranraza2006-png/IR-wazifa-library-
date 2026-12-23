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
import com.example.util.AdminQuizItem
import com.example.util.DailyQuizEngine
import com.example.util.QuizSubmissionItem
import kotlinx.coroutines.launch
import java.util.UUID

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
                                    tint = if (active) Color.White else colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    color = if (active) Color.White else colors.titleText,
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
                                                    color = if (selected) Color.White else colors.titleText,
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
                                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                    } else {
                                        Icon(Icons.Filled.AddCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            when (lang) {
                                                AppLanguage.URDU -> "لائیو کوئز شائع کریں"
                                                AppLanguage.ENGLISH -> "Publish Live Quiz"
                                                AppLanguage.BANGLA -> "লাইভ কুইজ প্রকাশ করুন"
                                            },
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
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
