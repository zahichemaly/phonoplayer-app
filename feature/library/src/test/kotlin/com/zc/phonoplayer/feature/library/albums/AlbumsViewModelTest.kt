package com.zc.phonoplayer.feature.library.albums

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.testing.data.testAlbum
import com.zc.phonoplayer.core.testing.repository.FakeLibraryRepository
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
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class AlbumsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeLibraryRepository()

    private val older = testAlbum(
        id = 1,
        title = "Lunar Bloom",
        artist = "Nova Reyes",
        dateAdded = Instant.ofEpochSecond(100),
    )
    private val newer = testAlbum(
        id = 2,
        title = "Copper Hours",
        artist = "The Arcadians",
        dateAdded = Instant.ofEpochSecond(200),
    )

    @Test
    fun `is loading until the library emits`() = runTest {
        val viewModel = AlbumsViewModel(repository, SavedStateHandle())

        viewModel.uiState.test {
            assertEquals(AlbumsUiState.Loading, awaitItem())

            repository.sendAlbums(listOf(older, newer))

            assertEquals(AlbumsUiState.Success(listOf(newer, older), SortOrder.RecentlyAdded), awaitItem())
        }
    }

    @Test
    fun `changing the sort order sorts the albums again`() = runTest {
        val viewModel = AlbumsViewModel(repository, SavedStateHandle())
        collect(viewModel)
        repository.sendAlbums(listOf(older, newer))

        viewModel.onSortOrderChange(SortOrder.Artist)

        assertEquals(AlbumsUiState.Success(listOf(older, newer), SortOrder.Artist), viewModel.uiState.value)
    }

    @Test
    fun `starts from the saved sort order`() = runTest {
        val viewModel = AlbumsViewModel(repository, SavedStateHandle(mapOf("sortOrder" to SortOrder.Title)))
        collect(viewModel)

        repository.sendAlbums(listOf(older, newer))

        assertEquals(AlbumsUiState.Success(listOf(newer, older), SortOrder.Title), viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the library can't be read`() = runTest {
        val viewModel = AlbumsViewModel(FailingLibraryRepository(), SavedStateHandle())
        collect(viewModel)

        assertEquals(AlbumsUiState.Error, viewModel.uiState.value)
    }

    private fun TestScope.collect(viewModel: AlbumsViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }
}
