package com.gameteract.app.domain.repository

import com.gameteract.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * User profile CRUD operations contract.
 */
interface ProfileRepository {
    /**
     * Saves a user profile to the database.
     */
    suspend fun saveProfile(profile: UserProfile): Result<Unit>

    /**
     * Retrieves a single user profile by UID.
     */
    suspend fun getProfile(uid: String): Result<UserProfile>

    /**
     * Returns a Flow of discoverable profiles for the swipe deck.
     * Excludes the current user and already-swiped profiles.
     */
    fun getDiscoverableProfiles(currentUid: String): Flow<List<UserProfile>>
}
