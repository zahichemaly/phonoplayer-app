package com.zc.phonoplayer.feature.library.artists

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
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.feature.library.R
import com.zc.phonoplayer.feature.library.components.ArtistCard
import com.zc.phonoplayer.feature.library.components.ArtistSortChip
import com.zc.phonoplayer.feature.library.components.LibraryActions
import com.zc.phonoplayer.feature.library.components.LibraryHeader
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.LibraryScaffold
import com.zc.phonoplayer.feature.library.components.artistCount
import com.zc.phonoplayer.feature.library.components.libraryContentPadding
import com.zc.phonoplayer.feature.library.preview.previewArtists

@Composable
internal fun ArtistsRoute(
    headerActions: @Composable () -> Unit,
    onArtistClick: (ArtistId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ArtistsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ArtistsScreen(
        uiState = uiState,
        onSortOrderChange = viewModel::onSortOrderChange,
        onArtistClick = { artist -> onArtistClick(artist.id) },
        modifier = modifier,
        headerActions = headerActions,
    )
}

@Composable
internal fun ArtistsScreen(
    uiState: ArtistsUiState,
    onSortOrderChange: (ArtistSortOrder) -> Unit,
    onArtistClick: (Artist) -> Unit,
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
                Column(modifier = Modifier.padding(bottom = PhonoTheme.spacing.small)) {
                    LibraryHeader(
                        title = stringResource(R.string.library_artists_title),
                        count = (uiState as? ArtistsUiState.Success)?.let { artistCount(it.artists.size) },
                        actions = headerActions,
                    )
                    if (uiState is ArtistsUiState.Success && uiState.artists.isNotEmpty()) {
                        LibraryActions {
                            Spacer(Modifier.weight(1f))
                            ArtistSortChip(sortOrder = uiState.sortOrder, onSortOrderChange = onSortOrderChange)
                        }
                    }
                }
            }
            when (uiState) {
                ArtistsUiState.Loading -> Unit
                ArtistsUiState.Error -> fullWidthItem(key = "error", contentType = "message") {
                    LibraryMessage(
                        title = stringResource(R.string.library_error_title),
                        body = stringResource(R.string.library_error_body),
                    )
                }

                is ArtistsUiState.Success -> {
                    if (uiState.artists.isEmpty()) {
                        fullWidthItem(key = "empty", contentType = "message") {
                            LibraryMessage(
                                title = stringResource(R.string.library_empty_artists_title),
                                body = stringResource(R.string.library_empty_artists_body),
                            )
                        }
                    } else {
                        items(items = uiState.artists, key = { it.id.value }, contentType = { "artist" }) { artist ->
                            ArtistCard(
                                artist = artist,
                                onClick = { onArtistClick(artist) },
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
private fun ArtistsScreenPreview() {
    PhonoplayerTheme {
        ArtistsScreen(
            uiState = ArtistsUiState.Success(previewArtists, ArtistSortOrder.Name),
            onSortOrderChange = {},
            onArtistClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun ArtistsScreenEmptyPreview() {
    PhonoplayerTheme {
        ArtistsScreen(
            uiState = ArtistsUiState.Success(emptyList(), ArtistSortOrder.Name),
            onSortOrderChange = {},
            onArtistClick = {},
        )
    }
}
