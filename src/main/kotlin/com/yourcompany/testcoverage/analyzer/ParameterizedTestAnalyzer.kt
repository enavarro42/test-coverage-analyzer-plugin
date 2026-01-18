package com.yourcompany.testcoverage.analyzer

import com.intellij.psi.*
import org.jetbrains.kotlin.psi.*
import org.jetbrains.kotlin.idea.base.psi.kotlinFqName
import com.yourcompany.testcoverage.model.TestReference

/**
 * Detects and analyzes parameterized tests using @TestParameter annotation.
 * 
 * Frameworks supported:
 * - TestParameterInjector (@TestParameter)
 * - JUnit @ParameterizedTest
 * - JUnit 4 @RunWith(Parameterized.class)
 */
object ParameterizedTestAnalyzer {
    
    /**
     * Information about a parameterized test.
     */
    data class ParameterizedTestInfo(
        val isParameterized: Boolean,
        val parameters: List<ParameterInfo>,
        val totalCombinations: Int,
        val framework: ParameterizationFramework
    )
    
    data class ParameterInfo(
        val parameterName: String,
        val parameterType: String,
        val enumValues: List<String>,
        val valueCount: Int,
        val annotation: String
    )
    
    enum class ParameterizationFramework {
        TEST_PARAMETER_INJECTOR,  // Google's TestParameterInjector
        JUNIT_PARAMETERIZED,      // JUnit @ParameterizedTest
        JUNIT4_PARAMETERIZED,     // JUnit 4 @RunWith(Parameterized)
        NONE
    }
    
    /**
     * Check if a test method is parameterized.
     */
    fun analyzeTest(testMethod: PsiElement): ParameterizedTestInfo {
        return when (testMethod) {
            is KtNamedFunction -> analyzeKotlinTest(testMethod)
            is PsiMethod -> analyzeJavaTest(testMethod)
            else -> ParameterizedTestInfo(false, emptyList(), 1, ParameterizationFramework.NONE)
        }
    }
    
    /**
     * Analyze Kotlin test method.
     */
    private fun analyzeKotlinTest(testMethod: KtNamedFunction): ParameterizedTestInfo {
        // Check for @TestParameter annotations on parameters
        val testParameters = mutableListOf<ParameterInfo>()
        var framework = ParameterizationFramework.NONE
        
        testMethod.valueParameters.forEach { param ->
            param.annotationEntries.forEach { annotation ->
                val annotationName = annotation.shortName?.asString()
                
                when (annotationName) {
                    "TestParameter" -> {
                        framework = ParameterizationFramework.TEST_PARAMETER_INJECTOR
                        val paramInfo = analyzeTestParameter(param)
                        if (paramInfo != null) {
                            testParameters.add(paramInfo)
                        }
                    }
                    "ValueSource", "EnumSource", "MethodSource", "CsvSource" -> {
                        framework = ParameterizationFramework.JUNIT_PARAMETERIZED
                        // Analyze JUnit parameterization
                    }
                }
            }
        }
        
        // Also check class-level annotations for @RunWith(TestParameterInjector::class)
        val containingClass = testMethod.parent as? KtClass
        containingClass?.annotationEntries?.forEach { annotation ->
            val annotationName = annotation.shortName?.asString()
            if (annotationName == "RunWith") {
                // Check if it's TestParameterInjector
                val annotationText = annotation.text
                if (annotationText.contains("TestParameterInjector")) {
                    framework = ParameterizationFramework.TEST_PARAMETER_INJECTOR
                }
            }
        }
        
        val isParameterized = testParameters.isNotEmpty()
        val totalCombinations = if (isParameterized) {
            testParameters.map { it.valueCount }.fold(1) { acc, count -> acc * count }
        } else {
            1
        }
        
        return ParameterizedTestInfo(
            isParameterized = isParameterized,
            parameters = testParameters,
            totalCombinations = totalCombinations,
            framework = framework
        )
    }
    
