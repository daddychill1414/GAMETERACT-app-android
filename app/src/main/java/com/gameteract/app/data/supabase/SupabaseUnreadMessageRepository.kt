package com.gameteract.app.data.supabase

import android.content.Context
import android.content.SharedPreferences
import com.gameteract.app.domain.model.Match
import com.gameteract.app.domain.model.Message
import com.gameteract.app.domain.repository.UnreadMessageRepository
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/**
 * Supabase implementation of [UnreadMessageRepository].
 * Tracks unread messages by comparing message timestamps against
 * per-match "last read" timestamps stored in SharedPreferences.
 *
 * Subscribes to a Realtime channel on the `messages` table to
 * detect new incoming messages and increment the unread count.
 */
class SupabaseUnreadMessageRepository(
    private val context: Context,
    private val currentUserId: String
) : UnreadMessageRepository {

    private val client = GameteractSupabase.client
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("unread_messages_$currentUserId", Context.MODE_PRIVATE)
    }

    private val _unreadCount = MutableStateFlow(0)
    private var isSubscribed = false

    init {
        // Start the realtime subscription and initial count calculation
        scope.launch {
            calculateInitialUnreadCount()
            subscribeToNewMessages()
        }
    }

    /**
     * Returns the "last read" timestamp for a given match.
     * Defaults to 0 (all messages are unread) if never set.
     */
    private fun getLastReadTimestamp(matchId: String): Long {
        return prefs.getLong("last_read_$matchId", 0L)
    }

    /**
     * Calculates the initial unread count by fetching all matches
     * and counting messages newer than each match's last-read timestamp.
     */
    private suspend fun calculateInitialUnreadCount() {
        try {
            // 1. Get all matches for this user
            val matches = client.postgrest
                .from(SupabaseConstants.TABLE_MATCHES)
                .select()
                .decodeList<Match>()
                .filter { it.users.contains(currentUserId) }

            var totalUnread = 0

            // 2. For each match, count messages after the last-read timestamp
            for (match in matches) {
                val lastRead = getLastReadTimestamp(match.matchId)
                val unreadMessages = client.postgrest
                    .from(SupabaseConstants.TABLE_MESSAGES)
                    .select {
                        filter {
                            eq("match_id", match.matchId)
                            neq("sender_id", currentUserId)
                            gt("timestamp", lastRead)
                        }
                    }
                    .decodeList<Message>()

                totalUnread += unreadMessages.size
            }

            _unreadCount.value = totalUnread
        } catch (e: Exception) {
            android.util.Log.e("UnreadRepo", "Failed to calculate initial unread count", e)
        }
    }

    /**
     * Subscribes to Realtime INSERT events on the messages table.
     * Increments the unread count for messages from other users
     * in matches that are not currently being viewed.
     */
    @OptIn(SupabaseExperimental::class)
    private suspend fun subscribeToNewMessages() {
        if (isSubscribed) return

        try {
            val channel = client.channel("unread-$currentUserId")
            val insertFlow = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                table = SupabaseConstants.TABLE_MESSAGES
            }

            scope.launch {
                insertFlow.collect { change ->
                    try {
                        val record = change.record
                        val senderId = record["sender_id"]?.jsonPrimitive?.content ?: return@collect
                        val matchId = record["match_id"]?.jsonPrimitive?.content ?: return@collect
                        val timestamp = record["timestamp"]?.jsonPrimitive?.longOrNull
                            ?: System.currentTimeMillis()

                        // Only count messages from OTHER users
                        if (senderId != currentUserId) {
                            val lastRead = getLastReadTimestamp(matchId)
                            if (timestamp > lastRead) {
                                _unreadCount.value = _unreadCount.value + 1
                            }
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("UnreadRepo", "Failed to process realtime message", e)
                    }
                }
            }

            channel.subscribe(blockUntilSubscribed = true)
            isSubscribed = true
            android.util.Log.d("UnreadRepo", "Subscribed to unread message tracking")
        } catch (e: Exception) {
            android.util.Log.e("UnreadRepo", "Failed to subscribe for unread tracking", e)
        }
    }

    override fun observeUnreadCount(userId: String): Flow<Int> {
        return _unreadCount.asStateFlow()
    }

    override suspend fun markMatchAsRead(matchId: String) {
        val now = System.currentTimeMillis()
        prefs.edit().putLong("last_read_$matchId", now).apply()

        // Recalculate the total unread count
        calculateInitialUnreadCount()
    }
}
