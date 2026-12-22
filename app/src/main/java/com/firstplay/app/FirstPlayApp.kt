package com.firstplay.app

import android.app.Application
import com.firstplay.app.data.local.EncryptedTokenStore
import com.firstplay.app.data.local.LocalFileStorage
import com.firstplay.app.data.remote.RetrofitClient
import com.firstplay.app.data.repository.FirstPlayRepository

class FirstPlayApp : Application() {
    lateinit var tokenStore: EncryptedTokenStore
        private set
    lateinit var localFileStorage: LocalFileStorage
        private set
    lateinit var retrofitClient: RetrofitClient
        private set
    lateinit var repository: FirstPlayRepository
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = EncryptedTokenStore(this)
        localFileStorage = LocalFileStorage(this)
        retrofitClient = RetrofitClient(tokenStore)
        repository = FirstPlayRepository(retrofitClient.apiService, tokenStore)
    }
}
