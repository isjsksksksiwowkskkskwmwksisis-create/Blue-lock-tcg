package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = :id LIMIT 1")
    fun observeProfile(id: Int = PlayerProfileEntity.SINGLE_PROFILE_ID): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = :id LIMIT 1")
    suspend fun getProfileOnce(id: Int = PlayerProfileEntity.SINGLE_PROFILE_ID): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)
}
