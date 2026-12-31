package com.example.ui.screens

import com.example.ui.theme.contrastOnAccent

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniIlajItem
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.HijriDate
import com.example.util.HijriDateAmalEngine
import com.example.util.HijriDateAmalPlan

@Composable
internal fun HijriDateAmalPopupDialog(
    plan: HijriDateAmalPlan,
    showTomorrow: Boolean,
    language: AppLanguage,
    onSelectDay: (Boolean) -> Unit,
    onOpenItem: (RuhaniIlajItem) -> Unit,
    onSharePlan: (HijriDateAmalPlan) -> Unit,
    onOpenInBooks: () -> Unit,
    onOpenFullCalendar: () -> Unit = {},
    onOpenFatihaGuide: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = colors.secondaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = plan.headline,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Single Today-only date pill (Tomorrow option removed as requested)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.13f),
                        border = BorderStroke(0.9.dp, colors.primaryAccent.copy(alpha = 0.48f)),
                        modifier = Modifier.testTag("hijri_popup_today_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = when (language) {
                                    AppLanguage.ENGLISH -> "Today • ${plan.formattedDate}"
                                    AppLanguage.URDU -> "آج • ${plan.formattedDate}"
                                    AppLanguage.BANGLA -> "আজ • ${plan.formattedDate}"
                                },
                                color = colors.primaryAccent,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (plan.isSpecialOccasion) {
                        Surface(
                            shape = CircleShape,
                            color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                            border = BorderStroke(0.8.dp, colors.secondaryAccent.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = when (language) {
                                    AppLanguage.ENGLISH -> "Special Day"
                                    AppLanguage.URDU -> "خاص دن"
                                    AppLanguage.BANGLA -> "বিশেষ দিন"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Highlighted overview card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.12f else 0.06f),
                    border = BorderStroke(0.8.dp, colors.primaryAccent.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.URDU -> "آج کا تعارف و فضیلت"
                                AppLanguage.ENGLISH -> "Overview & Virtue"
                                AppLanguage.BANGLA -> "আজকের বিবরণ ও ফযীলত"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = plan.summary,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = colors.titleText
                        )
                    }
                }

                if (plan.isFatihaDay && plan.fatihaNote.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
                        border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when (language) {
                                    AppLanguage.URDU -> "فاتحہ و ایصالِ ثواب کا طریقہ"
                                    AppLanguage.ENGLISH -> "Fatiha & Isal-e-Sawab Guide"
                                    AppLanguage.BANGLA -> "ফাতিহা ও ঈসালে সওয়াবের পদ্ধতি"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = plan.fatihaNote,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                color = colors.titleText,
                                fontWeight = FontWeight.Medium
                            )
                            Surface(
                                onClick = onOpenFatihaGuide,
                                shape = CircleShape,
                                color = colors.secondaryAccent,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hijri_popup_fatiha_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = colors.secondaryAccent.contrastOnAccent(),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = when (language) {
                                            AppLanguage.URDU -> "فاتحہ کا صحیح طریقہ دیکھیں"
                                            AppLanguage.ENGLISH -> "Open Complete Fatiha Method"
                                            AppLanguage.BANGLA -> "ফাতিহার বিস্তারিত নিয়ম ও পদ্ধতি দেখুন"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.secondaryAccent.contrastOnAccent()
                                    )
                                }
                            }
                        }
                    }
                }

                // Detailed section heading for recommended amals & how to read them
                if (plan.recommendedItems.isNotEmpty()) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "آج کیسے عمل کریں — تفصیلی مطالعہ (${com.example.i18n.formatDigits(plan.recommendedItems.take(5).size, language)})"
                            AppLanguage.ENGLISH -> "How to Observe & Read (${plan.recommendedItems.take(5).size})"
                            AppLanguage.BANGLA -> "কীভাবে আদায় করবেন ও পড়ার বিস্তারিত (${com.example.i18n.formatDigits(plan.recommendedItems.take(5).size, language)}টি)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                plan.recommendedItems.take(5).forEachIndexed { idx, item ->
                    val cleanTitle = item.title.trimStart('•', '·', '-', '–', '—', ' ')
                    val bodySnippet = item.body
                        .replace(Regex("\\s+"), " ")
                        .trim()
                        .take(220)
                    Surface(
                        onClick = { onOpenItem(item) },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(0.9.dp, colors.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("hijri_popup_item_$idx")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                                ) {
                                    Text(
                                        text = com.example.i18n.formatDigits(idx + 1, language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = cleanTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (item.countTarget > 1) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.secondaryAccent.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "${com.example.i18n.formatDigits(item.countTarget, language)} বার"
                                                AppLanguage.URDU -> "${com.example.i18n.formatDigits(item.countTarget, language)} بار"
                                                AppLanguage.ENGLISH -> "${item.countTarget}x"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.secondaryAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (item.arabic.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.10f else 0.05f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = item.arabic.take(200),
                                            fontFamily = fonts.arabic,
                                            fontSize = 18.sp,
                                            lineHeight = 33.sp,
                                            color = colors.primaryAccent,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            if (bodySnippet.isNotBlank()) {
                                Text(
                                    text = bodySnippet,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = colors.bodyText,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.source.ifBlank { plan.sourceBooksLabel },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                                ) {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.ENGLISH -> "Read full"
                                            AppLanguage.URDU -> "مکمل پڑھیں"
                                            AppLanguage.BANGLA -> "বিস্তারিত পড়ুন"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onOpenFullCalendar,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "سالانہ کیلنڈر"
                            AppLanguage.ENGLISH -> "12-Month"
                            AppLanguage.BANGLA -> "১২ মাস"
                        },
                        maxLines = 1
                    )
                }
                TextButton(
                    onClick = { onSharePlan(plan) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "شیئر"
                            AppLanguage.ENGLISH -> "Share"
                            AppLanguage.BANGLA -> "শেয়ার"
                        },
                        maxLines = 1
                    )
                }
                TextButton(
                    onClick = onOpenInBooks,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "کتابیں دیکھیں"
                            AppLanguage.ENGLISH -> "Read Books"
                            AppLanguage.BANGLA -> "বইয়ে দেখুন"
                        },
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    )
}

@Composable
internal fun AnnualUrsCalendarDialog(
    currentHijri: HijriDate,
    language: AppLanguage,
    collections: List<com.example.data.model.RuhaniCollectionMeta> = emptyList(),
    onOpenBookById: (String) -> Unit = {},
    onAskOnline: (String) -> Unit = {},
    onOpenBookQuery: (String) -> Unit = {},
    onOpenFatihaGuide: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val allOccasions = remember { HijriDateAmalEngine.allYearOccasions() }
    val collectionMap = remember(collections) { collections.associateBy { it.id } }
    var selectedMonth by remember { mutableStateOf(0) } // 0 = All 12 months
    var pickerOccasion by remember { mutableStateOf<HijriDateAmalEngine.HijriOccasionRecord?>(null) }
    val filtered = remember(allOccasions, selectedMonth) {
        if (selectedMonth == 0) allOccasions else allOccasions.filter { it.month == selectedMonth }
    }

    val activePicker = pickerOccasion
    if (activePicker != null) {
        val matchedBooks = remember(activePicker, collectionMap) {
            activePicker.linkedBookIds.mapNotNull { collectionMap[it] }
        }
        val onlinePrompt = remember(activePicker, language) {
            when (language) {
                AppLanguage.BANGLA -> "${activePicker.dateLabel(language)}: ${activePicker.headlineFor(language)} সম্পর্কে আহলে সুন্নাত ওয়াল জামায়াতের নির্ভরযোগ্য রেফারেন্সসহ সংক্ষিপ্ত জীবনী, ফযীলত ও করণীয় আমল জানান।"
                AppLanguage.URDU -> "${activePicker.dateLabel(language)}: ${activePicker.headlineFor(language)} کے بارے میں اہلِ سنت و جماعت کے مستند حوالوں کے ساتھ فضائل، حالات اور مسنون اعمال بیان کریں۔"
                AppLanguage.ENGLISH -> "Provide a concise, Ahl-e-Sunnat referenced summary of virtues, biography, and recommended deeds for ${activePicker.dateLabel(language)}: ${activePicker.headlineFor(language)}."
            }
        }
        AlertDialog(
            onDismissRequest = { pickerOccasion = null },
            containerColor = colors.glassSurfaceStrong,
            titleContentColor = colors.titleText,
            textContentColor = colors.bodyText,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = activePicker.dateLabel(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activePicker.headlineFor(language),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(matchedBooks, key = { it.id }) { book ->
                        Surface(
                            onClick = {
                                pickerOccasion = null
                                onOpenBookById(book.id)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.glassSurface,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = book.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val countLabel = com.example.i18n.formatDigits(book.count, language)
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "$countLabel টি অংশ"
                                            AppLanguage.URDU -> "$countLabel ابواب"
                                            AppLanguage.ENGLISH -> "$countLabel sections"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "পড়ুন →"
                                        AppLanguage.URDU -> "پڑھیں →"
                                        AppLanguage.ENGLISH -> "Read →"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    item(key = "occasion_online_ai") {
                        Surface(
                            onClick = {
                                pickerOccasion = null
                                onAskOnline(onlinePrompt)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.12f),
                            border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = colors.secondaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "অনলাইন / রূহানী এআই থেকে বিস্তারিত জানুন"
                                        AppLanguage.URDU -> "آن لائن / روحانی AI سے تفصیل جانیں"
                                        AppLanguage.ENGLISH -> "Explore details online with Ruhani AI"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { pickerOccasion = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        when (language) {
                            AppLanguage.BANGLA -> "ফিরে যান"
                            AppLanguage.URDU -> "واپس"
                            AppLanguage.ENGLISH -> "Back"
                        }
                    )
                }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        titleContentColor = colors.titleText,
        textContentColor = colors.bodyText,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = colors.primaryAccent)
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "১২ মাসের উরস, বিলাদত ও ফযীলত"
                        AppLanguage.URDU -> "سالانہ عرس، ولادت اور فضائل کیلنڈر"
                        AppLanguage.ENGLISH -> "Annual Urs & Wiladat Calendar"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val chips = listOf(
                        0 to when (language) {
                            AppLanguage.BANGLA -> "সব মাস"
                            AppLanguage.URDU -> "تمام"
                            AppLanguage.ENGLISH -> "All"
                        },
                        currentHijri.month to when (language) {
                            AppLanguage.BANGLA -> "এই মাস (${currentHijri.monthName(language)})"
                            AppLanguage.URDU -> "اس ماہ"
                            AppLanguage.ENGLISH -> "This Month"
                        }
                    ) + (1..12).filter { it != currentHijri.month }.map { m ->
                        m to HijriDate(day = 1, month = m, year = 1447).monthName(language)
                    }
                    chips.forEach { (m, lbl) ->
                        val active = selectedMonth == m
                        Surface(
                            onClick = { selectedMonth = m },
                            shape = CircleShape,
                            color = if (active) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Color.White else colors.titleText,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { "${it.month}_${it.day}" }) { occ ->
                        val isToday = occ.month == currentHijri.month && occ.day == currentHijri.day
                        val linkedBooks = remember(occ, collectionMap) {
                            occ.linkedBookIds.mapNotNull { collectionMap[it] }
                        }
                        val onlinePrompt = remember(occ, language) {
                            when (language) {
                                AppLanguage.BANGLA -> "${occ.dateLabel(language)}: ${occ.headlineFor(language)} সম্পর্কে আহলে সুন্নাত ওয়াল জামায়াতের নির্ভরযোগ্য রেফারেন্সসহ সংক্ষিপ্ত জীবনী, ফযীলত ও করণীয় আমল জানান।"
                                AppLanguage.URDU -> "${occ.dateLabel(language)}: ${occ.headlineFor(language)} کے بارے میں اہلِ سنت و جماعت کے مستند حوالوں کے ساتھ فضائل، حالات اور مسنون اعمال بیان کریں۔"
                                AppLanguage.ENGLISH -> "Provide a concise, Ahl-e-Sunnat referenced summary of virtues, biography, and recommended deeds for ${occ.dateLabel(language)}: ${occ.headlineFor(language)}."
                            }
                        }
                        Surface(
                            onClick = {
                                when {
                                    linkedBooks.size == 1 -> onOpenBookById(linkedBooks.first().id)
                                    linkedBooks.size > 1 -> pickerOccasion = occ
                                    collections.isNotEmpty() -> onAskOnline(onlinePrompt)
                                    occ.bookQuery.isNotBlank() -> onOpenBookQuery(occ.bookQuery)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isToday) {
                                colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                            } else {
                                colors.glassSurface
                            },
                            border = BorderStroke(
                                if (isToday) 1.5.dp else 1.dp,
                                if (isToday) colors.secondaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = occ.dateLabel(language),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isToday) colors.secondaryAccent else colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (occ.isFatihaDay) {
                                            Surface(
                                                onClick = onOpenFatihaGuide,
                                                shape = CircleShape,
                                                color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("urs_calendar_fatiha_chip_${occ.month}_${occ.day}")
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = when (language) {
                                                            AppLanguage.BANGLA -> "ফাতিহা ও ঈসালে সওয়াব"
                                                            AppLanguage.URDU -> "فاتحہ و ایصالِ ثواب"
                                                            AppLanguage.ENGLISH -> "Fatiha Day"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                        color = colors.secondaryAccent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        if (isToday) {
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.BANGLA -> "আজ"
                                                    AppLanguage.URDU -> "آج"
                                                    AppLanguage.ENGLISH -> "Today"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.secondaryAccent,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = occ.headlineFor(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Medium
                                )
                                val fatihaLine = occ.fatihaFor(language)
                                if (fatihaLine.isNotBlank()) {
                                    Text(
                                        text = fatihaLine,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val actionLabel = when {
                                    linkedBooks.size == 1 -> when (language) {
                                        AppLanguage.BANGLA -> "বই খুলুন: ${linkedBooks.first().title} →"
                                        AppLanguage.URDU -> "کتاب کھولیں: ${linkedBooks.first().title} →"
                                        AppLanguage.ENGLISH -> "Open Book: ${linkedBooks.first().title} →"
                                    }
                                    linkedBooks.size > 1 -> {
                                        val countTxt = com.example.i18n.formatDigits(linkedBooks.size, language)
                                        when (language) {
                                            AppLanguage.BANGLA -> "সংশ্লিষ্ট $countTxt টি বই দেখুন →"
                                            AppLanguage.URDU -> "متعلقہ $countTxt کتابیں دیکھیں →"
                                            AppLanguage.ENGLISH -> "View $countTxt Related Books →"
                                        }
                                    }
                                    else -> when (language) {
                                        AppLanguage.BANGLA -> "অনলাইনে / রূহানী এআই থেকে জানুন →"
                                        AppLanguage.URDU -> "آن لائن / روحانی AI سے جانیں →"
                                        AppLanguage.ENGLISH -> "Explore Online with Ruhani AI →"
                                    }
                                }
                                Text(
                                    text = actionLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (linkedBooks.isNotEmpty()) colors.primaryAccent else colors.secondaryAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    when (language) {
                        AppLanguage.BANGLA -> "বন্ধ করুন"
                        AppLanguage.URDU -> "بند کریں"
                        AppLanguage.ENGLISH -> "Close"
                    }
                )
            }
        }
    )
}

@Composable
internal fun DualFatihaMethodDialog(
    language: AppLanguage,
    onOpenAlaHazratChapter: () -> Unit,
    onOpenConventionalChapter: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    var selectedTab by remember { mutableIntStateOf(0) }

    val alaHazratSteps = remember(language) {
        when (language) {
            AppLanguage.BANGLA -> listOf(
                "১. ওযূ অবস্থায় কিবলামুখী হয়ে বসুন; খাবার, পানি বা শিরনি সামনে রাখুন ও আগে/পরে ৩ বার দরূদ শরীফ পড়ুন।",
                "২. ১ বার আঊযুবিল্লাহ, ১ বার বিসমিল্লাহ ও সূরা ফাতিহা পড়ুন।",
                "৩. সূরা কাফিরূন ১ বার (বা প্রচলিত নিয়মে দরূদ শরীফ ও কুলসমূহ), সূরা ইখলাস ৩ বার, সূরা ফালাক ১ বার ও সূরা নাস ১ বার পড়ুন।",
                "৪. সূরা বাকারা (প্রথম ৫ আয়াত: আলিফ-লাম-মীম থেকে মুফলিহূন পর্যন্ত) এবং আয়াতুল কুরসী ও শেষ রুকু পাঠ করুন।",
                "৫. পূর্ণাঙ্গ দোয়ার মাধ্যমে নবী করীম ﷺ, আহলে বাইত, সাহাবায়ে কিরাম, আউলিয়া ও মারহূমদের ঈসালে সাওয়াব করুন।"
            )
            AppLanguage.URDU -> listOf(
                "1. باوضو قبلہ رخ بیٹھیں؛ کھانا یا شیرینی سامنے رکھیں اور اول و آخر 3 بار درود شریف پڑھیں۔",
                "2. 1 بار تعوذ، 1 بار تسمیہ اور سورۃ الفاتحہ پڑھیں۔",
                "3. سورۃ الکافرون 1 بار، سورۃ الاخلاص 3 بار، سورۃ الفلق 1 بار اور سورۃ الناس 1 بار پڑھیں۔",
                "4. سورۃ البقرہ کی ابتدائی 5 آیات، آیۃ الکرسی اور آخری رکوع کی تلاوت کریں۔",
                "5. دعا کے ذریعے حضور نبی اکرم ﷺ، اہلِ بیت، صحابہ، اولیاء اور مرحومین کو ایصالِ ثواب کریں۔"
            )
            AppLanguage.ENGLISH -> listOf(
                "1. Sit with Wudu facing the Qibla with food/water placed cleanly before you; recite Durood Sharif 3 times before and after.",
                "2. Recite Ta'awwudh, Tasmiyah, and Surah Al-Fatiha once.",
                "3. Recite Surah Al-Kafirun once, Surah Al-Ikhlas 3 times, Surah Al-Falaq once, and Surah An-Nas once.",
                "4. Recite the first 5 verses of Surah Al-Baqarah (Alif-Lam-Mim to Muflihun), Ayat al-Kursi, and the closing verses.",
                "5. Offer Dua conveying the reward (Isal-e-Sawab) to Prophet Muhammad ﷺ, Ahl-e-Bayt, Sahaba, Awliya, and deceased believers."
            )
        }
    }

    val conventionalSteps = remember(language) {
        when (language) {
            AppLanguage.BANGLA -> listOf(
                "১. শুরুতে ও শেষে কমপক্ষে ১ বা ৩ বার দরূদ শরীফ পাঠ করুন।",
                "২. ১ বার বিসমিল্লাহসহ সূরা ফাতিহা পড়ুন।",
                "৩. ৩ বার বিসমিল্লাহসহ সূরা ইখলাস (কুল হুওয়াল্লাহু আহাদ) পাঠ করুন।",
                "৪. দরূদ শরীফ পড়ে হাত তুলে দোয়া করুন: 'হে আল্লাহ! যা তিলাওয়াত করলাম তার সাওয়াব হযরত মুহাম্মাদ ﷺ-এর মাধ্যমে সকল নবী, ওলী ও মু'মিনদের রূহে পৌঁছে দিন।'"
            )
            AppLanguage.URDU -> listOf(
                "1. اول و آخر کم از کم 1 یا 3 بار درود شریف پڑھیں۔",
                "2. 1 بار تسمیہ کے ساتھ سورۃ الفاتحہ پڑھیں۔",
                "3. 3 بار تسمیہ کے ساتھ سورۃ الاخلاص (قل هو الله أحد) پڑھیں۔",
                "4. درود شریف پڑھ کر دعا کریں اور اس کا ثواب حضور ﷺ کے وسیلے سے تمام انبیاء، اولیاء اور مؤمنین کو بخش دیں۔"
            )
            AppLanguage.ENGLISH -> listOf(
                "1. Recite Durood Sharif 1 or 3 times at the beginning and end.",
                "2. Recite Surah Al-Fatiha once with Bismillah.",
                "3. Recite Surah Al-Ikhlas (Qul Huwa Allahu Ahad) 3 times with Bismillah.",
                "4. Raise hands in Dua asking Allah to convey the reward to Prophet Muhammad ﷺ, Prophets, Awliya, and all believers."
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "ফাতিহা ও ঈসালে সাওয়াবের সঠিক পদ্ধতি"
                        AppLanguage.URDU -> "فاتحہ اور ایصالِ ثواب کا صحیح طریقہ"
                        AppLanguage.ENGLISH -> "Authentic Fatiha & Isal-e-Sawab Method"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "হানাফী ফিকহ ও আহলে সুন্নাতের দলিলভিত্তিক ২টি পদ্ধতি"
                        AppLanguage.URDU -> "حنفی فقہ و اہلِ سنت کے مطابق 2 مستند طریقے"
                        AppLanguage.ENGLISH -> "Two Hanafi Ahl-e-Sunnat referenced methods"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabTitles = when (language) {
                        AppLanguage.BANGLA -> listOf("আ'লা হযরত (পূর্ণাঙ্গ)", "প্রচলিত (সংক্ষিপ্ত)")
                        AppLanguage.URDU -> listOf("اعلیٰ حضرت (مکمل)", "مروج (مختصر)")
                        AppLanguage.ENGLISH -> listOf("A'la Hazrat (Full)", "Conventional")
                    }
                    tabTitles.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            onClick = { selectedTab = idx },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dual_fatiha_tab_$idx")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                val steps = if (selectedTab == 0) alaHazratSteps else conventionalSteps
                val sourceHint = if (selectedTab == 0) {
                    when (language) {
                        AppLanguage.BANGLA -> "সূত্র: পাঞ্জ সূরা ও আ'লা হযরতের ফাতিহার পদ্ধতি (পৃষ্ঠা ১৭১)"
                        AppLanguage.URDU -> "ماخذ: پنج سورہ و اعلیٰ حضرت کا طریقہ فاتحہ (شمارہ 171)"
                        AppLanguage.ENGLISH -> "Source: Panj Surah — A'la Hazrat's Method (Serial 171)"
                    }
                } else {
                    when (language) {
                        AppLanguage.BANGLA -> "সূত্র: নামাযের আহকাম — ঈসালে সাওয়াবের পদ্ধতি (বাব ৮৮)"
                        AppLanguage.URDU -> "ماخذ: نماز کے احکام — ایصالِ ثواب کا طریقہ (باب 88)"
                        AppLanguage.ENGLISH -> "Source: Namaz ke Ahkam — Isal-e-Sawab (Section 88)"
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        steps.forEach { step ->
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.titleText,
                                lineHeight = 20.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = sourceHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    onClick = {
                        if (selectedTab == 0) onOpenAlaHazratChapter() else onOpenConventionalChapter()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.secondaryAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("dual_fatiha_open_book_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = colors.secondaryAccent.contrastOnAccent(),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (selectedTab == 0) {
                                when (language) {
                                    AppLanguage.BANGLA -> "পূর্ণাঙ্গ পাঞ্জ সূরা থেকে পড়ুন"
                                    AppLanguage.URDU -> "مکمل پنج سورہ سے پڑھیں"
                                    AppLanguage.ENGLISH -> "Read Full Method in Panj Surah"
                                }
                            } else {
                                when (language) {
                                    AppLanguage.BANGLA -> "নামাযের আহকাম থেকে বিস্তারিত পড়ুন"
                                    AppLanguage.URDU -> "نماز کے احکام سے تفصیل پڑھیں"
                                    AppLanguage.ENGLISH -> "Read Details in Namaz ke Ahkam"
                                }
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.secondaryAccent.contrastOnAccent(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("dual_fatiha_close_btn")
            ) {
                Text(
                    when (language) {
                        AppLanguage.BANGLA -> "বন্ধ করুন"
                        AppLanguage.URDU -> "بند کریں"
                        AppLanguage.ENGLISH -> "Close"
                    }
                )
            }
        }
    )
}
