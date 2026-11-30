package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.SleeveEdge
import com.zc.phonoplayer.core.designsystem.theme.SleeveGloss
import com.zc.phonoplayer.core.designsystem.theme.SleeveRingWear
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * The Album screen's hero: the album's square sleeve, with its Record half
 * out of it to the right (to the left in right-to-left layouts).
 *
 * The first time it shows, the record slides out of the sleeve and rolls into
 * place (1.3 s, after 0.35 s). It doesn't replay when the screen comes back
 * or the configuration changes, and with animations off it's in place at once.
 *
 * It's 326 × 224 dp, scaled down to fit a narrower width.
 *
 * @param artworkUri content URI of the album's cover, for the sleeve and the
 *   record's label. Without a cover the sleeve is plain and the label blank
 *   brass.
 * @param spinning turns the record at 33⅓ rpm, for the album that's playing.
 */
@Composable
public fun PhonoAlbumHero(
    artworkUri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    spinning: Boolean = false,
) {
    // One load for both, at the sleeve's size: the label is drawn first and
    // smaller, and would otherwise set the size the cover loads at.
    val art = rememberArtworkPainter(artworkUri, size = HeroHeight)
    val slide = rememberSlideOut()
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1f else -1f
    Layout(
        modifier = modifier
            .widthIn(max = HeroWidth)
            .fillMaxWidth()
            .aspectRatio(HERO_ASPECT_RATIO)
            .clearAndSetSemantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                    role = Role.Image
                }
            },
        content = {
            PhonoDisc(
                art = art,
                contentDescription = null,
                modifier = Modifier.graphicsLayer {
                    // From inside the sleeve, a turn and a half back, to its place.
                    val remaining = 1f - slide.value
                    translationX = -direction * SLIDE_DISTANCE * size.width * remaining
                    rotationZ = -direction * SLIDE_TURN_DEGREES * remaining
                },
                style = PhonoDiscStyle.Record(),
                spinning = spinning,
            )
            AlbumSleeve(art = art, shadowDirection = direction)
        },
    ) { measurables, constraints ->
        val side = min(constraints.maxHeight, (constraints.maxWidth / HERO_ASPECT_RATIO).roundToInt())
        val recordSide = (side * RECORD_SCALE).roundToInt()
        val record = measurables[0].measure(Constraints.fixed(recordSide, recordSide))
        val sleeve = measurables[1].measure(Constraints.fixed(side, side))
        layout((side * HERO_ASPECT_RATIO).roundToInt(), side) {
            record.placeRelative(
                x = (side * RECORD_OFFSET_X).roundToInt(),
                y = (side * RECORD_OFFSET_Y).roundToInt(),
            )
            sleeve.placeRelative(0, 0)
        }
    }
}

/** 0 with the record inside the sleeve, 1 once it has slid out. Plays once per screen. */
@Composable
private fun rememberSlideOut(): Animatable<Float, *> {
    var slidOut by rememberSaveable { mutableStateOf(false) }
    val inPlace = slidOut || LocalInspectionMode.current
    val slide = remember { Animatable(if (inPlace) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (slide.value < 1f) {
            slide.animateTo(1f, tween(SLIDE_MILLIS, delayMillis = SLIDE_DELAY_MILLIS, easing = SlideEasing))
        }
        slidOut = true
    }
    return slide
}

/**
 * The square sleeve: the cover with 18 dp corners, a faint ring worn in by the
 * record, a gloss from the top corner, and a shadow cast on the record.
 */
@Composable
private fun AlbumSleeve(
    art: Painter?,
    shadowDirection: Float,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.medium
    val shadowColor = PhonoTheme.colors.sleeveShadow
    Box(
        modifier = modifier
            .dropShadow(
                shape = shape,
                shadow = Shadow(
                    radius = SleeveShadowRadius,
                    color = shadowColor,
                    offset = DpOffset(SleeveShadowOffset * shadowDirection, 0.dp),
                ),
            )
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .drawWithCache {
                // The canvas's radial gradients are sized to the farthest corner.
                val cornerDistance = size.minDimension * sqrt(2f) / 2f
                val gloss = Brush.linearGradient(
                    0f to SleeveGloss,
                    GLOSS_END to Color.Transparent,
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
                onDrawWithContent {
                    drawContent()
                    drawCircle(
                        color = SleeveRingWear,
                        radius = cornerDistance * RING_WEAR_RADIUS,
                        style = Stroke(cornerDistance * RING_WEAR_WIDTH),
                    )
                    drawRect(gloss)
                }
            }
            .border(1.dp, SleeveEdge, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (art != null) {
            Image(
                painter = art,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Icon(
                painter = painterResource(PhonoIcons.Albums),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxSize(BLANK_ICON_FRACTION),
            )
        }
    }
}

// Geometry from AlbumDetail.dc.html, in sleeve widths: a 224 dp sleeve, a
// 208 dp record 118 dp to its right and 8 dp down, 326 dp across in all.
private val HeroWidth = 326.dp
private val HeroHeight = 224.dp
private const val HERO_ASPECT_RATIO = 326f / 224f
private const val RECORD_SCALE = 208f / 224f
private const val RECORD_OFFSET_X = 118f / 224f
private const val RECORD_OFFSET_Y = 8f / 224f

// The slide-out: from 112 dp to the left (in record widths) and 220° back.
private const val SLIDE_DISTANCE = 112f / 208f
private const val SLIDE_TURN_DEGREES = 220f
private const val SLIDE_MILLIS = 1_300
private const val SLIDE_DELAY_MILLIS = 350
private val SlideEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

private val SleeveShadowRadius = 40.dp
private val SleeveShadowOffset = 18.dp
private const val RING_WEAR_RADIUS = 0.451f
private const val RING_WEAR_WIDTH = 0.01f
private const val GLOSS_END = 0.4f
private const val BLANK_ICON_FRACTION = 0.3f

@PreviewLightDark
@Composable
private fun PhonoAlbumHeroPreview() {
    PhonoPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            PhonoAlbumHero(
                artworkUri = "content://media/external/audio/albumart/13",
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(),
            )
            PhonoAlbumHero(artworkUri = null, contentDescription = null, modifier = Modifier.widthIn(max = 240.dp))
        }
    }
}
