package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface

/**
 * A fully rounded brass button, for a screen's primary action (Shuffle,
 * Resume, Allow access to music).
 *
 * @param icon an optional leading icon.
 */
@Composable
public fun PhonoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    size: PhonoButtonSize = PhonoButtonSize.Medium,
    enabled: Boolean = true,
) {
    PhonoButtonImpl(
        text = text,
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = modifier,
        icon = icon,
        size = size,
        enabled = enabled,
    )
}

/**
 * A fully rounded button on the Card color, for the action next to a
 * [PhonoButton] (Play next to Shuffle).
 *
 * @param icon an optional leading icon.
 */
@Composable
public fun PhonoTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    size: PhonoButtonSize = PhonoButtonSize.Medium,
    enabled: Boolean = true,
) {
    PhonoButtonImpl(
        text = text,
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
        icon = icon,
        size = size,
        enabled = enabled,
    )
}

@Composable
private fun PhonoButtonImpl(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    icon: Painter?,
    size: PhonoButtonSize,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val metrics = size.metrics()
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = metrics.height),
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        contentPadding = PaddingValues(
            start = if (icon != null) metrics.iconSidePadding else metrics.padding,
            end = metrics.padding,
        ),
    ) {
        if (icon != null) {
            Icon(painter = icon, contentDescription = null, modifier = Modifier.size(metrics.iconSize))
            Spacer(Modifier.width(metrics.iconGap))
        }
        Text(text = text, style = size.textStyle(), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private class ButtonMetrics(
    val height: Dp,
    val padding: Dp,
    val iconSidePadding: Dp,
    val iconGap: Dp,
    val iconSize: Dp = 20.dp,
)

private fun PhonoButtonSize.metrics(): ButtonMetrics = when (this) {
    PhonoButtonSize.Small -> ButtonMetrics(
        height = 36.dp,
        padding = 16.dp,
        iconSidePadding = 12.dp,
        iconGap = 6.dp,
        iconSize = 18.dp,
    )

    PhonoButtonSize.Medium -> ButtonMetrics(
        height = 44.dp,
        padding = 18.dp,
        iconSidePadding = 14.dp,
        iconGap = 8.dp,
    )

    PhonoButtonSize.Large -> ButtonMetrics(
        height = 56.dp,
        padding = 24.dp,
        iconSidePadding = 20.dp,
        iconGap = 10.dp,
    )
}

@Composable
private fun PhonoButtonSize.textStyle(): TextStyle = when (this) {
    PhonoButtonSize.Small, PhonoButtonSize.Medium -> MaterialTheme.typography.labelLarge
    PhonoButtonSize.Large -> MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, lineHeight = 22.sp)
}

@PreviewLightDark
@Composable
private fun PhonoButtonPreview() {
    PhonoPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PhonoButton(
                text = "Shuffle",
                onClick = {},
                icon = painterResource(PhonoIcons.Shuffle),
                size = PhonoButtonSize.Small,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhonoButton(text = "Shuffle", onClick = {}, icon = painterResource(PhonoIcons.Shuffle))
                PhonoTonalButton(text = "Play", onClick = {}, icon = painterResource(PhonoIcons.Play))
            }
            PhonoButton(
                text = "Allow access to music",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                icon = painterResource(PhonoIcons.Songs),
                size = PhonoButtonSize.Large,
            )
        }
    }
}
