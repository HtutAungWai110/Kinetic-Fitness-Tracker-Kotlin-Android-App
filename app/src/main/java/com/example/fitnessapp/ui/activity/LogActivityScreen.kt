package com.example.fitnessapp.ui.activity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.ActivityIntensity
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticPrimaryButton
import com.example.fitnessapp.ui.theme.KineticSpacing

@Composable
internal fun LogActivityRoute(
    onBack: () -> Unit,
    onLogged: () -> Unit,
    viewModel: LogActivityViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.logged) {
        if (state.logged != null) onLogged()
    }

    LogActivityScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
    )
}

@Composable
internal fun LogActivityScreen(
    state: LogActivityUiState,
    onEvent: (LogActivityEvent) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KineticSpacing.lg, vertical = KineticSpacing.md),
            verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.xs)) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
            }

            Text(
                text = stringResource(R.string.activity_log_title),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.activity_log_subtitle, activityLabel(state.activityType)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            state.failure?.let { failure ->
                AuthBanner(message = failure.bannerMessage(), isError = true)
            }

            OutlinedTextField(
                value = state.title,
                onValueChange = { onEvent(LogActivityEvent.TitleChanged(it)) },
                label = { Text(stringResource(R.string.activity_title_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            OutlinedTextField(
                value = state.durationMinutes,
                onValueChange = { onEvent(LogActivityEvent.DurationChanged(it)) },
                label = { Text(stringResource(R.string.activity_duration_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                suffix = { Text(stringResource(R.string.activity_minutes_suffix)) },
            )

            Text(
                text = stringResource(R.string.activity_actual_inputs_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.activity_actual_inputs_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            ActivitySpecificInputs(state = state, onEvent = onEvent)

            Text(
                text = stringResource(R.string.activity_intensity_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
                ActivityIntensity.entries.forEach { option ->
                    FilterChip(
                        selected = state.intensity == option,
                        onClick = { onEvent(LogActivityEvent.IntensitySelected(option)) },
                        label = { Text(intensityLabel(option)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(KineticSpacing.sm))

            KineticPrimaryButton(
                text = if (state.isSubmitting) {
                    stringResource(R.string.activity_saving)
                } else {
                    stringResource(R.string.activity_save)
                },
                onClick = { onEvent(LogActivityEvent.Submit) },
                enabled = state.canSubmit,
                loading = state.isSubmitting,
            )
        }
    }
}

@Composable
private fun ActivitySpecificInputs(
    state: LogActivityUiState,
    onEvent: (LogActivityEvent) -> Unit,
) {
    when (state.activityType) {
        ActivityType.Walking, ActivityType.Running, ActivityType.Cycling -> {
            DistanceField(
                value = state.distance,
                unit = state.distanceUnit,
                onValueChange = { onEvent(LogActivityEvent.DistanceChanged(it)) },
                onUnitChange = { onEvent(LogActivityEvent.DistanceUnitChanged(it)) },
            )
            SpeedField(
                value = state.speed,
                unit = state.speedUnit,
                onValueChange = { onEvent(LogActivityEvent.SpeedChanged(it)) },
                onUnitChange = { onEvent(LogActivityEvent.SpeedUnitChanged(it)) },
            )
        }

        ActivityType.Swimming -> {
            NumberField(
                value = state.laps,
                onValueChange = { onEvent(LogActivityEvent.LapsChanged(it)) },
                label = stringResource(R.string.activity_laps_label),
            )
            DecimalField(
                value = state.poolLengthM,
                onValueChange = { onEvent(LogActivityEvent.PoolLengthChanged(it)) },
                label = stringResource(R.string.activity_pool_length_label),
                suffix = stringResource(R.string.activity_pool_meters_suffix),
            )
            Text(
                text = stringResource(R.string.activity_stroke_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            ChipRow(
                options = SWIM_STROKES,
                selected = state.stroke,
                labelOf = { strokeLabel(it) },
                onSelect = { onEvent(LogActivityEvent.StrokeChanged(it)) },
            )
        }

        ActivityType.StrengthTraining -> {
            NumberField(
                value = state.sets,
                onValueChange = { onEvent(LogActivityEvent.SetsChanged(it)) },
                label = stringResource(R.string.activity_sets_label),
            )
            NumberField(
                value = state.repsPerSet,
                onValueChange = { onEvent(LogActivityEvent.RepsPerSetChanged(it)) },
                label = stringResource(R.string.activity_reps_label),
            )
            WeightField(
                value = state.weightPerRep,
                unit = state.weightUnit,
                onValueChange = { onEvent(LogActivityEvent.WeightPerRepChanged(it)) },
                onUnitChange = { onEvent(LogActivityEvent.WeightUnitChanged(it)) },
            )
        }

        ActivityType.Hiit -> {
            NumberField(
                value = state.rounds,
                onValueChange = { onEvent(LogActivityEvent.RoundsChanged(it)) },
                label = stringResource(R.string.activity_rounds_label),
            )
            NumberField(
                value = state.workSeconds,
                onValueChange = { onEvent(LogActivityEvent.WorkSecondsChanged(it)) },
                label = stringResource(R.string.activity_work_seconds_label),
                suffix = stringResource(R.string.activity_seconds_suffix),
            )
            NumberField(
                value = state.restSeconds,
                onValueChange = { onEvent(LogActivityEvent.RestSecondsChanged(it)) },
                label = stringResource(R.string.activity_rest_seconds_label),
                suffix = stringResource(R.string.activity_seconds_suffix),
            )
        }

        ActivityType.JumpRope -> {
            NumberField(
                value = state.jumpCount,
                onValueChange = { onEvent(LogActivityEvent.JumpCountChanged(it)) },
                label = stringResource(R.string.activity_jump_count_label),
            )
        }

        ActivityType.Rowing -> {
            DecimalField(
                value = state.rowingDistanceM,
                onValueChange = { onEvent(LogActivityEvent.RowingDistanceChanged(it)) },
                label = stringResource(R.string.activity_row_distance_label),
                suffix = stringResource(R.string.activity_meters_suffix),
            )
            NumberField(
                value = state.strokesPerMin,
                onValueChange = { onEvent(LogActivityEvent.StrokesPerMinChanged(it)) },
                label = stringResource(R.string.activity_strokes_per_min_label),
                suffix = stringResource(R.string.activity_spm_suffix),
            )
        }

        ActivityType.Elliptical -> {
            NumberField(
                value = state.resistanceLevel,
                onValueChange = { onEvent(LogActivityEvent.ResistanceLevelChanged(it)) },
                label = stringResource(R.string.activity_resistance_label),
            )
            NumberField(
                value = state.stepsPerMin,
                onValueChange = { onEvent(LogActivityEvent.StepsPerMinChanged(it)) },
                label = stringResource(R.string.activity_steps_per_min_label),
            )
        }

        ActivityType.Yoga -> {
            Text(
                text = stringResource(R.string.activity_yoga_style_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            ChipRow(
                options = YOGA_STYLES,
                selected = state.yogaStyle,
                labelOf = { yogaStyleLabel(it) },
                onSelect = { onEvent(LogActivityEvent.YogaStyleChanged(it)) },
            )
        }
    }
}

@Composable
private fun DistanceField(
    value: String,
    unit: DistanceUnit,
    onValueChange: (String) -> Unit,
    onUnitChange: (DistanceUnit) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.xs)) {
        DecimalField(
            value = value,
            onValueChange = onValueChange,
            label = stringResource(R.string.activity_distance_label),
            suffix = unit.label,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
            DistanceUnit.entries.forEach { option ->
                FilterChip(
                    selected = unit == option,
                    onClick = { onUnitChange(option) },
                    label = { Text(stringResource(if (option == DistanceUnit.Km) R.string.activity_unit_km else R.string.activity_unit_mi)) },
                    colors = chipColors(),
                )
            }
        }
    }
}

@Composable
private fun SpeedField(
    value: String,
    unit: SpeedUnit,
    onValueChange: (String) -> Unit,
    onUnitChange: (SpeedUnit) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.xs)) {
        DecimalField(
            value = value,
            onValueChange = onValueChange,
            label = stringResource(R.string.activity_speed_label),
            suffix = unit.label,
            supportingText = stringResource(R.string.activity_speed_hint),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
            SpeedUnit.entries.forEach { option ->
                FilterChip(
                    selected = unit == option,
                    onClick = { onUnitChange(option) },
                    label = { Text(stringResource(if (option == SpeedUnit.Kmh) R.string.activity_unit_kmh else R.string.activity_unit_mph)) },
                    colors = chipColors(),
                )
            }
        }
    }
}

@Composable
private fun WeightField(
    value: String,
    unit: WeightUnit,
    onValueChange: (String) -> Unit,
    onUnitChange: (WeightUnit) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.xs)) {
        DecimalField(
            value = value,
            onValueChange = onValueChange,
            label = stringResource(R.string.activity_weight_label),
            suffix = unit.label,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
            WeightUnit.entries.forEach { option ->
                FilterChip(
                    selected = unit == option,
                    onClick = { onUnitChange(option) },
                    label = { Text(stringResource(if (option == WeightUnit.Kg) R.string.activity_unit_kg else R.string.activity_unit_lb)) },
                    colors = chipColors(),
                )
            }
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suffix: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        suffix = suffix?.let { { Text(it) } },
    )
}

@Composable
private fun DecimalField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suffix: String? = null,
    supportingText: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        suffix = suffix?.let { { Text(it) } },
        supportingText = supportingText?.let { { Text(it) } },
    )
}

@Composable
private fun <T> ChipRow(
    options: List<T>,
    selected: T,
    labelOf: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm), verticalArrangement = Arrangement.spacedBy(KineticSpacing.xs)) {
        options.forEach { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelect(option) },
                label = { Text(labelOf(option)) },
                colors = chipColors(),
            )
        }
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primary,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
)

private val SWIM_STROKES = listOf("freestyle", "breaststroke", "backstroke", "butterfly", "mixed")
private val YOGA_STYLES = listOf("hatha", "vinyasa", "power", "yin")

@Composable
private fun strokeLabel(value: String): String = when (value) {
    "freestyle" -> stringResource(R.string.activity_stroke_freestyle)
    "breaststroke" -> stringResource(R.string.activity_stroke_breaststroke)
    "backstroke" -> stringResource(R.string.activity_stroke_backstroke)
    "butterfly" -> stringResource(R.string.activity_stroke_butterfly)
    else -> stringResource(R.string.activity_stroke_mixed)
}

@Composable
private fun yogaStyleLabel(value: String): String = when (value) {
    "hatha" -> stringResource(R.string.activity_yoga_hatha)
    "vinyasa" -> stringResource(R.string.activity_yoga_vinyasa)
    "power" -> stringResource(R.string.activity_yoga_power)
    else -> stringResource(R.string.activity_yoga_yin)
}

@Composable
private fun intensityLabel(intensity: ActivityIntensity): String = when (intensity) {
    ActivityIntensity.Low -> stringResource(R.string.activity_intensity_low)
    ActivityIntensity.Medium -> stringResource(R.string.activity_intensity_medium)
    ActivityIntensity.High -> stringResource(R.string.activity_intensity_high)
}

@Composable
internal fun activityLabel(type: ActivityType): String = when (type) {
    ActivityType.Walking -> stringResource(R.string.activity_walking)
    ActivityType.Running -> stringResource(R.string.activity_running)
    ActivityType.Cycling -> stringResource(R.string.activity_cycling)
    ActivityType.Swimming -> stringResource(R.string.activity_swimming)
    ActivityType.StrengthTraining -> stringResource(R.string.activity_strength_training)
    ActivityType.Hiit -> stringResource(R.string.activity_hiit)
    ActivityType.JumpRope -> stringResource(R.string.activity_jump_rope)
    ActivityType.Rowing -> stringResource(R.string.activity_rowing)
    ActivityType.Elliptical -> stringResource(R.string.activity_elliptical)
    ActivityType.Yoga -> stringResource(R.string.activity_yoga)
}
