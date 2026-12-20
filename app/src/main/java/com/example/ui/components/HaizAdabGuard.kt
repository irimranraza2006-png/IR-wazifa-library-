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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.UserGenderMode
import com.example.ui.theme.LocalLiquidGlassColors

/**
 * Returns true when the user is in Female mode with Haiz / Nifas excuse (pause) mode active.
 * Under Hanafi fiqh, Quran recitation (tilawat) is paused until Ghusl, while duas (with the
 * intention of dua rather than tilawat), durood sharif, istighfar, zikr/tasbih, and masail
 * remain completely open and rewarded.
 */
fun isHaizModeActive(settings: AppSettings): Boolean =
    settings.userGenderMode == UserGenderMode.FEMALE && settings.sistersPrivateLog.pauseActive

@Composable
fun HaizQuranAdabCard(
    lang: AppLanguage,
    compact: Boolean = false,
    onDismissToAllowed: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val accent = colors.primaryAccent

    if (compact) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = accent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.40f)),
            modifier = modifier
                .fillMaxWidth()
                .testTag("haiz_adab_compact_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Spa,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "বিরতি মোড চালু — কুরআন তিলাওয়াত সাময়িক স্থগিত"
                            AppLanguage.URDU -> "وقفہ موڈ آن — تلاوتِ قرآن عارضی طور پر موقوف"
                            AppLanguage.ENGLISH -> "Pause mode active — Quran recitation paused"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "দোয়া, দরূদ শরীফ, ইস্তিগফার, যিকির ও মাসআলা সম্পূর্ণ খোলা রয়েছে। আপনার স্ট্রিক অক্ষুণ্ণ থাকবে।"
                            AppLanguage.URDU -> "دعائیں، درود شریف، استغفار، ذکر اور مسائل مکمل کھلے ہیں۔ آپ کا سلسلہ محفوظ رہے گا۔"
                            AppLanguage.ENGLISH -> "Duas, Durood, Istighfar, Zikr & Masail remain fully open. Your streak is safe."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.bodyText
                    )
                }
            }
        }
        return
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("haiz_adab_guard_card"),
        cornerRadius = 24.dp,
        strongSurface = true,
        borderColor = accent.copy(alpha = 0.45f),
        contentPadding = PaddingValues(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> "বিরতি মোডে কুরআন তিলাওয়াত সংরক্ষিত রয়েছে"
                    AppLanguage.URDU -> "وقفہ موڈ میں تلاوتِ قرآن محفوظ رکھی گئی ہے"
                    AppLanguage.ENGLISH -> "Quran recitation paused in excuse mode"
                },
                style = MaterialTheme.typography.titleMedium,
                color = colors.titleText,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> "হানাফি আদব অনুযায়ী হায়েয ও নিফাসের সময় কুরআনুল কারীমের আয়াত তিলাওয়াত করা থেকে বিরত থাকতে হয়। তাই গোসল সম্পন্ন না হওয়া পর্যন্ত তিলাওয়াতের আয়াতসমূহ সম্মানজনকভাবে আড়াল রাখা হয়েছে। আপনার দৈনিক স্ট্রিক ও সওয়াবের ধারা অক্ষুণ্ণ থাকবে।"
                    AppLanguage.URDU -> "حنفی آداب کے مطابق حیض اور نفاس کے دنوں میں تلاوتِ قرآن موقوف رہتی ہے، اس لیے غسل تک آیات ادب کے ساتھ چھپائی گئی ہیں۔ آپ کا روزانہ سلسلہ محفوظ ہے۔"
                    AppLanguage.ENGLISH -> "Following Hanafi etiquette, Quran recitation is paused during excuse days until Ghusl is completed. Your ayahs are respectfully hidden while your streak remains protected."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.bodyText,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "এই সময়ে যা সম্পূর্ণ খোলা ও পাঠযোগ্য:"
                            AppLanguage.URDU -> "اس دوران جو کچھ مکمل کھلا ہے:"
                            AppLanguage.ENGLISH -> "Fully open during pause days:"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "• দরূদ শরীফ, ইস্তিগফার, যিকির ও তাসবিহ\n• দোয়ার নিয়তে পঠিত দোয়া (তিলাওয়াতের নিয়তে নয়)\n• নামায, রোযা ও মাসায়েলের কিতাবসমূহ\n• কুরআনের অনুবাদ ও তাফসীর পড়া"
                            AppLanguage.URDU -> "• درود شریف، استغفار، ذکر اور تسبیح\n• دعا کی نیت سے پڑھی جانے والی دعائیں\n• نماز اور مسائل کی کتب\n• ترجمہ اور تفسیر کا مطالعہ"
                            AppLanguage.ENGLISH -> "• Durood Sharif, Istighfar, Zikr & Tasbih\n• Duas read with the intention of dua (not recitation)\n• Namaz, fasting & masail books\n• Reading translations & tafsir meanings"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                }
            }

            if (onDismissToAllowed != null) {
                Button(
                    onClick = onDismissToAllowed,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("haiz_adab_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "  দোয়া, যিকির ও মাসআলায় ফিরুন"
                            AppLanguage.URDU -> "  دعا، ذکر اور مسائل پر واپس جائیں"
                            AppLanguage.ENGLISH -> "  Return to Duas & Zikr"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun HaizMaskedArabicChip(
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
        border = BorderStroke(0.9.dp, colors.primaryAccent.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Spa,
                contentDescription = null,
                tint = colors.primaryAccent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> "বিরতি মোডে আরবি আয়াত আড়াল রাখা হয়েছে — নিচে অনুবাদ ও তাফসীর পড়তে পারবেন।"
                    AppLanguage.URDU -> "وقفہ موڈ میں عربی آیت چھپائی گئی ہے — نیچے ترجمہ اور تفسیر پڑھ سکتے ہیں۔"
                    AppLanguage.ENGLISH -> "Arabic ayah respectfully hidden in pause mode — meaning & tafsir remain readable below."
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.bodyText
            )
        }
    }
}
