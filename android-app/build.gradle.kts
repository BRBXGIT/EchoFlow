plugins {
    // Android app
    alias(libs.plugins.echoflow.android.app)
    // Compose
    alias(libs.plugins.compose.compiler)
}

dependencies {
    // Api
    implementation(projects.core.data.api)
    // Impl
    implementation(projects.core.data.impl)
    implementation(projects.core.designSystem.theme)
    // Other
    implementation(projects.commonApp)

    // Libs
    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)
}