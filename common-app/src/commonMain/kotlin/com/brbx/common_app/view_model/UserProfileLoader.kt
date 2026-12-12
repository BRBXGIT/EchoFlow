package com.brbx.common_app.view_model

import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.use_case.GetUserProfileUseCase
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.reduce
import kotlinx.coroutines.CoroutineDispatcher

internal interface UserProfileLoader : AppMviDelegate

internal class UserProfileLoaderImpl(
    override val mviScope: AppMviScope,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : UserProfileLoader {

    init {
        load()
    }

    private fun load() = launchAction(dispatcherDefault) {
        getUserProfileUseCase() onSuccess {
            reduce { copy(currentUserUrn = it.urn) }
        }
    }
}