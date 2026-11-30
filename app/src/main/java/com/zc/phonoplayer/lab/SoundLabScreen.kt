package com.zc.phonoplayer.lab

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zc.phonoplayer.R
import kotlinx.coroutines.delay
import kotlin.math.abs

/** Prototype screen for tuning the gramophone sound on real music. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundLabScreen(vm: SoundLabViewModel = viewModel()) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        vm.addTracks(uris)
    }
    val snackbar = remember { SnackbarHostState() }
    vm.error?.let { message ->
        LaunchedEffect(message) {
            snackbar.showSnackbar(message)
            vm.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Phonoplayer")
                        Text("Sound lab", style = MaterialTheme.typography.labelMedium)
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { NowPlayingCard(vm) }
            item { EffectCard(vm) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tracks", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    FilledTonalButton(onClick = { picker.launch(arrayOf("audio/*")) }) {
                        Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add tracks")
                    }
                }
            }
            if (vm.tracks.isEmpty()) {
                item {
                    Text(
                        "Pick about 10 songs across genres (jazz, vocals, rock, hip-hop, EDM) " +
                            "and switch the effect on and off while they play.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            itemsIndexed(vm.tracks) { index, track ->
                val current = index == vm.currentIndex
                ListItem(
                    onClick = { vm.play(index) },
                    leadingContent = {
                        if (current) {
                            Icon(painterResource(R.drawable.ic_play), contentDescription = "Current track")
                        } else {
                            Text("${index + 1}", style = MaterialTheme.typography.labelLarge)
                        }
                    },
                ) {
                    Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun NowPlayingCard(vm: SoundLabViewModel) {
    var positionMs by remember { mutableLongStateOf(0L) }
    var dragMs by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(vm.isPlaying, vm.currentIndex) {
        while (true) {
            positionMs = vm.player.currentPosition
            if (!vm.isPlaying) break
            delay(250)
        }
    }

    val duration = vm.durationMs.toFloat()
    val title = vm.tracks.getOrNull(vm.currentIndex)?.title ?: "Nothing playing"

    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val seek = remember(duration) { SliderState(trackRange = 0f..maxOf(duration, 1f)) }
            seek.value = dragMs ?: positionMs.toFloat().coerceIn(0f, maxOf(duration, 1f))
            Slider(
                state = seek,
                onValueChange = {
                    dragMs = it
                    seek.value = it
                },
                onValueChangeFinished = {
                    dragMs?.let {
                        vm.seekTo(it.toLong())
                        positionMs = it.toLong()
                    }
                    dragMs = null
                },
                enabled = duration > 0f,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(dragMs?.toLong() ?: positionMs), style = MaterialTheme.typography.labelMedium)
                Text(formatTime(vm.durationMs), style = MaterialTheme.typography.labelMedium)
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val hasTracks = vm.tracks.isNotEmpty()
                IconButton(onClick = vm::previous, enabled = hasTracks) {
                    Icon(painterResource(R.drawable.ic_skip_previous), contentDescription = "Previous")
                }
                Spacer(Modifier.width(16.dp))
                FilledIconButton(onClick = vm::togglePlayPause, enabled = hasTracks, modifier = Modifier.size(56.dp)) {
                    Icon(
                        painterResource(if (vm.isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                        contentDescription = if (vm.isPlaying) "Pause" else "Play",
                    )
                }
                Spacer(Modifier.width(16.dp))
                IconButton(onClick = vm::next, enabled = hasTracks) {
                    Icon(painterResource(R.drawable.ic_skip_next), contentDescription = "Next")
                }
            }
        }
    }
}

@Composable
private fun EffectCard(vm: SoundLabViewModel) {
    val p = vm.params
    var showStages by rememberSaveable { mutableStateOf(false) }

    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Gramophone", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (p.enabled) "On. Switch off to hear the original." else "Off. Playing the original.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = p.enabled, onCheckedChange = { on -> vm.updateParams { it.copy(enabled = on) } })
            }

            Spacer(Modifier.size(8.dp))
            AmountSlider("Intensity", p.intensity) { v -> vm.updateParams { it.copy(intensity = v) } }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Loudness match", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Keeps on and off at the same loudness, for a fair comparison",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = p.loudnessMatch,
                    onCheckedChange = { on -> vm.updateParams { it.copy(loudnessMatch = on) } },
                )
            }

            Spacer(Modifier.size(8.dp))
            Text("Disc speed", style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((rpm, label) in RPM_OPTIONS) {
                    FilterChip(
                        selected = abs(p.rpm - rpm) < 0.5f,
                        onClick = { vm.updateParams { it.copy(rpm = rpm) } },
                        label = { Text("$label rpm") },
                    )
                }
            }

            TextButton(onClick = { showStages = !showStages }) {
                Text(if (showStages) "Hide stages" else "Tune stages")
            }
            if (showStages) {
                AmountSlider("Bandwidth", p.tone, "Narrows the sound to the horn's range") { v ->
                    vm.updateParams { it.copy(tone = v) }
                }
                AmountSlider("Horn", p.horn, "Mid-range resonances of the horn and soundbox") { v ->
                    vm.updateParams { it.copy(horn = v) }
                }
                AmountSlider("Distortion", p.drive, "Needle and soundbox saturation") { v ->
                    vm.updateParams { it.copy(drive = v) }
                }
                AmountSlider("Wow & flutter", p.wow, "Pitch wobble from an off-centre disc and spring motor") { v ->
                    vm.updateParams { it.copy(wow = v) }
                }
                AmountSlider("Surface hiss", p.hiss) { v -> vm.updateParams { it.copy(hiss = v) } }
                AmountSlider("Crackle & pops", p.crackle, "Includes a scratch that ticks once per turn") { v ->
                    vm.updateParams { it.copy(crackle = v) }
                }
                AmountSlider("Mono", p.mono, "Acoustic records were mono") { v -> vm.updateParams { it.copy(mono = v) } }
                TextButton(onClick = vm::resetParams) { Text("Reset to defaults") }
            }
        }
    }
}

@Composable
private fun AmountSlider(label: String, value: Float, hint: String? = null, onChange: (Float) -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
        }
        if (hint != null) {
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val state = remember { SliderState() }
        state.value = value
        Slider(
            state = state,
            onValueChange = {
                state.value = it
                onChange(it)
            },
        )
    }
}

private val RPM_OPTIONS = listOf(78f to "78", 45f to "45", 33.33f to "33⅓")

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}
