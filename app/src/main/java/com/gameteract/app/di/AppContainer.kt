package com.gameteract.app.di

import android.content.Context
import com.gameteract.app.data.supabase.SupabaseAuthRepository
import com.gameteract.app.data.supabase.SupabaseChatRepository
import com.gameteract.app.data.supabase.SupabaseMatchRepository
import com.gameteract.app.data.supabase.SupabaseProfileRepository
import com.gameteract.app.data.supabase.SupabaseStorageRepository
import com.gameteract.app.data.supabase.SupabaseUnreadMessageRepository
import com.gameteract.app.domain.repository.AuthRepository
import com.gameteract.app.domain.repository.ChatRepository
import com.gameteract.app.domain.repository.MatchRepository
import com.gameteract.app.domain.repository.ProfileRepository
import com.gameteract.app.domain.repository.StorageRepository
import com.gameteract.app.domain.repository.UnreadMessageRepository

/**
 * Manual dependency injection container.
 * Provides lazily-initialized singleton instances of all repositories.
 *
 * Must be initialized with [init] before use (called from Application.onCreate).
 *
 * For production scale, replace with Hilt/Dagger. The repository interfaces
 * make this a drop-in swap — just annotate and provide via @Module.
 */
object AppContainer {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val authRepository: AuthRepository by lazy { SupabaseAuthRepository() }
    val profileRepository: ProfileRepository by lazy { SupabaseProfileRepository() }
    val storageRepository: StorageRepository by lazy { SupabaseStorageRepository(appContext) }
    val matchRepository: MatchRepository by lazy { SupabaseMatchRepository() }
    val chatRepository: ChatRepository by lazy { SupabaseChatRepository() }

    /**
     * Unread message tracking repository.
     * Requires [authRepository] to be initialized first (needs currentUserId).
     * Falls back to empty-string user ID if auth is not ready yet.
     */
    val unreadMessageRepository: UnreadMessageRepository by lazy {
        SupabaseUnreadMessageRepository(
            context = appContext,
            currentUserId = authRepository.currentUserId ?: ""
        )
    }
}
