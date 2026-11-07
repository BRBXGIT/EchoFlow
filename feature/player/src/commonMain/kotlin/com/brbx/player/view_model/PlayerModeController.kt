package com.brbx.player.view_model

import com.brbx.mvi_core.helpers.reduce
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.updateControls

internal interface PlayerModeController : PlayerIntentDelegate<PlayerIntent.Mode>

internal class PlayerModeControllerImpl(
    override val mviScope: PlayerMviScope,
) : PlayerModeController {

    override fun invoke(intent: PlayerIntent.Mode) = when (intent) {
        PlayerIntent.Mode.ToggleShuffle -> reduce {
            updateControls {
                copy(isShuffleEnabled = !isShuffleEnabled)
            }
        }
        PlayerIntent.Mode.ToggleRepeat -> reduce {
            updateControls {
                copy(isRepeatEnabled = !isRepeatEnabled)
            }
        }
    }
}
