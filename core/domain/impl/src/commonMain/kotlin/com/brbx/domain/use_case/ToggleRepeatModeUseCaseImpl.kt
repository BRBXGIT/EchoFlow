package com.brbx.domain.use_case

import com.brbx.data.controller.PlayerController

internal class ToggleRepeatModeUseCaseImpl(
    private val controller: PlayerController,
) : ToggleRepeatModeUseCase {
    override fun invoke() = controller.toggleRepeatMode()
}