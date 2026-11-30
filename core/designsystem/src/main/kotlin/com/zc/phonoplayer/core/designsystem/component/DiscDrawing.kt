package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.theme.BrassLabelDark
import com.zc.phonoplayer.core.designsystem.theme.BrassLabelLight
import com.zc.phonoplayer.core.designsystem.theme.BrassLabelMid
import com.zc.phonoplayer.core.designsystem.theme.LabelPaper
import com.zc.phonoplayer.core.designsystem.theme.SpindleDark
import com.zc.phonoplayer.core.designsystem.theme.SpindleLight
import com.zc.phonoplayer.core.designsystem.theme.VinylBlueStops
import com.zc.phonoplayer.core.designsystem.theme.VinylGoldStops
import com.zc.phonoplayer.core.designsystem.theme.VinylGroove
import com.zc.phonoplayer.core.designsystem.theme.VinylGrooveSheen
import com.zc.phonoplayer.core.designsystem.theme.VinylRedStops
import com.zc.phonoplayer.core.designsystem.theme.VinylSageStops
import com.zc.phonoplayer.core.designsystem.theme.VinylVioletStops

// Drawing for PhonoDisc's layers. Sizes are fractions of the disc's radius
// unless they say otherwise; values come from the `.disc` rules in
// docs/design/canvas.

/** Paper label diameter for colored vinyl, as a fraction of the disc's. */
internal const val PAPER_LABEL_FRACTION = 0.38f

internal enum class DiscShadow { Resting, StackFront, Turntable }

/** A shadow brush and the circle to fill with it. */
internal class DiscShadowBrush(val brush: Brush, val center: Offset, val radius: Float)

// Rotating faces ------------------------------------------------------------

internal fun DrawScope.drawPictureFace(art: Painter, radius: Float) {
    drawArtCropped(art, center, radius * 2f)
    drawFineGrooves(radius)
    // Thin label ring at about 34 % of the diameter.
    val ringRadius = radius * PICTURE_RING_FRACTION
    val light = 3.dp.toPx()
    val dark = 1.5.dp.toPx()
    drawCircle(Color.White.copy(alpha = 0.10f), ringRadius + light / 2f, style = Stroke(light))
    drawCircle(Color.Black.copy(alpha = 0.25f), ringRadius + dark / 2f, style = Stroke(dark))
}

internal fun DrawScope.drawRecordFace(art: Painter?, labelFraction: Float, radius: Float) {
    val labelRadius = radius * labelFraction
    // Vinyl with fine grooves: 1 dp bands alternating every 2 dp.
    val vinylRadius = radius * (1f - RECORD_VINYL_INSET)
    drawCircle(VinylGroove, vinylRadius)
    val band = 1.dp.toPx()
    var r = labelRadius + band * 1.5f
    while (r < vinylRadius) {
        drawCircle(VinylGrooveSheen, r, style = Stroke(band))
        r += band * 2f
    }
    // Faint track gaps.
    TrackGaps.forEach { (from, to) ->
        val width = (vinylRadius * (to - from)).coerceAtLeast(1f)
        drawCircle(Color.White.copy(alpha = 0.05f), vinylRadius * (from + to) / 2f, style = Stroke(width))
    }
    // Center label: the cover, or blank brass when there's no cover.
    if (art != null) {
        val labelPath = Path().apply { addOval(Rect(center, labelRadius)) }
        clipPath(labelPath) { drawArtCropped(art, center, labelRadius * 2f) }
    } else {
        drawCircle(litFromUpperLeft(center, labelRadius, BrassLabelStops), labelRadius)
    }
    val rim = 2.dp.toPx()
    drawCircle(Color.Black.copy(alpha = 0.45f), labelRadius + rim / 2f, style = Stroke(rim))
    val highlight = 1.dp.toPx()
    drawCircle(Color.White.copy(alpha = 0.12f), labelRadius - highlight / 2f, style = Stroke(highlight))
}

