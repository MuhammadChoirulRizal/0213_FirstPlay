package com.firstplay.app.data.remote

import com.firstplay.app.data.local.EncryptedTokenStore
import com.firstplay.app.data.model.RefreshRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * Memperbarui Access Token secara otomatis memakai Refresh Token saat HTTP 401 (REQ-7).
 */
class TokenAuthenticator(
    private val tokenStore: EncryptedTokenStore,
    private val refreshApiProvider: () -> ApiService
) : Authenticator {

    private val _sessionExpiredEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvents = _sessionExpiredEvents.asSharedFlow()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }

        if (responseCount(response) >= 2) {
            runBlocking { tokenStore.clearSession() }
            _sessionExpiredEvents.tryEmit(Unit)
            return null
        }

        synchronized(this) {
            val currentAccess = tokenStore.getAccessTokenBlocking()
            val reqAccess = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()

            // Jika request lain sudah me-refresh token, pakai token baru langsung
            if (!currentAccess.isNullOrBlank() && currentAccess != reqAccess) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccess")
                    .build()
            }

            val refreshToken = tokenStore.getRefreshTokenBlocking()
            if (refreshToken.isNullOrBlank()) {
                runBlocking { tokenStore.clearSession() }
                _sessionExpiredEvents.tryEmit(Unit)
                return null
            }

            return try {
                val refreshResp = refreshApiProvider()
                    .refreshCall(RefreshRequest(refreshToken))
                    .execute()

                val body = refreshResp.body()
                if (refreshResp.isSuccessful && body?.success == true && body.data != null) {
                    val authData = body.data
                    runBlocking {
                        tokenStore.saveSession(
                            authData.accessToken,
                            authData.refreshToken,
                            authData.user
                        )
                    }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${authData.accessToken}")
                        .build()
                } else {
                    runBlocking { tokenStore.clearSession() }
                    _sessionExpiredEvents.tryEmit(Unit)
                    null
                }
            } catch (_: Exception) {
                runBlocking { tokenStore.clearSession() }
                _sessionExpiredEvents.tryEmit(Unit)
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
