package com.brbx.local_server

import local_server.JvmScAuthServer
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val localServerModule = module {
    singleOf(::JvmScAuthServerImpl) bind JvmScAuthServer::class
}
