package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface

/**
 * A choice of one among a few short [options] (Theme: System, Light, Dark): a
 * Card raised pill with the selected option in brass. Screen readers read it
 * as a group of radio buttons.
 */
@Composable
public fun PhonoSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = TrackHeight)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
            .padding(TrackPadding)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(SegmentGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, option ->
            Segment(label = option, selected = index == selectedIndex, onClick = { onSelect(index) })
        }
    }
}

@Composable
private fun Segment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(if (selected) colors.primary else Color.Transparent, label = "segment")
    val content by animateColorAsState(if (selected) colors.onPrimary else colors.onSurfaceVariant, label = "label")
    Box(
        modifier = modifier
            .heightIn(min = SegmentHeight)
            .clip(CircleShape)
            .background(background)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = SegmentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = content,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
        )
    }
}

private val TrackHeight = 40.dp
private val TrackPadding = 4.dp
private val SegmentGap = 2.dp
private val SegmentHeight = 32.dp
private val SegmentPadding = 12.dp

@PreviewLightDark
@Composable
private fun PhonoSegmentedControlPreview() {
    PhonoPreviewSurface {
        PhonoSegmentedControl(options = listOf("System", "Light", "Dark"), selectedIndex = 0, onSelect = {})
    }
}
