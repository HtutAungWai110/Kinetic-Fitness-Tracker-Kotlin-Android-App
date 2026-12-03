package com.example.fitnessapp.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthField
import com.example.fitnessapp.domain.model.FieldError

@Composable
internal fun FieldError.message(): String = when (this) {
    FieldError.Required -> stringResource(R.string.error_field_required)
    FieldError.TooLong -> stringResource(R.string.error_name_too_long)
    FieldError.InvalidEmail -> stringResource(R.string.error_email_invalid)
    FieldError.PasswordTooShort -> stringResource(R.string.error_password_too_short)
    FieldError.PasswordNeedsMixedCase -> stringResource(R.string.error_password_mixed_case)
    FieldError.PasswordNeedsNumber -> stringResource(R.string.error_password_number)
    FieldError.PasswordsDoNotMatch -> stringResource(R.string.error_passwords_do_not_match)
}

@Composable
internal fun AuthFailure.bannerMessage(): String = when (this) {
    AuthFailure.Network -> stringResource(R.string.error_network)
    AuthFailure.Unauthenticated -> stringResource(R.string.error_session_expired)
    is AuthFailure.EmailNotVerified -> message?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.error_email_not_verified)

    is AuthFailure.InvalidInput -> stringResource(R.string.error_fix_fields)
    is AuthFailure.Rejected -> general?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.error_fix_fields)

    is AuthFailure.Unexpected -> message?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.error_unexpected)
}

/** Server-side field messages are already human text; local ones come from [FieldError]. */
@Composable
internal fun AuthFailure.fieldMessage(field: AuthField): String? = when (this) {
    is AuthFailure.InvalidInput -> errors[field]?.message()
    is AuthFailure.Rejected -> messages[field]
    else -> null
}
