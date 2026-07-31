package com.example.pmp_phoneside.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pmp_phoneside.player.PlayerUiState
import com.example.pmp_phoneside.ui.list.formatDuration

@Composable
fun PlayerScreen(
    uiState: PlayerUiState,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onSeekFinished: (Long) -> Unit,
    onBackToListClick: () -> Unit
) {
    var sliderPosition by remember(uiState.currentPosition) {
        mutableFloatStateOf(uiState.currentPosition.toFloat())
    }
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "正在播放",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = uiState.currentSongName.ifBlank { "未选择歌曲" },
                style = MaterialTheme.typography.titleLarge
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = sliderPosition,
                    onValueChange = { sliderPosition = it },
                    onValueChangeFinished = { onSeekFinished(sliderPosition.toLong()) },
                    valueRange = 0f..uiState.duration.coerceAtLeast(1L).toFloat()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatDuration(uiState.currentPosition))
                    Text(formatDuration(uiState.duration))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPreviousClick,
                    enabled = uiState.hasPrevious
                ) {
                    Text("上一首")
                }

                Button(onClick = onPlayPauseClick) {
                    Text(if (uiState.isPlaying) "暂停" else "播放")
                }

                Button(
                    onClick = onNextClick,
                    enabled = uiState.hasNext
                ) {
                    Text("下一首")
                }
            }

            Button(onClick = onShuffleClick) {
                Text(if (uiState.isShuffleEnabled) "随机播放：开" else "随机播放：关")
            }

            Button(onClick = onBackToListClick) {
                Text("返回列表")
            }
        }
    }
}