package com.zc.phonoplayer.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.zc.phonoplayer.R
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.ui.PlaceholderScreen

/** Stands in for Home until it's built. */
@Composable
internal fun HomePlaceholder(
    modifier: Modifier = Modifier,
    headerActions: @Composable () -> Unit = {},
) {
    PlaceholderScreen(
        title = stringResource(R.string.home_title),
        body = stringResource(R.string.home_placeholder),
        modifier = modifier,
        headerActions = headerActions,
    )
}

@PreviewLightDark
@Composable
private fun HomePlaceholderPreview() {
    PhonoplayerTheme {
        HomePlaceholder()
    }
}
