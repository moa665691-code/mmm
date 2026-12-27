package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PlaylistWithVideos
import com.example.data.formatVideoCount
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.PlaylistMotifArtwork
import com.example.ui.components.playlistPastelColor
import com.example.ui.theme.CinemaError
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ObsidianOliveBg
import com.example.ui.theme.ObsidianSurfaceElevated

@Composable
fun PlaylistsScreen(
    playlists: List<PlaylistWithVideos>,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onDeletePlaylist: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianOliveBg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("playlists_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = CrispWhite,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.title_playlists),
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = CrispWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            letterSpacing = (-1.1).sp,
                        ),
                    )
                }

                IconButton(
                    onClick = onCreatePlaylistClick,
                    modifier = Modifier.testTag("playlists_create_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.cd_add_playlist),
                        tint = CrispWhite,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 12.dp,
                    bottom = bottomPadding.calculateBottomPadding() + 32.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (playlists.isEmpty()) {
                    item(key = "playlists_empty") {
                        EmptyLibraryState(
                            icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                            title = "Create Your First Collection",
                            subtitle = "Group favorite films, travel clips, or series into curated CineFlow playlists.",
                            actionLabel = stringResource(R.string.action_create_playlist),
                            onAction = onCreatePlaylistClick,
                        )
                    }
                } else {
                    items(
                        items = playlists,
                        key = { it.playlist.id },
                    ) { item ->
                        EditorialPlaylistCard(
                            item = item,
                            onClick = { onOpenPlaylist(item.playlist.id) },
                            onDelete = { onDeletePlaylist(item.playlist.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialPlaylistCard(
    item: PlaylistWithVideos,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val bgColor = playlistPastelColor(item.playlist.colorKey)
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .testTag("playlist_card_${item.playlist.id}"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Custom editorial artwork motif aligned to the right edge
            PlaylistMotifArtwork(
                motif = item.playlist.motif,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(170.dp)
                    .fillMaxHeight(),
            )

            // Crisp dark typography anchored left
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.58f)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = item.playlist.name,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = InkDark,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        lineHeight = 27.sp,
                        letterSpacing = (-0.6).sp,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = formatVideoCount(item.videos.size),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = InkMuted,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
            ) {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.cd_menu),
                        tint = InkDark.copy(alpha = 0.8f),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = ObsidianSurfaceElevated,
                ) {
                    DropdownMenuItem(
                        text = { Text("Open Playlist", color = CrispWhite) },
                        onClick = {
                            menuExpanded = false
                            onClick()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_delete), color = CinemaError) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}
