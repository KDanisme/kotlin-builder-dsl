package com.kdanisme

// import com.google.devtools.ksp.*
// import com.google.devtools.ksp.common.*
// import com.google.devtools.ksp.common.impl.*
// import com.google.devtools.ksp.common.visitor.CollectAnnotatedSymbolsVisitor
// import com.google.devtools.ksp.impl.ResolverAAImpl
// import com.google.devtools.ksp.impl.symbol.java.KSAnnotationJavaImpl
// import com.google.devtools.ksp.impl.symbol.kotlin.*
// import com.google.devtools.ksp.impl.symbol.util.*
// import com.google.devtools.ksp.impl.symbol.util.DeclarationOrdering
// import com.google.devtools.ksp.processing.KSBuiltIns
// import com.google.devtools.ksp.processing.Resolver
// import com.google.devtools.ksp.processing.SymbolProcessor
// import com.google.devtools.ksp.symbol.*
// import com.intellij.openapi.project.Project
// import com.intellij.psi.PsiMethod
// import com.intellij.psi.impl.file.impl.JavaFileManager
// import ksp.org.jetbrains.kotlin.analysis.low.level.api.fir.compile.CodeFragmentCapturedValueAnalyzer.analyze
// import ksp.org.jetbrains.kotlin.codegen.optimization.common.analyze
// import org.jetbrains.kotlin.analysis.api.KaExperimentalApi
// import org.jetbrains.kotlin.analysis.api.analyze
// import org.jetbrains.kotlin.analysis.api.components.buildSubstitutor
// import org.jetbrains.kotlin.analysis.api.fir.symbols.KaFirSymbol
// import org.jetbrains.kotlin.analysis.api.fir.types.KaFirType
// import org.jetbrains.kotlin.analysis.api.projectStructure.KaSourceModule
// import org.jetbrains.kotlin.analysis.api.symbols.*
// import org.jetbrains.kotlin.analysis.api.types.KaType
// import org.jetbrains.kotlin.analysis.api.types.symbol
// import org.jetbrains.kotlin.analysis.decompiler.stub.file.ClsKotlinBinaryClassCache
// import org.jetbrains.kotlin.analysis.low.level.api.fir.api.getResolutionFacade
// import org.jetbrains.kotlin.asJava.classes.KtLightClassForFacade
// import org.jetbrains.kotlin.asJava.findFacadeClass
// import org.jetbrains.kotlin.builtins.jvm.JavaToKotlinClassMap
// import org.jetbrains.kotlin.cli.jvm.compiler.KotlinCliJavaFileManagerImpl
// import org.jetbrains.kotlin.fir.symbols.impl.FirCallableSymbol
// import org.jetbrains.kotlin.fir.types.isRaw
// import org.jetbrains.kotlin.fir.types.typeContext
// import org.jetbrains.kotlin.load.java.JvmAbi
// import org.jetbrains.kotlin.load.kotlin.JvmPackagePartSource
// import org.jetbrains.kotlin.load.kotlin.TypeMappingMode
// import org.jetbrains.kotlin.load.kotlin.getOptimalModeForReturnType
// import org.jetbrains.kotlin.load.kotlin.getOptimalModeForValueParameter
// import org.jetbrains.kotlin.name.ClassId
// import org.jetbrains.kotlin.name.FqName
// import org.jetbrains.kotlin.name.FqNameUnsafe
// import org.jetbrains.kotlin.name.Name
// import org.jetbrains.kotlin.platform.jvm.JvmPlatform
// import org.jetbrains.kotlin.psi.KtFile
// import org.jetbrains.org.objectweb.asm.Opcodes

// fun ResolverAAImpl.getSubpackagesOf(packageName: String): Sequence<String> =
//    analyze {
//        findPackage(FqName(packageName))
//            ?.packageScope
//            ?.declarations
//            ?.distinct()
//            ?.mapNotNull { symbol ->
//                when (symbol) {
//                    is KaNamedClassSymbol -> KSClassDeclarationImpl.getCached(symbol)
//                    is KaFunctionSymbol -> KSFunctionDeclarationImpl.getCached(symbol)
//                    is KaPropertySymbol -> KSPropertyDeclarationImpl.getCached(symbol)
//                    is KaTypeAliasSymbol -> KSTypeAliasImpl.getCached(symbol)
//                    is KaJavaFieldSymbol -> KSPropertyDeclarationJavaImpl.getCached(symbol)
//                    else -> null
//                }
//            } ?: emptySequence()
//    }
