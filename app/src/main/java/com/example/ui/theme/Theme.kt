package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ArcadeColorScheme = darkColorScheme(
    primary = ArcadeYellow,
    onPrimary = ArcadeInk,
    primaryContainer = ArcadeYellowDark,
    onPrimaryContainer = ArcadeInk,
    secondary = ArcadeCyan,
    onSecondary = ArcadeInk,
    secondaryContainer = ArcadeCyanDark,
    onSecondaryContainer = ArcadeCream,
    tertiary = ArcadeRed,
    onTertiary = ArcadeCream,
    tertiaryContainer = ArcadeRedDark,
    onTertiaryContainer = ArcadeCream,
    background = ArcadeBg,
    onBackground = ArcadeCream,
    surface = ArcadeSurface,
    onSurface = ArcadeCream,
    surfaceVariant = ArcadeSurfaceHigh,
    onSurfaceVariant = ArcadeMuted,
    outline = ArcadeInk,
    error = ArcadeRed,
    onError = ArcadeCream
)

val ArcadeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BrigaMemeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArcadeColorScheme,
        typography = AppTypography,
        shapes = ArcadeShapes,
        content = content
    )
}
