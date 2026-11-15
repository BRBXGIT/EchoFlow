package com.brbx.domain.use_case

import com.brbx.data.repository.TrackCommentsRepository
import com.brbx.domain.model.Comment
import com.brbx.domain.model.common.RequestResult

internal class GetLatestTrackCommentsUseCaseImpl(
    private val commentsRepository: TrackCommentsRepository,
) : GetLatestTrackCommentsUseCase {
    override suspend fun invoke(trackUrn: String): RequestResult<List<Comment>> =
        commentsRepository.getLatestComments(trackUrn)
}