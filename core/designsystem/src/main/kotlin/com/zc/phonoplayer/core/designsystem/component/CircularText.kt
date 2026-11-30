package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.isSpecified
import kotlin.math.PI

// Text set along a circle around the drawing area's center, as printed on a
// record label: letters upright, baseline on the circle, reading clockwise.

/** Draws [text] centered on the top of a circle of [radius]. */
public fun DrawScope.drawTextOnArc(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    radius: Float,
) {
    val glyphs = measureGlyphs(measurer, text, style)
    val totalAngle = glyphs.sumOf { it.size.width.toDouble() } / radius
    drawGlyphs(glyphs, radius, startAngle = -totalAngle / 2.0, gap = 0f)
}

/**
 * Draws [text] once around a whole circle of [radius], starting at
 * [startDegrees] (0 is 12 o'clock) and spreading the letters evenly. Text too
 * long for the circle is drawn smaller.
 */
public fun DrawScope.drawTextAroundCircle(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    radius: Float,
    startDegrees: Float = NINE_O_CLOCK_DEGREES,
) {
    if (text.isEmpty()) return
    val circumference = (2 * PI * radius * AROUND_FILL).toFloat()
    var glyphs = measureGlyphs(measurer, text, style)
    val width = glyphs.sumOf { it.size.width.toDouble() }.toFloat()
    if (width > circumference) {
        val scale = circumference / width
        val smaller = style.copy(
            fontSize = if (style.fontSize.isSpecified) style.fontSize * scale else style.fontSize,
            letterSpacing = if (style.letterSpacing.isSpecified) style.letterSpacing * scale else style.letterSpacing,
        )
        glyphs = measureGlyphs(measurer, text, smaller)
    }
    val used = glyphs.sumOf { it.size.width.toDouble() }.toFloat()
    val gap = ((circumference - used) / glyphs.size).coerceAtLeast(0f)
    drawGlyphs(glyphs, radius, startAngle = startDegrees * PI / HALF_TURN_DEGREES, gap = gap)
}

private fun measureGlyphs(measurer: TextMeasurer, text: String, style: TextStyle): List<TextLayoutResult> =
    text.map { measurer.measure(it.toString(), style) }

/** Places [glyphs] one after another along the circle, from [startAngle] in radians, [gap] pixels apart. */
private fun DrawScope.drawGlyphs(glyphs: List<TextLayoutResult>, radius: Float, startAngle: Double, gap: Float) {
    var angle = startAngle
    glyphs.forEach { glyph ->
        val width = glyph.size.width
        val glyphAngle = angle + width / 2.0 / radius
        rotate(degrees = (glyphAngle * HALF_TURN_DEGREES / PI).toFloat(), pivot = center) {
            drawText(glyph, topLeft = Offset(center.x - width / 2f, center.y - radius - glyph.firstBaseline))
        }
        angle += (width + gap) / radius
    }
}

private const val HALF_TURN_DEGREES = 180.0

/** Where text set around a circle starts by default: 9 o'clock, reading over the top. */
private const val NINE_O_CLOCK_DEGREES = -90f

/** How much of the circle text set around it fills, leaving a little air where it starts and ends. */
private const val AROUND_FILL = 0.98
