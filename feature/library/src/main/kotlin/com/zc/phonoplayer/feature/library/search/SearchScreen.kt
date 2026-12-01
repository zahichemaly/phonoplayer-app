package com.zc.phonoplayer.feature.library.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoIconButton
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.SearchResults
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.feature.library.R
import com.zc.phonoplayer.feature.library.components.AlbumCard
import com.zc.phonoplayer.feature.library.components.AlbumRingReach
import com.zc.phonoplayer.feature.library.components.ArtistCard
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.RowInset
import com.zc.phonoplayer.feature.library.components.SectionTitle
import com.zc.phonoplayer.feature.library.components.SongRow
import com.zc.phonoplayer.feature.library.components.artistName
import com.zc.phonoplayer.feature.library.preview.previewAlbums
import com.zc.phonoplayer.feature.library.preview.previewArtists
import com.zc.phonoplayer.feature.library.preview.previewSongs

@Composable
internal fun SearchRoute(
    onBackClick: () -> Unit,
    onAlbumClick: (AlbumId) -> Unit,
    onArtistClick: (ArtistId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // The field keeps its own text across rotation and process death; the
    // ViewModel's copy seeds it when the page is built again from saved state.
    val queryState = rememberTextFieldState(initialText = viewModel.initialQuery)
    LaunchedEffect(queryState, viewModel) {
        snapshotFlow { queryState.text.toString() }.collect(viewModel::onQueryChange)
    }
    SearchScreen(
        queryState = queryState,
        uiState = uiState,
        onBackClick = onBackClick,
        onAlbumClick = { album -> onAlbumClick(album.id) },
        onArtistClick = { artist -> onArtistClick(artist.id) },
        onSongClick = viewModel::onSongClick,
        // Song options (play next, add to queue…) aren't built yet.
        onSongMoreClick = {},
        modifier = modifier,
    )
}

/**
 * Search: a field at the top, and as the person types, the matching artists
 * and albums (each in a row that scrolls sideways) and songs. The keyboard
 * opens with the screen and gets out of the way when the results scroll.
 */
@Composable
internal fun SearchScreen(
    queryState: TextFieldState,
    uiState: SearchUiState,
    onBackClick: () -> Unit,
    onAlbumClick: (Album) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val hideKeyboardOnScroll = remember(keyboard) { HideKeyboardOnScroll(keyboard) }
    // Clear of the keyboard while it's open, and of the navigation bar otherwise.
    val bottom = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).asPaddingValues()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        SearchBar(
            queryState = queryState,
            onBackClick = onBackClick,
            // The bare Back arrow reaches into the gutter, lining up with Settings' (PhonoPageHeader).
            modifier = Modifier.padding(
                start = PhonoTheme.spacing.gutter - BackButtonInset,
                end = PhonoTheme.spacing.gutter,
                top = PhonoTheme.spacing.small,
                bottom = PhonoTheme.spacing.small,
            ),
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .nestedScroll(hideKeyboardOnScroll),
            contentPadding = PaddingValues(bottom = bottom.calculateBottomPadding() + PhonoTheme.spacing.large),
        ) {
            when (uiState) {
                SearchUiState.Idle -> Unit
                SearchUiState.Error -> item(key = "message", contentType = "message") {
                    LibraryMessage(
                        title = stringResource(R.string.library_error_title),
                        body = stringResource(R.string.library_error_body),
                    )
                }

                is SearchUiState.Results -> if (uiState.results.isEmpty) {
                    item(key = "message", contentType = "message") {
                        LibraryMessage(
                            title = stringResource(R.string.library_search_no_results_title),
                            body = stringResource(R.string.library_search_no_results_body, uiState.query),
                        )
                    }
                } else {
                    searchResults(uiState, onAlbumClick, onArtistClick, onSongClick, onSongMoreClick)
                }
            }
        }
    }
}

