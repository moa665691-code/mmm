package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VideoEntity
import com.example.ui.player.CineFlowPlayerController
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PastelPeach
import kotlinx.coroutines.delay

private val AccentGlowColors = listOf(
    Color(0x285389B7),
    Color(0x284D7EA8),
    Color(0x286F8E75),
    Color(0x289B7BB5),
    Color(0x28E0A070),
    Color(0x288EA4D2),
)

fun ambientAccentColor(accentIndex: Int): Color =
    AccentGlowColors[accentIndex.mod(AccentGlowColors.size)]

@Composable
fun FloatingMiniPlayer(
    video: VideoEntity,
    controller: CineFlowPlayerController,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val glowBrush = remember(video.accentIndex) {
        Brush.horizontalGradient(
            listOf(ambientAccentColor(video.accentIndex), Color.Transparent, Color.Transparent),
        )
    }

    var progressFraction by remember(video.id) { mutableFloatStateOf(video.progressFraction) }
    LaunchedEffect(video.id, controller.isPlaying) {
        while (true) {
            val dur = if (controller.durationMs > 0L) controller.durationMs else video.durationMs
            val pos = controller.exoPlayer.currentPosition.coerceAtLeast(0L)
            progressFraction = if (dur > 0L) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f
            if (!controller.isPlaying) break
            delay(500L)
        }
    }

    Surface(
        color = Color(0xF2181A20),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(0.75.dp, Color(0x2AFFFFFF)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onExpand()
            }
            .testTag("floating_mini_player"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(glowBrush),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 40.dp)
                        .clip(RoundedCornerShape(10.dp)),
                ) {
                    CinemaThumbnail(
                        thumbnailUrl = video.thumbnailUrl,
                        contentDescription = video.title,
                        accentIndex = video.accentIndex,
                        decodeWidthPx = 220,
                        decodeHeightPx = 140,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall.copy(color = CrispWhite),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (controller.isPlaying) "Playing • Tap to expand" else "Paused • Tap to expand",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        controller.togglePlayPause()
                    },
                    modifier = Modifier.testTag("mini_player_play_pause"),
                ) {
                    Icon(
                        imageVector = if (controller.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause),
                        tint = CrispWhite,
                        modifier = Modifier.size(26.dp),
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("mini_player_close"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close_player),
                        tint = MutedSlate,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(Color(0x28FFFFFF)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(2.5.dp)
                        .background(PastelPeach),
                )
            }
        }
    }
}