internal fun DrawScope.drawVinylFace(vinyl: PhonoVinyl, radius: Float) {
    val stops = when (vinyl) {
        PhonoVinyl.Gold -> VinylGoldStops
        PhonoVinyl.Blue -> VinylBlueStops
        PhonoVinyl.Sage -> VinylSageStops
        PhonoVinyl.Red -> VinylRedStops
        PhonoVinyl.Violet -> VinylVioletStops
    }
    drawCircle(Brush.radialGradient(colorStops = stops, center = center, radius = radius), radius)
    drawFineGrooves(radius)
    val labelRadius = radius * PAPER_LABEL_FRACTION
    val ring = 1.5.dp.toPx()
    drawCircle(Color.Black.copy(alpha = 0.25f), labelRadius + ring / 2f, style = Stroke(ring))
    drawCircle(LabelPaper, labelRadius)
}

/** Groove rings over art or color: 1 dp at 13 % black, every 2.6 dp. */
private fun DrawScope.drawFineGrooves(radius: Float) {
    val width = 1.dp.toPx()
    val period = 2.6.dp.toPx()
    val color = Color.Black.copy(alpha = 0.13f)
    var r = 1.6.dp.toPx() + width / 2f
    while (r < radius) {
        drawCircle(color, r, style = Stroke(width))
        r += period
    }
}

/** Draws [art] centered on [center], scaled to cover a [diameter] square. */
private fun DrawScope.drawArtCropped(art: Painter, center: Offset, diameter: Float) {
    val intrinsic = art.intrinsicSize
    val drawSize = if (intrinsic.isSpecified && intrinsic.width > 0f && intrinsic.height > 0f) {
        val scale = maxOf(diameter / intrinsic.width, diameter / intrinsic.height)
        Size(intrinsic.width * scale, intrinsic.height * scale)
    } else {
        Size(diameter, diameter)
    }
    translate(center.x - drawSize.width / 2f, center.y - drawSize.height / 2f) {
        with(art) { draw(drawSize) }
    }
}

/**
 * A circle lit from the upper left: CSS `radial-gradient(circle at 40% 35%, …)`
 * sized to the farthest corner. The brass label and the spindle use it.
 */
private fun litFromUpperLeft(center: Offset, radius: Float, stops: Array<Pair<Float, Color>>): Brush {
    val box = radius * 2f
    return Brush.radialGradient(
        colorStops = stops,
        center = Offset(center.x - radius + box * LIGHT_X, center.y - radius + box * LIGHT_Y),
        radius = box * LIGHT_REACH,
    )
}

// Static layers -------------------------------------------------------------

/** Two soft wedges of light, around 20–60° and 200–250°. Never rotates. */
internal fun sheenBrush(center: Offset): Brush = Brush.sweepGradient(colorStops = SheenStops, center = center)

internal fun DrawScope.drawSheen(brush: Brush, radius: Float) {
    rotate(SHEEN_START_DEGREES) { drawCircle(brush, radius) }
}

internal fun DrawScope.drawDiscCenter(center: PhonoDiscCenter, holeColor: Color, radius: Float) {
    when (center) {
        PhonoDiscCenter.Hole -> {
            val holeRadius = radius * HOLE_FRACTION
            drawCircle(holeColor, holeRadius)
            // Inset shadow from the top edge, then a faint light ring.
            drawCircle(
                brush = Brush.verticalGradient(
                    colorStops = HoleShadowStops,
                    startY = this.center.y - holeRadius,
                    endY = this.center.y + holeRadius,
                ),
                radius = holeRadius,
            )
            val ring = 1.dp.toPx()
            drawCircle(Color.White.copy(alpha = 0.14f), holeRadius + ring / 2f, style = Stroke(ring))
        }

        PhonoDiscCenter.Spindle -> {
            val spindleRadius = maxOf(radius * SPINDLE_FRACTION, 3.dp.toPx())
            drawCircle(
                color = Color.Black.copy(alpha = 0.45f),
                radius = spindleRadius + 1.dp.toPx(),
                center = this.center + Offset(0f, 1.dp.toPx()),
            )
            drawCircle(litFromUpperLeft(this.center, spindleRadius, SpindleStops), spindleRadius)
        }

        PhonoDiscCenter.None -> Unit
    }
}

/**
 * A soft circular drop shadow, drawn as a radial gradient that follows a
 * Gaussian blur's falloff. Scales with the disc: about 0 / 12 / 28 dp on a
 * 156 dp disc, smaller on list-sized discs.
 */
