package com.gameteract.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * GAMETERACT "Midnight Violet" dark theme.
 * Dark-only — no light theme variant.
 */

private val GameteractColorScheme = darkColorScheme(
    // Primary action color (Electric Violet)
    primary = ElectricViolet,
    onPrimary = PureWhite,
    primaryContainer = SurfaceElevated,
    onPrimaryContainer = ElectricViolet,

    // Secondary (Neon Purple)
    secondary = NeonPurple,
    onSecondary = PureWhite,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = NeonPurple,

    // Tertiary
    tertiary = NeonPurple,
    onTertiary = PureWhite,

    // Background & Surface
    background = DeepVoid,
    onBackground = PureWhite,
    surface = MidnightSlate,
    onSurface = PureWhite,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextMuted,

    // Error
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    // Outline
    outline = CardBorder,
    outlineVariant = CardBorder,

    // Inverse
    inverseSurface = PureWhite,
    inverseOnSurface = DeepVoid,
    inversePrimary = ElectricViolet,

    // Scrim
    scrim = Color(0x80000000)
)

private val GameteractShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GameteractTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameteractColorScheme,
        typography = GameteractTypography,
        shapes = GameteractShapes,
        content = content
    )
}
