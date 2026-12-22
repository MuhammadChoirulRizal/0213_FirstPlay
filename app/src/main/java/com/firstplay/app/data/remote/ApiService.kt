package com.firstplay.app.data.remote

import com.firstplay.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // 1. Autentikasi & Akun
    @POST("auth/register")
    suspend fun register(@Body req: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("auth/login")
    suspend fun login(@Body req: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/refresh")
    fun refreshCall(@Body req: RefreshRequest): retrofit2.Call<ApiResponse<AuthData>>

    @POST("auth/logout")
    suspend fun logout(@Body req: LogoutRequest): Response<ApiResponse<Unit>>

    @GET("users/me")
    suspend fun getMyProfile(): Response<ApiResponse<User>>

    @PUT("users/me")
    suspend fun updateMyProfile(@Body req: UpdateProfileRequest): Response<ApiResponse<User>>

    @PUT("users/me/password")
    suspend fun changePassword(@Body req: ChangePasswordRequest): Response<ApiResponse<Unit>>

    @DELETE("users/me")
    suspend fun deleteMyAccount(): Response<ApiResponse<Unit>>

    // 2. Users CRUDS (Admin)
    @GET("users")
    suspend fun getUsers(
        @Query("q") q: String? = null,
        @Query("role") role: String? = null
    ): Response<ApiResponse<List<User>>>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: String): Response<ApiResponse<User>>

    @POST("users")
    suspend fun createUser(@Body req: AdminUserRequest): Response<ApiResponse<User>>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body req: AdminUserRequest): Response<ApiResponse<User>>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String): Response<ApiResponse<Unit>>

    // 3. Categories CRUDS
    @GET("categories")
    suspend fun getCategories(@Query("q") q: String? = null): Response<ApiResponse<List<Category>>>

    @GET("categories/{id}")
    suspend fun getCategoryById(@Path("id") id: String): Response<ApiResponse<Category>>

    @POST("categories")
    suspend fun createCategory(@Body req: CategoryRequest): Response<ApiResponse<Category>>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: String,
        @Body req: CategoryRequest
    ): Response<ApiResponse<Category>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: String): Response<ApiResponse<Unit>>

    // 4. Movies CRUDS
    @GET("movies")
    suspend fun getMovies(
        @Query("q") q: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("genre") genre: String? = null,
        @Query("include_inactive") includeInactive: Boolean? = null
    ): Response<ApiResponse<List<Movie>>>

    @GET("movies/{id}")
    suspend fun getMovieById(@Path("id") id: String): Response<ApiResponse<Movie>>

    @POST("movies")
    suspend fun createMovie(@Body req: MovieRequest): Response<ApiResponse<Movie>>

    @PUT("movies/{id}")
    suspend fun updateMovie(
        @Path("id") id: String,
        @Body req: MovieRequest
    ): Response<ApiResponse<Movie>>

    @DELETE("movies/{id}")
    suspend fun deleteMovie(@Path("id") id: String): Response<ApiResponse<Unit>>

    // 5. Bookings & Papan Jadwal CRUDS
    @GET("bookings/schedule-board")
    suspend fun getScheduleBoard(
        @Query("date") date: String,
        @Query("category_id") categoryId: String? = null,
        @Query("room") room: String? = null,
        @Query("exclude_booking_id") excludeBookingId: String? = null
    ): Response<ApiResponse<ScheduleBoardData>>

    @GET("bookings/stats")
    suspend fun getAdminStats(@Query("date") date: String? = null): Response<ApiResponse<AdminStats>>

    @GET("bookings")
    suspend fun getBookings(
        @Query("q") q: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<Booking>>>

    @GET("bookings/{id}")
    suspend fun getBookingById(@Path("id") id: String): Response<ApiResponse<Booking>>

    @POST("bookings")
    suspend fun createBooking(@Body req: CreateBookingRequest): Response<ApiResponse<Booking>>

    @PUT("bookings/{id}")
    suspend fun updateBooking(
        @Path("id") id: String,
        @Body req: UpdateBookingRequest
    ): Response<ApiResponse<Booking>>

    @DELETE("bookings/{id}")
    suspend fun deleteBooking(
        @Path("id") id: String,
        @Query("mode") mode: String? = null
    ): Response<ApiResponse<Booking>>
}
