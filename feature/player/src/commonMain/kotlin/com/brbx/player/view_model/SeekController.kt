package com.brbx.player.view_model

import com.brbx.domain.use_case.SeekToPositionUseCase
import com.brbx.domain.use_case.SkipToNextTrackUseCase
import com.brbx.domain.use_case.SkipToPreviousTrackUseCase
import com.brbx.mvi_core.helpers.reduce
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.formatDuration

internal interface SeekController : PlayerIntentDelegate<PlayerIntent.Seek>

internal class SeekControllerImpl(
    override val mviScope: PlayerMviScope,
    private val seekToPositionUseCase: SeekToPositionUseCase,
    private val skipToNextTrackUseCase: SkipToNextTrackUseCase,
    private val skipToPreviousTrackUseCase: SkipToPreviousTrackUseCase,
) : SeekController {

    private var lastTargetPositionMs: Long? = null

    override fun invoke(intent: PlayerIntent.Seek) = when (intent) {
        is PlayerIntent.Seek.UpdateSeekingProgress -> updateSeekingProgress(intent.progress)
        PlayerIntent.Seek.FinishSeeking -> turnOffSeeking()
        PlayerIntent.Seek.SkipToNext -> skipToNextTrackUseCase()
        PlayerIntent.Seek.SkipToPrevious -> skipToPreviousTrackUseCase()
    }

    private fun updateSeekingProgress(progress: Float) {
        val durationMs = state.progress.durationMs
        if (durationMs <= 0L) return

        val coercedProgress = progress.coerceIn(0f, 1f)
        val targetPositionMs = (coercedProgress * durationMs).toLong()
        lastTargetPositionMs = targetPositionMs

        reduce {
            updateProgress {
                copy(
                    isSeeking = true,
                    currentSeekingProgressMs = targetPositionMs,
                    progressFraction = coercedProgress,
                    currentTimeFormatted = targetPositionMs.formatDuration(),
                )
            }
        }
    }

    private fun turnOffSeeking() {
        val targetPositionMs = state.progress.currentSeekingProgressMs ?: lastTargetPositionMs
        lastTargetPositionMs = null

        if (targetPositionMs != null) {
            seekToPositionUseCase(targetPositionMs)
        }

        reduce {
            updateProgress {
                copy(
                    isSeeking = false,
                    currentSeekingProgressMs = null,
                    currentPositionMs = targetPositionMs ?: currentPositionMs,
                )
            }
        }
    }
}