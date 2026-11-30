package com.zc.phonoplayer.feature.library.artists

import app.cash.turbine.test
import com.zc.phonoplayer.core.testing.data.testArtist
import com.zc.phonoplayer.core.testing.repository.FakeLibraryRepository
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import com.zc.phonoplayer.feature.library.FailingLibraryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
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

    @Test
    fun `shows the artists once the library emits`() = runTest {
        val viewModel = ArtistsViewModel(repository)
        val artists = listOf(testArtist(id = 1, name = "Juniper Lane"), testArtist(id = 2, name = "Mira Okafor"))

        viewModel.uiState.test {
            assertEquals(ArtistsUiState.Loading, awaitItem())

            repository.sendArtists(artists)

            assertEquals(ArtistsUiState.Success(artists), awaitItem())
        }
    }

    @Test
    fun `follows changes to the library`() = runTest {
        val viewModel = ArtistsViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        repository.sendArtists(listOf(testArtist(id = 1)))

        repository.sendArtists(emptyList())

        assertEquals(ArtistsUiState.Success(emptyList()), viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the library can't be read`() = runTest {
        val viewModel = ArtistsViewModel(FailingLibraryRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(ArtistsUiState.Error, viewModel.uiState.value)
    }
}
