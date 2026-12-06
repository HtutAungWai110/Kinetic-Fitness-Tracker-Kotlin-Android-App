package com.example.fitnessapp.ui.auth.register

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.AuthField
import com.example.fitnessapp.ui.auth.GoogleIdTokenResult
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.auth.extractGoogleIdTokenFromIntent
import com.example.fitnessapp.ui.auth.fieldMessage
import com.example.fitnessapp.ui.auth.legacyGoogleSignInIntent
import com.example.fitnessapp.ui.auth.requestGoogleIdToken
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticAuthHeader
import com.example.fitnessapp.ui.components.KineticGoogleButton
import com.example.fitnessapp.ui.components.KineticOrDivider
import com.example.fitnessapp.ui.components.KineticPasswordField
import com.example.fitnessapp.ui.components.KineticPrimaryButton
import com.example.fitnessapp.ui.components.KineticTextField
import com.example.fitnessapp.ui.theme.FitnessAppTheme
import com.example.fitnessapp.ui.theme.KineticSpacing

@Composable
internal fun RegisterRoute(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    onNavigateToProfileSetup: () -> Unit,
    viewModel: RegisterViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var launchLegacySignIn by remember { mutableStateOf(false) }
    val googleCancelledMessage = stringResource(R.string.auth_google_cancelled)
    val googleNotConfiguredMessage = stringResource(R.string.auth_google_not_configured)

    val legacyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_CANCELED && result.data == null) {
            viewModel.onEvent(RegisterEvent.GoogleSignInCancelled)
            Toast.makeText(context, googleCancelledMessage, Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        when (val tokenResult = extractGoogleIdTokenFromIntent(result.data)) {
            is GoogleIdTokenResult.Success ->
                viewModel.onEvent(RegisterEvent.GoogleIdTokenReceived(tokenResult.idToken))
            GoogleIdTokenResult.Cancelled -> {
                viewModel.onEvent(RegisterEvent.GoogleSignInCancelled)
                Toast.makeText(context, googleCancelledMessage, Toast.LENGTH_SHORT).show()
            }
            GoogleIdTokenResult.NotConfigured ->
                viewModel.onEvent(RegisterEvent.GoogleSignInFailed(googleNotConfiguredMessage))
            is GoogleIdTokenResult.Failure ->
                viewModel.onEvent(RegisterEvent.GoogleSignInFailed(tokenResult.message))
        }
    }

    LaunchedEffect(launchLegacySignIn) {
        if (launchLegacySignIn) {
            launchLegacySignIn = false
            val intent = legacyGoogleSignInIntent(context)
            if (intent == null) {
                viewModel.onEvent(RegisterEvent.GoogleSignInFailed(googleNotConfiguredMessage))
            } else {
                legacyLauncher.launch(intent)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                RegisterEffect.NavigateToHome -> onRegisterSuccess()
                RegisterEffect.NavigateToProfileSetup -> onNavigateToProfileSetup()
                RegisterEffect.LaunchGoogleSignIn -> when (val result = requestGoogleIdToken(context)) {
                    is GoogleIdTokenResult.Success ->
                        viewModel.onEvent(RegisterEvent.GoogleIdTokenReceived(result.idToken))

                    GoogleIdTokenResult.NotConfigured ->
                        viewModel.onEvent(
                            RegisterEvent.GoogleSignInFailed(
                                googleNotConfiguredMessage,
                            ),
                        )

                    GoogleIdTokenResult.Cancelled ->
                        viewModel.onEvent(RegisterEvent.GoogleSignInCancelled)

                    is GoogleIdTokenResult.Failure -> {
                        Log.w("GoogleAuth", "Credential Manager failed ($result), trying legacy sign-in")
                        launchLegacySignIn = true
                    }
                }
            }
        }
    }

    RegisterScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateToLogin = onNavigateToLogin,
    )
}

