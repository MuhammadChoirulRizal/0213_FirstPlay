package com.firstplay.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.firstplay.app.ui.components.*
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.AuthUiState

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onLogin: (identifier: String, password: String) -> Unit,
    onRegister: (
        nama: String,
        email: String,
        noTelepon: String,
        password: String,
        confirmPassword: String,
        metadata: Map<String, Any?>
    ) -> Unit,
    onShowInfo: (String) -> Unit,
    onGetBaseUrl: () -> String,
    onSaveBaseUrl: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Masuk, 1 = Daftar
    var showServerDialog by remember { mutableStateOf(false) }

    // Login state
    var loginIdentifier by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // Register state
    var regNama by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirm by remember { mutableStateOf("") }
    var regMetadata by remember { mutableStateOf(listOf("preferensi" to "VIP / Sci-Fi")) }

    if (showServerDialog) {
        var serverUrlInput by remember {
            mutableStateOf(onGetBaseUrl().ifBlank { com.firstplay.app.BuildConfig.BASE_URL })
        }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            containerColor = SurfaceCard,
            title = {
                Text("Pengaturan Server API", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Masukkan alamat REST API Node.js (contoh: http://10.0.2.2:3000/api/ atau http://192.168.1.10:3000/api/).",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    DarkInputField(
                        value = serverUrlInput,
                        onValueChange = { serverUrlInput = it },
                        placeholder = "http://10.0.2.2:3000/api/",
                        leadingIcon = Icons.Filled.Cloud
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveBaseUrl(serverUrlInput)
                        showServerDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) {
                    Text("Simpan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onSaveBaseUrl("")
                    showServerDialog = false
                }) {
                    Text("Reset Default", color = TextSecondary)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF13112B), BgMidnight, BgMidnight)
                )
            )
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            FirstPlayLogo(iconSize = 46.dp, fontSize = 28)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (selectedTab == 0) "Selamat datang kembali!" else "Buat akun FirstPlay",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (selectedTab == 0) "Masuk untuk melanjutkan" else "Daftar untuk mulai memesan ruangan & tontonan",
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Tab Switcher: Masuk | Daftar
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Masuk", "Daftar").forEachIndexed { idx, label ->
                    val isActive = selectedTab == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = label,
                            color = if (isActive) TextPrimary else TextSecondary,
                            fontSize = 15.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(if (isActive) PurpleBright else BorderSubtle)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (selectedTab == 0) {
                DarkInputField(
                    value = loginIdentifier,
                    onValueChange = { loginIdentifier = it },
                    placeholder = "Email atau No. HP",
                    keyboardType = KeyboardType.Email,
                    leadingIcon = Icons.Filled.Email
                )
                Spacer(modifier = Modifier.height(14.dp))
                DarkInputField(
                    value = loginPassword,
                    onValueChange = { loginPassword = it },
                    placeholder = "Password",
                    isPassword = true,
                    leadingIcon = Icons.Filled.Lock
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Lupa password?",
                        color = PurpleBright,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable {
                            onShowInfo("Hubungi Admin FirstPlay untuk reset password akun Anda.")
                        }
                    )
                }

                GradientPrimaryButton(
                    text = "Masuk",
                    onClick = { onLogin(loginIdentifier, loginPassword) },
                    isLoading = uiState.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSubtle)
                    Text(
                        text = "  akun demo & server  ",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSubtle)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Helper pengisian cepat akun demo sesuai seed SRS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    AssistChip(
                        onClick = {
                            loginIdentifier = "rizal@gmail.com"
                            loginPassword = "Customer123!"
                        },
                        label = { Text("Demo Customer", fontSize = 11.sp, color = TextSecondary) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = SurfaceCard),
                        border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = BorderSubtle)
                    )
                    AssistChip(
                        onClick = {
                            loginIdentifier = "admin@firstplay.id"
                            loginPassword = "Admin123!"
                        },
                        label = { Text("Demo Admin", fontSize = 11.sp, color = PurpleBright) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = PurpleSoftBg),
                        border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = PurplePrimary)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                DarkOutlinedButton(
                    text = "Atur IP / URL Server API",
                    icon = Icons.Filled.Cloud,
                    onClick = { showServerDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    height = 44.dp
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = TextSecondary)) { append("Belum punya akun? ") }
                        withStyle(SpanStyle(color = PurpleBright, fontWeight = FontWeight.SemiBold)) {
                            append("Daftar sekarang")
                        }
                    },
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { selectedTab = 1 }
                )
            } else {
                DarkInputField(
                    value = regNama,
                    onValueChange = { regNama = it },
                    placeholder = "Nama Lengkap",
                    leadingIcon = Icons.Filled.Person
                )
                Spacer(modifier = Modifier.height(12.dp))
                DarkInputField(
                    value = regEmail,
                    onValueChange = { regEmail = it },
                    placeholder = "Email",
                    keyboardType = KeyboardType.Email,
                    leadingIcon = Icons.Filled.Email
                )
                Spacer(modifier = Modifier.height(12.dp))
                DarkInputField(
                    value = regPhone,
                    onValueChange = { regPhone = it },
                    placeholder = "Nomor Telepon (08...)",
                    keyboardType = KeyboardType.Phone,
                    leadingIcon = Icons.Filled.Phone
                )
                Spacer(modifier = Modifier.height(12.dp))
                DarkInputField(
                    value = regPassword,
                    onValueChange = { regPassword = it },
                    placeholder = "Password (minimal 6 karakter)",
                    isPassword = true,
                    leadingIcon = Icons.Filled.Lock
                )
                Spacer(modifier = Modifier.height(12.dp))
                DarkInputField(
                    value = regConfirm,
                    onValueChange = { regConfirm = it },
                    placeholder = "Konfirmasi Password",
                    isPassword = true,
                    leadingIcon = Icons.Filled.Lock
                )
                Spacer(modifier = Modifier.height(14.dp))

                DynamicMetadataEditor(
                    entries = regMetadata,
                    onEntriesChange = { regMetadata = it },
                    title = "Info Tambahan Profil (Opsional)"
                )

                Spacer(modifier = Modifier.height(20.dp))

                GradientPrimaryButton(
                    text = "Daftar",
                    onClick = {
                        onRegister(
                            regNama,
                            regEmail,
                            regPhone,
                            regPassword,
                            regConfirm,
                            regMetadata.toMap()
                        )
                    },
                    isLoading = uiState.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = TextSecondary)) { append("Sudah punya akun? ") }
                        withStyle(SpanStyle(color = PurpleBright, fontWeight = FontWeight.SemiBold)) {
                            append("Masuk sekarang")
                        }
                    },
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { selectedTab = 0 }
                )
            }
        }
    }
}
