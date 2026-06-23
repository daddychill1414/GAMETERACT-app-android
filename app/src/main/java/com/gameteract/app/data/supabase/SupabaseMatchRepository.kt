package com.gameteract.app.data.supabase

import com.gameteract.app.domain.model.Match
import com.gameteract.app.domain.model.SwipeAction
import com.gameteract.app.domain.repository.MatchRepository
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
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

            // 3. Check for mutual match — query for the reverse swipe using JsonObject to avoid strict deserialization crashes
            val reverseSwipeId = SupabaseConstants.reverseSwipeId(swiperId, swipedId)
            val reverseSwipesRaw = client.postgrest
                .from(SupabaseConstants.TABLE_SWIPES)
                .select {
                    filter {
                        eq("id", reverseSwipeId)
                    }
                }
                .decodeList<kotlinx.serialization.json.JsonObject>()

            val reverseSwipeAction = reverseSwipesRaw.firstOrNull()?.get("action")?.jsonPrimitive?.content

            // Only create a match if the other user also swiped RIGHT
            if (reverseSwipeAction != null && reverseSwipeAction.equals(SwipeAction.RIGHT.name, ignoreCase = true)) {
                
                // Fetch existing matches for this user to check for duplicates
                // Using a safe, basic fetch and client-side filter to avoid Postgrest 'contains' syntax errors
                val existingMatchesRaw = client.postgrest
                    .from(SupabaseConstants.TABLE_MATCHES)
                    .select()
                    .decodeList<Match>()
                    
                val alreadyMatched = existingMatchesRaw.any { match ->
                    match.users.containsAll(listOf(swiperId, swipedId))
                }

                if (!alreadyMatched) {
                    // Create the match
                    val matchId = UUID.randomUUID().toString()
                    val match = Match(
                        matchId = matchId,
                        users = listOf(swiperId, swipedId),
                        matchedAt = System.currentTimeMillis()
                    )
                    client.postgrest
                        .from(SupabaseConstants.TABLE_MATCHES)
                        .insert(match)
                        
                    android.util.Log.d("SupabaseMatchRepository", "Mutual match successfully created! $matchId")
                    return Result.success(match)
                } else {
                    android.util.Log.d("SupabaseMatchRepository", "Mutual match already exists, skipping creation.")
                }
            } else {
                android.util.Log.d("SupabaseMatchRepository", "No reverse right-swipe found. reverseSwipeAction=$reverseSwipeAction")
            }
            
            Result.success(null)
        } catch (e: Exception) {
            android.util.Log.e("SupabaseMatchRepository", "CRITICAL ERROR in recordSwipe", e)
            Result.failure(e)
        }
    }

    /**
     * Observes matches in real-time using a callbackFlow.
     * Does an initial fetch then subscribes to Realtime INSERT events on the matches table.
     */
    @OptIn(SupabaseExperimental::class)
    override fun observeMatches(userId: String): Flow<List<Match>> = callbackFlow {
        val matches = mutableListOf<Match>()
        val knownMatchIds = mutableSetOf<String>()

        // 1. Initial fetch
        try {
            val initial = client.postgrest
                .from(SupabaseConstants.TABLE_MATCHES)
                .select()
                .decodeList<Match>()
                .filter { it.users.contains(userId) }
                .sortedByDescending { it.matchedAt }

            matches.addAll(initial)
            knownMatchIds.addAll(initial.map { it.matchId })
            trySend(matches.toList())
        } catch (e: Exception) {
            trySend(emptyList())
            android.util.Log.e("SupabaseMatchRepository", "Failed to fetch matches", e)
        }

        // 2. Subscribe to Realtime INSERT events for new matches
        val channelId = "matches-$userId-${java.util.UUID.randomUUID()}"
        val channel = client.channel(channelId)
        val insertFlow = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
            table = SupabaseConstants.TABLE_MATCHES
        }

        val job = launch {
            insertFlow.collect { change ->
                try {
                    val record = change.record
                    // Decode the user_ids from the record
                    val userIdsRaw = record["user_ids"]
                    val userIds = try {
                        userIdsRaw!!.jsonArray.map { it.jsonPrimitive.content }
                    } catch (e: Exception) {
                        // Fallback: try parsing as a string list
                        emptyList<String>()
                    }

                    // Only process if this match involves the current user
                    if (userIds.contains(userId)) {
                        val newMatch = Match(
                            matchId = record["match_id"]?.jsonPrimitive?.content ?: "",
                            users = userIds,
                            matchedAt = record["matched_at"]?.let {
                                try {
                                    it.toString().trim('"').toLong()
                                } catch (e: Exception) {
                                    System.currentTimeMillis()
                                }
                            } ?: System.currentTimeMillis(),
                            lastMessage = record["last_message"]?.jsonPrimitive?.content
                        )

                        if (newMatch.matchId !in knownMatchIds) {
                            knownMatchIds.add(newMatch.matchId)
                            matches.add(0, newMatch) // Add at front (newest first)
                            trySend(matches.toList())
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SupabaseMatchRepository", "Failed to decode realtime match", e)
                }
            }
        }

        // Also subscribe to UPDATE events (for last_message changes)
        val updateFlow = channel.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
            table = SupabaseConstants.TABLE_MATCHES
        }

        val updateJob = launch {
            updateFlow.collect { change ->
                try {
                    val record = change.record
                    val matchId = record["match_id"]?.jsonPrimitive?.content ?: return@collect

                    val lastMessage = record["last_message"]?.jsonPrimitive?.content

                    // Update the cached match
                    val index = matches.indexOfFirst { it.matchId == matchId }
                    if (index >= 0) {
                        matches[index] = matches[index].copy(lastMessage = lastMessage)
                        trySend(matches.toList())
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SupabaseMatchRepository", "Failed to process match update", e)
                }
            }
        }

        try {
            channel.subscribe(blockUntilSubscribed = true)
            android.util.Log.d("SupabaseMatchRepository", "Realtime channel subscribed for user: $userId")
        } catch (e: Exception) {
            android.util.Log.e("SupabaseMatchRepository", "Failed to subscribe to realtime channel", e)
        }

        awaitClose {
            job.cancel()
            updateJob.cancel()
            launch {
                try {
                    channel.unsubscribe()
                } catch (e: Exception) {
                    android.util.Log.e("SupabaseMatchRepository", "Failed to unsubscribe", e)
                }
            }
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

    /**
     * Returns user IDs that the current user swiped within the given time window.
     * Used to hide recently-swiped profiles from the stack (24-hour cooldown).
     */
    override suspend fun getRecentlySwipedIds(userId: String, withinMs: Long): Result<Set<String>> {
        return try {
            val cutoffTimestamp = System.currentTimeMillis() - withinMs
            val swipes = client.postgrest
                .from(SupabaseConstants.TABLE_SWIPES)
                .select {
                    filter {
                        eq("swiper_id", userId)
                        gt("timestamp", cutoffTimestamp)
                    }
                }
                .decodeList<SwipeRow>()

            val swipedIds = swipes.map { it.swipedId }.toSet()
            Result.success(swipedIds)
        } catch (e: Exception) {
            android.util.Log.e("SupabaseMatchRepository", "Failed to fetch recently swiped IDs", e)
            Result.failure(e)
        }
    }

    /**
     * Returns user IDs that the current user is already matched with.
     * These users should never reappear in the stack.
     */
    override suspend fun getMatchedUserIds(userId: String): Result<Set<String>> {
        return try {
            val matches = client.postgrest
                .from(SupabaseConstants.TABLE_MATCHES)
                .select()
                .decodeList<Match>()
                .filter { it.users.contains(userId) }

            val matchedIds = matches.flatMap { it.users }.filter { it != userId }.toSet()
            Result.success(matchedIds)
        } catch (e: Exception) {
            android.util.Log.e("SupabaseMatchRepository", "Failed to fetch matched user IDs", e)
            Result.failure(e)
        }
    }

    override suspend fun getMatchesOnce(userId: String): List<Match> {
        return try {
            client.postgrest
                .from(SupabaseConstants.TABLE_MATCHES)
                .select()
                .decodeList<Match>()
                .filter { it.users.contains(userId) }
        } catch (e: Exception) {
            android.util.Log.e("SupabaseMatchRepository", "Failed to fetch matches once", e)
            emptyList()
        }
    }
}
