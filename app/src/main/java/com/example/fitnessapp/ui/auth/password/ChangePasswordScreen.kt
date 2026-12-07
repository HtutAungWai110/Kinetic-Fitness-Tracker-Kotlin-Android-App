package com.example.fitnessapp.ui.auth.password

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticPasswordField
import com.example.fitnessapp.ui.components.KineticPrimaryButton
import com.example.fitnessapp.ui.theme.KineticSpacing

@Composable
internal fun ChangePasswordRoute(
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: ChangePasswordViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ChangePasswordScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onForgotPassword = onForgotPassword,
    )
}

@Composable
private fun ChangePasswordScreen(
    state: ChangePasswordUiState,
    onEvent: (ChangePasswordEvent) -> Unit,
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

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
            IconButton(onClick = onBack, enabled = !state.isSubmitting) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }

            Text(
                text = stringResource(R.string.change_password_title).uppercase(),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.change_password_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            state.failure?.let { AuthBanner(message = it.bannerMessage(), isError = true) }
            state.successMessage?.let { AuthBanner(message = it, isError = false) }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.change_password_current).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    TextButton(onClick = onForgotPassword, enabled = !state.isSubmitting) {
                        Text(
                            text = stringResource(R.string.change_password_forgot),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                KineticPasswordField(
                    value = state.currentPassword,
                    onValueChange = { onEvent(ChangePasswordEvent.CurrentChanged(it)) },
                    label = "",
                    placeholder = stringResource(R.string.placeholder_password_login),
                    leadingIcon = Icons.Filled.Lock,
                    visible = state.currentVisible,
                    onToggleVisibility = { onEvent(ChangePasswordEvent.ToggleCurrent) },
                    visibilityContentDescription = stringResource(R.string.cd_toggle_password),
                    enabled = !state.isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                )
            }

            KineticPasswordField(
                value = state.newPassword,
                onValueChange = { onEvent(ChangePasswordEvent.NewChanged(it)) },
                label = stringResource(R.string.change_password_new),
                placeholder = stringResource(R.string.placeholder_password_register),
                leadingIcon = Icons.Filled.Lock,
                visible = state.newVisible,
                onToggleVisibility = { onEvent(ChangePasswordEvent.ToggleNew) },
                visibilityContentDescription = stringResource(R.string.cd_toggle_password),
                enabled = !state.isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            )

            KineticPasswordField(
                value = state.confirmPassword,
                onValueChange = { onEvent(ChangePasswordEvent.ConfirmChanged(it)) },
                label = stringResource(R.string.change_password_confirm),
                placeholder = stringResource(R.string.placeholder_confirm_password),
                leadingIcon = Icons.Filled.Lock,
                visible = state.confirmVisible,
                onToggleVisibility = { onEvent(ChangePasswordEvent.ToggleConfirm) },
                visibilityContentDescription = stringResource(R.string.cd_toggle_confirm_password),
                enabled = !state.isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onEvent(ChangePasswordEvent.Submit) }),
            )

            KineticPrimaryButton(
                text = stringResource(R.string.change_password_submit),
                onClick = { onEvent(ChangePasswordEvent.Submit) },
                loading = state.isSubmitting,
            )
        }
    }
}
