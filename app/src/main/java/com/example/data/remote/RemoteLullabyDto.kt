package com.example.data.remote

import com.example.data.local.entity.TrackEntity
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RemoteLullabyDto(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String,
    @Json(name = "category") val category: String,
    @Json(name = "artist") val artist: String,
    @Json(name = "cover_url") val coverUrl: String,
    @Json(name = "stream_url") val streamUrl: String,
    @Json(name = "download_url") val downloadUrl: String,
    @Json(name = "duration") val durationSeconds: Int,
    @Json(name = "file_size") val fileSizeBytes: Long,
    @Json(name = "is_popular") val isPopular: Boolean = false
) {
    fun toEntity(): TrackEntity = TrackEntity(
        id = id,
        title = title,
        categoryId = category,
        artist = artist,
        coverUrl = coverUrl,
        streamUrl = streamUrl,
        downloadUrl = downloadUrl,
        durationSeconds = durationSeconds,
        fileSizeBytes = fileSizeBytes,
        isPopular = isPopular
    )
}

@JsonClass(generateAdapter = true)
data class RemoteCatalogResponse(
    @Json(name = "version") val version: Int = 1,
    @Json(name = "tracks") val tracks: List<RemoteLullabyDto> = emptyList()
)
