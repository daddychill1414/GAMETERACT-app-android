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
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * ViewModel for the Chat screen.
 * Observes messages for a specific match in real-time.
 */
class ChatViewModel(
    private val matchId: String,
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val chatRepository: ChatRepository = AppContainer.chatRepository,
    private val matchRepository: MatchRepository = AppContainer.matchRepository,
    private val profileRepository: ProfileRepository = AppContainer.profileRepository
) : ViewModel() {

    val currentUserId: String? = authRepository.currentUserId

    var messages by mutableStateOf<List<Message>>(emptyList())
        private set
    var messageText by mutableStateOf("")
        private set
    var otherUserProfile by mutableStateOf<UserProfile?>(null)
        private set

    init {
        loadOtherProfile()
        observeMessages()
    }

    private fun loadOtherProfile() {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            matchRepository.observeMatches(uid).collect { matches ->
                val match = matches.find { it.matchId == matchId }
                val otherId = match?.users?.find { it != uid }
                if (otherId != null && otherUserProfile?.uid != otherId) {
                    profileRepository.getProfile(otherId).onSuccess { profile ->
                        otherUserProfile = profile
                    }
                }
            }
        }
    }

    private fun observeMessages() {
        viewModelScope.launch {
            chatRepository.observeMessages(matchId)
                .catch { /* handle error */ }
                .collect { newMessages ->
                    messages = newMessages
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

        val optimisticMessage = Message(
            id = java.util.UUID.randomUUID().toString(),
            matchId = matchId,
            senderId = uid,
            text = text,
            timestamp = System.currentTimeMillis()
        )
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
