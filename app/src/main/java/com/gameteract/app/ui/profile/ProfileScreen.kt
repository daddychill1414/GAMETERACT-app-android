package com.gameteract.app.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.gameteract.app.domain.model.Platform
import com.gameteract.app.ui.components.AvatarCircle
import com.gameteract.app.ui.components.GameChip
import com.gameteract.app.ui.components.GlowingButton
import com.gameteract.app.ui.components.PlaystyleBars
import com.gameteract.app.ui.components.PulsatingLoadingIndicator
import com.gameteract.app.ui.components.TypingText
import com.gameteract.app.ui.theme.CardBorder
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.ErrorRed
import com.gameteract.app.ui.theme.MidnightSlate
import com.gameteract.app.ui.theme.NeonPurple
import com.gameteract.app.ui.theme.SurfaceElevated
import com.gameteract.app.ui.theme.TextMuted

@Composable
fun ProfileScreen(
    onNavigateToAuth: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val profile = viewModel.profile

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (viewModel.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                PulsatingLoadingIndicator(text = "Loading profile...")
            }
        } else if (profile != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ── Header Row ──────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (viewModel.isEditing) "EDIT PROFILE" else "PROFILE",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            brush = Brush.horizontalGradient(
                                colors = listOf(ElectricViolet, NeonPurple)
                            )
                        ),
                        fontWeight = FontWeight.Bold
                    )

                    if (!viewModel.isEditing) {
                        IconButton(onClick = { viewModel.startEditing() }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit Profile",
                                tint = ElectricViolet
                            )
                        }
                    }
                }

                if (viewModel.isEditing) {
                    EditModeContent(viewModel)
                } else {
                    ViewModeContent(profile, viewModel, onNavigateToAuth)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// VIEW MODE
// ═══════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ViewModeContent(
    profile: com.gameteract.app.domain.model.UserProfile,
    viewModel: ProfileViewModel,
    onNavigateToAuth: () -> Unit
) {
    // Avatar
    AvatarCircle(
        gamerTag = profile.gamerTag,
        avatarUrl = profile.avatarUrl,
        size = 120.dp
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Gamer Tag
    Text(
        text = profile.gamerTag,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(4.dp))

    // Platform
    Text(
        text = "${profile.platform.emoji} ${profile.platform.displayName}",
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Bio Card
    if (profile.bio.isNotBlank()) {
        ProfileCard(title = "BIO") {
            Text(
                text = profile.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Top Games Card
    if (profile.topGames.isNotEmpty()) {
        ProfileCard(title = "TOP GAMES") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                profile.topGames.forEach { game ->
                    GameChip(gameName = game)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Playstyle Card
    ProfileCard(title = "PLAYSTYLE") {
        PlaystyleBars(playstyle = profile.playstyle)
    }

    Spacer(modifier = Modifier.height(32.dp))

    // Logout
    GlowingButton(
        text = "LOG OUT",
        onClick = {
            viewModel.logOut(onLogOutSuccess = onNavigateToAuth)
        },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(16.dp))
}

// ═══════════════════════════════════════════════════════════════════════════
// EDIT MODE
// ═══════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditModeContent(viewModel: ProfileViewModel) {
    val currentProfile = viewModel.profile ?: return

    // ── Avatar Picker ───────────────────────────────────────────────────
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> viewModel.onEditAvatarSelected(uri) }
    )

    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(MidnightSlate)
            .border(
                3.dp,
                Brush.linearGradient(listOf(ElectricViolet, NeonPurple)),
                CircleShape
            )
            .clickable {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Show the newly picked image, or the existing avatar, or the default icon
        when {
            viewModel.editAvatarUri != null -> {
                AsyncImage(
                    model = viewModel.editAvatarUri,
                    contentDescription = "New Avatar",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            currentProfile.avatarUrl != null -> {
                AsyncImage(
                    model = currentProfile.avatarUrl,
                    contentDescription = "Avatar",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            else -> {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Default Avatar",
                    modifier = Modifier.size(64.dp),
                    tint = ElectricViolet
                )
            }
        }

        // Camera overlay hint
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.PhotoCamera,
                contentDescription = "Change Photo",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Tap to change photo",
        style = MaterialTheme.typography.labelSmall,
        color = ElectricViolet
    )

    Spacer(modifier = Modifier.height(24.dp))

    // ── Gamer Tag ───────────────────────────────────────────────────────
    ProfileCard(title = "GAMER TAG") {
        OutlinedTextField(
            value = viewModel.editGamerTag,
            onValueChange = viewModel::onEditGamerTagChange,
            label = { Text("Gamer Tag") },
            placeholder = { Text("e.g. ShadowBlade_42") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = editFieldColors()
        )
        Text(
            text = "${viewModel.editGamerTag.length}/20 characters",
            style = MaterialTheme.typography.labelSmall,
            color = if (viewModel.editGamerTag.length >= 3) ElectricViolet else TextMuted,
            modifier = Modifier.padding(top = 4.dp)
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // ── Platform ────────────────────────────────────────────────────────
    ProfileCard(title = "PLATFORM") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Platform.entries.forEach { platform ->
                val isSelected = viewModel.editPlatform == platform
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.onEditPlatformSelect(platform) }
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    width = 2.dp,
                                    brush = Brush.horizontalGradient(
                                        listOf(ElectricViolet, NeonPurple)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            } else {
                                Modifier.border(
                                    width = 1.dp,
                                    color = CardBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        ),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) SurfaceElevated else MidnightSlate
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = platform.emoji,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = platform.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) ElectricViolet
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // ── Top Games ───────────────────────────────────────────────────────
    ProfileCard(title = "TOP GAMES") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = viewModel.editGameInput,
                onValueChange = viewModel::onEditGameInputChange,
                label = { Text("Game name") },
                placeholder = { Text("e.g. Valorant") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { viewModel.addEditGame() }),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = editFieldColors()
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { viewModel.addEditGame() },
                enabled = viewModel.editGameInput.isNotBlank() && viewModel.editTopGames.size < 5
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add game",
                    tint = if (viewModel.editGameInput.isNotBlank()) ElectricViolet else TextMuted
                )
            }
        }

        Text(
            text = "${viewModel.editTopGames.size}/5 games",
            style = MaterialTheme.typography.labelSmall,
            color = if (viewModel.editTopGames.isNotEmpty()) ElectricViolet else TextMuted,
            modifier = Modifier.padding(top = 4.dp)
        )

        if (viewModel.editTopGames.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                viewModel.editTopGames.forEach { game ->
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
                                start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = game,
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricViolet
                            )
                            IconButton(
                                onClick = { viewModel.removeEditGame(game) },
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

    Spacer(modifier = Modifier.height(16.dp))

    // ── Playstyle Sliders ───────────────────────────────────────────────
    ProfileCard(title = "PLAYSTYLE") {
        EditPlaystyleSlider(
            emoji = "⚔️",
            label = "Aggression",
            leftLabel = "Passive",
            rightLabel = "Aggressive",
            value = viewModel.editAggression,
            onValueChange = viewModel::onEditAggressionChange
        )

        Spacer(modifier = Modifier.height(20.dp))

        EditPlaystyleSlider(
            emoji = "🤝",
            label = "Teamwork",
            leftLabel = "Solo Wolf",
            rightLabel = "Team Player",
            value = viewModel.editTeamwork,
            onValueChange = viewModel::onEditTeamworkChange
        )

        Spacer(modifier = Modifier.height(20.dp))

        EditPlaystyleSlider(
            emoji = "🧠",
            label = "Strategy",
            leftLabel = "Casual",
            rightLabel = "Hardcore",
            value = viewModel.editStrategy,
            onValueChange = viewModel::onEditStrategyChange
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // ── Bio ─────────────────────────────────────────────────────────────
    ProfileCard(title = "BIO") {
        OutlinedTextField(
            value = viewModel.editBio,
            onValueChange = viewModel::onEditBioChange,
            label = { Text("Bio (optional)") },
            placeholder = { Text("Looking for chill teammates who don't rage quit...") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = editFieldColors()
        )
        Text(
            text = "${viewModel.editBio.length}/200 characters",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.padding(top = 4.dp)
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // ── Error Message ───────────────────────────────────────────────────
    AnimatedVisibility(
        visible = viewModel.error != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Text(
            text = viewModel.error ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = ErrorRed,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }

    // ── Action Buttons ──────────────────────────────────────────────────
    Spacer(modifier = Modifier.height(8.dp))

    GlowingButton(
        text = "SAVE CHANGES",
        onClick = { viewModel.saveProfile() },
        isLoading = viewModel.isSaving,
        enabled = !viewModel.isSaving,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(12.dp))

    TextButton(
        onClick = { viewModel.cancelEditing() },
        modifier = Modifier.fillMaxWidth(),
        enabled = !viewModel.isSaving
    ) {
        Text(
            text = "Cancel",
            color = TextMuted,
            style = MaterialTheme.typography.bodyLarge
        )
    }

    Spacer(modifier = Modifier.height(16.dp))
}

// ═══════════════════════════════════════════════════════════════════════════
// HELPERS
// ═══════════════════════════════════════════════════════════════════════════

@Composable
private fun EditPlaystyleSlider(
    emoji: String,
    label: String,
    leftLabel: String,
    rightLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = emoji, style = MaterialTheme.typography.titleMedium)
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

        Spacer(modifier = Modifier.height(4.dp))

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
            Text(text = leftLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(text = rightLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}

@Composable
private fun editFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricViolet,
    unfocusedBorderColor = CardBorder,
    focusedLabelColor = ElectricViolet,
    unfocusedLabelColor = TextMuted,
    cursorColor = ElectricViolet,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            TypingText(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}
