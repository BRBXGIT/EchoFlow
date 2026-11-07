package com.brbx.player.view_model

import com.brbx.mvi_core.helpers.reduce
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.updateControls

internal interface TrackActionController : PlayerIntentDelegate<PlayerIntent.TrackAction>

internal class TrackActionControllerImpl(
    override val mviScope: PlayerMviScope,
) : TrackActionController {

    override fun invoke(intent: PlayerIntent.TrackAction) = when (intent) {
        PlayerIntent.TrackAction.ToggleFavorite -> reduce {
            // TODO: Replace with domain favorite use case when available
            updateControls {
                copy(isFavorite = !isFavorite)
            }
        }
    }
}
