package com.firstplay.app.data.repository

import com.firstplay.app.data.local.EncryptedTokenStore
import com.firstplay.app.data.model.*
import com.firstplay.app.data.remote.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

class FirstPlayRepository(
    private val api: ApiService,
    private val tokenStore: EncryptedTokenStore
) {
    private val gson = Gson()
    val currentUserFlow: Flow<User?> = tokenStore.userFlow

    suspend fun saveBaseUrl(url: String) {
        tokenStore.saveBaseUrl(url)
    }

    fun getBaseUrlBlocking(): String? {
        return tokenStore.getBaseUrlBlocking()
    }

    private fun <T> parseResponse(response: Response<ApiResponse<T>>): ApiResult<T> {
        val body = response.body()
        if (response.isSuccessful && body != null && body.success && body.data != null) {
            return ApiResult.Success(body.data, body.message)
        }
        val errMsg = body?.message ?: run {
            val raw = response.errorBody()?.string()
            runCatching { gson.fromJson(raw, ApiResponse::class.java)?.message }.getOrNull()
        } ?: "Permintaan gagal (${response.code()})"
        return ApiResult.Error(errMsg, response.code())
    }

    private fun parseUnitResponse(response: Response<ApiResponse<Unit>>): ApiResult<String> {
        val body = response.body()
        if (response.isSuccessful && body != null && body.success) {
            return ApiResult.Success(body.message ?: "Berhasil", body.message)
        }
        val errMsg = body?.message ?: run {
            val raw = response.errorBody()?.string()
            runCatching { gson.fromJson(raw, ApiResponse::class.java)?.message }.getOrNull()
        } ?: "Permintaan gagal (${response.code()})"
        return ApiResult.Error(errMsg, response.code())
    }

    private inline fun <T> safeCall(block: () -> ApiResult<T>): ApiResult<T> {
        return try {
            block()
        } catch (e: Exception) {
            ApiResult.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
        }
    }

    // 1. Auth & Account
    suspend fun login(identifier: String, password: String): ApiResult<AuthData> = safeCall {
        val res = parseResponse(api.login(LoginRequest(identifier, password)))
        if (res is ApiResult.Success) {
            tokenStore.saveSession(res.data.accessToken, res.data.refreshToken, res.data.user)
        }
        res
    }

    suspend fun register(
        nama: String,
        email: String,
        password: String,
        noTelepon: String,
        metadata: Map<String, Any?>
    ): ApiResult<AuthData> = safeCall {
        val res = parseResponse(
            api.register(RegisterRequest(nama, email, password, noTelepon, metadata))
        )
        if (res is ApiResult.Success) {
            tokenStore.saveSession(res.data.accessToken, res.data.refreshToken, res.data.user)
        }
        res
    }

    suspend fun logout(): ApiResult<String> {
        val refresh = tokenStore.getRefreshToken()
        val result = safeCall { parseUnitResponse(api.logout(LogoutRequest(refresh))) }
        tokenStore.clearSession()
        return result
    }

    suspend fun refreshProfile(): ApiResult<User> = safeCall {
        val res = parseResponse(api.getMyProfile())
        if (res is ApiResult.Success) tokenStore.updateUser(res.data)
        res
    }

    suspend fun updateMyProfile(
        nama: String,
        noTelepon: String,
        metadata: Map<String, Any?>
    ): ApiResult<User> = safeCall {
        val res = parseResponse(api.updateMyProfile(UpdateProfileRequest(nama, noTelepon, metadata)))
        if (res is ApiResult.Success) tokenStore.updateUser(res.data)
        res
    }

    suspend fun changePassword(oldPassword: String, newPassword: String): ApiResult<String> = safeCall {
        parseUnitResponse(api.changePassword(ChangePasswordRequest(oldPassword, newPassword)))
    }

    suspend fun deleteMyAccount(): ApiResult<String> = safeCall {
        val res = parseUnitResponse(api.deleteMyAccount())
        if (res is ApiResult.Success) tokenStore.clearSession()
        res
    }

