package com.brbx.common_app.di

import coil3.ImageLoader
import coil3.PlatformContext
import org.koin.dsl.module

internal actual val imageLoaderModule = module {
    single<ImageLoader> { createImageLoader(PlatformContext.INSTANCE) }
}