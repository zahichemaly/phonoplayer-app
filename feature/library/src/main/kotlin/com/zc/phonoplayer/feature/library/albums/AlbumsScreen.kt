package com.zc.phonoplayer.feature.library.albums

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoDisc
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.feature.library.R
import com.zc.phonoplayer.feature.library.components.LibraryActions
import com.zc.phonoplayer.feature.library.components.LibraryHeader
import com.zc.phonoplayer.feature.library.components.LibraryItem
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.LibraryScaffold
import com.zc.phonoplayer.feature.library.components.SortChip
import com.zc.phonoplayer.feature.library.components.albumCount
import com.zc.phonoplayer.feature.library.components.albumTitle
import com.zc.phonoplayer.feature.library.components.artistName
import com.zc.phonoplayer.feature.library.components.details
import com.zc.phonoplayer.feature.library.components.libraryContentPadding
import com.zc.phonoplayer.feature.library.preview.previewAlbums

@Composable
internal fun AlbumsRoute(
    modifier: Modifier = Modifier,
    viewModel: AlbumsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AlbumsScreen(
        uiState = uiState,
        onSortOrderChange = viewModel::onSortOrderChange,
        // Plays the album until the Album screen exists.
        onAlbumClick = viewModel::onAlbumClick,
        modifier = modifier,
    )
}

@Composable
internal fun AlbumsScreen(
    uiState: AlbumsUiState,
    onSortOrderChange: (SortOrder) -> Unit,
    onAlbumClick: (Album) -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryScaffold(modifier = modifier) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = MinCellWidth),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = libraryContentPadding(),
            horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.extraLarge),
        ) {
            fullWidthItem(key = "header", contentType = "header") {
                Column {
                    LibraryHeader(
                        title = stringResource(R.string.library_albums_title),
                        count = (uiState as? AlbumsUiState.Success)?.let { albumCount(it.albums.size) },
                    )
                    if (uiState is AlbumsUiState.Success && uiState.albums.isNotEmpty()) {
                        LibraryActions {
                            Spacer(Modifier.weight(1f))
                            SortChip(sortOrder = uiState.sortOrder, onSortOrderChange = onSortOrderChange)
                        }
                    }
                }
            }
            when (uiState) {
                AlbumsUiState.Loading -> Unit
                AlbumsUiState.Error -> fullWidthItem(key = "error", contentType = "message") {
                    LibraryMessage(
                        title = stringResource(R.string.library_error_title),
                        body = stringResource(R.string.library_error_body),
                    )
                }

                is AlbumsUiState.Success -> {
                    if (uiState.albums.isEmpty()) {
                        fullWidthItem(key = "empty", contentType = "message") {
                            LibraryMessage(
                                title = stringResource(R.string.library_empty_albums_title),
                                body = stringResource(R.string.library_empty_albums_body),
                            )
                        }
                    } else {
                        items(items = uiState.albums, key = { it.id.value }, contentType = { "album" }) { album ->
                            val isCurrent = album.id == uiState.nowPlayingAlbumId
                            AlbumItem(
                                album = album,
                                isCurrent = isCurrent,
                                isPlaying = isCurrent && uiState.isPlaying,
                                onClick = { onAlbumClick(album) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun LazyGridScope.fullWidthItem(
    key: String,
    contentType: String,
    content: @Composable () -> Unit,
) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = contentType) { content() }
}

/**
 * A 156 dp picture disc with the title and "artist · year" centered below.
 * The album of the song in the player ([isCurrent]) gets a brass ring around
 * its disc, which turns while [isPlaying].
 */
@Composable
private fun AlbumItem(
    album: Album,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryItem(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        AlbumItemContent(album = album, isCurrent = isCurrent, isPlaying = isPlaying)
    }
}

@Composable
private fun AlbumItemContent(
    album: Album,
    isCurrent: Boolean,
    isPlaying: Boolean,
) {
    val ringColor = MaterialTheme.colorScheme.primary
    val ring = if (isCurrent) {
        Modifier.drawBehind {
            // A 2 dp ring whose outer edge is 6 dp outside the disc.
            val stroke = RingWidth.toPx()
            drawCircle(
                color = ringColor,
                radius = size.minDimension / 2 + RingGap.toPx() - stroke / 2,
                style = Stroke(stroke),
            )
        }
    } else {
        Modifier
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(CaptionGap),
    ) {
        PhonoDisc(
            art = rememberArtworkPainter(album.artworkUri),
            contentDescription = null,
            modifier = Modifier
                .widthIn(max = DiscSize)
                .fillMaxWidth()
                .then(ring),
            spinning = isPlaying,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = albumTitle(album.title),
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = details(artistName(album.artist), album.year?.toString()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val DiscSize = 156.dp

/** Two columns on phones, more on wider screens. */
private val MinCellWidth = 140.dp
private val CaptionGap = 10.dp
private val RingWidth = 2.dp
private val RingGap = 6.dp

@PreviewLightDark
@Composable
private fun AlbumsScreenPreview() {
    PhonoplayerTheme {
        AlbumsScreen(
            uiState = AlbumsUiState.Success(previewAlbums, SortOrder.RecentlyAdded),
            onSortOrderChange = {},
            onAlbumClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun AlbumsScreenPlayingPreview() {
    PhonoplayerTheme {
        AlbumsScreen(
            uiState = AlbumsUiState.Success(
                albums = previewAlbums,
                sortOrder = SortOrder.RecentlyAdded,
                nowPlayingAlbumId = previewAlbums[1].id,
                isPlaying = true,
            ),
            onSortOrderChange = {},
            onAlbumClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun AlbumsScreenErrorPreview() {
    PhonoplayerTheme {
        AlbumsScreen(uiState = AlbumsUiState.Error, onSortOrderChange = {}, onAlbumClick = {})
    }
}
