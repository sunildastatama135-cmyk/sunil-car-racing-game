package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RacingColorScheme = darkColorScheme(
    primary = RacingCrimson,
    onPrimary = TextPrimary,
    primaryContainer = RacingCrimsonDark,
    onPrimaryContainer = TextPrimary,
    secondary = TrophyGold,
    onSecondary = AsphaltBg,
    secondaryContainer = TrophyAmber,
    onSecondaryContainer = AsphaltBg,
    tertiary = NitroCyan,
    onTertiary = AsphaltBg,
    background = AsphaltBg,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = CarbonOutline,
    error = RacingCrimson,
    onError = TextPrimary
)

private val RacingShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SunilRacingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RacingColorScheme,
        typography = RacingTypography,
        shapes = RacingShapes,
        content = content
    )
}
