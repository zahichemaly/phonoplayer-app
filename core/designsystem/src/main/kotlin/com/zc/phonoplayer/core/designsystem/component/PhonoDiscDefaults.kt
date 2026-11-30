package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.min
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.LikedRed
import com.zc.phonoplayer.core.designsystem.theme.RingLabelBand
import com.zc.phonoplayer.core.designsystem.theme.RingLabelInk
import com.zc.phonoplayer.core.designsystem.theme.SpaceGrotesk

/** Defaults and label content for [PhonoDisc]. */
public object PhonoDiscDefaults {
    /** Record label diameter as a fraction of the disc's (spec: 40–48 %). */
    public const val RecordLabelFraction: Float = 0.44f

    /** The larger label on the Now Playing turntable. */
    public const val NowPlayingLabelFraction: Float = 0.46f

    /**
     * A playlist's paper label: [initials] above the hole and [caption]
     * ("12 SONGS") below it. Sizes follow the disc, not the font scale, because
     * the label is part of the artwork; the disc's content description carries
     * the text for accessibility.
     */
    @Composable
    public fun PlaylistLabel(
        initials: String,
        caption: String,
        modifier: Modifier = Modifier,
    ) {
        BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val labelSize = min(maxWidth, maxHeight)
            val density = LocalDensity.current
            val initialsSize = with(density) { (labelSize * 0.245f).toSp() }
            val captionSize = with(density) { (labelSize * 0.113f).toSp() }
            // The initials sit above the hole and the caption below it, each
            // clear of the hole whatever their measured heights.
            val clearance = with(density) { (labelSize * 0.17f).roundToPx() }
            Layout(
                content = {
                    Text(
                        text = initials,
                        style = TextStyle(
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.Bold,
                            fontSize = initialsSize,
                            lineHeight = initialsSize,
                            letterSpacing = 0.04.em,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                    )
                    Text(
                        text = caption,
                        color = LocalContentColor.current.copy(alpha = 0.7f),
                        style = TextStyle(
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = captionSize,
                            lineHeight = captionSize,
                            letterSpacing = 0.12.em,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                    )
                },
            ) { measurables, constraints ->
                val loose = constraints.copy(minWidth = 0, minHeight = 0)
                val top = measurables[0].measure(loose)
                val bottom = measurables[1].measure(loose)
                layout(constraints.maxWidth, constraints.maxHeight) {
                    val centerX = constraints.maxWidth / 2
                    val centerY = constraints.maxHeight / 2
                    top.place(centerX - top.width / 2, centerY - clearance - top.height)
                    bottom.place(centerX - bottom.width / 2, centerY + clearance)
                }
            }
        }
    }

    /**
     * The Now Playing label's printed ring: a dark band around the edge of the
     * cover with [text] set all the way round it, such as
     * "NOVA REYES · LUNAR BLOOM · SIDE A · 33⅓ RPM ·". Use it on a
     * [PhonoDiscStyle.Record] (or [PhonoTurntable]) label. Sizes follow the
     * label, not the font scale; long text is set smaller to fit.
     */
    @Composable
    public fun RingLabel(
        text: String,
        modifier: Modifier = Modifier,
    ) {
        val measurer = rememberTextMeasurer()
        Canvas(modifier = modifier.fillMaxSize()) {
            val unit = size.minDimension / RING_LABEL_UNITS
            drawCircle(RingLabelBand, radius = RING_BAND_RADIUS * unit, style = Stroke(RING_BAND_WIDTH * unit))
            drawTextAroundCircle(
                measurer = measurer,
                text = text,
                style = TextStyle(
                    color = RingLabelInk,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = (RING_TEXT_SIZE * unit).toSp(),
                    letterSpacing = (RING_TEXT_TRACKING * unit).toSp(),
                ),
                radius = RING_TEXT_RADIUS * unit,
            )
        }
    }

    /** The Liked songs label: a red heart. Use it with [PhonoVinyl.Gold] and no hole. */
    @Composable
    public fun LikedLabel(modifier: Modifier = Modifier) {
        Icon(
            painter = painterResource(PhonoIcons.HeartFilled),
            contentDescription = null,
            tint = LikedRed,
            modifier = modifier.fillMaxSize(LIKED_HEART_FRACTION),
        )
    }
}

// The ring label in the canvas's 100 × 100 label units (`.lt` in NowPlaying.dc.html).
private const val RING_LABEL_UNITS = 100f
private const val RING_BAND_RADIUS = 43f
private const val RING_BAND_WIDTH = 10f
private const val RING_TEXT_RADIUS = 40.5f
private const val RING_TEXT_SIZE = 5.6f
private const val RING_TEXT_TRACKING = 1.1f

/** The heart's size as a fraction of the paper label (26 dp on a 184 dp disc). */
private const val LIKED_HEART_FRACTION = 0.37f
