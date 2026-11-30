package com.zc.phonoplayer.feature.library.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip

/**
 * A clickable row or grid item with a rounded ripple. Only the ripple is
 * clipped to the rounded shape, not the content, so a disc's soft shadow
 * isn't cut off at the item's edges.
 */
@Composable
internal fun LibraryItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(modifier = modifier.clickable(interactionSource = interactionSource, indication = null, onClick = onClick)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(MaterialTheme.shapes.large)
                .indication(interactionSource, ripple()),
        )
        content()
    }
}
