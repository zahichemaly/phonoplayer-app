package com.zc.phonoplayer.core.media.source

import com.zc.phonoplayer.core.model.Song
import kotlinx.coroutines.flow.Flow

/** The music files on the device. */
public interface LocalMusicSource {
    /**
     * Every music file, in no particular order. Emits once collected and again
     * whenever the device's media library changes. Emits an empty list when the
     * app can't read audio files.
     */
    public fun observeSongs(): Flow<List<Song>>
}
