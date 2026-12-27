package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FolderSummary
import com.example.data.VideoEntity
import com.example.data.formatDuration
import com.example.data.formatVideoCount
import com.example.ui.CineFlowUiState
import com.example.ui.LibraryFilter
import com.example.ui.LibrarySortOrder
import com.example.ui.components.CinemaThumbnail
import com.example.ui.components.VideoListCard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GlassPillBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SoftWhite

@Composable
fun LibraryScreen(
    uiState: CineFlowUiState,
    bottomPadding: PaddingValues,
    onSelectFilter: (LibraryFilter) -> Unit,
    onSelectSortOrder: (LibrarySortOrder) -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenPlaylists: () -> Unit,
    onPlayVideo: (VideoEntity, List<VideoEntity>) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    onQueueUpNext: (VideoEntity) -> Unit,
    onMoreVideo: (VideoEntity) -> Unit,
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val sortedVideos = remember(uiState.allVideos, uiState.librarySortOrder) {
        uiState.sortedLibraryVideos
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.title_library),
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = CrispWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 38.sp,
                        letterSpacing = (-1.2).sp,
                    ),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("library_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = CrispWhite,
                        )
                    }
                    IconButton(
                        onClick = onImportClick,
                        modifier = Modifier.testTag("library_import_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.action_import_video),
                            tint = CrispWhite,
                        )
                    }
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier.testTag("library_menu_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.cd_menu),
                            tint = CrispWhite,
                        )
                    }
                }
            }

            // Pill Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterPill(
                    label = stringResource(R.string.filter_all),
                    selected = uiState.libraryFilter == LibraryFilter.ALL,
                    testTag = "filter_all_pill",
                    onClick = { onSelectFilter(LibraryFilter.ALL) },
                )
                FilterPill(
                    label = stringResource(R.string.filter_videos),
                    selected = uiState.libraryFilter == LibraryFilter.VIDEOS,
                    testTag = "filter_videos_pill",
                    onClick = { onSelectFilter(LibraryFilter.VIDEOS) },
                )
                FilterPill(
                    label = stringResource(R.string.filter_folders),
                    selected = uiState.libraryFilter == LibraryFilter.FOLDERS,
                    testTag = "filter_folders_pill",
                    onClick = { onSelectFilter(LibraryFilter.FOLDERS) },
                )
                Surface(
                    color = ObsidianSurfaceElevated,
                    shape = CircleShape,
                    border = BorderStroke(0.5.dp, GlassPillBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenPlaylists)
                        .testTag("library_playlists_shortcut"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                            contentDescription = null,
                            tint = SoftWhite,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.title_playlists),
                            style = MaterialTheme.typography.labelLarge.copy(color = SoftWhite),
                        )
                    }
                }
                Box {
                    Surface(
                        color = ObsidianSurfaceElevated,
                        shape = CircleShape,
                        border = BorderStroke(0.5.dp, GlassPillBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(38.dp)
                            .clip(CircleShape)
                            .clickable { sortMenuExpanded = true }
                            .testTag("library_sort_pill"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "Sort videos",
                                tint = SoftWhite,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = uiState.librarySortOrder.label,
                                style = MaterialTheme.typography.labelLarge.copy(color = SoftWhite),
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false },
                        containerColor = ObsidianSurfaceElevated,
                    ) {
                        LibrarySortOrder.entries.forEach { order ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Sort by ${order.label}",
                                        color = CrispWhite,
                                    )
                                },
                                trailingIcon = {
                                    if (order == uiState.librarySortOrder) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = com.example.ui.theme.PastelPeach,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                },
                                onClick = {
                                    sortMenuExpanded = false
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectSortOrder(order)
                                },
                            )
                        }
                    }
                }
            }

            val filter = uiState.libraryFilter
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 6.dp,
                    bottom = bottomPadding.calculateBottomPadding() + 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (filter) {
                        LibraryFilter.ALL -> {
                            items(
                                items = uiState.folders,
                                key = { "folder_${it.name}" },
                            ) { folder ->
                                FolderBannerCard(
                                    folder = folder,
                                    onClick = { onOpenFolder(folder.name) },
                                )
                            }
                            if (sortedVideos.isNotEmpty()) {
                                item(key = "section_videos_header") {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "All Videos",
                                        style = MaterialTheme.typography.titleLarge.copy(color = CrispWhite),
                                    )
                                }
                                items(
                                    items = sortedVideos,
                                    key = { "vid_${it.id}" },
                                ) { video ->
                                    VideoListCard(
                                        video = video,
                                        onClick = { onPlayVideo(video, sortedVideos) },
                                        onFavoriteClick = { onToggleFavorite(video) },
                                        onQueueUpNext = { onQueueUpNext(video) },
                                        onMoreClick = { onMoreVideo(video) },
                                    )
                                }
                            }
                        }

                        LibraryFilter.VIDEOS -> {
                            items(
                                items = sortedVideos,
                                key = { "only_vid_${it.id}" },
                            ) { video ->
                                VideoListCard(
                                    video = video,
                                    onClick = { onPlayVideo(video, sortedVideos) },
                                    onFavoriteClick = { onToggleFavorite(video) },
                                    onQueueUpNext = { onQueueUpNext(video) },
                                    onMoreClick = { onMoreVideo(video) },
                                )
                            }
                        }

                        LibraryFilter.FOLDERS -> {
                            items(
                                items = uiState.folders,
                                key = { "only_folder_${it.name}" },
                            ) { folder ->
                                FolderBannerCard(
                                    folder = folder,
                                    showDuration = true,
                                    onClick = { onOpenFolder(folder.name) },
                                )
                            }
                        }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val bgColor = if (selected) CrispWhite else ObsidianSurfaceElevated
    val contentColor = if (selected) InkDark else SoftWhite
    Surface(
        color = bgColor,
        shape = CircleShape,
        border = if (selected) null else BorderStroke(0.5.dp, GlassPillBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = contentColor,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
            )
        }
    }
}

private val FolderBannerScrim = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0x18000000),
        0.45f to Color(0x45000000),
        1.0f to Color(0xD40A0B0E),
    ),
)

@Composable
fun FolderBannerCard(
    folder: FolderSummary,
    onClick: () -> Unit,
    showDuration: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(0.5.dp, GlassPillBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(if (showDuration) 128.dp else 112.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("folder_banner_${folder.name.lowercase()}"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CinemaThumbnail(
                thumbnailUrl = folder.previewThumbnailUrl,
                contentDescription = folder.name,
                accentIndex = folder.accentIndex,
                decodeWidthPx = 720,
                decodeHeightPx = 300,
                modifier = Modifier.fillMaxSize(),
            )
            // Moody atmospheric bottom-left scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FolderBannerScrim),
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = CrispWhite,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    val subtitle = if (showDuration && folder.totalDurationMs > 0L) {
                        "${formatVideoCount(folder.videoCount)} • ${formatDuration(folder.totalDurationMs)} total"
                    } else {
                        formatVideoCount(folder.videoCount)
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SoftWhite.copy(alpha = 0.85f),
                        ),
                    )
                }
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = null,
                    tint = CrispWhite.copy(alpha = 0.9f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
