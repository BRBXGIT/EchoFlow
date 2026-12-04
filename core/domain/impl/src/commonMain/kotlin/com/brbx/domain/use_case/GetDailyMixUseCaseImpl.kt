package com.brbx.domain.use_case

import com.brbx.data.repository.ScUserFeedRepository
import com.brbx.domain.model.common.Track
import com.brbx.domain.pagination.Paginator

internal class GetDailyMixUseCaseImpl(
    private val feedRepository: ScUserFeedRepository,
) : GetDailyMixUseCase {
    private var cached: Paginator<Track>? = null

    override fun invoke(): Paginator<Track> =
        cached ?: feedRepository.getFeedPaginator().also { cached = it }
}