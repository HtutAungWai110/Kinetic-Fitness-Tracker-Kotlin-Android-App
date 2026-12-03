package com.example.fitnessapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.fitnessapp.R

/*
 * KINETIC type scale — Stitch project 1908550669535110852 (tokens.type).
 *
 * The three families are Google Fonts variable fonts bundled in res/font
 * (SIL Open Font License, see docs/fonts/). Variation settings only take effect
 * on API 26+; API 24–25 render the default instance with synthetic weight.
 */

@OptIn(ExperimentalTextApi::class)
private fun kineticFont(resource: Int, weight: Int) = Font(
    resId = resource,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/** Display and headline family: condensed, poster-scale. */
val SofiaSansCondensed = FontFamily(
    kineticFont(R.font.sofia_sans_condensed, 700),
    kineticFont(R.font.sofia_sans_condensed, 800),
)

/** UI family for titles, body copy, and labels. */
val AfacadFlux = FontFamily(
    kineticFont(R.font.afacad_flux, 400),
    kineticFont(R.font.afacad_flux, 500),
    kineticFont(R.font.afacad_flux, 600),
    kineticFont(R.font.afacad_flux, 700),
)

/** Numerals for workout metrics, streaks, and timestamps. */
val SourceCodePro = FontFamily(
    kineticFont(R.font.source_code_pro, 500),
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = SofiaSansCondensed,
        fontWeight = FontWeight.W800,
        fontSize = 52.sp,
        lineHeight = 54.sp,
        letterSpacing = (-1).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = SofiaSansCondensed,
        fontWeight = FontWeight.W800,
        fontSize = 40.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = SofiaSansCondensed,
        fontWeight = FontWeight.W700,
        fontSize = 32.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = SofiaSansCondensed,
        fontWeight = FontWeight.W700,
        fontSize = 32.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = SofiaSansCondensed,
        fontWeight = FontWeight.W700,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),
    // Not a KINETIC token: sized between Headline MD and Title LG.
    headlineSmall = TextStyle(
        fontFamily = SofiaSansCondensed,
        fontWeight = FontWeight.W700,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = AfacadFlux,
        fontWeight = FontWeight.W600,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AfacadFlux,
        fontWeight = FontWeight.W600,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = AfacadFlux,
        fontWeight = FontWeight.W600,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = AfacadFlux,
        fontWeight = FontWeight.W400,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = AfacadFlux,
        fontWeight = FontWeight.W400,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp,
    ),
    // Not a KINETIC token: Body MD at label scale.
    bodySmall = TextStyle(
        fontFamily = AfacadFlux,
        fontWeight = FontWeight.W400,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = AfacadFlux,
        fontWeight = FontWeight.W600,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = AfacadFlux,
        fontWeight = FontWeight.W600,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = AfacadFlux,
        fontWeight = FontWeight.W500,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    ),
)

/**
 * Tabular numerals for distances, durations, and streak counts.
 *
 * Not part of Material's [Typography]; apply it explicitly, e.g.
 * `style = KineticTypography.monoMedium` on a metric value.
 */
object KineticTypography {
    val monoMedium = TextStyle(
        fontFamily = SourceCodePro,
        fontWeight = FontWeight.W500,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    )
}
