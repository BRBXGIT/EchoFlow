package com.brbx.domain.use_case

import com.brbx.data.controller.PlayerController
import com.brbx.domain.model.enums.PlaybackStatus

internal class TogglePlaybackUseCaseImpl(
    private val playerController: PlayerController,
) : TogglePlaybackUseCase {
    override fun invoke() =
        when (playerController.playerState.value.currentTrack?.status) {
            PlaybackStatus.Playing -> playerController.pause()
            PlaybackStatus.Stopped -> playerController.resume()
            else -> {}
        }
}