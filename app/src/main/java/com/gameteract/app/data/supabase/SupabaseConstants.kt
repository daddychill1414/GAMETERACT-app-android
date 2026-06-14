package com.gameteract.app.data.supabase

/**
 * Supabase table and bucket name constants.
 * Single source of truth for all database paths — replaces FirebaseConstants.
 */
object SupabaseConstants {
    // Tables
    const val TABLE_USERS = "users"
    const val TABLE_SWIPES = "swipes"
    const val TABLE_MATCHES = "matches"
    const val TABLE_MESSAGES = "messages"

    // Storage buckets
    const val BUCKET_AVATARS = "Avatars"

    /**
     * Generates a deterministic swipe row ID.
     * Format: "{swiperId}_{swipedId}"
     */
    fun swipeId(swiperId: String, swipedId: String): String = "${swiperId}_${swipedId}"

    /**
     * Generates the reverse swipe ID for mutual match checking.
     */
    fun reverseSwipeId(swiperId: String, swipedId: String): String = "${swipedId}_${swiperId}"
}
