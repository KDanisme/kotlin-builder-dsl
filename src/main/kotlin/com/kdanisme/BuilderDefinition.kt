package com.kdanisme

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration

data class BuilderDefinition(
    val classDeclaration: KSClassDeclaration,
) {
    private val identifier by lazy {
        classDeclaration.qualifiedName?.asString() ?: classDeclaration.simpleName.asString()
    }

    val buildFunction: KSFunctionDeclaration =
        classDeclaration.getAllFunctions().find {
            it.simpleName.getShortName() == "build"
        } ?: throw IllegalArgumentException(
            "builder definition $identifier must have a build function",
        )

    val resultingType: KSClassDeclaration =
        buildFunction.returnType?.resolve()?.declaration?.let {
            (it as? KSClassDeclaration)
                ?: throw IllegalArgumentException("build definitions builder function for $identifier must return a class")
        } ?: throw IllegalArgumentException(
            "builder definitions builder function for $identifier must have a return type",
        )

    val creatorFunctions: MutableList<KSFunctionDeclaration> = mutableListOf()
    val usageFunctions: MutableList<KSFunctionDeclaration> = mutableListOf()
}
