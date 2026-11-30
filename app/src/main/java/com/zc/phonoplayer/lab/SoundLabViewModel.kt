package com.zc.phonoplayer.lab

import android.app.Application
import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.zc.phonoplayer.core.playback.effect.EffectsRenderersFactory
import com.zc.phonoplayer.core.playback.effect.GramophoneAudioProcessor
import com.zc.phonoplayer.dsp.GramophoneParams

/**
 * Prototype player for listening tests: a queue of user-picked files played through
 * the gramophone effect, with live control over every stage.
 *
 * Playback lives as long as this ViewModel (no background service yet).
 */
@OptIn(UnstableApi::class)
class SoundLabViewModel(application: Application) : AndroidViewModel(application) {

    data class Track(val uri: Uri, val title: String)

    private val processor = GramophoneAudioProcessor()

    val player: ExoPlayer = ExoPlayer.Builder(application, EffectsRenderersFactory(application, listOf(processor)))
        .build()
        .apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            setHandleAudioBecomingNoisy(true)
        }

    var params by mutableStateOf(GramophoneParams())
        private set
    var tracks by mutableStateOf<List<Track>>(emptyList())
        private set
    var currentIndex by mutableIntStateOf(C.INDEX_UNSET)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var durationMs by mutableLongStateOf(0L)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            isPlaying = player.isPlaying
            currentIndex = if (player.mediaItemCount == 0) C.INDEX_UNSET else player.currentMediaItemIndex
            durationMs = player.duration.takeIf { it != C.TIME_UNSET } ?: 0L
        }

        override fun onPlayerError(e: PlaybackException) {
            error = "Can't play this file (${e.errorCodeName})"
        }
    }

    init {
        player.addListener(listener)
    }

    fun addTracks(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val resolver = getApplication<Application>().contentResolver
        val added = uris.map { Track(it, displayName(resolver, it)) }
        val wasEmpty = tracks.isEmpty()
        tracks = tracks + added
        player.addMediaItems(
            added.map {
                MediaItem.Builder()
                    .setUri(it.uri)
                    .setMediaMetadata(MediaMetadata.Builder().setTitle(it.title).build())
                    .build()
            }
        )
        if (wasEmpty) player.prepare()
    }

    fun play(index: Int) {
        if (player.playbackState == Player.STATE_IDLE) player.prepare()
        player.seekTo(index, 0)
        player.play()
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
            return
        }
        when (player.playbackState) {
            Player.STATE_IDLE -> player.prepare()
            Player.STATE_ENDED -> player.seekToDefaultPosition(0)
            else -> Unit
        }
        player.play()
    }

    fun next() = player.seekToNextMediaItem()

    fun previous() = player.seekToPrevious()

    fun seekTo(positionMs: Long) = player.seekTo(positionMs)

    fun updateParams(transform: (GramophoneParams) -> GramophoneParams) {
        params = transform(params)
        processor.params = params
    }

    fun resetParams() = updateParams { GramophoneParams(enabled = it.enabled) }

    fun clearError() {
        error = null
    }

    override fun onCleared() {
        player.removeListener(listener)
        player.release()
    }

    private fun displayName(resolver: ContentResolver, uri: Uri): String {
        val name = runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        return name?.substringBeforeLast('.') ?: uri.lastPathSegment ?: "Track"
    }
}
