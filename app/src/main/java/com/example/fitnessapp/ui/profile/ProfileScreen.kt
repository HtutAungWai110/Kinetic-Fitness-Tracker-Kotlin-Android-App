package com.example.fitnessapp.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.HeightUnit
import com.example.fitnessapp.domain.model.UnitConversion
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.domain.model.UserProfile
import com.example.fitnessapp.domain.model.heightInCentimetres
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticPrimaryButton
import com.example.fitnessapp.ui.theme.FitnessAppTheme
import com.example.fitnessapp.ui.theme.KineticHeaderControl
import com.example.fitnessapp.ui.theme.KineticHeaderControlBorder
import com.example.fitnessapp.ui.theme.KineticHeaderControlContent
import com.example.fitnessapp.ui.theme.KineticSpacing
import com.example.fitnessapp.ui.theme.KineticTypography

@Composable
internal fun ProfileRoute(
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Reload on every visit so returning from the edit form shows what was saved.
    LaunchedEffect(Unit) { viewModel.reload() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProfileEffect.LoggedOut -> onLoggedOut()
            }
        }
    }

    ProfileScreen(
        state = state,
        onBack = onBack,
        onEditProfile = onEditProfile,
        onChangePassword = onChangePassword,
        onLogout = viewModel::logout,
        onRetry = viewModel::reload,
    )
}

@Composable
private fun ProfileScreen(
    state: ProfileUiState,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    onRetry: () -> Unit,
) {
    val user = state.user

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            ProfilePageHeader(
                user = user,
                onBack = onBack,
                onEditProfile = onEditProfile,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KineticSpacing.lg)
                    .padding(top = KineticSpacing.lg, bottom = KineticSpacing.xl)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(KineticSpacing.lg),
            ) {
                val profile = user?.profile

                state.failure?.let { failure ->
                    AuthBanner(
                        message = failure.bannerMessage(),
                        isError = true,
                    )
                    TextButton(onClick = onRetry) {
                        Text(text = stringResource(R.string.retry).uppercase())
                    }
                }

                when {
                    // Refreshing with values already on screen: keep them visible.
                    profile != null -> {
                        BodyMetrics(profile = profile)
                        PersonalDetails(user = user, profile = profile)
                    }

                    // Nothing cached and the request failed: the banner says why.
                    state.failure != null -> Unit

                    state.isLoading -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = KineticSpacing.section),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    else -> EmptyProfileCard(onCompleteProfile = onEditProfile)
                }

                ChangePasswordButton(onClick = onChangePassword)

                LogoutButton(
                    isLoggingOut = state.isLoggingOut,
                    onClick = onLogout,
                )
            }
        }
    }
}

