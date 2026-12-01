package com.zc.phonoplayer.feature.settings.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Settings, opened from the More (⋮) menu on every tab. */
@Serializable
public data object SettingsKey : NavKey
