package com.brbx.domain.use_case

import com.brbx.data.controller.PlayerController

internal class ToggleShuffleModeUseCaseImpl(
    private val controller: PlayerController,
) : ToggleShuffleModeUseCase {
    override fun invoke() = controller.toggleShuffleMode()
}