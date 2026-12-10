package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BlueLockColorScheme = darkColorScheme(
    primary = ElectricCobalt,
    onPrimary = TextPrimary,
    primaryContainer = DeepCobaltContainer,
    onPrimaryContainer = NeonCyanAura,
    secondary = NeonCyanAura,
    onSecondary = ObsidianPitch,
    secondaryContainer = ElevatedSlate,
    onSecondaryContainer = NeonCyanAura,
    tertiary = EgoGold,
    onTertiary = ObsidianPitch,
    tertiaryContainer = EgoGoldContainer,
    onTertiaryContainer = EgoGold,
    background = ObsidianPitch,
    onBackground = TextPrimary,
    surface = MidnightTurf,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianPitch,
    surfaceContainerLow = MidnightTurf,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = CardSurface,
    outline = CardBorderDim,
    outlineVariant = ColorTokens.SubtleDivider,
    error = RivalCrimson,
    onError = TextPrimary,
    errorContainer = RivalCrimsonContainer,
    onErrorContainer = RivalCrimson
)

private object ColorTokens {
    val SubtleDivider = androidx.compose.ui.graphics.Color(0xFF1A2B4C)
}

val BlueLockShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BlueLockTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BlueLockColorScheme,
        typography = BlueLockTypography,
        shapes = BlueLockShapes,
        content = content
    )
}
