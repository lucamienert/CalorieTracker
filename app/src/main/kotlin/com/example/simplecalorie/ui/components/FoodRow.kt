package com.example.simplecalorie.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simplecalorie.data.local.FoodItemEntity
import com.example.simplecalorie.ui.theme.SimpleCalorieColors

@Composable
fun FoodRow(food: FoodItemEntity, isLocal: Boolean, onAdd: () -> Unit, onPin: () -> Unit, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    food.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, false)
                )
                Spacer(Modifier.width(6.dp))
                if (food.isAvailableOffline() || isLocal) Icon(
                    Icons.Default.OfflinePin,
                    "Offline",
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(16.dp)
                )
                else Icon(Icons.Default.Cloud, "Online", tint = Color.Gray, modifier = Modifier.size(15.dp))
            }
            Text(
                "${food.brand ?: "Allgemein"} • ${food.caloriesPer100g.toInt()} kcal/100g",
                fontSize = 12.sp,
                color = SimpleCalorieColors.TextGray
            )
            Text(
                "P ${food.proteinPer100g.toInt()} • C ${food.carbsPer100g.toInt()} • F ${food.fatPer100g.toInt()}" + if (food.logCount > 0) " • 🔥${food.logCount}x" else "",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
        IconButton(onClick = onPin) {
            Icon(
                if (food.isOfflineSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                "Pin",
                tint = if (food.isOfflineSaved) SimpleCalorieColors.Primary else Color.Gray
            )
        }
        FilledTonalIconButton(
            onClick = onAdd,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = SimpleCalorieColors.PrimaryLight,
                contentColor = SimpleCalorieColors.Primary
            )
        ) {
            Icon(Icons.Default.Add, "Hinzufügen")
        }
    }
}
