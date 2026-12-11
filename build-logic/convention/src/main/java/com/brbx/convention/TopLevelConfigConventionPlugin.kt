package com.brbx.convention

import com.brbx.convention.config.configureBuildConfig
import com.brbx.convention.constants.EchoFlow
import com.brbx.convention.constants.TopLevelConfig
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.buildConfigField

internal class TopLevelConfigConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(receiver = target) {
            pluginManager.apply("com.github.gmazzo.buildconfig")

            configureBuildConfig(generatedClassName = TopLevelConfig.ObjectName) {
                buildConfigField(name = TopLevelConfig.AppName, value = EchoFlow.DisplayName)
                buildConfigField(name = TopLevelConfig.ApplicationId, value = EchoFlow.ApplicationId)
                buildConfigField(name = TopLevelConfig.VersionName, value = EchoFlow.Version)
            }
        }
    }
}