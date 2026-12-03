package com.example.fitnessapp.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.HeightUnit
import com.example.fitnessapp.domain.model.ProfileField
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.auth.profileFieldMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticPrimaryButton
import com.example.fitnessapp.ui.components.KineticTextField
import com.example.fitnessapp.ui.theme.FitnessAppTheme
import com.example.fitnessapp.ui.theme.KineticSpacing
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
internal fun ProfileSetupRoute(
    onProfileSaved: () -> Unit,
    viewModel: ProfileSetupViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProfileSetupEffect.NavigateToHome -> onProfileSaved()
            }
        }
    }

    ProfileSetupScreen(
        state = state,
        onEvent = viewModel::onEvent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileSetupScreen(
    state: ProfileSetupUiState,
    onEvent: (ProfileSetupEvent) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val initialMillis = remember(state.dateOfBirth) { parseDateForPicker(state.dateOfBirth) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = remember {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        },
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onEvent(
                                ProfileSetupEvent.DateOfBirthChanged(
                                    formatDateForInput(millis),
                                ),
                            )
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(text = stringResource(R.string.action_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
            )
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KineticSpacing.lg)
                .padding(top = KineticSpacing.lg, bottom = KineticSpacing.xl)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
                Text(
                    text = stringResource(R.string.profile_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.profile_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            state.failure?.let { failure ->
                AuthBanner(
                    message = failure.bannerMessage(),
                    isError = true,
                )
            }

            KineticTextField(
                value = state.dateOfBirth,
                onValueChange = { onEvent(ProfileSetupEvent.DateOfBirthChanged(it)) },
                label = stringResource(R.string.profile_field_date_of_birth),
                placeholder = stringResource(R.string.profile_placeholder_date_of_birth),
                leadingIcon = Icons.Filled.CalendarMonth,
                enabled = !state.isSubmitting,
                isError = state.failure?.profileFieldMessage(ProfileField.DateOfBirth) != null,
                supportingText = state.failure
                    ?.profileFieldMessage(ProfileField.DateOfBirth)
                    ?: stringResource(R.string.profile_date_format_hint),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                ),
                trailingIcon = {
                    IconButton(
                        onClick = { showDatePicker = true },
                        enabled = !state.isSubmitting,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DateRange,
                            contentDescription = stringResource(R.string.cd_pick_date),
                        )
                    }
                },
            )

            KineticTextField(
                value = state.height,
                onValueChange = { onEvent(ProfileSetupEvent.HeightChanged(it)) },
                label = stringResource(R.string.profile_field_height),
                placeholder = stringResource(R.string.profile_placeholder_height),
                leadingIcon = Icons.Filled.Straighten,
                enabled = !state.isSubmitting,
                isError = state.failure?.profileFieldMessage(ProfileField.Height) != null,
                supportingText = state.failure?.profileFieldMessage(ProfileField.Height),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
                Text(
                    text = stringResource(R.string.profile_unit_label).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
                    HeightUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = state.heightUnit == unit,
                            onClick = { onEvent(ProfileSetupEvent.HeightUnitChanged(unit)) },
                            label = {
                                Text(text = stringResource(unit.labelRes()))
                            },
                            modifier = Modifier.height(48.dp),
                            enabled = !state.isSubmitting,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                    }
                }
            }

            KineticTextField(
                value = state.weight,
                onValueChange = { onEvent(ProfileSetupEvent.WeightChanged(it)) },
                label = stringResource(R.string.profile_field_weight),
                placeholder = stringResource(R.string.profile_placeholder_weight),
                leadingIcon = Icons.Filled.MonitorWeight,
                enabled = !state.isSubmitting,
                isError = state.failure?.profileFieldMessage(ProfileField.Weight) != null,
                supportingText = state.failure?.profileFieldMessage(ProfileField.Weight),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onEvent(ProfileSetupEvent.Submit)
                    },
                ),
            )

            KineticPrimaryButton(
                text = stringResource(R.string.profile_submit),
                onClick = { onEvent(ProfileSetupEvent.Submit) },
                loading = state.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun HeightUnit.labelRes(): Int = when (this) {
    HeightUnit.Centimetres -> R.string.profile_unit_cm
    HeightUnit.Inches -> R.string.profile_unit_in
}

private fun parseDateForPicker(value: String): Long? {
    if (value.isBlank()) return null
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return try {
        format.parse(value)?.time
    } catch (_: ParseException) {
        null
    }
}

private fun formatDateForInput(utcMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(utcMillis))

@PreviewLightDark
@Composable
private fun ProfileSetupScreenPreview() {
    FitnessAppTheme {
        ProfileSetupScreen(
            state = ProfileSetupUiState(
                dateOfBirth = "1995-06-15",
                height = "175",
                heightUnit = HeightUnit.Centimetres,
                weight = "72",
            ),
            onEvent = {},
        )
    }
}
