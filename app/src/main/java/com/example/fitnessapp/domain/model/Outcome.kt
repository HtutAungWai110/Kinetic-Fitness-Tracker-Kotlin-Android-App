package com.example.fitnessapp.domain.model

/**
 * The result of an operation that can fail in a way the UI has to describe.
 *
 * A plain `Result` would force the UI to interpret exception types. This
 * hierarchy names the failures once, in domain terms, so ViewModels only have to
 * choose a message.
 */
sealed interface Outcome<out T> {
    data class Success<out T>(val value: T) : Outcome<T>

    data class Failure(val failure: AuthFailure) : Outcome<Nothing>
}
