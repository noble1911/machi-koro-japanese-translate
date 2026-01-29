package com.machikoro.translator

import com.machikoro.translator.data.CardDatabase
import com.machikoro.translator.data.CardType
import com.machikoro.translator.data.GameVersion
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for the card database integrity and completeness.
 */
class CardDatabaseTest {

    @Test
    fun `database contains cards from all game versions`() {
        val games = CardDatabase.allCards.map { it.game }.toSet()
        assertTrue("Should have MK1 base", games.contains(GameVersion.MACHI_KORO_1_BASE))
        assertTrue("Should have Harbor", games.contains(GameVersion.MACHI_KORO_1_HARBOR))
        assertTrue("Should have Millionaire's Row", games.contains(GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW))
        assertTrue("Should have MK2", games.contains(GameVersion.MACHI_KORO_2))
    }

    @Test
    fun `database has all MK1 base game cards`() {
        val baseCards = CardDatabase.allCards.filter { it.game == GameVersion.MACHI_KORO_1_BASE }
        // MK1 base: 5 blue + 5 green + 2 red + 3 purple + 4 landmarks = 19 unique cards
        assertEquals("MK1 base should have 19 unique cards", 19, baseCards.size)
    }

    @Test
    fun `database has harbor expansion cards`() {
        val harborCards = CardDatabase.allCards.filter { it.game == GameVersion.MACHI_KORO_1_HARBOR }
        assertTrue("Harbor expansion should have cards", harborCards.size >= 10)
    }

    @Test
    fun `database has millionaires row expansion cards`() {
        val mrCards = CardDatabase.allCards.filter { it.game == GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW }
        assertTrue("Millionaire's Row should have cards", mrCards.size >= 10)
    }

    @Test
    fun `database has machi koro 2 cards`() {
        val mk2Cards = CardDatabase.allCards.filter { it.game == GameVersion.MACHI_KORO_2 }
        assertTrue("MK2 should have at least 33 cards (20 establishments + 13+ landmarks), got ${mk2Cards.size}", mk2Cards.size >= 33)
    }

    @Test
    fun `all cards have non-empty japanese names`() {
        for (card in CardDatabase.allCards) {
            assertTrue(
                "Card '${card.englishName}' should have Japanese name",
                card.japaneseName.isNotBlank()
            )
        }
    }

    @Test
    fun `all cards have non-empty english names`() {
        for (card in CardDatabase.allCards) {
            assertTrue(
                "Card should have English name (JP: ${card.japaneseName})",
                card.englishName.isNotBlank()
            )
        }
    }

    @Test
    fun `all cards have non-empty readings`() {
        for (card in CardDatabase.allCards) {
            assertTrue(
                "Card '${card.englishName}' (${card.japaneseName}) should have a phonetic reading",
                card.reading.isNotBlank()
            )
        }
    }

    @Test
    fun `all cards have non-empty effects`() {
        for (card in CardDatabase.allCards) {
            assertTrue(
                "Card '${card.englishName}' should have effect text",
                card.effect.isNotBlank()
            )
        }
    }

    @Test
    fun `all cards have valid activation numbers`() {
        for (card in CardDatabase.allCards) {
            assertTrue(
                "Card '${card.englishName}' should have activation numbers",
                card.activationNumbers.isNotBlank()
            )
        }
    }

    @Test
    fun `all card types are represented`() {
        val types = CardDatabase.allCards.map { it.cardType }.toSet()
        for (type in CardType.entries) {
            assertTrue("Should have card type $type", types.contains(type))
        }
    }

    @Test
    fun `japanese name index contains all cards`() {
        val index = CardDatabase.japaneseNameIndex
        assertTrue("Index should have entries", index.isNotEmpty())

        // Check some known cards
        assertNotNull("Should find 麦畑", index["麦畑"])
        assertNotNull("Should find パン屋", index["パン屋"])
        assertNotNull("Should find カフェ", index["カフェ"])
        assertNotNull("Should find 駅", index["駅"])
        assertNotNull("Should find スタジアム", index["スタジアム"])
    }

    @Test
    fun `landmark cards have dash activation numbers`() {
        val landmarks = CardDatabase.allCards.filter { it.cardType == CardType.LANDMARK }
        for (landmark in landmarks) {
            assertEquals(
                "Landmark '${landmark.englishName}' should have '-' activation",
                "-",
                landmark.activationNumbers
            )
        }
    }

