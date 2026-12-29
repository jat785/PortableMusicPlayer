package com.example.pmp_phoneside.player

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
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
