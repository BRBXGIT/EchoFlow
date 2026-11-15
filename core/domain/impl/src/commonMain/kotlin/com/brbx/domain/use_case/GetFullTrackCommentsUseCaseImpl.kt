package com.brbx.domain.use_case

import com.brbx.data.repository.TrackCommentsRepository
import com.brbx.domain.model.Comment
import com.brbx.domain.pagination.Paginator

internal class GetFullTrackCommentsUseCaseImpl(
    private val commentsRepository: TrackCommentsRepository,
) : GetFullTrackCommentsUseCase {
    override fun invoke(trackUrn: String): Paginator<Comment> =
        commentsRepository.getFullComments(trackUrn)
}