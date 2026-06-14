package com.gameteract.app.data.supabase

import com.gameteract.app.domain.model.Message
import com.gameteract.app.domain.repository.ChatRepository
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Supabase implementation of [ChatRepository].
 * Uses Postgrest for message CRUD and Realtime channels
 * for live message streaming within match conversations.
 */
class SupabaseChatRepository : ChatRepository {

    private val client = GameteractSupabase.client

    @OptIn(SupabaseExperimental::class)
    override fun observeMessages(matchId: String): Flow<List<Message>> = callbackFlow {
        // Keep a local cache of messages, updated by Realtime events
        val messages = mutableListOf<Message>()

        // 1. Initial fetch of existing messages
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
        trySend(messages.toList())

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
                    // Access the record JSON and decode it manually
                    val record = change.record
                    val newMessage = Message(
                        id = record["id"]?.toString()?.trim('"') ?: "",
                        matchId = record["match_id"]?.toString()?.trim('"') ?: "",
                        senderId = record["sender_id"]?.toString()?.trim('"') ?: "",
                        text = record["text"]?.toString()?.trim('"') ?: "",
                        timestamp = record["timestamp"]?.toString()?.trim('"')?.toLongOrNull()
                            ?: System.currentTimeMillis()
                    )
                    // Avoid duplicates
                    if (messages.none { it.id == newMessage.id }) {
                        messages.add(newMessage)
                        trySend(messages.toList())
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ChatRepo", "Failed to decode realtime message", e)
                }
            }
        }

        // Subscribe to the channel
        channel.subscribe()

        awaitClose {
            job.cancel()
            launch { channel.unsubscribe() }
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
