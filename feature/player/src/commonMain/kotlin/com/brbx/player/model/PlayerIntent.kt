package com.brbx.player.model

import kotlin.jvm.JvmInline

sealed interface PlayerIntent {
    data object TogglePlayback : PlayerIntent

    sealed interface Comments : PlayerIntent {
        @JvmInline value class PostComment(val comment: String) : Comments
        data object LoadNext : Comments
        data object ToggleSheetVisibility : Comments
    }

    sealed interface Seek : PlayerIntent {
        data object FinishSeeking : Seek
        @JvmInline value class UpdateSeekingProgress(val progress: Float) : Seek
        data object SkipToNext : Seek
        data object SkipToPrevious : Seek
    }

    sealed interface Controls : PlayerIntent {
        data object ToggleShuffle : Controls
        data object ToggleRepeat : Controls
        data object ToggleLike : Controls
    }
}
