package com.example.pmp_phoneside.data.repository

import com.example.pmp_phoneside.data.remote.RetrofitClient
import com.example.pmp_phoneside.domain.model.MusicItem

class MusicRepository {
    private val api = RetrofitClient.create()

    suspend fun loadMusicPage(page: Int, pageSize: Int = 50): MusicPage {
        val response = api.getMusicList(page, pageSize)
        return MusicPage(
            items = response.items.map { dto -> dto.toDomain(RetrofitClient.BASE_URL.trimEnd('/')) },
            hasNext = response.hasNext
        )
    }
}

data class MusicPage(
    val items: List<MusicItem>,
    val hasNext: Boolean
)