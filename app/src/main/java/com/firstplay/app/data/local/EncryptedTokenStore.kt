package com.firstplay.app.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.firstplay.app.data.model.User
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "firstplay_secure_session"
)

/**
 * Menyimpan Access Token, Refresh Token, dan profil sesi di DataStore terenkripsi
 * menggunakan Android Keystore AES-256-GCM (REQ-6).
 */
class EncryptedTokenStore(private val context: Context) {

    private val gson = Gson()

    companion object {
        private const val KEY_ALIAS = "FirstPlayJwtAesKey"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"

        private val KEY_ACCESS_TOKEN = stringPreferencesKey("enc_access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("enc_refresh_token")
        private val KEY_USER_JSON = stringPreferencesKey("enc_user_json")
        private val KEY_BASE_URL = stringPreferencesKey("custom_base_url")
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(iv.size + encrypted.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(cipherText: String?): String? {
        if (cipherText.isNullOrBlank()) return null
        return try {
            val combined = Base64.decode(cipherText, Base64.NO_WRAP)
            if (combined.size <= 12) return null
            val iv = combined.copyOfRange(0, 12)
            val encrypted = combined.copyOfRange(12, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveSession(accessToken: String, refreshToken: String, user: User) {
        val encAccess = encrypt(accessToken)
        val encRefresh = encrypt(refreshToken)
        val encUser = encrypt(gson.toJson(user))
        context.tokenDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = encAccess
            prefs[KEY_REFRESH_TOKEN] = encRefresh
            prefs[KEY_USER_JSON] = encUser
        }
    }

    suspend fun updateUser(user: User) {
        val encUser = encrypt(gson.toJson(user))
        context.tokenDataStore.edit { prefs ->
            prefs[KEY_USER_JSON] = encUser
        }
    }

    suspend fun clearSession() {
        context.tokenDataStore.edit { it.clear() }
    }

    fun getAccessTokenBlocking(): String? = runBlocking {
        val prefs = context.tokenDataStore.data.first()
        decrypt(prefs[KEY_ACCESS_TOKEN])
    }

    fun getRefreshTokenBlocking(): String? = runBlocking {
        val prefs = context.tokenDataStore.data.first()
        decrypt(prefs[KEY_REFRESH_TOKEN])
    }

    suspend fun getAccessToken(): String? {
        val prefs = context.tokenDataStore.data.first()
        return decrypt(prefs[KEY_ACCESS_TOKEN])
    }

    suspend fun getRefreshToken(): String? {
        val prefs = context.tokenDataStore.data.first()
        return decrypt(prefs[KEY_REFRESH_TOKEN])
    }

    val userFlow: Flow<User?> = context.tokenDataStore.data.map { prefs ->
        val json = decrypt(prefs[KEY_USER_JSON])
        if (json.isNullOrBlank()) null
        else runCatching { gson.fromJson(json, User::class.java) }.getOrNull()
    }

    suspend fun saveBaseUrl(url: String) {
        context.tokenDataStore.edit { prefs ->
            prefs[KEY_BASE_URL] = url.trim()
        }
    }

    fun getBaseUrlBlocking(): String? = runBlocking {
        val prefs = context.tokenDataStore.data.first()
        prefs[KEY_BASE_URL]
    }
}
