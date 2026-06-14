package com.gameteract.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Supported gaming platforms.
 * Serialized by enum name (e.g., "PC", "PLAYSTATION") for Supabase storage.
 */
@Serializable
enum class Platform(val displayName: String, val emoji: String) {
    PC("PC", "🖥️"),
    PLAYSTATION("PlayStation", "🎮"),
    XBOX("Xbox", "🟢"),
    NINTENDO("Nintendo", "🔴"),
    MOBILE("Mobile", "📱")
}
