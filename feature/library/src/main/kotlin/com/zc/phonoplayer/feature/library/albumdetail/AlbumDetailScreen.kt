package com.zc.phonoplayer.feature.library.albumdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoAlbumHero
import com.zc.phonoplayer.core.designsystem.component.PhonoEqualizerBars
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.designsystem.theme.withTabularNumbers
import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.feature.library.R
import com.zc.phonoplayer.feature.library.components.DetailScaffold
import com.zc.phonoplayer.feature.library.components.LibraryItem
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.MoreButton
import com.zc.phonoplayer.feature.library.components.PlayShuffleButtons
import com.zc.phonoplayer.feature.library.components.RowInset
import com.zc.phonoplayer.feature.library.components.RowTitle
import com.zc.phonoplayer.feature.library.components.SongDuration
import com.zc.phonoplayer.feature.library.components.albumTitle
import com.zc.phonoplayer.feature.library.components.artistName
import com.zc.phonoplayer.feature.library.components.details
import com.zc.phonoplayer.feature.library.components.songCount
import com.zc.phonoplayer.feature.library.components.toCountText
import com.zc.phonoplayer.feature.library.components.totalTime
import com.zc.phonoplayer.feature.library.preview.previewAlbumDetail

@Composable
internal fun AlbumDetailRoute(
    albumId: AlbumId,
    onBackClick: () -> Unit,
    onArtistClick: (ArtistId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlbumDetailViewModel = hiltViewModel<AlbumDetailViewModel, AlbumDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(albumId.value) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AlbumDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onArtistClick = onArtistClick,
        onPlayClick = viewModel::onPlayClick,
        onShuffleClick = viewModel::onShuffleClick,
        onSongClick = viewModel::onSongClick,
        // Song options (play next, add to queue…) aren't built yet.
        onSongMoreClick = {},
        modifier = modifier,
    )
}

/**
 * The Album screen (`AlbumDetail` in the design): the sleeve with its record
 * sliding out, the title, the artist (which opens the artist), Play and
 * Shuffle, and the numbered tracks, the one in the player highlighted.
 */
@Composable
internal fun AlbumDetailScreen(
    uiState: AlbumDetailUiState,
    onBackClick: () -> Unit,
    onArtistClick: (ArtistId) -> Unit,
    onPlayClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        artworkUri = (uiState as? AlbumDetailUiState.Success)?.album?.artworkUri,
        onBackClick = onBackClick,
        modifier = modifier,
    ) { contentPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = contentPadding) {
            when (uiState) {
                AlbumDetailUiState.Loading -> Unit
                AlbumDetailUiState.NotFound -> item(key = "message", contentType = "message") {
                    LibraryMessage(
                        title = stringResource(R.string.library_album_not_found_title),
                        body = stringResource(R.string.library_album_not_found_body),
                    )
                }

                AlbumDetailUiState.Error -> item(key = "message", contentType = "message") {
                    LibraryMessage(
                        title = stringResource(R.string.library_error_title),
                        body = stringResource(R.string.library_error_body),
                    )
                }

                is AlbumDetailUiState.Success -> {
                    item(key = "header", contentType = "header") {
                        AlbumHeader(
                            state = uiState,
                            onArtistClick = onArtistClick,
                            onPlayClick = onPlayClick,
                            onShuffleClick = onShuffleClick,
                            modifier = Modifier.padding(horizontal = PhonoTheme.spacing.gutter),
                        )
                    }
                    trackRows(uiState, onSongClick = onSongClick, onSongMoreClick = onSongMoreClick)
                }
            }
        }
    }
}

