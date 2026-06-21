package com.gameteract.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gameteract.app.ui.theme.GtPrimary
import com.gameteract.app.ui.theme.GtSecondary
import com.gameteract.app.ui.theme.GtAccent
import com.gameteract.app.ui.theme.GtTextSecondary
import kotlin.math.cos
import kotlin.math.sin

// ═══════════════════════════════════════════════════════════════
//  Premium Animated Background
//  Three large radial gradient orbs orbit slowly, creating a
//  fluid, iridescent purple "aurora" behind the UI.
// ═══════════════════════════════════════════════════════════════

@Composable
fun FloatingParticlesBackground() {
    val transition = rememberInfiniteTransition(label = "bg")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 40000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = Math.toRadians(time.toDouble())

        // Orb 1 — top-left drift, glossy light purple
        val cx1 = w * 0.3f + w * 0.25f * sin(t * 0.7).toFloat()
        val cy1 = h * 0.25f + h * 0.15f * cos(t * 0.9).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GtPrimary.copy(alpha = 0.18f),
                    GtPrimary.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                center = Offset(cx1, cy1),
                radius = w * 0.7f
            ),
            radius = w * 0.7f,
            center = Offset(cx1, cy1)
        )

        // Orb 2 — bottom-right drift, deep electric purple
        val cx2 = w * 0.7f + w * 0.2f * cos(t * 0.5).toFloat()
        val cy2 = h * 0.7f + h * 0.2f * sin(t * 1.1).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GtSecondary.copy(alpha = 0.22f),
                    GtSecondary.copy(alpha = 0.04f),
                    Color.Transparent
                ),
                center = Offset(cx2, cy2),
                radius = w * 0.8f
            ),
            radius = w * 0.8f,
            center = Offset(cx2, cy2)
        )

        // Orb 3 — centre drift, soft highlight accent
        val cx3 = w * 0.5f + w * 0.3f * sin(t * 1.3 + 2.0).toFloat()
        val cy3 = h * 0.45f + h * 0.25f * cos(t * 0.6 + 1.0).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GtAccent.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(cx3, cy3),
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = Offset(cx3, cy3)
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  Pulsating Loading Indicator
// ═══════════════════════════════════════════════════════════════

@Composable
fun PulsatingLoadingIndicator(text: String = "Loading...") {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = GtPrimary,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = text, color = GtTextSecondary)
    }
}
