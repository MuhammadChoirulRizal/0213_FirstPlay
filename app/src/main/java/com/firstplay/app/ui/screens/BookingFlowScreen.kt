package com.firstplay.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.firstplay.app.data.model.Movie
import com.firstplay.app.data.model.RoomSchedule
import com.firstplay.app.ui.components.*
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.CustomerUiState
import com.firstplay.app.util.FormatUtils
import java.io.File

@Composable
fun BookingFlowScreen(
    uiState: CustomerUiState,
    initialStep: Int = 2,
    onBack: () -> Unit,
    onSelectMovie: (Movie) -> Unit,
    onSelectRoom: (RoomSchedule) -> Unit,
    onDateSelect: (String) -> Unit,
    onSlotRangeSelected: (RoomSchedule, String, String) -> Unit,
    onToggleSeat: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onMetadataChange: (List<Pair<String, String>>) -> Unit,
    onAttachProof: (Uri) -> Unit,
    onValidationError: (String) -> Unit,
    onSubmitBooking: () -> Unit,
    onGoToHistory: () -> Unit
) {
    val draft = uiState.bookingDraft
    var currentStep by remember {
        mutableIntStateOf(
            when {
                draft.selectedRoom != null && draft.startSlot != null && draft.endSlot != null -> initialStep
                draft.selectedRoom != null -> 1
                else -> 0
            }
        )
    }
    var showRoomPreview by remember { mutableStateOf(false) }

    val proofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) onAttachProof(uri)
    }

    // Jika booking baru saja sukses dibuat, tampilkan ringkasan sukses
    val created = uiState.createdBooking
    if (created != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgMidnight)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceCard)
                    .border(1.dp, PurpleBright, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(EmeraldBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Sukses",
                        tint = EmeraldText,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Pemesanan Berhasil!",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = created.kodeBooking,
                    color = PurpleBright,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "${created.namaRuang} • ${FormatUtils.formatDisplayDate(created.tanggalTayang)}\nJam ${created.jamTayang} • Kursi ${created.nomorKursi}\nTotal: ${FormatUtils.formatRupiah(created.totalHarga)}",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(22.dp))
                GradientPrimaryButton(
                    text = "Lihat Riwayat Pesanan",
                    onClick = onGoToHistory,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    Scaffold(
        containerColor = BgMidnight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgElevated)
                    .border(1.dp, BorderSubtle)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                val perHour = FormatUtils.metaLong(draft.selectedCategory?.metadata, "harga_per_jam", 0L)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryMiniCol(
                        label = "Durasi",
                        value = if (draft.durationMinutes > 0) FormatUtils.formatBookingDuration(draft.durationMinutes) else "-"
                    )
                    SummaryMiniCol(
                        label = "Harga / Kursi",
                        value = FormatUtils.formatRupiah(draft.selectedCategory?.hargaPerKursi ?: 0L)
                    )
                    SummaryMiniCol(
                        label = "Harga / Jam",
                        value = FormatUtils.formatRupiah(perHour)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Total Harga", color = TextSecondary, fontSize = 11.sp)
                        Text(
                            text = FormatUtils.formatRupiah(draft.estimatedTotal),
                            color = TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val ctaLabel = when (currentStep) {
                        0 -> "Lanjut ke Waktu"
                        1 -> "Lanjut Pilih Kursi"
                        2 -> "Lanjut ke Konfirmasi"
                        else -> if (draft.editingBookingId != null) "Simpan Jadwal" else "Konfirmasi Pesanan"
                    }

                    GradientPrimaryButton(
                        text = ctaLabel,
                        onClick = {
                            when (currentStep) {
                                0 -> {
                                    if (draft.selectedMovie == null || draft.selectedRoom == null) {
                                        onValidationError("Pilih layanan tontonan (film) dan ruangan terlebih dahulu")
                                    } else {
                                        currentStep++
                                    }
                                }
                                1 -> {
                                    if (draft.startSlot == null || draft.endSlot == null) {
                                        onValidationError("Pilih rentang slot waktu 30 menit terlebih dahulu")
                                    } else {
                                        currentStep++
                                    }
                                }
                                2 -> {
                                    if (draft.selectedSeats.isEmpty()) {
                                        onValidationError("Pilih minimal 1 kursi sebelum konfirmasi")
                                    } else {
                                        currentStep++
                                    }
                                }
                                else -> onSubmitBooking()
                            }
                        },
                        isLoading = uiState.isLoading,
                        modifier = Modifier.widthIn(min = 156.dp, max = 186.dp),
                        height = 46.dp
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (currentStep > 0) currentStep-- else onBack()
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = if (draft.editingBookingId != null) "Ubah Jadwal Pesanan" else "Pemesanan Ruangan",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Stepper 4 Langkah: Ruangan -> Waktu -> Kursi -> Konfirmasi
            BookingStepperHeader(
                currentStep = currentStep,
                onStepClick = { step -> currentStep = step }
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (currentStep) {
                0 -> StepSelectRoomAndMovie(
                    uiState = uiState,
                    onSelectMovie = onSelectMovie,
                    onSelectRoom = onSelectRoom
                )
                1 -> StepSelectDateTime(
                    uiState = uiState,
                    onDateSelect = onDateSelect,
                    onSlotRangeSelected = onSlotRangeSelected
                )
                2 -> StepSelectSeats(
                    uiState = uiState,
                    showRoomPreview = showRoomPreview,
                    onToggleRoomPreview = { showRoomPreview = !showRoomPreview },
                    onToggleSeat = onToggleSeat
                )
                3 -> StepConfirmBooking(
                    uiState = uiState,
                    onNotesChange = onNotesChange,
                    onMetadataChange = onMetadataChange,
                    onPickProof = { proofPicker.launch("image/*") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun BookingStepperHeader(
    currentStep: Int,
    onStepClick: (Int) -> Unit
) {
    val steps = listOf("Ruangan", "Waktu", "Kursi", "Konfirmasi")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, label ->
            val active = idx == currentStep
            val passed = idx < currentStep
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onStepClick(idx) }
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                active || passed -> PurplePrimary
                                else -> SurfaceCard
                            }
                        )
                        .border(
                            1.5.dp,
                            if (active || passed) PurpleBright else BorderSubtle,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (passed) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = "${idx + 1}",
                            color = if (active) Color.White else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    color = if (active) TextPrimary else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                )
            }

            if (idx < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 16.dp, start = 4.dp, end = 4.dp)
                        .height(2.dp)
                        .background(if (idx < currentStep) PurpleBright else BorderSubtle)
                )
            }
        }
    }
}

@Composable
private fun StepSelectRoomAndMovie(
    uiState: CustomerUiState,
    onSelectMovie: (Movie) -> Unit,
    onSelectRoom: (RoomSchedule) -> Unit
) {
    val draft = uiState.bookingDraft
    val rooms = uiState.scheduleBoard?.rooms.orEmpty()

    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Pilih Layanan Tontonan (Film)", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.movies, key = { it.idMovie }) { movie ->
                val selected = draft.selectedMovie?.idMovie == movie.idMovie
                Column(
                    modifier = Modifier
                        .width(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) PurpleSoftBg else SurfaceCard)
                        .border(
                            1.5.dp,
                            if (selected) PurpleBright else BorderSubtle,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectMovie(movie) }
                        .padding(8.dp)
                ) {
                    PosterAsyncImage(
                        pathOrUrl = movie.posterUrl,
                        contentDescription = movie.judul,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = movie.judul,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Text("Pilih Ruangan", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        if (rooms.isEmpty()) {
            EmptyStateBox(message = "Memuat daftar ruangan...")
        } else {
            rooms.forEach { room ->
                val selected = draft.selectedRoom?.namaRuang == room.namaRuang
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) PurpleSoftBg else SurfaceCard)
                        .border(
                            1.5.dp,
                            if (selected) PurpleBright else BorderSubtle,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectRoom(room) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${room.namaRuang} (${room.categoryNama})",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${room.fasilitas} • ${room.aturanRokok}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Kapasitas ${room.kapasitas} kursi • ${FormatUtils.formatRupiah(room.hargaPerKursi)}/kursi",
                            color = PurpleBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.MeetingRoom,
                        contentDescription = null,
                        tint = if (selected) PurpleBright else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun StepSelectDateTime(
    uiState: CustomerUiState,
    onDateSelect: (String) -> Unit,
    onSlotRangeSelected: (RoomSchedule, String, String) -> Unit
) {
    val draft = uiState.bookingDraft
    val dates = remember { FormatUtils.buildUpcomingDates(7) }
    val room = uiState.scheduleBoard?.rooms?.find { it.namaRuang == draft.selectedRoom?.namaRuang }
        ?: draft.selectedRoom

    var startMin by remember(draft.startSlot) {
        mutableStateOf(draft.startSlot?.let { FormatUtils.toOperationalMinutes(it) })
    }
    var endMin by remember(draft.endSlot) {
        mutableStateOf(draft.endSlot?.let { FormatUtils.toOperationalMinutes(it) })
    }

    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Pilih Tanggal", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(dates) { item ->
                val selected = uiState.scheduleDate == item.apiDate
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) PurplePrimary else SurfaceCard)
                        .border(1.dp, if (selected) PurpleBright else BorderSubtle, RoundedCornerShape(12.dp))
                        .clickable { onDateSelect(item.apiDate) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(item.dayName, color = if (selected) Color.White else TextSecondary, fontSize = 11.sp)
                    Text(item.dayMonth, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (room == null) {
            EmptyStateBox(message = "Pilih ruangan pada langkah 1 terlebih dahulu")
        } else {
            Text(
                text = "Pilih Slot 30 Menit (${room.namaRuang})",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            // Grid 4 kolom slot waktu
            val rows = room.slots.chunked(4)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chunk.forEach { slot ->
                            val isSelected = startMin != null && endMin != null &&
                                slot.opMinutes in startMin!! until endMin!!
                            val (bg, fg) = when {
                                isSelected -> PurplePrimary to Color.White
                                slot.status == "TERSEDIA" -> EmeraldBg to EmeraldText
                                slot.status == "TERPESAN" -> CrimsonBg to CrimsonText
                                else -> SlateMaintBg to TextMuted
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg)
                                    .border(1.dp, if (isSelected) PurpleBright else BorderSubtle, RoundedCornerShape(10.dp))
                                    .clickable(enabled = slot.status == "TERSEDIA") {
                                        if (startMin == null || slot.opMinutes < startMin!!) {
                                            startMin = slot.opMinutes
                                            endMin = slot.opMinutes + 30
                                        } else {
                                            val candidateEnd = slot.opMinutes + 30
                                            val valid = room.slots
                                                .filter { it.opMinutes in startMin!! until candidateEnd }
                                                .all { it.status == "TERSEDIA" }
                                            if (valid) {
                                                endMin = candidateEnd
                                            } else {
                                                startMin = slot.opMinutes
                                                endMin = slot.opMinutes + 30
                                            }
                                        }
                                        onSlotRangeSelected(
                                            room,
                                            FormatUtils.formatClock(startMin!!),
                                            FormatUtils.formatClock(endMin!!)
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = slot.slotTime,
                                    color = fg,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        repeat(4 - chunk.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepSelectSeats(
    uiState: CustomerUiState,
    showRoomPreview: Boolean,
    onToggleRoomPreview: () -> Unit,
    onToggleSeat: (String) -> Unit
) {
    val draft = uiState.bookingDraft
    val room = draft.selectedRoom
    val category = draft.selectedCategory
    val kapasitas = room?.kapasitas ?: category?.kapasitas ?: 8
    val seatRows = remember(kapasitas) { FormatUtils.generateSeatRows(kapasitas) }

    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Card Ringkasan Pilihan (kiri di tablet / atas di portrait)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Ringkasan Pilihan",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            SummaryRowPair("Film", draft.selectedMovie?.judul ?: "-")
            SummaryRowPair("Kategori", category?.nama ?: "-")
            SummaryRowPair("Ruangan", room?.namaRuang ?: "-")
            SummaryRowPair("Tanggal", FormatUtils.formatDisplayDate(draft.selectedDate))
            SummaryRowPair(
                "Waktu",
                if (draft.startSlot != null && draft.endSlot != null) {
                    "${draft.startSlot} - ${draft.endSlot} (${FormatUtils.formatBookingDuration(draft.durationMinutes)})"
                } else "-"
            )
            SummaryRowPair("Kapasitas", "1 - $kapasitas orang")
        }

        // Card Pilih Kursi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Pilih Kursi",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Legend
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SeatLegendItem(EmeraldAvailable, "Tersedia")
                SeatLegendItem(PurplePrimary, "Dipilih")
                SeatLegendItem(CrimsonBooked, "Terpesan")
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Layar indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("LAYAR / SCREEN TV", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Seat rows A, B, C...
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                seatRows.forEach { (rowLetter, seats) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = rowLetter,
                            color = TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(24.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            seats.forEach { code ->
                                val isOccupied = draft.occupiedSeats.contains(code)
                                val isSelected = draft.selectedSeats.contains(code)
                                val (bg, border, fg) = when {
                                    isOccupied -> Triple(CrimsonBg, CrimsonBooked, CrimsonText)
                                    isSelected -> Triple(PurplePrimary, PurpleGlow, Color.White)
                                    else -> Triple(EmeraldBg, EmeraldAvailable, EmeraldText)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(width = 52.dp, height = 42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bg)
                                        .border(1.5.dp, border, RoundedCornerShape(10.dp))
                                        .clickable(enabled = !isOccupied) { onToggleSeat(code) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = code,
                                        color = fg,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            TextButton(onClick = onToggleRoomPreview) {
                Icon(
                    imageVector = Icons.Filled.MeetingRoom,
                    contentDescription = null,
                    tint = PurpleBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showRoomPreview) "Tutup tampilan ruangan" else "Tampilan ruangan",
                    color = PurpleBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (showRoomPreview && room != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceDark)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${room.namaRuang} • ${room.categoryNama}",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Fasilitas: ${room.fasilitas}", color = TextSecondary, fontSize = 12.sp)
                    Text("Aturan Rokok: ${room.aturanRokok}", color = EmeraldText, fontSize = 12.sp)
                    Text("Jam Operasional: ${room.jamBuka} – ${room.jamTutup}", color = TextMuted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun StepConfirmBooking(
    uiState: CustomerUiState,
    onNotesChange: (String) -> Unit,
    onMetadataChange: (List<Pair<String, String>>) -> Unit,
    onPickProof: () -> Unit
) {
    val draft = uiState.bookingDraft
    var metaEntries by remember(draft.metadata) {
        mutableStateOf(draft.metadata.entries.map { it.key to it.value })
    }

    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Konfirmasi Detail Pesanan", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            HorizontalDivider(color = BorderSubtle)
            SummaryRowPair("Film", draft.selectedMovie?.judul ?: "-")
            SummaryRowPair("Kategori", draft.selectedCategory?.nama ?: "-")
            SummaryRowPair("Ruangan", draft.selectedRoom?.namaRuang ?: "-")
            SummaryRowPair("Tanggal", FormatUtils.formatDisplayDate(draft.selectedDate))
            SummaryRowPair("Jam", "${draft.startSlot ?: "-"} – ${draft.endSlot ?: "-"}")
            SummaryRowPair("Kursi (${draft.selectedSeats.size})", draft.selectedSeats.joinToString(", "))
            SummaryRowPair("Estimasi Total", FormatUtils.formatRupiah(draft.estimatedTotal))
        }

        DarkInputField(
            value = draft.notes,
            onValueChange = onNotesChange,
            label = "Catatan Pemesanan (Opsional)",
            placeholder = "Contoh: Siapkan snack atau setup PS5",
            singleLine = false,
            maxLines = 3
        )

        DynamicMetadataEditor(
            entries = metaEntries,
            onEntriesChange = {
                metaEntries = it
                onMetadataChange(it)
            },
            title = "Field Dinamis Booking (Metadata)"
        )

        // Upload bukti pembayaran lokal (REQ-30)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Bukti Pembayaran Lokal (Opsional)",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            DarkOutlinedButton(
                text = if (draft.localProofPath != null) "Ganti File Bukti" else "Pilih Gambar Bukti Pembayaran",
                icon = Icons.Filled.UploadFile,
                onClick = onPickProof,
                modifier = Modifier.fillMaxWidth()
            )
            draft.localProofPath?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    AsyncImage(
                        model = file,
                        contentDescription = "Bukti Pembayaran Lokal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun SeatLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}

@Composable
private fun SummaryRowPair(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.weight(0.38f)
        )
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.62f)
        )
    }
}

@Composable
private fun SummaryMiniCol(label: String, value: String) {
    Column {
        Text(text = label, color = TextMuted, fontSize = 11.sp)
        Text(text = value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
