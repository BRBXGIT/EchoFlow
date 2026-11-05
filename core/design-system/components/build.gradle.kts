plugins {
    // Kmp library
    alias(libs.plugins.echoflow.kmp.library)
    // Compose
    alias(libs.plugins.echoflow.compose.multiplatform)
}

compose.resources {
    publicResClass = true
    nameOfResClass = "DesignComponentsRes"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Api
            implementation(projects.core.debug.api)
            implementation(projects.core.common.api)
            // Other
            implementation(projects.core.designSystem.theme)

            // Libs
            api(libs.compose.material3)
            implementation(libs.compose.material3.adaptive.navigation3)
            implementation(libs.compose.resources)
            implementation(libs.coil.compose)
            implementation(libs.coil.core)
            implementation(libs.coil.network.ktor)
            implementation(libs.solar)
            implementation(libs.kotlinx.collections.immutable)
            implementation(libs.koin.compose)
        }
    }
}