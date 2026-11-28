package com.example.simplecalorie.ui.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.simplecalorie.data.local.WeightEntryEntity
import com.example.simplecalorie.ui.theme.SimpleCalorieColors
import com.example.simplecalorie.ui.theme.bmiColor
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(vm: ProfileViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val weights by vm.weights.collectAsStateWithLifecycle()
    var showWeight by remember { mutableStateOf(false) }
    var showHeight by remember { mutableStateOf(false) }

    if (profile == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val p = profile!!
    val bmi = p.bmi()

    LazyColumn(
        Modifier.fillMaxSize().background(SimpleCalorieColors.Background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(SimpleCalorieColors.CardBackground)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Mein Profil", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                        Text(
                            "BMI ${String.format(Locale.GERMANY, "%.1f", bmi)} • ${p.bmiCategory()}",
                            fontSize = 13.sp,
                            color = SimpleCalorieColors.TextGray
                        )
                    }
                    Surface(color = bmiColor(bmi).copy(0.15f), shape = RoundedCornerShape(12.dp)) {
                        Text(
                            String.format(Locale.GERMANY, "%.1f", bmi),
                            Modifier.padding(12.dp, 6.dp),
                            fontWeight = FontWeight.Bold,
                            color = bmiColor(bmi),
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    "Gewicht",
                    "${String.format(Locale.GERMANY, "%.1f", p.weightKg)} kg",
                    "Aktualisieren",
                    { showWeight = true },
                    Modifier.weight(1f)
                )
                StatCard("Größe", "${p.heightCm.toInt()} cm", "Ändern", { showHeight = true }, Modifier.weight(1f))
                StatCard("BMI", p.bmiCategory(), "Info", {}, Modifier.weight(1f), bmiColor(bmi))
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(SimpleCalorieColors.CardBackground)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tagesziele", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "${p.goalCalories} kcal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = SimpleCalorieColors.Primary
                    )
                    Slider(
                        value = p.goalCalories.toFloat(),
                        onValueChangeFinished = {},
                        onValueChange = { vm.updateGoals(it.toInt(), p.goalProtein, p.goalCarbs, p.goalFat) },
                        valueRange = 1200f..4000f,
                        steps = 55
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoalField("Protein", p.goalProtein) {
                            vm.updateGoals(
                                p.goalCalories,
                                it,
                                p.goalCarbs,
                                p.goalFat
                            )
                        }
                        GoalField("Carbs", p.goalCarbs) { vm.updateGoals(p.goalCalories, p.goalProtein, it, p.goalFat) }
                        GoalField("Fett", p.goalFat) { vm.updateGoals(p.goalCalories, p.goalProtein, p.goalCarbs, it) }
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(SimpleCalorieColors.CardBackground)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Gewichtsverlauf", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        FilledTonalButton(onClick = { showWeight = true }) {
                            Icon(
                                Icons.Default.Add,
                                null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Wiegen")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    WeightChart(weights)
                    Spacer(Modifier.height(8.dp))
                    weights.take(6).forEach { w ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${String.format(Locale.GERMANY, "%.1f", w.weightKg)} kg",
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY).format(Date(w.timestamp)),
                                    fontSize = 12.sp,
                                    color = SimpleCalorieColors.TextGray
                                )
                            }
                            IconButton(onClick = { vm.deleteWeight(w) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    "Löschen",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = SimpleCalorieColors.Background)
                    }
                }
            }
        }
    }

    if (showWeight) EditNumberDialog(
        "Gewicht eintragen",
        "Gewicht",
        p.weightKg.toString(),
        "kg",
        { showWeight = false }) { showWeight = false; vm.addWeight(it) }
    if (showHeight) EditNumberDialog(
        "Größe ändern",
        "Größe",
        p.heightCm.toInt().toString(),
        "cm",
        { showHeight = false }) { showHeight = false; vm.updateHeight(it) }
}

@Composable
private fun RowScope.GoalField(label: String, value: Int, onSet: (Int) -> Unit) {
    var t by remember(value) { mutableStateOf(value.toString()) }
    OutlinedTextField(
        t,
        { t = it; it.toIntOrNull()?.let(onSet) },
        label = { Text(label, fontSize = 11.sp) },
        suffix = { Text("g", fontSize = 11.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.weight(1f)
    )
}

@Composable
private fun StatCard(
    emoji: String,
    value: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = SimpleCalorieColors.Primary
) {
    Card(
        modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(SimpleCalorieColors.CardBackground)
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 22.sp)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = accent)
            TextButton(onClick = onClick, contentPadding = PaddingValues(0.dp)) { Text(action, fontSize = 11.sp) }
        }
    }
}

@Composable
private fun WeightChart(entries: List<WeightEntryEntity>, modifier: Modifier = Modifier) {
    if (entries.size < 2) {
        Box(modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
            Text("Noch nicht genug Daten – wiege dich 2x für den Verlauf", color = Color.Gray, fontSize = 13.sp)
        }
        return
    }
    val sorted = entries.sortedBy { it.timestamp }.takeLast(30)
    val ws = sorted.map { it.weightKg.toFloat() }
    val minW = (ws.minOrNull() ?: 0f) - 0.5f
    val maxW = (ws.maxOrNull() ?: 0f) + 0.5f
    val range = (maxW - minW).coerceAtLeast(1f)
    Canvas(modifier.fillMaxWidth().height(170.dp).padding(4.dp)) {
        val w = size.width;
        val h = size.height
        val px = 8.dp.toPx();
        val py = 12.dp.toPx()
        fun x(i: Int): Float = px + (w - 2 * px) * i.toFloat() / (sorted.size - 1).toFloat()
        fun y(v: Float): Float = py + (h - 2 * py) * (1f - (v - minW) / range)
        for (k in 0..3) {
            val yy = py + (h - 2 * py) * k / 3f
            drawLine(Color(0xFFE8EAF0), Offset(px, yy), Offset(w - px, yy), 1.dp.toPx())
        }
        val path = Path().apply { moveTo(x(0), y(ws[0])); for (i in 1 until ws.size) lineTo(x(i), y(ws[i])) }
        drawPath(
            path,
            SimpleCalorieColors.Primary,
            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        ws.forEachIndexed { i, v ->
            drawCircle(SimpleCalorieColors.Primary, 4.dp.toPx(), Offset(x(i), y(v)))
            drawCircle(SimpleCalorieColors.CardBackground, 2.dp.toPx(), Offset(x(i), y(v)))
        }
    }
}

@Composable
private fun EditNumberDialog(
    title: String,
    label: String,
    initial: String,
    suffix: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var t by remember { mutableStateOf(initial.replace(',', '.')) }
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(title) },
        text = {
            OutlinedTextField(
                t,
                { t = it },
                label = { Text("$label ($suffix)") },
                suffix = { Text(suffix) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = {
                t.replace(',', '.').toDoubleOrNull()?.let { if (it > 0) onConfirm(it) }
            }) { Text("Speichern") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } }
    )
}
