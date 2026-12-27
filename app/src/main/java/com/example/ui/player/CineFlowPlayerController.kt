package com.example.ui.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import com.example.data.VideoEntity

@Stable
@OptIn(UnstableApi::class)
class CineFlowPlayerController(
    context: Context,
    private val onSaveProgress: (videoId: String, positionMs: Long, durationMs: Long) -> Unit,
) {
    val exoPlayer: ExoPlayer = run {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("CineFlow/1.0 (Linux; Android)")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
        val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
    }

    var currentVideoId by mutableStateOf<String?>(null)
        private set
    var currentSubtitleUri by mutableStateOf("")
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isBuffering by mutableStateOf(false)
        private set
    var hasRenderedFirstFrame by mutableStateOf(false)
        private set
    var playbackError by mutableStateOf<String?>(null)
        private set
    var durationMs by mutableLongStateOf(0L)
        private set
    var isMuted by mutableStateOf(false)
    var playbackSpeed by mutableFloatStateOf(1.0f)
    var resizeMode by mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT)

    var onVideoEnded: (() -> Unit)? = null

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            isBuffering = playbackState == Player.STATE_BUFFERING
            if (playbackState == Player.STATE_READY) {
                playbackError = null
                val d = exoPlayer.duration
                if (d != C.TIME_UNSET && d > 0L) durationMs = d
            }
            if (playbackState == Player.STATE_ENDED) {
                currentVideoId?.let { id ->
                    val d = if (durationMs > 0L) durationMs else exoPlayer.duration.coerceAtLeast(0L)
                    onSaveProgress(id, d, d)
                }
                onVideoEnded?.invoke()
            }
        }

        override fun onIsPlayingChanged(playing: Boolean) {
            isPlaying = playing
            if (!playing) {
                saveCurrentProgress()
            }
        }

        override fun onRenderedFirstFrame() {
            hasRenderedFirstFrame = true
            isBuffering = false
        }

        override fun onPlayerError(error: PlaybackException) {
            isBuffering = false
            playbackError = "Unable to play this video right now. Check your connection or try another item."
        }
    }

    init {
        exoPlayer.addListener(listener)
    }

    fun loadVideo(
        video: VideoEntity,
        captionsEnabled: Boolean,
        loopEnabled: Boolean,
        defaultSpeed: Float,
        preservePositionIfSame: Boolean = true,
    ) {
        val isSameVideo = currentVideoId == video.id
        val isSameSubtitle = currentSubtitleUri == video.subtitleUri

        if (isSameVideo && isSameSubtitle && preservePositionIfSame) {
            applyCaptionsEnabled(captionsEnabled)
            exoPlayer.repeatMode = if (loopEnabled) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            return
        }

        if (!isSameVideo) {
            saveCurrentProgress()
            hasRenderedFirstFrame = false
            playbackError = null
            isBuffering = true
            durationMs = video.durationMs
        }

        val startPos = if (isSameVideo) {
            exoPlayer.currentPosition.coerceAtLeast(0L)
        } else if (video.durationMs > 0L && video.lastPositionMs > video.durationMs - 4_000L) {
            0L
        } else {
            video.lastPositionMs
        }

        val mediaItemBuilder = MediaItem.Builder().setUri(Uri.parse(video.uri))
        if (video.subtitleUri.isNotBlank()) {
            val subUri = Uri.parse(video.subtitleUri)
            val mimeType = inferSubtitleMimeType(video.subtitleUri)
            val subConfig = MediaItem.SubtitleConfiguration.Builder(subUri)
                .setMimeType(mimeType)
                .setLanguage("en")
                .setLabel("External Subtitles")
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
            mediaItemBuilder.setSubtitleConfigurations(listOf(subConfig))
        }

        currentVideoId = video.id
        currentSubtitleUri = video.subtitleUri
        playbackSpeed = defaultSpeed

        exoPlayer.setMediaItem(mediaItemBuilder.build(), startPos)
        exoPlayer.setPlaybackSpeed(defaultSpeed)
        exoPlayer.repeatMode = if (loopEnabled) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        applyCaptionsEnabled(captionsEnabled)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun applyCaptionsEnabled(enabled: Boolean) {
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !enabled)
            .build()
    }

    fun setSpeed(speed: Float) {
        playbackSpeed = speed
        exoPlayer.setPlaybackSpeed(speed)
    }

    fun toggleMute() {
        isMuted = !isMuted
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                exoPlayer.seekTo(0L)
            }
            exoPlayer.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val max = durationMs.coerceAtLeast(positionMs)
        exoPlayer.seekTo(positionMs.coerceIn(0L, max))
    }

    fun seekRelative(deltaMs: Long): Long {
        val target = (exoPlayer.currentPosition + deltaMs).coerceIn(
            0L,
            durationMs.coerceAtLeast(exoPlayer.currentPosition + 10_000L),
        )
        exoPlayer.seekTo(target)
        return target
    }

    fun saveCurrentProgress() {
        val id = currentVideoId ?: return
        val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
        val dur = exoPlayer.duration.let { if (it == C.TIME_UNSET) durationMs else it }
        onSaveProgress(id, pos, dur)
    }

    fun stopAndReset() {
        saveCurrentProgress()
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        currentVideoId = null
        currentSubtitleUri = ""
        hasRenderedFirstFrame = false
        playbackError = null
        isPlaying = false
        isBuffering = false
    }

    fun release() {
        saveCurrentProgress()
        exoPlayer.removeListener(listener)
        exoPlayer.release()
    }

    private fun inferSubtitleMimeType(uriString: String): String {
        val lower = uriString.lowercase()
        return when {
            lower.contains(".vtt") -> MimeTypes.TEXT_VTT
            lower.contains(".ttml") || lower.contains(".xml") -> MimeTypes.APPLICATION_TTML
            lower.contains(".ssa") || lower.contains(".ass") -> MimeTypes.TEXT_SSA
            else -> MimeTypes.APPLICATION_SUBRIP
        }
    }
}

@Composable
fun rememberCineFlowPlayerController(
    context: Context,
    onSaveProgress: (videoId: String, positionMs: Long, durationMs: Long) -> Unit,
): CineFlowPlayerController {
    val controller = remember(context.applicationContext) {
        CineFlowPlayerController(context.applicationContext, onSaveProgress)
    }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}
