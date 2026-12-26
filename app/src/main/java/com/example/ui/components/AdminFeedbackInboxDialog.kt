package com.example.ui.components

import com.example.ui.theme.contrastOnAccent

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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.repository.AdminFeedbackItem
import com.example.data.repository.SheetAnalyticsRepository
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.ClipboardHelper
import kotlinx.coroutines.launch

/**
 * Developer/Admin-only Inbox for reading user ratings, general feedback,
 * and inline Book/Hadith typo & source error reports.
 */
@Composable
fun AdminFeedbackInboxDialog(
    adminEmail: String,
    analyticsRepository: SheetAnalyticsRepository,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var items by remember { mutableStateOf<List<AdminFeedbackItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var filterMode by remember { mutableIntStateOf(0) } // 0 = All, 1 = Book Error Reports, 2 = Ratings/Feedback

    fun reload() {
        scope.launch {
            isLoading = true
            items = analyticsRepository.fetchAdminFeedbackAndReports(adminEmail)
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { reload() }

    val errorReportsCount = remember(items) { items.count { it.type == "book_error" } }
    val feedbackCount = remember(items) { items.count { it.type != "book_error" } }
    val visibleItems = remember(items, filterMode) {
        when (filterMode) {
            1 -> items.filter { it.type == "book_error" }
            2 -> items.filter { it.type != "book_error" }
            else -> items
        }
    }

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
                .testTag("admin_feedback_inbox_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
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
                                .testTag("admin_inbox_back_btn")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.titleText
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "فیڈبیک اور غلطی رپورٹ انباکس"
                                        AppLanguage.ENGLISH -> "Feedback & Error Reports Inbox"
                                        AppLanguage.BANGLA -> "মতামত ও ভুল রিপোর্ট ইনবক্স"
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
                            onClick = { reload() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("admin_inbox_refresh_btn")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = colors.primaryAccent)
                        }
                    }
                }

                // Filter Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to when (lang) {
                            AppLanguage.URDU -> "سب (${formatDigits(items.size, lang)})"
                            AppLanguage.ENGLISH -> "All (${items.size})"
                            AppLanguage.BANGLA -> "সব (${formatDigits(items.size, lang)})"
                        },
                        1 to when (lang) {
                            AppLanguage.URDU -> "کتاب غلطی (${formatDigits(errorReportsCount, lang)})"
                            AppLanguage.ENGLISH -> "Book Errors (${errorReportsCount})"
                            AppLanguage.BANGLA -> "ভুল রিপোর্ট (${formatDigits(errorReportsCount, lang)})"
                        },
                        2 to when (lang) {
                            AppLanguage.URDU -> "رائے و ریٹنگ (${formatDigits(feedbackCount, lang)})"
                            AppLanguage.ENGLISH -> "Feedback (${feedbackCount})"
                            AppLanguage.BANGLA -> "মতামত (${formatDigits(feedbackCount, lang)})"
                        }
                    ).forEach { (idx, label) ->
                        val active = filterMode == idx
                        Surface(
                            onClick = { filterMode = idx },
                            shape = CircleShape,
                            color = if (active) colors.primaryAccent else colors.glassSurfaceStrong,
                            border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_inbox_filter_$idx")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                when {
                    isLoading && items.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = colors.primaryAccent)
                        }
                    }
                    visibleItems.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Feedback,
                                    contentDescription = null,
                                    tint = colors.mutedText,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "ابھی کوئی فیڈبیک یا غلطی رپورٹ موجود نہیں۔"
                                        AppLanguage.ENGLISH -> "No feedback or book error reports yet."
                                        AppLanguage.BANGLA -> "এখনো কোনো মতামত বা কিতাবের ভুল রিপোর্ট জমা হয়নি।"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.mutedText
                                )
                                OutlinedButton(
                                    onClick = { reload() },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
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
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(visibleItems, key = { it.id }) { report ->
                                val isErr = report.type == "book_error"
                                val badgeColor = if (isErr) Color(0xFFD97706) else colors.primaryAccent
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = badgeColor.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isErr) Icons.Filled.Flag else Icons.Filled.Star,
                                                        contentDescription = null,
                                                        tint = badgeColor,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = report.category,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = badgeColor,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.weight(1f))
                                            if (report.rating > 0) {
                                                Text(
                                                    text = "${"★".repeat(report.rating.coerceIn(1, 5))} (${formatDigits(report.rating, lang)})",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color(0xFFD97706)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val copyStr = buildString {
                                                        appendLine("${report.category} • ${report.name}")
                                                        if (report.bookSource.isNotBlank()) appendLine("Source: ${report.bookSource}")
                                                        appendLine(report.comment)
                                                        if (report.timestamp.isNotBlank()) append(report.timestamp)
                                                    }
                                                    ClipboardHelper.copyText(context, copyStr)
                                                    onShowMessage(
                                                        when (lang) {
                                                            AppLanguage.URDU -> "رپورٹ کاپی ہو گئی"
                                                            AppLanguage.ENGLISH -> "Report copied"
                                                            AppLanguage.BANGLA -> "রিপোর্ট কপি হয়েছে"
                                                        }
                                                    )
                                                },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    Icons.Filled.ContentCopy,
                                                    contentDescription = "Copy report",
                                                    tint = colors.mutedText,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }

                                        if (report.bookSource.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = colors.secondaryAccent.copy(alpha = 0.10f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = report.bookSource,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.secondaryAccent,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = report.comment.ifBlank { "—" },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.titleText
                                        )

                                        Text(
                                            text = listOf(
                                                report.name,
                                                report.locationOrStatus,
                                                report.timestamp,
                                                report.appVersion
                                            ).filter { it.isNotBlank() }.joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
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
