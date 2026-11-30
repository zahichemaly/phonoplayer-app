package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.R
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * A round icon button on the Card color: 44 dp, with a 48 dp touch target.
 * The buttons in headers and over pages (Search, More, Back).
 */
@Composable
public fun PhonoIconButton(
    icon: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(ButtonSize),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(painter = icon, contentDescription = contentDescription, modifier = Modifier.size(IconSize))
    }
}

/**
 * The buttons at the top right of every tab: Search, and More (⋮), whose
 * menu holds Settings. They're bare icons, with a round ripple when pressed.
 */
@Composable
public fun PhonoHeaderActions(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderIconButton(
            icon = painterResource(PhonoIcons.Search),
            contentDescription = stringResource(R.string.phono_search),
            onClick = onSearchClick,
        )
        Box {
            HeaderIconButton(
                icon = painterResource(PhonoIcons.More),
                contentDescription = stringResource(R.string.phono_more_options),
                onClick = { menuOpen = true },
            )
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.phono_settings)) },
                    onClick = {
                        menuOpen = false
                        onSettingsClick()
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(PhonoIcons.Settings),
                            contentDescription = null,
                            modifier = Modifier.size(MenuIconSize),
                        )
                    },
                )
            }
        }
    }
}

/** An icon with no background, the size of [PhonoIconButton]. */
@Composable
private fun HeaderIconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(ButtonSize),
        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) {
        Icon(painter = icon, contentDescription = contentDescription, modifier = Modifier.size(IconSize))
    }
}

private val ButtonSize = 44.dp
private val IconSize = 22.dp
private val MenuIconSize = 20.dp

@PreviewLightDark
@Composable
private fun PhonoHeaderActionsPreview() {
    PhonoPreviewSurface {
        PhonoHeaderActions(onSearchClick = {}, onSettingsClick = {})
    }
}
