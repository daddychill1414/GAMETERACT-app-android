package com.gameteract.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A single chat message within a match conversation.
 * Stored in the Supabase `messages` table with a `match_id` FK.
 */
@Serializable
data class Message(
    val id: String = "",
    @SerialName("match_id")
    val matchId: String = "",
    @SerialName("sender_id")
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "match_id" to matchId,
        "sender_id" to senderId,
        "text" to text,
        "timestamp" to timestamp
    )

    companion object {
        fun fromMap(map: Map<String, Any?>): Message = Message(
            id = map["id"] as? String ?: "",
            matchId = (map["match_id"] as? String) ?: (map["matchId"] as? String) ?: "",
            senderId = (map["sender_id"] as? String) ?: (map["senderId"] as? String) ?: "",
            text = map["text"] as? String ?: "",
            timestamp = (map["timestamp"] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }
}
