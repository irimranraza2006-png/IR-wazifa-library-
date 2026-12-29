package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import java.util.Locale

@Composable
fun QuranAutoScrollHud(
    isRunning: Boolean,
    speed: Float,
    fontSizeSp: Int,
    onToggleRunning: () -> Unit,
    onStepSpeed: (Float) -> Unit,
    onStepFontSize: (Float) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    showFontControls: Boolean = true,
    testTagPrefix: String = "quran_autoscroll_hud"
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    val formattedSpeed = rememberFormattedSpeed(speed, lang)

    Surface(
        shape = CircleShape,
        color = colors.glassSurfaceStrong.copy(alpha = 0.94f),
        border = BorderStroke(
            1.dp,
            if (isRunning) colors.doneAccent.copy(alpha = 0.52f) else colors.glassBorder
        ),
        shadowElevation = 6.dp,
        modifier = modifier.testTag(testTagPrefix)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            IconButton(
                onClick = onToggleRunning,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_toggle")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isRunning) "Pause auto-scroll" else "Resume auto-scroll",
                    tint = if (isRunning) colors.doneAccent else colors.primaryAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = { onStepSpeed(-0.25f) },
                enabled = speed > 0.5f,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_speed_dec")
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "Slower auto-scroll",
                    tint = if (speed > 0.5f) colors.bodyText else colors.mutedText.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clickable(onClick = { onStepSpeed(if (speed >= 2.5f) -1.5f else 0.5f) })
                    .padding(horizontal = 2.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${formattedSpeed}x",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.primaryAccent,
                    maxLines = 1,
                    softWrap = false
                )
            }

            IconButton(
                onClick = { onStepSpeed(0.25f) },
                enabled = speed < 3.0f,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_speed_inc")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Faster auto-scroll",
                    tint = if (speed < 3.0f) colors.primaryAccent else colors.mutedText.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }

            if (showFontControls) {
                VerticalDivider(
                    color = colors.glassBorder,
                    modifier = Modifier
                        .height(22.dp)
                        .width(1.dp)
                )

                IconButton(
                    onClick = { onStepFontSize(-2f) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_font_dec")
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextDecrease,
                        contentDescription = strings.decreaseFontDesc,
                        tint = colors.bodyText,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = formatDigits(fontSizeSp, lang),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.mutedText,
                    maxLines = 1,
                    softWrap = false
                )

                IconButton(
                    onClick = { onStepFontSize(2f) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_font_inc")
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextIncrease,
                        contentDescription = strings.increaseFontDesc,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_close")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Stop auto-scroll",
                    tint = colors.mutedText,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

private fun rememberFormattedSpeed(
    speed: Float,
    lang: com.example.data.model.AppLanguage
): String {
    val rounded = kotlin.math.round(speed * 100f) / 100f
    val raw = if (rounded % 1f == 0f) {
        String.format(Locale.US, "%.1f", rounded)
    } else if ((rounded * 10f) % 1f == 0f) {
        String.format(Locale.US, "%.1f", rounded)
    } else {
        String.format(Locale.US, "%.2f", rounded)
    }
    return when (lang) {
        com.example.data.model.AppLanguage.BANGLA -> raw.map { ch ->
            if (ch in '0'..'9') ('০' + (ch - '0')) else ch
        }.joinToString("")
        com.example.data.model.AppLanguage.URDU -> raw.map { ch ->
            if (ch in '0'..'9') ('۰' + (ch - '0')) else ch
        }.joinToString("")
        com.example.data.model.AppLanguage.ENGLISH -> raw
    }
}
