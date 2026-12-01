package com.zc.phonoplayer.feature.settings.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.feature.settings.SettingsRoute

/**
 * Adds Settings.
 *
 * @param metadata how the page comes and goes, so it moves like the app's other pages.
 * @param onBack leaves Settings.
 * @param onOpenSoundLab opens the Sound lab, the gramophone effect prototype.
 */
public fun EntryProviderScope<NavKey>.settingsEntries(
    metadata: Map<String, Any>,
    onBack: () -> Unit,
    onOpenSoundLab: () -> Unit,
) {
    entry<SettingsKey>(metadata = metadata) {
        SettingsRoute(onBackClick = onBack, onSoundLabClick = onOpenSoundLab)
    }
}
