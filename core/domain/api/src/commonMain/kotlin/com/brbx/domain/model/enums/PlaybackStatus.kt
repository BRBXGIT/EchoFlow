package com.brbx.domain.model.enums

enum class PlaybackStatus {
    Idle, Playing, Stopped,
}

fun PlaybackStatus.isPlaying() = this == PlaybackStatus.Playing

fun PlaybackStatus.isStopped() = this == PlaybackStatus.Stopped

fun PlaybackStatus.isIdle() = this == PlaybackStatus.Idle