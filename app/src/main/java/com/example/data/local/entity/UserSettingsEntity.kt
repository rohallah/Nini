package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.local.model.AppThemeMode
import com.example.data.local.model.AudioQuality
import com.example.data.local.model.RepeatPreference

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int = SINGLETON_ID,

    @ColumnInfo(name = "streaming_quality")
    val streamingQuality: AudioQuality = AudioQuality.HIGH,

    @ColumnInfo(name = "theme_mode")
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,

    @ColumnInfo(name = "default_volume")
    val defaultVolume: Float = 0.7f,

    @ColumnInfo(name = "default_sleep_timer_minutes")
    val defaultSleepTimerMinutes: Int = 15,

    @ColumnInfo(name = "fade_out_duration_seconds")
    val fadeOutDurationSeconds: Int = 15,

    @ColumnInfo(name = "playback_speed")
    val playbackSpeed: Float = 1.0f,

    @ColumnInfo(name = "repeat_preference")
    val repeatPreference: RepeatPreference = RepeatPreference.ONE,

    @ColumnInfo(name = "shuffle_enabled")
    val shuffleEnabled: Boolean = false,

    @ColumnInfo(name = "auto_play_next")
    val autoPlayNext: Boolean = true,

    @ColumnInfo(name = "download_over_wifi_only")
    val downloadOverWifiOnly: Boolean = false,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
