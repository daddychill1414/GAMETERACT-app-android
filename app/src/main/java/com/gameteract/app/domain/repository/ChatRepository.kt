package com.gameteract.app.domain.repository

import com.gameteract.app.domain.model.Message
import kotlinx.coroutines.flow.Flow

/**
 * Real-time chat operations contract.
 */
interface ChatRepository {
    /**
     * Observes messages in a match conversation in real-time.
     * Messages are ordered by timestamp ascending.
     */
    fun observeMessages(matchId: String): Flow<List<Message>>

    /**
     * Sends a message in a match conversation.
     * Also updates the match's lastMessage field.
     */
    suspend fun sendMessage(
        matchId: String,
        senderId: String,
        text: String
    ): Result<Unit>
}
