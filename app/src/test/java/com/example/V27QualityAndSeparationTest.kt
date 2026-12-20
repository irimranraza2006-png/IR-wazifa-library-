package com.example

import android.app.Application
import com.example.data.local.NamazAhkamStore
import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.SistersPrivateLog
import com.example.data.model.UserGenderMode
import com.example.data.repository.AiSourceVerifier
import com.example.data.repository.RuhaniAiChatService
import com.example.data.repository.SourceVerificationStatus
import com.example.ui.ShajrahViewModel
import com.example.ui.screens.LibrarySector
import com.example.ui.screens.isBookAllowedForGender
import com.example.ui.screens.orderedLibrarySectors
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.GZIPInputStream

/**
 * v2.7.0 Quality Assurance Suite:
 *  - Verifies in-place update metadata (same applicationId, versionCode > 54).
 *  - Verifies strict Male vs Female separation across library sectors, books, and Namaz Ahkam search.
 *  - Verifies SistersPrivateLog persistence (ghuslChecklistDone) and Ramadan Qaza fast clamping.
 *  - Verifies female pause auto-missed guard.
 *  - Verifies AiSourceVerifier numeric page/hadith citation verification and downgrade logic.
 *  - Runs realistic Bangla queries against the REAL bundled catalog with zero fake/mock Hadith rows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class V27QualityAndSeparationTest {

    private val app: Application
        get() = RuntimeEnvironment.getApplication()

    private fun loadBundledCatalog(): RuhaniIlajCatalog {
        val candidates = listOf(
            File("src/main/assets/data/ruhani_ilaj.json.gz"),
            File("app/src/main/assets/data/ruhani_ilaj.json.gz")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("ruhani_ilaj.json.gz not found from ${File(".").absolutePath}")
        val text = GZIPInputStream(file.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(text)
        val colsJson = root.getJSONArray("collections")
        val cols = buildList {
            for (i in 0 until colsJson.length()) {
                val c = colsJson.getJSONObject(i)
                add(
                    RuhaniCollectionMeta(
                        id = c.getString("id"),
                        title = c.optString("title", ""),
                        subtitle = c.optString("subtitle", ""),
                        count = c.optInt("count", 0)
                    )
                )
            }
        }
        val itemsJson = root.getJSONArray("items")
        val items = buildList {
            for (i in 0 until itemsJson.length()) {
                val o = itemsJson.getJSONObject(i)
                val kwArr = o.optJSONArray("keywords")
                val kws = if (kwArr != null) {
                    (0 until kwArr.length()).mapNotNull { kwArr.optString(it).takeIf(String::isNotBlank) }
                } else emptyList()
                add(
                    RuhaniIlajItem(
                        id = o.getString("id"),
                        collectionId = o.getString("collectionId"),
                        serial = o.optInt("serial", i + 1),
                        title = o.optString("title", ""),
                        arabic = o.optString("arabic", ""),
                        body = o.optString("body", ""),
                        source = o.optString("source", ""),
                        category = RuhaniCategory.HEART,
                        countTarget = o.optInt("countTarget", 1),
                        suggestedTargets = emptyList(),
                        keywords = kws
                    )
                )
            }
        }
        return RuhaniIlajCatalog(
            version = root.optInt("version", 1),
            collections = cols,
            items = items,
            totalItemCount = items.size
        )
    }

    @Test
    fun `in-place update metadata keeps applicationId and raises versionCode above published 54`() {
        assertEquals("com.aistudio.shajrahaliyah.qrzatx", BuildConfig.APPLICATION_ID)
        assertTrue(
            "Expected VERSION_CODE >= 100 to override published v2.0.24 (54), got ${BuildConfig.VERSION_CODE}",
            BuildConfig.VERSION_CODE >= 100
        )
        assertTrue(
            "Expected VERSION_NAME to start with 2.7, got ${BuildConfig.VERSION_NAME}",
            BuildConfig.VERSION_NAME.startsWith("2.7")
        )
    }

    @Test
    fun `library sectors and bundled collections strictly separate male and female modes`() {
        val maleSectors = orderedLibrarySectors(UserGenderMode.MALE)
        val femaleSectors = orderedLibrarySectors(UserGenderMode.FEMALE)

        assertFalse("Male mode must NOT include WOMEN sector", maleSectors.contains(LibrarySector.WOMEN))
        assertTrue("Female mode must include WOMEN sector", femaleSectors.contains(LibrarySector.WOMEN))

        val catalog = loadBundledCatalog()
        val womenOnlyIds = setOf("jannati_auratein", "gharelo_jhagron", "naam_rakhnay")
        for (col in catalog.collections) {
            if (col.id in womenOnlyIds || col.id.contains("khawateen", ignoreCase = true)) {
                assertFalse(
                    "Male mode must block women-only collection ${col.id} (${col.title})",
                    isBookAllowedForGender(col, UserGenderMode.MALE)
                )
                assertTrue(
                    "Female mode must allow collection ${col.id}",
                    isBookAllowedForGender(col, UserGenderMode.FEMALE)
                )
            }
        }
    }

    @Test
    fun `namaz ahkam search defaults to single gender book without cross-gender leakage`() {
        val store = NamazAhkamStore(app)
        val maleHitsForWomenTerm = store.search(
            query = "হায়েয",
            preferredGender = UserGenderMode.MALE,
            limit = 10
        )
        assertTrue(
            "All hits for Male search must belong to MALE book only",
            maleHitsForWomenTerm.all { it.book.gender == UserGenderMode.MALE }
        )

        val femaleHits = store.search(
            query = "হায়েয",
            preferredGender = UserGenderMode.FEMALE,
            limit = 10
        )
        assertTrue(
            "All hits for Female search must belong to FEMALE book only",
            femaleHits.all { it.book.gender == UserGenderMode.FEMALE }
        )
    }

    @Test
    fun `sisters private log persists ghusl checklist and clamps ramadan qaza fasts`() {
        val raw = SistersPrivateLog(
            pauseActive = true,
            pauseStartDate = "2026-12-18",
            pausedDates = setOf("2026-12-18", "2026-12-19"),
            ramadanQazaFastsTotal = 4,
            ramadanQazaFastsCompleted = 9, // intentionally exceeds total
            ghuslReminderPending = true,
            lastEndDate = "2026-12-19",
            ghuslChecklistDone = setOf("ghusl_rinse_mouth", "ghusl_rinse_nose")
        ).toJson()

        val restored = SistersPrivateLog.fromJson(raw)
        assertTrue(restored.pauseActive)
        assertEquals(4, restored.ramadanQazaFastsTotal)
        assertEquals(4, restored.ramadanQazaFastsCompleted)
        assertEquals(0, restored.ramadanQazaRemaining)
        assertEquals(setOf("ghusl_rinse_mouth", "ghusl_rinse_nose"), restored.ghuslChecklistDone)
    }

    @Test
    fun `auto missed prayer guard skips only when female pause mode is active`() {
        assertTrue(ShajrahViewModel.shouldSkipAutoMissedDuringFemalePause(UserGenderMode.FEMALE, true))
        assertFalse(ShajrahViewModel.shouldSkipAutoMissedDuringFemalePause(UserGenderMode.FEMALE, false))
        assertFalse(ShajrahViewModel.shouldSkipAutoMissedDuringFemalePause(UserGenderMode.MALE, true))
        assertFalse(ShajrahViewModel.shouldSkipAutoMissedDuringFemalePause(UserGenderMode.MALE, false))
    }

    @Test
    fun `ai source verifier flags fabricated page and hadith numbers and downgrades exact status`() {
        val col = RuhaniCollectionMeta(id = "namaz_ahkam", title = "নামাযের আহকাম", subtitle = "", count = 1)
        val item = RuhaniIlajItem(
            id = "wudu_test_1",
            collectionId = "namaz_ahkam",
            serial = 5,
            title = "অযুর ফরয কয়টি",
            arabic = "",
            body = "অযুতে চারটি ফরয: মুখমণ্ডল ধৌত করা, কনুইসহ উভয় হাত ধৌত করা, মাথার চার ভাগের এক ভাগ মাসাহ করা এবং টাখনুসহ উভয় পা ধৌত করা।",
            source = "নামাযের আহকাম (হানাফী)",
            category = RuhaniCategory.HEART,
            countTarget = 1,
            suggestedTargets = emptyList(),
            keywords = listOf("অযু", "ফরয")
        )

        val fabricatedReply = "নামাযের আহকাম (হানাফী) অনুসারে অযুর ফরয চারটি: মুখমণ্ডল ধৌত করা, কনুইসহ উভয় হাত ধৌত করা, মাথা মাসাহ করা এবং টাখনুসহ উভয় পা ধৌত করা। সূত্র: পৃষ্ঠা 999, হাদিস নং 4321।"
        val report = AiSourceVerifier.verifyReply(fabricatedReply, listOf(item), listOf(col))
        assertEquals(SourceVerificationStatus.PARTIAL_SUPPORT, report.status)
        assertEquals(2, report.unverifiedNumericCitations.size)
        assertTrue(report.unverifiedNumericCitations.any { it.contains("999") })
        assertTrue(report.unverifiedNumericCitations.any { it.contains("4321") })

        val cleanReply = "নামাযের আহকাম (হানাফী) অনুসারে অযুর ফরয চারটি: মুখমণ্ডল ধৌত করা, কনুইসহ উভয় হাত ধৌত করা, মাথা মাসাহ করা এবং টাখনুসহ উভয় পা ধৌত করা।"
        val cleanReport = AiSourceVerifier.verifyReply(cleanReply, listOf(item), listOf(col))
        assertEquals(SourceVerificationStatus.VERIFIED_EXACT, cleanReport.status)
        assertTrue(cleanReport.unverifiedNumericCitations.isEmpty())
    }

    @Test
    fun `offline ai handles realistic bangla queries accurately and refuses fabricated unrelated citations`() = runBlocking {
        val catalog = loadBundledCatalog()
        val ai = RuhaniAiChatService(app)

        val wuduReply = ai.buildOfflineConversationalReply(
            userMessage = "অযুর ফরয ও গোসলের নিয়ম কী?",
            catalog = catalog,
            appLanguage = AppLanguage.BANGLA
        )
        assertTrue("Expected real source citation for wudu/ghusl query", wuduReply.text.contains("সূত্র:"))
        assertFalse("Must not emit বাংলা উচ্চারণ", wuduReply.text.contains("উচ্চারণ:"))

        val rajabReply = ai.buildOfflineConversationalReply(
            userMessage = "রজব মাসের চাঁদের রাতের আমল কী?",
            catalog = catalog,
            appLanguage = AppLanguage.BANGLA
        )
        assertTrue("Expected real source citation for Rajab query", rajabReply.text.contains("সূত্র:"))

        val unrelatedReply = ai.buildOfflineConversationalReply(
            userMessage = "আজকের ক্রিকেট ম্যাচের স্কোর এবং ঢাকার আবহাওয়া",
            catalog = catalog,
            appLanguage = AppLanguage.BANGLA
        )
        assertFalse(
            "Unrelated query must NOT attach fake/irrelevant source citations",
            unrelatedReply.text.contains("সূত্র:")
        )
    }

    @Test
    fun `real bundled catalog contains no fake hadith collection entries`() {
        val catalog = loadBundledCatalog()
        val suspicious = catalog.collections.filter {
            val low = it.id.lowercase()
            low == "sahih_bukhari" || low == "sahih_muslim" || low == "jami_tirmidhi"
        }
        assertTrue("Bundled catalog must not contain fake Hadith books", suspicious.isEmpty())
    }

    @Test
    fun `imported hadith study note books are present, properly classified as summaries, and searchable`() = runBlocking {
        val catalog = loadBundledCatalog()
        assertEquals(27, catalog.version)
        val expectedNoteIds = setOf(
            "hadith_note_chahal_ahadees_bn",
            "hadith_note_chahal_ahadees_ur",
            "hadith_note_40_farameen_bn",
            "hadith_note_40_farameen_ur",
            "hadith_note_anwaar_ul_hadees_bn",
            "hadith_note_anwaar_ul_hadees_ur",
            "hadith_note_riaz_us_saliheen_v1_bn",
            "hadith_note_riaz_us_saliheen_v1_ur"
        )
        val presentIds = catalog.collections.map { it.id }.filter { it.startsWith("hadith_note_") }.toSet()
        assertEquals(expectedNoteIds, presentIds)

        val noteItems = catalog.items.filter { it.collectionId in expectedNoteIds }
        assertEquals(202, noteItems.size)

        // All 8 study note books must be classified as translated/summarized notes, never verbatim originals
        for (id in expectedNoteIds) {
            val col = catalog.collections.first { it.id == id }
            assertTrue(
                "Collection $id must be classified as summary/study note",
                AiSourceVerifier.isSummaryTranslationCollection(id, col.title)
            )
        }

        // Verify HADITH_NOTES sector appears in both Male & Female modes
        assertTrue(orderedLibrarySectors(UserGenderMode.MALE).contains(LibrarySector.HADITH_NOTES))
        assertTrue(orderedLibrarySectors(UserGenderMode.FEMALE).contains(LibrarySector.HADITH_NOTES))

        // Verify real Bangla AI retrieval hits imported Riaz-us-Saliheen notes
        val ai = RuhaniAiChatService(app)
        val reply = ai.buildOfflineConversationalReply(
            userMessage = "রিয়াদুস সালেহীন নিয়ত ও ইখলাস",
            catalog = catalog,
            appLanguage = AppLanguage.BANGLA
        )
        assertTrue("Expected real Hadith note source in reply", reply.text.contains("রিয়াদুস সালেহীন") || reply.text.contains("সূত্র:"))
        assertTrue("Expected honest summary label", reply.text.contains("অনুবাদ ও সারাংশ"))
    }
}
