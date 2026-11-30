package com.zc.phonoplayer.playlists

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.zc.phonoplayer.R
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.ui.PlaceholderScreen

/** Stands in for Playlists. */
@Composable
internal fun PlaylistsPlaceholder(
    modifier: Modifier = Modifier,
    headerActions: @Composable () -> Unit = {},
) {
    PlaceholderScreen(
        title = stringResource(R.string.playlists_title),
        body = stringResource(R.string.playlists_placeholder),
        modifier = modifier,
        headerActions = headerActions,
    )
}

@PreviewLightDark
@Composable
private fun PlaylistsPlaceholderPreview() {
    PhonoplayerTheme {
        PlaylistsPlaceholder()
    }
}
