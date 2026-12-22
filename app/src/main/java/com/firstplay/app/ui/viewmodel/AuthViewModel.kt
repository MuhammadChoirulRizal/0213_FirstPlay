package com.firstplay.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.firstplay.app.data.local.LocalFileStorage
import com.firstplay.app.data.model.User
import com.firstplay.app.data.remote.TokenAuthenticator
import com.firstplay.app.data.repository.ApiResult
import com.firstplay.app.data.repository.FirstPlayRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val localPhotoPath: String? = null,
    val registerSuccessEvent: Int = 0
)

class AuthViewModel(
    private val repository: FirstPlayRepository,
    private val tokenAuthenticator: TokenAuthenticator,
    private val fileStorage: LocalFileStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.currentUserFlow.collect { user ->
                val photo = user?.metadata?.get("local_photo_path")?.toString()
                _uiState.update {
                    it.copy(
                        isCheckingSession = false,
                        currentUser = user,
                        localPhotoPath = photo
                    )
                }
            }
        }

        viewModelScope.launch {
            tokenAuthenticator.sessionExpiredEvents.collect {
                _uiState.update {
                    it.copy(
                        currentUser = null,
                        errorMessage = "Sesi berakhir, silakan login kembali"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun showInfo(msg: String) {
        _uiState.update { it.copy(infoMessage = msg) }
    }

    fun saveCustomBaseUrl(url: String) {
        viewModelScope.launch {
            val trimmed = url.trim()
            if (trimmed.isEmpty()) {
                repository.saveBaseUrl("")
                _uiState.update { it.copy(infoMessage = "Base URL dikembalikan ke default (${com.firstplay.app.BuildConfig.BASE_URL})") }
                return@launch
            }
            val normalized = com.firstplay.app.util.FormatUtils.normalizeBaseUrl(trimmed)
            repository.saveBaseUrl(normalized)
            _uiState.update { it.copy(infoMessage = "Base URL server berhasil diperbarui: $normalized") }
        }
    }

    fun getCustomBaseUrl(): String {
        return repository.getBaseUrlBlocking() ?: ""
    }

    fun login(identifier: String, password: String) {
        if (identifier.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email/No. HP dan password wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.login(identifier.trim(), password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = res.data.user,
                            infoMessage = "Selamat datang, ${res.data.user.nama}!"
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun register(
        nama: String,
        email: String,
        noTelepon: String,
        password: String,
        confirmPassword: String,
        metadata: Map<String, Any?>
    ) {
        when {
            nama.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Nama lengkap wajib diisi") }
                return
            }
            !email.contains("@") || !email.contains(".") -> {
                _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
                return
            }
            noTelepon.length < 8 -> {
                _uiState.update { it.copy(errorMessage = "Nomor telepon minimal 8 digit") }
                return
            }
            password.length < 6 -> {
                _uiState.update { it.copy(errorMessage = "Password minimal 6 karakter") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Konfirmasi password tidak cocok") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.register(nama.trim(), email.trim(), password, noTelepon.trim(), metadata)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerSuccessEvent = it.registerSuccessEvent + 1,
                            infoMessage = "Pendaftaran berhasil! Silakan masuk dengan akun Anda."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            repository.refreshProfile()
        }
    }

    fun updateProfile(nama: String, noTelepon: String) {
        if (nama.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama tidak boleh kosong") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val existingMeta = _uiState.value.currentUser?.metadata.orEmpty()
            val currentPhoto = _uiState.value.localPhotoPath
            val mergedMeta = existingMeta.toMutableMap().apply {
                if (!currentPhoto.isNullOrBlank()) put("local_photo_path", currentPhoto)
            }
            when (val res = repository.updateMyProfile(nama.trim(), noTelepon.trim(), mergedMeta)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = res.data,
                            infoMessage = "Profil berhasil diperbarui"
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun saveLocalProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            val savedPath = fileStorage.saveUriToInternalFile(uri, "profiles", "avatar")
            if (savedPath == null) {
                _uiState.update { it.copy(errorMessage = "Gagal menyimpan foto ke penyimpanan lokal") }
                return@launch
            }
            val user = _uiState.value.currentUser ?: return@launch
            val updatedMeta = user.metadata.toMutableMap().apply {
                put("local_photo_path", savedPath)
            }
            _uiState.update { it.copy(localPhotoPath = savedPath) }
            repository.updateMyProfile(user.nama, user.noTelepon, updatedMeta)
            _uiState.update { it.copy(infoMessage = "Foto profil disimpan ke penyimpanan lokal") }
        }
    }

    fun changePassword(oldPassword: String, newPassword: String, confirmNew: String) {
        if (oldPassword.isBlank() || newPassword.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password baru minimal 6 karakter") }
            return
        }
        if (newPassword != confirmNew) {
            _uiState.update { it.copy(errorMessage = "Konfirmasi password baru tidak sama") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.changePassword(oldPassword, newPassword)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, infoMessage = res.data) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteMyAccount()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = null,
                            infoMessage = "Akun berhasil dinonaktifkan"
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.logout()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    currentUser = null,
                    infoMessage = "Anda telah logout"
                )
            }
        }
    }

    class Factory(
        private val repository: FirstPlayRepository,
        private val tokenAuthenticator: TokenAuthenticator,
        private val fileStorage: LocalFileStorage
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository, tokenAuthenticator, fileStorage) as T
        }
    }
}
