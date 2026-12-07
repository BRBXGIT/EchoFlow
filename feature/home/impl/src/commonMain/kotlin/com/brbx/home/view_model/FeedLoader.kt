package com.brbx.home.view_model

import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.pagination.Paginator
import com.brbx.domain.use_case.GetDailyMixUseCase
import com.brbx.domain.use_case.GetUserRecentlyTracksUseCase
import com.brbx.feature_common.model.toTrackItem
import com.brbx.feature_common.view_model.onErrorWithSnackbar
import com.brbx.feature_common.view_model.sendRetrySnackbar
import com.brbx.home.model.HomeIntent
import com.brbx.mvi_core.helpers.bindLatest
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.reduce
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.concurrent.Volatile

internal interface FeedLoader : HomeViewModelDelegate<HomeIntent.Refresh>

internal class FeedLoaderImpl(
    override val mviScope: HomeMviScope,
    private val tracksStore: HomeTracksStore,
    private val dailyMixUseCase: GetDailyMixUseCase,
    private val userRecentlyTracksUseCase: GetUserRecentlyTracksUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : FeedLoader {
    @Volatile
    private var mixPaginator: Paginator<Track>? = null

    init { loadFeed() }

    override fun invoke(intent: HomeIntent.Refresh) {
        refreshFeed()
    }

    private fun refreshFeed() = launchAction(context = dispatcherDefault) {
        loadRecently()
        mixPaginator?.refresh()
    }

    private fun loadFeed() = launchAction(context = dispatcherDefault) {
        loadRecently()
        loadMix()
    }

    private suspend fun loadRecently() {
        reduce { copy(recentlyListened = recentlyListened.copy(isLoading = true)) }
        userRecentlyTracksUseCase() onSuccess { tracks ->
            tracksStore.recent = tracks.collection
            reduce { copy(recentlyListened = tracks.toTrackItem()) }
            reduce { copy(recentlyListened = recentlyListened.copy(isLoading = false)) }
        } onErrorWithSnackbar {
            loadRecently()
        }
    }

    private suspend fun loadMix() {
        val paginator = dailyMixUseCase().also { mixPaginator = it }
        paginator.loadNext()
        paginator.state.bindLatest(context = dispatcherDefault) { paged ->
            if (paged.error != null) {
                sendRetrySnackbar(paged.error!!) { loadMix() }
                this
            } else {
                tracksStore.dailyMix = paginator
                copy(dailyMix = paged.toTrackItem())
            }
        }
    }
}
