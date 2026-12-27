package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HistoryToggleOff
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerSettings
import com.example.data.PlaylistWithVideos
import com.example.data.VideoEntity
import com.example.data.formatVideoCount
import com.example.ui.theme.CinemaError
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GlassPillBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelRose
import com.example.ui.theme.SoftWhite

@Composable
fun GlobalSearchOverlay(
    query: String,
    videos: List<VideoEntity>,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    onPlayVideo: (VideoEntity, List<VideoEntity>) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    onMoreVideo: (VideoEntity) -> Unit,
) {
    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.98f))
            .statusBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_hint),
                            color = MutedSlate,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MutedSlate,
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = MutedSlate,
                                )
                            }
                        }
                    },
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ObsidianSurfaceElevated,
                        unfocusedContainerColor = ObsidianSurface,
                        focusedBorderColor = CrispWhite.copy(alpha = 0.5f),
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = CrispWhite,
                        unfocusedTextColor = CrispWhite,
                        cursorColor = CrispWhite,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("global_search_input"),
                )
                TextButton(onClick = onClose, modifier = Modifier.testTag("global_search_cancel")) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = CrispWhite,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            if (videos.isEmpty()) {
                EmptyLibraryState(
                    icon = Icons.Filled.Search,
                    title = stringResource(R.string.empty_search_title),
                    subtitle = stringResource(R.string.empty_search_subtitle),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = videos, key = { "srch_${it.id}" }) { video ->
                        VideoListCard(
                            video = video,
                            onClick = { onPlayVideo(video, videos) },
                            onFavoriteClick = { onToggleFavorite(video) },
                            onMoreClick = { onMoreVideo(video) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoOptionsSheet(
    video: VideoEntity,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRemoveFromRecent: () -> Unit,
    onDelete: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        contentColor = CrispWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 78.dp, height = 48.dp)
                        .clip(RoundedCornerShape(10.dp)),
                ) {
                    CinemaThumbnail(
                        thumbnailUrl = video.thumbnailUrl,
                        contentDescription = video.title,
                        accentIndex = video.accentIndex,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium.copy(color = CrispWhite),
                    )
                    Text(
                        text = "${video.folder} • ${video.resolutionLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = ObsidianOutline, thickness = 0.5.dp)
            Spacer(Modifier.height(6.dp))

            SheetActionRow(Icons.Filled.PlayArrow, "Play Now", CrispWhite) {
                onDismiss()
                onPlay()
            }
            SheetActionRow(
                icon = if (video.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                label = if (video.isFavorite) "Remove from Favorites" else "Add to Favorites",
                tint = if (video.isFavorite) PastelRose else CrispWhite,
            ) {
                onToggleFavorite()
                onDismiss()
            }
            SheetActionRow(Icons.AutoMirrored.Filled.PlaylistAdd, "Add to Playlist", CrispWhite) {
                onDismiss()
                onAddToPlaylist()
            }
            if (video.lastPlayedAt > 0L) {
                SheetActionRow(Icons.Filled.HistoryToggleOff, "Remove from Recently Played", SoftWhite) {
                    onRemoveFromRecent()
                    onDismiss()
                }
            }
            SheetActionRow(Icons.Filled.DeleteOutline, "Remove from Library", CinemaError) {
                onDelete()
                onDismiss()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistSheet(
    playlists: List<PlaylistWithVideos>,
    video: VideoEntity,
    onDismiss: () -> Unit,
    onSelectPlaylist: (PlaylistWithVideos) -> Unit,
    onCreateNewPlaylist: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        contentColor = CrispWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Add to Playlist",
                style = MaterialTheme.typography.headlineSmall.copy(color = CrispWhite),
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Text(
                text = video.title,
                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(4.dp))

            playlists.forEach { item ->
                val alreadyIn = item.videos.any { it.id == video.id }
                val tint = playlistPastelColor(item.playlist.colorKey)
                Surface(
                    color = ObsidianSurfaceElevated,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            onSelectPlaylist(item)
                            onDismiss()
                        },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tint),
                            )
                            Column {
                                Text(
                                    text = item.playlist.name,
                                    style = MaterialTheme.typography.titleMedium.copy(color = CrispWhite),
                                )
                                Text(
                                    text = formatVideoCount(item.videos.size),
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                                )
                            }
                        }
                        if (alreadyIn) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Added",
                                tint = PastelPeach,
                            )
                        }
                    }
                }
            }

            SheetActionRow(Icons.Filled.Add, "Create New Playlist", PastelPeach) {
                onDismiss()
                onCreateNewPlaylist()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickVideosForPlaylistSheet(
    playlistName: String,
    allVideos: List<VideoEntity>,
    existingIds: Set<String>,
    onDismiss: () -> Unit,
    onAddVideo: (VideoEntity) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        contentColor = CrispWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Add to $playlistName",
                style = MaterialTheme.typography.headlineSmall.copy(color = CrispWhite),
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = allVideos, key = { "pick_${it.id}" }) { video ->
                    val included = video.id in existingIds
                    Surface(
                        color = ObsidianSurfaceElevated,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !included) { onAddVideo(video) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 64.dp, height = 40.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            ) {
                                CinemaThumbnail(
                                    thumbnailUrl = video.thumbnailUrl,
                                    contentDescription = video.title,
                                    accentIndex = video.accentIndex,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(video.title, style = MaterialTheme.typography.titleSmall.copy(color = CrispWhite))
                                Text(video.folder, style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate))
                            }
                            Icon(
                                imageVector = if (included) Icons.Filled.Check else Icons.Filled.Add,
                                contentDescription = if (included) "Added" else "Add",
                                tint = if (included) PastelPeach else CrispWhite,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryMenuSheet(
    settings: PlayerSettings,
    onDismiss: () -> Unit,
    onImportDeviceVideos: () -> Unit,
    onOpenAddStreamDialog: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onToggleAutoPlay: (Boolean) -> Unit,
    onToggleLoop: (Boolean) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        contentColor = CrispWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "CineFlow Studio",
                style = MaterialTheme.typography.headlineSmall.copy(color = CrispWhite),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            )
            SheetActionRow(Icons.Filled.VideoFile, "Import from Device", PastelPeach) {
                onDismiss()
                onImportDeviceVideos()
            }
            SheetActionRow(Icons.Filled.Link, "Play or Add Stream URL", CrispWhite) {
                onDismiss()
                onOpenAddStreamDialog()
            }
            SheetActionRow(Icons.AutoMirrored.Filled.PlaylistAdd, "Browse Playlists", SoftWhite) {
                onDismiss()
                onOpenPlaylists()
            }

            HorizontalDivider(color = ObsidianOutline, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Auto-play Next Video", style = MaterialTheme.typography.titleMedium.copy(color = CrispWhite))
                    Text("Continue smoothly through folders & playlists", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate))
                }
                Switch(
                    checked = settings.autoPlayNext,
                    onCheckedChange = onToggleAutoPlay,
                    colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = CrispWhite),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Loop Playback", style = MaterialTheme.typography.titleMedium.copy(color = CrispWhite))
                    Text("Repeat current video continuously", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate))
                }
                Switch(
                    checked = settings.loopEnabled,
                    onCheckedChange = onToggleLoop,
                    colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = CrispWhite),
                )
            }
        }
    }
}

