package com.brbx.player.model

sealed interface PlayerIntent {
    data object TogglePlaying : PlayerIntent

    sealed interface Seek : PlayerIntent {
        @JvmInline value class SeekTo(val positionMs: Long) : Seek
        data object SkipToNext : Seek
        data object SkipToPrevious : Seek
    }
}