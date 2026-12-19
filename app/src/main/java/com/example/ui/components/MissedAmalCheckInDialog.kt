package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AppLanguage
import com.example.data.model.MissedReasonType
import com.example.data.model.UserGenderMode
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MissedAmalCheckInDialog(
    displayName: String,
    language: AppLanguage,
    genderMode: UserGenderMode,
    safarModeAlreadyOn: Boolean,
    onSubmitReason: (reason: MissedReasonType, note: String) -> Unit,
    onEnableSafarMode: () -> Unit,
    onOpenQuickDhikr: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    var selectedReason by remember { mutableStateOf<MissedReasonType?>(null) }
    var note by remember { mutableStateOf("") }
    var submittedReason by remember { mutableStateOf<MissedReasonType?>(null) }

    val availableReasons = remember(genderMode) {
        MissedReasonType.entries.filter { reason ->
            if (reason == MissedReasonType.EXCUSE) genderMode == UserGenderMode.FEMALE else true
        }
    }

    val safeName = displayName.trim().ifBlank {
        when (language) {
            AppLanguage.BANGLA -> if (genderMode == UserGenderMode.FEMALE) "আপু" else "ভাই"
            AppLanguage.URDU -> if (genderMode == UserGenderMode.FEMALE) "بہن" else "بھائی"
            AppLanguage.ENGLISH -> if (genderMode == UserGenderMode.FEMALE) "Sister" else "Brother"
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("missed_amal_checkin_dialog"),
            cornerRadius = 26.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.40f),
            contentPadding = PaddingValues(20.dp)
        ) {
            AnimatedContent(
                targetState = submittedReason,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "checkin_reaction_transition"
            ) { reaction ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (reaction == null) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                            modifier = Modifier.size(52.dp)
                        ) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "গত ২ দিন আপনাকে মিস করলাম, $safeName"
                                AppLanguage.URDU -> "پچھلے ۲ دن آپ کی کمی محسوس ہوئی، $safeName"
                                AppLanguage.ENGLISH -> "We missed you over the last 2 days, $safeName"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "কোনো চাপ নেই—আল্লাহ তা'আলা বান্দার নিয়ত দেখেন। চাইলে জানাতে পারেন কেন আমল করা হয়নি, আমরা সহজ উপায় সাজিয়ে দেব।"
                                AppLanguage.URDU -> "کوئی دباؤ نہیں—اللہ نیت دیکھتا ہے۔ چاہیں تو وجہ بتائیں تاکہ ہم آپ کے لیے آسانی پیدا کر سکیں۔"
                                AppLanguage.ENGLISH -> "No pressure at all. Feel free to share why so we can suggest something light and supportive for you."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText,
                            textAlign = TextAlign.Center
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableReasons.forEach { reason ->
                                val selected = selectedReason == reason
                                Surface(
                                    onClick = { selectedReason = reason },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        colors.primaryAccent
                                    } else {
                                        colors.glassSurface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) colors.primaryAccent else colors.glassBorder
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("checkin_reason_${reason.key}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = reason.label(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color.White else colors.titleText,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        if (selectedReason != null) {
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it.take(120) },
                                label = {
                                    Text(
                                        when (language) {
                                            AppLanguage.BANGLA -> "ছোট নোট (ঐচ্ছিক)"
                                            AppLanguage.URDU -> "مختصر نوٹ (اختیاری)"
                                            AppLanguage.ENGLISH -> "Short note (optional)"
                                        }
                                    )
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.primaryAccent,
                                    unfocusedBorderColor = colors.glassBorder,
                                    focusedTextColor = colors.titleText,
                                    unfocusedTextColor = colors.titleText
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkin_note_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("checkin_not_now_btn")
                            ) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "এখন না"
                                        AppLanguage.URDU -> "ابھی نہیں"
                                        AppLanguage.ENGLISH -> "Not now"
                                    },
                                    color = colors.mutedText
                                )
                            }
                            Button(
                                onClick = {
                                    val chosen = selectedReason ?: return@Button
                                    onSubmitReason(chosen, note)
                                    submittedReason = chosen
                                },
                                enabled = selectedReason != null,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("checkin_submit_btn")
                            ) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "জানান ও পরামর্শ দেখুন"
                                        AppLanguage.URDU -> "محفوظ کریں"
                                        AppLanguage.ENGLISH -> "Save & View Tip"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        val icon = when (reaction) {
                            MissedReasonType.SICK -> Icons.Filled.Healing
                            MissedReasonType.TRAVEL -> Icons.Filled.Flight
                            MissedReasonType.EXCUSE -> Icons.Filled.Spa
                            MissedReasonType.BUSY -> Icons.Filled.Schedule
                            else -> Icons.Filled.SelfImprovement
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.doneAccent.copy(alpha = 0.16f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = colors.doneAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Text(
                            text = when (reaction) {
                                MissedReasonType.SICK -> "আল্লাহ আপনাকে দ্রুত পূর্ণ শিফা দান করুন"
                                MissedReasonType.TRAVEL -> "নিরাপদ সফর ও কবুলিয়াত কামনা করছি"
                                MissedReasonType.EXCUSE -> "আল্লাহ আপনার ইবাদতের নিয়ত কবুল করুন"
                                MissedReasonType.BUSY -> "ব্যস্ততার মাঝেও মাত্র ২ মিনিটের আমল যথেষ্ট"
                                MissedReasonType.FORGOT -> "আজ ছোট্ট করে আবার শুরু করি"
                                MissedReasonType.OTHER -> "আপনার ধারাবাহিকতা আবার ফিরে আসবে، إِنْ شَاءَ اللّٰهُ"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        when (reaction) {
                            MissedReasonType.SICK -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "اللّٰهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَأْسَ اشْفِهِ وَأَنْتَ الشَّافِي",
                                            fontFamily = fonts.arabic,
                                            fontSize = 20.sp,
                                            color = colors.titleText,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 32.sp
                                        )
                                        Text(
                                            text = "অর্থ: হে আল্লাহ! মানুষের রব, রোগ দূর করুন এবং আরোগ্য দান করুন; আপনিই আরোগ্যদাতা।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            MissedReasonType.TRAVEL -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ",
                                            fontFamily = fonts.arabic,
                                            fontSize = 20.sp,
                                            color = colors.titleText,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 32.sp
                                        )
                                        Text(
                                            text = "অর্থ: পবিত্র সেই সত্তা যিনি এটিকে আমাদের অধীন করেছেন; আমরা নিজেরা একে বশীভূত করতে পারতাম না।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                if (!safarModeAlreadyOn) {
                                    OutlinedButton(
                                        onClick = {
                                            onEnableSafarMode()
                                            onDismiss()
                                        },
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, colors.primaryAccent),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("checkin_enable_safar_btn")
                                    ) {
                                        Text(
                                            text = "এক ট্যাপে সফর মোড চালু করুন",
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            MissedReasonType.EXCUSE -> {
                                Text(
                                    text = "আপনার ব্যক্তিগত বিরতি গোপনে সংরক্ষিত হয়েছে। এই দিনগুলোতে স্ট্রিক ভাঙবে না এবং চাইলে নামায ছাড়া সহজ যিকির ও দরূদ শরীফ পড়তে পারেন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.bodyText,
                                    textAlign = TextAlign.Center
                                )
                            }
                            else -> {
                                Text(
                                    text = "আজকে শুধু ৩ বার দরূদ শরীফ, ৩৩ বার سُبْحَانَ اللّٰهِ ও ছোট্ট নেক আমলের হিসাব দিয়েই নতুনভাবে শুরু করুন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.bodyText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (reaction == MissedReasonType.BUSY || reaction == MissedReasonType.FORGOT || reaction == MissedReasonType.EXCUSE) {
                                OutlinedButton(
                                    onClick = {
                                        onDismiss()
                                        onOpenQuickDhikr()
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("checkin_quick_dhikr_btn")
                                ) {
                                    Text("২ মিনিটের যিকির", color = colors.primaryAccent, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Button(
                                onClick = onDismiss,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("checkin_done_btn")
                            ) {
                                Text("جَزَاكَ اللّٰهُ خَيْرًا", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
