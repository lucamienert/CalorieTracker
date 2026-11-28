package com.example.simplecalorie.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simplecalorie.data.local.FoodItemEntity
import com.example.simplecalorie.ui.theme.SimpleCalorieColors

@Composable
fun LogMealDialog(
    food: FoodItemEntity,
    mealType: String,
    onDismiss: () -> Unit,
    onConfirm: (grams: Double) -> Unit,
    onTogglePin: () -> Unit
) {
    var gramsText by remember(food) { mutableStateOf(food.defaultServingGrams.toInt().toString()) }
    val grams = gramsText.toDoubleOrNull() ?: 0.0
    val f = grams / 100.0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    food.name,
                    Modifier.weight(1f),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = onTogglePin) {
                    Icon(if (food.isOfflineSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder, "Pin")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AssistChip(onClick = {}, label = { Text("→ $mealType") })
                OutlinedTextField(
                    gramsText,
                    { gramsText = it },
                    label = { Text("Menge in g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(
                            "${(food.caloriesPer100g * f).toInt()} kcal für ${grams.toInt()}g",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            "P ${(food.proteinPer100g * f).toInt()}g • C ${(food.carbsPer100g * f).toInt()}g • F ${(food.fatPer100g * f).toInt()}g",
                            fontSize = 13.sp,
                            color = SimpleCalorieColors.TextGray
                        )
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { if (grams > 0) onConfirm(grams) }) { Text("Eintragen") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } }
    )
}
