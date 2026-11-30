package com.zc.phonoplayer.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext

/**
 * Phonoplayer's theme: warm neutral surfaces with one brass accent, Space
 * Grotesk headings and Inter UI text.
 *
 * @param darkTheme dark is the designed hero look; by default the theme
 *   follows the system setting ("System" in Settings).
 * @param dynamicColor use wallpaper colors on Android 12+ ("Wallpaper colors"
 *   in Settings). Off by default so the brand palette is what people see.
 */
@Composable
public fun PhonoplayerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        useDynamic -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> PhonoDarkColorScheme
        else -> PhonoLightColorScheme
    }
    val phonoColors = when {
        useDynamic -> dynamicPhonoColors(colorScheme, darkTheme)
        darkTheme -> DarkPhonoColors
        else -> LightPhonoColors
    }

    CompositionLocalProvider(
        LocalPhonoColors provides phonoColors,
        LocalPhonoSpacing provides PhonoSpacing(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PhonoTypography,
            shapes = PhonoShapes,
            content = content,
        )
    }
}

/**
 * Tokens Material 3 has no slot for. Colors, type and shapes that do have a
 * Material role are read from `MaterialTheme` as usual.
 */
public object PhonoTheme {
    public val colors: PhonoColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPhonoColors.current

    public val spacing: PhonoSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalPhonoSpacing.current
}
