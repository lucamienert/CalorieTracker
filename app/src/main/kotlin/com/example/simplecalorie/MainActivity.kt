package com.example.simplecalorie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import com.example.simplecalorie.data.FoodRepository
import com.example.simplecalorie.data.local.AppDatabase
import com.example.simplecalorie.data.remote.OpenFoodFactsApi
import com.example.simplecalorie.ui.MainAppScreen
import com.example.simplecalorie.ui.theme.SimpleCalorieTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getInstance(applicationContext)
        val repo = FoodRepository(db.foodItemDao(), db.profileDao(), OpenFoodFactsApi.create())
        setContent {
            SimpleCalorieTheme {
                Surface { MainAppScreen(repo) }
            }
        }
    }
}
