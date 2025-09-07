package com.kdanisme

import java.lang.IllegalArgumentException

data class BuilderDslOptions(
    val packages: List<String>,
) {
    companion object {
        fun fromOptions(options: Map<String, String>): BuilderDslOptions =
            BuilderDslOptions(
                packages =
                    options["com.kdanisme.kotlinbuilderdsl.packages"]?.split(
                        ";",
                    ) ?: listOf(""),
            )
    }
}
