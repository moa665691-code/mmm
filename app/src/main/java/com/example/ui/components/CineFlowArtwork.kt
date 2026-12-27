package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.ui.theme.PastelButter
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelRose
import com.example.ui.theme.PastelSage
import com.example.ui.theme.PastelSky
import kotlin.math.cos
import kotlin.math.sin

fun playlistPastelColor(colorKey: String): Color = when (colorKey.lowercase()) {
    "peach" -> PastelPeach
    "sage" -> PastelSage
    "lavender" -> PastelLavender
    "rose" -> PastelRose
    "butter" -> PastelButter
    "sky" -> PastelSky
    else -> PastelPeach
}

private val BackdropBrushes = listOf(
    Brush.linearGradient(listOf(Color(0xFF284866), Color(0xFF563C34), Color(0xFF171416))),
    Brush.linearGradient(listOf(Color(0xFF1B3A4B), Color(0xFF2C5364), Color(0xFF121619))),
    Brush.linearGradient(listOf(Color(0xFF2C3E30), Color(0xFF475D4B), Color(0xFF131914))),
    Brush.linearGradient(listOf(Color(0xFF3E314A), Color(0xFF5D4862), Color(0xFF16131A))),
    Brush.linearGradient(listOf(Color(0xFF4E3D2F), Color(0xFF6E543D), Color(0xFF181412))),
    Brush.linearGradient(listOf(Color(0xFF263147), Color(0xFF43516B), Color(0xFF111318))),
)

private val HeroSkyBrush = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xFF1F4E78),
        0.32f to Color(0xFF3970A0),
        0.62f to Color(0xFF6B7F8E),
        0.82f to Color(0xFF28211F),
        1.0f to Color(0xFF0E0F12),
    ),
)

private val HeroScrimBrush = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xA6163C61),
        0.30f to Color(0x4D224C74),
        0.58f to Color(0x6E1C222D),
        0.80f to Color(0xE00E0F12),
        1.0f to Color(0xFF0E0F12),
    ),
)

