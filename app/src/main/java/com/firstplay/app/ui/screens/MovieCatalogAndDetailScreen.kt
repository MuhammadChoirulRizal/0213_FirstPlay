package com.firstplay.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.firstplay.app.data.model.Movie
import com.firstplay.app.ui.components.*
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.CustomerUiState
import com.firstplay.app.util.FormatUtils

@Composable
fun MovieCatalogScreen(
    uiState: CustomerUiState,
    onBack: () -> Unit,
    onSearchChange: (String) -> Unit,
    onGenreSelect: (String) -> Unit,
    onCategoryFilterSelect: (String?) -> Unit,
    onMovieClick: (Movie) -> Unit
) {
    val genres = remember { listOf("Semua", "Action", "Comedy", "Drama", "Horror", "Sci-Fi") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMidnight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                text = "Film",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        SearchBarDark(
            query = uiState.movieSearchQuery,
            onQueryChange = onSearchChange,
            placeholder = "Cari film...",
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Genre & Kategori
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(genres) { genre ->
                val active = uiState.selectedGenre == genre
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (active) PurplePrimary else SurfaceCard)
                        .border(1.dp, if (active) PurpleBright else BorderSubtle, RoundedCornerShape(20.dp))
                        .clickable { onGenreSelect(genre) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = genre,
                        color = if (active) Color.White else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            items(uiState.categories, key = { it.idCategory }) { cat ->
                val active = uiState.selectedCategoryFilterId == cat.idCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (active) PurpleDeep else SurfaceDark)
                        .border(1.dp, if (active) PurpleBright else BorderSubtle, RoundedCornerShape(20.dp))
                        .clickable {
                            onCategoryFilterSelect(if (active) null else cat.idCategory)
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = cat.nama,
                        color = if (active) Color.White else TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (uiState.movies.isEmpty() && !uiState.isLoading) {
            Box(modifier = Modifier.padding(20.dp)) {
                EmptyStateBox(message = "Film tidak ditemukan")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.movies, key = { it.idMovie }) { movie ->
                    MovieCatalogListCard(movie = movie, onClick = { onMovieClick(movie) })
                }
            }
        }
    }
}

@Composable
private fun MovieCatalogListCard(
    movie: Movie,
    onClick: () -> Unit
) {
    val genre = FormatUtils.metaString(movie.metadata, "genre", "Cinema")
    val tahun = FormatUtils.metaString(movie.metadata, "tahun", "2024")
    val rating = FormatUtils.metaString(movie.metadata, "rating", "8.5")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PosterAsyncImage(
            pathOrUrl = movie.posterUrl,
            contentDescription = movie.judul,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(78.dp)
                .height(106.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceDark)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = movie.judul,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$genre • $tahun",
                color = TextSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = FormatUtils.formatDuration(movie.durasiMenit),
                color = TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusBadge(
                    label = movie.ratingUsia,
                    bgColor = PurpleSoftBg,
                    textColor = PurpleBright
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = GoldStar,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$rating/10",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                movie.categoryNama?.let { cat ->
                    StatusBadge(
                        label = cat,
                        bgColor = SurfaceDark,
                        textColor = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun MovieDetailScreen(
    movie: Movie?,
    isBookmarked: Boolean,
    isLoading: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSeeRoomSchedule: (Movie) -> Unit
) {
    if (movie == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgMidnight),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = PurpleBright)
            } else {
                Text("Film tidak ditemukan", color = TextSecondary)
            }
        }
        return
    }

    val genre = FormatUtils.metaString(movie.metadata, "genre", "Cinema")
    val tahun = FormatUtils.metaString(movie.metadata, "tahun", "2024")
    val rating = FormatUtils.metaString(movie.metadata, "rating", "8.6")
    val kualitas = FormatUtils.metaString(movie.metadata, "kualitas", "HD")
    val pemainList = FormatUtils.metaStringList(movie.metadata, "pemain")

    Scaffold(
        containerColor = BgMidnight,
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgElevated)
                    .border(1.dp, BorderSubtle)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Simpan Film",
                        tint = if (isBookmarked) PurpleBright else TextPrimary
                    )
                }

                GradientPrimaryButton(
                    text = "Lihat Jadwal Ruangan",
                    onClick = { onSeeRoomSchedule(movie) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Poster dengan gradient fade
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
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
                                colors = listOf(
                                    Color(0x550B0D18),
                                    Color(0x330B0D18),
                                    BgMidnight
                                )
                            )
                        )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(16.dp)
                        .statusBarsPadding()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x990B0D18))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = movie.judul,
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$tahun • $genre • ${FormatUtils.formatDuration(movie.durasiMenit)}",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = GoldStar,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$rating/10",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusBadge(label = movie.ratingUsia, bgColor = SurfaceCard, textColor = TextPrimary)
                    StatusBadge(label = kualitas, bgColor = SurfaceCard, textColor = PurpleBright)
                    movie.categoryNama?.let {
                        StatusBadge(label = it, bgColor = PurpleSoftBg, textColor = PurpleGlow)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Sinopsis",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = movie.sinopsis,
                    color = TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                if (pemainList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Pemain",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(pemainList) { actor ->
                            Column(
                                modifier = Modifier.width(72.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceCard)
                                        .border(1.dp, BorderSubtle, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = actor,
                                        tint = PurpleBright,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = actor,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                DynamicMetadataViewer(
                    metadata = movie.metadata,
                    title = "Metadata & Info Layanan",
                    excludeKeys = setOf("genre", "tahun", "rating", "kualitas", "pemain")
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
