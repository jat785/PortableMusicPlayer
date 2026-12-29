package com.example.pmp_phoneside.domain.model

import androidx.annotation.Keep

@Keep
internal enum class PlaybackMode {
    SEQUENTIAL, REPEAT_ALL, REPEAT_ONE, SHUFFLE;

    fun next() = entries[(ordinal + 1) % entries.size]
}

/** 固定播放时的歌曲和来源；编辑甚至删除原歌单都不修改这个队列。 */
@Keep
internal data class PlaybackQueue(
    val songs: List<MusicItem>,
    val playlistId: String?,
    val playlistName: String?,
    val shuffleOrder: List<Int>
) {
    fun validOrder(): Boolean {
        if (shuffleOrder.size != songs.size) return false
        val seen = BooleanArray(songs.size)
        for (index in shuffleOrder) {
            if (index !in seen.indices || seen[index]) return false
            seen[index] = true
        }
        return true
    }

    fun resumePoint(progress: PlaybackProgress?): Pair<Int, Long> {
        if (progress == null) return 0 to 0L
        val index = songs.indexOfFirst { it.id == progress.songId }
        return if (index < 0) 0 to 0L else index to progress.positionMs.coerceAtLeast(0)
    }
}

@Keep
internal data class PlaybackProgress(
    val songId: String,
    val positionMs: Long,
    val mode: PlaybackMode
)
