package com.zc.phonoplayer.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand palette from docs/design/README.md ("Color tokens") and the `.pp` /
// `.pp.light` custom properties in docs/design/canvas. Raw colors live only in
// this file; everything else reads MaterialTheme.colorScheme or PhonoTheme.colors.

// Dark
internal val DarkBackground = Color(0xFF0F0E0D)
internal val DarkSurface = Color(0xFF181614)
internal val DarkCard = Color(0xFF201D1A)
internal val DarkCardHigh = Color(0xFF25221E) // between Card and Card raised
internal val DarkCardRaised = Color(0xFF2B2723)
internal val DarkOutline = Color(0x1AF4ECE0) // #F4ECE0 at 10%
internal val DarkText = Color(0xFFF4EEE6)
internal val DarkTextSecondary = Color(0xFFABA195)
internal val DarkTextTertiary = Color(0xFF8A8177)
internal val DarkBrass = Color(0xFFE3AE64)
internal val DarkOnBrass = Color(0xFF221707)
internal val DarkBrassSoft = Color(0x26E3AE64) // #E3AE64 at 15%
internal val DarkBrassContainer = Color(0xFF2F261A) // Brass soft over Background, opaque
internal val DarkGlass = Color(0xB8221F1C) // #221F1C at 72%
internal val DarkGlassBorder = Color(0x1AFFF0DC) // #FFF0DC at 10%
internal val DarkGlassShadow = Color(0x66000000) // black at 40%
internal val DarkDiscShadow = Color(0x61000000) // black at 38%
internal val DarkDiscRim = Color(0x12FFFFFF) // white at 7%
internal val DarkSleeveShadow = Color(0x80000000) // black at 50%

// Light
internal val LightBackground = Color(0xFFF4F0EA)
internal val LightSurface = Color(0xFFFFFFFF)
internal val LightCard = Color(0xFFECE6DE)
internal val LightCardHigh = Color(0xFFE6DFD6) // between Card and Card raised
internal val LightCardRaised = Color(0xFFE1D9CE)
internal val LightOutline = Color(0x1F281E14) // #281E14 at 12%
internal val LightText = Color(0xFF1B1714)
internal val LightTextSecondary = Color(0xFF5E554B)
internal val LightTextTertiary = Color(0xFF72695E)
internal val LightBrass = Color(0xFF8E5F17)
internal val LightOnBrass = Color(0xFFFFF8EE)
internal val LightBrassSoft = Color(0x24B07A28) // #B07A28 at 14%
internal val LightBrassContainer = Color(0xFFEADFCF) // Brass soft over Background, opaque
internal val LightGlass = Color(0xCCFFFCF7) // #FFFCF7 at 80%
internal val LightGlassBorder = Color(0x1A281E14) // #281E14 at 10%
internal val LightGlassShadow = Color(0x29462D14) // warm brown at 16%
internal val LightDiscShadow = Color(0x38462D14) // warm brown at 22%
internal val LightDiscRim = Color(0x14000000) // black at 8%
internal val LightSleeveShadow = Color(0x38462D14) // warm brown at 22%, like the disc shadow

/**
 * Brand dark scheme. One accent: brass is primary, and secondary and tertiary
 * repeat it so no Material component falls back to the baseline purple.
 */
internal val PhonoDarkColorScheme: ColorScheme = darkColorScheme(
    primary = DarkBrass,
    onPrimary = DarkOnBrass,
    primaryContainer = DarkBrassContainer,
    onPrimaryContainer = DarkBrass,
    inversePrimary = LightBrass,
    secondary = DarkBrass,
    onSecondary = DarkOnBrass,
    secondaryContainer = DarkBrassSoft,
    onSecondaryContainer = DarkBrass,
    tertiary = DarkBrass,
    onTertiary = DarkOnBrass,
    tertiaryContainer = DarkBrassContainer,
    onTertiaryContainer = DarkBrass,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkBackground,
    onSurface = DarkText,
    surfaceVariant = DarkCardRaised,
    onSurfaceVariant = DarkTextSecondary,
    surfaceTint = DarkBrass,
    inverseSurface = DarkText,
    inverseOnSurface = LightText,
    outline = DarkTextTertiary,
    outlineVariant = DarkOutline,
    surfaceBright = DarkCardRaised,
    surfaceDim = DarkBackground,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkCardHigh,
    surfaceContainerHighest = DarkCardRaised,
)

