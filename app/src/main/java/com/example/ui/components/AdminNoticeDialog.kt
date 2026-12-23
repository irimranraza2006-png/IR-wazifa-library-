package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.repository.AdminNoticeItem
import com.example.data.repository.SheetAnalyticsRepository
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import kotlinx.coroutines.launch

@Composable
fun AdminNoticeManagerDialog(
    adminEmail: String,
    analyticsRepository: SheetAnalyticsRepository,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val scope = rememberCoroutineScope()

    var currentNotice by remember { mutableStateOf<AdminNoticeItem?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isBusy by remember { mutableStateOf(false) }

    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }
    val categories = remember(lang) {
        when (lang) {
            AppLanguage.URDU -> listOf("جمعہ ریمائنڈر", "خاص عمل", "عام نوٹس", "ایپ اپڈیٹ")
            AppLanguage.ENGLISH -> listOf("Jumu'ah Reminder", "Special Amal", "General Notice", "App Update")
            AppLanguage.BANGLA -> listOf("জুমা'র রিমাইন্ডার", "বিশেষ আমল", "সাধারণ নোটিশ", "অ্যাপ আপডেট")
        }
    }
    var selectedCategory by remember(categories) { mutableStateOf(categories.first()) }

    LaunchedEffect(Unit) {
        currentNotice = analyticsRepository.fetchActiveNotice()
        isLoading = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.glassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("admin_notice_manager_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "لائیو نوٹس اور ریمائنڈر"
                            AppLanguage.ENGLISH -> "Live Notice & Reminder"
                            AppLanguage.BANGLA -> "লাইভ নোটিশ ও রিমাইন্ডার"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.titleText,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("admin_notice_close_btn")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.titleText)
                    }
                }

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.primaryAccent, modifier = Modifier.size(28.dp))
                    }
                } else if (currentNotice != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.primaryAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "فی الحال فعال: ${currentNotice!!.category}"
                                        AppLanguage.ENGLISH -> "Currently active: ${currentNotice!!.category}"
                                        AppLanguage.BANGLA -> "বর্তমানে চালু: ${currentNotice!!.category}"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.primaryAccent
                                )
                                Text(
                                    text = currentNotice!!.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.titleText
                                )
                                Text(
                                    text = currentNotice!!.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.bodyText
                                )
                            }
                            IconButton(
                                enabled = !isBusy,
                                onClick = {
                                    scope.launch {
                                        isBusy = true
                                        val ok = analyticsRepository.clearAdminNotices(adminEmail)
                                        isBusy = false
                                        if (ok) {
                                            currentNotice = null
                                            onShowMessage(
                                                when (lang) {
                                                    AppLanguage.URDU -> "فعال نوٹس ہٹا دیا گیا ہے۔"
                                                    AppLanguage.ENGLISH -> "Active notice cleared."
                                                    AppLanguage.BANGLA -> "চালু থাকা নোটিশ সরিয়ে ফেলা হয়েছে।"
                                                }
                                            )
                                        } else {
                                            onShowMessage(
                                                when (lang) {
                                                    AppLanguage.URDU -> "نوٹس ہٹانا ناکام رہا۔ Apps Script چیک کریں۔"
                                                    AppLanguage.ENGLISH -> "Failed to clear notice. Check Apps Script update."
                                                    AppLanguage.BANGLA -> "নোটিশ সরাতে ব্যর্থ হয়েছে। Apps Script আপডেট করা আছে কিনা দেখুন।"
                                                }
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.size(48.dp).testTag("admin_notice_clear_btn")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Clear", tint = Color(0xFFDC2626))
                            }
                        }
                    }
                }

                // Category Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.take(2).forEach { cat ->
                        val active = selectedCategory == cat
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = CircleShape,
                            color = if (active) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else colors.titleText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.drop(2).forEach { cat ->
                        val active = selectedCategory == cat
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = CircleShape,
                            color = if (active) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else colors.titleText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it.take(100) },
                    label = {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "نوٹس کا عنوان"
                                AppLanguage.ENGLISH -> "Notice Title"
                                AppLanguage.BANGLA -> "নোটিশের শিরোনাম"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_notice_title_input")
                )

                OutlinedTextField(
                    value = bodyInput,
                    onValueChange = { bodyInput = it.take(500) },
                    label = {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "تفصیلی پیغام"
                                AppLanguage.ENGLISH -> "Detailed Message"
                                AppLanguage.BANGLA -> "বিস্তারিত বার্তা"
                            }
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("admin_notice_body_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "بند کریں"
                                AppLanguage.ENGLISH -> "Close"
                                AppLanguage.BANGLA -> "বন্ধ করুন"
                            }
                        )
                    }
                    Button(
                        enabled = !isBusy && titleInput.isNotBlank() && bodyInput.isNotBlank(),
                        onClick = {
                            scope.launch {
                                isBusy = true
                                val ok = analyticsRepository.publishAdminNotice(
                                    adminEmail = adminEmail,
                                    title = titleInput,
                                    body = bodyInput,
                                    category = selectedCategory
                                )
                                isBusy = false
                                if (ok) {
                                    currentNotice = AdminNoticeItem(
                                        id = "local_${System.currentTimeMillis()}",
                                        title = titleInput.trim(),
                                        body = bodyInput.trim(),
                                        category = selectedCategory
                                    )
                                    titleInput = ""
                                    bodyInput = ""
                                    onShowMessage(
                                        when (lang) {
                                            AppLanguage.URDU -> "تمام صارفین کی ہوم اسکرین پر لائیو نوٹس شائع ہو گیا!"
                                            AppLanguage.ENGLISH -> "Live notice published to all users' Home screens!"
                                            AppLanguage.BANGLA -> "সব ইউজারের হোম স্ক্রিনে লাইভ নোটিশ প্রকাশিত হয়েছে!"
                                        }
                                    )
                                } else {
                                    onShowMessage(
                                        when (lang) {
                                            AppLanguage.URDU -> "شائع کرنے میں ناکامی۔ انٹرنیٹ اور Apps Script چیک کریں۔"
                                            AppLanguage.ENGLISH -> "Publish failed. Check internet and Apps Script update."
                                            AppLanguage.BANGLA -> "প্রকাশ করতে ব্যর্থ। ইন্টারনেট ও Apps Script আপডেট চেক করুন।"
                                        }
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_notice_publish_btn")
                    ) {
                        Text(
                            when {
                                isBusy && lang == AppLanguage.URDU -> "بھیجا جا رہا ہے..."
                                isBusy && lang == AppLanguage.ENGLISH -> "Publishing..."
                                isBusy -> "পাঠানো হচ্ছে..."
                                lang == AppLanguage.URDU -> "شائع کریں"
                                lang == AppLanguage.ENGLISH -> "Publish"
                                else -> "প্রকাশ করুন"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
