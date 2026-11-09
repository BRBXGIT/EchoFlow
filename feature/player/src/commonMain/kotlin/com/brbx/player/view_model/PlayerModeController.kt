package com.brbx.player.view_model

import com.brbx.domain.use_case.ToggleRepeatModeUseCase
import com.brbx.mvi_core.helpers.reduce
import com.brbx.player.model.PlayerIntent

internal interface PlayerModeController : PlayerIntentDelegate<PlayerIntent.Mode>

internal class PlayerModeControllerImpl(
    override val mviScope: PlayerMviScope,
    private val toggleRepeatModeUseCase: ToggleRepeatModeUseCase,
) : PlayerModeController {

    override fun invoke(intent: PlayerIntent.Mode) = when (intent) {
        PlayerIntent.Mode.ToggleShuffle -> reduce {
            updateControls {
                copy(isShuffleEnabled = !isShuffleEnabled)
            }
        }
        PlayerIntent.Mode.ToggleRepeat -> toggleRepeatModeUseCase()
    }
}
