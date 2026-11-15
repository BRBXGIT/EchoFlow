package com.brbx.player.view_model

import com.brbx.domain.use_case.TogglePlaybackUseCase
import com.brbx.player.model.PlayerIntent

internal interface PlaybackController : PlayerIntentDelegate<PlayerIntent.TogglePlayback>

internal class PlaybackControllerImpl(
    override val mviScope: PlayerMviScope,
    private val togglePlaybackUseCase: TogglePlaybackUseCase,
) : PlaybackController {
    override fun invoke(intent: PlayerIntent.TogglePlayback) = togglePlaybackUseCase()
}