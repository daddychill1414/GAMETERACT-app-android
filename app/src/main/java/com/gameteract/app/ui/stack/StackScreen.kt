@file:OptIn(ExperimentalFoundationApi::class)

package com.gameteract.app.ui.stack

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gameteract.app.domain.model.SwipeAction
import com.gameteract.app.domain.model.UserProfile
import com.gameteract.app.ui.components.AvatarCircle
import com.gameteract.app.ui.components.GameChip
import com.gameteract.app.ui.components.MinimalButton
import com.gameteract.app.ui.components.PlaystyleBars
import com.gameteract.app.ui.components.PlaystyleBars
import com.gameteract.app.ui.components.FloatingParticlesBackground
import com.gameteract.app.ui.components.PulsatingLoadingIndicator
// Removed TypingText
import com.gameteract.app.ui.theme.CardBorder
import com.gameteract.app.ui.theme.DeepVoid
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.MidnightSlate
import com.gameteract.app.ui.theme.NeonPurple
import com.gameteract.app.ui.theme.SurfaceElevated
import com.gameteract.app.ui.theme.SwipeLeftRed
import com.gameteract.app.ui.theme.SwipeRightGreen
import com.gameteract.app.ui.theme.TextMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The Stack — Tinder-style swipeable card deck.
 * Features smooth drag gestures with rotation, glow overlays,
 * animated floating particles, typing text, and a match celebration popup.
 */
@Composable
fun StackScreen(
    onNavigateToLobby: () -> Unit,
    viewModel: StackViewModel = viewModel()
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // ── Animated floating particles background ──
        FloatingParticlesBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp)
        ) {
            // Header
            Text(
                text = "THE STACK",
                style = MaterialTheme.typography.headlineLarge.copy(
                    brush = Brush.horizontalGradient(
                        colors = listOf(ElectricViolet, NeonPurple)
                    )
                ),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            // ── Typing animation subtitle ──
            Text(
                text = "Swipe right to squad up",
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Card area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    viewModel.isLoading -> {
                        // Pulsating loading indicator
                        PulsatingLoadingIndicator()
                    }
                    !viewModel.hasProfiles -> {
                        EmptyStackView()
                    }
                    else -> {
                        // Background card (next in stack) with subtle entrance
                        viewModel.nextProfile?.let { next ->
                            val nextScale by animateFloatAsState(
                                targetValue = 0.92f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                                label = "nextScale"
                            )
                            ProfileCard(
                                profile = next,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .scale(nextScale)
                                    .alpha(0.6f)
                                    .blur(1.dp)
                                    .zIndex(0f)
                            )
                        }

                        // Top swipeable card
                        viewModel.currentProfile?.let { current ->
                            SwipeableCard(
                                profile = current,
                                onSwipe = viewModel::onSwipe,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .zIndex(1f)
                            )
                        }
                    }
                }
            }

            // Action buttons
            if (viewModel.hasProfiles) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp, top = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pass button with hover pulse
                    val passScale = remember { Animatable(1f) }
                    FloatingActionButton(
                        onClick = {
                            viewModel.onSwipe(SwipeAction.LEFT)
                        },
                        containerColor = MidnightSlate,
                        contentColor = SwipeLeftRed,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(64.dp)
                            .scale(passScale.value)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Pass",
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(48.dp))

                    // Squad Up button with glow ring
                    val infiniteTransition = rememberInfiniteTransition(label = "heartGlow")
                    val glowAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 0.8f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "glowAlpha"
                    )
                    Box(contentAlignment = Alignment.Center) {
                        // Glow ring behind heart button
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            ElectricViolet.copy(alpha = glowAlpha * 0.5f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                        FloatingActionButton(
                            onClick = {
                                viewModel.onSwipe(SwipeAction.RIGHT)
                            },
                            containerColor = ElectricViolet,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = "Squad Up",
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }
        }

        // Match popup overlay
        AnimatedVisibility(
            visible = viewModel.matchPopup != null,
            enter = fadeIn(tween(400)) + scaleIn(
                initialScale = 0.3f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.5f)
        ) {
            MatchPopup(
                onDismiss = viewModel::dismissMatchPopup,
                onGoToLobby = {
                    viewModel.dismissMatchPopup()
                    onNavigateToLobby()
                }
            )
        }
    }
}



// ── Swipeable Card ─────────────────────────────────────────────────────────────

