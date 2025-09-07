package com.kdanisme

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSNode
import com.google.devtools.ksp.visitor.KSDefaultVisitor
import com.google.devtools.ksp.visitor.KSTopDownVisitor

class BuilderDefinitionUsageFunctionFinder : KSTopDownVisitor<List<BuilderDefinition>, Unit>() {
    override fun defaultHandler(
        node: KSNode,
        data: List<BuilderDefinition>,
    ) { }

    override fun visitFunctionDeclaration(
        function: KSFunctionDeclaration,
        data: List<BuilderDefinition>,
    ) {
        function.parameters.firstOrNull()?.let { parameter ->
            val parameterClassDeclaration = parameter.type.resolve().declaration
            data
                .find { it.resultingType == parameterClassDeclaration }
                ?.let {
                    it.usageFunctions += function
                }
        }
    }
}
