package com.zc.phonoplayer.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Corner radii from the spec ("Spacing and shape").
 *
 * - `extraLarge` (28 dp): cards, settings groups. Material's `Card` defaults to
 *   `medium`, so pass `shape = MaterialTheme.shapes.extraLarge` for cards.
 * - `large` (20 dp): the current song's row highlight.
 * - `medium` (18 dp): Queue row highlights, the album sleeve.
 * - Buttons, chips and floating bars are fully round: use `CircleShape`.
 * - Artwork is always a circle: use `PhonoDisc`.
 */
internal val PhonoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
