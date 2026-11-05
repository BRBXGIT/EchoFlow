package com.brbx.design_system.components.di.module

import org.koin.dsl.module

// TODO Add imageloader as dep
val designComponentsModule = module {
    includes(imageLoaderModule)
}