package com.example.pmp_phoneside.player

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.pmp_phoneside.domain.model.MusicItem
import kotlinx.coroutines.isActive

/** 页面只持有控制器。离开应用时释放连接，不释放服务中的播放器。 */
@Composable
internal fun rememberPlaybackController(): Result<MediaController>? {
    val context = LocalContext.current.applicationContext
    val connection by produceState<Result<MediaController>?>(null, context) {
        val token = SessionToken(context, ComponentName(context, MusicPlaybackService::class.java))
        val future = MediaController.Builder(context, token)
            .setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) {
                    if (isActive) value = Result.failure(IllegalStateException("Session disconnected"))
                }
            })
            .buildAsync()
        future.addListener({
            if (isActive) value = runCatching { future.get() }
        }, context.mainExecutor)
        awaitDispose { MediaController.releaseFuture(future) }
    }
    return connection
}

/** 用点击时可见的歌曲创建队列；后续搜索或翻页不改动正在播放的队列。 */
internal fun Player.playQueue(songs: List<MusicItem>, startIndex: Int, shuffle: Boolean) {
    if (startIndex !in songs.indices) return
    val queue = songs.map { song ->
        MediaItem.Builder()
            .setMediaId(song.id)
            .setUri(song.streamUrl)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(song.name).build())
            .build()
    }
    setMediaItems(queue, startIndex, 0L)
    shuffleModeEnabled = shuffle
    prepare()
    play()
}
