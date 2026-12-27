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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VideoEntity
import com.example.data.formatDuration
import com.example.data.formatTimeLeft
import com.example.ui.CineFlowUiState
import com.example.ui.components.CinemaThumbnail
import com.example.ui.components.ambientAccentColor
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.GlassPillBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelRose
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.TabularNumberStyle
import java.util.Locale

private val WarmIvory = Color(0xFFF5F1E8)

private val FeatureCardScrim = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0x30090A0D),
        0.38f to Color(0x1A090A0D),
        0.72f to Color(0xC2090A0D),
        1.0f to Color(0xF0090A0D),
    ),
)

private val ContinueStripScrim = Brush.verticalGradient(
    listOf(Color.Transparent, Color(0xAA0C0D10)),
)

@Composable
fun HomeScreen(
    uiState: CineFlowUiState,
    bottomPadding: PaddingValues,
    onPlayVideo: (VideoEntity, List<VideoEntity>) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    onQueueUpNext: (VideoEntity) -> Unit,
    onOpenAllVideos: () -> Unit,
    onOpenFolders: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenFavorites: () -> Unit,
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val featuredItems = remember(uiState.recentlyPlayed, uiState.allVideos) {
        val combined = (uiState.recentlyPlayed + uiState.allVideos).distinctBy { it.id }
        combined.take(4)
    }
    val continueItems = remember(uiState.recentlyPlayed) {
        uiState.recentlyPlayed.take(6)
    }
    val newArrivals = remember(uiState.allVideos) {
        uiState.allVideos.sortedByDescending { it.addedAt }.take(5)
    }

    val pagerState = rememberPagerState(pageCount = { featuredItems.size.coerceAtLeast(1) })

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Isolated so pager swipes never recompose the root Box or LazyColumn
        AmbientHeaderGlow(
            pagerState = pagerState,
            featuredItems = featuredItems,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = bottomPadding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // 1. Minimal Editorial Masthead
            item(key = "home_masthead") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "PERSONAL CINEMA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PastelPeach,
                                letterSpacing = 2.0.sp,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = EditorialSerifFamily,
                                color = WarmIvory,
                                fontSize = 30.sp,
                                letterSpacing = (-0.6).sp,
                            ),
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = ObsidianSurfaceElevated,
                            shape = CircleShape,
                            border = BorderStroke(0.5.dp, GlassPillBorder),
                            modifier = Modifier.size(44.dp),
                        ) {
                            IconButton(
                                onClick = onSearchClick,
                                modifier = Modifier.testTag("home_search_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = stringResource(R.string.cd_search),
                                    tint = WarmIvory,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Surface(
                            color = ObsidianSurfaceElevated,
                            shape = CircleShape,
                            border = BorderStroke(0.5.dp, GlassPillBorder),
                            modifier = Modifier.size(44.dp),
                        ) {
                            IconButton(
                                onClick = onMenuClick,
                                modifier = Modifier.testTag("home_menu_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = stringResource(R.string.cd_menu),
                                    tint = WarmIvory,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Swipeable Floating Feature Poster Carousel (Editorial Card Design)
            if (featuredItems.isNotEmpty()) {
                item(key = "home_feature_pager") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            pageSpacing = 14.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) { page ->
                            val video = featuredItems[page]
                            EditorialFeaturePoster(
                                video = video,
                                isFirstResume = video.progressFraction > 0.02f,
                                onPlayClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPlayVideo(video, uiState.allVideos)
                                },
                                onFavoriteClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleFavorite(video)
                                },
                                onQueueClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onQueueUpNext(video)
                                },
                            )
                        }

                        // Minimalist Pager Dots isolated to avoid recomposing the pager
                        FeaturePagerDots(
                            pagerState = pagerState,
                            pageCount = featuredItems.size,
                        )
                    }
                }
            }

            // 3. Sleek Horizontal Quick-Access Strip (Replaces old 2x2 pastel bento grid)
            item(key = "home_quick_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickStripChip(
                        icon = Icons.Outlined.Movie,
                        label = "All",
                        count = uiState.allVideos.size,
                        testTag = "home_card_all_videos",
                        onClick = onOpenAllVideos,
                    )
                    QuickStripChip(
                        icon = Icons.Outlined.Folder,
                        label = "Folders",
                        count = uiState.folders.size,
                        testTag = "home_card_folders",
                        onClick = onOpenFolders,
                    )
                    QuickStripChip(
                        icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                        label = "Playlists",
                        count = uiState.playlists.size,
                        testTag = "home_card_playlists",
                        onClick = onOpenPlaylists,
                    )
                    QuickStripChip(
                        icon = Icons.Outlined.FavoriteBorder,
                        label = "Favorites",
                        count = uiState.favoriteVideos.size,
                        testTag = "home_card_favorites",
                        onClick = onOpenFavorites,
                    )
                    Surface(
                        color = ObsidianSurfaceElevated,
                        shape = CircleShape,
                        border = BorderStroke(0.75.dp, PastelPeach.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onImportClick)
                            .testTag("home_import_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = PastelPeach,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Import",
                                style = MaterialTheme.typography.labelLarge.copy(color = PastelPeach),
                            )
                        }
                    }
                }
            }

            // 4. Continue Watching Widescreen Reel
            if (continueItems.isNotEmpty()) {
                item(key = "home_continue_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionEditorialHeader(
                            title = "Continue Watching",
                            actionLabel = "LIBRARY",
                            onAction = onOpenAllVideos,
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(items = continueItems, key = { "hcw_${it.id}" }) { video ->
                                WidescreenReelCard(
                                    video = video,
                                    onClick = { onPlayVideo(video, continueItems) },
                                )
                            }
                        }
                    }
                }
            }

            // 5. Dual Editorial Collection Tiles (Folders & Playlists)
            item(key = "home_curated_tiles") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionEditorialHeader(title = "Collections")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CollectionIndexTile(
                            eyebrow = "ORGANIZED BY",
                            title = "Folders",
                            countText = "${uiState.folders.size} spaces",
                            accentColor = PastelLavender,
                            icon = Icons.Outlined.Folder,
                            onClick = onOpenFolders,
                            modifier = Modifier.weight(1f),
                        )
                        CollectionIndexTile(
                            eyebrow = "CURATED",
                            title = "Playlists",
                            countText = "${uiState.playlists.size} reels",
                            accentColor = PastelRose,
                            icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                            onClick = onOpenPlaylists,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 6. Numbered Editorial Index ("In Your Library")
            if (newArrivals.isNotEmpty()) {
                item(key = "home_index_header") {
                    SectionEditorialHeader(
                        title = "In Your Library",
                        actionLabel = "SEE ALL",
                        onAction = onOpenAllVideos,
                    )
                }
                itemsIndexed(
                    items = newArrivals,
                    key = { _, v -> "hidx_${v.id}" },
                ) { index, video ->
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        EditorialIndexRow(
                            rank = index + 1,
                            video = video,
                            onClick = { onPlayVideo(video, newArrivals) },
                        )
                        if (index < newArrivals.lastIndex) {
                            HorizontalDivider(
                                color = ObsidianOutline.copy(alpha = 0.6f),
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AmbientHeaderGlow(
    pagerState: PagerState,
    featuredItems: List<VideoEntity>,
) {
    val activeAccentIndex by remember(pagerState, featuredItems) {
        derivedStateOf {
            featuredItems.getOrNull(pagerState.currentPage)?.accentIndex ?: 0
        }
    }
    val glowBrush = remember(activeAccentIndex) {
        Brush.verticalGradient(
            listOf(ambientAccentColor(activeAccentIndex).copy(alpha = 0.28f), Color.Transparent),
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .background(glowBrush),
    )
}

@Composable
private fun FeaturePagerDots(
    pagerState: PagerState,
    pageCount: Int,
) {
    val currentPage by remember(pagerState) {
        derivedStateOf { pagerState.currentPage }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { idx ->
            val active = idx == currentPage
            Box(
                modifier = Modifier
                    .height(4.dp)
                    .width(if (active) 20.dp else 6.dp)
                    .clip(CircleShape)
                    .background(if (active) WarmIvory else MutedSlate.copy(alpha = 0.35f)),
            )
        }
    }
}

@Composable
private fun EditorialFeaturePoster(
    video: VideoEntity,
    isFirstResume: Boolean,
    onPlayClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onQueueClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(0.75.dp, GlassPillBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(390.dp)
            .clip(RoundedCornerShape(30.dp))
            .clickable(onClick = onPlayClick)
            .testTag("home_play_now_button"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CinemaThumbnail(
                thumbnailUrl = video.thumbnailUrl,
                contentDescription = video.title,
                accentIndex = video.accentIndex,
                decodeWidthPx = 900,
                decodeHeightPx = 1000,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FeatureCardScrim),
            )

            // Subtle Top Badge
            Surface(
                color = Color(0x99121318),
                shape = CircleShape,
                border = BorderStroke(0.5.dp, GlassPillBorder),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(18.dp),
            ) {
                Text(
                    text = if (isFirstResume) "RESUME FEATURE" else "NOW FEATURED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = WarmIvory,
                        letterSpacing = 1.4.sp,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            // Bottom Editorial Typography & Action Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(22.dp),
            ) {
                Text(
                    text = "${video.folder.uppercase(Locale.US)}  •  ${video.resolutionLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PastelPeach,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = EditorialSerifFamily,
                        color = WarmIvory,
                        fontSize = 38.sp,
                        lineHeight = 40.sp,
                        letterSpacing = (-1.0).sp,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = video.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = SoftWhite.copy(alpha = 0.85f),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = WarmIvory,
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onPlayClick),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = InkDark,
                                modifier = Modifier.size(21.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isFirstResume) "Resume" else "Watch Now",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = InkDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                ),
                            )
                        }
                    }

                    Surface(
                        color = Color(0x52FFFFFF),
                        shape = CircleShape,
                        border = BorderStroke(0.5.dp, GlassPillBorder),
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(onClick = onFavoriteClick) {
                            Icon(
                                imageVector = if (video.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (video.isFavorite) PastelRose else WarmIvory,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }

                    Surface(
                        color = Color(0x52FFFFFF),
                        shape = CircleShape,
                        border = BorderStroke(0.5.dp, GlassPillBorder),
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(onClick = onQueueClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = "Queue up next",
                                tint = WarmIvory,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStripChip(
    icon: ImageVector,
    label: String,
    count: Int,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        color = ObsidianSurface,
        shape = CircleShape,
        border = BorderStroke(0.5.dp, ObsidianOutline),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = null, tint = SoftWhite, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelLarge.copy(color = WarmIvory))
            Text(
                text = "$count",
                style = TabularNumberStyle.copy(color = MutedSlate, fontSize = 12.sp),
            )
        }
    }
}

@Composable
private fun SectionEditorialHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = EditorialSerifFamily,
                color = WarmIvory,
                fontSize = 23.sp,
            ),
        )
        if (actionLabel != null && onAction != null) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MutedSlate,
                        letterSpacing = 1.0.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MutedSlate,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun WidescreenReelCard(
    video: VideoEntity,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(220.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(18.dp)),
        ) {
            CinemaThumbnail(
                thumbnailUrl = video.thumbnailUrl,
                contentDescription = video.title,
                accentIndex = video.accentIndex,
                decodeWidthPx = 480,
                decodeHeightPx = 280,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ContinueStripScrim),
            )
            Surface(
                color = Color(0xCC111216),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(18.dp))
                }
            }
            if (video.progressFraction > 0.02f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color(0x38FFFFFF)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(video.progressFraction)
                            .height(3.dp)
                            .background(WarmIvory),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium.copy(color = WarmIvory),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatTimeLeft(video.remainingMs, video.durationMs),
                style = TabularNumberStyle.copy(color = MutedSlate, fontSize = 11.sp),
            )
        }
    }
}

@Composable
private fun CollectionIndexTile(
    eyebrow: String,
    title: String,
    countText: String,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tileGradient = remember(accentColor) {
        Brush.linearGradient(
            listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
        )
    }
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(0.5.dp, ObsidianOutline),
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(tileGradient)
                .padding(16.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp),
            )
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = eyebrow,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = accentColor.copy(alpha = 0.9f),
                        letterSpacing = 1.0.sp,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = EditorialSerifFamily,
                        color = WarmIvory,
                        fontSize = 22.sp,
                    ),
                )
                Text(
                    text = countText,
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                )
            }
        }
    }
}

@Composable
private fun EditorialIndexRow(
    rank: Int,
    video: VideoEntity,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = String.format(Locale.US, "%02d", rank),
            style = TabularNumberStyle.copy(
                fontFamily = EditorialSerifFamily,
                color = MutedSlate.copy(alpha = 0.65f),
                fontSize = 20.sp,
            ),
            modifier = Modifier.width(34.dp),
        )
        Box(
            modifier = Modifier
                .size(width = 76.dp, height = 48.dp)
                .clip(RoundedCornerShape(10.dp)),
        ) {
            CinemaThumbnail(
                thumbnailUrl = video.thumbnailUrl,
                contentDescription = video.title,
                accentIndex = video.accentIndex,
                decodeWidthPx = 260,
                decodeHeightPx = 160,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium.copy(color = WarmIvory),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${video.folder}  •  ${formatDuration(video.durationMs)}",
                style = TabularNumberStyle.copy(color = MutedSlate, fontSize = 12.sp),
            )
        }
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = WarmIvory.copy(alpha = 0.78f),
            modifier = Modifier.size(20.dp),
        )
    }
}
