package com.example.simplecalorie.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simplecalorie.ui.theme.SimpleCalorieColors

@Composable
fun CalorieRing(eaten: Int, goal: Int, modifier: Modifier = Modifier) {
    val progress = if (goal > 0) (eaten.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val remaining = (goal - eaten).coerceAtLeast(0)
    val color = if (progress >= 1f) SimpleCalorieColors.Success else SimpleCalorieColors.Primary
    Box(modifier = modifier.size(148.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 14.dp.toPx()
            drawArc(SimpleCalorieColors.RingTrack, -90f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
            if (progress > 0f) drawArc(
                color,
                -90f,
                progress * 360f,
                false,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$remaining", fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Text("kcal übrig", fontSize = 12.sp, color = SimpleCalorieColors.TextGray)
            Text("$eaten / $goal", fontSize = 11.sp, color = SimpleCalorieColors.TextGray)
        }
    }
}
