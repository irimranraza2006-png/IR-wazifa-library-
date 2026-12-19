package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.QuranReference
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

/**
 * Displays sleek 1-tap "Read in Quran" pill chips for every Surah / Ayah mentioned
 * in a Ruhani Ilaj card or AI Chat response, jumping straight into the built-in Quran Reader.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranDeepLinkRow(
    references: List<QuranReference>,
    onOpenQuranReference: (QuranReference) -> Unit,
    modifier: Modifier = Modifier,
    compactLabel: Boolean = false
) {
    if (references.isEmpty()) return
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language
    val accent = colors.secondaryAccent

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        references.forEach { ref ->
            val labelText = if (compactLabel) {
                val readWord = when (lang) {
                    com.example.data.model.AppLanguage.BANGLA -> "পড়ুন:"
                    com.example.data.model.AppLanguage.URDU -> "پڑھیں:"
                    com.example.data.model.AppLanguage.ENGLISH -> "Read:"
                }
                "$readWord ${ref.formatChipLabel(lang)}"
            } else {
                "${strings.ruhaniReadInQuranPrefix} ${ref.formatChipLabel(lang)}"
            }
            Surface(
                onClick = { onOpenQuranReference(ref) },
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = if (colors.isDark) 0.16f else 0.09f),
                border = BorderStroke(0.9.dp, accent.copy(alpha = 0.38f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("open_quran_ref_${ref.surahId}_${ref.ayahStart ?: 0}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = accent.copy(alpha = 0.78f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
