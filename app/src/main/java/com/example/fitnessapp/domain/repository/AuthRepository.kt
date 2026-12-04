package com.example.fitnessapp.domain.repository

import com.example.fitnessapp.domain.model.AuthSession
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.ProfileUpdate
import com.example.fitnessapp.domain.model.Registration
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Authentication as the rest of the app sees it.
 *
 * Implementations own the transport and the token storage; callers only deal with
 * domain models and [Outcome].
 */
interface AuthRepository {

    /** Exchanges credentials for a session and persists the bearer token. */
    suspend fun login(email: String, password: String): Outcome<AuthSession>

    /** Creates the account. No session is created until the email is verified. */
    suspend fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
    ): Outcome<Registration>

    /** Exchanges a Google ID token for a session and persists the bearer token. */
    suspend fun loginWithGoogle(idToken: String): Outcome<AuthSession>

    /**
     * Ends the session.
     *
     * The bearer token is revoked on the server when it can be reached, and the
     * local session is cleared either way, so an offline device still signs out.
     */
    suspend fun logout()

    /**
     * Verifies the stored bearer token against `/api/auth/user`.
     *
     * Clears the token locally when the server rejects it as unauthenticated.
     */
    suspend fun restoreSession(): Outcome<User>

    /** Reads the user's profile; `null` inside [Outcome.Success] means none yet. */
    suspend fun getProfile(): Outcome<UserProfile?>

    /** Creates or updates the profile and folds the result into the current user. */
    suspend fun updateProfile(update: ProfileUpdate): Outcome<UserProfile>

    /** Emits the stored bearer token, or `null` when there is no session. */
    fun observeSessionToken(): Flow<String?>

    /** Emits the currently authenticated user, or `null` when signed out. */
    fun observeCurrentUser(): Flow<User?>
}
