package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CineFlowDatabase
import com.example.data.CineFlowRepository
import com.example.data.FolderSummary
import com.example.data.PlayerPreferences
import com.example.data.PlayerSettings
import com.example.data.PlaylistWithVideos
import com.example.data.VideoEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    LIBRARY,
    RECENT,
    FAVORITES,
}

enum class LibraryFilter {
    ALL,
    VIDEOS,
    FOLDERS,
}

enum class LibrarySortOrder(val label: String) {
    DATE("Date"),
    TITLE("Title"),
    DURATION("Duration"),
    PROGRESS("Progress"),
}

sealed interface OverlayScreen {
    data object Playlists : OverlayScreen
    data class PlaylistDetail(val playlistId: String) : OverlayScreen
    data class FolderDetail(val folderName: String) : OverlayScreen
}

data class ActivePlaybackSession(
    val videoId: String,
    val queueIds: List<String>,
    val isExpanded: Boolean,
)

data class CineFlowUiState(
    val allVideos: List<VideoEntity> = emptyList(),
    val favoriteVideos: List<VideoEntity> = emptyList(),
    val recentlyPlayed: List<VideoEntity> = emptyList(),
    val folders: List<FolderSummary> = emptyList(),
    val playlists: List<PlaylistWithVideos> = emptyList(),
    val settings: PlayerSettings = PlayerSettings(),
    val currentTab: MainTab = MainTab.HOME,
    val libraryFilter: LibraryFilter = LibraryFilter.ALL,
    val librarySortOrder: LibrarySortOrder = LibrarySortOrder.DATE,
    val overlayStack: List<OverlayScreen> = emptyList(),
    val playbackSession: ActivePlaybackSession? = null,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val isLoaded: Boolean = false,
) {
    val activeOverlay: OverlayScreen? get() = overlayStack.lastOrNull()
    val isPlayerExpanded: Boolean get() = playbackSession?.isExpanded == true
    val isMiniPlayerVisible: Boolean get() = playbackSession != null && !playbackSession.isExpanded

    val activeVideo: VideoEntity?
        get() = playbackSession?.let { s -> allVideos.firstOrNull { it.id == s.videoId } }

    val activeQueue: List<VideoEntity>
        get() {
            val session = playbackSession ?: return emptyList()
            val byId = allVideos.associateBy { it.id }
            return session.queueIds.mapNotNull { byId[it] }
        }

    val featuredVideo: VideoEntity?
        get() = activeVideo ?: recentlyPlayed.firstOrNull() ?: allVideos.firstOrNull()

    val sortedLibraryVideos: List<VideoEntity>
        get() = when (librarySortOrder) {
            LibrarySortOrder.DATE -> allVideos.sortedByDescending { it.addedAt }
            LibrarySortOrder.TITLE -> allVideos.sortedBy { it.title.lowercase() }
            LibrarySortOrder.DURATION -> allVideos.sortedByDescending { it.durationMs }
            LibrarySortOrder.PROGRESS -> allVideos.sortedByDescending { it.progressFraction }
        }

    val filteredSearchVideos: List<VideoEntity>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return allVideos
            return allVideos.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.subtitle.contains(q, ignoreCase = true) ||
                    it.folder.contains(q, ignoreCase = true)
            }
        }
}

private data class LibrarySnapshot(
    val allVideos: List<VideoEntity>,
    val favoriteVideos: List<VideoEntity>,
    val recentlyPlayed: List<VideoEntity>,
    val folders: List<FolderSummary>,
    val playlists: List<PlaylistWithVideos>,
)

private data class NavState(
    val tab: MainTab,
    val filter: LibraryFilter,
    val sortOrder: LibrarySortOrder,
    val stack: List<OverlayScreen>,
    val session: ActivePlaybackSession?,
    val searchQuery: String,
    val searchVisible: Boolean,
)

class CineFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CineFlowDatabase.getInstance(application)
    private val repository = CineFlowRepository(
        context = application,
        dao = database.cineFlowDao(),
        preferences = PlayerPreferences(application),
    )

    private val _currentTab = MutableStateFlow(MainTab.HOME)
    private val _libraryFilter = MutableStateFlow(LibraryFilter.ALL)
    private val _librarySortOrder = MutableStateFlow(LibrarySortOrder.DATE)
    private val _overlayStack = MutableStateFlow<List<OverlayScreen>>(emptyList())
    private val _playbackSession = MutableStateFlow<ActivePlaybackSession?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _isSearchVisible = MutableStateFlow(false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    private val libraryFlow = combine(
        repository.allVideos,
        repository.favoriteVideos,
        repository.recentlyPlayed,
        repository.folders,
        repository.playlists,
    ) { all, favs, recent, folders, playlists ->
        LibrarySnapshot(all, favs, recent, folders, playlists)
    }

    private val navPartA = combine(
        _currentTab,
        _libraryFilter,
        _librarySortOrder,
        _overlayStack,
    ) { tab, filter, sortOrder, stack ->
        listOf(tab, filter, sortOrder, stack)
    }

    private val navPartB = combine(
        _playbackSession,
        _searchQuery,
        _isSearchVisible,
    ) { session, query, visible ->
        Triple(session, query, visible)
    }

    @Suppress("UNCHECKED_CAST")
    private val navFlow = combine(navPartA, navPartB) { a, b ->
        NavState(
            tab = a[0] as MainTab,
            filter = a[1] as LibraryFilter,
            sortOrder = a[2] as LibrarySortOrder,
            stack = a[3] as List<OverlayScreen>,
            session = b.first,
            searchQuery = b.second,
            searchVisible = b.third,
        )
    }

    val uiState: StateFlow<CineFlowUiState> = combine(
        libraryFlow,
        repository.preferences.settingsFlow,
        navFlow,
    ) { lib, settings, nav ->
        CineFlowUiState(
            allVideos = lib.allVideos,
            favoriteVideos = lib.favoriteVideos,
            recentlyPlayed = lib.recentlyPlayed,
            folders = lib.folders,
            playlists = lib.playlists,
            settings = settings,
            currentTab = nav.tab,
            libraryFilter = nav.filter,
            librarySortOrder = nav.sortOrder,
            overlayStack = nav.stack,
            playbackSession = nav.session,
            searchQuery = nav.searchQuery,
            isSearchVisible = nav.searchVisible,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CineFlowUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
        _overlayStack.value = emptyList()
    }

    fun setLibraryFilter(filter: LibraryFilter) {
        _libraryFilter.value = filter
    }

    fun setLibrarySortOrder(order: LibrarySortOrder) {
        _librarySortOrder.value = order
    }

    fun openLibraryWithFilter(filter: LibraryFilter) {
        _libraryFilter.value = filter
        _currentTab.value = MainTab.LIBRARY
        _overlayStack.value = emptyList()
    }

    fun openPlaylists() {
        val current = _overlayStack.value
        if (current.lastOrNull() != OverlayScreen.Playlists) {
            _overlayStack.value = current + OverlayScreen.Playlists
        }
    }

    fun openPlaylistDetail(playlistId: String) {
        _overlayStack.value = _overlayStack.value + OverlayScreen.PlaylistDetail(playlistId)
    }

    fun openFolderDetail(folderName: String) {
        _overlayStack.value = _overlayStack.value + OverlayScreen.FolderDetail(folderName)
    }

    fun popOverlay() {
        val stack = _overlayStack.value
        if (stack.isNotEmpty()) {
            _overlayStack.value = stack.dropLast(1)
        }
    }

    fun playVideo(video: VideoEntity, queue: List<VideoEntity> = uiState.value.allVideos) {
        val queueIds = queue.map { it.id }.ifEmpty { listOf(video.id) }.let { list ->
            if (video.id in list) list else listOf(video.id) + list
        }
        _playbackSession.value = ActivePlaybackSession(
            videoId = video.id,
            queueIds = queueIds,
            isExpanded = true,
        )
        _isSearchVisible.value = false
    }

    fun minimizePlayer() {
        _playbackSession.value = _playbackSession.value?.copy(isExpanded = false)
    }

    fun expandPlayer() {
        _playbackSession.value = _playbackSession.value?.copy(isExpanded = true)
    }

    fun dismissPlayer() {
        _playbackSession.value = null
    }

    fun switchPlayerVideo(videoId: String) {
        val session = _playbackSession.value ?: return
        val updatedQueue = if (videoId in session.queueIds) session.queueIds else session.queueIds + videoId
        _playbackSession.value = session.copy(videoId = videoId, queueIds = updatedQueue)
    }

    fun enqueueUpNext(video: VideoEntity) {
        val session = _playbackSession.value
        if (session == null) {
            playVideo(video, listOf(video) + uiState.value.allVideos.filterNot { it.id == video.id })
            return
        }
        if (video.id == session.videoId) {
            _messages.tryEmit("\"${video.title}\" is already playing")
            return
        }
        val currentIdx = session.queueIds.indexOf(session.videoId).coerceAtLeast(0)
        val mutable = session.queueIds.filterNot { it == video.id }.toMutableList()
        val insertPos = (currentIdx + 1).coerceAtMost(mutable.size)
        mutable.add(insertPos, video.id)
        _playbackSession.value = session.copy(queueIds = mutable)
        _messages.tryEmit("Queued \"${video.title}\" up next")
    }

    fun removeFromQueue(videoId: String) {
        val session = _playbackSession.value ?: return
        if (videoId == session.videoId) return
        _playbackSession.value = session.copy(queueIds = session.queueIds.filterNot { it == videoId })
    }

    fun moveQueueItem(videoId: String, direction: Int) {
        val session = _playbackSession.value ?: return
        val list = session.queueIds.toMutableList()
        val idx = list.indexOf(videoId)
        val target = idx + direction
        if (idx < 0 || target !in list.indices || list[target] == session.videoId || videoId == session.videoId) return
        val tmp = list[idx]
        list[idx] = list[target]
        list[target] = tmp
        _playbackSession.value = session.copy(queueIds = list)
    }

    fun toggleSearch(visible: Boolean) {
        _isSearchVisible.value = visible
        if (!visible) _searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(video: VideoEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(video)
            _messages.tryEmit(
                if (video.isFavorite) "Removed from Favorites" else "Added to Favorites",
            )
        }
    }

    fun attachSubtitleFile(videoId: String, uri: Uri) {
        val app = getApplication<Application>()
        runCatching {
            app.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        viewModelScope.launch {
            repository.setSubtitleUri(videoId, uri.toString())
            repository.preferences.setCaptionsEnabled(true)
            _messages.tryEmit("Subtitle track loaded")
        }
    }

    fun clearSubtitleFile(videoId: String) {
        viewModelScope.launch {
            repository.setSubtitleUri(videoId, "")
            _messages.tryEmit("External subtitle removed")
        }
    }

    fun savePlaybackProgress(videoId: String, positionMs: Long, durationMs: Long) {
        viewModelScope.launch {
            repository.updatePlaybackProgress(videoId, positionMs, durationMs)
        }
    }

    fun clearFromRecent(videoId: String) {
        viewModelScope.launch {
            repository.clearFromRecent(videoId)
            _messages.tryEmit("Removed from Recently Played")
        }
    }

    fun deleteVideo(videoId: String) {
        if (_playbackSession.value?.videoId == videoId) {
            _playbackSession.value = null
        } else {
            removeFromQueue(videoId)
        }
        viewModelScope.launch {
            repository.deleteVideo(videoId)
            _messages.tryEmit("Video removed from library")
        }
    }

    fun createPlaylist(name: String, colorKey: String, motif: String, description: String = "") {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createPlaylist(name, colorKey, motif, description)
            _messages.tryEmit("Created \"$name\"")
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
            if ((_overlayStack.value.lastOrNull() as? OverlayScreen.PlaylistDetail)?.playlistId == playlistId) {
                popOverlay()
            }
            _messages.tryEmit("Playlist deleted")
        }
    }

    fun addVideoToPlaylist(playlistId: String, videoId: String, playlistName: String) {
        viewModelScope.launch {
            repository.addVideoToPlaylist(playlistId, videoId)
            _messages.tryEmit("Added to $playlistName")
        }
    }

    fun removeVideoFromPlaylist(playlistId: String, videoId: String) {
        viewModelScope.launch {
            repository.removeVideoFromPlaylist(playlistId, videoId)
            _messages.tryEmit("Removed from playlist")
        }
    }

    fun importLocalVideos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = repository.importLocalVideos(uris)
            if (imported.isNotEmpty()) {
                val msg = if (imported.size == 1) {
                    "Imported \"${imported.first().title}\""
                } else {
                    "Imported ${imported.size} videos"
                }
                _messages.tryEmit(msg)
            }
        }
    }

    fun addStreamUrl(title: String, url: String, folder: String) {
        viewModelScope.launch {
            val added = repository.addStreamUrl(title, url, folder)
            if (added != null) {
                _messages.tryEmit("Added \"${added.title}\"")
                playVideo(added, listOf(added) + uiState.value.allVideos)
            } else {
                _messages.tryEmit("Enter a valid http:// or https:// video link")
            }
        }
    }

    fun setDefaultSpeed(speed: Float) {
        viewModelScope.launch { repository.preferences.setDefaultSpeed(speed) }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setAutoPlayNext(enabled) }
    }

    fun setCaptionsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setCaptionsEnabled(enabled) }
    }

    fun setLoopEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setLoopEnabled(enabled) }
    }
}
