package com.zc.phonoplayer.feature.library.artistdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoDisc
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscStyle
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.feature.library.R
import com.zc.phonoplayer.feature.library.components.AlbumCard
import com.zc.phonoplayer.feature.library.components.AlbumRingReach
import com.zc.phonoplayer.feature.library.components.DetailScaffold
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.PlayShuffleButtons
import com.zc.phonoplayer.feature.library.components.RowInset
import com.zc.phonoplayer.feature.library.components.SectionTitle
import com.zc.phonoplayer.feature.library.components.SongRow
import com.zc.phonoplayer.feature.library.components.albumCount
import com.zc.phonoplayer.feature.library.components.albumTitle
import com.zc.phonoplayer.feature.library.components.artistName
import com.zc.phonoplayer.feature.library.components.details
import com.zc.phonoplayer.feature.library.components.songCount
import com.zc.phonoplayer.feature.library.components.totalTime
import com.zc.phonoplayer.feature.library.preview.previewArtistDetail

@Composable
internal fun ArtistDetailRoute(
    artistId: ArtistId,
    onBackClick: () -> Unit,
    onAlbumClick: (AlbumId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ArtistDetailViewModel = hiltViewModel<ArtistDetailViewModel, ArtistDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(artistId.value) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ArtistDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onAlbumClick = onAlbumClick,
        onPlayClick = viewModel::onPlayClick,
        onShuffleClick = viewModel::onShuffleClick,
        onSongClick = viewModel::onSongClick,
        // Song options (play next, add to queue…) aren't built yet.
        onSongMoreClick = {},
        modifier = modifier,
    )
}

/**
 * The Artist screen: the artist's records as a Stack, their name, Play and
 * Shuffle, a carousel of their albums (each opens the album), and their songs
 * album by album, the one in the player highlighted.
 */
@Composable
internal fun ArtistDetailScreen(
    uiState: ArtistDetailUiState,
    onBackClick: () -> Unit,
    onAlbumClick: (AlbumId) -> Unit,
    onPlayClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        artworkUri = (uiState as? ArtistDetailUiState.Success)?.artist?.artworkUri,
        onBackClick = onBackClick,
        modifier = modifier,
    ) { contentPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = contentPadding) {
            when (uiState) {
                ArtistDetailUiState.Loading -> Unit
                ArtistDetailUiState.NotFound -> item(key = "message", contentType = "message") {
                    LibraryMessage(
                        title = stringResource(R.string.library_artist_not_found_title),
                        body = stringResource(R.string.library_artist_not_found_body),
                    )
                }

                ArtistDetailUiState.Error -> item(key = "message", contentType = "message") {
                    LibraryMessage(
                        title = stringResource(R.string.library_error_title),
                        body = stringResource(R.string.library_error_body),
                    )
                }

                is ArtistDetailUiState.Success -> artistContent(
                    state = uiState,
                    onAlbumClick = onAlbumClick,
                    onPlayClick = onPlayClick,
                    onShuffleClick = onShuffleClick,
                    onSongClick = onSongClick,
                    onSongMoreClick = onSongMoreClick,
                )
            }
        }
    }
}

@Suppress("LongParameterList") // A lazy list section: the screen's state and its events.
private fun LazyListScope.artistContent(
    state: ArtistDetailUiState.Success,
    onAlbumClick: (AlbumId) -> Unit,
    onPlayClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
    item(key = "header", contentType = "header") {
        ArtistHeader(
            state = state,
            onPlayClick = onPlayClick,
            onShuffleClick = onShuffleClick,
            modifier = Modifier.padding(horizontal = PhonoTheme.spacing.gutter),
        )
    }
    if (state.albums.isNotEmpty()) {
        item(key = "albums-title", contentType = "section") {
            SectionTitle(text = stringResource(R.string.library_artist_albums))
        }
        item(key = "albums", contentType = "albums") {
            AlbumCarousel(state = state, onAlbumClick = onAlbumClick)
        }
    }
    item(key = "songs-title", contentType = "section") {
        SectionTitle(text = stringResource(R.string.library_artist_songs))
    }
    items(items = state.songs, key = { it.id.value }, contentType = { "song" }) { song ->
        val isCurrent = song.id == state.nowPlayingSongId
        SongRow(
            song = song,
            supportingText = albumTitle(song.album),
            isCurrent = isCurrent,
            isPlaying = isCurrent && state.isPlaying,
            onClick = { onSongClick(song) },
            onMoreClick = { onSongMoreClick(song) },
            modifier = Modifier.padding(horizontal = PhonoTheme.spacing.gutter - RowInset),
        )
    }
}

@Composable
private fun ArtistHeader(
    state: ArtistDetailUiState.Success,
    onPlayClick: () -> Unit,
    onShuffleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val artist = state.artist
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.extraSmall),
    ) {
        ArtistArtwork(artist = artist, modifier = Modifier.padding(bottom = PhonoTheme.spacing.medium))
        Text(
            text = artistName(artist.name),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center,
            maxLines = NAME_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = details(
                details(albumCount(artist.albumCount), songCount(artist.songCount)),
                totalTime(state.duration),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        PlayShuffleButtons(
            onPlayClick = onPlayClick,
            onShuffleClick = onShuffleClick,
            modifier = Modifier.padding(top = PhonoTheme.spacing.medium),
        )
    }
}

/** The artist's newest cover: a Stack when they have more than one album, as in the Artists grid. */
@Composable
private fun ArtistArtwork(
    artist: Artist,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .widthIn(max = ArtworkWidth)
            .fillMaxWidth()
            .aspectRatio(STACK_ASPECT_RATIO),
        contentAlignment = Alignment.Center,
    ) {
        val isStack = artist.albumCount > 1
        PhonoDisc(
            art = rememberArtworkPainter(artist.artworkUri),
            contentDescription = null,
            modifier = if (isStack) Modifier.fillMaxSize() else Modifier.fillMaxHeight(),
            style = if (isStack) PhonoDiscStyle.Stack else PhonoDiscStyle.PictureDisc,
        )
    }
}

/** The artist's albums, newest first, as picture discs with their year; each opens its album. */
@Composable
private fun AlbumCarousel(
    state: ArtistDetailUiState.Success,
    onAlbumClick: (AlbumId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        // Vertical room for the current album's ring, which the row would clip.
        contentPadding = PaddingValues(horizontal = PhonoTheme.spacing.gutter, vertical = AlbumRingReach),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large),
    ) {
        items(items = state.albums, key = { it.id.value }, contentType = { "album" }) { album ->
            val isCurrent = album.id == state.nowPlayingAlbumId
            AlbumCard(
                album = album,
                caption = album.year?.toString(),
                isCurrent = isCurrent,
                isPlaying = isCurrent && state.isPlaying,
                onClick = { onAlbumClick(album.id) },
                modifier = Modifier.width(CarouselDiscSize),
            )
        }
    }
}

private const val NAME_MAX_LINES = 3
private const val STACK_ASPECT_RATIO = 1.25f

/** A Stack with a 192 dp front disc. */
private val ArtworkWidth = 240.dp

/** Albums in the carousel are the size of the Home carousel's. */
private val CarouselDiscSize = 116.dp

@PreviewLightDark
@Composable
private fun ArtistDetailScreenPreview() {
    PhonoplayerTheme {
        ArtistDetailScreen(
            uiState = previewArtistDetail,
            onBackClick = {},
            onAlbumClick = {},
            onPlayClick = {},
            onShuffleClick = {},
            onSongClick = {},
            onSongMoreClick = {},
        )
    }
}
