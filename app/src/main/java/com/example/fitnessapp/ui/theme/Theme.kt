package com.example.fitnessapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/*
 * KINETIC — Stitch project 1908550669535110852.
 * Colours: tokens.colors + tokens.surface. Shapes: tokens.radius.
 */

private val DarkColorScheme = darkColorScheme(
    primary = KineticDarkPrimary,
    onPrimary = KineticDarkOnPrimary,
    primaryContainer = KineticDarkPrimaryContainer,
    onPrimaryContainer = KineticDarkOnPrimaryContainer,
    inversePrimary = KineticDarkInversePrimary,
    secondary = KineticDarkSecondary,
    onSecondary = KineticDarkOnSecondary,
    secondaryContainer = KineticDarkSecondaryContainer,
    onSecondaryContainer = KineticDarkOnSecondaryContainer,
    tertiary = KineticDarkTertiary,
    onTertiary = KineticDarkOnTertiary,
    tertiaryContainer = KineticDarkTertiaryContainer,
    onTertiaryContainer = KineticDarkOnTertiaryContainer,
    background = KineticDarkBackground,
    onBackground = KineticDarkOnBackground,
    surface = KineticDarkSurface,
    onSurface = KineticDarkOnSurface,
    surfaceVariant = KineticDarkSurfaceVariant,
    onSurfaceVariant = KineticDarkOnSurfaceVariant,
    surfaceContainerLowest = KineticDarkSurfaceContainerLowest,
    surfaceContainerLow = KineticDarkSurfaceContainerLow,
    surfaceContainer = KineticDarkSurfaceContainer,
    surfaceContainerHigh = KineticDarkSurfaceContainerHigh,
    surfaceContainerHighest = KineticDarkSurfaceContainerHighest,
    surfaceBright = KineticDarkSurfaceBright,
    surfaceDim = KineticDarkSurfaceDim,
    outline = KineticDarkOutline,
    outlineVariant = KineticDarkOutlineVariant,
    error = KineticDarkError,
    onError = KineticDarkOnError,
    errorContainer = KineticDarkErrorContainer,
    onErrorContainer = KineticDarkOnErrorContainer,
    inverseSurface = KineticDarkInverseSurface,
    inverseOnSurface = KineticDarkInverseOnSurface,
    scrim = KineticDarkScrim,
    surfaceTint = KineticDarkPrimary,
)

private val LightColorScheme = lightColorScheme(
    primary = KineticLightPrimary,
    onPrimary = KineticLightOnPrimary,
    primaryContainer = KineticLightPrimaryContainer,
    onPrimaryContainer = KineticLightOnPrimaryContainer,
    inversePrimary = KineticLightInversePrimary,
    secondary = KineticLightSecondary,
    onSecondary = KineticLightOnSecondary,
    secondaryContainer = KineticLightSecondaryContainer,
    onSecondaryContainer = KineticLightOnSecondaryContainer,
    tertiary = KineticLightTertiary,
    onTertiary = KineticLightOnTertiary,
    tertiaryContainer = KineticLightTertiaryContainer,
    onTertiaryContainer = KineticLightOnTertiaryContainer,
    background = KineticLightBackground,
    onBackground = KineticLightOnBackground,
    surface = KineticLightSurface,
    onSurface = KineticLightOnSurface,
    surfaceVariant = KineticLightSurfaceVariant,
    onSurfaceVariant = KineticLightOnSurfaceVariant,
    surfaceContainerLowest = KineticLightSurfaceContainerLowest,
    surfaceContainerLow = KineticLightSurfaceContainerLow,
    surfaceContainer = KineticLightSurfaceContainer,
    surfaceContainerHigh = KineticLightSurfaceContainerHigh,
    surfaceContainerHighest = KineticLightSurfaceContainerHighest,
    surfaceBright = KineticLightSurfaceBright,
    surfaceDim = KineticLightSurfaceDim,
    outline = KineticLightOutline,
    outlineVariant = KineticLightOutlineVariant,
    error = KineticLightError,
    onError = KineticLightOnError,
    errorContainer = KineticLightErrorContainer,
    onErrorContainer = KineticLightOnErrorContainer,
    inverseSurface = KineticLightInverseSurface,
    inverseOnSurface = KineticLightInverseOnSurface,
    scrim = KineticLightScrim,
    surfaceTint = KineticLightPrimary,
)

/** Radius tokens: sm 8, DEFAULT 12, md 16, lg 20, xl 24, full 9999. */
private val KineticShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/**
 * App theme.
 *
 * Dynamic colour defaults to off: the KINETIC palette is part of the product
 * identity, so Android 12+ wallpaper colours would override it. Pass
 * `dynamicColor = true` only for previews that test that behaviour.
 */
@Composable
fun FitnessAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KineticShapes,
        content = content,
    )
}
