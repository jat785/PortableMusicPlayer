package com.example.pmp_phoneside.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.Player
import com.example.pmp_phoneside.R
import com.example.pmp_phoneside.domain.model.PlaybackMode
import com.example.pmp_phoneside.domain.model.PlaylistCatalog
import com.example.pmp_phoneside.player.durationMs
import com.example.pmp_phoneside.player.playbackMode
import com.example.pmp_phoneside.player.playlistId
import kotlinx.coroutines.delay

/** 曲目与控制状态随播放器事件更新。只有读进度的控件需要每半秒刷新。 */
internal class PlayerUiState(player: Player) {
    private val item = player.currentMediaItem
    val id = item?.mediaId
    val title = item?.mediaMetadata?.title?.toString().orEmpty()
    val index = player.currentMediaItemIndex
    val count = player.mediaItemCount
    val isPlaying = player.isPlaying
    val canPause = player.playWhenReady &&
        player.playbackState != Player.STATE_ENDED && player.playbackState != Player.STATE_IDLE
    val failed = player.playerError != null
    val duration = player.duration.takeIf { it > 0 } ?: item?.durationMs ?: 0L
    val hasPrevious = player.hasPreviousMediaItem()
    val hasNext = player.hasNextMediaItem()
    val mode = player.playbackMode
    var position by mutableLongStateOf(player.currentPosition.coerceAtLeast(0))

    @Composable
    fun source(catalog: PlaylistCatalog): String =
        catalog.find(item?.playlistId)?.name ?: item?.mediaMetadata?.albumTitle?.toString()
        ?: stringResource(R.string.all_music)
}

internal val PlaybackMode.label: Int
    get() = when (this) {
        PlaybackMode.SEQUENTIAL -> R.string.play_in_order
        PlaybackMode.REPEAT_ALL -> R.string.repeat_all
        PlaybackMode.REPEAT_ONE -> R.string.repeat_one
        PlaybackMode.SHUFFLE -> R.string.shuffle
    }

/** 迷你和完整播放器共享一套状态。只在界面可见且播放中时更新进度。 */
@Composable
internal fun rememberPlayerState(player: Player): PlayerUiState {
    var state by remember(player) { mutableStateOf(PlayerUiState(player)) }
    LifecycleStartEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                state = PlayerUiState(player)
            }
        }
        player.addListener(listener)
        state = PlayerUiState(player)
        onStopOrDispose { player.removeListener(listener) }
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    if (state.isPlaying) {
        LaunchedEffect(player, lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    delay(500)
                    state.position = player.currentPosition.coerceAtLeast(0)
                }
            }
        }
    }
    return state
}
