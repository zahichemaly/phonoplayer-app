package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * A checkbox: brass with an On brass tick when checked, a quiet outline when
 * not. Disabled, it keeps its look at half strength, so a box that can't be
 * changed still shows its state.
 *
 * @param onCheckedChange `null` when the row around it handles the click
 *   (`Modifier.toggleable`), so the checkbox and its label act as one control.
 */
@Composable
public fun PhonoCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val brass = MaterialTheme.colorScheme.primary
    val outline = PhonoTheme.colors.textTertiary
    Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = CheckboxDefaults.colors(
            checkedColor = brass,
            uncheckedColor = outline,
            checkmarkColor = MaterialTheme.colorScheme.onPrimary,
            disabledCheckedColor = brass.copy(alpha = DISABLED_ALPHA),
            disabledUncheckedColor = outline.copy(alpha = DISABLED_ALPHA),
        ),
    )
}

private const val DISABLED_ALPHA = 0.5f

@PreviewLightDark
@Composable
private fun PhonoCheckboxPreview() {
    PhonoPreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PhonoCheckbox(checked = true, onCheckedChange = {})
            PhonoCheckbox(checked = false, onCheckedChange = {})
            PhonoCheckbox(checked = true, onCheckedChange = {}, enabled = false)
        }
    }
}
