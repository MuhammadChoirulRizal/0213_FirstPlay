package com.firstplay.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.firstplay.app.data.model.Category
import com.firstplay.app.data.model.Movie
import com.firstplay.app.data.model.RoomSchedule
import com.firstplay.app.data.model.User
import com.firstplay.app.ui.components.EmptyStateBox
import com.firstplay.app.ui.components.PosterAsyncImage
import com.firstplay.app.ui.components.SearchBarDark
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.CustomerUiState
import com.firstplay.app.util.FormatUtils

@Composable
fun CustomerHomeScreen(
    user: User?,
    uiState: CustomerUiState,
    onSearchChange: (String) -> Unit,
    onGenreSelect: (String) -> Unit,
    onSeeAllMovies: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onSeeAllCategories: () -> Unit,
    onCategoryClick: (Category) -> Unit,
    onNotificationClick: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val genres = remember { listOf("Semua", "Action", "Comedy", "Drama", "Horror", "Sci-Fi") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BgMidnight),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Header: Halo, Rizal 👋 + Notification bell
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Halo, ${user?.nama ?: "Pengguna"} 👋",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Mau nonton apa hari ini?",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SurfaceCard)
                            .border(1.dp, BorderSubtle, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Muat ulang",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SurfaceCard)
                            .border(1.dp, BorderSubtle, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifikasi",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Search bar
        item {
            SearchBarDark(
                query = uiState.movieSearchQuery,
                onQueryChange = onSearchChange,
                placeholder = "Cari film, kategori, atau ruangan...",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Genre filter chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(genres) { genre ->
                    val selected = uiState.selectedGenre == genre
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) PurplePrimary else SurfaceCard)
                            .border(
                                1.dp,
                                if (selected) PurpleBright else BorderSubtle,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { onGenreSelect(genre) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = genre,
                            color = if (selected) Color.White else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        // Film Unggulan
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Film Unggulan",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lihat semua",
                    color = PurpleBright,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onSeeAllMovies)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.isLoading && uiState.movies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(192.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PurpleBright)
                }
            } else if (uiState.movies.isEmpty()) {
                EmptyStateBox(
                    message = "Film tidak ditemukan",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.movies, key = { it.idMovie }) { movie ->
                        FeaturedMoviePosterCard(
                            movie = movie,
                            onClick = { onMovieClick(movie) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Kategori Ruangan
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kategori Ruangan",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lihat semua",
                    color = PurpleBright,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onSeeAllCategories)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            val vipRooms = remember(uiState.scheduleBoard?.rooms, uiState.categories) {
                val boardRooms = uiState.scheduleBoard?.rooms.orEmpty()
                if (boardRooms.isNotEmpty()) {
                    boardRooms
                } else {
                    (1..9).map { i ->
                        RoomSchedule(
                            namaRuang = "VIP $i",
                            idCategory = uiState.categories.firstOrNull()?.idCategory ?: "22222222-2222-2222-2222-222222222201",
                            categoryNama = "VIP Lounge",
                            kapasitas = if (i % 2 == 0) 6 else 4,
                            hargaPerKursi = 35000L,
                            hargaPerJam = 75000L,
                            fasilitas = if (i % 2 == 0) "PS5, Netflix, YouTube" else "Netflix, YouTube, AC",
                            aturanRokok = if (i % 3 == 0) "SMOKING" else "VAPE ONLY",
                            jamBuka = "10:00",
                            jamTutup = "03:00"
                        )
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vipRooms, key = { it.namaRuang }) { room ->
                    RoomCategoryCard(
                        category = Category(
                            idCategory = room.idCategory,
                            nama = room.namaRuang,
                            deskripsi = room.fasilitas,
                            kapasitas = room.kapasitas,
                            hargaPerKursi = room.hargaPerKursi,
                            metadata = mapOf(
                                "kapasitas_label" to "1-${room.kapasitas} orang",
                                "fasilitas" to room.fasilitas,
                                "aturan_rokok" to room.aturanRokok
                            )
                        ),
                        onClick = {
                            val cat = uiState.categories.firstOrNull() ?: Category(
                                idCategory = room.idCategory,
                                nama = room.namaRuang,
                                deskripsi = room.fasilitas,
                                kapasitas = room.kapasitas,
                                hargaPerKursi = room.hargaPerKursi
                            )
                            onCategoryClick(cat)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedMoviePosterCard(
    movie: Movie,
    onClick: () -> Unit
) {
    val rating = FormatUtils.metaString(movie.metadata, "rating", "8.5")
    val genre = FormatUtils.metaString(movie.metadata, "genre", movie.categoryNama ?: "Cinema")

    Column(
        modifier = Modifier
            .width(134.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(192.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
        ) {
            PosterAsyncImage(
                pathOrUrl = movie.posterUrl,
                contentDescription = movie.judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC0B0D18)),
                            startY = 180f
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xAA0B0D18))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = GoldStar,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = rating,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = movie.judul,
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = genre,
            color = TextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RoomCategoryCard(
    category: Category,
    onClick: () -> Unit
) {
    val capLabel = FormatUtils.metaString(category.metadata, "kapasitas_label", "1-${category.kapasitas} orang")
    val fasilitas = FormatUtils.metaString(category.metadata, "fasilitas", "Netflix, YouTube")
    val aturanRokok = FormatUtils.metaString(category.metadata, "aturan_rokok", "NON-SMOKING")

    Column(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF2B1E5C), Color(0xFF171B36))
                    )
                )
                .padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MeetingRoom,
                contentDescription = null,
                tint = PurpleGlow.copy(alpha = 0.35f),
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.BottomEnd)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x660B0D18))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = aturanRokok,
                    color = EmeraldText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            Text(
                text = FormatUtils.formatRupiah(category.hargaPerKursi) + "/kursi",
                color = AmberText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = category.nama,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Kapasitas $capLabel",
                color = TextSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = fasilitas,
                color = TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
