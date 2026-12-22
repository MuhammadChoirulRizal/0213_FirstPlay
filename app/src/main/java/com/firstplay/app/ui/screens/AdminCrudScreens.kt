package com.firstplay.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
                    FilterChip(
                        selected = uiState.userRoleFilter == roleTab,
                        onClick = { onSearch(uiState.userSearchQuery, roleTab) },
                        label = { Text(roleTab, fontSize = 11.sp) }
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
    var metaEntries by remember {
        mutableStateOf(
            initial?.metadata?.entries?.map { it.key to (it.value?.toString() ?: "") }
                ?: listOf("catatan" to "")
        )
    }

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
                DarkInputField(value = nama, onValueChange = { nama = it }, placeholder = "Nama Lengkap")
                DarkInputField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "Email",
                    enabled = initial == null,
                    keyboardType = KeyboardType.Email
                )
                DarkInputField(
                    value = phone,
                    onValueChange = { phone = it },
                    placeholder = "Nomor Telepon",
                    keyboardType = KeyboardType.Phone
                )
                DarkInputField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = if (initial == null) "Password (min 6)" else "Password baru (opsional)",
                    isPassword = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CUSTOMER", "ADMIN").forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r, fontSize = 11.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("AKTIF", "NONAKTIF").forEach { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s, fontSize = 11.sp) }
                        )
                    }
                }
                DynamicMetadataEditor(entries = metaEntries, onEntriesChange = { metaEntries = it })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanMeta = metaEntries.filter { it.first.isNotBlank() && it.second.isNotBlank() }.toMap()
                    onSubmit(nama, email, phone, password.ifBlank { null }, role, status, cleanMeta)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Simpan", color = Color.White)
            }
        },
