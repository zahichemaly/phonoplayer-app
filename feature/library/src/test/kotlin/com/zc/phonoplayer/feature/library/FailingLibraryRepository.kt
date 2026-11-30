package com.zc.phonoplayer.feature.library

import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.testing.repository.FakeLibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException

/** A library whose songs, albums and artists can't be read. */
internal class FailingLibraryRepository : LibraryRepository by FakeLibraryRepository() {
    override fun observeSongs(sortOrder: SortOrder): Flow<List<Song>> = flow { throw IOException("unreadable") }

    override fun observeAlbums(sortOrder: AlbumSortOrder): Flow<List<Album>> = flow { throw IOException("unreadable") }

    override fun observeArtists(sortOrder: ArtistSortOrder): Flow<List<Artist>> =
        flow { throw IOException("unreadable") }
}