internal fun Density.discShadowBrush(
    kind: DiscShadow,
    color: Color,
    discCenter: Offset,
    radius: Float,
): DiscShadowBrush {
    val diameter = radius * 2f
    val shadow = when (kind) {
        DiscShadow.Resting -> ShadowGeometry(
            offsetX = 0f,
            offsetY = (diameter * RESTING_OFFSET).coerceIn(3.dp.toPx(), 12.dp.toPx()),
            blur = (diameter * RESTING_BLUR).coerceIn(8.dp.toPx(), 28.dp.toPx()),
            strength = 1f,
        )
        // Cast toward the record behind it: 10 / 8 / 22 dp on a 128 dp disc.
        DiscShadow.StackFront -> ShadowGeometry(
            offsetX = diameter * STACK_FRONT_OFFSET_X,
            offsetY = diameter * STACK_FRONT_OFFSET_Y,
            blur = diameter * STACK_FRONT_BLUR,
            strength = STACK_FRONT_STRENGTH,
        )
        // The deep shadow under the Now Playing record: 0 / 34 / 70 dp at 55 % on 324 dp.
        DiscShadow.Turntable -> ShadowGeometry(
            offsetX = 0f,
            offsetY = diameter * TURNTABLE_OFFSET,
            blur = diameter * TURNTABLE_BLUR,
            strength = TURNTABLE_STRENGTH,
        )
    }
    val sigma = shadow.blur / 2f
    val outer = radius + SHADOW_EXTENT_SIGMAS * sigma
    val alpha = (color.alpha * shadow.strength).coerceAtMost(1f)
    val stops = GaussianFalloff.map { (sigmas, level) ->
        ((radius + sigmas * sigma).coerceAtLeast(0f) / outer) to color.copy(alpha = alpha * level)
    } + (1f to color.copy(alpha = 0f))
    val brushCenter = discCenter + Offset(shadow.offsetX, shadow.offsetY)
    return DiscShadowBrush(
        brush = Brush.radialGradient(colorStops = stops.toTypedArray(), center = brushCenter, radius = outer),
        center = brushCenter,
        radius = outer,
    )
}

private class ShadowGeometry(val offsetX: Float, val offsetY: Float, val blur: Float, val strength: Float)

private const val PICTURE_RING_FRACTION = 0.34f
private const val RECORD_VINYL_INSET = 0.03f
private const val HOLE_FRACTION = 0.11f
private const val SPINDLE_FRACTION = 0.043f
private const val SHEEN_START_DEGREES = 25f - 90f // CSS conic angles start at 12 o'clock
private const val LIGHT_X = 0.40f
private const val LIGHT_Y = 0.35f
private const val LIGHT_REACH = 0.885f
private const val RESTING_OFFSET = 0.077f
private const val RESTING_BLUR = 0.18f
private const val STACK_FRONT_OFFSET_X = 0.078f
private const val STACK_FRONT_OFFSET_Y = 0.0625f
private const val STACK_FRONT_BLUR = 0.17f
private const val STACK_FRONT_STRENGTH = 1.2f
private const val TURNTABLE_OFFSET = 34f / 324f
private const val TURNTABLE_BLUR = 70f / 324f
private const val TURNTABLE_STRENGTH = 0.55f / 0.38f
private const val SHADOW_EXTENT_SIGMAS = 3f

/** Track gaps as fractions of the vinyl's radius, from and to. */
private val TrackGaps = listOf(0.586f to 0.596f, 0.746f to 0.756f, 0.886f to 0.894f)

/** A Gaussian blur's edge: (distance from the edge in sigmas, opacity). */
private val GaussianFalloff = listOf(-2f to 0.977f, -1f to 0.841f, 0f to 0.5f, 1f to 0.159f, 2f to 0.023f)

private val ClearWhite = Color.White.copy(alpha = 0f)

private val SheenStops = arrayOf(
    0f to ClearWhite,
    28f / 360f to Color.White.copy(alpha = 0.17f),
    62f / 360f to ClearWhite,
    200f / 360f to ClearWhite,
    228f / 360f to Color.White.copy(alpha = 0.11f),
    258f / 360f to ClearWhite,
    1f to ClearWhite,
)

private val HoleShadowStops = arrayOf(0f to Color.Black.copy(alpha = 0.55f), 0.45f to Color.Black.copy(alpha = 0f))

private val BrassLabelStops = arrayOf(0f to BrassLabelLight, 0.7f to BrassLabelMid, 1f to BrassLabelDark)

private val SpindleStops = arrayOf(0f to SpindleLight, 0.7f to SpindleDark, 1f to SpindleDark)
