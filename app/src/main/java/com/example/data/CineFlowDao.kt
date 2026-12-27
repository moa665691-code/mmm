package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CineFlowDao {

    @Query("SELECT * FROM videos ORDER BY addedAt DESC")
    fun observeAllVideos(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE isFavorite = 1 ORDER BY addedAt DESC")
    fun observeFavoriteVideos(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE lastPlayedAt > 0 ORDER BY lastPlayedAt DESC")
    fun observeRecentlyPlayed(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE folder = :folder ORDER BY addedAt DESC")
    fun observeVideosInFolder(folder: String): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE id = :id LIMIT 1")
    suspend fun getVideoById(id: String): VideoEntity?

    @Query("SELECT COUNT(*) FROM videos")
    suspend fun countVideos(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: VideoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoEntity>)

    @Update
    suspend fun updateVideo(video: VideoEntity)

    @Query("DELETE FROM videos WHERE id = :videoId")
    suspend fun deleteVideoById(videoId: String)

    @Query("UPDATE videos SET isFavorite = :isFavorite WHERE id = :videoId")
    suspend fun setFavorite(videoId: String, isFavorite: Boolean)

    @Query("UPDATE videos SET subtitleUri = :subtitleUri WHERE id = :videoId")
    suspend fun setSubtitleUri(videoId: String, subtitleUri: String)

    @Query("UPDATE videos SET lastPositionMs = :positionMs, durationMs = CASE WHEN :durationMs > 0 THEN :durationMs ELSE durationMs END, lastPlayedAt = :playedAt WHERE id = :videoId")
    suspend fun updatePlaybackProgress(
        videoId: String,
        positionMs: Long,
        durationMs: Long,
        playedAt: Long,
    )

    @Query("UPDATE videos SET lastPositionMs = 0, lastPlayedAt = 0 WHERE id = :videoId")
    suspend fun clearFromRecent(videoId: String)

    @Transaction
    @Query("SELECT * FROM playlists ORDER BY createdAt ASC")
    fun observePlaylistsWithVideos(): Flow<List<PlaylistWithVideos>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylists(playlists: List<PlaylistEntity>)

    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)

    @Delete
    suspend fun deletePlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addVideoToPlaylist(crossRef: PlaylistVideoCrossRef)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addVideosToPlaylist(crossRefs: List<PlaylistVideoCrossRef>)

    @Query("DELETE FROM playlist_videos WHERE playlistId = :playlistId AND videoId = :videoId")
    suspend fun removeVideoFromPlaylist(playlistId: String, videoId: String)
}
