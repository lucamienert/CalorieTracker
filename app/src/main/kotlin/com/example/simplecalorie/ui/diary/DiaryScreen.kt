package com.example.simplecalorie.ui.diary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.simplecalorie.data.local.MealLogWithFood
import com.example.simplecalorie.ui.components.CalorieRing
import com.example.simplecalorie.ui.components.MacroProgressRow
import com.example.simplecalorie.ui.navigation.MealTypes
import com.example.simplecalorie.ui.theme.SimpleCalorieColors

@Composable
fun DiaryScreen(vm: DiaryViewModel, onAddFood: (mealType: String, dateKey: String) -> Unit) {
    val label by vm.selectedDateLabel.collectAsStateWithLifecycle()
    val dateKey by vm.selectedDateKey.collectAsStateWithLifecycle()
    val meals by vm.meals.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()

    val kcal = meals.sumOf { it.totalCalories }.toInt()
    val p = meals.sumOf { it.totalProtein }.toInt()
    val c = meals.sumOf { it.totalCarbs }.toInt()
    val f = meals.sumOf { it.totalFat }.toInt()
    val goalK = profile?.goalCalories ?: 2200
    val goalP = profile?.goalProtein ?: 140
    val goalC = profile?.goalCarbs ?: 250
    val goalF = profile?.goalFat ?: 70

    Column(Modifier.fillMaxSize().background(SimpleCalorieColors.Background)) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { vm.shiftDay(-1) }) { Icon(Icons.Default.KeyboardArrowLeft, "Zurück") }
            TextButton(onClick = { vm.goToday() }) {
                Text(
                    label.replaceFirstChar { it.uppercase() },
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = SimpleCalorieColors.TextDark
                )
            }
            IconButton(onClick = { vm.shiftDay(1) }) { Icon(Icons.Default.KeyboardArrowRight, "Vor") }
        }

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(SimpleCalorieColors.CardBackground),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        CalorieRing(kcal, goalK)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            MacroProgressRow("Protein", p, goalP, SimpleCalorieColors.Protein)
                            MacroProgressRow("Kohlenhydrate", c, goalC, SimpleCalorieColors.Carbs)
                            MacroProgressRow("Fett", f, goalF, SimpleCalorieColors.Fat)
                        }
                    }
                }
            }
            MealTypes.all.forEach { meal ->
                item {
                    val entries = meals.filter { it.log.mealType == meal }
                    MealCard(meal, entries, onAdd = { onAddFood(meal, dateKey) }, onDelete = { vm.deleteMeal(it.log) })
                }
            }
        }
    }
}

@Composable
private fun MealCard(
    meal: String,
    entries: List<MealLogWithFood>,
    onAdd: () -> Unit,
    onDelete: (MealLogWithFood) -> Unit
) {
    val kcal = entries.sumOf { it.totalCalories }.toInt()
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(SimpleCalorieColors.CardBackground),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(Modifier.fillMaxWidth().clickable(onClick = onAdd), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).background(MealTypes.backgroundFor(meal), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(MealTypes.emojiFor(meal), fontSize = 22.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(meal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        if (entries.isEmpty()) "Noch nichts eingetragen" else "$kcal kcal • ${entries.size} Einträge",
                        fontSize = 12.sp,
                        color = SimpleCalorieColors.TextGray
                    )
                }
                IconButton(
                    onClick = onAdd,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = SimpleCalorieColors.PrimaryLight,
                        contentColor = SimpleCalorieColors.Primary
                    )
                ) {
                    Icon(Icons.Default.Add, "Hinzufügen")
                }
            }
            if (entries.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = SimpleCalorieColors.Background)
                entries.forEach { e ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(e.food.name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(
                                "${e.log.grams.toInt()}g • ${e.totalCalories.toInt()} kcal",
                                fontSize = 12.sp,
                                color = SimpleCalorieColors.TextGray
                            )
                        }
                        IconButton(onClick = { onDelete(e) }) {
                            Icon(
                                Icons.Default.Delete,
                                "Löschen",
                                tint = SimpleCalorieColors.TextGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = SimpleCalorieColors.Background.copy(alpha = 0.6f))
                }
            }
        }
    }
}
