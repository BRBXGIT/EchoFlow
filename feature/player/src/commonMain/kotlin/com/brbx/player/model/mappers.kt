package com.brbx.player.model

import com.brbx.core_common.utils.coerceAt0

fun Long.formatDuration(): String {
    val totalSeconds = (this / 1000).coerceAt0()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val minStr = minutes.toString().padStart(2, '0')
    val secStr = seconds.toString().padStart(2, '0')
    return if (hours > 0) "$hours:$minStr:$secStr" else "$minStr:$secStr"
}
