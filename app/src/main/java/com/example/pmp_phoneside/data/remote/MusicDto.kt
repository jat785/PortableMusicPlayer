package com.example.pmp_phoneside.data.remote

import androidx.annotation.Keep
import com.example.pmp_phoneside.domain.model.MusicItem
import com.google.gson.annotations.SerializedName
import okhttp3.HttpUrl

@Keep
internal data class MusicPageDto(
    val items: List<MusicDto> = emptyList(),
    val hasNext: Boolean = false
)

@Keep
internal data class MusicDto(
    val id: String,
    val name: String,
    val duration: Long = 0L,
    @SerializedName(value = "streamUrl", alternate = ["url"])
    val streamUrl: String? = null
) {
    /** 服务端返回的 /api/... 相对于部署前缀，而非域名根路径。 */
    fun toDomain(base: HttpUrl): MusicItem {
        val url = if (streamUrl.isNullOrBlank()) {
            base.newBuilder().addPathSegments("api/music/stream").addPathSegment(id).build()
        } else {
            requireNotNull(base.resolve(streamUrl.trimStart('/')))
        }
        require(url.isHttps && url.username.isEmpty() && url.password.isEmpty())
        return MusicItem(id, name, duration, url.toString())
    }
}
