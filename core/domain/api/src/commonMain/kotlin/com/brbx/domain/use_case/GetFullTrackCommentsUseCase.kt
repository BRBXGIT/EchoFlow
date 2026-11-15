package com.brbx.domain.use_case

import com.brbx.domain.model.Comment
import com.brbx.domain.pagination.Paginator

fun interface GetFullTrackCommentsUseCase {
    operator fun invoke(trackUrn: String): Paginator<Comment>
}