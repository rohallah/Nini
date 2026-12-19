package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.TrackEntity
import com.example.data.local.model.DownloadStatus
import com.example.data.local.model.TrackWithFavorite
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {

    @Query(
        """
        SELECT t.*,
               CASE WHEN f.track_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               f.added_at AS favorited_at,
               c.title AS category_title
        FROM tracks t
        LEFT JOIN favorites f ON t.id = f.track_id
        LEFT JOIN categories c ON t.category_id = c.id
        ORDER BY t.created_at DESC, t.title ASC
        """
    )
    fun getAllTracksWithFavorite(): Flow<List<TrackWithFavorite>>

    @Query(
        """
        SELECT t.*,
               CASE WHEN f.track_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               f.added_at AS favorited_at,
               c.title AS category_title
        FROM tracks t
        LEFT JOIN favorites f ON t.id = f.track_id
        LEFT JOIN categories c ON t.category_id = c.id
        WHERE t.category_id = :categoryId
        ORDER BY t.is_popular DESC, t.title ASC
        """
    )
    fun getTracksByCategory(categoryId: String): Flow<List<TrackWithFavorite>>

    @Query(
        """
        SELECT t.*,
               CASE WHEN f.track_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               f.added_at AS favorited_at,
               c.title AS category_title
        FROM tracks t
        LEFT JOIN favorites f ON t.id = f.track_id
        LEFT JOIN categories c ON t.category_id = c.id
        WHERE t.is_popular = 1
        ORDER BY t.play_count DESC, t.title ASC
        LIMIT :limit
        """
    )
    fun getPopularTracks(limit: Int = 10): Flow<List<TrackWithFavorite>>

    @Query(
        """
        SELECT t.*,
               CASE WHEN f.track_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               f.added_at AS favorited_at,
               c.title AS category_title
        FROM tracks t
        LEFT JOIN favorites f ON t.id = f.track_id
        LEFT JOIN categories c ON t.category_id = c.id
        WHERE t.last_played_at IS NOT NULL
        ORDER BY t.last_played_at DESC
        LIMIT :limit
        """
    )
    fun getRecentTracks(limit: Int = 10): Flow<List<TrackWithFavorite>>

    @Query(
        """
        SELECT t.*,
               CASE WHEN f.track_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               f.added_at AS favorited_at,
               c.title AS category_title
        FROM tracks t
        LEFT JOIN favorites f ON t.id = f.track_id
        LEFT JOIN categories c ON t.category_id = c.id
        WHERE t.download_status = 'DOWNLOADED'
        ORDER BY t.title ASC
        """
    )
    fun getDownloadedTracks(): Flow<List<TrackWithFavorite>>

    @Query(
        """
        SELECT COALESCE(SUM(file_size_bytes), 0)
        FROM tracks
        WHERE download_status = 'DOWNLOADED'
        """
    )
    fun getTotalDownloadedSizeBytes(): Flow<Long>

    @Query(
        """
        SELECT t.*,
               CASE WHEN f.track_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               f.added_at AS favorited_at,
               c.title AS category_title
        FROM tracks t
        LEFT JOIN favorites f ON t.id = f.track_id
        LEFT JOIN categories c ON t.category_id = c.id
        WHERE (:query = '' OR t.title LIKE '%' || :query || '%' OR t.artist LIKE '%' || :query || '%' OR c.title LIKE '%' || :query || '%')
          AND (:categoryId IS NULL OR t.category_id = :categoryId)
          AND (:downloadedOnly = 0 OR t.download_status = 'DOWNLOADED')
          AND (:favoritesOnly = 0 OR f.track_id IS NOT NULL)
        ORDER BY t.is_popular DESC, t.title ASC
        """
    )
    fun searchTracks(
        query: String,
        categoryId: String? = null,
        downloadedOnly: Boolean = false,
        favoritesOnly: Boolean = false
    ): Flow<List<TrackWithFavorite>>

    @Query(
        """
        SELECT t.*,
               CASE WHEN f.track_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               f.added_at AS favorited_at,
               c.title AS category_title
        FROM tracks t
        LEFT JOIN favorites f ON t.id = f.track_id
        LEFT JOIN categories c ON t.category_id = c.id
        WHERE t.id = :trackId
        LIMIT 1
        """
    )
    fun getTrackWithFavoriteById(trackId: String): Flow<TrackWithFavorite?>

    @Query("SELECT * FROM tracks WHERE id = :trackId LIMIT 1")
    suspend fun getTrackEntityById(trackId: String): TrackEntity?

    @Query("SELECT COUNT(*) FROM tracks")
    suspend fun getTrackCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrackIgnore(track: TrackEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<TrackEntity>)

    @Update
    suspend fun updateTrack(track: TrackEntity)

    @Transaction
    suspend fun upsertCatalogTracks(tracks: List<TrackEntity>) {
        tracks.forEach { incoming ->
            val existing = getTrackEntityById(incoming.id)
            if (existing == null) {
                insertTrackIgnore(incoming)
            } else {
                updateTrack(
                    existing.copy(
                        title = incoming.title,
                        categoryId = incoming.categoryId,
                        artist = incoming.artist,
                        coverUrl = incoming.coverUrl,
                        streamUrl = incoming.streamUrl,
                        downloadUrl = incoming.downloadUrl,
                        durationSeconds = incoming.durationSeconds,
                        fileSizeBytes = incoming.fileSizeBytes,
                        isPopular = incoming.isPopular
                    )
                )
            }
        }
    }

    @Query(
        """
        UPDATE tracks
        SET download_status = :status,
            download_progress = :progress,
            local_file_path = :localFilePath
        WHERE id = :trackId
        """
    )
    suspend fun updateDownloadState(
        trackId: String,
        status: DownloadStatus,
        progress: Int,
        localFilePath: String?
    )

    @Query(
        """
        UPDATE tracks
        SET download_status = :status
        WHERE id = :trackId
        """
    )
    suspend fun updateDownloadStatusOnly(
        trackId: String,
        status: DownloadStatus
    )

    @Query(
        """
        UPDATE tracks
        SET download_status = 'NOT_DOWNLOADED',
            download_progress = 0,
            local_file_path = NULL
        WHERE id = :trackId
        """
    )
    suspend fun clearDownload(trackId: String)

    @Query(
        """
        UPDATE tracks
        SET play_count = play_count + 1,
            last_played_at = :playedAt
        WHERE id = :trackId
        """
    )
    suspend fun incrementPlayStats(trackId: String, playedAt: Long)

    @Query("DELETE FROM tracks WHERE id = :trackId")
    suspend fun deleteTrackById(trackId: String)
}
