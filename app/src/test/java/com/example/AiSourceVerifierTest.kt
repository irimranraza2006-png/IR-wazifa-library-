package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajItem
import com.example.data.repository.AiSourceVerifier
import com.example.data.repository.SourceVerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiSourceVerifierTest {

    private val urduCollection = RuhaniCollectionMeta(
        id = "bahar_e_shariat_ur_vol1",
        title = "بہارِ شریعت — جلد ۱ (اردو فائنل)",
        subtitle = "صفحات ۱–۱۲۳۵",
        count = 167
    )

    private val banglaSummaryCollection = RuhaniCollectionMeta(
        id = "bahar_e_shariat_bn_vol1",
        title = "বাহারে শরীয়ত — খণ্ড ১ (বাংলা ফাইনাল)",
        subtitle = "পৃষ্ঠা ১–১২৩৫",
        count = 198
    )

    private val directItem = RuhaniIlajItem(
        id = "dua_wudu_01",
        collectionId = "namaz_ahkam",
        serial = 5,
        title = "অযুর ফরয কয়টি",
        arabic = "يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ",
        body = "অযুতে চারটি ফরয: মুখমণ্ডল ধৌত করা, কনুইসহ উভয় হাত ধৌত করা, মাথার চার ভাগের এক ভাগ মাসাহ করা এবং টাখনুসহ উভয় পা ধৌত করা।",
        source = "নামাযের আহকাম (হানাফী)",
        category = RuhaniCategory.HEART,
        countTarget = 1,
        suggestedTargets = emptyList(),
        keywords = listOf("অযু", "ফরয", "নামায")
    )

    private val baharBnItem = RuhaniIlajItem(
        id = "bahar_bn_v1_012",
        collectionId = "bahar_e_shariat_bn_vol1",
        serial = 12,
        title = "পৃষ্ঠা ১১১–১২০",
        arabic = "",
        body = "ঈমান ও আকীদা সম্পর্কে সহজ বাংলায় সংক্ষিপ্ত ব্যাখ্যা। তাওহীদ ও রিসালাতের মৌলিক বিশ্বাস অন্তরে দৃঢ় রাখা ফরয।",
        source = "বাহারে শরীয়ত — খণ্ড ১ (বাংলা, ফাইনাল)",
        category = RuhaniCategory.HEART,
        countTarget = 1,
        suggestedTargets = emptyList(),
        keywords = listOf("ঈমান", "আকীদা", "তাওহীদ", "বাহারে শরীয়ত")
    )

    private val baharUrItem = RuhaniIlajItem(
        id = "bahar_ur_v1_001",
        collectionId = "bahar_e_shariat_ur_vol1",
        serial = 1,
        title = "صفحات 1–10 — عقائد",
        arabic = "",
        body = "عقائد متعلقہ ذات و صفات اور توحید و رسالت کی ضروری تفصیل بہار شریعت جلد اول میں بیان کی گئی ہے۔",
        source = "بہارِ شریعت — جلد ۱ (اردو، فائنل)",
        category = RuhaniCategory.HEART,
        countTarget = 1,
        suggestedTargets = emptyList(),
        keywords = listOf("عقائد", "توحید", "بہار شریعت")
    )

    @Test
    fun `empty citations return unverified caution`() {
        val report = AiSourceVerifier.verifyReply(
            replyText = "এটি সাধারণ পরামর্শ মাত্র।",
            recommendedItems = emptyList(),
            collections = listOf(banglaSummaryCollection)
        )
        assertEquals(SourceVerificationStatus.UNVERIFIED_CAUTION, report.status)
        assertTrue(report.citations.isEmpty())
    }

    @Test
    fun `unrelated reply with attached item returns unverified caution instead of false positive`() {
        val report = AiSourceVerifier.verifyReply(
            replyText = "আজকে ঢাকার আবহাওয়া রোদ্রোজ্জ্বল এবং তাপমাত্রা ৩০ ডিগ্রি সেলসিয়াস।",
            recommendedItems = listOf(directItem),
            collections = listOf(banglaSummaryCollection)
        )
        assertEquals(SourceVerificationStatus.UNVERIFIED_CAUTION, report.status)
        assertTrue(report.citations.isEmpty())
    }

    @Test
    fun `matching direct source reply returns verified exact and extracts quote`() {
        val reply = "নামাযের আহকাম (হানাফী) অনুসারে অযুর ফরয চারটি: মুখমণ্ডল ধৌত করা, কনুইসহ উভয় হাত ধৌত করা, মাথা মাসাহ করা এবং টাখনুসহ উভয় পা ধৌত করা।"
        val report = AiSourceVerifier.verifyReply(
            replyText = reply,
            recommendedItems = listOf(directItem),
            collections = listOf(banglaSummaryCollection)
        )
        assertEquals(SourceVerificationStatus.VERIFIED_EXACT, report.status)
        assertFalse(report.citations.first().isTranslatedSummary)
        assertTrue(report.citations.first().originalArabicOrUrduSnippet.isNotBlank())
    }

    @Test
    fun `matching bangla bahar-e-shariat reply returns verified summary not verbatim`() {
        val reply = "বাহারে শরীয়ত — খণ্ড ১ (বাংলা ফাইনাল) অনুযায়ী ঈমান ও আকীদা এবং তাওহীদ ও রিসালাতের মৌলিক বিশ্বাস অন্তরে দৃঢ় রাখা ফরয।"
        val report = AiSourceVerifier.verifyReply(
            replyText = reply,
            recommendedItems = listOf(baharBnItem),
            collections = listOf(banglaSummaryCollection)
        )
        assertEquals(SourceVerificationStatus.VERIFIED_SUMMARY, report.status)
        assertTrue(report.citations.first().isTranslatedSummary)
        assertTrue(report.cautionNote(AppLanguage.BANGLA).contains("হুবহু অনুলিপি নয়"))
    }

    @Test
    fun `matching urdu bahar-e-shariat reply returns verified exact`() {
        val reply = "بہارِ شریعت — جلد ۱ (اردو فائنل) میں عقائد متعلقہ ذات و صفات اور توحید و رسالت کی ضروری تفصیل بیان کی گئی ہے۔"
        val report = AiSourceVerifier.verifyReply(
            replyText = reply,
            recommendedItems = listOf(baharUrItem),
            collections = listOf(urduCollection)
        )
        assertEquals(SourceVerificationStatus.VERIFIED_EXACT, report.status)
        assertFalse(report.citations.first().isTranslatedSummary)
    }

    @Test
    fun `single weak keyword overlap returns unverified caution`() {
        val reply = "সাধারণ আলোচনায় অযু ও পবিত্রতার প্রসঙ্গ এসেছে।"
        val report = AiSourceVerifier.verifyReply(
            replyText = reply,
            recommendedItems = listOf(directItem),
            collections = listOf(banglaSummaryCollection)
        )
        assertEquals(SourceVerificationStatus.UNVERIFIED_CAUTION, report.status)
    }

    @Test
    fun `two matching keywords without full quote returns partial support not verified`() {
        val reply = "সংক্ষেপে বলা যায় এখানে অযু এবং ফরয বিষয়ে আলোচনা রয়েছে।"
        val report = AiSourceVerifier.verifyReply(
            replyText = reply,
            recommendedItems = listOf(directItem),
            collections = listOf(banglaSummaryCollection)
        )
        assertEquals(SourceVerificationStatus.PARTIAL_SUPPORT, report.status)
    }
}
