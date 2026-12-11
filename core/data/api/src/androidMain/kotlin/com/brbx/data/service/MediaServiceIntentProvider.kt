package com.brbx.data.service

import android.app.PendingIntent

interface MediaServiceIntentProvider {
    fun provideSessionActivityIntent(): PendingIntent
}
