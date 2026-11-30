package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.preview.PreviewArt
import com.zc.phonoplayer.core.designsystem.theme.BrassLabelDark
import com.zc.phonoplayer.core.designsystem.theme.BrassLabelLight
import com.zc.phonoplayer.core.designsystem.theme.BrassLabelMid
import com.zc.phonoplayer.core.designsystem.theme.LabelInk
import com.zc.phonoplayer.core.designsystem.theme.LabelPaper
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.SpindleDark
import com.zc.phonoplayer.core.designsystem.theme.SpindleLight
import com.zc.phonoplayer.core.designsystem.theme.VinylBlack
import com.zc.phonoplayer.core.designsystem.theme.VinylBlueStops
import com.zc.phonoplayer.core.designsystem.theme.VinylGoldStops
import com.zc.phonoplayer.core.designsystem.theme.VinylGroove
import com.zc.phonoplayer.core.designsystem.theme.VinylGrooveSheen
import com.zc.phonoplayer.core.designsystem.theme.VinylRedStops
import com.zc.phonoplayer.core.designsystem.theme.VinylSageStops
import com.zc.phonoplayer.core.designsystem.theme.VinylVioletStops
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * How a [PhonoDisc] shows its cover art. The fourth style, colored vinyl, is
 * the [PhonoDisc] overload that takes a [PhonoVinyl].
 */
@Immutable
public sealed interface PhonoDiscStyle {
    /**
     * Cover art fills the circle, with fine grooves and a thin label ring
     * over it. Songs rows, the Albums grid, the Home carousel, Queue and the
     * mini player.
     */
    public data object PictureDisc : PhonoDiscStyle

    /**
     * Black vinyl with grooves and faint track gaps; the cover is the round
     * center label. Now Playing, the album hero, the Home Continue card.
     *
     * @property labelFraction label diameter as a fraction of the disc's,
     *   0.40 to 0.48. Now Playing uses [PhonoDiscDefaults.NowPlayingLabelFraction].
     */
    public data class Record(
        val labelFraction: Float = PhonoDiscDefaults.RecordLabelFraction,
    ) : PhonoDiscStyle {
        init {
            require(labelFraction in 0.3f..0.6f) { "labelFraction must be in 0.3..0.6, was $labelFraction" }
        }
    }

    /**
     * A picture disc in front of a Record with the same cover, peeking out
     * to the right. Artists with more than one album. The disc takes a
     * 5:4 box; its height is the front disc's diameter.
     */
    public data object Stack : PhonoDiscStyle
}

/** What fills the middle of a [PhonoDisc]. */
public enum class PhonoDiscCenter {
    /** A hole, 11 % of the diameter, filled with whatever is behind the disc. */
    Hole,

    /** A silver spindle, as on a turntable. Now Playing and Welcome. */
    Spindle,

    /** Nothing, for a label that covers the middle (Liked songs). */
    None,
}

/** Colors for colored vinyl. Liked songs is [Gold]. */
public enum class PhonoVinyl { Gold, Blue, Sage, Red, Violet }

/**
 * Artwork as a vinyl record, Phonoplayer's signature component.
 *
 * Built from the spec's layers, bottom to top: a vinyl-black base with a soft
 * shadow, a rotating layer (art, label and grooves; the only part that turns),
 * a static sheen, and the center hole or spindle.
 *
 * While [spinning] is true the rotating layer turns at 33⅓ rpm (one turn every
 * 1.8 s). Setting it to false freezes the current angle. It doesn't turn when
 * the system animator duration scale is 0. Rotation happens in the layer
 * phase, so a spinning disc doesn't recompose.
 *
 * @param art the album's cover, drawn cropped to a circle. Load it with any
 *   painter (Coil's `rememberAsyncImagePainter` later). `null` draws a Record
 *   with a blank brass label, the look for songs without cover art.
 * @param contentDescription what the disc shows, or `null` when the
 *   surrounding text already says it (most list rows).
 * @param holeColor the color behind the disc, shown through the hole.
 * @param shadow draw the soft drop shadow. Off inside the mini player's ring.
 */
