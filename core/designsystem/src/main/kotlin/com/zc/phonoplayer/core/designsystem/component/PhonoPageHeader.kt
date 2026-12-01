package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.R
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * The top of a page with no floating bars (Settings, the Sound lab): Back,
 * and the page's [title] beside it. It stays put while the page scrolls
 * under it, and keeps clear of the status bar ([windowInsets]).
 */
@Composable
public fun PhonoPageHeader(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(windowInsets)
            .padding(
                start = PhonoTheme.spacing.gutter - BackButtonInset,
                end = PhonoTheme.spacing.gutter,
                top = PhonoTheme.spacing.small,
                bottom = PhonoTheme.spacing.small,
            ),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PhonoIconButton(
            icon = painterResource(PhonoIcons.Back),
            contentDescription = stringResource(R.string.phono_back),
            onClick = onBackClick,
        )
        Text(
            text = title,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Pulls the bare Back button towards the edge, so its arrow sits near the screen gutter. */
private val BackButtonInset = 6.dp

@PreviewLightDark
@Composable
private fun PhonoPageHeaderPreview() {
    PhonoPreviewSurface {
        PhonoPageHeader(title = "Settings", onBackClick = {}, windowInsets = WindowInsets(0))
    }
}
