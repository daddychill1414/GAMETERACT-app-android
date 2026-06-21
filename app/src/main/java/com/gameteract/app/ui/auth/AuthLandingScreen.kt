package com.gameteract.app.ui.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gameteract.app.R
import com.gameteract.app.ui.components.FloatingParticlesBackground
import com.gameteract.app.ui.components.MinimalButton
import com.gameteract.app.ui.components.ButtonVariant
import com.gameteract.app.ui.theme.GtBackground
import com.gameteract.app.ui.theme.GtPrimary
import com.gameteract.app.ui.theme.GtSecondary
import com.gameteract.app.ui.theme.GtAccent
import com.gameteract.app.ui.theme.GtTextSecondary

@Composable
fun AuthLandingScreen(
    onNavigateToSignIn: () -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GtBackground)
    ) {
        // ── Animated aurora background ──
        FloatingParticlesBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // ── Bounce-in logo ──
            val entranceScale = remember { Animatable(0f) }
            val entranceAlpha = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                launch {
                    entranceAlpha.animateTo(1f, tween(600))
                }
                entranceScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f)
                )
            }

            val pulse = rememberInfiniteTransition(label = "logoPulse")
            val logoScale by pulse.animateFloat(
                initialValue = 0.97f,
                targetValue = 1.03f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2500, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "logoScale"
            )

            Image(
                painter = painterResource(id = R.drawable.gameteract_logo),
                contentDescription = "Gameteract Logo",
                modifier = Modifier
                    .size(160.dp)
                    .scale(entranceScale.value * logoScale)
                    .alpha(entranceAlpha.value),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Brand name ──
            Text(
                text = "GAMETERACT",
                style = MaterialTheme.typography.displayMedium.copy(
                    brush = Brush.horizontalGradient(
                        colors = listOf(GtAccent, GtPrimary, GtSecondary)
                    )
                ),
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp,
                modifier = Modifier
                    .scale(entranceScale.value)
                    .alpha(entranceAlpha.value)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Connect  ·  Play  ·  Dominate",
                style = MaterialTheme.typography.bodyMedium,
                color = GtTextSecondary,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(entranceAlpha.value)
            )

            Spacer(modifier = Modifier.weight(1f))

            // ── CTA Buttons ──
            MinimalButton(
                text = "Sign In",
                onClick = onNavigateToSignIn,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            MinimalButton(
                text = "Create Account",
                onClick = onNavigateToSignUp,
                modifier = Modifier.fillMaxWidth(),
                variant = ButtonVariant.OUTLINE
            )

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}
