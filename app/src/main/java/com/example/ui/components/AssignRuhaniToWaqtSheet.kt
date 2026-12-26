package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomAmalEntity
import com.example.data.model.ProfileData
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.WaqtDuplicateChecker
import com.example.data.model.WaqtDuplicateMatch
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.contrastOnAccent

private val FIVE_WAQT_DEFAULT_SECTIONS = mapOf(
    "fajr" to "fajr_s2",
    "zuhr" to "zuhr_s1",
    "asr" to "asr_s1",
    "maghrib" to "maghrib_s2",
    "isha" to "isha_s1"
)

private val MORNING_EVENING_DEFAULTS = mapOf(
    "fajr" to "fajr_s3",
    "asr" to "asr_s2"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AssignRuhaniToWaqtSheet(
    items: List<RuhaniIlajItem>,
    profiles: List<ProfileData>,
    existingCustomAmals: List<CustomAmalEntity>,
    onConfirmSingle: (item: RuhaniIlajItem, targets: List<Pair<String, String>>, countTarget: Int, allowDuplicates: Boolean) -> Unit,
    onConfirmBatch: (items: List<RuhaniIlajItem>, targets: List<Pair<String, String>>, allowDuplicates: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    if (items.isEmpty()) return

    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language
    val isSingle = items.size == 1
    val singleItem = items.first()

    // Detect existing assignments for single item (by exact ruhani ID)
    val existingSingleEntities = remember(singleItem.id, existingCustomAmals) {
        if (!isSingle) emptyList()
        else {
            val prefix = "ruhani_${singleItem.id}_"
            existingCustomAmals.filter { it.id.startsWith(prefix) }
        }
    }
    val existingSingleTargets = remember(existingSingleEntities) {
        existingSingleEntities.associate { it.profileId to it.sectionId }
    }
    val existingSingleCount = remember(existingSingleEntities, singleItem.countTarget) {
        existingSingleEntities.firstOrNull()?.countTarget ?: singleItem.countTarget
    }

    // Real duplicate check against ALL amals (built-in + custom) in every Waqt profile
    val singleContentDuplicateByProfile = remember(singleItem.id, profiles, lang, isSingle) {
        if (!isSingle) emptyMap()
        else profiles.mapNotNull { profile ->
            WaqtDuplicateChecker.findRuhaniDuplicateInProfile(
                item = singleItem,
                profile = profile,
                lang = lang,
                ignoreOwnRuhaniId = true
            )?.let { match -> profile.id to match }
        }.toMap()
    }

    // Build suggested default targets map (profileId -> sectionId)
    val suggestedMap = remember(items, profiles) {
        val map = linkedMapOf<String, String>()
        val explicitJuma = (listOf(singleItem.title, singleItem.body, singleItem.source) + singleItem.keywords)
            .any { txt ->
                txt.contains("জুমা") ||
                    txt.contains("জুমুআ") ||
                    txt.contains("জুম্মা") ||
                    txt.contains("শুক্র") ||
                    txt.contains("juma", ignoreCase = true) ||
                    txt.contains("jummah", ignoreCase = true) ||
                    txt.contains("friday", ignoreCase = true)
            }
        val sourceTargets = singleItem.suggestedTargets.let { targets ->
            if (explicitJuma || targets.all { it.profileId == "juma" }) targets
            else targets.filter { it.profileId != "juma" }
        }
        sourceTargets.forEach { ref ->
            val profile = profiles.firstOrNull { it.id == ref.profileId }
            val validSec = profile?.sections?.firstOrNull { it.id == ref.sectionId }?.id
                ?: profile?.sections?.firstOrNull()?.id
            if (profile != null && validSec != null) {
                map[profile.id] = validSec
            }
        }
        if (map.isEmpty()) {
            profiles.firstOrNull { it.id == "anytime" }?.let { p ->
                p.sections.firstOrNull()?.id?.let { map[p.id] = it }
            }
        }
        map
    }

    // Selected profileId -> sectionId
    val selectedTargets = remember(items, existingSingleTargets) {
        mutableStateMapOf<String, String>().apply {
            if (isSingle && existingSingleTargets.isNotEmpty()) {
                putAll(existingSingleTargets)
            } else {
                putAll(suggestedMap)
            }
        }
    }

    var countInput by remember(singleItem.id, existingSingleCount) {
        mutableStateOf(existingSingleCount.coerceAtLeast(1).toString())
    }
    var validationError by remember { mutableStateOf(false) }
    var pendingDuplicateMatches by remember { mutableStateOf<List<WaqtDuplicateMatch>>(emptyList()) }
    var pendingOrderedTargets by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var pendingParsedCount by remember { mutableStateOf(singleItem.countTarget.coerceAtLeast(1)) }
    var pendingIsNoOpSameTargets by remember { mutableStateOf(false) }

    fun defaultSectionFor(profile: ProfileData): String {
        val suggested = suggestedMap[profile.id]
        if (suggested != null && profile.sections.any { it.id == suggested }) return suggested
        val fiveDef = FIVE_WAQT_DEFAULT_SECTIONS[profile.id]
        if (fiveDef != null && profile.sections.any { it.id == fiveDef }) return fiveDef
        return profile.sections.firstOrNull()?.id ?: ""
    }

    fun applyPreset(preset: Map<String, String>) {
        selectedTargets.clear()
        preset.forEach { (pid, sid) ->
            val p = profiles.firstOrNull { it.id == pid } ?: return@forEach
            val resolvedSid = p.sections.firstOrNull { it.id == sid }?.id
                ?: p.sections.firstOrNull()?.id ?: return@forEach
            selectedTargets[pid] = resolvedSid
        }
        validationError = false
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassSurfaceStrong,
        contentColor = colors.titleText,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.ruhaniAssignSheetTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.ruhaniAssignSheetSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("assign_waqt_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.close,
                        tint = colors.mutedText
                    )
                }
            }

            // Item(s) Summary Pill
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        if (isSingle) {
                            Text(
                                text = singleItem.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (singleItem.arabic.isNotBlank()) {
                                Text(
                                    text = singleItem.arabic,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.primaryAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = "${formatDigits(items.size, lang)} ${strings.amalsCountSuffix}",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = items.take(3).joinToString(", ") { it.title } +
                                    if (items.size > 3) " ..." else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Scrollable body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick 1-Tap Waqt Presets
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (suggestedMap.isNotEmpty()) {
                        QuickPresetChip(
                            label = strings.ruhaniPresetSuggested,
                            active = selectedTargets.keys == suggestedMap.keys,
                            onClick = { applyPreset(suggestedMap) },
                            testTag = "preset_suggested_waqt"
                        )
                    }
                    QuickPresetChip(
                        label = strings.ruhaniPresetFiveWaqts,
                        active = selectedTargets.keys == FIVE_WAQT_DEFAULT_SECTIONS.keys,
                        onClick = { applyPreset(FIVE_WAQT_DEFAULT_SECTIONS) },
                        testTag = "preset_five_waqt"
                    )
                    QuickPresetChip(
                        label = strings.ruhaniPresetMorningEvening,
                        active = selectedTargets.keys == MORNING_EVENING_DEFAULTS.keys,
                        onClick = { applyPreset(MORNING_EVENING_DEFAULTS) },
                        testTag = "preset_morning_evening"
                    )
                    QuickPresetChip(
                        label = strings.ruhaniPresetAllWaqts,
                        active = selectedTargets.size == profiles.size && profiles.isNotEmpty(),
                        onClick = {
                            applyPreset(
                                profiles.associate { p -> p.id to defaultSectionFor(p) }
                            )
                        },
                        testTag = "preset_all_waqt"
                    )
                }

                // Target count input for single item
                if (isSingle) {
                    OutlinedTextField(
                        value = countInput,
                        onValueChange = { next ->
                            if (next.all { it.isDigit() } && next.length <= 6) {
                                countInput = next
                            }
                        },
                        label = { Text(strings.targetCountLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primaryAccent,
                            unfocusedBorderColor = colors.glassBorder,
                            focusedTextColor = colors.titleText,
                            unfocusedTextColor = colors.titleText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assign_waqt_count_input")
                    )
                }

                // Waqt Profile Checkboxes + Inline Section Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    profiles.forEach { profile ->
                        val isSelected = selectedTargets.containsKey(profile.id)
                        val selectedSecId = selectedTargets[profile.id]
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("assign_waqt_row_${profile.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) {
                                colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.09f)
                            } else {
                                colors.glassSurface
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.3.dp else 1.dp,
                                color = if (isSelected) colors.primaryAccent.copy(alpha = 0.55f) else colors.glassBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            if (isSelected) {
                                                selectedTargets.remove(profile.id)
                                            } else {
                                                val sec = defaultSectionFor(profile)
                                                if (sec.isNotBlank()) {
                                                    selectedTargets[profile.id] = sec
                                                }
                                            }
                                            validationError = false
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        contentDescription = profile.title.get(lang),
                                        tint = if (isSelected) colors.primaryAccent else colors.mutedText,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = profile.title.get(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val alreadyById = isSingle && existingSingleTargets.containsKey(profile.id)
                                        val alreadyByContent = isSingle && singleContentDuplicateByProfile.containsKey(profile.id)
                                        if (alreadyById || alreadyByContent) {
                                            Text(
                                                text = strings.waqtDuplicateAlreadyHereBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.doneAccent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                // Section selector chips when profile is selected and has >1 section
                                if (isSelected && profile.sections.size > 1) {
                                    FlowRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 30.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        profile.sections.forEach { sec ->
                                            val secActive = selectedSecId == sec.id
                                            Surface(
                                                onClick = { selectedTargets[profile.id] = sec.id },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (secActive) {
                                                    colors.primaryAccent
                                                } else {
                                                    colors.glassSurfaceStrong
                                                },
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (secActive) colors.primaryAccent else colors.glassBorder
                                                )
                                            ) {
                                                Text(
                                                    text = sec.title.get(lang).substringAfter(": ").ifBlank { sec.title.get(lang) },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (secActive) colors.primaryAccent.contrastOnAccent() else colors.bodyText,
                                                    fontWeight = if (secActive) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (validationError) {
                    Text(
                        text = strings.selectAtLeastOneProfileError,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Primary 1-Click Confirm CTA
            val selectedCount = selectedTargets.size
            val ctaText = when {
                isSingle && selectedCount == 0 && existingSingleTargets.isNotEmpty() ->
                    strings.ruhaniRemovedFromWaqtsMsg
                selectedCount > 0 ->
                    "${strings.ruhaniConfirmOneClickBtn} (${formatDigits(selectedCount, lang)})"
                else ->
                    strings.ruhaniConfirmOneClickBtn
            }

            Button(
                onClick = {
                    val orderedTargets = profiles.mapNotNull { p ->
                        selectedTargets[p.id]?.let { secId -> p.id to secId }
                    }
                    if (!isSingle && orderedTargets.isEmpty()) {
                        validationError = true
                        return@Button
                    }
                    if (isSingle && orderedTargets.isEmpty() && existingSingleTargets.isEmpty()) {
                        validationError = true
                        return@Button
                    }
                    if (isSingle) {
                        val parsedCount = countInput.toIntOrNull()?.coerceAtLeast(1) ?: singleItem.countTarget
                        val selectedMap = orderedTargets.toMap()
                        val sameExactWaqtAndCount =
                            existingSingleTargets.isNotEmpty() &&
                                selectedMap == existingSingleTargets &&
                                parsedCount == existingSingleCount

                        // Check newly added Waqts for genuine built-in/custom content duplicates
                        val contentDups = orderedTargets.mapNotNull { (pid, _) ->
                            if (pid !in existingSingleTargets) singleContentDuplicateByProfile[pid] else null
                        }

                        if (sameExactWaqtAndCount) {
                            val existingDups = orderedTargets.mapNotNull { (pid, _) ->
                                val p = profiles.firstOrNull { it.id == pid } ?: return@mapNotNull null
                                WaqtDuplicateMatch(
                                    profileId = p.id,
                                    profileTitle = p.title.get(lang),
                                    matchedAmalTitle = singleItem.title,
                                    candidateTitle = singleItem.title,
                                    isExactRuhaniIdMatch = true
                                )
                            }
                            pendingDuplicateMatches = existingDups
                            pendingOrderedTargets = orderedTargets
                            pendingParsedCount = parsedCount
                            pendingIsNoOpSameTargets = true
                            return@Button
                        }

                        if (contentDups.isNotEmpty()) {
                            pendingDuplicateMatches = contentDups
                            pendingOrderedTargets = orderedTargets
                            pendingParsedCount = parsedCount
                            pendingIsNoOpSameTargets = false
                            return@Button
                        }

                        onConfirmSingle(singleItem, orderedTargets, parsedCount, false)
                        onDismiss()
                    } else {
                        // Batch mode: check every (item, selectedProfile) pair against real profile.allAmals
                        val batchDups = mutableListOf<WaqtDuplicateMatch>()
                        orderedTargets.forEach { (pid, _) ->
                            val profile = profiles.firstOrNull { it.id == pid } ?: return@forEach
                            items.forEach { batchItem ->
                                WaqtDuplicateChecker.findRuhaniDuplicateInProfile(
                                    item = batchItem,
                                    profile = profile,
                                    lang = lang,
                                    ignoreOwnRuhaniId = false
                                )?.let { batchDups.add(it) }
                            }
                        }
                        if (batchDups.isNotEmpty()) {
                            pendingDuplicateMatches = batchDups
                            pendingOrderedTargets = orderedTargets
                            pendingIsNoOpSameTargets = false
                            return@Button
                        }
                        onConfirmBatch(items, orderedTargets, false)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryAccent,
                    contentColor = colors.primaryAccent.contrastOnAccent()
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("assign_waqt_confirm_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.AddTask,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = ctaText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (pendingDuplicateMatches.isNotEmpty()) {
        val dupProfileIds = pendingDuplicateMatches.map { it.profileId }.toSet()
        val preservedExistingTargets = if (isSingle) {
            pendingOrderedTargets.filter { (pid, _) -> pid in existingSingleTargets }
        } else {
            emptyList()
        }
        val cleanNewSingleTargets = if (isSingle) {
            pendingOrderedTargets.filter { (pid, _) -> pid !in existingSingleTargets && pid !in dupProfileIds }
        } else {
            emptyList()
        }
        val safeMergedSingleTargets = (preservedExistingTargets + cleanNewSingleTargets).distinctBy { it.first }

        // In batch mode, even if every profile has at least one duplicate, some (item, profile) pairs can still be clean!
        val totalBatchPairs = if (isSingle) 0 else items.size * pendingOrderedTargets.size
        val dupBatchPairs = if (isSingle) 0 else pendingDuplicateMatches.size
        val hasCleanBatchPairs = !isSingle && totalBatchPairs > dupBatchPairs
        val hasCleanTargets = !pendingIsNoOpSameTargets && if (isSingle) {
            cleanNewSingleTargets.isNotEmpty()
        } else {
            hasCleanBatchPairs
        }

        WaqtDuplicateWarningDialog(
            duplicates = pendingDuplicateMatches,
            hasNonDuplicateTargets = hasCleanTargets,
            onAddNonDuplicatesOnly = if (hasCleanTargets) {
                {
                    if (isSingle) {
                        onConfirmSingle(singleItem, safeMergedSingleTargets, pendingParsedCount, false)
                    } else {
                        // ViewModel filters duplicates strictly per (item, target) pair so all clean pairs are added!
                        onConfirmBatch(items, pendingOrderedTargets, false)
                    }
                    pendingDuplicateMatches = emptyList()
                    onDismiss()
                }
            } else null,
            onProceedAnyway = if (!pendingIsNoOpSameTargets) {
                {
                    if (isSingle) {
                        onConfirmSingle(singleItem, pendingOrderedTargets, pendingParsedCount, true)
                    } else {
                        onConfirmBatch(items, pendingOrderedTargets, true)
                    }
                    pendingDuplicateMatches = emptyList()
                    onDismiss()
                }
            } else null,
            onDismiss = { pendingDuplicateMatches = emptyList() }
        )
    }
}

@Composable
private fun QuickPresetChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) {
            colors.primaryAccent
        } else {
            colors.glassSurface
        },
        border = BorderStroke(
            1.dp,
            if (active) colors.primaryAccent else colors.glassBorder
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) colors.primaryAccent.contrastOnAccent() else colors.bodyText,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
