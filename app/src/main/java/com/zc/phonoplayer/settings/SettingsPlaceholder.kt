package com.zc.phonoplayer.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.zc.phonoplayer.R
import com.zc.phonoplayer.core.designsystem.component.PhonoIconButton
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme

/**
 * Settings, empty until the settings are built (PLAN.md item 1): Back and
 * the title. Like the designed screen, it has no floating bars.
 */
@Composable
internal fun SettingsPlaceholder(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = PhonoTheme.spacing.gutter, vertical = PhonoTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
        ) {
            PhonoIconButton(
                icon = painterResource(PhonoIcons.Back),
                contentDescription = stringResource(R.string.settings_back),
                onClick = onBackClick,
            )
            Text(
                text = stringResource(R.string.settings_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.displayLarge,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsPlaceholderPreview() {
    PhonoplayerTheme {
        SettingsPlaceholder(onBackClick = {})
    }
}
