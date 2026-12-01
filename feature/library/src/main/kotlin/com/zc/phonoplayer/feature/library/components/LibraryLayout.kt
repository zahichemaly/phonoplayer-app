package com.zc.phonoplayer.feature.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoFloatingBarsDefaults
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * A library tab: the background, and padding that keeps content below the
 * status bar while it scrolls under the floating bars at the bottom.
 */
@Composable
internal fun LibraryScaffold(
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        content = content,
    )
}

/**
 * Content padding for a tab's list or grid: the screen gutter (less
 * [rowInset], for rows whose highlight reaches into the gutter, plus
 * [endRoom] for the A–Z index), a little air under the status bar, and room
 * at the bottom to scroll clear of the floating bars.
 */
@Composable
internal fun libraryContentPadding(rowInset: Dp = 0.dp, endRoom: Dp = 0.dp): PaddingValues {
    val spacing = PhonoTheme.spacing
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return PaddingValues(
        start = spacing.gutter - rowInset,
        end = spacing.gutter - rowInset + endRoom,
        top = spacing.medium,
        bottom = navigationBar + PhonoFloatingBarsDefaults.ContentBottomPadding,
    )
}

/**
 * A tab's title, with its count below once the library has loaded, and
 * [actions] at the top right (Search and More).
 */
@Composable
internal fun LibraryHeader(
    title: String,
    count: String?,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.displayLarge)
            if (count != null) {
                Text(
                    text = count,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        actions()
    }
}

/**
 * The buttons and chips under a tab's header. Put a `Spacer(Modifier.weight(1f))`
 * before the trailing items (the sort chip): on a narrow screen they wrap to
 * their own line, still at the end.
 */
@Composable
internal fun LibraryActions(
    modifier: Modifier = Modifier,
    content: @Composable FlowRowScope.() -> Unit,
) {
    FlowRow(
        // Small: the 36 dp buttons sit in 48 dp touch targets, which add 6 dp of air above them.
        modifier = modifier
            .fillMaxWidth()
            .padding(top = PhonoTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small),
        itemVerticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** An empty or error state in place of a tab's content. */
@Composable
internal fun LibraryMessage(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = PhonoTheme.spacing.huge, horizontal = PhonoTheme.spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
