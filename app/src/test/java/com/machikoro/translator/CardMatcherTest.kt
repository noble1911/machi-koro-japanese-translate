package com.machikoro.translator

import com.machikoro.translator.data.CardMatcher
import com.machikoro.translator.data.GameVersion
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests for the card matching logic (OCR text -> card lookup).
 */
class CardMatcherTest {

    private lateinit var matcher: CardMatcher

    @Before
    fun setup() {
        matcher = CardMatcher()
    }

    // =========================================================================
    // Exact Match Tests
    // =========================================================================

    @Test
    fun `exact match for wheat field`() {
        val result = matcher.findBestMatch("麦畑")
        assertNotNull("Should match 麦畑", result)
        assertTrue(result!!.card.englishName.contains("Wheat Field"))
        assertEquals(CardMatcher.MatchType.EXACT, result.matchType)
        assertEquals(1.0f, result.confidence)
    }

    @Test
    fun `exact match for bakery`() {
        val result = matcher.findBestMatch("パン屋")
        assertNotNull("Should match パン屋", result)
        assertTrue(result!!.card.englishName.contains("Bakery"))
    }

    @Test
    fun `exact match for cafe`() {
        val result = matcher.findBestMatch("カフェ")
        assertNotNull("Should match カフェ", result)
        assertTrue(result!!.card.englishName.contains("Café"))
    }

    @Test
    fun `exact match for train station`() {
        val result = matcher.findBestMatch("駅")
        assertNotNull("Should match 駅", result)
        assertTrue(result!!.card.englishName.contains("Train Station"))
    }

    @Test
    fun `exact match for stadium`() {
        val result = matcher.findBestMatch("スタジアム")
        assertNotNull("Should match スタジアム", result)
        assertTrue(result!!.card.englishName.contains("Stadium"))
    }

    @Test
    fun `exact match for tv station`() {
        val result = matcher.findBestMatch("テレビ局")
        assertNotNull("Should match テレビ局", result)
        assertTrue(result!!.card.englishName.contains("TV Station"))
    }

    @Test
    fun `exact match for convenience store`() {
        val result = matcher.findBestMatch("コンビニ")
        assertNotNull("Should match コンビニ", result)
        assertTrue(result!!.card.englishName.contains("Convenience Store"))
    }

    @Test
    fun `exact match for cheese factory`() {
        val result = matcher.findBestMatch("チーズ工場")
        assertNotNull("Should match チーズ工場", result)
        assertTrue(result!!.card.englishName.contains("Cheese Factory"))
    }

    @Test
    fun `exact match for furniture factory`() {
        val result = matcher.findBestMatch("家具工場")
        assertNotNull("Should match 家具工場", result)
        assertTrue(result!!.card.englishName.contains("Furniture Factory"))
    }

    @Test
    fun `exact match for shopping mall`() {
        val result = matcher.findBestMatch("ショッピングモール")
        assertNotNull("Should match ショッピングモール", result)
        assertTrue(result!!.card.englishName.contains("Shopping Mall"))
    }

    @Test
    fun `exact match for harbor expansion cards`() {
        val sushiBar = matcher.findBestMatch("寿司屋")
        assertNotNull("Should match 寿司屋", sushiBar)
        assertTrue(sushiBar!!.card.englishName.contains("Sushi Bar"))

        val tunaBoat = matcher.findBestMatch("マグロ漁船")
        assertNotNull("Should match マグロ漁船", tunaBoat)
        assertTrue(tunaBoat!!.card.englishName.contains("Tuna Boat"))
    }

    @Test
    fun `exact match for millionaires row cards`() {
        val vineyard = matcher.findBestMatch("ブドウ園")
        assertNotNull("Should match ブドウ園", vineyard)
        assertTrue(vineyard!!.card.englishName.contains("Vineyard"))

        val winery = matcher.findBestMatch("ワイナリー")
        assertNotNull("Should match ワイナリー", winery)
        assertTrue(winery!!.card.englishName.contains("Winery"))
    }

    @Test
    fun `exact match for MK2 trade center`() {
        val result = matcher.findBestMatch("トレードセンター")
        assertNotNull("Should match トレードセンター", result)
        assertEquals("Trade Center", result!!.card.englishName)
    }

    // =========================================================================
    // Substring Match Tests
    // =========================================================================

    @Test
    fun `substring match when card name is within larger text`() {
        val result = matcher.findBestMatch("これは麦畑のカード")
        assertNotNull("Should match substring containing 麦畑", result)
        assertTrue(result!!.card.englishName.contains("Wheat Field"))
        assertTrue(result.confidence > 0.5f)
    }

    @Test
    fun `substring match with OCR noise around card name`() {
        val result = matcher.findBestMatch("1 パン屋 2-3")
        assertNotNull("Should match パン屋 with noise", result)
        assertTrue(result!!.card.englishName.contains("Bakery"))
    }

