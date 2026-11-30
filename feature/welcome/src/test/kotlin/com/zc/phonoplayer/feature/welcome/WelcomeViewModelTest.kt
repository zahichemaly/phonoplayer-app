package com.zc.phonoplayer.feature.welcome

import androidx.lifecycle.SavedStateHandle
import com.zc.phonoplayer.core.testing.permission.FakeAudioPermission
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class WelcomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val audioPermission = FakeAudioPermission(granted = false)
    private val viewModel = WelcomeViewModel(audioPermission, SavedStateHandle())

    @Test
    fun `requests the device's audio permission`() {
        assertEquals(audioPermission.name, viewModel.permission)
    }

    @Test
    fun `starts ready to request access`() {
        assertEquals(WelcomeUiState.CanRequest, viewModel.uiState.value)
    }

    @Test
    fun `a granted request checks the permission again`() {
        viewModel.onPermissionResult(granted = true, canAskAgain = false)

        assertEquals(1, audioPermission.refreshCount)
        assertEquals(WelcomeUiState.CanRequest, viewModel.uiState.value)
    }

    @Test
    fun `a refusal the system can ask about again explains why access is needed`() {
        viewModel.onPermissionResult(granted = false, canAskAgain = true)

        assertEquals(WelcomeUiState.Denied, viewModel.uiState.value)
        assertEquals(1, audioPermission.refreshCount)
    }

    @Test
    fun `a refusal for good leads to the app's settings`() {
        viewModel.onPermissionResult(granted = false, canAskAgain = false)

        assertEquals(WelcomeUiState.PermanentlyDenied, viewModel.uiState.value)
    }

    @Test
    fun `asking again after a refusal can still end in a refusal for good`() {
        viewModel.onPermissionResult(granted = false, canAskAgain = true)

        viewModel.onPermissionResult(granted = false, canAskAgain = false)

        assertEquals(WelcomeUiState.PermanentlyDenied, viewModel.uiState.value)
        assertEquals(2, audioPermission.refreshCount)
    }

    @Test
    fun `restores the refusal from saved state`() {
        val restored = WelcomeViewModel(
            audioPermission,
            SavedStateHandle(mapOf("uiState" to WelcomeUiState.PermanentlyDenied)),
        )

        assertEquals(WelcomeUiState.PermanentlyDenied, restored.uiState.value)
    }
}
