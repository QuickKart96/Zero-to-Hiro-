package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GameColorScheme = darkColorScheme(
    primary = SaffronPrimary,
    onPrimary = EmeraldDeep,
    primaryContainer = SaffronDeep,
    onPrimaryContainer = IvoryLight,
    secondary = PeacockBright,
    onSecondary = EmeraldDeep,
    secondaryContainer = PeacockTeal,
    onSecondaryContainer = IvoryLight,
    tertiary = GoldCoin,
    onTertiary = EmeraldDeep,
    background = EmeraldDeep,
    onBackground = IvoryLight,
    surface = EmeraldSurface,
    onSurface = IvoryLight,
    surfaceVariant = EmeraldCard,
    onSurfaceVariant = IvoryMuted,
    outline = EmeraldHighlight,
    error = CrimsonAlert,
    onError = IvoryLight
)

val GameShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZeroToHeroTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameColorScheme,
        typography = Typography,
        shapes = GameShapes,
        content = content
    )
}
