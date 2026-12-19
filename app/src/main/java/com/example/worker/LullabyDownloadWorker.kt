package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.BabySleepYaarApp
import com.example.R
import com.example.data.local.model.DownloadStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class LullabyDownloadWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val trackId = inputData.getString(KEY_TRACK_ID) ?: return@withContext Result.failure()
        val downloadUrl = inputData.getString(KEY_DOWNLOAD_URL) ?: return@withContext Result.failure()
        val title = inputData.getString(KEY_TRACK_TITLE) ?: "لالایی"

        val appContainer = (applicationContext as BabySleepYaarApp).appContainer
        val repository = appContainer.repository
        val okHttpClient = appContainer.okHttpClient

        val downloadsDir = File(applicationContext.filesDir, DOWNLOADS_FOLDER).apply {
            if (!exists()) mkdirs()
        }
        val finalFile = File(downloadsDir, "$trackId.audio")
        val partFile = File(downloadsDir, "$trackId.part")

        // Prevent duplicate download if complete file already exists
        if (finalFile.exists() && finalFile.length() > 0L) {
            repository.updateDownloadState(
                trackId = trackId,
                status = DownloadStatus.DOWNLOADED,
                progress = 100,
                localFilePath = finalFile.absolutePath
            )
            return@withContext Result.success()
        }

        ensureChannel()
        setForeground(createForegroundInfo(trackId, title, 0))

        try {
            val existingBytes = if (partFile.exists()) partFile.length() else 0L
            val requestBuilder = Request.Builder().url(downloadUrl)
            if (existingBytes > 0L) {
                requestBuilder.header("Range", "bytes=$existingBytes-")
            }

            okHttpClient.newCall(requestBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    repository.updateDownloadState(trackId, DownloadStatus.FAILED, 0, null)
                    return@withContext Result.retry()
                }

                val isPartial = response.code == 206
                val body = response.body ?: run {
                    repository.updateDownloadState(trackId, DownloadStatus.FAILED, 0, null)
                    return@withContext Result.failure()
                }

                val contentLength = body.contentLength()
                val totalBytes = when {
                    isPartial && contentLength > 0 -> existingBytes + contentLength
                    contentLength > 0 -> contentLength
                    else -> -1L
                }

                if (!isPartial && partFile.exists()) {
                    partFile.delete()
                }

                var downloadedBytes = if (isPartial) existingBytes else 0L
                var lastReportedProgress = -1

                repository.updateDownloadState(
                    trackId = trackId,
                    status = DownloadStatus.DOWNLOADING,
                    progress = if (totalBytes > 0) ((downloadedBytes * 100) / totalBytes).toInt() else 0,
                    localFilePath = null
                )

                FileOutputStream(partFile, isPartial).use { output ->
                    body.byteStream().use { input ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            if (isStopped) {
                                val paused = appContainer.downloadManager.consumePauseIntent(trackId)
                                if (paused) {
                                    val progress = if (totalBytes > 0) {
                                        ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 99)
                                    } else {
                                        0
                                    }
                                    repository.updateDownloadState(trackId, DownloadStatus.PAUSED, progress, null)
                                } else {
                                    partFile.delete()
                                    repository.clearDownload(trackId)
                                }
                                return@withContext Result.failure()
                            }

                            val bytesRead = input.read(buffer)
                            if (bytesRead == -1) break
                            output.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead

                            val progress = if (totalBytes > 0) {
                                ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 99)
                            } else {
                                50
                            }

                            if (progress != lastReportedProgress && (progress - lastReportedProgress >= 3 || progress == 99)) {
                                lastReportedProgress = progress
                                setProgress(workDataOf(KEY_PROGRESS to progress))
                                setForeground(createForegroundInfo(trackId, title, progress))
                                repository.updateDownloadState(
                                    trackId = trackId,
                                    status = DownloadStatus.DOWNLOADING,
                                    progress = progress,
                                    localFilePath = null
                                )
                            }
                        }
                    }
                }

                if (finalFile.exists()) finalFile.delete()
                if (!partFile.renameTo(finalFile)) {
                    partFile.copyTo(finalFile, overwrite = true)
                    partFile.delete()
                }

                repository.updateDownloadState(
                    trackId = trackId,
                    status = DownloadStatus.DOWNLOADED,
                    progress = 100,
                    localFilePath = finalFile.absolutePath
                )
                Result.success()
            }
        } catch (cancel: CancellationException) {
            val paused = appContainer.downloadManager.consumePauseIntent(trackId)
            if (paused) {
                repository.updateDownloadStatusOnly(trackId, DownloadStatus.PAUSED)
            } else {
                partFile.delete()
                repository.clearDownload(trackId)
            }
            throw cancel
        } catch (_: Exception) {
            repository.updateDownloadState(trackId, DownloadStatus.FAILED, 0, null)
            Result.failure()
        }
    }

    private fun createForegroundInfo(trackId: String, title: String, progress: Int): ForegroundInfo {
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("در حال دانلود: $title")
            .setContentText("$progress٪ تکمیل شده")
            .setProgress(100, progress, progress == 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

        val notificationId = trackId.hashCode()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                notificationId,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(notificationId, notification)
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "دانلود لالایی‌ها",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "نمایش پیشرفت دانلود لالایی‌ها برای پخش آفلاین"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    companion object {
        const val KEY_TRACK_ID = "track_id"
        const val KEY_DOWNLOAD_URL = "download_url"
        const val KEY_TRACK_TITLE = "track_title"
        const val KEY_PROGRESS = "progress"
        const val DOWNLOADS_FOLDER = "lullabies"
        private const val CHANNEL_ID = "lullaby_downloads"
    }
}
