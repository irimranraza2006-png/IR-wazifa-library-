package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ProfileData
import com.example.data.model.WaqtDuplicateChecker
import com.example.data.model.WaqtDuplicateMatch
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.contrastOnAccent

private val FIVE_PRAYER_IDS = setOf("fajr", "zuhr", "asr", "maghrib", "isha")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiCategoryCustomAmalDialog(
    profiles: List<ProfileData>,
    onDismiss: () -> Unit,
    onSave: (
        targets: List<Pair<String, String>>,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int,
        allowDuplicates: Boolean
    ) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    // Map of selected profileId -> chosen sectionId
    val selectedTargets = remember(profiles) {
        mutableStateMapOf<String, String>().apply {
            profiles.firstOrNull()?.let { first ->
                first.sections.firstOrNull()?.let { sec -> put(first.id, sec.id) }
            }
        }
    }

    var title by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var translation by remember { mutableStateOf("") }
    var virtue by remember { mutableStateOf("") }
    var targetCountText by remember { mutableStateOf("1") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var duplicateMatches by remember { mutableStateOf<List<WaqtDuplicateMatch>>(emptyList()) }
    var pendingTargets by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primaryAccent,
        unfocusedBorderColor = colors.glassBorder,
        focusedLabelColor = colors.primaryAccent,
        unfocusedLabelColor = colors.mutedText,
        focusedTextColor = colors.titleText,
        unfocusedTextColor = colors.titleText,
        cursorColor = colors.primaryAccent
    )

    val allFiveSelected = FIVE_PRAYER_IDS.all { id -> selectedTargets.containsKey(id) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
                .testTag("multi_category_custom_amal_dialog"),
            cornerRadius = 26.dp,
            strongSurface = true,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.addCustomAmalTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )

                // Profile multi-select header + "All 5 Prayers" 1-tap toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.selectProfilesLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.bodyText,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = {
                            if (allFiveSelected) {
                                FIVE_PRAYER_IDS.forEach { selectedTargets.remove(it) }
                            } else {
                                profiles.filter { it.id in FIVE_PRAYER_IDS }.forEach { profile ->
                                    if (!selectedTargets.containsKey(profile.id)) {
                                        profile.sections.firstOrNull()?.let { sec ->
                                            selectedTargets[profile.id] = sec.id
                                        }
                                    }
                                }
                            }
                            errorMessage = null
                        },
                        shape = CircleShape,
                        color = if (allFiveSelected) {
                            colors.primaryAccent.copy(alpha = 0.22f)
                        } else {
                            colors.glassSurface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (allFiveSelected) colors.primaryAccent else colors.glassBorder
                        ),
                        modifier = Modifier.testTag("select_all_five_prayers_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DoneAll,
                                contentDescription = null,
                                tint = if (allFiveSelected) colors.primaryAccent else colors.mutedText,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = strings.selectAllFivePrayers,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (allFiveSelected) colors.primaryAccent else colors.bodyText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Prayer profile multi-select chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    profiles.forEach { profile ->
                        val isSelected = selectedTargets.containsKey(profile.id)
                        Surface(
                            onClick = {
                                if (isSelected) {
                                    selectedTargets.remove(profile.id)
                                } else {
                                    profile.sections.firstOrNull()?.let { sec ->
                                        selectedTargets[profile.id] = sec.id
                                    }
                                }
                                errorMessage = null
                            },
                            shape = CircleShape,
                            color = if (isSelected) {
                                colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.16f)
                            } else {
                                colors.glassSurface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("multi_profile_chip_${profile.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = profile.title.get(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) colors.primaryAccent else colors.bodyText,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Per-selected-profile Sub-Category / Section dropdown selector
                val selectedProfiles = profiles.filter { selectedTargets.containsKey(it.id) }
                if (selectedProfiles.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        selectedProfiles.forEach { profile ->
                            if (profile.sections.size > 1) {
                                val chosenSectionId = selectedTargets[profile.id]
                                val chosenSection = profile.sections.firstOrNull { it.id == chosenSectionId }
                                    ?: profile.sections.first()
                                var expanded by remember(profile.id) { mutableStateOf(false) }

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        onClick = { expanded = true },
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.glassSurface,
                                        border = BorderStroke(1.dp, colors.glassBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("section_dropdown_${profile.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${profile.title.get(lang)}: ${strings.selectCategoryForProfile}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.primaryAccent
                                                )
                                                Text(
                                                    text = chosenSection.title.get(lang),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.titleText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Filled.ArrowDropDown,
                                                contentDescription = strings.selectSectionLabel,
                                                tint = colors.mutedText
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false }
                                    ) {
                                        profile.sections.forEach { sec ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = sec.title.get(lang),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = if (sec.id == chosenSection.id) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                onClick = {
                                                    selectedTargets[profile.id] = sec.id
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Amal input fields
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = null
                    },
                    label = { Text(strings.amalTitleLabel) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("multi_amal_title_input")
                )

                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = { Text(strings.arabicTextLabel) },
                    minLines = 2,
                    maxLines = 4,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("multi_amal_arabic_input")
                )

                OutlinedTextField(
                    value = translation,
                    onValueChange = { translation = it },
                    label = { Text(strings.translationInputLabel) },
                    minLines = 2,
                    maxLines = 4,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = virtue,
                    onValueChange = { virtue = it },
                    label = { Text(strings.virtueInputLabel) },
                    minLines = 1,
                    maxLines = 3,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = targetCountText,
                    onValueChange = { input -> targetCountText = input.filter { it.isDigit() }.take(5) },
                    label = { Text(strings.targetCountLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("multi_amal_cancel_btn")
                    ) {
                        Text(strings.cancel, color = colors.bodyText)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            val cleanTitle = title.trim()
                            val targets = selectedTargets.entries.map { it.key to it.value }
                            when {
                                targets.isEmpty() -> errorMessage = strings.selectAtLeastOneProfileError
                                cleanTitle.isEmpty() -> errorMessage = strings.titleRequiredError
                                else -> {
                                    val realDups = WaqtDuplicateChecker.findCustomAmalDuplicates(
                                        title = cleanTitle,
                                        arabic = arabic.trim(),
                                        targetProfileIds = targets.map { it.first },
                                        profiles = profiles,
                                        lang = lang
                                    )
                                    if (realDups.isNotEmpty()) {
                                        duplicateMatches = realDups
                                        pendingTargets = targets
                                    } else {
                                        val count = targetCountText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                        onSave(
                                            targets,
                                            cleanTitle,
                                            arabic.trim(),
                                            translation.trim(),
                                            virtue.trim(),
                                            count,
                                            false
                                        )
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = colors.primaryAccent.contrastOnAccent()
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("multi_amal_save_btn")
                    ) {
                        Text(strings.save, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (duplicateMatches.isNotEmpty()) {
        val dupIds = duplicateMatches.map { it.profileId }.toSet()
        val nonDupTargets = pendingTargets.filter { (pid, _) -> pid !in dupIds }
        val count = targetCountText.toIntOrNull()?.coerceAtLeast(1) ?: 1

        WaqtDuplicateWarningDialog(
            duplicates = duplicateMatches,
            hasNonDuplicateTargets = nonDupTargets.isNotEmpty(),
            onAddNonDuplicatesOnly = if (nonDupTargets.isNotEmpty()) {
                {
                    duplicateMatches = emptyList()
                    onSave(
                        nonDupTargets,
                        title.trim(),
                        arabic.trim(),
                        translation.trim(),
                        virtue.trim(),
                        count,
                        false
                    )
                }
            } else null,
            onProceedAnyway = {
                duplicateMatches = emptyList()
                onSave(
                    pendingTargets,
                    title.trim(),
                    arabic.trim(),
                    translation.trim(),
                    virtue.trim(),
                    count,
                    true
                )
            },
            onDismiss = { duplicateMatches = emptyList() }
        )
    }
}
