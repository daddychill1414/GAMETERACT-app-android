package com.gameteract.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Playstyle profile captured during onboarding.
 * All values are normalized floats in the range [0f, 1f].
 *
 * Note: In the Supabase schema, these fields are stored as top-level
 * columns in the `users` table (not as a nested object).
 * This class is retained for UI layer convenience.
 */
@Serializable
data class PlaystyleProfile(
    val aggression: Float = 0.5f,  // 0 = Passive, 1 = Aggressive
    val teamwork: Float = 0.5f,    // 0 = Solo Wolf, 1 = Team Player
    val strategy: Float = 0.5f     // 0 = Casual, 1 = Hardcore
) {
    init {
        require(aggression in 0f..1f) { "Aggression must be between 0 and 1" }
        require(teamwork in 0f..1f) { "Teamwork must be between 0 and 1" }
        require(strategy in 0f..1f) { "Strategy must be between 0 and 1" }
    }

    /**
     * Converts to a flat map (for mock compatibility).
     */
    fun toMap(): Map<String, Any> = mapOf(
        "aggression" to aggression,
        "teamwork" to teamwork,
        "strategy" to strategy
    )

    companion object {
        fun fromMap(map: Map<String, Any>): PlaystyleProfile = PlaystyleProfile(
            aggression = (map["aggression"] as? Number)?.toFloat() ?: 0.5f,
            teamwork = (map["teamwork"] as? Number)?.toFloat() ?: 0.5f,
            strategy = (map["strategy"] as? Number)?.toFloat() ?: 0.5f
        )
    }
}
