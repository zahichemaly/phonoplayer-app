package com.zc.phonoplayer.feature.library.songs

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoButton
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.feature.library.R
import com.zc.phonoplayer.feature.library.components.AlphabetIndexedList
import com.zc.phonoplayer.feature.library.components.LibraryActions
import com.zc.phonoplayer.feature.library.components.LibraryHeader
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.LibraryScaffold
import com.zc.phonoplayer.feature.library.components.ListLetters
import com.zc.phonoplayer.feature.library.components.RowInset
import com.zc.phonoplayer.feature.library.components.SongRow
import com.zc.phonoplayer.feature.library.components.SortChip
import com.zc.phonoplayer.feature.library.components.albumTitle
import com.zc.phonoplayer.feature.library.components.artistName
import com.zc.phonoplayer.feature.library.components.details
import com.zc.phonoplayer.feature.library.components.extendEnd
import com.zc.phonoplayer.feature.library.components.headerItem
import com.zc.phonoplayer.feature.library.components.libraryContentPadding
import com.zc.phonoplayer.feature.library.components.rememberListHeaderHeight
import com.zc.phonoplayer.feature.library.components.songCount
import com.zc.phonoplayer.feature.library.preview.previewSongs
import kotlinx.coroutines.launch

@Composable
internal fun SongsRoute(
    headerActions: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SongsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SongsScreen(
        uiState = uiState,
        onSortOrderChange = viewModel::onSortOrderChange,
        onShuffleClick = viewModel::onShuffleClick,
        onSongClick = viewModel::onSongClick,
        // Song options (add to playlist, go to album…) aren't designed yet.
        onSongMoreClick = {},
        modifier = modifier,
        headerActions = headerActions,
    )
}

@Composable
internal fun SongsScreen(
    uiState: SongsUiState,
    onSortOrderChange: (SortOrder) -> Unit,
    onShuffleClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
    headerActions: @Composable () -> Unit = {},
) {
    LibraryScaffold(modifier = modifier) { innerPadding ->
        val listState = rememberLazyListState()
        val scope = rememberCoroutineScope()
        val headerHeight = rememberListHeaderHeight()
        AlphabetIndexedList(
            letters = rememberSongLetters(uiState),
            headerHeight = headerHeight,
            onJump = { position -> scope.launch { listState.scrollToItem(ITEMS_BEFORE_SONGS + position) } },
            modifier = Modifier.padding(innerPadding),
        ) { endRoom ->
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = libraryContentPadding(rowInset = RowInset, endRoom = endRoom),
            ) {
                item(key = "header", contentType = "header") {
                    LibraryHeader(
                        title = stringResource(R.string.library_songs_title),
                        count = (uiState as? SongsUiState.Success)?.let { songCount(it.songs.size) },
                        modifier = Modifier
                            .extendEnd(endRoom)
                            .headerItem(headerHeight, "header")
                            .padding(horizontal = RowInset),
                        actions = headerActions,
                    )
                }
                songsContent(
                    uiState = uiState,
                    headerModifier = Modifier
                        .extendEnd(endRoom)
                        .headerItem(headerHeight, "actions"),
                    onSortOrderChange = onSortOrderChange,
                    onShuffleClick = onShuffleClick,
                    onSongClick = onSongClick,
                    onSongMoreClick = onSongMoreClick,
                )
            }
        }
    }
}

/** Below the title: a message, or Shuffle and the sort chip ([headerModifier]) and the songs. */
@Suppress("LongParameterList") // A lazy list section: the screen's state and its events.
private fun LazyListScope.songsContent(
    uiState: SongsUiState,
    headerModifier: Modifier,
    onSortOrderChange: (SortOrder) -> Unit,
    onShuffleClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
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
                        modifier = headerModifier.padding(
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

/** The A–Z index for the songs as listed, when they're sorted by name: by title, or by artist. */
@Composable
private fun rememberSongLetters(uiState: SongsUiState): ListLetters? {
    val songs = (uiState as? SongsUiState.Success)?.songs
    val sortOrder = (uiState as? SongsUiState.Success)?.sortOrder
    return remember(songs, sortOrder) {
        if (songs.isNullOrEmpty()) {
            null
        } else {
            when (sortOrder) {
                SortOrder.Title -> ListLetters.of(songs.map { it.title })
                SortOrder.Artist -> ListLetters.of(songs.map { it.artist })
                SortOrder.RecentlyAdded, null -> null
            }
        }
    }
}

/** The list's items above the songs: the title and the actions. */
private const val ITEMS_BEFORE_SONGS = 2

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
            supportingText = details(artistName(song.artist), albumTitle(song.album)),
            isCurrent = isCurrent,
            isPlaying = isCurrent && uiState.isPlaying,
            onClick = { onSongClick(song) },
            onMoreClick = { onSongMoreClick(song) },
        )
    }
}

/** Shuffle, and the sort chip at the end. */
@Composable
private fun SongsActions(
    sortOrder: SortOrder,
    onSortOrderChange: (SortOrder) -> Unit,
    onShuffleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryActions(modifier = modifier) {
        PhonoButton(
            text = stringResource(R.string.library_shuffle),
            onClick = onShuffleClick,
            icon = painterResource(PhonoIcons.Shuffle),
        )
        Spacer(Modifier.weight(1f))
        SortChip(sortOrder = sortOrder, onSortOrderChange = onSortOrderChange)
    }
}

@PreviewLightDark
@Composable
private fun SongsScreenPreview() {
    PhonoplayerTheme {
        SongsScreen(
            uiState = SongsUiState.Success(previewSongs, SortOrder.RecentlyAdded),
            onSortOrderChange = {},
            onShuffleClick = {},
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
            onSongClick = {},
            onSongMoreClick = {},
        )
    }
}
