package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * A switch: brass with an On brass thumb when on, a Card raised track with a
 * quiet thumb and a hairline border when off.
 *
 * @param onCheckedChange `null` when the row around it handles the click
 *   (`Modifier.toggleable`), so the switch and its label act as one control.
 */
@Composable
public fun PhonoSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = PhonoTheme.colors.textTertiary,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            uncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
    )
}

@PreviewLightDark
@Composable
private fun PhonoSwitchPreview() {
    PhonoPreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PhonoSwitch(checked = true, onCheckedChange = {})
            PhonoSwitch(checked = false, onCheckedChange = {})
        }
    }
}
