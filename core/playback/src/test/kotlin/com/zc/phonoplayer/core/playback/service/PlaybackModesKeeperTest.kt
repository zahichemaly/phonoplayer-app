package com.zc.phonoplayer.core.playback.service

import androidx.media3.common.Player
import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.UserPreferences
import com.zc.phonoplayer.core.testing.repository.FakeUserPreferencesRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

class PlaybackModesKeeperTest {

    @Test
    fun `puts the saved modes on the player`() = runTest(UnconfinedTestDispatcher()) {
        val player = ModesPlayer()
        val preferences = FakeUserPreferencesRepository(
            UserPreferences(shuffleEnabled = true, repeatMode = RepeatMode.One),
        )

        PlaybackModesKeeper(player.asPlayer, preferences, backgroundScope).startAndRestore(backgroundScope)

        assertTrue(player.shuffle)
        assertEquals(Player.REPEAT_MODE_ONE, player.repeat)
    }

    @Test
    fun `saves every change to the modes`() = runTest(UnconfinedTestDispatcher()) {
        val player = ModesPlayer()
        val preferences = FakeUserPreferencesRepository()
        PlaybackModesKeeper(player.asPlayer, preferences, backgroundScope).startAndRestore(backgroundScope)

        player.asPlayer.shuffleModeEnabled = true
        player.asPlayer.repeatMode = Player.REPEAT_MODE_ALL

        assertEquals(
            UserPreferences(shuffleEnabled = true, repeatMode = RepeatMode.All),
            preferences.userPreferences.value,
        )
    }

    @Test
    fun `a mode changed before the saved ones load keeps its new value`() = runTest {
        val player = ModesPlayer()
        val saved = CompletableDeferred<UserPreferences>()
        val preferences = SlowPreferences(saved)
        PlaybackModesKeeper(player.asPlayer, preferences, backgroundScope).startAndRestore(backgroundScope)

        player.asPlayer.shuffleModeEnabled = true
        saved.complete(UserPreferences(shuffleEnabled = false, repeatMode = RepeatMode.All))
        runCurrent()

        assertTrue(player.shuffle)
        assertEquals(Player.REPEAT_MODE_ALL, player.repeat)
    }

    @Test
    fun `restoring doesn't save the modes again`() = runTest(StandardTestDispatcher()) {
        val player = ModesPlayer()
        val preferences = CountingPreferences(UserPreferences(shuffleEnabled = true))
        PlaybackModesKeeper(player.asPlayer, preferences, backgroundScope).startAndRestore(backgroundScope)

        runCurrent()

        assertTrue(player.shuffle)
        assertEquals(0, preferences.saves)
    }

    /** Preferences that arrive when [saved] completes, as from a slow disk. */
    private class SlowPreferences(
        private val saved: CompletableDeferred<UserPreferences>,
    ) : FakeUserPreferencesRepositoryWrapper() {
        override val userPreferences: Flow<UserPreferences> = flow { emit(saved.await()) }
    }

    /** Counts saves. */
    private class CountingPreferences(initial: UserPreferences) : FakeUserPreferencesRepositoryWrapper(initial) {
        var saves = 0

        override suspend fun setShuffleEnabled(enabled: Boolean) {
            saves++
            super.setShuffleEnabled(enabled)
        }

        override suspend fun setRepeatMode(mode: RepeatMode) {
            saves++
            super.setRepeatMode(mode)
        }
    }
}

/** Starts saving and restores in the background, as the service does. */
private fun PlaybackModesKeeper.startAndRestore(scope: CoroutineScope) {
    start()
    scope.launch { restore() }
}

/** A [FakeUserPreferencesRepository] whose members tests can override. */
private open class FakeUserPreferencesRepositoryWrapper(
    initial: UserPreferences = UserPreferences(),
) : UserPreferencesRepository by FakeUserPreferencesRepository(initial)

/**
 * Just enough of a [Player] for shuffle and repeat: their getters and setters,
 * and listeners told of changes straight away, as ExoPlayer does on its own
 * thread. Anything else throws.
 */
private class ModesPlayer {
    var shuffle = false
        private set
    var repeat = Player.REPEAT_MODE_OFF
        private set
    private val listeners = mutableListOf<Player.Listener>()

    val asPlayer: Player = Proxy.newProxyInstance(
        Player::class.java.classLoader,
        arrayOf(Player::class.java),
    ) { _, method, args ->
        when (method.name) {
            "addListener" -> listeners += args[0] as Player.Listener
            "getShuffleModeEnabled" -> return@newProxyInstance shuffle
            "getRepeatMode" -> return@newProxyInstance repeat
            "setShuffleModeEnabled" -> {
                val enabled = args[0] as Boolean
                if (enabled != shuffle) {
                    shuffle = enabled
                    listeners.forEach { it.onShuffleModeEnabledChanged(enabled) }
                }
            }
            "setRepeatMode" -> {
                val mode = args[0] as Int
                if (mode != repeat) {
                    repeat = mode
                    listeners.forEach { it.onRepeatModeChanged(mode) }
                }
            }
            else -> throw UnsupportedOperationException(method.name)
        }
        null
    } as Player
}
