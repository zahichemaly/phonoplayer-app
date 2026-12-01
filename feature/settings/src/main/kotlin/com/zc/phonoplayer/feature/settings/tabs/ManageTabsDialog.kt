package com.zc.phonoplayer.feature.settings.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoCheckbox
import com.zc.phonoplayer.core.designsystem.component.PhonoDragHandle
import com.zc.phonoplayer.core.designsystem.component.PhonoGlass
import com.zc.phonoplayer.core.designsystem.component.liftedWhileDragging
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.feature.settings.R
import sh.calvin.reorderable.ReorderableColumn

/**
 * Chooses which tabs the navigation bar shows, and their order: tick a row
 * to show or hide its tab, drag its handle to move it, as in Queue. At least
 * [NavigationTab.MIN_SHOWN] tabs stay shown. Nothing changes until Save,
 * which reports the new [order][onSave] and the hidden tabs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ManageTabsDialog(
    order: List<NavigationTab>,
    hidden: Set<NavigationTab>,
    onDismiss: () -> Unit,
    onSave: (order: List<NavigationTab>, hidden: Set<NavigationTab>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tabs by rememberSaveable(stateSaver = TabListSaver) { mutableStateOf(order) }
    var hiddenTabs by rememberSaveable(stateSaver = TabListSaver) { mutableStateOf(hidden.toList()) }
    BasicAlertDialog(onDismissRequest = onDismiss, modifier = modifier) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = PhonoTheme.colors.group) {
            Column(modifier = Modifier.padding(top = DialogPadding, bottom = PhonoTheme.spacing.small)) {
                Text(
                    text = stringResource(R.string.settings_manage_tabs),
                    modifier = Modifier.padding(horizontal = DialogPadding),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = stringResource(R.string.settings_manage_tabs_hint),
                    modifier = Modifier.padding(
                        start = DialogPadding,
                        end = DialogPadding,
                        top = PhonoTheme.spacing.small,
                        bottom = PhonoTheme.spacing.large,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TabList(
                    tabs = tabs,
                    hidden = hiddenTabs.toSet(),
                    onMove = { from, to -> tabs = tabs.moved(from, to) },
                    onToggle = { tab -> hiddenTabs = if (tab in hiddenTabs) hiddenTabs - tab else hiddenTabs + tab },
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PhonoTheme.spacing.medium, vertical = PhonoTheme.spacing.small),
                    horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small, Alignment.End),
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
                    TextButton(onClick = { onSave(tabs, hiddenTabs.toSet()) }) {
                        Text(stringResource(R.string.settings_save))
                    }
                }
            }
        }
    }
}

/**
 * The tabs, each shown or hidden by its checkbox and dragged by its handle;
 * screen readers get Move up and Move down instead of dragging.
 */
@Composable
private fun TabList(
    tabs: List<NavigationTab>,
    hidden: Set<NavigationTab>,
    onMove: (from: Int, to: Int) -> Unit,
    onToggle: (NavigationTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val onDragStarted: (Offset) -> Unit = { haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) }
    val canHideMore = tabs.size - hidden.size > NavigationTab.MIN_SHOWN
    ReorderableColumn(
        list = tabs,
        onSettle = onMove,
        modifier = modifier.padding(horizontal = PhonoTheme.spacing.small),
        onMove = { haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick) },
    ) { position, tab, isDragging ->
        key(tab) {
            val label = stringResource(tab.label())
            val shown = tab !in hidden
            ReorderableItem {
                TabRow(
                    tab = tab,
                    label = label,
                    shown = shown,
                    // A hidden tab can always come back; a shown one can go while enough stay.
                    canToggle = !shown || canHideMore,
                    onToggle = { onToggle(tab) },
                    isDragging = isDragging,
                    accessibilityActions = moveActions(position, tabs.lastIndex, onMove),
                ) {
                    PhonoDragHandle(
                        contentDescription = stringResource(R.string.settings_reorder_tab, label),
                        isDragging = isDragging,
                        modifier = Modifier.draggableHandle(onDragStarted = onDragStarted),
                    )
                }
            }
        }
    }
}

/**
 * A tab's checkbox, icon and name, which toggle it together, with
 * [dragHandle] at the end. A hidden tab is dimmed. While dragged the row
 * lifts as glass, as in Queue.
 */
@Suppress("LongParameterList")
@Composable
private fun TabRow(
    tab: NavigationTab,
    label: String,
    shown: Boolean,
    canToggle: Boolean,
    onToggle: () -> Unit,
    isDragging: Boolean,
    accessibilityActions: List<CustomAccessibilityAction>,
    modifier: Modifier = Modifier,
    dragHandle: @Composable () -> Unit,
) {
    val shape = MaterialTheme.shapes.medium
    val colors = MaterialTheme.colorScheme
    val content = if (shown) colors.onSurface else colors.onSurface.copy(alpha = HIDDEN_ALPHA)
    val icon = if (shown) colors.onSurfaceVariant else content
    PhonoGlass(
        modifier = modifier
            .fillMaxWidth()
            .liftedWhileDragging(isDragging),
        shape = shape,
        frosted = isDragging,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = RowHeight)
                    .clip(shape)
                    .toggleable(
                        value = shown,
                        enabled = canToggle,
                        role = Role.Checkbox,
                        onValueChange = { onToggle() },
                    )
                    .semantics { customActions = accessibilityActions }
                    .padding(start = PhonoTheme.spacing.extraSmall),
                horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PhonoCheckbox(checked = shown, onCheckedChange = null, enabled = canToggle)
                Icon(
                    painter = painterResource(tab.icon()),
                    contentDescription = null,
                    tint = icon,
                    modifier = Modifier.size(IconSize),
                )
                Text(
                    text = label,
                    color = content,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                )
            }
            dragHandle()
        }
    }
}

/** "Move up" and "Move down" for screen readers, which can't drag. */
@Composable
private fun moveActions(position: Int, lastIndex: Int, onMove: (Int, Int) -> Unit): List<CustomAccessibilityAction> {
    val up = stringResource(R.string.settings_move_up)
    val down = stringResource(R.string.settings_move_down)
    return listOfNotNull(
        CustomAccessibilityAction(up) { onMove(position, position - 1); true }.takeIf { position > 0 },
        CustomAccessibilityAction(down) { onMove(position, position + 1); true }.takeIf { position < lastIndex },
    )
}

private fun List<NavigationTab>.moved(from: Int, to: Int): List<NavigationTab> =
    toMutableList().apply { add(to, removeAt(from)) }

/** Keeps the tabs being edited across rotation, by their names. */
private val TabListSaver = listSaver<List<NavigationTab>, String>(
    save = { tabs -> tabs.map(NavigationTab::name) },
    restore = { names -> names.map(NavigationTab::valueOf) },
)

/** How far a hidden tab's icon and name fade. */
private const val HIDDEN_ALPHA = 0.38f

private val DialogPadding = 24.dp
private val RowHeight = 56.dp
private val IconSize = 22.dp

@PreviewLightDark
@Composable
private fun ManageTabsDialogPreview() {
    PhonoplayerTheme {
        ManageTabsDialog(
            order = NavigationTab.entries,
            hidden = setOf(NavigationTab.Home, NavigationTab.Playlists),
            onDismiss = {},
            onSave = { _, _ -> },
        )
    }
}
