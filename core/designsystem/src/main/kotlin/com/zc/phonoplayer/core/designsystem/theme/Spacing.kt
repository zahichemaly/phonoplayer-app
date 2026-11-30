package com.zc.phonoplayer.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing on the 4 / 8 dp grid. Read it through [PhonoTheme.spacing]; feature
 * code doesn't use ad-hoc dp values for spacing.
 *
 * @property gutter the horizontal screen margin on phones.
 */
@Immutable
public data class PhonoSpacing(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val extraLarge: Dp = 24.dp,
    val huge: Dp = 32.dp,
    val gutter: Dp = 16.dp,
)

internal val LocalPhonoSpacing = staticCompositionLocalOf { PhonoSpacing() }
