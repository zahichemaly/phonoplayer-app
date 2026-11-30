package com.zc.phonoplayer.feature.player.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * The top bar of Now Playing and Queue: a collapse chevron on the left and
 * [title] centered. The right side is empty until the screens have menus.
 *
 * @param onTitleClick makes the title a button, such as "Playing from album"
 *   opening the album; [titleClickLabel] says what it does ("Open album").
 */
@Composable
internal fun PlayerTopBar(
    closeDescription: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onTitleClick: (() -> Unit)? = null,
    titleClickLabel: String? = null,
    title: @Composable ColumnScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BarHeight)
            .padding(horizontal = PhonoTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) {
            Icon(
                painter = painterResource(PhonoIcons.ChevronDown),
                contentDescription = closeDescription,
                modifier = Modifier.size(ChevronSize),
            )
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            val clickable = if (onTitleClick != null) {
                Modifier
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClickLabel = titleClickLabel, role = Role.Button, onClick = onTitleClick)
            } else {
                Modifier
            }
            Column(
                modifier = clickable.padding(
                    horizontal = PhonoTheme.spacing.medium,
                    vertical = PhonoTheme.spacing.extraSmall,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                content = title,
            )
        }
        // Balances the chevron so the title stays centered.
        Spacer(Modifier.size(BalanceWidth))
    }
}

private val BarHeight = 56.dp
private val ChevronSize = 26.dp
private val BalanceWidth = 48.dp
