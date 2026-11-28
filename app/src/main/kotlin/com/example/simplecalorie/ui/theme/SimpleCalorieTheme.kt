package com.example.simplecalorie.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object SimpleCalorieColors {
    val Background = Color(0xFF121318)
    val Primary = Color(0xFFFF784E)
    val PrimaryLight = Color(0xFF4A2A20)

    val CardBackground = Color(0xFF1C1D24)
    val CardBackgroundElevated = Color(0xFF252731)
    val CardBorder = Color(0xFF30323D)

    val NavigationBackground = Color(0xFF191A21)
    val NavigationSelected = Color(0xFF35251E)
    val NavigationUnselected = Color(0xFF858998)

    val Protein = Color(0xFFFF5A6E)
    val Carbs = Color(0xFF4A9EFF)
    val Fat = Color(0xFFFFC247)

    val RingTrack = Color(0xFF30323D)
    val Success = Color(0xFF22C55E)

    val TextDark = Color(0xFFF5F5F7)
    val TextGray = Color(0xFF9A9EAD)

    val BreakfastBg = Color(0xFF35251E)
    val LunchBg = Color(0xFF1C3329)
    val DinnerBg = Color(0xFF202B40)
    val SnackBg = Color(0xFF302442)
}

@Composable
fun SimpleCalorieTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = SimpleCalorieColors.Primary,
        onPrimary = SimpleCalorieColors.CardBackground,
        primaryContainer = SimpleCalorieColors.PrimaryLight,
        onPrimaryContainer = Color(0xFFFFDCCB),

        secondary = Color(0xFF00BFA5),
        onSecondary = Color.Black,

        background = SimpleCalorieColors.Background,
        onBackground = SimpleCalorieColors.TextDark,

        surface = Color(0xFF1C1D24),
        onSurface = SimpleCalorieColors.TextDark,

        surfaceVariant = Color(0xFF292B35),
        onSurfaceVariant = SimpleCalorieColors.TextGray,

        outline = Color(0xFF454855)
    )

    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}

fun bmiColor(bmi: Double): Color = when {
    bmi < 18.5 -> Color(0xFF4A9EFF)
    bmi < 25.0 -> Color(0xFF22C55E)
    bmi < 30.0 -> Color(0xFFFFB74D)
    else -> Color(0xFFEF5350)
}
