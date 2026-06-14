package com.gameteract.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Core user profile data stored in Supabase.
 * Represents a gamer's identity, preferences, and playstyle.
 *
 * The playstyle fields (aggression, teamwork, strategy) are stored as
 * top-level columns in the Postgres `users` table (not nested).
 * A computed [playstyle] property is provided for UI convenience.
 */
@Serializable
data class UserProfile(
    val uid: String = "",
    @SerialName("gamer_tag")
    val gamerTag: String = "",
    val platform: Platform = Platform.PC,
    @SerialName("top_games")
    val topGames: List<String> = emptyList(),
    val aggression: Float = 0.5f,
    val teamwork: Float = 0.5f,
    val strategy: Float = 0.5f,
    val bio: String = "",
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("created_at")
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Computed playstyle property for UI backward compatibility.
     * Not serialized — the individual fields (aggression, teamwork, strategy)
     * are stored as top-level columns.
     */
    val playstyle: PlaystyleProfile
        get() = PlaystyleProfile(aggression, teamwork, strategy)

    /**
     * Converts to a map (retained for mock repository compatibility).
     */
    fun toMap(): Map<String, Any?> = mapOf(
        "uid" to uid,
        "gamer_tag" to gamerTag,
        "platform" to platform.name,
        "top_games" to topGames,
        "aggression" to aggression,
        "teamwork" to teamwork,
        "strategy" to strategy,
        "bio" to bio,
        "avatar_url" to avatarUrl,
        "created_at" to createdAt
    )

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromMap(map: Map<String, Any?>): UserProfile = UserProfile(
            uid = map["uid"] as? String ?: "",
            gamerTag = (map["gamer_tag"] as? String) ?: (map["gamerTag"] as? String) ?: "",
            platform = try {
                Platform.valueOf((map["platform"] as? String) ?: "PC")
            } catch (_: Exception) {
                Platform.PC
            },
            topGames = ((map["top_games"] as? List<*>) ?: (map["topGames"] as? List<*>))
                ?.filterIsInstance<String>() ?: emptyList(),
            aggression = (map["aggression"] as? Number)?.toFloat() ?: 0.5f,
            teamwork = (map["teamwork"] as? Number)?.toFloat() ?: 0.5f,
            strategy = (map["strategy"] as? Number)?.toFloat() ?: 0.5f,
            bio = map["bio"] as? String ?: "",
            avatarUrl = (map["avatar_url"] as? String) ?: (map["avatarUrl"] as? String),
            createdAt = (map["created_at"] as? Number)?.toLong()
                ?: (map["createdAt"] as? Number)?.toLong()
                ?: System.currentTimeMillis()
        )
    }
}
