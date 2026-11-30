package com.zc.phonoplayer.core.playback.service

import android.app.PendingIntent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import com.zc.phonoplayer.core.common.coroutines.ApplicationScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.data.repository.PlaybackStateRepository
import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import com.zc.phonoplayer.core.playback.effect.AudioEffects
import com.zc.phonoplayer.core.playback.effect.EffectsRenderersFactory
import com.zc.phonoplayer.core.playback.queue.StartFirstShuffleOrder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Owns the app's one player and its media session. Media3 posts the media
 * notification, runs the service in the foreground while playing, and serves
 * the lock screen, Bluetooth buttons and other controllers.
 *
 * Every song plays through [AudioEffects]; they stay in the sink for the
 * player's life and bypass themselves when off.
 *
 * Shuffle and repeat ([PlaybackModesKeeper]) and the queue with its song and
 * position ([QueueKeeper]) are saved as they change and put back, paused,
 * when the player is created. A headset or Bluetooth play button after the
 * app was closed starts the service through Media3's `MediaButtonReceiver`
 * and plays the saved queue.
 *
 * When the app's task is swiped away, Media3's default [onTaskRemoved] stops
 * the service unless something is playing.
 */
@OptIn(UnstableApi::class)
@AndroidEntryPoint
internal class PlaybackService : MediaLibraryService() {

    @Inject
    lateinit var audioEffects: AudioEffects

    @Inject
    lateinit var libraryRepository: LibraryRepository

    @Inject
    lateinit var userPreferences: UserPreferencesRepository

    @Inject
    lateinit var playbackState: PlaybackStateRepository

    @Inject
    @ApplicationScope
    lateinit var appScope: CoroutineScope

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var session: MediaLibrarySession? = null
    private var queueKeeper: QueueKeeper? = null

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this, EffectsRenderersFactory(this, audioEffects.processors))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
        player.shuffleOrder = StartFirstShuffleOrder()
        player.addListener(ShuffleFromCurrentSong(player))

        // Shuffle and repeat first: switching shuffle on after the queue is back would reshuffle it.
        val modesKeeper = PlaybackModesKeeper(player, userPreferences, scope).apply { start() }
        val queueKeeper = QueueKeeper(player, playbackState, libraryRepository, scope, appScope).apply { start() }
        this.queueKeeper = queueKeeper
        val restored = scope.launch {
            modesKeeper.restore()
            queueKeeper.restore()
        }

        val callback = PlaybackSessionCallback(player, libraryRepository, scope) {
            restored.join()
            queueKeeper.resumption()
        }
        session = MediaLibrarySession.Builder(this, player, callback)
            .apply { appLaunchIntent()?.let(::setSessionActivity) }
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? = session

    override fun onDestroy() {
        queueKeeper?.stop()
        queueKeeper = null
        session?.run {
            player.release()
            release()
        }
        session = null
        scope.cancel()
        super.onDestroy()
    }

    /** Opens the app from the notification. This module doesn't know the app's activity. */
    private fun appLaunchIntent(): PendingIntent? =
        packageManager.getLaunchIntentForPackage(packageName)?.let { intent ->
            val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            PendingIntent.getActivity(this, 0, intent, flags)
        }
}

/**
 * When shuffle is switched on mid-queue, keeps the current song playing and
 * shuffles the rest after it, so nothing in the queue is skipped.
 */
@OptIn(UnstableApi::class)
private class ShuffleFromCurrentSong(private val player: ExoPlayer) : Player.Listener {
    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
        val count = player.mediaItemCount
        if (shuffleModeEnabled && count > 0) {
            player.shuffleOrder = StartFirstShuffleOrder.startingWith(player.currentMediaItemIndex, count)
        }
    }
}
