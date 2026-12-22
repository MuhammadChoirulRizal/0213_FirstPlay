package com.firstplay.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.firstplay.app.ui.components.*
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.AuthUiState
import java.io.File

@Composable
fun ProfileScreen(
    uiState: AuthUiState,
    onUpdateProfile: (nama: String, noTelepon: String, metadata: Map<String, Any?>) -> Unit,
    onSavePhoto: (Uri) -> Unit,
    onChangePassword: (oldPass: String, newPass: String, confirmPass: String) -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    onGetBaseUrl: () -> String,
    onSaveBaseUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = uiState.currentUser
    var nama by remember(user?.nama) { mutableStateOf(user?.nama ?: "") }
    var phone by remember(user?.noTelepon) { mutableStateOf(user?.noTelepon ?: "") }
    var metaEntries by remember(user?.metadata) {
        val initialList: List<Pair<String, String>> = user?.metadata?.entries
            ?.filter { it.key != "local_photo_path" && it.value != null }
            ?.map { it.key to it.value.toString() }
            ?: emptyList()
        mutableStateOf(initialList)
    }

    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmNewPass by remember { mutableStateOf("") }

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) onSavePhoto(uri)
    }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Logout",
            message = "Refresh Token akan dicabut dan sesi lokal akan dihapus. Lanjutkan logout?",
            confirmText = "Logout",
            confirmColor = PurplePrimary,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    if (showDeleteAccountDialog) {
        ConfirmActionDialog(
            title = "Nonaktifkan Akun",
            message = "Akun Anda akan dinonaktifkan (soft delete) dan sesi akan berakhir. Lanjutkan?",
            confirmText = "Hapus Akun",
            onConfirm = {
                showDeleteAccountDialog = false
                onDeleteAccount()
            },
            onDismiss = { showDeleteAccountDialog = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgMidnight)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Profil & Manajemen Akun",
            color = TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        // Avatar & User info header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(PurpleSoftBg)
                    .border(2.dp, PurpleBright, CircleShape)
                    .clickable { photoPicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val photoFile = uiState.localPhotoPath?.let { File(it) }?.takeIf { it.exists() }
                if (photoFile != null) {
                    AsyncImage(
                        model = photoFile,
                        contentDescription = "Foto Profil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = PurpleBright,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(PurplePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = "Ubah Foto",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user?.nama ?: "-",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = user?.email ?: "-",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(
                        label = user?.role ?: "CUSTOMER",
                        bgColor = PurpleSoftBg,
                        textColor = PurpleBright
                    )
                    StatusBadge(
                        label = user?.statusAkun ?: "AKTIF",
                        bgColor = EmeraldBg,
                        textColor = EmeraldText
                    )
                }
            }
        }

        // Form Ubah Profil + Field Dinamis
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Edit Data Profil", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            DarkInputField(
                value = nama,
                onValueChange = { nama = it },
                label = "Nama Lengkap",
                placeholder = "Nama",
                leadingIcon = Icons.Filled.Person
            )
            DarkInputField(
                value = phone,
                onValueChange = { phone = it },
                label = "Nomor Telepon",
                placeholder = "08...",
                keyboardType = KeyboardType.Phone,
                leadingIcon = Icons.Filled.Phone
            )
            DynamicMetadataEditor(
                entries = metaEntries,
                onEntriesChange = { metaEntries = it },
                title = "Field Dinamis Profil (Metadata)"
            )
            GradientPrimaryButton(
                text = "Simpan Perubahan Profil",
                onClick = { onUpdateProfile(nama, phone, metaEntries.toMap()) },
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp
            )
        }

