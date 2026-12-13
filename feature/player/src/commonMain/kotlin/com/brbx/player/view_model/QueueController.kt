package com.brbx.player.view_model

import com.brbx.domain.use_case.MovePlaybackQueueItemUseCase
import com.brbx.player.model.PlayerIntent

internal interface QueueController : PlayerIntentDelegate<PlayerIntent.MoveTrack>

internal class QueueControllerImpl(
    override val mviScope: PlayerMviScope,
    private val movePlaybackQueueItemUseCase: MovePlaybackQueueItemUseCase,
) : QueueController {
    override fun invoke(intent: PlayerIntent.MoveTrack) =
        movePlaybackQueueItemUseCase(
            fromIndex = intent.fromIndex,
            toIndex = intent.toIndex,
        )
}
