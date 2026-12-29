package com.example.pmp_phoneside.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.PlaylistCatalog
import com.example.pmp_phoneside.player.playbackMode
import com.example.pmp_phoneside.player.togglePlayback
import com.example.pmp_phoneside.ui.formatDuration

@Composable
internal fun PlayerScreen(player: Player, catalog: PlaylistCatalog, onBack: () -> Unit) {
    val state = rememberPlayerState(player)
    Scaffold(containerColor = Color.Transparent) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.now_playing), style = MaterialTheme.typography.headlineMedium)
            Text(
                state.title.ifBlank { stringResource(R.string.no_selection) },
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                stringResource(R.string.queue_info, state.source(catalog), state.index + 1, state.count),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (state.failed) {
                Text(stringResource(R.string.playback_failed), color = MaterialTheme.colorScheme.error)
            }
            SeekBar(state, onSeek = player::seekTo)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = player::seekToPreviousMediaItem, enabled = state.hasPrevious) {
                    Text(stringResource(R.string.previous))
                }
                Button(onClick = player::togglePlayback) {
                    Text(stringResource(if (state.canPause) R.string.pause else R.string.play))
                }
                Button(onClick = player::seekToNextMediaItem, enabled = state.hasNext) {
                    Text(stringResource(R.string.next))
                }
            }
            Button(onClick = { player.playbackMode = state.mode.next() }) {
                Text(stringResource(R.string.switch_mode, stringResource(state.mode.label)))
            }
            Button(onClick = onBack) { Text(stringResource(R.string.back_to_list)) }
        }
    }
}

/** 拖动期间优先显示预览位置，松手只发一次 seek，切歌丢弃旧预览。 */
@Composable
private fun SeekBar(state: PlayerUiState, onSeek: (Long) -> Unit) {
    var preview by remember(state.id) { mutableStateOf<Float?>(null) }
    val position = preview?.toLong() ?: state.position
    Column {
        Slider(
            value = position.toFloat(),
            onValueChange = { preview = it },
            onValueChangeFinished = {
                preview?.let { onSeek(it.toLong()) }
                preview = null
            },
            enabled = state.duration > 0,
            valueRange = 0f..state.duration.coerceAtLeast(1).toFloat()
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatDuration(position))
            Text(formatDuration(state.duration))
        }
    }
}
