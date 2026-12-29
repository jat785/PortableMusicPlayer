package com.example.pmp_phoneside.data.repository

import com.example.pmp_phoneside.data.remote.MusicServer
import com.example.pmp_phoneside.domain.model.MusicItem

internal data class MusicPage(val items: List<MusicItem>, val hasNext: Boolean)

/** 分页协议和 DTO 只在数据层使用。 */
internal object MusicRepository {
    suspend fun loadPage(page: Int): MusicPage {
        val base = checkNotNull(MusicServer.baseUrl)
        val response = MusicServer.api.getMusicList(page, pageSize = 50)
        return MusicPage(response.items.map { it.toDomain(base) }, response.hasNext)
    }
}
