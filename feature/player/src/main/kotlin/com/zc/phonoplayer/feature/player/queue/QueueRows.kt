package com.zc.phonoplayer.feature.player.queue

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoDisc
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscStyle
import com.zc.phonoplayer.core.designsystem.component.PhonoEqualizerBars
import com.zc.phonoplayer.core.designsystem.component.PhonoGlass
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.feature.player.R
import com.zc.phonoplayer.feature.player.components.artistName
import com.zc.phonoplayer.feature.player.components.sourceName
import com.zc.phonoplayer.feature.player.components.toClockTime
import com.zc.phonoplayer.feature.player.components.toCountText
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.ReorderableLazyListState

// The parts of the Queue screen: the now-playing card, the section header and the queued rows.
/** A queued song that can be dragged by its handle. */
@Composable
internal fun LazyItemScope.ReorderableQueueRow(
    state: ReorderableLazyListState,
    item: QueueItem,
    accessibilityActions: List<CustomAccessibilityAction>,
    onClick: () -> Unit,
    onDragStart: () -> Unit,
    onDragStop: () -> Unit,
) {
    ReorderableItem(state = state, key = item.key) { isDragging ->
        QueueRow(
            song = item.song,
            isDragging = isDragging,
            onClick = onClick,
            accessibilityActions = accessibilityActions,
        ) {
            DragHandle(
                songTitle = item.song.title,
                isDragging = isDragging,
                modifier = Modifier.draggableHandle(onDragStarted = { onDragStart() }, onDragStopped = onDragStop),
            )
        }
    }
}

/** "Move up" and "Move down" for screen readers, which can't drag. */
@Composable
internal fun moveActions(position: Int, lastIndex: Int, onMove: (Int, Int) -> Unit): List<CustomAccessibilityAction> {
    val up = stringResource(R.string.player_move_up)
    val down = stringResource(R.string.player_move_down)
    return listOfNotNull(
        CustomAccessibilityAction(up) { onMove(position, position - 1); true }.takeIf { position > 0 },
        CustomAccessibilityAction(down) { onMove(position, position + 1); true }.takeIf { position < lastIndex },
    )
}

/** The glass card with the current song: a turning Record, its title, equalizer bars and a progress line. */
@Composable
internal fun NowPlayingCard(
    song: Song,
    isPlaying: Boolean,
    progress: () -> PlaybackProgress,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.extraLarge
    PhonoGlass(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CardHeight),
        shape = shape,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = CardHeight)
                .padding(horizontal = PhonoTheme.spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PhonoDisc(
                art = rememberArtworkPainter(song.artworkUri),
                contentDescription = null,
                modifier = Modifier.size(CardDiscSize),
                style = PhonoDiscStyle.Record(),
                spinning = isPlaying,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.player_now_playing).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = artistName(song.artist),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            PhonoEqualizerBars(playing = isPlaying, modifier = Modifier.padding(end = PhonoTheme.spacing.small))
        }
        val brass = MaterialTheme.colorScheme.primary
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .clip(shape),
        ) {
            val line = ProgressLineHeight.toPx()
            drawRect(
                color = brass,
                topLeft = Offset(0f, size.height - line),
                size = Size(size.width * progress().fraction, line),
            )
        }
    }
}

/** "Next from Night Ferry · 7 songs", or "Up next" when the queue's source is unknown. */
@Composable
internal fun SectionHeader(
    source: QueueSource?,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = PhonoTheme.spacing.extraLarge, bottom = PhonoTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (source != null) {
                stringResource(R.string.player_next_from, sourceName(source))
            } else {
                stringResource(R.string.player_up_next)
            },
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = pluralStringResource(R.plurals.player_song_count, count, count.toCountText()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * A queued song: picture disc, title, "artist · length" and [dragHandle].
 * While dragged it lifts as glass with a shadow and a slight tilt.
 */
@Composable
private fun QueueRow(
    song: Song,
    isDragging: Boolean,
    onClick: () -> Unit,
    accessibilityActions: List<CustomAccessibilityAction>,
    modifier: Modifier = Modifier,
    dragHandle: @Composable () -> Unit,
) {
    val shape = MaterialTheme.shapes.medium
    PhonoGlass(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                if (isDragging) {
                    rotationZ = DRAG_TILT_DEGREES
                    translationX = DragOffsetX.toPx()
                    translationY = DragOffsetY.toPx()
                }
            },
        shape = shape,
        frosted = isDragging,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = RowHeight)
                .clip(shape)
                .clickable(onClick = onClick)
                .semantics { customActions = accessibilityActions }
                .padding(start = PhonoTheme.spacing.small),
            horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PhonoDisc(
                art = rememberArtworkPainter(song.artworkUri),
                contentDescription = null,
                modifier = Modifier.size(RowDiscSize),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.player_details,
                        artistName(song.artist),
                        song.duration.toClockTime(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            dragHandle()
        }
    }
}

/** The handle a row is dragged by: brass while dragging. */
@Composable
private fun DragHandle(
    songTitle: String,
    isDragging: Boolean,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.player_reorder, songTitle)
    Box(
        modifier = modifier
            .size(HandleSize)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(PhonoIcons.DragHandle),
            contentDescription = null,
            tint = if (isDragging) MaterialTheme.colorScheme.primary else PhonoTheme.colors.textTertiary,
            modifier = Modifier.size(HandleIconSize),
        )
    }
}

private val CardHeight = 84.dp
private val CardDiscSize = 64.dp
private val ProgressLineHeight = 3.dp
private val RowHeight = 60.dp
private val RowDiscSize = 44.dp
private val HandleSize = 48.dp
private val HandleIconSize = 20.dp
private val DragOffsetX = 6.dp
private val DragOffsetY = (-2).dp
private const val DRAG_TILT_DEGREES = -1.2f
