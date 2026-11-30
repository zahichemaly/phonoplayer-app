package com.zc.phonoplayer.core.testing.playback

import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.NowPlaying
import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.PlaybackProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * A [PlaybackController] with a simple in-memory queue, for testing what the
 * UI asks the player to do. Starting playback plays at once.
 *
 * Unlike the real player it doesn't reorder a shuffled queue: [shuffle] turns
 * [shuffleEnabled] on and starts at the first song, and next and previous
 * follow [queue] order. Position moves only through [seekTo] and [setProgress].
 */
public class FakePlaybackController : PlaybackController {

    private val _nowPlaying = MutableStateFlow<NowPlaying?>(null)
    override val nowPlaying: StateFlow<NowPlaying?> = _nowPlaying.asStateFlow()

    private val _progress = MutableStateFlow(PlaybackProgress.Zero)
    override val progress: StateFlow<PlaybackProgress> = _progress.asStateFlow()

    /** The songs last queued, in the order given. */
    public var queue: List<Song> = emptyList()
        private set

    /** The current song's index in [queue], or -1 while nothing is queued. */
    public var currentIndex: Int = -1
        private set

    public var shuffleEnabled: Boolean = false
        private set

    override fun play(songs: List<Song>, startIndex: Int) {
        replaceQueue(songs, startIndex)
    }

    override fun playInOrder(songs: List<Song>) {
        if (songs.isEmpty()) return
        shuffleEnabled = false
        replaceQueue(songs, 0)
    }

    override fun shuffle(songs: List<Song>) {
        if (songs.isEmpty()) return
        shuffleEnabled = true
        replaceQueue(songs, 0)
    }

    override fun togglePlayPause() {
        _nowPlaying.value = _nowPlaying.value?.let { it.copy(isPlaying = !it.isPlaying) }
    }

    override fun skipToNext() {
        if (currentIndex < queue.lastIndex) moveTo(currentIndex + 1)
    }

    override fun skipToPrevious() {
        if (currentIndex < 0) return
        if (_progress.value.position > RESTART_THRESHOLD || currentIndex == 0) {
            seekTo(Duration.ZERO)
        } else {
            moveTo(currentIndex - 1)
        }
    }

    override fun seekTo(position: Duration) {
        _progress.value = _progress.value.copy(position = position)
    }

    /** Sets the position and duration, as the player does while playing. */
    public fun setProgress(progress: PlaybackProgress) {
        _progress.value = progress
    }

    private fun replaceQueue(songs: List<Song>, startIndex: Int) {
        if (songs.isEmpty()) return
        queue = songs
        moveTo(startIndex.coerceIn(songs.indices), isPlaying = true)
    }

    private fun moveTo(index: Int, isPlaying: Boolean = _nowPlaying.value?.isPlaying ?: true) {
        currentIndex = index
        val song = queue[index]
        _nowPlaying.value = NowPlaying(song, isPlaying)
        _progress.value = PlaybackProgress(Duration.ZERO, song.duration)
    }

    private companion object {
        /** Like Media3: previous restarts the song once it's past 3 seconds. */
        val RESTART_THRESHOLD = 3.seconds
    }
}
