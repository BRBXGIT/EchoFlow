package com.brbx.player.view_model

import com.brbx.domain.model.common.onException
import com.brbx.domain.use_case.ToggleRepeatModeUseCase
import com.brbx.domain.use_case.ToggleShuffleModeUseCase
import com.brbx.domain.use_case.ToggleTrackLikeUseCase
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.reduce
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.LikeState
import com.brbx.player.model.PlayerIntent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

internal interface ControlsController : PlayerIntentDelegate<PlayerIntent.Controls>

internal class ControlsControllerImpl(
    override val mviScope: PlayerMviScope,
    private val toggleRepeatModeUseCase: ToggleRepeatModeUseCase,
    private val toggleShuffleModeUseCase: ToggleShuffleModeUseCase,
    private val toggleTrackLikeUseCase: ToggleTrackLikeUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : ControlsController {
    override fun invoke(intent: PlayerIntent.Controls) = when (intent) {
        PlayerIntent.Controls.ToggleShuffle -> toggleShuffleModeUseCase()
        PlayerIntent.Controls.ToggleRepeat -> toggleRepeatModeUseCase()
        PlayerIntent.Controls.ToggleLike -> toggleLike()
    }

    private fun toggleLike() {
        if (state.controls.likeState == LikeState.Loading) return
        state.currentTrack?.let { track ->
            reduce { updateControls { copy(likeState = LikeState.Loading) } }
            launchAction(dispatcherDefault) {
                delay(likeAnimDelay)
                toggleTrackLikeUseCase(track.urn) onException {
                    reduce { updateControls { copy(likeState = LikeState.Exception) } }
                }
            }
        }
    }

    private val likeAnimDelay = 2_000.milliseconds // Just for showing user that something work
}
