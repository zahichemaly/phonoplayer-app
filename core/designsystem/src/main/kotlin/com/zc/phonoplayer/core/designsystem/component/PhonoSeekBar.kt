package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface

/**
 * The Now Playing seek bar: a 4 dp track filled in brass up to [fraction],
 * and a 14 dp thumb. While dragged it follows the finger; [onSeek] gets the
 * new fraction when it's let go (or on a tap).
 *
 * @param valueDescription what the position means, read by screen readers:
 *   "1:24 of 3:42".
 */
@Composable
public fun PhonoSeekBar(
    fraction: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueDescription: String? = null,
) {
    var dragged by remember { mutableStateOf<Float?>(null) }
    val state = remember { SliderState() }
    // Follows playback, except while the thumb is held.
    state.value = dragged ?: fraction.coerceIn(0f, 1f)
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.outlineVariant
    val thumbColor = MaterialTheme.colorScheme.onSurface
    Slider(
        state = state,
        onValueChange = {
            dragged = it
            state.value = it
        },
        modifier = modifier.semantics { if (valueDescription != null) stateDescription = valueDescription },
        onValueChangeFinished = {
            dragged?.let(onSeek)
            dragged = null
        },
        thumb = {
            Box(
                modifier = Modifier
                    .size(ThumbSize)
                    .shadow(elevation = 2.dp, shape = CircleShape)
                    .background(thumbColor, CircleShape),
            )
        },
        track = { sliderState ->
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TrackHeight),
            ) {
                val corner = CornerRadius(size.height / 2f)
                drawRoundRect(inactive, cornerRadius = corner)
                val range = sliderState.trackRange
                val filled = ((sliderState.value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
                drawRoundRect(active, size = Size(size.width * filled, size.height), cornerRadius = corner)
            }
        },
    )
}

private val TrackHeight = 4.dp
private val ThumbSize = 14.dp

@PreviewLightDark
@Composable
private fun PhonoSeekBarPreview() {
    PhonoPreviewSurface {
        PhonoSeekBar(fraction = 0.38f, onSeek = {}, modifier = Modifier.fillMaxWidth())
    }
}
