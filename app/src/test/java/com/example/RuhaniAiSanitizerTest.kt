package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.data.repository.RuhaniAiChatService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuhaniAiSanitizerTest {

    @Test
    fun fixesCorruptedNimnoktoAndMidWordArabicWithoutTouchingStandaloneArabic() {
        val raw = "পবিত্র অবস্থায় নিমاتোক্ত আমলগুলো করুন।\n" +
            "(খ) بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ সহকারে সূরা ফাতিহা পড়ুন।\n" +
            "শিশুদের সুরتক্ষা ও হেফায◌ত এবং রَাখুন اتো।"

        val cleaned = RuhaniAiChatService.sanitizeAiVisibleText(raw, isFinal = true)

        assertTrue("Expected 'নিম্নোক্ত' restored, got: $cleaned", cleaned.contains("নিম্নোক্ত"))
        assertFalse("Corrupted 'নিমاتোক্ত' must not remain", cleaned.contains("নিমاتোক্ত"))
        assertTrue("Mid-word Arabic inside Bengali should be stripped, got: $cleaned", cleaned.contains("সুরক্ষা"))
        assertTrue("Dotted circle placeholder should be stripped, got: $cleaned", cleaned.contains("হেফাযত"))
        assertFalse("Stray Arabic harakat on Bengali must be removed, got: $cleaned", cleaned.contains("রَ"))
        assertFalse("Stray Arabic glued before Bengali matra must be removed, got: $cleaned", cleaned.contains("اتো"))
        assertTrue("Standalone vocalized Arabic must remain intact", cleaned.contains("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"))
    }

    @Test
    fun replacesUnlabeledChildProtectionTransliterationWithPureArabicSingleLine() {
        val raw = "(ক) আঊযু কালিমাতিল্লাহিত তামাতি মিন কুল্লি শায়তানি ওয়া হামাতি ওয়া মিন কুল্লি আইনিন লামাতি।\n" +
            "অর্থ: আমি আল্লাহর পূর্ণাঙ্গ কালিমার মাধ্যমে সমস্ত শয়তান থেকে আশ্রয় চাচ্ছি।"

        val cleaned = RuhaniAiChatService.sanitizeAiVisibleText(raw, isFinal = true)

        assertTrue("Must keep list marker and pure vocalized Arabic", cleaned.contains("(ক) ${RuhaniAiChatService.CHILD_PROTECTION_DUA_ARABIC}"))
        assertFalse("No Bangla transliteration must remain", cleaned.contains("কালিমাতিল্লাহিত"))
        assertFalse("No Bangla transliteration fragment must remain", cleaned.contains("আইনিন লামাতি"))
        assertFalse("Must NOT auto-append transliteration note when user did not ask for it", cleaned.contains("বাংলা উচ্চারণ দেওয়া হয়নি"))
        assertTrue("Meaning line must be preserved", cleaned.contains("অর্থ: আমি আল্লাহর পূর্ণাঙ্গ কালিমার মাধ্যমে"))
    }

    @Test
    fun replacesUnlabeledChildProtectionTransliterationWrappedAcrossTwoLines() {
        val raw = "(ক) আঊযু কালিমাতিল্লাহিত তামাতি মিন কুল্লি শায়তানি ওয়া\n" +
            "হামাতি ওয়া মিন কুল্লি আইনিন লামাতি।\n" +
            "অর্থ: আমি আল্লাহর পূর্ণাঙ্গ কালিমার মাধ্যমে আশ্রয় চাচ্ছি।"

        val cleaned = RuhaniAiChatService.sanitizeAiVisibleText(raw, isFinal = true)

        assertTrue("Must replace wrapped transliteration with pure Arabic", cleaned.contains("(ক) ${RuhaniAiChatService.CHILD_PROTECTION_DUA_ARABIC}"))
        assertFalse("Wrapped first line must be gone", cleaned.contains("আঊযু কালিমাতিল্লাহিত"))
        assertFalse("Wrapped second line must be gone", cleaned.contains("হামাতি ওয়া মিন"))
        assertFalse("Must NOT auto-append transliteration note", cleaned.contains("মাখরাজ"))
        assertTrue("Meaning line must remain", cleaned.contains("অর্থ:"))
    }

    @Test
    fun stripsGenericUnlabeledBanglaDuaQuietlyWithoutRepetitiveFootnote() {
        val raw = "(ক) আল্লাহুম্মা ইন্নি আউযুবিকা মিন শাররি মা খালাক।\n" +
            "অর্থ: হে আল্লাহ, আপনার সৃষ্টির অনিষ্ট থেকে আশ্রয় চাই।"

        val streaming = RuhaniAiChatService.sanitizeAiVisibleText(raw, isFinal = false)
        assertFalse("Transliterated line must never flash during streaming", streaming.contains("আল্লাহুম্মা ইন্নি"))
        assertFalse("No unsolicited note during streaming", streaming.contains("বাংলা উচ্চারণ দেওয়া হয়নি"))
        assertTrue("Meaning line must remain", streaming.contains("অর্থ:"))

        val finalOut = RuhaniAiChatService.sanitizeAiVisibleText(raw, isFinal = true)
        assertFalse("Transliterated line must be removed", finalOut.contains("আল্লাহুম্মা ইন্নি"))
        assertFalse("No unsolicited note when user did not request transliteration", finalOut.contains("বাংলা উচ্চারণ দেওয়া হয়নি"))
        assertTrue("Meaning line must remain", finalOut.contains("অর্থ:"))
    }

    @Test
    fun stripsExplicitTransliterationLabelAndOrphanContinuationLineQuietly() {
        val raw = "উচ্চারণ: আঊযু কালিমাতিল্লাহিত তামাতি মিন কুল্লি শায়তানি ওয়া\n" +
            "হামাতি ওয়া মিন কুল্লি আইনিন লামাতি।\n" +
            "নিয়ম: সকালে ও সন্ধ্যায় পাঠ করে ফুঁক দিন।"

        val cleaned = RuhaniAiChatService.sanitizeAiVisibleText(raw, isFinal = true)

        assertFalse("Explicit label line must be removed", cleaned.contains("উচ্চারণ:"))
        assertFalse("Orphan wrapped transliteration line must be removed", cleaned.contains("আইনিন লামাতি"))
        assertTrue("Rule line must be preserved", cleaned.contains("নিয়ম: সকালে ও সন্ধ্যায়"))
        assertFalse("No unsolicited note appended", cleaned.contains("মাখরাজ"))
    }

    @Test
    fun explicitTransliterationRequestStillReturnsFullReason() {
        val ai = RuhaniAiChatService(android.content.ContextWrapper(null))
        val catalog = RuhaniIlajCatalog(collections = emptyList(), items = emptyList(), totalItemCount = 0)
        val reply = runBlocking {
            ai.buildOfflineConversationalReply(
                userMessage = "এই দোয়াটির বাংলা উচ্চারণ লিখে দিন",
                catalog = catalog,
                appLanguage = AppLanguage.BANGLA,
                candidateSearcher = { _, _ -> emptyList() }
            )
        }
        assertTrue("Explicit request MUST explain why Bangla transliteration is disallowed", reply.text.contains("মাখরাজ"))
    }

    @Test
    fun childProtectionAndBadnazarQueryMatchesLocalKitabItems() = runBlocking {
        val items = listOf(
            RuhaniIlajItem(
                id = "rog_008",
                collectionId = "rog_chikitsa",
                serial = 8,
                title = "সন্তানদের সুরক্ষার অযীফা",
                category = RuhaniCategory.HEALTH,
                body = "বদনযর ও শয়তানের অনিষ্ট থেকে শিশু ও বাচ্চাকে হেফাযতের জন্য এই দোয়া পড়ে ফুঁক দিন।",
                arabic = RuhaniAiChatService.CHILD_PROTECTION_DUA_ARABIC,
                source = "রোগ চিকিৎসা",
                countTarget = 1,
                suggestedTargets = emptyList(),
                keywords = listOf("সন্তান", "সুরক্ষা", "বদনযর")
            ),
            RuhaniIlajItem(
                id = "abid_043",
                collectionId = "osustho_abid",
                serial = 43,
                title = "বদনযরের রূহানী চিকিৎসা (৪৩)",
                category = RuhaniCategory.HEALTH,
                body = "বদনযর লাগলে সূরা ফালাক ও সূরা নাস পড়ে দম করুন।",
                arabic = "",
                source = "অসুস্থ আবিদ",
                countTarget = 1,
                suggestedTargets = emptyList(),
                keywords = listOf("বদনযর", "দম")
            ),
            RuhaniIlajItem(
                id = "panj_taweez_1",
                collectionId = "panj_surah",
                serial = 12,
                title = "ঘুমানোর আগে ভয় ও দুঃস্বপ্ন দূর করার নকশ ও মাদানী ফুল",
                category = RuhaniCategory.PROTECTION,
                body = "তাবীয ও নকশা ব্যবহারের নিয়ম ও সকাল-সন্ধ্যার আমল।",
                arabic = "",
                source = "মাদানী পাঞ্জেসূরা",
                countTarget = 1,
                suggestedTargets = emptyList(),
                keywords = listOf("তাবীয", "নকশ", "ঘুম", "মাদানী ফুল")
            ),
            RuhaniIlajItem(
                id = "namaz_tahajjud",
                collectionId = "namaz_ahkam",
                serial = 55,
                title = "তাহাজ্জুদ, ইশরাক ও চাশত নামাযের পদ্ধতি",
                category = RuhaniCategory.HEART,
                body = "বিশেষ নফল নামায পড়ার নিয়ম ও রাকাত সংখ্যা।",
                arabic = "",
                source = "হানাফী নামাযের আহকাম",
                countTarget = 1,
                suggestedTargets = emptyList(),
                keywords = listOf("তাহাজ্জুদ", "ইশরাক", "চাশত", "নামায")
            ),
            RuhaniIlajItem(
                id = "unrelated_01",
                collectionId = "business_book",
                serial = 1,
                title = "ব্যবসার লাভের আমল",
                category = RuhaniCategory.RIZQ,
                body = "দোকান খোলার সময় দরূদ পড়ুন।",
                arabic = "",
                source = "ব্যবসা",
                countTarget = 1,
                suggestedTargets = emptyList(),
                keywords = listOf("ব্যবসা")
            )
        )
        val catalog = RuhaniIlajCatalog(
            collections = listOf(
                RuhaniCollectionMeta(id = "rog_chikitsa", title = "রোগ চিকিৎসা", subtitle = "", count = 1),
                RuhaniCollectionMeta(id = "osustho_abid", title = "অসুস্থ আবিদ", subtitle = "", count = 1),
                RuhaniCollectionMeta(id = "panj_surah", title = "মাদানী পাঞ্জেসূরা", subtitle = "", count = 1),
                RuhaniCollectionMeta(id = "namaz_ahkam", title = "হানাফী নামাযের আহকাম", subtitle = "", count = 1)
            ),
            items = items,
            totalItemCount = items.size
        )

        val ai = RuhaniAiChatService(android.content.ContextWrapper(null))
        val badnazarReply = ai.buildOfflineConversationalReply(
            userMessage = "বাচ্চার বদনজর ও সুরক্ষার দোয়া কী?",
            catalog = catalog,
            appLanguage = AppLanguage.BANGLA,
            candidateSearcher = { _, _ -> items }
        )
        assertTrue("Expected rog_008 or abid_043 matched, got: ${badnazarReply.recommendedIds}", badnazarReply.recommendedIds.contains("rog_008") || badnazarReply.recommendedIds.contains("abid_043"))
        assertFalse("Unrelated business item must not be recommended", badnazarReply.recommendedIds.contains("unrelated_01"))

        val taweezReply = ai.buildOfflineConversationalReply(
            userMessage = "ঘুমানোর আগে ভয় দূর করার তাবিজ দিন",
            catalog = catalog,
            appLanguage = AppLanguage.BANGLA,
            candidateSearcher = { _, _ -> items }
        )
        assertTrue("Expected panj_taweez_1 matched, got: ${taweezReply.recommendedIds}", taweezReply.recommendedIds.contains("panj_taweez_1"))

        val namazReply = ai.buildOfflineConversationalReply(
            userMessage = "তাহাজ্জুদ ও ইশরাক নামাজের পদ্ধতি কী?",
            catalog = catalog,
            appLanguage = AppLanguage.BANGLA,
            candidateSearcher = { _, _ -> items }
        )
        assertTrue("Expected namaz_tahajjud matched, got: ${namazReply.recommendedIds}", namazReply.recommendedIds.contains("namaz_tahajjud"))
    }
}
