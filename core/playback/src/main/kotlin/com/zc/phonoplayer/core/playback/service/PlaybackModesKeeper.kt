package com.zc.phonoplayer.core.playback.service

import androidx.media3.common.Player
import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import com.zc.phonoplayer.core.playback.mapper.repeatModeOf
import com.zc.phonoplayer.core.playback.mapper.toPlayerRepeatMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Keeps shuffle and repeat from one launch to the next. After [start], every
 * change is saved, whoever makes it: the app, the notification, Bluetooth or
 * a car. [restore] puts the saved modes on the player.
 *
 * Loading the saved modes takes a moment; a mode changed after [start] but
 * before they arrive keeps its new value. Use it on the player's thread, with
 * a [scope] on that thread too.
 */
internal class PlaybackModesKeeper(
    private val player: Player,
    private val preferences: UserPreferencesRepository,
    private val scope: CoroutineScope,
) : Player.Listener {

    private var restoring = false
    private var loaded = false
    private var shuffleChangedEarly = false
    private var repeatChangedEarly = false

    fun start() {
        player.addListener(this)
    }

    suspend fun restore() {
        val saved = preferences.userPreferences.first()
        restoring = true
        if (!shuffleChangedEarly) player.shuffleModeEnabled = saved.shuffleEnabled
        if (!repeatChangedEarly) player.repeatMode = saved.repeatMode.toPlayerRepeatMode()
        restoring = false
        loaded = true
    }

    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
        if (restoring) return
        if (!loaded) shuffleChangedEarly = true
        scope.launch { preferences.setShuffleEnabled(shuffleModeEnabled) }
    }

    override fun onRepeatModeChanged(repeatMode: Int) {
        if (restoring) return
        if (!loaded) repeatChangedEarly = true
        scope.launch { preferences.setRepeatMode(repeatModeOf(repeatMode)) }
    }
}
