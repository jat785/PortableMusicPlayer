package com.example.pmp_phoneside.player

import android.app.PendingIntent
import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.pmp_phoneside.MainActivity
import com.example.pmp_phoneside.data.local.MusicStorage
import com.example.pmp_phoneside.data.remote.MusicServer

/** 唯一持有 ExoPlayer 的组件，负责后台播放、音频焦点和系统媒体控制。 */
@androidx.annotation.OptIn(UnstableApi::class)
class MusicPlaybackService : MediaSessionService() {
    private lateinit var session: MediaSession
    private lateinit var history: PlaybackHistory

    override fun onCreate() {
        super.onCreate()
        val source = OkHttpDataSource.Factory(MusicServer.client)
        val audio = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()
        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(source))
            .setAudioAttributes(audio, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
        history = PlaybackHistory(player, MusicStorage(this))
        history.attach()
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        session = MediaSession.Builder(this, player).setSessionActivity(openApp).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        val trusted = controllerInfo.uid == applicationInfo.uid || controllerInfo.isTrusted
        return session.takeIf { trusted && MusicServer.baseUrl != null }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        history.saveProgress()
        if (!session.player.playWhenReady || session.player.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        history.detach()
        session.player.release()
        session.release()
        super.onDestroy()
    }
}
