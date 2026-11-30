package com.zc.phonoplayer.feature.library.songs

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.testing.data.testSong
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
class SongsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeLibraryRepository()

    private val older = testSong(id = 1, title = "Northbound", dateAdded = Instant.ofEpochSecond(100))
    private val newer = testSong(id = 2, title = "Coastline", dateAdded = Instant.ofEpochSecond(200))

    @Test
    fun `is loading until the library emits`() = runTest {
        val viewModel = SongsViewModel(repository, SavedStateHandle())

        viewModel.uiState.test {
            assertEquals(SongsUiState.Loading, awaitItem())

            repository.sendSongs(listOf(older, newer))

            assertEquals(SongsUiState.Success(listOf(newer, older), SortOrder.RecentlyAdded), awaitItem())
        }
    }

    @Test
    fun `lists songs newest first by default`() = runTest {
        val viewModel = SongsViewModel(repository, SavedStateHandle())
        collect(viewModel)

        repository.sendSongs(listOf(older, newer))

        assertEquals(SongsUiState.Success(listOf(newer, older), SortOrder.RecentlyAdded), viewModel.uiState.value)
    }

    @Test
    fun `changing the sort order sorts the songs again`() = runTest {
        val viewModel = SongsViewModel(repository, SavedStateHandle())
        collect(viewModel)
        repository.sendSongs(listOf(older, newer))

        viewModel.onSortOrderChange(SortOrder.Title)

        assertEquals(SongsUiState.Success(listOf(newer, older), SortOrder.Title), viewModel.uiState.value)
    }

    @Test
    fun `keeps the sort order in saved state`() = runTest {
        val savedState = SavedStateHandle()
        SongsViewModel(repository, savedState).onSortOrderChange(SortOrder.Title)

        val restored = SongsViewModel(repository, SavedStateHandle(savedState.keys().associateWith { savedState[it] }))
        collect(restored)
        repository.sendSongs(listOf(older, newer))

        assertEquals(SongsUiState.Success(listOf(newer, older), SortOrder.Title), restored.uiState.value)
    }

    @Test
    fun `an empty library is a success with no songs`() = runTest {
        val viewModel = SongsViewModel(repository, SavedStateHandle())
        collect(viewModel)

        repository.sendSongs(emptyList())

        assertEquals(SongsUiState.Success(emptyList(), SortOrder.RecentlyAdded), viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the library can't be read`() = runTest {
        val viewModel = SongsViewModel(FailingLibraryRepository(), SavedStateHandle())
        collect(viewModel)

        assertEquals(SongsUiState.Error, viewModel.uiState.value)
    }

    private fun TestScope.collect(viewModel: SongsViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }
}
