package com.example

import com.example.model.BlueLockCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BlueLockCatalogTest {

    @Test
    fun `catalog contains exactly 800 unique cards across 16 distinct packs`() {
        assertEquals(16, BlueLockCatalog.packs.size)
        assertEquals(800, BlueLockCatalog.allCards.size)
        assertEquals(800, BlueLockCatalog.allCards.map { it.id }.distinct().size)

        BlueLockCatalog.packs.forEach { pack ->
            val packCards = BlueLockCatalog.getCardsForPack(pack.id)
            assertEquals("Expected 50 cards in ${pack.id}", 50, packCards.size)
            assertEquals("Expected 10 cards per pack for ${pack.id}", 10, pack.cardsPerPack)
        }
    }

    @Test
    fun `openPack draws 10 distinct cards from the chosen pack`() {
        val pack = BlueLockCatalog.packs.first()
        val result = BlueLockCatalog.openPack(
            pack = pack,
            alreadyUnlockedIds = BlueLockCatalog.STARTER_DECK_IDS.toSet(),
            random = Random(99)
        )
        assertEquals(10, result.pulls.size)
        assertEquals(10, result.pulls.map { it.card.id }.distinct().size)
        assertTrue(result.pulls.all { it.card.packId == pack.id })
    }

    @Test
    fun `openRandomPack selects one of the 16 packs and draws 10 distinct cards`() {
        val seenPackIds = mutableSetOf<String>()
        repeat(40) { step ->
            val result = BlueLockCatalog.openRandomPack(
                alreadyUnlockedIds = BlueLockCatalog.STARTER_DECK_IDS.toSet(),
                random = Random(step + 10)
            )
            assertTrue(result.isRandomPackDraw)
            assertEquals(BlueLockCatalog.RANDOM_PACK_COST, result.paidCostEp)
            assertEquals(10, result.pulls.size)
            assertEquals(10, result.pulls.map { it.card.id }.distinct().size)
            assertTrue(result.pulls.all { it.card.packId == result.pack.id })
            seenPackIds.add(result.pack.id)
        }
        assertTrue("Expected random pack draw to pick multiple distinct packs", seenPackIds.size > 5)
    }
}
