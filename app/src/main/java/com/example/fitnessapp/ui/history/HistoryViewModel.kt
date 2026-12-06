package com.example.fitnessapp.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.data.local.RoutineCompletionStore
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.usecase.DeleteActivityUseCase
import com.example.fitnessapp.domain.usecase.GetDailyCaloriesUseCase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class HistoryViewModel(
    private val getDailyCaloriesUseCase: GetDailyCaloriesUseCase,
    private val deleteActivityUseCase: DeleteActivityUseCase,
    private val routineCompletionStore: RoutineCompletionStore,
) : ViewModel() {

    private val maxDate: String = GoalDates.today()

    private val _uiState = MutableStateFlow(HistoryUiState(selectedDate = maxDate))
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onEvent(event: HistoryEvent) {
        when (event) {
            HistoryEvent.PreviousDay -> moveDay(-1)
            HistoryEvent.NextDay -> moveDay(1)
            HistoryEvent.Retry -> load()
            is HistoryEvent.SelectActivity -> _uiState.update {
                it.copy(selectedActivityId = if (it.selectedActivityId == event.activityId) null else event.activityId)
            }
            HistoryEvent.DismissAction -> _uiState.update { it.copy(selectedActivityId = null, actionError = null) }
            is HistoryEvent.DeleteActivity -> deleteActivity(event.activityId)
        }
    }

    private fun moveDay(delta: Int) {
        val next = addDays(_uiState.value.selectedDate, delta) ?: return
        if (next > maxDate) return
        _uiState.update { it.copy(selectedDate = next, selectedActivityId = null, actionError = null) }
        load()
    }

    private fun load() {
        val date = _uiState.value.selectedDate
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, failure = null) }
            when (val result = getDailyCaloriesUseCase(date)) {
                is Outcome.Success -> _uiState.update {
                    it.copy(isLoading = false, summary = result.value, failure = null)
                }
                is Outcome.Failure -> _uiState.update {
                    it.copy(isLoading = false, failure = result.failure)
                }
            }
        }
    }

    private fun deleteActivity(activityId: Long) {
        if (_uiState.value.deletingActivityId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(deletingActivityId = activityId, actionError = null) }
            when (val result = deleteActivityUseCase(activityId)) {
                is Outcome.Success -> {
                    routineCompletionStore.removeByActivityLogId(_uiState.value.selectedDate, activityId)
                    _uiState.update { it.copy(deletingActivityId = null, selectedActivityId = null) }
                    load()
                }
                is Outcome.Failure -> _uiState.update {
                    it.copy(deletingActivityId = null, actionError = result.failure)
                }
            }
        }
    }

    private fun addDays(isoDate: String, delta: Int): String? {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getDefault()
        }
        val parsed = runCatching { format.parse(isoDate) }.getOrNull() ?: return null
        val cal = Calendar.getInstance().apply { time = parsed }
        cal.add(Calendar.DAY_OF_YEAR, delta)
        return format.format(cal.time)
    }

    companion object {
        fun factory(
            getDailyCaloriesUseCase: GetDailyCaloriesUseCase,
            deleteActivityUseCase: DeleteActivityUseCase,
            routineCompletionStore: RoutineCompletionStore,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HistoryViewModel(getDailyCaloriesUseCase, deleteActivityUseCase, routineCompletionStore) as T
        }
    }
}

