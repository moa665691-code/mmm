package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val folder: String,
    val uri: String,
    val thumbnailUrl: String,
    val durationMs: Long,
    val lastPositionMs: Long = 0L,
    val lastPlayedAt: Long = 0L,
    val isFavorite: Boolean = false,
    val accentIndex: Int = 0,
    val addedAt: Long = System.currentTimeMillis(),
    val isLocal: Boolean = false,
    val resolutionLabel: String = "HD",
    val subtitleUri: String = "",
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (lastPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val remainingMs: Long
        get() = (durationMs - lastPositionMs).coerceAtLeast(0L)
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val colorKey: String = "peach",
    val motif: String = "vinyl",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "playlist_videos",
    primaryKeys = ["playlistId", "videoId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = VideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("videoId")],
)
data class PlaylistVideoCrossRef(
    val playlistId: String,
    val videoId: String,
    val addedAt: Long = System.currentTimeMillis(),
)

data class PlaylistWithVideos(
    @Embedded val playlist: PlaylistEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PlaylistVideoCrossRef::class,
            parentColumn = "playlistId",
            entityColumn = "videoId",
        ),
    )
    val videos: List<VideoEntity>,
)

data class FolderSummary(
    val name: String,
    val videoCount: Int,
    val previewThumbnailUrl: String,
    val accentIndex: Int,
    val totalDurationMs: Long,
)
