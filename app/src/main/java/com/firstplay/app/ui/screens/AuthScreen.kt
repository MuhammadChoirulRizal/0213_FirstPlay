package com.firstplay.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    onShowInfo: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Masuk, 1 = Daftar

    // Login state
    var loginIdentifier by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // Register state
    var regNama by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirm by remember { mutableStateOf("") }

    // Setelah pendaftaran berhasil, arahkan kembali ke halaman Login (tab Masuk)
    LaunchedEffect(uiState.registerSuccessEvent) {
        if (uiState.registerSuccessEvent > 0) {
            if (regEmail.isNotBlank()) {
                loginIdentifier = regEmail.trim()
            }
            loginPassword = ""
            regNama = ""
            regEmail = ""
            regPhone = ""
            regPassword = ""
            regConfirm = ""
            selectedTab = 0
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF13112B), BgMidnight, BgMidnight)
                )
            )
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
                        text = "  akun demo  ",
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

                Spacer(modifier = Modifier.height(22.dp))

                GradientPrimaryButton(
                    text = "Daftar",
                    onClick = {
                        val cleanNama = regNama.trim()
                        val cleanPhone = regPhone.trim()
                        if (cleanNama.isBlank() || regEmail.isBlank() || cleanPhone.isBlank() || regPassword.isBlank()) {
                            onShowInfo("Semua field wajib diisi")
                            return@GradientPrimaryButton
                        }
                        if (!cleanNama.all { it.isLetter() || it.isWhitespace() }) {
                            onShowInfo("Nama lengkap hanya boleh berisi huruf dan spasi")
                            return@GradientPrimaryButton
                        }
                        if (!cleanPhone.all { it.isDigit() }) {
                            onShowInfo("Nomor telepon hanya boleh berisi angka")
                            return@GradientPrimaryButton
                        }
                        if (regPassword.length < 6) {
                            onShowInfo("Password minimal 6 karakter")
                            return@GradientPrimaryButton
                        }
                        if (regPassword != regConfirm) {
                            onShowInfo("Konfirmasi password tidak cocok")
                            return@GradientPrimaryButton
                        }
                        onRegister(
                            cleanNama,
                            regEmail.trim(),
                            cleanPhone,
                            regPassword,
                            regConfirm,
                            emptyMap()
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
