package com.example.pmp_phoneside.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.Player
import kotlinx.coroutines.delay

internal data class PlayerUiState(
    val id: String?,
    val title: String,
    val isPlaying: Boolean,
    val position: Long,
    val duration: Long,
    val hasPrevious: Boolean,
    val hasNext: Boolean,
    val shuffle: Boolean
)

private fun Player.snapshot() = PlayerUiState(
    id = currentMediaItem?.mediaId,
    title = currentMediaItem?.mediaMetadata?.title?.toString().orEmpty(),
    isPlaying = isPlaying,
    position = currentPosition.coerceAtLeast(0),
    duration = duration.coerceAtLeast(0),
    hasPrevious = hasPreviousMediaItem(),
    hasNext = hasNextMediaItem(),
    shuffle = shuffleModeEnabled
)

/** 切歌、暂停等由事件驱动；只有播放页面可见且正在播放时才轮询时间。 */
@Composable
internal fun rememberPlayerState(player: Player): PlayerUiState {
    var state by remember(player) { mutableStateOf(player.snapshot()) }
    LifecycleStartEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                state = player.snapshot()
            }
        }
        player.addListener(listener)
        state = player.snapshot()
        onStopOrDispose { player.removeListener(listener) }
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    if (state.isPlaying) {
        LaunchedEffect(player, lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    delay(500)
                    state = state.copy(position = player.currentPosition.coerceAtLeast(0))
                }
            }
        }
    }
    return state
}
