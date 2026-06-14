package com.gameteract.app.domain.repository

/**
 * Authentication operations contract.
 * Wraps Supabase Auth (GoTrue) for sign-up, sign-in, and session management.
 */
interface AuthRepository {
    /** Current authenticated user's UID, or null if not signed in. */
    val currentUserId: String?

    /** Whether a user is currently authenticated. */
    val isAuthenticated: Boolean

    /**
     * Creates a new user account.
     * @return UID of the newly created user on success.
     */
    suspend fun signUp(email: String, username: String, password: String): Result<String>

    /**
     * Signs in an existing user.
     * @return UID of the signed-in user on success.
     */
    suspend fun signIn(email: String, password: String): Result<String>

    suspend fun verifyEmailOtp(email: String, otp: String): Result<Unit>
    
    /** Signs out the current user. */
    fun signOut()
}
