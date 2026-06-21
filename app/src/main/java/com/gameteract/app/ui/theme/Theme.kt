package com.gameteract.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * GAMETERACT dark theme — deep purple void with iridescent accent.
 */

private val GameteractColorScheme = darkColorScheme(
    primary            = GtPrimary,
    onPrimary          = GtBackground,
    primaryContainer   = GtSurfaceHigh,
    onPrimaryContainer = GtPrimary,

    secondary            = GtSecondary,
    onSecondary          = GtTextPrimary,
    secondaryContainer   = GtSurface,
    onSecondaryContainer = GtSecondary,

    tertiary   = GtAccent,
    onTertiary = GtBackground,

    background   = GtBackground,
    onBackground = GtTextPrimary,
    surface      = GtSurface,
    onSurface    = GtTextPrimary,
    surfaceVariant   = GtSurfaceHigh,
    onSurfaceVariant = GtTextSecondary,

    error            = GtError,
    onError          = Color.White,
    errorContainer   = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    outline        = GtBorder,
    outlineVariant = GtBorder,

    inverseSurface   = GtTextPrimary,
    inverseOnSurface = GtBackground,
    inversePrimary   = GtSecondary,

    scrim = Color(0xCC000000)
)

private val GameteractShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small      = RoundedCornerShape(12.dp),
    medium     = RoundedCornerShape(16.dp),
    large      = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GameteractTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameteractColorScheme,
        typography  = GameteractTypography,
        shapes      = GameteractShapes,
        content     = content
    )
}
