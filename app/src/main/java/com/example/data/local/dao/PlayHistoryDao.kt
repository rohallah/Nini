package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.PlayHistoryEntity
import com.example.data.local.model.TrackWithFavorite
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayHistoryDao {

    @Query(
        """
        SELECT t.*,
               CASE WHEN f.track_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               f.added_at AS favorited_at,
               c.title AS category_title
        FROM play_history h
        INNER JOIN tracks t ON h.track_id = t.id
        LEFT JOIN favorites f ON t.id = f.track_id
        LEFT JOIN categories c ON t.category_id = c.id
        GROUP BY t.id
        ORDER BY MAX(h.played_at) DESC
        LIMIT :limit
        """
    )
    fun getRecentPlayedTracks(limit: Int = 20): Flow<List<TrackWithFavorite>>

    @Query("SELECT * FROM play_history ORDER BY played_at DESC LIMIT :limit")
    fun getHistoryEntries(limit: Int = 50): Flow<List<PlayHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: PlayHistoryEntity)

    @Query("DELETE FROM play_history")
    suspend fun clearHistory()
}
