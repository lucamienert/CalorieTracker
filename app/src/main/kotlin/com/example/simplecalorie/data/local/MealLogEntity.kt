package com.example.simplecalorie.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true)
    val logId: Long = 0,
    val foodId: String,
    val mealType: String,
    val grams: Double,
    val dateKey: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class MealLogWithFood(
    @Embedded val log: MealLogEntity,
    @Relation(
        parentColumn = "foodId",
        entityColumn = "id"
    )
    val food: FoodItemEntity
) {
    val totalCalories: Double get() = (food.caloriesPer100g / 100.0) * log.grams
    val totalProtein: Double get() = (food.proteinPer100g / 100.0) * log.grams
    val totalCarbs: Double get() = (food.carbsPer100g / 100.0) * log.grams
    val totalFat: Double get() = (food.fatPer100g / 100.0) * log.grams
}
