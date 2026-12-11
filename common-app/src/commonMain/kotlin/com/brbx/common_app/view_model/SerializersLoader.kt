package com.brbx.common_app.view_model

import kotlinx.serialization.modules.SerializersModule
import org.koin.core.component.KoinComponent

internal interface SerializersLoader : AppMviDelegate

internal class SerializersLoaderImpl(
    override val mviScope: AppMviScope,
) : SerializersLoader, KoinComponent {

    init {
        loadSerializers()
    }

    private val serializers by lazy {
        getKoin().getAll<SerializersModule>()
    }

    private fun loadSerializers() =
        SerializersModule {
            serializers.forEach { include(it) }
        }
}