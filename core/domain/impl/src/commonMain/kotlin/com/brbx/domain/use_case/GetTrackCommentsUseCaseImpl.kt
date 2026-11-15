package com.brbx.domain.use_case

import com.brbx.data.repository.TrackCommentsRepository
import com.brbx.domain.model.comment.Comment
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.pagination.Paginator

internal class GetTrackCommentsUseCaseImpl(
    private val commentsRepository: TrackCommentsRepository,
) : GetTrackCommentsUseCase {
    override suspend fun invoke(trackUrn: String): Paginator<Comment> =
        commentsRepository.getComments(trackUrn)
}