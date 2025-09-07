import dev.aga.gradle.versioncatalogs.Generator.generate

rootProject.name = "kotlin-builder-dsl"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
include("integrationTest", "gradle-plugin")
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}
plugins {
    id("dev.aga.gradle.version-catalog-generator") version ("3.3.0")
}
dependencyResolutionManagement {
    repositories.mavenCentral()
    versionCatalogs {
//        create("libs") {
//            from(files("gradle/libs.versions.toml"))
//        }
        generate("libs") {
            fromToml("boms-kotest", "boms-kotlin")
        }
    }
}
