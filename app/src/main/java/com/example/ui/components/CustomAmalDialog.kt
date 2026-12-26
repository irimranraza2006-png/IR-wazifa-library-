package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AmalItem
import com.example.data.model.ProfileData
import com.example.data.model.WaqtDuplicateChecker
import com.example.data.model.WaqtDuplicateMatch
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.contrastOnAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomAmalDialog(
    profile: ProfileData,
    editingAmal: AmalItem?,
    onSave: (
        existingId: String?,
        sectionId: String,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int,
        allowDuplicates: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val language = LocalAppSettings.current.language

    var selectedSectionId by remember(editingAmal?.id) {
        mutableStateOf(editingAmal?.sectionId ?: profile.sections.firstOrNull()?.id.orEmpty())
    }
    var title by remember(editingAmal?.id) {
        mutableStateOf(editingAmal?.title?.get(language).orEmpty())
    }
    var arabic by remember(editingAmal?.id) {
        mutableStateOf(editingAmal?.arabicBlocks?.firstOrNull()?.arabic.orEmpty())
    }
    var translation by remember(editingAmal?.id) {
        mutableStateOf(editingAmal?.translation?.get(language).orEmpty())
    }
    var virtue by remember(editingAmal?.id) {
        mutableStateOf(editingAmal?.virtue?.get(language).orEmpty())
    }
    var targetText by remember(editingAmal?.id) {
        mutableStateOf((editingAmal?.countTarget ?: 1).toString())
    }
    var showError by remember { mutableStateOf(false) }
    var duplicateMatches by remember { mutableStateOf<List<WaqtDuplicateMatch>>(emptyList()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.glassBorder),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (editingAmal == null) strings.addCustomAmalTitle else strings.editCustomAmalTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )

                if (profile.sections.size > 1) {
                    Text(
                        text = strings.selectSectionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mutedText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        profile.sections.forEach { sec ->
                            val selected = sec.id == selectedSectionId
                            GlassPillButton(
                                onClick = { selectedSectionId = sec.id },
                                selected = selected,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = sec.title.get(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.primaryAccent else colors.bodyText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showError = false
                    },
                    label = { Text(strings.amalTitleLabel) },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(strings.titleRequiredError) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_amal_title_input")
                )

                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = { Text(strings.arabicTextLabel) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_amal_arabic_input")
                )

                OutlinedTextField(
                    value = translation,
                    onValueChange = { translation = it },
                    label = { Text(strings.translationInputLabel) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_amal_translation_input")
                )

                OutlinedTextField(
                    value = virtue,
                    onValueChange = { virtue = it },
                    label = { Text(strings.virtueInputLabel) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_amal_virtue_input")
                )

                OutlinedTextField(
                    value = targetText,
                    onValueChange = { raw -> targetText = raw.filter { it.isDigit() } },
                    label = { Text(strings.targetCountLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_amal_count_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("custom_amal_cancel_btn")
                    ) {
                        Text(strings.cancel, color = colors.mutedText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                showError = true
                            } else {
                                val realDups = WaqtDuplicateChecker.findCustomAmalDuplicates(
                                    title = title,
                                    arabic = arabic,
                                    targetProfileIds = listOf(profile.id),
                                    profiles = listOf(profile),
                                    lang = language,
                                    excludeAmalId = editingAmal?.id
                                )
                                if (realDups.isNotEmpty()) {
                                    duplicateMatches = realDups
                                } else {
                                    val parsedCount = targetText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                    onSave(
                                        editingAmal?.id,
                                        selectedSectionId.ifEmpty { profile.sections.first().id },
                                        title,
                                        arabic,
                                        translation,
                                        virtue,
                                        parsedCount,
                                        false
                                    )
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = colors.primaryAccent.contrastOnAccent()
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("custom_amal_save_btn")
                    ) {
                        Text(strings.save, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (duplicateMatches.isNotEmpty()) {
        WaqtDuplicateWarningDialog(
            duplicates = duplicateMatches,
            hasNonDuplicateTargets = false,
            onProceedAnyway = {
                val parsedCount = targetText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                duplicateMatches = emptyList()
                onSave(
                    editingAmal?.id,
                    selectedSectionId.ifEmpty { profile.sections.first().id },
                    title,
                    arabic,
                    translation,
                    virtue,
                    parsedCount,
                    true
                )
            },
            onDismiss = { duplicateMatches = emptyList() }
        )
    }
}

@Composable
fun ConfirmDeleteAmalDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        title = {
            Text(
                text = strings.confirmDeleteTitle,
                color = colors.titleText,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = strings.confirmDeleteBody,
                color = colors.bodyText
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("confirm_delete_amal_btn")
            ) {
                Text(strings.delete)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = colors.mutedText)
            }
        }
    )
}