@Composable
private fun ProfilePageHeader(
    user: User?,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = KineticSpacing.lg)
            .padding(top = KineticSpacing.lg, bottom = KineticSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(KineticSpacing.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderCircleButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                onClick = onBack,
            )
            EditProfileButton(onClick = onEditProfile)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KineticSpacing.md),
        ) {
            ProfileAvatar(user = user)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(KineticSpacing.xs),
            ) {
                Text(
                    text = (user?.name?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.home_default_name)).uppercase(),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    maxLines = 2,
                )
                Text(
                    text = user?.email?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.home_no_email),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ProfileAvatar(user: User?) {
    val avatar = user?.avatarUrl
    val initials = user?.name
        ?.trim()
        ?.split(Regex("\\s+"))
        ?.filter { it.isNotBlank() }
        ?.take(2)
        ?.mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
        ?.joinToString("")
        ?.ifBlank { null }
        ?: "?"

    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(KineticHeaderControl)
            .border(2.dp, MaterialTheme.colorScheme.onPrimary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (!avatar.isNullOrBlank()) {
            AsyncImage(
                model = avatar,
                contentDescription = stringResource(R.string.home_avatar_content_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(2.dp)
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.headlineMedium,
                color = KineticHeaderControlContent,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun HeaderCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = KineticHeaderControl,
        contentColor = KineticHeaderControlContent,
        border = BorderStroke(1.dp, KineticHeaderControlBorder.copy(alpha = 0.5f)),
        modifier = Modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun EditProfileButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = KineticHeaderControl,
        contentColor = KineticHeaderControlContent,
        border = BorderStroke(1.dp, KineticHeaderControlBorder.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.profile_edit).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun BodyMetrics(profile: UserProfile) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(KineticSpacing.md),
    ) {
        HeightMetric(
            profile = profile,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        WeightMetric(
            profile = profile,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }
}

/**
 * Height in the unit the server stored, plus the other two representations:
 * centimetres, inches, and feet-inches are always all visible.
 */
@Composable
private fun HeightMetric(
    profile: UserProfile,
    modifier: Modifier,
) {
    val centimetres = profile.heightInCentimetres()
    val primaryValue = formatMetric(
        when (profile.heightUnit) {
            HeightUnit.Inches -> profile.height
            HeightUnit.Centimetres -> centimetres
            // No unit means the value cannot be converted; show it as sent.
            null -> profile.height
        },
    ) ?: stringResource(R.string.profile_value_missing)
    val primaryUnit = if (profile.height != null) {
        profile.heightUnit?.let { stringResource(it.labelRes()) }
    } else {
        null
    }

    val conversions = buildList {
        if (centimetres != null) {
            val inches = UnitConversion.centimetresToInches(centimetres)
            if (profile.heightUnit != HeightUnit.Centimetres) {
                add("${formatMetric(centimetres)} ${stringResource(R.string.profile_unit_cm)}")
            }
            if (profile.heightUnit != HeightUnit.Inches) {
                add("${formatMetric(inches)} ${stringResource(R.string.profile_unit_in)}")
            }
            val feetInches = UnitConversion.inchesToFeetInches(inches)
            add(
                stringResource(
                    R.string.profile_height_feet_inches,
                    formatMetric(feetInches.feet.toDouble()).orEmpty(),
                    formatMetric(feetInches.inches).orEmpty(),
                ),
            )
        }
    }

    MetricCard(
        modifier = modifier,
        label = stringResource(R.string.profile_field_height),
        icon = Icons.Filled.Straighten,
        value = primaryValue,
        unit = primaryUnit,
        conversions = conversions,
    )
}

/** Weight in kilograms, with the pound equivalent underneath. */
@Composable
private fun WeightMetric(
    profile: UserProfile,
    modifier: Modifier,
) {
    val pounds = profile.weight?.let(UnitConversion::kilogramsToPounds)
    val conversions = listOfNotNull(
        formatMetric(pounds)?.let {
            "$it ${stringResource(R.string.profile_unit_lb)}"
        },
    )

    MetricCard(
        modifier = modifier,
        label = stringResource(R.string.profile_label_weight),
        icon = Icons.Filled.MonitorWeight,
        value = formatMetric(profile.weight)
            ?: stringResource(R.string.profile_value_missing),
        unit = if (profile.weight != null) stringResource(R.string.profile_unit_kg) else null,
        conversions = conversions,
    )
}

@Composable
private fun MetricCard(
    label: String,
    icon: ImageVector,
    value: String,
    unit: String?,
    modifier: Modifier = Modifier,
    conversions: List<String> = emptyList(),
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(KineticSpacing.md),
            verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(KineticSpacing.xs),
            ) {
                Text(
                    text = value.uppercase(),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
                if (unit != null) {
                    Text(
                        text = unit.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            }

            if (conversions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    conversions.forEach { line ->
                        Text(
                            text = line.uppercase(),
                            style = KineticTypography.monoMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalDetails(user: User?, profile: UserProfile) {
    val missing = stringResource(R.string.profile_value_missing)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Column(modifier = Modifier.padding(KineticSpacing.lg)) {
            Text(
                text = stringResource(R.string.profile_section_personal).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(KineticSpacing.md))

            DetailRow(
                icon = Icons.Filled.Cake,
                label = stringResource(R.string.profile_field_date_of_birth),
                value = formatProfileDate(profile.dateOfBirth) ?: missing,
            )
            DetailDivider()
            DetailRow(
                icon = Icons.Filled.Cake,
                label = stringResource(R.string.profile_label_age),
                value = profile.age?.toString() ?: missing,
            )
            DetailDivider()
            DetailRow(
                icon = Icons.Filled.Mail,
                label = stringResource(R.string.profile_label_email),
                value = user?.email?.takeIf { it.isNotBlank() } ?: missing,
            )
        }
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun DetailDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun EmptyProfileCard(onCompleteProfile: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(KineticSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
        ) {
            Text(
                text = stringResource(R.string.profile_empty_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.profile_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(KineticSpacing.sm))
            KineticPrimaryButton(
                text = stringResource(R.string.profile_empty_cta),
                onClick = onCompleteProfile,
            )
        }
    }
}

@Composable
private fun ChangePasswordButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.primary,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = KineticSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(
                space = KineticSpacing.sm,
                alignment = Alignment.CenterHorizontally,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(R.string.profile_change_password).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
    }
}

@Composable
private fun LogoutButton(
    isLoggingOut: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = !isLoggingOut,
        modifier = Modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.error,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.error),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = KineticSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(
                space = KineticSpacing.sm,
                alignment = Alignment.CenterHorizontally,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoggingOut) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.error,
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = stringResource(
                    if (isLoggingOut) R.string.profile_logging_out else R.string.profile_logout,
                ).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
    }
}

private fun HeightUnit.labelRes(): Int = when (this) {
    HeightUnit.Centimetres -> R.string.profile_unit_cm
    HeightUnit.Inches -> R.string.profile_unit_in
}

@PreviewLightDark
@Composable
private fun ProfileScreenPreview() {
    FitnessAppTheme {
        ProfileScreen(
            state = ProfileUiState(
                user = User(
                    id = 1,
                    name = "Maya Lin",
                    email = "maya.lin@kinetic.run",
                    avatarUrl = null,
                    emailVerified = true,
                    profile = UserProfile(
                        dateOfBirth = "1995-06-15",
                        age = 31,
                        height = 175.0,
                        heightUnit = HeightUnit.Centimetres,
                        weight = 72.5,
                    ),
                ),
                isLoading = false,
            ),
            onBack = {},
            onEditProfile = {},
            onChangePassword = {},
            onLogout = {},
            onRetry = {},
        )
    }
}
