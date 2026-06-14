package com.gameteract.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a mutual match between two gamers.
 * Stored in the Supabase `matches` table.
 */
@Serializable
data class Match(
    @SerialName("match_id")
    val matchId: String = "",
    @SerialName("user_ids")
    val users: List<String> = emptyList(),
    @SerialName("matched_at")
    val matchedAt: Long = System.currentTimeMillis(),
    @SerialName("last_message")
    val lastMessage: String? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "match_id" to matchId,
        "user_ids" to users,
        "matched_at" to matchedAt,
        "last_message" to lastMessage
    )

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromMap(map: Map<String, Any?>): Match = Match(
            matchId = (map["match_id"] as? String) ?: (map["matchId"] as? String) ?: "",
            users = ((map["user_ids"] as? List<*>) ?: (map["users"] as? List<*>))
                ?.filterIsInstance<String>() ?: emptyList(),
            matchedAt = (map["matched_at"] as? Number)?.toLong()
                ?: (map["matchedAt"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            lastMessage = (map["last_message"] as? String) ?: (map["lastMessage"] as? String)
        )
    }
}
