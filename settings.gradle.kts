rootProject.name = "EchoFlow"

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// Apps
include(":android-app")
include(":jvm-app")
include(":common-app")

// Core
include(":core")

// Core common
include(":core:common")
include(":core:common:api")
include(":core:common:impl")

// Data
include(":core:data")
include(":core:data:api")
include(":core:data:impl")

// Debug
include(":core:debug")
include(":core:debug:impl")
include(":core:debug:api")

// Design-system
include(":core:design-system")
include(":core:design-system:theme")
include(":core:design-system:components")

// Domain
include(":core:domain")
include(":core:domain:api")
include(":core:domain:impl")

// Local-server
include(":core:local-server")
include(":core:local-server:api")
include(":core:local-server:impl")

// Preferences
include(":core:preferences")
include(":core:preferences:api")
include(":core:preferences:impl")

// Network
include(":core:network")
include(":core:network:api")
include(":core:network:impl")

// Feature
include(":feature")

// Common
include(":feature:common")

// Home
include(":feature:home")
include(":feature:home:api")
include(":feature:home:impl")

// Navigation
include(":feature:navigation")
include(":feature:navigation:api")
include(":feature:navigation:impl")

// Onboarding
include(":feature:onboarding")
include(":feature:onboarding:api")
include(":feature:onboarding:impl")

// Player
include(":feature:player")

// Playlist
include(":feature:playlist")
include(":feature:playlist:api")
include(":feature:playlist:impl")

// Search
include(":feature:search")
include(":feature:search:api")
include(":feature:search:impl")
