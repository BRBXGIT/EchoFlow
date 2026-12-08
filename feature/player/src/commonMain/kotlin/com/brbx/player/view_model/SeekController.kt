package com.brbx.player.view_model

import com.brbx.domain.use_case.SeekToPositionUseCase
import com.brbx.domain.use_case.SkipToNextTrackUseCase
import com.brbx.domain.use_case.SkipToPreviousTrackUseCase
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.SeekWith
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
        is PlayerIntent.Seek.UpdateSeekingProgress -> handleSeek(intent.progress)
        PlayerIntent.Seek.FinishSeeking -> finishSeeking()
        PlayerIntent.Seek.SkipToNext -> skipToNextTrackUseCase()
        PlayerIntent.Seek.SkipToPrevious -> skipToPreviousTrackUseCase()
    }

    private fun handleSeek(seekWith: SeekWith) {
        val durationMs = state.progress.durationMs
        if (durationMs <= 0L) return

        when (seekWith) {
            is SeekWith.Progress -> {
                val fraction = seekWith.progress.coerceIn(0f, 1f)
                applySeek(
                    targetPositionMs = (fraction * durationMs).toLong(),
                    durationMs = durationMs,
                    isSeeking = true,
                    fractionOverride = fraction,
                )
            }
            is SeekWith.Timestamp -> {
                val targetPositionMs = seekWith.time.parseDurationToMs() ?: return
                applySeek(
                    targetPositionMs = targetPositionMs,
                    durationMs = durationMs,
                    isSeeking = false,
                )
            }
            is SeekWith.PositionMs -> {
                applySeek(
                    targetPositionMs = seekWith.positionMs,
                    durationMs = durationMs,
                    isSeeking = false,
                )
            }
        }
    }

    private fun finishSeeking() {
        val targetPositionMs = state.progress.currentSeekingProgressMs ?: lastTargetPositionMs
        val durationMs = state.progress.durationMs

        if (targetPositionMs != null && durationMs > 0L) {
            applySeek(
                targetPositionMs = targetPositionMs,
                durationMs = durationMs,
                isSeeking = false,
            )
        } else {
            lastTargetPositionMs = null
            reduceProgress {
                copy(
                    isSeeking = false,
                    currentSeekingProgressMs = null,
                )
            }
        }
    }

    private fun applySeek(
        targetPositionMs: Long,
        durationMs: Long,
        isSeeking: Boolean,
        fractionOverride: Float? = null,
    ) {
        val coercedPositionMs = targetPositionMs.coerceIn(0L, durationMs)
        val fraction = fractionOverride
            ?: (coercedPositionMs.toFloat() / durationMs).coerceIn(0f, 1f)

        if (isSeeking) {
            lastTargetPositionMs = coercedPositionMs
        } else {
            lastTargetPositionMs = null
            seekToPositionUseCase(coercedPositionMs)
        }

        reduceProgress {
            copy(
                isSeeking = isSeeking,
                currentSeekingProgressMs = coercedPositionMs.takeIf { isSeeking },
                currentPositionMs = if (isSeeking) currentPositionMs else coercedPositionMs,
                progressFraction = fraction,
                currentTimeFormatted = coercedPositionMs.formatDuration(),
            )
        }
    }
}

private fun String.parseDurationToMs(): Long? {
    val parts = trim().split(':')
    if (parts.size !in 2..3) return null

    var totalSeconds = 0L
    for (i in parts.indices) {
        val value = parts[i].toLongOrNull() ?: return null
        val isHours = parts.size == 3 && i == 0
        if (value < 0L || (!isHours && value >= 60L)) return null
        totalSeconds = totalSeconds * 60L + value
    }
    return totalSeconds * 1000L
}