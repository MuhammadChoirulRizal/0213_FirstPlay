package com.firstplay.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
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
import com.firstplay.app.data.model.Booking
import com.firstplay.app.ui.components.*
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.CustomerUiState
import com.firstplay.app.util.FormatUtils
import java.io.File

@Composable
fun BookingHistoryScreen(
    uiState: CustomerUiState,
    onSearchChange: (String) -> Unit,
    onStatusFilterSelect: (String) -> Unit,
    onBookingClick: (Booking) -> Unit,
    onDeleteBooking: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = remember { listOf("Semua", "Aktif", "Menunggu", "Dibatalkan") }
    var showSearch by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<Booking?>(null) }

    if (deleteCandidate != null) {
        val b = deleteCandidate!!
        ConfirmActionDialog(
            title = "Hapus Pesanan",
            message = "Apakah Anda yakin ingin menghapus pesanan ${b.kodeBooking} yang telah dibatalkan?",
            confirmText = "Hapus",
            confirmColor = CrimsonBooked,
            onConfirm = {
                deleteCandidate = null
                onDeleteBooking(b.idBooking)
            },
            onDismiss = { deleteCandidate = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgMidnight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Riwayat Pesanan",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Row {
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Muat ulang pesanan",
                        tint = TextPrimary
                    )
                }
                IconButton(onClick = { showSearch = !showSearch }) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Cari Pesanan",
                        tint = TextPrimary
                    )
                }
            }
        }

        if (showSearch || uiState.bookingSearchQuery.isNotBlank()) {
            SearchBarDark(
                query = uiState.bookingSearchQuery,
                onQueryChange = onSearchChange,
                placeholder = "Cari kode booking, ruangan, tanggal...",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                val active = uiState.bookingStatusFilter == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (active) PurplePrimary else SurfaceCard)
                        .border(1.dp, if (active) PurpleBright else BorderSubtle, RoundedCornerShape(20.dp))
                        .clickable { onStatusFilterSelect(tab) }
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = tab,
                        color = if (active) Color.White else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (uiState.isLoading && uiState.bookings.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PurpleBright)
            }
        } else if (uiState.bookings.isEmpty()) {
            Box(modifier = Modifier.padding(20.dp)) {
                EmptyStateBox(message = "Belum ada riwayat pesanan")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.bookings, key = { it.idBooking }) { booking ->
                    BookingHistoryCard(
                        booking = booking,
                        onClick = { onBookingClick(booking) },
                        onDeleteClick = { deleteCandidate = booking }
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingHistoryCard(
    booking: Booking,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val jamSelesai = FormatUtils.metaString(booking.metadata, "jam_selesai", "")
    val timeRange = if (jamSelesai.isNotBlank()) "${booking.jamTayang} - $jamSelesai" else booking.jamTayang

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = booking.kodeBooking,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            BookingStatusBadge(status = booking.statusBooking)
        }

        Text(
            text = "${FormatUtils.formatDisplayDate(booking.tanggalTayang)} • $timeRange",
            color = TextSecondary,
            fontSize = 12.sp
        )

        Text(
            text = "${booking.namaRuang} • ${booking.jumlahKursi} Kursi (${booking.movieJudul ?: "Film"})",
            color = TextSecondary,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = FormatUtils.formatRupiah(booking.totalHarga),
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            PaymentStatusBadge(status = booking.statusPembayaran)
        }

        if (booking.statusBooking == "DIBATALKAN") {
            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(color = BorderSubtle)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onDeleteClick,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonText),
                    border = BorderStroke(1.dp, CrimsonBooked),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hapus", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun BookingDetailScreen(
    booking: Booking?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onReschedule: (Booking) -> Unit,
    onCancelBooking: (String) -> Unit,
    onDeleteBooking: (String) -> Unit,
    onSaveReceipt: (Booking) -> Unit
) {
    var showCancelDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (booking == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgMidnight),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) CircularProgressIndicator(color = PurpleBright)
            else Text("Pesanan tidak ditemukan", color = TextSecondary)
        }
        return
    }

    val jamSelesai = FormatUtils.metaString(booking.metadata, "jam_selesai", "-")
    val durasiMenit = FormatUtils.metaLong(booking.metadata, "durasi_menit", 60L).toInt()
    val localProofPath = FormatUtils.metaString(booking.metadata, "bukti_lokal", "")

    if (showCancelDialog) {
        ConfirmActionDialog(
            title = "Batalkan Pesanan",
            message = "Apakah Anda yakin ingin membatalkan pesanan ${booking.kodeBooking}?",
            confirmText = "Ya, Batalkan",
            onConfirm = {
                showCancelDialog = false
                onCancelBooking(booking.idBooking)
            },
            onDismiss = { showCancelDialog = false }
        )
    }

    if (showDeleteDialog) {
        ConfirmActionDialog(
            title = "Hapus Pesanan",
            message = "Apakah Anda yakin ingin menghapus pesanan ${booking.kodeBooking} yang telah dibatalkan?",
            confirmText = "Hapus",
            confirmColor = CrimsonBooked,
            onConfirm = {
                showDeleteDialog = false
                onDeleteBooking(booking.idBooking)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        containerColor = BgMidnight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (booking.statusBooking != "DIBATALKAN") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BgElevated)
                        .border(1.dp, BorderSubtle)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DarkOutlinedButton(
                        text = "Ubah Jadwal",
                        onClick = { onReschedule(booking) },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { showCancelDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonBooked)
                    ) {
                        Text(
                            text = "Batalkan",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BgElevated)
                        .border(1.dp, BorderSubtle)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonBooked)
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hapus Pesanan",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "Detail Pesanan",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Kode Booking Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceCard)
                    .border(1.dp, PurplePrimary, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Kode Booking", color = TextSecondary, fontSize = 11.sp)
                    Text(
                        text = booking.kodeBooking,
                        color = TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = Icons.Filled.QrCode2,
                    contentDescription = "QR Booking",
                    tint = PurpleBright,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status Pesanan & Status Pembayaran side-by-side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Status Pesanan", color = TextSecondary, fontSize = 11.sp)
                    BookingStatusBadge(status = booking.statusBooking)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Status Pembayaran", color = TextSecondary, fontSize = 11.sp)
                    PaymentStatusBadge(status = booking.statusPembayaran)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Informasi Pesanan
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceCard)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Informasi Pesanan", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = BorderSubtle)
                DetailPairRow("Film", booking.movieJudul ?: "-")
                DetailPairRow("Kategori", booking.categoryNama ?: "-")
                DetailPairRow("Ruangan", booking.namaRuang)
                DetailPairRow("Tanggal", FormatUtils.formatDisplayDate(booking.tanggalTayang))
                DetailPairRow(
                    "Waktu",
                    "${booking.jamTayang} - $jamSelesai (${FormatUtils.formatBookingDuration(durasiMenit)})"
                )
                DetailPairRow("Kursi", booking.nomorKursi)
                DetailPairRow("Jumlah Peserta", "${booking.jumlahKursi} Orang")
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Ringkasan Harga
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceCard)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Ringkasan Harga", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = BorderSubtle)
                DetailPairRow("Harga / Kursi", FormatUtils.formatRupiah(booking.hargaPerKursi ?: 0L))
                DetailPairRow(
                    "Harga / Jam",
                    FormatUtils.formatRupiah(FormatUtils.metaLong(booking.categoryMetadata, "harga_per_jam", 0L))
                )
                DetailPairRow("Total Harga", FormatUtils.formatRupiah(booking.totalHarga), isHighlight = true)
            }

            Spacer(modifier = Modifier.height(14.dp))

            DynamicMetadataViewer(
                metadata = booking.metadata,
                title = "Metadata Pesanan",
                excludeKeys = setOf("bukti_lokal")
            )

            if (localProofPath.isNotBlank()) {
                val proofFile = File(localProofPath)
                if (proofFile.exists()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Bukti Pembayaran Lokal", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    AsyncImage(
                        model = proofFile,
                        contentDescription = "Bukti Pembayaran",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            DarkOutlinedButton(
                text = "Simpan Struk Lokal (MediaStore)",
                icon = Icons.Filled.Download,
                onClick = { onSaveReceipt(booking) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DetailPairRow(label: String, value: String, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            color = if (isHighlight) PurpleBright else TextPrimary,
            fontSize = if (isHighlight) 15.sp else 13.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.6f)
        )
    }
}
