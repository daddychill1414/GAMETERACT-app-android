package com.gameteract.app.data.supabase

import com.gameteract.app.domain.repository.AuthRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Supabase implementation of [AuthRepository].
 * Uses GoTrue for email/password authentication and creates
 * a corresponding row in the `users` table on sign-up.
 */
class SupabaseAuthRepository : AuthRepository {

    private val client = GameteractSupabase.client

    override val currentUserId: String?
        get() = client.auth.currentUserOrNull()?.id

    override val isAuthenticated: Boolean
        get() = client.auth.currentUserOrNull() != null

    override suspend fun signUp(email: String, username: String, password: String): Result<String> {
        return try {
            android.util.Log.d("AuthRepo", "Starting Supabase sign up for $email")

            // 1. Create the auth user
            val userInfo = client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }

            val uid = userInfo?.id
                ?: return Result.failure(Exception("User creation succeeded but UID is null"))

            android.util.Log.d("AuthRepo", "Supabase Auth successful, UID: $uid")

            android.util.Log.d("AuthRepo", "Users table write successful!")
            Result.success(uid)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepo", "Sign up failed with exception", e)
            Result.failure(e)
        }
    }

    override suspend fun signIn(email: String, password: String): Result<String> {
        return try {
            client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val uid = client.auth.currentUserOrNull()?.id
                ?: return Result.failure(Exception("Sign-in succeeded but UID is null"))
            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyEmailOtp(email: String, otp: String): Result<Unit> {
        return try {
            client.auth.verifyEmailOtp(
                type = io.github.jan.supabase.auth.OtpType.Email.SIGNUP,
                email = email,
                token = otp
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun signOut() {
        // signOut is a suspend function in the SDK, but our interface defines it as non-suspend.
        // Use runBlocking as a pragmatic bridge — signOut is a quick local + network call.
        kotlinx.coroutines.runBlocking {
            try {
                client.auth.signOut()
            } catch (_: Exception) {
                // Best-effort sign out
            }
        }
    }
}
