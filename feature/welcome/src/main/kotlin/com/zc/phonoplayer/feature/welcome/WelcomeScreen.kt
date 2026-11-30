package com.zc.phonoplayer.feature.welcome

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoButton
import com.zc.phonoplayer.core.designsystem.component.PhonoButtonSize
import com.zc.phonoplayer.core.designsystem.component.PhonoDisc
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscCenter
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscStyle
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme

/**
 * The Welcome screen, shown until the app may read the audio files on the
 * device. It asks for access; the app leaves it once access is granted.
 */
@Composable
public fun WelcomeRoute(modifier: Modifier = Modifier) {
    WelcomeRoute(viewModel = hiltViewModel(), modifier = modifier)
}

@Composable
internal fun WelcomeRoute(
    viewModel: WelcomeViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val canAskAgain = activity?.shouldShowRequestPermissionRationale(viewModel.permission) ?: false
        viewModel.onPermissionResult(granted = granted, canAskAgain = canAskAgain)
    }
    WelcomeScreen(
        uiState = uiState,
        onAllowAccessClick = { permissionLauncher.launch(viewModel.permission) },
        onOpenSettingsClick = { context.openAppSettings() },
        modifier = modifier,
    )
}

@Composable
internal fun WelcomeScreen(
    uiState: WelcomeUiState,
    onAllowAccessClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = PhonoTheme.spacing.extraLarge)
                    .padding(bottom = PhonoTheme.spacing.extraLarge),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    WelcomeRecord(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = RecordTopPadding, bottom = RecordBottomPadding),
                    )
                    WelcomeText(uiState = uiState)
                }
                WelcomeAction(
                    uiState = uiState,
                    onAllowAccessClick = onAllowAccessClick,
                    onOpenSettingsClick = onOpenSettingsClick,
                    modifier = Modifier.padding(top = PhonoTheme.spacing.extraLarge),
                )
            }
        }
    }
}

/** A spinning record with a brass label and a soft brass glow behind it. */
@Composable
private fun WelcomeRecord(modifier: Modifier = Modifier) {
    val glow = MaterialTheme.colorScheme.primary.copy(alpha = GLOW_ALPHA)
    Box(
        modifier = modifier.drawBehind {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glow, Color.Transparent),
                    center = center,
                    radius = size.minDimension * GLOW_REACH,
                ),
                radius = size.minDimension * GLOW_REACH,
            )
        },
    ) {
        PhonoDisc(
            art = null,
            contentDescription = null,
            modifier = Modifier
                .widthIn(max = RecordSize)
                .fillMaxWidth(),
            style = PhonoDiscStyle.Record(labelFraction = LABEL_FRACTION),
            spinning = true,
            center = PhonoDiscCenter.Spindle,
        ) {
            RecordLabelLettering()
        }
    }
}

@Composable
private fun WelcomeText(
    uiState: WelcomeUiState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large)) {
        Text(text = stringResource(R.string.welcome_headline), style = MaterialTheme.typography.displayLarge)
        Text(
            text = stringResource(R.string.welcome_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(PhonoIcons.Lock),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(LockIconSize),
            )
            Text(
                text = stringResource(R.string.welcome_privacy),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val refusal = when (uiState) {
            WelcomeUiState.CanRequest -> null
            WelcomeUiState.Denied -> R.string.welcome_denied
            WelcomeUiState.PermanentlyDenied -> R.string.welcome_permanently_denied
        }
        if (refusal != null) {
            Text(
                text = stringResource(refusal),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun WelcomeAction(
    uiState: WelcomeUiState,
    onAllowAccessClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState == WelcomeUiState.PermanentlyDenied) {
        PhonoButton(
            text = stringResource(R.string.welcome_open_settings),
            onClick = onOpenSettingsClick,
            modifier = modifier.fillMaxWidth(),
            icon = painterResource(PhonoIcons.Settings),
            size = PhonoButtonSize.Large,
        )
    } else {
        PhonoButton(
            text = stringResource(R.string.welcome_allow_access),
            onClick = onAllowAccessClick,
            modifier = modifier.fillMaxWidth(),
            icon = painterResource(PhonoIcons.Songs),
            size = PhonoButtonSize.Large,
        )
    }
}

/** Opens this app's page in system Settings, where its permissions can be changed. */
private fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)),
    )
}

private val RecordSize = 324.dp
private val RecordTopPadding = 48.dp
private val RecordBottomPadding = 56.dp
private val LockIconSize = 18.dp

/** The brass label is 38 % of the record, as on the canvas. */
private const val LABEL_FRACTION = 0.38f
private const val GLOW_ALPHA = 0.2f

/** The glow's radius as a fraction of the record's diameter. */
private const val GLOW_REACH = 0.71f

@PreviewLightDark
@Composable
private fun WelcomeScreenPreview() {
    PhonoplayerTheme {
        WelcomeScreen(uiState = WelcomeUiState.CanRequest, onAllowAccessClick = {}, onOpenSettingsClick = {})
    }
}

@PreviewLightDark
@Composable
private fun WelcomeScreenPermanentlyDeniedPreview() {
    PhonoplayerTheme {
        WelcomeScreen(uiState = WelcomeUiState.PermanentlyDenied, onAllowAccessClick = {}, onOpenSettingsClick = {})
    }
}
