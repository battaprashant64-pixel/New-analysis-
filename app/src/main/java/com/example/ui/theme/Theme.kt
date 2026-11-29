package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ChartGuruColorScheme = darkColorScheme(
    primary = BullEmerald,
    onPrimary = ObsidianBg,
    primaryContainer = BullEmeraldDark,
    onPrimaryContainer = BullEmerald,
    secondary = AmberGold,
    onSecondary = ObsidianBg,
    secondaryContainer = SlateElevated,
    onSecondaryContainer = AmberGold,
    tertiary = CyanInfo,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateElevated,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = BearCoral,
    onError = TextPrimary,
    errorContainer = BearCoralDark,
    onErrorContainer = BearCoral
)

private val ChartGuruShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ChartGuruTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ChartGuruColorScheme,
        typography = ChartGuruTypography,
        shapes = ChartGuruShapes,
        content = content
    )
}
