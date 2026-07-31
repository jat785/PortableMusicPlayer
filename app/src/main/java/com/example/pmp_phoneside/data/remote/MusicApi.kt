package com.example.pmp_phoneside.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface MusicApi {
    @GET("api/music/list")
    suspend fun getMusicList(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): MusicPageDto
}