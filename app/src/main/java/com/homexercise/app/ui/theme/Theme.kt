package com.homexercise.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object C {
    val Ground = Color(0xFFF4F4EF)
    val Ink = Color(0xFF121417)
    val Lime = Color(0xFFC6F432)
    val Line = Color(0xFFD3D3CC)
    val Muted = Color(0xFF555B63)
    val Label = Color(0xFF3A3F47)
    val Card = Color(0xFFFFFFFF)
    val Chip = Color(0xFFE6E6E0)
    val Dark1 = Color(0xFF1B1E22)
    val Dark2 = Color(0xFF23262B)
    val Dark3 = Color(0xFF2C3036)
    val DarkLine = Color(0xFF4A4F57)
    val OnDarkMuted = Color(0xFFC9CDD3)
}

@Composable
fun HomexerciseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = C.Ink,
            onPrimary = Color.White,
            secondary = C.Lime,
            onSecondary = C.Ink,
            background = C.Ground,
            onBackground = C.Ink,
            surface = C.Card,
            onSurface = C.Ink,
            surfaceVariant = C.Chip,
            outline = C.Line,
        ),
        typography = Typography(),
        content = content,
    )
}
