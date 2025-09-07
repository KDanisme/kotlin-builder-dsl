package com.kdanisme

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration

class BuilderDslSymbolProcessor(
    val codeGenerator: CodeGenerator,
    val options: BuilderDslOptions,
) : SymbolProcessor {
    var invoked = false

    override fun process(resolver: Resolver): List<KSAnnotated> {
        if (invoked) {
            return emptyList()
        }
        invoked = true
        val declarations =
            options.packages
                .asSequence()
                .flatMap {
                    resolver
                        .getDeclarationsFromPackage(it)
                }
        val buildersDefinitions =
            declarations
                .flatMap { declaration ->
                    mutableListOf<KSClassDeclaration>().also {
                        declaration.accept(BuilderDefinitionClassDeclarationFinder(), it)
                    }
                }.map {
                    BuilderDefinition(it)
                }.toList()

        options.packages
            .asSequence()
            .flatMap {
                resolver
                    .getDeclarationsFromPackage(it)
            }.forEach { declaration ->
                declaration.accept(BuilderDefinitionCreatorFunctionFinder(), buildersDefinitions)
                declaration.accept(BuilderDefinitionUsageFunctionFinder(), buildersDefinitions)
            }

        buildersDefinitions.generateDsl(codeGenerator)

        return emptyList()
    }
}
