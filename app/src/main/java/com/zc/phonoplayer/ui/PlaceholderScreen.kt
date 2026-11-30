package com.zc.phonoplayer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/** A tab that isn't built yet: its title, a line about what's coming, and an optional action. */
@Composable
internal fun PlaceholderScreen(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    headerActions: @Composable () -> Unit = {},
    action: (@Composable () -> Unit)? = null,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = PhonoTheme.spacing.gutter, vertical = PhonoTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.displayLarge,
                )
                headerActions()
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            action?.invoke()
        }
    }
}
