package com.kdanisme

import com.pulumi.core.Output
import com.pulumi.core.internal.Internal
import com.pulumi.kubernetes.apps.v1.DeploymentArgs
import com.pulumi.random.RandomIntegerArgs
import io.kotest.assertions.assertSoftly
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.be
import io.kotest.matchers.should
import io.kotest.property.checkAll
import java.util.*

class PulumiTest :
    StringSpec({
        fun <T> Output<T>.resolve(): T = Internal.of(this).valueNullable.get()

        fun <T> Optional<Output<T>>.resolve(): T = get().resolve()

        "test non empty constructor" {
            checkAll(1) {
                seed: String,
                min: Int,
                max: Int,
                ->
                val originalVersion =
                    RandomIntegerArgs
                        .builder(
                            RandomIntegerArgs
                                .builder()
                                .seed(seed)
                                .max(max)
                                .min(min)
                                .build(),
                        ).seed(seed)
                        .max(max)
                        .min(min)
                        .build()
                val modifiedVersion =
                    RandomIntegerArgs(
                        {
                            seed(seed)
                            max(max)
                            min(min)
                        },
                    ) {
                        seed(seed)
                        max(max)
                        min(min)
                    }
                val bla =
                    RandomIntegerArgs(
                        {
                            seed(seed)
                            max(max)
                            min(min)
                        },
                    ) {
                        seed(seed)
                        max(max)
                        min(min)
                    }
                assertSoftly(modifiedVersion) {
                    seed().resolve() should be(originalVersion.seed().resolve())
                    max().resolve() should be(originalVersion.max().resolve())
                    min().resolve() should be(originalVersion.min().resolve())
                }
            }
        }
        "test empty constructor" {
            checkAll(1) {
                seed: String,
                min: Int,
                max: Int,
                ->
                val originalVersion =
                    DeploymentArgs
                        .builder()
                        .metadata()
                        .build()
                        .builder()
                        .seed(seed)
                        .max(max)
                        .min(min)
                        .build()

                val modifiedVersion =
                    RandomIntegerArgs {
                        seed(seed)
                        max(max)
                        min(min)
                    }

                assertSoftly(modifiedVersion) {
                    seed().resolve() should be(originalVersion.seed().resolve())
                    max().resolve() should be(originalVersion.max().resolve())
                    min().resolve() should be(originalVersion.min().resolve())
                }
            }
        }
    })
