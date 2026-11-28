package com.example.simplecalorie.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val brand: String? = null,
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double = 0.0,
    val defaultServingGrams: Double = 100.0,
    val isOfflineSaved: Boolean = false,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val logCount: Int = 0,
    val lastUsedTimestamp: Long = 0L
) {
    fun isAvailableOffline(): Boolean =
        isOfflineSaved || logCount > 0 || isCustom || isFavorite
}
