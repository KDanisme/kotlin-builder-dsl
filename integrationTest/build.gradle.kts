@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.power.assert)
    alias(libs.plugins.stacktracedecoroutinator)
//    alias(projects.gradlePlugin)
}
repositories {
    mavenCentral()
}
kotlin {
    jvmToolchain(24)
}
tasks.test {
    useJUnitPlatform()
}
ksp.arg("com.kdanisme.kotlinbuilderdsl.packages", "com.pulumi.random,com.pulumi.kubernetes")

powerAssert.functions = listOf("io.kotest.matchers.shouldBe")
stacktraceDecoroutinator.jvmTestsOnly = true
dependencies {
    kspTest(projects.kotlinBuilderDsl)
    testImplementation(libs.pulumi)
    testImplementation(libs.pulumi.random)
    testImplementation(libs.pulumi.kubernetes)

    implementation(libs.kotest.kotestExtensionsDecoroutinatorJvm)
    testImplementation(libs.kotest.kotestRunnerJunit5Jvm)
    testImplementation(libs.kotest.kotestAssertionsCoreJvm)
    testImplementation(libs.kotest.kotestPropertyJvm)
}
