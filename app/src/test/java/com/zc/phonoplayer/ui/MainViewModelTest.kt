package com.zc.phonoplayer.ui

import app.cash.turbine.test
import com.zc.phonoplayer.core.testing.permission.FakeAudioPermission
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `opens the library straight away when access is granted`() {
        val viewModel = MainViewModel(FakeAudioPermission(granted = true))

        assertEquals(MainUiState.Ready, viewModel.uiState.value)
    }

    @Test
    fun `shows Welcome when access isn't granted`() {
        val viewModel = MainViewModel(FakeAudioPermission(granted = false))

        assertEquals(MainUiState.NeedsAudioAccess, viewModel.uiState.value)
    }

    @Test
    fun `leaves Welcome once access is granted`() = runTest {
        val audioPermission = FakeAudioPermission(granted = false)
        val viewModel = MainViewModel(audioPermission)

        viewModel.uiState.test {
            assertEquals(MainUiState.NeedsAudioAccess, awaitItem())

            audioPermission.setGranted(true)

            assertEquals(MainUiState.Ready, awaitItem())
        }
    }

    @Test
    fun `checks access again on every resume`() {
        val audioPermission = FakeAudioPermission(granted = false)
        val viewModel = MainViewModel(audioPermission)

        viewModel.onResume()
        viewModel.onResume()

        assertEquals(2, audioPermission.refreshCount)
    }
}
