package com.zc.phonoplayer.feature.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoSwitch
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/** A group of settings: its name in small capitals over a rounded card. Put rows in [content]. */
@Composable
internal fun SettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            modifier = Modifier
                .padding(start = HeaderInset, end = HeaderInset, top = HeaderTop, bottom = HeaderBottom)
                .semantics { heading() },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .background(PhonoTheme.colors.group)
                .padding(vertical = GroupPadding),
            content = content,
        )
    }
}

/** A setting that's on or off. The whole row toggles it, label and switch as one control. */
@Composable
internal fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = DescribedRowHeight)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = RowPadding, vertical = PhonoTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowText(title = title, description = description, modifier = Modifier.weight(1f))
        PhonoSwitch(checked = checked, onCheckedChange = null)
    }
}

/** A setting that opens something (a dialog, a page), with a chevron at the end. */
@Composable
internal fun SettingsLinkRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (description != null) DescribedRowHeight else RowHeight)
            .clickable(onClick = onClick)
            .padding(horizontal = RowPadding, vertical = PhonoTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowText(title = title, description = description, modifier = Modifier.weight(1f))
        Icon(
            painter = painterResource(PhonoIcons.ChevronEnd),
            contentDescription = null,
            tint = PhonoTheme.colors.textTertiary,
            modifier = Modifier.size(ChevronSize),
        )
    }
}

/** A row with its own control at the end ([control]), such as the theme's segmented control. */
@Composable
internal fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    control: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = RowHeight)
            .padding(horizontal = RowPadding, vertical = PhonoTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, modifier = Modifier.weight(1f), style = rowTitleStyle())
        control()
    }
}

/** The hairline between rows in a group. */
@Composable
internal fun SettingsDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = RowPadding),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
private fun RowText(
    title: String,
    description: String?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(DescriptionGap)) {
        Text(text = title, style = rowTitleStyle())
        if (description != null) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 15 sp Medium, between body text and a list title. */
@Composable
private fun rowTitleStyle(): TextStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)

private val HeaderInset = 4.dp
private val HeaderTop = 24.dp
private val HeaderBottom = 10.dp
private val GroupPadding = 6.dp
private val RowPadding = 16.dp
private val RowHeight = 64.dp
private val DescribedRowHeight = 68.dp
private val DescriptionGap = 2.dp
private val ChevronSize = 18.dp
