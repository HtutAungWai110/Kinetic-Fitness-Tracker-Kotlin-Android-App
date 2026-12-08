package com.example.fitnessapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.ActivityIntensity
import com.example.fitnessapp.data.local.HomeWelcomeStore
import com.example.fitnessapp.data.local.RoutineCompletionStore
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.domain.model.DailyCalorieSummary
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.NewActivityLog
import com.example.fitnessapp.domain.model.NewRoutineItem
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.RoutineItem
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.repository.NotificationRepository
import com.example.fitnessapp.domain.usecase.CreateActivityUseCase
import com.example.fitnessapp.domain.usecase.CreateRoutineItemUseCase
import com.example.fitnessapp.domain.usecase.DeleteActivityUseCase
import com.example.fitnessapp.domain.usecase.GetDailyCaloriesUseCase
import com.example.fitnessapp.domain.usecase.GetRoutineItemsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.max

internal class HomeViewModel(
    private val authRepository: AuthRepository,
    private val getDailyCaloriesUseCase: GetDailyCaloriesUseCase,
    private val getRoutineItemsUseCase: GetRoutineItemsUseCase,
    private val createRoutineItemUseCase: CreateRoutineItemUseCase,
    private val createActivityUseCase: CreateActivityUseCase,
    private val deleteActivityUseCase: DeleteActivityUseCase,
    private val routineCompletionStore: RoutineCompletionStore,
    private val notificationRepository: NotificationRepository,
    private val homeWelcomeStore: HomeWelcomeStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var cachedWeightKg: Double? = null
    private var welcomeChecked = false

    init {
        viewModelScope.launch {
            authRepository.observeCurrentUser().collect { user ->
                _uiState.update { it.copy(user = user) }
            }
        }
        viewModelScope.launch {
            notificationRepository.observeUnreadCount().collect { count ->
                _uiState.update { it.copy(unreadNotifications = count) }
            }
        }
        // Populate the badge from the server; the cache renders meanwhile.
        viewModelScope.launch { notificationRepository.refresh() }
    }

    fun reload() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isRoutineLoading = true, failure = null, routineActionError = null) }
            val date = GoalDates.today()
            val dayOfWeek = GoalDates.todayDayOfWeek()
            val doneEntries = routineCompletionStore.doneEntriesForDate(date)

            when (val profile = authRepository.getProfile()) {
                is Outcome.Success -> cachedWeightKg = profile.value?.weight?.takeIf { it > 0 }
                is Outcome.Failure -> Unit
            }

            when (val outcome = getDailyCaloriesUseCase(date)) {
                is Outcome.Success -> {
                    _uiState.update { it.copy(isLoading = false, summary = outcome.value, completedRoutineLogIds = doneEntries) }
                    maybeEmitWelcome(outcome.value)
                }
                is Outcome.Failure -> _uiState.update { it.copy(isLoading = false, failure = outcome.failure, completedRoutineLogIds = doneEntries) }
            }

            when (val outcome = getRoutineItemsUseCase(dayOfWeek)) {
                is Outcome.Success -> _uiState.update { it.copy(isRoutineLoading = false, routineItems = outcome.value) }
                is Outcome.Failure -> _uiState.update { it.copy(isRoutineLoading = false, routineActionError = outcome.failure) }
            }
        }
    }

    /**
     * Builds the once-a-day welcome summary from the sorted goals.
     *
     * Checked only on the first successful load of this process; the date is
     * persisted so relaunching the app the same day stays quiet.
     */
    private fun maybeEmitWelcome(summary: DailyCalorieSummary) {
        if (welcomeChecked) return
        welcomeChecked = true

        val goal = summary.goals.sortedBy { it.targetCalories }.firstOrNull()?.targetCalories
        val burned = summary.totalCaloriesBurned
        val toast = when {
            goal == null || goal <= 0 -> HomeWelcomeToast.NoGoal
            burned >= goal -> HomeWelcomeToast.GoalMet
            else -> HomeWelcomeToast.Remaining(kcalLeft = goal - burned)
        }

        viewModelScope.launch {
            val today = GoalDates.today()
            if (homeWelcomeStore.lastShownDate() == today) return@launch
            homeWelcomeStore.markShown(today)
            _uiState.update { it.copy(welcomeToast = toast) }
        }
    }

    /** The route has shown the welcome pill; do not show it again. */
    fun consumeWelcomeToast() {
        _uiState.update { it.copy(welcomeToast = null) }
    }

    fun onRoutineClick(item: RoutineItem) {        _uiState.update {
            it.copy(selectedRoutineId = if (it.selectedRoutineId == item.id) null else item.id)
        }
    }

    fun undoRoutineDone(item: RoutineItem) {
        if (_uiState.value.completingRoutineId != null) return
        val activityLogId = _uiState.value.completedRoutineLogIds[item.id] ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(completingRoutineId = item.id, routineActionError = null) }
            when (val result = deleteActivityUseCase(activityLogId)) {
                is Outcome.Success -> {
                    val date = GoalDates.today()
                    routineCompletionStore.removeDone(date, item.id)
                    _uiState.update {
                        it.copy(
                            completingRoutineId = null,
                            selectedRoutineId = null,
                            completedRoutineLogIds = it.completedRoutineLogIds - item.id,
                        )
                    }
                    when (val summary = getDailyCaloriesUseCase(date)) {
                        is Outcome.Success -> _uiState.update { it.copy(summary = summary.value) }
                        is Outcome.Failure -> Unit
                    }
                }
                is Outcome.Failure -> _uiState.update {
                    it.copy(completingRoutineId = null, routineActionError = result.failure)
                }
            }
        }
    }

    fun dismissRoutineAction() {
        _uiState.update { it.copy(selectedRoutineId = null) }
    }

    fun markRoutineDone(item: RoutineItem) {
        if (_uiState.value.completingRoutineId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(completingRoutineId = item.id, routineActionError = null) }
            val request = NewActivityLog(
                activityDate = GoalDates.today(),
                activityType = item.activityType,
                title = item.title,
                durationMinutes = item.durationMinutes,
                intensity = null,
                metadata = item.metadata,
            )
            when (val result = createActivityUseCase(request)) {
                is Outcome.Success -> {
                    val activityId = result.value.id
                    val date = GoalDates.today()
                    routineCompletionStore.markDone(date, item.id, activityId)
                    _uiState.update {
                        it.copy(
                            completingRoutineId = null,
                            selectedRoutineId = null,
                            completedRoutineLogIds = it.completedRoutineLogIds + (item.id to activityId),
                        )
                    }
                    // refresh summary so calories/progress update
                    when (val summary = getDailyCaloriesUseCase(date)) {
                        is Outcome.Success -> _uiState.update { it.copy(summary = summary.value) }
                        is Outcome.Failure -> Unit
                    }
                }
                is Outcome.Failure -> _uiState.update {
                    it.copy(completingRoutineId = null, routineActionError = result.failure)
                }
            }
        }
    }

    fun addRoutineForActivity(type: ActivityType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRoutineLoading = true, routineActionError = null) }
            val state = _uiState.value
            val weightKg = cachedWeightKg ?: 70.0
            val targetTotal = (state.primaryGoal?.targetCalories ?: 500).coerceAtLeast(200)
            val splitCount = (state.routineItems.size + 1).coerceAtLeast(1)
            val targetPerItem = targetTotal.toDouble() / splitCount
            val met = defaultMet(type)
            val duration = ceil((targetPerItem * 60.0) / (met * weightKg)).toInt().coerceIn(10, 120)
            val item = NewRoutineItem(
                dayOfWeek = GoalDates.todayDayOfWeek(),
                activityType = type,
                title = defaultTitle(type),
                durationMinutes = duration,
                intensity = null,
                metadata = defaultMetadata(type, duration),
            )
            when (val result = createRoutineItemUseCase(item)) {
                is Outcome.Success -> _uiState.update {
                    it.copy(isRoutineLoading = false, routineItems = it.routineItems + result.value)
                }
                is Outcome.Failure -> _uiState.update { it.copy(isRoutineLoading = false, routineActionError = result.failure) }
            }
        }
    }

    private fun defaultTitle(type: ActivityType): String = when (type) {
        ActivityType.Walking -> "Walking"
        ActivityType.Running -> "Running"
        ActivityType.Cycling -> "Cycling"
        ActivityType.Swimming -> "Swimming"
        ActivityType.StrengthTraining -> "Weight lifting"
        ActivityType.Hiit -> "HIIT"
        ActivityType.JumpRope -> "Jump rope"
        ActivityType.Rowing -> "Rowing"
        ActivityType.Elliptical -> "Elliptical"
        ActivityType.Yoga -> "Yoga"
    }

    private fun defaultIntensity(type: ActivityType): ActivityIntensity? = when (type) {
        ActivityType.StrengthTraining, ActivityType.Yoga -> ActivityIntensity.Medium
        else -> ActivityIntensity.Medium
    }

    /** Approx MET used for auto-calibration (moderate/default tier). */
    private fun defaultMet(type: ActivityType): Double = when (type) {
        ActivityType.Walking -> 3.5
        ActivityType.Running -> 9.0
        ActivityType.Cycling -> 6.8
        ActivityType.Swimming -> 7.0
        ActivityType.StrengthTraining -> 5.0
        ActivityType.Hiit -> 8.0
        ActivityType.JumpRope -> 11.8
        ActivityType.Rowing -> 7.0
        ActivityType.Elliptical -> 5.0
        ActivityType.Yoga -> 3.0
    }

    /** Predefined metadata so "mark done" logs with real inputs. */
    private fun defaultMetadata(type: ActivityType, durationMinutes: Int): Map<String, String>? = when (type) {
        ActivityType.Walking -> mapOf("distance_km" to fmt(durationMinutes * 0.08), "avg_speed_kmh" to "4.8")
        ActivityType.Running -> mapOf("distance_km" to fmt(durationMinutes * 0.15), "avg_speed_kmh" to "9.0")
        ActivityType.Cycling -> mapOf("distance_km" to fmt(durationMinutes * 0.33), "avg_speed_kmh" to "20.0")
        ActivityType.Swimming -> mapOf("laps" to max(10, durationMinutes).toString(), "pool_length_m" to "25", "stroke_type" to "freestyle")
        ActivityType.StrengthTraining -> mapOf("total_sets" to "5", "total_reps" to "40", "total_volume_kg" to "1200", "intensity" to "moderate")
        ActivityType.Hiit -> mapOf("rounds" to max(6, durationMinutes / 3).toString(), "work_seconds" to "40", "rest_seconds" to "20")
        ActivityType.JumpRope -> mapOf("jumps_count" to (durationMinutes * 100).toString())
        ActivityType.Rowing -> mapOf("distance_m" to (durationMinutes * 200).toString(), "strokes_per_min" to "24")
        ActivityType.Elliptical -> mapOf("resistance_level" to "5", "steps_per_min" to "120")
        ActivityType.Yoga -> mapOf("style" to "hatha")
    }

    private fun fmt(value: Double): String = if (value % 1.0 == 0.0) value.toInt().toString() else String.format(java.util.Locale.US, "%.1f", value)

    companion object {
        fun factory(
            authRepository: AuthRepository,
            getDailyCaloriesUseCase: GetDailyCaloriesUseCase,
            getRoutineItemsUseCase: GetRoutineItemsUseCase,
            createRoutineItemUseCase: CreateRoutineItemUseCase,
            createActivityUseCase: CreateActivityUseCase,
            deleteActivityUseCase: DeleteActivityUseCase,
            routineCompletionStore: RoutineCompletionStore,
            notificationRepository: NotificationRepository,
            homeWelcomeStore: HomeWelcomeStore,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HomeViewModel(
                    authRepository,
                    getDailyCaloriesUseCase,
                    getRoutineItemsUseCase,
                    createRoutineItemUseCase,
                    createActivityUseCase,
                    deleteActivityUseCase,
                    routineCompletionStore,
                    notificationRepository,
                    homeWelcomeStore,
                ) as T
        }
    }
}
