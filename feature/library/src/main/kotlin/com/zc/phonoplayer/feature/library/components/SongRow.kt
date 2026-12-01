package com.zc.phonoplayer.feature.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoDisc
import com.zc.phonoplayer.core.designsystem.component.PhonoEqualizerBars
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.withTabularNumbers
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.feature.library.R

/**
 * A 64 dp song row: picture disc, title, [supportingText] (the artist on
 * Songs and Search), duration and a more button. The song in the player
 * ([isCurrent]) gets a Brass soft highlight, a brass title, and equalizer bars
 * instead of the duration; its disc and bars move while [isPlaying].
 *
 * The highlight reaches [RowInset] into the screen gutter, so lay rows out
 * that much wider than the content around them.
 */
@Composable
internal fun SongRow(
    song: Song,
    supportingText: String,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val highlight = if (isCurrent) {
        Modifier.background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.large)
    } else {
        Modifier
    }
    LibraryItem(onClick = onClick, modifier = modifier.fillMaxWidth().then(highlight)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = RowHeight)
                .padding(start = RowInset),
            horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PhonoDisc(
                art = rememberArtworkPainter(song.artworkUri),
                contentDescription = null,
                modifier = Modifier.size(DiscSize),
                spinning = isPlaying,
                // The highlight is translucent; primaryContainer is the same color, opaque.
                holeColor = MaterialTheme.colorScheme.run { if (isCurrent) primaryContainer else background },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = PhonoTheme.spacing.small),
            ) {
                RowTitle(text = song.title, isCurrent = isCurrent)
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            DurationOrBars(song = song, isCurrent = isCurrent, isPlaying = isPlaying)
            MoreButton(title = song.title, onClick = onMoreClick)
        }
    }
}

/** How far a row's highlight reaches into the screen gutter. */
internal val RowInset = 8.dp

/** A row's title: brass for the song in the player. */
@Composable
internal fun RowTitle(
    text: String,
    isCurrent: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleSmall,
        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The song's length, or equalizer bars for the song in the player. */
@Composable
internal fun DurationOrBars(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    if (isCurrent) {
        PhonoEqualizerBars(playing = isPlaying, modifier = modifier)
    } else {
        SongDuration(song = song, modifier = modifier)
    }
}

/** The song's length, "3:42", in quiet tabular figures. */
@Composable
internal fun SongDuration(
    song: Song,
    modifier: Modifier = Modifier,
) {
    Text(
        text = song.duration.toTrackTime(),
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium.withTabularNumbers(),
        color = PhonoTheme.colors.textTertiary,
    )
}

/** A row's more button, for the song titled [title]. */
@Composable
internal fun MoreButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(PhonoIcons.More),
            contentDescription = stringResource(R.string.library_more_options, title),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(MoreIconSize),
        )
    }
}

private val RowHeight = 64.dp
private val DiscSize = 48.dp
private val MoreIconSize = 20.dp
