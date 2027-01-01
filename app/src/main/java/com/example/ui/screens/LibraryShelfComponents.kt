package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniAiScope
import com.example.data.model.RuhaniCollectionMeta
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import com.example.util.HijriDateAmalEngine

internal val LIBRARY_MONTHLY_PREFIXES = mapOf(
    1 to listOf("muharram_"),
    2 to listOf("safar_"),
    3 to listOf("rabiul_awwal_", "rabi_awwal_"),
    4 to listOf("rabiul_akhir_", "rabi_akhir_"),
    5 to listOf("jamadi_awwal_", "jamadi_ula_"),
    6 to listOf("jamadi_ukhra_"),
    7 to listOf("rajab_"),
    8 to listOf("shaban_"),
    9 to listOf("ramadan_"),
    10 to listOf("shawwal_"),
    11 to listOf("zilqad_"),
    12 to listOf("zilhajj_")
)

internal val ALL_MONTHLY_PREFIXES: List<String> = LIBRARY_MONTHLY_PREFIXES.values.flatten()

internal fun arabicMonthNameFor(month: Int): String = when (month) {
    1 -> "محرم"
    2 -> "صفر"
    3 -> "ربيع الأول"
    4 -> "ربيع الثاني"
    5 -> "جمادى الأولى"
    6 -> "جمادى الآخرة"
    7 -> "رجب"
    8 -> "شعبان"
    9 -> "رمضان"
    10 -> "شوال"
    11 -> "ذو القعدة"
    12 -> "ذو الحجة"
    else -> "محرم"
}

internal fun shortMonthLabelFor(month: Int, lang: AppLanguage): String = when (lang) {
    AppLanguage.BANGLA -> listOf(
        "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
        "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান",
        "রমযান", "শাওয়াল", "জিলকদ", "জিলহজ"
    ).getOrElse(month - 1) { "মুহাররম" }
    AppLanguage.URDU -> listOf(
        "محرم", "صفر", "ربیع الاول", "ربیع الثانی",
        "جمادی الاول", "جمادی الثانی", "رجب", "شعبان",
        "رمضان", "شوال", "ذوالقعدہ", "ذوالحجہ"
    ).getOrElse(month - 1) { "محرم" }
    AppLanguage.ENGLISH -> listOf(
        "Muharram", "Safar", "Rabi' I", "Rabi' II",
        "Jumada I", "Jumada II", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhul Qi'dah", "Dhul Hijjah"
    ).getOrElse(month - 1) { "Muharram" }
}

internal fun dedicatedBooksForMonth(
    month: Int,
    collections: List<RuhaniCollectionMeta>
): List<RuhaniCollectionMeta> {
    val prefixes = LIBRARY_MONTHLY_PREFIXES[month].orEmpty()
    if (prefixes.isEmpty()) return emptyList()
    return collections.filter { col -> prefixes.any { col.id.startsWith(it) } }
}

internal fun referenceBooksForMonth(
    month: Int,
    collections: List<RuhaniCollectionMeta>
): List<RuhaniCollectionMeta> {
    val guide = HijriDateAmalEngine.guideForMonth(month)
    val refIds = guide.collectionPrefixes.filterNot { it.endsWith("_") }.toSet()
    return collections.filter { it.id in refIds }
}

internal fun coreNonMonthlyBooks(
    collections: List<RuhaniCollectionMeta>
): List<RuhaniCollectionMeta> = collections.filter { col ->
    ALL_MONTHLY_PREFIXES.none { prefix -> col.id.startsWith(prefix) }
}

