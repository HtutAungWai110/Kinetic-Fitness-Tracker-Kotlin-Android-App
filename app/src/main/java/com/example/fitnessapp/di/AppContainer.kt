package com.example.fitnessapp.di

import android.content.Context
import androidx.room.Room
import com.example.fitnessapp.BuildConfig
import com.example.fitnessapp.data.local.FcmTokenStore
import com.example.fitnessapp.data.local.NotificationsStore
import com.example.fitnessapp.data.local.RoutineCompletionStore
import com.example.fitnessapp.data.local.HomeWelcomeStore
import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.local.offline.FitnessDatabase
import com.example.fitnessapp.data.local.offline.OfflineCache
import com.example.fitnessapp.data.local.offline.PendingActivityQueue
import com.example.fitnessapp.data.network.AndroidNetworkMonitor
import com.example.fitnessapp.data.network.NetworkMonitor
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.fitnessJson
import com.example.fitnessapp.data.repository.DefaultActivityRepository
import com.example.fitnessapp.data.repository.DefaultAuthRepository
import com.example.fitnessapp.data.repository.DefaultGoalRepository
import com.example.fitnessapp.data.repository.DefaultNotificationRepository
import com.example.fitnessapp.data.repository.DefaultRoutineRepository
import com.example.fitnessapp.data.repository.SyncScheduler
import com.example.fitnessapp.data.sync.ActivitySyncEngine
import com.example.fitnessapp.data.sync.ActivitySyncScheduler
import com.example.fitnessapp.domain.repository.ActivityRepository
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.repository.GoalRepository
import com.example.fitnessapp.domain.repository.NotificationRepository
import com.example.fitnessapp.domain.repository.RoutineRepository
import com.example.fitnessapp.domain.usecase.ChangePasswordUseCase
import com.example.fitnessapp.domain.usecase.CreateActivityUseCase
import com.example.fitnessapp.domain.usecase.DeleteActivityUseCase
import com.example.fitnessapp.domain.usecase.CreateCalorieGoalUseCase
import com.example.fitnessapp.domain.usecase.CreateRoutineItemUseCase
import com.example.fitnessapp.domain.usecase.DeleteRoutineItemUseCase
import com.example.fitnessapp.domain.usecase.DeleteCalorieGoalUseCase
import com.example.fitnessapp.domain.usecase.ForgotPasswordUseCase
import com.example.fitnessapp.domain.usecase.VerifyResetCodeUseCase
import com.example.fitnessapp.domain.usecase.GetCalorieGoalsUseCase
import com.example.fitnessapp.domain.usecase.GetDailyCaloriesUseCase
import com.example.fitnessapp.domain.usecase.GetRoutineItemsUseCase
import com.example.fitnessapp.domain.usecase.GoogleLoginUseCase
import com.example.fitnessapp.domain.usecase.LoginUseCase
import com.example.fitnessapp.domain.usecase.RegisterUseCase
import com.example.fitnessapp.domain.usecase.ResetPasswordUseCase
import com.example.fitnessapp.domain.usecase.RestoreSessionUseCase
import com.example.fitnessapp.domain.usecase.UpdateCalorieGoalUseCase
import com.example.fitnessapp.domain.usecase.UpdateProfileUseCase
import com.example.fitnessapp.domain.usecase.UpdateRoutineItemUseCase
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
internal interface AppContainer {
    val authRepository: AuthRepository
    val goalRepository: GoalRepository
    val activityRepository: ActivityRepository
    val routineRepository: RoutineRepository
    val routineCompletionStore: RoutineCompletionStore
    val notificationRepository: NotificationRepository
    val homeWelcomeStore: HomeWelcomeStore
    val activitySyncEngine: ActivitySyncEngine
    val loginUseCase: LoginUseCase
    val registerUseCase: RegisterUseCase
    val googleLoginUseCase: GoogleLoginUseCase
    val restoreSessionUseCase: RestoreSessionUseCase
    val updateProfileUseCase: UpdateProfileUseCase
    val forgotPasswordUseCase: ForgotPasswordUseCase
    val verifyResetCodeUseCase: VerifyResetCodeUseCase
    val resetPasswordUseCase: ResetPasswordUseCase
    val changePasswordUseCase: ChangePasswordUseCase
    val getCalorieGoalsUseCase: GetCalorieGoalsUseCase
    val createCalorieGoalUseCase: CreateCalorieGoalUseCase
    val updateCalorieGoalUseCase: UpdateCalorieGoalUseCase
    val deleteCalorieGoalUseCase: DeleteCalorieGoalUseCase
    val getDailyCaloriesUseCase: GetDailyCaloriesUseCase
    val createActivityUseCase: CreateActivityUseCase
    val deleteActivityUseCase: DeleteActivityUseCase
    val getRoutineItemsUseCase: GetRoutineItemsUseCase
    val createRoutineItemUseCase: CreateRoutineItemUseCase
    val updateRoutineItemUseCase: UpdateRoutineItemUseCase
    val deleteRoutineItemUseCase: DeleteRoutineItemUseCase
}

