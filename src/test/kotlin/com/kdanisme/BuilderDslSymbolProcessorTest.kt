package com.kdanisme

import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.KotlinCompilation.ExitCode.OK
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.kspWithCompilation
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.be
import io.kotest.matchers.collections.beEmpty
import io.kotest.matchers.should
import io.kotest.matchers.shouldNot
import org.intellij.lang.annotations.Language
import kotlin.reflect.full.companionObject
import kotlin.reflect.full.declaredMemberExtensionFunctions

class BuilderDslSymbolProcessorTest :
    StringSpec({
        "create dsl for Class with Builder" {
            val result =
                KotlinCompilation()
                    .apply {
                        sources +=
                            SourceFile.kotlin(
                                "Test.kt",
                                """
                                        class TestObject {
                                           companion object {
                                             fun builder() = Builder()
                                             fun builder(arg: String) = Builder()
                                           }
                                           class Builder(){
                                             fun build() = TestObject()
                                           }
                                        }
                                        fun bla(){ 
                                           TestObject.builder().build()
                                           TestObject.builder("sfsdf").build()
                                           TestObject{ }
                                           TestObject("sSsdf") { }
                                        }
                                    """,
                            )
                        configureKsp(useKsp2 = true) {
                            symbolProcessorProviders += BuilderDslSymbolProcessorProvider()
                            kspWithCompilation = true
                        }
                    }.compile()
            result.exitCode should be(OK)
        }

        "create dsl for functions that use Classes we have builders for" {
            val result =
                KotlinCompilation()
                    .apply {
                        sources +=
                            SourceFile.kotlin(
                                "Test.kt",
                                """
                                        class TestObject {
                                           companion object {
                                             fun builder() = Builder()
                                             fun builder(arg: String) = Builder()
                                           }
                                           class Builder(){
                                             fun build() = TestObject()
                                           }
                                        }
                                        class TestObjectUser {
                                           companion object {
                                             fun withTestObject(testObject: TestObject){ }
                                           }
                                        }
                                        fun bla(){ 
                                           TestObjectUser.withTestObject { 
                                           
                                           }
                                        }
                                    """,
                            )
                        configureKsp(useKsp2 = true) {
                            symbolProcessorProviders += BuilderDslSymbolProcessorProvider()
                            kspWithCompilation = true
                        }
                    }.compile()
            result.exitCode should be(OK)
        }
    })
