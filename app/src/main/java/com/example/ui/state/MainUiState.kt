package com.example.ui.state

import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.UserSettingsEntity
import com.example.data.local.model.RepeatPreference
import com.example.data.local.model.TrackWithFavorite

data class PlayerUiState(
    val currentTrack: TrackWithFavorite? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionSeconds: Int = 0,
    val durationSeconds: Int = 0,
    val repeatPreference: RepeatPreference = RepeatPreference.ONE,
    val shuffleEnabled: Boolean = false,
    val volume: Float = 0.7f,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerTotalMinutes: Int? = null,
    val sleepTimerRemainingSeconds: Int? = null,
    val errorMessage: String? = null
)

data class LibraryFilterState(
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val downloadedOnly: Boolean = false,
    val favoritesOnly: Boolean = false
)

data class MainUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val allTracks: List<TrackWithFavorite> = emptyList(),
    val filteredTracks: List<TrackWithFavorite> = emptyList(),
    val popularTracks: List<TrackWithFavorite> = emptyList(),
    val recentTracks: List<TrackWithFavorite> = emptyList(),
    val downloadedTracks: List<TrackWithFavorite> = emptyList(),
    val favoriteTracks: List<TrackWithFavorite> = emptyList(),
    val totalDownloadedBytes: Long = 0L,
    val settings: UserSettingsEntity = UserSettingsEntity(),
    val filter: LibraryFilterState = LibraryFilterState(),
    val player: PlayerUiState = PlayerUiState()
)
