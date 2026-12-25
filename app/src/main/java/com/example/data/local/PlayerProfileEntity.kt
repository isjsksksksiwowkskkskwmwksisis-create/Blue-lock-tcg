package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.BlueLockCatalog
import com.example.model.PackStamina
import com.example.model.PlayerProfile

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = SINGLE_PROFILE_ID,
    val displayName: String = "Egoist #300",
    val blueLockRank: Long = 300L,
    val egoPoints: Long = 0L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val goalsScored: Long = 0L,
    val activeDeckIdsCsv: String = BlueLockCatalog.STARTER_DECK_IDS.joinToString(","),
    val unlockedCardIdsCsv: String = BlueLockCatalog.STARTER_DECK_IDS.joinToString(","),
    val freePackCharges: Int = PackStamina.MAX_FREE_PACKS,
    val lastPackChargeTimestampMs: Long = 0L,
    val packsOpenedTotal: Long = 0L,
    val matchesPlayedTotal: Long = 0L,
    val godBotsBeatenTotal: Long = 0L,
    val claimedMissionIdsCsv: String = "",
    val dailyMissionResetMs: Long = 0L,
    val dailyWins: Int = 0,
    val dailyGoals: Int = 0,
    val dailyPacksOpened: Int = 0,
    val dailyMatchesPlayed: Int = 0
) {
    fun toDomain(): PlayerProfile {
        val deck = activeDeckIdsCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { BlueLockCatalog.STARTER_DECK_IDS }
        val unlocked = unlockedCardIdsCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { BlueLockCatalog.STARTER_DECK_IDS }
        val claimedIds = claimedMissionIdsCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        return PlayerProfile(
            id = id.toString(),
            displayName = displayName,
            blueLockRank = blueLockRank,
            egoPoints = egoPoints,
            wins = wins,
            losses = losses,
            goalsScored = goalsScored,
            activeDeckIds = deck,
            unlockedCardIds = unlocked,
            freePackCharges = freePackCharges.coerceIn(0, PackStamina.MAX_FREE_PACKS),
            lastPackChargeTimestampMs = lastPackChargeTimestampMs,
            packsOpenedTotal = packsOpenedTotal,
            matchesPlayedTotal = matchesPlayedTotal,
            godBotsBeatenTotal = godBotsBeatenTotal,
            claimedMissionIds = claimedIds,
            dailyMissionResetMs = dailyMissionResetMs,
            dailyWins = dailyWins,
            dailyGoals = dailyGoals,
            dailyPacksOpened = dailyPacksOpened,
            dailyMatchesPlayed = dailyMatchesPlayed
        )
    }

    companion object {
        const val SINGLE_PROFILE_ID = 1
    }
}
