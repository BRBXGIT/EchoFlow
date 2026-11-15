package com.brbx.player.view_model

import com.brbx.domain.model.Comment
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.use_case.GetLatestTrackCommentsUseCase
import com.brbx.feature_common.model.toUi
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.stateFlow
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiComment
import com.brbx.player.model.formatDuration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal interface CommentsLoader : PlayerIntentDelegate<PlayerIntent.Comment>

internal class CommentsLoaderImpl(
    override val mviScope: PlayerMviScope,
    private val getLatestCommentsUseCase: GetLatestTrackCommentsUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : CommentsLoader {

    private var latestComments = emptyList<UiComment>()

    init { fetchComments() }

    override fun invoke(intent: PlayerIntent.Comment) {
        TODO("Not yet implemented")
    }

    private fun fetchComments() = launchAction(dispatcherDefault) {
        stateFlow
            .map { it.currentTrack?.urn }
            .distinctUntilChanged()
            .collectLatest { trackUrn ->
                if (trackUrn == null) return@collectLatest

                getLatestCommentsUseCase(trackUrn) onSuccess {
                    val mapped = it.toUi()
                    latestComments = mapped
                }
            }
    }

    private fun List<Comment>.toUi() =
        this.map { it.toUi() }

    private fun Comment.toUi(): UiComment =
        UiComment(
            body = body,
            timestamp = timestamp.formatDuration(),
            user = user.toUi(),
        )
}