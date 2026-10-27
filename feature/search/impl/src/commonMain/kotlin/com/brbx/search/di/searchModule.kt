package com.brbx.search.di

import org.koin.dsl.module

val searchModule = module {
    includes(searchFeatureModule)
}