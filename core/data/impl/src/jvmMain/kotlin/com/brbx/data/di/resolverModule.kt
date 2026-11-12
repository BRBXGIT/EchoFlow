package com.brbx.data.di

import com.brbx.core_common.dispatchers.getIoDispatcher
import com.brbx.data.resolver.UrlRedirectResolver
import com.brbx.data.resolver.UrlRedirectResolverImpl
import com.brbx.data.resolver.VlcMediaResolver
import com.brbx.data.resolver.VlcMediaResolverImpl
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val resolverModule = module {
    factory<UrlRedirectResolver> {
        UrlRedirectResolverImpl(
            dispatcherIo = getIoDispatcher(),
        )
    }
    singleOf(::VlcMediaResolverImpl) bind VlcMediaResolver::class
}