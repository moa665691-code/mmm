package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class CineFlowRepository(
    private val context: Context,
    private val dao: CineFlowDao,
    val preferences: PlayerPreferences,
) {
    val allVideos: Flow<List<VideoEntity>> = dao.observeAllVideos()
    val favoriteVideos: Flow<List<VideoEntity>> = dao.observeFavoriteVideos()
    val recentlyPlayed: Flow<List<VideoEntity>> = dao.observeRecentlyPlayed()
    val playlists: Flow<List<PlaylistWithVideos>> = dao.observePlaylistsWithVideos()

    val folders: Flow<List<FolderSummary>> = allVideos.map { videos ->
        val preferredOrder = listOf("Movies", "Series", "Travel", "Personal", "Imported")
        videos.groupBy { it.folder }
            .entries
            .sortedBy { (name, _) ->
                val idx = preferredOrder.indexOf(name)
                if (idx >= 0) idx else preferredOrder.size
            }
            .mapIndexed { index, (name, items) ->
                val firstWithThumb = items.firstOrNull { it.thumbnailUrl.isNotBlank() } ?: items.first()
                FolderSummary(
                    name = name,
                    videoCount = items.size,
                    previewThumbnailUrl = firstWithThumb.thumbnailUrl,
                    accentIndex = index % 6,
                    totalDurationMs = items.sumOf { it.durationMs },
                )
            }
    }

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (dao.countVideos() == 0) {
                dao.insertVideos(SeedLibrary.initialVideos())
                dao.insertPlaylists(SeedLibrary.initialPlaylists())
                dao.addVideosToPlaylist(SeedLibrary.initialCrossRefs())
            } else {
                // Upgrade any stale legacy sample URLs that now return HTTP 403
                val seedById = SeedLibrary.initialVideos().associateBy { it.id }
                seedById.forEach { (id, fresh) ->
                    val existing = dao.getVideoById(id)
                    if (existing != null &&
                        (existing.uri.contains("gtv-videos-bucket") || existing.thumbnailUrl.contains("gtv-videos-bucket"))
                    ) {
                        dao.updateVideo(
                            existing.copy(
                                uri = fresh.uri,
                                thumbnailUrl = fresh.thumbnailUrl,
                                durationMs = fresh.durationMs,
                                lastPositionMs = existing.lastPositionMs.coerceAtMost(fresh.durationMs / 2),
                                resolutionLabel = fresh.resolutionLabel,
                            ),
                        )
                    }
                }
            }
        }
    }

    suspend fun toggleFavorite(video: VideoEntity) {
        dao.setFavorite(video.id, !video.isFavorite)
    }

    suspend fun setSubtitleUri(videoId: String, subtitleUri: String) {
        dao.setSubtitleUri(videoId, subtitleUri)
    }

    suspend fun updatePlaybackProgress(videoId: String, positionMs: Long, durationMs: Long) {
        dao.updatePlaybackProgress(
            videoId = videoId,
            positionMs = positionMs.coerceAtLeast(0L),
            durationMs = durationMs.coerceAtLeast(0L),
            playedAt = System.currentTimeMillis(),
        )
    }

    suspend fun clearFromRecent(videoId: String) {
        dao.clearFromRecent(videoId)
    }

    suspend fun deleteVideo(videoId: String) {
        dao.deleteVideoById(videoId)
    }

    suspend fun createPlaylist(name: String, colorKey: String, motif: String, description: String = ""): String {
        val id = "pl_${UUID.randomUUID().toString().take(8)}"
        dao.insertPlaylist(
            PlaylistEntity(
                id = id,
                name = name.trim(),
                description = description.trim(),
                colorKey = colorKey,
                motif = motif,
                createdAt = System.currentTimeMillis(),
            ),
        )
        return id
    }

    suspend fun deletePlaylist(playlistId: String) {
        dao.deletePlaylistById(playlistId)
    }

    suspend fun addVideoToPlaylist(playlistId: String, videoId: String) {
        dao.addVideoToPlaylist(PlaylistVideoCrossRef(playlistId = playlistId, videoId = videoId))
    }

    suspend fun removeVideoFromPlaylist(playlistId: String, videoId: String) {
        dao.removeVideoFromPlaylist(playlistId = playlistId, videoId = videoId)
    }

    suspend fun importLocalVideos(uris: List<Uri>): List<VideoEntity> = withContext(Dispatchers.IO) {
        val imported = mutableListOf<VideoEntity>()
        for (uri in uris) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val title = queryDisplayName(uri)
                ?.substringBeforeLast('.')
                ?.replace('_', ' ')
                ?.replace('-', ' ')
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: "Imported Video"

            val videoId = "loc_${UUID.randomUUID().toString().take(8)}"
            var durationMs = 0L
            var resolution = "Local"
            var savedThumbPath = ""
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull() ?: 0
                if (height >= 2000) resolution = "4K Local"
                else if (height >= 1000) resolution = "1080p Local"
                else if (height >= 700) resolution = "720p Local"

                // Extract a crisp frame thumbnail at ~15% into the video and cache as a small JPEG
                val sampleTimeUs = if (durationMs > 2_000L) (durationMs * 150L) else 0L
                val rawFrame = retriever.getFrameAtTime(sampleTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.frameAtTime
                if (rawFrame != null) {
                    savedThumbPath = saveThumbnailBitmap(videoId, rawFrame)
                    rawFrame.recycle()
                }
            } catch (_: Exception) {
                // Keep safe defaults if metadata is unavailable
            } finally {
                runCatching { retriever.release() }
            }

            val video = VideoEntity(
                id = videoId,
                title = title,
                subtitle = "On Device • Personal Import",
                folder = "Personal",
                uri = uri.toString(),
                thumbnailUrl = savedThumbPath.ifBlank { uri.toString() },
                durationMs = durationMs,
                accentIndex = imported.size % 6,
                isLocal = true,
                resolutionLabel = resolution,
                addedAt = System.currentTimeMillis(),
            )
            dao.insertVideo(video)
            imported.add(video)
        }
        imported
    }

    private fun saveThumbnailBitmap(videoId: String, source: Bitmap): String {
        return runCatching {
            val dir = File(context.filesDir, "thumbnails").apply { mkdirs() }
            val outFile = File(dir, "$videoId.jpg")
            val maxW = 540
            val scaled = if (source.width > maxW) {
                val targetH = ((source.height.toFloat() / source.width.toFloat()) * maxW).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(source, maxW, targetH, true)
            } else {
                source
            }
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
            }
            if (scaled !== source) scaled.recycle()
            outFile.absolutePath
        }.getOrDefault("")
    }

    suspend fun addStreamUrl(title: String, url: String, folder: String = "Movies"): VideoEntity? {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank() || (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://"))) {
            return null
        }
        val cleanTitle = title.trim().ifBlank {
            cleanUrl.substringAfterLast('/').substringBefore('?').substringBeforeLast('.')
                .replace('_', ' ').replace('-', ' ').ifBlank { "Web Stream" }
        }
        val video = VideoEntity(
            id = "str_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            subtitle = if (cleanUrl.contains(".m3u8", ignoreCase = true)) "HLS Adaptive Stream" else "Direct Network Stream",
            folder = folder,
            uri = cleanUrl,
            thumbnailUrl = "",
            durationMs = 0L,
            accentIndex = (cleanTitle.hashCode().let { if (it < 0) -it else it }) % 6,
            isLocal = false,
            resolutionLabel = if (cleanUrl.contains(".m3u8", ignoreCase = true)) "HLS" else "Stream",
            addedAt = System.currentTimeMillis(),
        )
        dao.insertVideo(video)
        return video
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()
    }
}
