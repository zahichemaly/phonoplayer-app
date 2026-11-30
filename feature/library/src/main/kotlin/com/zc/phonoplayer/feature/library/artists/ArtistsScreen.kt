package com.zc.phonoplayer.feature.library.artists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscStyle
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.feature.library.R
import com.zc.phonoplayer.feature.library.components.ArtistSortChip
import com.zc.phonoplayer.feature.library.components.LibraryActions
import com.zc.phonoplayer.feature.library.components.LibraryHeader
import com.zc.phonoplayer.feature.library.components.LibraryItem
import com.zc.phonoplayer.feature.library.components.LibraryMessage
import com.zc.phonoplayer.feature.library.components.LibraryScaffold
import com.zc.phonoplayer.feature.library.components.albumCount
import com.zc.phonoplayer.feature.library.components.artistCount
import com.zc.phonoplayer.feature.library.components.artistName
import com.zc.phonoplayer.feature.library.components.details
import com.zc.phonoplayer.feature.library.components.libraryContentPadding
import com.zc.phonoplayer.feature.library.components.songCount
import com.zc.phonoplayer.feature.library.preview.previewArtists

@Composable
internal fun ArtistsRoute(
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
    )
}

@Composable
internal fun ArtistsScreen(
    uiState: ArtistsUiState,
    onSortOrderChange: (ArtistSortOrder) -> Unit,
    onArtistClick: (Artist) -> Unit,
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
                Column(modifier = Modifier.padding(bottom = PhonoTheme.spacing.small)) {
                    LibraryHeader(
                        title = stringResource(R.string.library_artists_title),
                        count = (uiState as? ArtistsUiState.Success)?.let { artistCount(it.artists.size) },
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
                            ArtistItem(artist = artist, onClick = { onArtistClick(artist) })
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
 * An artist's newest cover, as a Stack when they have more than one album, with
 * the name and "N albums · N songs" centered below.
 */
@Composable
private fun ArtistItem(
    artist: Artist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryItem(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        ArtistItemContent(artist)
    }
}

@Composable
private fun ArtistItemContent(artist: Artist) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(CaptionGap),
    ) {
        // A Stack's 5:4 box; a single picture disc is as tall as the Stack's front disc.
        Box(
            modifier = Modifier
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = artistName(artist.name),
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = details(albumCount(artist.albumCount), songCount(artist.songCount)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A Stack with a 128 dp front disc. */
private val ArtworkWidth = 160.dp

/** Two columns on phones, more on wider screens. */
private val MinCellWidth = 140.dp
private val CaptionGap = 10.dp
private const val STACK_ASPECT_RATIO = 1.25f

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