@Composable
fun CinemaThumbnail(
    thumbnailUrl: String,
    contentDescription: String?,
    accentIndex: Int,
    modifier: Modifier = Modifier,
    decodeWidthPx: Int = 540,
    decodeHeightPx: Int = 340,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val bgBrush = BackdropBrushes[accentIndex.mod(BackdropBrushes.size)]
    val context = LocalContext.current

    Box(modifier = modifier.background(bgBrush)) {
        if (thumbnailUrl.isNotBlank()) {
            val request = remember(thumbnailUrl, decodeWidthPx, decodeHeightPx) {
                ImageRequest.Builder(context)
                    .data(thumbnailUrl)
                    .size(decodeWidthPx, decodeHeightPx)
                    .precision(Precision.INEXACT)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Cached native Canvas artwork motifs for Playlist pastel cards so scrolling stays locked at 60/120fps.
 */
@Composable
fun PlaylistMotifArtwork(
    motif: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val ink = Color(0xFF151618)

            when (motif.lowercase()) {
                "vinyl" -> {
                    val center = Offset(w * 0.62f, h * 0.52f)
                    val outerR = h * 0.50f
                    val grooveStroke = Stroke(width = 1.6f)
                    onDrawBehind {
                        drawCircle(color = ink, radius = outerR, center = center)
                        drawCircle(color = Color(0x28FFFFFF), radius = outerR * 0.84f, center = center, style = grooveStroke)
                        drawCircle(color = Color(0x28FFFFFF), radius = outerR * 0.72f, center = center, style = grooveStroke)
                        drawCircle(color = Color(0x28FFFFFF), radius = outerR * 0.60f, center = center, style = grooveStroke)
                        drawCircle(color = Color(0x28FFFFFF), radius = outerR * 0.48f, center = center, style = grooveStroke)
                        drawCircle(color = Color(0xFFE7B898), radius = outerR * 0.28f, center = center)
                        drawCircle(color = ink, radius = outerR * 0.08f, center = center)
                        rotate(degrees = -18f, pivot = Offset(w * 0.52f, h * 0.96f)) {
                            drawRoundRect(
                                color = Color(0x88FFFFFF),
                                topLeft = Offset(w * 0.22f, h * 0.58f),
                                size = Size(w * 0.66f, h * 0.56f),
                                cornerRadius = CornerRadius(14f, 14f),
                            )
                        }
                    }
                }

                "palm" -> {
                    val trunkPath = Path().apply {
                        moveTo(w * 0.68f, h * 1.05f)
                        quadraticTo(w * 0.58f, h * 0.68f, w * 0.56f, h * 0.34f)
                    }
                    val trunkStroke = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
                    val frondStroke = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
                    val crown = Offset(w * 0.56f, h * 0.34f)
                    val angles = listOf(-150f, -120f, -85f, -45f, -10f, 25f, 155f)
                    val fronds = angles.mapIndexed { idx, deg ->
                        val rad = Math.toRadians(deg.toDouble())
                        val len = if (idx % 2 == 0) w * 0.44f else w * 0.36f
                        val end = Offset(
                            crown.x + (cos(rad) * len).toFloat(),
                            crown.y + (sin(rad) * len * 0.85f).toFloat(),
                        )
                        val ctrl = Offset(
                            crown.x + (cos(rad) * len * 0.5f).toFloat(),
                            crown.y + (sin(rad) * len * 0.4f).toFloat() - h * 0.08f,
                        )
                        val p = Path().apply {
                            moveTo(crown.x, crown.y)
                            quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
                        }
                        p to (if (idx % 2 == 0) Color(0xFF283823) else Color(0xFF3D5037))
                    }
                    onDrawBehind {
                        drawPath(path = trunkPath, color = Color(0xFF33422E), style = trunkStroke)
                        fronds.forEach { (path, color) ->
                            drawPath(path = path, color = color, style = frondStroke)
                        }
                    }
                }

                "clapper" -> {
                    val stripes = (0 until 4).map { i ->
                        val sx = w * (0.24f + i * 0.15f)
                        Path().apply {
                            moveTo(sx, h * 0.22f)
                            lineTo(sx + w * 0.06f, h * 0.22f)
                            lineTo(sx + w * 0.02f, h * 0.36f)
                            lineTo(sx - w * 0.04f, h * 0.36f)
                            close()
                        }
                    }
                    onDrawBehind {
                        rotate(degrees = -14f, pivot = Offset(w * 0.56f, h * 0.56f)) {
                            drawRoundRect(
                                color = ink,
                                topLeft = Offset(w * 0.22f, h * 0.40f),
                                size = Size(w * 0.68f, h * 0.48f),
                                cornerRadius = CornerRadius(14f, 14f),
                            )
                            drawLine(Color(0x45FFFFFF), Offset(w * 0.30f, h * 0.56f), Offset(w * 0.82f, h * 0.56f), 3f)
                            drawLine(Color(0x35FFFFFF), Offset(w * 0.30f, h * 0.70f), Offset(w * 0.72f, h * 0.70f), 3f)
                        }
                        rotate(degrees = -28f, pivot = Offset(w * 0.22f, h * 0.38f)) {
                            drawRoundRect(
                                color = ink,
                                topLeft = Offset(w * 0.16f, h * 0.22f),
                                size = Size(w * 0.70f, h * 0.14f),
                                cornerRadius = CornerRadius(8f, 8f),
                            )
                            stripes.forEach { drawPath(it, Color(0xFFF6F6F4)) }
                        }
                    }
                }

                "film" -> {
                    onDrawBehind {
                        rotate(degrees = -12f, pivot = Offset(w * 0.58f, h * 0.5f)) {
                            drawRoundRect(
                                color = ink,
                                topLeft = Offset(w * 0.24f, h * 0.12f),
                                size = Size(w * 0.58f, h * 0.82f),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                            for (row in 0 until 4) {
                                val y = h * (0.20f + row * 0.18f)
                                drawRoundRect(Color(0x45FFFFFF), Offset(w * 0.36f, y), Size(w * 0.34f, h * 0.12f), CornerRadius(6f, 6f))
                                drawRoundRect(Color(0xCCF6F6F4), Offset(w * 0.28f, y + h * 0.02f), Size(w * 0.045f, h * 0.07f), CornerRadius(3f, 3f))
                                drawRoundRect(Color(0xCCF6F6F4), Offset(w * 0.73f, y + h * 0.02f), Size(w * 0.045f, h * 0.07f), CornerRadius(3f, 3f))
                            }
                        }
                    }
                }

                "wave" -> {
                    val baseY = h * 0.52f
                    val barColor = ink.copy(alpha = 0.82f)
                    val strokeW = w * 0.042f
                    onDrawBehind {
                        for (bar in 0 until 9) {
                            val x = w * (0.20f + bar * 0.085f)
                            val amp = when (bar) {
                                0, 8 -> 0.14f
                                1, 7 -> 0.26f
                                2, 6 -> 0.38f
                                3, 5 -> 0.30f
                                else -> 0.44f
                            }
                            drawLine(
                                color = barColor,
                                start = Offset(x, baseY - h * amp),
                                end = Offset(x, baseY + h * amp),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }

                else -> {
                    val c = Offset(w * 0.62f, h * 0.52f)
                    val ringStroke = Stroke(width = 16f)
                    onDrawBehind {
                        drawCircle(color = ink, radius = h * 0.42f, center = c, style = ringStroke)
                        drawCircle(color = ink.copy(alpha = 0.3f), radius = h * 0.28f, center = c)
                        drawCircle(color = Color(0xCCF6F6F4), radius = h * 0.10f, center = Offset(c.x - h * 0.08f, c.y - h * 0.08f))
                    }
                }
            }
        },
    )
}

@Composable
fun HomeHeroBackdrop(
    thumbnailUrl: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Box(modifier = modifier.background(HeroSkyBrush)) {
        if (thumbnailUrl.isNotBlank()) {
            val request = remember(thumbnailUrl) {
                ImageRequest.Builder(context)
                    .data(thumbnailUrl)
                    .size(900, 1200)
                    .precision(Precision.INEXACT)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .crossfade(160)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = "Featured cinema backdrop",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HeroScrimBrush),
        )
    }
}