internal class DefaultAppContainer(context: Context) : AppContainer {

    private val json = fitnessJson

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
    override val routineCompletionStore: RoutineCompletionStore =
        RoutineCompletionStore(context.applicationContext)
    override val homeWelcomeStore: HomeWelcomeStore =
        HomeWelcomeStore(context.applicationContext)

    private val database: FitnessDatabase = Room.databaseBuilder(
        context.applicationContext,
        FitnessDatabase::class.java,
        "fitness_offline.db",
    ).build()

    private val networkMonitor: NetworkMonitor = AndroidNetworkMonitor(context.applicationContext)

    private val offlineCache = OfflineCache(database.cachedResponses(), sessionStore, networkMonitor)

    private val pendingActivityQueue = PendingActivityQueue(database.pendingActivityOps())

    private val syncScheduler = SyncScheduler {
        ActivitySyncScheduler.schedule(context.applicationContext)
    }

    override val activitySyncEngine: ActivitySyncEngine = ActivitySyncEngine(
        api = api,
        sessionStore = sessionStore,
        queue = pendingActivityQueue,
        cache = offlineCache,
    )

    override val authRepository: AuthRepository =
        DefaultAuthRepository(api, sessionStore, networkMonitor, offlineCache)

    override val goalRepository: GoalRepository =
        DefaultGoalRepository(api, sessionStore, networkMonitor, offlineCache)

    override val activityRepository: ActivityRepository = DefaultActivityRepository(
        api,
        sessionStore,
        networkMonitor,
        pendingActivityQueue,
        syncScheduler,
        offlineCache,
    )

    override val routineRepository: RoutineRepository =
        DefaultRoutineRepository(api, sessionStore, offlineCache)

    override val notificationRepository: NotificationRepository =
        DefaultNotificationRepository(
            api,
            sessionStore,
            NotificationsStore(context.applicationContext),
            FcmTokenStore(context.applicationContext),
            offlineCache,
        )

    override val loginUseCase: LoginUseCase = LoginUseCase(authRepository)

    override val registerUseCase: RegisterUseCase = RegisterUseCase(authRepository)

    override val googleLoginUseCase: GoogleLoginUseCase = GoogleLoginUseCase(authRepository)

    override val restoreSessionUseCase: RestoreSessionUseCase = RestoreSessionUseCase(authRepository)

    override val updateProfileUseCase: UpdateProfileUseCase = UpdateProfileUseCase(authRepository)

    override val forgotPasswordUseCase: ForgotPasswordUseCase = ForgotPasswordUseCase(authRepository)

    override val verifyResetCodeUseCase: VerifyResetCodeUseCase = VerifyResetCodeUseCase(authRepository)

    override val resetPasswordUseCase: ResetPasswordUseCase = ResetPasswordUseCase(authRepository)

    override val changePasswordUseCase: ChangePasswordUseCase = ChangePasswordUseCase(authRepository)

    override val getCalorieGoalsUseCase: GetCalorieGoalsUseCase =
        GetCalorieGoalsUseCase(goalRepository)

    override val createCalorieGoalUseCase: CreateCalorieGoalUseCase =
        CreateCalorieGoalUseCase(goalRepository)

    override val updateCalorieGoalUseCase: UpdateCalorieGoalUseCase =
        UpdateCalorieGoalUseCase(goalRepository)

    override val deleteCalorieGoalUseCase: DeleteCalorieGoalUseCase =
        DeleteCalorieGoalUseCase(goalRepository)

    override val getDailyCaloriesUseCase: GetDailyCaloriesUseCase =
        GetDailyCaloriesUseCase(goalRepository)

    override val createActivityUseCase: CreateActivityUseCase =
        CreateActivityUseCase(activityRepository)

    override val deleteActivityUseCase: DeleteActivityUseCase =
        DeleteActivityUseCase(activityRepository)

    override val getRoutineItemsUseCase: GetRoutineItemsUseCase =
        GetRoutineItemsUseCase(routineRepository)

    override val createRoutineItemUseCase: CreateRoutineItemUseCase =
        CreateRoutineItemUseCase(routineRepository)

    override val updateRoutineItemUseCase: UpdateRoutineItemUseCase =
        UpdateRoutineItemUseCase(routineRepository)

    override val deleteRoutineItemUseCase: DeleteRoutineItemUseCase =
        DeleteRoutineItemUseCase(routineRepository)
}