@Composable
private fun RegisterScreen(
    state: RegisterUiState,
    onEvent: (RegisterEvent) -> Unit,
    onNavigateToLogin: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val isErrorState = state.failure is com.example.fitnessapp.domain.model.AuthFailure.Rejected
        || state.failure is com.example.fitnessapp.domain.model.AuthFailure.Unexpected

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            KineticAuthHeader(
                badgeText = stringResource(R.string.register_badge),
                badgeRotationDegrees = -2f,
                headline = stringResource(R.string.register_headline),
                subtitle = stringResource(R.string.register_subtitle),
                artwork = R.drawable.running,
                artworkRotationDegrees = 3f,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KineticSpacing.lg)
                    .padding(top = KineticSpacing.lg, bottom = KineticSpacing.md)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
            ) {
                state.failure?.let { failure ->
                    AuthBanner(
                        message = failure.bannerMessage(),
                        isError = isErrorState || failure is com.example.fitnessapp.domain.model.AuthFailure.Network,
                    )
                }

                state.successMessage?.let { message ->
                    AuthBanner(
                        message = message,
                        isError = false,
                    )
                }

                KineticTextField(
                    value = state.name,
                    onValueChange = { onEvent(RegisterEvent.NameChanged(it)) },
                    label = stringResource(R.string.field_name),
                    placeholder = stringResource(R.string.placeholder_name),
                    leadingIcon = Icons.Filled.Person,
                    enabled = !state.isSubmitting,
                    isError = state.failure?.fieldMessage(AuthField.Name) != null,
                    supportingText = state.failure?.fieldMessage(AuthField.Name),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                )

                KineticTextField(
                    value = state.email,
                    onValueChange = { onEvent(RegisterEvent.EmailChanged(it)) },
                    label = stringResource(R.string.field_email),
                    placeholder = stringResource(R.string.placeholder_email),
                    leadingIcon = Icons.Filled.Mail,
                    enabled = !state.isSubmitting,
                    isError = state.failure?.fieldMessage(AuthField.Email) != null,
                    supportingText = state.failure?.fieldMessage(AuthField.Email),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                )

                KineticPasswordField(
                    value = state.password,
                    onValueChange = { onEvent(RegisterEvent.PasswordChanged(it)) },
                    label = stringResource(R.string.field_password),
                    placeholder = stringResource(R.string.placeholder_password_register),
                    leadingIcon = Icons.Filled.Lock,
                    visible = state.passwordVisible,
                    onToggleVisibility = { onEvent(RegisterEvent.TogglePasswordVisibility) },
                    visibilityContentDescription = stringResource(R.string.cd_toggle_password),
                    enabled = !state.isSubmitting,
                    isError = state.failure?.fieldMessage(AuthField.Password) != null,
                    supportingText = state.failure?.fieldMessage(AuthField.Password),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                )

                KineticPasswordField(
                    value = state.confirmPassword,
                    onValueChange = { onEvent(RegisterEvent.ConfirmPasswordChanged(it)) },
                    label = stringResource(R.string.field_confirm_password),
                    placeholder = stringResource(R.string.placeholder_confirm_password),
                    leadingIcon = Icons.Filled.LockReset,
                    visible = state.confirmPasswordVisible,
                    onToggleVisibility = { onEvent(RegisterEvent.ToggleConfirmPasswordVisibility) },
                    visibilityContentDescription = stringResource(R.string.cd_toggle_confirm_password),
                    enabled = !state.isSubmitting,
                    isError = state.failure?.fieldMessage(AuthField.PasswordConfirmation) != null,
                    supportingText = state.failure?.fieldMessage(AuthField.PasswordConfirmation),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            onEvent(RegisterEvent.Submit)
                        },
                    ),
                )

                KineticPrimaryButton(
                    text = stringResource(R.string.register_submit),
                    onClick = { onEvent(RegisterEvent.Submit) },
                    loading = state.isSubmitting,
                )

                KineticOrDivider(label = stringResource(R.string.auth_or))

                KineticGoogleButton(
                    text = stringResource(R.string.auth_continue_with_google),
                    onClick = { onEvent(RegisterEvent.GoogleSignInClicked) },
                    enabled = !state.isSubmitting,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = KineticSpacing.sm),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.register_footer_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = onNavigateToLogin, enabled = !state.isSubmitting) {
                        Text(
                            text = stringResource(R.string.register_footer_action),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun RegisterScreenPreview() {
    FitnessAppTheme {
        RegisterScreen(
            state = RegisterUiState(),
            onEvent = {},
            onNavigateToLogin = {},
        )
    }
}
