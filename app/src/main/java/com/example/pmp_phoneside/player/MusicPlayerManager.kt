package com.example.pmp_phoneside.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.pmp_phoneside.domain.model.MusicItem
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class MusicPlayerManager(context: Context) {
    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState
    private val controllerFuture = MediaController.Builder(
        context,
        SessionToken(context, ComponentName(context, MusicPlaybackService::class.java))
    ).buildAsync()
    private var controller: MediaController? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = syncState(player)
    }

    init {
        controllerFuture.addListener({
            controller = controllerFuture.get().also {
                it.addListener(listener)
                syncState(it)
            }
        }, MoreExecutors.directExecutor())
    }

    fun playList(musicList: List<MusicItem>, startIndex: Int, shuffle: Boolean = false) {
        val activeController = controller ?: return
        if (musicList.isEmpty()) return

        val mediaItems = musicList.map { music ->
            MediaItem.Builder()
                .setUri(music.streamUrl)
                .setMediaId(music.id)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(music.name)
                        .build()
                )
                .build()
        }

        activeController.setMediaItems(mediaItems, startIndex.coerceIn(musicList.indices), 0L)
        activeController.shuffleModeEnabled = shuffle
        activeController.prepare()
        activeController.play()
        syncState(activeController)
    }

    fun playOrPause() {
        controller?.let { if (it.isPlaying) it.pause() else it.play(); syncState(it) }
    }

    fun previous() {
        controller?.let { it.seekToPreviousMediaItem(); syncState(it) }
    }

    fun next() {
        controller?.let { it.seekToNextMediaItem(); syncState(it) }
    }

    fun toggleShuffle() {
        controller?.let {
            it.shuffleModeEnabled = !it.shuffleModeEnabled
            syncState(it)
        }
    }

    fun seekTo(position: Long) {
        controller?.let { it.seekTo(position); syncState(it) }
    }

    fun refreshProgress() {
        controller?.let(::syncState)
    }

    fun release() {
        controller?.removeListener(listener)
        controllerFuture.cancel(false)
        controller = null
    }

    private fun syncState(player: Player) {
        _uiState.update {
            PlayerUiState(
                currentSongName = player.currentMediaItem
                    ?.mediaMetadata
                    ?.title
                    ?.toString()
                    .orEmpty(),
                isPlaying = player.isPlaying,
                currentPosition = player.currentPosition.coerceAtLeast(0L),
                duration = if (player.duration > 0) player.duration else 0L,
                hasPrevious = player.hasPreviousMediaItem(),
                hasNext = player.hasNextMediaItem(),
                isShuffleEnabled = player.shuffleModeEnabled
            )
        }
    }
}