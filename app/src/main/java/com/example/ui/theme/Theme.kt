package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = AntiqueGold,
    onSecondary = Color.White,
    secondaryContainer = BeigeSurfaceVariant,
    onSecondaryContainer = OnBeigeInk,
    tertiary = NavyMedium,
    onTertiary = Color.White,
    tertiaryContainer = AntiqueGoldSoft,
    onTertiaryContainer = NavyDeep,
    background = BeigeCanvas,
    onBackground = OnBeigeInk,
    surface = BeigeSurface,
    onSurface = OnBeigeInk,
    surfaceVariant = BeigeSurfaceVariant,
    onSurfaceVariant = OnBeigeMuted,
    outline = BeigeBorder,
    outlineVariant = BeigeSurfaceVariant,
    error = IneligibleRed,
    onError = Color.White,
    errorContainer = IneligibleRedContainer,
    onErrorContainer = OnIneligibleRedContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkBeigePrimary,
    onPrimary = NavyDeep,
    primaryContainer = DarkNavySurfaceVariant,
    onPrimaryContainer = DarkOnNavyText,
    secondary = DarkBeigeSecondary,
    onSecondary = NavyDeep,
    secondaryContainer = DarkNavySurfaceVariant,
    onSecondaryContainer = DarkOnNavyText,
    tertiary = AntiqueGold,
    onTertiary = NavyDeep,
    background = DarkNavyBackground,
    onBackground = DarkOnNavyText,
    surface = DarkNavySurface,
    onSurface = DarkOnNavyText,
    surfaceVariant = DarkNavySurfaceVariant,
    onSurfaceVariant = DarkOnNavyMuted,
    outline = DarkBorder,
    outlineVariant = DarkNavySurfaceVariant,
    error = DarkIneligibleRed,
    onError = Color(0xFF3F0606),
    errorContainer = DarkIneligibleRedContainer,
    onErrorContainer = Color(0xFFFEE2E2)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun PresumptiveTaxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
