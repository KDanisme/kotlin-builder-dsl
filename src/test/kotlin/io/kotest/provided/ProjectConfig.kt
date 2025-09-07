package io.kotest.provided

import io.kotest.core.config.AbstractProjectConfig
import io.kotest.core.extensions.Extension
import io.kotest.extensions.decoroutinator.DecoroutinatorExtension

object ProjectConfig : AbstractProjectConfig() {
    override val extensions: List<Extension>
        get() = listOf(DecoroutinatorExtension())
}