@Composable
public fun PhonoDisc(
    art: Painter?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    style: PhonoDiscStyle = PhonoDiscStyle.PictureDisc,
    spinning: Boolean = false,
    center: PhonoDiscCenter = PhonoDiscCenter.Hole,
    holeColor: Color = MaterialTheme.colorScheme.background,
    shadow: Boolean = true,
) {
    val rootModifier = modifier.discSemantics(contentDescription)
    when (style) {
        PhonoDiscStyle.PictureDisc -> DiscLayers(
            face = pictureOrBlank(art),
            spinning = spinning,
            center = center,
            holeColor = holeColor,
            shadow = if (shadow) DiscShadow.Resting else null,
            modifier = rootModifier,
        )

        is PhonoDiscStyle.Record -> DiscLayers(
            face = DiscFace.Record(art, style.labelFraction),
            spinning = spinning,
            center = center,
            holeColor = holeColor,
            shadow = if (shadow) DiscShadow.Resting else null,
            modifier = rootModifier,
        )

        PhonoDiscStyle.Stack -> DiscStack(
            art = art,
            spinning = spinning,
            center = center,
            holeColor = holeColor,
            shadow = shadow,
            modifier = rootModifier,
        )
    }
}

/**
 * Colored vinyl: a radial color fill with grooves and a cream paper label.
 * Playlists. Put the label's content in [label], usually
 * [PhonoDiscDefaults.PlaylistLabel] or [PhonoDiscDefaults.LikedLabel]; it turns
 * with the record.
 */
@Composable
public fun PhonoDisc(
    vinyl: PhonoVinyl,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    spinning: Boolean = false,
    center: PhonoDiscCenter = PhonoDiscCenter.Hole,
    holeColor: Color = MaterialTheme.colorScheme.background,
    shadow: Boolean = true,
    label: @Composable BoxScope.() -> Unit = {},
) {
    DiscLayers(
        face = DiscFace.Vinyl(vinyl),
        spinning = spinning,
        center = center,
        holeColor = holeColor,
        shadow = if (shadow) DiscShadow.Resting else null,
        modifier = modifier.discSemantics(contentDescription),
        label = label,
    )
}

/** What the rotating layer draws. */
@Immutable
private sealed interface DiscFace {
    data class Picture(val art: Painter) : DiscFace
    data class Record(val art: Painter?, val labelFraction: Float) : DiscFace
    data class Vinyl(val vinyl: PhonoVinyl) : DiscFace
}

private fun pictureOrBlank(art: Painter?): DiscFace =
    if (art != null) DiscFace.Picture(art) else DiscFace.Record(art = null, PhonoDiscDefaults.RecordLabelFraction)

private enum class DiscShadow { Resting, StackFront }

