package com.brbx.player.model

import kotlin.jvm.JvmInline

sealed interface PlayerIntent {
    data object TogglePlaying : PlayerIntent

    sealed interface Seek : PlayerIntent {
        @JvmInline value class SeekToProgress(val progress: Float) : Seek
        data object SkipToNext : Seek
        data object SkipToPrevious : Seek
    }

    sealed interface Mode : PlayerIntent {
        data object ToggleShuffle : Mode
        data object ToggleRepeat : Mode
    }

    sealed interface TrackAction : PlayerIntent {
        data object ToggleFavorite : TrackAction
    }
}
