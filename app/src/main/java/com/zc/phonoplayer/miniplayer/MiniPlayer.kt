package com.zc.phonoplayer.miniplayer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.zc.phonoplayer.R
import com.zc.phonoplayer.core.designsystem.component.PhonoMiniPlayer
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme

/**
 * The mini player for the song in [state].
 *
 * @param progress progress through the song, from 0 to 1. It's read only
 *   while drawing the ring, so position updates don't recompose anything.
 */
@Composable
internal fun MiniPlayer(
    state: MiniPlayerUiState.Showing,
    progress: () -> Float,
    onClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PhonoMiniPlayer(
        title = state.title,
        artist = state.artist ?: stringResource(R.string.mini_player_unknown_artist),
        art = rememberArtworkPainter(state.artworkUri),
        isPlaying = state.isPlaying,
        progress = progress,
        onClick = onClick,
        onPreviousClick = onPreviousClick,
        onPlayPauseClick = onPlayPauseClick,
        onNextClick = onNextClick,
        modifier = modifier,
    )
}

@PreviewLightDark
@Composable
private fun MiniPlayerPreview() {
    PhonoplayerTheme {
        MiniPlayer(
            state = MiniPlayerUiState.Showing(
                title = "Midnight Arcade",
                artist = null,
                artworkUri = "content://media/external/audio/albumart/13",
                isPlaying = true,
            ),
            progress = { 0.4f },
            onClick = {},
            onPreviousClick = {},
            onPlayPauseClick = {},
            onNextClick = {},
        )
    }
}
