package com.gameteract.app.ui.lobby

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gameteract.app.di.AppContainer
import com.gameteract.app.domain.model.Message
import com.gameteract.app.domain.model.UserProfile
import com.gameteract.app.domain.repository.AuthRepository
import com.gameteract.app.domain.repository.ChatRepository
import com.gameteract.app.domain.repository.MatchRepository
import com.gameteract.app.domain.repository.ProfileRepository
import com.gameteract.app.domain.repository.UnreadMessageRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * ViewModel for the Chat screen.
 * Observes messages for a specific match in real-time.
 * Marks the match as read when the user enters the chat.
 */
class ChatViewModel(
    private val matchId: String,
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val chatRepository: ChatRepository = AppContainer.chatRepository,
    private val matchRepository: MatchRepository = AppContainer.matchRepository,
    private val profileRepository: ProfileRepository = AppContainer.profileRepository,
    private val unreadMessageRepository: UnreadMessageRepository = AppContainer.unreadMessageRepository
) : ViewModel() {

    val currentUserId: String? = authRepository.currentUserId

    var messages by mutableStateOf<List<Message>>(emptyList())
        private set
    var messageText by mutableStateOf("")
        private set
    var otherUserProfile by mutableStateOf<UserProfile?>(null)
        private set

    // Set of optimistic message IDs pending server confirmation
    private val optimisticIds = mutableSetOf<String>()

    init {
        loadOtherProfile()
        observeMessages()
        markAsRead()
    }

    /**
     * Marks this match conversation as read, clearing the unread badge.
     */
    private fun markAsRead() {
        viewModelScope.launch {
            unreadMessageRepository.markMatchAsRead(matchId)
        }
    }

    private fun loadOtherProfile() {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            try {
                // Simple one-shot: collect the first emission from observeMatches and cancel
                val matches = matchRepository.getMatchesOnce(uid)
                val match = matches.find { it.matchId == matchId }
                val otherId = match?.users?.find { it != uid }
                if (otherId != null) {
                    profileRepository.getProfile(otherId).onSuccess { profile ->
                        otherUserProfile = profile
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ChatViewModel", "Failed to load other profile", e)
            }
        }
    }

    private fun observeMessages() {
        viewModelScope.launch {
            chatRepository.observeMessages(matchId)
                .catch { /* handle error */ }
                .collect { serverMessages ->
                    // Merge server messages with any pending optimistic messages
                    val serverIds = serverMessages.map { it.id }.toSet()

                    // Remove optimistic messages that now have a server counterpart
                    // Match by text + senderId since optimistic and server IDs differ
                    val confirmedOptimistic = mutableSetOf<String>()
                    for (optId in optimisticIds) {
                        val optMsg = messages.find { it.id == optId } ?: continue
                        val hasServerVersion = serverMessages.any { serverMsg ->
                            serverMsg.senderId == optMsg.senderId &&
                            serverMsg.text == optMsg.text &&
                            serverMsg.matchId == optMsg.matchId
                        }
                        if (hasServerVersion) {
                            confirmedOptimistic.add(optId)
                        }
                    }
                    optimisticIds.removeAll(confirmedOptimistic)

                    // Combine: server messages + remaining unconfirmed optimistic messages
                    val remainingOptimistic = messages.filter { it.id in optimisticIds }
                    messages = (serverMessages + remainingOptimistic)
                        .distinctBy { it.id }
                        .sortedBy { it.timestamp }

                    // Mark as read whenever new messages arrive
                    markAsRead()
                }
        }
    }

    fun onMessageTextChanged(text: String) {
        messageText = text
    }

    fun sendMessage() {
        val uid = currentUserId ?: return
        val text = messageText.trim()
        
        if (text.isEmpty()) return

        // Optimistically clear the input
        messageText = ""

        val optimisticId = java.util.UUID.randomUUID().toString()
        val optimisticMessage = Message(
            id = optimisticId,
            matchId = matchId,
            senderId = uid,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        // Track this as an optimistic message
        optimisticIds.add(optimisticId)
        // Add to local state immediately
        messages = messages + optimisticMessage

        viewModelScope.launch {
            chatRepository.sendMessage(matchId, uid, text)
        }
    }

    fun blockUser(onSuccess: () -> Unit) {
        val uid = currentUserId ?: return
        val otherId = otherUserProfile?.uid ?: return
        viewModelScope.launch {
            matchRepository.blockUser(uid, otherId).onSuccess {
                onSuccess()
            }
        }
    }

    fun reportUser(reason: String, onSuccess: () -> Unit) {
        val uid = currentUserId ?: return
        val otherId = otherUserProfile?.uid ?: return
        viewModelScope.launch {
            matchRepository.reportUser(uid, otherId, reason).onSuccess {
                onSuccess()
            }
        }
    }

    // Factory to pass matchId
    class Factory(private val matchId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ChatViewModel(matchId) as T
        }
    }
}
