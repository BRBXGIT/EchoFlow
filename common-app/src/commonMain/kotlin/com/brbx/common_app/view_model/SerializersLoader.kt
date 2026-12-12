package com.brbx.common_app.view_model

import com.brbx.mvi_core.helpers.reduce
import kotlinx.serialization.modules.SerializersModule
import org.koin.core.component.KoinComponent

internal interface SerializersLoader : AppMviDelegate

internal class SerializersLoaderImpl(
    override val mviScope: AppMviScope,
) : SerializersLoader, KoinComponent {

    init {
        loadSerializers()
    }

    private fun loadSerializers() {
        val serializers = getKoin().getAll<SerializersModule>()
        val module = SerializersModule {
            serializers.forEach { include(it) }
        }
        reduce { copy(serializers = module) }
    }
}