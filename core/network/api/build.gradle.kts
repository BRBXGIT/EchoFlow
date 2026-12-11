plugins {
    // Kotlin library
    alias(libs.plugins.echoflow.kotlin.library)
    // Serialization
    alias(libs.plugins.kotlin.serialization)
    // Auth config
    alias(libs.plugins.echoflow.auth.config)
    // Top level config
    alias(libs.plugins.echoflow.top.level.config)
}

dependencies {
    // Libs
    api(libs.ktor.client.core)
    implementation(libs.kotlinx.serialization.core)
}