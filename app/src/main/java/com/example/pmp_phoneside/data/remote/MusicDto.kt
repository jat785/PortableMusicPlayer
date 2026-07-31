package com.example.pmp_phoneside.data.remote

import com.example.pmp_phoneside.domain.model.MusicItem
import com.google.gson.annotations.SerializedName

data class MusicDto(
    val id: String,
    val name: String,
    val duration: Long = 0L,
    @SerializedName(value = "streamUrl", alternate = ["url"])
    val streamUrl: String? = null
) {
    fun toDomain(baseUrl: String): MusicItem {
        val rawUrl = streamUrl ?: "/api/music/stream/$id"
        val absoluteUrl = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
            rawUrl
        } else {
            baseUrl.trimEnd('/') + "/" + rawUrl.trimStart('/')
        }

        return MusicItem(
            id = id,
            name = name,
            duration = duration,
            streamUrl = absoluteUrl
        )
    }
}

data class MusicPageDto(
    val items: List<MusicDto> = emptyList(),
    val page: Int = 0,
    val pageSize: Int = 50,
    val total: Int = 0,
    val hasNext: Boolean = false
)