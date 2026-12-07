package com.example.fitnessapp.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class NotificationsViewModel(
    private val notificationRepository: NotificationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        // The cache renders immediately; the refresh only adds what is new.
        viewModelScope.launch {
            notificationRepository.observeNotifications().collect { notifications ->
                _uiState.update { it.copy(notifications = notifications) }
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, failure = null) }
            when (val outcome = notificationRepository.refresh()) {
                is Outcome.Success -> _uiState.update { it.copy(isLoading = false) }
                is Outcome.Failure -> _uiState.update {
                    it.copy(isLoading = false, failure = outcome.failure)
                }
            }
        }
    }

    fun markRead(id: Long) {
        if (id in _uiState.value.markingIds) return
        viewModelScope.launch {
            _uiState.update { it.copy(markingIds = it.markingIds + id, failure = null) }
            val outcome = notificationRepository.markRead(id)
            _uiState.update { state ->
                state.copy(
                    markingIds = state.markingIds - id,
                    failure = (outcome as? Outcome.Failure)?.failure,
                )
            }
        }
    }

    /**
     * A row scrolled into view is marked read automatically, the way social
     * apps clear their badge. Read rows and in-flight ones are ignored.
     */
    fun onNotificationVisible(id: Long) {
        val notification = _uiState.value.notifications.firstOrNull { it.id == id } ?: return
        if (notification.isRead || id in _uiState.value.markingIds) return
        markRead(id)
    }

    fun markAllRead() {
        if (_uiState.value.isMarkingAll) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMarkingAll = true, failure = null) }
            val outcome = notificationRepository.markAllRead()
            _uiState.update {
                it.copy(
                    isMarkingAll = false,
                    failure = (outcome as? Outcome.Failure)?.failure,
                )
            }
        }
    }

    companion object {
        fun factory(notificationRepository: NotificationRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    NotificationsViewModel(notificationRepository) as T
            }
    }
}
