package com.brbx.player.model

import com.brbx.core_common.utils.coerceAt0

private const val DurationSeparator = ':'
private const val MillisPerSecond = 1000L
private const val SecondsPerMinute = 60L
private const val SecondsPerHour = 3600L
private const val MinDurationParts = 2
private const val MaxDurationParts = 3

internal fun Long.formatDuration(): String {
    val totalSeconds = (this / MillisPerSecond).coerceAt0()
    val hours = totalSeconds / SecondsPerHour
    val minutes = (totalSeconds % SecondsPerHour) / SecondsPerMinute
    val seconds = totalSeconds % SecondsPerMinute
    val minStr = minutes.toString().padStart(2, '0')
    val secStr = seconds.toString().padStart(2, '0')
    return if (hours > 0) "$hours$DurationSeparator$minStr$DurationSeparator$secStr" else "$minStr$DurationSeparator$secStr"
}

internal fun String.parseDurationToMs(): Long? {
    val parts = trim().split(DurationSeparator)
    if (parts.size !in MinDurationParts..MaxDurationParts) return null

    var totalSeconds = 0L
    for (i in parts.indices) {
        val value = parts[i].toLongOrNull() ?: return null
        val isHours = parts.size == MaxDurationParts && i == 0
        if (value < 0L || (!isHours && value >= SecondsPerMinute)) return null
        totalSeconds = totalSeconds * SecondsPerMinute + value
    }
    return totalSeconds * MillisPerSecond
}
