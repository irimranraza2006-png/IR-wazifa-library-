package com.example.util

import com.example.data.model.AmalItem
import com.example.data.model.AppLanguage

data class AmalStepSpec(
    val index: Int,
    val label: String,
    val target: Int,
    val blockIndex: Int? = null
)

data class AmalStepState(
    val steps: List<AmalStepSpec>,
    val totalTarget: Int,
    val activeStepIndex: Int,
    val stepCurrentCounts: List<Int>,
    val allStepsDone: Boolean
) {
    val activeStep: AmalStepSpec get() = steps[activeStepIndex]
    val activeStepCurrent: Int get() = stepCurrentCounts[activeStepIndex]
    val activeStepTarget: Int get() = activeStep.target
    val isMultiStep: Boolean get() = steps.size > 1
}

object AmalStepHelper {

    private val ALTERNATIVE_AMAL_IDS = setOf(
        "any_s1_4",
        "any_s3_1",
        "any_s3_2",
        "fajr_m10_8",
        "asr_e10_8"
    )

    private fun isTotalShortcutPreset(label: String, target: Int, previousSum: Int): Boolean {
        val norm = label.lowercase()
        val mentionsComplete = norm.contains("সম্পূর্ণ") ||
            norm.contains("مکمل") ||
            norm.contains("complete") ||
            norm.contains("total") ||
            norm.contains("full 100")
        return mentionsComplete && target > 1 && previousSum >= 60 && target in previousSum..(previousSum + 2)
    }

    /**
     * Resolves an [AmalItem] into sequential steps when a single card bundles
     * multiple Surahs, Duas, Wazifas, or Tasbih phases (e.g. 3 Quls 3+3+3,
     * 4 Quranic Duas 10+10+10+10, Panj Ganj 100+72, Tasbih-e-Fatima 33+33+33+1,
     * Fatiha-e-Silsila 7+7+3, A'udhu+Hashr 3+1).
     *
     * Alternative-target cards (e.g., 874 vs 100) stay single-step.
     */
    fun resolveSteps(amal: AmalItem, language: AppLanguage): List<AmalStepSpec> {
        if (!amal.hasCounter) return emptyList()
        if (amal.id in ALTERNATIVE_AMAL_IDS) return emptyList()

        val presets = amal.counterPresets
        if (presets.size <= 1) return emptyList()

        val resolved = mutableListOf<AmalStepSpec>()
        var runningSum = 0

        presets.forEachIndexed { idx, preset ->
            val label = preset.label.get(language).trim()
            val target = preset.target.coerceAtLeast(1)

            if (idx == presets.lastIndex && isTotalShortcutPreset(label, target, runningSum)) {
                val remainder = target - runningSum
                if (remainder > 0) {
                    val finalLabel = when (language) {
                        AppLanguage.BANGLA -> "পূর্ণ করতে ($remainder বার)"
                        AppLanguage.URDU -> "مکمل کرنے کے لیے ($remainder بار)"
                        AppLanguage.ENGLISH -> "To complete (${remainder}x)"
                    }
                    resolved.add(
                        AmalStepSpec(
                            index = resolved.size,
                            label = finalLabel,
                            target = remainder,
                            blockIndex = if (amal.arabicBlocks.size > 1) {
                                resolved.size.coerceAtMost(amal.arabicBlocks.lastIndex)
                            } else null
                        )
                    )
                }
                return@forEachIndexed
            }

            // Map preset cleanly to its matching arabicBlock when counts align
            val blockIndex = if (amal.arabicBlocks.size == presets.size) {
                idx
            } else if (amal.arabicBlocks.size > 1 && resolved.size < amal.arabicBlocks.size) {
                resolved.size
            } else {
                null
            }

            resolved.add(
                AmalStepSpec(
                    index = resolved.size,
                    label = label,
                    target = target,
                    blockIndex = blockIndex
                )
            )
            runningSum += target
        }

        return if (resolved.size > 1) resolved else emptyList()
    }

    /**
     * Computes the cumulative total target for an amal (sum of all sequential steps,
     * or fallback to `amal.countTarget`).
     */
    fun effectiveTotalTarget(amal: AmalItem, language: AppLanguage): Int {
        val steps = resolveSteps(amal, language)
        return if (steps.isNotEmpty()) steps.sumOf { it.target } else amal.countTarget.coerceAtLeast(1)
    }

    /**
     * Maps a single persisted cumulative [currentCount] into per-step counts
     * and determines the currently active (first incomplete) step.
     */
    fun computeState(
        steps: List<AmalStepSpec>,
        cumulativeCount: Int,
        manualSelectedIndex: Int? = null
    ): AmalStepState {
        val total = steps.sumOf { it.target }.coerceAtLeast(1)
        val clamped = cumulativeCount.coerceAtLeast(0)
        var remaining = clamped
        val counts = steps.map { step ->
            val taken = remaining.coerceIn(0, step.target)
            remaining -= taken
            taken
        }
        val firstIncomplete = steps.indices.firstOrNull { counts[it] < steps[it].target }
        val allDone = firstIncomplete == null
        val activeIdx = when {
            manualSelectedIndex != null && manualSelectedIndex in steps.indices -> manualSelectedIndex
            firstIncomplete != null -> firstIncomplete
            else -> steps.lastIndex
        }
        return AmalStepState(
            steps = steps,
            totalTarget = total,
            activeStepIndex = activeIdx,
            stepCurrentCounts = counts,
            allStepsDone = allDone
        )
    }

    /**
     * Computes the next cumulative count when the user taps +1 on the active step.
     * Guarantees counting strictly advances the active incomplete step.
     */
    fun incrementStepCumulative(
        steps: List<AmalStepSpec>,
        currentCumulative: Int
    ): Int {
        val total = steps.sumOf { it.target }
        return (currentCumulative + 1).coerceAtMost(total)
    }

    /**
     * Computes the cumulative offset right at the start of [stepIndex] so jumping
     * to a step never falsely completes prior steps if the user is just viewing it.
     */
    fun cumulativeOffsetBefore(steps: List<AmalStepSpec>, stepIndex: Int): Int =
        steps.take(stepIndex.coerceIn(0, steps.size)).sumOf { it.target }
}