internal fun buildMonthAiScope(
    month: Int,
    collections: List<RuhaniCollectionMeta>,
    lang: AppLanguage
): RuhaniAiScope {
    val guide = HijriDateAmalEngine.guideForMonth(month)
    val monthBooks = dedicatedBooksForMonth(month, collections)
    val refBooks = referenceBooksForMonth(month, collections)
    val allowedIds = (monthBooks + refBooks).map { it.id }.toSet()
    val monthTitle = when (lang) {
        AppLanguage.BANGLA -> guide.titleBn
        AppLanguage.URDU -> guide.titleUr
        AppLanguage.ENGLISH -> guide.titleEn
    }
    val scopeTitle = when (lang) {
        AppLanguage.BANGLA -> "$monthTitle মাসের এআই"
        AppLanguage.URDU -> "$monthTitle کے لیے AI"
        AppLanguage.ENGLISH -> "$monthTitle AI"
    }
    val subtitle = when (lang) {
        AppLanguage.BANGLA -> "এই মাসের ${formatDigits(allowedIds.size, lang)}টি কিতাব ভিত্তিক"
        AppLanguage.URDU -> "اس ماہ کی ${formatDigits(allowedIds.size, lang)} کتب پر مبنی"
        AppLanguage.ENGLISH -> "Based on ${allowedIds.size} books for this month"
    }
    val starters = when (lang) {
        AppLanguage.BANGLA -> listOf(
            "$monthTitle মাসের প্রধান আমল ও ফযীলত কী কী?",
            "$monthTitle মাসের বিশেষ তারিখগুলোর তালিকা দিন",
            "$monthTitle নিয়ে ৩ মিনিটের ভিডিও স্ক্রিপ্ট লিখুন",
            "$monthTitle মাসের জন্য একটি সংক্ষিপ্ত রুটিন তৈরি করুন"
        )
        AppLanguage.URDU -> listOf(
            "$monthTitle کے اہم اعمال اور فضائل کیا ہیں؟",
            "$monthTitle کی خاص تاریخیں بتائیں",
            "$monthTitle پر ۳ منٹ کی ویڈیو اسکرپٹ لکھیں",
            "$monthTitle کے لیے مختصر معمول ترتیب دیں"
        )
        AppLanguage.ENGLISH -> listOf(
            "What are the main virtues & amals of $monthTitle?",
            "List the special dates in $monthTitle",
            "Write a 3-minute video script about $monthTitle",
            "Create a simple daily routine for $monthTitle"
        )
    }
    return RuhaniAiScope(
        key = "month_$month",
        title = scopeTitle,
        subtitle = subtitle,
        allowedCollectionIds = allowedIds,
        contextHint = guide.noteBn + if (guide.specialDaysBn.isNotEmpty()) {
            " বিশেষ তারিখসমূহ: " + guide.specialDaysBn.entries.joinToString("; ") { "${it.key}: ${it.value}" }
        } else "",
        starterPrompts = starters
    )
}

internal fun buildBookAiScope(
    book: RuhaniCollectionMeta,
    lang: AppLanguage,
    activeItemId: String? = null,
    activeChapterTitle: String? = null
): RuhaniAiScope {
    val subtitle = when (lang) {
        AppLanguage.BANGLA -> "শুধু এই বইটি (${formatDigits(book.count, lang)}টি এন্ট্রি) ভিত্তিক"
        AppLanguage.URDU -> "صرف اس کتاب (${formatDigits(book.count, lang)} اندراجات) پر مبنی"
        AppLanguage.ENGLISH -> "Strictly this book (${book.count} entries)"
    }
    val starters = when (lang) {
        AppLanguage.BANGLA -> listOf(
            "এই বইটির মূল বিষয় সংক্ষেপে বলুন",
            "এই বই থেকে সবচেয়ে গুরুত্বপূর্ণ আমলগুলো কী কী?",
            "এই বইয়ের তথ্যে একটি সংক্ষিপ্ত পোস্টার বা ক্যাপশন দিন",
            "এই বইয়ের কোন আমলগুলো দৈনিক পড়া উত্তম?"
        )
        AppLanguage.URDU -> listOf(
            "اس کتاب کا خلاصہ بیان کریں",
            "اس کتاب کے سب سے اہم اعمال کون سے ہیں؟",
            "اس کتاب سے مختصر پوسٹر/کیپشن تیار کریں",
            "اس کتاب سے روزانہ کے لیے بہترین عمل بتائیں"
        )
        AppLanguage.ENGLISH -> listOf(
            "Summarize this book briefly",
            "What are the most important amals in this book?",
            "Create a short caption/poster idea from this book",
            "Which entries are best for daily reading?"
        )
    }
    val cleanTitle = cleanBookDisplayTitle(book)
    val cleanSub = cleanBookDisplaySubtitle(book)
    val hint = buildString {
        append("কিতাব: $cleanTitle.")
        if (cleanSub.isNotBlank()) append(" $cleanSub.")
        if (!activeChapterTitle.isNullOrBlank()) append(" বর্তমানে পাঠরত অধ্যায়: $activeChapterTitle.")
    }.trim()
    return RuhaniAiScope(
        key = "book_${book.id}",
        title = cleanTitle,
        subtitle = subtitle,
        allowedCollectionIds = setOf(book.id),
        contextHint = hint,
        starterPrompts = starters,
        activeItemId = activeItemId,
        activeChapterTitle = activeChapterTitle
    )
}

