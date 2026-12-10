package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.BlueLockCatalog
import com.example.model.PlayerProfile

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = SINGLE_PROFILE_ID,
    val displayName: String = "Egoist #300",
    val egoPoints: Long = 250L,
    val activeDeckIdsCsv: String = BlueLockCatalog.STARTER_DECK_IDS.joinToString(","),
    val unlockedCardIdsCsv: String = BlueLockCatalog.STARTER_DECK_IDS.joinToString(",")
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

        return PlayerProfile(
            id = id.toString(),
            displayName = displayName,
            egoPoints = egoPoints,
            activeDeckIds = deck,
            unlockedCardIds = unlocked
        )
    }

    companion object {
        const val SINGLE_PROFILE_ID = 1
    }
}
