package com.kdanisme.kotlinbuilderdsl.gradle

import com.google.devtools.ksp.gradle.KspExtension
import com.google.devtools.ksp.gradle.KspGradleSubplugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Property

abstract class KotlinBuilderDsl : Plugin<Project> {
    interface KotlinBuilderDslPluginExtension {
        val packages: Property<List<String>>
    }

    override fun apply(project: Project) {
        val extension = project.extensions.create("builderdsl", KotlinBuilderDslPluginExtension::class.java)

        val ksp =
            project.extensions.findByType(KspExtension::class.java)
                ?: throw Exception("ksp plugin isn't installed, KotlinBuilderDsl requires it")
        ksp.arg(
            "com.kdanisme.kotlinbuilderdsl.packages",
            extension.packages.map {
                it.joinToString(";")
            },
        )
  /*      project.dependencies.add(
            KspGradleSubplugin.KSP_PLUGIN_CLASSPATH_CONFIGURATION_NAME_NON_EMBEDDABLE,
            "com.kdanime.kotlinbuilderdsl:kotiln-builder-dsl",
        )*/
    }
}
