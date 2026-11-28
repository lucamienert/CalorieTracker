package com.example.simplecalorie.data

import com.example.simplecalorie.data.local.*
import com.example.simplecalorie.data.remote.OpenFoodFactsApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

data class BarcodeLookupResult(val food: FoodItemEntity?, val fromLocalCache: Boolean, val durationMs: Long)

class FoodRepository(
    private val foodDao: FoodItemDao,
    private val profileDao: ProfileDao,
    private val api: OpenFoodFactsApi
) {
    fun getQuickAccessFoods(): Flow<List<FoodItemEntity>> = foodDao.getFrequentlyUsedFoods()
    fun getPinnedFoods(): Flow<List<FoodItemEntity>> = foodDao.getPinnedOfflineFoods()
    fun searchLocalFoods(q: String): Flow<List<FoodItemEntity>> = foodDao.searchLocalFoods(q)
    fun getAllLocalFoods(): Flow<List<FoodItemEntity>> = foodDao.getAllLocalFoodsFlow()

    suspend fun searchRemoteFoods(query: String): Result<List<FoodItemEntity>> {
        return try {
            val res = api.searchProducts(query)
            Result.success(res.products?.mapNotNull { it.toEntity() }?.distinctBy { it.id }.orEmpty())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun findByBarcode(barcode: String): BarcodeLookupResult {
        val start = System.currentTimeMillis()
        val local = foodDao.getFoodByBarcode(barcode.trim())

        if (local != null)
            return BarcodeLookupResult(local, true, System.currentTimeMillis() - start)

        return try {
            val res = api.getProductByBarcode(barcode.trim())
            val e = if (res.status == 1) res.product?.toEntity() else null
            BarcodeLookupResult(e, false, System.currentTimeMillis() - start)
        } catch (e: CancellationException) {
            BarcodeLookupResult(null, false, System.currentTimeMillis() - start)
        }
    }

    suspend fun logMeal(food: FoodItemEntity, mealType: String, grams: Double, dateKey: String) {
        val now = System.currentTimeMillis()
        val existing = foodDao.getFoodByBarcode(food.id)

        if (existing == null)
            foodDao.upsertFood(food.copy(logCount = 1, lastUsedTimestamp = now))
        else
            foodDao.incrementUsage(existing.id, now)

        foodDao.insertMealLog(MealLogEntity(foodId = food.id, mealType = mealType, grams = grams, dateKey = dateKey))
    }

    suspend fun toggleOfflinePin(food: FoodItemEntity) {
        val existing = foodDao.getFoodByBarcode(food.id)

        if (existing != null)
            foodDao.setOfflineSaved(existing.id, !existing.isOfflineSaved)
        else
            foodDao.upsertFood(food.copy(isOfflineSaved = true))
    }

    suspend fun saveCustomFood(food: FoodItemEntity) {
        foodDao.upsertFood(
            food.copy(
                isCustom = true,
                isOfflineSaved = true,
                lastUsedTimestamp = System.currentTimeMillis()
            )
        )
    }

    fun getMealsForDate(dateKey: String): Flow<List<MealLogWithFood>> = foodDao.getMealLogsForDate(dateKey)
    suspend fun deleteMealLog(log: MealLogEntity) {
        foodDao.deleteMealLog(log)
    }

    fun getProfileFlow(): Flow<UserProfileEntity?> = profileDao.getProfileFlow()
    fun getWeightHistory(): Flow<List<WeightEntryEntity>> = profileDao.getWeightHistory()

    suspend fun ensureDefaultProfile(): UserProfileEntity {
        val existing = profileDao.getProfileOnce()

        if (existing != null)
            return existing

        val def = UserProfileEntity()
        profileDao.upsertProfile(def)
        val now = System.currentTimeMillis()
        val key = SimpleDateFormat("yyyy-MM-dd", Locale.GERMANY).format(Date(now))
        profileDao.insertWeight(WeightEntryEntity(weightKg = def.weightKg, timestamp = now, dateKey = key))
        return def
    }

    suspend fun updateProfile(p: UserProfileEntity) {
        profileDao.upsertProfile(p.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun addWeight(weightKg: Double) {
        val now = System.currentTimeMillis()
        val key = SimpleDateFormat("yyyy-MM-dd", Locale.GERMANY).format(Date(now))
        profileDao.insertWeight(WeightEntryEntity(weightKg = weightKg, timestamp = now, dateKey = key))
        val cur = profileDao.getProfileOnce() ?: UserProfileEntity()
        profileDao.upsertProfile(cur.copy(weightKg = weightKg, updatedAt = now))
    }

    suspend fun updateHeight(cm: Double) {
        val cur = ensureDefaultProfile()
        profileDao.upsertProfile(cur.copy(heightCm = cm, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateGoals(cal: Int, p: Int, c: Int, f: Int) {
        val cur = ensureDefaultProfile()
        profileDao.upsertProfile(
            cur.copy(
                goalCalories = cal,
                goalProtein = p,
                goalCarbs = c,
                goalFat = f,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteWeight(e: WeightEntryEntity) {
        profileDao.deleteWeight(e)
    }
}
