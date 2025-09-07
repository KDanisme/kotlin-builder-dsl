package com.kdanisme

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSValueParameter
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.ksp.addOriginatingKSFile
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.writeTo
import com.squareup.kotlinpoet.typeNameOf

fun List<BuilderDefinition>.generateDsl(codeGenerator: CodeGenerator) {
    forEach { builderDefinition ->
        FileSpec
            .builder(builderDefinition.classDeclaration.toClassNameHandleNestedTypes())
            .apply {
                builderDefinition.creatorFunctions.forEach { creatorFunction ->
                    addFunction(
                        createBuilderCreationFunction(
                            builderCreationFunction = creatorFunction,
                            buildFunction = builderDefinition.buildFunction,
                            builder = builderDefinition.classDeclaration,
                            resultingType = builderDefinition.resultingType,
                            builders = this@generateDsl,
                        ),
                    )
                    builderDefinition.usageFunctions.forEach { usageFunction ->
                        addFunction(
                            createBuilderUsageFunction(
                                usageFunction = usageFunction,
                                builder = builderDefinition.classDeclaration,
                                builderCreationFunction = creatorFunction,
                                builders = this@generateDsl,
                            ),
                        )
                    }
                }
            }.build()
            .writeTo(codeGenerator, true)
    }
}

private fun KSClassDeclaration.toCompanionClassName(): ClassName {
    val pkgName = packageName.asString()
    return ClassName(
        pkgName,
        (
            checkNotNull(qualifiedName)
                .asString()
                .removePrefix("$pkgName.") + ".Companion"
        ).split("."),
    )
}

private fun createBuilderCreationFunction(
    buildFunction: KSFunctionDeclaration,
    builder: KSClassDeclaration,
    builderCreationFunction: KSFunctionDeclaration,
    resultingType: KSClassDeclaration,
    builders: List<BuilderDefinition>,
): FunSpec =
    FunSpec
        .builder("invoke")
        .addModifiers(KModifier.OPERATOR)
        .receiver(resultingType.toCompanionClassName())
        .run {
            listOf(builder, resultingType, builderCreationFunction, buildFunction)
                .mapNotNull {
                    it.containingFile
                }.forEach(::addOriginatingKSFile)

            val builderParams = mutableMapOf<KSValueParameter, BuilderDefinition>()
            builderCreationFunction.parameters.forEach { parameter ->
                val builderForParam = builders.find { it.resultingType == parameter.type.resolve() }
                if (builderForParam == null) {
                    addParameter(parameter.name!!.getShortName(), parameter.type.toTypeName())
                } else {
                    builderParams[parameter] = builderForParam
                    addParameter(
                        parameter.name!!.getShortName() + "Builder",
                        LambdaTypeName.get(
                            receiver =
                                builderForParam.classDeclaration
                                    .asStarProjectedType()
                                    .toTypeName(),
                            returnType = typeNameOf<Unit>(),
                        ),
                    )
                }
            }
            addParameter(
                "func",
                LambdaTypeName.get(
                    receiver = builder.asStarProjectedType().toTypeName(),
                    returnType = typeNameOf<Unit>(),
                ),
            )
            returns(resultingType.asStarProjectedType().toTypeName())
            addStatement(
                "val builder = %L(%L)",
                builderCreationFunction.qualifiedName!!.asString(),
                builderCreationFunction.parameters.joinToString(",") { param ->
                    // TODO create another one for each factory
                    builderParams[param]?.let {
                        it.resultingType.simpleName
                            .asString() + "(" +
                            (param.name!!.getShortName() + "Builder") +
                            ")"
                    } ?: param.name!!.getShortName()
                },
            )
            addStatement("${parameters.last().name}(builder)")
            addStatement("return builder.${buildFunction.simpleName.getShortName()}()")
            build()
        }

private fun createBuilderUsageFunction(
    usageFunction: KSFunctionDeclaration,
    builder: KSClassDeclaration,
    builderCreationFunction: KSFunctionDeclaration,
//    resultingType: KSClassDeclaration,
    builders: List<BuilderDefinition>,
): FunSpec =
    FunSpec
        .builder(usageFunction.simpleName.getShortName())
        // TODO other cases where function is top level or in iteslf an extension function
        .receiver((usageFunction.parentDeclaration as KSClassDeclaration).toCompanionClassName())
        .run {
//            listOf(builder, resultingType, builderCreationFunction, usageFunction)
//                .mapNotNull {
//                    it.containingFile
//                }.forEach(::addOriginatingKSFile)
            val builderParams = mutableMapOf<KSValueParameter, BuilderDefinition>()
            builderCreationFunction.parameters.forEach { parameter ->
//                val builderForParam = builders.find { it.resultingType == parameter.type.resolve() }
//                if (builderForParam == null) {
//                    addParameter(parameter.name!!.getShortName(), parameter.type.toTypeName())
//                } else {
//                builderParams[parameter] = builderForParam

                addParameter(parameter.name!!.asString(), parameter.type.toTypeName())
//                addParameter(
//                    parameter.name!!.getShortName() + "Builder",
//                    LambdaTypeName.get(
//                        receiver =
//                            builder.toTypeName(),
//                        returnType = typeNameOf<Unit>(),
//                    ),
//                )
//                }
            }
            addParameter(
                builder.simpleName.getShortName() + "Builder",
                LambdaTypeName.get(
                    receiver = builder.asStarProjectedType().toTypeName(),
                    returnType = typeNameOf<Unit>(),
                ),
            )
            usageFunction.parameters.forEach { parameter ->
                addParameter(
                    parameter.name!!.getShortName(),
                    parameter.type.toTypeName(),
                )
            }
            returns(usageFunction.returnType!!.toTypeName())
            addStatement(
                "return %L(%L)",
                usageFunction.qualifiedName!!.asString(),
                "${builder.simpleName.getShortName()}Builder(${builderCreationFunction.parameters.joinToString(
                    ",",
                ) { it.name!!.asString() }})," +
                    usageFunction.parameters.joinToString(",") { param ->
                        param.name!!.getShortName()
                    },
            )
            build()
        }

private fun KSClassDeclaration.toClassNameHandleNestedTypes() =
    if (parentDeclaration == null) {
        toClassName()
    } else {
        ClassName(
            packageName.asString(),
            parentDeclaration!!.simpleName.getShortName() + simpleName.getShortName(),
        )
    }
