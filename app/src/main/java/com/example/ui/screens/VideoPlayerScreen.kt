package com.example.ui.screens

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.util.Rational
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ClosedCaptionOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.PlayerSettings
import com.example.data.VideoEntity
import com.example.data.formatDuration
import com.example.ui.components.CinemaThumbnail
import com.example.ui.components.ambientAccentColor
import com.example.ui.player.CineFlowPlayerController
import com.example.ui.theme.CinemaError
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GlassPillBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelRose
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.TabularNumberStyle
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

private val PlaybackSpeeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

private val PlayerControlsScrim = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xBB0D131B),
        0.28f to Color(0x28000000),
        0.56f to Color(0x55000000),
        1.0f to Color(0xEC0C0D10),
    ),
)

private enum class DragMode {
    NONE, BRIGHTNESS, VOLUME, SEEK, DISMISS
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    video: VideoEntity,
    queue: List<VideoEntity>,
    settings: PlayerSettings,
    controller: CineFlowPlayerController,
    onMinimize: () -> Unit,
    onSwitchVideo: (String) -> Unit,
    onRemoveFromQueue: (String) -> Unit,
    onMoveQueueItem: (videoId: String, direction: Int) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    onAttachSubtitle: (videoId: String, uri: Uri) -> Unit,
    onClearSubtitle: (videoId: String) -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onAutoPlayChanged: (Boolean) -> Unit,
    onCaptionsChanged: (Boolean) -> Unit,
    onLoopChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val activity = view.context as? Activity
    val haptic = LocalHapticFeedback.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    val exoPlayer = controller.exoPlayer
    val ambientGlow = ambientAccentColor(video.accentIndex)
    val ambientGlowBrush = remember(ambientGlow) {
        Brush.verticalGradient(listOf(Color.Transparent, ambientGlow))
    }

    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var isLandscape by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showSubtitleSheet by remember { mutableStateOf(false) }

    var currentPositionMs by remember { mutableLongStateOf(exoPlayer.currentPosition.coerceAtLeast(video.lastPositionMs)) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableLongStateOf(0L) }
    var controlsTouchTick by remember { mutableIntStateOf(0) }

    // Double-tap seek feedback
    var seekBadgeText by remember { mutableStateOf<String?>(null) }
    var seekBadgeSide by remember { mutableIntStateOf(0) }
    var seekBadgeTick by remember { mutableIntStateOf(0) }

    // Gesture HUDs
    var activeDragMode by remember { mutableStateOf(DragMode.NONE) }
    var brightnessFraction by remember {
        val current = activity?.window?.attributes?.screenBrightness ?: 0.65f
        mutableFloatStateOf(if (current < 0f) 0.65f else current.coerceIn(0.05f, 1f))
    }
    var volumeFraction by remember {
        mutableFloatStateOf(
            audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume.toFloat(),
        )
    }
    var dismissOffsetY by remember { mutableFloatStateOf(0f) }

    val animatedDismissY by animateFloatAsState(
        targetValue = if (activeDragMode == DragMode.DISMISS) dismissOffsetY else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "dismiss_y",
    )

