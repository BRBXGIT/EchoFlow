package com.brbx.convention

import com.brbx.convention.config.configureBuildConfig
import com.brbx.convention.config.configureLocalProperties
import com.brbx.convention.config.getOrEmpty
import com.brbx.convention.constants.Auth
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.buildConfigField

internal class AuthConfigConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(receiver = target) {
            pluginManager.apply("com.github.gmazzo.buildconfig")

            val localProperties = configureLocalProperties()

            val clientId = localProperties.getOrEmpty(key = Auth.ClientId)
            val clientSecret = localProperties.getOrEmpty(key = Auth.ClientSecret)

            configureBuildConfig(generatedClassName = Auth.ObjectName) {
                buildConfigField(name = Auth.ClientId, value = clientId)
                buildConfigField(name = Auth.ClientSecret, value = clientSecret)
            }
        }
    }
}