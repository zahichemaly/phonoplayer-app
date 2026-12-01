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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.zc.phonoplayer.feature.library.components.AlphabetIndexedList
import com.zc.phonoplayer.feature.library.components.LibraryActions
import com.zc.phonoplayer.feature.library.components.LibraryHeader
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.LibraryScaffold
import com.zc.phonoplayer.feature.library.components.ListLetters
import com.zc.phonoplayer.feature.library.components.albumCount
import com.zc.phonoplayer.feature.library.components.artistName
import com.zc.phonoplayer.feature.library.components.details
import com.zc.phonoplayer.feature.library.components.extendEnd
import com.zc.phonoplayer.feature.library.components.headerItem
import com.zc.phonoplayer.feature.library.components.libraryContentPadding
import com.zc.phonoplayer.feature.library.components.rememberListHeaderHeight
import com.zc.phonoplayer.feature.library.preview.previewAlbums
import kotlinx.coroutines.launch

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
        val gridState = rememberLazyGridState()
        val scope = rememberCoroutineScope()
        val headerHeight = rememberListHeaderHeight()
        AlphabetIndexedList(
            letters = rememberAlbumLetters(uiState),
            headerHeight = headerHeight,
            // The header is the grid's first item.
            onJump = { position -> scope.launch { gridState.scrollToItem(1 + position) } },
            modifier = Modifier.padding(innerPadding),
        ) { endRoom ->
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = MinCellWidth),
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = libraryContentPadding(endRoom = endRoom),
                horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.extraLarge),
            ) {
                albumsContent(
                    uiState = uiState,
                    headerModifier = Modifier
                        .extendEnd(endRoom)
                        .headerItem(headerHeight, "header"),
                    headerActions = headerActions,
                    onSortOrderChange = onSortOrderChange,
                    onAlbumClick = onAlbumClick,
                )
            }
        }
    }
}

/** The title and sort chip ([headerModifier]), then a message or the albums. */
@Suppress("LongParameterList") // A lazy grid section: the screen's state and its events.
private fun LazyGridScope.albumsContent(
    uiState: AlbumsUiState,
    headerModifier: Modifier,
    headerActions: @Composable () -> Unit,
    onSortOrderChange: (AlbumSortOrder) -> Unit,
    onAlbumClick: (Album) -> Unit,
) {
    fullWidthItem(key = "header", contentType = "header") {
        Column(modifier = headerModifier) {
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

        is AlbumsUiState.Success -> if (uiState.albums.isEmpty()) {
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

private fun LazyGridScope.fullWidthItem(
    key: String,
    contentType: String,
    content: @Composable () -> Unit,
) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = contentType) { content() }
}

/** The A–Z index for the albums as listed, when they're sorted by name: by title, or by artist. */
@Composable
private fun rememberAlbumLetters(uiState: AlbumsUiState): ListLetters? {
    val albums = (uiState as? AlbumsUiState.Success)?.albums
    val sortOrder = (uiState as? AlbumsUiState.Success)?.sortOrder
    return remember(albums, sortOrder) {
        if (albums.isNullOrEmpty()) {
            null
        } else {
            when (sortOrder) {
                AlbumSortOrder.Title -> ListLetters.of(albums.map { it.title })
                AlbumSortOrder.Artist -> ListLetters.of(albums.map { it.artist })
                AlbumSortOrder.Year, AlbumSortOrder.RecentlyAdded, null -> null
            }
        }
    }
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
