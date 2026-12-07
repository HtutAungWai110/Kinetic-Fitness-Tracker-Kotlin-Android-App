package com.example.fitnessapp.ui.auth.login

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
import androidx.compose.material.icons.filled.Mail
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
internal fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onNavigateToProfileSetup: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = viewModel(),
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
            viewModel.onEvent(LoginEvent.GoogleSignInCancelled)
            Toast.makeText(context, googleCancelledMessage, Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        when (val tokenResult = extractGoogleIdTokenFromIntent(result.data)) {
            is GoogleIdTokenResult.Success ->
                viewModel.onEvent(LoginEvent.GoogleIdTokenReceived(tokenResult.idToken))
            GoogleIdTokenResult.Cancelled -> {
                viewModel.onEvent(LoginEvent.GoogleSignInCancelled)
                Toast.makeText(context, googleCancelledMessage, Toast.LENGTH_SHORT).show()
            }
            GoogleIdTokenResult.NotConfigured ->
                viewModel.onEvent(LoginEvent.GoogleSignInFailed(googleNotConfiguredMessage))
            is GoogleIdTokenResult.Failure ->
                viewModel.onEvent(LoginEvent.GoogleSignInFailed(tokenResult.message))
        }
    }

    LaunchedEffect(launchLegacySignIn) {
        if (launchLegacySignIn) {
            launchLegacySignIn = false
            val intent = legacyGoogleSignInIntent(context)
            if (intent == null) {
                viewModel.onEvent(LoginEvent.GoogleSignInFailed(googleNotConfiguredMessage))
            } else {
                legacyLauncher.launch(intent)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToHome -> onLoginSuccess()
                LoginEffect.NavigateToProfileSetup -> onNavigateToProfileSetup()
                LoginEffect.LaunchGoogleSignIn -> when (val result = requestGoogleIdToken(context)) {
                    is GoogleIdTokenResult.Success ->
                        viewModel.onEvent(LoginEvent.GoogleIdTokenReceived(result.idToken))

                    GoogleIdTokenResult.NotConfigured ->
                        viewModel.onEvent(
                            LoginEvent.GoogleSignInFailed(googleNotConfiguredMessage),
                        )

                    GoogleIdTokenResult.Cancelled ->
                        viewModel.onEvent(LoginEvent.GoogleSignInCancelled)

                    is GoogleIdTokenResult.Failure -> {
                        // Credential Manager failed on this device/emulator; fall back
                        // to the legacy Google Sign-In intent.
                        Log.w("GoogleAuth", "Credential Manager failed ($result), trying legacy sign-in")
                        launchLegacySignIn = true
                    }
                }
            }
        }
    }

    LoginScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateToRegister = onNavigateToRegister,
        onForgotPassword = onForgotPassword,
    )
}

@Composable
private fun LoginScreen(
    state: LoginUiState,
    onEvent: (LoginEvent) -> Unit,
    onNavigateToRegister: () -> Unit,
    onForgotPassword: () -> Unit = {},
) {
    val focusManager = LocalFocusManager.current
    val isErrorState = state.failure is com.example.fitnessapp.domain.model.AuthFailure.EmailNotVerified
        || state.failure is com.example.fitnessapp.domain.model.AuthFailure.Rejected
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
                badgeText = stringResource(R.string.login_badge),
                badgeRotationDegrees = 2f,
                headline = stringResource(R.string.login_headline),
                subtitle = stringResource(R.string.login_subtitle),
                artwork = R.drawable.sneaker,
                artworkRotationDegrees = -3f,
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

                KineticTextField(
                    value = state.email,
                    onValueChange = { onEvent(LoginEvent.EmailChanged(it)) },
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

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.field_password).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        TextButton(onClick = onForgotPassword, enabled = !state.isSubmitting) {
                            Text(
                                text = stringResource(R.string.login_forgot_password),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    KineticPasswordField(
                        value = state.password,
                        onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                        label = "",
                        placeholder = stringResource(R.string.placeholder_password_login),
                        leadingIcon = Icons.Filled.Lock,
                        visible = state.passwordVisible,
                        onToggleVisibility = { onEvent(LoginEvent.TogglePasswordVisibility) },
                        visibilityContentDescription = stringResource(R.string.cd_toggle_password),
                        enabled = !state.isSubmitting,
                        isError = state.failure?.fieldMessage(AuthField.Password) != null,
                        supportingText = state.failure?.fieldMessage(AuthField.Password),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onEvent(LoginEvent.Submit)
                            },
                        ),
                    )
                }

                KineticPrimaryButton(
                    text = stringResource(R.string.login_submit),
                    onClick = { onEvent(LoginEvent.Submit) },
                    loading = state.isSubmitting,
                )

                KineticOrDivider(label = stringResource(R.string.auth_or))

                KineticGoogleButton(
                    text = stringResource(R.string.auth_continue_with_google),
                    onClick = { onEvent(LoginEvent.GoogleSignInClicked) },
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
                        text = stringResource(R.string.login_footer_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = onNavigateToRegister, enabled = !state.isSubmitting) {
                        Text(
                            text = stringResource(R.string.login_footer_action),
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
private fun LoginScreenPreview() {
    FitnessAppTheme {
        LoginScreen(
            state = LoginUiState(),
            onEvent = {},
            onNavigateToRegister = {},
        )
    }
}
