package com.example.pmp_phoneside.player

import android.os.Handler
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ShuffleOrder
import com.example.pmp_phoneside.data.local.MusicStorage
import com.example.pmp_phoneside.domain.model.MusicItem
import com.example.pmp_phoneside.domain.model.PlaybackProgress
import com.example.pmp_phoneside.domain.model.PlaybackQueue
import kotlin.random.Random

/** 在后台服务内监听真实播放器，锁屏切歌、后台暂停和拖动也能更新恢复点。 */
@androidx.annotation.OptIn(UnstableApi::class)
internal class PlaybackHistory(
    private val player: ExoPlayer,
    private val storage: MusicStorage
) : Player.Listener {
    private val handler = Handler(player.applicationLooper)
    private val checkpoint = object : Runnable {
        override fun run() {
            saveProgress()
            if (player.isPlaying) handler.postDelayed(this, 5_000)
        }
    }

    fun attach() {
        val queue = storage.queue
        val progress = storage.progress
        if (queue != null && queue.songs.isNotEmpty()) {
            val (index, position) = queue.resumePoint(progress)
            val items = queue.songs.map { it.toMediaItem(queue.playlistId, queue.playlistName) }
            // 不调用 prepare/play：恢复后保持暂停，用户点击播放才开始请求音频。
            player.setMediaItems(items, index, position)
            if (queue.validOrder()) {
                player.setShuffleOrder(
                    ShuffleOrder.DefaultShuffleOrder(queue.shuffleOrder.toIntArray(), Random.nextLong())
                )
            }
            if (progress != null) player.playbackMode = progress.mode
        }
        player.addListener(this)
    }

    override fun onTimelineChanged(timeline: Timeline, reason: Int) {
        if (reason != Player.TIMELINE_CHANGE_REASON_PLAYLIST_CHANGED) return
        if (timeline.isEmpty) {
            storage.queue = null
            storage.progress = null
            return
        }
        val songs = List(player.mediaItemCount) { index ->
            val item = player.getMediaItemAt(index)
            val uri = item.localConfiguration?.uri ?: return
            MusicItem(
                item.mediaId,
                item.mediaMetadata.title?.toString().orEmpty(),
                item.durationMs,
                uri.toString()
            )
        }
        val first = player.getMediaItemAt(0)
        val order = generateSequence(timeline.getFirstWindowIndex(true)) { index ->
            timeline.getNextWindowIndex(index, Player.REPEAT_MODE_OFF, true)
        }.takeWhile { it != C.INDEX_UNSET }.toList()
        storage.queue = PlaybackQueue(songs, first.playlistId, first.mediaMetadata.albumTitle?.toString(), order)
    }

    override fun onEvents(player: Player, events: Player.Events) {
        if (events.containsAny(
                Player.EVENT_IS_PLAYING_CHANGED, Player.EVENT_POSITION_DISCONTINUITY,
                Player.EVENT_MEDIA_ITEM_TRANSITION, Player.EVENT_REPEAT_MODE_CHANGED,
                Player.EVENT_SHUFFLE_MODE_ENABLED_CHANGED, Player.EVENT_PLAYBACK_STATE_CHANGED
            )
        ) {
            handler.removeCallbacks(checkpoint)
            checkpoint.run()
        }
    }

    fun saveProgress() {
        val item = player.currentMediaItem ?: return
        storage.progress = PlaybackProgress(item.mediaId, player.currentPosition, player.playbackMode)
    }

    fun detach() {
        handler.removeCallbacks(checkpoint)
        player.removeListener(this)
        saveProgress()
    }
}
