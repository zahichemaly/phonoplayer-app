package com.zc.phonoplayer.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.zc.phonoplayer.R
import com.zc.phonoplayer.core.designsystem.component.PhonoTonalButton
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.ui.PlaceholderScreen

/** Stands in for Home, and leads to the Sound lab until Settings exists. */
@Composable
internal fun HomePlaceholder(
    onOpenSoundLabClick: () -> Unit,
    modifier: Modifier = Modifier,
    headerActions: @Composable () -> Unit = {},
) {
    PlaceholderScreen(
        title = stringResource(R.string.home_title),
        body = stringResource(R.string.home_placeholder),
        modifier = modifier,
        headerActions = headerActions,
    ) {
        PhonoTonalButton(
            text = stringResource(R.string.home_open_sound_lab),
            onClick = onOpenSoundLabClick,
            icon = painterResource(PhonoIcons.Settings),
        )
    }
}

@PreviewLightDark
@Composable
private fun HomePlaceholderPreview() {
    PhonoplayerTheme {
        HomePlaceholder(onOpenSoundLabClick = {})
    }
}
