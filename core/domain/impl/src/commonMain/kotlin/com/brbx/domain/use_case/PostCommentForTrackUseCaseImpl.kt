package com.brbx.domain.use_case

import com.brbx.data.repository.TrackCommentsRepository
import com.brbx.domain.model.comment.PostCommentAction
import com.brbx.domain.model.common.RequestResult

internal class PostCommentForTrackUseCaseImpl(
    private val commentsRepository: TrackCommentsRepository,
) : PostCommentForTrackUseCase {
    override suspend fun invoke(
        trackUrn: String,
        comment: String,
        timestamp: String,
    ): RequestResult<Unit> =
        commentsRepository.postComment(trackUrn, PostCommentAction(comment, timestamp))
}