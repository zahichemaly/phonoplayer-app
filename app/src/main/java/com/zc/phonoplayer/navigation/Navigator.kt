package com.zc.phonoplayer.navigation

import androidx.navigation3.runtime.NavKey

/** Changes [state] in response to navigation events. */
internal class Navigator(private val state: NavigationState) {

    /**
     * Switches tabs for a top-level destination, or returns to the tab's root
     * when it's the tab already selected. Otherwise pushes [key] onto the
     * current tab.
     */
    fun navigate(key: NavKey) {
        if (key in state.backStacks.keys) {
            if (key == state.topLevelKey) popToRoot(key) else state.topLevelKey = key
        } else {
            state.backStacks.getValue(state.topLevelKey).add(key)
        }
    }

    /** Replaces the destination on screen with [key], on the current tab: Now Playing opening an album. */
    fun replaceCurrent(key: NavKey) {
        val stack = state.backStacks.getValue(state.topLevelKey)
        if (stack.last() != state.topLevelKey) stack.removeLastOrNull()
        stack.add(key)
    }

    /**
     * Pops the current tab, or returns to the start tab from another tab's
     * root. A tab hidden while a page was open over it (Settings) isn't
     * returned to: Back from that page goes to the start tab.
     */
    fun goBack() {
        val stack = state.backStacks.getValue(state.topLevelKey)
        if (stack.last() == state.topLevelKey) {
            state.topLevelKey = state.startKey
        } else {
            stack.removeLastOrNull()
            leaveHiddenTab()
        }
    }

    /**
     * Moves to the start tab when the screen is the root of a tab that isn't
     * in the navigation bar any more (hidden in Settings, or brought back
     * selected after the app was closed).
     */
    fun leaveHiddenTab() {
        val atRoot = state.backStacks.getValue(state.topLevelKey).size == 1
        if (atRoot && state.topLevelKey !in state.shownKeys) state.topLevelKey = state.startKey
    }

    private fun popToRoot(topLevelKey: NavKey) {
        val stack = state.backStacks.getValue(topLevelKey)
        while (stack.size > 1) stack.removeLastOrNull()
    }
}
