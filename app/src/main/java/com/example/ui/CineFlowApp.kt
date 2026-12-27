package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.VideoEntity
import com.example.ui.components.AddStreamUrlDialog
import com.example.ui.components.AddToPlaylistSheet
import com.example.ui.components.CineFlowBottomBar
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.FloatingMiniPlayer
import com.example.ui.components.GlobalSearchOverlay
import com.example.ui.components.LibraryMenuSheet
import com.example.ui.components.PickVideosForPlaylistSheet
import com.example.ui.components.VideoOptionsSheet
import com.example.ui.player.rememberCineFlowPlayerController
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FolderDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.RecentScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import kotlinx.coroutines.delay

@Composable
fun CineFlowApp(
    viewModel: CineFlowViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val playerController = rememberCineFlowPlayerController(
        context = context,
        onSaveProgress = viewModel::savePlaybackProgress,
    )

    val activeVideo = uiState.activeVideo
    val activeQueue = uiState.activeQueue

    // Slightly defer MediaCodec preparation when opening player so the GPU slide-up stays locked at 60/120fps
    LaunchedEffect(activeVideo?.id, activeVideo?.subtitleUri, uiState.settings.loopEnabled) {
        if (activeVideo != null) {
            if (playerController.currentVideoId != activeVideo.id) {
                delay(180L)
            }
            playerController.loadVideo(
                video = activeVideo,
                captionsEnabled = uiState.settings.captionsEnabled,
                loopEnabled = uiState.settings.loopEnabled,
                defaultSpeed = uiState.settings.defaultSpeed,
            )
        }
    }

    LaunchedEffect(activeVideo?.id, activeQueue, uiState.settings.autoPlayNext) {
        playerController.onVideoEnded = {
            if (uiState.settings.autoPlayNext && activeVideo != null) {
                val idx = activeQueue.indexOfFirst { it.id == activeVideo.id }
                if (idx in 0 until activeQueue.lastIndex) {
                    viewModel.switchPlayerVideo(activeQueue[idx + 1].id)
                }
            }
        }
    }

    var optionsTargetVideo by remember { mutableStateOf<VideoEntity?>(null) }
    var addToPlaylistTargetVideo by remember { mutableStateOf<VideoEntity?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showStudioMenu by remember { mutableStateOf(false) }
    var showAddStreamDialog by remember { mutableStateOf(false) }
    var pickVideosTargetPlaylistId by remember { mutableStateOf<String?>(null) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importLocalVideos(uris)
        }
    }

    fun launchVideoImport() {
        videoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
        )
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 8.dp),
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianSurfaceElevated,
                        contentColor = CrispWhite,
                        shape = RoundedCornerShape(16.dp),
                    )
                }
            },
            bottomBar = {
                if (!uiState.isPlayerExpanded && !uiState.isSearchVisible) {
                    Column {
                        AnimatedVisibility(
                            visible = uiState.isMiniPlayerVisible && activeVideo != null,
                            enter = slideInVertically(tween(200, easing = FastOutSlowInEasing)) { it },
                            exit = slideOutVertically(tween(160, easing = FastOutSlowInEasing)) { it },
                        ) {
                            activeVideo?.let { vid ->
                                FloatingMiniPlayer(
                                    video = vid,
                                    controller = playerController,
                                    onExpand = viewModel::expandPlayer,
                                    onDismiss = {
                                        playerController.stopAndReset()
                                        viewModel.dismissPlayer()
                                    },
                                )
                            }
                        }
                        CineFlowBottomBar(
                            currentTab = uiState.currentTab,
                            onSelectTab = viewModel::selectTab,
                        )
                    }
                }
            },
        ) { innerPadding ->
            val contentBottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding())

            // Zero-lag native iOS-style instant tab switching (eliminates double-screen alpha composition!)
            when (uiState.currentTab) {
                MainTab.HOME -> HomeScreen(
                    uiState = uiState,
                    bottomPadding = contentBottomPadding,
                    onPlayVideo = viewModel::playVideo,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onQueueUpNext = viewModel::enqueueUpNext,
                    onOpenAllVideos = { viewModel.openLibraryWithFilter(LibraryFilter.VIDEOS) },
                    onOpenFolders = { viewModel.openLibraryWithFilter(LibraryFilter.FOLDERS) },
                    onOpenPlaylists = viewModel::openPlaylists,
                    onOpenFavorites = { viewModel.selectTab(MainTab.FAVORITES) },
                    onSearchClick = { viewModel.toggleSearch(true) },
                    onImportClick = { launchVideoImport() },
                    onMenuClick = { showStudioMenu = true },
                )

                MainTab.LIBRARY -> LibraryScreen(
                    uiState = uiState,
                    bottomPadding = contentBottomPadding,
                    onSelectFilter = viewModel::setLibraryFilter,
                    onSelectSortOrder = viewModel::setLibrarySortOrder,
                    onOpenFolder = viewModel::openFolderDetail,
                    onOpenPlaylists = viewModel::openPlaylists,
                    onPlayVideo = viewModel::playVideo,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onQueueUpNext = viewModel::enqueueUpNext,
                    onMoreVideo = { optionsTargetVideo = it },
                    onSearchClick = { viewModel.toggleSearch(true) },
                    onImportClick = { launchVideoImport() },
                    onMenuClick = { showStudioMenu = true },
                )

                MainTab.RECENT -> RecentScreen(
                    uiState = uiState,
                    bottomPadding = contentBottomPadding,
                    onPlayVideo = viewModel::playVideo,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onQueueUpNext = viewModel::enqueueUpNext,
                    onMoreVideo = { optionsTargetVideo = it },
                    onSeeAllClick = { viewModel.openLibraryWithFilter(LibraryFilter.VIDEOS) },
                )

                MainTab.FAVORITES -> FavoritesScreen(
                    favorites = uiState.favoriteVideos,
                    bottomPadding = contentBottomPadding,
                    onPlayVideo = viewModel::playVideo,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onQueueUpNext = viewModel::enqueueUpNext,
                    onMoreVideo = { optionsTargetVideo = it },
                    onBrowseLibrary = { viewModel.openLibraryWithFilter(LibraryFilter.ALL) },
                )
            }

            // Pure GPU RenderNode horizontal slide for secondary screens (no offscreen alpha layer!)
            val activeOverlay = uiState.activeOverlay
            AnimatedVisibility(
                visible = activeOverlay != null,
                enter = slideInHorizontally(tween(200, easing = FastOutSlowInEasing)) { it },
                exit = slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { it },
            ) {
                when (activeOverlay) {
                    is OverlayScreen.Playlists -> PlaylistsScreen(
                        playlists = uiState.playlists,
                        bottomPadding = contentBottomPadding,
                        onBack = viewModel::popOverlay,
                        onOpenPlaylist = viewModel::openPlaylistDetail,
                        onCreatePlaylistClick = { showCreatePlaylistDialog = true },
                        onDeletePlaylist = viewModel::deletePlaylist,
                    )

                    is OverlayScreen.PlaylistDetail -> {
                        val playlist = uiState.playlists.firstOrNull { it.playlist.id == activeOverlay.playlistId }
                        if (playlist != null) {
                            PlaylistDetailScreen(
                                playlistWithVideos = playlist,
                                bottomPadding = contentBottomPadding,
                                onBack = viewModel::popOverlay,
                                onPlayVideo = viewModel::playVideo,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onQueueUpNext = viewModel::enqueueUpNext,
                                onMoreVideo = { optionsTargetVideo = it },
                                onAddVideosClick = { pickVideosTargetPlaylistId = playlist.playlist.id },
                            )
                        }
                    }

                    is OverlayScreen.FolderDetail -> {
                        val folderVideos = uiState.allVideos.filter { it.folder == activeOverlay.folderName }
                        FolderDetailScreen(
                            folderName = activeOverlay.folderName,
                            videos = folderVideos,
                            bottomPadding = contentBottomPadding,
                            onBack = viewModel::popOverlay,
                            onPlayVideo = viewModel::playVideo,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onQueueUpNext = viewModel::enqueueUpNext,
                            onMoreVideo = { optionsTargetVideo = it },
                        )
                    }

                    null -> Unit
                }
            }
        }

        // Global Search Overlay (pure vertical GPU slide, instant open)
        AnimatedVisibility(
            visible = uiState.isSearchVisible,
            enter = slideInVertically(tween(180, easing = FastOutSlowInEasing)) { -it / 6 },
            exit = slideOutVertically(tween(150, easing = FastOutSlowInEasing)) { -it / 6 },
        ) {
            GlobalSearchOverlay(
                query = uiState.searchQuery,
                videos = uiState.filteredSearchVideos,
                onQueryChange = viewModel::updateSearchQuery,
                onClose = { viewModel.toggleSearch(false) },
                onPlayVideo = viewModel::playVideo,
                onToggleFavorite = viewModel::toggleFavorite,
                onMoreVideo = { optionsTargetVideo = it },
            )
        }

        // Full-Screen Player: pure GPU slide without alpha saveLayer over SurfaceView!
        AnimatedVisibility(
            visible = uiState.isPlayerExpanded && activeVideo != null,
            enter = slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it },
            exit = slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { it },
        ) {
            if (activeVideo != null) {
                VideoPlayerScreen(
                    video = activeVideo,
                    queue = activeQueue.ifEmpty { listOf(activeVideo) },
                    settings = uiState.settings,
                    controller = playerController,
                    onMinimize = viewModel::minimizePlayer,
                    onSwitchVideo = viewModel::switchPlayerVideo,
                    onRemoveFromQueue = viewModel::removeFromQueue,
                    onMoveQueueItem = viewModel::moveQueueItem,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onAttachSubtitle = viewModel::attachSubtitleFile,
                    onClearSubtitle = viewModel::clearSubtitleFile,
                    onSpeedChanged = viewModel::setDefaultSpeed,
                    onAutoPlayChanged = viewModel::setAutoPlayNext,
                    onCaptionsChanged = viewModel::setCaptionsEnabled,
                    onLoopChanged = viewModel::setLoopEnabled,
                )
            }
        }
    }

    optionsTargetVideo?.let { target ->
        VideoOptionsSheet(
            video = target,
            onDismiss = { optionsTargetVideo = null },
            onPlay = { viewModel.playVideo(target, uiState.allVideos) },
            onToggleFavorite = { viewModel.toggleFavorite(target) },
            onAddToPlaylist = { addToPlaylistTargetVideo = target },
            onRemoveFromRecent = { viewModel.clearFromRecent(target.id) },
            onDelete = {
                if (uiState.playbackSession?.videoId == target.id) {
                    playerController.stopAndReset()
                }
                viewModel.deleteVideo(target.id)
            },
        )
    }

    addToPlaylistTargetVideo?.let { target ->
        AddToPlaylistSheet(
            playlists = uiState.playlists,
            video = target,
            onDismiss = { addToPlaylistTargetVideo = null },
            onSelectPlaylist = { pl ->
                viewModel.addVideoToPlaylist(pl.playlist.id, target.id, pl.playlist.name)
            },
            onCreateNewPlaylist = { showCreatePlaylistDialog = true },
        )
    }

    pickVideosTargetPlaylistId?.let { plId ->
        val pl = uiState.playlists.firstOrNull { it.playlist.id == plId }
        if (pl != null) {
            PickVideosForPlaylistSheet(
                playlistName = pl.playlist.name,
                allVideos = uiState.allVideos,
                existingIds = pl.videos.map { it.id }.toSet(),
                onDismiss = { pickVideosTargetPlaylistId = null },
                onAddVideo = { video ->
                    viewModel.addVideoToPlaylist(pl.playlist.id, video.id, pl.playlist.name)
                },
            )
        }
    }

    if (showStudioMenu) {
        LibraryMenuSheet(
            settings = uiState.settings,
            onDismiss = { showStudioMenu = false },
            onImportDeviceVideos = { launchVideoImport() },
            onOpenAddStreamDialog = { showAddStreamDialog = true },
            onOpenPlaylists = viewModel::openPlaylists,
            onToggleAutoPlay = viewModel::setAutoPlayNext,
            onToggleLoop = viewModel::setLoopEnabled,
        )
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            onCreate = viewModel::createPlaylist,
        )
    }

    if (showAddStreamDialog) {
        AddStreamUrlDialog(
            onDismiss = { showAddStreamDialog = false },
            onAdd = viewModel::addStreamUrl,
        )
    }
}