@Composable
internal fun CurrentHijriMonthBanner(
    month: Int,
    bookCount: Int,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val guide = HijriDateAmalEngine.guideForMonth(month)
    val monthTitle = when (lang) {
        AppLanguage.BANGLA -> guide.titleBn
        AppLanguage.URDU -> guide.titleUr
        AppLanguage.ENGLISH -> guide.titleEn
    }
    val note = when (lang) {
        AppLanguage.BANGLA -> guide.noteBn
        AppLanguage.URDU -> guide.noteUr
        AppLanguage.ENGLISH -> guide.noteEn
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.42f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("library_current_month_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.11f),
                            colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.08f else 0.04f)
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.primaryAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = colors.primaryAccent.contrastOnAccent(),
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "চলতি মাস: $monthTitle"
                            AppLanguage.URDU -> "جاری مہینہ: $monthTitle"
                            AppLanguage.ENGLISH -> "Current: $monthTitle"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (bookCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.15f)
                        ) {
                            Text(
                                text = formatDigits(bookCount, lang),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = note,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.primaryAccent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun HijriMonthFourColumnGrid(
    currentMonth: Int,
    collections: List<RuhaniCollectionMeta>,
    lang: AppLanguage,
    onSelectMonth: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = (1..12).chunked(4)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowMonths ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowMonths.forEach { monthNum ->
                    val bookCount = dedicatedBooksForMonth(monthNum, collections).size
                    val isCurrent = monthNum == currentMonth
                    HijriMonthGridTile(
                        month = monthNum,
                        bookCount = bookCount,
                        isCurrent = isCurrent,
                        lang = lang,
                        onClick = { onSelectMonth(monthNum) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HijriMonthGridTile(
    month: Int,
    bookCount: Int,
    isCurrent: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val accent = when {
        isCurrent -> colors.primaryAccent
        month == 9 -> colors.doneAccent
        month in listOf(1, 7, 8, 12) -> colors.secondaryAccent
        else -> colors.primaryAccent
    }
    val tileBg = if (isCurrent) {
        accent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
    } else {
        colors.glassSurface
    }
    val borderColor = if (isCurrent) {
        accent
    } else {
        colors.glassBorder
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = tileBg,
        border = BorderStroke(if (isCurrent) 1.3.dp else 0.9.dp, borderColor),
        modifier = modifier
            .heightIn(min = 92.dp)
            .testTag("hijri_month_grid_tile_$month")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCurrent) accent else accent.copy(alpha = if (colors.isDark) 0.18f else 0.10f)
            ) {
                Text(
                    text = formatDigits(month, lang),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (isCurrent) accent.contrastOnAccent() else accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
                ) {
                    Text(
                        text = arabicMonthNameFor(month),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, lineHeight = 17.sp),
                        color = accent.copy(alpha = 0.92f),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = shortMonthLabelFor(month, lang),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        lineHeight = 13.sp
                    ),
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            Text(
                text = when {
                    bookCount == 0 -> when (lang) {
                        AppLanguage.BANGLA -> "গাইড"
                        AppLanguage.URDU -> "گائیڈ"
                        AppLanguage.ENGLISH -> "Guide"
                    }
                    lang == AppLanguage.BANGLA -> "${formatDigits(bookCount, lang)}টি বই"
                    lang == AppLanguage.URDU -> "${formatDigits(bookCount, lang)} کتب"
                    else -> "$bookCount bks"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = if (isCurrent) accent else colors.mutedText,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun CompactBookGridCard(
    serialNumber: Int,
    collection: RuhaniCollectionMeta,
    itemCount: Int,
    accentColor: Color,
    icon: ImageVector,
    lang: AppLanguage,
    onOpenBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val serialStr = if (serialNumber < 10) {
        formatDigits(0, lang) + formatDigits(serialNumber, lang)
    } else {
        formatDigits(serialNumber, lang)
    }

    Surface(
        onClick = onOpenBook,
        shape = RoundedCornerShape(18.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(0.9.dp, colors.glassBorder),
        modifier = modifier
            .heightIn(min = 120.dp)
            .testTag("library_book_card_${collection.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = if (colors.isDark) 0.18f else 0.10f)
                ) {
                    Text(
                        text = serialStr,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val cachedShelfTitle = remember(collection.id, collection.title) { cleanBookDisplayTitle(collection) }
            Text(
                text = cachedShelfTitle,
                style = MaterialTheme.typography.labelLarge.copy(lineHeight = 18.sp),
                color = colors.titleText,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "${formatDigits(itemCount, lang)}টি এন্ট্রি"
                        AppLanguage.URDU -> "${formatDigits(itemCount, lang)} اندراجات"
                        AppLanguage.ENGLISH -> "$itemCount entries"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = accentColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
internal fun MonthDetailHeaderCard(
    month: Int,
    dedicatedBookCount: Int,
    refBookCount: Int,
    lang: AppLanguage,
    onAskMonthAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val guide = HijriDateAmalEngine.guideForMonth(month)
    val monthTitle = when (lang) {
        AppLanguage.BANGLA -> guide.titleBn
        AppLanguage.URDU -> guide.titleUr
        AppLanguage.ENGLISH -> guide.titleEn
    }
    val note = when (lang) {
        AppLanguage.BANGLA -> guide.noteBn
        AppLanguage.URDU -> guide.noteUr
        AppLanguage.ENGLISH -> guide.noteEn
    }
    val totalRelated = dedicatedBookCount + refBookCount

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.11f),
                            colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.12f else 0.04f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = arabicMonthNameFor(month),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.14f)
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "${formatDigits(totalRelated, lang)}টি বই"
                            AppLanguage.URDU -> "${formatDigits(totalRelated, lang)} کتب"
                            AppLanguage.ENGLISH -> "$totalRelated books"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = colors.bodyText
            )

            if (guide.specialDaysBn.isNotEmpty() && lang == AppLanguage.BANGLA) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    guide.specialDaysBn.forEach { (day, label) ->
                        val shortLabel = label.substringBefore(":").trim()
                        Surface(
                            shape = CircleShape,
                            color = colors.glassSurfaceStrong,
                            border = BorderStroke(0.8.dp, colors.secondaryAccent.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "${formatDigits(day, lang)}: $shortLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onAskMonthAi,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryAccent,
                    contentColor = colors.primaryAccent.contrastOnAccent()
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("month_ai_chat_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "এই মাস নিয়ে এআই-এর সাথে কথা বলুন"
                        AppLanguage.URDU -> "اس مہینے کے بارے میں AI سے بات کریں"
                        AppLanguage.ENGLISH -> "Chat with AI about $monthTitle"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun BookScopedAiBannerButton(
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.10f),
        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.42f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("book_ai_chat_btn")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(colors.primaryAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = colors.primaryAccent.contrastOnAccent(),
                    modifier = Modifier.size(17.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "এই বই নিয়ে এআই-এর সাথে কথা বলুন"
                        AppLanguage.URDU -> "اس کتاب کے بارے میں AI سے بات کریں"
                        AppLanguage.ENGLISH -> "Chat with AI about this book"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "শুধু এই বইয়ের তথ্য থেকেই উত্তর দেওয়া হবে"
                        AppLanguage.URDU -> "صرف اسی کتاب کے مواد سے جواب دیا جائے گا"
                        AppLanguage.ENGLISH -> "Answers strictly from this book only"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.primaryAccent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
internal fun LibrarySectionHeader(
    title: String,
    countBadge: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = colors.titleText,
            fontWeight = FontWeight.Bold
        )
        if (!countBadge.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = colors.glassSurface,
                border = BorderStroke(0.8.dp, colors.glassBorder)
            ) {
                Text(
                    text = countBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
internal fun EmptyMonthGuidePlaceholder(
    monthTitle: String,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.glassSurface,
        border = BorderStroke(0.9.dp, colors.glassBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = null,
                tint = colors.mutedText,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> "$monthTitle মাসের জন্য আলাদা বই এখনো নেই; নিচের রেফারেন্স কিতাব বা এআই চ্যাট ব্যবহার করুন।"
                    AppLanguage.URDU -> "$monthTitle کے لیے الگ کتابیں موجود نہیں؛ نیچے ریفرنس کتب یا AI چیٹ استعمال کریں۔"
                    AppLanguage.ENGLISH -> "No standalone books for $monthTitle yet. Use the reference books below or Month AI chat."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
        }
    }
}

@Composable
internal fun BookReadingModeToggleRow(
    isBookPdfMode: Boolean,
    itemCount: Int,
    lang: AppLanguage,
    onSelectMode: (Boolean) -> Unit,
    onOpenToc: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.glassSurface,
            border = BorderStroke(0.9.dp, colors.glassBorder),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Surface(
                    onClick = { onSelectMode(false) },
                    shape = RoundedCornerShape(11.dp),
                    color = if (!isBookPdfMode) colors.primaryAccent else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("book_view_cards_btn")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "কার্ড তালিকা"
                                AppLanguage.URDU -> "کارڈ لسٹ"
                                AppLanguage.ENGLISH -> "Cards"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (!isBookPdfMode) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    onClick = { onSelectMode(true) },
                    shape = RoundedCornerShape(11.dp),
                    color = if (isBookPdfMode) colors.primaryAccent else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("book_view_pdf_mode_btn")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "বই / PDF মোড"
                                AppLanguage.URDU -> "کتاب / PDF موڈ"
                                AppLanguage.ENGLISH -> "Book / PDF"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isBookPdfMode) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (itemCount > 1) {
            Surface(
                onClick = onOpenToc,
                shape = RoundedCornerShape(14.dp),
                color = colors.glassSurfaceStrong,
                border = BorderStroke(0.9.dp, colors.secondaryAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("book_toc_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = colors.secondaryAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "সূচিপত্র"
                            AppLanguage.URDU -> "فہرست"
                            AppLanguage.ENGLISH -> "Index"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun PdfStyleBookEntry(
    serialNumber: Int,
    title: String,
    arabic: String,
    body: String,
    isBookmarked: Boolean,
    bodyFontSizeSp: Float,
    arabicFontSizeSp: Float,
    arabicLineHeightMultiplier: Float,
    lang: AppLanguage,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = com.example.ui.theme.LocalAppFonts.current
    val cleanArabicSize = arabicFontSizeSp.coerceIn(20f, 36f)
    val cleanArabicLineHeight = cleanArabicSize * arabicLineHeightMultiplier.coerceAtLeast(1.85f)
    val cleanBodySize = bodyFontSizeSp.coerceIn(14f, 24f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (colors.isDark) Color(0xFF151922) else Color(0xFFFBF8F1),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${formatDigits(serialNumber, lang)}.",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = (cleanBodySize + 1.5f).sp,
                        lineHeight = (cleanBodySize * 1.55f).sp
                    ),
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
            }
            androidx.compose.material3.IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (isBookmarked) androidx.compose.material.icons.Icons.Filled.AutoAwesome else Icons.Filled.MenuBook,
                    contentDescription = if (isBookmarked) "Bookmarked" else "Bookmark",
                    tint = if (isBookmarked) colors.secondaryAccent else colors.mutedText.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (arabic.isNotBlank()) {
            val blockKind = androidx.compose.runtime.remember(arabic) {
                com.example.util.MixedScriptBidiHelper.detectScriptKind(arabic, com.example.data.model.AppLanguage.BANGLA)
            }
            when (blockKind) {
                com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE -> {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
                    ) {
                        Text(
                            text = com.example.util.MixedScriptBidiHelper.isolateMixedScriptForBidi(arabic, primaryIsRtl = true),
                            fontFamily = fonts.arabic,
                            fontSize = cleanArabicSize.sp,
                            lineHeight = (cleanArabicSize * 2.05f).sp,
                            color = colors.titleText,
                            textAlign = TextAlign.Right,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }
                }
                com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE -> {
                    com.example.ui.components.IslamicRichText(
                        text = arabic,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = fonts.urdu,
                            fontSize = (cleanBodySize + 0.5f).sp,
                            lineHeight = ((cleanBodySize + 0.5f) * 2.25f).sp
                        ),
                        color = colors.titleText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
                else -> {
                    com.example.ui.components.IslamicRichText(
                        text = arabic,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = cleanBodySize.sp,
                            lineHeight = (cleanBodySize * 1.92f).sp
                        ),
                        color = colors.titleText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }

        if (body.isNotBlank()) {
            com.example.ui.components.IslamicRichText(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = cleanBodySize.sp,
                    lineHeight = (cleanBodySize * 1.92f).sp
                ),
                color = colors.bodyText,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
        androidx.compose.material3.HorizontalDivider(
            thickness = 0.6.dp,
            color = colors.glassBorder.copy(alpha = 0.55f)
        )
    }
}

@Composable
internal fun BookTableOfContentsDialog(
    bookTitle: String,
    items: List<com.example.data.model.RuhaniIlajItem>,
    lang: AppLanguage,
    onJumpToIndex: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    var tocQuery by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    val indexedItems = androidx.compose.runtime.remember(items, tocQuery) {
        val q = tocQuery.trim()
        items.mapIndexedNotNull { idx, entry ->
            if (q.isEmpty() ||
                entry.title.contains(q, ignoreCase = true) ||
                entry.serial.toString().contains(q) ||
                entry.keywords.any { it.contains(q, ignoreCase = true) }
            ) {
                idx to entry
            } else null
        }
    }
    val groupRegex = androidx.compose.runtime.remember {
        Regex("^(পর্ব\\s+[০-৯0-9]+|অধ্যায়\\s+[০-৯0-9]+|অধ্যায়\\s+[০-৯0-9]+|খণ্ড\\s+[০-৯0-9]+|باب[^:\\-–]{0,24}|کِتَاب[^:\\-–]{0,24}|Chapter\\s+\\d+)", RegexOption.IGNORE_CASE)
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "সূচিপত্র (${formatDigits(items.size, lang)}টি বিষয়)"
                        AppLanguage.URDU -> "فہرستِ مضامین (${formatDigits(items.size, lang)})"
                        AppLanguage.ENGLISH -> "Table of Contents (${items.size})"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = bookTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (items.size >= 6) {
                    androidx.compose.material3.OutlinedTextField(
                        value = tocQuery,
                        onValueChange = { tocQuery = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "সূচিপত্রে খুঁজুন (শিরোনাম বা নম্বর)..."
                                    AppLanguage.URDU -> "فہرست میں تلاش کریں..."
                                    AppLanguage.ENGLISH -> "Search chapters or number..."
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        leadingIcon = {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (tocQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { tocQuery = "" },
                                    modifier = Modifier.testTag("book_toc_clear_btn")
                                ) {
                                    androidx.compose.material3.Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = when (lang) {
                                            AppLanguage.BANGLA -> "অনুসন্ধান মুছুন"
                                            AppLanguage.URDU -> "تلاش صاف کریں"
                                            AppLanguage.ENGLISH -> "Clear search"
                                        },
                                        tint = colors.mutedText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("book_toc_search_input")
                    )
                }

                if (indexedItems.isEmpty()) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "এই শব্দে সূচিপত্রে কিছু পাওয়া যায়নি"
                            AppLanguage.URDU -> "اس لفظ سے فہرست میں کچھ نہیں ملا"
                            AppLanguage.ENGLISH -> "No matching chapter found"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        var lastGroup = ""
                        indexedItems.forEach { (origIdx, entry) ->
                            val detectedGroup = groupRegex.find(entry.title.trim())?.value?.trim().orEmpty()
                            if (detectedGroup.isNotEmpty() && detectedGroup != lastGroup && items.size >= 12) {
                                lastGroup = detectedGroup
                                item(key = "toc_grp_${entry.id}") {
                                    Text(
                                        text = detectedGroup,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.secondaryAccent,
                                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp)
                                    )
                                }
                            }
                            item(key = "toc_${entry.id}") {
                                Surface(
                                    onClick = {
                                        onJumpToIndex(origIdx)
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(0.6.dp, colors.glassBorder.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("book_toc_row_${entry.serial}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = colors.primaryAccent.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = formatDigits(entry.serial, lang),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primaryAccent,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = entry.title,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = colors.titleText,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (entry.arabic.isNotBlank()) {
                                                Text(
                                                    text = when (lang) {
                                                        AppLanguage.BANGLA -> "আরবি দোয়া/আয়াতসহ"
                                                        AppLanguage.URDU -> "عربی متن شامل"
                                                        AppLanguage.ENGLISH -> "Includes Arabic text"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.doneAccent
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
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "বন্ধ করুন"
                        AppLanguage.URDU -> "بند کریں"
                        AppLanguage.ENGLISH -> "Close"
                    },
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

