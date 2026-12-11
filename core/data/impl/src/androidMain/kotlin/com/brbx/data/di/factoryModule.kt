package com.brbx.data.di

import com.brbx.data.factory.PlayerFactory
import com.brbx.data.factory.PlayerFactoryImpl
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val factoryModule = module {
    singleOf(::PlayerFactoryImpl) bind PlayerFactory::class
}