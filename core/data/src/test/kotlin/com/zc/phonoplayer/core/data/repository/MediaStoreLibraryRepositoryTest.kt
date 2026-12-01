package com.zc.phonoplayer.core.data.repository

import app.cash.turbine.test
import app.cash.turbine.turbineScope
import com.zc.phonoplayer.core.data.testdoubles.FakeLocalMusicSource
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.testing.data.testSong
import com.zc.phonoplayer.core.testing.permission.FakeAudioPermission
import com.zc.phonoplayer.core.testing.repository.FakeUserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class MediaStoreLibraryRepositoryTest {

    private val musicSource = FakeLocalMusicSource()
    private val audioPermission = FakeAudioPermission(granted = true)
    private val preferences = FakeUserPreferencesRepository()

    private fun TestScope.repository() = MediaStoreLibraryRepository(
        musicSource = musicSource,
        audioPermission = audioPermission,
        userPreferencesRepository = preferences,
        defaultDispatcher = UnconfinedTestDispatcher(testScheduler),
        appScope = backgroundScope,
    )

    @Test
    fun `emits the device's songs in the requested order`() = runTest {
        musicSource.send(
            listOf(
                testSong(1, title = "b", dateAdded = Instant.ofEpochSecond(2_000)),
                testSong(2, title = "a", dateAdded = Instant.ofEpochSecond(1_000)),
            ),
        )
        val repository = repository()

        repository.observeSongs(SortOrder.Title).test {
            assertEquals(listOf(2L, 1L), awaitItem().map { it.id.value })
        }
        repository.observeSongs(SortOrder.RecentlyAdded).test {
            assertEquals(listOf(1L, 2L), awaitItem().map { it.id.value })
        }
    }

    @Test
    fun `re-emits when the device library changes`() = runTest {
        musicSource.send(listOf(testSong(1)))

        repository().observeSongs(SortOrder.Title).test {
            assertEquals(1, awaitItem().size)

            musicSource.send(listOf(testSong(1), testSong(2)))

            assertEquals(2, awaitItem().size)
        }
    }

    @Test
    fun `doesn't re-emit when MediaStore reports a change that leaves the library the same`() = runTest {
        musicSource.send(listOf(testSong(1)))

        repository().observeSongs(SortOrder.Title).test {
            awaitItem()

            musicSource.send(listOf(testSong(1)))

            expectNoEvents()
        }
    }

    @Test
    fun `is empty and doesn't query MediaStore while audio access is denied`() = runTest {
        audioPermission.setGranted(false)
        musicSource.send(listOf(testSong(1)))
        val repository = repository()

        repository.observeSongs(SortOrder.Title).test {
            assertEquals(emptyList<Song>(), awaitItem())
            assertEquals(0, musicSource.subscriptionCount)
        }
        repository.observeAlbums(AlbumSortOrder.Title).test {
            assertEquals(0, awaitItem().size)
        }
        repository.observeArtists(ArtistSortOrder.Name).test {
            assertEquals(0, awaitItem().size)
        }
    }

    @Test
    fun `loads the library once audio access is granted`() = runTest {
        audioPermission.setGranted(false)
        musicSource.send(listOf(testSong(1)))

        repository().observeSongs(SortOrder.Title).test {
            assertEquals(emptyList<Song>(), awaitItem())

            audioPermission.setGranted(true)

            assertEquals(listOf(testSong(1)), awaitItem())
        }
    }

    @Test
    fun `serves albums, artists and their contents from the same library`() = runTest {
        musicSource.send(
            listOf(
                testSong(1, artistId = 1, albumId = 1, year = 1990),
                testSong(2, artistId = 1, albumId = 2, year = 2000),
                testSong(3, artistId = 2, albumId = 2, year = 2000),
            ),
        )
        val repository = repository()

        repository.observeAlbums(AlbumSortOrder.Title).test {
            assertEquals(listOf(AlbumId(1), AlbumId(2)), awaitItem().map { it.id })
        }
        repository.observeArtists(ArtistSortOrder.Name).test {
            assertEquals(listOf(ArtistId(1), ArtistId(2)), awaitItem().map { it.id })
        }
        repository.observeAlbum(AlbumId(2)).test {
            assertEquals(2, awaitItem()?.songCount)
        }
        repository.observeAlbumSongs(AlbumId(2)).test {
            assertEquals(listOf(2L, 3L), awaitItem().map { it.id.value })
        }
        repository.observeArtistAlbums(ArtistId(1)).test {
            assertEquals(listOf(AlbumId(2), AlbumId(1)), awaitItem().map { it.id })
        }
        repository.observeArtist(ArtistId(1)).test {
            assertEquals(2, awaitItem()?.songCount)
        }
        repository.observeArtistSongs(ArtistId(1)).test {
            assertEquals(listOf(2L, 1L), awaitItem().map { it.id.value })
        }
    }

    @Test
    fun `searches the library, and again when it changes`() = runTest {
        musicSource.send(listOf(testSong(1, title = "Harbour Lights"), testSong(2, title = "Fog Signal")))
        val repository = repository()

        repository.search("harbour").test {
            assertEquals(listOf(1L), awaitItem().songs.map { it.id.value })

            musicSource.send(listOf(testSong(1, title = "Harbour Lights"), testSong(3, title = "Harbour Wall")))

            assertEquals(listOf(1L, 3L), awaitItem().songs.map { it.id.value })
        }
    }

    @Test
    fun `finds songs by ID in the order asked, skipping songs not in the library`() = runTest {
        musicSource.send(listOf(testSong(1), testSong(2), testSong(3)))

        val songs = repository().getSongs(listOf(SongId(3), SongId(9), SongId(1), SongId(3)))

        assertEquals(listOf(3L, 1L, 3L), songs.map { it.id.value })
    }

    @Test
    fun `finds no songs while audio access is denied`() = runTest {
        audioPermission.setGranted(false)
        musicSource.send(listOf(testSong(1)))

        assertEquals(emptyList<Song>(), repository().getSongs(listOf(SongId(1))))
    }

    @Test
    fun `shares one MediaStore observation between collectors`() = runTest {
        musicSource.send(listOf(testSong(1)))
        val repository = repository()

        turbineScope {
            val songs = repository.observeSongs(SortOrder.Title).testIn(backgroundScope)
            val albums = repository.observeAlbums(AlbumSortOrder.Title).testIn(backgroundScope)
            songs.awaitItem()
            albums.awaitItem()

            assertEquals(1, musicSource.subscriptionCount)

            songs.cancelAndIgnoreRemainingEvents()
            albums.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `leaves out audio in apps' folders while only music is on, and shows it when it's off`() = runTest {
        musicSource.send(
            listOf(
                testSong(1, title = "Song", folder = "Music/Night Ferry/"),
                testSong(2, title = "Voice note", folder = "Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Audio/"),
            ),
        )
        val repository = repository()

        repository.observeSongs(SortOrder.Title).test {
            assertEquals(listOf(SongId(1)), awaitItem().map(Song::id))

            preferences.setOnlyMusic(false)
            assertEquals(listOf(SongId(1), SongId(2)), awaitItem().map(Song::id))
        }
    }
}
