package com.example.simplecalorie.ui.navigation

import androidx.compose.ui.graphics.Color
import com.example.simplecalorie.ui.theme.SimpleCalorieColors

sealed interface AppScreen {
    data object Diary : AppScreen
    data class AddFood(val mealType: String, val dateKey: String) : AppScreen
    data object Profile : AppScreen
}

object MealTypes {
    const val BREAKFAST = "Frühstück"
    const val LUNCH = "Mittagessen"
    const val DINNER = "Abendessen"
    const val SNACK = "Snacks"
    val all = listOf(BREAKFAST, LUNCH, DINNER, SNACK)

    fun emojiFor(meal: String): String = when (meal) {
        BREAKFAST -> "🍳"
        LUNCH -> "🥗"
        DINNER -> "🍽️"
        else -> "🍎"
    }

    fun backgroundFor(meal: String): Color = when (meal) {
        BREAKFAST -> SimpleCalorieColors.BreakfastBg
        LUNCH -> SimpleCalorieColors.LunchBg
        DINNER -> SimpleCalorieColors.DinnerBg
        else -> SimpleCalorieColors.SnackBg
    }

    fun defaultForHour(h: Int): String = when (h) {
        in 5..10 -> BREAKFAST
        in 11..14 -> LUNCH
        in 18..22 -> DINNER
        else -> SNACK
    }
}
