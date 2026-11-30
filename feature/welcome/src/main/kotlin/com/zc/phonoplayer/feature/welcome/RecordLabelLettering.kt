package com.zc.phonoplayer.feature.welcome

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.PI

/**
 * The Welcome record's label: "PHONOPLAYER" arched across the top, a rule,
 * and "SIDE A · 33⅓ RPM" below the spindle, in the label's ink
 * ([LocalContentColor]). Laid out in the canvas's 100 × 100 label units, so it
 * scales with the record and ignores the font scale, like the rest of the
 * artwork.
 */
@Composable
internal fun RecordLabelLettering(modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val ink = LocalContentColor.current
    val headingFont = MaterialTheme.typography.displayLarge.fontFamily
    val textFont = MaterialTheme.typography.bodyMedium.fontFamily
    val title = stringResource(R.string.welcome_record_title)
    val side = stringResource(R.string.welcome_record_side)
    val speed = stringResource(R.string.welcome_record_speed)

    Canvas(modifier = modifier.fillMaxSize()) {
        val unit = size.minDimension / LABEL_UNITS
        drawCircle(ink.copy(alpha = RING_ALPHA), radius = RING_RADIUS * unit, style = Stroke(RING_WIDTH * unit))
        drawArcedText(
            measurer = measurer,
            text = title,
            style = TextStyle(
                color = ink,
                fontFamily = headingFont,
                fontWeight = FontWeight.Bold,
                fontSize = (TITLE_SIZE * unit).toSp(),
                letterSpacing = (TITLE_TRACKING * unit).toSp(),
            ),
            radius = TITLE_RADIUS * unit,
        )
        drawLine(
            color = ink.copy(alpha = RULE_ALPHA),
            start = Offset(RULE_START * unit, RULE_Y * unit),
            end = Offset(RULE_END * unit, RULE_Y * unit),
            strokeWidth = RULE_WIDTH * unit,
        )
        drawCenteredText(
            measurer = measurer,
            text = side,
            style = TextStyle(
                color = ink,
                fontFamily = headingFont,
                fontWeight = FontWeight.Bold,
                fontSize = (SIDE_SIZE * unit).toSp(),
                letterSpacing = (SIDE_TRACKING * unit).toSp(),
            ),
            baseline = SIDE_BASELINE * unit,
        )
        drawCenteredText(
            measurer = measurer,
            text = speed,
            style = TextStyle(
                color = ink,
                fontFamily = textFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = (SPEED_SIZE * unit).toSp(),
                letterSpacing = (SPEED_TRACKING * unit).toSp(),
            ),
            baseline = SPEED_BASELINE * unit,
        )
    }
}

/** Draws [text] centered on the top of a circle of [radius], its baseline on the circle. */
private fun DrawScope.drawArcedText(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    radius: Float,
) {
    val glyphs = text.map { measurer.measure(it.toString(), style) }
    val totalAngle = glyphs.sumOf { it.size.width.toDouble() } / radius
    var angle = -totalAngle / 2.0
    glyphs.forEach { glyph ->
        val width = glyph.size.width
        val glyphAngle = angle + width / 2.0 / radius
        rotate(degrees = (glyphAngle * DEGREES_PER_RADIAN).toFloat(), pivot = center) {
            drawText(glyph, topLeft = Offset(center.x - width / 2f, center.y - radius - glyph.firstBaseline))
        }
        angle += width / radius
    }
}

private fun DrawScope.drawCenteredText(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    baseline: Float,
) {
    val layout = measurer.measure(text, style)
    drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, baseline - layout.firstBaseline))
}

// Positions and sizes from the Welcome artboard's label SVG (viewBox 0 0 100 100).
private const val LABEL_UNITS = 100f
private const val RING_RADIUS = 46f
private const val RING_WIDTH = 0.6f
private const val RING_ALPHA = 0.35f
private const val TITLE_RADIUS = 37f
private const val TITLE_SIZE = 10f
private const val TITLE_TRACKING = 1.6f
private const val RULE_START = 30f
private const val RULE_END = 70f
private const val RULE_Y = 62f
private const val RULE_WIDTH = 0.8f
private const val RULE_ALPHA = 0.45f
private const val SIDE_SIZE = 7f
private const val SIDE_TRACKING = 1.2f
private const val SIDE_BASELINE = 74f
private const val SPEED_SIZE = 5.5f
private const val SPEED_TRACKING = 0.8f
private const val SPEED_BASELINE = 83f
private const val DEGREES_PER_RADIAN = 180.0 / PI
