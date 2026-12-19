package com.example.data.local.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.example.data.local.entity.TrackEntity

data class TrackWithFavorite(
    @Embedded
    val track: TrackEntity,

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "favorited_at")
    val favoritedAt: Long? = null,

    @ColumnInfo(name = "category_title")
    val categoryTitle: String? = null
)
