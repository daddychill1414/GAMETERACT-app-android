package com.gameteract.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gameteract.app.R
import com.gameteract.app.ui.components.FloatingParticlesBackground
import com.gameteract.app.ui.components.GlowingButton
import com.gameteract.app.ui.components.TypingText
import com.gameteract.app.ui.theme.DeepVoid
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.NeonPurple
import com.gameteract.app.ui.theme.TextMuted
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.scale

@Composable
fun AuthLandingScreen(
    onNavigateToSignIn: () -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepVoid)
    ) {
        // Add floating animated particles
        FloatingParticlesBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Pulsating App Logo
            val infiniteTransition = rememberInfiniteTransition(label = "logoPulse")
            val logoScale by infiniteTransition.animateFloat(
                initialValue = 0.95f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "logoScale"
            )

            Image(
                painter = painterResource(id = R.drawable.ic_launcher_gt),
                contentDescription = "Gameteract Logo",
                modifier = Modifier
                    .size(120.dp)
                    .scale(logoScale),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "GAMETERACT",
                style = MaterialTheme.typography.displayMedium.copy(
                    brush = Brush.horizontalGradient(
                        colors = listOf(ElectricViolet, NeonPurple)
                    ),
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = ElectricViolet.copy(alpha = 0.5f),
                        blurRadius = 16f
                    )
                ),
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            TypingText(
                text = "Connect. Play. Dominate.",
                style = MaterialTheme.typography.titleMedium,
                color = TextMuted,
                typingDelay = 60L
            )

            Spacer(modifier = Modifier.height(64.dp))

            TypingText(
                text = "Ready to squad up?",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                typingDelay = 50L
            )

            Spacer(modifier = Modifier.height(24.dp))

            GlowingButton(
                text = "Yes, Sign In",
                onClick = onNavigateToSignIn,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            GlowingButton(
                text = "No, Create Account",
                onClick = onNavigateToSignUp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
