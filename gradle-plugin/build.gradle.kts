plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-gradle-plugin`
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
dependencies {
    fun plugin(plugin: Provider<PluginDependency>) =
        with(plugin.get()) {
            "$pluginId:$pluginId.gradle.plugin:$version"
        }
//
//    api(plugin(libs.plugins.ksp))
//    api(projects.kotlinBuilderDsl)
//    testImplementation(libs.kotest.runner.junit5)
//    testImplementation(libs.kotest.assertions.core)
//    testImplementation(libs.kotest.property)
    gradleApi()
}
gradlePlugin {
    plugins {
//        create("kotlin-builder-dsl-gradle-plugin") {
//            id = group
//            displayName = "$group.gradle.plugin"
//            implementationClass = "$group.gradle.KotlinBuilderDslPlugin"
//            description = "kotlin-builder-dsl gradle plugin"
//        }
    }
}
