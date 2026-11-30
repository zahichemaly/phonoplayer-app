package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.preview.PreviewArt
import com.zc.phonoplayer.core.designsystem.theme.BrassLabelLight
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.TonearmCartridge
import com.zc.phonoplayer.core.designsystem.theme.TonearmCounterweight
import com.zc.phonoplayer.core.designsystem.theme.TonearmHeadshell
import com.zc.phonoplayer.core.designsystem.theme.TonearmPivotCenter
import com.zc.phonoplayer.core.designsystem.theme.TonearmPivotDark
import com.zc.phonoplayer.core.designsystem.theme.TonearmSilverDark
import com.zc.phonoplayer.core.designsystem.theme.TonearmSilverEdge
import com.zc.phonoplayer.core.designsystem.theme.TonearmSilverLight

/**
 * The Now Playing turntable: a Record with the cover as its label and a silver
 * spindle, a deep shadow and a faint outer ring, and a tonearm that rests on
 * the outer grooves while [playing] and swings 16° off the record when paused
 * (0.9 s). The record turns at 33⅓ rpm while [playing]; with animations off,
 * nothing moves.
 *
 * It takes the width it's given (the spec's 364 dp holds a 324 dp record) and
 * is 352:364 tall, with the record centered and the tonearm on its right.
 *
 * @param label content printed on the label, such as [PhonoDiscDefaults.RingLabel].
 */
@Composable
public fun PhonoTurntable(
    art: Painter?,
    contentDescription: String?,
    playing: Boolean,
    modifier: Modifier = Modifier,
    label: (@Composable BoxScope.() -> Unit)? = null,
) {
    val shadowColor = PhonoTheme.colors.discShadow
    BoxWithConstraints(modifier = modifier.aspectRatio(BOX_WIDTH / BOX_HEIGHT)) {
        val unit = maxWidth / BOX_WIDTH
        Box(
            modifier = Modifier
                .offset(x = unit * DISC_LEFT, y = unit * DISC_TOP)
                .size(unit * DISC_SIZE)
                .drawBehind {
                    val radius = size.minDimension / 2f
                    val shadow = discShadowBrush(DiscShadow.Turntable, shadowColor, size.center, radius)
                    drawCircle(shadow.brush, radius = shadow.radius, center = shadow.center)
                    // The faint ring around the record: 9 dp of white at 3.5 %.
                    val ring = OUTER_RING_WIDTH * unit.toPx()
                    drawCircle(Color.White.copy(alpha = OUTER_RING_ALPHA), radius + ring / 2f, style = Stroke(ring))
                },
        ) {
            PhonoDisc(
                art = art,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                style = PhonoDiscStyle.Record(PhonoDiscDefaults.NowPlayingLabelFraction),
                spinning = playing,
                center = PhonoDiscCenter.Spindle,
                shadow = false,
                label = label,
            )
        }
        Tonearm(lifted = !playing, modifier = Modifier.width(maxWidth).aspectRatio(BOX_WIDTH / BOX_HEIGHT))
    }
}

/** The tonearm from the canvas SVG, in its 364 × 352 box. */
@Composable
private fun Tonearm(
    lifted: Boolean,
    modifier: Modifier = Modifier,
) {
    val angle by animateFloatAsState(
        targetValue = if (lifted) LIFTED_DEGREES else 0f,
        animationSpec = tween(durationMillis = LIFT_MILLIS, easing = LiftEasing),
        label = "tonearm",
    )
    val baseColor = MaterialTheme.colorScheme.surfaceContainerHighest
    Canvas(modifier = modifier) {
        val s = size.width / BOX_WIDTH
        // The SVG's origin sits at (249, 0) in the box.
        translate(left = SVG_LEFT * s) {
            drawTonearmBase(baseColor, s)
            rotate(degrees = angle, pivot = Offset(PIVOT_X * s, PIVOT_Y * s)) {
                drawTonearmArm(s)
            }
        }
    }
}

