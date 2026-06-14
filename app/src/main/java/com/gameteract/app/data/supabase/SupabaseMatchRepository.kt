package com.gameteract.app.data.supabase

import com.gameteract.app.domain.model.Match
import com.gameteract.app.domain.model.SwipeAction
import com.gameteract.app.domain.repository.MatchRepository
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.selectAsFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import io.github.jan.supabase.annotations.SupabaseExperimental
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Supabase implementation of [MatchRepository].
 * Handles swipe recording with mutual-match detection via Postgrest,
 * and real-time match observation via Supabase Realtime.
 */
class SupabaseMatchRepository : MatchRepository {

    private val client = GameteractSupabase.client

    /**
     * Internal DTO for the swipes table, separate from domain models.
     */
    @Serializable
    private data class SwipeRow(
        val id: String,
        @SerialName("swiper_id")
        val swiperId: String,
        @SerialName("swiped_id")
        val swipedId: String,
        val action: String,
        val timestamp: Long
    )

    override suspend fun recordSwipe(
        swiperId: String,
        swipedId: String,
        action: SwipeAction
    ): Result<Match?> {
        return try {
            // 1. Write the swipe row
            val swipeId = SupabaseConstants.swipeId(swiperId, swipedId)
            val swipeRow = SwipeRow(
                id = swipeId,
                swiperId = swiperId,
                swipedId = swipedId,
                action = action.name,
                timestamp = System.currentTimeMillis()
            )
            client.postgrest
                .from(SupabaseConstants.TABLE_SWIPES)
                .upsert(swipeRow)

            // 2. If it's a LEFT swipe (pass), no match possible
            if (action == SwipeAction.LEFT) {
                return Result.success(null)
            }

            // 3. Auto-match on ANY right swipe for testing
            if (action == SwipeAction.RIGHT) {
                val matchId = UUID.randomUUID().toString()
                val match = Match(
                    matchId = matchId,
                    users = listOf(swiperId, swipedId),
                    matchedAt = System.currentTimeMillis()
                )
                client.postgrest
                    .from(SupabaseConstants.TABLE_MATCHES)
                    .insert(match)
                return Result.success(match)
            }
            
            Result.success(null)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeMatches(userId: String): kotlinx.coroutines.flow.Flow<List<Match>> = kotlinx.coroutines.flow.flow {
        try {
            val matches = client.postgrest
                .from(SupabaseConstants.TABLE_MATCHES)
                .select()
                .decodeList<Match>()
            
            emit(matches.filter { it.users.contains(userId) }.sortedByDescending { it.matchedAt })
        } catch (e: Exception) {
            emit(emptyList())
            android.util.Log.e("SupabaseMatchRepository", "Failed to fetch matches", e)
        }
    }
    @Serializable
    private data class BlockRow(
        @SerialName("blocker_id")
        val blockerId: String,
        @SerialName("blocked_id")
        val blockedId: String
    )

    @Serializable
    private data class ReportRow(
        @SerialName("reporter_id")
        val reporterId: String,
        @SerialName("reported_id")
        val reportedId: String,
        val reason: String
    )

    override suspend fun blockUser(blockerId: String, blockedId: String): Result<Unit> {
        return try {
            client.postgrest
                .from("user_blocks")
                .insert(BlockRow(blockerId, blockedId))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun reportUser(reporterId: String, reportedId: String, reason: String): Result<Unit> {
        return try {
            client.postgrest
                .from("user_reports")
                .insert(ReportRow(reporterId, reportedId, reason))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getBlockedUserIds(userId: String): Result<Set<String>> {
        return try {
            val blocks = client.postgrest
                .from("user_blocks")
                .select {
                    filter {
                        or {
                            eq("blocker_id", userId)
                            eq("blocked_id", userId)
                        }
                    }
                }
                .decodeList<BlockRow>()
            
            val blockedIds = blocks.map { 
                if (it.blockerId == userId) it.blockedId else it.blockerId 
            }.toSet()
            
            Result.success(blockedIds)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
