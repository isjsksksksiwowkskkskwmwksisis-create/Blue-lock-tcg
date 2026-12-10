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
    STARTER("STARTER", TextSecondary, 15),
    STRATUM("STRATUM", NeonCyanAura, 30),
    WORLD_CLASS("WORLD CLASS", EgoGold, 55),
    GENIUS("NEW GEN XI", PredatorColor, 95)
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
    val refundEp: Int
)

data class PackOpeningResult(
    val pack: CardPack,
    val pulls: List<PackPullEntry>,
    val totalDupeRefundEp: Int,
    val netCostEp: Int,
    val paidCostEp: Int = pack.cost,
    val isRandomPackDraw: Boolean = false
)

data class PlayerProfile(
    val id: String = "local_egoist",
    val displayName: String = "Egoist #300",
    val egoPoints: Long = 250L,
    val activeDeckIds: List<String> = BlueLockCatalog.STARTER_DECK_IDS,
    val unlockedCardIds: List<String> = BlueLockCatalog.STARTER_DECK_IDS
)
