package com.zc.phonoplayer.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer

/**
 * Navigation state that survives configuration changes and process death:
 * one back stack per top-level destination, and which of them is shown.
 *
 * [shownKeys], the tabs in the navigation bar in order, can change while the
 * app runs (the tabs were reordered or hidden in Settings) without touching
 * the back stacks or the selected tab: the app opens on the new first tab
 * next time, and Back from another tab's root goes there. [topLevelKeys]
 * holds every tab, shown or not, and must keep the same order, since each
 * back stack is remembered by its position.
 */
@Composable
internal fun rememberNavigationState(
    shownKeys: List<NavKey>,
    topLevelKeys: Set<NavKey>,
): NavigationState {
    val currentShownKeys = rememberUpdatedState(shownKeys)
    val topLevelKey = rememberSerializable(
        topLevelKeys,
        serializer = MutableStateSerializer(NavKeySerializer()),
    ) {
        mutableStateOf(shownKeys.first())
    }
    val backStacks = topLevelKeys.associateWith { key -> rememberNavBackStack(key) }
    return remember(topLevelKeys) {
        NavigationState(shownKeys = currentShownKeys, topLevelKey = topLevelKey, backStacks = backStacks)
    }
}

/**
 * @param shownKeys the tabs in the navigation bar, in order (at least one).
 * @property backStacks a back stack for each top-level destination, shown or
 *   hidden, whose first entry is that destination.
 */
internal class NavigationState(
    shownKeys: State<List<NavKey>>,
    topLevelKey: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>,
) {
    /** The tabs in the navigation bar, in order. */
    val shownKeys: List<NavKey> by shownKeys

    /** The first tab: where the app opens, and where Back from another tab's root goes. */
    val startKey: NavKey
        get() = shownKeys.first()

    /** The selected top-level destination. */
    var topLevelKey: NavKey by topLevelKey

    /** The destination on screen. */
    val currentKey: NavKey
        get() = backStacks.getValue(topLevelKey).last()

    /** Whether the floating nav bar and mini player show over the destination on screen. */
    val showsFloatingBars: Boolean
        get() = currentKey !in FullScreenKeys

    /** The stacks on screen: the start tab's, with the selected tab's on top. */
    val stacksInUse: List<NavKey>
        get() = if (topLevelKey == startKey) listOf(startKey) else listOf(startKey, topLevelKey)
}

/**
 * The entries to display, each decorated to keep its saveable state and its
 * ViewModels for as long as it stays on its back stack, even while another
 * tab is selected.
 */
@Composable
internal fun NavigationState.toEntries(
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): SnapshotStateList<NavEntry<NavKey>> {
    val decoratedEntries = backStacks.mapValues { (_, stack) ->
        val decorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberViewModelStoreNavEntryDecorator<NavKey>(),
        )
        rememberDecoratedNavEntries(backStack = stack, entryDecorators = decorators, entryProvider = entryProvider)
    }
    return stacksInUse
        .flatMap { decoratedEntries[it].orEmpty() }
        .toMutableStateList()
}