    @Test
    fun `non-negative costs for all cards`() {
        for (card in CardDatabase.allCards) {
            assertTrue(
                "Card '${card.englishName}' should have non-negative cost",
                card.cost >= 0
            )
        }
    }

    @Test
    fun `key MK1 base cards have correct data`() {
        val wheatField = CardDatabase.allCards.find {
            it.japaneseName == "麦畑" && it.game == GameVersion.MACHI_KORO_1_BASE
        }
        assertNotNull("Should find Wheat Field", wheatField)
        assertEquals("Wheat Field", wheatField!!.englishName)
        assertEquals("1", wheatField.activationNumbers)
        assertEquals(1, wheatField.cost)
        assertEquals(CardType.PRIMARY_INDUSTRY, wheatField.cardType)

        val stadium = CardDatabase.allCards.find {
            it.japaneseName == "スタジアム" && it.game == GameVersion.MACHI_KORO_1_BASE
        }
        assertNotNull("Should find Stadium", stadium)
        assertEquals("Stadium", stadium!!.englishName)
        assertEquals("6", stadium.activationNumbers)
        assertEquals(6, stadium.cost)
        assertEquals(CardType.MAJOR_ESTABLISHMENT, stadium.cardType)
    }

    @Test
    fun `key harbor expansion cards have correct data`() {
        val harbor = CardDatabase.allCards.find {
            it.japaneseName == "港" && it.game == GameVersion.MACHI_KORO_1_HARBOR
        }
        assertNotNull("Should find Harbor landmark", harbor)
        assertEquals("Harbor", harbor!!.englishName)
        assertEquals(CardType.LANDMARK, harbor.cardType)
        assertEquals(2, harbor.cost)
    }

    @Test
    fun `key MK2 cards exist`() {
        val tradCenter = CardDatabase.allCards.find {
            it.japaneseName == "トレードセンター"
        }
        assertNotNull("MK2 should have Trade Center (renamed Business Center)", tradCenter)
        assertEquals(GameVersion.MACHI_KORO_2, tradCenter!!.game)
    }

    @Test
    fun `total card count is reasonable`() {
        val totalCards = CardDatabase.allCards.size
        assertTrue(
            "Should have at least 75 cards total, got $totalCards",
            totalCards >= 75
        )
    }

    @Test
    fun `MK2 has Launch Pad landmark`() {
        val launchPad = CardDatabase.allCards.find {
            it.japaneseName == "ロケット基地"
        }
        assertNotNull("MK2 should have Launch Pad (ロケット基地)", launchPad)
        assertEquals(GameVersion.MACHI_KORO_2, launchPad!!.game)
        assertEquals(CardType.LANDMARK, launchPad.cardType)
        assertEquals(45, launchPad.cost)
    }

    @Test
    fun `MK2 has at least 20 landmarks`() {
        val mk2Landmarks = CardDatabase.allCards.filter {
            it.game == GameVersion.MACHI_KORO_2 && it.cardType == CardType.LANDMARK
        }
        assertTrue(
            "MK2 should have at least 20 landmarks, got ${mk2Landmarks.size}",
            mk2Landmarks.size >= 20
        )
    }

    @Test
    fun `japanese name index prefers MK1 base for shared names`() {
        // 麦畑 exists in both MK1 base and MK2 — index should prefer MK1 base
        val card = CardDatabase.japaneseNameIndex["麦畑"]
        assertNotNull("Should find 麦畑 in index", card)
        assertEquals(
            "Index should prefer MK1 base game for shared names",
            GameVersion.MACHI_KORO_1_BASE,
            card!!.game
        )
    }

    @Test
    fun `multi-index contains all versions of shared names`() {
        val cards = CardDatabase.japaneseNameMultiIndex["麦畑"]
        assertNotNull("Should find 麦畑 in multi-index", cards)
        assertTrue("Should have both MK1 and MK2 versions", cards!!.size >= 2)
        assertTrue(
            "Should contain MK1 base version",
            cards.any { it.game == GameVersion.MACHI_KORO_1_BASE }
        )
        assertTrue(
            "Should contain MK2 version",
            cards.any { it.game == GameVersion.MACHI_KORO_2 }
        )
    }

    @Test
    fun `alternate names include Launch Pad alternate reading`() {
        val card = CardDatabase.japaneseNameIndex["発射場"]
        assertNotNull("Should find 発射場 as alternate for ロケット基地", card)
        assertEquals("Launch Pad", card!!.englishName)
    }
}
