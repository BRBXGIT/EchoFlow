package com.brbx.echoflow.di

import org.koin.dsl.module

internal val androidAppModule = module {
    includes(serviceModule)
}
