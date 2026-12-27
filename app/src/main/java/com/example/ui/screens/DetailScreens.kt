package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlaylistWithVideos
import com.example.data.VideoEntity
import com.example.data.formatVideoCount
import com.example.ui.components.CinemaThumbnail
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.PlaylistMotifArtwork
import com.example.ui.components.VideoListCard
import com.example.ui.components.playlistPastelColor
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GlassPillBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated

@Composable
fun PlaylistDetailScreen(
    playlistWithVideos: PlaylistWithVideos,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onPlayVideo: (VideoEntity, List<VideoEntity>) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    onQueueUpNext: (VideoEntity) -> Unit,
    onMoreVideo: (VideoEntity) -> Unit,
    onAddVideosClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val accentColor = playlistPastelColor(playlistWithVideos.playlist.colorKey)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = bottomPadding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "pl_detail_top") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("playlist_detail_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = CrispWhite,
                        )
                    }
                    Surface(
                        color = ObsidianSurfaceElevated,
                        shape = CircleShape,
                        border = BorderStroke(0.5.dp, GlassPillBorder),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onAddVideosClick)
                            .testTag("playlist_detail_add_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = CrispWhite,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Add Videos",
                                style = MaterialTheme.typography.labelLarge.copy(color = CrispWhite),
                            )
                        }
                    }
                }
            }

            item(key = "pl_detail_hero") {
                Surface(
                    color = accentColor,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        PlaylistMotifArtwork(
                            motif = playlistWithVideos.playlist.motif,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .width(180.dp)
                                .height(176.dp),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxWidth(0.65f)
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = playlistWithVideos.playlist.name,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    color = InkDark,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                            )
                            if (playlistWithVideos.playlist.description.isNotBlank()) {
                                Text(
                                    text = playlistWithVideos.playlist.description,
                                    style = MaterialTheme.typography.bodySmall.copy(color = InkMuted),
                                    maxLines = 2,
                                )
                            }
                            Text(
                                text = formatVideoCount(playlistWithVideos.videos.size),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = InkDark.copy(alpha = 0.72f),
                                ),
                            )
                            if (playlistWithVideos.videos.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    color = InkDark,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            onPlayVideo(
                                                playlistWithVideos.videos.first(),
                                                playlistWithVideos.videos,
                                            )
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = CrispWhite,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Play All",
                                            style = MaterialTheme.typography.labelLarge.copy(color = CrispWhite),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (playlistWithVideos.videos.isEmpty()) {
                item(key = "pl_detail_empty") {
                    EmptyLibraryState(
                        icon = Icons.Outlined.VideoLibrary,
                        title = stringResource(R.string.empty_playlist_title),
                        subtitle = stringResource(R.string.empty_playlist_subtitle),
                        actionLabel = "Add Videos",
                        onAction = onAddVideosClick,
                    )
                }
            } else {
                items(
                    items = playlistWithVideos.videos,
                    key = { "plv_${it.id}" },
                ) { video ->
                    VideoListCard(
                        video = video,
                        onClick = { onPlayVideo(video, playlistWithVideos.videos) },
                        onFavoriteClick = { onToggleFavorite(video) },
                        onQueueUpNext = { onQueueUpNext(video) },
                        onMoreClick = { onMoreVideo(video) },
                    )
                }
            }
        }
    }
}

@Composable
fun FolderDetailScreen(
    folderName: String,
    videos: List<VideoEntity>,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onPlayVideo: (VideoEntity, List<VideoEntity>) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    onQueueUpNext: (VideoEntity) -> Unit,
    onMoreVideo: (VideoEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val coverVideo = videos.firstOrNull { it.thumbnailUrl.isNotBlank() } ?: videos.firstOrNull()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = bottomPadding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "folder_detail_top") {
                IconButton(onClick = onBack, modifier = Modifier.testTag("folder_detail_back")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = CrispWhite,
                    )
                }
            }

            item(key = "folder_detail_banner") {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(0.5.dp, GlassPillBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CinemaThumbnail(
                            thumbnailUrl = coverVideo?.thumbnailUrl.orEmpty(),
                            contentDescription = folderName,
                            accentIndex = coverVideo?.accentIndex ?: 0,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x22000000), Color(0xDC0E0F12)),
                                    ),
                                ),
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Column {
                                Text(
                                    text = folderName,
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        color = CrispWhite,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                )
                                Text(
                                    text = formatVideoCount(videos.size),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = CrispWhite.copy(alpha = 0.8f),
                                    ),
                                )
                            }
                            if (videos.isNotEmpty()) {
                                Surface(
                                    color = CrispWhite,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onPlayVideo(videos.first(), videos) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = InkDark,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Play All",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = InkDark,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (videos.isEmpty()) {
                item(key = "folder_empty") {
                    EmptyLibraryState(
                        icon = Icons.Outlined.Folder,
                        title = "Folder is Empty",
                        subtitle = "Videos assigned to $folderName will appear here.",
                    )
                }
            } else {
                items(items = videos, key = { "fv_${it.id}" }) { video ->
                    VideoListCard(
                        video = video,
                        onClick = { onPlayVideo(video, videos) },
                        onFavoriteClick = { onToggleFavorite(video) },
                        onQueueUpNext = { onQueueUpNext(video) },
                        onMoreClick = { onMoreVideo(video) },
                    )
                }
            }
        }
    }
}
