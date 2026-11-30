package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.R
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.preview.PreviewArt
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * The floating mini player: a 64 dp glass pill with the current track's disc
 * inside a progress ring, its title and artist, and Previous, Play / pause and
 * Next.
 * Tapping the left part calls [onClick] (open Now Playing).
 *
 * @param art the album cover for the disc, or `null` for a blank brass label.
 * @param progress track progress from 0 to 1. It's a lambda and is read only
 *   while drawing the ring, so position updates don't recompose the bar.
 * @param spinning whether the disc turns. Usually the same as [isPlaying];
 *   pass `false` when the "Spinning records" setting is off.
 */
@Composable
public fun PhonoMiniPlayer(
    title: String,
    artist: String,
    art: Painter?,
    isPlaying: Boolean,
    progress: () -> Float,
    onClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
    spinning: Boolean = isPlaying,
) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(PhonoFloatingBarsDefaults.BarHeight)
                .glass(CircleShape, PhonoTheme.colors)
                .padding(start = 7.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NowPlayingTrack(
                title = title,
                artist = artist,
                art = art,
                spinning = spinning,
                progress = progress,
                onClick = onClick,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onPreviousClick) {
                Icon(
                    painter = painterResource(PhonoIcons.Previous),
                    contentDescription = stringResource(R.string.phono_previous_track),
                    modifier = Modifier.size(SkipIconSize),
                )
            }
            IconButton(onClick = onPlayPauseClick) {
                Icon(
                    painter = painterResource(if (isPlaying) PhonoIcons.Pause else PhonoIcons.Play),
                    contentDescription = stringResource(if (isPlaying) R.string.phono_pause else R.string.phono_play),
                    modifier = Modifier.size(24.dp),
                )
            }
            IconButton(onClick = onNextClick) {
                Icon(
                    painter = painterResource(PhonoIcons.Next),
                    contentDescription = stringResource(R.string.phono_next_track),
                    modifier = Modifier.size(SkipIconSize),
                )
            }
        }
    }
}

/**
 * The mini player's tappable left part: the disc in its progress ring, then
 * the title and artist. Read by TalkBack as one "Open player" button.
 */
@Composable
private fun NowPlayingTrack(
    title: String,
    artist: String,
    art: Painter?,
    spinning: Boolean,
    progress: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val openPlayerLabel = stringResource(R.string.phono_open_player, title, artist)
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(CircleShape)
            .clearAndSetSemantics {
                contentDescription = openPlayerLabel
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProgressDisc(art = art, spinning = spinning, progress = progress)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = artist,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The current track's disc inside a ring that shows track progress. */
@Composable
private fun ProgressDisc(
    art: Painter?,
    spinning: Boolean,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(RingSize)
            .drawBehind {
                drawCircle(colorScheme.outlineVariant)
                drawArc(
                    color = colorScheme.primary,
                    startAngle = -90f,
                    sweepAngle = 360f * progress().coerceIn(0f, 1f),
                    useCenter = true,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        PhonoDisc(
            art = art,
            contentDescription = null,
            modifier = Modifier.size(DiscSize),
            spinning = spinning,
            shadow = false,
        )
    }
}

private val RingSize = 50.dp
private val DiscSize = 44.dp
private val SkipIconSize = 22.dp

@PreviewLightDark
@Composable
private fun PhonoMiniPlayerPreview() {
    PhonoPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PhonoMiniPlayer(
                title = "Midnight Arcade",
                artist = "Nova Reyes",
                art = PreviewArt.LunarBloom.painter,
                isPlaying = true,
                progress = { 0.38f },
                onClick = {},
                onPreviousClick = {},
                onPlayPauseClick = {},
                onNextClick = {},
            )
            PhonoMiniPlayer(
                title = "A very long song title that doesn't fit on one line",
                artist = "Someone with a long name",
                art = null,
                isPlaying = false,
                progress = { 0.8f },
                onClick = {},
                onPreviousClick = {},
                onPlayPauseClick = {},
                onNextClick = {},
            )
        }
    }
}
