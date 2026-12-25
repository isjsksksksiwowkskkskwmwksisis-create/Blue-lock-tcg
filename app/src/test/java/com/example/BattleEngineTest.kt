package com.example

import com.example.game.BattleEngine
import com.example.model.BlueLockCatalog
import com.example.model.Playstyle
import com.example.model.PocketTurnPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BattleEngineTest {

    @Test
    fun `startMatch sets Active, 4 Hand, 3 Deck, and Rival Bench`() {
        val rival = BlueLockCatalog.rivals.first()
        val state = BattleEngine.startMatch(
            rival = rival,
            playerDeckIds = BlueLockCatalog.STARTER_DECK_IDS,
            random = Random(42)
        )

        assertNotNull(state.playerActive)
        assertEquals(4, state.playerHand.size)
        assertEquals(3, state.playerDeck.size)
        assertTrue(state.playerBench.isEmpty())
        assertNotNull(state.rivalActive)
        assertEquals(2, state.rivalBench.size)
        assertTrue(state.energyZoneReady)
        assertEquals(PocketTurnPhase.PLAYER_ACTION, state.phase)
    }

    @Test
    fun `attachEnergyToActive grants 1 energy once per turn and deployToBench caps at 3`() {
        val rival = BlueLockCatalog.rivals.first()
        var state = BattleEngine.startMatch(
            rival = rival,
            playerDeckIds = BlueLockCatalog.STARTER_DECK_IDS,
            random = Random(7)
        )

        state = BattleEngine.attachEnergyToActive(state)
        assertEquals(1, state.playerActive?.attachedEnergy)
        assertFalse(state.energyZoneReady)

        // Second attach on same turn is ignored
        val unchanged = BattleEngine.attachEnergyToActive(state)
        assertEquals(1, unchanged.playerActive?.attachedEnergy)

        // Deploy up to 3 bench strikers
        for (i in 0 until 4) {
            val handCard = state.playerHand.firstOrNull() ?: break
            state = BattleEngine.deployToBench(state, handCard)
        }
        assertEquals(BattleEngine.MAX_BENCH_SIZE, state.playerBench.size)
        assertEquals(1, state.playerHand.size)
    }

    @Test
    fun `retreatToBench spends 1 energy and swaps active with benched striker`() {
        val rival = BlueLockCatalog.rivals.first()
        var state = BattleEngine.startMatch(
            rival = rival,
            playerDeckIds = BlueLockCatalog.STARTER_DECK_IDS,
            random = Random(11)
        )
        val originalActiveId = state.playerActive!!.card.id
        val benchCard = state.playerHand.first()
        state = BattleEngine.deployToBench(state, benchCard)
        state = BattleEngine.attachEnergyToActive(state)

        val benchSlotId = state.playerBench.first().instanceId
        state = BattleEngine.retreatToBench(state, benchSlotId)

        assertEquals(benchCard.id, state.playerActive?.card?.id)
        assertEquals(originalActiveId, state.playerBench.first().card.id)
        assertEquals(0, state.playerBench.first().attachedEnergy)
    }

    @Test
    fun `weakness adds +20 damage and match finishes at 3 points or no rival bench`() {
        val trickster = BlueLockCatalog.allCards.first { it.playstyle == Playstyle.TRICKSTER }
        val speedster = BlueLockCatalog.allCards.first { it.playstyle == Playstyle.SPEEDSTER }
        val attack = BattleEngine.getAttacks(trickster).first()
        assertEquals(
            attack.baseDamage + BattleEngine.WEAKNESS_BONUS_DAMAGE,
            BattleEngine.previewDamage(trickster, speedster, attack)
        )

        val rival = BlueLockCatalog.rivals.first()
        var state = BattleEngine.startMatch(
            rival = rival,
            playerDeckIds = BlueLockCatalog.STARTER_DECK_IDS,
            random = Random(25)
        )

        var safety = 0
        while (state.phase != PocketTurnPhase.FINISHED && safety < 40) {
            when (state.phase) {
                PocketTurnPhase.PLAYER_ACTION -> {
                    if (state.playerBench.size < BattleEngine.MAX_BENCH_SIZE && state.playerHand.isNotEmpty()) {
                        state = BattleEngine.deployToBench(state, state.playerHand.first())
                    }
                    if (state.energyZoneReady) {
                        state = BattleEngine.attachEnergyToActive(state)
                    }
                    val active = state.playerActive!!
                    val affordableIdx = BattleEngine.getAttacks(active.card)
                        .indexOfLast { it.energyCost <= active.attachedEnergy }
                    state = if (affordableIdx >= 0) {
                        BattleEngine.playerAttack(state, affordableIdx)
                    } else {
                        BattleEngine.endTurnWithoutAttack(state)
                    }
                }
                PocketTurnPhase.RIVAL_THINKING -> {
                    state = BattleEngine.resolveRivalTurn(state)
                }
                PocketTurnPhase.SELECT_NEXT_ACTIVE -> {
                    state = BattleEngine.promoteFromBench(state, state.playerBench.first().instanceId)
                }
                PocketTurnPhase.FINISHED -> break
            }
            safety++
        }

        assertEquals(PocketTurnPhase.FINISHED, state.phase)
        assertTrue(state.playerPoints >= 1 || state.rivalPoints >= 1)
    }

    @Test
    fun `rivals catalog includes 22 bots across all 5 tiers including GOD_TIER 99 bots`() {
        assertEquals(22, BlueLockCatalog.rivals.size)
        assertEquals(22, BlueLockCatalog.rivals.map { it.id }.distinct().size)

        com.example.model.BotTier.entries.forEach { tier ->
            assertTrue(
                "Expected bots in tier $tier",
                BlueLockCatalog.rivals.any { it.tier == tier }
            )
        }

        val godBots = BlueLockCatalog.rivals.filter { it.tier == com.example.model.BotTier.GOD_TIER }
        assertEquals(6, godBots.size)
        assertTrue(godBots.all { it.tactic == com.example.model.BotTactic.GOD_MODE && it.recommendedOvr >= 98 })

        val allIds = BlueLockCatalog.allCards.map { it.id }.toSet()
        BlueLockCatalog.rivals.forEach { bot ->
            assertTrue("Bot ${bot.id} should have at least 5 cards", bot.lineupCardIds.size >= 5)
            assertTrue(
                "Bot ${bot.id} contains unknown card IDs",
                bot.lineupCardIds.all { it in allIds }
            )
        }
    }

    @Test
    fun `god mode bot fills full 3-slot bench and completes match cleanly`() {
        val godBot = BlueLockCatalog.rivals.first { it.tier == com.example.model.BotTier.GOD_TIER }
        var state = BattleEngine.startMatch(
            rival = godBot,
            playerDeckIds = BlueLockCatalog.STARTER_DECK_IDS,
            random = Random(123)
        )
        state = BattleEngine.endTurnWithoutAttack(state)
        state = BattleEngine.resolveRivalTurn(state)
        assertEquals(BattleEngine.MAX_BENCH_SIZE, state.rivalBench.size)

        var safety = 0
        while (state.phase != PocketTurnPhase.FINISHED && safety < 40) {
            when (state.phase) {
                PocketTurnPhase.PLAYER_ACTION -> {
                    if (state.playerBench.size < BattleEngine.MAX_BENCH_SIZE && state.playerHand.isNotEmpty()) {
                        state = BattleEngine.deployToBench(state, state.playerHand.first())
                    }
                    if (state.energyZoneReady) {
                        state = BattleEngine.attachEnergyToActive(state)
                    }
                    val active = state.playerActive!!
                    val affordableIdx = BattleEngine.getAttacks(active.card)
                        .indexOfLast { it.energyCost <= active.attachedEnergy }
                    state = if (affordableIdx >= 0) {
                        BattleEngine.playerAttack(state, affordableIdx)
                    } else {
                        BattleEngine.endTurnWithoutAttack(state)
                    }
                }
                PocketTurnPhase.RIVAL_THINKING -> state = BattleEngine.resolveRivalTurn(state)
                PocketTurnPhase.SELECT_NEXT_ACTIVE -> {
                    state = BattleEngine.promoteFromBench(state, state.playerBench.first().instanceId)
                }
                PocketTurnPhase.FINISHED -> break
            }
            safety++
        }
        assertEquals(PocketTurnPhase.FINISHED, state.phase)
    }
}
