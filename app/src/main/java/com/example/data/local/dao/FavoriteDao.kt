package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.model.TrackWithFavorite
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query(
        """
        SELECT t.*,
               1 AS is_favorite,
               f.added_at AS favorited_at,
               c.title AS category_title
        FROM favorites f
        INNER JOIN tracks t ON f.track_id = t.id
        LEFT JOIN categories c ON t.category_id = c.id
        ORDER BY f.added_at DESC
        """
    )
    fun getFavoriteTracks(): Flow<List<TrackWithFavorite>>

    @Query("SELECT track_id FROM favorites ORDER BY added_at DESC")
    fun getFavoriteTrackIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE track_id = :trackId)")
    fun isFavorite(trackId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE track_id = :trackId)")
    suspend fun isFavoriteOnce(trackId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE track_id = :trackId")
    suspend fun removeFavorite(trackId: String)

    @Transaction
    suspend fun toggleFavorite(trackId: String): Boolean {
        return if (isFavoriteOnce(trackId)) {
            removeFavorite(trackId)
            false
        } else {
            addFavorite(FavoriteEntity(trackId = trackId))
            true
        }
    }

    @Query("DELETE FROM favorites")
    suspend fun clearAllFavorites()
}
