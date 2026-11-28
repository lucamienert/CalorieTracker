package com.example.simplecalorie.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simplecalorie.data.FoodRepository
import com.example.simplecalorie.ui.addfood.AddFoodScreen
import com.example.simplecalorie.ui.addfood.AddFoodViewModel
import com.example.simplecalorie.ui.diary.DiaryScreen
import com.example.simplecalorie.ui.diary.DiaryViewModel
import com.example.simplecalorie.ui.navigation.AppScreen
import com.example.simplecalorie.ui.navigation.MealTypes
import com.example.simplecalorie.ui.profile.ProfileScreen
import com.example.simplecalorie.ui.profile.ProfileViewModel
import com.example.simplecalorie.ui.theme.SimpleCalorieColors
import java.util.*

@Composable
fun MainAppScreen(repo: FoodRepository) {
    var current by remember { mutableStateOf<AppScreen>(AppScreen.Diary) }
    val diaryVm: DiaryViewModel = viewModel(factory = DiaryViewModel.Factory(repo))
    val diaryDateKey by diaryVm.selectedDateKey.collectAsStateWithLifecycle()

    if (current is AppScreen.AddFood) {
        val s = current as AppScreen.AddFood
        val addVm: AddFoodViewModel = viewModel(
            key = "add_${s.mealType}_${s.dateKey}",
            factory = AddFoodViewModel.Factory(repo, s.mealType, s.dateKey)
        )
        BackHandler { current = AppScreen.Diary }
        AddFoodScreen(addVm, onBack = { current = AppScreen.Diary })
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = SimpleCalorieColors.NavigationBackground) {
                    NavigationBarItem(
                        selected = current is AppScreen.Diary,
                        onClick = { current = AppScreen.Diary },
                        icon = { Icon(Icons.Default.Restaurant, "Tagebuch") },
                        label = { Text("Tagebuch") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SimpleCalorieColors.Primary,
                            selectedTextColor = SimpleCalorieColors.Primary,
                            indicatorColor = SimpleCalorieColors.PrimaryLight
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                            current = AppScreen.AddFood(MealTypes.defaultForHour(h), diaryDateKey)
                        },
                        icon = { Icon(Icons.Default.AddCircle, "Hinzufügen") },
                        label = { Text("Hinzufügen") }
                    )
                    NavigationBarItem(
                        selected = current is AppScreen.Profile,
                        onClick = { current = AppScreen.Profile },
                        icon = { Icon(Icons.Default.Person, "Profil") },
                        label = { Text("Profil") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SimpleCalorieColors.Primary,
                            selectedTextColor = SimpleCalorieColors.Primary,
                            indicatorColor = SimpleCalorieColors.PrimaryLight
                        )
                    )
                }
            }
        ) { pad ->
            androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(pad)) {
                when (current) {
                    is AppScreen.Diary -> DiaryScreen(
                        diaryVm,
                        onAddFood = { meal, date -> current = AppScreen.AddFood(meal, date) })

                    is AppScreen.Profile -> {
                        val pvm: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory(repo))
                        ProfileScreen(pvm)
                    }

                    else -> {}
                }
            }
        }
    }
}
