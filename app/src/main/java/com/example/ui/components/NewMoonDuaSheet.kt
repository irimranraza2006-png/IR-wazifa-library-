package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import com.example.util.ClipboardHelper
import com.example.util.HijriDate

data class MoonSightingDuaItem(
    val id: String,
    val titleBn: String,
    val titleUr: String,
    val titleEn: String,
    val arabic: String,
    val meaningBn: String,
    val meaningUr: String,
    val meaningEn: String,
    val referenceBn: String,
    val referenceUr: String,
    val referenceEn: String
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.BANGLA -> titleBn
        AppLanguage.URDU -> titleUr
        AppLanguage.ENGLISH -> titleEn
    }

    fun meaning(lang: AppLanguage) = when (lang) {
        AppLanguage.BANGLA -> meaningBn
        AppLanguage.URDU -> meaningUr
        AppLanguage.ENGLISH -> meaningEn
    }

    fun reference(lang: AppLanguage) = when (lang) {
        AppLanguage.BANGLA -> referenceBn
        AppLanguage.URDU -> referenceUr
        AppLanguage.ENGLISH -> referenceEn
    }
}

object NewMoonDuaBank {
    /**
     * Shows strictly from Maghrib on the moon-sighting evening (29th/30th) through Day 1
     * until the following day's Maghrib (when Day 2 begins, it automatically hides).
     */
    fun isSightingWindow(
        hijri: HijriDate,
        nowMinutes: Int = 12 * 60,
        maghribMinutes: Int = 18 * 60,
        hijriNewDayAtMaghrib: Boolean = true
    ): Boolean = if (hijriNewDayAtMaghrib) {
        hijri.day == 1 || (hijri.day in listOf(29, 30) && nowMinutes >= maghribMinutes)
    } else {
        (hijri.day in listOf(29, 30) && nowMinutes >= maghribMinutes) ||
            (hijri.day == 1 && nowMinutes < maghribMinutes)
    }

