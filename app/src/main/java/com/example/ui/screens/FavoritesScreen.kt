package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VideoEntity
import com.example.data.formatVideoCount
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.VideoListCard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PastelRose

@Composable
fun FavoritesScreen(
    favorites: List<VideoEntity>,
    bottomPadding: PaddingValues,
    onPlayVideo: (VideoEntity, List<VideoEntity>) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    onQueueUpNext: (VideoEntity) -> Unit,
    onMoreVideo: (VideoEntity) -> Unit,
    onBrowseLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "fav_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.title_favorites),
                            style = MaterialTheme.typography.displayMedium.copy(
                                color = CrispWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 38.sp,
                                letterSpacing = (-1.2).sp,
                            ),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = formatVideoCount(favorites.size),
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate),
                        )
                    }
                    if (favorites.isNotEmpty()) {
                        Surface(
                            color = PastelRose,
                            shape = CircleShape,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onPlayVideo(favorites.first(), favorites) }
                                .testTag("favorites_play_all_button"),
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

            if (favorites.isEmpty()) {
                item(key = "fav_empty") {
                    EmptyLibraryState(
                        icon = Icons.Outlined.FavoriteBorder,
                        title = stringResource(R.string.empty_favorites_title),
                        subtitle = stringResource(R.string.empty_favorites_subtitle),
                        actionLabel = "Explore Library",
                        onAction = onBrowseLibrary,
                    )
                }
            } else {
                items(items = favorites, key = { "fav_${it.id}" }) { video ->
                    VideoListCard(
                        video = video,
                        onClick = { onPlayVideo(video, favorites) },
                        onFavoriteClick = { onToggleFavorite(video) },
                        onQueueUpNext = { onQueueUpNext(video) },
                        onMoreClick = { onMoreVideo(video) },
                    )
                }
            }
        }
    }
}
