package com.example.pmp_phoneside.data.remote

import com.example.pmp_phoneside.BuildConfig
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** 列表与音频流共用连接池和鉴权策略。未配置时不向任何默认服务器发请求。 */
internal object MusicServer {
    val baseUrl = serverBaseUrl(BuildConfig.PMP_BASE_URL, BuildConfig.PMP_AUTH_TOKEN)

    val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followSslRedirects(false)
            .addNetworkInterceptor { chain ->
                val base = checkNotNull(baseUrl)
                chain.proceed(chain.request().withServerAuth(base, BuildConfig.PMP_AUTH_TOKEN))
            }
            .build()
    }

    val api: MusicApi by lazy {
        Retrofit.Builder()
            .baseUrl(checkNotNull(baseUrl))
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MusicApi::class.java)
    }
}

/** 缺少任一配置或地址中夹带凭据时，应用停留在配置提示页。 */
internal fun serverBaseUrl(address: String, token: String): HttpUrl? {
    if (token.isBlank()) return null
    val url = (address.trimEnd('/') + "/").toHttpUrlOrNull() ?: return null
    return url.takeIf {
        it.isHttps && it.username.isEmpty() && it.password.isEmpty() &&
            it.query == null && it.fragment == null
    }
}

/** 每次重定向都重新判断，不把私有令牌交给外部音频地址或同域的其他服务。 */
internal fun Request.withServerAuth(base: HttpUrl, token: String): Request {
    val inScope = url.isHttps && url.host == base.host && url.port == base.port &&
        url.encodedPath.startsWith(base.encodedPath)
    return newBuilder().apply {
        if (inScope) header("Authorization", "Bearer $token") else removeHeader("Authorization")
    }.build()
}
