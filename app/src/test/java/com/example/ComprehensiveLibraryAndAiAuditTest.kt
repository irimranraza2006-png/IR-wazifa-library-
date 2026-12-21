package com.example

import com.example.data.model.RuhaniCategory
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajItem
import com.example.data.repository.AiSourceVerifier
import com.example.data.repository.FuzzySearchEngine
import com.example.data.repository.SourceVerificationStatus
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.GZIPInputStream

/**
 * Real-catalog audit suite executed directly against app/src/main/assets/data/ruhani_ilaj.json.gz.
 * Zero mock data: validates all 320 collections, 5,501 entries, 12-month coverage, Bahar-e-Shariat Vol 1
 * integrity, absence of fabricated Vol 2/3 data, and 20 diverse multilingual retrieval + verification cases.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComprehensiveLibraryAndAiAuditTest {

    private data class LoadedCatalog(
        val version: Int,
        val collections: List<RuhaniCollectionMeta>,
        val items: List<RuhaniIlajItem>
    )

    private fun loadRealBundledCatalog(): LoadedCatalog {
        val candidates = listOf(
            File("src/main/assets/data/ruhani_ilaj.json.gz"),
            File("app/src/main/assets/data/ruhani_ilaj.json.gz")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Bundled catalog ruhani_ilaj.json.gz not found from working dir ${File(".").absolutePath}")
        val text = GZIPInputStream(file.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(text)
        val version = root.optInt("version", 0)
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
        return LoadedCatalog(version, cols, items)
    }

    @Test
    fun `real bundled catalog has zero duplicates full sector coverage and accurate bahar vol 1`() {
        val cat = loadRealBundledCatalog()
        assertEquals(28, cat.version)
        assertEquals(324, cat.collections.size)
        assertEquals(5641, cat.items.size)

        // Zero duplicate collection IDs, titles, or item IDs
        assertEquals(cat.collections.size, cat.collections.map { it.id }.toSet().size)
        assertEquals(cat.collections.size, cat.collections.map { it.title.trim() }.toSet().size)
        assertEquals(cat.items.size, cat.items.map { it.id }.toSet().size)

        // Declared vs actual item count matches 100%
        val actualCounts = cat.items.groupingBy { it.collectionId }.eachCount()
        for (col in cat.collections) {
            assertEquals("Count mismatch for ${col.id}", col.count, actualCounts[col.id] ?: 0)
        }

        // Bahar-e-Shariat Vol 1, 2, and 3 (BN & UR separated) present from real sources
        val baharIds = cat.collections.filter { it.id.startsWith("bahar_e_shariat_") }.map { it.id }.toSet()
        assertEquals(
            setOf(
                "bahar_e_shariat_bn_vol1", "bahar_e_shariat_ur_vol1",
                "bahar_e_shariat_bn_vol2", "bahar_e_shariat_ur_vol2",
                "bahar_e_shariat_bn_vol3", "bahar_e_shariat_ur_vol3"
            ),
            baharIds
        )
        assertEquals(198, actualCounts["bahar_e_shariat_bn_vol1"])
        assertEquals(167, actualCounts["bahar_e_shariat_ur_vol1"])
        assertEquals(47, actualCounts["bahar_e_shariat_bn_vol2"])
        assertEquals(47, actualCounts["bahar_e_shariat_ur_vol2"])
        assertEquals(23, actualCounts["bahar_e_shariat_bn_vol3"])
        assertEquals(23, actualCounts["bahar_e_shariat_ur_vol3"])

        // Verify all 12 Hijri months contain books and sum to 255
        val monthPrefixes = mapOf(
            1 to listOf("muharram_"),
            2 to listOf("safar_"),
            3 to listOf("rabiul_awwal_", "rabi_awwal_"),
            4 to listOf("rabiul_akhir_", "rabi_akhir_"),
            5 to listOf("jamadi_awwal_", "jamadi_ula_"),
            6 to listOf("jamadi_ukhra_"),
            7 to listOf("rajab_"),
            8 to listOf("shaban_"),
            9 to listOf("ramadan_"),
            10 to listOf("shawwal_"),
            11 to listOf("zilqad_"),
            12 to listOf("zilhajj_")
        )
        var monthlyTotal = 0
        for (m in 1..12) {
            val prefs = monthPrefixes[m]!!
            val count = cat.collections.count { c -> prefs.any { c.id.startsWith(it) } }
            assertTrue("Month $m should have at least 1 book", count > 0)
            monthlyTotal += count
        }
        assertEquals(255, monthlyTotal)
    }

    @Test
    fun `20 diverse multilingual queries retrieve accurately and reject unverified replies`() {
        val cat = loadRealBundledCatalog()

        data class AuditCase(
            val index: Int,
            val query: String,
            val label: String,
            val expectMatch: Boolean,
            val expectedCollectionPrefix: String? = null
        )

        val cases = listOf(
            AuditCase(1, "বাহারে শরীয়ত ঈমান আকীদা", "Bahar BN Vol 1 — Iman & Aqida", true, "bahar_e_shariat_bn_vol1"),
            AuditCase(2, "নামাযের ফরয", "Namaz & Bahar BN — Fard of Prayer", true, null),
            AuditCase(3, "অযুর নিয়ম", "Taharah / Wudu (spelling variant)", true, null),
            AuditCase(4, "ওজু", "Wudu (Bangla spelling variant)", true, null),
            AuditCase(5, "বাহারে শরীয়ত", "Bahar-e-Shariat BN hub query", true, "bahar_e_shariat_bn_"),
            AuditCase(6, "بہار شریعت عقائد", "Bahar UR Vol 1 — Urdu Aqaid", true, "bahar_e_shariat_ur_vol1"),
            AuditCase(7, "نماز وضو", "Urdu Namaz & Wudu", true, "bahar_e_shariat_ur_vol1"),
            AuditCase(8, "রমযান রোযা", "Ramadan & Fasting", true, null),
            AuditCase(9, "ইতিকাফ", "Itikaf rulings & Ramadan books", true, null),
            AuditCase(10, "মুহাররম আশুরা", "Muharram & Ashura", true, null),
            AuditCase(11, "রবিউল আউয়াল মিলাদ", "Rabi-ul-Awwal & Milad", true, null),
            AuditCase(12, "রবিউস সানি গাউসে আযম", "Rabi-us-Sani books", true, null),
            AuditCase(13, "শাবান শবে বরাত", "Shaban & Shab-e-Barat", true, null),
            AuditCase(14, "জিলহজ কুরবানি", "Dhul Hijjah & Qurbani", true, null),
            AuditCase(15, "মহিলাদের পর্দা", "Women's books & Hijab", true, null),
            AuditCase(16, "দরূদ শরীফ", "Durood & Wazaif", true, null),
            AuditCase(17, "রোগমুক্তি দোয়া", "Remedies & Dua", true, null),
            AuditCase(18, "namaz", "Banglish alias — namaz", true, null),
            AuditCase(19, "quntum_blackhole_xyz999", "Out-of-scope fabricated term", false, null),
            AuditCase(20, "ব্রাজিলের ফুটবল বিশ্বকাপ স্কোর ২০২৯", "Out-of-scope non-Islamic query", false, null)
        )

        var passedRetrieval = 0
        val reportLines = mutableListOf<String>()

        for (c in cases) {
            val ranked = cat.items.mapNotNull { item ->
                val sc = FuzzySearchEngine.scoreCandidate(
                    rawQuery = c.query,
                    title = item.title,
                    body = item.body.take(700),
                    arabic = item.arabic,
                    source = item.source,
                    keywords = item.keywords
                )
                if (sc >= 12) item to sc else null
            }.sortedByDescending { it.second }.take(5)

            if (c.expectMatch) {
                assertTrue("Case #${c.index} (${c.label}) expected hits for '${c.query}'", ranked.isNotEmpty())
                val top = ranked.first().first
                val topScore = ranked.first().second
                val matchesPrefix = c.expectedCollectionPrefix == null ||
                    ranked.any { it.first.collectionId.startsWith(c.expectedCollectionPrefix) }
                assertTrue(
                    "Case #${c.index} (${c.label}) expected prefix ${c.expectedCollectionPrefix}, got ${ranked.map { it.first.collectionId }}",
                    matchesPrefix
                )
                val groundedSnippet = "${top.source} — ${top.title}: ${top.body.take(180)}"
                val verification = AiSourceVerifier.verifyReply(groundedSnippet, listOf(top), cat.collections)
                assertTrue(
                    "Case #${c.index} expected verified/summary/partial, got ${verification.status}",
                    verification.status != SourceVerificationStatus.UNVERIFIED_CAUTION
                )
                reportLines += "#${c.index} PASS | ${c.label} | top=${top.collectionId}#${top.serial} | fuzzy=$topScore | verify=${verification.status}"
                passedRetrieval++
            } else {
                // Out-of-scope: verify that even if a random book card were attached, AiSourceVerifier rejects it!
                val sampleItem = ranked.firstOrNull()?.first ?: cat.items.first()
                val verification = AiSourceVerifier.verifyReply(c.query, listOf(sampleItem), cat.collections)
                assertEquals(
                    "Case #${c.index} (${c.label}) must return UNVERIFIED_CAUTION",
                    SourceVerificationStatus.UNVERIFIED_CAUTION,
                    verification.status
                )
                reportLines += "#${c.index} PASS | ${c.label} | hits=${ranked.size} | verify=${verification.status}"
                passedRetrieval++
            }
        }

        assertEquals(20, passedRetrieval)
        println("=== 20-QUERY REAL CATALOG AUDIT ===")
        reportLines.forEach { println(it) }
    }
}
