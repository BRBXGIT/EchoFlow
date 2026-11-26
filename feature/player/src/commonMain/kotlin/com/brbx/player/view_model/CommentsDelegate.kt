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
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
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
import kotlin.concurrent.Volatile
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val MinDisplayDuration = 3.seconds
private val MaxDisplayDuration = 5.seconds
private val SeekCommentUpdateInterval = 800.milliseconds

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
            val sortedCache = SortedCommentsCache()
            val sortedCommentsFlow = commentsPaginator.state
                .map { it.items }
                .distinctUntilChanged { old, new -> old == new }
                .map(sortedCache::getSorted)

            coroutineScope {
                launch { syncPaginationToUi(commentsPaginator.state) }
                commentsPaginator.loadNext()
                observeCommentsRotation(commentsPaginator, sortedCache, sortedCommentsFlow)
            }
        }
    }

    private suspend fun syncPaginationToUi(flow: Flow<PaginationState<Comment>>) {
        var cachedSourceItems: List<Comment>? = null
        var cachedBaseUi: List<UiComment> = emptyList()
        var cachedThreadedItems: ImmutableList<UiComment> = persistentListOf()

        flow.collectLatest { paginationState ->
            val items = paginationState.items
            val threadedItems = if (items == cachedSourceItems) {
                cachedThreadedItems
            } else {
                val baseUi = mapBaseUiWithPrefixReuse(
                    items = items,
                    previousItems = cachedSourceItems,
                    previousBaseUi = cachedBaseUi,
                )
                val threaded = items.toThreadedUiComments(baseUi)
                cachedSourceItems = items
                cachedBaseUi = baseUi
                cachedThreadedItems = threaded
                threaded
            }

            reduceComments {
                copy(
                    pagination = UiPaginationState(
                        items = threadedItems,
                        exception = paginationState.exception,
                        isLoading = paginationState.isLoading,
                        isRefreshing = paginationState.isRefreshing,
                        endReached = paginationState.endReached,
                    ),
                )
            }
        }
    }

    // =========================================================================
    // Comment Rotation (Artwork overlay during playback)
    // =========================================================================

    private suspend fun observeCommentsRotation(
        paginator: Paginator<Comment>,
        sortedCache: SortedCommentsCache,
        sortedCommentsFlow: Flow<List<Comment>>,
    ) {
        val shownCommentUrns = mutableSetOf<String>()
        var lastShownTimestamp = 0L
        var lastPositionMs = 0L
        var wasSeeking = false

        suspend fun ensureActiveComment() {
            if (state.comments.activeComment == null || wasSeeking) {
                wasSeeking = false
                val comment = resolveCommentForCurrentPosition(
                    paginator = paginator,
                    sortedCache = sortedCache,
                    minTimestampMs = 0L,
                    shownCommentUrns = emptySet(),
                )
                if (comment != null) {
                    lastShownTimestamp = comment.timestamp
                    shownCommentUrns.add(comment.urn)
                }
                updateActiveComment(comment)
            }
        }

        selectFlow {
            when {
                it.progress.isSeeking -> RotationMode.Seeking
                it.isPlaying -> RotationMode.Playing
                else -> RotationMode.Paused
            }
        }.collectLatest { mode ->
            when (mode) {
                RotationMode.Seeking -> {
                    wasSeeking = true
                    shownCommentUrns.clear()
                    lastShownTimestamp = 0L
                    observeSeekingComment(sortedCommentsFlow)
                }

                RotationMode.Paused -> ensureActiveComment()

                RotationMode.Playing -> {
                    ensureActiveComment()
                    while (currentCoroutineContext().isActive) {
                        delay(randomDisplayDuration())

                        val positionMs = currentPositionMs
                        if (positionMs < lastPositionMs) {
                            shownCommentUrns.clear()
                            lastShownTimestamp = 0L
                        }
                        lastPositionMs = positionMs

                        val comment = resolveCommentForCurrentPosition(
                            paginator = paginator,
                            sortedCache = sortedCache,
                            minTimestampMs = lastShownTimestamp,
                            shownCommentUrns = shownCommentUrns,
                        )

                        when {
                            comment != null -> {
                                lastShownTimestamp = comment.timestamp
                                shownCommentUrns.add(comment.urn)
                                updateActiveComment(comment)
                            }
                            lastShownTimestamp > 0L && positionMs - lastShownTimestamp > MaxCommentLagMs ->
                                updateActiveComment(null)
                        }
                    }
                }
            }
        }
    }

    private suspend fun observeSeekingComment(
        sortedCommentsFlow: Flow<List<Comment>>,
    ) = combine(
        selectFlow { it.progress.currentSeekingProgressMs }.filterNotNull(),
        sortedCommentsFlow,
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
        sortedCache: SortedCommentsCache,
        minTimestampMs: Long,
        shownCommentUrns: Set<String>,
    ): Comment? {
        val currentPage = awaitSortedPage(paginator, sortedCache)
        val candidate = currentPage.items.findClosestComment(
            positionMs = currentPositionMs + PlaybackLookaheadMs,
            minTimestampMs = minTimestampMs,
            excludeUrns = shownCommentUrns,
        )
        if (candidate != null || currentPage.endReached) return candidate

        paginator.loadNext()

        val updatedPage = awaitSortedPage(paginator, sortedCache)
        return updatedPage.items.findClosestComment(
            positionMs = currentPositionMs + PlaybackLookaheadMs,
            minTimestampMs = minTimestampMs,
            excludeUrns = shownCommentUrns,
        )
    }

    private suspend fun awaitSortedPage(
        paginator: Paginator<Comment>,
        sortedCache: SortedCommentsCache,
    ): SortedPage {
        val page = paginator.state.first { !it.isLoading }
        return SortedPage(
            items = sortedCache.getSorted(page.items),
            endReached = page.endReached,
        )
    }

    private fun List<Comment>.findClosestComment(
        positionMs: Long,
        minTimestampMs: Long = 0L,
        excludeUrns: Set<String> = emptySet(),
    ): Comment? {
        if (isEmpty() || minTimestampMs > positionMs) return null

        var low = 0
        var high = lastIndex
        var upperBound = -1
        while (low <= high) {
            val mid = (low + high) ushr 1
            if (this[mid].timestamp <= positionMs) {
                upperBound = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }

        for (i in upperBound downTo 0) {
            val comment = this[i]
            if (comment.timestamp < minTimestampMs || positionMs - comment.timestamp > MaxCommentLagMs) {
                return null
            }
            if (comment.urn !in excludeUrns) return comment
        }
        return null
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

    private fun mapBaseUiWithPrefixReuse(
        items: List<Comment>,
        previousItems: List<Comment>?,
        previousBaseUi: List<UiComment>,
    ): List<UiComment> {
        if (items.isEmpty()) return emptyList()
        if (previousItems.isNullOrEmpty()) return items.map { it.toUi() }

        val maxPrefix = minOf(previousItems.size, items.size)
        var reusedCount = 0
        while (reusedCount < maxPrefix && items[reusedCount] === previousItems[reusedCount]) {
            reusedCount++
        }

        if (reusedCount == 0) return items.map { it.toUi() }

        val result = ArrayList<UiComment>(items.size)
        for (i in 0 until reusedCount) {
            result.add(previousBaseUi[i])
        }
        for (i in reusedCount until items.size) {
            result.add(items[i].toUi())
        }
        return result
    }

    private fun List<Comment>.toThreadedUiComments(
        baseUi: List<UiComment>,
    ): ImmutableList<UiComment> {
        if (size == 0) return persistentListOf()
        if (size == 1) return baseUi.toPersistentList()

        val roots = ArrayList<UiComment>(size)
        val repliesByRoot = HashMap<Int, MutableList<UiComment>>()
        val rootByTsAuthor = HashMap<TsMentionKey, Int>(size)
        val rootByTsMention = HashMap<TsMentionKey, Int>(size / 2)

        var prevTs = Long.MIN_VALUE
        var prevRootIndex = -1

        for ((i, comment) in this.withIndex()) {
            val currentTs = comment.timestamp
            val mentionKey = comment.body.extractMentionKey()
            val permKey = if (i < size - 1) comment.user.permalink.toMentionKeyOrNull() else null

            if (mentionKey == null) {
                val rootIndex = roots.size
                roots.add(baseUi[i])
                if (permKey != null) {
                    rootByTsAuthor[TsMentionKey(currentTs, permKey)] = rootIndex
                }
                prevTs = currentTs
                prevRootIndex = rootIndex
                continue
            }

            val tsMentionKey = TsMentionKey(currentTs, mentionKey)
            val targetRootIndex =
                rootByTsAuthor[tsMentionKey]
                    ?: rootByTsMention[tsMentionKey]
                    ?: if (prevRootIndex >= 0 && currentTs >= 0L && prevTs == currentTs) prevRootIndex else null

            val resolvedRootIndex = if (targetRootIndex != null) {
                repliesByRoot.getOrPut(targetRootIndex) { ArrayList(2) }.add(baseUi[i])
                targetRootIndex
            } else {
                val rootIndex = roots.size
                roots.add(baseUi[i])
                rootIndex
            }

            if (i < size - 1) {
                if (permKey != null) {
                    rootByTsAuthor[TsMentionKey(currentTs, permKey)] = resolvedRootIndex
                }
                rootByTsMention[tsMentionKey] = resolvedRootIndex
            }
            prevTs = currentTs
            prevRootIndex = resolvedRootIndex
        }

        for ((rootIndex, replies) in repliesByRoot) {
            roots[rootIndex] = roots[rootIndex].copy(replies = replies.toPersistentList())
        }

        return roots.toPersistentList()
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

    private fun String.extractMentionKey(): String? {
        var start = 0
        while (start < length && this[start].isWhitespace()) start++
        if (start >= length || this[start] != '@') return null
        val mentionStart = start + 1
        var end = mentionStart
        var firstUpperOffset = -1
        while (end < length) {
            val c = this[end]
            val normalized = c.normalizeMentionCharOrNull() ?: break
            if (firstUpperOffset == -1 && normalized != c) {
                firstUpperOffset = end
            }
            end++
        }
        if (end == mentionStart) return null
        if (firstUpperOffset == -1) return substring(mentionStart, end)
        return buildString(end - mentionStart) {
            append(this@extractMentionKey, mentionStart, firstUpperOffset)
            for (i in firstUpperOffset until end) {
                val c = this@extractMentionKey[i]
                append(c.normalizeMentionCharOrNull() ?: c)
            }
        }
    }

    private fun String.toMentionKeyOrNull(): String? {
        if (isEmpty()) return null
        var firstUpper = -1
        for (i in indices) {
            val c = this[i]
            val normalized = c.normalizeMentionCharOrNull() ?: return null
            if (firstUpper == -1 && normalized != c) {
                firstUpper = i
            }
        }
        if (firstUpper == -1) return this
        return buildString(length) {
            append(this@toMentionKeyOrNull, 0, firstUpper)
            for (i in firstUpper until this@toMentionKeyOrNull.length) {
                val c = this@toMentionKeyOrNull[i]
                append(c.normalizeMentionCharOrNull() ?: c)
            }
        }
    }

    private fun Char.normalizeMentionCharOrNull(): Char? =
        when (this) {
            in 'a'..'z', in '0'..'9', '-', '_' -> this
            in 'A'..'Z' -> (code + 32).toChar()
            else -> if (code >= 128 && isLetterOrDigit()) uppercaseChar().lowercaseChar() else null
        }

    private enum class RotationMode { Paused, Playing, Seeking }

    private data class TsMentionKey(
        val timestamp: Long,
        val mentionKey: String,
    )

    private data class SortedPage(
        val items: List<Comment>,
        val endReached: Boolean,
    )

    private class SortedCommentsCache {
        @Volatile
        private var snapshot: Pair<List<Comment>, List<Comment>>? = null

        fun getSorted(items: List<Comment>): List<Comment> {
            val current = snapshot
            if (current != null && (current.first == items)) {
                return current.second
            }
            val sorted = if (items.size <= 1) items else items.sortedBy(Comment::timestamp)
            snapshot = items to sorted
            return sorted
        }
    }
}
