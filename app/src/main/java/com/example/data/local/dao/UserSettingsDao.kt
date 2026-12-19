package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.UserSettingsEntity
import com.example.data.local.model.AppThemeMode
import com.example.data.local.model.AudioQuality
import com.example.data.local.model.RepeatPreference
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSettingsDao {

    @Query("SELECT * FROM user_settings WHERE id = ${UserSettingsEntity.SINGLETON_ID} LIMIT 1")
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = ${UserSettingsEntity.SINGLETON_ID} LIMIT 1")
    suspend fun getSettingsOnce(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: UserSettingsEntity)

    @Query(
        """
        UPDATE user_settings
        SET theme_mode = :themeMode,
            updated_at = :updatedAt
        WHERE id = ${UserSettingsEntity.SINGLETON_ID}
        """
    )
    suspend fun updateThemeMode(
        themeMode: AppThemeMode,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE user_settings
        SET streaming_quality = :quality,
            updated_at = :updatedAt
        WHERE id = ${UserSettingsEntity.SINGLETON_ID}
        """
    )
    suspend fun updateStreamingQuality(
        quality: AudioQuality,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE user_settings
        SET default_volume = :volume,
            updated_at = :updatedAt
        WHERE id = ${UserSettingsEntity.SINGLETON_ID}
        """
    )
    suspend fun updateDefaultVolume(
        volume: Float,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE user_settings
        SET default_sleep_timer_minutes = :minutes,
            fade_out_duration_seconds = :fadeOutSeconds,
            updated_at = :updatedAt
        WHERE id = ${UserSettingsEntity.SINGLETON_ID}
        """
    )
    suspend fun updateDefaultSleepTimer(
        minutes: Int,
        fadeOutSeconds: Int,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE user_settings
        SET repeat_preference = :repeatPreference,
            updated_at = :updatedAt
        WHERE id = ${UserSettingsEntity.SINGLETON_ID}
        """
    )
    suspend fun updateRepeatPreference(
        repeatPreference: RepeatPreference,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE user_settings
        SET shuffle_enabled = :shuffleEnabled,
            updated_at = :updatedAt
        WHERE id = ${UserSettingsEntity.SINGLETON_ID}
        """
    )
    suspend fun updateShuffleEnabled(
        shuffleEnabled: Boolean,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE user_settings
        SET playback_speed = :speed,
            updated_at = :updatedAt
        WHERE id = ${UserSettingsEntity.SINGLETON_ID}
        """
    )
    suspend fun updatePlaybackSpeed(
        speed: Float,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE user_settings
        SET download_over_wifi_only = :wifiOnly,
            updated_at = :updatedAt
        WHERE id = ${UserSettingsEntity.SINGLETON_ID}
        """
    )
    suspend fun updateDownloadOverWifiOnly(
        wifiOnly: Boolean,
        updatedAt: Long = System.currentTimeMillis()
    )
}
