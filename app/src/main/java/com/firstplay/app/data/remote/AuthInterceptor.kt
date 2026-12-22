package com.firstplay.app.data.remote

import com.firstplay.app.data.local.EncryptedTokenStore
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenStore: EncryptedTokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        // Endpoint login/register/refresh tidak menyertakan Access Token (SRS 4.4)
        val isPublicAuth = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")

        if (isPublicAuth) {
            return chain.proceed(original)
        }

        val token = tokenStore.getAccessTokenBlocking()
        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}
