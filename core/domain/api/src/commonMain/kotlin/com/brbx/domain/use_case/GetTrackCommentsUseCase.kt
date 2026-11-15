package com.brbx.domain.use_case

import com.brbx.domain.model.comment.Comment
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.pagination.Paginator

fun interface GetTrackCommentsUseCase {
    suspend operator fun invoke(trackUrn: String): Paginator<Comment>
}