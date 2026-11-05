package com.brbx.common_app.di

import coil3.ImageLoader
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal actual val imageLoaderModule = module {
    single<ImageLoader> { createImageLoader(androidContext()) }
}