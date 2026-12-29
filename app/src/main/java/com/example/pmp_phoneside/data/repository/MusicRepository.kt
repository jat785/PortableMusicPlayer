package com.example.pmp_phoneside.data.repository

import com.example.pmp_phoneside.data.remote.MusicPageDto
import com.example.pmp_phoneside.data.remote.MusicServer
import com.example.pmp_phoneside.domain.model.MusicItem
import com.google.gson.Gson
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.coroutines.resumeWithException

internal data class MusicPage(val items: List<MusicItem>, val hasNext: Boolean)

/** 复用音频客户端，在 OkHttp 工作线程解析分页结果；页面销毁时取消在途请求。 */
internal class MusicRepository(
    private val base: HttpUrl = checkNotNull(MusicServer.baseUrl),
    private val client: Call.Factory = MusicServer.client
) {
    private val gson = Gson()

    suspend fun loadPage(page: Int): MusicPage = suspendCancellableCoroutine { result ->
        val url = base.newBuilder().addPathSegments("api/music/list")
            .addQueryParameter("page", page.toString())
            .addQueryParameter("pageSize", "50")
            .build()
        val call = client.newCall(Request.Builder().url(url).build())
        result.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = result.resumeWithException(e)

            override fun onResponse(call: Call, response: Response) {
                result.resumeWith(runCatching { response.use(::parsePage) })
            }
        })
    }

    private fun parsePage(response: Response): MusicPage {
        if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
        val reader = response.body?.charStream() ?: throw IOException("Missing response body")
        val page = gson.fromJson(reader, MusicPageDto::class.java)
            ?: throw IOException("Empty music page")
        return MusicPage(page.items.map { it.toDomain(base) }, page.hasNext)
    }
}
