@file:Suppress("UnstableApiUsage")
@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi


plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
//    alias(libs.plugins.stacktracedecoroutinator)
    alias(libs.plugins.kotlin.power.assert)
    alias(libs.plugins.version.catalog.update)
    `maven-publish`
    signing
    `jvm-test-suite`
}
group = "com.kdanisme"
version = "0.1.0"

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["kotlin"])
            pom {
                name = "Kotlin Builder Dsl"
                description = "A ksp processor for converting builders to kotlin dsl"
                url = "https://github.com/kdanisme/kotlin-builder-dsl" // TODO: add docs
                licenses {
                    license {
                        name = "The Apache License, Version 2.0"
                        url = "https://www.apache.org/licenses/LICENSE-2.0.txt"
                    }
                }
                developers {
                    developer {
                        id = "kdanisme"
                        name = "Daniel Karapishchenko"
                        email = "kdanisme@gmail.com"
                    }
                }
                scm {
                    url = "https://github.com/kdanisme/kotlin-builder-dsl"
                    connection = "scm:git:git://github.com/kdanisme/kotlin-builder-dsl.git"
                    developerConnection = "scm:git:ssh://github.com:kdanisme/kotlin-builder-dsl.git"
                }
            }
        }
    }
}
// signing {
//    sign(publishing.publications["maven"])
// }
// stacktraceDecoroutinator.jvmTestsOnly = true
repositories {
    mavenCentral()
    maven("https://packages.jetbrains.team/maven/p/ij/intellij-dependencies/")
}
kotlin {
    jvmToolchain(24)
    compilerOptions {
        extraWarnings = true
        freeCompilerArgs.addAll(
            "-Xnested-type-aliases",
            "-Xcontext-sensitive-resolution",
            "-Xcontext-parameters",
            "-Xannotation-default-target=param-property",
        )
        optIn.addAll(
            "org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi",
            "com.google.devtools.ksp.KspExperimental",
        )
    }
}
powerAssert.functions =
    listOf(
        "io.kotest.matchers.should",
        "io.kotest.matchers.shouldNot",
    )
testing.suites {
    withType(JvmTestSuite::class) {
        useJUnitJupiter()
        dependencies {
            implementation(libs.kotest.kotestRunnerJunit5Jvm)
            implementation(libs.kotest.kotestAssertionsCoreJvm)
            implementation(libs.kotest.kotestPropertyJvm)
            implementation("dev.reformator.stacktracedecoroutinator:stacktrace-decoroutinator-jvm:2.5.7")
            implementation(libs.kotest.kotestExtensionsDecoroutinatorJvm)
        }
    }
    named<JvmTestSuite>("test") {
        dependencies {
            implementation(libs.kotlin.kotlinReflect)
            implementation(libs.kotlin.compile.testing.ksp)
            implementation(libs.kotlin.compile.testing)
        }
    }
    /*   register<JvmTestSuite>("integrationTest") {
           dependencies {
   //            annotationProcessor(project())
               implementation(project())
               implementation(libs.pulumi)
               implementation(libs.pulumi.random)
           }
       }*/
}

dependencies {
//    implementation(libs.kotlin.kotlinReflect)
//    implementation(libs.kotlin.kotlinCompiler)
    implementation(libs.ksp.api)
//    implementation(libs.ksp.aa.embeddable)
    implementation(libs.kotlinpoet.ksp)
//    add("kspIntegrationTest", project())
}
