package com.brbx.player.view_model

import com.brbx.domain.model.comment.Comment
import com.brbx.domain.model.common.onException
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.pagination.PaginationState
import com.brbx.domain.pagination.Paginator
import com.brbx.domain.use_case.GetTrackCommentsUseCase
import com.brbx.domain.use_case.PostCommentForTrackUseCase
import com.brbx.feature_common.model.UiPaginationState
import com.brbx.feature_common.model.toUi
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.CommentsState
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiComment
import com.brbx.player.model.formatDuration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val MinDisplayDuration = 3.seconds
private val MaxDisplayDuration = 5.seconds
private val SeekCommentUpdateInterval = 900.milliseconds

private val MaxCommentLagMs = 7.seconds.inWholeMilliseconds
private val PlaybackLookaheadMs = 1.seconds.inWholeMilliseconds

internal interface CommentsDelegate : PlayerIntentDelegate<PlayerIntent.Comments>

internal class CommentsDelegateImpl(
    override val mviScope: PlayerMviScope,
    private val getCommentsUseCase: GetTrackCommentsUseCase,
    private val postCommentUseCase: PostCommentForTrackUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : CommentsDelegate {

    private lateinit var commentsPaginator: Paginator<Comment>

    private val currentPositionMs: Long
        get() = state.progress.effectivePositionMs

    init {
        observeTrackChanges()
    }

    override fun invoke(intent: PlayerIntent.Comments) {
        when (intent) {
            PlayerIntent.Comments.LoadNext -> loadNextComments()
            PlayerIntent.Comments.ToggleSheetVisibility -> toggleSheet()
            is PlayerIntent.Comments.PostComment -> postComment(intent.comment)
        }
    }

    private fun loadNextComments() = launchAction(dispatcherDefault) {
        commentsPaginator.loadNext()
    }

    private fun postComment(comment: String) = state.currentTrackUrn?.let { urn ->
        reduceComments { copy(hasPostCommentException = false) }
        launchAction(dispatcherDefault) {
            postCommentUseCase(
                trackUrn = urn,
                comment = comment,
                timestamp = state.progress.currentPositionMs
            ) onException {
                reduceComments { copy(hasPostCommentException = true) }
            }
        }
    }

    private fun toggleSheet() = reduceComments { copy(isCommentsSheetVisible = !isCommentsSheetVisible) }

    private fun observeTrackChanges() = launchAction(dispatcherDefault) {
        stateFlowMappedByUrn().collectLatest { trackUrn ->
            resetCommentsState()
            if (trackUrn == null) return@collectLatest

            commentsPaginator = getCommentsUseCase(trackUrn)
            val sortedPaginationFlow = commentsPaginator.state
                .map { it.copy(items = it.items.sortedBy(Comment::timestamp)) }
                .distinctUntilChanged()

            coroutineScope {
                launch { syncPaginationToUi(sortedPaginationFlow) }
                commentsPaginator.loadNext()
                observeCommentsRotation(commentsPaginator, sortedPaginationFlow)
            }
        }
    }

    private suspend fun syncPaginationToUi(flow: Flow<PaginationState<Comment>>) =
        flow.collectLatest { paginationState ->
            reduceComments { copy(pagination = paginationState.toUi()) }
        }

    // =========================================================================
    // Comment rotation
    // =========================================================================

    private suspend fun observeCommentsRotation(
        paginator: Paginator<Comment>,
        sortedPaginationFlow: Flow<PaginationState<Comment>>,
    ) {
        val shownComments = mutableSetOf<Comment>()
        var lastShownTimestamp = 0L
        var lastPositionMs = 0L
        var wasSeeking = false

        suspend fun ensureActiveComment() {
            if (state.comments.activeComment == null || wasSeeking) {
                wasSeeking = false
                val comment = resolveCommentForCurrentPosition(
                    paginator = paginator,
                    minTimestampMs = 0L,
                    shownComments = emptySet(),
                )
                if (comment != null) {
                    lastShownTimestamp = comment.timestamp
                    shownComments.add(comment)
                }
                updateActiveComment(comment)
            }
        }

        combine(
            selectFlow { it.isPlaying },
            selectFlow { it.progress.isSeeking },
            ::Pair,
        ).collectLatest { (isPlaying, isSeeking) ->
            if (isSeeking) {
                wasSeeking = true
                shownComments.clear()
                lastShownTimestamp = 0L
                observeSeekingComment(sortedPaginationFlow)
                return@collectLatest
            }

            ensureActiveComment()
            if (!isPlaying) return@collectLatest

            while (currentCoroutineContext().isActive) {
                delay(randomDisplayDuration())

                val positionMs = currentPositionMs
                if (positionMs < lastPositionMs) {
                    shownComments.clear()
                    lastShownTimestamp = 0L
                }
                lastPositionMs = positionMs

                val comment = resolveCommentForCurrentPosition(
                    paginator = paginator,
                    minTimestampMs = lastShownTimestamp,
                    shownComments = shownComments,
                )

                if (comment != null) {
                    lastShownTimestamp = comment.timestamp
                    shownComments.add(comment)
                    updateActiveComment(comment)
                } else if (lastShownTimestamp > 0L && positionMs - lastShownTimestamp > MaxCommentLagMs) {
                    updateActiveComment(null)
                }
            }
        }
    }

    private suspend fun observeSeekingComment(
        sortedPaginationFlow: Flow<PaginationState<Comment>>,
    ) = combine(
        selectFlow { it.progress.currentSeekingProgressMs }.filterNotNull(),
        sortedPaginationFlow.map { it.items }.distinctUntilChanged(),
        ::Pair,
    )
        .conflate()
        .collect { (seekingPositionMs, comments) ->
            val comment = comments.findClosestComment(positionMs = seekingPositionMs)
            updateActiveComment(comment)
            delay(SeekCommentUpdateInterval)
        }

    private suspend fun resolveCommentForCurrentPosition(
        paginator: Paginator<Comment>,
        minTimestampMs: Long,
        shownComments: Set<Comment>,
    ): Comment? {
        val currentPage = awaitSortedPage(paginator)
        val candidate = currentPage.items.findClosestComment(
            positionMs = currentPositionMs + PlaybackLookaheadMs,
            minTimestampMs = minTimestampMs,
            exclude = shownComments,
        )
        if (candidate != null || currentPage.endReached) return candidate

        paginator.loadNext()

        val updatedPage = awaitSortedPage(paginator)
        return updatedPage.items.findClosestComment(
            positionMs = currentPositionMs + PlaybackLookaheadMs,
            minTimestampMs = minTimestampMs,
            exclude = shownComments,
        )
    }

    private suspend fun awaitSortedPage(paginator: Paginator<Comment>): PaginationState<Comment> {
        val page = paginator.state.first { !it.isLoading }
        return page.copy(items = page.items.sortedBy(Comment::timestamp))
    }

    private fun List<Comment>.findClosestComment(
        positionMs: Long,
        minTimestampMs: Long = 0L,
        exclude: Set<Comment> = emptySet(),
    ): Comment? {
        val closest = lastOrNull { comment ->
            comment.timestamp in minTimestampMs..positionMs && comment !in exclude
        } ?: return null

        val isTooFarBehind = positionMs - closest.timestamp > MaxCommentLagMs
        return if (isTooFarBehind) null else closest
    }

    private fun randomDisplayDuration(): Duration =
        Random.nextLong(
            from = MinDisplayDuration.inWholeMilliseconds,
            until = MaxDisplayDuration.inWholeMilliseconds,
        ).milliseconds

    // =========================================================================
    // State & Mappers
    // =========================================================================

    private fun updateActiveComment(comment: Comment?) {
        val uiComment = comment?.toUiComment()
        if (state.comments.activeComment == uiComment) return
        reduceComments { copy(activeComment = uiComment) }
    }

    private fun resetCommentsState() = reduceComments { CommentsState() }

    private fun PaginationState<Comment>.toUi(): UiPaginationState<UiComment> =
        toUi { it.toUiComment() }

    private fun Comment.toUiComment(): UiComment =
        UiComment(
            body = body,
            timestamp = timestamp.formatDuration(),
            user = user.toUi(),
        )
}
