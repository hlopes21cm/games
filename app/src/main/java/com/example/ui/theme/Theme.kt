package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val UnicornLightColorScheme = lightColorScheme(
    primary = CandyPink,
    onPrimary = Color.White,
    primaryContainer = CandyPinkSoft,
    onPrimaryContainer = DeepPlum,
    secondary = LavenderDream,
    onSecondary = Color.White,
    secondaryContainer = LavenderSoft,
    onSecondaryContainer = DeepPlum,
    tertiary = SunnyGold,
    onTertiary = DeepPlum,
    background = SkyCream,
    onBackground = DeepPlum,
    surface = CloudWhite,
    onSurface = DeepPlum,
    surfaceVariant = LavenderSoft,
    onSurfaceVariant = MutedPlum,
    outline = SkyBlueLight
)

val UnicornShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun UnicornCloudsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = UnicornLightColorScheme,
        typography = Typography,
        shapes = UnicornShapes,
        content = content
    )
}
