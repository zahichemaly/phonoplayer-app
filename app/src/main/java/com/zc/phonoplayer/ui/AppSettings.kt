package com.zc.phonoplayer.ui

import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.ThemeMode

/** The settings the whole app is drawn with: its theme and the tabs' order. */
internal data class AppSettings(
    val themeMode: ThemeMode,
    val tabOrder: List<NavigationTab>,
)
