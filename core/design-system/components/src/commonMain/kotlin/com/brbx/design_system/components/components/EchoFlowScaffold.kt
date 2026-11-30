package com.brbx.design_system.components.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.brbx.debug.compose.EchoFlowScreenPreview
import com.brbx.design_system.components.di.currentScaffoldWindowInsets
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mTypography

@Composable
fun EchoFlowScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = mColors.surface,
    contentColor: Color = contentColorFor(containerColor),
    contentWindowInsets: WindowInsets = currentScaffoldWindowInsets,
    content: @Composable (PaddingValues) -> Unit,
) =
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
        containerColor = containerColor,
        contentColor = contentColor,
        contentWindowInsets = contentWindowInsets,
        content = content,
    )

@Composable
@EchoFlowScreenPreview
private fun EchoFlowScaffoldPreview() =
    EchoFlowScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "EchoFlow",
                        style = mTypography.titleLarge,
                    )
                },
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Screen content",
                style = mTypography.bodyLarge,
            )
        }
    }