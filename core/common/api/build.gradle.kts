plugins {
    // Kotlin library
    alias(libs.plugins.echoflow.kotlin.library)
    // Top level config
    alias(libs.plugins.echoflow.top.level.config)
}

dependencies {
    // Libs
    api(libs.kotlinx.coroutines.core)
    api(libs.koin.core)
}
