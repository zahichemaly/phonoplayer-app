package com.zc.phonoplayer.feature.player.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * The top bar of Now Playing and Queue: a collapse chevron on the left and
 * [title] centered. The right side is empty until the screens have menus.
 */
@Composable
internal fun PlayerTopBar(
    closeDescription: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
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
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = title,
        )
        // Balances the chevron so the title stays centered.
        Spacer(Modifier.size(BalanceWidth))
    }
}

private val BarHeight = 56.dp
private val ChevronSize = 26.dp
private val BalanceWidth = 48.dp