@Composable
private fun AlbumHeader(
    state: AlbumDetailUiState.Success,
    onArtistClick: (ArtistId) -> Unit,
    onPlayClick: () -> Unit,
    onShuffleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val album = state.album
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = PhonoTheme.spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PhonoAlbumHero(
            artworkUri = album.artworkUri,
            contentDescription = null,
            spinning = state.isAlbumPlaying,
        )
        Text(
            text = albumTitle(album.title),
            modifier = Modifier
                .padding(top = PhonoTheme.spacing.large)
                .semantics { heading() },
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center,
            maxLines = TITLE_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        ArtistLink(album = album, onArtistClick = onArtistClick)
        Text(
            text = albumDetails(album),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        PlayShuffleButtons(
            onPlayClick = onPlayClick,
            onShuffleClick = onShuffleClick,
            modifier = Modifier.padding(top = PhonoTheme.spacing.large),
        )
    }
}

/** The album's artist in brass, opening the artist; plain when they aren't a library artist ("Various Artists"). */
@Composable
private fun ArtistLink(
    album: Album,
    onArtistClick: (ArtistId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val artistId = album.artistId
    val link = if (artistId != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClickLabel = stringResource(R.string.library_open_artist), role = Role.Button) {
                onArtistClick(artistId)
            }
    } else {
        Modifier
    }
    // As tall as a touch target either way, so the header's spacing doesn't change with the link.
    Box(
        modifier = modifier.heightIn(min = LocalMinimumInteractiveComponentSize.current),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = artistName(album.artist),
            modifier = link.padding(horizontal = PhonoTheme.spacing.medium, vertical = PhonoTheme.spacing.extraSmall),
            style = MaterialTheme.typography.titleSmall,
            color = if (artistId != null) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** "2024 · 11 songs · 41 min", without the year when no song has one. */
@Composable
private fun albumDetails(album: Album): String {
    val songsAndTime = details(songCount(album.songCount), totalTime(album.duration))
    return album.year?.let { details(it.toString(), songsAndTime) } ?: songsAndTime
}

/** The tracks, under a "Disc N" label per disc when the album has more than one. */
private fun LazyListScope.trackRows(
    state: AlbumDetailUiState.Success,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
    val discs = state.songs.groupBy { it.discNumber ?: 1 }
    discs.forEach { (disc, songs) ->
        if (discs.size > 1) {
            item(key = "disc-$disc", contentType = "disc") { DiscLabel(disc) }
        }
        itemsIndexed(
            items = songs,
            key = { _, song -> song.id.value },
            contentType = { _, _ -> "track" },
        ) { index, song ->
            val isCurrent = song.id == state.nowPlayingSongId
            TrackRow(
                number = song.trackNumber ?: (index + 1),
                song = song,
                showArtist = song.artist != null && !song.artist.equals(state.album.artist, ignoreCase = true),
                isCurrent = isCurrent,
                isPlaying = isCurrent && state.isPlaying,
                onClick = { onSongClick(song) },
                onMoreClick = { onSongMoreClick(song) },
                modifier = Modifier.padding(horizontal = PhonoTheme.spacing.gutter - RowInset),
            )
        }
    }
}

@Composable
private fun DiscLabel(
    disc: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.library_disc, disc.toCountText()).uppercase(),
        modifier = modifier
            .padding(horizontal = PhonoTheme.spacing.gutter)
            .padding(top = PhonoTheme.spacing.large, bottom = PhonoTheme.spacing.small)
            .semantics { heading() },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * A 56 dp track row: the track number, title, duration and a more button. The
 * song in the player gets the Songs highlight, with equalizer bars in place of
 * its number. [showArtist] adds the song's artist under the title, for songs
 * by someone other than the album artist.
 */
@Composable
private fun TrackRow(
    number: Int,
    song: Song,
    showArtist: Boolean,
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
                .heightIn(min = TrackRowHeight)
                .padding(start = PhonoTheme.spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.widthIn(min = NumberWidth), contentAlignment = Alignment.Center) {
                if (isCurrent) {
                    PhonoEqualizerBars(playing = isPlaying)
                } else {
                    Text(
                        text = number.toCountText(),
                        style = MaterialTheme.typography.bodyMedium.withTabularNumbers(),
                        color = PhonoTheme.colors.textTertiary,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = PhonoTheme.spacing.small),
            ) {
                RowTitle(text = song.title, isCurrent = isCurrent)
                if (showArtist) {
                    Text(
                        text = artistName(song.artist),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            SongDuration(song = song)
            MoreButton(title = song.title, onClick = onMoreClick)
        }
    }
}

private const val TITLE_MAX_LINES = 3
private val TrackRowHeight = 56.dp
private val NumberWidth = 22.dp

@PreviewLightDark
@Composable
private fun AlbumDetailScreenPreview() {
    PhonoplayerTheme {
        AlbumDetailScreen(
            uiState = previewAlbumDetail,
            onBackClick = {},
            onArtistClick = {},
            onPlayClick = {},
            onShuffleClick = {},
            onSongClick = {},
            onSongMoreClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun AlbumDetailScreenNotFoundPreview() {
    PhonoplayerTheme {
        AlbumDetailScreen(
            uiState = AlbumDetailUiState.NotFound,
            onBackClick = {},
            onArtistClick = {},
            onPlayClick = {},
            onShuffleClick = {},
            onSongClick = {},
            onSongMoreClick = {},
        )
    }
}
