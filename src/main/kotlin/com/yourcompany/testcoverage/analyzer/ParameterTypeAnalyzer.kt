package com.yourcompany.testcoverage.analyzer

import com.intellij.psi.*
import org.jetbrains.kotlin.psi.*
import org.jetbrains.kotlin.idea.base.psi.kotlinFqName
import org.jetbrains.kotlin.psi.psiUtil.getChildrenOfType

/**
 * Analyzes parameter types to determine how many different values/scenarios
 * should be tested for complete coverage.
 */
object ParameterTypeAnalyzer {
    
    /**
     * Information about a parameter type and how many tests it needs.
     */
    data class TypeCoverageRequirement(
        val typeName: String,
        val isNullable: Boolean,
        val expectedTestCount: Int,
        val possibleValues: List<String> = emptyList(),
        val requirementDescription: String
    )
    
    /**
     * Analyze a parameter to determine coverage requirements.
     */
    fun analyzeParameter(param: PsiElement): TypeCoverageRequirement {
        return when (param) {
            is KtParameter -> analyzeKotlinParameter(param)
            is PsiParameter -> analyzeJavaParameter(param)
            else -> TypeCoverageRequirement(
                typeName = "Unknown",
                isNullable = false,
                expectedTestCount = 2,
                requirementDescription = "At least 2 different scenarios"
            )
        }
    }
    
    /**
     * Analyze Kotlin parameter.
     */
    private fun analyzeKotlinParameter(param: KtParameter): TypeCoverageRequirement {
        val typeRef = param.typeReference
        val typeText = typeRef?.text ?: "Unknown"
        val isNullable = typeText.endsWith("?")
        val baseType = typeText.removeSuffix("?").trim()
        
        // Check for lambda types
        if (isLambdaType(typeText)) {
            return analyzeLambdaParameter(baseType, isNullable)
        }
        
        // Check for Boolean
        if (baseType == "Boolean") {
            return analyzeBooleanParameter(isNullable)
        }
        
        // Check for Enum
        val enumInfo = checkIfEnum(typeRef)
        if (enumInfo != null) {
            return analyzeEnumParameter(enumInfo, isNullable)
        }
        
        // Check for sealed class
        val sealedInfo = checkIfSealedClass(typeRef)
        if (sealedInfo != null) {
            return analyzeSealedParameter(sealedInfo, isNullable)
        }
        
        // Check for class with companion object factories
        val factoryInfo = checkForCompanionFactories(typeRef)
        if (factoryInfo != null) {
            return analyzeFactoryParameter(factoryInfo, isNullable)
        }
        
        // Default: generic type
        return TypeCoverageRequirement(
            typeName = baseType,
            isNullable = isNullable,
            expectedTestCount = if (isNullable) 3 else 2, // null + 2 values OR 2 values
            requirementDescription = if (isNullable) {
                "At least 2 different values + null case"
            } else {
                "At least 2 different values"
            }
        )
    }
    
    /**
     * Analyze Java parameter.
     */
    private fun analyzeJavaParameter(param: PsiParameter): TypeCoverageRequirement {
        val type = param.type
        val typeName = type.presentableText
        
        // Check for Boolean
        if (typeName == "Boolean" || typeName == "boolean") {
            return TypeCoverageRequirement(
                typeName = "Boolean",
                isNullable = typeName == "Boolean",
                expectedTestCount = if (typeName == "Boolean") 3 else 2,
                possibleValues = listOf("true", "false", "null"),
                requirementDescription = "true, false" + if (typeName == "Boolean") ", and null" else ""
            )
        }
        
        return TypeCoverageRequirement(
            typeName = typeName,
            isNullable = !type.canonicalText.contains("@NotNull"),
            expectedTestCount = 2,
            requirementDescription = "At least 2 different values"
        )
    }
    
    /**
     * Check if type is a lambda/function type.
     */
    private fun isLambdaType(typeText: String): Boolean {
        return typeText.contains("->") || 
               typeText.startsWith("(") && typeText.contains(")") ||
               typeText.contains("Function")
    }
    
