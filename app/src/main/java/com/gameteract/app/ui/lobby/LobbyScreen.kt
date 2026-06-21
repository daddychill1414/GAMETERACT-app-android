package com.gameteract.app.ui.lobby

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gameteract.app.ui.components.AvatarCircle
import com.gameteract.app.ui.components.FloatingParticlesBackground
import com.gameteract.app.ui.components.PulsatingLoadingIndicator
// Removed TypingText
import com.gameteract.app.ui.theme.CardBorder
import com.gameteract.app.ui.theme.DeepVoid
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.MidnightSlate
import com.gameteract.app.ui.theme.NeonPurple
import com.gameteract.app.ui.theme.OnlineIndicator
import com.gameteract.app.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The Lobby — displays a list of all mutual matches.
 * Tapping a match opens the chat interface.
 */
@Composable
fun LobbyScreen(
    onNavigateToChat: (String) -> Unit,
    viewModel: LobbyViewModel = viewModel()
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepVoid)
    ) {
        FloatingParticlesBackground()
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Text(
                text = "THE LOBBY",
                style = MaterialTheme.typography.headlineLarge.copy(
                    brush = Brush.horizontalGradient(
                        colors = listOf(ElectricViolet, NeonPurple)
                    )
                ),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 24.dp)
            )

            Text(
                text = "Your squad awaits",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Matches List
            when {
                viewModel.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        PulsatingLoadingIndicator(text = "Loading matches...")
                    }
                }
                viewModel.matches.isEmpty() -> {
                    EmptyLobbyView()
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp), // padding for bottom nav
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(viewModel.matches, key = { it.match.matchId }) { matchItem ->
                            MatchRow(
                                item = matchItem,
                                onClick = { onNavigateToChat(matchItem.match.matchId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchRow(
    item: MatchItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        color = MidnightSlate,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar with online indicator
            Box {
                AvatarCircle(
                    gamerTag = item.otherProfile.gamerTag,
                    avatarUrl = item.otherProfile.avatarUrl,
                    size = 56.dp
                )
                
                // Mock online indicator
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(OnlineIndicator)
                        .border(2.dp, MidnightSlate, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Name and Last Message
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.otherProfile.gamerTag,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Timestamp (simplified)
                    val timeString = remember(item.match.matchedAt) {
                        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(item.match.matchedAt))
                    }
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val icon = when (item.otherProfile.platform) {
                        com.gameteract.app.domain.model.Platform.PC -> Icons.Default.Person
                        com.gameteract.app.domain.model.Platform.MOBILE -> Icons.Default.Phone
                        else -> Icons.Default.PlayArrow
                    }
                    androidx.compose.material3.Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.match.lastMessage ?: "New match! Say hi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (item.match.lastMessage == null) ElectricViolet else TextMuted,
                        fontWeight = if (item.match.lastMessage == null) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLobbyView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.material3.Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = ElectricViolet,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No matches yet",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Get swiping in the Stack to find your squad!",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
    }
}
