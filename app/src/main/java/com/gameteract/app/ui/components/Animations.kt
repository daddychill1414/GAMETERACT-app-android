package com.gameteract.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.NeonPurple
import com.gameteract.app.ui.theme.TextMuted
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

// ── Floating Particles Background ──────────────────────────────────────────────

@Composable
fun FloatingParticlesBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .alpha(0.4f)
    ) {
        val w = size.width
        val h = size.height
        val particleCount = 18

        for (i in 0 until particleCount) {
            val seed = i * 137.5f
            val radius = 2f + (i % 4) * 1.5f
            val speed = 0.3f + (i % 3) * 0.2f
            val angle = Math.toRadians((time * speed + seed).toDouble())
            val cx = (w * 0.1f) + (w * 0.8f) * ((sin(angle + i) * 0.5 + 0.5).toFloat())
            val cy = (h * 0.05f) + (h * 0.9f) * ((cos(angle * 0.7 + i * 0.5) * 0.5 + 0.5).toFloat())

            val color = if (i % 2 == 0)
                ElectricViolet.copy(alpha = 0.15f + (sin(angle * 2).toFloat() * 0.1f))
            else
                NeonPurple.copy(alpha = 0.1f + (cos(angle * 1.5).toFloat() * 0.08f))

            drawCircle(
                color = color,
                radius = radius,
                center = Offset(cx, cy)
            )
        }
    }
}

// ── Typing Text Animation ──────────────────────────────────────────────────────

@Composable
fun TypingText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = TextMuted,
    typingDelay: Long = 45L
) {
    var visibleChars by remember { mutableIntStateOf(0) }
    var showCursor by remember { mutableStateOf(true) }

    LaunchedEffect(text) {
        visibleChars = 0
        for (i in text.indices) {
            delay(typingDelay)
            visibleChars = i + 1
        }
        // Blink cursor after typing finishes
        repeat(6) {
            delay(500)
            showCursor = !showCursor
        }
        showCursor = false
    }

    val displayString = buildAnnotatedString {
        append(text.take(visibleChars))
        if (showCursor) {
            append("▌")
        }
        withStyle(SpanStyle(color = Color.Transparent)) {
            val dropCount = if (showCursor && visibleChars < text.length) visibleChars + 1 else visibleChars
            if (dropCount < text.length) {
                append(text.drop(dropCount))
            }
        }
    }

    Text(
        text = displayString,
        style = style,
        color = color,
        modifier = modifier
    )
}

// ── Pulsating Loading Indicator ────────────────────────────────────────────────

@Composable
fun PulsatingLoadingIndicator(text: String = "Loading...") {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = ElectricViolet,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
        )
        Spacer(modifier = Modifier.height(16.dp))
        TypingText(text = text)
    }
}
