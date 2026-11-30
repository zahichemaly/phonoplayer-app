package com.zc.phonoplayer.feature.player.nowplaying

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoGlass
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.feature.player.R

// The pill at the bottom of Now Playing that opens Queue.
/** A glass pill: "Up next" and the next song's title. Opens Queue. */
@Composable
internal fun UpNextPill(
    next: Song?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.player_open_queue)
    PhonoGlass(
        modifier = modifier
            .fillMaxWidth()
            .height(PillHeight),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = description, onClick = onClick)
                .padding(horizontal = PhonoTheme.spacing.large),
            horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(PhonoIcons.Queue),
                contentDescription = null,
                modifier = Modifier.size(PillIconSize),
            )
            Text(
                text = stringResource(R.string.player_up_next),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = next?.title ?: stringResource(R.string.player_end_of_queue),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

private val PillHeight = 48.dp
private val PillIconSize = 20.dp
