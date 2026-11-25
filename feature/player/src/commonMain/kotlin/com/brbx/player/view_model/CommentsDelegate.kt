package com.brbx.player.view_model

import com.brbx.domain.model.comment.Comment
import com.brbx.domain.model.common.User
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
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList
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

    // =========================================================================
    // Intent Handlers
    // =========================================================================

    private fun loadNextComments() = launchAction(dispatcherDefault) {
        commentsPaginator.loadNext()
    }

    private fun toggleSheet() =
        reduceComments { copy(isCommentsSheetVisible = !isCommentsSheetVisible) }

    private fun postComment(comment: String) = state.currentTrackUrn?.let { urn ->
        reduceComments { copy(hasPostCommentException = false) }
        launchAction(dispatcherDefault) {
            postCommentUseCase(
                trackUrn = urn,
                comment = comment,
                timestamp = state.progress.currentPositionMs,
            ) onException {
                reduceComments { copy(hasPostCommentException = true) }
            } onSuccess {
                commentsPaginator.refresh()
            }
        }
    }

    // =========================================================================
    // Track Change Observer
    // =========================================================================

    private fun observeTrackChanges() = launchAction(dispatcherDefault) {
        stateFlowMappedByUrn().collectLatest { trackUrn ->
            resetCommentsState()
            if (trackUrn == null) return@collectLatest

            commentsPaginator = getCommentsUseCase(trackUrn)

            val positionSortedFlow = commentsPaginator.state
                .map { it.copy(items = it.items.sortedBy(Comment::timestamp)) }
                .distinctUntilChanged()

            coroutineScope {
                launch { syncPaginationToUi(commentsPaginator.state) }
                commentsPaginator.loadNext()
                observeCommentsRotation(commentsPaginator, positionSortedFlow)
            }
        }
    }

    private suspend fun syncPaginationToUi(flow: Flow<PaginationState<Comment>>) =
        flow.collectLatest { paginationState ->
            reduceComments { copy(pagination = paginationState.toThreadedUi()) }
        }

    // =========================================================================
    // Comment Rotation (Artwork overlay during playback)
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

                when {
                    comment != null -> {
                        lastShownTimestamp = comment.timestamp
                        shownComments.add(comment)
                        updateActiveComment(comment)
                    }
                    lastShownTimestamp > 0L && positionMs - lastShownTimestamp > MaxCommentLagMs ->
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
        return if (positionMs - closest.timestamp > MaxCommentLagMs) null else closest
    }

    private fun randomDisplayDuration(): Duration =
        Random.nextLong(
            from = MinDisplayDuration.inWholeMilliseconds,
            until = MaxDisplayDuration.inWholeMilliseconds,
        ).milliseconds

    // =========================================================================
    // State Helpers
    // =========================================================================

    private fun updateActiveComment(comment: Comment?) {
        val uiComment = comment?.toUi()
        if (state.comments.activeComment == uiComment) return
        reduceComments { copy(activeComment = uiComment) }
    }

    private fun resetCommentsState() = reduceComments { CommentsState() }

    // =========================================================================
    // Threaded Comment Mapping
    // =========================================================================

    private fun PaginationState<Comment>.toThreadedUi(): UiPaginationState<UiComment> =
        UiPaginationState(
            items = items.toThreadedUiComments(),
            exception = exception,
            isLoading = isLoading,
            isRefreshing = isRefreshing,
            endReached = endReached,
        )

    /**
     * Groups a flat API comment list into a clean 2-level threaded structure.
     *
     * In SoundCloud API:
     * - Replies always start with an "@mention".
     * - Replies inherit the exact track [Comment.timestamp] of the comment they reply to.
     * - SoundCloud returns replies immediately following the parent comment or previous replies in that thread.
     *
     * When linking each reply to its parent:
     * 1. Direct author match: searches backward for a preceding comment whose author matches the mention.
     *    Prioritizes comments sharing the exact same track audio timestamp.
     * 2. Sibling fallback: searches backward for an earlier reply to the same mention (e.g. multiple users
     *    replying to an author whose original comment was deleted).
     * 3. Track timestamp & Contiguity fallback: if the immediately preceding comment has the exact same
     *    track timestamp, they belong to the same conversation thread (fixes cases where a user renamed their
     *    handle or participants replied to each other inside the thread).
     */
    private fun List<Comment>.toThreadedUiComments(): ImmutableList<UiComment> {
        val rawUi = map { it.toUi() }
        val parentMap = buildParentMap(comments = this)
        return buildThreadedList(comments = rawUi, parentMap = parentMap)
    }

    private fun buildParentMap(comments: List<Comment>): Map<String, String> {
        val parentMap = mutableMapOf<String, String>()

        for (i in comments.indices) {
            val comment = comments[i]
            val mention = comment.body.extractMention() ?: continue

            val parentUrn = findParentUrn(
                comments = comments,
                currentIndex = i,
                mention = mention,
            ) ?: continue

            if (!isCycle(childUrn = comment.urn, candidateParentUrn = parentUrn, parentMap = parentMap)) {
                parentMap[comment.urn] = parentUrn
            }
        }

        return parentMap
    }

    private fun findParentUrn(
        comments: List<Comment>,
        currentIndex: Int,
        mention: String,
    ): String? {
        val currentTs = comments[currentIndex].timestamp

        for (j in currentIndex - 1 downTo 0) {
            if (comments[j].timestamp == currentTs && comments[j].user.matchesMention(mention)) {
                return comments[j].urn
            }
        }

        for (j in currentIndex - 1 downTo 0) {
            if (comments[j].user.matchesMention(mention)) {
                return comments[j].urn
            }
        }

        for (j in currentIndex - 1 downTo 0) {
            val siblingMention = comments[j].body.extractMention()
            if (siblingMention != null && siblingMention.equals(mention, ignoreCase = true) && comments[j].timestamp == currentTs) {
                return comments[j].urn
            }
        }

        for (j in currentIndex - 1 downTo 0) {
            val siblingMention = comments[j].body.extractMention()
            if (siblingMention != null && siblingMention.equals(mention, ignoreCase = true)) {
                return comments[j].urn
            }
        }

        if (currentIndex > 0 && comments[currentIndex - 1].timestamp == currentTs) {
            return comments[currentIndex - 1].urn
        }

        return null
    }

    private fun isCycle(
        childUrn: String,
        candidateParentUrn: String,
        parentMap: Map<String, String>,
    ): Boolean {
        var current: String? = candidateParentUrn
        while (current != null) {
            if (current == childUrn) return true
            current = parentMap[current]
        }
        return false
    }

    private fun buildThreadedList(
        comments: List<UiComment>,
        parentMap: Map<String, String>,
    ): ImmutableList<UiComment> {
        val replyMap = mutableMapOf<String, MutableList<UiComment>>()
        val rootList = mutableListOf<UiComment>()

        for (comment in comments) {
            val parentId = parentMap[comment.id]
            if (parentId != null) {
                val rootId = resolveRoot(parentId, parentMap)
                replyMap.getOrPut(rootId) { mutableListOf() }.add(comment)
            } else {
                rootList.add(comment)
            }
        }

        return rootList.map { root ->
            val replies = replyMap[root.id]
            if (replies != null) root.copy(replies = replies.toPersistentList()) else root
        }.toPersistentList()
    }

    private fun resolveRoot(startId: String, parentMap: Map<String, String>): String {
        var current = startId
        val visited = mutableSetOf<String>()
        while (true) {
            val next = parentMap[current] ?: return current
            if (!visited.add(current)) return current
            current = next
        }
    }

    // =========================================================================
    // Mappers & Helpers
    // =========================================================================

    private fun Comment.toUi() =
        UiComment(
            id = urn,
            body = body,
            timestamp = timestamp.formatDuration(),
            user = user.toUi(),
        )

    private fun User.matchesMention(mention: String) =
        permalink.equals(mention, ignoreCase = true) || name.equals(mention, ignoreCase = true)

    private fun String.extractMention(): String? {
        val trimmed = trimStart()
        if (!trimmed.startsWith("@")) return null
        var end = 1
        while (end < trimmed.length && (trimmed[end].isLetterOrDigit() || trimmed[end] == '-' || trimmed[end] == '_')) {
            end++
        }
        return if (end > 1) trimmed.substring(1, end) else null
    }
}
