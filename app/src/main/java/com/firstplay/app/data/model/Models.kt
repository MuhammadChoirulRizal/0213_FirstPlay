package com.firstplay.app.data.model

import com.google.gson.annotations.SerializedName
import com.google.gson.annotations.JsonAdapter
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonWriter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken

class FlexibleStringAdapter : TypeAdapter<String>() {
    override fun write(out: JsonWriter, value: String?) {
        out.value(value)
    }

    override fun read(input: JsonReader): String {
        val token = input.peek()
        return when (token) {
            JsonToken.STRING -> input.nextString()
            JsonToken.NUMBER -> input.nextString()
            JsonToken.BOOLEAN -> input.nextBoolean().toString()
            JsonToken.BEGIN_ARRAY -> {
                val list = mutableListOf<String>()
                input.beginArray()
                while (input.hasNext()) {
                    val currentToken = input.peek()
                    if (currentToken == JsonToken.STRING || currentToken == JsonToken.NUMBER) {
                        list.add(input.nextString())
                    } else {
                        input.skipValue()
                    }
                }
                input.endArray()
                list.joinToString(", ")
            }
            JsonToken.NULL -> {
                input.nextNull()
                ""
            }
            else -> {
                input.skipValue()
                ""
            }
        }
    }
}

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

data class AuthData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: User
)

