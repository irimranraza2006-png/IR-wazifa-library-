package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.QuranLastRead
import com.example.data.model.RuhaniCollectionMeta
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalLiquidGlassColors

@Composable
fun HomeResumeReadingCard(
    language: AppLanguage,
    ruhaniBookLastRead: Map<String, String>,
    collections: List<RuhaniCollectionMeta>,
    quranLastRead: QuranLastRead?,
    onResumeBook: (collectionId: String, serial: Int?) -> Unit,
    onResumeQuran: (QuranLastRead) -> Unit,
    modifier: Modifier = Modifier
) {
    // Prefer most recent valid book last-read entry, otherwise show Quran last-read
    val bookEntry = ruhaniBookLastRead.entries.lastOrNull { (colId, value) ->
        value.isNotBlank() && collections.any { it.id == colId }
    }
    val bookMeta = bookEntry?.let { (colId, _) -> collections.firstOrNull { it.id == colId } }
    val bookSerial = bookEntry?.value?.substringBefore(":")?.toIntOrNull()
        ?: bookEntry?.value?.toIntOrNull()

    if (bookMeta == null && quranLastRead == null) return

    val colors = LocalLiquidGlassColors.current
    val heading = when (language) {
        AppLanguage.BANGLA -> "যেখানে শেষ করেছিলেন"
        AppLanguage.URDU -> "جہاں سے چھوڑا تھا"
        AppLanguage.ENGLISH -> "Continue Reading"
    }

    val titleText = if (bookMeta != null) {
        bookMeta.title
    } else {
        when (language) {
            AppLanguage.BANGLA -> "পবিত্র কুরআন শরীফ"
            AppLanguage.URDU -> "قرآن کریم"
            AppLanguage.ENGLISH -> "The Holy Quran"
        }
    }

    val subtitleText = if (bookMeta != null) {
        if (bookSerial != null && bookSerial > 0) {
            when (language) {
                AppLanguage.BANGLA -> "পৃষ্ঠা/অংশ ${formatDigits(bookSerial, language)} থেকে পড়ুন"
                AppLanguage.URDU -> "صفحہ/حصہ ${formatDigits(bookSerial, language)} سے جاری رکھیں"
                AppLanguage.ENGLISH -> "Resume from section $bookSerial"
            }
        } else {
            when (language) {
                AppLanguage.BANGLA -> "এক ট্যাপে কিতাব খুলুন"
                AppLanguage.URDU -> "ایک ٹیپ میں کتاب کھولیں"
                AppLanguage.ENGLISH -> "Tap to resume book"
            }
        }
    } else {
        val lr = quranLastRead!!
        when (language) {
            AppLanguage.BANGLA -> if (lr.mode == "surah") {
                "সূরা ${formatDigits(lr.targetId, language)} • পৃষ্ঠা ${formatDigits(lr.pageNumber.coerceAtLeast(1), language)}"
            } else {
                "পারা ${formatDigits(lr.targetId, language)} • পৃষ্ঠা ${formatDigits(lr.pageNumber.coerceAtLeast(1), language)}"
            }
            AppLanguage.URDU -> if (lr.mode == "surah") {
                "سورہ ${formatDigits(lr.targetId, language)} • صفحہ ${formatDigits(lr.pageNumber.coerceAtLeast(1), language)}"
            } else {
                "پارہ ${formatDigits(lr.targetId, language)} • صفحہ ${formatDigits(lr.pageNumber.coerceAtLeast(1), language)}"
            }
            AppLanguage.ENGLISH -> if (lr.mode == "surah") {
                "Surah ${lr.targetId} • Page ${lr.pageNumber.coerceAtLeast(1)}"
            } else {
                "Para ${lr.targetId} • Page ${lr.pageNumber.coerceAtLeast(1)}"
            }
        }
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_resume_reading_card"),
        cornerRadius = 18.dp,
        strongSurface = true,
        borderColor = colors.primaryAccent.copy(alpha = 0.28f),
        onClick = {
            if (bookMeta != null) onResumeBook(bookMeta.id, bookSerial)
            else quranLastRead?.let(onResumeQuran)
        },
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                border = BorderStroke(0.8.dp, colors.primaryAccent.copy(alpha = 0.30f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = heading,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent,
                    maxLines = 1
                )
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.titleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = heading,
                tint = colors.primaryAccent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
