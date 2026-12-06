package com.example.fitnessapp.ui.routine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.ActivityIntensity
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticBottomBar
import com.example.fitnessapp.ui.components.KineticPrimaryButton
import com.example.fitnessapp.ui.components.KineticTab
import com.example.fitnessapp.ui.theme.KineticSpacing

@Composable
internal fun RoutinePersonalizationRoute(
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onGoals: () -> Unit,
    onProfile: () -> Unit,
    viewModel: RoutinePersonalizationViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RoutinePersonalizationScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onHome = onHome,
        onHistory = onHistory,
        onGoals = onGoals,
        onProfile = onProfile,
    )
}

@Composable
internal fun RoutinePersonalizationScreen(
    state: RoutinePersonalizationUiState,
    onEvent: (RoutinePersonalizationEvent) -> Unit,
    onHome: () -> Unit = {},
    onHistory: () -> Unit = {},
    onGoals: () -> Unit = {},
    onProfile: () -> Unit = {},
) {
    val editing = state.drafts.firstOrNull { it.activityType == state.editingType }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            KineticBottomBar(
                current = KineticTab.Personalize,
                onHome = onHome,
                onPersonalize = {},
                onHistory = onHistory,
                onGoals = onGoals,
                onProfile = onProfile,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState())
                .padding(horizontal = KineticSpacing.lg, vertical = KineticSpacing.md),
            verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
        ) {
            Text(stringResource(R.string.routine_title).uppercase(), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.routine_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            state.failure?.let { AuthBanner(message = it.bannerMessage(), isError = true) }

            if (state.isLoading) {
                Box(Modifier.fillMaxWidth().padding(KineticSpacing.xl), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                RoutineCompareCard(goal = state.goalCalories, burned = state.burnedCalories, estimated = state.estimatedTotal)

                Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
                    KineticPrimaryButton(
                        text = stringResource(R.string.routine_auto_configure),
                        onClick = { onEvent(RoutinePersonalizationEvent.AutoConfigure) },
                        modifier = Modifier.weight(1f),
                        enabled = state.selectedDrafts.isNotEmpty(),
                    )
                }

                Text(stringResource(R.string.routine_pick_activities).uppercase(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                state.drafts.forEach { draft ->
                    RoutineDraftRow(
                        draft = draft,
                        weightKg = state.weightKg,
                        onToggle = { onEvent(RoutinePersonalizationEvent.ToggleActivity(draft.activityType)) },
                        onConfigure = { onEvent(RoutinePersonalizationEvent.EditActivity(draft.activityType)) },
                    )
                }

                Spacer(Modifier.height(KineticSpacing.sm))
                KineticPrimaryButton(
                    text = if (state.isSaving) stringResource(R.string.routine_saving) else stringResource(R.string.routine_save),
                    onClick = { onEvent(RoutinePersonalizationEvent.Save) },
                    enabled = !state.isSaving,
                    loading = state.isSaving,
                )
            }
        }
    }

    if (editing != null) {
        ManualConfigDialog(
            draft = editing,
            onEvent = onEvent,
            onDismiss = { onEvent(RoutinePersonalizationEvent.EditActivity(null)) },
        )
    }
}

@Composable
private fun RoutineCompareCard(goal: Int, burned: Int, estimated: Int) {
    val remaining = (goal - burned).coerceAtLeast(0)
    val progress = if (goal > 0) (estimated.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "routinePersonalizeProgress",
    )
    val onTrack = goal > 0 && estimated >= remaining
    val ringColor = if (onTrack) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(KineticSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 9.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(color = track, startAngle = -90f, sweepAngle = 360f, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Round))
                    if (animatedProgress > 0f) {
                        drawArc(color = ringColor, startAngle = -90f, sweepAngle = 360f * animatedProgress, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Round))
                    }
                }
                Text(text = "${(animatedProgress * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.routine_compare_title).uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "${estimated} / ${goal} kcal",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = when {
                        goal <= 0 -> stringResource(R.string.routine_no_goal)
                        onTrack -> stringResource(R.string.home_routine_on_track)
                        else -> stringResource(R.string.home_routine_remaining_to_goal, (remaining - estimated).coerceAtLeast(0).toString())
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (onTrack) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RoutineDraftRow(
    draft: RoutineDraft,
    weightKg: Double,
    onToggle: () -> Unit,
    onConfigure: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { if (draft.selected) onConfigure() else onToggle() },
        shape = RoundedCornerShape(16.dp),
        color = if (draft.selected) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = if (draft.selected) 4.dp else 2.dp,
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onToggle, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (draft.selected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (draft.selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column {
                    Text(draft.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    val detail = if (draft.selected) "${draft.durationMinutes} min · ~${estimateCalories(draft, weightKg)} kcal" else stringResource(R.string.routine_tap_to_add)
                    Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (draft.selected) {
                TextButton(onClick = onConfigure) { Text(stringResource(R.string.routine_edit).uppercase()) }
            }
        }
    }
}

@Composable
private fun ManualConfigDialog(
    draft: RoutineDraft,
    onEvent: (RoutinePersonalizationEvent) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.routine_configure_title, draft.title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = draft.title,
                    onValueChange = { onEvent(RoutinePersonalizationEvent.TitleChanged(draft.activityType, it)) },
                    label = { Text(stringResource(R.string.activity_title_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = draft.durationMinutes,
                    onValueChange = { onEvent(RoutinePersonalizationEvent.DurationChanged(draft.activityType, it)) },
                    label = { Text(stringResource(R.string.activity_duration_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    suffix = { Text(stringResource(R.string.activity_minutes_suffix)) },
                )
                Text(stringResource(R.string.activity_intensity_label), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActivityIntensity.entries.forEach { option ->
                        FilterChip(
                            selected = draft.intensity == option,
                            onClick = { onEvent(RoutinePersonalizationEvent.IntensityChanged(draft.activityType, option)) },
                            label = { Text(option.name) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
                        )
                    }
                }

                when (draft.activityType) {
                    ActivityType.Walking, ActivityType.Running, ActivityType.Cycling -> {
                        OutlinedTextField(value = draft.distance, onValueChange = { onEvent(RoutinePersonalizationEvent.DistanceChanged(draft.activityType, it)) }, label = { Text(stringResource(R.string.activity_distance_label)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), suffix = { Text(draft.distanceUnit.label) })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DistanceUnit.entries.forEach { u -> FilterChip(selected = draft.distanceUnit == u, onClick = { onEvent(RoutinePersonalizationEvent.DistanceUnitChanged(draft.activityType, u)) }, label = { Text(u.label) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)) }
                        }
                        OutlinedTextField(value = draft.speed, onValueChange = { onEvent(RoutinePersonalizationEvent.SpeedChanged(draft.activityType, it)) }, label = { Text(stringResource(R.string.activity_speed_label)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), suffix = { Text(draft.speedUnit.label) })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SpeedUnit.entries.forEach { u -> FilterChip(selected = draft.speedUnit == u, onClick = { onEvent(RoutinePersonalizationEvent.SpeedUnitChanged(draft.activityType, u)) }, label = { Text(u.label) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)) }
                        }
                    }
                    ActivityType.StrengthTraining -> {
                        OutlinedTextField(value = draft.sets, onValueChange = { onEvent(RoutinePersonalizationEvent.SetsChanged(draft.activityType, it)) }, label = { Text(stringResource(R.string.activity_sets_label)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = draft.repsPerSet, onValueChange = { onEvent(RoutinePersonalizationEvent.RepsChanged(draft.activityType, it)) }, label = { Text(stringResource(R.string.activity_reps_label)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = draft.weightPerRep, onValueChange = { onEvent(RoutinePersonalizationEvent.WeightChanged(draft.activityType, it)) }, label = { Text(stringResource(R.string.activity_weight_label)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), suffix = { Text(draft.weightUnit.label) })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WeightUnit.entries.forEach { u -> FilterChip(selected = draft.weightUnit == u, onClick = { onEvent(RoutinePersonalizationEvent.WeightUnitChanged(draft.activityType, u)) }, label = { Text(u.label) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)) }
                        }
                    }
                    else -> {
                        Text(stringResource(R.string.routine_manual_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_ok)) } },
    )
}
