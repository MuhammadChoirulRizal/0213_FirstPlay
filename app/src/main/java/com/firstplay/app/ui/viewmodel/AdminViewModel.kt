package com.firstplay.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.firstplay.app.data.local.LocalFileStorage
import com.firstplay.app.data.model.*
import com.firstplay.app.data.repository.ApiResult
import com.firstplay.app.data.repository.FirstPlayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val isLoading: Boolean = false,
    val stats: AdminStats = AdminStats(),

    val users: List<User> = emptyList(),
    val userSearchQuery: String = "",
    val userRoleFilter: String = "Semua",

    val categories: List<Category> = emptyList(),
    val categorySearchQuery: String = "",

    val movies: List<Movie> = emptyList(),
    val movieSearchQuery: String = "",
    val movieCategoryFilterId: String? = null,
    val pickedLocalPosterPath: String? = null,

    val bookings: List<Booking> = emptyList(),
    val bookingSearchQuery: String = "",
    val bookingStatusFilter: String = "Semua",

    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AdminViewModel(
    private val repository: FirstPlayRepository,
    private val fileStorage: LocalFileStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getAdminStats()) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, stats = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    // --- USERS CRUDS ---
    fun loadUsers(
        query: String = _uiState.value.userSearchQuery,
        roleFilter: String = _uiState.value.userRoleFilter
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(userSearchQuery = query, userRoleFilter = roleFilter, isLoading = true) }
            val apiRole = if (roleFilter == "ADMIN" || roleFilter == "CUSTOMER") roleFilter else null
            when (val res = repository.getUsers(q = query, role = apiRole)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, users = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveUser(
        editingId: String?,
        nama: String,
        email: String,
        noTelepon: String,
        password: String?,
        role: String,
        statusAkun: String,
        metadata: Map<String, Any?>
    ) {
        if (nama.isBlank() || email.isBlank() || noTelepon.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama, email, dan no. telepon wajib diisi") }
            return
        }
        if (editingId == null && (password.isNullOrBlank() || password.length < 6)) {
            _uiState.update { it.copy(errorMessage = "Password minimal 6 karakter untuk user baru") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = AdminUserRequest(
                nama = nama.trim(),
                email = email.trim(),
                noTelepon = noTelepon.trim(),
                password = password?.takeIf { it.isNotBlank() },
                role = role,
                statusAkun = statusAkun,
                metadata = metadata
            )
            val res = if (editingId == null) repository.createUser(req) else repository.updateUser(editingId, req)
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (editingId == null) "User berhasil ditambahkan" else "User berhasil diperbarui"
                        )
                    }
                    loadUsers()
                    loadDashboard()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteUser(userId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.data) }
                    loadUsers()
                    loadDashboard()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    // --- CATEGORIES CRUDS ---
    fun loadCategories(query: String = _uiState.value.categorySearchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(categorySearchQuery = query, isLoading = true) }
            when (val res = repository.getCategories(q = query)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, categories = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveCategory(
        editingId: String?,
        nama: String,
        deskripsi: String,
        kapasitas: Int,
        hargaPerKursi: Long,
        metadata: Map<String, Any?>
    ) {
        if (nama.isBlank() || kapasitas <= 0) {
            _uiState.update { it.copy(errorMessage = "Nama kategori dan kapasitas > 0 wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = CategoryRequest(nama.trim(), deskripsi.trim(), kapasitas, hargaPerKursi, metadata)
            val res = if (editingId == null) repository.createCategory(req) else repository.updateCategory(editingId, req)
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (editingId == null) "Kategori ditambahkan" else "Kategori diperbarui"
                        )
                    }
                    loadCategories()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteCategory(categoryId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.data) }
                    loadCategories()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    // --- MOVIES CRUDS ---
    fun loadMovies(
        query: String = _uiState.value.movieSearchQuery,
        categoryId: String? = _uiState.value.movieCategoryFilterId
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(movieSearchQuery = query, movieCategoryFilterId = categoryId, isLoading = true) }
            if (_uiState.value.categories.isEmpty()) {
                (repository.getCategories() as? ApiResult.Success)?.let { cats ->
                    _uiState.update { it.copy(categories = cats.data) }
                }
            }
            when (val res = repository.getMovies(q = query, categoryId = categoryId, includeInactive = true)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, movies = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun pickLocalPoster(uri: Uri) {
        val savedPath = fileStorage.saveUriToInternalFile(uri, "posters", "poster")
        if (savedPath != null) {
            _uiState.update {
                it.copy(
                    pickedLocalPosterPath = savedPath,
                    successMessage = "Poster disimpan ke penyimpanan lokal"
                )
            }
        } else {
            _uiState.update { it.copy(errorMessage = "Gagal menyimpan file poster lokal") }
        }
    }

    fun clearPickedPoster() {
        _uiState.update { it.copy(pickedLocalPosterPath = null) }
    }

    fun saveMovie(
        editingId: String?,
        judul: String,
        sinopsis: String,
        durasiMenit: Int,
        idCategory: String,
        posterUrl: String,
        ratingUsia: String,
        statusTayang: String,
        metadata: Map<String, Any?>
    ) {
        if (judul.isBlank() || sinopsis.isBlank() || durasiMenit <= 0 || idCategory.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul, sinopsis, durasi > 0, dan kategori wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = MovieRequest(
                judul = judul.trim(),
                sinopsis = sinopsis.trim(),
                durasiMenit = durasiMenit,
                idCategory = idCategory,
                posterUrl = posterUrl.trim(),
                ratingUsia = ratingUsia,
                statusTayang = statusTayang,
                metadata = metadata
            )
            val res = if (editingId == null) repository.createMovie(req) else repository.updateMovie(editingId, req)
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pickedLocalPosterPath = null,
                            successMessage = if (editingId == null) "Film berhasil ditambahkan" else "Film berhasil diperbarui"
                        )
                    }
                    loadMovies()
                    loadDashboard()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteMovie(movieId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteMovie(movieId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.data) }
                    loadMovies()
                    loadDashboard()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    // --- BOOKINGS CRUDS ---
    fun loadBookings(
        query: String = _uiState.value.bookingSearchQuery,
        status: String = _uiState.value.bookingStatusFilter
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(bookingSearchQuery = query, bookingStatusFilter = status, isLoading = true) }
            val apiStatus = when (status) {
                "Aktif" -> "DIKONFIRMASI"
                "Menunggu" -> "MENUNGGU"
                "Dibatalkan" -> "DIBATALKAN"
                else -> null
            }
            when (val res = repository.getBookings(q = query, status = apiStatus)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, bookings = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun updateBookingStatus(
        bookingId: String,
        statusBooking: String,
        statusPembayaran: String,
        metadata: Map<String, Any?>? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = repository.updateBooking(
                bookingId,
                UpdateBookingRequest(
                    statusBooking = statusBooking,
                    statusPembayaran = statusPembayaran,
                    metadata = metadata
                )
            )
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = "Status booking berhasil diperbarui")
                    }
                    loadBookings()
                    loadDashboard()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteBookingPermanent(bookingId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteBooking(bookingId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Booking berhasil dihapus") }
                    loadBookings()
                    loadDashboard()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    class Factory(
        private val repository: FirstPlayRepository,
        private val fileStorage: LocalFileStorage
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdminViewModel(repository, fileStorage) as T
        }
    }
}
