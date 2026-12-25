package com.example.game

import com.example.model.BattleState
import com.example.model.BattleTurnOutcome
import com.example.model.BlueLockCatalog
import com.example.model.BotTactic
import com.example.model.Playstyle
import com.example.model.PocketAttackOption
import com.example.model.PocketStrikerSlot
import com.example.model.PocketTurnPhase
import com.example.model.RivalStratum
import com.example.model.StrikerCard
import kotlin.random.Random

object BattleEngine {

    const val WEAKNESS_BONUS_DAMAGE = 20
    const val RETREAT_ENERGY_COST = 1
    const val MAX_BENCH_SIZE = 3
    const val MAX_HAND_SIZE = 5

    private fun computeMaxHp(card: StrikerCard): Int {
        val raw = 80 + ((card.ovr - 70).coerceAtLeast(0) * 2)
        return ((raw + 5) / 10) * 10
    }

    private fun createSlot(prefix: String, index: Int, card: StrikerCard, initialEnergy: Int = 0): PocketStrikerSlot {
        val hp = computeMaxHp(card)
        return PocketStrikerSlot(
            instanceId = "${prefix}_${index}_${card.id}",
            card = card,
            maxHp = hp,
            currentHp = hp,
            attachedEnergy = initialEnergy
        )
    }

    fun getAttacks(card: StrikerCard): List<PocketAttackOption> {
        val quickName = when (card.playstyle) {
            Playstyle.SPATIAL -> "Off-Ball Cut"
            Playstyle.SPEEDSTER -> "Sprint Dash"
            Playstyle.PREDATOR -> "Snap Volley"
            Playstyle.TRICKSTER -> "Feint Trap"
        }
        val quickDmg = ((30 + ((card.dribble - 70).coerceAtLeast(0) / 2)) / 10) * 10
        val weaponCost = card.egoCost.coerceIn(2, 4)
        val weaponDmg = ((50 + ((card.shoot - 68).coerceAtLeast(0) * 2)) / 10) * 10

        return listOf(
            PocketAttackOption(
                name = quickName,
                energyCost = 1,
                baseDamage = quickDmg.coerceIn(30, 50),
                isSignatureWeapon = false
            ),
            PocketAttackOption(
                name = card.weaponName,
                energyCost = weaponCost,
                baseDamage = weaponDmg.coerceIn(60, 120),
                isSignatureWeapon = true
            )
        )
    }

    fun hasWeaknessBonus(attacker: StrikerCard, defender: StrikerCard): Boolean {
        return attacker.playstyle.beats(defender.playstyle)
    }

    fun previewDamage(attacker: StrikerCard, defender: StrikerCard, attack: PocketAttackOption): Int {
        val bonus = if (hasWeaknessBonus(attacker, defender)) WEAKNESS_BONUS_DAMAGE else 0
        return attack.baseDamage + bonus
    }

    fun startMatch(
        rival: RivalStratum,
        playerDeckIds: List<String>,
        random: Random = Random.Default
    ): BattleState {
        val deckCards = playerDeckIds
            .map { BlueLockCatalog.getCard(it) }
            .ifEmpty { BlueLockCatalog.STARTER_DECK_IDS.map { BlueLockCatalog.getCard(it) } }
            .shuffled(random)

        val activeCard = deckCards.first()
        val hand = deckCards.drop(1).take(4)
        val remainingDeck = deckCards.drop(5)

        val rivalCards = rival.lineupCardIds
            .map { BlueLockCatalog.getCard(it) }
            .ifEmpty { listOf(BlueLockCatalog.getCard("nagi_7"), BlueLockCatalog.getCard("reo_14")) }

        val rivalActive = createSlot("rival", 0, rivalCards.first(), initialEnergy = 0)
        val rivalBench = rivalCards.drop(1).take(2).mapIndexed { idx, c ->
            createSlot("rival", idx + 1, c, initialEnergy = 0)
        }
        val rivalReserve = rivalCards.drop(3)

        return BattleState(
            rival = rival,
            turnNumber = 1,
            phase = PocketTurnPhase.PLAYER_ACTION,
            energyZoneReady = true,
            playerActive = createSlot("player", 0, activeCard, initialEnergy = 0),
            playerBench = emptyList(),
            playerHand = hand,
            playerDeck = remainingDeck,
            rivalActive = rivalActive,
            rivalBench = rivalBench,
            rivalReservePool = rivalReserve,
            lastActionMessage = "Tap ⚡ Attach Energy, bench Strikers from hand, then Attack!"
        )
    }

