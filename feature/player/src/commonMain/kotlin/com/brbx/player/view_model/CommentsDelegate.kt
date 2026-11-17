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
import kotlin.time.Duration.Companion.seconds

// How long each comment is shown before the rotation picks the next one.
private val CommentDisplayDuration = 4.seconds

// Half-width of the lookup window around the playhead (ms).
// A comment at timestamp T is "near" position P when T in [P - Jitter, P].
private const val CommentJitterMs = 3_000L

internal interface CommentsDelegate : PlayerMviDelegate

// TODO Review
internal class CommentsDelegateImpl(
    override val mviScope: PlayerMviScope,
    private val getCommentsUseCase: GetTrackCommentsUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : CommentsDelegate {

    init {
        observeTrackChanges()
    }

    // =========================================================================
    // Track lifecycle
    // =========================================================================

    private fun observeTrackChanges() = launchAction(dispatcherDefault) {
        stateFlowMappedByUrn().collectLatest { trackUrn ->
            resetCommentsState()
            if (trackUrn == null) return@collectLatest

            val paginator = getCommentsUseCase(trackUrn)
            paginator.loadNext()

            // Sort once at the boundary so all downstream consumers receive sorted items.
            val sortedPaginationFlow: Flow<PaginationState<Comment>> = paginator.state
                .map { it.copy(items = it.items.sortedBy(Comment::timestamp)) }
                .distinctUntilChanged()

            coroutineScope {
                launch { syncPaginationToUi(sortedPaginationFlow) }
                // Pagination trigger and comment rotation run in independent coroutines.
                // FlowPaginator.load() is guarded by isLoading/isRefreshing checks,
                // so a concurrent BottomSheet loadNext() call is safe — it becomes a no-op.
                launch { observeAutoPageLoad(paginator, sortedPaginationFlow) }
                launch { driveCommentRotation(sortedPaginationFlow) }
            }
        }
    }

    // =========================================================================
    // Pagination → UI state sync
    // =========================================================================

    private suspend fun syncPaginationToUi(flow: Flow<PaginationState<Comment>>) =
        flow.collectLatest { paginationState ->
            reduce { updateComments { copy(pagination = paginationState.toUi()) } }
        }

    /**
     * Automatically loads the next page when the playhead reaches
     * the last known comment timestamp.
     *
     * Concurrency: [Paginator.loadNext] is a suspend fun guarded internally
     * by isLoading / isRefreshing inside [FlowPaginator], so calling it
     * concurrently with the BottomSheet is safe — the duplicate becomes a no-op.
     */
    private suspend fun observeAutoPageLoad(
        paginator: Paginator<Comment>,
        sortedPaginationFlow: Flow<PaginationState<Comment>>,
    ) = combine(
        stateFlowDistinctMapped { it.progress.currentPositionMs },
        sortedPaginationFlow,
    ) { positionMs, page -> positionMs to page }
        .collect { (positionMs, page) ->
            if (page.endReached || page.isLoading) return@collect
            val lastTimestamp = page.items.lastOrNull()?.timestamp ?: return@collect
            if (positionMs >= lastTimestamp) paginator.loadNext()
        }

    // =========================================================================
    // Comment rotation
    // =========================================================================

    /**
     * Drives "now-playing" comment display using SoundCloud-style timing:
     *
     * - **While playing**: every [CommentDisplayDuration] show the comment whose
     *   timestamp is closest to the current playhead (within [CommentJitterMs]).
     * - **On seek**: snap immediately to the comment at the new position.
     * - **On pause/resume**: stop/restart the rotation timer.
     */
    private suspend fun driveCommentRotation(
        sortedPaginationFlow: Flow<PaginationState<Comment>>,
    ) = coroutineScope {
        val sortedCommentsFlow = sortedPaginationFlow
            .map { it.items }
            .distinctUntilChanged()

        // All mutable state is local to this coroutine — no cross-coroutine sharing.
        var rotationJob: Job? = null
        var lastShownTimestamp: Long = Long.MIN_VALUE
        var lastIsPlaying: Boolean? = null
        var latestComments: List<Comment> = emptyList()

        /** Comment near the playhead in the jitter window [positionMs - Jitter, positionMs]. */
        fun findCommentAt(positionMs: Long): Comment? =
            latestComments.lastOrNull { it.timestamp in (positionMs - CommentJitterMs)..positionMs }

        /** Next sequential comment after [afterMs] up to [positionMs]. */
        fun findNextComment(afterMs: Long, positionMs: Long): Comment? =
            latestComments.firstOrNull { it.timestamp in (afterMs + 1)..positionMs }

        fun startRotation(seed: Comment) {
            rotationJob?.cancel()
            rotationJob = launch(start = CoroutineStart.UNDISPATCHED) {
                var next: Comment? = seed
                while (next != null) {
                    lastShownTimestamp = next.timestamp
                    showActiveComment(next)

                    delay(CommentDisplayDuration)

                    val playerState = stateFlow.value
                    if (playerState.currentTrack?.status?.isPlaying() != true) return@launch

                    val positionMs = playerState.progress.currentPositionMs
                    next = findNextComment(afterMs = lastShownTimestamp, positionMs = positionMs)
                        ?: findCommentAt(positionMs)
                }
                clearActiveComment()
            }
        }

        combine(
            stateFlowDistinctMapped { it.progress.currentPositionMs },
            stateFlowDistinctMapped { it.currentTrack?.status?.isPlaying() == true },
            stateFlowDistinctMapped { it.progress.isSeeking },
            sortedCommentsFlow,
            ::CommentSnapshot,
        ).collect { (positionMs, isPlaying, isSeeking, comments) ->
            latestComments = comments
            val isPlayingChanged = lastIsPlaying != null && isPlaying != lastIsPlaying
            lastIsPlaying = isPlaying

            when {
                // ── Seek ─────────────────────────────────────────────────────
                isSeeking -> {
                    rotationJob?.cancel()
                    rotationJob = null
                    lastShownTimestamp = Long.MIN_VALUE

                    val candidate = findCommentAt(positionMs)
                    when {
                        candidate == null -> clearActiveComment()
                        isPlaying -> startRotation(candidate)
                        else -> {
                            lastShownTimestamp = candidate.timestamp
                            showActiveComment(candidate)
                        }
                    }
                }

                // ── Paused ───────────────────────────────────────────────────
                isPlayingChanged && !isPlaying -> {
                    rotationJob?.cancel()
                    rotationJob = null
                }

                // ── Resumed ──────────────────────────────────────────────────
                isPlayingChanged && isPlaying -> {
                    val candidate = findCommentAt(positionMs)
                        ?: findNextComment(afterMs = lastShownTimestamp, positionMs = positionMs)
                    if (candidate != null) startRotation(candidate)
                }

                // ── Rotation already running — nothing to do ─────────────────
                rotationJob?.isActive == true -> Unit

                // ── Paused, first comment not yet shown ──────────────────────
                !isPlaying && lastShownTimestamp == Long.MIN_VALUE -> {
                    val candidate = findCommentAt(positionMs)
                    if (candidate != null) {
                        lastShownTimestamp = candidate.timestamp
                        showActiveComment(candidate)
                    }
                }

                // ── Playing, kick off rotation ───────────────────────────────
                isPlaying -> {
                    val candidate = findNextComment(afterMs = lastShownTimestamp, positionMs = positionMs)
                        ?: findCommentAt(positionMs)
                    if (candidate != null) startRotation(candidate)
                }
            }
        }
    }

    // =========================================================================
    // State helpers
    // =========================================================================

    private fun showActiveComment(comment: Comment) {
        val uiComment = comment.toUiComment()
        if (stateFlow.value.comments.activeComment == uiComment) return
        reduce { updateComments { copy(activeComment = uiComment) } }
    }

    private fun clearActiveComment() {
        if (stateFlow.value.comments.activeComment == null) return
        reduce { updateComments { copy(activeComment = null) } }
    }

    private fun resetCommentsState() = reduce { copy(comments = CommentsState()) }

    // =========================================================================
    // Mappers
    // =========================================================================

    private fun PaginationState<Comment>.toUi(): UiPaginationState<UiComment> =
        toUi { it.toUiComment() }

    private fun Comment.toUiComment(): UiComment =
        UiComment(
            body = body,
            timestamp = timestamp.formatDuration(),
            user = user.toUi(),
        )

    private data class CommentSnapshot(
        val currentPositionMs: Long,
        val isPlaying: Boolean,
        val isSeeking: Boolean,
        val sortedComments: List<Comment>,
    )
}
