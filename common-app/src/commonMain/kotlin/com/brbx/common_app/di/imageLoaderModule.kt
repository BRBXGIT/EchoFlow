package com.brbx.common_app.di

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.memory.MemoryCache
import coil3.request.crossfade
import org.koin.dsl.module

internal val imageLoaderModule = module {
    single<ImageLoader> {
        val context = PlatformContext.INSTANCE
        ImageLoader.Builder(context)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, percent = 0.2)
                    .strongReferencesEnabled(true)
                    .build()
            }
            .crossfade(enable = true)
            .build()
    }
}