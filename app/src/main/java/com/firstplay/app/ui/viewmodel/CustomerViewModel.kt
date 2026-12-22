package com.firstplay.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.firstplay.app.data.local.LocalFileStorage
import com.firstplay.app.data.model.*
import com.firstplay.app.data.repository.ApiResult
import com.firstplay.app.data.repository.FirstPlayRepository
import com.firstplay.app.util.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingDraft(
    val editingBookingId: String? = null,
    val selectedMovie: Movie? = null,
    val selectedCategory: Category? = null,
    val selectedRoom: RoomSchedule? = null,
    val selectedDate: String = FormatUtils.buildUpcomingDates(1).first().apiDate,
    val startSlot: String? = null,
    val endSlot: String? = null,
    val selectedSeats: List<String> = emptyList(),
    val occupiedSeats: Set<String> = emptySet(),
    val notes: String = "",
    val metadata: Map<String, String> = emptyMap(),
    val localProofPath: String? = null
) {
    val durationMinutes: Int
        get() {
            val s = startSlot?.let { FormatUtils.toOperationalMinutes(it) } ?: return 0
            val e = endSlot?.let { FormatUtils.toOperationalMinutes(it) } ?: return 0
            return (e - s).coerceAtLeast(0)
        }

    val estimatedTotal: Long
        get() {
            val cat = selectedCategory ?: return 0L
            val perHour = FormatUtils.metaLong(cat.metadata, "harga_per_jam", 0L)
            return FormatUtils.calculateEstimatedTotal(
                hargaPerKursi = cat.hargaPerKursi,
                seatCount = selectedSeats.size,
                hargaPerJam = perHour,
                durationMinutes = durationMinutes
            )
        }
}

data class CustomerUiState(
    val isLoading: Boolean = false,
    val movies: List<Movie> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedGenre: String = "Semua",
    val selectedCategoryFilterId: String? = null,
    val movieSearchQuery: String = "",
    val selectedMovieDetail: Movie? = null,
    val bookmarkedMovieIds: Set<String> = emptySet(),

    // Papan Jadwal
    val scheduleDate: String = FormatUtils.buildUpcomingDates(1).first().apiDate,
    val scheduleCategoryFilterId: String? = null,
    val scheduleBoard: ScheduleBoardData? = null,

    // Booking Stepper Draft
    val bookingDraft: BookingDraft = BookingDraft(),
    val createdBooking: Booking? = null,

    // Riwayat & Detail Pesanan
    val bookings: List<Booking> = emptyList(),
    val bookingSearchQuery: String = "",
    val bookingStatusFilter: String = "Semua",
    val selectedBookingDetail: Booking? = null,

    val errorMessage: String? = null,
    val successMessage: String? = null
)

class CustomerViewModel(
    private val repository: FirstPlayRepository,
    private val fileStorage: LocalFileStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomerUiState())
    val uiState: StateFlow<CustomerUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun showError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val catRes = repository.getCategories()
            val movRes = repository.getMovies(
                q = _uiState.value.movieSearchQuery,
                categoryId = _uiState.value.selectedCategoryFilterId,
                genre = _uiState.value.selectedGenre
            )
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    categories = (catRes as? ApiResult.Success)?.data ?: state.categories,
                    movies = (movRes as? ApiResult.Success)?.data ?: state.movies,
                    errorMessage = (movRes as? ApiResult.Error)?.message
                        ?: (catRes as? ApiResult.Error)?.message
                )
            }
        }
    }

    fun updateMovieSearch(query: String) {
        _uiState.update { it.copy(movieSearchQuery = query) }
        loadMoviesFiltered()
    }

    fun selectGenreFilter(genre: String) {
        _uiState.update { it.copy(selectedGenre = genre) }
        loadMoviesFiltered()
    }

    fun selectCategoryFilter(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryFilterId = categoryId) }
        loadMoviesFiltered()
    }

    private fun loadMoviesFiltered() {
        viewModelScope.launch {
            val s = _uiState.value
            when (val res = repository.getMovies(
                q = s.movieSearchQuery,
                categoryId = s.selectedCategoryFilterId,
                genre = s.selectedGenre
            )) {
                is ApiResult.Success -> _uiState.update { it.copy(movies = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun loadMovieDetail(movieId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getMovieById(movieId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedMovieDetail = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun toggleBookmark(movieId: String) {
        _uiState.update { state ->
            val next = state.bookmarkedMovieIds.toMutableSet()
            if (!next.add(movieId)) next.remove(movieId)
            state.copy(bookmarkedMovieIds = next)
        }
    }

    fun prepareBookingFromMovie(movie: Movie) {
        _uiState.update { state ->
            val cat = state.categories.find { it.idCategory == movie.idCategory }
            state.copy(
                scheduleCategoryFilterId = movie.idCategory,
                bookingDraft = state.bookingDraft.copy(
                    editingBookingId = null,