    // Zero-permission SAF Subtitle Picker (.srt / .vtt)
    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onAttachSubtitle(video.id, uri)
            showSubtitleSheet = false
        }
    }

    val currentQueueIndex = remember(video.id, queue) {
        queue.indexOfFirst { it.id == video.id }
    }
    val hasPrev = currentQueueIndex > 0
    val hasNext = currentQueueIndex in 0 until (queue.size - 1)
    val durationMs = if (controller.durationMs > 0L) controller.durationMs else video.durationMs

    // Restore system bars & orientation on leaving full-screen (without stopping playback!)
    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Immersive system bars synced with controls visibility
    LaunchedEffect(controlsVisible, isLocked) {
        activity?.window?.let { window ->
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (controlsVisible && !isLocked) {
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            } else {
                insetsController.hide(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Poll UI scrubber only while controls are visible (zero recomposition while watching!)
    LaunchedEffect(exoPlayer, video.id, controlsVisible, isLocked) {
        if (!controlsVisible || isLocked) return@LaunchedEffect
        currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
        while (true) {
            if (!isScrubbing && exoPlayer.isPlaying) {
                currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            }
            delay(500L)
        }
    }

    // Auto-hide controls after 4s while playing
    LaunchedEffect(controlsVisible, controller.isPlaying, controlsTouchTick, isLocked, showSettingsSheet, showQueueSheet, showSubtitleSheet) {
        if (controlsVisible && controller.isPlaying && !isLocked && !showSettingsSheet && !showQueueSheet && !showSubtitleSheet) {
            delay(4000L)
            controlsVisible = false
        }
    }

    LaunchedEffect(seekBadgeTick) {
        if (seekBadgeText != null) {
            delay(750L)
            seekBadgeText = null
        }
    }

    fun minimizeCleanly() {
        controller.saveCurrentProgress()
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onMinimize()
    }

    BackHandler(onBack = { minimizeCleanly() })

    fun seekRelative(deltaMs: Long) {
        currentPositionMs = controller.seekRelative(deltaMs)
        controlsTouchTick++
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        seekBadgeSide = if (deltaMs < 0) -1 else 1
        seekBadgeText = if (deltaMs < 0) "-10s" else "+10s"
        seekBadgeTick++
    }

    fun toggleOrientation() {
        isLandscape = !isLandscape
        activity?.requestedOrientation = if (isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    fun enterPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity != null) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            runCatching { activity.enterPictureInPictureMode(params) }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .graphicsLayer { translationY = animatedDismissY },
    ) {
        // Real Shared Media3 ExoPlayer Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    this.resizeMode = controller.resizeMode
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            update = { playerView ->
                playerView.player = exoPlayer
                playerView.resizeMode = controller.resizeMode
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Seamless poster cover until the first real video frame renders (avoids alpha saveLayer over SurfaceView)
        if (!controller.hasRenderedFirstFrame && controller.playbackError == null) {
            CinemaThumbnail(
                thumbnailUrl = video.thumbnailUrl,
                contentDescription = video.title,
                accentIndex = video.accentIndex,
                decodeWidthPx = 900,
                decodeHeightPx = 1200,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Responsive Full-Screen Gesture Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isLocked, video.id) {
                    detectTapGestures(
                        onTap = {
                            controlsVisible = !controlsVisible
                            controlsTouchTick++
                        },
                        onDoubleTap = { offset ->
                            if (isLocked) return@detectTapGestures
                            if (offset.x < size.width / 2f) {
                                seekRelative(-10_000L)
                            } else {
                                seekRelative(10_000L)
                            }
                        },
                    )
                }
                .pointerInput(isLocked, video.id) {
                    var startDragPosMs = 0L
                    var totalDx = 0f
                    var totalDy = 0f
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            if (isLocked) return@detectDragGestures
                            totalDx = 0f
                            totalDy = 0f
                            startDragPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                            activeDragMode = if (startOffset.y < size.height * 0.24f) {
                                DragMode.DISMISS
                            } else {
                                DragMode.NONE
                            }
                        },
                        onDragEnd = {
                            when (activeDragMode) {
                                DragMode.SEEK -> {
                                    controller.seekTo(scrubPositionMs)
                                    currentPositionMs = scrubPositionMs
                                    isScrubbing = false
                                }
                                DragMode.DISMISS -> {
                                    if (dismissOffsetY > 180f) {
                                        minimizeCleanly()
                                    }
                                }
                                else -> Unit
                            }
                            dismissOffsetY = 0f
                            activeDragMode = DragMode.NONE
                        },
                        onDragCancel = {
                            isScrubbing = false
                            dismissOffsetY = 0f
                            activeDragMode = DragMode.NONE
                        },
                        onDrag = { change, dragAmount ->
                            if (isLocked) return@detectDragGestures
                            change.consume()
                            totalDx += dragAmount.x
                            totalDy += dragAmount.y

                            if (activeDragMode == DragMode.NONE) {
                                if (abs(totalDx) > 22f && abs(totalDx) > abs(totalDy)) {
                                    activeDragMode = DragMode.SEEK
                                    isScrubbing = true
                                } else if (abs(totalDy) > 22f) {
                                    activeDragMode = if (change.position.x < size.width / 2f) {
                                        DragMode.BRIGHTNESS
                                    } else {
                                        DragMode.VOLUME
                                    }
                                }
                            }

                            when (activeDragMode) {
                                DragMode.BRIGHTNESS -> {
                                    val delta = -dragAmount.y / (size.height * 0.7f)
                                    brightnessFraction = (brightnessFraction + delta).coerceIn(0.05f, 1f)
                                    activity?.window?.let { w ->
                                        val lp = w.attributes
                                        lp.screenBrightness = brightnessFraction
                                        w.attributes = lp
                                    }
                                }
                                DragMode.VOLUME -> {
                                    val delta = -dragAmount.y / (size.height * 0.7f)
                                    volumeFraction = (volumeFraction + delta).coerceIn(0f, 1f)
                                    val newVol = (volumeFraction * maxVolume).roundToInt().coerceIn(0, maxVolume)
                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, newVol, 0)
                                    controller.isMuted = newVol == 0
                                }
                                DragMode.SEEK -> {
                                    val dur = if (controller.durationMs > 0L) controller.durationMs else video.durationMs
                                    if (dur > 0L) {
                                        val deltaMs = (totalDx / size.width.coerceAtLeast(1)) * 90_000f
                                        scrubPositionMs = (startDragPosMs + deltaMs.toLong()).coerceIn(0L, dur)
                                    }
                                }
                                DragMode.DISMISS -> {
                                    dismissOffsetY = (dismissOffsetY + dragAmount.y).coerceAtLeast(0f)
                                }
                                DragMode.NONE -> Unit
                            }
                        },
                    )
                },
        )

        // Buffering Indicator
        if (controller.isBuffering && controller.playbackError == null) {
            CircularProgressIndicator(
                color = CrispWhite,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(44.dp),
            )
        }

        // Playback Error Recovery Card
        controller.playbackError?.let { errorMsg ->
            Surface(
                color = Color(0xDD14151A),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(0.5.dp, GlassPillBorder),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Playback Unavailable",
                        style = MaterialTheme.typography.titleLarge.copy(color = CrispWhite),
                    )
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate),
                    )
                    Surface(
                        color = CrispWhite,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                controller.loadVideo(
                                    video = video,
                                    captionsEnabled = settings.captionsEnabled,
                                    loopEnabled = settings.loopEnabled,
                                    defaultSpeed = controller.playbackSpeed,
                                    preservePositionIfSame = false,
                                )
                            },
                    ) {
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.labelLarge.copy(color = InkDark),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // Double-tap Seek Badge
        AnimatedVisibility(
            visible = seekBadgeText != null,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.85f),
            exit = fadeOut(tween(240)) + scaleOut(targetScale = 1.08f),
            modifier = Modifier
                .align(if (seekBadgeSide < 0) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 42.dp),
        ) {
            Surface(
                color = Color(0xB312141A),
                shape = CircleShape,
                border = BorderStroke(0.5.dp, GlassPillBorder),
            ) {
                Text(
                    text = seekBadgeText.orEmpty(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = CrispWhite,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
        }

        // Vertical Brightness / Volume HUD Pill
        AnimatedVisibility(
            visible = activeDragMode == DragMode.BRIGHTNESS || activeDragMode == DragMode.VOLUME,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(200)),
            modifier = Modifier
                .align(if (activeDragMode == DragMode.BRIGHTNESS) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 28.dp),
        ) {
            val isBright = activeDragMode == DragMode.BRIGHTNESS
            val fraction = if (isBright) brightnessFraction else volumeFraction
            Surface(
                color = Color(0xCC121318),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(0.5.dp, GlassPillBorder),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (isBright) Icons.Filled.BrightnessHigh else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = CrispWhite,
                        modifier = Modifier.size(20.dp),
                    )
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(110.dp)
                            .clip(CircleShape)
                            .background(Color(0x38FFFFFF)),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fraction)
                                .clip(CircleShape)
                                .background(CrispWhite),
                        )
                    }
                    Text(
                        text = "${(fraction * 100).roundToInt()}%",
                        style = TabularNumberStyle.copy(color = CrispWhite, fontSize = 11.sp),
                    )
                }
            }
        }

        // Horizontal Drag Scrub Preview Pill
        AnimatedVisibility(
            visible = activeDragMode == DragMode.SEEK,
            enter = fadeIn(tween(100)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(
                color = Color(0xCC121318),
                shape = CircleShape,
                border = BorderStroke(0.5.dp, GlassPillBorder),
            ) {
                Text(
                    text = "${formatDuration(scrubPositionMs)}  /  ${formatDuration(durationMs)}",
                    style = TabularNumberStyle.copy(
                        color = CrispWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                )
            }
        }

        // Minimal Unlock Button when Locked
        AnimatedVisibility(
            visible = isLocked && controlsVisible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 36.dp),
        ) {
            Surface(
                color = Color(0xCC16181F),
                shape = CircleShape,
                border = BorderStroke(0.75.dp, GlassPillBorder),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        isLocked = false
                        controlsVisible = true
                        controlsTouchTick++
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    .testTag("player_unlock_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = stringResource(R.string.cd_lock), tint = CrispWhite, modifier = Modifier.size(18.dp))
                    Text("Unlock Controls", style = MaterialTheme.typography.labelLarge.copy(color = CrispWhite))
                }
            }
        }

        // Cinematic Full Controls Overlay with subtle ambient artwork glow (no full-screen alpha layer over SurfaceView)
        if (controlsVisible && !isLocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PlayerControlsScrim),
            ) {
                // Subtle ambient glow band echoing the video palette
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(ambientGlowBrush),
                )

                // Top Bar (Minimize to Mini-Player, PiP, Mute, Queue)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { minimizeCleanly() },
                        modifier = Modifier.testTag("player_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Minimize to mini-player",
                            tint = CrispWhite,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                showQueueSheet = true
                                controlsTouchTick++
                            },
                            modifier = Modifier.testTag("player_queue_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = "Up Next queue",
                                tint = CrispWhite,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        IconButton(
                            onClick = { enterPip() },
                            modifier = Modifier.testTag("player_pip_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureInPictureAlt,
                                contentDescription = stringResource(R.string.cd_pip),
                                tint = CrispWhite,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        IconButton(
                            onClick = {
                                controller.toggleMute()
                                controlsTouchTick++
                            },
                            modifier = Modifier.testTag("player_audio_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Headphones,
                                contentDescription = stringResource(R.string.cd_audio),
                                tint = if (controller.isMuted) MutedSlate else CrispWhite,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        IconButton(
                            onClick = {
                                showSettingsSheet = true
                                controlsTouchTick++
                            },
                            modifier = Modifier.testTag("player_more_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.cd_menu),
                                tint = CrispWhite,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // Bottom Controls Stack
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    color = CrispWhite,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 30.sp,
                                    lineHeight = 34.sp,
                                    letterSpacing = (-0.8).sp,
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            val subBadge = if (video.subtitleUri.isNotBlank()) "  •  CC Loaded" else ""
                            Text(
                                text = "${video.resolutionLabel}  •  ${video.folder}$subBadge",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SoftWhite.copy(alpha = 0.78f),
                                ),
                            )
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFavorite(video)
                                controlsTouchTick++
                            },
                            modifier = Modifier.testTag("player_favorite_button"),
                        ) {
                            Icon(
                                imageVector = if (video.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (video.isFavorite) PastelRose else CrispWhite,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    val displayedPos = if (isScrubbing) scrubPositionMs else currentPositionMs
                    val maxSlider = durationMs.coerceAtLeast(1L).toFloat()
                    Slider(
                        value = displayedPos.toFloat().coerceIn(0f, maxSlider),
                        onValueChange = { value ->
                            isScrubbing = true
                            scrubPositionMs = value.toLong()
                            controlsTouchTick++
                        },
                        onValueChangeFinished = {
                            controller.seekTo(scrubPositionMs)
                            currentPositionMs = scrubPositionMs
                            isScrubbing = false
                            controlsTouchTick++
                        },
                        valueRange = 0f..maxSlider,
                        colors = SliderDefaults.colors(
                            thumbColor = CrispWhite,
                            activeTrackColor = CrispWhite,
                            inactiveTrackColor = Color(0x45FFFFFF),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_seek_slider"),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = formatDuration(displayedPos),
                            style = TabularNumberStyle.copy(color = CrispWhite, fontSize = 13.sp),
                        )
                        Text(
                            text = formatDuration(durationMs),
                            style = TabularNumberStyle.copy(color = SoftWhite.copy(alpha = 0.85f), fontSize = 13.sp),
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (hasPrev) {
                            IconButton(
                                onClick = {
                                    controller.saveCurrentProgress()
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSwitchVideo(queue[currentQueueIndex - 1].id)
                                },
                                modifier = Modifier.testTag("player_prev_button"),
                            ) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous video", tint = CrispWhite.copy(alpha = 0.85f), modifier = Modifier.size(28.dp))
                            }
                        }

                        IconButton(
                            onClick = { seekRelative(-10_000L) },
                            modifier = Modifier.size(56.dp).testTag("player_rewind_button"),
                        ) {
                            Icon(Icons.Filled.Replay10, contentDescription = stringResource(R.string.cd_rewind_10), tint = CrispWhite, modifier = Modifier.size(34.dp))
                        }

                        Surface(
                            color = CrispWhite,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    controller.togglePlayPause()
                                    controlsTouchTick++
                                }
                                .testTag("player_play_pause_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (controller.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    tint = InkDark,
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                        }

                        IconButton(
                            onClick = { seekRelative(10_000L) },
                            modifier = Modifier.size(56.dp).testTag("player_forward_button"),
                        ) {
                            Icon(Icons.Filled.Forward10, contentDescription = stringResource(R.string.cd_forward_10), tint = CrispWhite, modifier = Modifier.size(34.dp))
                        }

                        if (hasNext) {
                            IconButton(
                                onClick = {
                                    controller.saveCurrentProgress()
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSwitchVideo(queue[currentQueueIndex + 1].id)
                                },
                                modifier = Modifier.testTag("player_next_button"),
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = "Next video", tint = CrispWhite.copy(alpha = 0.85f), modifier = Modifier.size(28.dp))
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    // Bottom Utility Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                isLocked = true
                                controlsVisible = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            modifier = Modifier.testTag("player_lock_button"),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = stringResource(R.string.cd_lock), tint = CrispWhite, modifier = Modifier.size(22.dp))
                        }

                        Surface(
                            color = Color(0x36FFFFFF),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.5.dp, GlassPillBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    val nextIdx = (PlaybackSpeeds.indexOfFirst { abs(it - controller.playbackSpeed) < 0.01f } + 1) % PlaybackSpeeds.size
                                    val nextSpeed = PlaybackSpeeds[nextIdx]
                                    controller.setSpeed(nextSpeed)
                                    onSpeedChanged(nextSpeed)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    controlsTouchTick++
                                }
                                .testTag("player_speed_pill"),
                        ) {
                            Text(
                                text = if (controller.playbackSpeed % 1f == 0f) "${controller.playbackSpeed.toInt()}.0x" else "${controller.playbackSpeed}x",
                                style = TabularNumberStyle.copy(
                                    color = CrispWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }

                        IconButton(
                            onClick = {
                                showSubtitleSheet = true
                                controlsTouchTick++
                            },
                            modifier = Modifier.testTag("player_cc_button"),
                        ) {
                            Icon(
                                imageVector = if (settings.captionsEnabled) Icons.Filled.ClosedCaption else Icons.Filled.ClosedCaptionOff,
                                contentDescription = stringResource(R.string.cd_subtitles),
                                tint = if (video.subtitleUri.isNotBlank() && settings.captionsEnabled) PastelPeach else if (settings.captionsEnabled) CrispWhite else MutedSlate,
                                modifier = Modifier.size(24.dp),
                            )
                        }

                        IconButton(
                            onClick = {
                                showSettingsSheet = true
                                controlsTouchTick++
                            },
                            modifier = Modifier.testTag("player_tune_button"),
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = stringResource(R.string.cd_aspect), tint = CrispWhite, modifier = Modifier.size(23.dp))
                        }

                        IconButton(
                            onClick = { toggleOrientation() },
                            modifier = Modifier.testTag("player_fullscreen_button"),
                        ) {
                            Icon(
                                imageVector = if (isLandscape) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                contentDescription = stringResource(R.string.cd_fullscreen),
                                tint = CrispWhite,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }
        }

        // Up Next Queue Drawer
        if (showQueueSheet) {
            UpNextQueueSheet(
                currentVideoId = video.id,
                queue = queue,
                onDismiss = { showQueueSheet = false },
                onSelectVideo = { id ->
                    controller.saveCurrentProgress()
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSwitchVideo(id)
                    showQueueSheet = false
                },
                onMoveItem = { id, dir ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMoveQueueItem(id, dir)
                },
                onRemoveItem = { id ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRemoveFromQueue(id)
                },
            )
        }

        // Subtitle Track & External .SRT / .VTT Picker Sheet
        if (showSubtitleSheet) {
            SubtitleOptionsSheet(
                captionsEnabled = settings.captionsEnabled,
                hasExternalSubtitle = video.subtitleUri.isNotBlank(),
                onDismiss = { showSubtitleSheet = false },
                onToggleCaptions = { enabled ->
                    onCaptionsChanged(enabled)
                    controller.applyCaptionsEnabled(enabled)
                },
                onPickExternalFile = {
                    subtitlePickerLauncher.launch(
                        arrayOf("application/x-subrip", "text/vtt", "text/plain", "*/*"),
                    )
                },
                onClearExternalFile = {
                    onClearSubtitle(video.id)
                    showSubtitleSheet = false
                },
            )
        }

        // Playback Controls Sheet
        if (showSettingsSheet) {
            PlayerOptionsSheet(
                speed = controller.playbackSpeed,
                resizeMode = controller.resizeMode,
                autoPlayNext = settings.autoPlayNext,
                loopEnabled = settings.loopEnabled,
                onDismiss = { showSettingsSheet = false },
                onSelectSpeed = { s ->
                    controller.setSpeed(s)
                    onSpeedChanged(s)
                },
                onSelectResizeMode = { m -> controller.resizeMode = m },
                onToggleAutoPlay = onAutoPlayChanged,
                onToggleLoop = onLoopChanged,
            )
        }
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpNextQueueSheet(
    currentVideoId: String,
    queue: List<VideoEntity>,
    onDismiss: () -> Unit,
    onSelectVideo: (String) -> Unit,
    onMoveItem: (videoId: String, direction: Int) -> Unit,
    onRemoveItem: (videoId: String) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Up Next Queue", style = MaterialTheme.typography.headlineSmall.copy(color = CrispWhite))
                Text("${queue.size} videos", style = MaterialTheme.typography.labelMedium.copy(color = MutedSlate))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(
                    items = queue,
                    key = { _, item -> "q_${item.id}" },
                ) { index, item ->
                    val isCurrent = item.id == currentVideoId
                    val prevIsCurrent = index > 0 && queue[index - 1].id == currentVideoId
                    Surface(
                        color = if (isCurrent) ObsidianSurfaceElevated else Color(0xFF131519),
                        shape = RoundedCornerShape(16.dp),
                        border = if (isCurrent) BorderStroke(0.75.dp, PastelPeach.copy(alpha = 0.7f)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !isCurrent) { onSelectVideo(item.id) }
                            .testTag("queue_item_${item.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 62.dp, height = 38.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            ) {
                                CinemaThumbnail(
                                    thumbnailUrl = item.thumbnailUrl,
                                    contentDescription = item.title,
                                    accentIndex = item.accentIndex,
                                    decodeWidthPx = 220,
                                    decodeHeightPx = 140,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (isCurrent) PastelPeach else CrispWhite,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (isCurrent) "Now Playing" else formatDuration(item.durationMs),
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                                )
                            }
                            if (!isCurrent) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (index > 0 && !prevIsCurrent) {
                                        IconButton(onClick = { onMoveItem(item.id, -1) }) {
                                            Icon(Icons.Filled.ArrowUpward, contentDescription = "Move up", tint = MutedSlate, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (index < queue.lastIndex && queue[index + 1].id != currentVideoId) {
                                        IconButton(onClick = { onMoveItem(item.id, 1) }) {
                                            Icon(Icons.Filled.ArrowDownward, contentDescription = "Move down", tint = MutedSlate, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    IconButton(onClick = { onRemoveItem(item.id) }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remove from queue", tint = MutedSlate, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubtitleOptionsSheet(
    captionsEnabled: Boolean,
    hasExternalSubtitle: Boolean,
    onDismiss: () -> Unit,
    onToggleCaptions: (Boolean) -> Unit,
    onPickExternalFile: () -> Unit,
    onClearExternalFile: () -> Unit,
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
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Subtitles & Captions", style = MaterialTheme.typography.headlineSmall.copy(color = CrispWhite))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Show Subtitles", style = MaterialTheme.typography.titleMedium.copy(color = CrispWhite))
                    Text("Enable embedded or loaded tracks", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate))
                }
                Switch(
                    checked = captionsEnabled,
                    onCheckedChange = onToggleCaptions,
                    colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = CrispWhite),
                )
            }

            HorizontalDivider(color = ObsidianOutline, thickness = 0.5.dp)

            Surface(
                color = ObsidianSurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onPickExternalFile)
                    .testTag("load_subtitle_file_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Filled.Subtitles, contentDescription = null, tint = PastelPeach, modifier = Modifier.size(22.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasExternalSubtitle) "Replace Subtitle File (.srt / .vtt)" else "Load Subtitle File (.srt / .vtt)",
                            style = MaterialTheme.typography.titleSmall.copy(color = CrispWhite),
                        )
                        Text("Pick from device storage", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate))
                    }
                }
            }

            if (hasExternalSubtitle) {
                Surface(
                    color = Color(0xFF23181A),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onClearExternalFile),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = CinemaError, modifier = Modifier.size(20.dp))
                        Text("Remove External Subtitle", style = MaterialTheme.typography.titleSmall.copy(color = CinemaError))
                    }
                }
            }
        }
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerOptionsSheet(
    speed: Float,
    resizeMode: Int,
    autoPlayNext: Boolean,
    loopEnabled: Boolean,
    onDismiss: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectResizeMode: (Int) -> Unit,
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
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text("Playback Controls", style = MaterialTheme.typography.headlineSmall.copy(color = CrispWhite))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Speed", style = MaterialTheme.typography.labelLarge.copy(color = MutedSlate))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlaybackSpeeds.forEach { s ->
                        val selected = abs(s - speed) < 0.01f
                        Surface(
                            color = if (selected) CrispWhite else ObsidianSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectSpeed(s) },
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text(
                                    text = if (s % 1f == 0f) "${s.toInt()}x" else "${s}x",
                                    style = TabularNumberStyle.copy(
                                        color = if (selected) InkDark else CrispWhite,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Frame Scaling", style = MaterialTheme.typography.labelLarge.copy(color = MutedSlate))
                val modes = listOf(
                    AspectRatioFrameLayout.RESIZE_MODE_FIT to "Fit",
                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM to "Zoom",
                    AspectRatioFrameLayout.RESIZE_MODE_FILL to "Stretch",
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    modes.forEach { (mode, label) ->
                        val selected = resizeMode == mode
                        Surface(
                            color = if (selected) PastelPeach else ObsidianSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectResizeMode(mode) },
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 11.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) InkDark else CrispWhite,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Auto-play Next", style = MaterialTheme.typography.titleMedium.copy(color = CrispWhite))
                    Text("Seamlessly advance through queue", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate))
                }
                Switch(
                    checked = autoPlayNext,
                    onCheckedChange = onToggleAutoPlay,
                    colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = CrispWhite),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Loop Current Video", style = MaterialTheme.typography.titleMedium.copy(color = CrispWhite))
                    Text("Repeat smoothly when finished", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate))
                }
                Switch(
                    checked = loopEnabled,
                    onCheckedChange = onToggleLoop,
                    colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = CrispWhite),
                )
            }
        }
    }
}
