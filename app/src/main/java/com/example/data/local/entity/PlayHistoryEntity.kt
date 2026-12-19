package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "play_history",
    foreignKeys = [
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["track_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["track_id"]),
        Index(value = ["played_at"])
    ]
)
data class PlayHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "history_id")
    val historyId: Long = 0L,

    @ColumnInfo(name = "track_id")
    val trackId: String,

    @ColumnInfo(name = "played_at")
    val playedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "played_duration_seconds")
    val playedDurationSeconds: Int = 0
)
