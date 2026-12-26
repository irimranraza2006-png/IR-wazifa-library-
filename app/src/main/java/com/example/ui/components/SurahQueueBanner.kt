package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.QuranReaderRequest
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import com.example.util.SurahLinkResolver

@Composable
fun SurahQueueBanner(
    request: QuranReaderRequest,
    onJumpIndex: (Int) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (request.surahQueue.size <= 1) return

    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val total = request.surahQueue.size
    val idx = request.surahQueueIndex.coerceIn(0, total - 1)
    val hasPrev = idx > 0
    val hasNext = idx < total - 1
    val nextSurahId = if (hasNext) request.surahQueue[idx + 1] else null

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.42f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("surah_queue_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { if (hasPrev) onJumpIndex(idx - 1) },
                enabled = hasPrev,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("surah_queue_prev_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous Surah",
                    tint = if (hasPrev) colors.primaryAccent else colors.mutedText.copy(alpha = 0.35f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                val counterText = when (lang) {
                    AppLanguage.BANGLA -> "সূরা ${formatDigits(idx + 1, lang)} / ${formatDigits(total, lang)}"
                    AppLanguage.URDU -> "سورہ ${formatDigits(idx + 1, lang)} / ${formatDigits(total, lang)}"
                    AppLanguage.ENGLISH -> "Surah ${idx + 1} of $total"
                }
                Text(
                    text = counterText,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                val subtitle = if (nextSurahId != null) {
                    val nextName = SurahLinkResolver.shortSurahName(nextSurahId, lang)
                    when (lang) {
                        AppLanguage.BANGLA -> "পরবর্তী: $nextName"
                        AppLanguage.URDU -> "اگلی: $nextName"
                        AppLanguage.ENGLISH -> "Next: $nextName"
                    }
                } else {
                    when (lang) {
                        AppLanguage.BANGLA -> "তালিকার শেষ সূরা"
                        AppLanguage.URDU -> "فہرست کی آخری سورہ"
                        AppLanguage.ENGLISH -> "Final Surah in list"
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = {
                    if (hasNext) onJumpIndex(idx + 1) else onFinish()
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasNext) colors.primaryAccent else colors.doneAccent,
                    contentColor = (if (hasNext) colors.primaryAccent else colors.doneAccent).contrastOnAccent()
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("surah_queue_next_btn")
            ) {
                Text(
                    text = if (hasNext) {
                        when (lang) {
                            AppLanguage.BANGLA -> "পরবর্তী"
                            AppLanguage.URDU -> "اگلی"
                            AppLanguage.ENGLISH -> "Next"
                        }
                    } else {
                        when (lang) {
                            AppLanguage.BANGLA -> "সম্পন্ন"
                            AppLanguage.URDU -> "مکمل"
                            AppLanguage.ENGLISH -> "Done"
                        }
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (hasNext) Icons.AutoMirrored.Filled.ArrowForward else Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
