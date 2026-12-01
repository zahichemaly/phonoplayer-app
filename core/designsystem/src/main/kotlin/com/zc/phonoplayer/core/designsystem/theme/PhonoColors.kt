package com.zc.phonoplayer.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Design tokens that have no Material 3 role. Read them through
 * [PhonoTheme.colors].
 *
 * @property textTertiary durations, track numbers and other quiet text.
 * @property glass fill of the floating bars (nav bar, mini player, Queue pills).
 * @property glassBorder the 1 dp border around glass.
 * @property glassShadow the soft drop shadow under glass.
 * @property discShadow the drop shadow under a [PhonoDisc][com.zc.phonoplayer.core.designsystem.component.PhonoDisc].
 * @property discRim the 1 dp highlight around a disc's edge.
 * @property sleeveShadow the shadow an album sleeve casts on the record beside it.
 * @property group the cards that group settings: Card in dark, Surface (white) in light.
 */
@Immutable
public data class PhonoColors(
    val textTertiary: Color,
    val glass: Color,
    val glassBorder: Color,
    val glassShadow: Color,
    val discShadow: Color,
    val discRim: Color,
    val sleeveShadow: Color,
    val group: Color,
)

internal val DarkPhonoColors = PhonoColors(
    textTertiary = DarkTextTertiary,
    glass = DarkGlass,
    glassBorder = DarkGlassBorder,
    glassShadow = DarkGlassShadow,
    discShadow = DarkDiscShadow,
    discRim = DarkDiscRim,
    sleeveShadow = DarkSleeveShadow,
    group = DarkCard,
)

internal val LightPhonoColors = PhonoColors(
    textTertiary = LightTextTertiary,
    glass = LightGlass,
    glassBorder = LightGlassBorder,
    glassShadow = LightGlassShadow,
    discShadow = LightDiscShadow,
    discRim = LightDiscRim,
    sleeveShadow = LightSleeveShadow,
    group = LightSurface,
)

/**
 * Custom tokens for a wallpaper (dynamic) color scheme, derived from its roles
 * so glass and quiet text follow the wallpaper too.
 */
internal fun dynamicPhonoColors(scheme: ColorScheme, darkTheme: Boolean): PhonoColors {
    val base = if (darkTheme) DarkPhonoColors else LightPhonoColors
    return base.copy(
        textTertiary = scheme.onSurfaceVariant.copy(alpha = 0.8f),
        glass = scheme.surfaceContainerHigh.copy(alpha = if (darkTheme) 0.72f else 0.80f),
        glassBorder = scheme.onSurface.copy(alpha = 0.10f),
        group = if (darkTheme) scheme.surfaceContainer else scheme.surfaceContainerLow,
    )
}

internal val LocalPhonoColors = staticCompositionLocalOf { DarkPhonoColors }