    fun duasForMonth(hijriMonth: Int): List<MoonSightingDuaItem> = buildList {
        add(
            MoonSightingDuaItem(
                id = "moon_main_tirmidhi",
                titleBn = "নতুন চাঁদ দেখার মূল দোয়া",
                titleUr = "نیا چاند دیکھنے کی مسنون دعا",
                titleEn = "Main New Moon Sighting Dua",
                arabic = "اللّٰهُمَّ أَهِلَّهُ عَلَيْنَا بِالْأَمْنِ وَالْإِيمَانِ وَالسَّلَامَةِ وَالْإِسْلَامِ، رَبِّي وَرَبُّكَ اللّٰهُ",
                meaningBn = "হে আল্লাহ! এই চাঁদকে আমাদের ওপর নিরাপত্তা, ঈমান, শান্তি ও ইসলামের সাথে উদিত করুন। (হে চাঁদ!) আমার ও তোমার রব আল্লাহ তাআলা।",
                meaningUr = "اے اللہ! اس چاند کو ہم پر امن و ایمان اور سلامتی و اسلام کے ساتھ طلوع فرما۔ (اے چاند!) میرا اور تیرا رب اللہ ہے۔",
                meaningEn = "O Allah! Bring this new moon upon us with security, faith, peace, and Islam. My Lord and your Lord is Allah.",
                referenceBn = "জামে তিরমিযী: ৩৪৫১",
                referenceUr = "جامع ترمذی: 3451",
                referenceEn = "Jami' at-Tirmidhi: 3451"
            )
        )
        add(
            MoonSightingDuaItem(
                id = "moon_hilal_rushd",
                titleBn = "কল্যাণ ও হিদায়াত কামনার দোয়া (হেলালে রুশদ)",
                titleUr = "ہدایت و خیر کی دعا",
                titleEn = "Dua for Guidance & Goodness",
                arabic = "هِلَالُ رُشْدٍ وَخَيْرٍ، هِلَالُ رُشْدٍ وَخَيْرٍ، آمَنْتُ بِالَّذِي خَلَقَكَ",
                meaningBn = "এই চাঁদ হিদায়াত ও কল্যাণের চাঁদ; আমি সেই সত্তার ওপর ঈমান আনলাম যিনি তোমাকে সৃষ্টি করেছেন।",
                meaningUr = "یہ ہدایت اور خیر کا چاند ہے، میں اس ذات پر ایمان لایا جس نے تجھے پیدا فرمایا۔",
                meaningEn = "A crescent of guidance and goodness. I believe in the One who created you.",
                referenceBn = "সুনানে আবু দাউদ: ৫০৯২",
                referenceUr = "سنن ابو داؤد: 5092",
                referenceEn = "Sunan Abi Dawud: 5092"
            )
        )
        add(
            MoonSightingDuaItem(
                id = "moon_new_month_protection",
                titleBn = "নতুন মাসে প্রবেশের ও নিরাপত্তার দোয়া",
                titleUr = "نئے مہینے میں داخل ہونے کی دعا",
                titleEn = "Dua Upon Entering a New Month",
                arabic = "اللّٰهُمَّ أَدْخِلْهُ عَلَيْنَا بِالْأَمْنِ وَالْإِيمَانِ وَالسَّلَامَةِ وَالْإِسْلَامِ وَرِضْوَانٍ مِنَ الرَّحْمٰنِ وَجِوَارٍ مِنَ الشَّيْطَانِ",
                meaningBn = "হে আল্লাহ! এই মাসকে আমাদের জন্য নিরাপত্তা, ঈমান, শান্তি, ইসলাম, দয়াময়ের সন্তুষ্টি এবং শয়তান থেকে সুরক্ষার মাধ্যমে প্রবেশ করান।",
                meaningUr = "اے اللہ! اس مہینے کو ہم پر امن و ایمان، سلامتی و اسلام، رحمٰن کی رضا اور شیطان سے پناہ کے ساتھ داخل فرما۔",
                meaningEn = "O Allah! Let this month enter upon us with security, faith, peace, Islam, the pleasure of the Most Merciful, and protection from Shaytan.",
                referenceBn = "মু'জামে আওসাত / হিসনে হাসীন",
                referenceUr = "المعجم الاوسط / حصنِ حصین",
                referenceEn = "Al-Mu'jam al-Awsat / Hisn al-Hasin"
            )
        )
        if (hijriMonth == 7 || hijriMonth == 8) {
            add(
                MoonSightingDuaItem(
                    id = "moon_rajab_shaban",
                    titleBn = "রজব ও শা'বান মাসের বিশেষ দোয়া",
                    titleUr = "رجب اور شعبان کی خاص دعا",
                    titleEn = "Special Dua for Rajab & Sha'ban",
                    arabic = "اللّٰهُمَّ بَارِكْ لَنَا فِي رَجَبَ وَشَعْبَانَ وَبَلِّغْنَا رَمَضَانَ",
                    meaningBn = "হে আল্লাহ! আমাদের জন্য রজব ও শা'বান মাসে বরকত দান করুন এবং আমাদেরকে রমযান পর্যন্ত পৌঁছে দিন।",
                    meaningUr = "اے اللہ! ہمارے لیے رجب اور شعبان میں برکت عطا فرما اور ہمیں رمضان تک پہنچا دے۔",
                    meaningEn = "O Allah! Bless us in Rajab and Sha'ban, and allow us to reach Ramadan.",
                    referenceBn = "শুআবুল ঈমান (বাইহাকী)",
                    referenceUr = "شعب الایمان (بیہقی)",
                    referenceEn = "Shu'ab al-Iman (Bayhaqi)"
                )
            )
        }
    }
}

