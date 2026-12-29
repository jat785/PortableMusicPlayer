package com.example.pmp_phoneside.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.pmp_phoneside.domain.model.PlaybackProgress
import com.example.pmp_phoneside.domain.model.PlaybackQueue
import com.example.pmp_phoneside.domain.model.PlaylistCatalog
import com.google.gson.Gson
import com.google.gson.JsonParseException

private val gson = Gson()

/** 三份独立的应用私有文件：定期保存进度时不重写歌单或播放队列。 */
internal class MusicStorage(private val context: Context) {
    var catalog: PlaylistCatalog
        get() = read<PlaylistCatalog>("playlists") ?: PlaylistCatalog()
        set(value) = write("playlists", value)

    var queue: PlaybackQueue?
        get() = read("queue")
        set(value) = write("queue", value)

    var progress: PlaybackProgress?
        get() = read("progress")
        set(value) = write("progress", value)

    private fun prefs(file: String) = context.getSharedPreferences(file, Context.MODE_PRIVATE)

    private inline fun <reified T> read(file: String): T? {
        val json = prefs(file).getString("data", null) ?: return null
        return try {
            gson.fromJson(json, T::class.java)
        } catch (_: JsonParseException) {
            null
        }
    }

    private fun write(file: String, value: Any?) {
        prefs(file).edit { putString("data", value?.let(gson::toJson)) }
    }
}
