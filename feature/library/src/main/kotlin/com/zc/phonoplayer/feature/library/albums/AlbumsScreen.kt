package com.zc.phonoplayer.feature.library.albums

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.feature.library.R
import com.zc.phonoplayer.feature.library.components.AlbumCard
import com.zc.phonoplayer.feature.library.components.AlbumSortChip
import com.zc.phonoplayer.feature.library.components.LibraryActions
import com.zc.phonoplayer.feature.library.components.LibraryHeader
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.LibraryScaffold
import com.zc.phonoplayer.feature.library.components.albumCount
import com.zc.phonoplayer.feature.library.components.artistName
import com.zc.phonoplayer.feature.library.components.details
import com.zc.phonoplayer.feature.library.components.libraryContentPadding
import com.zc.phonoplayer.feature.library.preview.previewAlbums

@Composable
internal fun AlbumsRoute(
    headerActions: @Composable () -> Unit,
    onAlbumClick: (AlbumId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlbumsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AlbumsScreen(
        uiState = uiState,
        onSortOrderChange = viewModel::onSortOrderChange,
        onAlbumClick = { album -> onAlbumClick(album.id) },
        modifier = modifier,
        headerActions = headerActions,
    )
}

@Composable
internal fun AlbumsScreen(
    uiState: AlbumsUiState,
    onSortOrderChange: (AlbumSortOrder) -> Unit,
    onAlbumClick: (Album) -> Unit,
    modifier: Modifier = Modifier,
    headerActions: @Composable () -> Unit = {},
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
                        actions = headerActions,
                    )
                    if (uiState is AlbumsUiState.Success && uiState.albums.isNotEmpty()) {
                        LibraryActions {
                            Spacer(Modifier.weight(1f))
                            AlbumSortChip(sortOrder = uiState.sortOrder, onSortOrderChange = onSortOrderChange)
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
                            AlbumCard(
                                album = album,
                                caption = details(artistName(album.artist), album.year?.toString()),
                                isCurrent = isCurrent,
                                isPlaying = isCurrent && uiState.isPlaying,
                                onClick = { onAlbumClick(album) },
                                modifier = Modifier.fillMaxWidth(),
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

/** Two columns on phones, more on wider screens. */
private val MinCellWidth = 140.dp

@PreviewLightDark
@Composable
private fun AlbumsScreenPreview() {
    PhonoplayerTheme {
        AlbumsScreen(
            uiState = AlbumsUiState.Success(previewAlbums, AlbumSortOrder.RecentlyAdded),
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
                sortOrder = AlbumSortOrder.RecentlyAdded,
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