    fun attachEnergyToActive(state: BattleState): BattleState {
        if (state.phase != PocketTurnPhase.PLAYER_ACTION || !state.energyZoneReady) return state
        val active = state.playerActive ?: return state
        return state.copy(
            energyZoneReady = false,
            playerActive = active.copy(attachedEnergy = active.attachedEnergy + 1),
            lastActionMessage = "Attached ⚡ Ego Energy to ${active.card.name}!"
        )
    }

    fun attachEnergyToBench(state: BattleState, benchInstanceId: String): BattleState {
        if (state.phase != PocketTurnPhase.PLAYER_ACTION || !state.energyZoneReady) return state
        val idx = state.playerBench.indexOfFirst { it.instanceId == benchInstanceId }
        if (idx < 0) return state
        val target = state.playerBench[idx]
        val updatedBench = state.playerBench.toMutableList()
        updatedBench[idx] = target.copy(attachedEnergy = target.attachedEnergy + 1)
        return state.copy(
            energyZoneReady = false,
            playerBench = updatedBench,
            lastActionMessage = "Attached ⚡ Ego Energy to benched ${target.card.name}!"
        )
    }

    fun deployToBench(state: BattleState, card: StrikerCard): BattleState {
        if (state.phase != PocketTurnPhase.PLAYER_ACTION) return state
        if (state.playerBench.size >= MAX_BENCH_SIZE) return state
        val handIndex = state.playerHand.indexOfFirst { it.id == card.id }
        if (handIndex < 0) return state

        val updatedHand = state.playerHand.toMutableList().apply { removeAt(handIndex) }
        val newSlot = createSlot("player_bench", state.turnNumber * 10 + state.playerBench.size, card)
        return state.copy(
            playerHand = updatedHand,
            playerBench = state.playerBench + newSlot,
            lastActionMessage = "Placed #${card.jerseyNumber} ${card.name} onto your Bench!"
        )
    }

    fun retreatToBench(state: BattleState, benchInstanceId: String): BattleState {
        if (state.phase != PocketTurnPhase.PLAYER_ACTION) return state
        val active = state.playerActive ?: return state
        if (active.attachedEnergy < RETREAT_ENERGY_COST) return state
        val benchIdx = state.playerBench.indexOfFirst { it.instanceId == benchInstanceId }
        if (benchIdx < 0) return state

        val incoming = state.playerBench[benchIdx]
        val outgoing = active.copy(attachedEnergy = active.attachedEnergy - RETREAT_ENERGY_COST)
        val updatedBench = state.playerBench.toMutableList()
        updatedBench[benchIdx] = outgoing

        return state.copy(
            playerActive = incoming,
            playerBench = updatedBench,
            lastActionMessage = "Retreated ${active.card.name} (-1 ⚡) -> Sent out ${incoming.card.name}!"
        )
    }

    fun playerAttack(state: BattleState, attackIndex: Int): BattleState {
        if (state.phase != PocketTurnPhase.PLAYER_ACTION) return state
        val active = state.playerActive ?: return state
        val rivalActive = state.rivalActive ?: return state
        val attacks = getAttacks(active.card)
        val chosen = attacks.getOrNull(attackIndex) ?: return state
        if (active.attachedEnergy < chosen.energyCost) return state

        val weaknessHit = hasWeaknessBonus(active.card, rivalActive.card)
        val totalDamage = previewDamage(active.card, rivalActive.card, chosen)
        val remainingHp = (rivalActive.currentHp - totalDamage).coerceAtLeast(0)

        if (remainingHp > 0) {
            val weakText = if (weaknessHit) " (+20 Weakness!)" else ""
            return state.copy(
                phase = PocketTurnPhase.RIVAL_THINKING,
                rivalActive = rivalActive.copy(currentHp = remainingHp),
                lastOutcome = BattleTurnOutcome.DRAW_SAVE,
                lastActionMessage = "${active.card.name} used ${chosen.name} for $totalDamage DMG$weakText!"
            )
        }

        // Rival Active KO -> Player scores 1 Point!
        val newPlayerPoints = state.playerPoints + 1
        val newGoals = state.goalsScoredByPlayer + 1
        val nextRivalFromBench = state.rivalBench.firstOrNull()
        val remainingRivalBench = if (nextRivalFromBench != null) state.rivalBench.drop(1) else emptyList()

        // Refill rival bench from reserve if any
        val nextReserve = state.rivalReservePool.toMutableList()
        val refilledBench = remainingRivalBench.toMutableList()
        if (refilledBench.size < MAX_BENCH_SIZE && nextReserve.isNotEmpty()) {
            val newcomer = nextReserve.removeAt(0)
            refilledBench.add(createSlot("rival_refill", state.turnNumber + newPlayerPoints, newcomer))
        }

        val playerWon = newPlayerPoints >= state.pointsToWin || nextRivalFromBench == null
        if (playerWon) {
            return state.copy(
                playerPoints = newPlayerPoints,
                goalsScoredByPlayer = newGoals,
                rivalActive = null,
                rivalBench = emptyList(),
                phase = PocketTurnPhase.FINISHED,
                didPlayerWin = true,
                mvpCard = active.card,
                lastOutcome = BattleTurnOutcome.PLAYER_GOAL,
                lastActionMessage = "GOAL!! ${active.card.name}'s ${chosen.name} broke through ${rivalActive.card.name}!"
            )
        }

        return state.copy(
            playerPoints = newPlayerPoints,
            goalsScoredByPlayer = newGoals,
            rivalActive = nextRivalFromBench,
            rivalBench = refilledBench,
            rivalReservePool = nextReserve,
            phase = PocketTurnPhase.RIVAL_THINKING,
            mvpCard = active.card,
            lastOutcome = BattleTurnOutcome.PLAYER_GOAL,
            lastActionMessage = "GOAL!! +1 Point! Rival sends out ${nextRivalFromBench.card.name}!"
        )
    }

