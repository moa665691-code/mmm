package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VideoEntity
import com.example.data.formatTimeLeft
import com.example.ui.CineFlowUiState
import com.example.ui.components.CinemaThumbnail
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.VideoListCard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GlassPillBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.TabularNumberStyle

@Composable
fun RecentScreen(
    uiState: CineFlowUiState,
    bottomPadding: PaddingValues,
    onPlayVideo: (VideoEntity, List<VideoEntity>) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    onQueueUpNext: (VideoEntity) -> Unit,
    onMoreVideo: (VideoEntity) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recentVideos = uiState.recentlyPlayed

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
                top = 12.dp,
                bottom = bottomPadding.calculateBottomPadding() + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "recent_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = stringResource(R.string.title_recently_played),
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = CrispWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            lineHeight = 38.sp,
                            letterSpacing = (-1.1).sp,
                        ),
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onSeeAllClick)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("recent_see_all_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.action_see_all),
                            style = MaterialTheme.typography.labelLarge.copy(color = CrispWhite),
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = CrispWhite,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            if (recentVideos.isEmpty()) {
                item(key = "recent_empty") {
                    EmptyLibraryState(
                        icon = Icons.Outlined.Schedule,
                        title = stringResource(R.string.empty_recent_title),
                        subtitle = stringResource(R.string.empty_recent_subtitle),
                        actionLabel = stringResource(R.string.action_play_now),
                        onAction = {
                            uiState.allVideos.firstOrNull()?.let { first ->
                                onPlayVideo(first, uiState.allVideos)
                            }
                        },
                    )
                }
            } else {
                // Hero Resume Card
                val hero = recentVideos.first()
                item(key = "recent_hero_${hero.id}") {
                    FeaturedResumeCard(
                        video = hero,
                        onPlayClick = { onPlayVideo(hero, recentVideos) },
                        onMoreClick = { onMoreVideo(hero) },
                    )
                }

                // Continue Watching Shelf
                val continueItems = recentVideos.drop(1)
                if (continueItems.isNotEmpty()) {
                    item(key = "continue_header") {
                        Text(
                            text = stringResource(R.string.title_continue_watching),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = CrispWhite,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                    item(key = "continue_row") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(items = continueItems, key = { "cw_${it.id}" }) { video ->
                                ContinueWatchingCard(
                                    video = video,
                                    onClick = { onPlayVideo(video, recentVideos) },
                                )
                            }
                        }
                    }
                }

                // Full Watch History
                item(key = "history_header") {
                    Text(
                        text = "Watch History",
                        style = MaterialTheme.typography.titleLarge.copy(color = CrispWhite),
                    )
                }
                items(
                    items = recentVideos,
                    key = { "hist_${it.id}" },
                ) { video ->
                    VideoListCard(
                        video = video,
                        onClick = { onPlayVideo(video, recentVideos) },
                        onFavoriteClick = { onToggleFavorite(video) },
                        onQueueUpNext = { onQueueUpNext(video) },
                        onMoreClick = { onMoreVideo(video) },
                    )
                }
            }
        }
    }
}

private val RecentHeroScrim = Brush.verticalGradient(
    listOf(Color.Transparent, Color(0xCC0E0F12)),
)

private val ContinueCardScrim = Brush.verticalGradient(
    listOf(Color.Transparent, Color(0x99000000)),
)

@Composable
private fun FeaturedResumeCard(
    video: VideoEntity,
    onPlayClick: () -> Unit,
    onMoreClick: () -> Unit,
) {
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(0.5.dp, GlassPillBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onPlayClick)
            .testTag("recent_hero_card"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
            ) {
                CinemaThumbnail(
                    thumbnailUrl = video.thumbnailUrl,
                    contentDescription = video.title,
                    accentIndex = video.accentIndex,
                    decodeWidthPx = 720,
                    decodeHeightPx = 450,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(RecentHeroScrim),
                )
                // Sleek playback progress track at bottom of thumbnail
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color(0x40FFFFFF)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(video.progressFraction.coerceAtLeast(0.08f))
                            .height(4.dp)
                            .background(PastelPeach),
                    )
                }

                // Floating crisp white Play button
                Surface(
                    color = CrispWhite,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 18.dp)
                        .size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.action_play_now),
                            tint = InkDark,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 6.dp, top = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = CrispWhite,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formatTimeLeft(video.remainingMs, video.durationMs),
                        style = TabularNumberStyle.copy(color = MutedSlate, fontSize = 13.sp),
                    )
                }
                IconButton(onClick = onMoreClick) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.cd_menu),
                        tint = MutedSlate,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    video: VideoEntity,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(176.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("continue_card_${video.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .clip(RoundedCornerShape(20.dp)),
        ) {
            CinemaThumbnail(
                thumbnailUrl = video.thumbnailUrl,
                contentDescription = video.title,
                accentIndex = video.accentIndex,
                decodeWidthPx = 420,
                decodeHeightPx = 320,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ContinueCardScrim),
            )
            Surface(
                color = CrispWhite,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = InkDark,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (video.progressFraction > 0.02f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color(0x40FFFFFF)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(video.progressFraction)
                            .height(3.dp)
                            .background(CrispWhite),
                    )
                }
            }
        }
        Column(modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium.copy(color = CrispWhite),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatTimeLeft(video.remainingMs, video.durationMs),
                style = TabularNumberStyle.copy(color = MutedSlate, fontSize = 12.sp),
            )
        }
    }
}
