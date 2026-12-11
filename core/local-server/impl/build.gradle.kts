plugins {
    // Kmp library
    alias(libs.plugins.echoflow.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Libs
            implementation(libs.koin.core)
        }
        jvmMain.dependencies {
            // Api
            implementation(projects.core.localServer.api)
            implementation(projects.core.common.api)
            implementation(projects.core.network.api)

            // Libs
            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.cio)
        }
    }
}
