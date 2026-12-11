package com.brbx.convention.config

import com.github.gmazzo.buildconfig.BuildConfigClassSpec
import com.github.gmazzo.buildconfig.BuildConfigExtension
import org.gradle.api.Action
import org.gradle.api.Project
import java.util.Properties

internal fun Project.configureBuildConfig(
    generatedClassName: String = "BuildConfig",
    internalVisibility: Boolean = true,
    block: Action<in BuildConfigClassSpec>,
) {
    extensions.configure(BuildConfigExtension::class.java) {
        forClass(
            packageName = project.moduleNamespace,
            className = generatedClassName,
        ) {
            useKotlinOutput {
                this.internalVisibility = internalVisibility
            }
            block.execute(this)
        }
    }
}

internal fun Project.configureLocalProperties(): Properties {
    val localProperties = Properties()
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localProperties.load(localPropertiesFile.inputStream())
    }
    return localProperties
}

internal fun Properties.getOrEmpty(key: String): String =
    (this.getProperty(key) ?: System.getenv(key) ?: "").trim()