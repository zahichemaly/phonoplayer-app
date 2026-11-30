package com.zc.phonoplayer.feature.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoAmbientArtwork
import com.zc.phonoplayer.core.designsystem.component.PhonoButton
import com.zc.phonoplayer.core.designsystem.component.PhonoButtonSize
import com.zc.phonoplayer.core.designsystem.component.PhonoFloatingBarsDefaults
import com.zc.phonoplayer.core.designsystem.component.PhonoTonalButton
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.feature.library.R

/**
 * An album or artist page: the cover's light thrown behind the top of the
 * page, a Back button pinned at the top left, and [content], usually a lazy
 * list. The list scrolls under the Back button and, at the bottom, under the
 * floating bars; [content] gets the padding that clears them. Its items pad
 * themselves horizontally, so a carousel can reach the screen edges.
 */
@Composable
internal fun DetailScaffold(
    artworkUri: String?,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (contentPadding: PaddingValues) -> Unit,
) {
    val topInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(
        modifier = modifier
            .fillMaxSize()
            // Marks the page's edge while it slides over the screen behind
            // (SlidingPage); at rest the shadow falls outside the screen.
            .dropShadow(RectangleShape, Shadow(radius = PageShadowRadius, color = PhonoTheme.colors.glassShadow))
            .background(MaterialTheme.colorScheme.background),
    ) {
        PhonoAmbientArtwork(
            artworkUri = artworkUri,
            modifier = Modifier
                .fillMaxWidth()
                .height(AmbientHeight),
        )
        Box(modifier = Modifier.windowInsetsPadding(topInsets)) {
            content(
                PaddingValues(
                    top = BackButtonRoom,
                    bottom = navigationBar + PhonoFloatingBarsDefaults.ContentBottomPadding,
                ),
            )
        }
        BackButton(
            onClick = onBackClick,
            modifier = Modifier
                .windowInsetsPadding(topInsets)
                .padding(start = BackButtonStart, top = PhonoTheme.spacing.extraSmall),
        )
    }
}

/** Back, on the Card color so it reads over the list scrolling under it. */
@Composable
private fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(BackButtonSize),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(
            painter = painterResource(PhonoIcons.Back),
            contentDescription = stringResource(R.string.library_back),
            modifier = Modifier.size(BackIconSize),
        )
    }
}

/** Play (brass) and Shuffle (Card) side by side, sharing the width. */
@Composable
internal fun PlayShuffleButtons(
    onPlayClick: () -> Unit,
    onShuffleClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PhonoButton(
            text = stringResource(R.string.library_play),
            onClick = onPlayClick,
            modifier = Modifier.weight(1f),
            icon = painterResource(PhonoIcons.Play),
            size = PhonoButtonSize.Large,
        )
        PhonoTonalButton(
            text = stringResource(R.string.library_shuffle),
            onClick = onShuffleClick,
            modifier = Modifier.weight(1f),
            icon = painterResource(PhonoIcons.Shuffle),
            size = PhonoButtonSize.Large,
        )
        trailing()
    }
}

/** A section's title on a detail page, "Albums", "Songs", in the screen gutter with room above. */
@Composable
internal fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    val spacing = PhonoTheme.spacing
    Text(
        text = text,
        modifier = modifier
            .padding(start = spacing.gutter, end = spacing.gutter, top = spacing.extraLarge, bottom = spacing.small)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private val PageShadowRadius = 24.dp

/** How far down the cover's light reaches. */
private val AmbientHeight = 520.dp
private val BackButtonSize = 44.dp
private val BackIconSize = 22.dp
private val BackButtonStart = 10.dp

/** Room above a detail page's content for the Back button. */
private val BackButtonRoom = 56.dp
