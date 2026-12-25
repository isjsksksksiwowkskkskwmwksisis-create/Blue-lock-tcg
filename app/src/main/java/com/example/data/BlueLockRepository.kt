package com.example.data

import androidx.room.withTransaction
import com.example.data.local.BlueLockDatabase
import com.example.data.local.PlayerProfileDao
import com.example.data.local.PlayerProfileEntity
import com.example.model.BlueLockCatalog
import com.example.model.MissionCatalog
import com.example.model.PackOpeningResult
import com.example.model.PackStamina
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

    suspend fun ensureProfileInitialized(nowMs: Long = System.currentTimeMillis()): Result<Unit> {
        return try {
            database.withTransaction {
                val existing = dao.getProfileOnce()
                if (existing == null) {
                    dao.upsertProfile(
                        PlayerProfileEntity(
                            id = PlayerProfileEntity.SINGLE_PROFILE_ID,
                            displayName = "Egoist #300",
                            egoPoints = 0L,
                            freePackCharges = PackStamina.MAX_FREE_PACKS,
                            lastPackChargeTimestampMs = nowMs,
                            dailyMissionResetMs = nowMs,
                            activeDeckIdsCsv = BlueLockCatalog.STARTER_DECK_IDS.joinToString(","),
                            unlockedCardIdsCsv = BlueLockCatalog.STARTER_DECK_IDS.joinToString(",")
                        )
                    )
                } else {
                    val refreshed = applyStaminaAndDailySync(existing, nowMs)
                    if (refreshed != existing) {
                        dao.upsertProfile(refreshed)
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncPackStaminaAndDailyReset(nowMs: Long = System.currentTimeMillis()): Result<Unit> {
        return try {
            database.withTransaction {
                val current = dao.getProfileOnce() ?: return@withTransaction
                val updated = applyStaminaAndDailySync(current, nowMs)
                if (updated != current) {
                    dao.upsertProfile(updated)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Missions are the ONLY way to earn Ego Points (EP).
     */
    suspend fun claimMission(missionId: String, nowMs: Long = System.currentTimeMillis()): Result<Long> {
        return try {
            var earned = 0L
            database.withTransaction {
                val base = dao.getProfileOnce() ?: PlayerProfileEntity(lastPackChargeTimestampMs = nowMs, dailyMissionResetMs = nowMs)
                val synced = applyStaminaAndDailySync(base, nowMs)
                val domain = synced.toDomain()
                val def = MissionCatalog.getMission(missionId)
                    ?: throw IllegalArgumentException("Mission not found: $missionId")
                require(missionId !in domain.claimedMissionIds) { "Mission already claimed." }
                val progress = def.progressProvider(domain)
                require(progress >= def.target) { "Mission not yet complete." }

                val updatedClaimed = domain.claimedMissionIds + missionId
                val updatedEp = (domain.egoPoints + def.rewardEp).coerceIn(0L, 1_000_000L)
                earned = def.rewardEp
                dao.upsertProfile(
                    synced.copy(
                        egoPoints = updatedEp,
                        claimedMissionIdsCsv = updatedClaimed.joinToString(",")
                    )
                )
            }
            Result.success(earned)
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
                require(domain.egoPoints >= cost) { "Not enough Ego Points — complete Missions to earn EP!" }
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

    suspend fun openPackAndSave(
        openingResult: PackOpeningResult,
        nowMs: Long = System.currentTimeMillis()
    ): Result<Unit> {
        return try {
            database.withTransaction {
                val base = dao.getProfileOnce() ?: PlayerProfileEntity(lastPackChargeTimestampMs = nowMs, dailyMissionResetMs = nowMs)
                val current = applyStaminaAndDailySync(base, nowMs)
                val domain = current.toDomain()

                val nextCharges: Int
                val nextTimestamp: Long
                val nextEgoPoints: Long

                if (openingResult.usedFreeCharge) {
                    val consumed = PackStamina.consumeOne(
                        storedCharges = current.freePackCharges,
                        lastTimestampMs = current.lastPackChargeTimestampMs,
                        nowMs = nowMs
                    ) ?: throw IllegalStateException("No free pack available yet. Next pack refills every 12h (max 2 stored).")
                    nextCharges = consumed.charges
                    nextTimestamp = consumed.lastTimestampMs
                    nextEgoPoints = domain.egoPoints // 0 dupe refund — EP is strictly from Missions
                } else {
                    require(domain.egoPoints >= openingResult.paidCostEp) {
                        "Not enough Ego Points — complete Missions to earn EP!"
                    }
                    nextCharges = current.freePackCharges.coerceIn(0, PackStamina.MAX_FREE_PACKS)
                    nextTimestamp = current.lastPackChargeTimestampMs
                    nextEgoPoints = (domain.egoPoints - openingResult.paidCostEp).coerceIn(0L, 1_000_000L)
                }

                val newIds = openingResult.pulls
                    .filter { !it.isDuplicate }
                    .map { it.card.id }
                val updatedUnlocked = (domain.unlockedCardIds + newIds)
                    .distinct()
                    .take(BlueLockCatalog.allCards.size)

                dao.upsertProfile(
                    current.copy(
                        egoPoints = nextEgoPoints,
                        freePackCharges = nextCharges,
                        lastPackChargeTimestampMs = nextTimestamp,
                        packsOpenedTotal = current.packsOpenedTotal + 1L,
                        dailyPacksOpened = current.dailyPacksOpened + 1,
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

    /**
     * Records match stats & mission progress. Grants ZERO direct Ego Points.
     */
    suspend fun recordMatchResult(
        won: Boolean,
        playerGoals: Int,
        isGodTierBot: Boolean,
        rankClimb: Long,
        nowMs: Long = System.currentTimeMillis()
    ): Result<Unit> {
        return try {
            database.withTransaction {
                val base = dao.getProfileOnce() ?: PlayerProfileEntity(lastPackChargeTimestampMs = nowMs, dailyMissionResetMs = nowMs)
                val current = applyStaminaAndDailySync(base, nowMs)
                val safeGoals = playerGoals.coerceAtLeast(0)
                val updatedWins = current.wins + if (won) 1L else 0L
                val updatedLosses = current.losses + if (won) 0L else 1L
                val updatedGoals = current.goalsScored + safeGoals.toLong()
                val updatedGodWins = current.godBotsBeatenTotal + if (won && isGodTierBot) 1L else 0L
                val updatedRank = if (won) {
                    (current.blueLockRank - rankClimb).coerceAtLeast(1L)
                } else {
                    current.blueLockRank
                }

                dao.upsertProfile(
                    current.copy(
                        wins = updatedWins,
                        losses = updatedLosses,
                        goalsScored = updatedGoals,
                        matchesPlayedTotal = current.matchesPlayedTotal + 1L,
                        godBotsBeatenTotal = updatedGodWins,
                        dailyMatchesPlayed = current.dailyMatchesPlayed + 1,
                        dailyWins = current.dailyWins + if (won) 1 else 0,
                        dailyGoals = current.dailyGoals + safeGoals,
                        blueLockRank = updatedRank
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

    private fun applyStaminaAndDailySync(entity: PlayerProfileEntity, nowMs: Long): PlayerProfileEntity {
        val stamina = PackStamina.sync(
            storedCharges = entity.freePackCharges,
            lastTimestampMs = entity.lastPackChargeTimestampMs,
            nowMs = nowMs
        )
        val shouldResetDaily = MissionCatalog.needsDailyReset(entity.dailyMissionResetMs, nowMs)
        return if (shouldResetDaily) {
            val existingClaimed = entity.claimedMissionIdsCsv
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
            val careerOnlyClaimed = MissionCatalog.stripDailyClaimedIds(existingClaimed)
            entity.copy(
                freePackCharges = stamina.charges,
                lastPackChargeTimestampMs = stamina.lastTimestampMs,
                dailyMissionResetMs = nowMs,
                dailyWins = 0,
                dailyGoals = 0,
                dailyPacksOpened = 0,
                dailyMatchesPlayed = 0,
                claimedMissionIdsCsv = careerOnlyClaimed.joinToString(",")
            )
        } else if (stamina.charges != entity.freePackCharges || stamina.lastTimestampMs != entity.lastPackChargeTimestampMs) {
            entity.copy(
                freePackCharges = stamina.charges,
                lastPackChargeTimestampMs = stamina.lastTimestampMs
            )
        } else {
            entity
        }
    }
}
