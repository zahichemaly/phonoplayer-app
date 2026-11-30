package com.zc.phonoplayer.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.SavedQueue
import com.zc.phonoplayer.core.model.SongId
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * The queue, the song in it and the position, kept between launches in their
 * own Preferences DataStore file, apart from the user's preferences, since
 * they're written every few seconds while music plays.
 *
 * The queue is stored as comma-separated song IDs. Anything that can't be
 * read back as a whole, consistent queue (a damaged file, an index outside
 * the queue) reads as no saved queue. Writes throw [IOException] when the
 * file can't be written.
 */
public class PlaybackStateDataSource(
    private val dataStore: DataStore<Preferences>,
) {
    /** The queue as last saved, or `null` when there's none. */
    public suspend fun savedQueue(): SavedQueue? =
        dataStore.data
            .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
            .first()
            .toSavedQueue()

    public suspend fun saveQueue(queue: SavedQueue) {
        dataStore.edit { preferences ->
            preferences.clearQueue()
            preferences[SongIdsKey] = queue.songIds.joinToString(SEPARATOR) { it.value.toString() }
            preferences[CurrentIndexKey] = queue.currentIndex
            preferences[PositionMsKey] = queue.position.inWholeMilliseconds
            queue.shuffledOrder?.let { preferences[ShuffledOrderKey] = it.joinToString(SEPARATOR) }
            queue.source?.let { source -> preferences.setSource(source) }
        }
    }

    /** Updates the song and position of the saved queue, as playback moves on. */
    public suspend fun savePosition(currentIndex: Int, position: Duration) {
        dataStore.edit { preferences ->
            preferences[CurrentIndexKey] = currentIndex
            preferences[PositionMsKey] = position.inWholeMilliseconds
        }
    }

    /** Forgets the saved queue. */
    public suspend fun clear() {
        dataStore.edit { it.clearQueue() }
    }
}

// Keys are part of the file format: rename a key and the saved queue is lost.
private val SongIdsKey = stringPreferencesKey("queue_song_ids")
private val CurrentIndexKey = intPreferencesKey("queue_current_index")
private val PositionMsKey = longPreferencesKey("queue_position_ms")
private val ShuffledOrderKey = stringPreferencesKey("queue_shuffled_order")
private val SourceKey = stringPreferencesKey("queue_source")
private val SourceNameKey = stringPreferencesKey("queue_source_name")

private const val SEPARATOR = ","
private const val SOURCE_ALBUM = "album"
private const val SOURCE_ARTIST = "artist"
private const val SOURCE_ALL_SONGS = "all_songs"

private fun MutablePreferences.clearQueue() {
    remove(SongIdsKey)
    remove(CurrentIndexKey)
    remove(PositionMsKey)
    remove(ShuffledOrderKey)
    remove(SourceKey)
    remove(SourceNameKey)
}

private fun MutablePreferences.setSource(source: QueueSource) {
    when (source) {
        is QueueSource.Album -> {
            this[SourceKey] = SOURCE_ALBUM
            source.title?.let { this[SourceNameKey] = it }
        }

        is QueueSource.Artist -> {
            this[SourceKey] = SOURCE_ARTIST
            source.name?.let { this[SourceNameKey] = it }
        }

        QueueSource.AllSongs -> this[SourceKey] = SOURCE_ALL_SONGS
    }
}

private fun Preferences.toSavedQueue(): SavedQueue? {
    val songIds = this[SongIdsKey]?.splitToLongs()?.map(::SongId).orEmpty()
    val currentIndex = this[CurrentIndexKey] ?: -1
    val shuffledText = this[ShuffledOrderKey]
    val shuffledOrder = shuffledText?.splitToLongs()?.map(Long::toInt)
    val shuffleAddsUp = shuffledText == null || shuffledOrder?.sorted() == songIds.indices.toList()
    if (songIds.isEmpty() || currentIndex !in songIds.indices || !shuffleAddsUp) return null
    return SavedQueue(
        songIds = songIds,
        currentIndex = currentIndex,
        position = (this[PositionMsKey] ?: 0L).coerceAtLeast(0L).milliseconds,
        shuffledOrder = shuffledOrder,
        source = toQueueSource(),
    )
}

private fun Preferences.toQueueSource(): QueueSource? {
    val name = this[SourceNameKey]
    return when (this[SourceKey]) {
        SOURCE_ALBUM -> QueueSource.Album(name)
        SOURCE_ARTIST -> QueueSource.Artist(name)
        SOURCE_ALL_SONGS -> QueueSource.AllSongs
        else -> null
    }
}

/** The numbers in a comma-separated list, or `null` when any isn't a number. */
private fun String.splitToLongs(): List<Long>? =
    if (isEmpty()) emptyList() else split(SEPARATOR).map { it.toLongOrNull() ?: return null }