/** Back, and the search field, which takes the keyboard when the screen opens empty. */
@Composable
private fun SearchBar(
    queryState: TextFieldState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(focusRequester) {
        if (queryState.text.isEmpty()) focusRequester.requestFocus()
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PhonoIconButton(
            icon = painterResource(PhonoIcons.Back),
            contentDescription = stringResource(R.string.library_back),
            onClick = onBackClick,
        )
        TextField(
            state = queryState,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            textStyle = MaterialTheme.typography.bodyLarge,
            placeholder = { Text(stringResource(R.string.library_search_hint)) },
            leadingIcon = {
                Icon(painter = painterResource(PhonoIcons.Search), contentDescription = null, Modifier.size(IconSize))
            },
            trailingIcon = if (queryState.text.isNotEmpty()) {
                {
                    IconButton(onClick = { queryState.clearText() }) {
                        Icon(
                            painter = painterResource(PhonoIcons.Close),
                            contentDescription = stringResource(R.string.library_search_clear),
                            modifier = Modifier.size(IconSize),
                        )
                    }
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { keyboard?.hide() },
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = CircleShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        )
    }
}

/** Artists, then albums, each in a row that scrolls sideways, then songs. */
private fun LazyListScope.searchResults(
    state: SearchUiState.Results,
    onAlbumClick: (Album) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
) {
    val results = state.results
    if (results.artists.isNotEmpty()) {
        item(key = "artists-title", contentType = "section") {
            SectionTitle(text = stringResource(R.string.library_artists_title))
        }
        item(key = "artists", contentType = "carousel") {
            ResultsRow {
                items(items = results.artists, key = { it.id.value }) { artist ->
                    ArtistCard(
                        artist = artist,
                        onClick = { onArtistClick(artist) },
                        modifier = Modifier.width(ArtistWidth),
                    )
                }
            }
        }
    }
    if (results.albums.isNotEmpty()) {
        item(key = "albums-title", contentType = "section") {
            SectionTitle(text = stringResource(R.string.library_albums_title))
        }
        item(key = "albums", contentType = "carousel") {
            ResultsRow {
                items(items = results.albums, key = { it.id.value }) { album ->
                    val isCurrent = album.id == state.nowPlayingAlbumId
                    AlbumCard(
                        album = album,
                        caption = artistName(album.artist),
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && state.isPlaying,
                        onClick = { onAlbumClick(album) },
                        modifier = Modifier.width(AlbumWidth),
                    )
                }
            }
        }
    }
    if (results.songs.isNotEmpty()) {
        item(key = "songs-title", contentType = "section") {
            SectionTitle(text = stringResource(R.string.library_songs_title))
        }
        items(items = results.songs, key = { it.id.value }, contentType = { "song" }) { song ->
            val isCurrent = song.id == state.nowPlayingSongId
            SongRow(
                song = song,
                supportingText = artistName(song.artist),
                isCurrent = isCurrent,
                isPlaying = isCurrent && state.isPlaying,
                onClick = { onSongClick(song) },
                onMoreClick = { onSongMoreClick(song) },
                modifier = Modifier.padding(horizontal = PhonoTheme.spacing.gutter - RowInset),
            )
        }
    }
}

/** A row of results that scrolls sideways, with room for the current album's ring. */
@Composable
private fun ResultsRow(content: LazyListScope.() -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = PhonoTheme.spacing.gutter, vertical = AlbumRingReach),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large),
        content = content,
    )
}

/** Hides the keyboard as soon as the person scrolls the results. */
private class HideKeyboardOnScroll(private val keyboard: SoftwareKeyboardController?) : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (source == NestedScrollSource.UserInput && available.y != 0f) keyboard?.hide()
        return Offset.Zero
    }
}

private val BackButtonInset = 6.dp
private val IconSize = 22.dp

/** The size of the artist page's album carousel. */
private val AlbumWidth = 116.dp

/** An artist's Stack, as tall as the album discs beside it. */
private val ArtistWidth = 145.dp

@PreviewLightDark
@Composable
private fun SearchScreenPreview() {
    PhonoplayerTheme {
        SearchScreen(
            queryState = rememberTextFieldState("no"),
            uiState = SearchUiState.Results(
                query = "no",
                results = SearchResults(
                    songs = previewSongs.take(3),
                    albums = previewAlbums.take(3),
                    artists = previewArtists.take(2),
                ),
            ),
            onBackClick = {},
            onAlbumClick = {},
            onArtistClick = {},
            onSongClick = {},
            onSongMoreClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SearchScreenNoResultsPreview() {
    PhonoplayerTheme {
        SearchScreen(
            queryState = rememberTextFieldState("zzz"),
            uiState = SearchUiState.Results(query = "zzz", results = SearchResults.Empty),
            onBackClick = {},
            onAlbumClick = {},
            onArtistClick = {},
            onSongClick = {},
            onSongMoreClick = {},
        )
    }
}
