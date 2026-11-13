package com.brbx.player.view_model

import com.brbx.domain.use_case.ToggleRepeatModeUseCase
import com.brbx.domain.use_case.ToggleShuffleModeUseCase
import com.brbx.player.model.PlayerIntent

internal interface PlayerModeController : PlayerIntentDelegate<PlayerIntent.Mode>

internal class PlayerModeControllerImpl(
    override val mviScope: PlayerMviScope,
    private val toggleRepeatModeUseCase: ToggleRepeatModeUseCase,
    private val toggleShuffleModeUseCase: ToggleShuffleModeUseCase,
) : PlayerModeController {
    override fun invoke(intent: PlayerIntent.Mode) = when (intent) {
        PlayerIntent.Mode.ToggleShuffle -> toggleShuffleModeUseCase()
        PlayerIntent.Mode.ToggleRepeat -> toggleRepeatModeUseCase()
    }
}
