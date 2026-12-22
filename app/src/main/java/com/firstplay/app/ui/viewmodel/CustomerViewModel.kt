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
                    selectedMovie = movie,
                    selectedCategory = cat,
                    selectedSeats = emptyList()
                )
            )
        }
        loadScheduleBoard()
    }

    fun loadScheduleBoard(
        date: String = _uiState.value.scheduleDate,
        categoryId: String? = _uiState.value.scheduleCategoryFilterId,
        excludeBookingId: String? = _uiState.value.bookingDraft.editingBookingId
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    scheduleDate = date,
                    scheduleCategoryFilterId = categoryId,
                    errorMessage = null
                )
            }
            if (_uiState.value.categories.isEmpty()) {
                val cats = repository.getCategories()
                if (cats is ApiResult.Success) {
                    _uiState.update { it.copy(categories = cats.data) }
                }
            }
            if (_uiState.value.movies.isEmpty()) {
                val movs = repository.getMovies()
                if (movs is ApiResult.Success) {
                    _uiState.update { it.copy(movies = movs.data) }
                }
            }
            when (val res = repository.getScheduleBoard(date, categoryId, excludeBookingId = excludeBookingId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, scheduleBoard = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun selectScheduleSlotRange(room: RoomSchedule, startSlot: String, endSlot: String) {
        val cat = _uiState.value.categories.find { it.idCategory == room.idCategory }
        val startMin = FormatUtils.toOperationalMinutes(startSlot) ?: return
        val endMin = FormatUtils.toOperationalMinutes(endSlot) ?: return
        val occupied = room.slots
            .filter { it.opMinutes in startMin until endMin }
            .flatMap { it.occupiedSeats }
            .toSet()

        val defaultMovie = _uiState.value.bookingDraft.selectedMovie
            ?: _uiState.value.movies.firstOrNull { it.idCategory == room.idCategory }
            ?: _uiState.value.movies.firstOrNull()

        _uiState.update { state ->
            state.copy(
                bookingDraft = state.bookingDraft.copy(
                    selectedCategory = cat,
                    selectedRoom = room,
                    selectedMovie = defaultMovie,
                    selectedDate = state.scheduleDate,
                    startSlot = startSlot,
                    endSlot = endSlot,
                    occupiedSeats = occupied,
                    selectedSeats = emptyList()
                ),
                createdBooking = null
            )
        }
    }

    fun updateDraftMovie(movie: Movie) {
        _uiState.update { state ->
            state.copy(
                bookingDraft = state.bookingDraft.copy(selectedMovie = movie)
            )
        }
    }

    fun updateDraftRoom(room: RoomSchedule) {
        val cat = _uiState.value.categories.find { it.idCategory == room.idCategory }
        _uiState.update { state ->
            state.copy(
                bookingDraft = state.bookingDraft.copy(
                    selectedRoom = room,
                    selectedCategory = cat,
                    startSlot = null,
                    endSlot = null,
                    selectedSeats = emptyList()
                )
            )
        }
    }

    fun toggleSeat(seatCode: String) {
        _uiState.update { state ->
            val draft = state.bookingDraft
            if (draft.occupiedSeats.contains(seatCode)) return@update state
            val maxCap = draft.selectedRoom?.kapasitas ?: draft.selectedCategory?.kapasitas ?: 4
            val current = draft.selectedSeats.toMutableList()
            if (current.contains(seatCode)) {
                current.remove(seatCode)
            } else {
                if (current.size >= maxCap) {
                    return@update state.copy(errorMessage = "Maksimal $maxCap kursi untuk ruangan ini")
                }
                current.add(seatCode)
            }
            state.copy(bookingDraft = draft.copy(selectedSeats = current))
        }
    }

    fun updateDraftNotes(notes: String) {
        _uiState.update { it.copy(bookingDraft = it.bookingDraft.copy(notes = notes)) }
    }

    fun updateDraftMetadata(entries: List<Pair<String, String>>) {
        _uiState.update {
            it.copy(bookingDraft = it.bookingDraft.copy(metadata = entries.toMap()))
        }
    }

    fun attachLocalPaymentProof(uri: Uri) {
        val path = fileStorage.saveUriToInternalFile(uri, "payment_proofs", "bukti")
        if (path == null) {
