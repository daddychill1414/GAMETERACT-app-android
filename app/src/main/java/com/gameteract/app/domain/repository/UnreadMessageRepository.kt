package com.gameteract.app.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Tracks unread message counts across all match conversations.
 * Used to display a red badge on the Lobby navigation icon.
 */
interface UnreadMessageRepository {
    /**
     * Observes the total number of unread messages across all matches for a given user.
     * Emits a new value whenever a new message arrives or a match is marked as read.
     *
     * @param userId The current user's ID.
     * @return A Flow emitting the total unread count.
     */
    fun observeUnreadCount(userId: String): Flow<Int>

    /**
     * Marks a specific match conversation as read.
     * All messages up to the current time are considered "read" —
     * future messages will increment the unread count again.
     *
     * @param matchId The match conversation to mark as read.
     */
    suspend fun markMatchAsRead(matchId: String)
}
