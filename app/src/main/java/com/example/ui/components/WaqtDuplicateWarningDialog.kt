package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.WaqtDuplicateMatch
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.contrastOnAccent

/**
 * Authentic duplicate-amal warning dialog shown ONLY when [WaqtDuplicateChecker]
 * confirms the exact amal is already present in one or more target Waqt profiles.
 */
@Composable
fun WaqtDuplicateWarningDialog(
    duplicates: List<WaqtDuplicateMatch>,
    hasNonDuplicateTargets: Boolean,
    onAddNonDuplicatesOnly: (() -> Unit)? = null,
    onProceedAnyway: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = strings.waqtDuplicateDialogTitle,
                tint = colors.primaryAccent,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = strings.waqtDuplicateDialogTitle,
                style = MaterialTheme.typography.titleMedium,
                color = colors.titleText,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.waqtDuplicateDialogBodyPrefix,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.bodyText
                )
                duplicates.forEach { dup ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = dup.profileTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dup.matchedAmalTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.titleText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (hasNonDuplicateTargets && onAddNonDuplicatesOnly != null) {
                Button(
                    onClick = onAddNonDuplicatesOnly,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.primaryAccent.contrastOnAccent()
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("duplicate_dialog_add_new_only_btn")
                ) {
                    Text(
                        text = strings.waqtDuplicateSkipAndAddBtn,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (onProceedAnyway != null) {
                Button(
                    onClick = onProceedAnyway,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.primaryAccent.contrastOnAccent()
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("duplicate_dialog_proceed_btn")
                ) {
                    Text(
                        text = strings.waqtDuplicateKeepAnywayBtn,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.primaryAccent.contrastOnAccent()
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("duplicate_dialog_ok_btn")
                ) {
                    Text(
                        text = strings.waqtDuplicateGotItBtn,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasNonDuplicateTargets && onAddNonDuplicatesOnly != null && onProceedAnyway != null) {
                    TextButton(
                        onClick = onProceedAnyway,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(strings.waqtDuplicateKeepAnywayBtn, color = colors.bodyText)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                if (hasNonDuplicateTargets || onProceedAnyway != null) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("duplicate_dialog_cancel_btn")
                    ) {
                        Text(strings.cancel, color = colors.mutedText)
                    }
                }
            }
        }
    )
}
