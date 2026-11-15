package com.brbx.domain.use_case

import com.brbx.domain.model.common.RequestResult

fun interface PostCommentForTrackUseCase {
    suspend operator fun invoke(
        trackUrn: String,
        comment: String,
        timestamp: String,
    ): RequestResult<Unit>
}