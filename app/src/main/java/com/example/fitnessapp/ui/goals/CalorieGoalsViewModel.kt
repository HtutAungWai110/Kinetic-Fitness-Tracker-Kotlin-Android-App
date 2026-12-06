package com.example.fitnessapp.ui.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.CalorieGoalType
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.usecase.CreateCalorieGoalUseCase
import com.example.fitnessapp.domain.usecase.DeleteCalorieGoalUseCase
import com.example.fitnessapp.domain.usecase.GetCalorieGoalsUseCase
import com.example.fitnessapp.domain.usecase.UpdateCalorieGoalUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State holder for the Calorie Goals page.
 *
 * Reads the user for the account pill, lists the goal rules, and drives the
 * create/edit sheet. Editing uses PUT /api/goals/{id}; if the goal scope
 * (type/day/date) changes it falls back to create-then-delete because the
 * backend update endpoint only accepts target/effective dates.
 */
internal class CalorieGoalsViewModel(
    private val getCalorieGoalsUseCase: GetCalorieGoalsUseCase,
    private val createCalorieGoalUseCase: CreateCalorieGoalUseCase,
    private val updateCalorieGoalUseCase: UpdateCalorieGoalUseCase,
    private val deleteCalorieGoalUseCase: DeleteCalorieGoalUseCase,
    authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalorieGoalsUiState())
    val uiState: StateFlow<CalorieGoalsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            authRepository.observeCurrentUser().collect { user ->
                _uiState.update { it.copy(user = user) }
            }
        }
        reload()
    }

    fun onEvent(event: CalorieGoalsEvent) {
        when (event) {
            CalorieGoalsEvent.Reload -> reload()
            CalorieGoalsEvent.OpenCreate -> _uiState.update {
                it.copy(editor = GoalEditorState())
            }

            is CalorieGoalsEvent.OpenEdit -> _uiState.update {
                it.copy(editor = event.goal.toEditorState())
            }

            CalorieGoalsEvent.CloseEditor -> _uiState.update {
                it.copy(editor = null, deleteCandidate = null)
            }

            is CalorieGoalsEvent.TypeChanged -> updateEditor {
                it.copy(type = event.type, failure = null)
            }

            is CalorieGoalsEvent.DayChanged -> updateEditor {
                it.copy(dayOfWeek = event.dayOfWeek, failure = null)
            }

            is CalorieGoalsEvent.SpecificDateChanged -> updateEditor {
                it.copy(specificDate = event.date, failure = null)
            }

            is CalorieGoalsEvent.TargetChanged -> updateEditor {
                it.copy(calorieTarget = event.value, failure = null)
            }

            is CalorieGoalsEvent.EffectiveFromChanged -> updateEditor {
                it.copy(effectiveFrom = event.date, failure = null)
            }

            CalorieGoalsEvent.Save -> save()
            CalorieGoalsEvent.RequestDelete -> _uiState.update { state ->
                val id = state.editor?.goalId
                state.copy(
                    deleteCandidate = state.goals.firstOrNull { it.id == id },
                )
            }

            CalorieGoalsEvent.CancelDelete -> _uiState.update {
                it.copy(deleteCandidate = null)
            }

            CalorieGoalsEvent.ConfirmDelete -> confirmDelete()
        }
    }

    private fun reload() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, failure = null) }
            when (val outcome = getCalorieGoalsUseCase()) {
                is Outcome.Success -> _uiState.update {
                    it.copy(isLoading = false, goals = outcome.value.sortedForDisplay())
                }

                is Outcome.Failure -> _uiState.update {
                    it.copy(isLoading = false, failure = outcome.failure)
                }
            }
        }
    }

    private fun save() {
        val editor = _uiState.value.editor ?: return
        if (editor.isBusy) return

        viewModelScope.launch {
            updateEditor { it.copy(isSaving = true, failure = null) }

            val existing = editor.goalId?.let { id -> _uiState.value.goals.firstOrNull { it.id == id } }
            val scopeChanged = existing != null && (
                existing.type != editor.type ||
                    (editor.type == CalorieGoalType.Weekday && existing.dayOfWeek != editor.dayOfWeek) ||
                    (editor.type == CalorieGoalType.SpecificDate && existing.specificDate != editor.specificDate)
                )

            val outcome = when {
                editor.goalId == null -> createCalorieGoalUseCase(
                    type = editor.type,
                    dayOfWeek = editor.dayOfWeek.takeIf { editor.type == CalorieGoalType.Weekday },
                    specificDate = editor.specificDate
                        .takeIf { editor.type == CalorieGoalType.SpecificDate },
                    calorieTarget = editor.calorieTarget,
                    effectiveFrom = editor.effectiveFrom,
                )

                scopeChanged -> createCalorieGoalUseCase(
                    type = editor.type,
                    dayOfWeek = editor.dayOfWeek.takeIf { editor.type == CalorieGoalType.Weekday },
                    specificDate = editor.specificDate
                        .takeIf { editor.type == CalorieGoalType.SpecificDate },
                    calorieTarget = editor.calorieTarget,
                    effectiveFrom = editor.effectiveFrom,
                )

                else -> updateCalorieGoalUseCase(
                    id = editor.goalId,
                    calorieTarget = editor.calorieTarget,
                    effectiveFrom = editor.effectiveFrom,
                )
            }

            when (outcome) {
                is Outcome.Failure -> updateEditor {
                    it.copy(isSaving = false, failure = outcome.failure)
                }

                is Outcome.Success -> {
                    // Scope changes are not supported by PUT; replace only in that case.
                    if (scopeChanged && existing != null) {
                        deleteCalorieGoalUseCase(existing.id)
                    }
                    _uiState.update { it.copy(editor = null, deleteCandidate = null) }
                    reload()
                }
            }
        }
    }

    private fun confirmDelete() {
        val goal = _uiState.value.deleteCandidate ?: return
        if (_uiState.value.editor?.isBusy == true) return

        viewModelScope.launch {
            updateEditor { it.copy(isDeleting = true, failure = null) }

            when (val outcome = deleteCalorieGoalUseCase(goal.id)) {
                is Outcome.Failure -> {
                    _uiState.update {
                        it.copy(
                            deleteCandidate = null,
                            editor = it.editor?.copy(
                                isDeleting = false,
                                failure = outcome.failure,
                            ),
                        )
                    }
                }

                is Outcome.Success -> {
                    _uiState.update { it.copy(editor = null, deleteCandidate = null) }
                    reload()
                }
            }
        }
    }

    private fun updateEditor(transform: (GoalEditorState) -> GoalEditorState) {
        _uiState.update { state ->
            val editor = state.editor ?: return@update state
            state.copy(editor = transform(editor))
        }
    }

    private fun CalorieGoal.toEditorState(): GoalEditorState = GoalEditorState(
        goalId = id,
        type = type,
        dayOfWeek = dayOfWeek ?: GoalDates.todayDayOfWeek(),
        specificDate = specificDate ?: GoalDates.today(),
        calorieTarget = calorieTarget.toString(),
        effectiveFrom = effectiveFrom,
    )

    /** Specific-date rules first, then weekdays, then the everyday default. */
    private fun List<CalorieGoal>.sortedForDisplay(): List<CalorieGoal> =
        sortedWith(
            compareBy<CalorieGoal> { it.type.precedence() }
                .thenBy { it.specificDate ?: "" }
                .thenBy { it.dayOfWeek ?: -1 }
                .thenBy { it.calorieTarget },
        )

    private fun CalorieGoalType.precedence(): Int = when (this) {
        CalorieGoalType.SpecificDate -> 0
        CalorieGoalType.Weekday -> 1
        CalorieGoalType.Default -> 2
    }

    companion object {
        fun factory(
            getCalorieGoalsUseCase: GetCalorieGoalsUseCase,
            createCalorieGoalUseCase: CreateCalorieGoalUseCase,
            updateCalorieGoalUseCase: UpdateCalorieGoalUseCase,
            deleteCalorieGoalUseCase: DeleteCalorieGoalUseCase,
            authRepository: AuthRepository,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    CalorieGoalsViewModel(
                        getCalorieGoalsUseCase = getCalorieGoalsUseCase,
                        createCalorieGoalUseCase = createCalorieGoalUseCase,
                        updateCalorieGoalUseCase = updateCalorieGoalUseCase,
                        deleteCalorieGoalUseCase = deleteCalorieGoalUseCase,
                        authRepository = authRepository,
                    ) as T
            }
    }
}
