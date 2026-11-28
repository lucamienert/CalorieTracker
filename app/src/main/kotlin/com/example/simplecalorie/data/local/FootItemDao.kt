package com.example.simplecalorie.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodItemDao {
    @Query(
        """
        SELECT * FROM food_items
        WHERE name LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%' OR id LIKE '%' || :query || '%'
        ORDER BY logCount DESC, isOfflineSaved DESC, name ASC
    """
    )
    fun searchLocalFoods(query: String): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items")
    fun getAllLocalFoodsFlow(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE logCount > 0 ORDER BY logCount DESC, lastUsedTimestamp DESC LIMIT 20")
    fun getFrequentlyUsedFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE isOfflineSaved = 1 OR isFavorite = 1 OR isCustom = 1 ORDER BY name ASC")
    fun getPinnedOfflineFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE id = :barcode LIMIT 1")
    suspend fun getFoodByBarcode(barcode: String): FoodItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFood(food: FoodItemEntity): Long

    @Query("UPDATE food_items SET logCount = logCount + 1, lastUsedTimestamp = :timestamp WHERE id = :foodId")
    suspend fun incrementUsage(foodId: String, timestamp: Long): Int

    @Query("UPDATE food_items SET isOfflineSaved = :isSaved WHERE id = :foodId")
    suspend fun setOfflineSaved(foodId: String, isSaved: Boolean): Int

    @Insert
    suspend fun insertMealLog(mealLog: MealLogEntity): Long

    @Delete
    suspend fun deleteMealLog(mealLog: MealLogEntity): Int

    @Transaction
    @Query("SELECT * FROM meal_logs WHERE dateKey = :dateKey ORDER BY timestamp DESC")
    fun getMealLogsForDate(dateKey: String): Flow<List<MealLogWithFood>>
}
