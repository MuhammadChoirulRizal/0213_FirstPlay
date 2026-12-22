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
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgElevated)
                    .border(1.dp, BorderSubtle)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .navigationBarsPadding()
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Harga", color = TextSecondary, fontSize = 11.sp)
                        Text(
                            text = FormatUtils.formatRupiah(draft.estimatedTotal),
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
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
                        modifier = Modifier.width(196.dp),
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
