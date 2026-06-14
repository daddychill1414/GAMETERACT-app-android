package com.gameteract.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import coil.compose.AsyncImage
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.NeonPurple
import com.gameteract.app.ui.theme.DeepVoid

/**
 * Circular avatar that shows the user's profile picture if available,
 * otherwise falls back to initials with a gradient background.
 */
@Composable
fun AvatarCircle(
    gamerTag: String,
    modifier: Modifier = Modifier,
    avatarUrl: String? = null,
    size: Dp = 48.dp
) {
    val initials = remember(gamerTag) {
        gamerTag.take(2).uppercase()
    }

    val gradientColors = remember(gamerTag) {
        val hash = gamerTag.hashCode()
        val hue1 = (hash and 0xFF) / 255f
        val hue2 = ((hash shr 8) and 0xFF) / 255f
        listOf(
            ElectricViolet.copy(alpha = 0.7f + hue1 * 0.3f),
            NeonPurple.copy(alpha = 0.7f + hue2 * 0.3f)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "avatarRotate")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(DeepVoid) // Inner background
            .border(
                width = 2.dp,
                brush = Brush.sweepGradient(
                    colors = gradientColors,
                    center = androidx.compose.ui.geometry.Offset.Unspecified
                ),
                shape = CircleShape
            )
            .graphicsLayer { rotationZ = rotation }, // Rotate the whole box to spin the border
        contentAlignment = Alignment.Center
    ) {
        // Counter-rotate the inner content so only the border appears to spin
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Brush.linearGradient(gradientColors))
                .graphicsLayer { rotationZ = -rotation },
            contentAlignment = Alignment.Center
        ) {
        if (avatarUrl != null) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = "$gamerTag avatar",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = initials,
                color = Color.White,
                fontSize = (size.value / 2.5f).sp,
                fontWeight = FontWeight.Bold
            )
        }
        }
    }
}
