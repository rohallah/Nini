package com.example.data.repository

import com.example.data.local.BabySleepDatabase
import com.example.data.local.DatabaseSeeder
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.PlayHistoryEntity
import com.example.data.local.entity.TrackEntity
import com.example.data.local.entity.UserSettingsEntity
import com.example.data.local.model.AppThemeMode
import com.example.data.local.model.AudioQuality
import com.example.data.local.model.DownloadStatus
import com.example.data.local.model.RepeatPreference
import com.example.data.local.model.TrackWithFavorite
import com.example.data.remote.LullabyApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File

class BabySleepRepositoryImpl(
    private val database: BabySleepDatabase,
    private val apiService: LullabyApiService? = null
) : BabySleepRepository {

    private val categoryDao = database.categoryDao()
    private val trackDao = database.trackDao()
    private val favoriteDao = database.favoriteDao()
    private val playHistoryDao = database.playHistoryDao()
    private val userSettingsDao = database.userSettingsDao()

    override suspend fun ensureSeeded() {
        if (categoryDao.getCategoryCount() == 0) {
            categoryDao.insertCategories(DatabaseSeeder.defaultCategories)
        }
        if (trackDao.getTrackCount() == 0) {
            trackDao.upsertCatalogTracks(DatabaseSeeder.defaultTracks)
        }
        if (userSettingsDao.getSettingsOnce() == null) {
            userSettingsDao.upsertSettings(DatabaseSeeder.defaultUserSettings)
        }
    }

    override fun observeCategories(): Flow<List<CategoryEntity>> =
        categoryDao.getAllCategories()

    override fun observeCategory(categoryId: String): Flow<CategoryEntity?> =
        categoryDao.getCategoryById(categoryId)

    override fun observeAllTracks(): Flow<List<TrackWithFavorite>> =
        trackDao.getAllTracksWithFavorite()

    override fun observeTracksByCategory(categoryId: String): Flow<List<TrackWithFavorite>> =
        trackDao.getTracksByCategory(categoryId)

    override fun observePopularTracks(limit: Int): Flow<List<TrackWithFavorite>> =
        trackDao.getPopularTracks(limit)

    override fun observeRecentTracks(limit: Int): Flow<List<TrackWithFavorite>> =
        trackDao.getRecentTracks(limit)

    override fun observeDownloadedTracks(): Flow<List<TrackWithFavorite>> =
        trackDao.getDownloadedTracks()

    override fun observeTotalDownloadedBytes(): Flow<Long> =
        trackDao.getTotalDownloadedSizeBytes()

    override fun searchTracks(
        query: String,
        categoryId: String?,
        downloadedOnly: Boolean,
        favoritesOnly: Boolean
    ): Flow<List<TrackWithFavorite>> =
        trackDao.searchTracks(
            query = query.trim(),
            categoryId = categoryId,
            downloadedOnly = downloadedOnly,
            favoritesOnly = favoritesOnly
        )

    override fun observeTrack(trackId: String): Flow<TrackWithFavorite?> =
        trackDao.getTrackWithFavoriteById(trackId)

    override suspend fun upsertCatalogTracks(tracks: List<TrackEntity>) {
        trackDao.upsertCatalogTracks(tracks)
    }

    override suspend fun syncCatalogFromRemote(customEndpointUrl: String?): Result<Int> {
        val service = apiService ?: return Result.success(0)
        return runCatching {
            val response = if (customEndpointUrl.isNullOrBlank()) {
                service.fetchCatalog()
            } else {
                service.fetchCatalogFromUrl(customEndpointUrl)
            }
            val entities = response.tracks.map { it.toEntity() }
            if (entities.isNotEmpty()) {
                trackDao.upsertCatalogTracks(entities)
            }
            entities.size
        }
    }

    override suspend fun updateDownloadState(
        trackId: String,
        status: DownloadStatus,
        progress: Int,
        localFilePath: String?
    ) {
        trackDao.updateDownloadState(
            trackId = trackId,
            status = status,
            progress = progress.coerceIn(0, 100),
            localFilePath = localFilePath
        )
    }

    override suspend fun updateDownloadStatusOnly(trackId: String, status: DownloadStatus) {
        trackDao.updateDownloadStatusOnly(trackId = trackId, status = status)
    }

    override suspend fun clearDownload(trackId: String) {
        val existing = trackDao.getTrackEntityById(trackId)
        existing?.localFilePath?.let { path ->
            runCatching { File(path).delete() }
        }
        trackDao.clearDownload(trackId)
    }

    override suspend fun clearAllDownloads() {
        val downloaded = trackDao.getDownloadedTracks().first()
        downloaded.forEach { item ->
            item.track.localFilePath?.let { path ->
                runCatching { File(path).delete() }
            }
            trackDao.clearDownload(item.track.id)
        }
    }

    override fun observeFavoriteTracks(): Flow<List<TrackWithFavorite>> =
        favoriteDao.getFavoriteTracks()

    override fun observeFavoriteIds(): Flow<List<String>> =
        favoriteDao.getFavoriteTrackIds()

    override suspend fun toggleFavorite(trackId: String): Boolean =
        favoriteDao.toggleFavorite(trackId)

    override fun observeRecentHistory(limit: Int): Flow<List<TrackWithFavorite>> =
        playHistoryDao.getRecentPlayedTracks(limit)

    override suspend fun recordPlayback(trackId: String, playedDurationSeconds: Int) {
        val now = System.currentTimeMillis()
        trackDao.incrementPlayStats(trackId = trackId, playedAt = now)
        playHistoryDao.insertHistory(
            PlayHistoryEntity(
                trackId = trackId,
                playedAt = now,
                playedDurationSeconds = playedDurationSeconds
            )
        )
    }

    override suspend fun clearHistory() {
        playHistoryDao.clearHistory()
    }

    override fun observeUserSettings(): Flow<UserSettingsEntity> =
        userSettingsDao.observeSettings().map { it ?: DatabaseSeeder.defaultUserSettings }

    override suspend fun updateThemeMode(themeMode: AppThemeMode) {
        ensureSettingsRowExists()
        userSettingsDao.updateThemeMode(themeMode)
    }

    override suspend fun updateStreamingQuality(quality: AudioQuality) {
        ensureSettingsRowExists()
        userSettingsDao.updateStreamingQuality(quality)
    }

    override suspend fun updateDefaultVolume(volume: Float) {
        ensureSettingsRowExists()
        userSettingsDao.updateDefaultVolume(volume.coerceIn(0f, 1f))
    }

    override suspend fun updateDefaultSleepTimer(minutes: Int, fadeOutSeconds: Int) {
        ensureSettingsRowExists()
        userSettingsDao.updateDefaultSleepTimer(
            minutes = minutes.coerceIn(1, 240),
            fadeOutSeconds = fadeOutSeconds.coerceIn(3, 60)
        )
    }

    override suspend fun updateRepeatPreference(repeatPreference: RepeatPreference) {
        ensureSettingsRowExists()
        userSettingsDao.updateRepeatPreference(repeatPreference)
    }

    override suspend fun updateShuffleEnabled(enabled: Boolean) {
        ensureSettingsRowExists()
        userSettingsDao.updateShuffleEnabled(enabled)
    }

    override suspend fun updatePlaybackSpeed(speed: Float) {
        ensureSettingsRowExists()
        userSettingsDao.updatePlaybackSpeed(speed.coerceIn(0.5f, 1.5f))
    }

    override suspend fun updateDownloadOverWifiOnly(wifiOnly: Boolean) {
        ensureSettingsRowExists()
        userSettingsDao.updateDownloadOverWifiOnly(wifiOnly)
    }

    private suspend fun ensureSettingsRowExists() {
        if (userSettingsDao.getSettingsOnce() == null) {
            userSettingsDao.upsertSettings(DatabaseSeeder.defaultUserSettings)
        }
    }
}
