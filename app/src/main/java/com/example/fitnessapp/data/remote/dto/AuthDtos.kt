package com.example.fitnessapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Wire DTOs: field names match the Laravel JSON exactly. They stay in the data
// layer; mappers turn them into domain models before anything else sees them.

@Serializable
internal data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
internal data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String,
)

@Serializable
internal data class GoogleLoginRequestDto(
    @SerialName("id_token") val idToken: String,
)

@Serializable
internal data class UserDto(
    val id: Long = 0,
    val name: String = "",
    val email: String = "",
    val avatar: String? = null,
    @SerialName("email_verified") val emailVerified: Boolean = false,
)

@Serializable
internal data class AuthResponseDto(
    val user: UserDto = UserDto(),
    val token: String = "",
)

@Serializable
internal data class RegisterResponseDto(
    val message: String = "",
    val user: UserDto = UserDto(),
)

@Serializable
internal data class UserResponseDto(
    val user: UserDto = UserDto(),
)

/**
 * Server error body. Validation failures use [errors] and [message]; the
 * "email not verified" case also sends [code].
 */
@Serializable
internal data class ApiErrorDto(
    val message: String? = null,
    val code: String? = null,
    val errors: Map<String, List<String>> = emptyMap(),
)