private fun DrawScope.drawTonearmBase(color: Color, s: Float) {
    val pivot = Offset(PIVOT_X * s, PIVOT_Y * s)
    drawCircle(color, radius = BASE_RADIUS * s, center = pivot)
    drawCircle(
        color = Color.White.copy(alpha = BASE_RIM_ALPHA),
        radius = BASE_RADIUS * s,
        center = pivot,
        style = Stroke(1.dp.toPx()),
    )
}

// The numbers are the tonearm SVG's own coordinates (NowPlaying.dc.html),
// scaled by [s], so they can be checked against the source.
@Suppress("MagicNumber")
private fun DrawScope.drawTonearmArm(s: Float) {
    val pivot = Offset(PIVOT_X * s, PIVOT_Y * s)
    // Counterweight behind the pivot.
    drawRoundRect(
        color = TonearmCounterweight,
        topLeft = Offset(80f * s, 2f * s),
        size = Size(20f * s, 18f * s),
        cornerRadius = CornerRadius(5f * s),
    )
    // The arm: down from the pivot, curving in toward the record.
    val arm = Path().apply {
        moveTo(90f * s, 34f * s)
        lineTo(87f * s, 188f * s)
        quadraticTo(86f * s, 210f * s, 68f * s, 232f * s)
    }
    drawPath(
        path = arm,
        brush = Brush.horizontalGradient(
            0f to TonearmSilverDark,
            0.5f to TonearmSilverLight,
            1f to TonearmSilverEdge,
            startX = 68f * s,
            endX = 90f * s,
        ),
        style = Stroke(width = 5.5f * s, cap = StrokeCap.Round),
    )
    // Headshell, cartridge and finger lift.
    withTransform({
        translate(64f * s, 240f * s)
        rotate(HEADSHELL_DEGREES, pivot = Offset.Zero)
    }) {
        drawRoundRect(TonearmHeadshell, Offset(-9f * s, -16f * s), Size(18f * s, 30f * s), CornerRadius(4f * s))
        drawRoundRect(TonearmCartridge, Offset(-6f * s, 6f * s), Size(12f * s, 9f * s), CornerRadius(2f * s))
        drawLine(TonearmHeadshell, Offset(9f * s, -10f * s), Offset(19f * s, -14f * s), 3f * s, StrokeCap.Round)
    }
    // Brass pivot, lit from the upper left.
    drawCircle(
        brush = Brush.radialGradient(
            listOf(BrassLabelLight, TonearmPivotDark),
            center = Offset((PIVOT_X - 2.6f) * s, (PIVOT_Y - 3.9f) * s),
            radius = 18.2f * s,
        ),
        radius = 13f * s,
        center = pivot,
    )
    drawCircle(TonearmPivotCenter, radius = 4f * s, center = pivot)
}

// Geometry in the canvas's units: a 364 × 352 box with the 324 record at (20, 28).
private const val BOX_WIDTH = 364f
private const val BOX_HEIGHT = 352f
private const val DISC_LEFT = 20f
private const val DISC_TOP = 28f
private const val DISC_SIZE = 324f
private const val SVG_LEFT = 249f
private const val PIVOT_X = 90f
private const val PIVOT_Y = 34f
private const val BASE_RADIUS = 25f
private const val BASE_RIM_ALPHA = 0.08f
private const val HEADSHELL_DEGREES = 38f
private const val OUTER_RING_WIDTH = 9f
private const val OUTER_RING_ALPHA = 0.035f
private const val LIFTED_DEGREES = -16f
private const val LIFT_MILLIS = 900
private val LiftEasing = CubicBezierEasing(0.3f, 0.7f, 0.2f, 1f)

@PreviewLightDark
@Composable
private fun PhonoTurntablePreview() {
    PhonoPreviewSurface {
        PhonoTurntable(
            art = PreviewArt.LunarBloom.painter,
            contentDescription = null,
            playing = true,
            modifier = Modifier.width(300.dp),
        ) {
            PhonoDiscDefaults.RingLabel("NOVA REYES · LUNAR BLOOM · SIDE A · 33⅓ RPM ·")
        }
    }
}

@PreviewLightDark
@Composable
private fun PhonoTurntablePausedPreview() {
    PhonoPreviewSurface {
        PhonoTurntable(art = null, contentDescription = null, playing = false, modifier = Modifier.width(300.dp))
    }
}
