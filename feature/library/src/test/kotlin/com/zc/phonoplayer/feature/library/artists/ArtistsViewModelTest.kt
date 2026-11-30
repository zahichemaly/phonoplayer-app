package com.zc.phonoplayer.feature.library.artists

import app.cash.turbine.test
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.UserPreferences
import com.zc.phonoplayer.core.testing.data.testArtist
import com.zc.phonoplayer.core.testing.repository.FakeLibraryRepository
import com.zc.phonoplayer.core.testing.repository.FakeUserPreferencesRepository
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import com.zc.phonoplayer.feature.library.FailingLibraryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArtistsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeLibraryRepository()
    private val preferences = FakeUserPreferencesRepository()
    private val mira = testArtist(id = 1, name = "Mira Okafor", songCount = 4)
    private val juniper = testArtist(id = 2, name = "Juniper Lane", songCount = 12)

    @Test
    fun `shows the artists A to Z once the library emits`() = runTest {
        val viewModel = ArtistsViewModel(repository, preferences)

        viewModel.uiState.test {
            assertEquals(ArtistsUiState.Loading, awaitItem())

            repository.sendArtists(listOf(mira, juniper))

            assertEquals(ArtistsUiState.Success(listOf(juniper, mira), ArtistSortOrder.Name), awaitItem())
        }
    }

    @Test
    fun `changing the sort order sorts the artists again`() = runTest {
        val viewModel = ArtistsViewModel(repository, preferences)
        collect(viewModel)
        repository.sendArtists(listOf(mira, juniper))

        viewModel.onSortOrderChange(ArtistSortOrder.MostSongs)

        assertEquals(
            ArtistsUiState.Success(listOf(juniper, mira), ArtistSortOrder.MostSongs),
            viewModel.uiState.value,
        )
        assertEquals(ArtistSortOrder.MostSongs, preferences.userPreferences.value.artistsSortOrder)
    }

    @Test
    fun `starts from the saved sort order`() = runTest {
        val saved = FakeUserPreferencesRepository(UserPreferences(artistsSortOrder = ArtistSortOrder.RecentlyAdded))
        val viewModel = ArtistsViewModel(repository, saved)
        collect(viewModel)

        repository.sendArtists(listOf(mira))

        assertEquals(ArtistsUiState.Success(listOf(mira), ArtistSortOrder.RecentlyAdded), viewModel.uiState.value)
    }

    @Test
    fun `follows changes to the library`() = runTest {
        val viewModel = ArtistsViewModel(repository, preferences)
        collect(viewModel)
        repository.sendArtists(listOf(mira))

        repository.sendArtists(emptyList())

        assertEquals(ArtistsUiState.Success(emptyList(), ArtistSortOrder.Name), viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the library can't be read`() = runTest {
        val viewModel = ArtistsViewModel(FailingLibraryRepository(), preferences)
        collect(viewModel)

        assertEquals(ArtistsUiState.Error, viewModel.uiState.value)
    }

    private fun TestScope.collect(viewModel: ArtistsViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }
}
