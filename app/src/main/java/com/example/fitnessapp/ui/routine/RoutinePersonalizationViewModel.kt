package com.example.fitnessapp.ui.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.ActivityIntensity
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.NewRoutineItem
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.RoutineItem
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.usecase.CreateRoutineItemUseCase
import com.example.fitnessapp.domain.usecase.DeleteRoutineItemUseCase
import com.example.fitnessapp.domain.usecase.GetDailyCaloriesUseCase
import com.example.fitnessapp.domain.usecase.GetRoutineItemsUseCase
import com.example.fitnessapp.domain.usecase.UpdateRoutineItemUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.roundToInt

internal class RoutinePersonalizationViewModel(
    private val authRepository: AuthRepository,
    private val getDailyCaloriesUseCase: GetDailyCaloriesUseCase,
    private val getRoutineItemsUseCase: GetRoutineItemsUseCase,
    private val createRoutineItemUseCase: CreateRoutineItemUseCase,
    private val updateRoutineItemUseCase: UpdateRoutineItemUseCase,
    private val deleteRoutineItemUseCase: DeleteRoutineItemUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutinePersonalizationUiState())
    val uiState: StateFlow<RoutinePersonalizationUiState> = _uiState.asStateFlow()

    init { load() }

    fun onEvent(event: RoutinePersonalizationEvent) {
        when (event) {
            is RoutinePersonalizationEvent.ToggleActivity -> toggle(event.type)
            is RoutinePersonalizationEvent.EditActivity -> _uiState.update { it.copy(editingType = event.type) }
            is RoutinePersonalizationEvent.TitleChanged -> updateDraft(event.type) { copy(title = event.value) }
            is RoutinePersonalizationEvent.DurationChanged -> updateDraft(event.type) { copy(durationMinutes = event.value.filter(Char::isDigit).take(4)) }
            is RoutinePersonalizationEvent.IntensityChanged -> updateDraft(event.type) { copy(intensity = event.value) }
            is RoutinePersonalizationEvent.DistanceChanged -> updateDraft(event.type) { copy(distance = cleanDecimal(event.value)) }
            is RoutinePersonalizationEvent.DistanceUnitChanged -> updateDraft(event.type) { copy(distanceUnit = event.value) }
            is RoutinePersonalizationEvent.SpeedChanged -> updateDraft(event.type) { copy(speed = cleanDecimal(event.value)) }
            is RoutinePersonalizationEvent.SpeedUnitChanged -> updateDraft(event.type) { copy(speedUnit = event.value) }
            is RoutinePersonalizationEvent.SetsChanged -> updateDraft(event.type) { copy(sets = event.value.filter(Char::isDigit).take(3)) }
            is RoutinePersonalizationEvent.RepsChanged -> updateDraft(event.type) { copy(repsPerSet = event.value.filter(Char::isDigit).take(4)) }
            is RoutinePersonalizationEvent.WeightChanged -> updateDraft(event.type) { copy(weightPerRep = cleanDecimal(event.value)) }
            is RoutinePersonalizationEvent.WeightUnitChanged -> updateDraft(event.type) { copy(weightUnit = event.value) }
            RoutinePersonalizationEvent.AutoConfigure -> autoConfigure()
            RoutinePersonalizationEvent.Save -> save()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, failure = null) }
            val date = GoalDates.today()
            val day = GoalDates.todayDayOfWeek()

            var weightKg = 70.0
            when (val profile = authRepository.getProfile()) {
                is Outcome.Success -> weightKg = profile.value?.weight?.takeIf { it > 0 } ?: 70.0
                is Outcome.Failure -> Unit
            }

            var goal = 0
            var burned = 0
            when (val summary = getDailyCaloriesUseCase(date)) {
                is Outcome.Success -> {
                    goal = summary.value.goals.minOfOrNull { it.targetCalories } ?: 0
                    burned = summary.value.totalCaloriesBurned
                }
                is Outcome.Failure -> Unit
            }

            when (val routines = getRoutineItemsUseCase(day)) {
                is Outcome.Success -> {
                    val existing = routines.value
                    _uiState.update { state ->
                        val drafts = state.drafts.map { draft ->
                            val found = existing.firstOrNull { it.activityType == draft.activityType }
                            if (found != null) draftFromRoutine(found, draft) else draft
                        }
                        state.copy(
                            drafts = drafts,
                            originalIds = existing.map { it.id }.toSet(),
                            isLoading = false,
                            goalCalories = goal,
                            burnedCalories = burned,
                            weightKg = weightKg,
                        )
                    }
                }
                is Outcome.Failure -> _uiState.update { it.copy(isLoading = false, failure = routines.failure) }
            }
        }
    }

    private fun toggle(type: ActivityType) {
        _uiState.update { state ->
            val targetTotal = state.goalCalories.takeIf { it > 0 } ?: DEFAULT_TARGET_CALORIES
            state.copy(drafts = state.drafts.map { d ->
                if (d.activityType != type) d else {
                    val selected = !d.selected
                    if (selected) {
                        val newCount = state.drafts.count { it.selected } + 1
                        autoCalibrated(d, state, targetTotal.toDouble() / newCount)
                    } else {
                        d.copy(selected = false)
                    }
                }
            })
        }
    }

    private fun autoConfigure() {
        _uiState.update { state ->
            val selected = state.drafts.filter { it.selected }
            if (selected.isEmpty()) return@update state
            val targetTotal = state.goalCalories.takeIf { it > 0 } ?: DEFAULT_TARGET_CALORIES
            val perItem = targetTotal.toDouble() / selected.size
            state.copy(drafts = state.drafts.map { d ->
                if (!d.selected) d else autoCalibrated(d.copy(selected = true), state, perItem)
            })
        }
    }

    private fun autoCalibrated(draft: RoutineDraft, state: RoutinePersonalizationUiState, targetCalories: Double? = null): RoutineDraft {
        val targetTotal = state.goalCalories.takeIf { it > 0 } ?: DEFAULT_TARGET_CALORIES
        val selectedCount = state.drafts.count { it.selected }.coerceAtLeast(1)
        val perItem = targetCalories ?: (targetTotal.toDouble() / selectedCount)
        val met = defaultMet(draft.activityType)
        val duration = ceil((perItem * 60.0) / (met * state.weightKg)).toInt().coerceIn(10, 120)
        return draft.copy(
            selected = true,
            durationMinutes = duration.toString(),
            intensity = draft.intensity,
            distance = when (draft.activityType) {
                ActivityType.Walking -> fmt(duration * 0.08)
                ActivityType.Running -> fmt(duration * 0.15)
                ActivityType.Cycling -> fmt(duration * 0.33)
                else -> draft.distance
            },
            speed = when (draft.activityType) {
                ActivityType.Walking -> "4.8"
                ActivityType.Running -> "9.0"
                ActivityType.Cycling -> "20.0"
                else -> draft.speed
            },
            sets = if (draft.activityType == ActivityType.StrengthTraining) draft.sets.ifBlank { "5" } else draft.sets,
            repsPerSet = if (draft.activityType == ActivityType.StrengthTraining) draft.repsPerSet.ifBlank { "8" } else draft.repsPerSet,
            weightPerRep = if (draft.activityType == ActivityType.StrengthTraining) draft.weightPerRep.ifBlank { "20" } else draft.weightPerRep,
        )
    }

    private fun save() {
        val state = _uiState.value
        if (state.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, failure = null, saved = false) }
            val selected = state.drafts.filter { it.selected }
            val selectedExistingIds = selected.mapNotNull { it.existingId }.toSet()
            val toDelete = state.originalIds - selectedExistingIds

            var failure: com.example.fitnessapp.domain.model.AuthFailure? = null
            for (id in toDelete) {
                when (val r = deleteRoutineItemUseCase(id)) {
                    is Outcome.Success -> Unit
                    is Outcome.Failure -> { failure = r.failure; break }
                }
            }

            val updatedDrafts = selected.toMutableList()
            if (failure == null) {
                for ((index, draft) in selected.withIndex()) {
                    val payload = draft.toNewRoutineItem(index)
                    val result = if (draft.existingId == null) {
                        createRoutineItemUseCase(payload)
                    } else {
                        updateRoutineItemUseCase(draft.existingId, payload)
                    }
                    when (result) {
                        is Outcome.Success -> updatedDrafts[index] = draft.copy(existingId = result.value.id, selected = true)
                        is Outcome.Failure -> { failure = result.failure; break }
                    }
                }
            }

            val mergedDrafts = _uiState.value.drafts.map { d ->
                updatedDrafts.firstOrNull { it.activityType == d.activityType } ?: d
            }
            if (failure != null) {
                _uiState.update { it.copy(isSaving = false, failure = failure, drafts = mergedDrafts) }
            } else {
                val newIds = updatedDrafts.mapNotNull { it.existingId }.toSet()
                _uiState.update { s ->
                    s.copy(
                        isSaving = false,
                        saved = true,
                        originalIds = newIds,
                        drafts = mergedDrafts.map { d ->
                            if (d.selected) d else d.copy(existingId = null)
                        },
                    )
                }
            }
        }
    }

    private fun updateDraft(type: ActivityType, transform: RoutineDraft.() -> RoutineDraft) {
        _uiState.update { state ->
            state.copy(drafts = state.drafts.map { if (it.activityType == type) it.transform() else it })
        }
    }

    private fun draftFromRoutine(item: RoutineItem, base: RoutineDraft): RoutineDraft {
        val m = item.metadata.orEmpty()
        return base.copy(
            existingId = item.id,
            selected = true,
            title = item.title,
            durationMinutes = item.durationMinutes.toString(),
            intensity = item.intensity ?: ActivityIntensity.Medium,
            distance = m["distance_km"] ?: "",
            speed = m["avg_speed_kmh"] ?: "",
            sets = m["total_sets"] ?: "",
            repsPerSet = when {
                m["total_reps"] != null && m["total_sets"] != null -> {
                    val reps = m["total_reps"]!!.toIntOrNull()
                    val sets = m["total_sets"]!!.toIntOrNull()
                    if (reps != null && sets != null && sets > 0) (reps / sets).toString() else ""
                }
                else -> ""
            },
            weightPerRep = when {
                m["total_volume_kg"] != null && m["total_reps"] != null -> {
                    val vol = m["total_volume_kg"]!!.toDoubleOrNull()
                    val reps = m["total_reps"]!!.toIntOrNull()
                    if (vol != null && reps != null && reps > 0) fmt(vol / reps) else ""
                }
                else -> ""
            },
        )
    }

    private fun RoutineDraft.toNewRoutineItem(sortOrder: Int): NewRoutineItem {
        val minutes = durationMinutes.toIntOrNull()?.coerceAtLeast(1) ?: 30
        val meta = buildMap {
            fun putNum(key: String, raw: String) { raw.toDoubleOrNull()?.takeIf { it > 0 }?.let { put(key, trimNum(it)) } }
            when (activityType) {
                ActivityType.Walking, ActivityType.Running, ActivityType.Cycling -> {
                    val km = distance.toDoubleOrNull()?.let { it * distanceUnit.toKmFactor }
                    if (km != null && km > 0) put("distance_km", trimNum(km))
                    val sp = speed.toDoubleOrNull()?.let { it * speedUnit.toKmhFactor }
                    if (sp != null && sp > 0) put("avg_speed_kmh", trimNum(sp))
                }
                ActivityType.Swimming -> {
                    putNum("laps", distance.ifBlank { "20" }); put("pool_length_m", "25"); put("stroke_type", "freestyle")
                }
                ActivityType.StrengthTraining -> {
                    val s = sets.toIntOrNull(); val r = repsPerSet.toIntOrNull(); val w = weightPerRep.toDoubleOrNull()
                    if (s != null && s > 0) put("total_sets", s.toString())
                    if (s != null && r != null && s > 0 && r > 0) put("total_reps", (s * r).toString())
                    if (s != null && r != null && w != null && s > 0 && r > 0 && w > 0) put("total_volume_kg", trimNum(s * r * w * weightUnit.toKgFactor))
                    put("intensity", when (intensity) { ActivityIntensity.Low -> "light"; ActivityIntensity.Medium -> "moderate"; ActivityIntensity.High -> "vigorous" })
                }
                ActivityType.Hiit -> { put("rounds", "8"); put("work_seconds", "40"); put("rest_seconds", "20") }
                ActivityType.JumpRope -> { put("jumps_count", (minutes * 100).toString()) }
                ActivityType.Rowing -> { put("distance_m", (minutes * 200).toString()); put("strokes_per_min", "24") }
                ActivityType.Elliptical -> { put("resistance_level", "5"); put("steps_per_min", "120") }
                ActivityType.Yoga -> { put("style", "hatha") }
            }
        }
        return NewRoutineItem(
            dayOfWeek = GoalDates.todayDayOfWeek(),
            activityType = activityType,
            title = title.ifBlank { defaultRoutineTitle(activityType) },
            durationMinutes = minutes,
            intensity = null,
            metadata = meta.ifEmpty { null },
        )
    }

    private fun cleanDecimal(value: String): String {
        val filtered = value.filter { it.isDigit() || it == '.' }
        val dot = filtered.indexOf('.')
        return if (dot == -1) filtered.take(6) else (filtered.substring(0, dot + 1) + filtered.substring(dot + 1).replace(".", "")).take(8)
    }
    private fun fmt(value: Double): String = if (value % 1.0 == 0.0) value.toInt().toString() else String.format(java.util.Locale.US, "%.1f", value)
    private fun trimNum(value: Double): String { val r = (value * 100.0).roundToInt() / 100.0; return if (r % 1.0 == 0.0) r.toInt().toString() else r.toString() }

    companion object {
        private const val DEFAULT_TARGET_CALORIES = 500

        fun factory(
            authRepository: AuthRepository,
            getDailyCaloriesUseCase: GetDailyCaloriesUseCase,
            getRoutineItemsUseCase: GetRoutineItemsUseCase,
            createRoutineItemUseCase: CreateRoutineItemUseCase,
            updateRoutineItemUseCase: UpdateRoutineItemUseCase,
            deleteRoutineItemUseCase: DeleteRoutineItemUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RoutinePersonalizationViewModel(authRepository, getDailyCaloriesUseCase, getRoutineItemsUseCase, createRoutineItemUseCase, updateRoutineItemUseCase, deleteRoutineItemUseCase) as T
        }
    }
}
