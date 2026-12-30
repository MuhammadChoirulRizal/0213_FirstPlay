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
            _uiState.update { it.copy(errorMessage = "Gagal membaca file bukti pembayaran") }
            return
        }
        _uiState.update {
            it.copy(
                bookingDraft = it.bookingDraft.copy(localProofPath = path),
                successMessage = "Bukti pembayaran disimpan secara lokal"
            )
        }
    }

    fun submitBooking() {
        val draft = _uiState.value.bookingDraft
        val movie = draft.selectedMovie
        val category = draft.selectedCategory
        val room = draft.selectedRoom
        val start = draft.startSlot
        val end = draft.endSlot

        if (movie == null || category == null || room == null || start == null || end == null) {
            _uiState.update { it.copy(errorMessage = "Lengkapi film, ruangan, dan slot waktu terlebih dahulu") }
            return
        }
        if (draft.selectedSeats.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Pilih minimal 1 kursi") }
            return
        }

        val metaMap = mutableMapOf<String, Any?>()
        draft.metadata.forEach { (k, v) -> metaMap[k] = v }
        if (draft.notes.isNotBlank()) metaMap["catatan"] = draft.notes.trim()
        if (!draft.localProofPath.isNullOrBlank()) metaMap["bukti_lokal"] = draft.localProofPath

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (draft.editingBookingId != null) {
                repository.updateBooking(
                    draft.editingBookingId,
                    UpdateBookingRequest(
                        idCategory = category.idCategory,
                        namaRuang = room.namaRuang,
                        tanggalTayang = draft.selectedDate,
                        jamTayang = start,
                        jamSelesai = end,
                        nomorKursi = draft.selectedSeats.joinToString(","),
                        metadata = metaMap
                    )
                )
            } else {
                repository.createBooking(
                    CreateBookingRequest(
                        idMovie = movie.idMovie,
                        idCategory = category.idCategory,
                        namaRuang = room.namaRuang,
                        tanggalTayang = draft.selectedDate,
                        jamTayang = start,
                        jamSelesai = end,
                        nomorKursi = draft.selectedSeats.joinToString(","),
                        metadata = metaMap
                    )
                )
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            createdBooking = result.data,
                            bookingDraft = BookingDraft(),
                            successMessage = if (draft.editingBookingId != null) {
                                "Jadwal pesanan berhasil diperbarui"
                            } else {
                                "Booking berhasil! Kode: ${result.data.kodeBooking}"
                            }
                        )
                    }
                    loadMyBookings()
                    loadScheduleBoard()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun loadMyBookings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val s = _uiState.value
            val apiStatus = when (s.bookingStatusFilter) {
                "Aktif" -> "DIKONFIRMASI"
                "Menunggu" -> "MENUNGGU"
                "Dibatalkan" -> "DIBATALKAN"
                else -> null
            }
            when (val res = repository.getBookings(q = s.bookingSearchQuery, status = apiStatus)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, bookings = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun updateBookingSearch(q: String) {
        _uiState.update { it.copy(bookingSearchQuery = q) }
        loadMyBookings()
    }

    fun selectBookingStatusFilter(status: String) {
        _uiState.update { it.copy(bookingStatusFilter = status) }
        loadMyBookings()
    }

    fun loadBookingDetail(bookingId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getBookingById(bookingId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedBookingDetail = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun startReschedule(booking: Booking) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            if (_uiState.value.categories.isEmpty()) {
                (repository.getCategories() as? ApiResult.Success)?.let { res ->
                    _uiState.update { it.copy(categories = res.data) }
                }
            }
            if (_uiState.value.movies.isEmpty()) {
                (repository.getMovies() as? ApiResult.Success)?.let { res ->
                    _uiState.update { it.copy(movies = res.data) }
                }
            }
            val dateStr = booking.tanggalTayang.take(10)
            val boardRes = repository.getScheduleBoard(
                date = dateStr,
                categoryId = booking.idCategory,
                excludeBookingId = booking.idBooking
            )
            val board = (boardRes as? ApiResult.Success)?.data
            val cat = _uiState.value.categories.find { it.idCategory == booking.idCategory }
            val movie = _uiState.value.movies.find { it.idMovie == booking.idMovie }
            val matchedRoom = board?.rooms?.find { it.namaRuang.equals(booking.namaRuang, ignoreCase = true) }
            val endTime = FormatUtils.metaString(booking.metadata, "jam_selesai", "")
            val startStr = booking.jamTayang.take(5)
            val seats = booking.nomorKursi.split(",").map { it.trim() }.filter { it.isNotEmpty() }

            val startMin = FormatUtils.toOperationalMinutes(startStr)
            val endMin = endTime.takeIf { it.isNotBlank() }?.let { FormatUtils.toOperationalMinutes(it) }
            val occupied = if (matchedRoom != null && startMin != null && endMin != null) {
                matchedRoom.slots
                    .filter { it.opMinutes in startMin until endMin }
                    .flatMap { it.occupiedSeats }
                    .toSet()
            } else {
                emptySet()
            }

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    scheduleDate = dateStr,
                    scheduleCategoryFilterId = booking.idCategory,
                    scheduleBoard = board ?: state.scheduleBoard,
                    createdBooking = null,
                    bookingDraft = BookingDraft(
                        editingBookingId = booking.idBooking,
                        selectedMovie = movie,
                        selectedCategory = cat,
                        selectedRoom = matchedRoom,
                        selectedDate = dateStr,
                        startSlot = startStr,
                        endSlot = endTime.ifBlank { null },
                        selectedSeats = seats,
                        occupiedSeats = occupied,
                        notes = FormatUtils.metaString(booking.metadata, "catatan", ""),
                        localProofPath = FormatUtils.metaString(booking.metadata, "bukti_lokal", "").ifBlank { null }
                    )
                )
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteBooking(bookingId, mode = "cancel")) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedBookingDetail = res.data,
                            successMessage = "Pesanan berhasil dibatalkan"
                        )
                    }
                    loadMyBookings()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun deleteBooking(bookingId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteBooking(bookingId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedBookingDetail = null,
                            successMessage = "Pesanan berhasil dihapus"
                        )
                    }
                    loadMyBookings()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun saveBookingReceiptLocally(booking: Booking) {
        val jamSelesai = FormatUtils.metaString(booking.metadata, "jam_selesai", "-")
        val text = buildString {
            appendLine("=== BUKTI RESERVASI FIRSTPLAY ===")
            appendLine("Kode Booking : ${booking.kodeBooking}")
            appendLine("Film         : ${booking.movieJudul ?: "-"}")
            appendLine("Kategori     : ${booking.categoryNama ?: "-"}")
            appendLine("Ruangan      : ${booking.namaRuang}")
            appendLine("Tanggal      : ${booking.tanggalTayang}")
            appendLine("Waktu        : ${booking.jamTayang} - $jamSelesai")
            appendLine("Kursi        : ${booking.nomorKursi} (${booking.jumlahKursi} kursi)")
            appendLine("Total Harga  : ${FormatUtils.formatRupiah(booking.totalHarga)}")
            appendLine("Status       : ${booking.statusBooking} / ${booking.statusPembayaran}")
        }
        val path = fileStorage.saveTextReceiptToMediaStore(booking.kodeBooking, text)
        _uiState.update {
            if (path != null) it.copy(successMessage = "Struk disimpan di $path")
            else it.copy(errorMessage = "Gagal menyimpan struk lokal")
        }
    }

    class Factory(
        private val repository: FirstPlayRepository,
        private val fileStorage: LocalFileStorage
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CustomerViewModel(repository, fileStorage) as T
        }
    }
}