@Composable
private fun SwipeableCard(
    profile: UserProfile,
    onSwipe: (SwipeAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val density = LocalDensity.current
    val screenWidthPx = with(density) { screenWidth.toPx() }
    val swipeThreshold = screenWidthPx * 0.3f
    val flyOutTarget = screenWidthPx * 1.5f

    val offsetX = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    val rotation = (offsetX.value / screenWidthPx) * 18f
    val swipeProgress = (offsetX.value / swipeThreshold).coerceIn(-1f, 1f)

    // Scale the back card up as this card moves away
    val dragProgress = (offsetX.value.absoluteValue / swipeThreshold).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = offsetX.value
                rotationZ = rotation
                // Slight vertical bounce as card drags
                translationY = -dragProgress * 20f
            }
            .pointerInput(profile.uid) {
                detectDragGestures(
                    onDragEnd = {
                        coroutineScope.launch {
                            if (offsetX.value.absoluteValue > swipeThreshold) {
                                val direction = if (offsetX.value > 0) SwipeAction.RIGHT else SwipeAction.LEFT
                                val target = if (offsetX.value > 0) flyOutTarget else -flyOutTarget

                                // Fly the card off screen smoothly
                                offsetX.animateTo(
                                    targetValue = target,
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                                onSwipe(direction)
                                // Reset for next card
                                offsetX.snapTo(0f)
                            } else {
                                // Snap back with a spring
                                offsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        coroutineScope.launch {
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        coroutineScope.launch {
                            offsetX.snapTo(offsetX.value + dragAmount.x)
                        }
                    }
                )
            }
    ) {
        ProfileCard(
            profile = profile,
            swipeProgress = swipeProgress
        )
    }
}

// ── Profile Card ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileCard(
    profile: UserProfile,
    modifier: Modifier = Modifier,
    swipeProgress: Float = 0f
) {
    // Card entrance animation
    val enterAlpha = remember { Animatable(0f) }
    val enterScale = remember { Animatable(0.95f) }
    LaunchedEffect(profile.uid) {
        launch { enterAlpha.animateTo(1f, tween(350, easing = FastOutSlowInEasing)) }
        launch { enterScale.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow)) }
    }

    // Border glow based on swipe direction
    val borderColor = when {
        swipeProgress > 0.2f -> SwipeRightGreen.copy(alpha = swipeProgress.absoluteValue)
        swipeProgress < -0.2f -> SwipeLeftRed.copy(alpha = swipeProgress.absoluteValue)
        else -> CardBorder
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                alpha = enterAlpha.value
                scaleX = enterScale.value
                scaleY = enterScale.value
            },
        shape = RoundedCornerShape(24.dp),
        color = MidnightSlate,
        border = androidx.compose.foundation.BorderStroke(
            width = if (swipeProgress.absoluteValue > 0.2f) 2.dp else 1.dp,
            color = borderColor
        ),
        shadowElevation = 12.dp
    ) {
        Box {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                // Avatar & Name row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AvatarCircle(
                        gamerTag = profile.gamerTag,
                        avatarUrl = profile.avatarUrl,
                        size = 64.dp
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = profile.gamerTag,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.platform.emoji,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = profile.platform.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Games
                if (profile.topGames.isNotEmpty()) {
                    Text(
                        text = "TOP GAMES",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        profile.topGames.forEach { game ->
                            GameChip(gameName = game)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Playstyle
                Text(
                    text = "PLAYSTYLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                PlaystyleBars(playstyle = profile.playstyle)

                // Bio
                if (profile.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "BIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Swipe direction overlay with glow
            if (swipeProgress.absoluteValue > 0.15f) {
                val overlayColor = if (swipeProgress > 0) SwipeRightGreen else SwipeLeftRed
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    overlayColor.copy(alpha = swipeProgress.absoluteValue * 0.25f),
                                    Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = if (swipeProgress > 0) Alignment.TopStart else Alignment.TopEnd
                ) {
                    Surface(
                        modifier = Modifier
                            .padding(24.dp)
                            .border(
                                width = 3.dp,
                                color = overlayColor,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        color = Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (swipeProgress > 0) "SQUAD UP" else "NOPE ✕",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = overlayColor,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

// ── Empty Stack ────────────────────────────────────────────────────────────────

@Composable
private fun EmptyStackView() {
    val infiniteTransition = rememberInfiniteTransition(label = "emptyFloat")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatOffset"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(32.dp)
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.gameteract.app.R.drawable.gameteract_logo),
            contentDescription = "Gameteract Logo",
            modifier = Modifier
                .size(80.dp)
                .offset(y = floatOffset.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = androidx.compose.ui.layout.ContentScale.Fit
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No more players",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Check back later for new gamers!")
    }
}

// ── Match Popup ────────────────────────────────────────────────────────────────

@Composable
private fun MatchPopup(
    onDismiss: () -> Unit,
    onGoToLobby: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "matchGlow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "matchGlowScale"
    )
    val emojiFloat by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emojiFloat"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepVoid.copy(alpha = 0.97f)),
        contentAlignment = Alignment.Center
    ) {
        // Background glow orb
        Box(
            modifier = Modifier
                .size(280.dp)
                .scale(glowScale)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricViolet.copy(alpha = 0.2f),
                            NeonPurple.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(48.dp)
        ) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = com.gameteract.app.R.drawable.gameteract_logo),
                contentDescription = "Gameteract Logo",
                modifier = Modifier
                    .size(100.dp)
                    .offset(y = emojiFloat.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "IT'S A MATCH!",
                style = MaterialTheme.typography.displayMedium.copy(
                    brush = Brush.horizontalGradient(
                        colors = listOf(ElectricViolet, NeonPurple)
                    )
                ),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "You and your new teammate are ready to squad up!")

            Spacer(modifier = Modifier.height(48.dp))

            MinimalButton(
                text = "GO TO LOBBY",
                onClick = onGoToLobby,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(
                    text = "Keep Swiping",
                    color = ElectricViolet,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
