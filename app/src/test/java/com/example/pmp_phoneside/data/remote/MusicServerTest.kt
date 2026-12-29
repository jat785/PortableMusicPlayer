package com.example.pmp_phoneside.data.remote

import com.google.gson.Gson
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MusicServerTest {
    private val base = "https://music.example.org/player/".toHttpUrl()

    @Test
    fun serverRequiresBothTokenAndCleanHttpsBaseUrl() {
        assertEquals(base, serverBaseUrl("https://music.example.org/player", "dummy"))
        assertNull(serverBaseUrl(base.toString(), ""))
        assertNull(serverBaseUrl("", "dummy"))
        assertNull(serverBaseUrl("http://music.example.org/", "dummy"))
        assertNull(serverBaseUrl("https://user@music.example.org/", "dummy"))
        assertNull(serverBaseUrl("https://music.example.org/?key=value", "dummy"))
    }

    @Test
    fun pageSupportsBothStreamKeysAndKeepsDeploymentPrefix() {
        val page = Gson().fromJson(
            """{"items":[
                {"id":"1","name":"One","streamUrl":"/api/file/1"},
                {"id":"2","name":"Two","url":"https://cdn.example.org/2"}
            ],"hasNext":true}""",
            MusicPageDto::class.java
        )
        val songs = page.items.map { it.toDomain(base) }
        assertEquals("https://music.example.org/player/api/file/1", songs[0].streamUrl)
        assertEquals("https://cdn.example.org/2", songs[1].streamUrl)
        assertEquals(0L, songs[0].duration)
        assertEquals(true, page.hasNext)
    }

    @Test
    fun missingUrlEscapesIdAsSingleSegment() {
        val song = MusicDto("a/b ?", "Test").toDomain(base)
        assertEquals("https://music.example.org/player/api/music/stream/a%2Fb%20%3F", song.streamUrl)
    }

    @Test
    fun rejectsInsecureAndLocalMediaUrls() {
        for (url in listOf("http://music.example.org/player/song", "file:///track", "content://audio/1")) {
            assertThrows(IllegalArgumentException::class.java) {
                MusicDto("id", "Test", streamUrl = url).toDomain(base)
            }
        }
    }

    @Test
    fun authorizationOnlyFollowsRequestsWithinServerScope() {
        val request = Request.Builder().url("https://music.example.org/player/api/music/list")
            .header("Range", "bytes=42-").build().withServerAuth(base, "dummy")
        assertEquals("Bearer dummy", request.header("Authorization"))
        assertEquals("bytes=42-", request.header("Range"))
        for (url in listOf(
            "https://cdn.example.org/player/song",
            "https://music.example.org:8443/player/song",
            "https://music.example.org/player-other/song",
            "https://music.example.org/player/../another/song",
            "http://music.example.org/player/song"
        )) {
            val redirected = request.newBuilder().url(url).build().withServerAuth(base, "dummy")
            assertNull(redirected.header("Authorization"))
        }
    }
}
