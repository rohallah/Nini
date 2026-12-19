package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BabySleepDatabase
import com.example.data.local.DatabaseSeeder
import com.example.data.local.entity.TrackEntity
import com.example.data.local.model.AppThemeMode
import com.example.data.local.model.AudioQuality
import com.example.data.local.model.DownloadStatus
import com.example.data.repository.BabySleepRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomDatabaseTest {

    private lateinit var database: BabySleepDatabase
    private lateinit var repository: BabySleepRepositoryImpl

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, BabySleepDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = BabySleepRepositoryImpl(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun ensureSeeded_populatesAll13CategoriesAndVerifiedTracks() = runTest {
        repository.ensureSeeded()

        val categories = repository.observeCategories().first()
        val tracks = repository.observeAllTracks().first()
        val settings = repository.observeUserSettings().first()

        assertEquals(13, categories.size)
        assertEquals(DatabaseSeeder.defaultTracks.size, tracks.size)
        categories.forEach { category ->
            val categoryTracks = tracks.filter { it.track.categoryId == category.id }
            assertTrue("Category ${category.id} must have at least one track", categoryTracks.isNotEmpty())
        }
        tracks.forEach { item ->
            assertTrue(item.track.streamUrl.startsWith("https://"))
            assertTrue(item.track.downloadUrl.startsWith("https://"))
            assertTrue(item.track.durationSeconds > 0)
            assertTrue(item.track.fileSizeBytes > 0L)
        }
        assertEquals(AppThemeMode.SYSTEM, settings.themeMode)
        assertEquals(AudioQuality.HIGH, settings.streamingQuality)
        assertEquals(15, settings.defaultSleepTimerMinutes)
    }

    @Test
    fun trackFavoritesSearchAndHistory_workAcrossDaos() = runTest {
        repository.ensureSeeded()

        val sampleTrack = TrackEntity(
            id = "track_rain_test",
            title = "باران آزمایشی شبانه",
            categoryId = "rain_sounds",
            artist = "طبیعت آرام",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/3/3d/Rain.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/3/3d/Rain.ogg",
            durationSeconds = 320,
            fileSizeBytes = 4_200_000L,
            isPopular = true
        )
        repository.upsertCatalogTracks(listOf(sampleTrack))

        val addedFav = repository.toggleFavorite(sampleTrack.id)
        assertTrue(addedFav)

        val favorites = repository.observeFavoriteTracks().first()
        assertTrue(favorites.any { it.track.id == sampleTrack.id })

        repository.updateDownloadState(
            trackId = sampleTrack.id,
            status = DownloadStatus.DOWNLOADED,
            progress = 100,
            localFilePath = "/files/lullabies/track_rain_test.audio"
        )
        val downloadedBytes = repository.observeTotalDownloadedBytes().first()
        assertEquals(4_200_000L, downloadedBytes)

        val searchResults = repository.searchTracks(
            query = "آزمایشی",
            downloadedOnly = true,
            favoritesOnly = true
        ).first()
        assertEquals(1, searchResults.size)

        repository.recordPlayback(sampleTrack.id, playedDurationSeconds = 45)
        val recentHistory = repository.observeRecentHistory().first()
        assertEquals(sampleTrack.id, recentHistory.first().track.id)
        assertEquals(1, recentHistory.first().track.playCount)

        val removedFav = repository.toggleFavorite(sampleTrack.id)
        assertFalse(removedFav)
    }

    @Test
    fun userSettings_persistThemeQualityTimerAndVolumeUpdates() = runTest {
        repository.ensureSeeded()

        repository.updateThemeMode(AppThemeMode.DARK)
        repository.updateStreamingQuality(AudioQuality.MEDIUM)
        repository.updateDefaultSleepTimer(minutes = 45, fadeOutSeconds = 20)
        repository.updateDefaultVolume(0.55f)
        repository.updateDownloadOverWifiOnly(true)

        val updated = repository.observeUserSettings().first()
        assertEquals(AppThemeMode.DARK, updated.themeMode)
        assertEquals(AudioQuality.MEDIUM, updated.streamingQuality)
        assertEquals(45, updated.defaultSleepTimerMinutes)
        assertEquals(20, updated.fadeOutDurationSeconds)
        assertEquals(0.55f, updated.defaultVolume, 0.001f)
        assertTrue(updated.downloadOverWifiOnly)
    }
}
