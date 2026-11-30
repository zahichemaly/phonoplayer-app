package com.zc.phonoplayer.navigation

import androidx.navigation3.runtime.NavKey

/** Changes [state] in response to navigation events. */
internal class Navigator(private val state: NavigationState) {

    /** Switches tabs for a top-level destination; otherwise pushes [key] onto the current tab. */
    fun navigate(key: NavKey) {
        if (key in state.backStacks.keys) {
            state.topLevelKey = key
        } else {
            state.backStacks.getValue(state.topLevelKey).add(key)
        }
    }

    /** Pops the current tab, or returns to the start tab from another tab's root. */
    fun goBack() {
        val stack = state.backStacks.getValue(state.topLevelKey)
        if (stack.last() == state.topLevelKey) {
            state.topLevelKey = state.startKey
        } else {
            stack.removeLastOrNull()
        }
    }
}
