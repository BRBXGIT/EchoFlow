package com.brbx.domain.use_case

import com.brbx.domain.model.Comment
import com.brbx.domain.model.common.RequestResult

fun interface GetLatestTrackCommentsUseCase {
    suspend operator fun invoke(trackUrn: String): RequestResult<List<Comment>>
}