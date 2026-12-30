package com.firstplay.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.firstplay.app.data.model.Booking
import com.firstplay.app.data.model.Category
import com.firstplay.app.data.model.Movie
import com.firstplay.app.data.model.User
import com.firstplay.app.ui.components.*
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.AdminUiState
import com.firstplay.app.util.FormatUtils

// ==========================================
// 1. KELOLA USERS (CRUDS - Admin)
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminUsersScreen(
    currentAdminId: String,
    uiState: AdminUiState,
    onSearch: (String, String) -> Unit,
    onSaveUser: (
        editingId: String?,
        nama: String,
        email: String,
        noTelepon: String,
        password: String?,
        role: String,
        statusAkun: String,
        metadata: Map<String, Any?>
    ) -> Unit,
    onDeleteUser: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingUser by remember { mutableStateOf<User?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var detailUser by remember { mutableStateOf<User?>(null) }
    var deleteCandidate by remember { mutableStateOf<User?>(null) }

    if (showForm) {
        UserFormDialog(
            initial = editingUser,
            onDismiss = { showForm = false },
            onSubmit = { nama, email, phone, pass, role, status, meta ->
                onSaveUser(editingUser?.idUser, nama, email, phone, pass, role, status, meta)
                showForm = false
            }
        )
    }

    detailUser?.let { u ->
        AlertDialog(
            onDismissRequest = { detailUser = null },
            containerColor = SurfaceCard,
            title = { Text(u.nama, color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Email: ${u.email}", color = TextSecondary, fontSize = 13.sp)
                    Text("Telepon: ${u.noTelepon}", color = TextSecondary, fontSize = 13.sp)
                    Text("Role: ${u.role} • Status: ${u.statusAkun}", color = PurpleBright, fontSize = 13.sp)
                    DynamicMetadataViewer(metadata = u.metadata)
                }
            },
            confirmButton = {
                TextButton(onClick = { detailUser = null }) {
                    Text("Tutup", color = PurpleBright)
                }
            }
        )
    }

    deleteCandidate?.let { u ->
        ConfirmActionDialog(
            title = "Hapus User",
            message = "Hapus atau nonaktifkan akun ${u.nama} (${u.email})?",
            confirmText = "Hapus",
            onConfirm = {
                deleteCandidate = null
                onDeleteUser(u.idUser)
            },
            onDismiss = { deleteCandidate = null }
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = BgMidnight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingUser = null
                    showForm = true
                },
                containerColor = PurplePrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah User")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Kelola Users",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 14.dp)
            )
            SearchBarDark(
                query = uiState.userSearchQuery,
                onQueryChange = { q -> onSearch(q, uiState.userRoleFilter) },
                placeholder = "Cari nama atau email user..."
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Semua", "ADMIN", "CUSTOMER").forEach { roleTab ->
                    FirstPlayFilterChip(
                        selected = uiState.userRoleFilter == roleTab,
                        onClick = { onSearch(uiState.userSearchQuery, roleTab) },
                        label = roleTab
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.users.isEmpty() && !uiState.isLoading) {
                EmptyStateBox(message = "User tidak ditemukan")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.users, key = { it.idUser }) { u ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SurfaceCard)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                                .clickable { detailUser = u }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.nama, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(u.email, color = TextSecondary, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(
                                        label = u.role,
                                        bgColor = if (u.role == "ADMIN") PurpleSoftBg else SurfaceDark,
                                        textColor = if (u.role == "ADMIN") PurpleBright else TextSecondary
                                    )
                                    StatusBadge(
                                        label = u.statusAkun,
                                        bgColor = if (u.statusAkun == "AKTIF") EmeraldBg else CrimsonBg,
                                        textColor = if (u.statusAkun == "AKTIF") EmeraldText else CrimsonText
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = {
                                    editingUser = u
                                    showForm = true
                                }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = PurpleBright)
                                }
                                IconButton(
                                    onClick = { deleteCandidate = u },
                                    enabled = u.idUser != currentAdminId
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Hapus",
                                        tint = if (u.idUser == currentAdminId) TextMuted else CrimsonText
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserFormDialog(
    initial: User?,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String?, String, String, Map<String, Any?>) -> Unit
) {
    var nama by remember { mutableStateOf(initial?.nama ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var phone by remember { mutableStateOf(initial?.noTelepon ?: "") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(initial?.role ?: "CUSTOMER") }
    var status by remember { mutableStateOf(initial?.statusAkun ?: "AKTIF") }
    var formError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text(
                text = if (initial == null) "Tambah User" else "Edit User",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                formError?.let {
                    Text(it, color = CrimsonText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                DarkInputField(value = nama, onValueChange = { nama = it; formError = null }, placeholder = "Nama Lengkap")
                DarkInputField(
                    value = email,
                    onValueChange = { email = it; formError = null },
                    placeholder = "Email",
                    enabled = initial == null,
                    keyboardType = KeyboardType.Email
                )
                DarkInputField(
                    value = phone,
                    onValueChange = { phone = it; formError = null },
                    placeholder = "Nomor Telepon",
                    keyboardType = KeyboardType.Phone
                )
                DarkInputField(
                    value = password,
                    onValueChange = { password = it; formError = null },
                    placeholder = if (initial == null) "Password (min 6)" else "Password baru (opsional)",
                    isPassword = true
                )
                Text("Peran & Status", color = TextSecondary, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("CUSTOMER", "ADMIN").forEach { r ->
                        FirstPlayFilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = r
                        )
                    }
                    listOf("AKTIF", "NONAKTIF").forEach { s ->
                        FirstPlayFilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = s
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanNama = nama.trim()
                    val cleanPhone = phone.trim()
                    if (cleanNama.isBlank() || email.isBlank() || cleanPhone.isBlank()) {
                        formError = "Nama, email, dan nomor telepon wajib diisi"
                        return@Button
                    }
                    if (!cleanNama.all { it.isLetter() || it.isWhitespace() }) {
                        formError = "Nama hanya boleh berisi huruf dan spasi"
                        return@Button
                    }
                    if (!cleanPhone.all { it.isDigit() }) {
                        formError = "Nomor telepon hanya boleh berisi angka"
                        return@Button
                    }
                    if (initial == null && password.length < 6) {
                        formError = "Password minimal 6 karakter untuk user baru"
                        return@Button
                    }
                    onSubmit(cleanNama, email.trim(), cleanPhone, password.ifBlank { null }, role, status, emptyMap())
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}

// ==========================================
// 2. KELOLA CATEGORIES (CRUDS - Admin)
// ==========================================
@Composable
fun AdminCategoriesScreen(
    uiState: AdminUiState,
    onSearch: (String) -> Unit,
    onSaveCategory: (
        editingId: String?,
        nama: String,
        deskripsi: String,
        kapasitas: Int,
        hargaPerKursi: Long,
        metadata: Map<String, Any?>
    ) -> Unit,
    onDeleteCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingCat by remember { mutableStateOf<Category?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var detailCat by remember { mutableStateOf<Category?>(null) }
    var deleteCandidate by remember { mutableStateOf<Category?>(null) }

    detailCat?.let { cat ->
        val fasilitas = FormatUtils.metaString(cat.metadata, "fasilitas", "-")
        val aturan = FormatUtils.metaString(cat.metadata, "aturan_rokok", "-")
        val hargaJam = FormatUtils.metaLong(cat.metadata, "harga_per_jam", 0L)
        val ruangan = FormatUtils.metaStringList(cat.metadata, "ruangan_list")
        AlertDialog(
            onDismissRequest = { detailCat = null },
            containerColor = SurfaceCard,
            title = { Text(cat.nama, color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(cat.deskripsi, color = TextSecondary, fontSize = 13.sp)
                    Text("Kapasitas: ${cat.kapasitas} kursi", color = TextPrimary, fontSize = 13.sp)
                    Text("Tarif Kursi: ${FormatUtils.formatRupiah(cat.hargaPerKursi)} / kursi", color = AmberText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Tarif Ruangan: ${FormatUtils.formatRupiah(hargaJam)} / jam", color = AmberText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Fasilitas: $fasilitas", color = TextSecondary, fontSize = 12.sp)
                    Text("Aturan Rokok: $aturan", color = EmeraldText, fontSize = 12.sp)
                    if (ruangan.isNotEmpty()) {
                        Text("Daftar Ruangan: ${ruangan.joinToString(", ")}", color = PurpleBright, fontSize = 12.sp)
                    }
                    DynamicMetadataViewer(
                        metadata = cat.metadata,
                        excludeKeys = setOf("ruangan_detail")
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { detailCat = null }) {
                    Text("Tutup", color = PurpleBright)
                }
            }
        )
    }

    if (showForm) {
        CategoryFormDialog(
            initial = editingCat,
            onDismiss = { showForm = false },
            onSubmit = { nama, desc, cap, price, meta ->
                onSaveCategory(editingCat?.idCategory, nama, desc, cap, price, meta)
                showForm = false
            }
        )
    }

    deleteCandidate?.let { cat ->
        ConfirmActionDialog(
            title = "Hapus Kategori",
            message = "Hapus kategori ${cat.nama}? Penghapusan ditolak jika masih ada film atau booking terkait.",
            confirmText = "Hapus",
            onConfirm = {
                deleteCandidate = null
                onDeleteCategory(cat.idCategory)
            },
            onDismiss = { deleteCandidate = null }
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = BgMidnight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCat = null
                    showForm = true
                },
                containerColor = PurplePrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Kategori")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Kelola Kategori & Ruangan",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 14.dp)
            )
            SearchBarDark(
                query = uiState.categorySearchQuery,
                onQueryChange = onSearch,
                placeholder = "Cari kategori atau fasilitas..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.categories.isEmpty() && !uiState.isLoading) {
                EmptyStateBox(message = "Kategori tidak ditemukan")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.categories, key = { it.idCategory }) { cat ->
                        val fasilitas = FormatUtils.metaString(cat.metadata, "fasilitas", "-")
                        val aturan = FormatUtils.metaString(cat.metadata, "aturan_rokok", "-")
                        val hargaJam = FormatUtils.metaLong(cat.metadata, "harga_per_jam", 0L)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SurfaceCard)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                                .clickable { detailCat = cat }
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cat.nama, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingCat = cat
                                            showForm = true
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = PurpleBright, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { deleteCandidate = cat },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = CrimsonText, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text(cat.deskripsi, color = TextSecondary, fontSize = 12.sp, maxLines = 2)
                            Text(
                                text = "Kapasitas: ${cat.kapasitas} kursi • ${FormatUtils.formatRupiah(cat.hargaPerKursi)}/kursi • ${FormatUtils.formatRupiah(hargaJam)}/jam",
                                color = AmberText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Fasilitas: $fasilitas • Aturan: $aturan",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFormDialog(
    initial: Category?,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Int, Long, Map<String, Any?>) -> Unit
) {
    var nama by remember { mutableStateOf(initial?.nama ?: "") }
    var deskripsi by remember { mutableStateOf(initial?.deskripsi ?: "") }
    var kapasitas by remember { mutableStateOf(initial?.kapasitas?.toString() ?: "4") }
    var hargaKursi by remember { mutableStateOf(initial?.hargaPerKursi?.toString() ?: "25000") }
    var hargaJam by remember {
        mutableStateOf(FormatUtils.metaLong(initial?.metadata, "harga_per_jam", 75000L).toString())
    }
    var fasilitas by remember {
        mutableStateOf(FormatUtils.metaString(initial?.metadata, "fasilitas", "Netflix, YouTube, AC"))
    }
    var aturanRokok by remember {
        mutableStateOf(FormatUtils.metaString(initial?.metadata, "aturan_rokok", "VAPE ONLY"))
    }
    var ruanganListStr by remember {
        val list = FormatUtils.metaStringList(initial?.metadata, "ruangan_list")
        mutableStateOf(if (list.isNotEmpty()) list.joinToString(", ") else (initial?.nama ?: "VIP 9"))
    }

    var extraMeta by remember {
        val excluded = setOf("harga_per_jam", "fasilitas", "aturan_rokok", "ruangan_list", "ruangan_detail")
        val initialList: List<Pair<String, String>> = initial?.metadata?.entries
            ?.filter { !excluded.contains(it.key) && it.value != null }
            ?.map { it.key to it.value.toString() }
            ?: emptyList()
        mutableStateOf(initialList)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text(
                text = if (initial == null) "Tambah Kategori" else "Edit Kategori",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DarkInputField(value = nama, onValueChange = { nama = it }, placeholder = "Nama Kategori")
                DarkInputField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    placeholder = "Deskripsi",
                    singleLine = false,
                    maxLines = 2
                )
                DarkInputField(
                    value = kapasitas,
                    onValueChange = { kapasitas = it },
                    label = "Kapasitas Kursi",
                    placeholder = "4",
                    keyboardType = KeyboardType.Number
                )
                DarkInputField(
                    value = hargaKursi,
                    onValueChange = { hargaKursi = it },
                    label = "Harga per Kursi (Rp)",
                    placeholder = "25000",
                    keyboardType = KeyboardType.Number
                )
                DarkInputField(
                    value = hargaJam,
                    onValueChange = { hargaJam = it },
                    label = "Tarif Sewa per Jam (Rp)",
                    placeholder = "75000",
                    keyboardType = KeyboardType.Number
                )
                DarkInputField(
                    value = fasilitas,
                    onValueChange = { fasilitas = it },
                    label = "Fasilitas",
                    placeholder = "PS5, Netflix, YouTube"
                )
                DarkInputField(
                    value = aturanRokok,
                    onValueChange = { aturanRokok = it },
                    label = "Aturan Rokok",
                    placeholder = "SMOKING / VAPE ONLY / NON-SMOKING"
                )
                DarkInputField(
                    value = ruanganListStr,
                    onValueChange = { ruanganListStr = it },
                    label = "Daftar Nama Ruangan (pisahkan koma)",
                    placeholder = "VIP 1, VIP 2"
                )
                DynamicMetadataEditor(entries = extraMeta, onEntriesChange = { extraMeta = it })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val meta = mutableMapOf<String, Any?>()
                    initial?.metadata?.get("ruangan_detail")?.let { meta["ruangan_detail"] = it }
                    extraMeta.filter { it.first.isNotBlank() && it.second.isNotBlank() }.forEach {
                        meta[it.first] = it.second
                    }
                    meta["fasilitas"] = fasilitas.trim()
                    meta["aturan_rokok"] = aturanRokok.trim()
                    meta["harga_per_jam"] = hargaJam.toLongOrNull() ?: 0L
                    meta["ruangan_list"] = ruanganListStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }

                    onSubmit(
                        nama,
                        deskripsi,
                        kapasitas.toIntOrNull() ?: 4,
                        hargaKursi.toLongOrNull() ?: 0L,
                        meta
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}

// ==========================================
// 3. KELOLA MOVIES (CRUDS - Admin + Local File)
// ==========================================
@Composable
fun AdminMoviesScreen(
    uiState: AdminUiState,
    onSearch: (String, String?) -> Unit,
    onPickPoster: (Uri) -> Unit,
    onClearPoster: () -> Unit,
    onSaveMovie: (
        editingId: String?,
        judul: String,
        sinopsis: String,
        durasiMenit: Int,
        idCategory: String,
        posterUrl: String,
        ratingUsia: String,
        statusTayang: String,
        metadata: Map<String, Any?>
    ) -> Unit,
    onDeleteMovie: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingMovie by remember { mutableStateOf<Movie?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var detailMovie by remember { mutableStateOf<Movie?>(null) }
    var deleteCandidate by remember { mutableStateOf<Movie?>(null) }

    detailMovie?.let { movie ->
        AlertDialog(
            onDismissRequest = { detailMovie = null },
            containerColor = SurfaceCard,
            title = { Text(movie.judul, color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PosterAsyncImage(
                        pathOrUrl = movie.posterUrl,
                        contentDescription = movie.judul,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Text(
                        text = "${movie.categoryNama ?: "-"} • ${FormatUtils.formatDuration(movie.durasiMenit)} • ${movie.ratingUsia} • ${movie.statusTayang}",
                        color = PurpleBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(movie.sinopsis, color = TextSecondary, fontSize = 13.sp)
                    DynamicMetadataViewer(metadata = movie.metadata)
                }
            },
            confirmButton = {
                TextButton(onClick = { detailMovie = null }) {
                    Text("Tutup", color = PurpleBright)
                }
            }
        )
    }

    val posterPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) onPickPoster(uri)
    }

    if (showForm) {
        MovieFormDialog(
            initial = editingMovie,
            categories = uiState.categories,
            pickedLocalPoster = uiState.pickedLocalPosterPath,
            onPickLocalPoster = { posterPicker.launch("image/*") },
            onDismiss = {
                onClearPoster()
                showForm = false
            },
            onSubmit = { judul, sinopsis, durasi, catId, poster, rating, status, meta ->
                onSaveMovie(editingMovie?.idMovie, judul, sinopsis, durasi, catId, poster, rating, status, meta)
                showForm = false
            }
        )
    }

    deleteCandidate?.let { movie ->
        ConfirmActionDialog(
            title = "Hapus Film",
            message = "Hapus film ${movie.judul}? Penghapusan ditolak jika masih ada booking aktif.",
            confirmText = "Hapus",
            onConfirm = {
                deleteCandidate = null
                onDeleteMovie(movie.idMovie)
            },
            onDismiss = { deleteCandidate = null }
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = BgMidnight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingMovie = null
                    onClearPoster()
                    showForm = true
                },
                containerColor = PurplePrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Film")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Kelola Film (Katalog)",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 14.dp)
            )
            SearchBarDark(
                query = uiState.movieSearchQuery,
                onQueryChange = { q -> onSearch(q, uiState.movieCategoryFilterId) },
                placeholder = "Cari judul atau sinopsis film..."
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    val active = uiState.movieCategoryFilterId == null
                    FirstPlayFilterChip(
                        selected = active,
                        onClick = { onSearch(uiState.movieSearchQuery, null) },
                        label = "Semua"
                    )
                }
                items(uiState.categories, key = { it.idCategory }) { cat ->
                    val active = uiState.movieCategoryFilterId == cat.idCategory
                    FirstPlayFilterChip(
                        selected = active,
                        onClick = { onSearch(uiState.movieSearchQuery, cat.idCategory) },
                        label = cat.nama
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.movies.isEmpty() && !uiState.isLoading) {
                EmptyStateBox(message = "Film tidak ditemukan")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.movies, key = { it.idMovie }) { movie ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SurfaceCard)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                                .clickable { detailMovie = movie }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PosterAsyncImage(
                                pathOrUrl = movie.posterUrl,
                                contentDescription = movie.judul,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(88.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceDark)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    movie.judul,
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${movie.categoryNama ?: "-"} • ${FormatUtils.formatDuration(movie.durasiMenit)} • ${movie.ratingUsia}",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                StatusBadge(
                                    label = movie.statusTayang,
                                    bgColor = if (movie.statusTayang == "AKTIF") EmeraldBg else CrimsonBg,
                                    textColor = if (movie.statusTayang == "AKTIF") EmeraldText else CrimsonText
                                )
                            }
                            Column {
                                IconButton(
                                    onClick = {
                                        editingMovie = movie
                                        onClearPoster()
                                        showForm = true
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = PurpleBright, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { deleteCandidate = movie },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = CrimsonText, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovieFormDialog(
    initial: Movie?,
    categories: List<Category>,
    pickedLocalPoster: String?,
    onPickLocalPoster: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Int, String, String, String, String, Map<String, Any?>) -> Unit
) {
    var judul by remember { mutableStateOf(initial?.judul ?: "") }
    var sinopsis by remember { mutableStateOf(initial?.sinopsis ?: "") }
    var durasi by remember { mutableStateOf(initial?.durasiMenit?.toString() ?: "120") }
    var selectedCatId by remember { mutableStateOf(initial?.idCategory ?: categories.firstOrNull()?.idCategory.orEmpty()) }
    var posterUrl by remember(pickedLocalPoster) {
        mutableStateOf(pickedLocalPoster ?: initial?.posterUrl ?: "")
    }
    var ratingUsia by remember { mutableStateOf(initial?.ratingUsia ?: "13+") }
    var statusTayang by remember { mutableStateOf(initial?.statusTayang ?: "AKTIF") }
    var metaEntries by remember {
        mutableStateOf(
            initial?.metadata?.entries?.map { it.key to (it.value?.toString() ?: "") }
                ?: listOf("genre" to "Action", "tahun" to "2026", "rating" to "8.5")
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text(
                text = if (initial == null) "Tambah Film" else "Edit Film",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DarkInputField(value = judul, onValueChange = { judul = it }, placeholder = "Judul Film")
                DarkInputField(
                    value = sinopsis,
                    onValueChange = { sinopsis = it },
                    placeholder = "Sinopsis",
                    singleLine = false,
                    maxLines = 3
                )
                DarkInputField(
                    value = durasi,
                    onValueChange = { durasi = it },
                    label = "Durasi (menit)",
                    placeholder = "120",
                    keyboardType = KeyboardType.Number
                )

                Text("Kategori Ruangan", color = TextSecondary, fontSize = 12.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FirstPlayFilterChip(
                            selected = selectedCatId == cat.idCategory,
                            onClick = { selectedCatId = cat.idCategory },
                            label = cat.nama
                        )
                    }
                }

                DarkInputField(
                    value = posterUrl,
                    onValueChange = { posterUrl = it },
                    label = "URL Poster / Path File Lokal",
                    placeholder = "https://... atau pilih dari galeri"
                )
                if (posterUrl.isNotBlank()) {
                    PosterAsyncImage(
                        pathOrUrl = posterUrl,
                        contentDescription = "Preview Poster",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
                DarkOutlinedButton(
                    text = "Pilih Poster dari Penyimpanan Lokal",
                    icon = Icons.Filled.UploadFile,
                    onClick = onPickLocalPoster,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Rating Usia & Status Tayang", color = TextSecondary, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("SU", "13+", "17+").forEach { r ->
                        FirstPlayFilterChip(selected = ratingUsia == r, onClick = { ratingUsia = r }, label = r)
                    }
                    listOf("AKTIF", "NONAKTIF").forEach { s ->
                        FirstPlayFilterChip(selected = statusTayang == s, onClick = { statusTayang = s }, label = s)
                    }
                }

                DynamicMetadataEditor(entries = metaEntries, onEntriesChange = { metaEntries = it })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanMeta = metaEntries.filter { it.first.isNotBlank() && it.second.isNotBlank() }.toMap()
                    onSubmit(
                        judul,
                        sinopsis,
                        durasi.toIntOrNull() ?: 120,
                        selectedCatId,
                        posterUrl,
                        ratingUsia,
                        statusTayang,
                        cleanMeta
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}

// ==========================================
// 4. KELOLA BOOKINGS (CRUDS - Admin)
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminBookingsScreen(
    uiState: AdminUiState,
    onSearch: (String, String) -> Unit,
    onUpdateStatus: (id: String, statusBooking: String, statusPembayaran: String) -> Unit,
    onDeleteBooking: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = remember { listOf("Semua", "Menunggu", "Aktif", "Dibatalkan") }
    var selectedBooking by remember { mutableStateOf<Booking?>(null) }
    var deleteCandidate by remember { mutableStateOf<Booking?>(null) }

    selectedBooking?.let { booking ->
        var nextStatus by remember(booking.idBooking) { mutableStateOf(booking.statusBooking) }
        var nextPay by remember(booking.idBooking) { mutableStateOf(booking.statusPembayaran) }

        AlertDialog(
            onDismissRequest = { selectedBooking = null },
            containerColor = SurfaceCard,
            title = {
                Text(booking.kodeBooking, color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Customer: ${booking.userNama ?: "-"} (${booking.userEmail ?: "-"})", color = TextSecondary, fontSize = 12.sp)
                    Text("Film: ${booking.movieJudul ?: "-"}", color = TextSecondary, fontSize = 12.sp)
                    Text("Ruangan: ${booking.namaRuang} • ${booking.tanggalTayang} (${booking.jamTayang})", color = TextSecondary, fontSize = 12.sp)
                    Text("Kursi: ${booking.nomorKursi} • Total: ${FormatUtils.formatRupiah(booking.totalHarga)}", color = PurpleBright, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    Text("Status Booking", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("MENUNGGU", "DIKONFIRMASI", "DIBATALKAN").forEach { st ->
                            FirstPlayFilterChip(
                                selected = nextStatus == st,
                                onClick = { nextStatus = st },
                                label = st
                            )
                        }
                    }

                    Text("Status Pembayaran", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("BELUM_BAYAR", "LUNAS").forEach { py ->
                            FirstPlayFilterChip(
                                selected = nextPay == py,
                                onClick = { nextPay = py },
                                label = py
                            )
                        }
                    }

                    DynamicMetadataViewer(metadata = booking.metadata)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateStatus(booking.idBooking, nextStatus, nextPay)
                        selectedBooking = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) {
                    Text("Simpan Status", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBooking = null }) {
                    Text("Tutup", color = TextSecondary)
                }
            }
        )
    }

    deleteCandidate?.let { b ->
        ConfirmActionDialog(
            title = "Hapus Booking Permanen",
            message = "Hapus permanen data booking ${b.kodeBooking}?",
            confirmText = "Hapus",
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
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kelola Booking",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { onSearch(uiState.bookingSearchQuery, uiState.bookingStatusFilter) }) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Muat ulang booking",
                    tint = TextPrimary
                )
            }
        }
        SearchBarDark(
            query = uiState.bookingSearchQuery,
            onQueryChange = { q -> onSearch(q, uiState.bookingStatusFilter) },
            placeholder = "Cari kode booking, customer, ruangan..."
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs) { tab ->
                val active = uiState.bookingStatusFilter == tab
                FirstPlayFilterChip(
                    selected = active,
                    onClick = { onSearch(uiState.bookingSearchQuery, tab) },
                    label = tab
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.bookings.isEmpty() && !uiState.isLoading) {
            EmptyStateBox(message = "Data booking tidak ditemukan")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(uiState.bookings, key = { it.idBooking }) { b ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceCard)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                            .clickable { selectedBooking = b }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(b.kodeBooking, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                BookingStatusBadge(status = b.statusBooking)
                                PaymentStatusBadge(status = b.statusPembayaran)
                            }
                        }
                        Text("${b.userNama ?: "-"} (${b.userEmail ?: "-"})", color = TextSecondary, fontSize = 12.sp)
                        Text("${b.namaRuang} • ${b.tanggalTayang} • ${b.jamTayang} • Kursi ${b.nomorKursi}", color = TextMuted, fontSize = 12.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(FormatUtils.formatRupiah(b.totalHarga), color = PurpleBright, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Row {
                                TextButton(onClick = { selectedBooking = b }) {
                                    Text("Kelola", color = PurpleBright, fontSize = 12.sp)
                                }
                                IconButton(
                                    onClick = { deleteCandidate = b },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = CrimsonText, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
