package com.example.data

import androidx.room.withTransaction
import com.example.data.local.BlueLockDatabase
import com.example.data.local.PlayerProfileDao
import com.example.data.local.PlayerProfileEntity
import com.example.model.BlueLockCatalog
import com.example.model.PackOpeningResult
import com.example.model.PlayerProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BlueLockRepository(
    private val database: BlueLockDatabase,
    private val dao: PlayerProfileDao = database.playerProfileDao()
) {
    fun observeProfile(): Flow<PlayerProfile?> {
        return dao.observeProfile().map { entity -> entity?.toDomain() }
    }

    suspend fun ensureProfileInitialized(): Result<Unit> {
        return try {
            database.withTransaction {
                if (dao.getProfileOnce() == null) {
                    dao.upsertProfile(
                        PlayerProfileEntity(
                            id = PlayerProfileEntity.SINGLE_PROFILE_ID,
                            displayName = "Egoist #300",
                            egoPoints = 250L,
                            activeDeckIdsCsv = BlueLockCatalog.STARTER_DECK_IDS.joinToString(","),
                            unlockedCardIdsCsv = BlueLockCatalog.STARTER_DECK_IDS.joinToString(",")
                        )
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun claimEgoPoints(bonusAmount: Long = 200L): Result<Unit> {
        return try {
            require(bonusAmount in 1L..5000L) { "Bonus amount out of bounds" }
            database.withTransaction {
                val current = dao.getProfileOnce() ?: PlayerProfileEntity()
                val updatedPoints = (current.egoPoints + bonusAmount).coerceIn(0L, 1_000_000L)
                dao.upsertProfile(current.copy(egoPoints = updatedPoints))
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateActiveDeck(newDeckIds: List<String>): Result<Unit> {
        return try {
            require(newDeckIds.size == 8) { "Active deck must contain exactly 8 strikers." }
            require(newDeckIds.all { it.isNotBlank() }) { "Card IDs must be valid." }
            database.withTransaction {
                val current = dao.getProfileOnce() ?: PlayerProfileEntity()
                dao.upsertProfile(
                    current.copy(activeDeckIdsCsv = newDeckIds.joinToString(","))
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unlockCard(cardId: String, cost: Int): Result<Unit> {
        return try {
            require(cardId.isNotBlank()) { "Card ID cannot be blank" }
            require(cost >= 0) { "Cost must be non-negative" }
            database.withTransaction {
                val current = dao.getProfileOnce() ?: PlayerProfileEntity()
                val domain = current.toDomain()
                require(domain.egoPoints >= cost) { "Not enough Ego Points" }
                require(cardId !in domain.unlockedCardIds) { "Card already unlocked" }
                val updatedUnlocked = (domain.unlockedCardIds + cardId).distinct()
                require(updatedUnlocked.size <= BlueLockCatalog.allCards.size) { "Collection limit reached" }
                dao.upsertProfile(
                    current.copy(
                        egoPoints = (domain.egoPoints - cost).coerceIn(0L, 1_000_000L),
                        unlockedCardIdsCsv = updatedUnlocked.joinToString(",")
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun openPackAndSave(openingResult: PackOpeningResult): Result<Unit> {
        return try {
            database.withTransaction {
                val current = dao.getProfileOnce() ?: PlayerProfileEntity()
                val domain = current.toDomain()
                require(domain.egoPoints >= openingResult.paidCostEp) {
                    "Not enough Ego Points to open pack"
                }

                val newIds = openingResult.pulls
                    .filter { !it.isDuplicate }
                    .map { it.card.id }
                val updatedUnlocked = (domain.unlockedCardIds + newIds)
                    .distinct()
                    .take(BlueLockCatalog.allCards.size)
                val newEgoPoints = (domain.egoPoints - openingResult.paidCostEp + openingResult.totalDupeRefundEp)
                    .coerceIn(0L, 1_000_000L)

                dao.upsertProfile(
                    current.copy(
                        egoPoints = newEgoPoints,
                        unlockedCardIdsCsv = updatedUnlocked.joinToString(",")
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
