package com.example.data

import java.util.Locale

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

fun formatTimeLeft(remainingMs: Long, durationMs: Long): String {
    if (durationMs <= 0L) return "Stream"
    if (remainingMs <= 2_000L) return "Finished"
    return "${formatDuration(remainingMs)} left"
}

fun formatVideoCount(count: Int): String = if (count == 1) "1 video" else "$count videos"

fun formatFolderCount(count: Int): String = if (count == 1) "1 folder" else "$count folders"
