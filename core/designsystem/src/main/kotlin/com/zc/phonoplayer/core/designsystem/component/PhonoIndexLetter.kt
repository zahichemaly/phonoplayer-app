package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.runtime.Immutable

/**
 * A letter in a [PhonoAlphabetIndex].
 *
 * @property enabled whether anything in the list starts with it. Letters with
 *   nothing are dimmed and skipped.
 */
@Immutable
public data class PhonoIndexLetter(
    val label: String,
    val enabled: Boolean,
)