data class User(
    @SerializedName("id_user") val idUser: String = "",
    val nama: String = "",
    val email: String = "",
    @SerializedName("no_telepon") val noTelepon: String = "",
    val role: String = "CUSTOMER",
    @SerializedName("status_akun") val statusAkun: String = "AKTIF",
    val metadata: Map<String, Any?> = emptyMap(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class Category(
    @SerializedName("id_category") val idCategory: String = "",
    val nama: String = "",
    val deskripsi: String = "",
    val kapasitas: Int = 4,
    @SerializedName("harga_per_kursi") val hargaPerKursi: Long = 0L,
    val metadata: Map<String, Any?> = emptyMap(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class Movie(
    @SerializedName("id_movie") val idMovie: String = "",
    val judul: String = "",
    val sinopsis: String = "",
    @SerializedName("durasi_menit") val durasiMenit: Int = 120,
    @SerializedName("id_category") val idCategory: String = "",
    @SerializedName("category_nama") val categoryNama: String? = null,
    @SerializedName("poster_url") val posterUrl: String = "",
    @SerializedName("rating_usia") val ratingUsia: String = "SU",
    @SerializedName("status_tayang") val statusTayang: String = "AKTIF",
    val metadata: Map<String, Any?> = emptyMap(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class Booking(
    @SerializedName("id_booking") val idBooking: String = "",
    @SerializedName("kode_booking") val kodeBooking: String = "",
    @SerializedName("id_user") val idUser: String = "",
    @SerializedName("user_nama") val userNama: String? = null,
    @SerializedName("user_email") val userEmail: String? = null,
    @SerializedName("id_movie") val idMovie: String = "",
    @SerializedName("movie_judul") val movieJudul: String? = null,
    @SerializedName("movie_poster") val moviePoster: String? = null,
    @SerializedName("id_category") val idCategory: String = "",
    @SerializedName("category_nama") val categoryNama: String? = null,
    @SerializedName("harga_per_kursi") val hargaPerKursi: Long? = null,
    val kapasitas: Int? = null,
    @SerializedName("category_metadata") val categoryMetadata: Map<String, Any?>? = null,
    @SerializedName("nama_ruang") val namaRuang: String = "",
    @SerializedName("tanggal_tayang") val tanggalTayang: String = "",
    @SerializedName("jam_tayang") val jamTayang: String = "",
    @SerializedName("nomor_kursi") val nomorKursi: String = "",
    @SerializedName("jumlah_kursi") val jumlahKursi: Int = 1,
    @SerializedName("total_harga") val totalHarga: Long = 0L,
    @SerializedName("status_booking") val statusBooking: String = "MENUNGGU",
    @SerializedName("status_pembayaran") val statusPembayaran: String = "BELUM_BAYAR",
    val metadata: Map<String, Any?> = emptyMap(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class ScheduleSlot(
    @SerializedName("slot_time") val slotTime: String = "",
    @SerializedName("op_minutes") val opMinutes: Int = 600,
    val status: String = "TERSEDIA",
    @SerializedName("occupied_seats") val occupiedSeats: List<String> = emptyList()
)

data class RoomSchedule(
    @SerializedName("nama_ruang") val namaRuang: String = "",
    @SerializedName("id_category") val idCategory: String = "",
    @SerializedName("category_nama") val categoryNama: String = "",
    val kapasitas: Int = 4,
    @SerializedName("harga_per_kursi") val hargaPerKursi: Long = 0L,
    @SerializedName("harga_per_jam") val hargaPerJam: Long = 0L,
    @JsonAdapter(FlexibleStringAdapter::class)
    val fasilitas: String = "",
    @SerializedName("aturan_rokok")
    @JsonAdapter(FlexibleStringAdapter::class)
    val aturanRokok: String = "",
    @SerializedName("jam_buka") val jamBuka: String = "10:00",
    @SerializedName("jam_tutup") val jamTutup: String = "03:00",
    val slots: List<ScheduleSlot> = emptyList()
)

data class ScheduleBoardData(
    val date: String = "",
    val hari: String = "",
    @SerializedName("time_slots") val timeSlots: List<String> = emptyList(),
    val rooms: List<RoomSchedule> = emptyList()
)

data class AdminStats(
    @SerializedName("total_users") val totalUsers: Int = 0,
    @SerializedName("today_bookings") val todayBookings: Int = 0,
    @SerializedName("total_bookings") val totalBookings: Int = 0,
    @SerializedName("today_revenue") val todayRevenue: Long = 0L,
    @SerializedName("total_movies") val totalMovies: Int = 0,
    @SerializedName("recent_bookings") val recentBookings: List<Booking> = emptyList()
)

// Request DTOs
data class LoginRequest(
    val identifier: String,
    val password: String
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("no_telepon") val noTelepon: String,
    val metadata: Map<String, Any?> = emptyMap()
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class LogoutRequest(
    @SerializedName("refresh_token") val refreshToken: String?
)

data class UpdateProfileRequest(
    val nama: String,
    @SerializedName("no_telepon") val noTelepon: String,
    val metadata: Map<String, Any?> = emptyMap()
)

data class ChangePasswordRequest(
    @SerializedName("old_password") val oldPassword: String,
    @SerializedName("new_password") val newPassword: String
)

data class AdminUserRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_telepon") val noTelepon: String,
    val password: String? = null,
    val role: String,
    @SerializedName("status_akun") val statusAkun: String,
    val metadata: Map<String, Any?> = emptyMap()
)

data class CategoryRequest(
    val nama: String,
    val deskripsi: String,
    val kapasitas: Int,
    @SerializedName("harga_per_kursi") val hargaPerKursi: Long,
    val metadata: Map<String, Any?> = emptyMap()
)

data class MovieRequest(
    val judul: String,
    val sinopsis: String,
    @SerializedName("durasi_menit") val durasiMenit: Int,
    @SerializedName("id_category") val idCategory: String,
    @SerializedName("poster_url") val posterUrl: String,
    @SerializedName("rating_usia") val ratingUsia: String,
    @SerializedName("status_tayang") val statusTayang: String,
    val metadata: Map<String, Any?> = emptyMap()
)

data class CreateBookingRequest(
    @SerializedName("id_movie") val idMovie: String,
    @SerializedName("id_category") val idCategory: String,
    @SerializedName("nama_ruang") val namaRuang: String,
    @SerializedName("tanggal_tayang") val tanggalTayang: String,
    @SerializedName("jam_tayang") val jamTayang: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    @SerializedName("nomor_kursi") val nomorKursi: String,
    val metadata: Map<String, Any?> = emptyMap()
)

data class UpdateBookingRequest(
    @SerializedName("id_category") val idCategory: String? = null,
    @SerializedName("nama_ruang") val namaRuang: String? = null,
    @SerializedName("tanggal_tayang") val tanggalTayang: String? = null,
    @SerializedName("jam_tayang") val jamTayang: String? = null,
    @SerializedName("jam_selesai") val jamSelesai: String? = null,
    @SerializedName("nomor_kursi") val nomorKursi: String? = null,
    @SerializedName("status_booking") val statusBooking: String? = null,
    @SerializedName("status_pembayaran") val statusPembayaran: String? = null,
    val metadata: Map<String, Any?>? = null
)
