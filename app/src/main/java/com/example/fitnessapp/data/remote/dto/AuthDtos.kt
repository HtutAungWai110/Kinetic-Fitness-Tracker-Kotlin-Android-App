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
    val profile: ProfileDto? = null,
)

@Serializable
internal data class ProfileDto(
    @SerialName("date_of_birth") val dateOfBirth: String? = null,
    val age: Int? = null,
    val height: Double? = null,
    @SerialName("height_unit") val heightUnit: String? = null,
    val weight: Double? = null,
)

@Serializable
internal data class ProfileResponseDto(
    val profile: ProfileDto? = null,
)

@Serializable
internal data class ProfileRequestDto(
    @SerialName("date_of_birth") val dateOfBirth: String,
    val height: Double,
    @SerialName("height_unit") val heightUnit: String,
    val weight: Double,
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

/** Endpoints that only acknowledge the action, e.g. logout. */
@Serializable
internal data class MessageResponseDto(
    val message: String = "",
)

@Serializable
internal data class ForgotPasswordRequestDto(
    val email: String,
)

@Serializable
internal data class ResetPasswordRequestDto(
    val email: String,
    val code: String,
    val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String,
)

@Serializable
internal data class VerifyResetCodeRequestDto(
    val email: String,
    val code: String,
)

@Serializable
internal data class ChangePasswordRequestDto(
    @SerialName("current_password") val currentPassword: String,
    val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String,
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
