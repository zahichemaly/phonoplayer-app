package com.zc.phonoplayer.core.media.source

import android.content.ContentResolver
import android.content.Context
import android.provider.MediaStore.Audio.AudioColumns
import android.provider.MediaStore.Audio.Media
import android.util.Log
import com.zc.phonoplayer.core.common.coroutines.Dispatcher
import com.zc.phonoplayer.core.common.coroutines.PhonoDispatchers
import com.zc.phonoplayer.core.media.mediastore.AudioProjection
import com.zc.phonoplayer.core.media.mediastore.changes
import com.zc.phonoplayer.core.media.model.MediaStoreAudioRow
import com.zc.phonoplayer.core.media.model.toSong
import com.zc.phonoplayer.core.model.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.withIndex
import javax.inject.Inject

private const val TAG = "MediaStoreMusicSource"

/** A scan sends a burst of change notifications; query once it settles. */
private const val CHANGE_DEBOUNCE_MS = 300L

/**
 * Reads music files (`IS_MUSIC`, which leaves out ringtones, notifications and
 * recordings) from `MediaStore.Audio.Media`. Queries run on the IO dispatcher.
 */
internal class MediaStoreMusicSource @Inject constructor(
    @ApplicationContext context: Context,
    @param:Dispatcher(PhonoDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : LocalMusicSource {

    private val contentResolver: ContentResolver = context.contentResolver

    @OptIn(FlowPreview::class)
    override fun observeSongs(): Flow<List<Song>> =
        contentResolver.changes(Media.EXTERNAL_CONTENT_URI)
            .withIndex()
            // The first emission (registration) queries at once; later ones wait for quiet.
            .debounce { (index, _) -> if (index == 0) 0L else CHANGE_DEBOUNCE_MS }
            .conflate()
            .map { querySongs() }
            .flowOn(ioDispatcher)

    private fun querySongs(): List<Song> = try {
        contentResolver.query(
            Media.EXTERNAL_CONTENT_URI,
            AudioProjection.columns,
            "${AudioColumns.IS_MUSIC} != 0",
            null,
            null,
        )?.use { cursor -> AudioProjection.readRows(cursor).map(MediaStoreAudioRow::toSong) }.orEmpty()
    } catch (e: SecurityException) {
        // Access was revoked or never granted: an empty library, not a crash.
        Log.w(TAG, "No permission to read audio files", e)
        emptyList()
    }
}
