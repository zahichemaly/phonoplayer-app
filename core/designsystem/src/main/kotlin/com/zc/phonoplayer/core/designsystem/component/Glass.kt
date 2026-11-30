package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.theme.PhonoColors
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * Frosted glass for floating bars: the translucent Glass color, a 1 dp
 * border and a soft shadow.
 *
 * The design calls for a 22 dp backdrop blur as well. Real blur of what's
 * behind a view needs Android 12 (`RenderEffect`) and a library such as Haze;
 * the current Haze (2.x) needs Kotlin 2.4 and Compose 1.12, ahead of this
 * project, so every API level gets the translucent color the spec names as the
 * fallback. All glass goes through this modifier, so adding blur later is a
 * change here plus marking the content behind as the blur source.
 */
internal fun Modifier.glass(shape: Shape, colors: PhonoColors): Modifier =
    dropShadow(
        shape = shape,
        shadow = Shadow(radius = 40.dp, color = colors.glassShadow, offset = DpOffset(0.dp, 16.dp)),
    )
        .background(colors.glass, shape)
        .border(1.dp, colors.glassBorder, shape)

/**
 * A frosted glass surface for floating elements over content: the Up next
 * pill on Now Playing, the Queue's now-playing card and controls, a dragged row.
 *
 * @param frosted draw the glass; `false` leaves a plain box, so an element can
 *   turn to glass (a row while it's dragged) without recreating its content.
 */
@Composable
public fun PhonoGlass(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    frosted: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.then(if (frosted) Modifier.glass(shape, PhonoTheme.colors) else Modifier),
        content = content,
    )
}
