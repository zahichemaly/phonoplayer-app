package com.zc.phonoplayer.ui

import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.ThemeMode

/**
 * The settings the whole app is drawn with: its theme, and the tabs in the
 * navigation bar in order (hidden ones left out).
 */
internal data class AppSettings(
    val themeMode: ThemeMode,
    val tabs: List<NavigationTab>,
)
