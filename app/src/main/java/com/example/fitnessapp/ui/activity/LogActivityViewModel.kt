package com.example.fitnessapp.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.ActivityIntensity
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.NewActivityLog
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.usecase.CreateActivityUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal class LogActivityViewModel(
    private val createActivityUseCase: CreateActivityUseCase,
    initialType: ActivityType,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LogActivityUiState(
            activityType = initialType,
            title = defaultTitle(initialType),
        ),
    )
    val uiState: StateFlow<LogActivityUiState> = _uiState.asStateFlow()

    fun onEvent(event: LogActivityEvent) {
        when (event) {
            is LogActivityEvent.TitleChanged -> _uiState.update { it.copy(title = event.value, failure = null) }
            is LogActivityEvent.DurationChanged -> _uiState.update { it.copy(durationMinutes = event.value.filter(Char::isDigit).take(4), failure = null) }
            is LogActivityEvent.IntensitySelected -> _uiState.update { it.copy(intensity = event.value, failure = null) }
            is LogActivityEvent.DistanceChanged -> _uiState.update { it.copy(distance = event.value.cleanDecimal(), failure = null) }
            is LogActivityEvent.DistanceUnitChanged -> _uiState.update { it.copy(distanceUnit = event.value) }
            is LogActivityEvent.SpeedChanged -> _uiState.update { it.copy(speed = event.value.cleanDecimal(), failure = null) }
            is LogActivityEvent.SpeedUnitChanged -> _uiState.update { it.copy(speedUnit = event.value) }
            is LogActivityEvent.LapsChanged -> _uiState.update { it.copy(laps = event.value.filter(Char::isDigit).take(4)) }
            is LogActivityEvent.PoolLengthChanged -> _uiState.update { it.copy(poolLengthM = event.value.cleanDecimal()) }
            is LogActivityEvent.StrokeChanged -> _uiState.update { it.copy(stroke = event.value) }
            is LogActivityEvent.SetsChanged -> _uiState.update { it.copy(sets = event.value.filter(Char::isDigit).take(3)) }
            is LogActivityEvent.RepsPerSetChanged -> _uiState.update { it.copy(repsPerSet = event.value.filter(Char::isDigit).take(4)) }
            is LogActivityEvent.WeightPerRepChanged -> _uiState.update { it.copy(weightPerRep = event.value.cleanDecimal()) }
            is LogActivityEvent.WeightUnitChanged -> _uiState.update { it.copy(weightUnit = event.value) }
            is LogActivityEvent.RoundsChanged -> _uiState.update { it.copy(rounds = event.value.filter(Char::isDigit).take(3)) }
            is LogActivityEvent.WorkSecondsChanged -> _uiState.update { it.copy(workSeconds = event.value.filter(Char::isDigit).take(4)) }
            is LogActivityEvent.RestSecondsChanged -> _uiState.update { it.copy(restSeconds = event.value.filter(Char::isDigit).take(4)) }
            is LogActivityEvent.JumpCountChanged -> _uiState.update { it.copy(jumpCount = event.value.filter(Char::isDigit).take(6)) }
            is LogActivityEvent.RowingDistanceChanged -> _uiState.update { it.copy(rowingDistanceM = event.value.cleanDecimal()) }
            is LogActivityEvent.StrokesPerMinChanged -> _uiState.update { it.copy(strokesPerMin = event.value.filter(Char::isDigit).take(3)) }
            is LogActivityEvent.ResistanceLevelChanged -> _uiState.update { it.copy(resistanceLevel = event.value.filter(Char::isDigit).take(2)) }
            is LogActivityEvent.StepsPerMinChanged -> _uiState.update { it.copy(stepsPerMin = event.value.filter(Char::isDigit).take(3)) }
            is LogActivityEvent.YogaStyleChanged -> _uiState.update { it.copy(yogaStyle = event.value) }
            LogActivityEvent.Submit -> submit()
            LogActivityEvent.DismissMessage -> _uiState.update { it.copy(failure = null, logged = null) }
        }
    }

    private fun submit() {
        val state = _uiState.value
        val minutes = state.durationMinutes.toIntOrNull()
        if (minutes == null || minutes <= 0) {
            _uiState.update { it.copy(failure = AuthFailure.Unexpected(null)) }
            return
        }
        val title = state.title.trim().ifBlank { defaultTitle(state.activityType) }
        val metadata = buildMetadata(state)

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, failure = null) }
            when (
                val result = createActivityUseCase(
                    NewActivityLog(
                        activityDate = GoalDates.today(),
                        activityType = state.activityType,
                        title = title,
                        durationMinutes = minutes,
                        intensity = null,
                        metadata = metadata.ifEmpty { null },
                    ),
                )
            ) {
                is Outcome.Success -> _uiState.update { it.copy(isSubmitting = false, logged = result.value) }
                is Outcome.Failure -> _uiState.update { it.copy(isSubmitting = false, failure = result.failure) }
            }
        }
    }

    /**
     * Maps trainer-facing inputs to the backend metadata schema.
     * Speed/distance are converted to the units the calorie engine expects.
     */
    private fun buildMetadata(state: LogActivityUiState): Map<String, String> = buildMap {
        fun putNum(key: String, raw: String) {
            val v = raw.toDoubleOrNull() ?: return
            if (v > 0) put(key, trimNum(v))
        }

        when (state.activityType) {
            ActivityType.Walking, ActivityType.Running -> {
                val km = state.distance.toDoubleOrNull()?.let { it * state.distanceUnit.toKmFactor }
                if (km != null && km > 0) put("distance_km", trimNum(km))
                val speed = state.speed.toDoubleOrNull()?.let { it * state.speedUnit.toKmhFactor }
                if (speed != null && speed > 0) put("avg_speed_kmh", trimNum(speed))
            }

            ActivityType.Cycling -> {
                val km = state.distance.toDoubleOrNull()?.let { it * state.distanceUnit.toKmFactor }
                if (km != null && km > 0) put("distance_km", trimNum(km))
                val speed = state.speed.toDoubleOrNull()?.let { it * state.speedUnit.toKmhFactor }
                if (speed != null && speed > 0) put("avg_speed_kmh", trimNum(speed))
            }

            ActivityType.Swimming -> {
                putNum("laps", state.laps)
                putNum("pool_length_m", state.poolLengthM)
                if (state.stroke.isNotBlank()) put("stroke_type", state.stroke)
            }

            ActivityType.StrengthTraining -> {
                val sets = state.sets.toIntOrNull()
                val reps = state.repsPerSet.toIntOrNull()
                val weight = state.weightPerRep.toDoubleOrNull()
                if (sets != null && sets > 0) put("total_sets", sets.toString())
                if (sets != null && reps != null && sets > 0 && reps > 0) {
                    put("total_reps", (sets * reps).toString())
                }
                if (sets != null && reps != null && weight != null && sets > 0 && reps > 0 && weight > 0) {
                    val kg = weight * state.weightUnit.toKgFactor
                    put("total_volume_kg", trimNum(sets * reps * kg))
                }
                // trainer-facing effort hint for the engine (backend expects light/moderate/vigorous)
                put("intensity", when (state.intensity) {
                    ActivityIntensity.Low -> "light"
                    ActivityIntensity.Medium -> "moderate"
                    ActivityIntensity.High -> "vigorous"
                })
            }

            ActivityType.Hiit -> {
                putNum("rounds", state.rounds)
                putNum("work_seconds", state.workSeconds)
                putNum("rest_seconds", state.restSeconds)
            }

            ActivityType.JumpRope -> {
                putNum("jumps_count", state.jumpCount)
            }

            ActivityType.Rowing -> {
                putNum("distance_m", state.rowingDistanceM)
                putNum("strokes_per_min", state.strokesPerMin)
            }

            ActivityType.Elliptical -> {
                putNum("resistance_level", state.resistanceLevel)
                putNum("steps_per_min", state.stepsPerMin)
            }

            ActivityType.Yoga -> {
                if (state.yogaStyle.isNotBlank()) put("style", state.yogaStyle)
            }
        }
    }

    private fun String.cleanDecimal(): String {
        val filtered = filter { it.isDigit() || it == '.' }
        val dot = filtered.indexOf('.')
        return if (dot == -1) filtered.take(6) else (filtered.substring(0, dot + 1) + filtered.substring(dot + 1).replace(".", "")).take(8)
    }

    private fun trimNum(value: Double): String {
        val rounded = (value * 100.0).roundToInt() / 100.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }

    companion object {
        fun defaultTitle(type: ActivityType): String = when (type) {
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

        fun factory(
            createActivityUseCase: CreateActivityUseCase,
            initialType: ActivityType,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                LogActivityViewModel(createActivityUseCase, initialType) as T
        }
    }
}
