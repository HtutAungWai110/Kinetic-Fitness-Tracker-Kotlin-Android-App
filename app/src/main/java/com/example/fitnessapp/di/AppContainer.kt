package com.example.fitnessapp.di

import android.content.Context
import com.example.fitnessapp.BuildConfig
import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.repository.DefaultAuthRepository
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.usecase.GoogleLoginUseCase
import com.example.fitnessapp.domain.usecase.LoginUseCase
import com.example.fitnessapp.domain.usecase.RegisterUseCase
import com.example.fitnessapp.domain.usecase.RestoreSessionUseCase
import com.example.fitnessapp.domain.usecase.UpdateProfileUseCase
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * The app's small dependency graph.
 *
 * A single container is enough until the app earns Hilt. It lives on
 * [com.example.fitnessapp.FitnessApplication] so screens never construct their
 * own network or storage objects.
 */
interface AppContainer {
    val authRepository: AuthRepository
    val loginUseCase: LoginUseCase
    val registerUseCase: RegisterUseCase
    val googleLoginUseCase: GoogleLoginUseCase
    val restoreSessionUseCase: RestoreSessionUseCase
    val updateProfileUseCase: UpdateProfileUseCase
}

internal class DefaultAppContainer(context: Context) : AppContainer {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        // HEADERS, not BODY: request bodies carry passwords.
                        level = HttpLoggingInterceptor.Level.HEADERS
                    },
                )
            }
        }
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val api: FitnessApi = retrofit.create(FitnessApi::class.java)

    private val sessionStore = SessionStore(context.applicationContext)

    override val authRepository: AuthRepository = DefaultAuthRepository(api, sessionStore)

    override val loginUseCase: LoginUseCase = LoginUseCase(authRepository)

    override val registerUseCase: RegisterUseCase = RegisterUseCase(authRepository)

    override val googleLoginUseCase: GoogleLoginUseCase = GoogleLoginUseCase(authRepository)

    override val restoreSessionUseCase: RestoreSessionUseCase = RestoreSessionUseCase(authRepository)

    override val updateProfileUseCase: UpdateProfileUseCase = UpdateProfileUseCase(authRepository)
}
