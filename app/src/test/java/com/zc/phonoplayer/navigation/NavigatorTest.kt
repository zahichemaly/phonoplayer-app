package com.zc.phonoplayer.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.feature.library.navigation.AlbumDetailKey
import com.zc.phonoplayer.feature.library.navigation.AlbumsKey
import com.zc.phonoplayer.feature.library.navigation.ArtistDetailKey
import com.zc.phonoplayer.feature.library.navigation.ArtistsKey
import com.zc.phonoplayer.feature.library.navigation.SearchKey
import com.zc.phonoplayer.feature.library.navigation.SongsKey
import com.zc.phonoplayer.feature.player.navigation.NowPlayingKey
import com.zc.phonoplayer.feature.player.navigation.QueueKey
import com.zc.phonoplayer.feature.settings.navigation.SettingsKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigatorTest {
    private val shownKeys = mutableStateOf(TopLevelDestination.keys.toList())
    private val state = NavigationState(
        shownKeys = shownKeys,
        topLevelKey = mutableStateOf<NavKey>(HomeKey),
        backStacks = TopLevelDestination.keys.associateWith { NavBackStack(it) },
    )
    private val navigator = Navigator(state)

    @Test
    fun `starts at the root of the start tab`() {
        assertEquals(HomeKey, state.currentKey)
        assertTrue(state.showsFloatingBars)
        assertEquals(listOf(HomeKey), state.stacksInUse)
    }

    @Test
    fun `a top-level destination switches tabs`() {
        navigator.navigate(SongsKey)

        assertEquals(SongsKey, state.topLevelKey)
        assertEquals(SongsKey, state.currentKey)
        assertEquals(listOf(HomeKey, SongsKey), state.stacksInUse)
    }

    @Test
    fun `other destinations open on top of the current tab`() {
        navigator.navigate(AlbumsKey)

        navigator.navigate(AlbumDetailKey(albumId = 7))

        assertEquals(AlbumsKey, state.topLevelKey)
        assertEquals(AlbumDetailKey(albumId = 7), state.currentKey)
    }

    @Test
    fun `the bars stay over album and artist pages`() {
        navigator.navigate(AlbumDetailKey(albumId = 7))
        assertTrue(state.showsFloatingBars)

        navigator.navigate(ArtistDetailKey(artistId = 3))
        assertTrue(state.showsFloatingBars)
    }

    @Test
    fun `full-screen destinations hide the bars`() {
        navigator.navigate(NowPlayingKey)
        assertFalse(state.showsFloatingBars)

        navigator.navigate(QueueKey)
        assertFalse(state.showsFloatingBars)
    }

    @Test
    fun `search and settings hide the bars`() {
        navigator.navigate(SearchKey)
        assertFalse(state.showsFloatingBars)

        navigator.goBack()
        navigator.navigate(SettingsKey)
        assertFalse(state.showsFloatingBars)
    }

    @Test
    fun `back closes a destination opened on top of a tab`() {
        navigator.navigate(SoundLabKey)

        navigator.goBack()

        assertEquals(HomeKey, state.currentKey)
        assertTrue(state.showsFloatingBars)
    }

    @Test
    fun `selecting the current tab again returns to its root`() {
        navigator.navigate(AlbumsKey)
        navigator.navigate(AlbumDetailKey(albumId = 7))
        navigator.navigate(ArtistDetailKey(artistId = 3))

        navigator.navigate(AlbumsKey)

        assertEquals(AlbumsKey, state.currentKey)
        assertEquals(listOf<NavKey>(AlbumsKey), state.backStacks.getValue(AlbumsKey).toList())
    }

    @Test
    fun `replacing the current destination keeps what's under it`() {
        navigator.navigate(AlbumsKey)
        navigator.navigate(NowPlayingKey)

        navigator.replaceCurrent(AlbumDetailKey(albumId = 7))

        assertEquals(listOf(AlbumsKey, AlbumDetailKey(albumId = 7)), state.backStacks.getValue(AlbumsKey).toList())
    }

    @Test
    fun `replacing at a tab's root opens on top of it`() {
        navigator.navigate(AlbumsKey)

        navigator.replaceCurrent(AlbumDetailKey(albumId = 7))

        assertEquals(listOf(AlbumsKey, AlbumDetailKey(albumId = 7)), state.backStacks.getValue(AlbumsKey).toList())
    }

    @Test
    fun `back from another tab's root returns to the start tab`() {
        navigator.navigate(AlbumsKey)

        navigator.goBack()

        assertEquals(HomeKey, state.topLevelKey)
    }

    @Test
    fun `reordering the tabs changes where back goes, not the tab on screen`() {
        navigator.navigate(SongsKey)
        navigator.navigate(SettingsKey)

        shownKeys.value = listOf(AlbumsKey, HomeKey, SongsKey, ArtistsKey, PlaylistsKey)

        assertEquals(SongsKey, state.topLevelKey)
        assertEquals(SettingsKey, state.currentKey)
        assertEquals(listOf(AlbumsKey, SongsKey), state.stacksInUse)
        navigator.goBack()
        navigator.goBack()
        assertEquals(AlbumsKey, state.topLevelKey)
    }

    @Test
    fun `hiding the tab under Settings sends Back from Settings to the first shown tab`() {
        navigator.navigate(SongsKey)
        navigator.navigate(SettingsKey)

        shownKeys.value = listOf(HomeKey, AlbumsKey, ArtistsKey)
        navigator.goBack()

        assertEquals(HomeKey, state.topLevelKey)
        assertEquals(HomeKey, state.currentKey)
    }

    @Test
    fun `a hidden tab selected at its root moves to the first shown tab`() {
        navigator.navigate(PlaylistsKey)

        shownKeys.value = listOf(SongsKey, AlbumsKey)
        navigator.leaveHiddenTab()

        assertEquals(SongsKey, state.topLevelKey)
    }

    @Test
    fun `a shown tab stays selected`() {
        navigator.navigate(AlbumsKey)

        shownKeys.value = listOf(SongsKey, AlbumsKey)
        navigator.leaveHiddenTab()

        assertEquals(AlbumsKey, state.topLevelKey)
    }

    @Test
    fun `each tab keeps its own back stack`() {
        navigator.navigate(SoundLabKey)
        navigator.navigate(SongsKey)

        navigator.navigate(HomeKey)

        assertEquals(SoundLabKey, state.currentKey)
    }
}
