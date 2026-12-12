package com.brbx.common_app.view_model

import androidx.compose.runtime.Stable
import com.brbx.common_app.model.AppEffect
import com.brbx.common_app.model.AppIntent
import com.brbx.common_app.model.AppState
import com.brbx.feature_common.view_model.EchoFlowViewModel
import com.brbx.feature_common.view_model.injectDelegate
import com.brbx.feature_common.view_model.selectFlow

@Stable
internal class AppViewModel : EchoFlowViewModel<AppState, AppIntent, AppEffect>(
    initialState = AppState(),
) {
    private val authStateDelegate by injectDelegate<AuthStateDelegate>()
    private val serializersLoader by injectDelegate<SerializersLoader>()
    private val userProfileLoader by injectDelegate<UserProfileLoader>()

    init {
        authStateDelegate
        serializersLoader
        userProfileLoader
    }

    val authState = selectFlow { it.authState }
    val serializers = selectFlow { it.serializers }
    val currentUserUrn = selectFlow { it.currentUserUrn }
}