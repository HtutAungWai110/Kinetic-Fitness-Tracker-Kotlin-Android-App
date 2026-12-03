@file:Suppress("DEPRECATION")

package com.example.fitnessapp.ui.auth

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.fitnessapp.BuildConfig
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeoutOrNull

internal sealed interface GoogleIdTokenResult {
    data class Success(val idToken: String) : GoogleIdTokenResult
    data object Cancelled : GoogleIdTokenResult
    data object NotConfigured : GoogleIdTokenResult
    data class Failure(val message: String? = null) : GoogleIdTokenResult
}

/**
 * Requests a Google ID token via Credential Manager.
 *
 * The token is meant to be sent to `/api/auth/google`; the backend verifies it
 * with Google's token info endpoint and creates/returns an app session.
 */
internal suspend fun requestGoogleIdToken(context: Context): GoogleIdTokenResult {
    val serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
    if (serverClientId.isBlank()) return GoogleIdTokenResult.NotConfigured

    val credentialManager = CredentialManager.create(context)

    val result = withTimeoutOrNull(60.seconds) {
        try {
            // Explicit Google sign-in UI is the most reliable first step across
            // emulators and devices; it also handles the "no authorized credential"
            // case that GetGoogleIdOption commonly reports.
            Log.d(TAG, "Launching Google sign-in")
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val response = credentialManager.getCredential(context = context, request = request)
            Log.d(TAG, "Credential received: ${response.credential.type}")
            response.credential.toResult()
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google sign-in cancelled", e)
            GoogleIdTokenResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No credential from SignInWithGoogle, trying GetGoogleIdOption", e)
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(serverClientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                credentialManager.getCredential(context = context, request = request).credential.toResult()
            } catch (_: GetCredentialCancellationException) {
                GoogleIdTokenResult.Cancelled
            } catch (fallback: Exception) {
                Log.w(TAG, "Google sign-in fallback failed", fallback)
                fallback.toFailure(
                    fallback = "No Google credentials available. Confirm the Web client ID, OAuth consent test users, and the Android OAuth client package/SHA-1 in Google Cloud Console.",
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Google sign-in failed", e)
            e.toFailure(fallback = "Google sign-in failed.")
        }
    }

    val finalResult = result ?: GoogleIdTokenResult.Failure("Google sign-in timed out. Please try again.")
    Log.d(TAG, "Result: ${finalResult::class.simpleName}")
    return finalResult
}

private fun Credential.toResult(): GoogleIdTokenResult {
    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(data)
    val idToken = googleIdTokenCredential.idToken
    return if (idToken.isBlank()) {
        GoogleIdTokenResult.Failure("Google returned an empty ID token.")
    } else {
        GoogleIdTokenResult.Success(idToken)
    }
}

private fun Exception.toFailure(fallback: String): GoogleIdTokenResult {
    val detail = message?.takeIf { it.isNotBlank() }
    return GoogleIdTokenResult.Failure(detail ?: fallback)
}

/** Legacy Google Sign-In intent fallback for devices/emulators where Credential Manager fails. */
@Suppress("DEPRECATION")
internal fun legacyGoogleSignInIntent(context: Context): Intent? {
    val serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
    if (serverClientId.isBlank()) return null
    Log.d(TAG, "Legacy sign-in: clientId configured=${serverClientId.endsWith(".apps.googleusercontent.com")}, len=${serverClientId.length}")
    val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestEmail()
        .requestIdToken(serverClientId)
        .build()
    val client = GoogleSignIn.getClient(context, options)
    // Clear stale sign-in state; a cached/bad session can cause 12500.
    try {
        client.signOut()
    } catch (e: Exception) {
        Log.w(TAG, "Legacy sign-out before sign-in failed (continuing)", e)
    }
    return client.signInIntent
}

@Suppress("DEPRECATION")
internal fun extractGoogleIdTokenFromIntent(data: Intent?): GoogleIdTokenResult {
    return try {
        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        val account = task.getResult(ApiException::class.java)
        val idToken = account.idToken
        if (idToken.isNullOrBlank()) {
            GoogleIdTokenResult.Failure("Google returned an empty ID token.")
        } else {
            GoogleIdTokenResult.Success(idToken)
        }
    } catch (e: ApiException) {
        if (e.statusCode == 12501) { // SIGN_IN_CANCELLED
            GoogleIdTokenResult.Cancelled
        } else {
            Log.w(TAG, "Legacy Google sign-in failed", e)
            GoogleIdTokenResult.Failure("Google sign-in failed (${e.statusCode}): ${e.message}")
        }
    } catch (e: Exception) {
        Log.w(TAG, "Legacy Google sign-in parse failed", e)
        GoogleIdTokenResult.Failure(e.message ?: "Google sign-in failed.")
    }
}

private const val TAG = "GoogleAuth"
