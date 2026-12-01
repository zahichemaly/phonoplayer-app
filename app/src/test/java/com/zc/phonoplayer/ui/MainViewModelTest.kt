package com.zc.phonoplayer.ui

import app.cash.turbine.test
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.ThemeMode
import com.zc.phonoplayer.core.testing.permission.FakeAudioPermission
import com.zc.phonoplayer.core.testing.repository.FakeUserPreferencesRepository
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val preferences = FakeUserPreferencesRepository()

    private fun viewModel(audioPermission: FakeAudioPermission) = MainViewModel(audioPermission, preferences)

    @Test
    fun `opens the library straight away when access is granted`() {
        val viewModel = viewModel(FakeAudioPermission(granted = true))

        assertEquals(MainUiState.Ready, viewModel.uiState.value)
    }

    @Test
    fun `shows Welcome when access isn't granted`() {
        val viewModel = viewModel(FakeAudioPermission(granted = false))

        assertEquals(MainUiState.NeedsAudioAccess, viewModel.uiState.value)
    }

    @Test
    fun `leaves Welcome once access is granted`() = runTest {
        val audioPermission = FakeAudioPermission(granted = false)
        val viewModel = viewModel(audioPermission)

        viewModel.uiState.test {
            assertEquals(MainUiState.NeedsAudioAccess, awaitItem())

            audioPermission.setGranted(true)

            assertEquals(MainUiState.Ready, awaitItem())
        }
    }

    @Test
    fun `checks access again on every resume`() {
        val audioPermission = FakeAudioPermission(granted = false)
        val viewModel = viewModel(audioPermission)

        viewModel.onResume()
        viewModel.onResume()

        assertEquals(2, audioPermission.refreshCount)
    }

    @Test
    fun `gives the saved theme and shown tabs once they're read`() = runTest {
        preferences.setThemeMode(ThemeMode.Dark)
        preferences.setTabs(listOf(NavigationTab.Songs), hidden = setOf(NavigationTab.Home))
        val viewModel = viewModel(FakeAudioPermission(granted = true))
        assertNull(viewModel.appSettings.value)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.appSettings.collect {} }

        assertEquals(
            AppSettings(
                themeMode = ThemeMode.Dark,
                tabs = listOf(
                    NavigationTab.Songs,
                    NavigationTab.Albums,
                    NavigationTab.Artists,
                    NavigationTab.Playlists,
                ),
            ),
            viewModel.appSettings.value,
        )
    }
}
