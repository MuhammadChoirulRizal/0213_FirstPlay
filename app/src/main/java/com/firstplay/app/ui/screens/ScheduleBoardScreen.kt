package com.firstplay.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.firstplay.app.data.model.RoomSchedule
import com.firstplay.app.ui.components.EmptyStateBox
import com.firstplay.app.ui.components.GradientPrimaryButton
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.CustomerUiState
import com.firstplay.app.util.FormatUtils

@Composable
fun ScheduleBoardScreen(
    uiState: CustomerUiState,
    onBack: () -> Unit,
    onDateSelect: (String) -> Unit,
    onCategoryFilterSelect: (String?) -> Unit,
    onSlotRangeSelected: (RoomSchedule, String, String) -> Unit,
    onProceedToSeats: () -> Unit,
    onRefresh: () -> Unit
) {
    val upcomingDates = remember { FormatUtils.buildUpcomingDates(7) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    // State pemilihan rentang slot 30 menit (start -> end)
    var pickingRoom by remember { mutableStateOf<RoomSchedule?>(null) }
    var startOpMin by remember { mutableStateOf<Int?>(null) }
    var endOpMin by remember { mutableStateOf<Int?>(null) }
    var localHint by remember { mutableStateOf<String?>(null) }

    val board = uiState.scheduleBoard
    val hScroll = rememberScrollState()

    val selectedCategoryName = remember(uiState.scheduleCategoryFilterId, uiState.categories) {
        uiState.categories.find { it.idCategory == uiState.scheduleCategoryFilterId }?.nama
            ?: "Semua Ruangan"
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
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (pickingRoom != null && startOpMin != null && endOpMin != null) {
                    val room = pickingRoom!!
                    val startStr = FormatUtils.formatClock(startOpMin!!)
                    val endStr = FormatUtils.formatClock(endOpMin!!)
                    val durMin = endOpMin!! - startOpMin!!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${room.namaRuang} • $startStr - $endStr (${FormatUtils.formatBookingDuration(durMin)})",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${FormatUtils.formatRupiah(room.hargaPerKursi)}/kursi • ${room.aturanRokok}",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                pickingRoom = null
                                startOpMin = null
                                endOpMin = null
                                localHint = null
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SurfaceCard)
                                .border(1.dp, BorderSubtle, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Reset pilihan",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        GradientPrimaryButton(
                            text = "Pilih Kursi",
                            onClick = {
                                onSlotRangeSelected(room, startStr, endStr)
                                onProceedToSeats()
                            },
                            modifier = Modifier.width(114.dp),
                            height = 42.dp
                        )
                    }
                } else {
                    Text(
                        text = localHint ?: "Tap slot waktu (Tersedia) untuk memilih jam mulai & selesai",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                    Text(
                        text = "Jadwal Ruangan",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Muat ulang jadwal",
                        tint = TextPrimary
                    )
                }
            }

            // 7-Day Date Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(upcomingDates) { item ->
                    val selected = uiState.scheduleDate == item.apiDate
                    Column(
                        modifier = Modifier
                            .width(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) PurplePrimary else SurfaceCard)
                            .border(
                                1.dp,
                                if (selected) PurpleBright else BorderSubtle,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                pickingRoom = null
                                startOpMin = null
                                endOpMin = null
                                onDateSelect(item.apiDate)
                            }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = item.dayName,
                            color = if (selected) Color.White else TextSecondary,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.dayMonth,
                            color = if (selected) Color.White else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Dropdown
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column {
                    Text(
                        text = "Pilih Kategori Ruangan",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceInput)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                            .clickable { categoryDropdownExpanded = true }
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedCategoryName,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = "Pilih Kategori",
                            tint = TextSecondary
                        )
                    }
                }

                DropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false },
                    modifier = Modifier.background(SurfaceCard)
                ) {
                    DropdownMenuItem(
                        text = { Text("Semua Ruangan", color = TextPrimary) },
                        onClick = {
                            categoryDropdownExpanded = false
                            pickingRoom = null
                            startOpMin = null
                            endOpMin = null
                            onCategoryFilterSelect(null)
                        }
                    )
                    uiState.categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.nama, color = TextPrimary) },
                            onClick = {
                                categoryDropdownExpanded = false
                                pickingRoom = null
                                startOpMin = null
                                endOpMin = null
                                onCategoryFilterSelect(cat.idCategory)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = EmeraldAvailable, label = "Tersedia")
                LegendDot(color = CrimsonBooked, label = "Terpesan")
                LegendDot(color = SlateMaint, label = "Maintenance")
                LegendDot(color = PurpleBright, label = "Dipilih")
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.isLoading && board == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PurpleBright)
                }
            } else if (board == null || board.rooms.isEmpty()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateBox(message = "Belum ada ruangan pada kategori ini")
                }
            } else {
                // Header Tabel Matriks (Waktu | Ruangan 1 | Ruangan 2 | ...)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceDark)
                        .border(1.dp, BorderSubtle)
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .width(74.dp)
                            .padding(start = 12.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text("Waktu", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("(30 Menit)", color = TextMuted, fontSize = 10.sp)
                    }

                    Row(modifier = Modifier.horizontalScroll(hScroll)) {
                        board.rooms.forEach { room ->
                            Column(
                                modifier = Modifier
                                    .width(104.dp)
                                    .padding(horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = room.namaRuang,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "(1-${room.kapasitas} org)",
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = room.aturanRokok,
                                    color = PurpleBright,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Matrix rows (10:00 -> 03:00)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(board.timeSlots.size) { rowIdx ->
                        val timeLabel = board.timeSlots[rowIdx]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = timeLabel,
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .width(74.dp)
                                    .padding(start = 14.dp)
                            )

                            Row(modifier = Modifier.horizontalScroll(hScroll)) {
                                board.rooms.forEach { room ->
                                    val slot = room.slots.getOrNull(rowIdx)
                                    val slotOp = slot?.opMinutes ?: 0
                                    val isSelected = pickingRoom?.namaRuang == room.namaRuang &&
                                        startOpMin != null &&
                                        endOpMin != null &&
                                        slotOp in startOpMin!! until endOpMin!!

                                    val (bg, fg, label) = when {
                                        isSelected -> Triple(PurplePrimary, Color.White, "Dipilih")
                                        slot?.status == "TERSEDIA" -> Triple(EmeraldBg, EmeraldText, "Tersedia")
                                        slot?.status == "TERPESAN" -> Triple(CrimsonBg, CrimsonText, "Terpesan")
                                        else -> Triple(SlateMaintBg, TextSecondary, "Maint.")
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(104.dp)
                                            .padding(horizontal = 4.dp)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bg)
                                            .border(
                                                1.dp,
                                                if (isSelected) PurpleBright else Color.Transparent,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable(enabled = slot?.status == "TERSEDIA") {
                                                if (slot == null) return@clickable
                                                if (pickingRoom?.namaRuang != room.namaRuang || startOpMin == null) {
                                                    pickingRoom = room
                                                    startOpMin = slot.opMinutes
                                                    endOpMin = slot.opMinutes + 30
                                                    localHint = "Tap slot akhir di ${room.namaRuang} untuk memperpanjang durasi"
                                                } else if (slot.opMinutes < startOpMin!!) {
                                                    startOpMin = slot.opMinutes
                                                    endOpMin = slot.opMinutes + 30
                                                } else {
                                                    val candidateEnd = slot.opMinutes + 30
                                                    val allValid = room.slots
                                                        .filter { it.opMinutes in startOpMin!! until candidateEnd }
                                                        .all { it.status == "TERSEDIA" }
                                                    if (allValid) {
                                                        endOpMin = candidateEnd
                                                        localHint = null
                                                    } else {
                                                        pickingRoom = room
                                                        startOpMin = slot.opMinutes
                                                        endOpMin = slot.opMinutes + 30
                                                        localHint = "Rentang melewati slot terpesan; direset ke slot baru"
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = fg,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, color = TextSecondary, fontSize = 11.sp)
    }
}
