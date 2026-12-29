package com.example.pmp_phoneside.player

import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import com.example.pmp_phoneside.domain.model.MusicItem
import com.example.pmp_phoneside.domain.model.PlaybackMode
import com.example.pmp_phoneside.domain.model.Playlist

private const val PLAYLIST_ID = "playlistId"

internal val MediaItem.playlistId: String?
    get() = mediaMetadata.extras?.getString(PLAYLIST_ID)

internal val MediaItem.durationMs: Long
    @androidx.annotation.OptIn(UnstableApi::class)
    get() = mediaMetadata.durationMs ?: 0L

@androidx.annotation.OptIn(UnstableApi::class)
internal fun MusicItem.toMediaItem(playlistId: String?, playlistName: String?): MediaItem {
    val metadata = MediaMetadata.Builder()
        .setTitle(name)
        .setAlbumTitle(playlistName)
        .setDurationMs(duration.takeIf { it > 0 })
        .setExtras(playlistId?.let { Bundle().apply { putString(PLAYLIST_ID, it) } })
        .build()
    return MediaItem.Builder().setMediaId(id).setUri(streamUrl).setMediaMetadata(metadata).build()
}

/** 随机模式使用 Media3 的无放回随机顺序，播完一轮继续循环。 */
internal var Player.playbackMode: PlaybackMode
    get() = when {
        shuffleModeEnabled -> PlaybackMode.SHUFFLE
        repeatMode == Player.REPEAT_MODE_ONE -> PlaybackMode.REPEAT_ONE
        repeatMode == Player.REPEAT_MODE_ALL -> PlaybackMode.REPEAT_ALL
        else -> PlaybackMode.SEQUENTIAL
    }
    set(mode) {
        shuffleModeEnabled = mode == PlaybackMode.SHUFFLE
        repeatMode = when (mode) {
            PlaybackMode.SEQUENTIAL -> Player.REPEAT_MODE_OFF
            PlaybackMode.REPEAT_ONE -> Player.REPEAT_MODE_ONE
            PlaybackMode.REPEAT_ALL, PlaybackMode.SHUFFLE -> Player.REPEAT_MODE_ALL
        }
    }

/** 仅显式播放操作可以替换队列，切换模式不重建队列、不打断当前曲目。 */
internal fun Player.playQueue(
    songs: List<MusicItem>,
    startIndex: Int,
    mode: PlaybackMode,
    playlist: Playlist?
) {
    if (startIndex !in songs.indices) return
    val items = songs.map { it.toMediaItem(playlist?.id, playlist?.name) }
    setMediaItems(items, startIndex, 0L)
    playbackMode = mode
    prepare()
    play()
}

internal fun Player.togglePlayback() {
    when {
        playbackState == Player.STATE_ENDED -> seekToDefaultPosition(0)
        playbackState == Player.STATE_IDLE -> prepare()
        playWhenReady -> return pause()
    }
    play()
}
