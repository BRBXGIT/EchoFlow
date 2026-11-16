package com.brbx.player.view_model

import com.brbx.domain.model.comment.Comment
import com.brbx.domain.model.enums.isPlaying
import com.brbx.domain.pagination.PaginationState
import com.brbx.domain.pagination.Paginator
import com.brbx.domain.use_case.GetTrackCommentsUseCase
import com.brbx.feature_common.model.UiPaginationState
import com.brbx.feature_common.model.toUi
import com.brbx.mvi_core.helpers.bindLatest
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.reduce
import com.brbx.mvi_core.helpers.stateFlow
import com.brbx.player.model.CommentsState
import com.brbx.player.model.UiComment
import com.brbx.player.model.formatDuration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val ActiveCommentDisplayDuration = 4_000L.milliseconds

internal interface CommentsLoader : PlayerMviDelegate

internal class CommentsLoaderImpl(
    override val mviScope: PlayerMviScope,
    private val getCommentsUseCase: GetTrackCommentsUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : CommentsLoader {

    init {
        observeTrackChanges()
    }

    private fun observeTrackChanges() = launchAction(dispatcherDefault) {
        stateFlowMappedByUrn().collectLatest { trackUrn ->
            resetCommentsState()
            if (trackUrn == null) return@collectLatest

            val paginator = getCommentsUseCase(trackUrn)
            paginator.loadNext()

            coroutineScope {
                launch { syncPaginatorStateToUi(paginator) }
                launch { syncActiveComment(paginator) }
            }
        }
    }

    private fun syncPaginatorStateToUi(paginator: Paginator<Comment>) =
        paginator.state bindLatest { paginationState ->
            updateComments {
                copy(pagination = paginationState.toUi())
            }
        }

    private suspend fun syncActiveComment(paginator: Paginator<Comment>) {
        stateFlowDistinctMapped { it.progress.currentPositionMs }
            .collectLatest { currentPositionMs ->
                val paginationState = paginator.state.value
                val sortedComments = paginationState.items

                triggerPaginationIfNeeded(
                    paginator = paginator,
                    paginationState = paginationState,
                    currentPositionMs = currentPositionMs,
                )

                val candidate = sortedComments
                    .filter { it.timestamp <= currentPositionMs }
                    .maxByOrNull { it.timestamp }

                if (candidate == null) {
                    clearActiveComment()
                    return@collectLatest
                }

                val isTrackPlaying = stateFlow.value.currentTrack?.status?.isPlaying() == true
                if (!isTrackPlaying) {
                    showActiveComment(candidate)
                    return@collectLatest
                }

                showActiveComment(candidate)
                delay(ActiveCommentDisplayDuration)

                val positionAfterDelay = stateFlow.value.progress.currentPositionMs
                val next = paginator.state.value.items
                    .filter { it.timestamp <= positionAfterDelay && it.timestamp > candidate.timestamp }
                    .minByOrNull { it.timestamp }

                if (next != null) {
                    showActiveComment(next)
                } else {
                    clearActiveComment()
                }
            }
    }

    private suspend fun triggerPaginationIfNeeded(
        paginator: Paginator<Comment>,
        paginationState: PaginationState<Comment>,
        currentPositionMs: Long,
    ) {
        if (paginationState.endReached || paginationState.isLoading) return

        val lastCommentTimestamp = paginationState.items.lastOrNull()?.timestamp ?: return
        if (currentPositionMs >= lastCommentTimestamp) {
            paginator.loadNext()
        }
    }

    private fun showActiveComment(comment: Comment) = reduce {
        updateComments { copy(activeComment = comment.toUi()) }
    }

    private fun clearActiveComment() = reduce {
        updateComments { copy(activeComment = null) }
    }

    private fun resetCommentsState() = reduce {
        copy(comments = CommentsState())
    }

    private fun PaginationState<Comment>.toUi(): UiPaginationState<UiComment> =
        toUi { it.toUi() }

    private fun Comment.toUi(): UiComment =
        UiComment(
            body = body,
            timestamp = timestamp.formatDuration(),
            user = user.toUi(),
        )
}