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
        /** How many tabs stay shown at least: one tab alone needs no navigation bar. */
        public const val MIN_SHOWN: Int = 2

        /**
         * Every tab once, in the [saved] order: repeats are dropped, and tabs
         * missing from it (added in a later version) go at the end in their
         * default order.
         */
        public fun orderOf(saved: List<NavigationTab>): List<NavigationTab> = (saved + entries).distinct()

        /** The [saved] hidden tabs, or none when hiding them all would leave fewer than [MIN_SHOWN] shown. */
        public fun hiddenOf(saved: Set<NavigationTab>): Set<NavigationTab> =
            if (entries.size - saved.size >= MIN_SHOWN) saved else emptySet()
    }
}
