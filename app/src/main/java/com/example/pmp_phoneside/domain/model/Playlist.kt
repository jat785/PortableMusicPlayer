package com.example.pmp_phoneside.domain.model

import androidx.annotation.Keep
import java.util.UUID

/** 歌单保存歌曲快照，不依赖当前加载到第几页，也不持有音频文件。 */
@Keep
internal data class Playlist(
    val id: String,
    val name: String,
    val songs: List<MusicItem>
) {
    fun add(items: List<MusicItem>) = copy(songs = (songs + items).distinctBy { it.id })

    fun remove(ids: Set<String>) = copy(songs = songs.filterNot { it.id in ids })

    fun move(index: Int, to: Int): Playlist {
        if (index !in songs.indices || to !in songs.indices || index == to) return this
        val reordered = songs.toMutableList()
        reordered.add(to, reordered.removeAt(index))
        return copy(songs = reordered)
    }
}

/** 歌单名去除首尾空格后不可重复。重命名不改变歌单与播放队列的关联。 */
@Keep
internal data class PlaylistCatalog(val playlists: List<Playlist> = emptyList()) {
    fun find(id: String?) = if (id == null) null else playlists.firstOrNull { it.id == id }

    fun canName(name: String, exceptId: String? = null): Boolean {
        val trimmed = name.trim()
        return trimmed.isNotEmpty() && playlists.none {
            it.id != exceptId && it.name.equals(trimmed, ignoreCase = true)
        }
    }

    fun create(name: String, songs: List<MusicItem> = emptyList()): PlaylistCatalog {
        require(canName(name))
        val playlist = Playlist(UUID.randomUUID().toString(), name.trim(), songs.distinctBy { it.id })
        return copy(playlists = playlists + playlist)
    }

    fun rename(id: String, name: String): PlaylistCatalog {
        require(canName(name, id))
        return update(id) { it.copy(name = name.trim()) }
    }

    fun update(id: String, change: (Playlist) -> Playlist) =
        copy(playlists = playlists.map { if (it.id == id) change(it) else it })

    fun delete(id: String) = copy(playlists = playlists.filterNot { it.id == id })
}
