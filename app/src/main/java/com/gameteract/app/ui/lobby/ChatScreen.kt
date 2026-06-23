package com.gameteract.app.ui.lobby

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gameteract.app.domain.model.Message
import com.gameteract.app.ui.components.AvatarCircle
import com.gameteract.app.ui.theme.CardBorder
import com.gameteract.app.ui.theme.DeepVoid
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.MidnightSlate
import com.gameteract.app.ui.theme.OnlineIndicator
import com.gameteract.app.ui.theme.SurfaceElevated
import com.gameteract.app.ui.theme.TextMuted
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.Info

/**
 * Real-time chat screen between two matched users.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    matchId: String,
    onNavigateBack: () -> Unit,
    viewModel: ChatViewModel = viewModel(factory = ChatViewModel.Factory(matchId))
) {
    val listState = rememberLazyListState()

    // Auto-scroll to bottom on new message
    LaunchedEffect(viewModel.messages.size) {
        if (viewModel.messages.isNotEmpty()) {
            listState.animateScrollToItem(viewModel.messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    viewModel.otherUserProfile?.let { profile ->
                        Box {
                            AvatarCircle(gamerTag = profile.gamerTag, avatarUrl = profile.avatarUrl, size = 40.dp)
                            // Small online indicator overlapping the avatar
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(OnlineIndicator)
                                    .border(2.dp, MidnightSlate, CircleShape)
                                    .align(Alignment.BottomEnd)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = profile.gamerTag,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Online",
                                    fontSize = 12.sp,
                                    color = OnlineIndicator,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } ?: Text("Chat", fontWeight = FontWeight.Bold)
                }
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                var showMenu by remember { mutableStateOf(false) }
                var showBlockDialog by remember { mutableStateOf(false) }
                var showReportDialog by remember { mutableStateOf(false) }

                IconButton(onClick = { showMenu = true }) {
                    Icon(androidx.compose.material.icons.Icons.Default.Info, contentDescription = "Options")
                }
                
                androidx.compose.material3.DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(SurfaceElevated)
                ) {
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text("Block User", color = Color.White) },
                        onClick = {
                            showMenu = false
                            showBlockDialog = true
                        }
                    )
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text("Report User", color = Color.Red) },
                        onClick = {
                            showMenu = false
                            showReportDialog = true
                        }
                    )
                }

                if (showBlockDialog) {
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { showBlockDialog = false },
                        title = { Text("Block User") },
                        text = { Text("Are you sure you want to block this user? They will disappear from your matches.") },
                        confirmButton = {
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    showBlockDialog = false
                                    viewModel.blockUser(onSuccess = onNavigateBack)
                                }
                            ) { Text("Block", color = Color.Red) }
                        },
                        dismissButton = {
                            androidx.compose.material3.TextButton(onClick = { showBlockDialog = false }) { Text("Cancel") }
                        },
                        containerColor = SurfaceElevated,
                        titleContentColor = Color.White,
                        textContentColor = Color.LightGray
                    )
                }

                if (showReportDialog) {
                    var reportReason by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { showReportDialog = false },
                        title = { Text("Report User") },
                        text = {
                            Column {
                                Text("Why are you reporting this user?", color = Color.LightGray)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = reportReason,
                                    onValueChange = { reportReason = it },
                                    placeholder = { Text("Reason...") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ElectricViolet,
                                        unfocusedBorderColor = CardBorder,
                                        focusedTextColor = Color.White
                                    )
                                )
                            }
                        },
                        confirmButton = {
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    showReportDialog = false
                                    viewModel.reportUser(reportReason, onSuccess = onNavigateBack)
                                },
                                enabled = reportReason.isNotBlank()
                            ) { Text("Report", color = Color.Red) }
                        },
                        dismissButton = {
                            androidx.compose.material3.TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
                        },
                        containerColor = SurfaceElevated,
                        titleContentColor = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MidnightSlate,
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White,
                actionIconContentColor = ElectricViolet
            )
        )

        // Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.messages, key = { it.id }) { message ->
                val isMine = message.senderId == viewModel.currentUserId
                MessageBubble(
                    message = message, 
                    isMine = isMine,
                    avatarUrl = if (!isMine) viewModel.otherUserProfile?.avatarUrl else null,
                    gamerTag = if (!isMine) viewModel.otherUserProfile?.gamerTag else null
                )
            }
        }

        // Input Area
        Surface(
            color = MidnightSlate,
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = viewModel.messageText,
                    onValueChange = viewModel::onMessageTextChanged,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Say something...") },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = SurfaceElevated,
                        unfocusedContainerColor = SurfaceElevated,
                        cursorColor = ElectricViolet,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    )
                )

                Spacer(modifier = Modifier.width(12.dp))

                IconButton(
                    onClick = viewModel::sendMessage,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = if (viewModel.messageText.isNotBlank()) ElectricViolet else SurfaceElevated,
                            shape = CircleShape
                        ),
                    enabled = viewModel.messageText.isNotBlank()
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (viewModel.messageText.isNotBlank()) Color.White else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: Message, isMine: Boolean, avatarUrl: String?, gamerTag: String?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMine) {
            AvatarCircle(
                gamerTag = gamerTag ?: "?",
                avatarUrl = avatarUrl,
                size = 32.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            color = if (isMine) ElectricViolet else SurfaceElevated,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMine) 16.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 16.dp
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
