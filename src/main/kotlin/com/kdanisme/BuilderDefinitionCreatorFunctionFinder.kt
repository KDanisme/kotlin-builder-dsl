package com.kdanisme

import com.google.devtools.ksp.symbol.FunctionKind.STATIC
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSNode
import com.google.devtools.ksp.visitor.KSTopDownVisitor

class BuilderDefinitionCreatorFunctionFinder : KSTopDownVisitor<List<BuilderDefinition>, Unit>() {
    override fun defaultHandler(
        node: KSNode,
        data: List<BuilderDefinition>,
    ) {
    }

    override fun visitFunctionDeclaration(
        function: KSFunctionDeclaration,
        data: List<BuilderDefinition>,
    ) {
        if (
            (
                function.functionKind != STATIC &&
                    (
                        function.parent !is KSClassDeclaration ||
                            !(function.parent as KSClassDeclaration).isCompanionObject
                    )
            ) ||
            function.simpleName.getShortName() != "builder" ||
            function.returnType == null
        ) {
            return
        }
        val returnTypeClassDeclaration = function.returnType!!.resolve().declaration
        data
            .find { it.classDeclaration == returnTypeClassDeclaration }
            ?.let {
                it.creatorFunctions += function
            }
        super.visitFunctionDeclaration(function, data)
    }
}
