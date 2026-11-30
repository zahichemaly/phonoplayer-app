package com.zc.phonoplayer.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.zc.phonoplayer.core.designsystem.R

// Downloadable Fonts from Google Play services, so no font files ship in the
// repo. Where the provider is missing (no Play services), text falls back to
// the system sans serif with the same sizes and weights.
private val GoogleFontsProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.phono_google_fonts_certs,
)

private val SpaceGroteskFont = GoogleFont("Space Grotesk")
private val InterFont = GoogleFont("Inter")

/** Headings: display, headline and title roles. */
internal val SpaceGrotesk = FontFamily(
    Font(googleFont = SpaceGroteskFont, fontProvider = GoogleFontsProvider, weight = FontWeight.Medium),
    Font(googleFont = SpaceGroteskFont, fontProvider = GoogleFontsProvider, weight = FontWeight.SemiBold),
    Font(googleFont = SpaceGroteskFont, fontProvider = GoogleFontsProvider, weight = FontWeight.Bold),
)

/** UI text: body and label roles. */
internal val Inter = FontFamily(
    Font(googleFont = InterFont, fontProvider = GoogleFontsProvider, weight = FontWeight.Normal),
    Font(googleFont = InterFont, fontProvider = GoogleFontsProvider, weight = FontWeight.Medium),
    Font(googleFont = InterFont, fontProvider = GoogleFontsProvider, weight = FontWeight.SemiBold),
    Font(googleFont = InterFont, fontProvider = GoogleFontsProvider, weight = FontWeight.Bold),
)

private val Tight = (-0.02).em

private fun heading(size: Int, lineHeight: Int, letterSpacing: TextUnit = Tight) =
    TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing,
    )

private fun text(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
)

/**
 * The spec's type scale ("Type" in docs/design/README.md) on Material 3 roles.
 *
 * | Role | Spec | Used for |
 * |---|---|---|
 * | displayLarge | Display 32 / 38 | Screen titles: Songs, Albums, Settings |
 * | displayMedium | 30 / 36 | Home greeting, album title |
 * | displaySmall | 28 / 34 | (no spec use yet) |
 * | headlineLarge | Headline 26 / 32 | Now Playing title, Home card title |
 * | headlineMedium | 24 / 30 | Liked songs card title |
 * | headlineSmall | 22 / 28 | Dialog titles |
 * | titleLarge | Title 20 | Section headers ("Recently played") |
 * | titleMedium | 17 | Queue section headers |
 * | titleSmall | Body strong 15 / 600 | List titles |
 * | bodyLarge | 15 / 400 | Default text |
 * | bodyMedium | Body 13 | Secondary lines, counts |
 * | bodySmall | 12 | Small captions, mini player artist |
 * | labelLarge | 14 / 600 | Buttons, chips, selected nav label, mini player title |
 * | labelMedium | 12 / 600 | Small buttons |
 * | labelSmall | Label 11, +0.1 em, 700 | Overlines. Uppercase the string: CONTINUE LISTENING |
 *
 * Numbers in lists and timers use [withTabularNumbers].
 */
internal val PhonoTypography = Typography(
    displayLarge = heading(size = 32, lineHeight = 38),
    displayMedium = heading(size = 30, lineHeight = 36),
    displaySmall = heading(size = 28, lineHeight = 34),
    headlineLarge = heading(size = 26, lineHeight = 32),
    headlineMedium = heading(size = 24, lineHeight = 30),
    headlineSmall = heading(size = 22, lineHeight = 28),
    titleLarge = heading(size = 20, lineHeight = 26, letterSpacing = 0.em),
    titleMedium = heading(size = 17, lineHeight = 22, letterSpacing = 0.em),
    titleSmall = text(size = 15, lineHeight = 20, weight = FontWeight.SemiBold),
    bodyLarge = text(size = 15, lineHeight = 22, weight = FontWeight.Normal),
    bodyMedium = text(size = 13, lineHeight = 18, weight = FontWeight.Normal),
    bodySmall = text(size = 12, lineHeight = 16, weight = FontWeight.Normal),
    labelLarge = text(size = 14, lineHeight = 20, weight = FontWeight.SemiBold),
    labelMedium = text(size = 12, lineHeight = 16, weight = FontWeight.SemiBold),
    labelSmall = text(size = 11, lineHeight = 14, weight = FontWeight.Bold).copy(letterSpacing = 0.1.em),
)

/** Tabular (fixed-width) figures, for durations, timers and counts in lists. */
public fun TextStyle.withTabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")
