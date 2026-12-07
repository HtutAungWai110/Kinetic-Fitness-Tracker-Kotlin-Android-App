package com.example.fitnessapp.ui.auth.password

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.AuthField
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.auth.fieldMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticPasswordField
import com.example.fitnessapp.ui.components.KineticPrimaryButton
import com.example.fitnessapp.ui.components.KineticTextField
import com.example.fitnessapp.ui.theme.KineticSpacing

@Composable
internal fun ForgotPasswordRoute(
    onBack: () -> Unit,
    onDone: () -> Unit,
    viewModel: ForgotPasswordViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ForgotPasswordScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onDone = onDone,
    )
}

@Composable
private fun ForgotPasswordScreen(
    state: ForgotPasswordUiState,
    onEvent: (ForgotPasswordEvent) -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var showBackConfirm by rememberSaveable { mutableStateOf(false) }
    val needsBackConfirm = state.step == ForgotPasswordStep.CODE || state.step == ForgotPasswordStep.RESET
    val handleBack = {
        if (needsBackConfirm) showBackConfirm = true else onBack()
    }

    BackHandler(enabled = true) { handleBack() }

    if (showBackConfirm) {
        AlertDialog(
            onDismissRequest = { showBackConfirm = false },
            title = { Text(stringResource(R.string.reset_back_confirm_title)) },
            text = { Text(stringResource(R.string.reset_back_confirm_message)) },
            confirmButton = {
                TextButton(onClick = { showBackConfirm = false; onBack() }) {
                    Text(stringResource(R.string.reset_back_confirm_yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackConfirm = false }) {
                    Text(stringResource(R.string.reset_back_confirm_no))
                }
            },
        )
    }

    Scaffold(modifier = Modifier.fillMaxSize().imePadding()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KineticSpacing.lg)
                .padding(top = KineticSpacing.md, bottom = KineticSpacing.xl)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
        ) {
            IconButton(onClick = handleBack, enabled = !state.isSubmitting) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }

            val title = when (state.step) {
                ForgotPasswordStep.EMAIL -> R.string.forgot_password_title
                ForgotPasswordStep.CODE -> R.string.reset_code_title
                ForgotPasswordStep.RESET -> R.string.reset_password_title
                ForgotPasswordStep.DONE -> R.string.reset_password_title
            }
            val subtitle = when (state.step) {
                ForgotPasswordStep.EMAIL -> stringResource(R.string.forgot_password_subtitle)
                ForgotPasswordStep.CODE -> stringResource(R.string.reset_code_subtitle, state.email)
                ForgotPasswordStep.RESET -> stringResource(R.string.reset_password_subtitle)
                ForgotPasswordStep.DONE -> stringResource(R.string.reset_password_success)
            }

            Text(text = stringResource(title).uppercase(), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            state.failure?.let { AuthBanner(message = it.bannerMessage(), isError = true) }
            if (state.step == ForgotPasswordStep.CODE && state.message != null && state.failure == null) {
                AuthBanner(message = state.message, isError = false)
            }

            when (state.step) {
                ForgotPasswordStep.EMAIL -> {
                    if (state.emailLocked && state.email.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.forgot_password_known_email),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = state.email,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        TextButton(onClick = { onEvent(ForgotPasswordEvent.UseDifferentEmail) }, enabled = !state.isSubmitting) {
                            Text(stringResource(R.string.forgot_password_use_different_email), color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        KineticTextField(
                            value = state.email,
                            onValueChange = { onEvent(ForgotPasswordEvent.EmailChanged(it)) },
                            label = stringResource(R.string.field_email),
                            placeholder = stringResource(R.string.placeholder_email),
                            leadingIcon = Icons.Filled.Mail,
                            enabled = !state.isSubmitting,
                            isError = state.failure?.fieldMessage(AuthField.Email) != null,
                            supportingText = state.failure?.fieldMessage(AuthField.Email),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onEvent(ForgotPasswordEvent.SendCode) }),
                        )
                    }
                    Spacer(Modifier.height(KineticSpacing.sm))
                    KineticPrimaryButton(
                        text = stringResource(R.string.forgot_password_send_code),
                        onClick = { onEvent(ForgotPasswordEvent.SendCode) },
                        loading = state.isSubmitting,
                    )
                }

                ForgotPasswordStep.CODE -> {
                    KineticTextField(
                        value = state.code,
                        onValueChange = { onEvent(ForgotPasswordEvent.CodeChanged(it)) },
                        label = stringResource(R.string.reset_code_label),
                        placeholder = stringResource(R.string.reset_code_placeholder),
                        leadingIcon = Icons.Filled.Lock,
                        enabled = !state.isSubmitting,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onEvent(ForgotPasswordEvent.VerifyCode) }),
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        if (state.resendSecondsLeft > 0) {
                            Text(
                                text = stringResource(R.string.reset_code_resend_in, state.resendSecondsLeft),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp),
                            )
                        } else {
                            TextButton(onClick = { onEvent(ForgotPasswordEvent.ResendCode) }, enabled = !state.isSubmitting) {
                                Text(stringResource(R.string.reset_code_resend), color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    KineticPrimaryButton(
                        text = stringResource(R.string.reset_code_verify),
                        onClick = { onEvent(ForgotPasswordEvent.VerifyCode) },
                        loading = state.isSubmitting,
                    )
                }

                ForgotPasswordStep.RESET -> {
                    KineticPasswordField(
                        value = state.newPassword,
                        onValueChange = { onEvent(ForgotPasswordEvent.NewPasswordChanged(it)) },
                        label = stringResource(R.string.reset_password_new),
                        placeholder = stringResource(R.string.placeholder_password_register),
                        leadingIcon = Icons.Filled.Lock,
                        visible = state.newVisible,
                        onToggleVisibility = { onEvent(ForgotPasswordEvent.ToggleNew) },
                        visibilityContentDescription = stringResource(R.string.cd_toggle_password),
                        enabled = !state.isSubmitting,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    )
                    KineticPasswordField(
                        value = state.confirmPassword,
                        onValueChange = { onEvent(ForgotPasswordEvent.ConfirmPasswordChanged(it)) },
                        label = stringResource(R.string.reset_password_confirm),
                        placeholder = stringResource(R.string.placeholder_confirm_password),
                        leadingIcon = Icons.Filled.Lock,
                        visible = state.confirmVisible,
                        onToggleVisibility = { onEvent(ForgotPasswordEvent.ToggleConfirm) },
                        visibilityContentDescription = stringResource(R.string.cd_toggle_confirm_password),
                        enabled = !state.isSubmitting,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onEvent(ForgotPasswordEvent.SubmitReset) }),
                    )
                    KineticPrimaryButton(
                        text = stringResource(R.string.reset_password_submit),
                        onClick = { onEvent(ForgotPasswordEvent.SubmitReset) },
                        loading = state.isSubmitting,
                    )
                }

                ForgotPasswordStep.DONE -> {
                    AuthBanner(message = state.message ?: stringResource(R.string.reset_password_success), isError = false)
                    Spacer(Modifier.height(KineticSpacing.sm))
                    KineticPrimaryButton(
                        text = stringResource(R.string.reset_password_go_to_login),
                        onClick = onDone,
                        loading = false,
                    )
                }
            }
        }
    }
}
