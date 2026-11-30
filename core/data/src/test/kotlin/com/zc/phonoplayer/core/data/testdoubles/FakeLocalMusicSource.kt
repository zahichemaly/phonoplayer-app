package com.zc.phonoplayer.core.data.testdoubles

import com.zc.phonoplayer.core.media.source.LocalMusicSource
import com.zc.phonoplayer.core.model.Song
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

/** Stands in for MediaStore: tests [send] the device's songs. */
class FakeLocalMusicSource : LocalMusicSource {
    private val songs = MutableSharedFlow<List<Song>>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** How many collectors are observing MediaStore right now. */
    val subscriptionCount: Int get() = songs.subscriptionCount.value

    fun send(songs: List<Song>) {
        this.songs.tryEmit(songs)
    }

    override fun observeSongs(): Flow<List<Song>> = songs
}
