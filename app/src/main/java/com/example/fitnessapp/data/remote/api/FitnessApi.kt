package com.example.fitnessapp.data.remote.api

import com.example.fitnessapp.data.remote.dto.ActivityResponseDto
import com.example.fitnessapp.data.remote.dto.AuthResponseDto
import com.example.fitnessapp.data.remote.dto.ChangePasswordRequestDto
import com.example.fitnessapp.data.remote.dto.CreateActivityRequestDto
import com.example.fitnessapp.data.remote.dto.CreateRoutineItemRequestDto
import com.example.fitnessapp.data.remote.dto.RoutineItemResponseDto
import com.example.fitnessapp.data.remote.dto.RoutineItemsResponseDto
import com.example.fitnessapp.data.remote.dto.CreateGoalRequestDto
import com.example.fitnessapp.data.remote.dto.DailyAnalyticsResponseDto
import com.example.fitnessapp.data.remote.dto.ForgotPasswordRequestDto
import com.example.fitnessapp.data.remote.dto.GoalResponseDto
import com.example.fitnessapp.data.remote.dto.GoalsResponseDto
import com.example.fitnessapp.data.remote.dto.UpdateGoalRequestDto
import com.example.fitnessapp.data.remote.dto.GoogleLoginRequestDto
import com.example.fitnessapp.data.remote.dto.LoginRequestDto
import com.example.fitnessapp.data.remote.dto.MessageResponseDto
import com.example.fitnessapp.data.remote.dto.NotificationListResponseDto
import com.example.fitnessapp.data.remote.dto.ProfileRequestDto
import com.example.fitnessapp.data.remote.dto.ProfileResponseDto
import com.example.fitnessapp.data.remote.dto.RegisterRequestDto
import com.example.fitnessapp.data.remote.dto.RegisterResponseDto
import com.example.fitnessapp.data.remote.dto.ResetPasswordRequestDto
import com.example.fitnessapp.data.remote.dto.UnreadCountResponseDto
import com.example.fitnessapp.data.remote.dto.VerifyResetCodeRequestDto
import com.example.fitnessapp.data.remote.dto.MarkReadResponseDto
import com.example.fitnessapp.data.remote.dto.ReadAllResponseDto
import com.example.fitnessapp.data.remote.dto.RegisterPushTokenRequestDto
import com.example.fitnessapp.data.remote.dto.RemovePushTokenRequestDto
import com.example.fitnessapp.data.remote.dto.PushTokenResponseDto
import com.example.fitnessapp.data.remote.dto.UserResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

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

    @POST("api/auth/password/forgot")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequestDto,
    ): Response<MessageResponseDto>

    @POST("api/auth/password/verify-code")
    suspend fun verifyResetCode(
        @Body request: VerifyResetCodeRequestDto,
    ): Response<MessageResponseDto>

    @POST("api/auth/password/reset")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequestDto,
    ): Response<MessageResponseDto>

    @POST("api/auth/password/change")
    suspend fun changePassword(
        @Header("Authorization") bearerToken: String,
        @Body request: ChangePasswordRequestDto,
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

    @GET("api/goals")
    suspend fun getGoals(
        @Header("Authorization") bearerToken: String,
    ): Response<GoalsResponseDto>

    @POST("api/goals")
    suspend fun createGoal(
        @Header("Authorization") bearerToken: String,
        @Body request: CreateGoalRequestDto,
    ): Response<GoalResponseDto>

    @PUT("api/goals/{id}")
    suspend fun updateGoal(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
        @Body request: UpdateGoalRequestDto,
    ): Response<GoalResponseDto>

    @DELETE("api/goals/{id}")
    suspend fun deleteGoal(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
    ): Response<MessageResponseDto>

    @GET("api/analytics/daily")
    suspend fun getDailyAnalytics(
        @Header("Authorization") bearerToken: String,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String,
    ): Response<DailyAnalyticsResponseDto>

    @POST("api/activities")
    suspend fun createActivity(
        @Header("Authorization") bearerToken: String,
        @Body request: CreateActivityRequestDto,
    ): Response<ActivityResponseDto>

    @DELETE("api/activities/{id}")
    suspend fun deleteActivity(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
    ): Response<MessageResponseDto>

    @GET("api/routines")
    suspend fun getRoutineItems(
        @Header("Authorization") bearerToken: String,
        @Query("day_of_week") dayOfWeek: Int? = null,
    ): Response<RoutineItemsResponseDto>

    @POST("api/routines")
    suspend fun createRoutineItem(
        @Header("Authorization") bearerToken: String,
        @Body request: CreateRoutineItemRequestDto,
    ): Response<RoutineItemResponseDto>

    @PUT("api/routines/{id}")
    suspend fun updateRoutineItem(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
        @Body request: CreateRoutineItemRequestDto,
    ): Response<RoutineItemResponseDto>

    @DELETE("api/routines/{id}")
    suspend fun deleteRoutineItem(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
    ): Response<MessageResponseDto>

    @GET("api/notifications")
    suspend fun getNotifications(
        @Header("Authorization") bearerToken: String,
        @Query("unread") unread: Int? = 1,
        @Query("per_page") perPage: Int = 50,
    ): Response<NotificationListResponseDto>

    @GET("api/notifications/unread-count")
    suspend fun getUnreadNotificationCount(
        @Header("Authorization") bearerToken: String,
    ): Response<UnreadCountResponseDto>

    @PATCH("api/notifications/{id}/read")
    suspend fun markNotificationRead(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
    ): Response<MarkReadResponseDto>

    @POST("api/notifications/read-all")
    suspend fun markAllNotificationsRead(
        @Header("Authorization") bearerToken: String,
    ): Response<ReadAllResponseDto>

    @POST("api/devices/push-token")
    suspend fun registerPushToken(
        @Header("Authorization") bearerToken: String,
        @Body request: RegisterPushTokenRequestDto,
    ): Response<PushTokenResponseDto>

    @DELETE("api/devices/push-token")
    suspend fun removePushToken(
        @Header("Authorization") bearerToken: String,
        @Body request: RemovePushTokenRequestDto,
    ): Response<MessageResponseDto>
}
