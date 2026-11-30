package com.zc.phonoplayer.feature.player.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.playback.RepeatMode
import com.zc.phonoplayer.feature.player.R

/** Shuffle: brass, with a dot under it, while on. */
@Composable
internal fun ShuffleButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.player_shuffle)
    ModeButton(
        active = enabled,
        icon = PhonoIcons.Shuffle,
        modifier = modifier
            .clip(CircleShape)
            .toggleable(value = enabled, role = Role.Switch, onValueChange = { onClick() })
            .semantics { contentDescription = description },
    )
}

/** Repeat: off, all or one; brass with a dot under it unless off. */
@Composable
internal fun RepeatButton(
    mode: RepeatMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(
        when (mode) {
            RepeatMode.Off -> R.string.player_repeat_off
            RepeatMode.All -> R.string.player_repeat_all
            RepeatMode.One -> R.string.player_repeat_one
        },
    )
    ModeButton(
        active = mode != RepeatMode.Off,
        icon = if (mode == RepeatMode.One) PhonoIcons.RepeatOne else PhonoIcons.Repeat,
        modifier = modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
    )
}

@Composable
private fun ModeButton(
    active: Boolean,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
) {
    val color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Box(modifier = modifier.size(ModeButtonSize), contentAlignment = Alignment.Center) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(ModeIconSize),
        )
        if (active) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = DotInset)
                    .size(DotSize)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
    }
}

/** Previous or next track. */
@Composable
internal fun SkipButton(
    forward: Boolean,
    onClick: () -> Unit,
    size: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier.size(size)) {
        Icon(
            painter = painterResource(if (forward) PhonoIcons.Next else PhonoIcons.Previous),
            contentDescription = stringResource(if (forward) R.string.player_next else R.string.player_previous),
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Play or pause: a brass circle.
 *
 * @param glow the soft brass glow under the big Now Playing button.
 */
@Composable
internal fun PlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    size: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    glow: Boolean = false,
) {
    val brass = MaterialTheme.colorScheme.primary
    val description = stringResource(if (isPlaying) R.string.player_pause else R.string.player_play)
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (glow) {
                    Modifier.dropShadow(
                        shape = CircleShape,
                        shadow = Shadow(
                            radius = GlowRadius,
                            color = brass.copy(alpha = GLOW_ALPHA),
                            offset = GlowOffset,
                        ),
                    )
                } else {
                    Modifier
                },
            )
            .clip(CircleShape)
            .background(brass)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(if (isPlaying) PhonoIcons.Pause else PhonoIcons.Play),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(iconSize),
        )
    }
}

private val ModeButtonSize = 48.dp
private val ModeIconSize = 22.dp
private val DotSize = 4.dp
private val DotInset = 4.dp
private val GlowRadius = 30.dp
private val GlowOffset = DpOffset(0.dp, 14.dp)
private const val GLOW_ALPHA = 0.28f
