package com.gameteract.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Represents a swipe direction.
 * Stored as a string ("LEFT"/"RIGHT") in the Supabase `swipes` table.
 */
@Serializable
enum class SwipeAction {
    LEFT,
    RIGHT
}
