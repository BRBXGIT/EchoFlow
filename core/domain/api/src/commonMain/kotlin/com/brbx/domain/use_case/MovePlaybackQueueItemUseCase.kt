package com.brbx.domain.use_case

fun interface MovePlaybackQueueItemUseCase {
    operator fun invoke(fromIndex: Int, toIndex: Int)
}
