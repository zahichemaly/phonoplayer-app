package com.zc.phonoplayer.feature.settings

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoPageHeader
import com.zc.phonoplayer.core.designsystem.component.PhonoSegmentedControl
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.ThemeMode
import com.zc.phonoplayer.feature.settings.components.SettingsDivider
import com.zc.phonoplayer.feature.settings.components.SettingsGroup
import com.zc.phonoplayer.feature.settings.components.SettingsLinkRow
import com.zc.phonoplayer.feature.settings.components.SettingsRow
import com.zc.phonoplayer.feature.settings.components.SettingsSwitchRow
import com.zc.phonoplayer.feature.settings.tabs.ManageTabsDialog

@Composable
internal fun SettingsRoute(
    onBackClick: () -> Unit,
    onSoundLabClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        uiState = uiState,
        appVersion = rememberAppVersion(),
        onBackClick = onBackClick,
        onOnlyMusicChange = viewModel::onOnlyMusicChange,
        onThemeModeChange = viewModel::onThemeModeChange,
        onTabsChange = viewModel::onTabsChange,
        onSoundLabClick = onSoundLabClick,
        modifier = modifier,
    )
}

/**
 * Settings: Back and the title in a header that stays put, then Library
 * (Only show music), Appearance (Theme, Manage tabs) and Sound (the Sound
 * lab), with the app's name and version at the bottom. Like the designed
 * screen, it has no floating bars.
 *
 * @param appVersion the footer: "Phonoplayer 1.0.0".
 */
@Suppress("LongParameterList")
@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    appVersion: String,
    onBackClick: () -> Unit,
    onOnlyMusicChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onTabsChange: (order: List<NavigationTab>, hidden: Set<NavigationTab>) -> Unit,
    onSoundLabClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var managingTabs by rememberSaveable { mutableStateOf(false) }
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            PhonoPageHeader(title = stringResource(R.string.settings_title), onBackClick = onBackClick)
            if (uiState is SettingsUiState.Ready) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                        )
                        .padding(horizontal = PhonoTheme.spacing.gutter),
                ) {
                    SettingsGroups(
                        state = uiState,
                        onOnlyMusicChange = onOnlyMusicChange,
                        onThemeModeChange = onThemeModeChange,
                        onManageTabsClick = { managingTabs = true },
                        onSoundLabClick = onSoundLabClick,
                    )
                    Footer(appVersion = appVersion)
                }
                if (managingTabs) {
                    ManageTabsDialog(
                        order = uiState.tabOrder,
                        hidden = uiState.hiddenTabs,
                        onDismiss = { managingTabs = false },
                        onSave = { order, hidden ->
                            managingTabs = false
                            onTabsChange(order, hidden)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsGroups(
    state: SettingsUiState.Ready,
    onOnlyMusicChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onManageTabsClick: () -> Unit,
    onSoundLabClick: () -> Unit,
) {
    SettingsGroup(title = stringResource(R.string.settings_section_library)) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_only_music),
            description = stringResource(R.string.settings_only_music_description),
            checked = state.onlyMusic,
            onCheckedChange = onOnlyMusicChange,
        )
    }
    SettingsGroup(title = stringResource(R.string.settings_section_appearance)) {
        SettingsRow(title = stringResource(R.string.settings_theme)) {
            PhonoSegmentedControl(
                options = ThemeMode.entries.map { it.label() },
                selectedIndex = ThemeMode.entries.indexOf(state.themeMode),
                onSelect = { index -> onThemeModeChange(ThemeMode.entries[index]) },
            )
        }
        SettingsDivider()
        SettingsLinkRow(
            title = stringResource(R.string.settings_manage_tabs),
            description = stringResource(R.string.settings_manage_tabs_description),
            onClick = onManageTabsClick,
        )
    }
    SettingsGroup(title = stringResource(R.string.settings_section_sound)) {
        SettingsLinkRow(
            title = stringResource(R.string.settings_sound_lab),
            description = stringResource(R.string.settings_sound_lab_description),
            onClick = onSoundLabClick,
        )
    }
}

/** The app's name and version, quiet and centered under the last group. */
@Composable
private fun Footer(
    appVersion: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = appVersion,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = FooterGap, bottom = PhonoTheme.spacing.large),
        style = MaterialTheme.typography.bodySmall,
        color = PhonoTheme.colors.textTertiary,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun ThemeMode.label(): String = stringResource(
    when (this) {
        ThemeMode.System -> R.string.settings_theme_system
        ThemeMode.Light -> R.string.settings_theme_light
        ThemeMode.Dark -> R.string.settings_theme_dark
    },
)

/** "Phonoplayer 1.0.0", or "Phonoplayer Dev 1.0.0-dev" for the development build. */
@Composable
private fun rememberAppVersion(): String {
    val context = LocalContext.current
    val name = remember(context) { context.applicationInfo.loadLabel(context.packageManager).toString() }
    val version = remember(context) { context.versionName() }
    return stringResource(R.string.settings_version, name, version)
}

private fun Context.versionName(): String {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
    }
    return info.versionName.orEmpty()
}

private val FooterGap = 32.dp

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    PhonoplayerTheme {
        SettingsScreen(
            uiState = SettingsUiState.Ready(
                onlyMusic = true,
                themeMode = ThemeMode.System,
                tabOrder = NavigationTab.entries,
            ),
            appVersion = "Phonoplayer 1.0.0",
            onBackClick = {},
            onOnlyMusicChange = {},
            onThemeModeChange = {},
            onTabsChange = { _, _ -> },
            onSoundLabClick = {},
        )
    }
}