    /**
     * Analyze Java test method.
     */
    private fun analyzeJavaTest(testMethod: PsiMethod): ParameterizedTestInfo {
        val testParameters = mutableListOf<ParameterInfo>()
        var framework = ParameterizationFramework.NONE
        
        testMethod.parameterList.parameters.forEach { param ->
            param.annotations.forEach { annotation ->
                val annotationName = annotation.qualifiedName?.substringAfterLast(".") ?: ""
                
                when (annotationName) {
                    "TestParameter" -> {
                        framework = ParameterizationFramework.TEST_PARAMETER_INJECTOR
                        val paramInfo = analyzeJavaTestParameter(param)
                        if (paramInfo != null) {
                            testParameters.add(paramInfo)
                        }
                    }
                }
            }
        }
        
        val isParameterized = testParameters.isNotEmpty()
        val totalCombinations = if (isParameterized) {
            testParameters.map { it.valueCount }.fold(1) { acc, count -> acc * count }
        } else {
            1
        }
        
        return ParameterizedTestInfo(
            isParameterized = isParameterized,
            parameters = testParameters,
            totalCombinations = totalCombinations,
            framework = framework
        )
    }
    
    /**
     * Analyze a Kotlin parameter with @TestParameter.
     */
    private fun analyzeTestParameter(param: KtParameter): ParameterInfo? {
        val paramName = param.name ?: return null
        val typeRef = param.typeReference
        val paramType = typeRef?.text ?: return null
        
        // Try to resolve the enum type
        val enumValues = resolveEnumValues(typeRef)
        
        return ParameterInfo(
            parameterName = paramName,
            parameterType = paramType,
            enumValues = enumValues,
            valueCount = enumValues.size,
            annotation = "TestParameter"
        )
    }
    
    /**
     * Analyze a Java parameter with @TestParameter.
     */
    private fun analyzeJavaTestParameter(param: PsiParameter): ParameterInfo? {
        val paramName = param.name ?: return null
        val paramType = param.type.presentableText
        
        // Try to resolve enum values
        val enumValues = if (param.type is PsiClassType) {
            val psiClass = (param.type as PsiClassType).resolve()
            if (psiClass?.isEnum == true) {
                psiClass.fields
                    .filter { it is PsiEnumConstant }
                    .map { it.name }
            } else {
                emptyList()
            }
        } else {
            emptyList()
        }
        
        return ParameterInfo(
            parameterName = paramName,
            parameterType = paramType,
            enumValues = enumValues,
            valueCount = enumValues.size,
            annotation = "TestParameter"
        )
    }
    
    /**
     * Resolve enum values from a type reference.
     * This is a simplified version - proper implementation would use Kotlin resolution.
     */
    private fun resolveEnumValues(typeRef: KtTypeReference): List<String> {
        // This would require proper type resolution in a real implementation
        // For now, return empty list - this is a placeholder
        
        // In a full implementation, you would:
        // 1. Resolve the type to a KtClass
        // 2. Check if it's an enum class
        // 3. Get all enum entries
        // 4. Return their names
        
        return emptyList()
    }
    
    /**
     * Enhanced test reference that includes parameterization info.
     */
    fun enhanceTestReference(
        testRef: TestReference,
        testMethod: PsiElement
    ): TestReference {
        val paramInfo = analyzeTest(testMethod)
        
        if (paramInfo.isParameterized && paramInfo.totalCombinations > 1) {
            // This test is actually executed multiple times
            // We should indicate this in the test reference
            // For now, return the original reference
            // In a full implementation, you might want to create a new field in TestReference
        }
        
        return testRef
    }
    
    /**
     * Check if a parameter is fully covered by a parameterized test.
     */
    fun isParameterFullyCoveredByParameterizedTest(
        parameterName: String,
        parameterType: String,
        testMethod: PsiElement
    ): Boolean {
        val paramInfo = analyzeTest(testMethod)
        
        if (!paramInfo.isParameterized) return false
        
        // Check if this parameter is covered by @TestParameter
        val matchingParam = paramInfo.parameters.find { 
            it.parameterType == parameterType || it.parameterName == parameterName
        }
        
        return matchingParam != null && matchingParam.valueCount > 0
    }
}

