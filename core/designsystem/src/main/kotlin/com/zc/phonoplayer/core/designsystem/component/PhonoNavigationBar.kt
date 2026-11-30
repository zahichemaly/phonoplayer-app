package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * The floating navigation bar: a 64 dp glass pill. Put five
 * [PhonoNavigationBarItem]s in it (Home, Songs, Albums, Artists, Playlists)
 * and place it with [PhonoFloatingBars], which keeps it 16 dp from the edges
 * and above the system navigation bar.
 */
@Composable
public fun PhonoNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(PhonoFloatingBarsDefaults.BarHeight)
            .glass(CircleShape, PhonoTheme.colors)
            .selectableGroup()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * A destination in [PhonoNavigationBar]. Selected, it's a brass-soft capsule
 * with its icon and [label] in brass; otherwise it's the icon alone in Text
 * secondary, with [label] as its content description.
 */
@Composable
public fun RowScope.PhonoNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: Painter,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (selected) colorScheme.secondaryContainer else Color.Transparent,
        label = "navItemContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colorScheme.onSecondaryContainer else colorScheme.onSurfaceVariant,
        label = "navItemContent",
    )
    Row(
        modifier = modifier
            .height(ItemHeight)
            .clip(CircleShape)
            .background(containerColor)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .animateContentSize()
            .then(
                if (selected) {
                    Modifier.padding(start = 12.dp, end = 16.dp)
                } else {
                    Modifier.width(UnselectedItemWidth)
                },
            ),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icon,
            contentDescription = if (selected) null else label,
            tint = contentColor,
            modifier = Modifier.size(IconSize),
        )
        if (selected) {
            val style = MaterialTheme.typography.labelLarge
            Text(
                text = label,
                color = contentColor,
                style = style,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // A long label ("Playlists") on a narrow phone or with large text
                // gets smaller before it's cut short.
                autoSize = TextAutoSize.StepBased(
                    minFontSize = MinLabelSize,
                    maxFontSize = style.fontSize,
                    stepSize = LabelSizeStep,
                ),
            )
        }
    }
}

private val ItemHeight = 48.dp
private val UnselectedItemWidth = 52.dp
private val IconSize = 22.dp

/** The smallest the selected label gets, the size of the app's smallest labels. */
private val MinLabelSize = 11.sp
private val LabelSizeStep = 0.5.sp

@PreviewLightDark
@Composable
private fun PhonoNavigationBarPreview() {
    PhonoPreviewSurface {
        var selected by remember { mutableIntStateOf(0) }
        PhonoNavigationBar {
            PreviewDestinations.forEachIndexed { index, (icon, label) ->
                PhonoNavigationBarItem(
                    selected = selected == index,
                    onClick = { selected = index },
                    icon = painterResource(icon),
                    label = label,
                )
            }
        }
    }
}

/** "Playlists" selected in the bar of a 360 dp-wide phone: the label shrinks to fit. */
@PreviewLightDark
@Composable
private fun PhonoNavigationBarLongLabelPreview() {
    PhonoPreviewSurface {
        PhonoNavigationBar(modifier = Modifier.width(328.dp)) {
            PreviewDestinations.forEachIndexed { index, (icon, label) ->
                PhonoNavigationBarItem(
                    selected = index == PreviewDestinations.lastIndex,
                    onClick = {},
                    icon = painterResource(icon),
                    label = label,
                )
            }
        }
    }
}

internal val PreviewDestinations = listOf(
    PhonoIcons.Home to "Home",
    PhonoIcons.Songs to "Songs",
    PhonoIcons.Albums to "Albums",
    PhonoIcons.Artists to "Artists",
    PhonoIcons.Playlists to "Playlists",
)
