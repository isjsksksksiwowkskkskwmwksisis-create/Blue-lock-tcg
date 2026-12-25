package com.example

import com.example.model.BlueLockCatalog
import com.example.model.CardRarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BlueLockCatalogTest {

    @Test
    fun `catalog contains exactly 1200 unique cards across 24 distinct packs`() {
        assertEquals(24, BlueLockCatalog.packs.size)
        assertEquals(1200, BlueLockCatalog.allCards.size)
        assertEquals(1200, BlueLockCatalog.allCards.map { it.id }.distinct().size)

        BlueLockCatalog.packs.forEach { pack ->
            val packCards = BlueLockCatalog.getCardsForPack(pack.id)
            assertEquals("Expected 50 cards in ${pack.id}", 50, packCards.size)
            assertEquals("Expected 10 cards per pack for ${pack.id}", 10, pack.cardsPerPack)
        }
    }

    @Test
    fun `every Blue Lock player has a dedicated 99 OVR APEX_99 card`() {
        val players = BlueLockCatalog.allArchetypePlayerNames
        assertEquals(48, players.size)
        val apexCards = BlueLockCatalog.allCards.filter { it.rarity == CardRarity.APEX_99 }
        assertEquals(48, apexCards.size)
        assertTrue(apexCards.all { it.ovr == 99 })

        players.forEach { playerName ->
            assertTrue(
                "Missing 99 OVR Apex card for $playerName",
                apexCards.any { it.name == playerName }
            )
        }
    }

    @Test
    fun `all rarities have zero dupe refund and all bots award zero direct EP`() {
        CardRarity.entries.forEach { rarity ->
            assertEquals("Expected 0 dupe refund for $rarity", 0, rarity.dupeRefundEp)
        }
        BlueLockCatalog.rivals.forEach { rival ->
            assertEquals("Expected 0 direct EP for bot ${rival.id}", 0L, rival.rewardEgoPoints)
        }
    }

    @Test
    fun `openPack draws 10 distinct cards with zero dupe refund`() {
        val pack = BlueLockCatalog.packs.first()
        val result = BlueLockCatalog.openPack(
            pack = pack,
            alreadyUnlockedIds = BlueLockCatalog.STARTER_DECK_IDS.toSet(),
            usedFreeCharge = true,
            random = Random(99)
        )
        assertTrue(result.usedFreeCharge)
        assertEquals(0, result.totalDupeRefundEp)
        assertEquals(10, result.pulls.size)
        assertEquals(10, result.pulls.map { it.card.id }.distinct().size)
        assertTrue(result.pulls.all { it.card.packId == pack.id && it.refundEp == 0 })
    }

    @Test
    fun `openRandomPack selects one of the 24 packs and draws 10 distinct cards`() {
        val seenPackIds = mutableSetOf<String>()
        repeat(60) { step ->
            val result = BlueLockCatalog.openRandomPack(
                alreadyUnlockedIds = BlueLockCatalog.STARTER_DECK_IDS.toSet(),
                usedFreeCharge = false,
                random = Random(step + 10)
            )
            assertTrue(result.isRandomPackDraw)
            assertEquals(BlueLockCatalog.RANDOM_PACK_COST, result.paidCostEp)
            assertEquals(10, result.pulls.size)
            assertEquals(10, result.pulls.map { it.card.id }.distinct().size)
            assertTrue(result.pulls.all { it.card.packId == result.pack.id })
            seenPackIds.add(result.pack.id)
        }
        assertTrue("Expected random pack draw to pick multiple distinct packs", seenPackIds.size > 10)
    }
}
