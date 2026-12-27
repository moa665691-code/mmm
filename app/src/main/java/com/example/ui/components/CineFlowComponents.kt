package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VideoEntity
import com.example.data.formatDuration
import com.example.ui.MainTab
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GlassPillBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NavBarSurface
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelRose
import com.example.ui.theme.TabularNumberStyle

private val ThumbnailBottomScrim = Brush.verticalGradient(
    listOf(Color.Transparent, Color(0x88000000)),
)

/**
 * Lightweight no-recomposition pass-through kept for call-site compatibility.
 * Native RenderThread ripple() provides instant (<16ms) tactile click response without frame drops.
 */
fun Modifier.bouncyPress(interactionSource: MutableInteractionSource): Modifier = this

@Composable
fun CineFlowBrandMark(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = CrispWhite,
            shape = RoundedCornerShape(9.dp),
            modifier = Modifier.size(width = 28.dp, height = 22.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = InkDark,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.width(9.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = CrispWhite,
            ),
        )
    }
}

@Composable
fun CineFlowBottomBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        color = NavBarSurface,
        border = BorderStroke(0.5.dp, Color(0x1CFFFFFF)),
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavIconItem(
                selected = currentTab == MainTab.HOME,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                label = stringResource(R.string.nav_home),
                testTag = "nav_home_button",
                onClick = {
                    if (currentTab != MainTab.HOME) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(MainTab.HOME)
                    }
                },
            )
            BottomNavIconItem(
                selected = currentTab == MainTab.LIBRARY,
                selectedIcon = Icons.Filled.SmartDisplay,
                unselectedIcon = Icons.Outlined.SmartDisplay,
                label = stringResource(R.string.nav_library),
                testTag = "nav_library_button",
                onClick = {
                    if (currentTab != MainTab.LIBRARY) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(MainTab.LIBRARY)
                    }
                },
            )
            BottomNavIconItem(
                selected = currentTab == MainTab.RECENT,
                selectedIcon = Icons.Filled.Schedule,
                unselectedIcon = Icons.Outlined.Schedule,
                label = stringResource(R.string.nav_recent),
                testTag = "nav_recent_button",
                onClick = {
                    if (currentTab != MainTab.RECENT) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(MainTab.RECENT)
                    }
                },
            )
            BottomNavIconItem(
                selected = currentTab == MainTab.FAVORITES,
                selectedIcon = Icons.Filled.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder,
                label = stringResource(R.string.nav_favorites),
                testTag = "nav_favorites_button",
                onClick = {
                    if (currentTab != MainTab.FAVORITES) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(MainTab.FAVORITES)
                    }
                },
            )
        }
    }
}

@Composable
private fun BottomNavIconItem(
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val tint by animateColorAsState(
        targetValue = if (selected) CrispWhite else MutedSlate.copy(alpha = 0.78f),
        animationSpec = tween(100),
        label = "nav_tint",
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(25.dp),
            )
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (selected) CrispWhite else Color.Transparent),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoListCard(
    video: VideoEntity,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onMoreClick: () -> Unit,
    onQueueUpNext: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onFavoriteClick()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    if (onQueueUpNext != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onQueueUpNext()
                    }
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = onQueueUpNext != null,
        backgroundContent = {
            val target = dismissState.targetValue
            if (target == SwipeToDismissBoxValue.Settled) return@SwipeToDismissBox
            val isStart = target == SwipeToDismissBoxValue.StartToEnd
            val accent = if (isStart) PastelRose else PastelPeach
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(accent.copy(alpha = 0.22f))
                    .padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isStart) Arrangement.Start else Arrangement.End,
            ) {
                if (isStart) {
                    Icon(
                        imageVector = if (video.isFavorite) Icons.Outlined.FavoriteBorder else Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (video.isFavorite) "Unfavorite" else "Favorite",
                        style = MaterialTheme.typography.labelLarge.copy(color = accent),
                    )
                } else {
                    Text(
                        text = "Queue Next",
                        style = MaterialTheme.typography.labelLarge.copy(color = accent),
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        },
        modifier = modifier,
    ) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(0.5.dp, GlassPillBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onClick)
                .testTag("video_card_${video.id}"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 122.dp, height = 74.dp)
                        .clip(RoundedCornerShape(14.dp)),
                ) {
                    CinemaThumbnail(
                        thumbnailUrl = video.thumbnailUrl,
                        contentDescription = video.title,
                        accentIndex = video.accentIndex,
                        decodeWidthPx = 320,
                        decodeHeightPx = 196,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(ThumbnailBottomScrim),
                    )
                    if (video.durationMs > 0L) {
                        Surface(
                            color = Color(0xB30D0E11),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp),
                        ) {
                            Text(
                                text = formatDuration(video.durationMs),
                                style = TabularNumberStyle.copy(color = CrispWhite, fontSize = 10.sp),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (video.progressFraction > 0.02f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(Color(0x45FFFFFF)),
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

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium.copy(color = CrispWhite),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = video.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = ObsidianSurfaceElevated,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = video.resolutionLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CrispWhite.copy(alpha = 0.85f),
                                    fontSize = 10.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = video.folder,
                            style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate),
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFavoriteClick()
                        },
                        modifier = Modifier.testTag("fav_toggle_${video.id}"),
                    ) {
                        Icon(
                            imageVector = if (video.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_favorite),
                            tint = if (video.isFavorite) PastelRose else MutedSlate,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onMoreClick,
                        modifier = Modifier.testTag("more_video_${video.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.cd_menu),
                            tint = MutedSlate,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyLibraryState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            color = ObsidianSurfaceElevated,
            shape = CircleShape,
            border = BorderStroke(0.5.dp, GlassPillBorder),
            modifier = Modifier.size(72.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CrispWhite.copy(alpha = 0.85f),
                    modifier = Modifier.size(32.dp),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(color = CrispWhite),
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate),
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = CrispWhite,
                shape = CircleShape,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onAction),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(color = InkDark),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                )
            }
        }
    }
}
