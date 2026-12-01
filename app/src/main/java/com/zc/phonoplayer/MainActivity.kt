package com.zc.phonoplayer

import android.app.UiModeManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.ThemeMode
import com.zc.phonoplayer.ui.MainViewModel
import com.zc.phonoplayer.ui.PhonoApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings by viewModel.appSettings.collectAsStateWithLifecycle()
            val darkTheme = settings?.themeMode.isDark()
            SystemBarsEffect(darkTheme)
            ApplicationNightModeEffect(settings?.themeMode)
            PhonoplayerTheme(darkTheme = darkTheme) {
                // Only the background for the moment the saved settings take to read.
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    settings?.let { PhonoApp(tabOrder = it.tabOrder) }
                }
            }
        }
    }

    /**
     * Both system bars are transparent, with icons that follow the app's
     * theme. The navigation bar gets no system contrast scrim (a gray band
     * with three-button navigation): the app's bottom scrims turn solid
     * Background behind it (the floating bars, Queue).
     */
    @Composable
    private fun SystemBarsEffect(darkTheme: Boolean) {
        DisposableEffect(darkTheme) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                navigationBarStyle = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                },
            )
            onDispose {}
        }
    }

    /**
     * Tells Android 12+ the app's own theme, so the launch screen and system
     * dialogs match it from the next launch. System clears the override.
     */
    @Composable
    private fun ApplicationNightModeEffect(themeMode: ThemeMode?) {
        LaunchedEffect(themeMode) {
            if (themeMode != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(UiModeManager::class.java).setApplicationNightMode(
                    when (themeMode) {
                        ThemeMode.System -> UiModeManager.MODE_NIGHT_AUTO
                        ThemeMode.Light -> UiModeManager.MODE_NIGHT_NO
                        ThemeMode.Dark -> UiModeManager.MODE_NIGHT_YES
                    },
                )
            }
        }
    }
}

/** Whether the app is dark: the system's setting until the saved theme is read, and for System. */
@Composable
private fun ThemeMode?.isDark(): Boolean = when (this) {
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
    ThemeMode.System, null -> isSystemInDarkTheme()
}
