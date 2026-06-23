package com.gameteract.app.data.supabase

import com.gameteract.app.domain.model.Message
import com.gameteract.app.domain.repository.ChatRepository
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.longOrNull
import java.util.UUID

/**
 * Supabase implementation of [ChatRepository].
 * Uses Postgrest for message CRUD and Realtime channels
 * for live message streaming within match conversations.
 */
class SupabaseChatRepository : ChatRepository {

    private val client = GameteractSupabase.client

    /**
     * Helper to safely extract a string from a JsonElement in Supabase Realtime records.
     * Handles both quoted JSON strings and raw primitives.
     */
    private fun JsonElement?.asStringOrNull(): String? {
        if (this == null) return null
        return try {
            this.jsonPrimitive.content
        } catch (e: Exception) {
            this.toString().trim('"')
        }
    }

    /**
     * Helper to safely extract a Long from a JsonElement in Supabase Realtime records.
     */
    private fun JsonElement?.asLongOrNull(): Long? {
        if (this == null) return null
        return try {
            this.jsonPrimitive.longOrNull
        } catch (e: Exception) {
            this.toString().trim('"').toLongOrNull()
        }
    }

    @OptIn(SupabaseExperimental::class)
    override fun observeMessages(matchId: String): Flow<List<Message>> = callbackFlow {
        // Keep a local cache of messages, updated by Realtime events
        val messages = mutableListOf<Message>()
        val knownIds = mutableSetOf<String>()

        // 1. Initial fetch of existing messages
        try {
            val initial = client.postgrest
                .from(SupabaseConstants.TABLE_MESSAGES)
                .select {
                    filter {
                        eq("match_id", matchId)
                    }
                    order("timestamp", io.github.jan.supabase.postgrest.query.Order.ASCENDING)
                }
                .decodeList<Message>()
            messages.addAll(initial)
            knownIds.addAll(initial.map { it.id })
            trySend(messages.toList())
        } catch (e: Exception) {
            android.util.Log.e("ChatRepo", "Failed to fetch initial messages", e)
            trySend(emptyList())
        }

        // 2. Subscribe to Realtime INSERT events for new messages
        val channel = client.channel("chat-$matchId")
        val insertFlow = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
            table = SupabaseConstants.TABLE_MESSAGES
            filter("match_id", FilterOperator.EQ, matchId)
        }

        // Collect inserts in a separate coroutine
        val job = launch {
            insertFlow.collect { change ->
                try {
                    val record = change.record
                    val newMessage = Message(
                        id = record["id"].asStringOrNull() ?: UUID.randomUUID().toString(),
                        matchId = record["match_id"].asStringOrNull() ?: matchId,
                        senderId = record["sender_id"].asStringOrNull() ?: "",
                        text = record["text"].asStringOrNull() ?: "",
                        timestamp = record["timestamp"].asLongOrNull()
                            ?: System.currentTimeMillis()
                    )
                    // Avoid duplicates using the known IDs set
                    if (newMessage.id !in knownIds) {
                        knownIds.add(newMessage.id)
                        messages.add(newMessage)
                        trySend(messages.toList())
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ChatRepo", "Failed to decode realtime message", e)
                }
            }
        }

        // Subscribe to the channel — block until subscription is confirmed
        try {
            channel.subscribe(blockUntilSubscribed = true)
            android.util.Log.d("ChatRepo", "Realtime channel subscribed for match: $matchId")
        } catch (e: Exception) {
            android.util.Log.e("ChatRepo", "Failed to subscribe to realtime channel", e)
        }

        awaitClose {
            job.cancel()
            launch {
                try {
                    channel.unsubscribe()
                } catch (e: Exception) {
                    android.util.Log.e("ChatRepo", "Failed to unsubscribe from channel", e)
                }
            }
        }
    }

    override suspend fun sendMessage(
        matchId: String,
        senderId: String,
        text: String
    ): Result<Unit> {
        return try {
            val messageId = UUID.randomUUID().toString()
            val message = Message(
                id = messageId,
                matchId = matchId,
                senderId = senderId,
                text = text,
                timestamp = System.currentTimeMillis()
            )

            // 1. Insert the message
            client.postgrest
                .from(SupabaseConstants.TABLE_MESSAGES)
                .insert(message)

            // 2. Update the match's lastMessage for lobby preview
            client.postgrest
                .from(SupabaseConstants.TABLE_MATCHES)
                .update(
                    {
                        set("last_message", text)
                    }
                ) {
                    filter {
                        eq("match_id", matchId)
                    }
                }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
