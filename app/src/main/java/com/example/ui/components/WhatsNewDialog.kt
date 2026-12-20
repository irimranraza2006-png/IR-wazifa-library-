package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.ui.theme.LocalLiquidGlassColors

private data class WhatsNewItem(
    val icon: ImageVector,
    val titleBn: String,
    val descBn: String,
    val titleEn: String,
    val descEn: String
)

@Composable
fun WhatsNewDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val items = listOf(
        WhatsNewItem(
            icon = Icons.Filled.AutoAwesome,
            titleBn = "2D ইন্টারেক্টিভ নামায, অযু ও গোসল গাইড",
            descBn = "পুরুষ ও মহিলা আলাদাভাবে ধাপে ধাপে অ্যানিমেটেড 2D শিক্ষা, পার্থক্য নোট ও অডিওসহ।",
            titleEn = "2D Namaz, Wudu & Ghusl Guide",
            descEn = "Step-by-step animated 2D visual guide with Men/Women toggle, differences, and audio."
        ),
        WhatsNewItem(
            icon = Icons.Filled.MenuBook,
            titleBn = "কাপড় পাক ও তাহারাত কিতাব (পৃথক রিসালা)",
            descBn = "নাপাকির প্রকার, কাপড় পাক করার নিয়ম, নেইলপলিশ-মেহেদী মাসআলা এবং বিষয়ভিত্তিক কুইজ যুক্ত হয়েছে।",
            titleEn = "Taharah & Kapray Pak Booklet",
            descEn = "Separate purification booklet with search, modern washing rules, and topic-filtered quiz."
        ),
        WhatsNewItem(
            icon = Icons.Filled.Person,
            titleBn = "নতুন ৩-ধাপের ওয়েলকাম ও ফজর ডেমো",
            descBn = "নতুন ইনস্টলে পরিষ্কার ফিচার পরিচিতি, Google ছবি/নাম, ঐচ্ছিক ফোন নম্বর ও অটো GPS লোকেশন। আপডেটে শুধু এই তালিকা দেখাবে।",
            titleEn = "Cleaner 3-Step Onboarding & Fajr Tour",
            descEn = "Fresh installs get Google-first profile setup, optional phone, GPS location, and interactive Fajr tour."
        ),
        WhatsNewItem(
            icon = Icons.Filled.Palette,
            titleBn = "বাহারে শরীয়ত ১ম খণ্ড ও শক্তিশালী AI",
            descBn = "বাহারে শরীয়ত খণ্ড ১ (বাংলা ও উর্দু ফাইনাল, পৃ. ১-১২৩৫) পূর্ণ যুক্ত হয়েছে। খণ্ড ২ ও ৩ শীঘ্রই আসছে। নতুন সুন্দর AI ইন্টারফেসে সব কিতাব থেকে সূত্রসহ উত্তর।",
            titleEn = "Bahar-e-Shariat Vol 1 & Stronger AI",
            descEn = "Final Bahar-e-Shariat Vol 1 (Bangla & Urdu, pp. 1-1235) is live; Vol 2 & 3 coming soon. Refreshed AI chat searches all books with citations."
        )
    )

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("whats_new_dialog"),
            cornerRadius = 26.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.45f),
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.25f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "এই আপডেটে নতুন কী (v${BuildConfig.VERSION_NAME})"
                        AppLanguage.URDU -> "اس اپڈیٹ میں نیا کیا ہے (v${BuildConfig.VERSION_NAME})"
                        AppLanguage.ENGLISH -> "What's New in v${BuildConfig.VERSION_NAME}"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                items.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(0.9.dp, colors.glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.primaryAccent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (language == AppLanguage.ENGLISH) item.titleEn else item.titleBn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == AppLanguage.ENGLISH) item.descEn else item.descBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("whats_new_got_it_btn")
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "বুঝেছি, শুরু করুন"
                            AppLanguage.URDU -> "ٹھیک ہے، شروع کریں"
                            AppLanguage.ENGLISH -> "Got It"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
