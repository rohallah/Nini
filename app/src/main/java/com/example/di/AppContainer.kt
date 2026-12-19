package com.example.di

import android.content.Context
import com.example.data.local.BabySleepDatabase
import com.example.data.remote.LullabyApiService
import com.example.data.remote.NetworkModule
import com.example.data.repository.BabySleepRepository
import com.example.data.repository.BabySleepRepositoryImpl
import com.example.player.AudioPlayerController
import com.example.worker.LullabyDownloadManager
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val okHttpClient: OkHttpClient by lazy {
        NetworkModule.createOkHttpClient()
    }

    val moshi: Moshi by lazy {
        NetworkModule.createMoshi()
    }

    val apiService: LullabyApiService by lazy {
        NetworkModule.createApiService(okHttpClient, moshi)
    }

    val database: BabySleepDatabase by lazy {
        BabySleepDatabase.getInstance(appContext)
    }

    val repository: BabySleepRepository by lazy {
        BabySleepRepositoryImpl(database, apiService)
    }

    val playerController: AudioPlayerController by lazy {
        AudioPlayerController(appContext)
    }

    val downloadManager: LullabyDownloadManager by lazy {
        LullabyDownloadManager(appContext, repository)
    }
}
