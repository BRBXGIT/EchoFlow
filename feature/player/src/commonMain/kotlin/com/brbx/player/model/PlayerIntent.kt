package com.brbx.player.model

import kotlin.jvm.JvmInline

sealed interface PlayerIntent {
    data object TogglePlaying : PlayerIntent

    sealed interface Seek : PlayerIntent {
        @JvmInline value class SeekToProgress(val progress: Float) : Seek
        data object SkipToNext : Seek
        data object SkipToPrevious : Seek
    }

    sealed interface Controls : PlayerIntent {
        data object ToggleShuffle : Controls
        data object ToggleRepeat : Controls
        data object ToggleLike : Controls
    }

    sealed interface Comment : PlayerIntent
}
