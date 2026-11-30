package com.zc.phonoplayer.feature.player.nowplaying

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoSeekBar
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.withTabularNumbers
import com.zc.phonoplayer.core.playback.AudioFormat
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.feature.player.R
import com.zc.phonoplayer.feature.player.components.formatLabel
import com.zc.phonoplayer.feature.player.components.toClockTime
import kotlin.time.Duration

// The seek bar on Now Playing, with the times and the format chip under it.
/**
 * The seek bar, with the elapsed time, the format chip and, on the right,
 * the song's length or the time left ([showRemainingTime]). Tapping that
 * time switches between the two ([onTimeClick]).
 */
@Composable
internal fun SeekSection(
    progress: () -> PlaybackProgress,
    format: AudioFormat?,
    showRemainingTime: Boolean,
    onSeek: (Float) -> Unit,
    onTimeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = progress()
    val elapsed = current.position.toClockTime()
    val length = current.duration.toClockTime()
    val remaining = (current.duration - current.position).coerceAtLeast(Duration.ZERO).toClockTime()
    val timeStyle = MaterialTheme.typography.bodySmall.withTabularNumbers()
    Column(modifier = modifier.fillMaxWidth()) {
        PhonoSeekBar(
            fraction = current.fraction,
            onSeek = onSeek,
            modifier = Modifier.fillMaxWidth(),
            valueDescription = stringResource(R.string.player_position, elapsed, length),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = elapsed, style = timeStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            // The chip keeps its place (invisible) while the next song's format is read,
            // so the row's height, and the turntable above, don't change on a skip.
            val label = formatLabel(format)
            FormatChip(label = label.orEmpty(), modifier = Modifier.alpha(if (label != null) 1f else 0f))
            SongTime(
                text = if (showRemainingTime) stringResource(R.string.player_remaining, remaining) else length,
                showingRemaining = showRemainingTime,
                onClick = onTimeClick,
                style = timeStyle,
            )
        }
    }
}

/**
 * The time on the right: the song's length, or the time left. Its touch
 * area is the 48 dp minimum Compose gives small tappable elements; its
 * visible size stays the text's, so the row and the turntable above don't
 * change size.
 */
@Composable
private fun SongTime(
    text: String,
    showingRemaining: Boolean,
    onClick: () -> Unit,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    val clickLabel = stringResource(
        if (showingRemaining) R.string.player_show_length else R.string.player_show_remaining,
    )
    Text(
        text = text,
        modifier = modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onClick),
        style = style,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** "FLAC · 44.1 KHZ" in a thin outline. */
@Composable
private fun FormatChip(
    label: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraSmall)
            .padding(horizontal = PhonoTheme.spacing.small, vertical = PhonoTheme.spacing.extraSmall),
    )
}

