package com.zc.phonoplayer.core.model

/** The tabs in the navigation bar, in their default order. */
public enum class NavigationTab {
    Home,
    Songs,
    Albums,
    Artists,
    Playlists,
    ;

    public companion object {
        /**
         * Every tab once, in the [saved] order: repeats are dropped, and tabs
         * missing from it (added in a later version) go at the end in their
         * default order.
         */
        public fun orderOf(saved: List<NavigationTab>): List<NavigationTab> = (saved + entries).distinct()
    }
}
