package com.example

import com.example.data.model.AmalItem
import com.example.data.model.AppLanguage
import com.example.data.model.ArabicBlock
import com.example.data.model.CounterPreset
import com.example.data.model.LocalizedText
import com.example.util.AmalStepHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AmalStepHelperTest {

    private fun text(bn: String, en: String = bn, ur: String = bn) =
        LocalizedText(bn = bn, en = en, ur = ur)

    private fun amal(
        id: String,
        target: Int,
        presets: List<Pair<String, Int>>,
        blocksCount: Int = presets.size
    ) = AmalItem(
        id = id,
        profileId = "fajr",
        sectionId = "sec_1",
        serial = "1",
        title = text(id),
        countTarget = target,
        counterPresets = presets.map { (label, t) -> CounterPreset(text(label), t) },
        arabicBlocks = List(blocksCount) { ArabicBlock(arabic = "عربي $it") }
    )

    @Test
    fun threeQuls_progressesSequentiallyAndCompletesOnlyAtNine() {
        val item = amal(
            id = "fajr_m10_1",
            target = 3,
            presets = listOf("সূরা ইখলাস" to 3, "সূরা ফালাক" to 3, "সূরা নাস" to 3)
        )
        val steps = AmalStepHelper.resolveSteps(item, AppLanguage.BANGLA)
        assertEquals(3, steps.size)
        assertEquals(9, AmalStepHelper.effectiveTotalTarget(item, AppLanguage.BANGLA))

        val s0 = AmalStepHelper.computeState(steps, cumulativeCount = 0)
        assertEquals(0, s0.activeStepIndex)
        assertEquals(0, s0.activeStepCurrent)
        assertFalse(s0.allStepsDone)

        // Finishing first Surah (count=3) MUST advance to step 1, NOT finish the whole card
        val s3 = AmalStepHelper.computeState(steps, cumulativeCount = 3)
        assertEquals(1, s3.activeStepIndex)
        assertEquals(0, s3.activeStepCurrent)
        assertEquals(listOf(3, 0, 0), s3.stepCurrentCounts)
        assertFalse(s3.allStepsDone)

        val s6 = AmalStepHelper.computeState(steps, cumulativeCount = 6)
        assertEquals(2, s6.activeStepIndex)
        assertEquals(listOf(3, 3, 0), s6.stepCurrentCounts)
        assertFalse(s6.allStepsDone)

        val s9 = AmalStepHelper.computeState(steps, cumulativeCount = 9)
        assertTrue(s9.allStepsDone)
        assertEquals(listOf(3, 3, 3), s9.stepCurrentCounts)
    }

    @Test
    fun tasbihEFatima_totalShortcutResolvesToHundredNot199() {
        val item = amal(
            id = "fajr_s2_pp6",
            target = 100,
            presets = listOf(
                "সুবহানাল্লাহ" to 33,
                "আলহামদুলিল্লাহ" to 33,
                "আল্লাহু আকবার" to 33,
                "সম্পূর্ণ ১০০ বার" to 100
            ),
            blocksCount = 3
        )
        val steps = AmalStepHelper.resolveSteps(item, AppLanguage.BANGLA)
        assertEquals(4, steps.size)
        assertEquals(listOf(33, 33, 33, 1), steps.map { it.target })
        assertEquals(100, AmalStepHelper.effectiveTotalTarget(item, AppLanguage.BANGLA))

        val at99 = AmalStepHelper.computeState(steps, cumulativeCount = 99)
        assertEquals(3, at99.activeStepIndex)
        assertFalse(at99.allStepsDone)

        val at100 = AmalStepHelper.computeState(steps, cumulativeCount = 100)
        assertTrue(at100.allStepsDone)
    }

    @Test
    fun alternativeTargetCards_staySingleStep() {
        val alt1 = amal("any_s3_1", target = 874, presets = listOf("৮৭৪ বার" to 874, "১০০ বার" to 100), blocksCount = 1)
        val alt2 = amal("fajr_m10_8", target = 10, presets = listOf("১০ বার" to 10, "১০০ বার" to 100), blocksCount = 1)
        assertTrue(AmalStepHelper.resolveSteps(alt1, AppLanguage.BANGLA).isEmpty())
        assertTrue(AmalStepHelper.resolveSteps(alt2, AppLanguage.BANGLA).isEmpty())
        assertEquals(874, AmalStepHelper.effectiveTotalTarget(alt1, AppLanguage.BANGLA))
    }

    @Test
    fun panjGanjFatihaAndHashr_sumCorrectly() {
        val panjGanj = amal("fajr_s2_pp3", 100, listOf("প্রথম" to 100, "দ্বিতীয়" to 72))
        assertEquals(172, AmalStepHelper.effectiveTotalTarget(panjGanj, AppLanguage.BANGLA))

        val fatiha = amal("fajr_s2_5", 7, listOf("ফাতিহা" to 7, "ইখলাস" to 7, "দরূদ" to 3))
        assertEquals(17, AmalStepHelper.effectiveTotalTarget(fatiha, AppLanguage.BANGLA))

        val hashr = amal("fajr_m10_4", 3, listOf("আউযু বিল্লাহ" to 3, "সূরা হাশর" to 1))
        assertEquals(4, AmalStepHelper.effectiveTotalTarget(hashr, AppLanguage.BANGLA))

        val steps = AmalStepHelper.resolveSteps(hashr, AppLanguage.BANGLA)
        val next = AmalStepHelper.incrementStepCumulative(steps, currentCumulative = 3)
        assertEquals(4, next)
        assertEquals(4, AmalStepHelper.incrementStepCumulative(steps, currentCumulative = 4))
    }

    @Test
    fun cumulativeOffsetBefore_returnsStartOfEachStep() {
        val item = amal("four_duas", 10, listOf("১" to 10, "২" to 10, "৩" to 10, "৪" to 10))
        val steps = AmalStepHelper.resolveSteps(item, AppLanguage.BANGLA)
        assertEquals(0, AmalStepHelper.cumulativeOffsetBefore(steps, 0))
        assertEquals(10, AmalStepHelper.cumulativeOffsetBefore(steps, 1))
        assertEquals(20, AmalStepHelper.cumulativeOffsetBefore(steps, 2))
        assertEquals(30, AmalStepHelper.cumulativeOffsetBefore(steps, 3))
    }
}
