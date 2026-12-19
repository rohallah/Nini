package com.example.data.local.converter

import androidx.room.TypeConverter
import com.example.data.local.model.AppThemeMode
import com.example.data.local.model.AudioQuality
import com.example.data.local.model.DownloadStatus
import com.example.data.local.model.RepeatPreference

class RoomConverters {

    @TypeConverter
    fun fromDownloadStatus(value: DownloadStatus): String = value.name

    @TypeConverter
    fun toDownloadStatus(value: String): DownloadStatus =
        runCatching { DownloadStatus.valueOf(value) }.getOrDefault(DownloadStatus.NOT_DOWNLOADED)

    @TypeConverter
    fun fromAudioQuality(value: AudioQuality): String = value.name

    @TypeConverter
    fun toAudioQuality(value: String): AudioQuality =
        runCatching { AudioQuality.valueOf(value) }.getOrDefault(AudioQuality.HIGH)

    @TypeConverter
    fun fromAppThemeMode(value: AppThemeMode): String = value.name

    @TypeConverter
    fun toAppThemeMode(value: String): AppThemeMode =
        runCatching { AppThemeMode.valueOf(value) }.getOrDefault(AppThemeMode.SYSTEM)

    @TypeConverter
    fun fromRepeatPreference(value: RepeatPreference): String = value.name

    @TypeConverter
    fun toRepeatPreference(value: String): RepeatPreference =
        runCatching { RepeatPreference.valueOf(value) }.getOrDefault(RepeatPreference.ONE)
}