@Composable
fun NewMoonDuaBanner(
    hijriDate: HijriDate,
    language: AppLanguage,
    onOpenDuas: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val accent = colors.secondaryAccent
    val isFirstDay = hijriDate.day == 1
    val badgeText = when {
        isFirstDay -> when (language) {
            AppLanguage.BANGLA -> "নতুন চাঁদ • ${formatDigits(hijriDate.day, language)} ${hijriDate.monthName(language)} (মাগরিব পর্যন্ত)"
            AppLanguage.URDU -> "نیا چاند • ${formatDigits(hijriDate.day, language)} ${hijriDate.monthName(language)} (مغرب تک)"
            AppLanguage.ENGLISH -> "New Moon • ${hijriDate.day} ${hijriDate.monthName(language)} (until Maghrib)"
        }
        else -> when (language) {
            AppLanguage.BANGLA -> "নতুন চাঁদ দেখার সময় • ${formatDigits(hijriDate.day, language)} ${hijriDate.monthName(language)}"
            AppLanguage.URDU -> "رویتِ ہلال کا وقت • ${formatDigits(hijriDate.day, language)} ${hijriDate.monthName(language)}"
            AppLanguage.ENGLISH -> "Moon Sighting • ${hijriDate.day} ${hijriDate.monthName(language)}"
        }
    }
    val subtitleText = when (language) {
        AppLanguage.BANGLA -> "নতুন চাঁদ দেখার দোয়া ও এই মাসের বিশেষ দোয়াগুলো সরাসরি পড়তে ট্যাপ করুন"
        AppLanguage.URDU -> "نیا چاند دیکھنے کی دعا اور اس مہینے کی خاص دعائیں پڑھنے کے لیے ٹیپ کریں"
        AppLanguage.ENGLISH -> "Tap to read the New Moon sighting dua and relevant monthly supplications"
    }

    Surface(
        onClick = onOpenDuas,
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.50f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_new_moon_dua_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (colors.isDark) 0.28f else 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.NightsStay,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_new_moon_banner_dismiss_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Dismiss new moon notice",
                    tint = colors.mutedText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun NewMoonDuaDialog(
    hijriDate: HijriDate,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val context = LocalContext.current
    val duas = remember(hijriDate.month) { NewMoonDuaBank.duasForMonth(hijriDate.month) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        icon = {
            Icon(
                imageVector = Icons.Filled.NightsStay,
                contentDescription = null,
                tint = colors.secondaryAccent,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = when (language) {
                    AppLanguage.BANGLA -> "নতুন চাঁদ ও মাসের দোয়াসমূহ"
                    AppLanguage.URDU -> "نیا چاند اور مہینے کی دعائیں"
                    AppLanguage.ENGLISH -> "New Moon & Monthly Duas"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.titleText,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                    border = BorderStroke(0.8.dp, colors.secondaryAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "বর্তমান হিজরী তারিখ: ${hijriDate.formatted(language)}\nচাঁদ দেখার পর তিনবার 'আল্লাহু আকবার' বলে নিচের দোয়াগুলো পাঠ করুন।"
                            AppLanguage.URDU -> "موجودہ ہجری تاریخ: ${hijriDate.formatted(language)}\nچاند دیکھنے کے بعد درج ذیل دعائیں پڑھیں۔"
                            AppLanguage.ENGLISH -> "Current Hijri Date: ${hijriDate.formatted(language)}\nRecite the supplications below upon sighting or hearing announcement of the new crescent."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.titleText,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                duas.forEach { dua ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_moon_dua_card_${dua.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = dua.title(language),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dua.arabic,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = fonts.arabic,
                                    fontSize = 20.sp,
                                    lineHeight = 34.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = colors.titleText,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))
                            Text(
                                text = dua.meaning(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.titleText
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = dua.reference(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    IconButton(
                                        onClick = {
                                            val clipText = "${dua.title(language)}\n\n${dua.arabic}\n\n${dua.meaning(language)}\n(${dua.reference(language)})"
                                            ClipboardHelper.copyText(context, clipText, dua.title(language))
                                            onShowMessage(
                                                when (language) {
                                                    AppLanguage.BANGLA -> "দোয়া কপি হয়েছে"
                                                    AppLanguage.URDU -> "دعا کاپی ہو گئی"
                                                    AppLanguage.ENGLISH -> "Dua copied"
                                                }
                                            )
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("copy_${dua.id}_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Copy dua",
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val shareText = "${dua.title(language)}\n\n${dua.arabic}\n\n${dua.meaning(language)}\n(${dua.reference(language)})"
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, dua.title(language)))
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("share_${dua.id}_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = "Share dua",
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = colors.primaryAccent,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("new_moon_dua_close_btn")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "বন্ধ করুন"
                            AppLanguage.URDU -> "بند کریں"
                            AppLanguage.ENGLISH -> "Close"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryAccent.contrastOnAccent(),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    val allText = duas.joinToString("\n\n---\n\n") { dua ->
                        "${dua.title(language)}\n${dua.arabic}\n${dua.meaning(language)} (${dua.reference(language)})"
                    }
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, allText)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "New Moon Duas"))
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("new_moon_dua_share_all_btn")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "সব শেয়ার"
                        AppLanguage.URDU -> "سب شیئر"
                        AppLanguage.ENGLISH -> "Share all"
                    }
                )
            }
        }
    )
}
