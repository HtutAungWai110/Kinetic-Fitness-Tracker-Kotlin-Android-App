package com.example.fitnessapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.repository.NotificationRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Loads the signed-in user and their `/api/profile` record.
 *
 * The repository writes a successful fetch back onto the current user, so the
 * screen reads the profile from [ProfileUiState.user] and there is no second copy
 * to keep in sync. A failed fetch keeps whatever profile the session already had
 * and surfaces the failure instead of blanking the page.
 */
internal class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val notificationRepository: NotificationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ProfileEffect>(Channel.BUFFERED)
    val effects: Flow<ProfileEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            authRepository.observeCurrentUser().collect { user ->
                // Keep the last values on screen while signing out: the session
                // is already gone, and blanking the page would flash empty data
                // in the frame before the route shows Login.
                _uiState.update { state ->
                    if (state.isLoggingOut) state else state.copy(user = user)
                }
            }
        }
    }

    /** Re-reads `/api/profile`. The route calls this every time the page is shown. */
    fun reload() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, failure = null) }
            when (val outcome = authRepository.getProfile()) {
                is Outcome.Success -> _uiState.update { it.copy(isLoading = false) }
                is Outcome.Failure -> _uiState.update {
                    it.copy(isLoading = false, failure = outcome.failure)
                }
            }
        }
    }

    /**
     * Signs the user out and tells the route to show Login.
     *
     * The repository revokes the token best-effort and always clears the local
     * session, so a slow or missing network cannot trap the user in the account.
     */
    fun logout() {
        if (_uiState.value.isLoggingOut) return
        // Set the guard before launching so a double tap cannot start two sign-outs.
        _uiState.update { it.copy(isLoggingOut = true) }

        viewModelScope.launch {
            notificationRepository.unregisterPushToken()
            authRepository.logout()
            notificationRepository.clearCache()
            _effects.send(ProfileEffect.LoggedOut)
        }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            notificationRepository: NotificationRepository,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ProfileViewModel(authRepository, notificationRepository) as T
            }
    }
}