@Composable
fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, colorKey: String, motif: String, description: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val colorKeys = listOf("peach", "sage", "lavender", "rose", "butter", "sky")
    val motifs = listOf("vinyl", "palm", "clapper", "film", "wave", "lens")
    var selectedColor by remember { mutableStateOf(colorKeys.first()) }
    var selectedMotif by remember { mutableStateOf(motifs.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = CrispWhite,
        textContentColor = SoftWhite,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = stringResource(R.string.action_create_playlist),
                style = MaterialTheme.typography.headlineSmall.copy(color = CrispWhite),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrispWhite,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = CrispWhite,
                        unfocusedTextColor = CrispWhite,
                        focusedLabelColor = CrispWhite,
                        unfocusedLabelColor = MutedSlate,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_playlist_name_input"),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Note (Optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrispWhite,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = CrispWhite,
                        unfocusedTextColor = CrispWhite,
                        focusedLabelColor = CrispWhite,
                        unfocusedLabelColor = MutedSlate,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Card Tone", style = MaterialTheme.typography.labelMedium.copy(color = MutedSlate))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    colorKeys.forEach { key ->
                        val color = playlistPastelColor(key)
                        val active = selectedColor == key
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { selectedColor = key },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (active) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = InkDark,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
                Text("Artwork Style", style = MaterialTheme.typography.labelMedium.copy(color = MutedSlate))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    motifs.forEach { m ->
                        val active = selectedMotif == m
                        Surface(
                            color = if (active) CrispWhite else ObsidianSurfaceElevated,
                            shape = CircleShape,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedMotif = m },
                        ) {
                            Text(
                                text = m.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (active) InkDark else SoftWhite,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Surface(
                color = CrispWhite,
                shape = CircleShape,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = name.isNotBlank()) {
                        onCreate(name, selectedColor, selectedMotif, description)
                        onDismiss()
                    }
                    .testTag("create_playlist_confirm_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_create),
                    style = MaterialTheme.typography.labelLarge.copy(color = InkDark, fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = MutedSlate)
            }
        },
    )
}

@Composable
fun AddStreamUrlDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, url: String, folder: String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    val folders = listOf("Movies", "Series", "Travel", "Personal")
    var selectedFolder by remember { mutableStateOf("Movies") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = CrispWhite,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = stringResource(R.string.action_add_stream),
                style = MaterialTheme.typography.headlineSmall.copy(color = CrispWhite),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Video URL (MP4 / HLS .m3u8)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrispWhite,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = CrispWhite,
                        unfocusedTextColor = CrispWhite,
                        focusedLabelColor = CrispWhite,
                        unfocusedLabelColor = MutedSlate,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_url_input"),
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (Optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrispWhite,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = CrispWhite,
                        unfocusedTextColor = CrispWhite,
                        focusedLabelColor = CrispWhite,
                        unfocusedLabelColor = MutedSlate,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    folders.forEach { f ->
                        val active = selectedFolder == f
                        Surface(
                            color = if (active) CrispWhite else ObsidianSurfaceElevated,
                            shape = CircleShape,
                            border = if (active) null else BorderStroke(0.5.dp, GlassPillBorder),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedFolder = f },
                        ) {
                            Text(
                                text = f,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (active) InkDark else SoftWhite,
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Surface(
                color = CrispWhite,
                shape = CircleShape,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = url.isNotBlank()) {
                        onAdd(title, url, selectedFolder)
                        onDismiss()
                    }
                    .testTag("stream_url_confirm_button"),
            ) {
                Text(
                    text = "Play & Save",
                    style = MaterialTheme.typography.labelLarge.copy(color = InkDark, fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = MutedSlate)
            }
        },
    )
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(color = tint),
        )
    }
}
