package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * The handle a row is dragged by to reorder it (Queue, the tab order): a
 * 48 dp target, brass while [isDragging]. Pass the reorder library's
 * `draggableHandle` in [modifier].
 */
@Composable
public fun PhonoDragHandle(
    contentDescription: String,
    isDragging: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(HandleSize)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(PhonoIcons.DragHandle),
            contentDescription = null,
            tint = if (isDragging) MaterialTheme.colorScheme.primary else PhonoTheme.colors.textTertiary,
            modifier = Modifier.size(HandleIconSize),
        )
    }
}

/**
 * Tilts and nudges a row while [isDragging], as if lifted off the list. Pair
 * it with a [PhonoGlass] that's frosted while dragging.
 */
public fun Modifier.liftedWhileDragging(isDragging: Boolean): Modifier = graphicsLayer {
    if (isDragging) {
        rotationZ = DRAG_TILT_DEGREES
        translationX = DragOffsetX.toPx()
        translationY = DragOffsetY.toPx()
    }
}

private val HandleSize = 48.dp
private val HandleIconSize = 20.dp
private val DragOffsetX = 6.dp
private val DragOffsetY = (-2).dp
private const val DRAG_TILT_DEGREES = -1.2f

@PreviewLightDark
@Composable
private fun PhonoDragHandlePreview() {
    PhonoPreviewSurface {
        PhonoDragHandle(contentDescription = "Reorder", isDragging = false)
    }
}
