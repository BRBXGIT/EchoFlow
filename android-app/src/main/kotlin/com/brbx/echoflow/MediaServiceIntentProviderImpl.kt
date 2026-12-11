package com.brbx.echoflow

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.brbx.data.service.MediaServiceIntentProvider

internal class MediaServiceIntentProviderImpl(
    private val context: Context,
) : MediaServiceIntentProvider {

    override fun provideSessionActivityIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
