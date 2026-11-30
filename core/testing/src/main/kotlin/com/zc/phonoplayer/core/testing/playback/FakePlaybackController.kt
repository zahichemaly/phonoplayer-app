package com.zc.phonoplayer.core.testing.playback

import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.AudioFormat
import com.zc.phonoplayer.core.playback.NowPlaying
import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.core.playback.QueueState
import com.zc.phonoplayer.core.playback.RepeatMode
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
 * shuffle on and starts at the first song, and next, previous and
 * [QueueState.upNext] follow [queuedSongs] order. Position moves only through
 * [seekTo] and [setProgress].
 */
public class FakePlaybackController : PlaybackController {

    private val _nowPlaying = MutableStateFlow<NowPlaying?>(null)
    override val nowPlaying: StateFlow<NowPlaying?> = _nowPlaying.asStateFlow()

    private val _progress = MutableStateFlow(PlaybackProgress.Zero)
    override val progress: StateFlow<PlaybackProgress> = _progress.asStateFlow()

    private val _queue = MutableStateFlow(QueueState.Empty)
    override val queue: StateFlow<QueueState> = _queue.asStateFlow()

    private val _audioFormat = MutableStateFlow<AudioFormat?>(null)
    override val audioFormat: StateFlow<AudioFormat?> = _audioFormat.asStateFlow()

    /** The songs in the queue, in play order. */
    public var queuedSongs: List<Song> = emptyList()
        private set

    /** The current song's index in [queuedSongs], or -1 while nothing is queued. */
    public var currentIndex: Int = -1
        private set

    public val shuffleEnabled: Boolean get() = _queue.value.shuffleEnabled

    override fun play(songs: List<Song>, startIndex: Int, source: QueueSource) {
        replaceQueue(songs, startIndex, source, shuffle = shuffleEnabled)
    }

    override fun playInOrder(songs: List<Song>, source: QueueSource) {
        replaceQueue(songs, 0, source, shuffle = false)
    }

    override fun shuffle(songs: List<Song>, source: QueueSource) {
        replaceQueue(songs, 0, source, shuffle = true)
    }

    override fun togglePlayPause() {
        _nowPlaying.value = _nowPlaying.value?.let { it.copy(isPlaying = !it.isPlaying) }
    }

    override fun skipToNext() {
        if (currentIndex < queuedSongs.lastIndex) moveTo(currentIndex + 1)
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

    override fun setShuffleEnabled(enabled: Boolean) {
        _queue.value = _queue.value.copy(shuffleEnabled = enabled)
    }

    override fun setRepeatMode(mode: RepeatMode) {
        _queue.value = _queue.value.copy(repeatMode = mode)
        publishQueue()
    }

    override fun skipToUpNext(position: Int) {
        val index = currentIndex + 1 + position
        if (position >= 0 && index in queuedSongs.indices) moveTo(index)
    }

    override fun moveUpNext(from: Int, to: Int) {
        val start = currentIndex + 1
        val remaining = queuedSongs.size - start
        if (from !in 0 until remaining || to !in 0 until remaining) return
        queuedSongs = queuedSongs.toMutableList().apply { add(start + to, removeAt(start + from)) }
        publishQueue()
    }

    /** Sets the position and duration, as the player does while playing. */
    public fun setProgress(progress: PlaybackProgress) {
        _progress.value = progress
    }

    /** Sets the current song's format, as the player does once it has read the file. */
    public fun setAudioFormat(format: AudioFormat?) {
        _audioFormat.value = format
    }

    private fun replaceQueue(songs: List<Song>, startIndex: Int, source: QueueSource, shuffle: Boolean) {
        if (songs.isEmpty()) return
        queuedSongs = songs
        _queue.value = _queue.value.copy(source = source, shuffleEnabled = shuffle)
        moveTo(startIndex.coerceIn(songs.indices), isPlaying = true)
    }

    private fun moveTo(index: Int, isPlaying: Boolean = _nowPlaying.value?.isPlaying ?: true) {
        currentIndex = index
        val song = queuedSongs[index]
        _nowPlaying.value = NowPlaying(song, isPlaying)
        _progress.value = PlaybackProgress(Duration.ZERO, song.duration)
        publishQueue()
    }

    private fun publishQueue() {
        val upNext = if (currentIndex < 0) emptyList() else queuedSongs.drop(currentIndex + 1)
        val state = _queue.value
        val next = upNext.firstOrNull() ?: queuedSongs.firstOrNull()?.takeIf { state.repeatMode == RepeatMode.All }
        _queue.value = state.copy(upNext = upNext, next = next)
    }

    private companion object {
        /** Like Media3: previous restarts the song once it's past 3 seconds. */
        val RESTART_THRESHOLD = 3.seconds
    }
}
