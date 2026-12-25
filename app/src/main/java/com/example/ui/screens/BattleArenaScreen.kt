package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BattleEngine
import com.example.model.BattleState
import com.example.model.BattleTurnOutcome
import com.example.model.PocketTurnPhase
import com.example.model.StrikerCard
import com.example.ui.components.PocketActiveSlotCard
import com.example.ui.components.PocketAttackButton
import com.example.ui.components.PocketBenchSlotCard
import com.example.ui.components.PocketPointOrbs
import com.example.ui.components.RemainingBattleDeckDialog
import com.example.ui.components.StrikerCardCompact
import com.example.ui.theme.CardBorderDim
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.RivalCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BattleArenaScreen(
    battleState: BattleState,
    onAttachEnergyToActive: () -> Unit,
    onAttachEnergyToBench: (String) -> Unit,
    onDeployToBench: (StrikerCard) -> Unit,
    onRetreatToBench: (String) -> Unit,
    onAttack: (Int) -> Unit,
    onEndTurn: () -> Unit,
    onPromoteFromBench: (String) -> Unit,
    onRematch: () -> Unit,
    onExitBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onExitBattle()
    }

    var isRetreatMode by remember(
        battleState.turnNumber,
        battleState.phase,
        battleState.playerActive?.instanceId
    ) {
        mutableStateOf(false)
    }
    var showDeckLeftDialog by remember { mutableStateOf(false) }

    val isPlayerTurn = battleState.phase == PocketTurnPhase.PLAYER_ACTION
    val isSelectNextActive = battleState.phase == PocketTurnPhase.SELECT_NEXT_ACTIVE
    val isRivalThinking = battleState.phase == PocketTurnPhase.RIVAL_THINKING
    val isFinished = battleState.phase == PocketTurnPhase.FINISHED

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        RivalCrimson.copy(alpha = 0.14f),
                        ObsidianPitch,
                        MidnightTurf,
                        ElectricCobalt.copy(alpha = 0.14f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Match Bar: Turn + Rival Points + Exit
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, CardBorderDim),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TURN ${battleState.turnNumber} • FIRST TO ${battleState.pointsToWin}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyanAura
                        )
                        Text(
                            text = "${battleState.rival.title} • AI ${battleState.rival.tactic.shortBadge}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "RIVAL ${battleState.rivalPoints}/${battleState.pointsToWin}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = RivalCrimson
                            )
                            PocketPointOrbs(
                                points = battleState.rivalPoints,
                                maxPoints = battleState.pointsToWin,
                                activeColor = RivalCrimson
                            )
                        }
                        IconButton(
                            onClick = onExitBattle,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("exit_battle_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Exit match",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }

            // RIVAL SIDE: 3 Bench Slots + Active Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(BattleEngine.MAX_BENCH_SIZE) { idx ->
                    val slot = battleState.rivalBench.getOrNull(idx)
                    PocketBenchSlotCard(
                        slot = slot,
                        isRival = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PocketActiveSlotCard(
                    slot = battleState.rivalActive,
                    isRival = true,
                    modifier = Modifier
                        .weight(1f)
                        .height(116.dp)
                )

                // Rival Deck / Status Side Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianPitch.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, RivalCrimson.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .width(106.dp)
                        .height(116.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "OPPONENT",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = RivalCrimson
                        )
                        val rivalMoves = battleState.rivalActive?.let { BattleEngine.getAttacks(it.card) }
                        if (rivalMoves != null) {
                            val weapon = rivalMoves.last()
                            Text(
                                text = weapon.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${weapon.energyCost}⚡ • ${weapon.baseDamage} DMG",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = EgoGold
                            )
                        }
                        Text(
                            text = "RESERVE: ${battleState.rivalReservePool.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = TextMuted
                        )
                    }
                }
            }

            // CENTER PLAYMAT DIVIDER: Status Banner + Player Score + Energy Zone
            val bannerColor = when {
                isSelectNextActive -> EgoGold
                isRivalThinking -> RivalCrimson
                battleState.lastOutcome == BattleTurnOutcome.PLAYER_GOAL -> PitchEmerald
                battleState.lastOutcome == BattleTurnOutcome.RIVAL_GOAL -> RivalCrimson
                else -> NeonCyanAura
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = bannerColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isRivalThinking) {
                        CircularProgressIndicator(
                            color = RivalCrimson,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = battleState.lastActionMessage,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = bannerColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Ego Energy Zone + Player Points + End Turn Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Player Score Orbs
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedSlate,
                    border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "YOU ${battleState.playerPoints}/${battleState.pointsToWin}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = NeonCyanAura
                        )
                        PocketPointOrbs(
                            points = battleState.playerPoints,
                            maxPoints = battleState.pointsToWin,
                            activeColor = NeonCyanAura
                        )
                    }
                }

                // Energy Zone Button
                val energyReady = isPlayerTurn && battleState.energyZoneReady
                Surface(
                    onClick = onAttachEnergyToActive,
                    enabled = energyReady,
                    shape = RoundedCornerShape(10.dp),
                    color = if (energyReady) NeonCyanAura.copy(alpha = 0.2f) else ElevatedSlate,
                    border = BorderStroke(
                        width = if (energyReady) 1.5.dp else 1.dp,
                        color = if (energyReady) NeonCyanAura else CardBorderDim
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("energy_zone_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Ego Energy Zone",
                            tint = if (energyReady) NeonCyanAura else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (energyReady) "+1 ⚡ ATTACH" else "⚡ ATTACHED",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (energyReady) NeonCyanAura else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = onEndTurn,
                    enabled = isPlayerTurn,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isPlayerTurn) TextSecondary else CardBorderDim),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("end_turn_button")
                ) {
                    Text(
                        text = "END",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isPlayerTurn) TextPrimary else TextMuted
                    )
                }
            }

            // PLAYER SIDE: Active Spot + Attacks + Retreat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                PocketActiveSlotCard(
                    slot = battleState.playerActive,
                    isRival = false,
                    canReceiveEnergy = isPlayerTurn && battleState.energyZoneReady && !isRetreatMode,
                    onTapCard = if (isPlayerTurn && battleState.energyZoneReady && !isRetreatMode) {
                        onAttachEnergyToActive
                    } else {
                        null
                    },
                    modifier = Modifier
                        .width(148.dp)
                        .height(166.dp)
                        .testTag("player_active_card")
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    val active = battleState.playerActive
                    val rivalActive = battleState.rivalActive
                    val attacks = remember(active?.card?.id) {
                        active?.let { BattleEngine.getAttacks(it.card) } ?: emptyList()
                    }

                    attacks.forEachIndexed { idx, attack ->
                        val isWeakness = active != null && rivalActive != null &&
                            BattleEngine.hasWeaknessBonus(active.card, rivalActive.card)
                        val dmg = if (active != null && rivalActive != null) {
                            BattleEngine.previewDamage(active.card, rivalActive.card, attack)
                        } else {
                            attack.baseDamage
                        }
                        val canAfford = isPlayerTurn &&
                            active != null &&
                            rivalActive != null &&
                            active.attachedEnergy >= attack.energyCost

                        PocketAttackButton(
                            attack = attack,
                            totalDamage = dmg,
                            isWeaknessHit = isWeakness,
                            canAfford = canAfford,
                            onClick = { onAttack(idx) },
                            testTagName = "attack_button_$idx"
                        )
                    }

                    val canRetreat = isPlayerTurn &&
                        active != null &&
                        active.attachedEnergy >= BattleEngine.RETREAT_ENERGY_COST &&
                        battleState.playerBench.isNotEmpty()

                    OutlinedButton(
                        onClick = { isRetreatMode = !isRetreatMode },
                        enabled = canRetreat,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                isRetreatMode -> EgoGold
                                canRetreat -> NeonCyanAura.copy(alpha = 0.65f)
                                else -> CardBorderDim.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("retreat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = null,
                            tint = if (isRetreatMode) EgoGold else if (canRetreat) NeonCyanAura else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isRetreatMode) "TAP BENCH TO SWAP" else "RETREAT (1 ⚡)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isRetreatMode) EgoGold else if (canRetreat) NeonCyanAura else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // PLAYER 3 BENCH SLOTS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(BattleEngine.MAX_BENCH_SIZE) { idx ->
                    val slot = battleState.playerBench.getOrNull(idx)
                    val highlightForPromote = isSelectNextActive && slot != null
                    val highlightForRetreat = isPlayerTurn && isRetreatMode && slot != null
                    val highlightForEnergy = isPlayerTurn && !isRetreatMode && battleState.energyZoneReady && slot != null

                    val badge = when {
                        highlightForPromote -> "SEND"
                        highlightForRetreat -> "SWAP"
                        highlightForEnergy -> "+⚡"
                        else -> null
                    }

                    val tapAction: (() -> Unit)? = when {
                        highlightForPromote -> {
                            { onPromoteFromBench(slot.instanceId) }
                        }
                        highlightForRetreat -> {
                            {
                                onRetreatToBench(slot.instanceId)
                                isRetreatMode = false
                            }
                        }
                        highlightForEnergy -> {
                            { onAttachEnergyToBench(slot.instanceId) }
                        }
                        else -> null
                    }

                    PocketBenchSlotCard(
                        slot = slot,
                        isRival = false,
                        isHighlighted = highlightForPromote || highlightForRetreat || highlightForEnergy,
                        highlightBadge = badge,
                        onTap = tapAction,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("player_bench_slot_$idx")
                    )
                }
            }

            // PLAYER HAND ROW (Tap to Bench)
            val canBenchMore = isPlayerTurn && battleState.playerBench.size < BattleEngine.MAX_BENCH_SIZE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (canBenchMore) "HAND (${battleState.playerHand.size}) • TAP TO BENCH" else "HAND (${battleState.playerHand.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (canBenchMore) NeonCyanAura else TextSecondary
                )
                Surface(
                    onClick = { showDeckLeftDialog = true },
                    shape = RoundedCornerShape(999.dp),
                    color = ElevatedSlate,
                    border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("battle_deck_left_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = "See cards left in deck",
                            tint = NeonCyanAura,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "CARDS LEFT: ${battleState.playerDeck.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NeonCyanAura
                        )
                    }
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(battleState.playerHand, key = { it.id }) { card ->
                    StrikerCardCompact(
                        card = card,
                        isPlayable = canBenchMore,
                        isSelected = false,
                        onClick = if (canBenchMore) {
                            { onDeployToBench(card) }
                        } else {
                            null
                        },
                        modifier = Modifier
                            .width(106.dp)
                            .height(142.dp)
                            .testTag("hand_card_${card.id}")
                    )
                }
            }
        }

        // MATCH RESULT OVERLAY
        if (isFinished) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianPitch.copy(alpha = 0.88f))
                    .padding(20.dp)
            ) {
                val winColor = if (battleState.didPlayerWin) PitchEmerald else RivalCrimson
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ElevatedSlate,
                    border = BorderStroke(2.dp, winColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("battle_result_dialog")
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (battleState.didPlayerWin) "EGOIST VICTORY!" else "DEFEATED ON PITCH",
                            style = MaterialTheme.typography.headlineLarge,
                            color = winColor,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "POINTS: ${battleState.playerPoints} - ${battleState.rivalPoints}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = if (battleState.didPlayerWin) {
                                "Rank Climbed -${battleState.rival.rankClimbOnWin}! Complete Missions to claim EP."
                            } else {
                                "Match stats logged. Complete Missions to earn Ego Points (EP)."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = EgoGold,
                            textAlign = TextAlign.Center
                        )
                        battleState.mvpCard?.let { mvp ->
                            Text(
                                text = "MATCH MVP: #${mvp.jerseyNumber} ${mvp.name} (${mvp.weaponName})",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyanAura,
                                textAlign = TextAlign.Center
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onExitBattle,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorderDim),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("return_arena_button")
                            ) {
                                Text("ARENA", color = TextSecondary)
                            }
                            Button(
                                onClick = onRematch,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCobalt,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("rematch_button")
                            ) {
                                Text("REMATCH")
                            }
                        }
                    }
                }
            }
        }

        if (showDeckLeftDialog) {
            RemainingBattleDeckDialog(
                deckCards = battleState.playerDeck,
                onDismiss = { showDeckLeftDialog = false }
            )
        }
    }
}
