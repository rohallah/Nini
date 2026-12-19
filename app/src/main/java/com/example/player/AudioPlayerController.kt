package com.example.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.local.model.AudioQuality
import com.example.data.local.model.DownloadStatus
import com.example.data.local.model.RepeatPreference
import com.example.data.local.model.TrackWithFavorite
import com.example.util.NetworkMonitor
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class PlayerSnapshot(
    val activeTrackId: String? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val repeatPreference: RepeatPreference = RepeatPreference.ONE,
    val shuffleEnabled: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 0.7f,
    val errorMessage: String? = null
)

class AudioPlayerController(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var positionTickerJob: Job? = null
    private var pendingOnConnected: ((MediaController) -> Unit)? = null
    private var preferredQuality: AudioQuality = AudioQuality.HIGH

    private val _snapshot = MutableStateFlow(PlayerSnapshot())
    val snapshot: StateFlow<PlayerSnapshot> = _snapshot.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncStateFromPlayer()
            if (isPlaying) startPositionTicker() else positionTickerJob?.cancel()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncStateFromPlayer()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncStateFromPlayer()
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            syncStateFromPlayer()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            syncStateFromPlayer()
        }

        override fun onPlayerError(error: PlaybackException) {
            val friendlyMessage = when {
                !NetworkMonitor.isOnline(context) ->
                    "اتصال اینترنت برقرار نیست. لطفاً اینترنت را بررسی کنید یا فایل دانلودشده را پخش نمایید."
                error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                    "خطا در ارتباط با سرور صوتی. لطفاً اتصال اینترنت را بررسی کرده و دوباره تلاش کنید."
                else ->
                    "پخش این فایل با خطا مواجه شد (${error.errorCodeName}). لطفاً فایل دیگری را امتحان کنید."
            }
            _snapshot.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = friendlyMessage
                )
            }
        }
    }

    fun connect(onConnected: ((MediaController) -> Unit)? = null) {
        mediaController?.let { ready ->
            onConnected?.invoke(ready)
            return
        }
        if (onConnected != null) {
            pendingOnConnected = onConnected
        }
        if (controllerFuture != null) return

        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching {
                    val controller = future.get()
                    mediaController = controller
                    controller.addListener(playerListener)
                    controller.volume = _snapshot.value.volume
                    controller.setPlaybackSpeed(_snapshot.value.playbackSpeed)
                    controller.repeatMode = toMedia3Repeat(_snapshot.value.repeatPreference)
                    controller.shuffleModeEnabled = _snapshot.value.shuffleEnabled
                    applyQualityToController(controller, preferredQuality)
                    syncStateFromPlayer()
                    if (controller.isPlaying) {
                        startPositionTicker()
                    }
                    pendingOnConnected?.invoke(controller)
                    pendingOnConnected = null
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    fun playQueue(tracks: List<TrackWithFavorite>, startTrackId: String) {
        if (tracks.isEmpty()) return
        val targetIndex = tracks.indexOfFirst { it.track.id == startTrackId }.coerceAtLeast(0)
        val targetTrack = tracks[targetIndex]

        val localFile = targetTrack.track.localFilePath?.let(::File)
        val hasLocalFile = targetTrack.track.downloadStatus == DownloadStatus.DOWNLOADED &&
            localFile != null && localFile.exists() && localFile.length() > 0L

        if (!hasLocalFile && !NetworkMonitor.isOnline(context)) {
            _snapshot.update {
                it.copy(
                    activeTrackId = targetTrack.track.id,
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "اتصال اینترنت قطع است و این لالایی دانلود نشده است. برای پخش آنلاین اینترنت را وصل کنید."
                )
            }
            return
        }

        _snapshot.update {
            it.copy(
                errorMessage = null,
                activeTrackId = targetTrack.track.id,
                isBuffering = true
            )
        }

        connect { controller ->
            setQueueAndPlay(controller, tracks, targetIndex)
        }
    }

    private fun setQueueAndPlay(
        controller: MediaController,
        tracks: List<TrackWithFavorite>,
        startIndex: Int
    ) {
        val mediaItems = tracks.map { item ->
            val track = item.track
            val localFile = track.localFilePath?.let(::File)
            val uri = if (track.downloadStatus == DownloadStatus.DOWNLOADED &&
                localFile != null && localFile.exists() && localFile.length() > 0L
            ) {
                Uri.fromFile(localFile)
            } else {
                Uri.parse(track.streamUrl)
            }

            val metadata = MediaMetadata.Builder()
                .setTitle(track.title)
                .setArtist(track.artist)
                .setAlbumTitle(item.categoryTitle ?: "خواب‌یار نوزاد")
                .build()

            MediaItem.Builder()
                .setMediaId(track.id)
                .setUri(uri)
                .setMediaMetadata(metadata)
                .build()
        }

        controller.setMediaItems(mediaItems, startIndex, 0L)
        controller.prepare()
        controller.play()
        syncStateFromPlayer()
    }

    fun togglePlayPause() {
        _snapshot.update { it.copy(errorMessage = null) }
        connect { controller ->
            if (controller.isPlaying) {
                controller.pause()
            } else {
                if (controller.playbackState == Player.STATE_IDLE && controller.mediaItemCount > 0) {
                    controller.prepare()
                }
                controller.play()
            }
            syncStateFromPlayer()
        }
    }

    fun pause() {
        mediaController?.pause()
        syncStateFromPlayer()
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        val safePos = positionMs.coerceAtLeast(0L)
        controller.seekTo(safePos)
        _snapshot.update { it.copy(positionMs = safePos) }
    }

    fun skipNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
        } else if (controller.mediaItemCount > 0) {
            controller.seekToDefaultPosition(0)
        }
        controller.play()
    }

    fun skipPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3_000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else if (controller.mediaItemCount > 0) {
            controller.seekToDefaultPosition(controller.mediaItemCount - 1)
        }
        controller.play()
    }

    fun setRepeatPreference(preference: RepeatPreference) {
        _snapshot.update { it.copy(repeatPreference = preference) }
        mediaController?.repeatMode = toMedia3Repeat(preference)
    }

    fun setShuffleEnabled(enabled: Boolean) {
        _snapshot.update { it.copy(shuffleEnabled = enabled) }
        mediaController?.shuffleModeEnabled = enabled
    }

    fun setPlaybackSpeed(speed: Float) {
        val safe = speed.coerceIn(0.5f, 1.5f)
        _snapshot.update { it.copy(playbackSpeed = safe) }
        mediaController?.setPlaybackSpeed(safe)
    }

    fun setVolume(volume: Float) {
        val safe = volume.coerceIn(0f, 1f)
        _snapshot.update { it.copy(volume = safe) }
        mediaController?.volume = safe
    }

    fun applyStreamingQuality(quality: AudioQuality) {
        preferredQuality = quality
        mediaController?.let { controller ->
            applyQualityToController(controller, quality)
        }
    }

    private fun applyQualityToController(controller: MediaController, quality: AudioQuality) {
        val maxBitrate = quality.bitrateKbps * 1000
        val updatedParams: TrackSelectionParameters = controller.trackSelectionParameters
            .buildUpon()
            .setMaxAudioBitrate(maxBitrate)
            .build()
        controller.trackSelectionParameters = updatedParams
    }

    fun clearError() {
        _snapshot.update { it.copy(errorMessage = null) }
    }

    private fun syncStateFromPlayer() {
        val controller = mediaController ?: return
        val mediaId = controller.currentMediaItem?.mediaId ?: _snapshot.value.activeTrackId
        val duration = controller.duration.takeIf { it > 0L } ?: 0L
        _snapshot.update {
            it.copy(
                activeTrackId = mediaId,
                isPlaying = controller.isPlaying,
                isBuffering = controller.playbackState == Player.STATE_BUFFERING,
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = duration
            )
        }
    }

    private fun startPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = scope.launch {
            while (true) {
                val controller = mediaController ?: break
                if (!controller.isPlaying) break
                val duration = controller.duration.takeIf { it > 0L } ?: _snapshot.value.durationMs
                _snapshot.update {
                    it.copy(
                        positionMs = controller.currentPosition.coerceAtLeast(0L),
                        durationMs = duration
                    )
                }
                delay(500L)
            }
        }
    }

    private fun toMedia3Repeat(preference: RepeatPreference): Int = when (preference) {
        RepeatPreference.OFF -> Player.REPEAT_MODE_OFF
        RepeatPreference.ONE -> Player.REPEAT_MODE_ONE
        RepeatPreference.ALL -> Player.REPEAT_MODE_ALL
    }

    fun release() {
        pendingOnConnected = null
        positionTickerJob?.cancel()
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
    }
}
