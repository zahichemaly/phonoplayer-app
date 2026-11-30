package com.zc.phonoplayer.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.feature.library.navigation.AlbumsKey
import com.zc.phonoplayer.feature.library.navigation.SongsKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigatorTest {
    private val state = NavigationState(
        startKey = HomeKey,
        topLevelKey = mutableStateOf<NavKey>(HomeKey),
        backStacks = TopLevelDestination.keys.associateWith { NavBackStack(it) },
    )
    private val navigator = Navigator(state)

    @Test
    fun `starts at the root of the start tab`() {
        assertEquals(HomeKey, state.currentKey)
        assertTrue(state.isAtTopLevel)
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
    fun `other destinations open on top of the current tab and hide the bars`() {
        navigator.navigate(SoundLabKey)

        assertEquals(HomeKey, state.topLevelKey)
        assertEquals(SoundLabKey, state.currentKey)
        assertFalse(state.isAtTopLevel)
    }

    @Test
    fun `back closes a destination opened on top of a tab`() {
        navigator.navigate(SoundLabKey)

        navigator.goBack()

        assertEquals(HomeKey, state.currentKey)
        assertTrue(state.isAtTopLevel)
    }

    @Test
    fun `back from another tab's root returns to the start tab`() {
        navigator.navigate(AlbumsKey)

        navigator.goBack()

        assertEquals(HomeKey, state.topLevelKey)
    }

    @Test
    fun `each tab keeps its own back stack`() {
        navigator.navigate(SoundLabKey)
        navigator.navigate(SongsKey)

        navigator.navigate(HomeKey)

        assertEquals(SoundLabKey, state.currentKey)
    }
}
