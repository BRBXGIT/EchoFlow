plugins {
    // Kmp library
    alias(libs.plugins.echoflow.kmp.library)
    // Compose
    alias(libs.plugins.echoflow.compose.multiplatform)
    // Koin compiler
    alias(libs.plugins.koin.compiler)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Api
            api(projects.feature.search.api)
            // Other
            implementation(projects.feature.common)
            implementation(projects.core.designSystem.theme)
            implementation(projects.core.designSystem.components)
        }
    }
}