package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EgoGold
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.PredatorColor
import com.example.ui.theme.SpatialColor
import com.example.ui.theme.SpeedsterColor
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TricksterColor

enum class Playstyle(
    val displayName: String,
    val shortCode: String,
    val accentColor: Color
) {
    SPATIAL("Spatial IQ", "SPT", SpatialColor),
    SPEEDSTER("Godspeed", "SPD", SpeedsterColor),
    PREDATOR("Predator", "PRD", PredatorColor),
    TRICKSTER("Trickster", "TRK", TricksterColor);

    fun beats(other: Playstyle): Boolean = when (this) {
        SPATIAL -> other == TRICKSTER
        TRICKSTER -> other == SPEEDSTER
        SPEEDSTER -> other == PREDATOR
        PREDATOR -> other == SPATIAL
    }
}

enum class CardRarity(
    val label: String,
    val badgeColor: Color,
    val dupeRefundEp: Int
) {
    STARTER("STARTER", TextSecondary, 0),
    STRATUM("STRATUM", NeonCyanAura, 0),
    WORLD_CLASS("WORLD CLASS", EgoGold, 0),
    GENIUS("NEW GEN XI", PredatorColor, 0),
    APEX_99("APEX 99", EgoGold, 0)
}

data class StrikerCard(
    val id: String,
    val jerseyNumber: Int,
    val name: String,
    val title: String,
    val playstyle: Playstyle,
    val rarity: CardRarity,
    val ovr: Int,
    val shoot: Int,
    val dribble: Int,
    val iq: Int,
    val egoCost: Int,
    val weaponName: String,
    val weaponDesc: String,
    val unlockCost: Int,
    val useCrimsonArt: Boolean = false,
    val packId: String = "pack_01",
    val edition: String = "Team Z Awakening"
)

data class CardPack(
    val id: String,
    val packNumber: Int,
    val name: String,
    val subtitle: String,
    val description: String,
    val cost: Int,
    val cardsPerPack: Int = 10,
    val featuredPlaystyle: Playstyle,
    val accentColor: Color,
    val featuredStars: String,
    val guaranteedTierLabel: String,
    val tierWeightMultiplier: Int
)

data class PackPullEntry(
    val card: StrikerCard,
    val isDuplicate: Boolean,
    val refundEp: Int = 0
)

data class PackOpeningResult(
    val pack: CardPack,
    val pulls: List<PackPullEntry>,
    val totalDupeRefundEp: Int = 0,
    val netCostEp: Int = 0,
    val paidCostEp: Int = pack.cost,
    val isRandomPackDraw: Boolean = false,
    val usedFreeCharge: Boolean = false
)

data class PlayerProfile(
    val id: String = "local_egoist",
    val displayName: String = "Egoist #300",
    val blueLockRank: Long = 300L,
    val egoPoints: Long = 0L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val goalsScored: Long = 0L,
    val activeDeckIds: List<String> = BlueLockCatalog.STARTER_DECK_IDS,
    val unlockedCardIds: List<String> = BlueLockCatalog.STARTER_DECK_IDS,
    val freePackCharges: Int = PackStamina.MAX_FREE_PACKS,
    val lastPackChargeTimestampMs: Long = 0L,
    val packsOpenedTotal: Long = 0L,
    val matchesPlayedTotal: Long = 0L,
    val godBotsBeatenTotal: Long = 0L,
    val claimedMissionIds: Set<String> = emptySet(),
    val dailyMissionResetMs: Long = 0L,
    val dailyWins: Int = 0,
    val dailyGoals: Int = 0,
    val dailyPacksOpened: Int = 0,
    val dailyMatchesPlayed: Int = 0
)

enum class BotTier(val label: String) {
    SELECTION("SELECTION"),
    ELITE("ELITE / U-20"),
    NEO_EGOIST("NEO EGOIST"),
    APEX_MASTER("WORLD APEX"),
    GOD_TIER("WORLD CUP 99")
}

enum class BotTactic(
    val displayName: String,
    val shortBadge: String,
    val summary: String
) {
    AGGRESSIVE(
        displayName = "Hyper Blitz",
        shortBadge = "BLITZ",
        summary = "Focuses energy onto its lead striker for rapid knockout drives"
    ),
    TACTICAL(
        displayName = "Metavision Counter",
        shortBadge = "COUNTER",
        summary = "Retreats unfavorable matchups and hunts +20 Weakness counters"
    ),
    WALL(
        displayName = "Iron Fortress",
        shortBadge = "FORTRESS",
        summary = "Rotates injured strikers out and powers bench finishers safely"
    ),
    OVERDRIVE(
        displayName = "Apex Overdrive",
        shortBadge = "OVERDRIVE",
        summary = "Balances energy across multiple threats and snipes decisive KOs"
    ),
    GOD_MODE(
        displayName = "World Cup 99 AI",
        shortBadge = "GOD AI",
        summary = "Fills all 3 bench slots, evades lethal KOs, hunts +20 counters & chains 99 finishers"
    )
}

data class RivalStratum(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val difficultyLabel: String,
    val recommendedOvr: Int,
    val rewardEgoPoints: Long,
    val rankClimbOnWin: Long,
    val accentColor: Color,
    val lineupCardIds: List<String>,
    val tier: BotTier = BotTier.SELECTION,
    val tactic: BotTactic = BotTactic.AGGRESSIVE,
    val botQuote: String = "Let's test your ego on the pitch!"
)

enum class BattleTurnOutcome {
    PLAYER_GOAL,
    RIVAL_GOAL,
    DRAW_SAVE
}

enum class PocketTurnPhase {
    PLAYER_ACTION,
    RIVAL_THINKING,
    SELECT_NEXT_ACTIVE,
    FINISHED
}

data class PocketStrikerSlot(
    val instanceId: String,
    val card: StrikerCard,
    val maxHp: Int,
    val currentHp: Int,
    val attachedEnergy: Int = 0
) {
    val hpFraction: Float
        get() = (currentHp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class PocketAttackOption(
    val name: String,
    val energyCost: Int,
    val baseDamage: Int,
    val isSignatureWeapon: Boolean
)

data class BattleState(
    val rival: RivalStratum,
    val turnNumber: Int = 1,
    val pointsToWin: Int = 3,
    val playerPoints: Int = 0,
    val rivalPoints: Int = 0,
    val phase: PocketTurnPhase = PocketTurnPhase.PLAYER_ACTION,
    val energyZoneReady: Boolean = true,
    val playerActive: PocketStrikerSlot?,
    val playerBench: List<PocketStrikerSlot> = emptyList(),
    val playerHand: List<StrikerCard> = emptyList(),
    val playerDeck: List<StrikerCard> = emptyList(),
    val rivalActive: PocketStrikerSlot?,
    val rivalBench: List<PocketStrikerSlot> = emptyList(),
    val rivalReservePool: List<StrikerCard> = emptyList(),
    val lastActionMessage: String = "Attach ⚡ Energy, deploy to Bench, then Attack!",
    val lastOutcome: BattleTurnOutcome = BattleTurnOutcome.DRAW_SAVE,
    val didPlayerWin: Boolean = false,
    val mvpCard: StrikerCard? = null,
    val goalsScoredByPlayer: Int = 0
)
