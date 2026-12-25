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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Wifi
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.BattleEngine
import com.example.model.OnlineConstants
import com.example.model.OnlineMatch
import com.example.model.OnlineMatchStatus
import com.example.ui.components.PocketActiveSlotCard
import com.example.ui.components.PocketAttackButton
import com.example.ui.components.PocketPointOrbs
import com.example.ui.theme.CardBorderDim
import com.example.ui.theme.CardSurface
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
fun OnlineBattleScreen(
    match: OnlineMatch,
    currentUserId: String,
    energyBufferedForTurn: Long?,
    isBusy: Boolean,
    onAttachEnergy: (Long) -> Unit,
    onAttack: (Int) -> Unit,
    onChargeAndPass: () -> Unit,
    onForfeitOrCancel: () -> Unit,
    onExitToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onExitToLobby() }

    val status = match.parsedStatus
    val isMyTurn = status == OnlineMatchStatus.ACTIVE && match.turnUid == currentUserId
    val energyReady = isMyTurn && energyBufferedForTurn != match.turnNumber
    val bufferedBonus = if (isMyTurn && energyBufferedForTurn == match.turnNumber) 1 else 0

    val mySlotRaw = remember(match, currentUserId) { match.myActiveSlot(currentUserId) }
    val oppSlot = remember(match, currentUserId) { match.opponentActiveSlot(currentUserId) }
    val mySlot = remember(mySlotRaw, bufferedBonus) {
        mySlotRaw?.copy(attachedEnergy = mySlotRaw.attachedEnergy + bufferedBonus)
    }
    val nextUp = remember(match, currentUserId) { match.myRemainingDeckPreview(currentUserId) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightTurf, ObsidianPitch, ObsidianPitch)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onExitToLobby,
                modifier = Modifier.testTag("online_battle_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to online lobbies",
                    tint = TextPrimary
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Wifi,
                        contentDescription = null,
                        tint = NeonCyanAura,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "LIVE PvP • TURN ${match.turnNumber}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NeonCyanAura
                    )
                }
            }

            if (status != OnlineMatchStatus.FINISHED) {
                OutlinedButton(
                    onClick = onForfeitOrCancel,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RivalCrimson.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("online_forfeit_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Flag,
                        contentDescription = if (status == OnlineMatchStatus.WAITING) "Cancel lobby" else "Forfeit match",
                        tint = RivalCrimson,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (status == OnlineMatchStatus.WAITING) "CANCEL" else "FORFEIT",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = RivalCrimson
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }
        }

        // Waiting Room State
        if (status == OnlineMatchStatus.WAITING) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.4.dp, NeonCyanAura.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        color = NeonCyanAura,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "WAITING FOR CHALLENGER",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Another Egoist can join this lobby live from the Online PvP tab. You can also press Back and resume anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    PocketActiveSlotCard(
                        slot = mySlot,
                        isRival = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    )
                    OutlinedButton(
                        onClick = onForfeitOrCancel,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RivalCrimson.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("online_cancel_waiting_button")
                    ) {
                        Text(
                            text = "CANCEL LOBBY",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = RivalCrimson
                        )
                    }
                }
            }
            return@Column
        }

        // Opponent Row + Points
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = match.opponentName(currentUserId),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = RivalCrimson,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "RIVAL EGOIST",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            PocketPointOrbs(
                points = match.opponentPoints(currentUserId),
                maxPoints = OnlineConstants.POINTS_TO_WIN.toInt(),
                activeColor = RivalCrimson
            )
        }

        // Opponent Active Card
        PocketActiveSlotCard(
            slot = oppSlot,
            isRival = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        )

        // Match Commentary / Turn Indicator Banner
        val bannerColor = when {
            status == OnlineMatchStatus.FINISHED -> EgoGold
            isMyTurn -> NeonCyanAura
            else -> TextMuted
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = ElevatedSlate,
            border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = when {
                        status == OnlineMatchStatus.FINISHED -> if (match.winnerUid == currentUserId) "MATCH COMPLETE • VICTORY!" else "MATCH COMPLETE • DEFEAT"
                        isMyTurn -> "YOUR TURN — ATTACH ⚡ & STRIKE"
                        else -> "OPPONENT'S TURN — SYNCING LIVE..."
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = bannerColor
                )
                if (match.lastActionMessage.isNotBlank()) {
                    Text(
                        text = match.lastActionMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Player Active Card
        PocketActiveSlotCard(
            slot = mySlot,
            isRival = false,
            canReceiveEnergy = energyReady,
            onTapCard = if (energyReady) {
                { onAttachEnergy(match.turnNumber) }
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        )

        // Player Points Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "YOU (${if (match.isHost(currentUserId)) "HOST" else "CHALLENGER"})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NeonCyanAura
                )
                if (nextUp.isNotEmpty()) {
                    Text(
                        text = "Next Up: ${nextUp.joinToString(" → ") { it.name.substringAfterLast(" ") }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            PocketPointOrbs(
                points = match.myPoints(currentUserId),
                maxPoints = OnlineConstants.POINTS_TO_WIN.toInt(),
                activeColor = NeonCyanAura
            )
        }

        // Finished Outcome Card
        if (status == OnlineMatchStatus.FINISHED) {
            val won = match.winnerUid == currentUserId
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.5.dp, if (won) PitchEmerald else RivalCrimson),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = if (won) EgoGold else RivalCrimson,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = if (won) "YOU CONQUERED THE PITCH" else "OUTSCORED THIS MATCH",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (won) PitchEmerald else RivalCrimson,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (won) {
                            "+${OnlineConstants.WIN_RATING_DELTA} PvP Rating • Final ${match.myPoints(currentUserId)} - ${match.opponentPoints(currentUserId)}"
                        } else {
                            "-${OnlineConstants.LOSS_RATING_DELTA} PvP Rating • Final ${match.myPoints(currentUserId)} - ${match.opponentPoints(currentUserId)}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "Ego Points are earned strictly from Missions.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onExitToLobby,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCobalt,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("online_finish_exit_button")
                    ) {
                        Text(
                            text = "BACK TO ONLINE LOBBIES",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        } else if (isMyTurn && mySlot != null && oppSlot != null) {
            // Energy Attach button + Attacks + Charge & Pass
            if (energyReady) {
                OutlinedButton(
                    onClick = { onAttachEnergy(match.turnNumber) },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, NeonCyanAura),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("online_attach_energy_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = NeonCyanAura,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ATTACH +1 ⚡ EGO ENERGY (READY)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = NeonCyanAura
                    )
                }
            }

            val attacks = remember(mySlot.card.id) { BattleEngine.getAttacks(mySlot.card) }
            val isWeakness = remember(mySlot.card.id, oppSlot.card.id) {
                BattleEngine.hasWeaknessBonus(mySlot.card, oppSlot.card)
            }

            attacks.forEachIndexed { idx, attack ->
                val dmg = BattleEngine.previewDamage(mySlot.card, oppSlot.card, attack)
                val effectiveEnergy = mySlot.attachedEnergy + (if (energyReady) 1 else 0)
                val canAfford = effectiveEnergy >= attack.energyCost && !isBusy
                PocketAttackButton(
                    attack = attack,
                    totalDamage = dmg,
                    isWeaknessHit = isWeakness,
                    canAfford = canAfford,
                    onClick = { onAttack(idx) },
                    testTagName = "online_attack_button_$idx"
                )
            }

            OutlinedButton(
                onClick = onChargeAndPass,
                enabled = !isBusy,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EgoGold.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("online_charge_pass_button")
            ) {
                Text(
                    text = if (isBusy) "SYNCING MOVE..." else "CHARGE +1 ⚡ & END TURN",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = EgoGold
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CardBorderDim),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = NeonCyanAura,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Waiting for ${match.opponentName(currentUserId)}'s move...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
