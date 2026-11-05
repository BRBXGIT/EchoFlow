plugins {
    // KMP library
    alias(libs.plugins.echoflow.kmp.library)
    // Compose
    alias(libs.plugins.echoflow.compose.multiplatform)
    // Koin compiler
    alias(libs.plugins.koin.compiler)
}

koinCompiler {
    compileSafety = false
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Api
            implementation(projects.core.domain.api)
            implementation(projects.core.common.api)
            implementation(projects.feature.navigation.api)
            implementation(projects.feature.home.api)
            implementation(projects.feature.search.api)
            // Impl
            implementation(projects.core.common.impl)
            implementation(projects.core.data.impl)
            implementation(projects.core.domain.impl)
            implementation(projects.core.preferences.impl)
            implementation(projects.core.network.impl)
            implementation(projects.core.localServer.impl)
            implementation(projects.feature.navigation.impl)
            implementation(projects.feature.onboarding.impl)
            implementation(projects.feature.home.impl)
            implementation(projects.feature.search.impl)
            implementation(projects.feature.playlist.impl)
            // Ohter
            implementation(projects.core.designSystem.theme)
            implementation(projects.core.designSystem.components)
            implementation(projects.feature.common)
            implementation(projects.feature.player)

            // Libs
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.kotlinx.collections.immutable)
            implementation(libs.compose.material3.adaptive.navigation.suite)
            implementation(libs.compose.resources)
            implementation(libs.coil.core)
            implementation(libs.coil.network.ktor)
        }
    }
}