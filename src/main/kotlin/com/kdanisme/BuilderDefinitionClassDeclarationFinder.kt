package com.kdanisme

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSNode
import com.google.devtools.ksp.visitor.KSDefaultVisitor

class BuilderDefinitionClassDeclarationFinder : KSDefaultVisitor<MutableList<KSClassDeclaration>, Unit>() {
    override fun defaultHandler(
        node: KSNode,
        data: MutableList<KSClassDeclaration>,
    ) { }

    override fun visitClassDeclaration(
        classDeclaration: KSClassDeclaration,
        data: MutableList<KSClassDeclaration>,
    ) {
        if (classDeclaration.simpleName.getShortName().endsWith("Builder")) {
            data += classDeclaration
            return
        }
        classDeclaration.declarations.forEach { it.accept(this, data) }
    }
}
