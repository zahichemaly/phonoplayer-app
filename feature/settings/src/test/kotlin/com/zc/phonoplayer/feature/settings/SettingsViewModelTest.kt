package com.zc.phonoplayer.feature.settings

import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.ThemeMode
import com.zc.phonoplayer.core.testing.repository.FakeUserPreferencesRepository
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val preferences = FakeUserPreferencesRepository()

    @Test
    fun `is loading until it's collected, then shows the saved settings`() = runTest {
        val viewModel = SettingsViewModel(preferences)
        assertEquals(SettingsUiState.Loading, viewModel.uiState.value)

        collect(viewModel)

        assertEquals(
            SettingsUiState.Ready(onlyMusic = true, themeMode = ThemeMode.System, tabOrder = NavigationTab.entries),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `saves each change`() = runTest {
        val viewModel = SettingsViewModel(preferences)
        collect(viewModel)

        viewModel.onOnlyMusicChange(false)
        viewModel.onThemeModeChange(ThemeMode.Dark)
        viewModel.onTabsChange(listOf(NavigationTab.Albums, NavigationTab.Home), setOf(NavigationTab.Playlists))

        val expectedOrder = listOf(
            NavigationTab.Albums,
            NavigationTab.Home,
            NavigationTab.Songs,
            NavigationTab.Artists,
            NavigationTab.Playlists,
        )
        assertEquals(
            SettingsUiState.Ready(
                onlyMusic = false,
                themeMode = ThemeMode.Dark,
                tabOrder = expectedOrder,
                hiddenTabs = setOf(NavigationTab.Playlists),
            ),
            viewModel.uiState.value,
        )
        assertEquals(expectedOrder, preferences.userPreferences.value.tabOrder)
    }

    private fun TestScope.collect(viewModel: SettingsViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }
}