    fun endTurnWithoutAttack(state: BattleState): BattleState {
        if (state.phase != PocketTurnPhase.PLAYER_ACTION) return state
        return state.copy(
            phase = PocketTurnPhase.RIVAL_THINKING,
            lastOutcome = BattleTurnOutcome.DRAW_SAVE,
            lastActionMessage = "Ended turn — Rival's turn!"
        )
    }

    fun resolveRivalTurn(state: BattleState): BattleState {
        if (state.phase != PocketTurnPhase.RIVAL_THINKING) return state
        var rivalActive = state.rivalActive ?: return state
        val playerActive = state.playerActive ?: return state
        val tactic = state.rival.tactic

        // 1. Rival deploys from reserve onto bench if slot open
        var nextBench = state.rivalBench.toMutableList()
        var nextReserve = state.rivalReservePool
        val initialBenchFillCap = if (tactic == BotTactic.GOD_MODE) MAX_BENCH_SIZE else 2
        while (nextBench.size < MAX_BENCH_SIZE && nextReserve.isNotEmpty() && nextBench.size < initialBenchFillCap) {
            val newbie = nextReserve.first()
            nextBench.add(createSlot("rival_res", state.turnNumber * 10 + nextBench.size + 100, newbie))
            nextReserve = nextReserve.drop(1)
        }
        if (nextBench.size < MAX_BENCH_SIZE && nextReserve.isNotEmpty()) {
            val newbie = nextReserve.first()
            nextBench.add(createSlot("rival_res", state.turnNumber * 10 + nextBench.size + 105, newbie))
            nextReserve = nextReserve.drop(1)
        }

        // 2. Evaluate tactical Retreat / Counter-Swap before committing turn attack
        var actionPrefix = ""
        if (nextBench.isNotEmpty() && rivalActive.attachedEnergy >= RETREAT_ENERGY_COST) {
            val currentMaxDmg = getAttacks(rivalActive.card)
                .filter { it.energyCost <= rivalActive.attachedEnergy + 1 }
                .maxOfOrNull { previewDamage(rivalActive.card, playerActive.card, it) } ?: 0
            val canCurrentKo = currentMaxDmg >= playerActive.currentHp

            val playerBestDmg = getAttacks(playerActive.card)
                .filter { it.energyCost <= playerActive.attachedEnergy + 1 }
                .maxOfOrNull { previewDamage(playerActive.card, rivalActive.card, it) } ?: 0
            val activeFacingLethal = playerBestDmg >= rivalActive.currentHp

            val swapCandidateIdx = when (tactic) {
                BotTactic.AGGRESSIVE -> -1
                BotTactic.WALL -> {
                    val isLowHp = rivalActive.currentHp * 100 <= rivalActive.maxHp * 40
                    if (isLowHp && !canCurrentKo) {
                        nextBench.indices.maxByOrNull { idx ->
                            val candidate = nextBench[idx]
                            candidate.currentHp + if (hasWeaknessBonus(candidate.card, playerActive.card)) 35 else 0
                        } ?: -1
                    } else {
                        -1
                    }
                }
                BotTactic.TACTICAL, BotTactic.OVERDRIVE -> {
                    val currentDisadvantaged = hasWeaknessBonus(playerActive.card, rivalActive.card)
                    val betterCounterIdx = nextBench.indices.firstOrNull { idx ->
                        val candidate = nextBench[idx]
                        val candidateHasEnergy = candidate.attachedEnergy >= 1 ||
                            (rivalActive.currentHp <= 50 && candidate.currentHp > rivalActive.currentHp)
                        hasWeaknessBonus(candidate.card, playerActive.card) && candidateHasEnergy
                    } ?: -1

                    if (!canCurrentKo && (currentDisadvantaged || rivalActive.currentHp <= 40) && betterCounterIdx >= 0) {
                        betterCounterIdx
                    } else {
                        -1
                    }
                }
                BotTactic.GOD_MODE -> {
                    if (canCurrentKo) {
                        -1
                    } else {
                        val currentDisadvantaged = hasWeaknessBonus(playerActive.card, rivalActive.card)
                        val scoreCandidate: (Int) -> Int = { idx ->
                            val candidate = nextBench[idx]
                            val candIncomingMax = getAttacks(playerActive.card)
                                .filter { it.energyCost <= playerActive.attachedEnergy + 1 }
                                .maxOfOrNull { previewDamage(playerActive.card, candidate.card, it) } ?: 0
                            val survivesHit = candidate.currentHp > candIncomingMax
                            val countersPlayer = hasWeaknessBonus(candidate.card, playerActive.card)
                            val readyToHit = candidate.attachedEnergy >= 1
                            var score = candidate.currentHp + candidate.card.ovr
                            if (countersPlayer) score += 90
                            if (survivesHit) score += 60
                            if (readyToHit) score += 45
                            score
                        }
                        val bestIdx = nextBench.indices.maxByOrNull(scoreCandidate) ?: -1
                        val bestCandidate = nextBench.getOrNull(bestIdx)
                        val shouldSwap = bestCandidate != null && (
                            (activeFacingLethal && bestCandidate.currentHp > rivalActive.currentHp) ||
                                (currentDisadvantaged && hasWeaknessBonus(bestCandidate.card, playerActive.card)) ||
                                (rivalActive.currentHp * 100 <= rivalActive.maxHp * 35 && bestCandidate.currentHp > rivalActive.currentHp + 30)
                            )
                        if (shouldSwap) bestIdx else -1
                    }
                }
            }

            if (swapCandidateIdx in nextBench.indices) {
                val incoming = nextBench[swapCandidateIdx]
                val retreated = rivalActive.copy(
                    attachedEnergy = (rivalActive.attachedEnergy - RETREAT_ENERGY_COST).coerceAtLeast(0)
                )
                nextBench[swapCandidateIdx] = retreated
                rivalActive = incoming
                actionPrefix = "Bot retreated ${retreated.card.name} -> ${incoming.card.name}! "
            }
        }

        // 3. Smart Ego Energy attachment: power active or invest in bench sweeper if active is capped (or doomed for GOD_MODE)
        val activeMoves = getAttacks(rivalActive.card)
        val activeMaxCost = activeMoves.maxOfOrNull { it.energyCost } ?: 2
        val playerNextDmg = getAttacks(playerActive.card)
            .filter { it.energyCost <= playerActive.attachedEnergy + 1 }
            .maxOfOrNull { previewDamage(playerActive.card, rivalActive.card, it) } ?: 0
        val godSaveEnergy = tactic == BotTactic.GOD_MODE &&
            nextBench.isNotEmpty() &&
            rivalActive.currentHp <= playerNextDmg &&
            rivalActive.attachedEnergy >= 1
        val canAttachToBench = nextBench.isNotEmpty() &&
            (rivalActive.attachedEnergy >= activeMaxCost || godSaveEnergy) &&
            (tactic == BotTactic.TACTICAL || tactic == BotTactic.WALL || tactic == BotTactic.OVERDRIVE || tactic == BotTactic.GOD_MODE)

        if (canAttachToBench) {
            val targetIdx = nextBench.indices.maxByOrNull { idx ->
                val slot = nextBench[idx]
                val bonus = if (hasWeaknessBonus(slot.card, playerActive.card)) 20 else 0
                val readiness = if (tactic == BotTactic.GOD_MODE) slot.attachedEnergy * 12 else 0
                slot.card.ovr + bonus + readiness
            } ?: 0
            val charged = nextBench[targetIdx]
            nextBench[targetIdx] = charged.copy(attachedEnergy = charged.attachedEnergy + 1)
            actionPrefix += "Charged bench ${charged.card.name} (+1 ⚡). "
        } else {
            rivalActive = rivalActive.copy(attachedEnergy = rivalActive.attachedEnergy + 1)
        }

        // 4. Choose optimal attack factoring in +20 Weakness
        val affordableMoves = activeMoves.filter { it.energyCost <= rivalActive.attachedEnergy }
        val chosenAttack = if (affordableMoves.isEmpty()) {
            null
        } else {
            val exactKoQuick = affordableMoves.firstOrNull { move ->
                previewDamage(rivalActive.card, playerActive.card, move) >= playerActive.currentHp
            }
            exactKoQuick ?: affordableMoves.maxByOrNull { move ->
                previewDamage(rivalActive.card, playerActive.card, move)
            }
        }

        if (chosenAttack == null) {
            return advanceToPlayerTurn(
                state.copy(
                    rivalActive = rivalActive,
                    rivalBench = nextBench,
                    rivalReservePool = nextReserve,
                    lastOutcome = BattleTurnOutcome.DRAW_SAVE,
                    lastActionMessage = "${actionPrefix}Rival ${rivalActive.card.name} built ⚡ Energy!"
                )
            )
        }

        val weaknessHit = hasWeaknessBonus(rivalActive.card, playerActive.card)
        val damage = previewDamage(rivalActive.card, playerActive.card, chosenAttack)
        val remainingPlayerHp = (playerActive.currentHp - damage).coerceAtLeast(0)

        if (remainingPlayerHp > 0) {
            val weakText = if (weaknessHit) " (+20 Weakness!)" else ""
            return advanceToPlayerTurn(
                state.copy(
                    rivalActive = rivalActive,
                    rivalBench = nextBench,
                    rivalReservePool = nextReserve,
                    playerActive = playerActive.copy(currentHp = remainingPlayerHp),
                    lastOutcome = BattleTurnOutcome.RIVAL_GOAL,
                    lastActionMessage = "${actionPrefix}${rivalActive.card.name} used ${chosenAttack.name} for $damage DMG$weakText!"
                )
            )
        }

        // Player Active KO -> Rival scores 1 Point!
        val newRivalPoints = state.rivalPoints + 1
        val noBenchLeft = state.playerBench.isEmpty()
        if (newRivalPoints >= state.pointsToWin || noBenchLeft) {
            return state.copy(
                rivalActive = rivalActive,
                rivalBench = nextBench,
                rivalReservePool = nextReserve,
                playerActive = null,
                rivalPoints = newRivalPoints,
                phase = PocketTurnPhase.FINISHED,
                didPlayerWin = false,
                lastOutcome = BattleTurnOutcome.RIVAL_GOAL,
                lastActionMessage = if (noBenchLeft && newRivalPoints < state.pointsToWin) {
                    "${playerActive.card.name} fell with no Benched Strikers left!"
                } else {
                    "Rival ${rivalActive.card.name} scored the 3rd Point!"
                }
            )
        }

        return state.copy(
            rivalActive = rivalActive,
            rivalBench = nextBench,
            rivalReservePool = nextReserve,
            playerActive = null,
            rivalPoints = newRivalPoints,
            phase = PocketTurnPhase.SELECT_NEXT_ACTIVE,
            lastOutcome = BattleTurnOutcome.RIVAL_GOAL,
            lastActionMessage = "${actionPrefix}${playerActive.card.name} was knocked out! Choose a Benched Striker!"
        )
    }

    fun promoteFromBench(state: BattleState, benchInstanceId: String): BattleState {
        if (state.phase != PocketTurnPhase.SELECT_NEXT_ACTIVE) return state
        val chosenIdx = state.playerBench.indexOfFirst { it.instanceId == benchInstanceId }
        if (chosenIdx < 0) return state
        val promoted = state.playerBench[chosenIdx]
        val remainingBench = state.playerBench.toMutableList().apply { removeAt(chosenIdx) }

        return advanceToPlayerTurn(
            state.copy(
                playerActive = promoted,
                playerBench = remainingBench,
                lastActionMessage = "Sent out ${promoted.card.name}! Your turn!"
            )
        )
    }

    private fun advanceToPlayerTurn(state: BattleState): BattleState {
        var hand = state.playerHand
        var deck = state.playerDeck
        if (hand.size < MAX_HAND_SIZE && deck.isNotEmpty()) {
            hand = hand + deck.first()
            deck = deck.drop(1)
        }
        return state.copy(
            turnNumber = state.turnNumber + 1,
            phase = PocketTurnPhase.PLAYER_ACTION,
            energyZoneReady = true,
            playerHand = hand,
            playerDeck = deck
        )
    }
}
