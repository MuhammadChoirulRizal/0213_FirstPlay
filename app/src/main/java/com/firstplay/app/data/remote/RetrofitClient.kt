package com.firstplay.app.data.remote

import com.firstplay.app.BuildConfig
import com.firstplay.app.data.local.EncryptedTokenStore
import com.firstplay.app.util.FormatUtils
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class DynamicBaseUrlInterceptor(private val tokenStore: EncryptedTokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val rawCustom = tokenStore.getBaseUrlBlocking()?.takeIf { it.isNotBlank() }
        val targetBaseStr = if (rawCustom != null) FormatUtils.normalizeBaseUrl(rawCustom) else BuildConfig.BASE_URL
        val parsedBaseUrl = targetBaseStr.toHttpUrlOrNull() ?: return chain.proceed(originalRequest)

        val originalUrl = originalRequest.url
        val defaultBasePath = BuildConfig.BASE_URL.toHttpUrlOrNull()?.encodedPath ?: "/api/"
        val relativeEndpoint = originalUrl.encodedPath.removePrefix(defaultBasePath).trimStart('/')

        val baseBuilder = parsedBaseUrl.newBuilder()
        if (relativeEndpoint.isNotEmpty()) {
            baseBuilder.addEncodedPathSegments(relativeEndpoint)
        }
        originalUrl.encodedQuery?.let { baseBuilder.encodedQuery(it) }

        val newRequest = originalRequest.newBuilder()
            .url(baseBuilder.build())
            .build()

        return chain.proceed(newRequest)
    }
}

class RetrofitClient(tokenStore: EncryptedTokenStore) {

    private lateinit var refreshService: ApiService

    val tokenAuthenticator = TokenAuthenticator(tokenStore) { refreshService }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // Jangan pernah mencatat token di log (SRS 4.4 / 5.3)
        redactHeader("Authorization")
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(DynamicBaseUrlInterceptor(tokenStore))
        .addInterceptor(loggingInterceptor)
        .build()

    private val mainClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(DynamicBaseUrlInterceptor(tokenStore))
        .addInterceptor(AuthInterceptor(tokenStore))
        .authenticator(tokenAuthenticator)
        .addInterceptor(loggingInterceptor)
        .build()

    init {
        refreshService = Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    val apiService: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(mainClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
