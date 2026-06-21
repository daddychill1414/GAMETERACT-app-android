package com.gameteract.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.gameteract.app.domain.model.Platform
import com.gameteract.app.ui.components.FloatingParticlesBackground
import com.gameteract.app.ui.components.MinimalButton
// TypingText removed
import com.gameteract.app.ui.theme.CardBorder
import com.gameteract.app.ui.theme.DeepVoid
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.ErrorRed
import com.gameteract.app.ui.theme.MidnightSlate
import com.gameteract.app.ui.theme.NeonPurple
import com.gameteract.app.ui.theme.SurfaceElevated
import com.gameteract.app.ui.theme.TextMuted

/**
 * Multi-step gamified onboarding screen.
 * 5 steps: Gamer Tag → Platform → Top Games → Playstyle → Bio
 */
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = viewModel()
) {
    LaunchedEffect(viewModel.onboardingComplete) {
        if (viewModel.onboardingComplete) {
            onComplete()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepVoid)
    ) {
        FloatingParticlesBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Top bar with back button and progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (viewModel.currentStep > 0) {
                    IconButton(onClick = viewModel::previousStep) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Step ${viewModel.currentStep + 1} of ${OnboardingViewModel.TOTAL_STEPS}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { viewModel.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = ElectricViolet,
                trackColor = SurfaceElevated
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Step content with slide animation
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = viewModel.currentStep,
                    transitionSpec = {
                        val duration = 400
                        if (targetState > initialState) {
                            // Moving forward
                            (slideInHorizontally(animationSpec = tween(duration)) { width -> width } + fadeIn(animationSpec = tween(duration)) + scaleIn(initialScale = 0.9f)) togetherWith
                                    (slideOutHorizontally(animationSpec = tween(duration)) { width -> -width } + fadeOut(animationSpec = tween(duration)) + scaleOut(targetScale = 0.9f))
                        } else {
                            // Moving backward
                            (slideInHorizontally(animationSpec = tween(duration)) { width -> -width } + fadeIn(animationSpec = tween(duration)) + scaleIn(initialScale = 0.9f)) togetherWith
                                    (slideOutHorizontally(animationSpec = tween(duration)) { width -> width } + fadeOut(animationSpec = tween(duration)) + scaleOut(targetScale = 0.9f))
                        }
                    },
                    label = "stepContent"
                ) { step ->
                    when (step) {
                        0 -> StepGamerTag(viewModel)
                        1 -> StepPlatform(viewModel)
                        2 -> StepTopGames(viewModel)
                        3 -> StepPlaystyle(viewModel)
                        4 -> StepBio(viewModel)
                    }
                }
            }

            // Error
            AnimatedVisibility(visible = viewModel.error != null) {
                Text(
                    text = viewModel.error ?: "",
                    color = ErrorRed,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CTA Button
            MinimalButton(
                text = if (viewModel.currentStep == OnboardingViewModel.TOTAL_STEPS - 1) {
                    "🚀 SQUAD UP!"
                } else {
                    "NEXT →"
                },
                onClick = viewModel::nextStep,
                enabled = viewModel.canProceed,
                isLoading = viewModel.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ── Step 1: Gamer Tag ──────────────────────────────────────────────────────────

@Composable
private fun StepGamerTag(viewModel: OnboardingViewModel) {
    Column {
        Text(
            text = "Choose your",
            style = MaterialTheme.typography.headlineLarge,
            color = TextMuted
        )
        Text(
            text = "Gamer Tag",
            style = MaterialTheme.typography.displayMedium.copy(
                brush = Brush.horizontalGradient(
                    colors = listOf(ElectricViolet, NeonPurple)
                )
            ),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "This is how other players will find you.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = viewModel.gamerTag,
            onValueChange = viewModel::onGamerTagChange,
            label = { Text("Gamer Tag") },
            placeholder = { Text("e.g. ShadowBlade_42") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricViolet,
                unfocusedBorderColor = CardBorder,
                focusedLabelColor = ElectricViolet,
                unfocusedLabelColor = TextMuted,
                cursorColor = ElectricViolet,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${viewModel.gamerTag.length}/20 characters",
            style = MaterialTheme.typography.labelSmall,
            color = if (viewModel.gamerTag.length >= 3) ElectricViolet else TextMuted
        )
    }
}

// ── Step 2: Platform ───────────────────────────────────────────────────────────

@Composable
private fun StepPlatform(viewModel: OnboardingViewModel) {
    Column {
        Text(
            text = "Select your",
            style = MaterialTheme.typography.headlineLarge,
            color = TextMuted
        )
        Text(
            text = "Platform",
            style = MaterialTheme.typography.displayMedium.copy(
                brush = Brush.horizontalGradient(
                    colors = listOf(ElectricViolet, NeonPurple)
                )
            ),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Where do you game the most?",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Platform.entries.forEach { platform ->
                val isSelected = viewModel.selectedPlatform == platform
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.onPlatformSelect(platform) }
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    width = 2.dp,
                                    brush = Brush.horizontalGradient(
                                        listOf(ElectricViolet, NeonPurple)
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                )
                            } else {
                                Modifier.border(
                                    width = 1.dp,
                                    color = CardBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        ),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) SurfaceElevated else MidnightSlate
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val icon = when (platform) {
                            com.gameteract.app.domain.model.Platform.PC -> Icons.Default.Person
                            com.gameteract.app.domain.model.Platform.MOBILE -> Icons.Default.Phone
                            else -> Icons.Default.PlayArrow
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) ElectricViolet else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = platform.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) ElectricViolet
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ── Step 3: Top Games ──────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepTopGames(viewModel: OnboardingViewModel) {
    Column {
        Text(
            text = "Your top",
            style = MaterialTheme.typography.headlineLarge,
            color = TextMuted
        )
        Text(
            text = "Games",
            style = MaterialTheme.typography.displayMedium.copy(
                brush = Brush.horizontalGradient(
                    colors = listOf(ElectricViolet, NeonPurple)
                )
            ),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Add up to 5 games you play the most.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = viewModel.gameInput,
                onValueChange = viewModel::onGameInputChange,
                label = { Text("Game name") },
                placeholder = { Text("e.g. Valorant") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { viewModel.addGame() }),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricViolet,
                    unfocusedBorderColor = CardBorder,
                    focusedLabelColor = ElectricViolet,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = ElectricViolet,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = viewModel::addGame,
                enabled = viewModel.gameInput.isNotBlank() && viewModel.topGames.size < 5
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add game",
                    tint = if (viewModel.gameInput.isNotBlank()) ElectricViolet else TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${viewModel.topGames.size}/5 games added",
            style = MaterialTheme.typography.labelSmall,
            color = if (viewModel.topGames.isNotEmpty()) ElectricViolet else TextMuted
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Game chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.topGames.forEach { game ->
                Surface(
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = ElectricViolet.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(20.dp)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceElevated
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = 12.dp,
                            top = 6.dp,
                            bottom = 6.dp,
                            end = 4.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = game,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricViolet
                        )
                        IconButton(
                            onClick = { viewModel.removeGame(game) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove $game",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Step 4: Playstyle Sliders ──────────────────────────────────────────────────

@Composable
private fun StepPlaystyle(viewModel: OnboardingViewModel) {
    Column {
        Text(
            text = "Define your",
            style = MaterialTheme.typography.headlineLarge,
            color = TextMuted
        )
        Text(
            text = "Playstyle",
            style = MaterialTheme.typography.displayMedium.copy(
                brush = Brush.horizontalGradient(
                    colors = listOf(ElectricViolet, NeonPurple)
                )
            ),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Adjust the sliders to match how you play.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Aggression
        PlaystyleSlider(
            icon = Icons.Default.Warning,
            label = "Aggression",
            leftLabel = "Passive",
            rightLabel = "Aggressive",
            value = viewModel.aggression,
            onValueChange = viewModel::onAggressionChange
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Teamwork
        PlaystyleSlider(
            icon = Icons.Default.Person,
            label = "Teamwork",
            leftLabel = "Solo Wolf",
            rightLabel = "Team Player",
            value = viewModel.teamwork,
            onValueChange = viewModel::onTeamworkChange
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Strategy
        PlaystyleSlider(
            icon = Icons.Default.Settings,
            label = "Strategy",
            leftLabel = "Casual",
            rightLabel = "Hardcore",
            value = viewModel.strategy,
            onValueChange = viewModel::onStrategyChange
        )
    }
}

@Composable
private fun PlaystyleSlider(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    leftLabel: String,
    rightLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricViolet
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = ElectricViolet,
                activeTrackColor = ElectricViolet,
                inactiveTrackColor = SurfaceElevated
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

// ── Step 5: Bio & Avatar ────────────────────────────────────────────────────────────────

@Composable
private fun StepBio(viewModel: OnboardingViewModel) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> viewModel.onAvatarSelected(uri) }
    )

    Column {
        Text(
            text = "Tell us about",
            style = MaterialTheme.typography.headlineLarge,
            color = TextMuted
        )
        Text(
            text = "You",
            style = MaterialTheme.typography.displayMedium.copy(
                brush = Brush.horizontalGradient(
                    colors = listOf(ElectricViolet, NeonPurple)
                )
            ),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "A short bio so your future squad knows what you're about, and pick a sick avatar.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Avatar Picker
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(MidnightSlate)
                .clickable {
                    photoPickerLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            if (viewModel.avatarUri != null) {
                AsyncImage(
                    model = viewModel.avatarUri,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Add, contentDescription = "Add Avatar", tint = ElectricViolet)
                    Text("Avatar", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = viewModel.bio,
            onValueChange = viewModel::onBioChange,
            label = { Text("Bio (optional)") },
            placeholder = { Text("Looking for chill teammates who don't rage quit...") },
            minLines = 4,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricViolet,
                unfocusedBorderColor = CardBorder,
                focusedLabelColor = ElectricViolet,
                unfocusedLabelColor = TextMuted,
                cursorColor = ElectricViolet,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${viewModel.bio.length}/200 characters",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Summary preview
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MidnightSlate,
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Profile Preview",
                        style = MaterialTheme.typography.titleSmall,
                        color = ElectricViolet
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = viewModel.gamerTag,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = viewModel.selectedPlatform.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = viewModel.topGames.joinToString(", "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
