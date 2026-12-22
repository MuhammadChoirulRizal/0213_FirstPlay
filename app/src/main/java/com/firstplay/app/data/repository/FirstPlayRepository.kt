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

    // 2. Users CRUDS
    suspend fun getUsers(q: String? = null, role: String? = null): ApiResult<List<User>> = safeCall {
        parseResponse(api.getUsers(q?.takeIf { it.isNotBlank() }, role?.takeIf { it.isNotBlank() }))
    }

    suspend fun createUser(req: AdminUserRequest): ApiResult<User> = safeCall {
        parseResponse(api.createUser(req))
    }

    suspend fun updateUser(id: String, req: AdminUserRequest): ApiResult<User> = safeCall {
        parseResponse(api.updateUser(id, req))
    }

    suspend fun deleteUser(id: String): ApiResult<String> = safeCall {
        parseUnitResponse(api.deleteUser(id))
    }

    // 3. Categories CRUDS
    suspend fun getCategories(q: String? = null): ApiResult<List<Category>> = safeCall {
        parseResponse(api.getCategories(q?.takeIf { it.isNotBlank() }))
    }

    suspend fun createCategory(req: CategoryRequest): ApiResult<Category> = safeCall {
        parseResponse(api.createCategory(req))
    }

    suspend fun updateCategory(id: String, req: CategoryRequest): ApiResult<Category> = safeCall {
        parseResponse(api.updateCategory(id, req))
    }

    suspend fun deleteCategory(id: String): ApiResult<String> = safeCall {
        parseUnitResponse(api.deleteCategory(id))
    }

    // 4. Movies CRUDS
    suspend fun getMovies(
        q: String? = null,
        categoryId: String? = null,
        genre: String? = null,
        includeInactive: Boolean? = null
    ): ApiResult<List<Movie>> = safeCall {
        parseResponse(
            api.getMovies(
                q = q?.takeIf { it.isNotBlank() },
                categoryId = categoryId?.takeIf { it.isNotBlank() },
                genre = genre?.takeIf { it.isNotBlank() && it != "Semua" },
                includeInactive = includeInactive
            )
        )
    }

    suspend fun getMovieById(id: String): ApiResult<Movie> = safeCall {
        parseResponse(api.getMovieById(id))
    }

    suspend fun createMovie(req: MovieRequest): ApiResult<Movie> = safeCall {
        parseResponse(api.createMovie(req))
    }

    suspend fun updateMovie(id: String, req: MovieRequest): ApiResult<Movie> = safeCall {
        parseResponse(api.updateMovie(id, req))
    }

    suspend fun deleteMovie(id: String): ApiResult<String> = safeCall {
        parseUnitResponse(api.deleteMovie(id))
    }

    // 5. Bookings & Schedule Board CRUDS
    suspend fun getScheduleBoard(
        date: String,
        categoryId: String? = null,
        room: String? = null,
        excludeBookingId: String? = null
    ): ApiResult<ScheduleBoardData> = safeCall {
        parseResponse(
            api.getScheduleBoard(
                date = date,
                categoryId = categoryId?.takeIf { it.isNotBlank() },
                room = room?.takeIf { it.isNotBlank() },
                excludeBookingId = excludeBookingId?.takeIf { it.isNotBlank() }
            )
        )
    }

    suspend fun getAdminStats(date: String? = null): ApiResult<AdminStats> = safeCall {
        parseResponse(api.getAdminStats(date))
    }

    suspend fun getBookings(q: String? = null, status: String? = null): ApiResult<List<Booking>> = safeCall {
        parseResponse(
            api.getBookings(
                q = q?.takeIf { it.isNotBlank() },
                status = status?.takeIf { it.isNotBlank() && it != "Semua" }
            )
        )
    }

    suspend fun getBookingById(id: String): ApiResult<Booking> = safeCall {
        parseResponse(api.getBookingById(id))
    }

    suspend fun createBooking(req: CreateBookingRequest): ApiResult<Booking> = safeCall {
        parseResponse(api.createBooking(req))
    }

    suspend fun updateBooking(id: String, req: UpdateBookingRequest): ApiResult<Booking> = safeCall {
        parseResponse(api.updateBooking(id, req))
    }

    suspend fun deleteBooking(id: String, mode: String? = null): ApiResult<Booking> = safeCall {
        parseResponse(api.deleteBooking(id, mode))
    }
}
