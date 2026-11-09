package com.brbx.domain.use_case

import com.brbx.domain.model.common.Track
import com.brbx.domain.pagination.Paginator

fun interface GetDailyMixUseCase {
    operator fun invoke(): Paginator<Track>
}