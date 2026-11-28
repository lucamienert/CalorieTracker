package com.example.simplecalorie.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val heightCm: Double = 178.0,
    val weightKg: Double = 75.0,
    val age: Int = 30,
    val gender: String = "male",
    val goalCalories: Int = 2200,
    val goalProtein: Int = 140,
    val goalCarbs: Int = 250,
    val goalFat: Int = 70,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun bmi(): Double {
        val h = heightCm / 100.0

        if (h <= 0.0)
            return 0.0

        return weightKg / (h * h)
    }

    fun bmiCategory(): String {
        val b = bmi()

        return when {
            b < 18.5 -> "Zu wenig"
            b < 25.0 -> "Normal"
            b < 30.0 -> "Zu viel"
            else -> "Fett"
        }
    }
}
