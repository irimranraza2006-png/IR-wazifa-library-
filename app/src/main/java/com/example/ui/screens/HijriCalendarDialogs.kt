package com.example.ui.screens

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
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
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { onSelectDay(false) },
                        shape = CircleShape,
                        color = if (!showTomorrow) colors.primaryAccent else colors.glassSurface,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(
                                text = when (language) {
                                    AppLanguage.ENGLISH -> "Today"
                                    AppLanguage.URDU -> "آج"
                                    AppLanguage.BANGLA -> "আজ"
                                },
                                color = if (!showTomorrow) Color.White else colors.titleText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Surface(
                        onClick = { onSelectDay(true) },
                        shape = CircleShape,
                        color = if (showTomorrow) colors.secondaryAccent else colors.glassSurface,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(
                                text = when (language) {
                                    AppLanguage.ENGLISH -> "Tomorrow"
                                    AppLanguage.URDU -> "کل"
                                    AppLanguage.BANGLA -> "আগামীকাল"
                                },
                                color = if (showTomorrow) Color.White else colors.titleText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Text(
                    text = plan.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.bodyText
                )

                if (plan.isFatihaDay && plan.fatihaNote.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
                        border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = plan.fatihaNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Medium
                            )
                            Surface(
                                onClick = onOpenFatihaGuide,
                                shape = CircleShape,
                                color = colors.secondaryAccent,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = when (language) {
                                            AppLanguage.URDU -> "فاتحہ کا مسنون طریقہ پڑھیں"
                                            AppLanguage.ENGLISH -> "Read Fatiha Method"
                                            AppLanguage.BANGLA -> "ফাতিহার পদ্ধতি পড়ুন (আ'লা হযরত)"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                plan.recommendedItems.take(3).forEach { item ->
                    Surface(
                        onClick = { onOpenItem(item) },
                        shape = RoundedCornerShape(12.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(0.9.dp, colors.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.title.trimStart('•', '·', '-', '–', '—', ' '),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            if (item.arabic.isNotBlank()) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = item.arabic.take(120),
                                        fontFamily = fonts.arabic,
                                        fontSize = 17.sp,
                                        lineHeight = 32.sp,
                                        color = colors.primaryAccent,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    )
                                }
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
                                Text(
                                    text = when (language) {
                                        AppLanguage.ENGLISH -> "Read"
                                        AppLanguage.URDU -> "پڑھیں"
                                        AppLanguage.BANGLA -> "পড়ুন"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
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
                                                color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                                            ) {
                                                Text(
                                                    text = when (language) {
                                                        AppLanguage.BANGLA -> "ফাতিহা ও ঈসালে সওয়াব"
                                                        AppLanguage.URDU -> "فاتحہ و ایصالِ ثواب"
                                                        AppLanguage.ENGLISH -> "Fatiha Day"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = colors.secondaryAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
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
