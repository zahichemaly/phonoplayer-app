package com.zc.phonoplayer.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/** The spec promises every text token meets 4.5:1 on Background in its theme. */
class ColorContrastTest {

    @Test
    fun `dark text tokens meet 4_5 to 1 on the background`() {
        assertTextReadable(PhonoDarkColorScheme, DarkPhonoColors, theme = "dark")
    }

    @Test
    fun `light text tokens meet 4_5 to 1 on the background`() {
        assertTextReadable(PhonoLightColorScheme, LightPhonoColors, theme = "light")
    }

    @Test
    fun `content on brass is readable in both themes`() {
        listOf(PhonoDarkColorScheme, PhonoLightColorScheme).forEach { scheme ->
            assertContrast("onPrimary on primary", scheme.onPrimary, scheme.primary, minimum = 4.5)
        }
    }

    @Test
    fun `selected nav items are readable on their capsule over glass`() {
        // The capsule (brass soft) sits on the glass nav bar, over the screen.
        // Light is the tight one: 4.55:1 here, 4.22:1 if it sat on Background.
        listOf(
            PhonoDarkColorScheme to DarkPhonoColors,
            PhonoLightColorScheme to LightPhonoColors,
        ).forEach { (scheme, phono) ->
            val glass = phono.glass.compositeOver(scheme.background)
            val capsule = scheme.secondaryContainer.compositeOver(glass)
            assertContrast("onSecondaryContainer on its capsule", scheme.onSecondaryContainer, capsule, minimum = 4.5)
        }
    }

    private fun assertTextReadable(scheme: ColorScheme, phono: PhonoColors, theme: String) {
        val background = scheme.background
        assertContrast("$theme onSurface", scheme.onSurface, background, minimum = 4.5)
        assertContrast("$theme onSurfaceVariant", scheme.onSurfaceVariant, background, minimum = 4.5)
        assertContrast("$theme textTertiary", phono.textTertiary, background, minimum = 4.5)
        assertContrast("$theme primary (brass text)", scheme.primary, background, minimum = 4.5)
    }

    private fun assertContrast(name: String, foreground: Color, background: Color, minimum: Double) {
        val ratio = contrast(foreground, background)
        assertTrue("$name contrast is ${"%.2f".format(ratio)}:1, below $minimum:1", ratio >= minimum)
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }
}
