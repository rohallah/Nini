package com.example.data.repository

import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TrackEntity
import com.example.data.local.entity.UserSettingsEntity
import com.example.data.local.model.AppThemeMode
import com.example.data.local.model.AudioQuality
import com.example.data.local.model.DownloadStatus
import com.example.data.local.model.RepeatPreference
import com.example.data.local.model.TrackWithFavorite
import kotlinx.coroutines.flow.Flow

interface BabySleepRepository {

    suspend fun ensureSeeded()

    // Categories
    fun observeCategories(): Flow<List<CategoryEntity>>
    fun observeCategory(categoryId: String): Flow<CategoryEntity?>

    // Tracks & Library
    fun observeAllTracks(): Flow<List<TrackWithFavorite>>
    fun observeTracksByCategory(categoryId: String): Flow<List<TrackWithFavorite>>
    fun observePopularTracks(limit: Int = 10): Flow<List<TrackWithFavorite>>
    fun observeRecentTracks(limit: Int = 10): Flow<List<TrackWithFavorite>>
    fun observeDownloadedTracks(): Flow<List<TrackWithFavorite>>
    fun observeTotalDownloadedBytes(): Flow<Long>
    fun searchTracks(
        query: String,
        categoryId: String? = null,
        downloadedOnly: Boolean = false,
        favoritesOnly: Boolean = false
    ): Flow<List<TrackWithFavorite>>
    fun observeTrack(trackId: String): Flow<TrackWithFavorite?>

    suspend fun upsertCatalogTracks(tracks: List<TrackEntity>)
    suspend fun syncCatalogFromRemote(customEndpointUrl: String? = null): Result<Int>
    suspend fun updateDownloadState(
        trackId: String,
        status: DownloadStatus,
        progress: Int,
        localFilePath: String?
    )
    suspend fun updateDownloadStatusOnly(trackId: String, status: DownloadStatus)
    suspend fun clearDownload(trackId: String)
    suspend fun clearAllDownloads()

    // Favorites
    fun observeFavoriteTracks(): Flow<List<TrackWithFavorite>>
    fun observeFavoriteIds(): Flow<List<String>>
    suspend fun toggleFavorite(trackId: String): Boolean

    // Play History
    fun observeRecentHistory(limit: Int = 20): Flow<List<TrackWithFavorite>>
    suspend fun recordPlayback(trackId: String, playedDurationSeconds: Int = 0)
    suspend fun clearHistory()

    // User Settings
    fun observeUserSettings(): Flow<UserSettingsEntity>
    suspend fun updateThemeMode(themeMode: AppThemeMode)
    suspend fun updateStreamingQuality(quality: AudioQuality)
    suspend fun updateDefaultVolume(volume: Float)
    suspend fun updateDefaultSleepTimer(minutes: Int, fadeOutSeconds: Int = 15)
    suspend fun updateRepeatPreference(repeatPreference: RepeatPreference)
    suspend fun updateShuffleEnabled(enabled: Boolean)
    suspend fun updatePlaybackSpeed(speed: Float)
    suspend fun updateDownloadOverWifiOnly(wifiOnly: Boolean)
}
