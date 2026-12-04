package com.example.fitnessapp.ui.profile

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.User

/**
 * The read-only profile page.
 *
 * [user] carries the name, email, avatar and the profile the server returned; a
 * fetch stores its result back on the current user, so one source of truth feeds
 * the whole screen.
 */
internal data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = true,
    val failure: AuthFailure? = null,
    val isLoggingOut: Boolean = false,
)

/** One-shot outcomes the route has to act on. */
internal sealed interface ProfileEffect {
    /** The session is over; the route must show Login and drop the back stack. */
    data object LoggedOut : ProfileEffect
}
