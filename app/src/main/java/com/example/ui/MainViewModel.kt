package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.UserSettingsEntity
import com.example.data.local.model.AppThemeMode
import com.example.data.local.model.AudioQuality
import com.example.data.local.model.DownloadStatus
import com.example.data.local.model.RepeatPreference
import com.example.data.local.model.TrackWithFavorite
import com.example.data.repository.BabySleepRepository
import com.example.player.AudioPlayerController
import com.example.ui.state.LibraryFilterState
import com.example.ui.state.MainUiState
import com.example.ui.state.PlayerUiState
import com.example.worker.LullabyDownloadManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: BabySleepRepository,
    private val playerController: AudioPlayerController,
    private val downloadManager: LullabyDownloadManager
) : ViewModel() {

    private val filterState = MutableStateFlow(LibraryFilterState())
    private val timerState = MutableStateFlow<Pair<Int?, Int?>>(null to null)
    private var sleepTimerJob: Job? = null
    private var lastInitializedSettings = false

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.observeUserSettings().collect { settings ->
                if (!lastInitializedSettings) {
                    lastInitializedSettings = true
                    playerController.setVolume(settings.defaultVolume)
                    playerController.setRepeatPreference(settings.repeatPreference)
                    playerController.setShuffleEnabled(settings.shuffleEnabled)
                    playerController.setPlaybackSpeed(settings.playbackSpeed)
                    playerController.applyStreamingQuality(settings.streamingQuality)
                }
            }
        }
    }

    private val filteredTracksFlow = filterState.flatMapLatest { filter ->
        repository.searchTracks(
            query = filter.searchQuery,
            categoryId = filter.selectedCategoryId,
            downloadedOnly = filter.downloadedOnly,
            favoritesOnly = filter.favoritesOnly
        )
    }

    private val libraryBundleFlow = combine(
        repository.observeCategories(),
        repository.observeAllTracks(),
        filteredTracksFlow,
        repository.observePopularTracks(limit = 8),
        repository.observeRecentHistory(limit = 8)
    ) { categories, allTracks, filtered, popular, recent ->
        LibraryBundle(
            categories = categories,
            allTracks = allTracks,
            filteredTracks = filtered,
            popularTracks = popular,
            recentTracks = recent
        )
    }

    private val userDataBundleFlow = combine(
        repository.observeDownloadedTracks(),
        repository.observeFavoriteTracks(),
        repository.observeTotalDownloadedBytes(),
        repository.observeUserSettings()
    ) { downloaded, favorites, totalBytes, settings ->
        UserDataBundle(
            downloadedTracks = downloaded,
            favoriteTracks = favorites,
            totalDownloadedBytes = totalBytes,
            settings = settings
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        libraryBundleFlow,
        userDataBundleFlow,
        filterState,
        playerController.snapshot,
        timerState
    ) { library, userData, filter, snapshot, timerPair ->
        val activeTrack = snapshot.activeTrackId?.let { id ->
            library.allTracks.find { it.track.id == id }
        }
        val durationSec = if (snapshot.durationMs > 0L) {
            (snapshot.durationMs / 1000L).toInt()
        } else {
            activeTrack?.track?.durationSeconds ?: 0
        }
        val positionSec = (snapshot.positionMs / 1000L).toInt().coerceAtLeast(0)

        MainUiState(
            categories = library.categories,
            allTracks = library.allTracks,
            filteredTracks = library.filteredTracks,
            popularTracks = library.popularTracks,
            recentTracks = library.recentTracks,
            downloadedTracks = userData.downloadedTracks,
            favoriteTracks = userData.favoriteTracks,
            totalDownloadedBytes = userData.totalDownloadedBytes,
            settings = userData.settings,
            filter = filter,
            player = PlayerUiState(
                currentTrack = activeTrack,
                isPlaying = snapshot.isPlaying,
                isBuffering = snapshot.isBuffering,
                positionSeconds = positionSec,
                durationSeconds = durationSec,
                repeatPreference = snapshot.repeatPreference,
                shuffleEnabled = snapshot.shuffleEnabled,
                volume = snapshot.volume,
                playbackSpeed = snapshot.playbackSpeed,
                sleepTimerTotalMinutes = timerPair.first,
                sleepTimerRemainingSeconds = timerPair.second,
                errorMessage = snapshot.errorMessage
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun updateSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun selectCategoryFilter(categoryId: String?) {
        filterState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun toggleDownloadedOnlyFilter() {
        filterState.update { it.copy(downloadedOnly = !it.downloadedOnly) }
    }

    fun toggleFavoritesOnlyFilter() {
        filterState.update { it.copy(favoritesOnly = !it.favoritesOnly) }
    }

    fun clearFilters() {
        filterState.value = LibraryFilterState()
    }

    fun toggleFavorite(trackId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(trackId)
        }
    }

    fun playTrack(track: TrackWithFavorite) {
        val currentId = uiState.value.player.currentTrack?.track?.id
        if (currentId == track.track.id) {
            playerController.togglePlayPause()
            return
        }
        val queue = uiState.value.filteredTracks.ifEmpty { uiState.value.allTracks }
        val finalQueue = if (queue.any { it.track.id == track.track.id }) queue else uiState.value.allTracks
        playerController.playQueue(finalQueue, track.track.id)
        viewModelScope.launch {
            repository.recordPlayback(track.track.id)
        }
    }

    fun togglePlayPause() {
        if (uiState.value.player.currentTrack == null) {
            val first = uiState.value.popularTracks.firstOrNull()
                ?: uiState.value.allTracks.firstOrNull()
            if (first != null) {
                playTrack(first)
            }
            return
        }
        playerController.togglePlayPause()
    }

    fun seekToSeconds(seconds: Int) {
        playerController.seekTo(seconds.toLong() * 1000L)
    }

    fun skipNext() {
        playerController.skipNext()
    }

    fun skipPrevious() {
        playerController.skipPrevious()
    }

    fun cycleRepeatMode() {
        val next = when (uiState.value.player.repeatPreference) {
            RepeatPreference.OFF -> RepeatPreference.ONE
            RepeatPreference.ONE -> RepeatPreference.ALL
            RepeatPreference.ALL -> RepeatPreference.OFF
        }
        playerController.setRepeatPreference(next)
        viewModelScope.launch { repository.updateRepeatPreference(next) }
    }

    fun toggleShuffle() {
        val next = !uiState.value.player.shuffleEnabled
        playerController.setShuffleEnabled(next)
        viewModelScope.launch { repository.updateShuffleEnabled(next) }
    }

    fun setPlayerVolume(volume: Float) {
        playerController.setVolume(volume)
    }

    fun setPlaybackSpeed(speed: Float) {
        playerController.setPlaybackSpeed(speed)
        viewModelScope.launch { repository.updatePlaybackSpeed(speed) }
    }

    fun clearPlaybackError() {
        playerController.clearError()
    }

    // Downloads
    fun handleDownloadAction(item: TrackWithFavorite) {
        val track = item.track
        val wifiOnly = uiState.value.settings.downloadOverWifiOnly
        when (track.downloadStatus) {
            DownloadStatus.NOT_DOWNLOADED,
            DownloadStatus.FAILED,
            DownloadStatus.PAUSED -> downloadManager.startOrResumeDownload(track, wifiOnly)
            DownloadStatus.DOWNLOADING,
            DownloadStatus.QUEUED -> downloadManager.pauseDownload(track.id)
            DownloadStatus.DOWNLOADED -> downloadManager.deleteDownloadedTrack(track.id)
        }
    }

    fun cancelDownload(trackId: String) {
        downloadManager.cancelDownload(trackId)
    }

    fun deleteDownloadedTrack(trackId: String) {
        downloadManager.deleteDownloadedTrack(trackId)
    }

    fun clearAllDownloads() {
        downloadManager.clearAllDownloads()
    }

    // Sleep Timer with smooth fade-out
    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            timerState.value = null to null
            return
        }
        val totalSeconds = minutes * 60
        timerState.value = minutes to totalSeconds

        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSeconds
            val initialVolume = playerController.snapshot.value.volume
            while (remaining > 0) {
                delay(1_000L)
                remaining--
                val fadeWindow = uiState.value.settings.fadeOutDurationSeconds.coerceAtLeast(5)
                if (remaining in 1..fadeWindow) {
                    val fadedVolume = initialVolume * (remaining.toFloat() / fadeWindow.toFloat())
                    playerController.setVolume(fadedVolume)
                }
                timerState.value = minutes to remaining
            }
            playerController.pause()
            playerController.setVolume(initialVolume)
            timerState.value = null to null
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        timerState.value = null to null
        playerController.setVolume(uiState.value.settings.defaultVolume)
    }

    // Settings
    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun setStreamingQuality(quality: AudioQuality) {
        playerController.applyStreamingQuality(quality)
        viewModelScope.launch { repository.updateStreamingQuality(quality) }
    }

    fun setDefaultSleepTimer(minutes: Int) {
        viewModelScope.launch { repository.updateDefaultSleepTimer(minutes) }
    }

    fun setDefaultVolume(volume: Float) {
        playerController.setVolume(volume)
        viewModelScope.launch { repository.updateDefaultVolume(volume) }
    }

    fun setDownloadOverWifiOnly(wifiOnly: Boolean) {
        viewModelScope.launch { repository.updateDownloadOverWifiOnly(wifiOnly) }
    }

    override fun onCleared() {
        super.onCleared()
        playerController.release()
    }

    private data class LibraryBundle(
        val categories: List<CategoryEntity>,
        val allTracks: List<TrackWithFavorite>,
        val filteredTracks: List<TrackWithFavorite>,
        val popularTracks: List<TrackWithFavorite>,
        val recentTracks: List<TrackWithFavorite>
    )

    private data class UserDataBundle(
        val downloadedTracks: List<TrackWithFavorite>,
        val favoriteTracks: List<TrackWithFavorite>,
        val totalDownloadedBytes: Long,
        val settings: UserSettingsEntity
    )

    class Factory(
        private val repository: BabySleepRepository,
        private val playerController: AudioPlayerController,
        private val downloadManager: LullabyDownloadManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, playerController, downloadManager) as T
        }
    }
}
