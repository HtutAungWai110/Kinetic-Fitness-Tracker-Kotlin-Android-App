package com.example.fitnessapp.data.remote.api

import com.example.fitnessapp.data.remote.dto.AuthResponseDto
import com.example.fitnessapp.data.remote.dto.GoogleLoginRequestDto
import com.example.fitnessapp.data.remote.dto.LoginRequestDto
import com.example.fitnessapp.data.remote.dto.MessageResponseDto
import com.example.fitnessapp.data.remote.dto.ProfileRequestDto
import com.example.fitnessapp.data.remote.dto.ProfileResponseDto
import com.example.fitnessapp.data.remote.dto.RegisterRequestDto
import com.example.fitnessapp.data.remote.dto.RegisterResponseDto
import com.example.fitnessapp.data.remote.dto.UserResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

/** Retrofit service for the auth and profile endpoints that exist today. */
internal interface FitnessApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<RegisterResponseDto>

    @POST("api/auth/google")
    suspend fun loginWithGoogle(@Body request: GoogleLoginRequestDto): Response<AuthResponseDto>

    @GET("api/auth/user")
    suspend fun getCurrentUser(@Header("Authorization") bearerToken: String): Response<UserResponseDto>

    @POST("api/auth/logout")
    suspend fun logout(
        @Header("Authorization") bearerToken: String,
    ): Response<MessageResponseDto>

    @GET("api/profile")
    suspend fun getProfile(
        @Header("Authorization") bearerToken: String,
    ): Response<ProfileResponseDto>

    @PUT("api/profile")
    suspend fun updateProfile(
        @Header("Authorization") bearerToken: String,
        @Body request: ProfileRequestDto,
    ): Response<ProfileResponseDto>
}
