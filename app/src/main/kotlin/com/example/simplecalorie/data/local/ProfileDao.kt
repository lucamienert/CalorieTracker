package com.example.simplecalorie.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity): Long

    @Insert
    suspend fun insertWeight(entry: WeightEntryEntity): Long

    @Query("SELECT * FROM weight_entries ORDER BY timestamp DESC LIMIT 100")
    fun getWeightHistory(): Flow<List<WeightEntryEntity>>

    @Delete
    suspend fun deleteWeight(entry: WeightEntryEntity): Int
}
