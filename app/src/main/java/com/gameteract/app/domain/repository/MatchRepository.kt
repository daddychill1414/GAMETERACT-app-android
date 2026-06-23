package com.gameteract.app.domain.repository

import com.gameteract.app.domain.model.Match
import com.gameteract.app.domain.model.SwipeAction
import kotlinx.coroutines.flow.Flow

/**
 * Match and swipe operations contract.
 */
interface MatchRepository {
    /**
     * Records a swipe action. If the swipe results in a mutual match,
     * returns the newly created Match. Otherwise returns null.
     */
    suspend fun recordSwipe(
        swiperId: String,
        swipedId: String,
        action: SwipeAction
    ): Result<Match?>

    /**
     * Observes all matches for a given user in real-time.
     */
    fun observeMatches(userId: String): Flow<List<Match>>

    /**
     * Blocks a user, preventing them from appearing in matches or the stack.
     */
    suspend fun blockUser(blockerId: String, blockedId: String): Result<Unit>

    /**
     * Reports a user for violating community guidelines.
     */
    suspend fun reportUser(reporterId: String, reportedId: String, reason: String): Result<Unit>

    /**
     * Gets a list of IDs for users that the given user has blocked or who have blocked the given user.
     */
    suspend fun getBlockedUserIds(userId: String): Result<Set<String>>

    /**
     * Returns user IDs that the current user swiped (left or right) within the given time window.
     * Used for the 24-hour swipe cooldown — profiles swiped within the window are hidden from the stack.
     *
     * @param userId The current user's ID.
     * @param withinMs Time window in milliseconds (e.g., 24 * 60 * 60 * 1000L for 24 hours).
     */
    suspend fun getRecentlySwipedIds(userId: String, withinMs: Long): Result<Set<String>>

    /**
     * Returns user IDs that the current user is already matched with.
     * Matched users should never reappear in the swipe stack.
     */
    suspend fun getMatchedUserIds(userId: String): Result<Set<String>>

    /**
     * One-shot fetch of all matches for a user (no realtime subscription).
     */
    suspend fun getMatchesOnce(userId: String): List<Match>
}