private fun Modifier.discSemantics(contentDescription: String?): Modifier =
    clearAndSetSemantics {
        if (contentDescription != null) {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    }

@Composable
private fun DiscLayers(
    face: DiscFace,
    spinning: Boolean,
    center: PhonoDiscCenter,
    holeColor: Color,
    shadow: DiscShadow?,
    modifier: Modifier = Modifier,
    label: (@Composable BoxScope.() -> Unit)? = null,
) {
    val spin = rememberDiscSpinState(spinning)
    val colors = PhonoTheme.colors
    Box(
        modifier = modifier
            .aspectRatio(1f)
            // Static layers: shadow and base below, sheen and center above.
            .drawWithCache {
                val radius = size.minDimension / 2f
                val shadowBrush = shadow?.let { discShadowBrush(it, colors.discShadow, size.center, radius) }
                val sheen = sheenBrush(size.center)
                onDrawWithContent {
                    shadowBrush?.let { (brush, brushCenter, brushRadius) ->
                        drawCircle(brush, radius = brushRadius, center = brushCenter)
                    }
                    drawCircle(VinylBlack, radius)
                    val rim = 1.dp.toPx()
                    drawCircle(colors.discRim, radius - rim / 2f, style = Stroke(rim))
                    drawContent()
                    rotate(SHEEN_START_DEGREES) { drawCircle(sheen, radius) }
                    drawDiscCenter(center, holeColor, radius)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        // The rotating layer. Its drawing is recorded once; turning it only
        // changes the layer's rotation.
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    rotationZ = spin.angle
                    shape = CircleShape
                    clip = true
                }
                .drawWithCache {
                    val radius = size.minDimension / 2f
                    onDrawBehind {
                        when (face) {
                            is DiscFace.Picture -> drawPictureFace(face.art, radius)
                            is DiscFace.Record -> drawRecordFace(face.art, face.labelFraction, radius)
                            is DiscFace.Vinyl -> drawVinylFace(face.vinyl, radius)
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            if (label != null) {
                Box(
                    modifier = Modifier.fillMaxSize(PAPER_LABEL_FRACTION),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalContentColor provides LabelInk) {
                        label()
                    }
                }
            }
        }
    }
}

/** A Record behind and to the right, a picture disc in front. */
@Composable
private fun DiscStack(
    art: Painter?,
    spinning: Boolean,
    center: PhonoDiscCenter,
    holeColor: Color,
    shadow: Boolean,
    modifier: Modifier = Modifier,
) {
    Layout(
        modifier = modifier.aspectRatio(STACK_ASPECT_RATIO),
        content = {
            DiscLayers(
                face = DiscFace.Record(art, PhonoDiscDefaults.RecordLabelFraction),
                spinning = false,
                center = center,
                holeColor = holeColor,
                shadow = if (shadow) DiscShadow.Resting else null,
            )
            DiscLayers(
                face = pictureOrBlank(art),
                spinning = spinning,
                center = center,
                holeColor = holeColor,
                shadow = if (shadow) DiscShadow.StackFront else null,
            )
        },
    ) { measurables, constraints ->
        val diameter = min(constraints.maxHeight, (constraints.maxWidth / STACK_ASPECT_RATIO).toInt())
        val backDiameter = (diameter * STACK_BACK_SCALE).roundToInt()
        val back = measurables[0].measure(Constraints.fixed(backDiameter, backDiameter))
        val front = measurables[1].measure(Constraints.fixed(diameter, diameter))
        layout((diameter * STACK_ASPECT_RATIO).roundToInt(), diameter) {
            back.placeRelative(
                x = (diameter * STACK_BACK_OFFSET_X).roundToInt(),
                y = (diameter * STACK_BACK_OFFSET_Y).roundToInt(),
            )
            front.placeRelative(0, 0)
        }
    }
}

// Rotating faces ------------------------------------------------------------

private fun DrawScope.drawPictureFace(art: Painter, radius: Float) {
    drawArtCropped(art, center, radius * 2f)
    drawFineGrooves(radius)
    // Thin label ring at about 34 % of the diameter.
    val ringRadius = radius * PICTURE_RING_FRACTION
    val light = 3.dp.toPx()
    val dark = 1.5.dp.toPx()
    drawCircle(Color.White.copy(alpha = 0.10f), ringRadius + light / 2f, style = Stroke(light))
    drawCircle(Color.Black.copy(alpha = 0.25f), ringRadius + dark / 2f, style = Stroke(dark))
}

private fun DrawScope.drawRecordFace(art: Painter?, labelFraction: Float, radius: Float) {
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
    TRACK_GAPS.forEach { (from, to) ->
        val width = (vinylRadius * (to - from)).coerceAtLeast(1f)
        drawCircle(Color.White.copy(alpha = 0.05f), vinylRadius * (from + to) / 2f, style = Stroke(width))
    }
    // Center label: the cover, or blank brass when there's no cover.
    if (art != null) {
        val labelPath = Path().apply { addOval(Rect(center, labelRadius)) }
        clipPath(labelPath) { drawArtCropped(art, center, labelRadius * 2f) }
    } else {
        drawCircle(brassLabelBrush(labelRadius), labelRadius)
    }
    val rim = 2.dp.toPx()
    drawCircle(Color.Black.copy(alpha = 0.45f), labelRadius + rim / 2f, style = Stroke(rim))
    val highlight = 1.dp.toPx()
    drawCircle(Color.White.copy(alpha = 0.12f), labelRadius - highlight / 2f, style = Stroke(highlight))
}

private fun DrawScope.drawVinylFace(vinyl: PhonoVinyl, radius: Float) {
    drawCircle(Brush.radialGradient(colorStops = vinyl.stops, center = center, radius = radius), radius)
    drawFineGrooves(radius)
    val labelRadius = radius * PAPER_LABEL_FRACTION
    val ring = 1.5.dp.toPx()
    drawCircle(Color.Black.copy(alpha = 0.25f), labelRadius + ring / 2f, style = Stroke(ring))
    drawCircle(LabelPaper, labelRadius)
}

private val PhonoVinyl.stops: Array<Pair<Float, Color>>
    get() = when (this) {
        PhonoVinyl.Gold -> VinylGoldStops
        PhonoVinyl.Blue -> VinylBlueStops
        PhonoVinyl.Sage -> VinylSageStops
        PhonoVinyl.Red -> VinylRedStops
        PhonoVinyl.Violet -> VinylVioletStops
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

/** The blank brass label (`.label` on Welcome): lit from the upper left. */
private fun DrawScope.brassLabelBrush(labelRadius: Float): Brush {
    // CSS: radial-gradient(circle at 40% 35%, …) sized to the farthest corner.
    val box = labelRadius * 2f
    val gradientCenter = Offset(center.x - labelRadius + box * 0.40f, center.y - labelRadius + box * 0.35f)
    return Brush.radialGradient(
        0f to BrassLabelLight,
        0.7f to BrassLabelMid,
        1f to BrassLabelDark,
        center = gradientCenter,
        radius = box * 0.885f,
    )
}

// Static layers -------------------------------------------------------------

/** Two soft wedges of light, around 20–60° and 200–250°. Never rotates. */
private fun sheenBrush(center: Offset): Brush {
    val clear = Color.White.copy(alpha = 0f)
    return Brush.sweepGradient(
        0f to clear,
        28f / 360f to Color.White.copy(alpha = 0.17f),
        62f / 360f to clear,
        200f / 360f to clear,
        228f / 360f to Color.White.copy(alpha = 0.11f),
        258f / 360f to clear,
        1f to clear,
        center = center,
    )
}

private fun DrawScope.drawDiscCenter(center: PhonoDiscCenter, holeColor: Color, radius: Float) {
    when (center) {
        PhonoDiscCenter.Hole -> {
            val holeRadius = radius * HOLE_FRACTION
            drawCircle(holeColor, holeRadius)
            // Inset shadow from the top edge, then a faint light ring.
            drawCircle(
                brush = Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.55f),
                    0.45f to Color.Black.copy(alpha = 0f),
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
            val box = spindleRadius * 2f
            drawCircle(
                brush = Brush.radialGradient(
                    0f to SpindleLight,
                    0.7f to SpindleDark,
                    1f to SpindleDark,
                    center = this.center + Offset(box * 0.40f - spindleRadius, box * 0.35f - spindleRadius),
                    radius = box * 0.885f,
                ),
                radius = spindleRadius,
            )
        }

        PhonoDiscCenter.None -> Unit
    }
}

/**
 * A soft circular drop shadow, drawn as a radial gradient that follows a
 * Gaussian blur's falloff. Scales with the disc: about 0 / 12 / 28 dp on a
 * 156 dp disc, smaller on list-sized discs.
 */
private fun Density.discShadowBrush(
    kind: DiscShadow,
    color: Color,
    discCenter: Offset,
    radius: Float,
): Triple<Brush, Offset, Float> {
    val diameter = radius * 2f
    val (dx, dy, blur, strength) = when (kind) {
        DiscShadow.Resting -> listOf(
            0f,
            (diameter * 0.077f).coerceIn(3.dp.toPx(), 12.dp.toPx()),
            (diameter * 0.18f).coerceIn(8.dp.toPx(), 28.dp.toPx()),
            1f,
        )
        DiscShadow.StackFront -> listOf(diameter * 0.078f, diameter * 0.0625f, diameter * 0.17f, 1.2f)
    }
    val sigma = blur / 2f
    val outer = radius + 3f * sigma
    val alpha = (color.alpha * strength).coerceAtMost(1f)
    fun at(distance: Float, level: Float) =
        ((radius + distance).coerceAtLeast(0f) / outer) to color.copy(alpha = alpha * level)
    val brushCenter = discCenter + Offset(dx, dy)
    val brush = Brush.radialGradient(
        at(-2f * sigma, 0.977f),
        at(-sigma, 0.841f),
        at(0f, 0.5f),
        at(sigma, 0.159f),
        at(2f * sigma, 0.023f),
        1f to color.copy(alpha = 0f),
        center = brushCenter,
        radius = outer,
    )
    return Triple(brush, brushCenter, outer)
}

private const val SHEEN_START_DEGREES = 25f - 90f // CSS conic angles start at 12 o'clock
private const val PICTURE_RING_FRACTION = 0.34f
private const val PAPER_LABEL_FRACTION = 0.38f
private const val RECORD_VINYL_INSET = 0.03f
private const val HOLE_FRACTION = 0.11f
private const val SPINDLE_FRACTION = 0.043f
private const val STACK_ASPECT_RATIO = 1.25f
private const val STACK_BACK_SCALE = 0.875f
private const val STACK_BACK_OFFSET_X = 0.375f
private const val STACK_BACK_OFFSET_Y = 0.0625f
private val TRACK_GAPS = listOf(0.586f to 0.596f, 0.746f to 0.756f, 0.886f to 0.894f)

// Previews ------------------------------------------------------------------

@PreviewLightDark
@Composable
private fun PhonoDiscStylesPreview() {
    PhonoPreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
            PhonoDisc(art = PreviewArt.Coastline.painter, contentDescription = null, modifier = Modifier.size(96.dp))
            PhonoDisc(
                art = PreviewArt.LunarBloom.painter,
                contentDescription = null,
                modifier = Modifier.size(96.dp),
                style = PhonoDiscStyle.Record(),
            )
            PhonoDisc(vinyl = PhonoVinyl.Blue, contentDescription = null, modifier = Modifier.size(96.dp)) {
                PhonoDiscDefaults.PlaylistLabel(initials = "LN", caption = "12 SONGS")
            }
            PhonoDisc(
                art = PreviewArt.CopperLines.painter,
                contentDescription = null,
                modifier = Modifier.height(96.dp),
                style = PhonoDiscStyle.Stack,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PhonoDiscVariantsPreview() {
    PhonoPreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
            PhonoDisc(
                art = PreviewArt.LunarBloom.painter,
                contentDescription = null,
                modifier = Modifier.size(120.dp),
                style = PhonoDiscStyle.Record(PhonoDiscDefaults.NowPlayingLabelFraction),
                center = PhonoDiscCenter.Spindle,
            )
            PhonoDisc(vinyl = PhonoVinyl.Gold, contentDescription = null, modifier = Modifier.size(96.dp), center = PhonoDiscCenter.None) {
                PhonoDiscDefaults.LikedLabel()
            }
            PhonoDisc(art = null, contentDescription = null, modifier = Modifier.size(72.dp))
            PhonoDisc(art = PreviewArt.Coastline.painter, contentDescription = null, modifier = Modifier.size(44.dp))
        }
    }
}
