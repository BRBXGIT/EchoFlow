package com.brbx.player.model

import kotlin.jvm.JvmInline

sealed interface PlayerIntent {
    data object TogglePlayback : PlayerIntent

    data class MoveTrack(val fromIndex: Int, val toIndex: Int) : PlayerIntent

    sealed interface Comments : PlayerIntent {
        @JvmInline value class PostComment(val comment: String) : Comments
        data object LoadNext : Comments
        data object ToggleSheetVisibility : Comments
    }

    sealed interface Seek : PlayerIntent {
        data object FinishSeeking : Seek
        @JvmInline value class UpdateSeekingProgress(val progress: SeekWith) : Seek
        data object SkipToNext : Seek
        data object SkipToPrevious : Seek
    }

    sealed interface Controls : PlayerIntent {
        data object ToggleShuffle : Controls
        data object ToggleRepeat : Controls
        data object ToggleLike : Controls
    }

    sealed interface Lyrics : PlayerIntent {
        data object ToggleSheetVisibility : Lyrics
        data object RetryLoad : Lyrics
    }
}

sealed interface SeekWith {
    @JvmInline value class Timestamp(val time: String) : SeekWith

    @JvmInline value class PositionMs(val positionMs: Long) : SeekWith

    @JvmInline value class Progress(val progress: Float) : SeekWith
}