package com.example

import com.example.data.repository.FuzzySearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FuzzySearchEngineTest {

    @Test
    fun `bangla spelling variants normalize identically`() {
        assertEquals(
            FuzzySearchEngine.normalizeForFuzzy("নামায"),
            FuzzySearchEngine.normalizeForFuzzy("নামাজ")
        )
        assertEquals(
            FuzzySearchEngine.normalizeForFuzzy("অযু"),
            FuzzySearchEngine.normalizeForFuzzy("ওজু")
        )
        assertEquals(
            FuzzySearchEngine.normalizeForFuzzy("কোরবানী"),
            FuzzySearchEngine.normalizeForFuzzy("কুরবানি")
        )
    }

    @Test
    fun `arabic and urdu diacritics are stripped cleanly`() {
        val withTashkeel = "بِسْمِ اللَّهِ الرَّحْمٰنِ"
        val normalized = FuzzySearchEngine.normalizeForFuzzy(withTashkeel)
        assertTrue(normalized.contains("بسم"))
        assertTrue(normalized.contains("الله"))
    }

    @Test
    fun `english banglish aliases match bangla book content`() {
        val score = FuzzySearchEngine.scoreCandidate(
            rawQuery = "namaz",
            title = "নামাযের ফরয ও ওয়াজিবসমূহ",
            body = "বাহারে শরীয়ত ১ম খণ্ড থেকে নামাযের বিস্তারিত আলোচনা।",
            keywords = listOf("নামায", "আহকাম")
        )
        assertTrue("Expected positive match score for 'namaz', got $score", score > 0)
    }

    @Test
    fun `typo tolerance recovers close spelling errors`() {
        val dist = FuzzySearchEngine.boundedEditDistance("shariat", "sharyat", maxDist = 2)
        assertTrue("Expected edit distance <= 2, got $dist", dist <= 2)

        val score = FuzzySearchEngine.scoreCandidate(
            rawQuery = "ramdan",
            title = "Ramadan fasting rules and virtues",
            body = "Essential rulings for the blessed month of Ramadan."
        )
        assertTrue("Expected fuzzy match score for typo 'ramdan', got $score", score > 0)
    }

    @Test
    fun `unrelated query returns zero score`() {
        val score = FuzzySearchEngine.scoreCandidate(
            rawQuery = "quantum physics telescope",
            title = "অযুর ফরয কয়টি",
            body = "অযুর চারটি ফরয রয়েছে।"
        )
        assertEquals(0, score)
    }
}
