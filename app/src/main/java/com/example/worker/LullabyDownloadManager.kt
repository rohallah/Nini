package com.example.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.data.local.entity.TrackEntity
import com.example.data.local.model.DownloadStatus
import com.example.data.repository.BabySleepRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.util.Collections

class LullabyDownloadManager(
    private val context: Context,
    private val repository: BabySleepRepository
) {
    private val workManager = WorkManager.getInstance(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pausedTrackIds: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())

    fun startOrResumeDownload(track: TrackEntity, wifiOnly: Boolean) {
        val downloadsDir = File(context.filesDir, LullabyDownloadWorker.DOWNLOADS_FOLDER)
        val finalFile = File(downloadsDir, "${track.id}.audio")

        // Prevent duplicate download
        if (finalFile.exists() && finalFile.length() > 0L) {
            scope.launch {
                repository.updateDownloadState(
                    trackId = track.id,
                    status = DownloadStatus.DOWNLOADED,
                    progress = 100,
                    localFilePath = finalFile.absolutePath
                )
            }
            return
        }

        if (track.downloadStatus == DownloadStatus.DOWNLOADING ||
            track.downloadStatus == DownloadStatus.QUEUED
        ) {
            return
        }

        pausedTrackIds.remove(track.id)

        scope.launch {
            repository.updateDownloadState(
                trackId = track.id,
                status = DownloadStatus.QUEUED,
                progress = track.downloadProgress,
                localFilePath = null
            )
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
            )
            .build()

        val request = OneTimeWorkRequestBuilder<LullabyDownloadWorker>()
            .setConstraints(constraints)
            .setInputData(
                workDataOf(
                    LullabyDownloadWorker.KEY_TRACK_ID to track.id,
                    LullabyDownloadWorker.KEY_DOWNLOAD_URL to track.downloadUrl,
                    LullabyDownloadWorker.KEY_TRACK_TITLE to track.title
                )
            )
            .addTag(workTag(track.id))
            .build()

        workManager.enqueueUniqueWork(
            uniqueWorkName(track.id),
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    fun pauseDownload(trackId: String) {
        pausedTrackIds.add(trackId)
        workManager.cancelUniqueWork(uniqueWorkName(trackId))
        scope.launch {
            repository.updateDownloadStatusOnly(
                trackId = trackId,
                status = DownloadStatus.PAUSED
            )
        }
    }

    fun cancelDownload(trackId: String) {
        pausedTrackIds.remove(trackId)
        workManager.cancelUniqueWork(uniqueWorkName(trackId))
        val partFile = File(
            File(context.filesDir, LullabyDownloadWorker.DOWNLOADS_FOLDER),
            "$trackId.part"
        )
        runCatching { if (partFile.exists()) partFile.delete() }
        scope.launch {
            repository.clearDownload(trackId)
        }
    }

    fun deleteDownloadedTrack(trackId: String) {
        pausedTrackIds.remove(trackId)
        workManager.cancelUniqueWork(uniqueWorkName(trackId))
        scope.launch {
            repository.clearDownload(trackId)
        }
    }

    fun clearAllDownloads() {
        workManager.cancelAllWork()
        val downloadsDir = File(context.filesDir, LullabyDownloadWorker.DOWNLOADS_FOLDER)
        runCatching {
            downloadsDir.listFiles()?.forEach { it.delete() }
        }
        scope.launch {
            repository.clearAllDownloads()
        }
    }

    fun consumePauseIntent(trackId: String): Boolean {
        return pausedTrackIds.remove(trackId)
    }

    private fun uniqueWorkName(trackId: String): String = "download_$trackId"
    private fun workTag(trackId: String): String = "tag_download_$trackId"
}