/** Brand light scheme, mapped the same way as [PhonoDarkColorScheme]. */
internal val PhonoLightColorScheme: ColorScheme = lightColorScheme(
    primary = LightBrass,
    onPrimary = LightOnBrass,
    primaryContainer = LightBrassContainer,
    onPrimaryContainer = LightBrass,
    inversePrimary = DarkBrass,
    secondary = LightBrass,
    onSecondary = LightOnBrass,
    secondaryContainer = LightBrassSoft,
    onSecondaryContainer = LightBrass,
    tertiary = LightBrass,
    onTertiary = LightOnBrass,
    tertiaryContainer = LightBrassContainer,
    onTertiaryContainer = LightBrass,
    background = LightBackground,
    onBackground = LightText,
    surface = LightBackground,
    onSurface = LightText,
    surfaceVariant = LightCardRaised,
    onSurfaceVariant = LightTextSecondary,
    surfaceTint = LightBrass,
    inverseSurface = DarkCard,
    inverseOnSurface = DarkText,
    outline = LightTextTertiary,
    outlineVariant = LightOutline,
    surfaceBright = LightSurface,
    surfaceDim = LightCardRaised,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightCardHigh,
    surfaceContainerHighest = LightCardRaised,
)

// Disc materials (PhonoDisc). The same in both themes, like a real record.
internal val VinylBlack = Color(0xFF0D0C0B)
internal val VinylGroove = Color(0xFF0E0D0C)
internal val VinylGrooveSheen = Color(0xFF1A1917)
internal val LabelPaper = Color(0xFFF3EBDD)
internal val LabelInk = Color(0xFF2A221A)
internal val BrassLabelLight = Color(0xFFF6D49A)
internal val BrassLabelMid = Color(0xFFC48A36)
internal val BrassLabelDark = Color(0xFF9A6620)
internal val SpindleLight = Color(0xFFF2EEE8)
internal val SpindleDark = Color(0xFF9A948B)
internal val LikedRed = Color(0xFFB8321A)

// Album sleeve (the album hero in AlbumDetail.dc.html), over the cover. The same in both themes.
internal val SleeveEdge = Color(0x1AFFFFFF) // white at 10%
internal val SleeveRingWear = Color(0x14FFFFFF) // white at 8%
internal val SleeveGloss = Color(0x24FFFFFF) // white at 14%

// Now Playing turntable (NowPlaying.dc.html). The same in both themes.
internal val RingLabelBand = Color(0x8C0C0A0E) // rgba(12,10,14,.55)
internal val RingLabelInk = Color(0xFFF4E7D6)
internal val TonearmSilverDark = Color(0xFF9C958B)
internal val TonearmSilverLight = Color(0xFFF1ECE4)
internal val TonearmSilverEdge = Color(0xFFA39C92)
internal val TonearmCounterweight = Color(0xFF6F6A63)
internal val TonearmHeadshell = Color(0xFFD9D3CA)
internal val TonearmCartridge = Color(0xFF1F1D1B)
internal val TonearmPivotDark = Color(0xFFA8742C)
internal val TonearmPivotCenter = Color(0xFF5B3F15)

// Colored vinyl, center to edge (`.v1`–`.v5` in Playlists.dc.html).
internal val VinylGoldStops = arrayOf(0f to Color(0xFFF7CF7A), 0.8f to Color(0xFFC98F2E), 1f to Color(0xFF8E5E16))
internal val VinylBlueStops = arrayOf(0f to Color(0xFF4A70D6), 0.85f to Color(0xFF1C2C6B))
internal val VinylSageStops = arrayOf(0f to Color(0xFFB3D0A9), 0.85f to Color(0xFF5F8A5B))
internal val VinylRedStops = arrayOf(0f to Color(0xFFFF8462), 0.85f to Color(0xFFB8321A))
internal val VinylVioletStops = arrayOf(0f to Color(0xFFB999FF), 0.85f to Color(0xFF5B34B8))
