package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KalchakraColorScheme = lightColorScheme(
    primary = MaroonPrimary,
    onPrimary = CreamCard,
    primaryContainer = MaroonRich,
    onPrimaryContainer = GoldSoft,
    secondary = RoyalGold,
    onSecondary = MaroonDeep,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = InkMaroon,
    tertiary = AuspiciousGreen,
    onTertiary = CreamCard,
    background = CreamBackground,
    onBackground = InkMaroon,
    surface = CreamCard,
    onSurface = InkMaroon,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = InkMuted,
    outline = CreamBorder,
    error = SindoorRed,
    onError = CreamCard
)

val KalchakraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KalchakraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KalchakraColorScheme,
        typography = Typography,
        shapes = KalchakraShapes,
        content = content
    )
}
