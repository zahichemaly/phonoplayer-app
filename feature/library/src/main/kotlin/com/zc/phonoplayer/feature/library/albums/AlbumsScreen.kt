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
        // The Album screen isn't built yet.
        onAlbumClick = {},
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
                            SortChip(sortOrder = uiState.sortOrder, onSortOrderChange = onSortOrderChange)
                            Spacer(Modifier.weight(1f))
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
                            AlbumItem(album = album, onClick = { onAlbumClick(album) })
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

/** A 156 dp picture disc with the title and "artist · year" centered below. */
@Composable
private fun AlbumItem(
    album: Album,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryItem(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        AlbumItemContent(album)
    }
}

@Composable
private fun AlbumItemContent(album: Album) {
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
                .fillMaxWidth(),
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
private fun AlbumsScreenErrorPreview() {
    PhonoplayerTheme {
        AlbumsScreen(uiState = AlbumsUiState.Error, onSortOrderChange = {}, onAlbumClick = {})
    }
}
