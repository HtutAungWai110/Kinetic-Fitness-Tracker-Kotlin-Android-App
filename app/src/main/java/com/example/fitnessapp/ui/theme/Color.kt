package com.example.fitnessapp.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * KINETIC design system — Stitch project 1908550669535110852.
 *
 * Values are copied from the design-system manifest (tokens.colors and
 * tokens.surface). Light values come from each token's tone 0, dark values from
 * tone 1. A few on-colours are derived where the manifest does not define one
 * (see docs/design.md); they are marked below.
 */

// Light theme
val KineticLightBackground = Color(0xFFFFF8F7)
val KineticLightOnBackground = Color(0xFF271816)
val KineticLightSurface = Color(0xFFFFE9E6)
val KineticLightOnSurface = Color(0xFF5B403D)
val KineticLightSurfaceVariant = Color(0xFFFFDAD6)
val KineticLightOnSurfaceVariant = Color(0xFF5B403D)
val KineticLightSurfaceContainer = Color(0xFFFFE9E6)
val KineticLightSurfaceContainerLow = Color(0xFFFFF0EE)
val KineticLightSurfaceContainerHigh = Color(0xFFFFE2DE)
val KineticLightSurfaceContainerHighest = Color(0xFFF9DCD8)
val KineticLightSurfaceContainerLowest = Color(0xFFFFFFFF)
val KineticLightSurfaceBright = Color(0xFFFFF8F7)
val KineticLightSurfaceDim = Color(0xFFF1D3D0)
val KineticLightOutline = Color(0xFF8F6F6C)
val KineticLightOutlineVariant = Color(0xFFE4BEB9)
val KineticLightPrimary = Color(0xFF93000B)
val KineticLightOnPrimary = Color(0xFFFFFFFF) // derived
val KineticLightPrimaryContainer = Color(0xFFFFDAD6)
val KineticLightOnPrimaryContainer = Color(0xFF690005)
val KineticLightInversePrimary = Color(0xFFFFB4AB)
val KineticLightSecondary = Color(0xFF9F3F37)
val KineticLightOnSecondary = Color(0xFFFFFFFF) // derived
val KineticLightSecondaryContainer = Color(0xFFFF897D)
val KineticLightOnSecondaryContainer = Color(0xFF61110F)
val KineticLightTertiary = Color(0xFF93000B)
val KineticLightOnTertiary = Color(0xFFFFFFFF) // derived
val KineticLightTertiaryContainer = Color(0xFFFFDAD6) // derived
val KineticLightOnTertiaryContainer = Color(0xFF690005) // derived
val KineticLightError = Color(0xFFBA1A1A)
val KineticLightOnError = Color(0xFFFFFFFF) // derived
val KineticLightErrorContainer = Color(0xFFFFDAD6)
val KineticLightOnErrorContainer = Color(0xFF93000A)
val KineticLightInverseSurface = Color(0xFF3E2C2A)
val KineticLightInverseOnSurface = Color(0xFFF9DCD8)
val KineticLightScrim = Color(0xFF000000)

// Dark theme
val KineticDarkBackground = Color(0xFF1E100E)
val KineticDarkOnBackground = Color(0xFFF9DCD8)
val KineticDarkSurface = Color(0xFF2C1C1A)
val KineticDarkOnSurface = Color(0xFFE4BEB9)
val KineticDarkSurfaceVariant = Color(0xFF5B403D)
val KineticDarkOnSurfaceVariant = Color(0xFFE4BEB9)
val KineticDarkSurfaceContainer = Color(0xFF2C1C1A)
val KineticDarkSurfaceContainerLow = Color(0xFF271816)
val KineticDarkSurfaceContainerHigh = Color(0xFF372624)
val KineticDarkSurfaceContainerHighest = Color(0xFF43302E)
val KineticDarkSurfaceContainerLowest = Color(0xFF180A09)
val KineticDarkSurfaceBright = Color(0xFF473532)
val KineticDarkSurfaceDim = Color(0xFF1E100E)
val KineticDarkOutline = Color(0xFFAB8985)
val KineticDarkOutlineVariant = Color(0xFF5B403D)
val KineticDarkPrimary = Color(0xFFFFB4AB)
val KineticDarkOnPrimary = Color(0xFF690005)
val KineticDarkPrimaryContainer = Color(0xFFB91C1C)
val KineticDarkOnPrimaryContainer = Color(0xFFFFCDC7)
val KineticDarkInversePrimary = Color(0xFFB91C1C)
val KineticDarkSecondary = Color(0xFFFFB4AB)
val KineticDarkOnSecondary = Color(0xFF61110F)
val KineticDarkSecondaryContainer = Color(0xFF802822)
val KineticDarkOnSecondaryContainer = Color(0xFFFF9A8E)
val KineticDarkTertiary = Color(0xFFFFB4AB)
val KineticDarkOnTertiary = Color(0xFF690005)
val KineticDarkTertiaryContainer = Color(0xFFBF0715)
val KineticDarkOnTertiaryContainer = Color(0xFFFFCDC7)
val KineticDarkError = Color(0xFFFFB4AB)
val KineticDarkOnError = Color(0xFF690005)
val KineticDarkErrorContainer = Color(0xFF93000A)
val KineticDarkOnErrorContainer = Color(0xFFFFDAD6)
val KineticDarkInverseSurface = Color(0xFFF9DCD8)
val KineticDarkInverseOnSurface = Color(0xFF3E2C2A)
val KineticDarkScrim = Color(0xFF000000)

/** Brand accent used for emphasis outside the Material roles (badges, streaks). */
val KineticAccent = Color(0xFFDC2626)

/*
 * Home header controls (account pill, header action).
 *
 * The Stitch Home screen paints these with its page-level `light-primary-container`
 * (#B91C1C) and `light-on-primary-container` (#FFCDC7), not with the design-system
 * primary-container role (#FFDAD6). The value is identical in both themes, so one
 * token covers light and dark.
 */
val KineticHeaderControl = Color(0xFFB91C1C)
val KineticHeaderControlContent = Color(0xFFFFFFFF)
val KineticHeaderControlBorder = Color(0xFFFFCDC7)
