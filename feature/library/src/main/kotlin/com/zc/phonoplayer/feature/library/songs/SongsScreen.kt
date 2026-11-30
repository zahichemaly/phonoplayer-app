package com.zc.phonoplayer.feature.library.songs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoButton
import com.zc.phonoplayer.core.designsystem.component.PhonoDisc
import com.zc.phonoplayer.core.designsystem.component.PhonoEqualizerBars
import com.zc.phonoplayer.core.designsystem.component.PhonoTonalButton
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.designsystem.theme.withTabularNumbers
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.feature.library.R
import com.zc.phonoplayer.feature.library.components.LibraryActions
import com.zc.phonoplayer.feature.library.components.LibraryHeader
import com.zc.phonoplayer.feature.library.components.LibraryItem
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.LibraryScaffold
import com.zc.phonoplayer.feature.library.components.SortChip
import com.zc.phonoplayer.feature.library.components.albumTitle
import com.zc.phonoplayer.feature.library.components.artistName
import com.zc.phonoplayer.feature.library.components.details
import com.zc.phonoplayer.feature.library.components.libraryContentPadding
import com.zc.phonoplayer.feature.library.components.songCount
import com.zc.phonoplayer.feature.library.components.toTrackTime
import com.zc.phonoplayer.feature.library.preview.previewSongs

@Composable
internal fun SongsRoute(
    modifier: Modifier = Modifier,
    viewModel: SongsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SongsScreen(
        uiState = uiState,
        onSortOrderChange = viewModel::onSortOrderChange,
        onShuffleClick = viewModel::onShuffleClick,
        onPlayClick = viewModel::onPlayClick,
        onSongClick = viewModel::onSongClick,
        // Song options (add to playlist, go to album…) aren't designed yet.
        onSongMoreClick = {},
        modifier = modifier,
    )
}

@Composable
internal fun SongsScreen(
    uiState: SongsUiState,
    onSortOrderChange: (SortOrder) -> Unit,
    onShuffleClick: () -> Unit,
    onPlayClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryScaffold(modifier = modifier) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = libraryContentPadding(rowInset = RowInset),
        ) {
            item(key = "header", contentType = "header") {
                LibraryHeader(
                    title = stringResource(R.string.library_songs_title),
                    count = (uiState as? SongsUiState.Success)?.let { songCount(it.songs.size) },
                    modifier = Modifier.padding(horizontal = RowInset),
                )
            }
            when (uiState) {
                SongsUiState.Loading -> Unit
                SongsUiState.Error -> item(key = "error", contentType = "message") {
                    LibraryMessage(
                        title = stringResource(R.string.library_error_title),
                        body = stringResource(R.string.library_error_body),
                    )
                }

                is SongsUiState.Success -> {
                    if (uiState.songs.isEmpty()) {
                        item(key = "empty", contentType = "message") {
                            LibraryMessage(
                                title = stringResource(R.string.library_empty_songs_title),
                                body = stringResource(R.string.library_empty_songs_body),
                            )
                        }
                    } else {
                        item(key = "actions", contentType = "actions") {
                            SongsActions(
                                sortOrder = uiState.sortOrder,
                                onSortOrderChange = onSortOrderChange,
                                onShuffleClick = onShuffleClick,
                                onPlayClick = onPlayClick,
                                modifier = Modifier.padding(
                                    start = RowInset,
                                    end = RowInset,
                                    bottom = PhonoTheme.spacing.small,
                                ),
                            )
                        }
                        songRows(uiState, onSongClick = onSongClick, onSongMoreClick = onSongMoreClick)
                    }
                }
            }
        }
    }
}

/** One row per song, the one in the player highlighted. */
private fun LazyListScope.songRows(
    uiState: SongsUiState.Success,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
    items(items = uiState.songs, key = { it.id.value }, contentType = { "song" }) { song ->
        val isCurrent = song.id == uiState.nowPlayingSongId
        SongRow(
            song = song,
            isCurrent = isCurrent,
            isPlaying = isCurrent && uiState.isPlaying,
            onClick = { onSongClick(song) },
            onMoreClick = { onSongMoreClick(song) },
        )
    }
}

/** Shuffle and Play, and the sort chip at the end. */
@Composable
private fun SongsActions(
    sortOrder: SortOrder,
    onSortOrderChange: (SortOrder) -> Unit,
    onShuffleClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryActions(modifier = modifier) {
        PhonoButton(
            text = stringResource(R.string.library_shuffle),
            onClick = onShuffleClick,
            icon = painterResource(PhonoIcons.Shuffle),
        )
        PhonoTonalButton(
            text = stringResource(R.string.library_play),
            onClick = onPlayClick,
            icon = painterResource(PhonoIcons.Play),
        )
        Spacer(Modifier.weight(1f))
        SortChip(sortOrder = sortOrder, onSortOrderChange = onSortOrderChange)
    }
}

/**
 * A 64 dp song row: picture disc, title, "artist · album", duration and a more
 * button. The song in the player ([isCurrent]) gets a Brass soft highlight, a
 * brass title, and equalizer bars instead of the duration; its disc and bars
 * move while [isPlaying].
 */
@Composable
private fun SongRow(
    song: Song,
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
        SongRowContent(song = song, isCurrent = isCurrent, isPlaying = isPlaying, onMoreClick = onMoreClick)
    }
}

@Composable
private fun SongRowContent(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onMoreClick: () -> Unit,
) {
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
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = details(artistName(song.artist), albumTitle(song.album)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isCurrent) {
            PhonoEqualizerBars(playing = isPlaying)
        } else {
            Text(
                text = song.duration.toTrackTime(),
                style = MaterialTheme.typography.bodyMedium.withTabularNumbers(),
                color = PhonoTheme.colors.textTertiary,
            )
        }
        IconButton(onClick = onMoreClick) {
            Icon(
                painter = painterResource(PhonoIcons.More),
                contentDescription = stringResource(R.string.library_more_options, song.title),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(MoreIconSize),
            )
        }
    }
}

/** How far a row's highlight reaches into the screen gutter. */
private val RowInset = 8.dp
private val RowHeight = 64.dp
private val DiscSize = 48.dp
private val MoreIconSize = 20.dp

@PreviewLightDark
@Composable
private fun SongsScreenPreview() {
    PhonoplayerTheme {
        SongsScreen(
            uiState = SongsUiState.Success(previewSongs, SortOrder.RecentlyAdded),
            onSortOrderChange = {},
            onShuffleClick = {},
            onPlayClick = {},
            onSongClick = {},
            onSongMoreClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SongsScreenPlayingPreview() {
    PhonoplayerTheme {
        SongsScreen(
            uiState = SongsUiState.Success(
                songs = previewSongs,
                sortOrder = SortOrder.RecentlyAdded,
                nowPlayingSongId = previewSongs[2].id,
                isPlaying = true,
            ),
            onSortOrderChange = {},
            onShuffleClick = {},
            onPlayClick = {},
            onSongClick = {},
            onSongMoreClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SongsScreenEmptyPreview() {
    PhonoplayerTheme {
        SongsScreen(
            uiState = SongsUiState.Success(emptyList(), SortOrder.RecentlyAdded),
            onSortOrderChange = {},
            onShuffleClick = {},
            onPlayClick = {},
            onSongClick = {},
            onSongMoreClick = {},
        )
    }
}
