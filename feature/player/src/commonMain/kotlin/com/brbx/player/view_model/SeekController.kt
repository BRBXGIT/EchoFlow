package com.brbx.player.view_model

import com.brbx.domain.use_case.SeekToPositionUseCase
import com.brbx.domain.use_case.SkipToNextTrackUseCase
import com.brbx.domain.use_case.SkipToPreviousTrackUseCase
import com.brbx.mvi_core.helpers.reduce
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.PlayerIntent

internal interface SeekController : PlayerIntentDelegate<PlayerIntent.Seek>

internal class SeekControllerImpl(
    override val mviScope: PlayerMviScope,
    private val seekToPositionUseCase: SeekToPositionUseCase,
    private val skipToNextTrackUseCase: SkipToNextTrackUseCase,
    private val skipToPreviousTrackUseCase: SkipToPreviousTrackUseCase,
) : SeekController {

    override fun invoke(intent: PlayerIntent.Seek) = when (intent) {
        is PlayerIntent.Seek.SeekToProgress -> seekToProgress(intent.progress)
        PlayerIntent.Seek.SkipToNext -> skipToNextTrackUseCase()
        PlayerIntent.Seek.SkipToPrevious -> skipToPreviousTrackUseCase()
        PlayerIntent.Seek.TurnOnSeeking -> turnOnSeeking()
    }

    private fun seekToProgress(progress: Float) {
        val durationMs = state.progress.durationMs
        if (durationMs <= 0L) return

        val targetPositionMs = (progress.coerceIn(0f, 1f) * durationMs).toLong()
        seekToPositionUseCase(targetPositionMs)
        reduce { copy(progress = this.progress.copy(isSeeking = false)) }
    }

    private fun turnOnSeeking() {
        if (!state.progress.isSeeking) {
            reduce { copy(progress = progress.copy(isSeeking = true)) }
        }
    }
}
