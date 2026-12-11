package com.brbx.echoflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.brbx.common_app.EchoFlowApp
import com.brbx.data.controller.PlayerSessionConnection
import com.brbx.design_system.theme.EchoFlowTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val playerSessionConnection by inject<PlayerSessionConnection>()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val deeplink = intent.data?.toString()

        setContent {
            EchoFlowTheme {
                EchoFlowApp(deeplink)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        playerSessionConnection.connect()
    }

    override fun onStop() {
        if (!isChangingConfigurations) {
            playerSessionConnection.disconnect()
        }
        super.onStop()
    }
}
