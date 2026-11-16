package com.brbx.player.view_model

import com.brbx.domain.model.comment.Comment
import com.brbx.domain.model.enums.isPlaying
import com.brbx.domain.pagination.PaginationState
import com.brbx.domain.pagination.Paginator
import com.brbx.domain.use_case.GetTrackCommentsUseCase
import com.brbx.feature_common.model.UiPaginationState
import com.brbx.feature_common.model.toUi
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.reduce
import com.brbx.mvi_core.helpers.state
import com.brbx.mvi_core.helpers.stateFlow
import com.brbx.player.model.CommentsState
import com.brbx.player.model.UiComment
import com.brbx.player.model.formatDuration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val ActiveCommentDisplayDuration = 4_000L.milliseconds

internal interface CommentsDelegate : PlayerMviDelegate

internal class CommentsDelegateImpl(
    override val mviScope: PlayerMviScope,
    private val getCommentsUseCase: GetTrackCommentsUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : CommentsDelegate {

    init {
        observeTrackChanges()
    }

    private fun observeTrackChanges() = launchAction(dispatcherDefault) {
        stateFlowMappedByUrn().collectLatest { trackUrn ->
            resetCommentsState()
            if (trackUrn == null) return@collectLatest

            val paginator = getCommentsUseCase(trackUrn)
            paginator.loadNext()

            val sortedPaginationFlow = paginator.state
                .map { state -> state.copy(items = state.items.sortedBy { it.timestamp }) }
                .distinctUntilChanged()

            coroutineScope {
                launch { syncPaginatorStateToUi(sortedPaginationFlow) }
                launch { observePaginationTriggers(paginator, sortedPaginationFlow) }
                launch { syncActiveComment(sortedPaginationFlow) }
            }
        }
    }

    private suspend fun syncPaginatorStateToUi(
        sortedPaginationFlow: Flow<PaginationState<Comment>>,
    ) =
        sortedPaginationFlow.collectLatest { paginationState ->
            reduce {
                updateComments {
                    copy(pagination = paginationState.toUi())
                }
            }
        }

    private suspend fun observePaginationTriggers(
        paginator: Paginator<Comment>,
        sortedPaginationFlow: Flow<PaginationState<Comment>>,
    ) =
        combine(
            stateFlowDistinctMapped { it.progress.currentPositionMs },
            sortedPaginationFlow,
        ) { currentPositionMs, paginationState ->
            currentPositionMs to paginationState
        }.collect { (currentPositionMs, paginationState) ->
            triggerPaginationIfNeeded(
                paginator = paginator,
                paginationState = paginationState,
                currentPositionMs = currentPositionMs,
            )
        }

    private suspend fun syncActiveComment(
        sortedPaginationFlow: Flow<PaginationState<Comment>>,
    ) = coroutineScope {
        val sortedCommentsFlow = sortedPaginationFlow
            .map { it.items }
            .distinctUntilChanged()

        var rotationJob: Job? = null
        var activeComment: Comment? = null
        var lastShownTimestamp: Long = Long.MIN_VALUE
        var lastIsPlaying: Boolean? = null
        var latestComments: List<Comment> = emptyList()

        fun startRotation(initialComment: Comment) {
            rotationJob?.cancel()
            rotationJob = launch(start = CoroutineStart.UNDISPATCHED) {
                var currentToDisplay: Comment? = initialComment

                while (currentToDisplay != null) {
                    activeComment = currentToDisplay
                    lastShownTimestamp = currentToDisplay.timestamp
                    showActiveComment(currentToDisplay)

                    delay(ActiveCommentDisplayDuration)

                    val isStillPlaying = stateFlow.value.currentTrack?.status?.isPlaying() == true
                    if (!isStillPlaying) return@launch

                    val positionAfterDelay = stateFlow.value.progress.currentPositionMs
                    currentToDisplay = latestComments.firstOrNull { comment ->
                        comment.timestamp in (lastShownTimestamp + 1)..positionAfterDelay
                    }
                }

                activeComment = null
                clearActiveComment()
            }
        }

        combine(
            stateFlowDistinctMapped { it.progress.currentPositionMs },
            stateFlowDistinctMapped { it.currentTrack?.status?.isPlaying() == true },
            sortedCommentsFlow,
            ::PlaybackSnapshot,
        ).collect { (currentPositionMs, isPlaying, sortedComments) ->
            latestComments = sortedComments

            val isSeek = state.progress.isSeeking
            val isPlayingChanged = lastIsPlaying != null && isPlaying != lastIsPlaying

            lastIsPlaying = isPlaying

            if (isSeek) {
                rotationJob?.cancel()
                rotationJob = null

                val candidate = sortedComments.lastOrNull { it.timestamp <= currentPositionMs }
                if (candidate == null) {
                    activeComment = null
                    lastShownTimestamp = Long.MIN_VALUE
                    clearActiveComment()
                } else if (isPlaying) {
                    startRotation(candidate)
                } else {
                    activeComment = candidate
                    lastShownTimestamp = candidate.timestamp
                    showActiveComment(candidate)
                }
                return@collect
            }

            if (isPlayingChanged) {
                if (!isPlaying) {
                    rotationJob?.cancel()
                    rotationJob = null
                    return@collect
                } else {
                    val currentActive = activeComment
                    if (currentActive != null) {
                        startRotation(currentActive)
                        return@collect
                    }
                }
            }

            if (rotationJob?.isActive == true) {
                return@collect
            }

            if (!isPlaying) {
                if (activeComment == null && lastShownTimestamp == Long.MIN_VALUE) {
                    val candidate = sortedComments.lastOrNull { it.timestamp <= currentPositionMs }
                    if (candidate != null) {
                        activeComment = candidate
                        lastShownTimestamp = candidate.timestamp
                        showActiveComment(candidate)
                    }
                }
                return@collect
            }

            val candidate = sortedComments.lastOrNull { comment ->
                comment.timestamp in (lastShownTimestamp + 1)..currentPositionMs
            }
            if (candidate != null) {
                startRotation(candidate)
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

    private fun showActiveComment(comment: Comment) {
        val uiComment = comment.toUi()
        if (stateFlow.value.comments.activeComment == uiComment) return
        reduce {
            updateComments { copy(activeComment = uiComment) }
        }
    }

    private fun clearActiveComment() {
        if (stateFlow.value.comments.activeComment == null) return
        reduce {
            updateComments { copy(activeComment = null) }
        }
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

    private data class PlaybackSnapshot(
        val currentPositionMs: Long,
        val isPlaying: Boolean,
        val sortedComments: List<Comment>,
    )
}