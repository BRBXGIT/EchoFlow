package com.brbx.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule

@Composable
fun rememberNavigator(
    serializers: SerializersModule,
    startKey: EchoFlowNavKey,
): Navigator {
    val backStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = serializers
        },
        startKey,
    )
    return remember(key1 = backStack) {
        NavigatorImpl(backStack).apply {
            if (startKey is TopLevelNavKey) currentTopLevelDestination = startKey
        }
    }
}

internal class NavigatorImpl(
    private val backStack: NavBackStack<NavKey>,
) : Navigator {

    override var currentTopLevelDestination: TopLevelNavKey? by mutableStateOf(null)

    override val currentDestination: EchoFlowNavKey
        get() = requireNotNull(backStack.lastOrNull() as? EchoFlowNavKey)

    @Suppress("UNCHECKED_CAST")
    override val currentBackstack: List<EchoFlowNavKey>
        get() = backStack as List<EchoFlowNavKey>

    override fun navigate(key: EchoFlowNavKey) {
        if (key is TopLevelNavKey) currentTopLevelDestination = key
        backStack.add(key)
    }

    override fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
            updateCurrentTopLevelDestination()
        }
    }

    override fun removePrevious() {
        if (backStack.size > 1) {
            backStack.removeAt(index = backStack.lastIndex - 1)
            updateCurrentTopLevelDestination()
        }
    }

    override fun removeAllExceptCurrent() {
        while (backStack.size > 1) {
            backStack.removeAt(index = 0)
        }
        updateCurrentTopLevelDestination()
    }

    private fun updateCurrentTopLevelDestination() {
        val topLevel = backStack.findLast { it is TopLevelNavKey } as? TopLevelNavKey
        if (topLevel != null) currentTopLevelDestination = topLevel
    }
}
