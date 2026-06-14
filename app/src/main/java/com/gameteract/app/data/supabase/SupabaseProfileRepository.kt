package com.gameteract.app.data.supabase

import com.gameteract.app.domain.model.UserProfile
import com.gameteract.app.domain.repository.ProfileRepository
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.selectAsFlow
import io.github.jan.supabase.annotations.SupabaseExperimental
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Supabase implementation of [ProfileRepository].
 * Uses Postgrest for CRUD and Realtime for live profile discovery.
 */
class SupabaseProfileRepository : ProfileRepository {

    private val client = GameteractSupabase.client

    override suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        return try {
            client.postgrest.from(SupabaseConstants.TABLE_USERS).upsert(profile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProfile(uid: String): Result<UserProfile> {
        return try {
            val profile = client.postgrest
                .from(SupabaseConstants.TABLE_USERS)
                .select {
                    filter {
                        eq("uid", uid)
                    }
                }
                .decodeSingle<UserProfile>()

            if (profile.topGames.isNotEmpty()) {
                Result.success(profile)
            } else {
                Result.failure(Exception("Profile incomplete for uid: $uid"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getDiscoverableProfiles(currentUid: String): kotlinx.coroutines.flow.Flow<List<UserProfile>> = kotlinx.coroutines.flow.flow {
        try {
            val profiles = client.postgrest
                .from(SupabaseConstants.TABLE_USERS)
                .select()
                .decodeList<UserProfile>()
            
            emit(profiles.filter { it.uid != currentUid && it.gamerTag.isNotBlank() })
        } catch (e: Exception) {
            // Emit empty list on failure to stop the loading spinner
            emit(emptyList())
            android.util.Log.e("SupabaseProfileRepository", "Failed to fetch profiles", e)
        }
    }
}
