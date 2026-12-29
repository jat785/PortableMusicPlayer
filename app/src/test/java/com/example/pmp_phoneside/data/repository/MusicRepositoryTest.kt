package com.example.pmp_phoneside.data.repository

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MusicRepositoryTest {
    private val base = "https://music.example.org/player/".toHttpUrl()

    /** 直接在应用拦截器返回测试响应，不发起网络连接。 */
    private fun repository(code: Int, body: String): MusicRepository {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            assertEquals("/player/api/music/list", request.url.encodedPath)
            assertEquals("3", request.url.queryParameter("page"))
            assertEquals("50", request.url.queryParameter("pageSize"))
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(code).message("Test").body(body.toResponseBody()).build()
        }.build()
        return MusicRepository(base, client)
    }

    @Test
    fun convertsPageOnTheSharedClient() = runBlocking {
        val response = """{"items":[{"id":"1","name":"歌","url":"/stream/1"}],"hasNext":true}"""
        val page = repository(200, response).loadPage(3)
        assertTrue(page.hasNext)
        assertEquals("歌", page.items.single().name)
        assertEquals("https://music.example.org/player/stream/1", page.items.single().streamUrl)
    }

    @Test
    fun unsuccessfulOrEmptyResponsesAreRetryableErrors() {
        for ((code, body) in listOf(401 to "{}", 200 to "")) {
            assertThrows(IOException::class.java) { runBlocking { repository(code, body).loadPage(3) } }
        }
    }

    @Test
    fun cancellationStopsTheNetworkCall() = runBlocking {
        lateinit var request: Call
        val client = OkHttpClient()
        val repository = MusicRepository(base, Call.Factory { input: Request ->
            request = client.newCall(input)
            // 保持请求挂起，避免取消和网络回调抢跑。
            object : Call by request {
                override fun enqueue(responseCallback: Callback) = Unit
            }
        })
        val job = launch(start = CoroutineStart.UNDISPATCHED) { repository.loadPage(3) }
        job.cancelAndJoin()
        assertTrue(request.isCanceled())
    }
}
