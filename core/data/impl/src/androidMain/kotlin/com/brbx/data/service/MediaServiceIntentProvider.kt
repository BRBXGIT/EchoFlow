package com.brbx.data.service

import android.app.PendingIntent
import android.content.Context
import android.content.Intent

internal interface MediaServiceIntentProvider {
    fun provideSessionActivityIntent(): PendingIntent
}

internal class MediaServiceIntentProviderImpl(
    private val context: Context,
) : MediaServiceIntentProvider {

    override fun provideSessionActivityIntent(): PendingIntent {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent(context, Class.forName(MAIN_ACTIVITY_CLASS_NAME))

        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private companion object {
        const val MAIN_ACTIVITY_CLASS_NAME = "com.brbx.echoflow.MainActivity"
    }
}
