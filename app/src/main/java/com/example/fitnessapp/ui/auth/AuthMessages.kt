package com.example.fitnessapp.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthField
import com.example.fitnessapp.domain.model.FieldError
import com.example.fitnessapp.domain.model.GoalField
import com.example.fitnessapp.domain.model.GoalFieldError
import com.example.fitnessapp.domain.model.ProfileField
import com.example.fitnessapp.domain.model.ProfileFieldError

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
internal fun ProfileFieldError.message(): String = when (this) {
    ProfileFieldError.DateRequired -> stringResource(R.string.error_profile_date_required)
    ProfileFieldError.DateInvalid -> stringResource(R.string.error_profile_date_invalid)
    ProfileFieldError.DateInFuture -> stringResource(R.string.error_profile_date_future)
    ProfileFieldError.DateTooOld -> stringResource(R.string.error_profile_date_too_old)
    ProfileFieldError.HeightRequired -> stringResource(R.string.error_profile_height_required)
    ProfileFieldError.HeightInvalid -> stringResource(R.string.error_profile_height_invalid)
    ProfileFieldError.HeightOutOfRangeCm -> stringResource(R.string.error_profile_height_range_cm)
    ProfileFieldError.HeightOutOfRangeIn -> stringResource(R.string.error_profile_height_range_in)
    ProfileFieldError.WeightRequired -> stringResource(R.string.error_profile_weight_required)
    ProfileFieldError.WeightInvalid -> stringResource(R.string.error_profile_weight_invalid)
    ProfileFieldError.WeightOutOfRange -> stringResource(R.string.error_profile_weight_range)
}

@Composable
internal fun AuthFailure.bannerMessage(): String = when (this) {
    AuthFailure.Network -> stringResource(R.string.error_network)
    AuthFailure.Offline -> stringResource(R.string.error_offline)
    AuthFailure.Unauthenticated -> stringResource(R.string.error_session_expired)
    is AuthFailure.EmailNotVerified -> message?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.error_email_not_verified)

    is AuthFailure.InvalidInput -> stringResource(R.string.error_fix_fields)
    is AuthFailure.InvalidProfileInput -> stringResource(R.string.error_fix_fields)
    is AuthFailure.InvalidGoalInput -> stringResource(R.string.error_fix_fields)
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

/** Field-level message for the profile form, when local validation produced one. */
@Composable
internal fun AuthFailure.profileFieldMessage(field: ProfileField): String? = when (this) {
    is AuthFailure.InvalidProfileInput -> errors[field]?.message()
    else -> null
}

@Composable
internal fun GoalFieldError.message(): String = when (this) {
    GoalFieldError.DayRequired -> stringResource(R.string.error_goal_day_required)
    GoalFieldError.DayInvalid -> stringResource(R.string.error_goal_day_invalid)
    GoalFieldError.DateRequired -> stringResource(R.string.error_goal_date_required)
    GoalFieldError.DateInvalid -> stringResource(R.string.error_goal_date_invalid)
    GoalFieldError.TargetRequired -> stringResource(R.string.error_goal_target_required)
    GoalFieldError.TargetInvalid -> stringResource(R.string.error_goal_target_invalid)
    GoalFieldError.TargetOutOfRange -> stringResource(R.string.error_goal_target_range)
}

/** Field-level message for the calorie goal form, when local validation produced one. */
@Composable
internal fun AuthFailure.goalFieldMessage(field: GoalField): String? = when (this) {
    is AuthFailure.InvalidGoalInput -> errors[field]?.message()
    else -> null
}
