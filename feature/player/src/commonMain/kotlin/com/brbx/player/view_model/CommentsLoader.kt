package com.brbx.player.view_model

import com.brbx.domain.use_case.GetTrackCommentsUseCase
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.stateFlow
import com.brbx.player.model.PlayerIntent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal interface CommentsLoader : PlayerIntentDelegate<PlayerIntent.Comment>

internal class CommentsLoaderImpl(
    override val mviScope: PlayerMviScope,
    private val getCommentsUseCase: GetTrackCommentsUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : CommentsLoader {

    init {
        loadComments()
    }

    override fun invoke(intent: PlayerIntent.Comment) {
        TODO("Not yet implemented")
    }

    private fun loadComments() = launchAction(dispatcherDefault) {
        stateFlow
            .map { it.currentTrack?.urn }
            .distinctUntilChanged()
            .collectLatest { trackUrn ->
                if (trackUrn == null) return@collectLatest

                getCommentsUseCase(trackUrn).loadNext()
            }
    }
}