    /**
     * Analyze lambda parameter.
     */
    private fun analyzeLambdaParameter(baseType: String, isNullable: Boolean): TypeCoverageRequirement {
        return TypeCoverageRequirement(
            typeName = baseType,
            isNullable = isNullable,
            expectedTestCount = if (isNullable) 2 else 1, // null + lambda OR just lambda
            possibleValues = if (isNullable) listOf("null", "lambda") else listOf("lambda"),
            requirementDescription = if (isNullable) {
                "Test with null and with actual lambda"
            } else {
                "Test with lambda"
            }
        )
    }
    
    /**
     * Analyze Boolean parameter.
     */
    private fun analyzeBooleanParameter(isNullable: Boolean): TypeCoverageRequirement {
        return TypeCoverageRequirement(
            typeName = "Boolean",
            isNullable = isNullable,
            expectedTestCount = if (isNullable) 3 else 2,
            possibleValues = if (isNullable) {
                listOf("true", "false", "null")
            } else {
                listOf("true", "false")
            },
            requirementDescription = if (isNullable) {
                "true, false, and null"
            } else {
                "true and false"
            }
        )
    }
    
    /**
     * Check if type is an enum.
     */
    private fun checkIfEnum(typeRef: KtTypeReference?): EnumInfo? {
        if (typeRef == null) return null
        
        // Try to resolve the type
        val type = typeRef.typeElement
        if (type is KtUserType) {
            val referenceName = type.referencedName ?: return null
            // This would need proper PSI resolution - simplified version
            // In production, use proper type resolution
        }
        
        return null // Placeholder - needs proper implementation
    }
    
    data class EnumInfo(val name: String, val values: List<String>)
    
    /**
     * Analyze enum parameter.
     */
    private fun analyzeEnumParameter(enumInfo: EnumInfo, isNullable: Boolean): TypeCoverageRequirement {
        val testCount = enumInfo.values.size + (if (isNullable) 1 else 0)
        return TypeCoverageRequirement(
            typeName = enumInfo.name,
            isNullable = isNullable,
            expectedTestCount = testCount,
            possibleValues = enumInfo.values + if (isNullable) listOf("null") else emptyList(),
            requirementDescription = "All ${enumInfo.values.size} enum values" + 
                if (isNullable) " + null" else ""
        )
    }
    
    /**
     * Check if type is a sealed class.
     */
    private fun checkIfSealedClass(typeRef: KtTypeReference?): SealedClassInfo? {
        // Placeholder - would need proper PSI resolution
        return null
    }
    
    data class SealedClassInfo(val name: String, val subclasses: List<String>)
    
    /**
     * Analyze sealed class parameter.
     */
    private fun analyzeSealedParameter(sealedInfo: SealedClassInfo, isNullable: Boolean): TypeCoverageRequirement {
        val testCount = sealedInfo.subclasses.size + (if (isNullable) 1 else 0)
        return TypeCoverageRequirement(
            typeName = sealedInfo.name,
            isNullable = isNullable,
            expectedTestCount = testCount,
            possibleValues = sealedInfo.subclasses + if (isNullable) listOf("null") else emptyList(),
            requirementDescription = "All ${sealedInfo.subclasses.size} sealed subclasses" +
                if (isNullable) " + null" else ""
        )
    }
    
    /**
     * Check for companion object with factory functions.
     */
    private fun checkForCompanionFactories(typeRef: KtTypeReference?): FactoryInfo? {
        if (typeRef == null) return null
        
        // This would need proper type resolution to find the companion object
        // and enumerate its factory methods
        // Placeholder for now
        
        return null
    }
    
    data class FactoryInfo(
        val className: String,
        val factoryMethods: List<String>,
        val staticInstances: List<String>
    )
    
    /**
     * Analyze parameter with companion object factories.
     */
    private fun analyzeFactoryParameter(factoryInfo: FactoryInfo, isNullable: Boolean): TypeCoverageRequirement {
        val allOptions = factoryInfo.factoryMethods + factoryInfo.staticInstances
        val testCount = allOptions.size + (if (isNullable) 1 else 0)
        
        return TypeCoverageRequirement(
            typeName = factoryInfo.className,
            isNullable = isNullable,
            expectedTestCount = testCount,
            possibleValues = allOptions + if (isNullable) listOf("null") else emptyList(),
            requirementDescription = "All ${allOptions.size} factory methods/instances" +
                if (isNullable) " + null" else ""
        )
    }
}

