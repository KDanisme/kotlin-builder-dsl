package com.kdanisme

import com.pulumi.random.RandomIntegerArgs
import io.kotest.core.spec.style.StringSpec
import io.kotest.property.checkAll
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi

class PulumiTest :
    StringSpec({
        "should work" {
            checkAll(1) {
                seed: String,
                min: Int,
                max: Int,
                ->
                RandomIntegerArgs
                    .builder()
                    .seed(seed)
                    .max(max)
                    .min(min)
                    .build()
//                RandomIntegerArgs.stuff()
//                RandomIntegerArgs {
//
//                }
            }
        }
    })
