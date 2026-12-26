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
import com.example.ui.theme.contrastOnAccent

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
                                    onClick = {
                                        selectedReason = reason
                                        onSubmitReason(reason, "")
                                        submittedReason = reason
                                    },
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
                                MissedReasonType.SICK -> when (language) {
                                    AppLanguage.URDU -> "اللہ آپ کو جلد اور مکمل شفا عطا فرمائے"
                                    AppLanguage.ENGLISH -> "May Allah grant you a swift and complete recovery"
                                    AppLanguage.BANGLA -> "আল্লাহ আপনাকে দ্রুত পূর্ণ শিফা দান করুন"
                                }
                                MissedReasonType.TRAVEL -> when (language) {
                                    AppLanguage.URDU -> "محفوظ سفر اور دعاؤں کی قبولیت کی تمنا ہے"
                                    AppLanguage.ENGLISH -> "Wishing you a safe journey and accepted prayers"
                                    AppLanguage.BANGLA -> "নিরাপদ সফর ও কবুলিয়াত কামনা করছি"
                                }
                                MissedReasonType.EXCUSE -> when (language) {
                                    AppLanguage.URDU -> "اللہ آپ کی عبادت کی نیت قبول فرمائے"
                                    AppLanguage.ENGLISH -> "May Allah accept your sincere intention"
                                    AppLanguage.BANGLA -> "আল্লাহ আপনার ইবাদতের নিয়ত কবুল করুন"
                                }
                                MissedReasonType.BUSY -> when (language) {
                                    AppLanguage.URDU -> "مصروفیت نہیں — نماز ہی دنیا و آخرت کی کامیابی کی کنجی ہے"
                                    AppLanguage.ENGLISH -> "Salah comes before work — it is the key to success in both worlds"
                                    AppLanguage.BANGLA -> "কাজের ব্যস্ততা নয় — নামাযই আমাদের দুনিয়া ও আখিরাতের সফলতার চাবিকাঠি"
                                }
                                MissedReasonType.FORGOT -> when (language) {
                                    AppLanguage.URDU -> "غفلت نہیں — توبہ اور قضا ادا کر کے نئے عزم سے آغاز کریں"
                                    AppLanguage.ENGLISH -> "Make tawbah, pray any missed Fard, and begin afresh"
                                    AppLanguage.BANGLA -> "অবহেলা নয় — তওবা ও কাযা আদায় করে নতুন উদ্যমে শুরু করুন"
                                }
                                MissedReasonType.OTHER -> when (language) {
                                    AppLanguage.URDU -> "کوئی بھی وجہ آپ کو اللہ کی عبادت سے دور نہ کرے"
                                    AppLanguage.ENGLISH -> "Let nothing keep you away from remembering Allah"
                                    AppLanguage.BANGLA -> "কোনো কারণই যেন আল্লাহর ইবাদত থেকে দূরে না রাখে"
                                }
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
                                            text = when (language) {
                                                AppLanguage.URDU -> "ترجمہ: اے اللہ! انسانوں کے رب، بیماری دور فرما دے اور شفا عطا فرما؛ تو ہی شفا دینے والا ہے۔"
                                                AppLanguage.ENGLISH -> "Meaning: O Allah, Lord of mankind, remove the illness and grant healing; You are the Healer."
                                                AppLanguage.BANGLA -> "অর্থ: হে আল্লাহ! মানুষের রব, রোগ দূর করুন এবং আরোগ্য দান করুন; আপনিই আরোগ্যদাতা।"
                                            },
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
                                            text = when (language) {
                                                AppLanguage.URDU -> "ترجمہ: پاک ہے وہ ذات جس نے اسے ہمارے تابع کر دیا، اور ہم اسے قابو میں لانے والے نہ تھے۔"
                                                AppLanguage.ENGLISH -> "Meaning: Glory be to Him who subjected this to us, and we could not have subdued it ourselves."
                                                AppLanguage.BANGLA -> "অর্থ: পবিত্র সেই সত্তা যিনি এটিকে আমাদের অধীন করেছেন; আমরা নিজেরা একে বশীভূত করতে পারতাম না।"
                                            },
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
                                            text = when (language) {
                                                AppLanguage.URDU -> "ایک ٹیپ میں سفر موڈ آن کریں"
                                                AppLanguage.ENGLISH -> "Enable Travel (Safar) Mode"
                                                AppLanguage.BANGLA -> "এক ট্যাপে সফর মোড চালু করুন"
                                            },
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            MissedReasonType.EXCUSE -> {
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU -> "آپ کا ذاتی وقفہ رازداری سے محفوظ ہو گیا ہے۔ ان دنوں میں آپ کا تسلسل (اسٹریک) نہیں ٹوٹے گا اور آپ ذکر و درود جاری رکھ سکتی ہیں۔"
                                        AppLanguage.ENGLISH -> "Your private pause has been saved securely. Your streak stays protected, and you may continue light dhikr and Durood."
                                        AppLanguage.BANGLA -> "আপনার ব্যক্তিগত বিরতি গোপনে সংরক্ষিত হয়েছে। এই দিনগুলোতে স্ট্রিক ভাঙবে না এবং চাইলে নামায ছাড়া সহজ যিকির ও দরূদ শরীফ পড়তে পারেন।"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.bodyText,
                                    textAlign = TextAlign.Center
                                )
                            }
                            MissedReasonType.BUSY -> {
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
                                            text = "أَقِمِ الصَّلَاةَ لِذِكْرِي",
                                            fontFamily = fonts.arabic,
                                            fontSize = 20.sp,
                                            color = colors.titleText,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 30.sp
                                        )
                                        Text(
                                            text = when (language) {
                                                AppLanguage.URDU -> "“میری یاد کے لیے نماز قائم کرو۔” (سورۃ طٰہٰ: 14)\n\nکام اور کاروبار سے بڑھ کر نماز اہم ہے۔ جو نماز کو ترجیح دیتا ہے، اللہ اس کے وقت اور کام میں برکت دیتا ہے۔ فوت شدہ فرض کی توبہ و قضا کریں۔"
                                                AppLanguage.ENGLISH -> "“Establish prayer for My remembrance.” (Surah Ta-Ha: 14)\n\nPrioritizing Salah brings barakah to your work and time. Seek forgiveness and make up any missed Fard."
                                                AppLanguage.BANGLA -> "“আমার স্মরণের উদ্দেশ্যে নামায কায়েম করো।” (সূরা ত্বা-হা: ১৪)\n\nকাজ, ব্যবসা বা চাকরির চেয়ে নামাযের গুরুত্ব অনেক বেশি। যে ব্যক্তি আযানের সাথে সাথে নামাযকে অগ্রাধিকার দেয়, আল্লাহ তা‘আলা তার দুনিয়ার কাজেও বরকত ও সময়ের প্রশস্ততা দান করেন। ছুটে যাওয়া ফরযের জন্য তওবা ও কাযা আদায় করুন এবং এখনই ছোট্ট যিকির দিয়ে নতুনভাবে শুরু করুন।"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.bodyText,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            MissedReasonType.FORGOT -> {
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
                                            text = "مَنْ نَسِيَ صَلَاةً فَلْيُصَلِّ إِذَا ذَكَرَهَا",
                                            fontFamily = fonts.arabic,
                                            fontSize = 18.sp,
                                            color = colors.titleText,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 30.sp
                                        )
                                        Text(
                                            text = when (language) {
                                                AppLanguage.URDU -> "حدیث: “جو نماز بھول جائے، یاد آتے ہی اسے ادا کرے۔” (بخاری و مسلم)\n\nسیٹنگز سے 5 وقت نماز کا ریمائنڈر آن رکھیں اور چھوٹے ذکر سے نیا آغاز کریں۔"
                                                AppLanguage.ENGLISH -> "Hadith: “Whoever forgets a prayer should pray it as soon as they remember.” (Bukhari & Muslim)\n\nKeep the 5-prayer reminders enabled in Settings and restart lightly."
                                                AppLanguage.BANGLA -> "হাদীসে এসেছে: “কেউ নামায ভুলে গেলে স্মরণ হওয়ামাত্র তা আদায় করবে।” (সহীহ বুখারী ও মুসলিম)\n\nসেটিংস থেকে ৫ ওয়াক্ত নামায ও যিকিরের রিমাইন্ডার চালু রাখুন, ফরয বাদ পড়লে কাযা পড়ুন এবং আজ ৩ বার দরূদ ও সহজ তাসবীহ দিয়ে আবার সুন্দরভাবে শুরু করুন।"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.bodyText,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            MissedReasonType.OTHER -> {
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
                                            text = "أَحَبُّ الْأَعْمَالِ إِلَى اللّٰهِ أَدْوَمُهَا وَإِنْ قَلَّ",
                                            fontFamily = fonts.arabic,
                                            fontSize = 18.sp,
                                            color = colors.titleText,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 30.sp
                                        )
                                        Text(
                                            text = when (language) {
                                                AppLanguage.URDU -> "“اللہ کے نزدیک سب سے پسندیدہ عمل وہ ہے جو پابندی سے کیا جائے، چاہے تھوڑا ہی ہو۔” (صحیح بخاری)\n\nتوبہ و قضا کے ساتھ آج ہی سے ہلکا مگر مستقل عمل شروع کریں۔"
                                                AppLanguage.ENGLISH -> "“The most beloved deeds to Allah are the consistent ones, even if small.” (Sahih Bukhari)\n\nRepent sincerely, make up any missed Fard, and restart gently today."
                                                AppLanguage.BANGLA -> "“আল্লাহর কাছে সবচেয়ে প্রিয় আমল হলো যা নিয়মিত করা হয়, তা পরিমাণে যত অল্পই হোক না কেন।” (সহীহ বুখারী)\n\nঅতীতের ছুটে যাওয়ার জন্য আন্তরিক তওবা ও ফরযের কাযা আদায় করে নিন, আর আজ থেকেই নামায ও হালকা নিয়মিত নেক আমল আঁকড়ে ধরুন।"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.bodyText,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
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
                                    Text(
                                        when (language) {
                                            AppLanguage.URDU -> "2 منٹ کا ذکر"
                                            AppLanguage.ENGLISH -> "2-Min Dhikr"
                                            AppLanguage.BANGLA -> "২ মিনিটের যিকির"
                                        },
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Button(
                                onClick = onDismiss,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryAccent,
                                    contentColor = colors.primaryAccent.contrastOnAccent()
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
