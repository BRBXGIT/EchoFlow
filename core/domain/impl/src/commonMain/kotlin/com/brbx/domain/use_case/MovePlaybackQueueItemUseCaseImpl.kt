package com.brbx.domain.use_case

import com.brbx.data.controller.PlayerController

internal class MovePlaybackQueueItemUseCaseImpl(
    private val playerController: PlayerController,
) : MovePlaybackQueueItemUseCase {
    override fun invoke(fromIndex: Int, toIndex: Int) =
        playerController.moveQueueItem(fromIndex = fromIndex, toIndex = toIndex)
}
