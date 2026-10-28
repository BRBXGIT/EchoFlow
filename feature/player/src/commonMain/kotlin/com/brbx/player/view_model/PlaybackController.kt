package com.brbx.player.view_model

import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.use_case.PausePlaybackUseCase
import com.brbx.domain.use_case.ResumePlaybackUseCase
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.PlayerIntent

internal interface PlaybackController : PlayerIntentDelegate<PlayerIntent.TogglePlaying>

internal class PlaybackControllerImpl(
    override val mviScope: PlayerMviScope,
    private val pausePlaybackUseCase: PausePlaybackUseCase,
    private val resumePlaybackUseCase: ResumePlaybackUseCase,
) : PlaybackController {
    override fun invoke(intent: PlayerIntent.TogglePlaying) = when (state.status) {
        PlaybackStatus.Playing -> pausePlaybackUseCase()
        PlaybackStatus.Stopped -> resumePlaybackUseCase()
        else -> {}
    }
}