    // =========================================================================
    // Fuzzy Match Tests
    // =========================================================================

    @Test
    fun `fuzzy match with minor OCR error`() {
        // Simulate OCR misreading a character
        val result = matcher.findBestMatch("麦田") // 田 instead of 畑
        // This might or might not match depending on edit distance threshold
        // At minimum, it should not crash
        if (result != null) {
            assertTrue(result.confidence >= 0.5f)
        }
    }

    // =========================================================================
    // Edge Cases
    // =========================================================================

    @Test
    fun `empty string returns null`() {
        val result = matcher.findBestMatch("")
        assertNull("Empty string should return null", result)
    }

    @Test
    fun `whitespace only returns null`() {
        val result = matcher.findBestMatch("   ")
        assertNull("Whitespace should return null", result)
    }

    @Test
    fun `random text returns null or low confidence`() {
        val result = matcher.findBestMatch("あいうえお")
        // Should either be null or have low confidence
        if (result != null) {
            assertTrue("Random text should have low confidence", result.confidence < 0.8f)
        }
    }

    @Test
    fun `text with numbers is cleaned before matching`() {
        val result = matcher.findBestMatch("2 麦畑 1")
        assertNotNull("Should match after cleaning numbers", result)
        assertTrue(result!!.card.englishName.contains("Wheat Field"))
    }

    // =========================================================================
    // findAllMatches Tests
    // =========================================================================

    @Test
    fun `findAllMatches returns sorted results`() {
        val results = matcher.findAllMatches("麦畑")
        assertTrue("Should have at least one result", results.isNotEmpty())
        // Results should be sorted by confidence descending
        for (i in 0 until results.size - 1) {
            assertTrue(
                "Results should be sorted by confidence",
                results[i].confidence >= results[i + 1].confidence
            )
        }
    }

    @Test
    fun `findAllMatches with empty string returns empty`() {
        val results = matcher.findAllMatches("")
        assertTrue("Empty string should return empty list", results.isEmpty())
    }

    // =========================================================================
    // Levenshtein Distance Tests
    // =========================================================================

    @Test
    fun `levenshtein distance of identical strings is zero`() {
        assertEquals(0, CardMatcher.levenshteinDistance("abc", "abc"))
        assertEquals(0, CardMatcher.levenshteinDistance("麦畑", "麦畑"))
    }

    @Test
    fun `levenshtein distance of empty strings is zero`() {
        assertEquals(0, CardMatcher.levenshteinDistance("", ""))
    }

    @Test
    fun `levenshtein distance with one empty string`() {
        assertEquals(3, CardMatcher.levenshteinDistance("abc", ""))
        assertEquals(3, CardMatcher.levenshteinDistance("", "abc"))
    }

    @Test
    fun `levenshtein distance of single substitution is one`() {
        assertEquals(1, CardMatcher.levenshteinDistance("abc", "adc"))
    }

    @Test
    fun `levenshtein distance of single insertion is one`() {
        assertEquals(1, CardMatcher.levenshteinDistance("abc", "abdc"))
    }

    @Test
    fun `levenshtein distance of single deletion is one`() {
        assertEquals(1, CardMatcher.levenshteinDistance("abc", "ac"))
    }

    // =========================================================================
    // Game Filter Tests
    // =========================================================================

    @Test
    fun `game filter returns MK1 version of wheat field`() {
        val result = matcher.findBestMatch("麦畑", gameFilter = GameVersion.MACHI_KORO_1_BASE)
        assertNotNull("Should match 麦畑 with MK1 filter", result)
        assertEquals("Wheat Field", result!!.card.englishName)
        assertEquals(GameVersion.MACHI_KORO_1_BASE, result.card.game)
    }

    @Test
    fun `game filter returns MK2 version of wheat field`() {
        val result = matcher.findBestMatch("麦畑", gameFilter = GameVersion.MACHI_KORO_2)
        assertNotNull("Should match 麦畑 with MK2 filter", result)
        assertEquals("Wheat Field (MK2)", result!!.card.englishName)
        assertEquals(GameVersion.MACHI_KORO_2, result.card.game)
    }

    @Test
    fun `exact match for MK2 launch pad`() {
        val result = matcher.findBestMatch("ロケット基地")
        assertNotNull("Should match ロケット基地", result)
        assertEquals("Launch Pad", result!!.card.englishName)
        assertEquals(CardMatcher.MatchType.EXACT, result.matchType)
    }

    @Test
    fun `exact match for MK2 museum`() {
        val result = matcher.findBestMatch("博物館")
        assertNotNull("Should match 博物館", result)
        assertEquals("Museum", result!!.card.englishName)
    }

    @Test
    fun `exact match for MK2 observatory`() {
        val result = matcher.findBestMatch("天文台")
        assertNotNull("Should match 天文台", result)
        assertEquals("Observatory", result!!.card.englishName)
    }
}
