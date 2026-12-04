package com.example.fitnessapp.data.remote

import com.example.fitnessapp.data.remote.dto.ApiErrorDto
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthField
import com.example.fitnessapp.domain.model.Outcome
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response

/**
 * Turns Retrofit responses and transport failures into [Outcome] values.
 *
 * Nothing above the data layer should see an HTTP status code or a raw DTO.
 */
internal object ApiResult {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun <T, R> run(
        map: (T) -> R,
        call: suspend () -> Response<T>,
    ): Outcome<R> = try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Outcome.Success(map(body))
        } else {
            Outcome.Failure(failure(response))
        }
    } catch (cancellation: CancellationException) {
        // Timeouts and screen closures must cancel, not turn into a failure.
        throw cancellation
    } catch (_: IOException) {
        Outcome.Failure(AuthFailure.Network)
    } catch (_: Throwable) {
        Outcome.Failure(AuthFailure.Unexpected(null))
    }

    private fun <T> failure(response: Response<T>): AuthFailure {
        val error = parseError(response)
        return when {
            response.code() == 401 -> AuthFailure.Unauthenticated

            response.code() == 403 && error?.code == "email_not_verified" ->
                AuthFailure.EmailNotVerified(error.message)

            response.code() == 422 -> AuthFailure.Rejected(
                messages = error?.errors
                    ?.mapNotNull { (key, messages) ->
                        fieldFor(key)?.let { it to messages.firstOrNull().orEmpty() }
                    }
                    ?.filter { it.second.isNotBlank() }
                    ?.toMap()
                    .orEmpty(),
                general = error?.message,
            )

            else -> AuthFailure.Unexpected(error?.message)
        }
    }

    private fun <T> parseError(response: Response<T>): ApiErrorDto? {
        val raw = response.errorBody()?.string() ?: return null
        return runCatching { json.decodeFromString<ApiErrorDto>(raw) }.getOrNull()
    }

    private fun fieldFor(key: String): AuthField? = when (key) {
        "name" -> AuthField.Name
        "email" -> AuthField.Email
        "password" -> AuthField.Password
        "password_confirmation" -> AuthField.PasswordConfirmation
        else -> null
    }
}
