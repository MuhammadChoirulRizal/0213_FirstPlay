package com.firstplay.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.firstplay.app.data.model.Booking
import com.firstplay.app.data.model.User
import com.firstplay.app.ui.components.BookingStatusBadge
import com.firstplay.app.ui.components.EmptyStateBox
import com.firstplay.app.ui.components.PaymentStatusBadge
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.AdminUiState
import com.firstplay.app.util.FormatUtils

@Composable
fun AdminDashboardScreen(
    user: User?,
    uiState: AdminUiState,
    onNavigateUsers: () -> Unit,
    onNavigateCategories: () -> Unit,
    onNavigateMovies: () -> Unit,
    onNavigateBookings: () -> Unit,
    onNavigateProfile: () -> Unit,
    onBookingQuickInspect: (Booking) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = uiState.stats

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BgMidnight),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header: Halo, Admin 👋 + Notification / Profile
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Halo, ${user?.nama ?: "Admin"} 👋",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Selamat datang kembali",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceCard)
                            .border(1.dp, BorderSubtle, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Muat ulang dashboard",
                            tint = TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onNavigateBookings,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceCard)
                            .border(1.dp, BorderSubtle, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Booking Terbaru",
                            tint = TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onNavigateProfile,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PurpleSoftBg)
                            .border(1.dp, PurplePrimary, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Profil Admin",
                            tint = PurpleBright,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // 4 KPI Stat Cards (2x2 Grid agar rapi di ponsel & tablet)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminKpiCard(
                        title = "Users",
                        value = stats.totalUsers.toString(),
                        subtitle = "Total User",
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = "Booking Hari Ini",
                        value = stats.todayBookings.toString(),
                        subtitle = "Total: ${stats.totalBookings}",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminKpiCard(
                        title = "Pendapatan",
                        value = FormatUtils.formatRupiah(stats.todayRevenue),
                        subtitle = "Hari Ini",
                        valueColor = EmeraldText,
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = "Film",
                        value = stats.totalMovies.toString(),
                        subtitle = "Total Film",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Menu Manajemen (4 Menu CRUDS)
        item {
            Text(
                text = "Menu Manajemen",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMenuTile(
                        title = "Kelola Users",
                        icon = Icons.Filled.Group,
                        onClick = onNavigateUsers,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMenuTile(
                        title = "Kelola Kategori",
                        icon = Icons.Filled.Category,
                        onClick = onNavigateCategories,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMenuTile(
                        title = "Kelola Film",
                        icon = Icons.Filled.Movie,
                        onClick = onNavigateMovies,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMenuTile(
                        title = "Kelola Booking",
                        icon = Icons.Filled.ConfirmationNumber,
                        onClick = onNavigateBookings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Booking Terbaru header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Booking Terbaru",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lihat semua",
                    color = PurpleBright,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onNavigateBookings)
                )
            }
        }

        if (stats.recentBookings.isEmpty()) {
            item {
                EmptyStateBox(message = "Belum ada transaksi booking terbaru")
            }
        } else {
            items(stats.recentBookings, key = { it.idBooking }) { booking ->
                RecentBookingAdminRow(
                    booking = booking,
                    onInspect = { onBookingQuickInspect(booking) }
                )
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    subtitle: String,
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = title, color = TextSecondary, fontSize = 12.sp)
        Text(
            text = value,
            color = valueColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(text = subtitle, color = TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun AdminMenuTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(PurpleSoftBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = PurpleBright,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun RecentBookingAdminRow(
    booking: Booking,
    onInspect: () -> Unit
) {
    val jamSelesai = FormatUtils.metaString(booking.metadata, "jam_selesai", "")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onInspect)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = booking.kodeBooking,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = booking.userEmail ?: booking.userNama ?: "-",
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${booking.namaRuang} • ${booking.jamTayang}${if (jamSelesai.isNotBlank()) " - $jamSelesai" else ""}",
                color = TextMuted,
                fontSize = 11.sp
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BookingStatusBadge(status = booking.statusBooking)
            PaymentStatusBadge(status = booking.statusPembayaran)
        }
        Spacer(modifier = Modifier.width(6.dp))
        IconButton(onClick = onInspect, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Filled.Visibility,
                contentDescription = "Lihat Detail",
                tint = PurpleBright,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
